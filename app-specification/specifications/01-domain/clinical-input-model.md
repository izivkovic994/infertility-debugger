# Clinical Input Model

**Status: Approved**

**Amended on 2026-12-24** by the Project Owner: Section 13.2 (own records and related results) and Section 13.3 (question scope). Implemented with TASK-041 to TASK-049, except the question scope, which still needs a decision; see the [amendment record](../02-reasoning-engine/next-step-prioritization.md#16-amendment-of-2026-12-24-investigation-status-and-result-presentation).

**Amended on 2026-12-26** by the Project Owner: recorded classifications, range comparison, related results and the mapping of hirsutism (Sections 3.2, 6.1, 6.2, 6.5, 13.1 and 13.2). Implemented with TASK-058 to TASK-068; see the [amendment record](../02-reasoning-engine/reference-range-and-next-step-amendment.md).

> **Amended on 2026-12-26** by the Project Owner: guided doctor input, TASK-069. The [amendment](guided-input-amendment.md) changes Sections 3.2, 6.1, 6.2, 6.5, 6.6 and 8, and CIN-017 and CIN-019. It governs where the text below differs.

## 1. Purpose and scope

This specification defines the conceptual representation of clinical information a doctor supplies for an infertility case. A consistent input model is necessary so that a reported observation, a laboratory result, an investigation, an unknown value and a reasoning-engine interpretation are not confused with one another.

An input may be linked to one or more graph concepts only where a defensible mapping is established. The graph remains unchanged and is not an input form schema. This document does not prescribe a database schema, API payload, Java class, Angular control, graph-evaluation behavior, complete partner/couple case model, or search interaction.

## 2. Source and decision labels

- **Established requirement** — required by the approved Constitution, approved project requirements, or assignment.
- **Graph fact** — directly represented in the current authoritative graph; it does not by itself approve a user-interface mapping.
- **Proposed model** — a conceptual approach for review; it is not an approved product decision.
- **Unresolved** — the source materials do not establish the answer. Later specifications must not silently decide it.

The relevant authorities are the assignment, approved Constitution, approved `project-requirements.md`, and graph contract. Archived analysis is historical only. It informed the questions recorded below, but its recommendations are not treated as approvals.

## 3. Clinical information categories

### 3.1 Information to be accepted

The assignment explicitly requires entry or loading of couple history, examination findings, hormone results, imaging and semen-analysis information. It also supplies seven incomplete vignettes with age, trying duration, menstrual history, symptoms, exercise/weight context, prior reproductive history, investigation methods and findings. Those categories are in scope.

The following conceptual categories are required:

| Category | Examples present in assignment or graph | Input versus interpretation |
|---|---|---|
| Reported symptoms and complaints | Menstrual history; dysmenorrhea (`DYSMENORRHEA`); deep dyspareunia (`DEEP_DYSPAREUNIA`); galactorrhea (`GALACTORRHEA`); acne and excess hair growth in a vignette | The doctor records what was reported or observed. A graph feature or candidate is not inferred merely because a detail was entered. |
| Reproductive and medical history | Trying duration, cycle pattern/duration, prior chlamydia treatment and ectopic pregnancy | Record as history with subject and time context where supplied. Chlamydia and ectopic history map to separate risk-history nodes (D-033); neither is proof of tubal damage or obstruction. |
| Examination findings | The assignment explicitly includes examination information; the graph's `CLINICAL_HYPERANDROGENISM` description distinguishes hirsutism and acne details | Record examination observations separately from a derived/clinical feature. The exact feature mapping is unresolved. |
| Laboratory measurements/results | LH, FSH, estradiol, AMH, prolactin, TSH and testosterone | Record the result as reported, with unit and laboratory reference range when available. A derived abnormality or diagnostic implication is not a raw measurement. |
| Imaging and investigation results | Pelvic ultrasound, tubal-patency assessment, ovulation assessment and semen analysis | Record test/method and its reported result distinctly. The investigation node is not itself a result. |
| Relevant weight and activity context | BMI/weight history (`BODY_WEIGHT_CONTEXT`); diet and exercise/training context (`ENERGY_AVAILABILITY_CONTEXT`) | Record reported measurements/history without equating BMI or exercise alone with the internal mechanism `ENERGY_IMBALANCE`. |
| Investigation and collection context | Test method, cycle day and measurement/assessment date when supplied or relevant | Preserve relevant context rather than silently dropping it. No detailed temporal schema is defined here. |

This specification does not establish a general requirement to record previous diagnoses or treatments. The assignment includes treatment history for chlamydia and prior test results; other prior diagnoses or treatments need an approved scope and mapping before they are represented as reasoning inputs. A doctor-entered prior diagnosis, if later supported, must remain distinct from a candidate generated by the engine.

### 3.2 Direct inputs versus derived or internal concepts

The graph has seven node types: `finding`, `hormone`, `investigation`, `diagnosis`, `condition`, `physiology` and `anatomy`. Node type alone does not determine whether a doctor may enter a concept.

The following table distinguishes graph-supported input associations from concepts that are not direct raw observations. It is not a complete approved entry catalog.

| Input association | Graph concepts and relevant facts | Status / boundary |
|---|---|---|
| Reported observations | `MENSTRUAL_PATTERN` is explicitly an observation category; `DYSMENORRHEA`, `DEEP_DYSPAREUNIA` and `GALACTORRHEA` are represented as findings. | Strong graph-supported input candidates. Preserve the observed detail rather than collapsing distinct menstrual patterns or symptoms. |
| Imaging/structural observations | `POLYCYSTIC_OVARIAN_MORPHOLOGY` is an imaging finding distinct from PCOS; `UTERINE_STRUCTURAL_FINDING` is a structural observation category. | Strong graph-supported result/finding candidates. The graph explicitly does not imply causation from a structural lesion. |
| Patient context | `BODY_WEIGHT_CONTEXT` covers BMI and weight history; `ENERGY_AVAILABILITY_CONTEXT` covers reported diet and exercise/training load. | Graph-supported context categories. Keep them distinct from the physiology node `ENERGY_IMBALANCE`. |
| Laboratory analytes | `LH`, `FSH`, `ESTRADIOL`, `AMH`, `PROLACTIN`, `TSH` and `TESTOSTERONE` are hormone nodes with descriptions identifying their analyte roles. | Direct reported-result candidates. `GNRH` is a signalling concept in the graph, not an assignment-specified patient measurement. |
| Investigations | `THYROID_FUNCTION_ASSESSMENT`, `PROLACTIN_MEASUREMENT`, `ANDROGEN_ASSESSMENT`, `OVARIAN_RESERVE_ASSESSMENT`, `OVULATION_ASSESSMENT`, `PELVIC_ULTRASOUND`, `TUBAL_PATENCY_ASSESSMENT`, `SEMEN_ANALYSIS`, `GONADOTROPIN_MEASUREMENT` and `HYDROXYPROGESTERONE_MEASUREMENT`. | May identify an investigation performed or considered; method and result remain separate input data. Exact result mapping is unresolved. |
| Clinical/biochemical features | `CLINICAL_HYPERANDROGENISM` is a feature whose description keeps hirsutism and acne distinct; `BIOCHEMICAL_HYPERANDROGENISM` is lab-derived; `TUBAL_OCCLUSION_FINDING` and `ABNORMAL_SEMEN_FINDING` are results classified by the doctor, distinct from the investigation and from a cause; `OVULATORY_DYSFUNCTION` is a diagnostic/evaluation finding distinct from menstrual pattern and ovulation. | Do not treat these as raw measurements. Menstrual history has no direct mapping to `OVULATORY_DYSFUNCTION`; only the explicit E001 graph condition and derivation contract may produce its intermediate result. Other entry/derivation rules remain unapproved. |
| Internal concepts | Anatomy nodes (`HYPOTHALAMUS`, `PITUITARY_GLAND`); physiology nodes (`OVARIAN_FUNCTION`, `OVULATION`, `ENERGY_IMBALANCE`, `HPA_AXIS_ACTIVATION`); and mechanism/signalling concept `GNRH`. | Not established as direct doctor-entry concepts. They may appear as graph reasoning concepts only after approved interpretation. |
| Candidate conditions/diagnoses | The graph's `condition` and `diagnosis` nodes, including `PCOS`, `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` and `PREMATURE_OVARIAN_INSUFFICIENCY`. | Candidate outputs must not be presented as patient-entered facts. Whether documented pre-existing diagnoses can be separately entered is unresolved. |

Some assignment information has no dedicated node: age, trying duration, pregnancy-test result, acne, progesterone, antral follicle count, and some test methods. BMI is covered by the broader `BODY_WEIGHT_CONTEXT` concept, but that node does not define a numeric input schema. The assignment requires its case details to be represented where supplied, but their exact graph mapping is not established by the presence of nearby concepts or prose.

## 4. Input-to-graph concept mapping

### 4.1 Mapping requirements

An input-to-graph association is an application-level link between a recorded clinical fact and one or more graph identifiers. It must not rewrite a graph node, merge distinct concepts, or assert more than the input actually says.

The approved direct mapping for structured menstrual history is `history.menstrual_pattern` to `MENSTRUAL_PATTERN`. No direct mapping from this input to `OVULATORY_DYSFUNCTION` is permitted. Any derived concept must follow the separately approved graph condition and derivation contract; the original clinical input remains unchanged.

Examples of distinctions that must be preserved:

- A testosterone measurement (`TESTOSTERONE`) is not itself the graph's lab-derived feature `BIOCHEMICAL_HYPERANDROGENISM`.
- The morphology finding `POLYCYSTIC_OVARIAN_MORPHOLOGY` is not the diagnosis `PCOS`.
- `MENSTRUAL_PATTERN` is not the physiology concept `OVULATION` or the separate finding `OVULATORY_DYSFUNCTION`.
- Exercise/weight observations are not the mechanism `ENERGY_IMBALANCE`.
- Recording an investigation does not assert a normal or abnormal result.

One input may be relevant to multiple graph concepts, and a graph concept may have several distinct input forms, but the exact mapping must be explicit and approved before it is used for reasoning. For example, an investigation result may have a method, a measured analyte and a reported finding; these are related but not interchangeable records.

### 4.2 Unmapped information

If no approved mapping exists, the application must not silently attach the information to a merely similar node, infer a graph relationship, or use it to create a diagnostic conclusion. The input must be identified as unmapped or unsupported and its original meaning preserved for the doctor. Whether and how such information is retained beyond the active case is a separate data-handling decision.

### 4.3 Mapping status

The graph's node descriptions and edge descriptions provide useful distinctions but do not define a complete input catalog, field vocabulary or entry policy. The exact list of searchable entries, value controls, fields, allowed states, partner scope and input-to-node/edge mapping therefore remains unresolved for `frontend-workflows-input-and-results.md` and the reasoning specifications. Raw graph nodes must not automatically be exposed as doctor-enterable concepts.

## 5. Information states

Each clinical input must preserve its information state independently of any graph evaluation or diagnostic label. The following conceptual distinctions are required by the approved project requirements and Constitution:

| State | Meaning for the recorded input |
|---|---|
| **Positive** | An explicitly recorded present finding or positive result. |
| **Negative** | An explicitly recorded absent finding or negative result. It is not inferred from silence. |
| **Unknown** | The information was explicitly recorded as unknown or uncertain. |
| **Missing / not recorded** | No value or state was supplied for the input. This is the absence of a record, not an explicit unknown or negative. `NOT_RECORDED` is the project-requirements term for this state. |
| **Not assessed** | The relevant examination or investigation has not been performed or reported as assessed. |
| **Not applicable** | The input does not apply to the person or context. |

These are information states, not diagnoses, laboratory interpretations or graph-condition outcomes. An absent field must not be silently converted to `UNKNOWN`, `NEGATIVE`, normal, or not applicable; where no input record exists, the application must preserve the absence as missing/not recorded. An explicitly recorded unknown, a not-performed investigation and a non-applicable field must remain distinguishable.

The application must preserve an explicitly positive or negative report with its source and context where available. How each state satisfies an edge condition, contributes to a candidate, or influences a next step is outside this specification and belongs in `graph-evaluation-semantics.md`.

## 6. Input value representation

### 6.1 General values

Clinical inputs may require:

- A categorical or explicit positive/negative observation.
- A numeric measurement with the originally reported precision.
- A laboratory result, which may be numeric or categorical as reported.
- A date, duration, cycle-day or other time context when supplied and relevant.
- A method/result pair for an investigation.
- A note or detail needed to preserve the original reported meaning.

The graph and assignment do not establish a universal value vocabulary or serialization format. A value must remain distinct from its information state, graph mapping, provenance and interpretation.

#### Structured menstrual history

For the approved menstrual-history mapping, preserve one original `history.menstrual_pattern` input with a structured value containing the originally reported menstrual details and an optional string `classification`; E001 selects that field at `/classification`. The classification is explicitly recorded by a clinician; the application must not classify raw cycle measurements, durations, or free text.

The recognized `classification` vocabulary is `OLIGOMENORRHEA`, `AMENORRHEA`, `REGULAR`, `IRREGULAR`, and `OTHER_OR_AMBIGUOUS`. `IRREGULAR` does not establish ovulatory dysfunction by itself. Its authoritative machine-readable definition is the Clinical Input Model-owned registry at `infertility-debugger-backend/src/main/resources/clinical-inputs/clinical-input-value-vocabularies-v1.json`, keyed by (`inputKey`, `valuePath`). The registry is not a request schema and must not reject unknown input strings: unknown strings remain preservable and reportable as `UNSUPPORTED`. An absent classification is not another category.

`POSITIVE` means the recorded observation against `MENSTRUAL_PATTERN`; it does not mean ovulatory dysfunction or mere record existence. A regular observation may be `POSITIVE` while an E001 evaluation remains indeterminate. Preserve conflicting records separately without implicit precedence. Preserve the original reported details and component-level `classificationProvenance` and timing when they differ from general input provenance.

### 6.2 Laboratory measurements

For each supplied laboratory result, preserve the reported result and, when provided, its analyte, unit and laboratory reference range. The assignment requires values and units and says results are judged against the clinic's reference range. The graph includes analyte nodes but no general reference-range table.

Requirements:

- Preserve the original value and unit; do not silently convert units, round away reported precision, or replace the original value.
- Preserve the laboratory's reference range and its reported unit/context when available.
- Distinguish “reference range not supplied/unavailable” from “within range.” Do not infer normality or abnormality from a missing range.
- Preserve categorical results such as a laboratory-reported status when the source provides no numeric result; do not fabricate a numeric value.
- Do not invent universal units, reference ranges, thresholds, or diagnostic interpretations.
- A number may be compared only with the reference range entered from its own report, under the [amendment record](../02-reasoning-engine/reference-range-and-next-step-amendment.md#2-reference-range-comparison). The comparison is not part of the input and never changes it.
- If a unit or range is missing or inconsistent, retain the supplied information and identify the input as incomplete or inconsistent rather than guessing or silently correcting it.
- If a future approved conversion is permitted, retain the original value and unit alongside the converted representation and make the conversion traceable. No conversion catalog is approved here.

The assignment vignettes report qualitative terms such as low, raised, normal or a value described relative to age; the structured vignette file referenced by the assignment was not found in the inspected project tree. The model must preserve the information actually supplied and must not invent missing numeric values, units or ranges.

### 6.3 Dates and other context

Collection date/time, cycle day, symptom duration, measurement context, assay, specimen or investigation method may be relevant where supplied. Preserve such context when present; this specification does not require collecting personal identifiers or define exact date/time formats. Whether particular context is mandatory for each input belongs in the relevant domain mapping.

### 6.4 Vocabulary registry versioning

The Clinical Input Model owns recognized input vocabularies through machine-readable field definitions keyed by (`inputKey`, `valuePath`), including the expected value type, vocabulary identifier and recognized values. The corresponding registry and structural schema are versioned independently using Semantic Versioning: MAJOR for incompatible semantic or structural changes, MINOR for backward-compatible additions, and PATCH for backward-compatible corrections that do not change the contract or interpretation. These recognized values do not replace condition-specific qualifying values authored by the graph.

### 6.5 Recorded classification of a result

The LH, FSH, estradiol, AMH, prolactin, testosterone and TSH results accept an object value with `reportedDetails` (the number as entered), an optional number `reportedValue` for the range comparison, an optional `comparator`, and an optional string `classification`: `LOW`, `NORMAL` or `RAISED`. The registry owns this vocabulary (version `1.4.0`).

The classification records how the laboratory or the doctor described the result. The application shall not derive it from a number, a unit, a reference range or free text. Without a classification, a condition may use the range comparison, which is returned as such and never stored as a classification. If neither exists, the result stays usable as a record, but a relationship that needs the classification remains `INDETERMINATE`. The API rejects any other string (guided-input amendment, Section 7). A classification is not a diagnosis.

A prolactin result maps to `PROLACTIN`. Hyperprolactinemia is considered only through the condition on E068.

Three other records accept an optional `classification` with the same object form. The doctor chooses it, and report text is never interpreted.

| Record | Values |
|---|---|
| `investigation.tubal_patency_assessment` | `OPEN`, `ONE_SIDE_BLOCKED`, `BOTH_SIDES_BLOCKED`, `UNCLEAR` |
| `investigation.semen_analysis` | `WITHIN_WHO_REFERENCE`, `OUTSIDE_WHO_REFERENCE`, `UNCLEAR` |
| `imaging.uterine_structural_report` | `AFFECTS_CAVITY`, `DOES_NOT_AFFECT_CAVITY`, `UNCLEAR` |

A tubal result also maps to `TUBAL_OCCLUSION_FINDING` only when recorded as blocked on one or both sides, and a semen result to `ABNORMAL_SEMEN_FINDING` only when recorded as outside the WHO reference (mapping catalog, `targetConditions`). `UNCLEAR` and `OTHER_OR_AMBIGUOUS` are listed as `inconclusiveValues` (Graph Evaluation Semantics Section 6.2).

### 6.6 Required age

Approved by the Project Owner on 2026-12-26. The age is stored per person, as `person.age` with the subject `PARTNER_ONE` or `PARTNER_TWO`. There is no age of the couple or the case.

| Person | Age |
|---|---|
| Partner one (Female partner) | **Required.** The only rule that depends on an age, the PCOS criterion, applies to this partner (eligibility policy, LG006) |
| Partner two (Male partner) | Offered, not required. No rule uses it, and no vignette states it |

If a later approved rule for partner two depends on an age, the age becomes required for that partner too.

A **usable age** is one record with the state `POSITIVE` and a single number greater than 0, in years. The unit is "years" or not given. Text, a range, a date of birth, Unknown and an age recorded for another subject or without a subject are not usable. The application does not judge whether an age is plausible.

An assessment without a usable age of partner one is refused. The missing age is named and never replaced by a default. The reasoning engine keeps its own check, so a case that reaches it in another way is not treated as an adult case (GES-054).

## 7. Provenance and context

### Essential conceptual provenance

An input must retain enough provenance to distinguish its origin category where known, such as:

- patient-reported history or symptom;
- clinician-observed examination finding;
- laboratory-reported measurement/result;
- imaging-reported finding; or
- result of another named investigation.

This distinction follows the assignment's separate history, examination, hormone, imaging and semen-analysis inputs. It prevents a patient report, a clinician observation and a test result from being treated as interchangeable.

### Optional context and unresolved requirements

Dates, cycle/timing context, assay/method, source document and supporting notes should be retained when supplied and relevant. The exact minimum metadata, responsibility for recording the source, reliability representation, and whether free text is allowed require review in later specifications. The model must not introduce a reliability score or other clinical interpretation without an approved basis.

Only information needed for the approved case purpose should be collected. Names, contact details or other personal identifiers are not required by the assignment and are not introduced by this specification.

## 8. Input validation and consistency

Input validation protects the integrity of what was recorded; it does not decide clinical significance.

1. Validate that a value can be represented in its declared conceptual category. Malformed numeric input must be reported as invalid rather than silently coerced.
2. Do not apply invented medical plausibility limits. A technically parseable value outside an expected clinical range is not automatically rejected as medically impossible.
3. If a measurement requires a unit and none is provided, retain it as incomplete; do not assume a unit.
4. If laboratory value, unit or reference-range context is missing, preserve the supplied portions and identify what is missing. Do not substitute a normal range.
5. If the reported value and range have incompatible or unclear units, flag the inconsistency; do not convert or compare them silently.
6. Preserve repeated measurements as distinct when their time, context or provenance differs. Do not overwrite an earlier result without explicit user action.
7. When two records conflict, preserve both with their available source and timing and make the conflict visible. Do not choose one as true by an unapproved precedence rule.
8. Unsupported or unmapped concepts must be identified and must not be silently reinterpreted as a graph concept. Unknown strings in a registered categorical field must remain preserved and reportable as unsupported; submitted values are not rejected by an enum restriction.
9. Validation failure or uncertainty must not destroy or silently alter the originally supplied information.
10. Technical validation must remain separate from judgments such as whether a symptom is diagnostically sufficient, a laboratory value is clinically abnormal, or a cause is supported.

## 9. Subject attribution

Each input must retain whether it pertains to the female partner, male partner or couple, consistent with `REQ-003`. This specification defines only the attribution requirement; it does not define the complete case lifecycle, partner entities or patient schema.

Partner attribution must not be inferred solely from a graph node's type or label. For example, semen-analysis information belongs to the partner who provided the specimen, and a couple-level trying duration is not a finding of either partner individually. If subject attribution is absent or ambiguous, retain it as unknown/unresolved and do not assign it to a partner by default.

Detailed person and case representation is deferred to `patient-and-couple-case-model.md`.

## 10. Relationship to the reasoning engine

The input model supplies consistently represented clinical information, its explicit information state, available context/provenance, subject attribution and any approved graph mapping. The reasoning engine may consume the mapped information, but this model:

- does not determine or confirm a diagnosis;
- does not convert an input into a graph-derived feature without an approved rule;
- does not add disease-specific criteria or thresholds;
- does not decide how positive, negative, unknown, missing, not-assessed or not-applicable states affect edges;
- does not traverse edges, evaluate conditions or logical groups, rank diagnoses, or prioritize investigations.

Those behaviors belong in `graph-evaluation-semantics.md`, `differential-ranking.md` and `next-step-prioritization.md`.

## 11. Functional requirements

| ID | Requirement | Source and trace |
|---|---|---|
| CIN-001 | The input model shall represent the assignment-required history, examination, laboratory, imaging and semen-analysis information as distinct input categories. | Assignment, Scenario and Part 2 item 2; `REQ-002` |
| CIN-002 | The input model shall distinguish reported symptoms/complaints, history, examination findings, laboratory results, investigation results and contextual information where those categories are present. | Assignment vignettes and Scenario; graph finding, hormone and investigation types |
| CIN-003 | Each input shall retain its subject attribution as female partner, male partner or couple where the subject is known; ambiguous attribution shall not be assigned by default. | Assignment, Scenario and vignettes; Constitution Article IV; `REQ-003` |
| CIN-004 | An input shall retain an explicit positive or negative state only when that state is supplied; neither state shall be inferred from an absent entry. | Constitution Article IV; `REQ-004`–`REQ-005`; assignment Patient vignettes |
| CIN-005 | The input model shall distinguish explicit unknown, missing/not recorded, not assessed and not applicable information. | Constitution Article IV; `REQ-004`–`REQ-005` |
| CIN-006 | A missing input, unknown state or unassessed investigation shall not be recorded as normal or negative. | Constitution Article IV; `REQ-004`–`REQ-005`; assignment Patient vignettes |
| CIN-007 | Each graph mapping shall reference an existing graph identifier and shall not merge or alter distinct graph concepts. | Knowledge graph contract; `REQ-007`–`REQ-008` |
| CIN-008 | The input model shall distinguish raw observations and measurements from derived graph findings, mechanisms, investigation concepts and candidate diagnoses. | Graph node types and descriptions; Constitution Articles II–III; `REQ-008` |
| CIN-009 | Information without an approved graph mapping shall be identified as unmapped/unsupported and shall not be silently mapped or used as graph-supported reasoning. | Constitution Articles II–III; graph contract; `REQ-008` and `REQ-010` |
| CIN-010 | For each laboratory result, the input model shall preserve the reported value and unit and the laboratory reference range when supplied. | Assignment, Part 2 item 2 and vignette description; `REQ-006` |
| CIN-011 | The input model shall preserve the original numerical precision and unit and shall not silently convert, round or discard the reported measurement. | `REQ-006`; Constitution Article IV |
| CIN-012 | An unavailable reference range shall remain distinct from a result documented as within range; no range or normality shall be invented. | Assignment, Part 2 item 2; Constitution Articles II and IV; `REQ-006` |
| CIN-013 | The input model shall preserve available dates, cycle/timing context, method and result provenance when supplied and relevant to interpreting the recorded input. | Assignment, Scenario and vignettes; graph descriptions for investigation context |
| CIN-014 | Input validation shall report malformed or incomplete technical data without silently changing or discarding the original supplied information. | Constitution Article IV; `REQ-006`; graph contract integrity boundary |
| CIN-015 | Missing measurement units, missing reference ranges, or inconsistent value/range units shall be identified as incomplete or inconsistent and shall not be guessed or silently compared. If a comparison with the range is not possible, the reason shall be shown. | Assignment, Part 2 item 2; `REQ-006` |
| CIN-016 | Repeated measurements with distinct dates, methods or sources shall remain distinguishable, and conflicting inputs shall not be silently resolved. | Assignment's time-sensitive context; Constitution Article IV |
| CIN-017 | Technical validation shall not apply invented clinical thresholds or determine diagnostic sufficiency. The comparison of a number with the range entered from its report is not such a threshold. | Constitution Articles II–IV; `REQ-008` and `REQ-015` |
| CIN-018 | The input model shall collect no personal identifiers unless a separate approved requirement establishes their need. | Constitution Article VI |
| CIN-019 | Structured menstrual history shall preserve the clinician-recorded classification, original details, information state, subject, provenance and timing; the application shall not classify raw measurements, durations or free text. | Owner-approved E001 change package; `history.menstrual_pattern` mapping |
| CIN-020 | The Clinical Input Model shall own the recognized vocabularies of all recorded classifications in a machine-readable registry keyed by (`inputKey`, `valuePath`); unknown strings remain preservable and reportable as unsupported. | Owner-approved vocabulary-registry clarification |
| CIN-021 | A menstrual-history input maps directly only to `MENSTRUAL_PATTERN`, never directly to `OVULATORY_DYSFUNCTION`. | Owner-approved TASK-010 mapping and E001 change package |
| CIN-022 | A result in an investigation's own record may be evidence that the investigation was performed, under Section 13.2. The recorded performance answer shall stay as given. | Project Owner decision, 2026-12-24 |
| CIN-023 | A result recorded under another input shall be shown as related only under an approved association. It shall not establish that the investigation was performed, and it shall not create or change an investigation record. | Project Owner decision, 2026-12-24; TASK-020, A5 |
| CIN-024 | Whether an investigation addressed a question shall never be derived from a record or result. Recording it needs a separately approved input. | Project Owner decision, 2026-12-24; Section 13.3 |
| CIN-025 | An assessment shall require exactly one usable age of partner one, as Section 6.6 defines. An age shall stay with its person and shall never be taken from the other partner, the couple or an unresolved record. | Project Owner decision, 2026-12-26 |

## 12. Acceptance criteria

The clinical input model is acceptable when the following behaviors can be verified:

1. A recorded positive finding and an explicitly negative finding remain distinguishable, and an omitted finding is not rendered as negative or normal. **(CIN-004, CIN-006)**
2. An explicitly unknown item, an absent/not-recorded item, an unperformed assessment and a not-applicable item can each be represented and displayed distinctly. **(CIN-005, CIN-006)**
3. A numeric laboratory result retains the value as reported, its original unit and precision, and the supplied reference range; no unit conversion or rounding occurs silently. **(CIN-010, CIN-011)**
4. A laboratory result without a reference range is reported as having no range available, not as within range or normal. **(CIN-012, CIN-015)**
5. A result missing a required unit, or with a value/range unit inconsistency, is preserved and flagged as incomplete/inconsistent rather than assigned a guessed unit or interpretation. **(CIN-014, CIN-015)**
6. Two measurements of the same analyte with distinct collection contexts remain separately identifiable; conflicting results are both retained and flagged rather than silently overwritten or selected. **(CIN-016)**
7. Inputs attributed to the female partner, male partner and couple remain distinct, and an input with ambiguous subject attribution is not assigned to a partner automatically. **(CIN-003)**
8. An input linked to a graph concept preserves the graph identifier and does not collapse an analyte, finding, investigation or diagnosis into another category. **(CIN-007, CIN-008)**
9. An unsupported concept is explicitly identifiable as unmapped; it is not silently attached to a nearby graph node or presented as graph-supported reasoning. **(CIN-009)**
10. A malformed numeric value is reported as a technical validation issue, while a technically valid value outside an arbitrary clinical range is not rejected as medically impossible without an approved rule. **(CIN-014, CIN-017)**
11. The recorded inputs distinguish an investigation being performed from its method and reported result. **(CIN-001, CIN-002)**
12. No input or validation outcome creates a diagnosis or clinical threshold that is not supported by an approved mapping and the graph. **(CIN-008, CIN-017)**
13. A regular menstrual-pattern observation can be explicitly `POSITIVE` without being interpreted as ovulatory dysfunction; an absent classification is not a category, and conflicting records remain separate. **(CIN-019, CIN-020)**
14. A tubal patency assessment with a result and unanswered performance has the derived status Performed, and its performance answer stays unanswered. With performance recorded as unknown, the same result does not give Performed. **(CIN-022)**
15. An AMH result creates no ovarian reserve assessment record and does not show that one was performed. It is listed as related to that assessment for the same partner only. **(CIN-023)**
16. No record, result or text produces a statement about which question an investigation addressed. **(CIN-024)**

These are model-level acceptance criteria. Specific UI workflows, payload formats and evaluation effects belong in dependent specifications.

## 13. Traceability, proposals and unresolved decisions

### 13.1 TASK-015 approved investigation lifecycle and discovery boundary

An optional `investigationLifecycle` object may be associated with a ClinicalInput. Its optional fields are `applicability` (`APPLICABLE`, `KNOWN_NOT_APPLICABLE`, `UNKNOWN`), `performance` (`PERFORMED`, `NOT_PERFORMED`, `UNKNOWN`), `resultAvailability` (`AVAILABLE`, `REPORT_UNAVAILABLE`, `NO_RESULT_RECORD`, `UNKNOWN`), and `performedAt`. Omission means no assertion was supplied; `UNKNOWN` means the dimension was assessed and remains unknown; `KNOWN_NOT_APPLICABLE` means inapplicability was established. These meanings are distinct.

Validation shall reject contradictory combinations. `NOT_PERFORMED` cannot coexist with `AVAILABLE`, `REPORT_UNAVAILABLE`, or `UNKNOWN` result availability; it may coexist with `NO_RESULT_RECORD`, or availability may be omitted. `PERFORMED` may coexist with any result-availability value. `REPORT_UNAVAILABLE` requires `PERFORMED` and means a report is known to exist but cannot be accessed. `NO_RESULT_RECORD` means no result record is present in the submitted case and does not imply non-performance. `AVAILABLE` requires an actual associated result record. `KNOWN_NOT_APPLICABLE` cannot coexist with `PERFORMED`, `AVAILABLE`, or `REPORT_UNAVAILABLE`. For investigation records, ClinicalInput.state `NOT_APPLICABLE` requires lifecycle applicability `KNOWN_NOT_APPLICABLE`; that applicability cannot carry a result record or positive, negative, or unknown clinical result state. Unlisted or contradictory combinations fail validation and are not normalized.

Preserve original result values, units, precision, reference ranges, methodology, timing, and provenance. `performedAt` identifies investigation performance time; source-record recording time remains provenance and is not duplicated. Reuse an existing timestamp only when it represents the same event. No clinical `INCONCLUSIVE` state is introduced.

The V1 investigation mapping catalog is `investigation-target-mappings-v1.json`. Catalogue inclusion, discovery authorization, subject applicability authorization, and result interpretation authorization are independent. Patient-specific discovery requires all three discovery-side authorizations approved, actual case applicability established, conditional requirements satisfied, and no conflicting TASK-011 restriction. Interpretation authorization remains independent; all 13 result interpretations are blocked. Findings from a tubal or semen result come only from the doctor's classification (Section 6.5). Discovery never derives target outcomes. E042 uses the actual semen specimen provider. Partner One/Partner Two remain neutral; no default couple attribution or cross-partner inference is allowed. 17-hydroxyprogesterone is a separate investigation with its own condition (E069).

This TASK-015 amendment is accepted by the Project Owner; the base specification approval history is retained.

### 13.2 Own records and related results (added 2026-12-24)

Two kinds of recorded result are different evidence.

| | Result in the investigation's own record | Related result recorded elsewhere |
|---|---|---|
| Example | "Tubes open" in a tubal patency assessment | An AMH result, for an ovarian reserve assessment |
| Shows that the investigation was performed | Yes, if the performance question is unanswered | No |
| Shows that the complete investigation was done, or that a question was assessed | No | No |
| Changes the recorded answers | No | No |

**Own record.** The performance answer decides when it was given: performed, not performed, or unknown. An explicit unknown stays unknown, even with a value. Only when the question is unanswered does one of these count as evidence that the investigation was performed: a `value`, the state `POSITIVE` or `NEGATIVE`, the availability `AVAILABLE`, or a `performedAt` time. The evidence affects only the derived status (Next-Step Prioritization Section 3.1). The answer stays unanswered in the case, the response and the interface. The Section 13.1 validation is unchanged.

**What counts as a recorded result.** A result is recorded with an investigation when the investigation's own record has a `value`, the state `POSITIVE` or `NEGATIVE`, or the availability `AVAILABLE`. A `performedAt` time is evidence of performance but not a result. This definition says only that a result was recorded. It gives `POSITIVE` and `NEGATIVE` no medical meaning, and their meaning for reported results stays unresolved. A performed investigation without a recorded result is still performed.

**Related result.** A result is related only under one of these approved associations. It counts only with a value or the state `POSITIVE` or `NEGATIVE`, and only for the partner it was recorded for.

| Result input | Investigation | Basis | It does not show |
|---|---|---|---|
| `lab.prolactin_result` | `PROLACTIN_MEASUREMENT` | E025 | That the record of the measurement is complete |
| `imaging.pcom_report` | `PELVIC_ULTRASOUND` | E019 | That endometriosis or the uterus was assessed |
| `imaging.uterine_structural_report` | `PELVIC_ULTRASOUND` | E040 | That the ovaries or endometriosis were assessed |
| `lab.testosterone_result` | `ANDROGEN_ASSESSMENT` | E018; SRC-007, PDF p. 5 | That the complete androgen assessment was performed |
| `lab.amh_result` | `OVARIAN_RESERVE_ASSESSMENT` | E039; SRC-003, PDF p. 5 | That the complete ovarian reserve assessment was performed |
| `lab.tsh_result` | `THYROID_FUNCTION_ASSESSMENT` | E032 | Free T4, or that every thyroid condition is excluded |
| `lab.progesterone_result` | `OVULATION_ASSESSMENT` | E058; SRC-003, PDF p. 2 | That the sample was taken at the right time |
| `lab.fsh_result`, `lab.lh_result` | `GONADOTROPIN_MEASUREMENT` | E070 | The other of the two results |

`answers` states whether a result answers the question of that relationship (`COMPLETE`) or one part of it (`PART`). FSH and LH are parts; the others are complete. A result answers only the relationship it names.

A related result never creates or changes an investigation record, and an investigation record never creates or changes a result (TASK-020, A5). If the doctor knows that the investigation was performed, they record this in the investigation's own record.

**Context only.** A uterine report counts as a record of a pelvic ultrasound for the coverage of the basic work-up. This does not make it diagnostic evidence for a cause, and it does not satisfy a relationship to a cause. E040 is therefore an association for the record only: it opens no question, and the report answers no question about a cause.

**Catalog.** The associations belong in `investigation-target-mappings-v1.json` as a new required list, `resultAssociations`. Each entry holds `inputKey`, `investigationId`, `edgeId`, `sourceReferences` and `limitation`. Startup shall fail unless each input key exists in the mapping catalog; each edge exists, starts at the named investigation and has an entry in `entries` that is approved for discovery or, as for E040, is context only (relevance rule `NONE`); each source is registered; and no pair of input and investigation is repeated. The catalog is version 2.1.0 (2026-12-26).

### 13.3 Question scope of an investigation (added 2026-12-24)

Next-Step Prioritization Section 5.1 defines the meaning and rules. This section names the input it would need. **The input is not approved and shall not be implemented without a separate Project Owner decision.**

Proposed form, for that decision:

- An optional list `questionScope` in the `investigationLifecycle` of the investigation's own record. Each entry names one linked question (`targetId`) and an answer: `ADDRESSED`, `NOT_ADDRESSED` or `UNKNOWN`. A question without an entry is unanswered.
- It is offered only for investigations linked to more than one question. With graph 3.0.0 only pelvic ultrasound and ovulation assessment are linked to more than one question.
- `ADDRESSED` and `NOT_ADDRESSED` need a record that shows the investigation was performed. Other combinations are contradictory and need a new validation rule beside L1–L14.
- Nothing is preselected or suggested, also not from a related result.

The decision must settle: whether the field is added; whether it applies to both investigations or only to pelvic ultrasound; the validation rule; and the form question and its wording.

### Established requirements

- The doctor enters or loads incomplete couple information covering history, examination, hormones, imaging and semen analysis. **Assignment; `REQ-002`; CIN-001.**
- Each lab is to be represented as a clinic-reported value and unit, with interpretation against the laboratory range when available. **Assignment Part 2 item 2; `REQ-006`; CIN-010–CIN-012.**
- Positive, negative, unknown, missing/not-recorded, not-assessed and not-applicable states remain distinct; absence is not normal or negative. **Constitution Article IV; `REQ-004`–`REQ-006`; CIN-004–CIN-006.**
- The graph remains the sole medical-knowledge source, and generic input mapping must not add disease-specific rules. **Constitution Articles II–III; graph contract; `REQ-007`–`REQ-008`; CIN-007–CIN-009.**
- Inputs must retain female-partner, male-partner or couple attribution. **Approved project requirement `REQ-003`; CIN-003.**

### Graph facts used

- `MENSTRUAL_PATTERN`, `DYSMENORRHEA`, `DEEP_DYSPAREUNIA`, `GALACTORRHEA`, `BODY_WEIGHT_CONTEXT`, `ENERGY_AVAILABILITY_CONTEXT`, `POLYCYSTIC_OVARIAN_MORPHOLOGY` and `UTERINE_STRUCTURAL_FINDING` are `finding` nodes with descriptions identifying observation or context distinctions.
- `LH`, `FSH`, `ESTRADIOL`, `AMH`, `PROLACTIN`, `TSH`, `TESTOSTERONE` and `GNRH` are `hormone` nodes; their descriptions distinguish reported analytes from signalling concepts and derived findings.
- The ten `investigation` nodes represent assessment/test concepts. They are not themselves a patient's test result.
- `CLINICAL_HYPERANDROGENISM`, `BIOCHEMICAL_HYPERANDROGENISM`, `TUBAL_OCCLUSION_FINDING`, `ABNORMAL_SEMEN_FINDING` and `OVULATORY_DYSFUNCTION` are distinct finding nodes with descriptions that distinguish them from raw observations or analytes.
- `CHLAMYDIA_INFECTION_HISTORY` and `ECTOPIC_PREGNANCY_HISTORY` are separate risk-history findings; `E041` also names them as assessment context.
- Graph conditions `E052` and `E053` refer to fields `dysmenorrhea` and `deep_dyspareunia`; the graph contract does not define how those fields map to input records.

### Proposals requiring approval or further specification

- A separate application-level input catalog may be necessary because graph node type does not establish doctor-entry eligibility. Its fields, entries and owner remain undecided.
- Decided on 2026-12-26: recorded hirsutism maps to clinical hyperandrogenism and counts only through E014; raised prolactin counts through E068. Biochemical hyperandrogenism is derived through E022. For ovulatory dysfunction, the only approved derivation in this scope is the explicitly gated E001 result; direct input mapping remains prohibited.
- Exact mapping for age, trying duration, acne, pregnancy tests, progesterone, antral follicle count, and methods/results not represented by dedicated nodes remains undecided.
- The age has no graph node. Since 2026-12-26 `person.age` of the same partner decides whether the PCOS criteria for adults (from 18 years) or for adolescents apply (Graph Evaluation Semantics Section 7.2). It is not evidence for or against a cause. It is required for partner one (Section 6.6). The limit of 18 years is a project convention.
- Whether a clinician may enter a previously established diagnosis or treatment history, and how that must be distinguished from a generated candidate, remains undecided.
- Categorical value vocabularies other than those in Sections 6.1 and 6.5, reference-range representation, any unit conversion, and required laboratory context remain undecided.
- Minimum provenance fields, free-text support, conflict presentation, and data retention for unmapped input remain undecided.
- The assignment refers to a structured vignette file; it was not present in the inspected project tree. Source/availability of the structured input fixtures remains unresolved.

No recommendation in this section is an approval. The input catalog and specific graph mappings should be resolved in the relevant domain and frontend specifications before implementation.
