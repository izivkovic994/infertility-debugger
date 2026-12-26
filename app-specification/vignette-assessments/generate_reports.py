"""Sends each prepared case to the running backend and writes one readable report per vignette.

Usage: python generate_reports.py [http://127.0.0.1:8080]
The script only rearranges the response. It contains no clinical logic and no vignette-specific branch.
It takes the names of the inputs and the guideline notes from the frontend, so that the reports and the
application use the same approved words.
"""
import json
import re
import sys
import urllib.request
from pathlib import Path

HERE = Path(__file__).resolve().parent
BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8080"
ROOT = HERE.parents[1]
FRONTEND = ROOT / "infertility-debugger-frontend" / "src" / "app"
GRAPH_VERSION = json.loads((ROOT / "fertility-knowledge-graph" / "fertility-knowledge-graph.json")
                           .read_text(encoding="utf-8"))["metadata"]["version"]
NAMES = dict(re.findall(r"key: '([^']+)',\s+group: '[^']+',\s+name:\s+'([^']+)'",
                        (FRONTEND / "model" / "input-catalog.ts").read_text(encoding="utf-8")))
NOTES = dict(re.findall(r"^  (G\d): '(.{40,})',$",
                        (FRONTEND / "results" / "wording.ts").read_text(encoding="utf-8"), re.M))
WHO = {"PARTNER_ONE": "Female partner", "PARTNER_TWO": "Male partner", "COUPLE": "Couple", "UNRESOLVED": "Unresolved"}
STATES = {"UNKNOWN": "Unknown",
          "MISSING_NOT_RECORDED": "Nothing recorded", "NOT_ASSESSED": "Not assessed", "NOT_APPLICABLE": "Not applicable"}
REASONS = {"NO_RECORD": "No record of this investigation.",
           "PERFORMANCE_UNKNOWN": "Recorded as unknown whether this was performed.",
           "PERFORMANCE_NOT_RECORDED": "Nobody has recorded whether it was performed.",
           "NOT_PERFORMED": "Recorded as not performed.",
           "APPLICABILITY_UNKNOWN": "It is recorded as unknown whether it applies.",
           "APPLICABILITY_NOT_RECORDED": "Nobody has recorded whether it applies."}
POSITIONS = {"BELOW": "below the entered range", "WITHIN": "within the entered range", "ABOVE": "above the entered range",
             "NOT_ABOVE_UPPER": "not above the entered upper limit", "NOT_BELOW_LOWER": "not below the entered lower limit"}
NOT_COMPARED = {"NO_RANGE": "no reference range is entered", "NO_UNIT": "no unit is entered for the result",
                "UNITS_DIFFER": "the result and the range have different units",
                "NOT_A_SINGLE_NUMBER": "the result is not a single number",
                "LIMITS_REVERSED": "the lower limit is above the upper limit"}
# The answers to a question of yes or no. No other input has them.
ANSWERS = {"imaging.pcom_report": ("Present", "Absent"), "test.pregnancy_result": ("Positive", "Negative")}
FINDINGS = ("symptom.", "history.chlamydia_treatment", "history.ectopic_pregnancy")
COMPARATORS = {"LESS_THAN": "less than ", "MORE_THAN": "more than "}
FEATURE_GROUPS = {"LG001": "Androgen excess (excess hair growth or raised testosterone, counted as one feature)"}
CHOICES = {"WITHIN_WHO_REFERENCE": "Within the WHO reference", "OUTSIDE_WHO_REFERENCE": "Outside the WHO reference",
           "AFFECTS_CAVITY": "Affects the cavity", "DOES_NOT_AFFECT_CAVITY": "Does not affect the cavity"}
NUMBERS = ["none", "one", "two", "three"]
CONFIRM = "Entered when the case was prepared; a doctor must confirm it."
CARD = ("At least one recorded finding matches the evidence this application uses for this cause. This does not mean "
        "that diagnostic criteria are met or that other causes have been excluded.")
NOT_EXCLUDED = "This does not exclude any cause."


def assess(case):
    request = urllib.request.Request(BASE + "/api/assessments/evaluate", json.dumps(case).encode(),
                                     {"Content-Type": "application/json", "Accept": "application/json"})
    with urllib.request.urlopen(request) as response:
        return json.load(response)


def name(record):
    if record["concept"] == "other.information":
        return "Other information"
    return NAMES.get(record["concept"]) or record["concept"].split(".")[1].replace("_", " ").capitalize()


def classification(record):
    value = record.get("value")
    return value.get("classification") if isinstance(value, dict) else None


def choice(value):
    return CHOICES.get(value) or value.replace("_", " ").capitalize()


def answer(record, mark=""):
    """The structured answer: yes or no, a number with its unit, the cycle lengths and the classification."""
    if record["concept"] in ANSWERS or record["concept"].startswith(FINDINGS):
        if record["state"] in ("POSITIVE", "NEGATIVE"):
            return ANSWERS.get(record["concept"], ("Yes", "No"))[record["state"] == "NEGATIVE"]
    if record["state"] != "POSITIVE":
        return STATES[record["state"]]
    value = record.get("value")
    fields = value if isinstance(value, dict) else {}
    number = record.get("valueAsRecorded") or (fields.get("reportedDetails") if fields else value)
    shortest, longest = fields.get("shortestCycleDays"), fields.get("longestCycleDays")
    parts = []
    if number is not None:
        parts.append(COMPARATORS.get(fields.get("comparator"), "") + str(number)
                     + (f" {record['unit']}" if record.get("unit") else ""))
    if shortest and longest:
        parts.append(f"cycles of {shortest} days" if shortest == longest else f"cycles of {shortest} to {longest} days")
    elif shortest or longest:
        parts.append(f"{'shortest' if shortest else 'longest'} cycle {shortest or longest} days")
    if classification(record):
        parts.append(choice(classification(record)) + mark)
    return ", ".join(parts) or "Recorded, not classified"


def wording(record):
    return f"“{record['originalWording']}”" if record.get("originalWording") else ""


def note(record):
    """The menstrual pattern is classified by a doctor, so a prepared classification always carries this note."""
    stated = (record.get("classificationProvenance") or {}).get("methodOrContext")
    return stated or (CONFIRM if record["concept"] == "history.menstrual_pattern" and classification(record) else None)


def say(record):
    return f"{name(record)}: {answer(record)}" + (f" (original wording {wording(record)})" if wording(record) else "")


def conditional(records):
    kept = [name(r).lower() for r in records if note(r)]
    return ([f"**Conditional:** this depends on the classification of the {', '.join(kept)}, "
             "which a doctor must still confirm."] if kept else [])


def short(node):
    found = re.search(r"\(([^)]+)\)$", node["name"])
    return found.group(1) if found else node["name"]


def inside(node):
    """A name within a sentence. An abbreviation keeps its capitals."""
    text = node["name"]
    return text if text[1:2].isupper() else text[0].lower() + text[1:]


def series(items):
    items = list(dict.fromkeys(items))
    return items[0] if len(items) == 1 else ", ".join(items[:-1]) + " and " + items[-1]


def table(head, rows):
    return ["| " + " | ".join(head) + " |", "|" + "---|" * len(head)] + ["| " + " | ".join(r) + " |" for r in rows]


def source(passage):
    return f"{passage['sourceId']}, {passage['locator']}"


class Report:
    def __init__(self, number, answer):
        self.number, self.answer = number, answer
        self.records = {i["input"]["id"]: i["input"] for i in answer["inputs"]}
        self.edges = {e["id"]: e for e in answer["graphEdges"]}
        self.traces = answer["relationships"]["reached"]
        self.cited = set()
        candidates = answer["candidates"]
        self.supported = [c for c in candidates if c["category"].startswith("GROUP_1")]
        self.consider = [c for c in candidates if c["toConsider"]]
        rest = [c for c in candidates if c["category"].startswith("GROUP_2") and not c["toConsider"]]
        self.couple = [c for c in rest if c["presentation"] == "PARALLEL_UNRESOLVED_COUPLE_CANDIDATE"]
        self.not_yet = [c for c in rest if c not in self.couple]
        self.context = [c for c in candidates if c["category"] == "CONTEXTUAL"]
        self.targets = [(i, t) for i in answer["investigations"] for t in i["targets"]]

    def of(self, ids):
        return [self.records[i] for i in ids]

    def passages(self, edge_ids):
        """Each cited passage once, with the relationships that cite it."""
        found = {}
        for edge_id in dict.fromkeys(edge_ids):
            for passage in self.edges[edge_id]["evidence"]:
                self.cited.add((edge_id, source(passage)))
                found.setdefault((passage["passageSummary"], source(passage)), None)
        return [f"{summary} ({where})" for summary, where in found]

    def with_status(self, status):
        return [(i, t) for i, t in self.targets if t["status"] == status]

    def summary(self):
        def names(candidates):
            return ", ".join(c["node"]["name"] for c in candidates) or "None"

        def tests(status):
            return ", ".join(dict.fromkeys(f"{i['node']['name']} ({WHO[i['subject']]})"
                                           for i, _ in self.with_status(status))) or "None"

        missing = ", ".join(f"{name(self.records[m['inputId']])} ({WHO[m['subject']]})"
                            for m in self.answer["missingClassifications"])
        waiting = {c["node"]["id"]: c["node"]["name"] for c in self.not_yet}
        waiting |= {c["id"]: c["name"] for m in self.answer["missingClassifications"] for c in m["causes"]
                    if c["id"] not in {k["node"]["id"] for k in self.supported + self.consider}}
        return ["## Summary", "", *table(["Question", "Answer of the application"], [
            ["Causes supported by recorded findings", names(self.supported)],
            ["Causes to consider only", names(self.consider)],
            ["Causes that cannot be evaluated until an entry is classified", ", ".join(waiting.values()) or "None"],
            ["Investigations suggested for the doctor's decision", tests("OUTSTANDING")],
            ["Investigations withheld, with a reason", tests("WITHHELD")],
            ["Relevant investigations that already have a result", tests("RESULT_RECORDED")],
            ["Entries that need a classification", missing or "None"]]), ""]

    def use(self, record):
        """What the assessment did with a record, read from the relationships that it reached."""
        if any(m["inputId"] == record["id"] for m in self.answer["missingClassifications"]):
            return "Not evaluated yet; a classification is missing (section 2)"
        outcomes = {t["outcome"] for t in self.traces if record["id"] in t["contributingInputIds"]}
        if "SATISFIED" in outcomes:
            return "Evaluated; meets a condition"
        if "NOT_SATISFIED" in outcomes:
            return "Evaluated; does not meet the condition"
        if "INDETERMINATE" in outcomes:
            return "Evaluated; does not settle the question"
        if record["concept"] == "person.age":
            return "Decides which PCOS criteria apply"
        if any("PARTNER_EVALUATION" in t["bases"] and record["id"] in t["upstreamInputIds"]
               for t in self.answer["coverage"]["unresolvedTargets"]):
            return "One reason for the question about the partner's semen analysis"
        if any(record["id"] in t["originalInputIds"] for t in self.traces):
            return "Recorded, but this version cannot evaluate it"
        return "Recorded; not used to evaluate causes"

    def information(self):
        rows, notes = [], []
        for r in self.records.values():
            if r["concept"].startswith("investigation.") and r["state"] in ("UNKNOWN", "NOT_ASSESSED"):
                continue
            context = r["provenance"].get("methodOrContext")
            mark = ""
            if note(r):
                notes.append(f"\\* {name(r)}: {note(r)[0].lower() + note(r)[1:]}")
                mark = " \\*"
            rows.append([WHO[r["attribution"]["subject"]], name(r),
                         answer(r, mark) + (f". Context: {context}" if context else ""), wording(r) or "—", self.use(r)])
        rows.sort(key=lambda row: list(WHO.values()).index(row[0]))
        lines = ["## 1. Recorded information", "", *table(
            ["Person", "Information", "Answer", "Original wording", "Use in this assessment"], rows), ""]
        lines += [f"{n}\n" for n in notes]
        compared = [i for i in self.answer["inputs"] if i["rangeComparison"]]
        groups = {}
        for item in compared:
            result, record = item["rangeComparison"], item["input"]
            if result["position"] == "NOT_COMPARED":
                groups.setdefault(result["reason"], []).append(name(record))
                continue
            text = f"- {name(record)}: the number is {POSITIONS[result['position']]}."
            if result["differsFromClassification"]:
                text += f" It was classified as {choice(classification(record))}. The classification is used."
            elif result["usedInEvaluation"]:
                text += " The comparison was used, because no classification is recorded."
            lines.append(text)
        lines += ["**Comparison with reference ranges**", ""] if compared else []
        lines += [f"- Not compared, because {NOT_COMPARED.get(reason, 'the record is not a positive result')}: "
                  f"{series(items)}." for reason, items in groups.items() if reason in NOT_COMPARED]
        if groups:
            lines += ["", "The vignette gives these results in words, without a value or a range. Where a classification "
                      "is shown, it was entered from those words when the case was prepared. None was calculated."
                      if set(groups) == {"NOT_A_SINGLE_NUMBER"} else ""]
        return lines + [""]

    def cause_state(self, cause):
        if any(c["node"]["id"] == cause["id"] for c in self.supported):
            return (f"{cause['name']}: already supported by other recorded information. "
                    "One or more related findings still need classification.")
        if any(c["node"]["id"] == cause["id"] for c in self.consider):
            return (f"{cause['name']}: already to consider because of other recorded information. "
                    "One or more related findings still need classification.")
        return f"{cause['name']} cannot be evaluated yet."

    def classifications(self):
        lines = ["## 2. Entries that need a classification", ""]
        missing = self.answer["missingClassifications"]
        if not missing:
            return lines + ["None.", ""]
        lines += ["The application does not classify an entry by itself. Only the doctor can do this.", ""]
        for item in missing:
            record = self.records[item["inputId"]]
            said = wording(record) and f" (original wording {wording(record)})"
            lines += [f"- **{name(record)}** ({WHO[item['subject']]}): {answer(record)}{said}",
                      *[f"  - {self.cause_state(c)}" for c in item["causes"]],
                      *([f"  - Finding concerned: {series(f['name'] for f in item['findings'])}."]
                        if item["findings"] else []),
                      f"  - Next step: classify this entry. Choices: {', '.join(map(choice, item['recognizedValues']))}."]
        return lines + ["", "A missing classification does not show whether a result is normal or abnormal.", ""]

    def basis(self, candidate):
        """The satisfied relationships to this cause, one per person."""
        present = (candidate["criterion"] or {}).get("present", [])
        wanted = {s["edgeId"] for s in candidate["support"] + candidate["consideration"]} | set(present)
        for group in self.answer["logicalGroups"]:
            if group["groupId"] in wanted:
                wanted |= {m["memberId"] for m in group["members"] if m["outcome"] == "SATISFIED"}
        found = {(t["edgeId"], t["subject"]): t for t in self.traces
                 if t["edgeId"] in wanted and t["outcome"] == "SATISFIED"
                 and self.edges[t["edgeId"]]["target"]["id"] == candidate["node"]["id"]}
        return [found[key] for key in sorted(found)]

    def feature(self, member):
        return FEATURE_GROUPS.get(member) or self.edges[member]["source"]["name"]

    def criterion(self, candidate):
        c = candidate["criterion"]
        if not c:
            return []
        age = series(answer(r) for r in self.of(c["ageInputIds"])) if c["ageInputIds"] else None
        limit = (f"The limit of {c['adultMinimumAge']} years is a convention of this application, "
                 "not of the cited source.")
        if c["ageGroup"] == "ADULT":
            rule = f"The criteria for adults are used, because the recorded age is {age}: two of three features. {limit}"
        elif c["ageGroup"] == "ADOLESCENT":
            rule = (f"The criteria for adolescents are used, because the recorded age is {age}: androgen excess and "
                    f"ovulatory dysfunction must both be present. {limit} This does not exclude PCOS.")
        else:
            rule = "The age decides which PCOS criteria apply. No usable age is recorded, so PCOS is at most to consider."
        counted = sum(len(c[k]) for k in ("present", "absent", "open", "cannotCount"))
        required = f"; {NUMBERS[c['requiredCount']]} are required" if c["requiredCount"] else ""
        lines = ["**Criteria used**", "", f"- {rule}",
                 f"- {NUMBERS[len(c['present'])].capitalize()} of {NUMBERS[counted]} features present{required}. "
                 "Other causes are not excluded."]
        for key, label in (("present", "Present"), ("absent", "Absent"), ("open", "Open"),
                           ("cannotCount", "Cannot be counted with this information"),
                           ("notCounted", "Does not count at the recorded age")):
            if c[key]:
                lines.append(f"- {label}: {'; '.join(self.feature(m) for m in c[key])}.")
        if c["open"]:
            lines.append("- Open means that the recorded information does not settle the feature. "
                         "It is not an absent feature.")
        return lines + [""]

    def card(self, candidate, opening, heading):
        basis = self.basis(candidate)
        lines = [f"### {candidate['node']['name']}", "", *opening, "", *self.criterion(candidate), f"**{heading}**", ""]
        used = {}
        for trace in basis:
            records = self.of(trace["contributingInputIds"])
            edge = self.edges[trace["edgeId"]]
            lines += [f"- **{edge['source']['name']}** ({WHO[trace['subject']]}, {edge['id']})",
                      *[f"  - {say(r)}" for r in records], f"  - Meaning: {edge['shortDescription']}",
                      *[f"  - {text}" for text in conditional(records)]]
            for r in records:
                used.setdefault(r["id"], []).append(edge["id"])
        shared = [f"{name(self.records[i]).lower()} ({', '.join(e)})" for i, e in used.items() if len(e) > 1]
        if shared:
            lines += ["", f"These relationships share a record, so they are not independent support: {'; '.join(shared)}."]
        lines += ["", "**What the source says**", ""]
        chosen = [self.edges[p["edgeId"]]["evidence"][p["evidenceIndex"]] | {"edge": p["edgeId"]}
                  for s in candidate["sourceSummaries"] for p in s["passages"]]
        if chosen:
            self.cited |= {(p["edge"], source(p)) for p in chosen}
            lines += [f"- {text}" for text in
                      dict.fromkeys(f"{p['passageSummary']} ({source(p)})" for p in chosen)]
            self.passages(t["edgeId"] for t in basis)
        else:
            lines += [f"- {text}" for text in self.passages(t["edgeId"] for t in basis)]
        lines += ["", "**Results that do not fit**", ""]
        lines += [f"- {say(r)}. It does not support this cause. This does not count as evidence against the cause."
                  for item in candidate["notFitting"] for r in self.of(item["inputIds"])] or [
                      "- None of the evaluated results was returned as not fitting this cause."]
        for group in candidate["unevaluatedConnectedCauses"]:
            for item in group["causes"]:
                cause = short(item["node"])
                lines += ["", f"{cause} is connected to findings in this case but cannot be evaluated by this version. "
                          f"This does not indicate that {cause} is present or suspected, and it has not been excluded."]
        return lines + [""]

    def causes(self):
        lines = ["## 3. Causes supported by recorded findings", ""]
        for c in self.supported:
            lines += self.card(c, ["**Provisional. Not a diagnosis.** " + CARD], "Based on")
        if not self.supported:
            lines += ["None. The recorded information does not support any of the causes this version evaluates. "
                      + NOT_EXCLUDED, ""]
        if len(self.supported) > 1:
            lines += ["The order within this group has no clinical meaning.", ""]
        lines += ["## 4. Causes to consider", ""]
        for c in self.consider:
            lines += self.card(c, ["**To consider only.** Recorded information points to this cause, "
                                   "but does not establish it."], "What points to it")
        if not self.consider:
            lines += ["None.", ""]
        return lines

    def other_causes(self):
        lines = ["## 5. Causes that are open or not supported", "", "**Relevant information is recorded, but it does not settle the question**", ""]
        for c in self.not_yet:
            lines.append(f"- **{c['node']['name']}**: relevant information is recorded, but it is neither supported "
                         "nor excluded.")
            for t in self.traces:
                edge = self.edges[t["edgeId"]]
                if edge["target"]["id"] == c["node"]["id"] and t["outcome"] == "INDETERMINATE":
                    lines += [*[f"  - {say(r)}" for r in self.of(t["contributingInputIds"])],
                              f"  - Meaning of a classified entry: {edge['shortDescription']}"]
                    self.passages([edge["id"]])
        lines += [] if self.not_yet else ["None beyond the entries in section 2."
                                          if self.answer["missingClassifications"] else "None."]
        lines += ["", "**Checked, but the recorded result does not support the cause**", ""]
        checked = {(t["edgeId"], t["subject"]): t for t in self.traces if t["outcome"] == "NOT_SATISFIED"}
        for (edge_id, subject), t in sorted(checked.items()):
            edge = self.edges[edge_id]
            self.passages([edge_id])
            lines.append(f"- **{edge['target']['name']}** ({WHO[subject]}, {edge_id}): "
                         + "; ".join(say(r) for r in self.of(t["contributingInputIds"]))
                         + ". The recorded information does not meet the condition. This does not exclude the cause.")
        lines += [] if checked else ["None."]
        for c in self.couple:
            lines += ["", f"**{c['node']['name']}** stays an unresolved question for the couple in every case. "
                      "This version has no approved rule that could establish it."]
        return lines + [""]

    def why(self, item, target):
        """The returned rule in words, the passages behind it and the records it rests on."""
        lines, quoted, more = [], [target["edgeId"]], []
        question = [t for t in self.answer["coverage"]["unresolvedTargets"]
                    if t["node"]["id"] == target["targetNodeId"] and t["subject"] == item["subject"]]
        records = self.of(dict.fromkeys(i for t in question for i in t["upstreamInputIds"]))
        for relevance in target["relevance"]:
            edges = [self.edges[e] for e in relevance["edgeIds"]]
            if relevance["rule"] == "OPEN_CAUSE":
                causes = {e["target"]["id"]: e["target"] for e in edges}
                for key, cause in causes.items():
                    findings = series(inside(e["source"]) for e in edges if e["target"]["id"] == key)
                    lines.append(f"Relevant because this assessment connects {findings} with the possible cause "
                                 f"{inside(cause)}.")
                more += relevance["edgeIds"]
            elif relevance["rule"] == "LISTED_CAUSE":
                for edge in (e for e in edges if e["source"]["id"] == target["targetNodeId"]):
                    effect = edge["target"]
                    ground = series(inside(e["source"]) for e in edges
                                    if e["target"]["id"] == effect["id"] and e is not edge)
                    lines.append(f"Relevant because {inside(edge['source'])} may contribute to {inside(effect)}. "
                                 f"In this assessment, the basis for {inside(effect)} is {ground}.")
                    quoted.insert(0, edge["id"])
                more += [e for e in relevance["edgeIds"] if e not in quoted]
            elif relevance["rule"] == "CONDITION":
                lines.append("Relevant because the recorded information meets the condition for this investigation: "
                             + "; ".join(say(r) for r in records) + ".")
            else:
                lines.append("This question is open because both partners are being evaluated. "
                             "No recorded finding points to it.")
        return lines, quoted, more, conditional(records)

    def answering(self, item, target):
        return self.of(r["inputId"] for r in item["relatedResults"] if r["edgeId"] == target["edgeId"])

    def next_steps(self):
        lines = ["## 6. Next steps", "", "### Suggested investigations", ""]
        suggested = self.with_status("OUTSTANDING")
        if suggested:
            lines += ["Suggestions for the doctor's decision, not instructions to order a test. "
                      "The order has no clinical meaning.", ""]
        for item, target in suggested:
            why, quoted, more, depends = self.why(item, target)
            question = self.edges[target["edgeId"]]["target"]["name"]
            related = "; ".join(say(r) for r in self.answering(item, target))
            missing = ", ".join(NAMES.get(k, k) for k in target["missingInputKeys"])
            texts = REASONS | {"RELATED_RESULT_RECORDED": f"A related result is recorded: {related}.",
                               "PARTIAL_RELATED_RESULT": f"Recorded: {related}. Not recorded: {missing}.",
                               "RECORDS_CONTRADICT": "The records contradict each other. None is preferred."}
            lines += [f"- **{item['node']['name']}** ({WHO[item['subject']]}), for the question: {question}",
                      *[f"  - {text}" for text in why], *[f"  - {text}" for text in depends],
                      f"  - Record: {' '.join(texts[r] for r in target['reasons'])}",
                      f"  - Source ({', '.join(quoted)}):", *[f"    - {text}" for text in self.passages(quoted)]]
            if more:
                self.passages(more)
                lines.append(f"  - The findings behind it: {', '.join(more)} (section 8).")
        if not suggested:
            lines += ["None. This does not mean that no investigation is needed.", "", "Why nothing is suggested:", ""]
            for status, text in (("WITHHELD", "Withheld for the reason below"),
                                 ("RESULT_RECORDED", "A related result is already recorded")):
                tests = [i["node"]["name"] for i, _ in self.with_status(status)]
                lines += [f"- {text}: {series(tests)}."] if tests else []
            if not self.targets:
                lines.append("- No open question has an investigation that this version can suggest "
                             "with the recorded information.")
            if self.answer["missingClassifications"]:
                lines.append("- Section 2 lists the entries to classify first. Until then, the causes named there "
                             "cannot be evaluated from these entries.")
        lines += ["", "### Investigations that are not suggested, and why", ""]
        for item, target in self.targets:
            if target["status"] == "OUTSTANDING":
                continue
            why, quoted, more, depends = self.why(item, target)
            lines.append(f"- **{item['node']['name']}** ({WHO[item['subject']]}), for the question: "
                         + self.edges[target["edgeId"]]["target"]["name"])
            if target["status"] == "WITHHELD":
                held = target["withheld"]
                lines += [f"  - **Withheld.** {held['reason']} ({held['sourceReference']}, {held['locator']})",
                          f"  - Records: {'; '.join(say(r) for r in self.of(held['inputIds']))}.",
                          "  - This does not exclude the cause. It does not mean that the test was done or can never "
                          "be useful. The decision is the doctor's."]
            elif target["status"] == "RESULT_RECORDED":
                lines.append("  - **Result recorded.** A related result is recorded: "
                             + "; ".join(say(r) for r in self.answering(item, target))
                             + ". It does not show that the complete investigation was performed.")
            else:
                lines.append({"PERFORMED": "  - **Performed.** This does not establish that this question was assessed.",
                              "RECORD_UNCLEAR": "  - **Record unclear.** The records contradict each other. None is preferred.",
                              "NOT_APPLICABLE": "  - **Not applicable**, as recorded."}[target["status"]])
            lines += [f"  - {text}" for text in why + depends]
            self.passages(quoted + more)
            lines.append(f"  - Relationships: {', '.join(dict.fromkeys(quoted + more))} (section 8).")
        if len(suggested) == len(self.targets):
            lines.append("None was returned.")
        open_only = [t for t in self.answer["coverage"]["unresolvedTargets"] if not any(
            target["targetNodeId"] == t["node"]["id"] and item["subject"] == t["subject"] for item, target in self.targets)]
        lines += ["", "### Open questions without an investigation", ""]
        lines += [f"- {t['node']['name']} ({WHO[t['subject']]}): "
                  + ("with the recorded information, no investigation is suggested for this question."
                     if t["discoverable"] else "this version cannot name an investigation for it.")
                  for t in open_only] or ["None."]
        notes = self.answer["guidelineNotes"]
        if notes:
            lines += ["", "### Where guidelines differ", "", *[f"- {NOTES[n['id']]}" for n in notes]]
        workup = self.answer["workupWithoutRecord"]
        if workup:
            lines += ["", "### Basic work-up without a record", "",
                      "This is an overview, not a suggestion to order a test.", "",
                      *[f"- {part['node']['name']} ({WHO[part['subject']]})" for part in workup]]
        return lines + [""]

    def missing(self):
        lines = ["## 7. Missing information", ""]
        records = [r for r in self.records.values() if r["concept"].startswith("investigation.")]
        for r in (r for r in records if r["state"] == "NOT_ASSESSED"):
            context = r["provenance"].get("methodOrContext")
            lines.append(f"- {WHO[r['attribution']['subject']]}, {name(r)}: recorded as not performed"
                         + (f" (“{context}”)." if context else "."))
        unknown = [name(r) for r in records if r["state"] == "UNKNOWN"]
        if unknown:
            lines.append("- The vignette does not say whether these were performed or apply, so they are recorded as "
                         f"unknown: {series(unknown)}.")
        conflicts = self.answer["investigationRecordConflicts"]
        lines.append("- Contradictory investigation records: "
                     + (series(f"{c['node']['name']} ({WHO[c['subject']]})" for c in conflicts) if conflicts else "none") + ".")
        return lines + ["", "Information that was not recorded is not treated as normal or negative.", ""]

    def sources(self):
        lines = ["## 8. Relationships and sources", "",
                 "Each relationship comes from the approved knowledge graph. The sources support it in general; "
                 "they say nothing about this patient. The last column is the graph's summary of the passage, not a quotation. "
                 "The application did not open the documents during the assessment.", ""]
        rows, documents = [], {}
        for edge_id in sorted({e for e, _ in self.cited}):
            edge = self.edges[edge_id]
            for p in edge["evidence"]:
                title = f"[{p['document']}]({p['url']})" if p.get("url") else p["document"]
                documents[p["sourceId"]] = [p["sourceId"], title, str(p["year"])]
                rows.append([f"{edge_id}: {edge['source']['name']} → {edge['type'].replace('_', ' ')} → "
                             f"{edge['target']['name']}", source(p), p["passageSummary"]])
        return lines + table(["Relationship", "Location", "What the passage says"], rows) + [""] + table(
            ["Source", "Document", "Year"], [documents[key] for key in sorted(documents)]) + [""]

    def limits(self):
        coverage = self.answer["causeCoverage"]
        lines = ["## 9. Limits", "", "- This version evaluates only some possible causes."]
        for key, text in (("supportable", "can find support for"), ("considerOnly", "can only raise consideration of")):
            lines += [f"  - {WHO[g['subject']]}: it {text} {series(inside(c) for c in g['causes'])}."
                      for g in coverage[key] if g["causes"]]
        lines += [f"  - Known, but not evaluated: {series(inside(c) for c in coverage['notEvaluated'])}.",
                  "- A cause that is not shown, or has no support, has not been excluded. "
                  "Some causes are not covered at all."]
        if self.context:
            lines.append("- Connected to a record, but not supported here. This neither suspects nor excludes them: "
                         + "; ".join(c["node"]["name"] for c in self.context) + ".")
        unsupported = sorted({t["edgeId"] for t in self.traces if t["outcome"] == "UNSUPPORTED"})
        if unsupported:
            lines.append("- Relationships that a record reached, but that have no approved rule for an evaluation: "
                         + ", ".join(unsupported) + ".")
        return lines + ["- The graph holds no approved rating of how certain the evidence is.",
                        "- The application gives no scores or probabilities.",
                        "- A risk factor or an imaging finding is not proof of a disease or of a cause of infertility.",
                        f"- Produced by the application with knowledge graph {GRAPH_VERSION} from a prepared case. "
                        "This is not a clinical validation, and no doctor has reviewed it."]

    def text(self):
        body = [*self.summary(), *self.information(), *self.classifications(), *self.causes(), *self.other_causes(),
                *self.next_steps(), *self.missing(), *self.sources(), *self.limits()]
        head = [f"# Vignette {self.number}: assessment report", "",
                "**Provisional decision support. No diagnosis is established. The doctor interprets and decides.**", ""]
        return re.sub(r"\n{3,}", "\n\n", "\n".join(head + body)) + "\n"


for path in sorted((HERE / "cases").glob("vignette-*.json")):
    result = Report(path.stem.split("-")[1], assess(json.loads(path.read_text(encoding="utf-8"))))
    (HERE / f"{path.stem}.md").write_text(result.text(), encoding="utf-8", newline="\n")
    print(path.stem, [c["node"]["id"] for c in result.supported], [i["node"]["id"] for i, _ in result.with_status("OUTSTANDING")])
