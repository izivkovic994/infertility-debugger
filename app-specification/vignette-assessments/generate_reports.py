"""Sends each prepared case to the running backend and writes one readable report per vignette.

Usage: python generate_reports.py [http://127.0.0.1:8080]
The script only rearranges the response. It contains no clinical logic and no vignette-specific branch.
It reads the graph file for one purpose: to cite relationships about a recorded finding that were not evaluated.
"""
import json
import sys
import urllib.request
from pathlib import Path

HERE = Path(__file__).resolve().parent
BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8080"
GRAPH = json.loads((HERE.parents[1] / "fertility-knowledge-graph" / "fertility-knowledge-graph.json")
                   .read_text(encoding="utf-8"))
NODES = {n["id"]: n["name"] for n in GRAPH["nodes"]}
WHO = {"PARTNER_ONE": "Woman", "PARTNER_TWO": "Partner", "COUPLE": "Couple", "UNRESOLVED": "Unresolved"}
NO_FINDING = {"UNKNOWN": "Unknown", "MISSING_NOT_RECORDED": "Nothing recorded",
              "NOT_ASSESSED": "Not assessed", "NOT_APPLICABLE": "Not applicable"}
PARTNERS = "Open only because both partners are being evaluated. No finding points to it."
TIED = "Candidates in one group are tied. Their order has no meaning, and they are not called equally likely."


def assess(case):
    request = urllib.request.Request(BASE + "/api/assessments/evaluate", json.dumps(case).encode(),
                                     {"Content-Type": "application/json", "Accept": "application/json"})
    with urllib.request.urlopen(request) as response:
        return json.load(response)


def label(record):
    return record["concept"].split(".")[1].replace("_", " ")


def content(record):
    value, state = record.get("value"), record["state"]
    if isinstance(value, dict):
        details = value.get("reportedDetails")
        parts = [str(details)] if details else [f"{k}: {v}" for k, v in value.items() if k != "classification"]
        if value.get("classification"):
            parts.append(f"recorded as {value['classification'].lower().replace('_', '-')}")
        text = "; ".join(parts)
    elif value is not None:
        text = str(value)
    else:
        text = {"POSITIVE": "present", "NEGATIVE": "absent or negative"}.get(state, NO_FINDING.get(state, state))
    return text + (f" {record['unit']}" if record.get("unit") else "")


def say(record):
    return f"{label(record)}: {content(record)}"


def person(record):
    return WHO[record["attribution"]["subject"]]


def bullets(rows, empty):
    return [f"- {row}" for row in rows] if rows else [empty]


def table(head, rows):
    return ["| " + " | ".join(head) + " |", "|" + "---|" * len(head)] + ["| " + " | ".join(r) + " |" for r in rows]


def report(number, answer):
    records = [i["input"] for i in answer["inputs"]]
    by_id = {r["id"]: r for r in records}
    mapping = {i["input"]["id"]: i["mapping"] for i in answer["inputs"]}
    reached_by = {i["input"]["id"]: i["reachedEdgeIds"] for i in answer["inputs"]}
    edges = {e["id"]: e for e in answer["graphEdges"]}
    traces = {t["traceId"]: t for t in answer["relationships"]["reached"]}
    cited = {}

    def cite(edge_id):
        cited.setdefault(edge_id, edges[edge_id]["evidence"])
        return ", ".join(sorted({e["sourceId"] for e in edges[edge_id]["evidence"]}))

    def link(edge_id):
        edge = edges[edge_id]
        return f"{edge['source']['name']} → {edge['type'].replace('_', ' ')} → {edge['target']['name']} ({edge_id})"

    def found(ids):
        return "; ".join(say(by_id[i]) for i in ids) or "nothing recorded"

    unmentioned = [r for r in records if r["concept"].startswith("investigation.") and r["state"] == "UNKNOWN"]
    not_done = [r for r in records if r["state"] == "NOT_ASSESSED"]
    background = [r for r in records if r["concept"].split(".")[0] in ("person", "couple")]
    findings = [r for r in records if r not in unmentioned and r not in not_done and r not in background]

    lines = [f"# Vignette {number}: assessment report", "",
             "**Provisional decision support. No diagnosis is established. The doctor interprets and decides.**", "",
             "## 1. Case summary", ""]
    lines += [f"- {person(r)}: {say(r)}" for r in background]
    lines += ["", "## 2. Clinical findings", ""]
    rows = []
    for r in findings:
        nodes = mapping[r["id"]]["graphNodeIds"]
        rows.append([person(r), label(r), content(r), r["provenance"].get("methodOrContext") or "—",
                     ", ".join(NODES[n] for n in nodes) or "None; kept but not used"])
    lines += table(["Person", "Finding", "As recorded", "Context", "Graph concept"], rows)

    group1 = [c for c in answer["candidates"] if c["category"].startswith("GROUP_1")]
    group2 = [c for c in answer["candidates"] if c["category"].startswith("GROUP_2")]
    context = [c["node"]["name"] for c in answer["candidates"] if c["category"] == "CONTEXTUAL"]

    lines += ["", "## 3. Provisional candidate causes", "", "**Supported by recorded findings**", ""]
    for c in group1:
        basis = {}
        for t in (traces[i] for reasoning in c["reasoning"] for i in reasoning["traceIds"]):
            if t["outcome"] == "SATISFIED":
                basis[t["edgeId"]] = edges[t["edgeId"]]
        lines.append(f"- **{c['node']['name']}**, provisional. Basis:")
        lines += [f"  - {e['source']['name']}: {e['description'].split('. ')[0].rstrip('.')}." for _, e in sorted(basis.items())]
    if not group1:
        lines.append("None. No recorded finding satisfies a graph relationship that supports a candidate. "
                     "This does not exclude any cause.")
    lines += ["", "**Needing clarification**", ""]
    lines += bullets([f"{c['node']['name']}: {c['limitationText']}" for c in group2], "None.")

    lines += ["", "## 4. Order and ties", "",
              "Candidates supported by recorded findings come before candidates needing clarification. "
              "There are no scores or probabilities.", ""]
    ties = [", ".join(c["node"]["name"] for c in group) for group in (group1, group2) if len(group) > 1]
    lines += [f"Tied: {t}. {TIED}" for t in ties] or ["No group holds more than one candidate, so there is no tie."]

    lines += ["", "## 5. Supporting evidence and graph relationships", ""]
    for candidate in group1:
        lines += [f"### {candidate['node']['name']}", ""]
        support = [traces[t] for reasoning in candidate["reasoning"] for t in reasoning["traceIds"]
                   if traces[t]["outcome"] == "SATISFIED"]
        used = {}
        for trace in sorted(support, key=lambda t: t["edgeId"]):
            chain, step = [], trace
            while step:
                chain.insert(0, step)
                step = traces.get(step["upstreamTraceId"])
            for step in chain:
                last = step is trace
                lines.append(f"- **{link(step['edgeId'])}**" + ("" if last else ", an intermediate step"))
                lines.append(f"  - Findings ({WHO[step['subject']]}): {found(step['contributingInputIds'])}")
                lines.append(f"  - Meaning: {edges[step['edgeId']]['description']}")
                lines.append(f"  - Sources: {cite(step['edgeId'])}")
            for i in trace["contributingInputIds"]:
                used.setdefault(i, []).append(trace["edgeId"])
        shared = [f"{label(by_id[i])} ({', '.join(e)})" for i, e in used.items() if len(e) > 1]
        if shared:
            lines += ["", "These relationships share a record, so they are not independent support: "
                      + "; ".join(shared) + "."]
        lines.append("")
    if not group1:
        lines += ["No relationship supports a candidate in this case.", ""]
    direct = []
    for r in findings:
        if reached_by[r["id"]]:
            continue
        for node in mapping[r["id"]]["graphNodeIds"]:
            for edge in GRAPH["edges"]:
                if node in (edge["source"], edge["target"]):
                    sources = ", ".join(sorted({e["source_id"] for e in edge["evidence"]}))
                    direct.append(f"**{say(r)}** is represented as {NODES[node]}. The graph says about it: "
                                  f"{NODES[edge['source']]} → {edge['type'].replace('_', ' ')} → "
                                  f"{NODES[edge['target']]} ({edge['id']}). {edge['description']} Sources: {sources}")
                    cited.setdefault(edge["id"], [
                        {"sourceId": e["source_id"], "document": e["document"], "year": e["year"],
                         "locator": e["locator"], "passageSummary": e["passage_summary"], "url": e.get("url")}
                        for e in edge["evidence"]])
    if direct:
        lines += ["### Findings represented without supporting a candidate", ""] + bullets(direct, "") + [""]

    lines += ["## 6. Unmet conditions and unresolved information", ""]
    for outcome, title, empty in (("NOT_SATISFIED", "Checked, condition not met", "None."),
                                  ("INDETERMINATE", "Cannot be decided yet", "None.")):
        seen = {}
        for t in traces.values():
            if t["outcome"] == outcome:
                seen[(t["edgeId"], t["subject"])] = t
        lines += [f"**{title}**", ""]
        lines += bullets([f"{link(e)}, {WHO[s]}. Findings: {found(t['contributingInputIds'])}. Sources: {cite(e)}"
                          for (e, s), t in sorted(seen.items())], empty)
        lines.append("")
    lines += ["**Open questions**", ""]
    lines += bullets([f"{t['node']['name']} ({WHO[t['subject']]})"
                      + ("" if t["discoverable"] else ": no approved investigation link")
                      + (f". {PARTNERS}" if "PARTNER_EVALUATION" in t["bases"] else "")
                      for t in answer["coverage"]["unresolvedTargets"]], "None.")

    lines += ["", "## 7. Missing information", ""]
    lines += bullets([f"{person(r)}: {label(r)} is recorded as not done"
                      + (f" ({r['provenance']['methodOrContext']})" if r["provenance"].get("methodOrContext") else "")
                      + ". It is not treated as normal or abnormal." for r in not_done], "- Nothing is recorded as not done.")
    if unmentioned:
        lines.append("- Not mentioned, so unknown: " + ", ".join(label(r) for r in unmentioned) + ".")
    lines += ["", "Information that was not recorded is not treated as normal or negative.", "",
              "## 8. Investigation suggestions", ""]
    for item in answer["investigations"]:
        for target in item["targets"]:
            edge = edges[target["edgeId"]]
            why = [t for t in answer["coverage"]["unresolvedTargets"]
                   if t["node"]["id"] == target["targetNodeId"] and t["subject"] == item["subject"]]
            basis = found(sorted({i for t in why for i in t["upstreamInputIds"]}))
            for record in target["records"]:
                action = ("Recorded as applicable and not done." if record["classification"] == "POTENTIAL_GRAPH_COVERAGE"
                          else "First establish whether it applies and whether it was already done.")
                lines += [f"- **{item['node']['name']}** ({WHO[item['subject']]})",
                          f"  - Open question: {edge['target']['name']}", f"  - Because of: {basis}",
                          *([f"  - {PARTNERS}"] if any("PARTNER_EVALUATION" in t["bases"] for t in why) else []),
                          f"  - Status: {action}", f"  - Relationship: {link(edge['id'])}. {edge['description']}",
                          f"  - Sources: {cite(edge['id'])}"]
    if answer["investigations"]:
        lines += ["", "A suggestion is a graph link to an open question, not an instruction to order a test. "
                  "No method is prescribed."]
    else:
        lines.append("None. No open question has an approved link to an investigation that is still outstanding. "
                     "This does not mean that no investigation is needed.")

    lines += ["", "## 9. Graph coverage and limitations", ""]
    options = answer["coverage"]["alternatives"]
    lines.append(f"- Smallest graph coverage combinations: {len(options)}."
                 if options else "- No combination of outstanding investigations covers the open questions.")
    unsupported = sorted({t["edgeId"] for t in traces.values() if t["outcome"] == "UNSUPPORTED"})
    if unsupported:
        lines.append("- Reached but not evaluated, because the graph has no approved rule for them: "
                     + ", ".join(unsupported) + ".")
    if context:
        lines.append("- Connected to a record but not supported; this neither suspects nor excludes them: "
                     + ", ".join(context) + ".")
    unused = [say(r) for r in records if mapping[r["id"]]["status"] != "MAPPED"]
    if unused:
        lines.append("- Kept, but without an approved graph concept: " + "; ".join(unused) + ".")

    lines += ["", "## 10. Sources", ""]
    rows = []
    for edge_id, evidence in sorted(cited.items()):
        for e in evidence:
            title = f"[{e['document']}]({e['url']})" if e.get("url") else e["document"]
            rows.append([edge_id, e["sourceId"], f"{title}, {e['year']}", e["locator"], e["passageSummary"]])
    lines += table(["Relationship", "Source", "Document", "Location", "What the passage says"], rows) if rows else ["None cited."]
    lines += ["", "The sources support the relationships in general, not a finding in this patient. "
              "The application did not open them during the assessment.", "",
              "## 11. Safety and status", "",
              "- Every candidate is provisional. None is a diagnosis or an established cause.",
              "- A risk factor or an imaging finding is not proof of disease or of a cause of infertility.",
              "- Findings of one person are never used for the other.",
              f"- Produced by the generic engine with knowledge graph {GRAPH['metadata']['version']}. "
              "This is not a clinical validation."]
    return "\n".join(lines).replace("\n\n\n", "\n\n") + "\n"


for path in sorted((HERE / "cases").glob("vignette-*.json")):
    result = assess(json.loads(path.read_text(encoding="utf-8")))
    (HERE / f"{path.stem}.md").write_text(report(path.stem.split("-")[1], result), encoding="utf-8", newline="\n")
    print(path.stem, [c["node"]["id"] for c in result["candidates"] if c["category"].startswith("GROUP_1")],
          [i["node"]["id"] for i in result["investigations"]])
