# Clinical Input-to-Graph Mapping Proposal

**Status: Proposal — not approved**

## 1. Purpose and boundary

This is the separate, traceable proposal requested for review. It does not approve any patient-specific mapping, define a complete input catalog, add clinical knowledge, or authorize implementation. The human-readable input labels below describe candidate facts; they are not approved API keys or serialized field names.

The distinction between **supported association**, **proposal**, and **unresolved** is intentional:

- **Supported association only** means an approved specification identifies the graph concept as a plausible direct-input candidate. It does not approve an input field, subject rule, or patient-specific edge.
- **Proposal only** means a conservative same-name field/concept association is suggested for an owner decision; it remains unusable until approved.
- **Unresolved** means the available assignment, graph, and approved specifications do not establish the mapping or interpretation.

No mapping in this document is approved. In particular, graph edges do not automatically become patient-eligible reasoning rules.

## 2. Shared requirements for any approved mapping

Every clinical input must preserve its source meaning, subject, information state, and available provenance. Subject is the female partner, male partner, or couple only when explicitly established by the case; do not infer a subject from graph labels, partner position, or a typical clinical role. The applicable information states are **Positive**, **Negative**, **Unknown**, **Missing / not recorded**, **Not assessed**, and **Not applicable**. Silence is not a negative, normal result, or explicit unknown.

For numeric laboratory records, preserve the reported value, precision, unit, and laboratory reference range when supplied. A raw measurement is not an abnormality or diagnosis. Missing units/ranges, qualitative results, unknowns, and not-assessed investigations must not be converted into invented thresholds or interpretations.

**Trace basis:** `clinical-input-model.md` §§3.1–3.2, 4.1, 5–6, and 9; `graph-evaluation-semantics.md` §§2.2–2.4, 3–6; assignment requirements and case table in `infertility-debugger-task.html`.

## 3. Direct-input candidate associations

These are supported as candidates in `clinical-input-model.md` §3.2, not approved field-to-node mappings. For each row, use the subject stated in the actual case and preserve the applicable six-state information model. Where a record is an observation or result, do not infer its graph meaning beyond the row's stated candidate.

| Input fact / descriptive field (not a key) | Candidate graph concept | Classification | Subject and state requirement | Support and status |
|---|---|---|---|---|
| Reported menstrual pattern/history | `MENSTRUAL_PATTERN` | Direct reported history | Explicit case subject; retain the actual pattern and timing, not an inferred ovulatory state. | `clinical-input-model.md` §§3.1–3.2; graph node. **Supported association only; catalog and mapping unresolved.** |
| Reported dysmenorrhea | `DYSMENORRHEA` | Direct symptom/finding | Explicit subject; Positive only when explicitly reported/present, Negative only when explicitly denied; otherwise preserve the supplied state. | `clinical-input-model.md` §§3.1–3.2; graph node and E052. **Supported candidate; exact field map proposed separately below.** |
| Reported deep dyspareunia | `DEEP_DYSPAREUNIA` | Direct symptom/finding | Explicit subject and reported state; do not infer from other pain details. | `clinical-input-model.md` §§3.1–3.2; graph node and E053. **Supported candidate; exact field map proposed separately below.** |
| Reported galactorrhea | `GALACTORRHEA` | Direct symptom/finding | Explicit subject and reported state; absence requires an explicit negative report. | `clinical-input-model.md` §§3.1–3.2; graph node. **Supported association only; catalog and mapping unresolved.** |
| Reported polycystic ovarian morphology | `POLYCYSTIC_OVARIAN_MORPHOLOGY` | Direct imaging finding | Attribute to the person examined; preserve modality/report and explicit result state. | `clinical-input-model.md` §§3.1–3.2; graph node; assignment Part 2, item 2 and vignette table. **Supported candidate; does not map to PCOS.** |
| Reported uterine structural finding | `UTERINE_STRUCTURAL_FINDING` | Direct imaging finding | Attribute to the person examined; preserve report and method. | `clinical-input-model.md` §§3.1–3.2; graph node. **Supported association only; mapping and result vocabulary unresolved.** |
| Reported BMI/weight/history | `BODY_WEIGHT_CONTEXT` | Direct measurement/history context | Attribute to the person measured; preserve actual value/unit and time context. | `clinical-input-model.md` §§3.1–3.2; graph node. **Supported association only; numeric input schema unresolved.** |
| Reported diet/exercise/training context | `ENERGY_AVAILABILITY_CONTEXT` | Direct context | Attribute to the person described; preserve the reported context without converting it into a mechanism. | `clinical-input-model.md` §§3.1–3.2; graph node. **Supported association only; field/catalog mapping unresolved.** |
| Reported LH result | `LH` | Direct reported analyte/result | Attribute to the sampled person; preserve value, unit, range, date/cycle context where supplied; do not label abnormal without an approved interpretation. | `clinical-input-model.md` §§3.1–3.2, 6.2; graph node; assignment Part 2, item 2. **Supported candidate; result semantics unresolved.** |
| Reported FSH result | `FSH` | Direct reported analyte/result | Same laboratory preservation requirements; no inferred abnormality. | Same trace basis as LH. **Supported candidate; result semantics unresolved.** |
| Reported estradiol result | `ESTRADIOL` | Direct reported analyte/result | Same laboratory preservation requirements; preserve relevant timing if supplied. | `clinical-input-model.md` §§3.1–3.2, 6.2; graph node; assignment Part 2, item 2. **Supported candidate; result semantics unresolved.** |
| Reported AMH result | `AMH` | Direct reported analyte/result | Same laboratory preservation requirements; do not interpret without the report's range/context and approved rule. | Same trace basis as estradiol. **Supported candidate; result semantics unresolved.** |
| Reported prolactin result | `PROLACTIN` | Direct reported analyte/result | Same laboratory preservation requirements; do not equate a value with `ELEVATED_PROLACTIN` or `HYPERPROLACTINEMIA`. | `clinical-input-model.md` §§3.1–3.2, 6.2; graph nodes; assignment Part 2, item 2. **Supported candidate; interpretation unresolved.** |
| Reported TSH result | `TSH` | Direct reported analyte/result | Same laboratory preservation requirements; do not infer thyroid dysfunction from the measurement alone. | `clinical-input-model.md` §§3.1–3.2, 6.2; graph node; assignment Part 2, item 2. **Supported candidate; interpretation unresolved.** |
| Reported testosterone result | `TESTOSTERONE` | Direct reported analyte/result | Same laboratory preservation requirements; do not equate it with biochemical hyperandrogenism. | `clinical-input-model.md` §§3.1–3.2, 6.2; graph node; assignment Part 2, item 2. **Supported candidate; interpretation unresolved.** |

The assignment's vignette table attributes many findings/results to the woman and identifies partner semen results; use those stated case attributions only. For general cases, subject selection and the input catalog still require an explicit decision. The assignment HTML's qualitative terms do not supply the missing structured numeric values, units, or reference ranges.

## 4. Investigation-record candidates

An investigation record must keep the **test performed/considered**, **method**, **subject**, **performance**, **result availability**, and **reported result** distinct. An investigation node is not a result. The four investigation dimensions and six result information states in `next-step-prioritization.md` §§4.1–4.4 apply; the exact input fields and result mappings remain unresolved.

| Input fact / descriptive field | Candidate investigation node | Subject and state requirement | Support and status |
|---|---|---|---|
| Thyroid-function assessment, method, and report | `THYROID_FUNCTION_ASSESSMENT` | Explicit subject; separate performance/result availability from the reported value/state. | `clinical-input-model.md` §3.2; assignment Part 2, item 2; graph node. **Supported test-record candidate; result mapping unresolved.** |
| Prolactin measurement, method, and report | `PROLACTIN_MEASUREMENT` | Explicit subject; do not treat test presence as a positive/negative result. | Same trace basis; graph node. **Supported test-record candidate; result mapping unresolved.** |
| Androgen assessment, method, and report | `ANDROGEN_ASSESSMENT` | Explicit subject; retain measured analyte(s) and report separately. | Same trace basis; graph node. **Supported test-record candidate; result mapping unresolved.** |
| Ovarian-reserve assessment, method, and report | `OVARIAN_RESERVE_ASSESSMENT` | Explicit subject; retain each reported result separately. | `clinical-input-model.md` §3.2; assignment vignettes; graph node. **Supported test-record candidate; result mapping unresolved.** |
| Ovulation assessment, method, and report | `OVULATION_ASSESSMENT` | Explicit subject; performance is not proof of ovulation or dysfunction. | `clinical-input-model.md` §3.2; graph node. **Supported test-record candidate; result mapping unresolved.** |
| Pelvic ultrasound, method, and report | `PELVIC_ULTRASOUND` | Explicit subject; retain reported findings and method separately. | `clinical-input-model.md` §§3.1–3.2; assignment Part 2, item 2; graph node. **Supported test-record candidate; result mapping unresolved.** |
| Tubal-patency assessment, method, and report | `TUBAL_PATENCY_ASSESSMENT` | Explicit subject; retain the named method and report; no assumed result interpretation. | `clinical-input-model.md` §§3.1–3.2; assignment Part 2, item 2; graph node. **Supported test-record candidate; result mapping unresolved.** |
| Semen analysis, specimen provider, method, and report | `SEMEN_ANALYSIS` | Attribute to the actual specimen provider; an untested partner remains unassessed, not negative. | `clinical-input-model.md` §§3.1–3.2, 9; assignment Part 2, item 2; graph node. **Supported test-record candidate; catalog and result mapping unresolved.** |

## 5. Conditional fields E052 and E053

The graph and approved reasoning specification already establish the condition field names and `present` operator. The following **input-field-to-condition-field** correspondences are proposals only; same-name similarity does not constitute approval.

| Input fact / proposed field label | Graph condition and concept | Classification | Subject and information state | Trace and status |
|---|---|---|---|---|
| Explicitly reported dysmenorrhea (`dysmenorrhea`; label only, not a serialization key) | E052 condition field `dysmenorrhea`; candidate concept `DYSMENORRHEA` | Direct symptom-to-condition-field proposal | Subject must be explicitly recorded. Apply the approved six input states; for the `present` condition, Positive→Satisfied, Negative→Not satisfied, Unknown/Missing/Not assessed→Indeterminate, Not applicable→Not evaluable. | Graph E052; `graph-evaluation-semantics.md` §§4–6; `clinical-input-model.md` §§3.2, 5, 9. **Proposed, not approved.** |
| Explicitly reported deep dyspareunia (`deep_dyspareunia`; label only, not a serialization key) | E053 condition field `deep_dyspareunia`; candidate concept `DEEP_DYSPAREUNIA` | Direct symptom-to-condition-field proposal | Same subject and six-state requirements; use only the approved `present` outcomes listed above. | Graph E053; same approved semantic and input sections. **Proposed, not approved.** |

The field-to-input relation, catalog labels, subject rules, and patient-specific eligibility of E052/E053 require explicit approval. Without an approved input mapping, evaluation is **Unsupported or unresolved** under `graph-evaluation-semantics.md` §6.1.

## 6. Derived, internal, and candidate concepts

| Input facts under consideration | Graph concept | Classification | Subject/state requirement | Support, missing decision, and status |
|---|---|---|---|---|
| Acne and excess hair/hirsutism as separate observations | `CLINICAL_HYPERANDROGENISM` | Clinical feature; direct-entry versus derived status unresolved | Preserve each observation, its source, subject, and state separately. | `clinical-input-model.md` §§3.1–3.2, 4.1, and assignment vignettes identify the distinction; graph description is not an approved diagnostic criterion. **Unresolved:** explicit clinician-entered feature rule or approved derivation criteria/source needed. |
| Testosterone and other relevant reported laboratory results | `BIOCHEMICAL_HYPERANDROGENISM` | Derived lab interpretation, not a raw analyte | Preserve source values, units, ranges, and subject; no positive/negative or abnormal state without an approved interpretation. | `clinical-input-model.md` §§3.2, 4.1, 6.2; graph node. **Unresolved:** required analytes, reference-range/assay context, threshold/interpretation, and approved clinical passage. |
| Reported prolactin result | `ELEVATED_PROLACTIN` | Derived result interpretation, distinct from `PROLACTIN` and `HYPERPROLACTINEMIA` | Preserve result and lab reference information; do not infer abnormality from a qualitative label alone. | `clinical-input-model.md` §§3.2, 4.1, 6.2; graph concepts. **Unresolved:** interpretation rule and approved clinical passage/range. |
| Menstrual history and ovulation assessment/result | `OVULATORY_DYSFUNCTION` | Derived/evaluation finding, not the same as `MENSTRUAL_PATTERN` or `OVULATION` | Keep each source input and its subject/state separate. | `clinical-input-model.md` §§3.2, 4.1; graph concepts. **Unresolved:** mapping and clinical rule/source for deriving this concept. |
| Weight, diet, and training reports | `ENERGY_IMBALANCE` | Internal physiology concept; not a direct observation | Preserve the underlying reports and subject independently; do not derive from BMI, weight, diet, or exercise alone. | `clinical-input-model.md` §§3.1–3.2, 4.1; graph concepts. **Unresolved:** explicit derivation rule and approved evidence required. |
| Reported morphology or symptoms | `PCOS` and other diagnosis nodes | Candidate output, not patient input | Do not permit a diagnosis node as a raw finding under this proposal. | `clinical-input-model.md` §3.2 and §4.1; graph nodes. **Unresolved:** any separately recorded prior diagnosis requires its own approved scope and provenance rule. |
| No assignment-specified patient measurement | `GNRH`, anatomy/physiology nodes and other internal mechanisms | Internal graph concepts, not direct patient input | No raw input mapping proposed. | `clinical-input-model.md` §3.2; graph node descriptions. **Unresolved:** may participate only under approved generic graph semantics and mappings. |

For every derived concept, a plausible association is not an approved clinical rule. If the necessary criteria are not present in the assignment or approved source material, the decision requires an explicit project/clinical-owner decision and an identified, approved source passage; no new source or threshold is proposed here.

## 7. Patient-specific investigation-edge eligibility

The following pairs are graph facts enumerated by `next-step-prioritization.md` §2. Their existence supports reverse discovery candidates only; it does not establish that an edge is eligible for a particular patient, subject, method, result, or next-step suggestion.

| Edge and graph source → target | Corresponding input record | Classification and subject | Required state/context | Evidence and status |
|---|---|---|---|---|
| E002 `OVULATION_ASSESSMENT` → `OVULATION` | Ovulation assessment, method, report | Test record plus result interpretation; subject explicitly recorded | Applicability, performance, result availability, and six-state result; approved result map required. | Graph E002; `next-step-prioritization.md` §§2–4. **Patient eligibility/result mapping unresolved.** |
| E018 `ANDROGEN_ASSESSMENT` → `BIOCHEMICAL_HYPERANDROGENISM` | Androgen assessment and report | Test record; target is derived interpretation; subject explicitly recorded | Test dimensions plus approved analyte, unit/range, and result interpretation. | Graph E018; same sections. **Unresolved; no threshold/rule approved.** |
| E019 `PELVIC_ULTRASOUND` → `POLYCYSTIC_OVARIAN_MORPHOLOGY` | Ultrasound method and report | Test record plus imaging finding; subject is person examined | Test dimensions and explicit report state; do not infer PCOS. | Graph E019; same sections. **Patient eligibility/result mapping unresolved.** |
| E021 `ANDROGEN_ASSESSMENT` → `CONGENITAL_ADRENAL_HYPERPLASIA` | Androgen assessment and report | Test record and candidate target; subject explicitly recorded | Test dimensions; approved meaning and result mapping required. | Graph E021; same sections. **Eligibility and interpretation unresolved.** |
| E024 `PROLACTIN_MEASUREMENT` → `PROLACTIN` | Prolactin measurement and report | Test record plus analyte result; subject explicitly recorded | Preserve value/unit/range and test dimensions; no inferred abnormality. | Graph E024; same sections. **Eligibility/result mapping unresolved.** |
| E025 `PROLACTIN_MEASUREMENT` → `HYPERPROLACTINEMIA` | Prolactin measurement and report | Test record and candidate condition; subject explicitly recorded | Test dimensions and approved clinical interpretation required. | Graph E025; same sections. **Unresolved; no threshold/rule approved.** |
| E032 `THYROID_FUNCTION_ASSESSMENT` → `THYROID_DYSFUNCTION` | Thyroid assessment and report | Test record and candidate target; subject explicitly recorded | Test dimensions; result interpretation cannot be inferred from test presence. | Graph E032; same sections. **Eligibility/result mapping unresolved.** |
| E033 `THYROID_FUNCTION_ASSESSMENT` → `TSH` | Thyroid assessment and TSH report | Test record plus analyte result; subject explicitly recorded | Preserve the reported value/unit/range and test dimensions. | Graph E033; same sections. **Eligibility/result mapping unresolved.** |
| E039 `OVARIAN_RESERVE_ASSESSMENT` → `DIMINISHED_OVARIAN_RESERVE` | Ovarian-reserve assessment and report | Test record and derived/candidate target; subject explicitly recorded | Test dimensions and approved result interpretation required. | Graph E039; same sections. **Unresolved; no threshold/rule approved.** |
| E040 `PELVIC_ULTRASOUND` → `UTERINE_STRUCTURAL_FINDING` | Ultrasound method and report | Test record plus imaging finding; subject is person examined | Test dimensions and explicit report state. | Graph E040; same sections. **Eligibility/result mapping unresolved.** |
| E041 `TUBAL_PATENCY_ASSESSMENT` → `TUBAL_FACTOR_INFERTILITY` | Tubal assessment, method, and report | Test record and candidate target; subject explicitly recorded | Test dimensions and approved interpretation required; history in edge prose is not itself a mapped finding. | Graph E041; same sections; `clinical-input-model.md` §3.1. **Eligibility/result/history mapping unresolved.** |
| E042 `SEMEN_ANALYSIS` → `MALE_FACTOR_INFERTILITY` | Semen analysis, specimen provider, method, and report | Test record and candidate target; attribute to actual specimen provider | Test dimensions; preserve each reported result and state; do not infer normality. | Graph E042; same sections; `clinical-input-model.md` §9. **Eligibility/result mapping unresolved.** |
| E043 `PELVIC_ULTRASOUND` → `ENDOMETRIOSIS` | Ultrasound method and report | Test record and candidate target; subject explicitly recorded | Test dimensions and approved interpretation required. | Graph E043; same sections. **Eligibility/result mapping unresolved.** |
| E051 `TUBAL_PATENCY_ASSESSMENT` → `FALLOPIAN_TUBES` | Tubal assessment, method, and report | Test record plus target/anatomy context; subject explicitly recorded | Test dimensions and approved meaning/result map required. | Graph E051; same sections. **Eligibility/result mapping unresolved.** |

These rows do not prescribe a clinically optimal test plan, minimum-test strategy, test sequence, or recommendation for any vignette. Other graph relationships likewise require the approved criteria in `graph-evaluation-semantics.md` §3 before patient-specific eligibility can be assigned.

## 8. Vignette facts without dedicated graph concepts

The assignment and `clinical-input-model.md` §3.2 identify the following facts. They may be preserved as case facts with the supplied subject and state, but no graph mapping is proposed unless noted below.

| Vignette fact / input | Classification and subject | State/context to preserve | Graph mapping and status |
|---|---|---|---|
| Age | Direct demographic fact; female partner where the vignette explicitly identifies her age | Exact supplied value and subject; do not infer a graph concept. | No dedicated graph concept; **unresolved** for graph reasoning. |
| Trying duration | Direct couple-level history | Supplied duration and couple attribution; no conversion or threshold. | No dedicated graph concept; **unresolved** for graph reasoning. |
| Pregnancy-test result | Direct test/result fact; subject is the person tested as stated | Preserve the reported result and test context; absent/unknown is not negative. | No dedicated concept; **unresolved**. |
| Acne and hirsutism as separate details | Direct symptom/observation facts; subject as stated | Keep each report/observation, source, subject, and state distinct. | No dedicated concepts; graph description of `CLINICAL_HYPERANDROGENISM` does not approve collapsing or deriving them; **unresolved**. |
| Prior chlamydia treatment and ectopic pregnancy | Direct medical-history facts; subject as stated in the vignette | Preserve history and timing where supplied. | No dedicated history nodes; E041's description is not a field mapping; **unresolved**. |
| Progesterone result | Direct reported analyte/result and method context | Preserve value, unit, method, cycle timing, range, and explicit result state when supplied. | No dedicated node per `clinical-input-model.md` §3.2; do not infer `OVULATION` or `OVULATORY_DYSFUNCTION`; **unresolved**. |
| Antral follicle count | Direct reported assessment/result; subject is person examined | Preserve count, method, and report context as supplied. | No dedicated node; do not map automatically to ovarian-reserve interpretation; **unresolved**. |
| Test methods (including imaging/tubal methods) | Direct test context | Preserve the named method with its test and report; subject must be explicit. | No general method concept or approved method/result map; **unresolved**. |
| Numeric BMI representation | Direct measurement for `BODY_WEIGHT_CONTEXT` candidate | Preserve actual value, unit, precision, and time context when supplied. | Candidate concept exists, but numeric field schema and interpretation are **unresolved**. |

The assignment HTML supplies qualitative results and case details, but the original structured seven-vignette laboratory fixture with values, units, and reference ranges is absent from the repository. The approved limited alternative permits only the facts present in the assignment HTML and `vignettes.md`; it does not permit reconstruction of omitted numeric values or ranges and is not equivalent to the original fixture.

## 9. Decisions required before patient-specific implementation

1. Approve or reject a complete direct-input catalog and exact field names/types.
2. Approve subject attribution rules for every input; keep couple-level information separate from either partner.
3. Decide the `E052`/`E053` same-name field proposals and how each information state is supplied by the UI.
4. Approve which graph relationships are patient-evaluable, for which subjects and inputs, and under what generic semantics.
5. Approve investigation input/result records and mappings for each target in Section 7; identify required methods, units, ranges, timing, and source passages without inventing them.
6. Decide whether and how the derived concepts in Section 6 can be entered or derived, with an approved clinical source passage wherever criteria or thresholds are needed.
7. Decide how vignette-only facts without graph concepts are preserved and displayed without feeding unsupported reasoning.
8. Provide the original structured fixture or separately approve a bounded validation claim based on the existing alternative; do not treat it as full quantitative validation.

Until these decisions are approved, patient-specific mappings remain unresolved and the affected reasoning tasks remain blocked. This proposal is for human review only; it is not an implementation artifact or clinical authority.