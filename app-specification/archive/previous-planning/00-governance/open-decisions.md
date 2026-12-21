# Open Decisions

All unresolved items below are analyzed in `00-governance/decision-analysis.md`. Recommendations in that file do not constitute approval.

## 1. Graph evaluation semantics

**Question:** How should edge conditions, relationship types, edge direction, logical-group `AND`/`OR` semantics, contradictory evidence, and graph paths to diagnosis/condition nodes be evaluated for an individual case?

**Why it matters:** The graph's 54 edges, evidence descriptions, conditions and one `OR` logical group must be interpreted consistently. Edge direction and relationship type cannot be treated as probability evidence automatically.

**Blocks:** `01-domain/graph-contract.md`, `02-reasoning-engine/graph-evaluation.md`, ranking methodology, and validation.

**Approval needed:** Define the generic evaluation contract, including whether edge conditions operate on explicit case values, known absent results, or both.

## 2. Graph concept to doctor input mapping

**Question:** Which graph nodes can be entered directly, observed as derived findings, or remain internal; what labels and values correspond to menstrual pattern, hirsutism, acne, amenorrhea, PCOM, structural findings, hormones, and other graph concepts?

**Why it matters:** The application must not make the doctor enter internal concepts as if they were raw findings, nor collapse distinct concepts such as testosterone, biochemical hyperandrogenism and PCOS.

**Blocks:** Patient case model, frontend input design, vignette fixtures, and reasoning matching.

**Approval needed:** Approve a concept-to-field mapping and an explicit unknown state.

## 3. Patient versus partner information

**Question:** How should age, history, examination, lab results, imaging, semen analysis and cycle/timing data be assigned to the patient, partner or couple?

**Why it matters:** Semen findings and partner testing affect male-factor and unexplained-infertility evaluation. Absence of partner testing is unknown, not normal.

**Blocks:** Case model, vignette mapping, male-factor reasoning, and frontend role fields.

**Approval needed:** Approve person-role entities and partner result states.

## 4. Laboratory values, units and reference ranges

**Question:** How should the app accept and compare values with units and clinic reference ranges, including assay-specific ranges, cycle timing, compatible units, and ambiguous or nonnumeric results?

**Why it matters:** The assignment requires clinic-style lab input. Unknown or missing ranges must not be converted into a universal medical threshold.

**Blocks:** Lab input, graph matching for analyte nodes, vignette accuracy, and frontend validation.

**Approval needed:** Decide supported units, conversion behavior, range semantics and insufficient-information behavior.

## 5. Missing, unknown, negative and positive information

**Question:** How should each field represent unknown, absent/not present, positive, negative, normal and abnormal, and how do negative investigation results interact with graph support?

**Why it matters:** The assignment explicitly says unstated findings are unknown. The app must also distinguish negative from untested and normal from untested.

**Blocks:** Graph evaluation, explainable contrary evidence, missing-information reporting, and safety model.

**Approval needed:** Approve a common evidence state model and graph-edge condition semantics.

## 6. Diagnosis ranking methodology

**Question:** What established, defensible and clinically validated method can rank candidate diagnoses for an individual case without inventing probabilities or calibrated confidence?

**Why it matters:** The task requires ranking, but graph evidence does not establish patient prevalence, sensitivity, specificity or individual probability. GRADE and similar frameworks assess evidence quality or recommendations, not a universal differential diagnosis rank.

**Blocks:** Candidate ranking output and ranking acceptance tests.

**Approval needed:** An independent clinical/technical decision is required. Until approved, candidate ordering must be explicitly described as a design question, not implemented with arbitrary weights.

## 7. Evidence strength versus candidate fit

**Question:** Should evidence strength be shown separately from how strongly a candidate fits the current case?

**Why it matters:** Combining both concepts can create an unsupported patient-specific probability or hide why a candidate is ranked.

**Blocks:** Explainable ranking and source presentation.

**Approval needed:** Decide whether outputs have separate fields for relationship/evidence strength and case fit and what clinically validated source supports each.

## 8. Next-investigation prioritization

**Question:** How should candidate relevance, source recommendations, cost, invasiveness, timing, surgery requirements and parallel actions be combined into a next-action order?

**Why it matters:** The task requires rule-based explanations and minimum-test thinking, while graph content alone may not encode a complete cost-effectiveness or decision-analytic model.

**Blocks:** Next-investigation ranking and action acceptance tests.

**Approval needed:** Approve a transparent prioritization framework or define the graph-supported fallback, without arbitrary weights or unsupported clinical rules.

## 9. Explainability

**Question:** What minimum explanation must accompany each candidate and action, including graph path, edge, source, finding state, condition result, missing information, and uncertainty?

**Why it matters:** The task requires traceability to graph edges and cited sources, not only a narrative summary.

**Blocks:** Reasoning output contract and frontend presentation.

**Approval needed:** Approve the explanation data shape and required fields.

## 10. Local data handling and export

**Question:** Should couple cases be memory-only or persist locally, and what formats must be exportable: HTML, JSON, PDF, text or all?

**Why it matters:** The assignment requires local operation and saved vignette outputs but does not require a database or specify export formats.

**Blocks:** Reporting implementation and backend persistence/export design.

**Not blocking earlier specifications:** If the initial app is approved as memory-only, detailed engine and UI specifications can proceed. Export format remains blocking for reporting implementation.

## 11. Reasoning validation

**Question:** What is the clinically accepted or independently approved method for validating provisional rankings and next actions on the seven vignettes and review changes?

**Why it matters:** The graph and task do not supply calibrated prevalence or outcome-labeled patient data. Validation may demonstrate traceability and behavior but may not prove clinical accuracy.

**Blocks:** Acceptance criteria and final validation claims.

**Approval needed:** Define measurable consistency checks, edge/source trace checks, safety checks, and limits of the validation evidence.

## 12. Out-of-depth behavior

**Question:** What graph or input conditions trigger an explicit out-of-depth warning, and which results remain provisional or unavailable?

**Why it matters:** A complete graph is not necessarily complete clinical coverage for every new case.

**Blocks:** Safety model and UI warning behavior.

**Approval needed:** Approve trigger conditions and user-visible wording.

## 13. Reporting scope

**Question:** Which result fields must be present in app-independent vignette exports and whether the export must be human-readable only or also machine-readable?

**Why it matters:** It affects reproducibility and review traceability.

**Blocks:** Export and delivery implementation.

**Not blocking engine implementation:** The base reasoning output contract can be defined first.

## Decision Status Reconciliation

### Resolved technical facts for specification drafting

The following conclusions are analysis recommendations only and should be treated as implementation constraints only after approval:

- `DYSMENORRHEA`/`DEEP_DYSPAREUNIA` conditions `E052`/`E053` are the only current edge conditions.
- `LG001` is the only current logical group and uses `OR`.
- GRADE is evidence certainty/recommendation methodology, not patient diagnosis ranking.
- PROBAST is for assessing bias/applicability of prediction-model studies, not for ranking diagnoses.
- TRIPOD+AI is for reporting prediction-model development and validation, not ranking diagnoses.
- No patient probability or calibrated prediction model can be derived from the graph alone.
- An application input catalog is needed because graph nodes do not encode direct-observation versus internal-concept status.
- A partner-aware couple model is needed; an untested partner remains unknown/not assessed.
- Labs need clinic-reported value, unit and range; universal thresholds must not be invented.

### Decisions awaiting user approval

The following remain blocking until approved:

- final graph-condition and logical-group evaluation contract;
- application input catalog category and graph-node mapping;
- partner/couple field scope;
- supported unit conversions and whether graph prose thresholds become executable conditions;
- exact negative/normal semantics for each graph edge;
- candidate-ranking status categories or an alternative ranking method;
- evidence-certainty representation;
- next-investigation ordering/grouping;
- out-of-depth triggers;
- report format and local persistence choices.
