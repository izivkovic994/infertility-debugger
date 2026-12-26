# Fertility Knowledge Graph — Approved Node Inventory

**Version:** 0.4.0  
**Status:** Approved canonical node inventory for serialization  
**Scope:** Nodes only; no edges, logical groups, or patient records  
**Approved count:** 54 (maximum: 55, D-033; content: D-034)

## 1. Purpose and status

This inventory records node-level passage verification for the approved node set. It follows the node-first workflow in [AGENTS.md](../AGENTS.md) and the approved vocabularies in [graph-schema.md](./graph-schema.md) and [graph.schema.json](../data/graph.schema.json). Verification here concerns each concept and its stated definition only; edge and logical-group verification is recorded separately.

The inventory is the canonical approved definition for node serialization; it is not itself graph data. Node statuses and the examined passages are recorded in Section 4.

## 2. Source interpretation and provenance

The eleven sources in [source-policy.md](./source-policy.md) are the approved and exclusive scientific source collection. All eleven original PDFs are available locally under `data/source-documents/`; their exact paths are recorded in `data/sources.json`. The PDFs, not the registry or source-derived modelling constraints, are the scientific material used for this review.

Vignettes are used only to test coverage and are not evidence. The `SRC-*` values in the canonical inventory tables are source suggestions from the original proposal, not verified citations. The node-by-node status table and evidence register in Section 4 identify which passages were actually examined for node concepts. Edge and logical-group verification is recorded separately in [edge-inventory.md](./edge-inventory.md).

The original PDFs were not modified. This document does not approve or encode edges, logical groups, or graph JSON; edge evidence is tracked separately in [edge-inventory.md](./edge-inventory.md).

## 3. Canonical approved inventory

The tables below are the sole canonical approved node set. Vignette references use `V1`–`V7` from [vignettes.md](./vignettes.md) and are coverage references, not evidence. The source IDs in the last column are inherited source suggestions, not citations; passage-level results are in Section 4.

### 3.1. Anatomy (2)

| Node ID | Canonical name | Type | Definition and purpose | Vignettes | Candidate source IDs (not passage evidence) |
|---|---|---|---|---|---|
| `HYPOTHALAMUS` | Hypothalamus | `anatomy` | Hypothalamic structure in the specified reproductive hormonal scope. | V2 | SRC-010 |
| `PITUITARY_GLAND` | Pituitary gland | `anatomy` | Pituitary structure in the hormonal-axis and prolactin scope. | V2, V3 | SRC-010, SRC-011 |

### 3.2. Physiology (4)

| Node ID | Canonical name | Type | Definition and purpose | Vignettes | Candidate source IDs (not passage evidence) |
|---|---|---|---|---|---|
| `OVARIAN_FUNCTION` | Ovarian function | `physiology` | Ovarian activity concept, kept distinct from reserve assessment and ovulation. | V2, V4 | SRC-003, SRC-009, SRC-010 |
| `OVULATION` | Ovulation | `physiology` | Reproductive process assessed in several cases; not synonymous with menstrual regularity. | V1, V2, V5, V6, V7 | SRC-002, SRC-003, SRC-006, SRC-007, SRC-010 |
| `ENERGY_IMBALANCE` | Energy imbalance | `physiology` | Proposed mechanism concept in the FHA/energy-availability scope; not reducible to BMI alone. | V2 | SRC-010 |
| `HPA_AXIS_ACTIVATION` | HPA-axis activation | `physiology` | FHA-scoped concept for the SRC-010-described association between HPA-axis activation and reduced GnRH drive; not a general HPA-axis physiology model or a standalone diagnosis. | V2 | SRC-010 |

### 3.3. Hormones (8)

| Node ID | Canonical name | Type | Definition and purpose | Vignettes | Candidate source IDs (not passage evidence) |
|---|---|---|---|---|---|
| `GNRH` | Gonadotropin-releasing hormone (GnRH) | `hormone` | Named hypothalamic-pituitary signalling concept. | V2 | SRC-010 |
| `LH` | Luteinizing hormone (LH) | `hormone` | Gonadotropin concept kept separate from FSH. | V2 | SRC-003, SRC-010 |
| `FSH` | Follicle-stimulating hormone (FSH) | `hormone` | Gonadotropin concept kept separate from LH and ovarian-reserve diagnoses. | V2, V4 | SRC-003, SRC-009, SRC-010 |
| `ESTRADIOL` | Estradiol | `hormone` | Hormone concept relevant to the FHA and POI scope. | V2, V4 | SRC-003, SRC-009, SRC-010 |
| `AMH` | Anti-Müllerian hormone (AMH) | `hormone` | Analyte kept distinct from ovarian-reserve interpretation and PCOS diagnosis. | V4, V7 | SRC-003, SRC-007, SRC-009 |
| `PROLACTIN` | Prolactin | `hormone` | Analyte kept distinct from hyperprolactinemia and from identification of a cause. Whether a result is raised is recorded with the result. | V2, V3 | SRC-002, SRC-003, SRC-010, SRC-011 |
| `TSH` | Thyroid-stimulating hormone (TSH) | `hormone` | Analyte present in the vignette and thyroid-related scope; other thyroid test details remain part of the assessment/input data. | V2 | SRC-002, SRC-003, SRC-010, SRC-011 |
| `TESTOSTERONE` | Testosterone | `hormone` | Analyte relevant to the reported biochemical androgen finding. | V1 | SRC-007, SRC-010 |

### 3.4. Findings and observations (11)

| Node ID | Canonical name | Type | Definition and purpose | Vignettes | Candidate source IDs (not passage evidence) |
|---|---|---|---|---|---|
| `MENSTRUAL_PATTERN` | Menstrual pattern | `finding` | Observation category for reported cycle regularity, duration, amenorrhea, or bleeding pattern; each patient's actual pattern and value remains distinct data and must not be collapsed during interpretation. | V1, V2, V3, V4, V5, V6, V7 | SRC-003, SRC-007, SRC-009, SRC-010 |
| `OVULATORY_DYSFUNCTION` | Ovulatory dysfunction | `finding` | Diagnostic/evaluation finding kept distinct from menstrual pattern and from the physiological process of ovulation. | V1, V2 | SRC-003, SRC-007, SRC-010 |
| `CLINICAL_HYPERANDROGENISM` | Clinical hyperandrogenism | `finding` | Clinical diagnostic feature. Hirsutism and acne remain distinct patient-data details; acne in isolation must not be treated as equivalent to the feature. | V1 | SRC-007 |
| `BIOCHEMICAL_HYPERANDROGENISM` | Biochemical hyperandrogenism | `finding` | Lab-derived feature kept distinct from clinical hyperandrogenism and from the testosterone analyte. | V1 | SRC-007 |
| `POLYCYSTIC_OVARIAN_MORPHOLOGY` | Polycystic ovarian morphology (PCOM) | `finding` | Imaging finding, distinct from PCOS. | V1 | SRC-007 |
| `GALACTORRHEA` | Galactorrhea | `finding` | Reported symptom relevant to the hyperprolactinemia vignette. | V3 | SRC-011 |
| `DYSMENORRHEA` | Dysmenorrhea | `finding` | Painful menstruation, represented as a patient finding that may prompt consideration of endometriosis but is not diagnostic. | V7 | SRC-008 |
| `DEEP_DYSPAREUNIA` | Deep dyspareunia | `finding` | Deep pain with intercourse, represented as a patient finding that may prompt consideration of endometriosis but is not diagnostic. | V7 | SRC-008 |
| `BODY_WEIGHT_CONTEXT` | Body-weight context | `finding` | Contextual patient information including BMI and weight history; neither item is a diagnosis or a complete physiological mechanism. | V1, V2, V3 | SRC-010 |
| `ENERGY_AVAILABILITY_CONTEXT` | Energy-availability context | `finding` | Patient-history context for reported dietary intake and exercise/training load; distinct from the proposed physiological mechanism `ENERGY_IMBALANCE`. | V2 | SRC-010 |
| `UTERINE_STRUCTURAL_FINDING` | Uterine structural finding | `finding` | Structural observation category for the reported fibroid and its cavity relationship. The exact lesion and location remain patient-data details; no subtype or causal effect is implied. | V6 | SRC-002, SRC-003 |

### 3.5. Conditions and diagnoses (14)

| Node ID | Canonical name | Type | Definition and purpose | Vignettes | Candidate source IDs (not passage evidence) |
|---|---|---|---|---|---|
| `PCOS` | Polycystic ovary syndrome (PCOS) | `diagnosis` | Diagnosis distinct from PCOM and from individual clinical or biochemical features. | V1 | SRC-007, SRC-003 |
| `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | Functional hypothalamic amenorrhea (FHA) | `diagnosis` | Diagnosis distinct from amenorrhea, BMI, exercise history, and compatible laboratory findings. | V2 | SRC-010 |
| `THYROID_DYSFUNCTION` | Thyroid dysfunction | `condition` | Differential condition; nonspecific symptoms alone do not establish it. | V2, V3 | SRC-002, SRC-003, SRC-010, SRC-011 |
| `HYPERPROLACTINEMIA` | Hyperprolactinemia | `condition` | Condition distinct from the prolactin analyte, a raised result, and specific cause. | V2, V3 | SRC-011 |
| `DRUG_INDUCED_HYPERPROLACTINEMIA` | Drug-induced hyperprolactinemia | `condition` | Source-named possible cause category, distinct from hyperprolactinemia as a finding/condition and from a specific medication history. | V3 | SRC-011 |
| `RENAL_FAILURE` | Renal failure | `condition` | Source-named condition considered in the differential evaluation of elevated prolactin; no patient-specific disease is presumed. | V3 | SRC-011 |
| `PROLACTINOMA` | Prolactinoma | `condition` | Specific possible diagnosis kept distinct so that elevated prolactin does not imply it automatically. | V3 | SRC-011 |
| `CONGENITAL_ADRENAL_HYPERPLASIA` | Congenital adrenal hyperplasia | `condition` | Named alternative cause in the source-supported androgen-excess differential; no subtype or diagnostic criteria are implied by this node. | V1 | SRC-007, SRC-010 |
| `DIMINISHED_OVARIAN_RESERVE` | Diminished ovarian reserve | `condition` | Reserve-related clinical concept distinct from ovarian-reserve measurements and POI. | V4 | SRC-003, SRC-009 |
| `PREMATURE_OVARIAN_INSUFFICIENCY` | Premature ovarian insufficiency (POI) | `diagnosis` | Diagnosis kept distinct from ovarian-reserve findings and diminished ovarian reserve. | V4 | SRC-009, SRC-003 |
| `ENDOMETRIOSIS` | Endometriosis | `condition` | Condition distinct from symptoms that may prompt consideration of it. | V7 | SRC-008, SRC-003 |
| `TUBAL_FACTOR_INFERTILITY` | Tubal factor infertility | `condition` | Tubal-related infertility concept; historical risk alone does not establish current tubal disease. | V5 | SRC-002, SRC-003, SRC-006 |
| `MALE_FACTOR_INFERTILITY` | Male-factor infertility | `condition` | Male reproductive factor without a generic partner node; assessment can be absent or incomplete. | V1, V2, V3, V4, V5, V6, V7 | SRC-004, SRC-005, SRC-002, SRC-003 |
| `UNEXPLAINED_INFERTILITY` | Unexplained infertility | `diagnosis` | Diagnosis concept distinct from an incomplete evaluation or an abnormal finding of unresolved significance. | V1, V3, V4, V5, V7 | SRC-006, SRC-002, SRC-003 |

### 3.6. Investigations (8)

| Node ID | Canonical name | Type | Definition and purpose | Vignettes | Candidate source IDs (not passage evidence) |
|---|---|---|---|---|---|
| `THYROID_FUNCTION_ASSESSMENT` | Thyroid function assessment | `investigation` | Investigation concept for thyroid-related differential assessment; test analytes are recorded as data. | V2, V3 | SRC-002, SRC-003, SRC-010, SRC-011 |
| `PROLACTIN_MEASUREMENT` | Prolactin measurement | `investigation` | Test concept distinct from the result and diagnosis. | V2, V3 | SRC-011 |
| `ANDROGEN_ASSESSMENT` | Androgen assessment | `investigation` | Targeted androgen investigation concept. Any particular analytes beyond the separately represented testosterone node require passage-level support before inclusion in its scope. | V1 | SRC-007, SRC-010 |
| `OVARIAN_RESERVE_ASSESSMENT` | Ovarian reserve assessment | `investigation` | Assessment concept. AMH, AFC, FSH, and estradiol remain distinct data items and must not be treated as interchangeable. | V4, V7 | SRC-003, SRC-009 |
| `OVULATION_ASSESSMENT` | Ovulation assessment | `investigation` | Assessment concept for ovulation; the reported method and results remain patient-data details. | V5, V6, V7 | SRC-002, SRC-003 |
| `PELVIC_ULTRASOUND` | Pelvic ultrasound | `investigation` | Imaging investigation represented in the PCOM and uterine structural vignettes. | V1, V6 | SRC-002, SRC-003, SRC-007, SRC-008 |
| `TUBAL_PATENCY_ASSESSMENT` | Tubal patency assessment | `investigation` | Investigation concept covering methods such as those named in the vignettes; method and result remain patient-data details. | V5, V6, V7 | SRC-002, SRC-003 |
| `SEMEN_ANALYSIS` | Semen analysis | `investigation` | Male-factor assessment concept; an untested partner remains unassessed. | V1, V2, V3, V4, V5, V6, V7 | SRC-004, SRC-005, SRC-006, SRC-002, SRC-003 |

**Total: 54 approved nodes** (2 anatomy, 4 physiology, 8 hormones, 15 findings, 15 conditions/diagnoses, 10 investigations), including those in Sections 3.7 and 3.8. The maximum is 55, not a target. The source column above is not evidence; see the verified passage references below.

### 3.7. Added by D-033 (2 findings)

| Node ID | Canonical name | Type | Definition and purpose | Vignettes | Evidence |
|---|---|---|---|---|---|
| `CHLAMYDIA_INFECTION_HISTORY` | History of chlamydia infection | `finding` | Reported past chlamydia infection. A risk history only; it does not establish current infection, tubal damage or tubal obstruction. | V5 | SRC-006 p. 34 |
| `ECTOPIC_PREGNANCY_HISTORY` | History of ectopic pregnancy | `finding` | Reported previous ectopic pregnancy. A risk history only; it does not establish its location, how it was treated, tubal damage or tubal obstruction. | V5 | SRC-002 p. 28; SRC-006 p. 46 |

### 3.8. Added by D-034 (5)

| Node ID | Canonical name | Type | Definition and purpose | Vignettes | Candidate source IDs (not passage evidence) |
|---|---|---|---|---|---|
| `TUBAL_OCCLUSION_FINDING` | Tubal occlusion finding | `finding` | Occlusion of one or both tubes demonstrated by a tubal assessment and recorded by the doctor; distinct from risk history and from tubal factor infertility. | V5 | SRC-003 |
| `ABNORMAL_SEMEN_FINDING` | Abnormal semen finding | `finding` | Semen analysis result recorded by the doctor as outside the WHO reference; distinct from the investigation, from individual semen parameters and from male-factor infertility. | V4, V7 | SRC-004 |
| `UTERINE_FACTOR_INFERTILITY` | Uterine factor infertility | `condition` | Uterine-related infertility concept; a structural finding alone does not establish it as the cause. | V6 | SRC-003 |
| `HYDROXYPROGESTERONE_MEASUREMENT` | 17-hydroxyprogesterone measurement | `investigation` | Targeted blood test for nonclassic congenital adrenal hyperplasia; distinct from the general androgen assessment. | V1 | SRC-003, SRC-007, SRC-010 |
| `GONADOTROPIN_MEASUREMENT` | FSH and LH measurement | `investigation` | One blood test with two results, FSH and LH, for irregular cycles; distinct from ovarian reserve assessment. | V1, V2, V3 | SRC-002, SRC-007 |

D-034 removed `OVARY`, `FALLOPIAN_TUBES` and `ELEVATED_PROLACTIN`. The first two had one edge each: E050 had no clinical content, and E051 duplicated E041; the third is now the raised result of `PROLACTIN` (E068).

## 4. Node-by-node passage review

Each candidate was compared with an opened passage in the local original PDFs. `VERIFIED` means the examined passage supports the node concept and stated definition at this inventory stage. It does not verify any edge, causal relationship, diagnostic combination, or future reasoning rule.

### 4.1. Reconciliation summary

- **Active approved inventory:** 54 nodes, below the maximum of 55.
- **Removed by D-034:** `OVARY`, `FALLOPIAN_TUBES` and `ELEVATED_PROLACTIN`. Section 5 keeps the earlier assessment as history.
- **Removed by decision D-030:** `PREGNANCY_TEST`, `THYROID_GLAND`, and `UTERUS`. Pregnancy status remains a patient-input fact; thyroid dysfunction/assessment and uterine structural findings/pelvic ultrasound retain the relevant reasoning concepts.
- **Added and passage-verified:** `DYSMENORRHEA`, `DEEP_DYSPAREUNIA`, and the narrowly scoped `HPA_AXIS_ACTIVATION`. The symptoms are distinct findings and are not diagnostic. The HPA concept represents only the SRC-010 relationship in FHA.
- **Added by D-033:** `CHLAMYDIA_INFECTION_HISTORY` and `ECTOPIC_PREGNANCY_HISTORY`, as separate risk-history findings. The combined `TUBAL_RISK_HISTORY` stays removed.
- **Retained as patient inputs, not nodes:** pregnancy status, hormonal-therapy use, and symptom values. Unknown or unavailable values are not explicit negatives.
- Existing node statuses do not verify edges or logical groups. The node-specific source passages and evidence limitations are recorded below.

### 4.2. Node statuses

| Node ID | Status | Passage references | Review note |
|---|---|---|---|
| `HYPOTHALAMUS` | VERIFIED | NVE-01 | |
| `PITUITARY_GLAND` | VERIFIED | NVE-02, NVE-15 | |
| `OVARIAN_FUNCTION` | VERIFIED | NVE-05 | |
| `OVULATION` | VERIFIED | NVE-08 | |
| `ENERGY_IMBALANCE` | VERIFIED | NVE-09 | |
| `GNRH` | VERIFIED | NVE-01 | |
| `LH` | VERIFIED | NVE-10 | |
| `FSH` | VERIFIED | NVE-10, NVE-17 | |
| `ESTRADIOL` | VERIFIED | NVE-10, NVE-17 | |
| `AMH` | VERIFIED | NVE-10, NVE-17 | |
| `PROLACTIN` | VERIFIED | NVE-10, NVE-14 | |
| `TSH` | VERIFIED | NVE-03, NVE-10 | |
| `TESTOSTERONE` | VERIFIED | NVE-10, NVE-11 | |
| `MENSTRUAL_PATTERN` | VERIFIED | NVE-08, NVE-19 | |
| `OVULATORY_DYSFUNCTION` | VERIFIED | NVE-08 | |
| `CLINICAL_HYPERANDROGENISM` | VERIFIED | NVE-12 | |
| `BIOCHEMICAL_HYPERANDROGENISM` | VERIFIED | NVE-11 | |
| `POLYCYSTIC_OVARIAN_MORPHOLOGY` | VERIFIED | NVE-12 | |
| `GALACTORRHEA` | VERIFIED | NVE-15 | |
| `DYSMENORRHEA` | VERIFIED | NVE-28 | Finding that may prompt consideration of endometriosis; not diagnostic. |
| `DEEP_DYSPAREUNIA` | VERIFIED | NVE-29 | Finding that may prompt consideration of endometriosis; not diagnostic. |
| `BODY_WEIGHT_CONTEXT` | VERIFIED | NVE-18 | |
| `ENERGY_AVAILABILITY_CONTEXT` | VERIFIED | NVE-19 | |
| `HPA_AXIS_ACTIVATION` | VERIFIED | NVE-30 | FHA-scoped activation associated with reduced GnRH drive; no generalized HPA model is implied. |
| `UTERINE_STRUCTURAL_FINDING` | VERIFIED | NVE-06 | |
| `TUBAL_OCCLUSION_FINDING` | VERIFIED | NVE-32 | |
| `ABNORMAL_SEMEN_FINDING` | VERIFIED | NVE-33 | |
| `PCOS` | VERIFIED | NVE-13 | |
| `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | VERIFIED | NVE-27 | |
| `THYROID_DYSFUNCTION` | VERIFIED | NVE-08, NVE-16 | |
| `HYPERPROLACTINEMIA` | VERIFIED | NVE-14 | |
| `DRUG_INDUCED_HYPERPROLACTINEMIA` | VERIFIED | NVE-16 | |
| `RENAL_FAILURE` | VERIFIED | NVE-16 | |
| `PROLACTINOMA` | VERIFIED | NVE-15 | |
| `CONGENITAL_ADRENAL_HYPERPLASIA` | VERIFIED | NVE-04, NVE-10 | |
| `DIMINISHED_OVARIAN_RESERVE` | VERIFIED | NVE-17 | |
| `PREMATURE_OVARIAN_INSUFFICIENCY` | VERIFIED | NVE-05 | |
| `ENDOMETRIOSIS` | VERIFIED | NVE-21 | |
| `TUBAL_FACTOR_INFERTILITY` | VERIFIED | NVE-07 | |
| `UTERINE_FACTOR_INFERTILITY` | VERIFIED | NVE-06 | |
| `MALE_FACTOR_INFERTILITY` | VERIFIED | NVE-23 | |
| `UNEXPLAINED_INFERTILITY` | VERIFIED | NVE-22 | The node concept is supported; any diagnostic combination or required work-up remains for separate verification. |
| `THYROID_FUNCTION_ASSESSMENT` | VERIFIED | NVE-03, NVE-25 | |
| `PROLACTIN_MEASUREMENT` | VERIFIED | NVE-14, NVE-25 | |
| `ANDROGEN_ASSESSMENT` | VERIFIED | NVE-11 | |
| `OVARIAN_RESERVE_ASSESSMENT` | VERIFIED | NVE-17 | |
| `OVULATION_ASSESSMENT` | VERIFIED | NVE-08 | |
| `PELVIC_ULTRASOUND` | VERIFIED | NVE-06, NVE-12 | |
| `TUBAL_PATENCY_ASSESSMENT` | VERIFIED | NVE-07, NVE-20 | |
| `SEMEN_ANALYSIS` | VERIFIED | NVE-23, NVE-24 | |
| `HYDROXYPROGESTERONE_MEASUREMENT` | VERIFIED | NVE-34 | |
| `GONADOTROPIN_MEASUREMENT` | VERIFIED | NVE-35 | |

| Retired candidate | Status | Passage reference | Disposition |
|---|---|---|---|
| `ADRENAL_GLANDS` | REMOVED | NVE-04 | Generic anatomy label removed; the supported differential condition is represented by `CONGENITAL_ADRENAL_HYPERPLASIA`, with testing kept under `ANDROGEN_ASSESSMENT`. |
| `ACNE` | REMOVED | NVE-12 | Retain acne as a patient-data value under the clinical-feature assessment; a separate node adds no necessary distinction beyond the guideline's acne-in-isolation qualification. |
| `TUBAL_RISK_HISTORY` | REMOVED | NVE-20, NVE-31 | Keep previous chlamydia infection and ectopic pregnancy as separate facts; since D-033 each has its own risk-history node. SRC-006 identifies past chlamydia infection among high-risk tubal-occlusion histories; neither history proves obstruction. |
| `PREGNANCY_TEST` | REMOVED | NVE-26 | Pregnancy status (positive, negative, unknown, or unavailable) is patient data. Test recommendation is future reasoning-engine behavior; no pregnancy-result node is introduced. |
| `THYROID_GLAND` | REMOVED | NVE-03 | Thyroid dysfunction, TSH, and thyroid-function assessment already represent the relevant clinical distinctions; the anatomy node adds no independent graph role. |
| `UTERUS` | REMOVED | NVE-06 | Uterine structural findings and pelvic ultrasound preserve the relevant V6 information without a standalone anatomy node. |

### 4.3. Evidence register

Page references use the PDF page first and the printed page in parentheses where present. Filenames are exact local filenames under `data/source-documents/<source_id>/`. Passage summaries are review notes, not direct quotations.

| Ref. | Source and local document | Locator and examined support |
|---|---|---|
| NVE-01 | SRC-010 — `SRC-010_Endocrine_Society_Hypothalamic_Amenorrhea_2017.pdf` | PDF p. 8 (printed p. 1420), §1.3 remarks/evidence: the passage describes HPO-axis adaptation, hypothalamic responses, and suppression of GnRH drive in FHA. Supports `HYPOTHALAMUS` and `GNRH`. |
| NVE-02 | SRC-011 — `SRC-011_Endocrine_Society_Hyperprolactinemia_2011.pdf` | PDF p. 2 (printed p. 274), “Introduction and natural history”: prolactin synthesis and secretion are described in pituitary lactotroph cells. Supports the pituitary structure concept. |
| NVE-03 | SRC-003 — `SRC-003_ASRM_Fertility_Evaluation_Women_2026.pdf`; SRC-010 — `SRC-010_Endocrine_Society_Hypothalamic_Amenorrhea_2017.pdf` | SRC-003 PDF p. 5 (printed p. 1031), Table 2, “Thyroid examination”: the table names examination of thyroid size/texture and nodularity. SRC-010 PDF p. 2 (printed p. 1414), recommendation 2.4, lists TSH and free T4 in the initial endocrine evaluation. Supports `THYROID_GLAND`, `THYROID_FUNCTION_ASSESSMENT`, and `TSH`. |
| NVE-04 | SRC-007 — `SRC-007_International_PCOS_Guideline_2023.pdf` | PDF p. 5 (printed p. 1659), Table 4, recommendation 1.2.9: congenital adrenal hyperplasia is named among alternative causes to consider with markedly elevated androgen levels. Supports the specific condition node; it does not establish a general adrenal-disease model. |
| NVE-05 | SRC-009 — `SRC-009_ESHRE_Premature_Ovarian_Insufficiency_2024.pdf` | PDF p. 4 (printed p. 4), “Results (recommendations),” key question on POI definition: POI is described in terms of loss of ovarian activity before age 40, with menstrual and biochemical features. Supports `OVARIAN_FUNCTION` and the POI concept; the diagnostic combination is not approved by this node review. |
| NVE-06 | SRC-003 — `SRC-003_ASRM_Fertility_Evaluation_Women_2026.pdf` | PDF p. 6 (printed p. 1032), “Uterine abnormalities”: the passage names submucous fibroids, describes uterine anatomy and cavity assessment, and identifies ultrasonography as an imaging method for uterine anatomy/pathology. Supports `UTERUS`, `UTERINE_STRUCTURAL_FINDING`, and `PELVIC_ULTRASOUND`. |
| NVE-07 | SRC-003 — `SRC-003_ASRM_Fertility_Evaluation_Women_2026.pdf`; SRC-002 — `SRC-002_NICE_NG257_Fertility_Problems_2026.pdf`; SRC-006 — `SRC-006_ESHRE_Unexplained_Infertility_Guideline_2023.pdf` | SRC-003 PDF p. 7 (printed p. 1033), “Tubal patency”: tubal disease is identified as an infertility cause and HSG/other methods are described for patency assessment. SRC-002 PDF p. 28 (printed p. 28), §1.18.13, recommends HSG in the specified population. SRC-006 PDF p. 29 (printed p. 29), §II.4 “Tubal factor,” examines common tubal-patency tests. Supports the tubal structure, factor, and investigation concepts. |
| NVE-08 | SRC-003 — `SRC-003_ASRM_Fertility_Evaluation_Women_2026.pdf` | PDF p. 2 (printed p. 1028), “Ovulatory function,” “Menstrual history,” and ovulation-assessment subsections: the text distinguishes ovulatory dysfunction, describes menstrual history, and names methods including luteal progesterone, LH predictor kits, and transvaginal ultrasonography. Supports `OVULATION`, `OVULATORY_DYSFUNCTION`, `MENSTRUAL_PATTERN`, and `OVULATION_ASSESSMENT`. |
| NVE-09 | SRC-010 — `SRC-010_Endocrine_Society_Hypothalamic_Amenorrhea_2017.pdf` | PDF p. 2 (printed p. 1414), recommendation 3.2: energy imbalance is expressly named in the FHA management recommendation. Supports the proposed physiology concept. |
| NVE-10 | SRC-010 — `SRC-010_Endocrine_Society_Hypothalamic_Amenorrhea_2017.pdf` | PDF p. 2 (printed p. 1414), recommendation 2.4: the named laboratory analytes include LH, FSH, estradiol, AMH, prolactin, TSH, conditional total testosterone, DHEA-S, and 17-hydroxyprogesterone when late-onset congenital adrenal hyperplasia is suspected. Supports the individual analytes and the 17-hydroxyprogesterone assessment scope, not relationships among them. |
| NVE-11 | SRC-007 — `SRC-007_International_PCOS_Guideline_2023.pdf` | PDF p. 5 (printed p. 1659), Table 4, recommendations 1.2.1–1.2.2: total/free testosterone and other named androgens are used to assess biochemical hyperandrogenism. Supports `TESTOSTERONE`, `BIOCHEMICAL_HYPERANDROGENISM`, and `ANDROGEN_ASSESSMENT`. |
| NVE-12 | SRC-007 — `SRC-007_International_PCOS_Guideline_2023.pdf` | PDF p. 6 (printed p. 1660), Table 4, recommendations 1.3.1–1.3.3 and 1.4.1–1.4.4: the guideline distinguishes clinical hyperandrogenism, notes acne in isolation is a weak predictor, and identifies ultrasound markers for PCOM. The original page layout was visually checked; the acne qualification supports keeping acne as patient data rather than a separate node. |
| NVE-13 | SRC-007 — `SRC-007_International_PCOS_Guideline_2023.pdf` | PDF p. 4 (printed p. 1658), “Discussion”: the passage describes PCOS as a diagnosis using the named diagnostic framework and exclusion of other aetiologies. Supports the diagnosis concept; its criteria combination is not approved by this node review. |
| NVE-14 | SRC-011 — `SRC-011_Endocrine_Society_Hyperprolactinemia_2011.pdf` | PDF p. 2 (printed p. 274), §1.0, recommendation 1.1: serum prolactin measurement and an above-reference result are discussed as establishing hyperprolactinemia subject to the stated sampling qualification. Supports prolactin, elevated prolactin, hyperprolactinemia, and prolactin measurement. |
| NVE-15 | SRC-011 — `SRC-011_Endocrine_Society_Hyperprolactinemia_2011.pdf` | PDF p. 2 (printed p. 274), “Introduction and natural history”: the passage names prolactinomas and describes galactorrhea among possible presentations of hyperprolactinemia. Supports these separate concepts; it does not establish a prolactinoma from galactorrhea or an elevated result. |
| NVE-16 | SRC-011 — `SRC-011_Endocrine_Society_Hyperprolactinemia_2011.pdf` | PDF p. 11 (printed p. 283), §2.0, recommendations 2.1 and §3.0, recommendation 3.1: the guideline names medication use, renal failure, and hypothyroidism in the differential evaluation and explicitly discusses drug-induced hyperprolactinemia. Supports these separate condition concepts; it does not identify a cause in an individual patient. |
| NVE-17 | SRC-003 — `SRC-003_ASRM_Fertility_Evaluation_Women_2026.pdf` | PDF p. 5 (printed p. 1031), “Ovarian reserve”: the text defines diminished reserve relative to ovarian-stimulation response in comparable-age women and lists biochemical and ultrasound assessment, including FSH, estradiol, AMH, and antral follicle count. The original page layout was visually checked. |
| NVE-18 | SRC-002 — `SRC-002_NICE_NG257_Fertility_Problems_2026.pdf`; SRC-010 — `SRC-010_Endocrine_Society_Hypothalamic_Amenorrhea_2017.pdf` | SRC-002 PDF p. 18 (printed p. 18), §1.10, addresses BMI/low body weight. SRC-010 PDF p. 9 (printed p. 1421), §2.2 evidence, identifies weight and height in the FHA physical examination. Supports weight/BMI as contextual findings, not diagnoses. |
| NVE-19 | SRC-010 — `SRC-010_Endocrine_Society_Hypothalamic_Amenorrhea_2017.pdf` | PDF p. 9 (printed p. 1421), §2.1 history/evidence: the guideline calls for history focused on diet and asks about exercise/training, weight changes, and energy availability. Supports the patient-context concept, not a diagnosis. |
| NVE-20 | SRC-002 — `SRC-002_NICE_NG257_Fertility_Problems_2026.pdf`; SRC-003 — `SRC-003_ASRM_Fertility_Evaluation_Women_2026.pdf` | SRC-002 PDF p. 28 (printed p. 28), §1.18.13, identifies previous ectopic pregnancy among relevant comorbidities for tubal investigation. SRC-003 PDF p. 8 (printed p. 1034), “Tubal patency,” discusses Chlamydia antibody testing and its limits. Together these support keeping the histories as patient data, not a diagnosis or proof of obstruction. SRC-006's specific high-risk-history passage is recorded separately as NVE-31. |
| NVE-21 | SRC-008 — `SRC-008_ESHRE_Endometriosis_Guideline_2022.pdf` | PDF p. 22 (printed p. 22), Chapter I.1, recommendation 1: the guideline lists symptoms including dysmenorrhea, deep dyspareunia, and infertility as reasons to consider endometriosis; the accompanying evidence discussion notes the limits of symptom-only prediction. Supports the condition concept, not diagnosis from symptoms alone. |
| NVE-22 | SRC-006 — `SRC-006_ESHRE_Unexplained_Infertility_Guideline_2023.pdf` | PDF p. 5 (printed p. 5), “Introduction to the guideline”: the passage relates the proportion classified as unexplained to the extent of diagnostic examination and discusses absence of an identified cause. Supports the diagnostic concept and distinction from an unassessed case; no criteria-combination rule is approved here. |
| NVE-23 | SRC-004 — `SRC-004_AUA_ASRM_Male_Infertility_Guideline_2024.pdf` | PDF p. 2 (printed p. 2), “Guideline statements — Assessment,” statements 1–3: the guideline names concurrent male/female assessment and male reproductive history with semen analysis. Supports male-factor assessment and semen-analysis concepts. |
| NVE-24 | SRC-005 — `SRC-005_WHO_Semen_Laboratory_Manual_6th_Edition_2021.pdf` | PDF p. 23 (printed p. 9), Chapter 2, §2.1 “Introduction”: the manual describes standardized basic examination of human ejaculates. Supports `SEMEN_ANALYSIS` as a distinct laboratory investigation. |
| NVE-25 | SRC-002 — `SRC-002_NICE_NG257_Fertility_Problems_2026.pdf` | PDF p. 27 (printed p. 27), §§1.18.11–1.18.12, “Prolactin measurement” and “Thyroid function tests”: the recommendations identify when these investigations are offered. Supports the corresponding investigation concepts. |
| NVE-26 | SRC-010 — `SRC-010_Endocrine_Society_Hypothalamic_Amenorrhea_2017.pdf` | PDF p. 2 (printed p. 1414), recommendations 2.2–2.3: suspected FHA evaluation includes excluding pregnancy and lists β-hCG among screening laboratory tests. This passage supports pregnancy status as a relevant input; D-030 removes a standalone test node. |
| NVE-27 | SRC-010 — `SRC-010_Endocrine_Society_Hypothalamic_Amenorrhea_2017.pdf` | PDF p. 2 (printed p. 1414), recommendation 1.1: the guideline limits making the FHA diagnosis until anatomical or organic pathology of amenorrhea has been excluded. Supports the FHA diagnosis concept; the exclusion rule requires separate edge/group verification if later encoded. |
| NVE-28 | SRC-008 — `SRC-008_ESHRE_Endometriosis_Guideline_2022.pdf` | PDF p. 9 (printed p. 9), Chapter I, Recommendation 1: dysmenorrhea is among the listed symptoms for which clinicians should consider endometriosis. The recommendation supports consideration, not diagnosis; symptom-only prediction is described as weak and incomplete in the justification on PDF p. 22 (printed p. 22). |
| NVE-29 | SRC-008 — `SRC-008_ESHRE_Endometriosis_Guideline_2022.pdf` | PDF p. 9 (printed p. 9), Chapter I, Recommendation 1: deep dyspareunia is among the listed symptoms for which clinicians should consider endometriosis. The recommendation supports consideration, not diagnosis; symptom-only prediction is described as weak and incomplete in the justification on PDF p. 22 (printed p. 22). |
| NVE-30 | SRC-010 — `SRC-010_Endocrine_Society_Hypothalamic_Amenorrhea_2017.pdf` | PDF p. 4 (printed p. 1416), Background, and PDF p. 8 (printed p. 1420), recommendation 1.3 Evidence: HPA-axis activation is closely linked with reduced GnRH drive in FHA; the source also describes the final common pathway as suppression of GnRH drive. Supports only the FHA-context concept, not a general HPA-axis model. |
| NVE-31 | SRC-006 — `SRC-006_ESHRE_Unexplained_Infertility_Guideline_2023.pdf` | PDF p. 34 (printed p. 34), Tubal patency, recommendation 8 supporting text: past chlamydia infection is named among high-risk histories for tubal occlusion; the same passage distinguishes pelvic surgery, including salpingectomy for ectopic pregnancy. Supports retaining the histories as separate patient inputs, not a standalone history node or proof of current obstruction. |
| NVE-32 | SRC-003 — `SRC-003_ASRM_Fertility_Evaluation_Women_2026.pdf` | PDF p. 7 (printed p. 1033), tubal patency: HSG can document proximal or distal tubal occlusion. Supports `TUBAL_OCCLUSION_FINDING`. |
| NVE-33 | SRC-004 — `SRC-004_AUA_ASRM_Male_Infertility_Guideline_2024.pdf` | PDF p. 13, discussion of semen analysis: consistently abnormal semen parameters suggest a male factor. Supports `ABNORMAL_SEMEN_FINDING`. |
| NVE-34 | SRC-003 — `SRC-003_ASRM_Fertility_Evaluation_Women_2026.pdf`; SRC-007 — `SRC-007_International_PCOS_Guideline_2023.pdf`; SRC-010 — `SRC-010_Endocrine_Society_Hypothalamic_Amenorrhea_2017.pdf` | SRC-003 PDF p. 4 (printed p. 1030), screening for 21-hydroxylase deficiency; SRC-007 PDF p. 21 (printed p. 1675), Algorithm 1, names 17-OH progesterone; SRC-010 PDF p. 2 (printed p. 1414), recommendation 2.4. Supports `HYDROXYPROGESTERONE_MEASUREMENT`. |
| NVE-35 | SRC-002 — `SRC-002_NICE_NG257_Fertility_Problems_2026.pdf` | PDF p. 27 (printed p. 27), recommendation 1.18.10: one blood test for serum gonadotrophins (FSH and LH) with irregular menstrual cycles. Supports `GONADOTROPIN_MEASUREMENT`. |

## 5. Assessment of the preliminary 35 nodes

This section is the original assessment. Nodes removed later by D-034 are still named here.

The [fertility-graph-v0.1.json](../data/fertility-graph-v0.1.json) is a preliminary concept source, not a schema-valid inventory. It contains 35 nodes and 4 edges; its node properties use `label` rather than the finalized required `name` and omit `description`. Many node types are outside the finalized vocabulary. This inventory review does not modify or validate its edges.

| Preliminary node ID | Review outcome | Proposed node or rationale |
|---|---|---|
| `energy_imbalance` | Retained | `ENERGY_IMBALANCE` (`physiology`). |
| `hpo_axis_function` | Removed | Umbrella label is unnecessary; structures, hormones, and the ovarian-function concept represent the axis components without an organizational node. |
| `organic_or_anatomic_pathology` | Removed | Overbroad differential category, not one distinct clinical concept. Specific conditions and investigations are represented separately. |
| `hypothalamus` | Retained | `HYPOTHALAMUS` (`anatomy`). |
| `gnrh` | Retained | `GNRH` (`hormone`). |
| `pituitary_gland` | Retained | `PITUITARY_GLAND` (`anatomy`). |
| `gonadotropins` | Split | Replaced by `LH` and `FSH`; the schema and project constraints require distinct hormones. |
| `ovary` | Retained | `OVARY` (`anatomy`). |
| `estradiol` | Retained | `ESTRADIOL` (`hormone`). |
| `progesterone` | Removed as a standalone node | The ovulation-assessment concept represents the investigation; the analyte/result is recorded as patient data. Restore a hormone node only if passage review shows it adds independent graph reasoning value. |
| `ovulation` | Retained | `OVULATION` (`physiology`), distinct from its assessment. |
| `functional_hypothalamic_amenorrhea` | Retained and retyped | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` (`diagnosis`). |
| `diet_exercise_weight_history` | Split and consolidated | Replaced by `BODY_WEIGHT_CONTEXT` and `ENERGY_AVAILABILITY_CONTEXT` findings, distinct from the `ENERGY_IMBALANCE` mechanism. Dietary intake/exercise and BMI/weight history remain separate data fields within the relevant context. |
| `body_weight_bmi` | Merged | Included in `BODY_WEIGHT_CONTEXT`, with weight history retained as a distinct patient-data value. |
| `prolonged_cycle_or_amenorrhea` | Merged | Included under `MENSTRUAL_PATTERN`; amenorrhea, cycle irregularity, duration, and exact pattern remain distinct patient-data values. |
| `fha_endocrine_panel` | Removed | A condition-specific bundled panel is too broad. General, separately meaningful investigation concepts are proposed instead. |
| `pcos` | Retained and retyped | `PCOS` (`diagnosis`). |
| `androgen_excess` | Split/represented at criterion level | Replaced by `CLINICAL_HYPERANDROGENISM` and `BIOCHEMICAL_HYPERANDROGENISM`; `TESTOSTERONE` remains a separate analyte. |
| `polycystic_ovarian_morphology` | Retained and retyped | `POLYCYSTIC_OVARIAN_MORPHOLOGY` (`finding`), distinct from PCOS. |
| `thyroid_gland` | Removed by D-030 | Thyroid dysfunction, TSH, and thyroid-function assessment cover the clinical role without a standalone anatomy node. |
| `thyroid_dysfunction` | Retained | `THYROID_DYSFUNCTION` (`condition`). |
| `prolactin` | Retained | `PROLACTIN` (`hormone`). |
| `hyperprolactinemia` | Retained | `HYPERPROLACTINEMIA` (`condition`); elevated result and cause remain distinct. |
| `adrenal_glands` | Replaced | The generic anatomy node was removed; the source-supported differential concept is `CONGENITAL_ADRENAL_HYPERPLASIA` (`condition`). |
| `adrenal_androgen_excess` | Removed | The broad umbrella label was not retained. The narrower, source-named `CONGENITAL_ADRENAL_HYPERPLASIA` differential condition is represented instead, alongside the androgen-assessment investigation. |
| `diminished_ovarian_reserve` | Retained and retyped | `DIMINISHED_OVARIAN_RESERVE` (`condition`), separate from POI. |
| `ovarian_reserve_testing` | Replaced | `OVARIAN_RESERVE_ASSESSMENT` (`investigation`). Individual measures remain distinct patient-data values rather than a node per test result. |
| `uterus` | Removed by D-030 | Uterine structural findings and pelvic ultrasound cover the V6 role. |
| `submucosal_leiomyoma` | Replaced | `UTERINE_STRUCTURAL_FINDING`; avoids inventing a fibroid subtype not stated in the vignette and keeps location as patient-data detail. |
| `fallopian_tubes` | Retained | `FALLOPIAN_TUBES` (`anatomy`). |
| `tubal_patency_testing` | Retained and renamed | `TUBAL_PATENCY_ASSESSMENT` (`investigation`); method and result remain patient data. |
| `tubal_factor_infertility` | Retained | `TUBAL_FACTOR_INFERTILITY` (`condition`). |
| `endometriosis` | Retained | `ENDOMETRIOSIS` (`condition`). |
| `semen_analysis` | Retained | `SEMEN_ANALYSIS` (`investigation`). |
| `male_factor_infertility` | Retained | `MALE_FACTOR_INFERTILITY` (`condition`). |

### 5.1. Additional nodes and justification

The following candidates are new relative to the 35-node preliminary set. Their evidence status and reviewed passage references are recorded in Section 4; the source IDs in this historical rationale table are not evidence citations.

| New candidate | Why it is proposed | Candidate sources |
|---|---|---|
| `OVARIAN_FUNCTION` | Preserves ovarian activity as a concept distinct from reserve assessment and ovulation, as required by the clinical constraints. | SRC-003, SRC-009, SRC-010 |
| `LH`, `FSH` | Splits the preliminary combined gonadotropin node to preserve distinct hormone concepts and vignette results. | SRC-003, SRC-009, SRC-010 |
| `AMH`, `TSH`, `TESTOSTERONE` | Provides separate analyte concepts used in the vignette and ovarian/thyroid/androgen scope; numerical results remain patient data. | SRC-003, SRC-007, SRC-009, SRC-010, SRC-011 |
| `MENSTRUAL_PATTERN`, `OVULATORY_DYSFUNCTION` | Covers menstrual observations without conflating them with ovulatory function or diagnosis criteria. | SRC-003, SRC-007, SRC-009, SRC-010 |
| `CLINICAL_HYPERANDROGENISM`, `BIOCHEMICAL_HYPERANDROGENISM` | Preserves the specified clinical/biochemical distinction. Acne remains a patient-data value; the source says acne in isolation is a weak predictor, so a separate node is unnecessary. | SRC-007 |
| `ELEVATED_PROLACTIN`, `GALACTORRHEA`, `PROLACTINOMA` | Separates analyte, reported result, symptom, and possible specific diagnosis in the V3 reasoning boundary. | SRC-011 |
| `PREMATURE_OVARIAN_INSUFFICIENCY` | Required diagnosis distinct from ovarian reserve findings and diminished reserve. | SRC-009, SRC-003 |
| `PREGNANCY_TEST`, `THYROID_FUNCTION_ASSESSMENT`, `PROLACTIN_MEASUREMENT`, `ANDROGEN_ASSESSMENT`, `OVULATION_ASSESSMENT`, `PELVIC_ULTRASOUND` | The historical proposal added discrete investigation concepts. `PREGNANCY_TEST` is removed by D-030; pregnancy status remains patient data. | SRC-002, SRC-003, SRC-007, SRC-008, SRC-010, SRC-011 |
| `BODY_WEIGHT_CONTEXT`, `ENERGY_AVAILABILITY_CONTEXT` | Keeps patient context distinct from the energy-imbalance mechanism and from BMI or exercise being treated as a diagnosis. | SRC-010 |
| `UTERINE_STRUCTURAL_FINDING` | Provides a compact finding concept for the structural observation required by V6; exact lesion and location remain patient-data values. | SRC-002, SRC-003 |
| `TUBAL_RISK_HISTORY` | Removed as a standalone node. Previous ectopic pregnancy and chlamydia history remain patient-data values; SRC-002 and SRC-006 support their relevance to assessment, not proof of obstruction. | SRC-002, SRC-006 |
| `CONGENITAL_ADRENAL_HYPERPLASIA` | Replaces the generic adrenal anatomy node with a source-named alternative cause relevant to the androgen-excess differential. | SRC-007, SRC-010 |
| `DRUG_INDUCED_HYPERPROLACTINEMIA`, `RENAL_FAILURE` | Adds two source-named differential condition concepts required to represent causes considered in the approved hyperprolactinemia guideline. | SRC-011 |
| `MALE_FACTOR_INFERTILITY`, `UNEXPLAINED_INFERTILITY` | Preserves male-factor evaluation and the separate diagnosis-of-exclusion concept required by scope and vignette coverage. | SRC-004, SRC-005, SRC-006, SRC-002, SRC-003 |
| `DYSMENORRHEA`, `DEEP_DYSPAREUNIA` | Distinct patient findings needed to represent the guideline-supported symptoms that prompt consideration of endometriosis; neither is diagnostic. | SRC-008 |
| `HPA_AXIS_ACTIVATION` | Narrow FHA-context physiology concept for the source-described association between HPA-axis activation and reduced GnRH drive. | SRC-010 |

## 6. Vignette coverage matrix

This matrix describes concept coverage only. It does not create evidence or relationships.

| Vignette | Relevant concepts | Candidate node IDs | Remaining node-coverage gaps |
|---|---|---|---|
| V1 | Irregular/prolonged cycles, ovulatory dysfunction, clinical and biochemical androgen findings, acne/hirsutism distinction, PCOM, PCOS, relevant alternative endocrine assessment, partner semen result | `MENSTRUAL_PATTERN`, `OVULATORY_DYSFUNCTION`, `CLINICAL_HYPERANDROGENISM`, `BIOCHEMICAL_HYPERANDROGENISM`, `TESTOSTERONE`, `POLYCYSTIC_OVARIAN_MORPHOLOGY`, `PCOS`, `ANDROGEN_ASSESSMENT`, `HYDROXYPROGESTERONE_MEASUREMENT`, `GONADOTROPIN_MEASUREMENT`, `THYROID_DYSFUNCTION`, `CONGENITAL_ADRENAL_HYPERPLASIA`, `SEMEN_ANALYSIS` | Alternative causes remain unexcluded; LG002 is not retained as a complete PCOS rule. Hirsutism and acne remain patient-data values. |
| V2 | Amenorrhea, exercise/weight/energy context, hypothalamic-pituitary-ovarian concepts, LH/FSH/estradiol, pregnancy, prolactin and thyroid assessment, FHA and HPA-axis relationship | `MENSTRUAL_PATTERN`, `BODY_WEIGHT_CONTEXT`, `ENERGY_AVAILABILITY_CONTEXT`, `ENERGY_IMBALANCE`, `HYPOTHALAMUS`, `PITUITARY_GLAND`, `GNRH`, `HPA_AXIS_ACTIVATION`, `LH`, `FSH`, `OVARIAN_FUNCTION`, `OVULATION`, `ESTRADIOL`, `PROLACTIN`, `PROLACTIN_MEASUREMENT`, `TSH`, `THYROID_FUNCTION_ASSESSMENT`, `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA`, `SEMEN_ANALYSIS` | Pregnancy result remains patient data; the negative result is known in this vignette. FHA remains a diagnosis of exclusion and no complete FHA logical group is proposed. |
| V3 | Irregular cycles, elevated prolactin, galactorrhea, thyroid differential, avoid presuming prolactinoma | `MENSTRUAL_PATTERN`, `PROLACTIN`, `PROLACTIN_MEASUREMENT`, `GALACTORRHEA`, `PITUITARY_GLAND`, `THYROID_DYSFUNCTION`, `THYROID_FUNCTION_ASSESSMENT`, `OVULATORY_DYSFUNCTION`, `OVULATION_ASSESSMENT`, `GONADOTROPIN_MEASUREMENT`, `HYPERPROLACTINEMIA`, `PROLACTINOMA`, `DRUG_INDUCED_HYPERPROLACTINEMIA`, `RENAL_FAILURE`, `SEMEN_ANALYSIS` | Cause, exact prolactin value, and sampling conditions remain unknown. Removed thyroid anatomy does not affect the thyroid-dysfunction differential. |
| V4 | Regular but shortened cycles, AMH/FSH/AFC results, ovarian reserve versus POI, untested partner | `MENSTRUAL_PATTERN`, `AMH`, `FSH`, `OVARIAN_RESERVE_ASSESSMENT`, `OVARIAN_FUNCTION`, `DIMINISHED_OVARIAN_RESERVE`, `PREMATURE_OVARIAN_INSUFFICIENCY`, `MALE_FACTOR_INFERTILITY`, `SEMEN_ANALYSIS` | AFC values, age, and cycle details remain patient-data values rather than nodes. The ovarian-reserve concept and its distinction from POI are supported; any diagnostic combination remains unverified for graph rules. |
| V5 | Regular cycles, ovulation assessment, chlamydia/ectopic histories, tubal assessment, semen result | `MENSTRUAL_PATTERN`, `OVULATION`, `OVULATION_ASSESSMENT`, `TUBAL_PATENCY_ASSESSMENT`, `TUBAL_OCCLUSION_FINDING`, `TUBAL_FACTOR_INFERTILITY`, `SEMEN_ANALYSIS` | Histories are separate patient inputs; SRC-006 identifies past chlamydia infection among high-risk histories and SRC-002 identifies previous ectopic pregnancy as relevant. Neither proves obstruction; patency remains unassessed. |
| V6 | Heavy bleeding, ovulation, HSG patency result, fibroid and cavity relation, semen result | `MENSTRUAL_PATTERN`, `OVULATION`, `OVULATION_ASSESSMENT`, `TUBAL_PATENCY_ASSESSMENT`, `UTERINE_STRUCTURAL_FINDING`, `UTERINE_FACTOR_INFERTILITY`, `PELVIC_ULTRASOUND`, `SEMEN_ANALYSIS` | The structural finding and ultrasound remain represented without a separate uterus node. Heavy bleeding and lesion location remain patient data; no causal attribution is made. |
| V7 | Dysmenorrhea/deep dyspareunia, suspected endometriosis, ovulation, AMH, patent tubes, untested partner | `DYSMENORRHEA`, `DEEP_DYSPAREUNIA`, `ENDOMETRIOSIS`, `OVULATION`, `OVULATION_ASSESSMENT`, `AMH`, `OVARIAN_RESERVE_ASSESSMENT`, `TUBAL_PATENCY_ASSESSMENT`, `MALE_FACTOR_INFERTILITY`, `SEMEN_ANALYSIS` | Both symptoms support consideration only, not diagnosis. Pelvic ultrasound is relevant but unreported; negative imaging would not exclude all endometriosis. Partner remains unassessed. |

## 7. Six focus-area coverage

| Focus area | Candidate coverage | Assessment |
|---|---|---|
| Hypothalamus | `HYPOTHALAMUS`, `GNRH`, `PITUITARY_GLAND`, `LH`, `FSH`, `OVARIAN_FUNCTION`, `OVULATION`, `ENERGY_IMBALANCE`, `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA`, `HPA_AXIS_ACTIVATION` | FHA-specific central mechanisms and HPA activation/reduced GnRH-drive association are represented; no general HPA physiology is implied. |
| Pituitary gland | `PITUITARY_GLAND`, `LH`, `FSH`, `PROLACTIN`, `GALACTORRHEA`, `HYPERPROLACTINEMIA`, `PROLACTINOMA`, `PROLACTIN_MEASUREMENT` | Separates structures, analyte, finding, condition, possible cause, and test. |
| Thyroid | `TSH`, `THYROID_DYSFUNCTION`, `THYROID_FUNCTION_ASSESSMENT` | Supports the vignette differential without a separate thyroid-anatomy node or treating symptoms as disease. |
| Adrenal glands and HPA axis | `CONGENITAL_ADRENAL_HYPERPLASIA`, `ANDROGEN_ASSESSMENT`, `TESTOSTERONE`, `BIOCHEMICAL_HYPERANDROGENISM`, `HPA_AXIS_ACTIVATION` | SRC-007 supports a limited androgen-excess differential (including CAH and targeted androgen testing); SRC-010 supports HPA activation associated with reduced GnRH drive in FHA. No generic adrenal or HPA model is proposed. |
| Ovary | `OVARIAN_FUNCTION`, `OVULATION`, `AMH`, `FSH`, `ESTRADIOL`, `OVARIAN_RESERVE_ASSESSMENT`, `POLYCYSTIC_OVARIAN_MORPHOLOGY`, `PCOS`, `DIMINISHED_OVARIAN_RESERVE`, `PREMATURE_OVARIAN_INSUFFICIENCY` | Preserves function, ovulation, morphology, reserve assessment, and distinct diagnoses. AFC and values remain separately recorded patient data. |
| Weight and energy | `BODY_WEIGHT_CONTEXT`, `ENERGY_AVAILABILITY_CONTEXT`, `ENERGY_IMBALANCE` | Separates BMI/weight information and intake/exercise history from the proposed physiological mechanism; neither context is itself a diagnosis. |

All six focus areas have source-supported, scope-limited concept coverage. Adrenal coverage is limited to the named CAH differential and its 17-hydroxyprogesterone test and the separate FHA-specific HPA-axis relationship; the inventory does not claim general adrenal-androgen physiology. The node concepts listed for these areas are passage-supported; this finding does not verify any relationship between them. The separate V5 tubal-risk-history limitation is recorded above.

## 8. Structural and sufficiency assessment

- **Count:** 54 active approved nodes; the maximum is 55 and not a quota.
- **Schema:** All proposed IDs use the schema's uppercase underscore convention. Node types are restricted to `anatomy`, `physiology`, `hormone`, `finding`, `investigation`, `condition`, and `diagnosis`.
- **Patient details versus graph concepts:** Exact cycle pattern/duration, pregnancy status, previous chlamydia/ectopic histories, hormonal-therapy use, hirsutism, BMI values, weight changes, diet/exercise details, AFC value, tubal test method/result, fibroid location, dysmenorrhea, and deep dyspareunia remain patient-data facts. The two pain concepts additionally have distinct graph finding nodes.
- **Test suggestion capacity:** Distinct investigation nodes are retained where they address different assessment domains. Individual analytes/results are represented as patient data and/or existing hormone/finding concepts rather than multiplying test nodes.
- **Edge capacity:** The 54 concepts provide endpoints for the approved 59 evidence-supported relationships. The edge maximum is 60, not a quota; each edge is independently recorded in [edge-inventory.md](./edge-inventory.md).
- **Node evidence:** All 54 active nodes are `VERIFIED`; removed candidates and their reasons are recorded in Section 4. Exact source passages are listed in the evidence register. Node verification does not verify edges or logical-group rules.
- **PDF review limitations:** The PCOS guideline Table 4 pages used for node definitions (SRC-007 PDF pp. 5–6) and the relevant multi-column passages in SRC-003 (PDF pp. 2, 5–7) and SRC-010 (PDF pp. 8–9) were visually checked against the originals. In SRC-005, PDF pp. 2 and 291 have no extractable text and p. 292 contains only a small image; none is cited here. No outstanding manual layout review is needed for the passages cited in this inventory. Other complex tables or algorithms not cited here must be visually checked before they are used as evidence in a later phase.

## 9. Serialization status

1. The approved node set contains 54 unique nodes, below the maximum of 55.
2. The source-supported chlamydia/ectopic history is relevant to assessment, not proof of obstruction; minimal field mapping is in [edge-inventory.md](./edge-inventory.md).
3. Node passage verification is recorded in Section 4; it does not replace edge-level evidence verification.
4. Serialize the approved IDs, names, types, and definitions without changing their meaning.
