# TASK-011 Patient-Specific Relationship Eligibility

**General V1 decisions: Approved by Project Owner**  
**Edge-specific applicability assessment: Pending Project Owner Review**  
**D1–D6: Approved by Project Owner**  
**D7.1–D7.5: Approved by Project Owner — 2026-12-22**  
**V1 Relationship Eligibility Policy: Approved by Project Owner — 2026-12-22**  
**TASK-011: Blocked**

## Purpose and exact prerequisite

TASK-011 requires implementation that preserves â€œedge direction, relevance, subject applicability, and separate evaluation status versus clinical outcome.â€ Its dependency is â€œapproval of E052/E053 field mappings and patient-specific relationship eligibility.â€ The task breakdown also lists patient-specific relationship eligibility as unresolved. TASK-010 approved the field mappings, but did not decide this separate eligibility question.

Before evaluating an edge against a case, the engine needs to decide whether the mapped input and its subject may be considered for that directed relationship in that case. This decision precedes condition satisfaction and the edge outcome. It must not be inferred solely from a mapping, a node type, a partner slot, or the existence/direction of an edge.

## Authority already established

Approved specifications establish that:

- Case facts retain one of partner one, partner two, couple, or unresolved attribution; partner position and reported sex labels do not determine clinical role. (Patient and Couple Case Model; TASK-008 model.)
- Partner findings remain with that partner. Couple facts represent genuinely shared context and are not copies of partner findings. Ambiguous attribution stays unresolved.
- Inputs retain six separate states. Missing, unknown, and not assessed are not negative. Repeated and conflicting inputs remain represented; conflicts cannot be silently selected or counted as independent support. (Clinical Input Model; TASK-009.)
- Edges are directed. The graph does not declare reverse edges or encode a subject field, subject scope, partner identity, or cross-partner applicability. Node types likewise do not declare which partner a concept belongs to.
- Patient-specific evaluation requires approved applicability, mapping, and relationship interpretation. If safe evaluation cannot be established, the edge remains structural context and is unsupported or unresolved. Unknown or missing applicability is **Indeterminate**, while **Not evaluable** requires known inapplicability. (Graph Evaluation Semantics.)
- The approved TASK-010 catalog maps input concepts and separately associates the `dysmenorrhea` and `deep_dyspareunia` fields with E052/E053. Registry lookup does not decide who a graph concept applies to or whether an edge can connect facts attributed to different subjects.

D1–D6 are approved and authoritative. Remaining review is edge-specific applicability and D7 couple-level aggregation, recorded in the [graph relationship applicability assessment](task-011-graph-relationship-applicability-assessment.md). The graph schema itself has no subject-scope fields.

## Graph and model facts relevant to the decision

The current graph has 50 nodes and 54 directed edges. Relevant actual structures include:

- Individual finding/hormone to condition/diagnosis relationships: E001 (`MENSTRUAL_PATTERN` â†’ `OVULATORY_DYSFUNCTION`), E014â€“E017 (findings â†’ `PCOS`), E022 (`TESTOSTERONE` â†’ `BIOCHEMICAL_HYPERANDROGENISM`), E026 (`ELEVATED_PROLACTIN` â†’ `HYPERPROLACTINEMIA`), E035/E045 (menstrual pattern â†’ diagnoses), and E052/E053 (symptoms â†’ `ENDOMETRIOSIS`, each conditionally gated by its `present` field).
- Investigation-to-target relationships: E002, E018â€“E019, E021, E024â€“E025, E032â€“E033, E039â€“E043, and E046â€“E049/E051. An investigation concept is not itself a result; the graph says `assesses` or, on some edges, `supports`.
- Mechanistic/structural links: E004â€“E013, E023, E027â€“E031, E034, E036â€“E038, E044, E050, and E054. Their endpoint types include condition, diagnosis, hormone, physiology, anatomy, and finding. The graph gives no subject-scope metadata for these concepts or edges.
- `SEMEN_ANALYSIS` is an investigation and E042 links it to `MALE_FACTOR_INFERTILITY`; E049 links it to `UNEXPLAINED_INFERTILITY`. The approved case model says semen-analysis information belongs to the partner for whom the specimen/assessment applies and an untested partner remains unassessed. This does not license deriving a partner slot from the label `MALE_FACTOR_INFERTILITY` or assigning another partner's result.
- Couple-context facts are allowed by the case model, but the graph does not identify any node or edge as couple-scoped. A couple attribution therefore cannot by itself establish eligibility for a person-specific concept.

The case model offers partner-one, partner-two, couple, and unresolved subjects and stores partner inputs separately from couple inputs. It does not contain an approved graph-concept-to-subject-scope registry or an edge eligibility policy. TASK-010 mapping entries identify graph targets/condition fields, not subject compatibility.

## Decisions and alternatives

### D1 â€” Subject compatibility for person-specific relationships

**Question:** For an edge whose relevant concept/input is person-specific, may evidence attributed to one partner evaluate the edge only for that same partner, or can a relationship combine information from different partners?

**Affected graph structures:** Person-associated findings, hormones, investigations, conditions, and diagnoses across the edge list above; especially E001/E014â€“E017/E022/E026/E035/E045/E052/E053 and investigation edges. The graph has no explicit person-scope declaration, so the decision also needs to state how scope is known.

**Alternatives:**

1. **Same-subject rule:** person-specific evidence is eligible only when its partner attribution matches the subject context for the evaluated relationship. Inputs from different partners do not combine to evaluate one person-specific relationship. This is conservative and aligns with preserving partner-specific findings, but it does not establish the missing scope metadata for every graph concept.
2. **Cross-partner combination allowed:** distinct partner facts may jointly evaluate an edge where the owner considers the edge to describe the couple-level assessment. This can combine information that the graph itself does not label as couple-scoped; requires explicit per-edge or per-concept applicability authority and is not inferable from edge type/description alone.
3. **No approved scope => unresolved:** use same-subject matching only where person-specific scope is explicitly established by approved input/assessment context; otherwise retain the relationship as structural and mark patient-specific eligibility unresolved. This is the fail-closed option. The specs support fail-closed handling but do not define a complete scope registry, so they do not justify blanket same-subject applicability for every edge.

**Recommendation:** Adopt alternative 3 as the default boundary. It follows Graph Evaluation Semanticsâ€™ requirement for established applicability and fail-closed handling. Owner approval is still needed for any explicit scope assignments or exceptions.

### D2 â€” Couple-attributed inputs and person-specific concepts

**Question:** Can a couple-attributed input evaluate an edge involving a person-specific concept?

**Affected structures:** Any edge where a couple input maps to an individual finding, hormone, investigation, condition, or diagnosis; the graph has no explicit scope metadata. The case model distinguishes genuinely shared context from individual findings.

**Alternatives:**

1. Reject cross-scope use for patient-specific evaluation; preserve the input and edge as context, with eligibility unresolved unless an approved mapping expressly identifies shared applicability.
2. Permit couple facts to apply to either/both partners where a case-level user or evaluator asserts that relationship. This risks duplicating/shared facts as individual evidence unless the assertion and provenance are explicitly represented.

**Recommendation:** Alternative 1 is supported by the established separation of couple and partner records. A narrow explicit shared-scope mapping could be considered by the owner, but no current catalog entry should be presumed to provide it.

### D3 â€” Unresolved attribution and unknown applicability

**Question:** What happens when a mapped input has unresolved subject, or when the case cannot determine whether the edge applies?

**Alternatives:**

1. Treat as unresolved eligibility; do not evaluate as satisfied or not satisfied. Preserve the relationship and reason.
2. Evaluate at couple level despite unresolved attribution. This would turn ambiguity into shared applicability and is not supported by the case model.

**Recommendation:** Alternative 1. Graph Evaluation Semantics already says unknown/missing applicability is **Indeterminate**, while unsupported mapping/semantics is **Unsupported or unresolved**. Owner must approve how to classify an otherwise supported edge with known mapping but unresolved subject: indeterminate applicability versus unsupported eligibility policy. Neither is **Not satisfied**.

### D4 â€” Known inapplicability and Not evaluable

**Question:** When is a subject mismatch known enough to classify a relationship as inapplicable, rather than unknown?

**Alternatives:**

1. If approved scope and attribution establish that the relationship does not apply to this subject, return **Not evaluable**; missing/ambiguous scope remains **Indeterminate**.
2. Treat all subject mismatches as unsupported/unresolved because the graph provides no scope metadata.

The approved outcome definitions support the first distinction in principle: Not evaluable means known not to apply; unknown applicability is Indeterminate. They do not define which edge/scope facts establish known inapplicability. No medical recommendation is made here.

### D5 â€” Relationship-level combination and repeated/conflicting records

**Question:** For an eligible relationship, which inputs can jointly supply its relevant context, and how do repeated/conflicting records affect eligibility versus outcome?

**Alternatives:**

1. Keep each input/path separate; evaluate only under an approved same-subject or explicitly shared-scope basis. Repeated records are not independent support; conflicts remain indeterminate/unresolved under existing input semantics.
2. Collapse records or select a latest/priority record before relationship evaluation. This requires a conflict-resolution policy that the Clinical Input Model says needs explicit clinical approval; no such policy is established.

**Recommendation:** Alternative 1 is supported. Eligibility must not erase records or decide condition satisfaction. The existing spec says conflicting positive/negative inputs produce an indeterminate or unresolved state, but does not specify temporal precedence or a general aggregation algorithm.

## Concrete scenarios

| Scenario from current graph/case model | Same-subject / conservative behavior | What remains owner decision |
|---|---|---|
| Positive `MENSTRUAL_PATTERN` and mapped `OVULATORY_DYSFUNCTION` context both attributed to partner one (E001) | Eligible only if the relationship is approved as person-specific/applicable to partner one; then evaluate its approved semantics. The mapping/state alone does not prove the edge. | How E001 scope and relationship semantics are declared; TASK-011 still must not infer outcome from type alone. |
| Relevant mapped inputs for E014/E015 or E052/E053 attributed to different partners | Do not combine into one person-specific edge under D1 alternative 1. Keep each path separate; no patient-specific result from cross-partner aggregation absent explicit shared scope. | Whether any exact edge has approved couple-level applicability. |
| `DYSMENORRHEA`/E052 field input mapped but attribution is unresolved | Mapping remains resolved; subject remains unresolved. Do not evaluate as satisfied/not satisfied. Preserve unresolved eligibility. | Whether the edge result reports Indeterminate applicability or Unsupported/unresolved eligibility. |
| Couple-attributed shared context maps to a person-specific finding/concept | Do not silently assign it to either partner or duplicate it. Preserve as couple fact; no person-specific evaluation without approved explicit shared applicability. | Whether a particular concept/edge may use a couple fact and how this is represented. |
| Partner one has a mapped individual input; partner two has no corresponding assessment (e.g. the SEMEN_ANALYSIS/E042 context) | Partner oneâ€™s information remains partner oneâ€™s. Absence for partner two is missing/not assessed, not negative and not evidence against an edge. Evaluate only for an explicitly applicable subject. | Whether relationship/candidate processing emits one result per subject or a couple-context unresolved result; graph has no result subject field. |
| Repeated same-concept records for one partner, or positive and negative records for that partner | Eligibility is assessed per attribution and scope; preserve each record. Repetition is not extra support. Conflict cannot be resolved by choosing one record; condition/edge outcome is indeterminate or unresolved as specified. | No new record precedence rule is authorized. |
| Input and edge scope are not enough to determine applicability | Do not call it Not evaluable (that requires known inapplicability), and do not convert it to Not satisfied. Keep structural edge and use Indeterminate for unknown applicability or Unsupported/unresolved if semantics/policy are unsupported. | Which of these two outcomes applies to a known edge with an unapproved eligibility policy. |

These scenarios keep four layers separate: catalog mapping result; input subject and state; relationship eligibility; condition/relationship outcome. Eligibility does not itself satisfy a condition. For E052/E053, only after eligibility is established does the approved `present` operator map positive to Satisfied, explicit negative to Not satisfied, unknown/missing/not-assessed to Indeterminate, and not-applicable to Not evaluable.

## General V1 decisions â€” Approved by Project Owner

The project owner explicitly approved the following six decisions. Their approved meaning is recorded here without reopening them:

1. **D1 â€” Partner matching and cross-partner relationships:** Person-specific evidence belongs to the explicitly identified partner. Person-specific relationships use evidence from that same partner. Partner-one and partner-two evidence must not be combined into one person-specific relationship. There are no implicit cross-partner combinations; an exception requires explicit supporting authority and separate owner approval. Scope is not inferred from partner slots, reported sex labels, node names/types, edge descriptions, or mappings alone.
2. **D2 â€” Couple-attributed information:** Couple-attributed information remains couple-attributed and cannot automatically become individual evidence. Couple-to-person use requires an explicitly approved shared-scope rule. Couple facts are not duplicated into partner records.
3. **D3 â€” Unresolved attribution and unknown applicability:** `Indeterminate` applies when the eligibility policy is established but available case information cannot determine applicability to the evaluated subject. `Unsupported or unresolved` applies when the required scope rule or eligibility semantics have not been established or approved. Neither means `Not satisfied`.
4. **D4 â€” Known inapplicability:** `Not evaluable` requires an approved scope rule plus known facts establishing inapplicability for the particular input/relationship-subject combination. Missing or ambiguous scope is `Indeterminate`, not `Not evaluable`. One partner's finding is not evidence against the other. Excluding an inapplicable record does not make the whole relationship not evaluable when other eligible evidence remains.
5. **D5 â€” Repeated and conflicting records:** Preserve records; do not merge, deduplicate, overwrite, select latest, or add implicit precedence. Repetition is not independent support. Conflicting positive and negative records for the same mapped condition and subject follow approved generic information-state semantics, including `Indeterminate` where applicable. Different partners' records are not a conflict about one person.
6. **D6 â€” Eligibility granularity:** Determine eligibility independently for each directed edge and evaluated subject. Eligibility for one edge does not establish another. Case-wide/path-wide decisions cannot override edge/subject applicability. Generic rules may be reused only while application remains edge- and subject-specific.

The following graph assessment does not reopen these general rules. It identifies the edge-specific scope classification supported by existing authority and any remaining approval needed for exceptions or runtime eligibility semantics.

## Earlier draft alternatives

| ID | Exact owner decision | Proposed alternatives | Recommendation | Implementation and test consequence |
|---|---|---|---|---|
| D1 | Must person-specific relationship evidence have matching partner attribution, and are cross-partner combinations ever permitted? How is concept/edge scope established? | Same-subject; explicitly approved cross-partner exceptions; fail-closed when scope unknown. | Fail-closed by default; no blanket scope inferred. | Tests same-partner eligible, cross-partner blocked/unresolved, and explicit exception behavior if approved. |
| D2 | May couple-attributed facts evaluate person-specific graph concepts/edges? | Never absent explicit shared mapping; allow only explicitly scoped exceptions. | Keep scopes separate absent approved exception. | Tests couple-to-person mismatch and any approved shared-scope exception. |
| D3 | For unresolved attribution or unknown applicability, which outcome is reported? | Indeterminate for unknown applicability; Unsupported/unresolved for unsupported eligibility semantics; owner may specify boundary. | Preserve both distinctions per existing outcome definitions. | Tests unresolved subject and absent scope without Not satisfied conversion. |
| D4 | What approved facts establish known inapplicability and therefore Not evaluable? | Explicit approved scope mismatch; or classify as unresolved where no scope metadata exists. | No recommendation beyond the approved definition of Not evaluable. | Tests known mismatch versus unknown scope. |
| D5 | Do repeated/conflicting records remain separate through eligibility evaluation, and is any precedence rule authorized? | Preserve separately/no precedence; owner-approved aggregation or precedence policy. | Preserve separately; no precedence is specified. | Tests repeated inputs, positive/negative conflict, and no double counting. |
| D6 | Are eligibility decisions per edge/path and subject, or can one case-wide decision cover multiple edges/subjects? | Per edge/path; explicit reusable scope policy with edge-specific application. | Per edge/path unless an approved generic scope rule clearly applies. | Tests distinct outcomes/provenance by edge and subject; no blanket case-wide eligibility. |

## Requirements to carry into TASK-011 implementation

The approved answers and later-approved edge assessment should become deterministic acceptance requirements stating that the evaluator:

1. preserves edge direction and records mapping, input attribution/state, eligibility decision, and clinical outcome as distinct facts;
2. applies only owner-approved subject-scope and cross-partner rules to actual graph edges;
3. does not infer scope from partner slot, reported sex label, node type, edge type, graph description, or input mapping alone;
4. preserves inputs and paths separately and does not treat repeated records as independent support or silently resolve conflicts;
5. distinguishes known inapplicability (**Not evaluable**) from unknown applicability (**Indeterminate**) and unsupported eligibility semantics (**Unsupported or unresolved**), never converting any of these to **Not satisfied**;
6. leaves graph relationships as structural context when the approved eligibility rule cannot establish patient-specific applicability; and
7. includes tests for each approved subject combination and the difficult cases in this package, including E052/E053 generic field evaluation after eligibility.

This draft proposes no clinical mapping, medical rule, relationship-type semantics, or graph modification. Approval of the decisions above is required before implementing the blocked eligibility behavior. TASK-010 mappings remain unchanged and do not answer these decisions.

## D7 — Aggregation into couple-level targets

### D7.1 — Separately attributed partner assessments may contribute to a couple-level target

**Approved by Project Owner — 2026-12-22**

Separately evaluated partner-specific results may contribute to a couple-level assessment. Each result retains original partner attribution, information state, provenance, timing, repeated/conflicting-record identity, and distinct individual-assessment identity. This does not permit transferring, merging, duplicating, or re-attributing one partner's findings to the other. This is not cross-partner combination within a person-specific relationship. It does not establish an aggregation formula or automatically establish the couple-level target.

### D7.2 — Incomplete couple assessment remains explicitly unresolved

**Approved by Project Owner — 2026-12-22**

An incomplete couple assessment may remain visible as an unresolved possibility. Do not require every graph investigation unconditionally. Missing relevant assessments are never normal. Incomplete assessment cannot establish unexplained infertility. Sufficient completion of relevant and applicable assessment domains is necessary before that target could be supported. Do not invent a completeness threshold, mandatory test list, or aggregation algorithm where approved authority does not define one. If authority does not define sufficient-completion semantics, retain the couple-level outcome as unresolved and identify the missing rule.

### D7.3 — Missing and unavailable results remain unresolved

**Approved by Project Owner — 2026-12-22**

Missing or unavailable results remain missing or unresolved; they are never counted as normal, negative, or satisfactory. Preserve the distinctions between investigation not performed, investigation performed but result unavailable, and a recorded result available for evaluation. Do not infer a result from investigation identity or performance. The application may explain missing information and identify relevant further investigations without claiming the couple-level target is established.

### D7.4 — An abnormal result does not automatically suppress the unexplained-infertility candidate

**Approved by Project Owner — 2026-12-22**

An abnormal result in either partner does not automatically prove that it explains the couple's infertility or authorize suppression of the unexplained-infertility pathway. Preserve the supported individual possible cause, evidence, and attribution. The couple-level unexplained pathway may remain a parallel unresolved candidate with an explicit explanation. Do not present unexplained infertility as established where evidence and approved aggregation semantics do not support it. Do not invent a rule that every abnormal result excludes unexplained infertility.

### D7.5 — Preserve repeated and conflicting results without precedence

**Approved by Project Owner — 2026-12-22**

Preserve every result and provenance. Do not select the latest result automatically, deduplicate or merge records, count repeated observations as independent support, or create temporal/result precedence. Conflicting same-subject results follow approved generic information-state semantics, including Indeterminate where applicable. Results from different partners are not conflicts about the same person.

## Consolidated deterministic TASK-011 eligibility requirements

After the policy is approved, TASK-011 implementation must:

1. preserve edge direction and distinguish mapping status, attribution, information state, relationship eligibility, processing status, and clinical outcome;
2. evaluate each edge independently for each evaluated subject under its explicit policy entry;
3. keep person-specific evidence with the explicitly identified same partner; prohibit implicit cross-partner combinations and couple-to-person conversion;
4. permit separately attributed partner-level results as inputs to a couple-level assessment only while retaining record identity, attribution, state, provenance, timing, and conflicts;
5. keep investigation identity, consideration/performance, result availability, and result value/state distinct; only actual qualified results inform target evaluation;
6. apply graph-authored qualifications without converting descriptive prose into unsupported executable thresholds or rules;
7. keep missing/unavailable assessments unresolved and never normal/negative/satisfactory; incomplete couple assessment cannot establish unexplained infertility;
8. preserve abnormal individual evidence and allow an unexplained-infertility candidate to remain parallel and unresolved; no automatic suppression;
9. preserve repeated/conflicting records with no implicit precedence or duplicate support;
10. distinguish known inapplicability (Not evaluable), unknown applicability (Indeterminate), and unsupported semantics (Unsupported or unresolved); none is Not satisfied;
11. preserve structural-only relationships as explanatory graph context without manufacturing patient-specific outcomes;
12. retain graph/evidence provenance and explain limitations; produce no confirmed diagnosis, arbitrary score, or unsupported probability.

These approvals do not define the missing sufficient-completion rule/aggregation semantics for E045–E049. The couple target remains unresolved until that authority exists. TASK-011 remains Blocked pending owner review/acceptance of the proposed policy and resolution or explicit handling of remaining semantics.
