# Core Architectural and Reasoning Decision Analysis

## Purpose

This document analyzes the unresolved decisions needed before detailed application specifications are written. Recommendations are proposed defaults, not approved decisions. The only existing user-approved graph decision is to use the complete graph; the graph must not be pruned or modified.

## Authoritative Sources

- `specifications/AGENTS.md`
- `specifications/00-governance/`
- `Infertility Debugger Task.html`
- `fertility-knowledge-graph/fertility-knowledge-graph.json`

## Methodological Sources Used for Ranking Analysis

- GRADE Working Group, “GRADE: Grading of Recommendations Assessment, Development and Evaluation,” https://www.gradeworkinggroup.org/
- GRADE Working Group, GRADE Handbook and GRADE criteria, https://book.gradepro.org
- Wolff RF, Moons KGM, Riley RD, et al. “PROBAST: A Tool to Assess Risk of Bias and Applicability of Prediction Model Studies.” *Annals of Internal Medicine.* 2019;170:51-58. DOI: `10.7326/M18-1376`.
- Wolff RF, Moons KGM, Riley RD, et al. “PROBAST: A Tool to Assess Risk of Bias and Applicability of Prediction Model Studies.” Explanation and elaboration. *Annals of Internal Medicine.* 2019;170:59-67. DOI: `10.7326/M18-1377`.
- Collins GS, Moons KGM, Dhiman P, et al. “TRIPOD+AI statement: updated guidance for reporting clinical prediction models that use regression or machine learning methods.” *BMJ.* 2024;385:e078378. DOI: `10.1136/bmj-2023-078378`.
- TRIPOD+AI official site, https://www.tripod-statement.org/

These sources describe clinical evidence appraisal or prediction-model reporting and validation. They are not external infertility medical rules.

## A. Knowledge Graph Evaluation Semantics

### Problem

Define exactly how the engine interprets the complete graph, without inventing disease-specific logic or relationship meaning.

### Relevant Task Requirements

- Build and use a graph of possible infertility causes.
- Rank possible causes, explain reasoning, and point to sources.
- Re-evaluate when findings change.
- Preserve uncertainty and doctor responsibility.
- The graph is the sole source of medical knowledge.

### Relevant Graph Structures

The graph has 50 typed nodes and 54 directed edges. Node types include `anatomy`, `physiology`, `hormone`, `finding`, `diagnosis`, `condition`, and `investigation`.

Examples:

- `MENSTRUAL_PATTERN -> OVULATORY_DYSFUNCTION`, edge `E001`, relationship `indicates`.
- `OVULATION_ASSESSMENT -> OVULATION`, `E002`, `assesses`.
- `PROLACTIN_MEASUREMENT -> HYPERPROLACTINEMIA`, `E025`, `assesses`.
- `DYSMENORRHEA -> ENDOMETRIOSIS`, `E052`, `supports`, with condition `dysmenorrhea present`.
- `DEEP_DYSPAREUNIA -> ENDOMETRIOSIS`, `E053`, `supports`, with condition `deep_dyspareunia present`.
- `LG001` combines `E014` and `E015` with an `OR` operator for the PCOS hyperandrogenism feature.

Only `E052` and `E053` currently have machine-readable edge condition objects. `LG001` is the only current logical group.

### Node-Type Interpretation

Available options:

1. Use node type as a matching/display category only.
2. Use node type to define built-in engine behavior for every node category.
3. Use node type for graph validation and result explanation while using separate application input/evidence states.

Recommendation: option 3. Node type identifies the graph concept and valid result presentation. It must not by itself convert a finding into a diagnosis.

### Directed-Relationship Traversal

Available options:

1. Treat every outgoing edge as support for the target.
2. Interpret relationship types according to a fixed generic relationship vocabulary.
3. Traverse edges and expose relationship text/evidence without assigning patient-level support semantics.

Recommendation: option 2, with relationship types stored in a generic enum and no unapproved medical conversion. Relationship meanings should be bounded:

- `indicates` / `supports`: the source finding contributes to consideration of the target.
- `assesses`: the source investigation evaluates the target concept.
- `may_contribute_to`: source may contribute to target.
- `associated_with`: source and target are associated, but no causation or diagnosis is asserted.
- `involves`: source participates in or presents with the target concept.
- `regulates`, `produces`, `inhibits`: mechanistic relationship. These must not be interpreted as patient findings or diagnoses.

Relationship evaluation must preserve the graph's own descriptions and evidence; it must not silently transform `associated_with` into `supports`.

Consequences:

- Backend: typed graph model, relationship-vocabulary validation, source-to-target traversal, cycle-safe path resolution.
- Frontend: relationship labels and graph chains can be displayed as evidence, not certainty claims.
- Engine: no disease-specific traversal rules.

### Edge-Condition Interpretation

Available options:

1. Only evaluate edges with no conditions; ignore conditions.
2. Implement a generic condition evaluator for fields and operators.
3. Treat conditions as descriptive metadata without machine evaluation.

Recommendation: option 2 for complete graph semantics. The engine should evaluate explicit condition fields against the shared clinical state model. Unsupported operators must yield `UNKNOWN/AMBIGUOUS`, never `FALSE`.

For the current graph, `present` is used by `E052` and `E053`. The graph does not define a general condition grammar beyond these observed structures. Adding broad operator support now would be invention.

Consequences:

- Backend: generic condition evaluator and unsupported-condition reporting.
- Frontend: explicit “unknown/ambiguous condition” results.
- Safety: missing condition input does not rule out an edge.

### Logical-Groups Interpretation

Available options:

1. Ignore logical groups.
2. Implement generic `AND`/`OR` evaluation.
3. Hardcode the known PCOS `LG001` behavior.

Recommendation: option 2. `LG001` is an `OR` group combining `E014` and `E015` under `PCOS`. Evaluation must keep clinical and biochemical hyperandrogenism separate and must not double-count one feature or turn a member edge into diagnosis proof.

Consequences:

- Engine: generic logical-group loader and evaluator.
- Backend: logical-group result remains separate from ranking.
- Frontend: explain when two logical members represent alternatives within one feature.

### Evidence Attachment

Available options:

1. Attach evidence by source only.
2. Attach edge evidence plus graph description and locators.
3. Attach evidence to candidate results only, without the matched edge chain.

Recommendation: option 2. A result for a candidate or action must retain the matched edge ID, relationship, source nodes/target nodes, evidence source ID, document, year/version, locator, passage summary, status, DOI/URL, and the observed/unknown/missing state that activated or failed to activate it.

Consequences:

- Backend: traceable evidence objects.
- Frontend: clickable source and edge details.
- Quality: automated tests can verify each output link.

### Unsupported or Ambiguous Relationships

Available options:

1. Ignore unknown relationships.
2. Show relationship text and mark engine support unavailable.
3. Map unknown relationships to a generic neutral category.

Recommendation: option 2. Unsupported relationship types or conditions must create an explicit ambiguity record and must not affect support or diagnosis ranking.

### Risks and Limitations

- Graph relationship names are semantically suggestive but not a patient-probability model.
- No edge can be interpreted as definitive proof.
- The graph descriptions contain human-readable thresholds and qualifications that are not machine-structured except in limited conditions.
- The graph has no complete cost, timing, or comparative test-effectiveness model.

### Approval

The generic traversal, relationship-vocabulary and evidence-linking approach can be resolved into a technical fact. **User approval is still required** for whether logical group and edge-condition evaluation are considered sufficient for diagnosing and ranking, and for how candidate support levels are expressed.

## B. Clinical Input Model and Graph-to-Input Mapping

### Problem

Provide search-based concept entry without allowing internal graph concepts or relationships to masquerade as doctor observations.

### Relevant Task Requirements

The doctor enters history, examination, hormones, imaging, semen analysis and other findings, often incompletely.

### Relevant Graph Structures

Node types and descriptions show that:

- `finding`, `hormone`, `investigation`, `diagnosis`, `condition`, `physiology`, and `anatomy` have distinct meanings.
- `TESTOSTERONE` is an analyte, `BIOCHEMICAL_HYPERANDROGENISM` is a derived finding, and `PCOS` is a diagnosis.
- `OVULATION_ASSESSMENT` is an investigation, `OVULATION` is a physiological process.
- `AMH` is an analyte rather than a reserve diagnosis.
- `PITUITARY_GLAND` and `GNRH` are internal/clinical concepts, not direct search observations.
- `DYSMENORRHEA` and `DEEP_DYSPAREUNIA` are directly observable symptoms.
- `MENSTRUAL_PATTERN` is a finding category requiring structured values.

### Available Design Options

1. Expose every graph node in autocomplete.
2. Create a separate application input catalog manually derived from graph concepts.
3. Generate a catalog from graph nodes and manually annotate each node for entry mode.

### Recommended Approach

Use option 2 for the first version, with option 3 as a future implementation aid only. Do not modify the medical graph.

The application catalog should define:

- `graphNodeId`
- `category`: symptom, clinical_finding, history, laboratory_analyte, investigation, imaging_result, established_diagnosis, couple_finding, internal_concept
- `partnerScope`: patient, partner, couple
- `entryMode`: search, structured_fields, lab_result, result_status, derived_by_engine
- `allowedStates`
- `units` or unit rules only if clinically supplied/approved
- `referenceRangeMode`
- `displayLabel`
- `description`
- `sourceMapping`

Recommended category rules:

| Category | Examples | Entry |
|---|---|---|
| Symptom / clinical finding | dyspareunia, dysmenorrhea, galactorrhea | Doctor-selected or described structured finding |
| Reproductive/medical history | chlamydia history, ectopic pregnancy, cycle duration, exercise | Structured history fields |
| Laboratory analyte | LH, FSH, estradiol, AMH, prolactin, TSH, testosterone | Numeric/categorical result plus unit and clinic range |
| Investigation result | ovulation assessment, pelvic ultrasound, tubal patency, semen analysis | Investigation, method, result and collection context |
| Imaging finding | PCOM, uterine structural finding | Structured finding/result, not the ultrasound node alone |
| Established diagnosis | PCOS, FHA, POI, only if explicitly supplied | Explicit established diagnosis, never inferred by engine |
| Internal physiology/anatomy | GnRH, hypothalamus, pituitary, ovary, ovarian function | Search-excluded; visible only through graph explanation |
| Candidate diagnosis | all graph diagnosis/condition candidates | Generated output only |

Search should query approved catalog entries, not raw graph nodes. Catalog entries may resolve to graph nodes or graph node groups.

### Consequences

- Frontend: search UX uses human-enterable catalog entries and structured subforms.
- Backend: case API stores source concept IDs and states, not free-text-only clinical assertions.
- Engine: internal concepts can be reached from matched findings but cannot be direct case observations.
- Graph: remains unchanged.

### Risks and Limitations

- The graph metadata does not identify which nodes are direct observations or which are derived/internal concepts.
- Free text can bypass the catalog and must be treated as an unresolved observation, not graph-matched medical knowledge.
- Some graph node descriptions include specific entry data but no complete field schema.

### Approval

**Approval required** for the application input catalog, category boundaries and which catalog entries map to graph nodes.

## C. Patient and Couple Representation

### Problem

Represent couple-level infertility while preserving findings belonging to either partner.

### Relevant Task Requirements

The doctor enters findings for the couple. Vignettes include female history/results and either a normal semen result or an untested male partner.

### Available Design Options

1. A flat case with pregnancy, female and male fields.
2. Separate female and male records plus a couple-level record.
3. Duplicate every assessment for each partner.

### Recommended Approach

Use option 2:

```text
CoupleCase
  caseId
  femalePartner: PartnerAssessment
  malePartner: PartnerAssessment
  coupleAssessment: CoupleAssessment
  clinicalStatus
```

`PartnerAssessment` should contain demographics, history, observations, examinations, labs, investigations and established diagnoses.

`CoupleAssessment` should contain trying duration, intercourse pattern if recorded, pregnancy history and couple-level context.

The graph's `MALE_FACTOR_INFERTILITY` and `SEMEN_ANALYSIS` must reference male assessment data. An untested male partner must be `NOT_ASSESSED`, not normal.

The couple should not duplicate the female or male assessment. Female and male fields remain independently searchable and editable.

### Consequences

- Frontend: separate female, male and couple sections.
- Backend: role-aware case state and graph matching.
- Engine: partner scope is part of evidence eligibility and missing-information reporting.
- Future: can add a third-party/unspecified partner only through a future approved model, not inferred now.

### Risks and Limitations

The graph has no generic partner node, so partner scope must be application metadata and not a graph hardcode.

### Approval

The clean couple model is a technical recommendation. **User approval is required** for partner scope and whether to persist partner-level identity data.

## D. Laboratory Measurements and Interpretation

### Problem

Represent clinic-reported labs without inventing universal thresholds or units.

### Relevant Task Requirements

Lab results must include value, unit and reference range and be judged against that range.

### Relevant Graph Structures

Analyte nodes include `LH`, `FSH`, `ESTRADIOL`, `AMH`, `PROLACTIN`, `TSH`, and `TESTOSTERONE`.

Edges add limited human-readable qualification:

- `E013`: estradiol below 50 pg/mL is characteristic for FHA, but one value does not confirm FHA.
- `E036`: FSH above 25 IU/L is mentioned in a POI context, with repetition qualification.
- `E022`: testosterone is only supportive when appropriately elevated against assay-specific ranges.
- `E020`: AMH requires adults and validated assay-specific thresholds.

These statements are not currently structured numeric condition fields except prose.

### Recommended Data Model

```text
LabMeasurement
  id
  personScope
  graphNodeId
  analyteName
  numericValue: Decimal | null
  categoricalValue: string | null
  unit
  referenceRange
    low: Decimal | null
    high: Decimal | null
    text: string | null
  rangeStatus: LOW | WITHIN | HIGH | UNAVAILABLE
  collectionDate
  cycleDay
  specimenContext
  assay
  resultState
```

Numeric and categorical results should be separate. Collection date, cycle day and assay context may be null.

### Interpretation Options

1. Invent universal reference ranges and thresholds.
2. Compare only against the clinic range supplied.
3. Compare against clinic range and use explicit graph prose thresholds only after they become structured data.

Recommendation: options 2 and 3 in combination. The engine must not generate or infer a threshold absent from graph and clinician data.

### Consequences

- Frontend: numeric/categorical lab entry and range fields.
- Backend: unit-preserving storage and validation.
- Engine: range status comes from clinician-provided range or explicit structured graph rule; it does not infer a range.
- Explanation: identifies assay-specific and cycle-context limitations.

### Unit Handling

For first version, store original reported unit and value without cross-unit conversion unless a clinically approved conversion catalog is later added. Equivalent-unit comparison may be implemented only from approved conversion factors.

### Risks and Limitations

- The graph does not contain a complete reference-range table.
- Some graph descriptions contain thresholds that cannot be safely evaluated as machine facts until mapped to structured conditions.
- Age-, assay-, cycle-, pregnancy-, and hormonal-treatment context may be incomplete.

### Approval

**Approval required** for supported unit rules and whether explicit graph prose thresholds such as FSH >25 IU/L may be converted into structured executable conditions. Clinician-supplied range interpretation can be specified as a technical fact.

## E. Positive, Negative, Unknown and Missing Information

### Problem

Define one evidence-state model for Angular, REST and Java.

### Recommended State Model

Use:

```text
ClinicalState
  state:
    NOT_RECORDED
    UNKNOWN
    NOT_ASSESSED
    NOT_APPLICABLE
    EXPLICIT_POSITIVE
    EXPLICIT_NEGATIVE
  value? 
  source?
  recordedAt?
```

Additional lab status should use `LOW`, `WITHIN`, `HIGH`, `EQUIVOCAL`, `UNKNOWN`, not conflate with clinical state.

### State Effects

| State | Edge condition effect | Missing/reporting effect |
|---|---|---|
| `EXPLICIT_POSITIVE` | May satisfy `present` or positive condition | Counts as available support when graph relation applies |
| `EXPLICIT_NEGATIVE` | Explicitly does not satisfy positive condition | May be evidence against or an unmet criterion, based on graph text |
| `UNKNOWN` | No condition conclusion | Missing information |
| `NOT_RECORDED` | No condition conclusion | Missing/unrecorded information |
| `NOT_ASSESSED` | No condition conclusion | Assessment remains needed |
| `NOT_APPLICABLE` | Does not create support or missing-test requirement | Exclude as inappropriate |

An unknown or unrecorded finding must never satisfy a negative condition or an ordinary normal result.

### Available Options

1. Boolean only.
2. Boolean plus `unknown`.
3. Full evidence-state enum.

Recommendation: option 3.

### Consequences

- Shared API DTO and Java enum.
- Frontend should use explicit labels and not infer state from empty fields.
- Vignette “finding not stated” is `NOT_RECORDED`.
- Normal semen analysis is `EXPLICIT_NEGATIVE` for male-factor abnormality and `EXPLICIT_POSITIVE` for normal male assessment only if graph mapping is approved.
- Open tubal patency is `EXPLICIT_NEGATIVE` for obstructive tubal factor only to the scope of the investigation.

### Risks

The graph does not define whether every explicit negative is evidence against a target. Negative semantics must come from the edge description or an approved mapping, not an assumption.

### Approval

The enum and unknown rules are technical safety requirements. **Approval required** for how explicit negative findings affect candidate support and unexplained-infertility eligibility.

## F. Differential Diagnosis Ranking

### Problem

Present an ordered list of possible causes without inventing probabilities or counting graph edges.

### Relevant Task Requirements

- Ranked and provisional possible causes.
- Findings for and against.
- Missing information.
- Explained score is allowed.
- No text mining, training or calibrated probabilities.

### What the Frameworks Establish

#### GRADE

GRADE is an internationally recognized method for rating certainty of evidence and strength of recommendations. It is appropriate for evidence-to-recommendation work, not estimating an individual's probability that they have a diagnosis.

The graph can preserve source certainty as metadata only after an approved GRADE mapping exists. GRADE should not be used to assign edge “weights.”

#### PROBAST

PROBAST assesses risk of bias and applicability of diagnostic and prognostic prediction-model studies. It does not rank diagnoses or produce patient probabilities. It can inform whether a developed model is valid for this application.

#### TRIPOD+AI

TRIPOD+AI is a reporting guideline for prediction-model studies, including AI. It requires transparent reporting of population, predictors, outcomes, validation, performance and limitations. It does not supply a ranking formula.

### Other Methodological Considerations

Diagnostic reasoning methods often rely on prevalence, likelihood ratios, sensitivity, specificity, post-test probability and validated diagnostic criteria. The graph contains relationship descriptions and evidence, but it does not contain prevalence or a complete likelihood model. Therefore no statistically estimated probability can responsibly be calculated.

### Available Ranking Options

1. Arbitrary numerical score based on edge matches.
2. Simple count of matching graph edges.
3. Deterministic explanation categories derived from graph state and logical criteria.
4. Use graph with no ranking and only explain candidate fit.
5. Build and externally validate a prediction model.

### Recommended First-Version Approach

Use option 3, subject to explicit approval. Candidate labels should be derived from graph and case state, for example:

- `CRITERIA_MET` only when graph-supported required features are satisfied.
- `SUPPORTIVE_FIT` when matched sources support consideration.
- `POSSIBLE` when a valid relationship is relevant but required evidence is incomplete.
- `LOW_FIT` for graph contradiction or no valid matched features.
- `NOT_ASSESSABLE` for missing essential/partner/evaluation context.

Ordering may use explicit graph-supported categories and a stable tie-breaker approved in detailed specifications, but no numerical score or probability must be emitted.

This is not a clinically validated diagnostic ranking. It is a traceable differential-prioritization view.

### Evidence Strength Must Be Separate

The output should distinguish:

1. `case support`: whether a candidate's graph relationships match the case.
2. `evidence certainty`: source/relationship certainty, if and only if an approved framework is applied.
3. `diagnosis probability`: unavailable in the first version.

### Consequences

- Backend: ordered categories or a stable graph-derived status; no probabilities.
- Frontend: labels clearly say provisional.
- Validation: test graph-state transitions and explanation links.
- No prevalence or calibrated confidence is shown.

### Risks

- Any category can be mistaken for certainty or probability unless clearly labeled.
- PCOS, POI and unexplained infertility have exclusion or multi-criterion requirements that the current JSON does not fully encode in machine-readable fields.
- GRADE evidence strength cannot compensate for missing patient-level fit.

### Approval

**Approval required** for the candidate status categories and tie-breaking. No arbitrary numeric algorithm is recommended.

A prediction model for true diagnostic probability would require separately approved clinical data, outcomes, external validation and TRIPOD+AI reporting. PROBAST may be used to assess such a model, but not as the model itself.

## G. Next-Investigation Prioritization

### Problem

Recommend useful next steps when graph relationships are incomplete, while not inventing medical rules.

### Relevant Task Requirements

The app says what to check next and why, to rule causes in or out with few tests. It must account for cost, invasiveness and timing.

### Relevant Graph Structures

Investigation nodes include:

- `THYROID_FUNCTION_ASSESSMENT`
- `PROLACTIN_MEASUREMENT`
- `ANDROGEN_ASSESSMENT`
- `OVARIAN_RESERVE_ASSESSMENT`
- `OVULATION_ASSESSMENT`
- `PELVIC_ULTRASOUND`
- `TUBAL_PATENCY_ASSESSMENT`
- `SEMEN_ANALYSIS`

Edges link investigations to targets:

- `E025`: prolactin measurement to hyperprolactinemia.
- `E032` / `E033`: thyroid assessment to thyroid dysfunction/TSH.
- `E018` / `E021`: androgen assessment.
- `E039`: ovarian reserve assessment.
- `E046`: ovulation assessment.
- `E041` / `E047`: tubal patency assessment.
- `E042` / `E049`: semen analysis.
- `E043`: pelvic ultrasound to endometriosis work-up.

The graph does not contain a complete priority, cost, timing or invasiveness table.

### Available Options

1. Arbitrary ranking by cost/invasiveness.
2. Rank investigations that would match more graph relationships.
3. Present graph-linked missing investigations as parallel suggestions without ordering.
4. Use source-provided investigation sequence only, requiring detailed structured policy data.

### Recommended First-Version Approach

Use option 3 as the safe default, with explainable grouping only:

- `DISTINGUISHING_ASSESSMENT`: graph-linked to competing candidate statuses.
- `CRITERIA_ASSESSMENT`: needed to evaluate explicit graph criteria.
- `CAUSE_ASSESSMENT`: needed to investigate a graph-linked possible cause.
- `BASELINE_ASSESSMENT`: needed for a standard exclusion represented in the graph.

If ordering is required by the task, use stable graph-derived criteria:

1. Investigations directly linked to currently positive and relevant graph findings.
2. Investigations that could satisfy missing criteria for a relevant candidate.
3. Investigations needed to exclude/assess standard differential domains.

Do not convert this into numeric weights or cost multipliers.

Each action must explain:

- target node(s),
- edge ID(s),
- evidence locator,
- missing patient state,
- timing/assay context that is present in graph text,
- whether it is a parallel or sequential consideration,
- uncertainty and out-of-depth limitations.

### Graph-Supported Limitations

The graph contains some timing and context descriptions:

- FSH cycle-day context for POI in `E036`.
- Ovulation assessment methods and timing in `E002`.
- Thyroid symptoms trigger thyroid assessment in `E032`.
- Pelvic imaging limitations in `E043`.
- Tubal patency method and risk context in `E041`.

It does not provide a complete comparative cost or surgical recommendation model.

### Consequences

- Engine: missing-edge targets become action candidates.
- Frontend: parallel actions and reasons are visible.
- Backend: action objects include graph links and evidence.
- Validation: no action may be suggested without an investigation edge or graph-supported context.

### Risks

Cost, invasiveness and timing can only be included where the graph or a future approved source-policy catalog provides them. The app must not infer surgery or test timing from anatomy alone.

### Approval

**Approval required** for whether first-version next actions are ordered or parallel-only and for any application-level ranking labels.

## Cross-Cutting Approval Summary

The following are technically derived or recommended and can proceed into specification work only after the listed approval:

| Decision | Recommended Resolution | User Approval Status |
|---|---|---|
| Complete graph | Use all 50 nodes and 54 edges unchanged | Approved project decision; confirm as deviation in decision register |
| Generic graph traversal | Use node/edge/relationship/evidence contracts | Technical recommendation; condition and logical semantics require approval |
| Input catalog | Separate application catalog, graph unchanged | Requires approval |
| Couple model | Separate female, male and couple assessments | Requires approval |
| Lab model | Clinic value/unit/range plus context; no invented thresholds | Requires approval for unit conversions and structured threshold extraction |
| Clinical state enum | Six-state enum plus lab range state | Technical safety recommendation; negative semantics require approval |
| Candidate ranking | Graph-derived status categories, not probabilities or edge counts | Requires approval |
| Evidence strength | Keep separate from case support | Requires approval |
| Next actions | Graph-linked, parallel or explicitly grouped missing assessments | Requires approval for final grouping/order |
