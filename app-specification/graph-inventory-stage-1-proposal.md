# Stage 1 Proposal: Final Graph Inventory

**Status: Approved by the Project Owner on 2026-12-26, with all 12 decisions of Section 5.10.** Stage 2 applied it to the graph, mappings and specifications (graph decision D-034, [amendment record](specifications/02-reasoning-engine/reference-range-and-next-step-amendment.md)). It is implemented with TASK-058 to TASK-068. The text below is the approved proposal, unchanged; "today" means the state before Stage 2.

This document replaces the inventory in the [graph audit](knowledge-graph-audit.md) and the counts in the knowledge additions draft (superseded, not kept in the repository). The [amendment](specifications/02-reasoning-engine/reference-range-and-next-step-amendment.md) describes range comparison and texts in more detail.

**How to read it**

- **Fact:** a guideline passage, the graph file, or behavior observed on the running backend.
- **Recommendation:** my proposal, always marked.
- **Expected:** worked out by hand from the proposed rules. **Not implemented and not tested.**
- Pages are PDF pages. New edge numbers E058 to E071 are provisional; E059 is not used.

## 1. Result

| | Today | Recommended |
|---|---|---|
| Typed edges | 57 | **59** |
| Nodes | 52 | **54** |
| Logical groups | 1 | 2 (with decision D3) |

1. **Of the four disputed edges, E004 and E038 should stay. E050 and E051 can go.**
2. **The same test found two more losses in the 55-edge version.** It dropped the concept of ovulation (E002) and the effect of prolactin on GnRH. Both were given up to save an edge.
3. **This gives 59 edges, but not the same 59 as "55 plus the four".** Every clinical statement stays. Only duplicates and statements without content go.
4. **55 and 59 give the same candidate causes and the same tests in all seven vignettes.** The difference is explanation and completeness.
5. **The rules matter more than the count.** Most of the improvement comes from the next-step rule, the classification fields and the missing-classification message.

## 2. The assignment's limit

> "Build the graph as a data file: JSON, YAML or CSV, with 25 to 50 typed edges."

**Fact.** The assignment does not define "typed edge" and makes no exception for contextual or unevaluated relationships. **All relationships in the file count.** Evidence references, conditions and logical groups do not: they are properties or combinations of edges.

It also asks: "Cover the hormonal axis in depth: hypothalamus, pituitary, thyroid, adrenal glands, ovary and weight."

## 3. Current inventory

**Fact.** 52 nodes, 57 edges, 1 logical group (LG001: E014 or E015, for PCOS), 76 evidence references. 14 edges can support a cause or an intermediate finding, and 6 can lead to a test.

| Primary category | Edges |
|---|---|
| Cause-supporting | 18, of which 13 work today |
| Investigation-discovery | 10, of which 6 work today |
| Contextual or explanatory | 16 |
| Redundant | 6, of which E012 works today |
| Incorrect structure | 7 |
| **Total** | **57** |

"Incorrect structure" means a wrong direction, start or target. The cited passages are real.

| Edge | Relationship | Category | Affects results today | Reason | Proposal |
|---|---|---|---|---|---|
| E001 | `MENSTRUAL_PATTERN` → indicates → `OVULATORY_DYSFUNCTION` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E002 | `OVULATION_ASSESSMENT` → assesses → `OVULATION` | Contextual | No | Names the process; it can never be an open question | Keep; E058 is added |
| E003 | `ENERGY_AVAILABILITY_CONTEXT` → indicates → `ENERGY_IMBALANCE` | Contextual | No | Exercise history alone proves nothing | Keep |
| E004 | `ENERGY_IMBALANCE` → may_contribute_to → `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | Contextual | No | Needs a doctor's judgment that there is a deficit | Keep |
| E005 | `BODY_WEIGHT_CONTEXT` → associated_with → `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | Contextual | No | Weight history alone proves nothing | Keep |
| E006 | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` → involves → `GNRH` | Contextual | No | Explains the hormonal axis; not patient evidence | Keep |
| E007 | `GNRH` → regulates → `LH` | Contextual | No | Explains the hormonal axis; not patient evidence | Keep |
| E008 | `GNRH` → regulates → `FSH` | Contextual | No | Explains the hormonal axis; not patient evidence | Keep |
| E009 | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` → involves → `MENSTRUAL_PATTERN` | Redundant | No | See Section 4 | Remove |
| E010 | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` → involves → `OVULATORY_DYSFUNCTION` | Contextual | No | Runs from cause to effect; the engine has no rule for that | Correct the type |
| E011 | `LH` → supports → `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E012 | `FSH` → supports → `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | Redundant | Yes, cause | Always satisfied together with E013 | Remove |
| E013 | `ESTRADIOL` → supports → `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E014 | `CLINICAL_HYPERANDROGENISM` → supports → `PCOS` | Cause-supporting | No | No input reaches the source node (D-032), and no condition | Keep; decision P12 |
| E015 | `BIOCHEMICAL_HYPERANDROGENISM` → supports → `PCOS` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E016 | `OVULATORY_DYSFUNCTION` → supports → `PCOS` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E017 | `POLYCYSTIC_OVARIAN_MORPHOLOGY` → supports → `PCOS` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E018 | `ANDROGEN_ASSESSMENT` → assesses → `BIOCHEMICAL_HYPERANDROGENISM` | Investigation-discovery | Yes, test | The target can become an open question | Keep |
| E019 | `PELVIC_ULTRASOUND` → assesses → `POLYCYSTIC_OVARIAN_MORPHOLOGY` | Investigation-discovery | No; links a result to its test | The target never becomes an open question | Keep |
| E020 | `AMH` → indicates → `POLYCYSTIC_OVARIAN_MORPHOLOGY` | Cause-supporting | No | No condition; the source requires assay-specific thresholds | Keep |
| E021 | `ANDROGEN_ASSESSMENT` → assesses → `CONGENITAL_ADRENAL_HYPERPLASIA` | Investigation-discovery | No | Discovery is blocked; a testosterone result would hide the different 17-OH progesterone test | Replace by E069 |
| E022 | `TESTOSTERONE` → indicates → `BIOCHEMICAL_HYPERANDROGENISM` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E023 | `PITUITARY_GLAND` → produces → `PROLACTIN` | Contextual | No | Explains the hormonal axis; not patient evidence | Keep |
| E024 | `PROLACTIN_MEASUREMENT` → assesses → `PROLACTIN` | Redundant | No; links a result to its test | See Section 4 | Remove |
| E025 | `PROLACTIN_MEASUREMENT` → assesses → `HYPERPROLACTINEMIA` | Investigation-discovery | Yes, test | The target can become an open question | Keep |
| E026 | `ELEVATED_PROLACTIN` → indicates → `HYPERPROLACTINEMIA` | Cause-supporting | Yes, cause | Has a condition the engine can check | Replace by E068 |
| E027 | `HYPERPROLACTINEMIA` → associated_with → `GALACTORRHEA` | Incorrect | No | Runs from condition to symptom, so the symptom cannot count | Replace by E060 |
| E028 | `HYPERPROLACTINEMIA` → associated_with → `MENSTRUAL_PATTERN` | Incorrect | No | The source names ovulatory dysfunction as the effect | Replace by E061 |
| E029 | `PROLACTINOMA` → may_contribute_to → `HYPERPROLACTINEMIA` | Contextual | No | Names a possible cause; the engine has no rule for that | Keep |
| E030 | `RENAL_FAILURE` → may_contribute_to → `HYPERPROLACTINEMIA` | Contextual | No | Names a possible cause; no input or test exists | Keep |
| E031 | `THYROID_DYSFUNCTION` → may_contribute_to → `HYPERPROLACTINEMIA` | Contextual | No | Names a possible cause; the engine has no rule for that | Keep |
| E032 | `THYROID_FUNCTION_ASSESSMENT` → assesses → `THYROID_DYSFUNCTION` | Investigation-discovery | No | Discovery is blocked, and the target never opens | Keep; add evidence |
| E033 | `THYROID_FUNCTION_ASSESSMENT` → assesses → `TSH` | Redundant | No | See Section 4 | Remove |
| E034 | `DRUG_INDUCED_HYPERPROLACTINEMIA` → inhibits → `GNRH` | Incorrect | No | Wrong start node | Replace by E071 |
| E035 | `MENSTRUAL_PATTERN` → supports → `PREMATURE_OVARIAN_INSUFFICIENCY` | Cause-supporting | No | No condition; the criterion exists only as text | Keep |
| E036 | `FSH` → indicates → `PREMATURE_OVARIAN_INSUFFICIENCY` | Cause-supporting | No | No condition; the criterion exists only as text | Keep |
| E037 | `ESTRADIOL` → supports → `PREMATURE_OVARIAN_INSUFFICIENCY` | Cause-supporting | No | No condition; the source calls estradiol additional confirmation only | Keep |
| E038 | `PREMATURE_OVARIAN_INSUFFICIENCY` → involves → `OVARIAN_FUNCTION` | Contextual | No | States the definition of POI | Keep |
| E039 | `OVARIAN_RESERVE_ASSESSMENT` → assesses → `DIMINISHED_OVARIAN_RESERVE` | Investigation-discovery | Yes, test | The target can become an open question | Keep |
| E040 | `PELVIC_ULTRASOUND` → assesses → `UTERINE_STRUCTURAL_FINDING` | Investigation-discovery | No; links a result to its test | The target never becomes an open question | Keep |
| E041 | `TUBAL_PATENCY_ASSESSMENT` → assesses → `TUBAL_FACTOR_INFERTILITY` | Investigation-discovery | Yes, test | The target can become an open question | Keep |
| E042 | `SEMEN_ANALYSIS` → assesses → `MALE_FACTOR_INFERTILITY` | Investigation-discovery | Yes, test | The target can become an open question | Keep |
| E043 | `PELVIC_ULTRASOUND` → assesses → `ENDOMETRIOSIS` | Investigation-discovery | Yes, test | The target can become an open question | Keep |
| E044 | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` → involves → `HYPOTHALAMUS` | Contextual | No | Explains the hormonal axis; not patient evidence | Keep |
| E045 | `MENSTRUAL_PATTERN` → supports → `UNEXPLAINED_INFERTILITY` | Contextual | Shown as unresolved | Couple-level evaluation is not defined | Keep |
| E046 | `OVULATION_ASSESSMENT` → supports → `UNEXPLAINED_INFERTILITY` | Incorrect | Shown as unresolved | As E047; the second route for the same domain as E045 | Keep the link; a condition is missing |
| E047 | `TUBAL_PATENCY_ASSESSMENT` → supports → `UNEXPLAINED_INFERTILITY` | Incorrect | Shown as unresolved | Starts at a test, but the source needs its normal result | Keep the link; a condition is missing |
| E048 | `PELVIC_ULTRASOUND` → supports → `UNEXPLAINED_INFERTILITY` | Incorrect | Shown as unresolved | Starts at a test, but the source needs its normal result | Keep the link; a condition is missing |
| E049 | `SEMEN_ANALYSIS` → supports → `UNEXPLAINED_INFERTILITY` | Incorrect | Shown as unresolved | Starts at a test, but the source needs its normal result | Keep the link; a condition is missing |
| E050 | `OVARIAN_FUNCTION` → involves → `OVARY` | Redundant | No | Says that ovarian function involves the ovary | Remove |
| E051 | `TUBAL_PATENCY_ASSESSMENT` → assesses → `FALLOPIAN_TUBES` | Redundant | No | Same test and meaning as E041 | Remove |
| E052 | `DYSMENORRHEA` → supports → `ENDOMETRIOSIS` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E053 | `DEEP_DYSPAREUNIA` → supports → `ENDOMETRIOSIS` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E054 | `HPA_AXIS_ACTIVATION` → associated_with → `GNRH` | Contextual | No | Explains the hormonal axis; not patient evidence | Keep |
| E055 | `AMH` → supports → `DIMINISHED_OVARIAN_RESERVE` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E056 | `CHLAMYDIA_INFECTION_HISTORY` → supports → `TUBAL_FACTOR_INFERTILITY` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |
| E057 | `ECTOPIC_PREGNANCY_HISTORY` → supports → `TUBAL_FACTOR_INFERTILITY` | Cause-supporting | Yes, cause | Has a condition the engine can check | Keep |

## 4. Vignette-driven functional coverage

**Common to all.** Age, trying duration, acne, hirsutism, progesterone, pregnancy test and antral follicle count are recorded but not connected to the graph. The menstrual pattern is loaded as text only; without a classification no menstrual relationship can be satisfied.

"Work-up not recorded" lists the domains needed before infertility can be called unexplained: ovulation, tubes, uterus, semen (SRC-006 p. 8; SRC-001 p. 9). It is a checklist, not a suggestion to order a test.

### Vignette 1: PCOS

| Question | Answer |
|---|---|
| Established in the vignette | Age 29, trying 14 months. Periods every 35 to 60 days, acne, excess hair, BMI 31. Polycystic ovaries on ultrasound, testosterone raised. Partner's semen normal. "No other blood tests yet" |
| Usable today | Polycystic ovaries, raised testosterone |
| Needs the doctor | Classify the periods as infrequent |
| Expected cause | **PCOS.** The definition "requires the presence of two of the following": androgen excess, ovulatory dysfunction, polycystic ovaries (SRC-007 p. 4). Two are present, three after the classification |
| Expected next steps | **TSH, prolactin, 17-OH progesterone, and FSH with LH.** SRC-007 p. 21, Algorithm 1: exclusion of other causes = TSH, prolactin, 17-OH progesterone, FSH |
| Further sources | Prolactin: SRC-003 p. 4, "is indicated in the setting of galactorrhea, oligomenorrhea, or amenorrhea". 17-OH progesterone: SRC-003 p. 4, "in those with clinical signs of androgen excess". FSH and LH: SRC-002 p. 27, rec. 1.18.10 |
| Guidelines differ | TSH: NICE offers it only with symptoms of thyroid disease (SRC-002 p. 27, rec. 1.18.12). ASRM counts "oligo-ovulation/anovulation" as such a reason (SRC-003 p. 4) |
| Limits the conclusion | The other causes are not excluded |
| Suppressed | Testosterone, ultrasound for ovaries, semen analysis: results recorded |
| Work-up not recorded | Tubes, uterus |
| Coverage | Today no next step. Needs E061, E063, E069 and E070 |

### Vignette 2: Functional hypothalamic amenorrhea (FHA)

| Question | Answer |
|---|---|
| Established in the vignette | Age 24, trying 12 months. No period for 8 months, runs 70 km a week, BMI 18. Pregnancy test negative. LH, FSH and estradiol low. Prolactin and TSH normal. Partner's semen normal |
| Usable today | LH, FSH, estradiol and prolactin with their classifications |
| Needs the doctor | Classify the periods as absent |
| Expected cause | **FHA.** SRC-003 p. 4: "low or normal FSH, low estradiol" distinguishes hypothalamic amenorrhea. SRC-010 p. 10 describes the same profile |
| PCOS | **To consider, not supported and not excluded.** One of three features is present; the definition requires two (Section 5.5). Today it stands equal to FHA |
| Expected next steps | **None from the graph, with a reason:** TSH and prolactin, which SRC-010 p. 10 recommends, are recorded |
| Guidelines differ | Testosterone and 17-OH progesterone: SRC-003 p. 7, Table 4, checks them with "signs of androgen excess or oligoamenorrhea". SRC-010 p. 10 limits testosterone to clinical hyperandrogenism, and 17-OH progesterone to suspected adrenal hyperplasia. The vignette does not mention either sign. SRC-007 p. 21, step 3, requests an ultrasound if only irregular cycles are present, but asks to exclude a hypothalamic cause first, which is what this profile shows. Shown as a note, not as a suggestion |
| Limits the conclusion | FHA "is a diagnosis of exclusion" (SRC-010 p. 1). Free T4, weight history and stress are not recorded |
| Outside the graph | A progestin challenge and, after 6 months without periods, bone density (SRC-010 p. 2, rec. 2.5 and 2.7). They do not separate the causes represented here. Named as a known limit |
| Work-up not recorded | Tubes, uterus |

**Why no cause appears today.** E011 and E013 both require absent periods. "No period for 8 months" is loaded as text, and the application never interprets text.

- **It is an intentional rule, not a reasoning error.** The engine correctly answers "indeterminate". FHA is then listed only as an open question.
- **The defect is in the presentation.** Nothing tells the doctor that one missing choice holds back the result.
- **Before the classification, the application should show:** "Functional hypothalamic amenorrhea cannot be evaluated yet. Classify the menstrual pattern: No period for 8 months." It should link to that record.
- **After it:** FHA supported by LH and by estradiol with FSH.

### Vignette 3: Hyperprolactinemia

| Question | Answer |
|---|---|
| Established in the vignette | Age 32, trying 18 months. Irregular periods for a year, milky discharge, tired, gaining weight, feels cold. Prolactin mildly raised. Partner's semen normal. "No other blood tests yet" |
| Usable today | Raised prolactin. The discharge is mapped, but has no effect |
| Needs the doctor | Classify the periods; "irregular" is not available as a choice |
| Expected cause | **Hyperprolactinemia** (SRC-011 p. 2), with the discharge as second support (SRC-011 p. 2; SRC-003 p. 4) |
| Not a cause | Thyroid dysfunction. Tiredness, cold and weight gain are symptoms, not evidence of the disease. It is a cause *to exclude* |
| Expected next steps | **Thyroid function: yes.** SRC-011 p. 3 recommends "excluding medication use, renal failure, hypothyroidism, and parasellar tumors". NICE agrees if the doctor regards the symptoms as thyroid symptoms. **FSH with LH** once the periods are classified as irregular (SRC-002 p. 27, rec. 1.18.10). **Ovulation assessment** in the same case (SRC-002 p. 26, rec. 1.18.8). ASRM does not require it "when the history is clearly abnormal or normal" (SRC-003 p. 7), so the note must say so |
| Other causes named | Medication, renal failure, prolactinoma. **No test in the graph; the doctor checks them.** Edges E029, E030, E062 |
| Limits the conclusion | The cause of the raised prolactin is open |
| Suppressed | Prolactin: result recorded |
| Work-up not recorded | Tubes, uterus |

### Vignette 4: Diminished ovarian reserve

| Question | Answer |
|---|---|
| Established in the vignette | Age 38, trying 7 months. Regular cycles, shortened from 29 to 24 days. AMH low, FSH raised on day 3, follicle count 4. Partner not yet tested |
| Usable today | Low AMH. Raised FSH is recorded, but supports nothing |
| Needs the doctor | Classify the periods as regular |
| Expected cause | **Diminished ovarian reserve,** by AMH (SRC-003 p. 5). It describes the expected response to stimulation. "Ovarian reserve is a poor predictor of fertility" (SRC-003 p. 7), so it must not be shown as the explanation of infertility |
| FSH and follicle count | SRC-003 p. 5 lists both as reserve tests, but the approved passages give no limit for them. NICE says not to use FSH as a predictor (SRC-002 p. 26, rec. 1.18.5). **No relationship proposed.** The application should say "recorded, not used" with this reason |
| Premature ovarian insufficiency | Not supported: it needs absent or irregular periods (SRC-009 p. 4) |
| Expected next steps | **Semen analysis.** SRC-004 p. 2, statements 1 and 2: assess both partners at the same time, with one or more semen analyses. Evaluation is due after 6 months at 35 or older (SRC-003 p. 1) |
| Guidelines differ | Ovulation test with regular cycles: note only ([amendment record](specifications/02-reasoning-engine/reference-range-and-next-step-amendment.md), Section 6.3) |
| Limits the conclusion | The male partner is unknown, not normal |
| Suppressed | Ovarian reserve tests: AMH recorded |
| Work-up not recorded | Tubes, uterus, semen |

### Vignette 5: Tubal factor

| Question | Answer |
|---|---|
| Established in the vignette | Age 31, trying 2 years. Regular cycles, chlamydia treated at 22, ectopic pregnancy at 27. Ovulation confirmed. Partner's semen normal |
| Usable today | Chlamydia, ectopic pregnancy |
| Needs the doctor | Classify the periods as regular (not decisive) |
| Expected cause | **Tubal factor, from risk history only.** SRC-006 p. 34: "High risk for tubal occlusion includes past chlamydia infection". Not an established blockage |
| Expected next steps | **Tubal patency assessment.** SRC-006 p. 8, rec. 9: "In patients at high-risk for tubal abnormality, visual demonstration of tubal patency is necessary" |
| Guidelines differ on the method | WHO: HSG or HyCoSy (SRC-001 p. 7). NICE: laparoscopy and dye after an ectopic pregnancy (SRC-002 p. 28, rec. 1.18.15) |
| Limits the conclusion | The state of the tubes |
| Suppressed | Ovulation assessment: progesterone recorded. Semen analysis: recorded |
| Work-up not recorded | Tubes, uterus |

### Vignette 6: Uterine factor

| Question | Answer |
|---|---|
| Established in the vignette | Age 34, trying 15 months. Regular cycles, heavy periods. Ovulation confirmed, tubes open, partner's semen normal. **"a 3 cm fibroid bulging into the uterine cavity"** |
| Is cavity involvement documented? | **Yes, in the vignette's own words.** But the application receives it as text and must not interpret it |
| Needs the doctor | Classify the uterine finding as affecting the cavity |
| Expected before the classification | No supported cause: "A uterine finding is recorded. Classify whether it affects the cavity." |
| Expected after it | **Uterine factor, as a possible cause.** SRC-003 p. 6: findings in the cavity such as "submucous myomas, synechiae) that may impact reproduction". The effect in this patient is not established |
| Expected next steps | **None.** The finding is already described. Your decision against a further cavity assessment stands. The entry says that it is for the doctor to assess |
| Suppressed | Tubes: performed. Ovulation and semen: recorded |
| Work-up not recorded | None. All domains have a record, and the uterus is not normal, so **unexplained infertility does not apply** |
| Coverage | Needs E067, one classification field, and the message above |

### Vignette 7: Endometriosis

| Question | Answer |
|---|---|
| Established in the vignette | Age 33, trying 16 months. Regular cycles, severe period pain, deep pain during intercourse. Ovulation confirmed, AMH normal, tubes open on HyCoSy. Partner not yet tested |
| Usable today | Both symptoms |
| Needs the doctor | Classify the periods as regular (not decisive) |
| Expected cause | **Endometriosis, to be considered.** SRC-008 p. 9, rec. 1, names both symptoms and infertility |
| Expected next steps | **Pelvic ultrasound:** SRC-008 p. 9, rec. 5, "Clinicians are recommended to use imaging (US or MRI)". A negative result does not exclude endometriosis. **Semen analysis:** as in vignette 4 |
| Limits the conclusion | No imaging for endometriosis. HyCoSy is an ultrasound of the tubes; the vignette does not say that endometriosis was looked for |
| Suppressed | Tubes: performed. Ovulation: recorded. Reserve: AMH recorded |
| Work-up not recorded | Uterus, semen |

## 5. Final decision section

### 5.1 Final inventory

#### The 59 edges

"Function" describes the purpose in the proposed graph, not tested behavior.

| # | Edge | Source | Type | Target | Meaning | Function | Evidence | Status |
|---|---|---|---|---|---|---|---|---|
| 1 | E001 | `MENSTRUAL_PATTERN` | indicates | `OVULATORY_DYSFUNCTION` | Infrequent or absent periods indicate ovulatory dysfunction | Cause-supporting | SRC-003 | Unchanged |
| 2 | E002 | `OVULATION_ASSESSMENT` | assesses | `OVULATION` | Ovulation tests assess the process of ovulation | Contextual | SRC-003 | Unchanged |
| 3 | E003 | `ENERGY_AVAILABILITY_CONTEXT` | indicates | `ENERGY_IMBALANCE` | A documented history can indicate an energy deficit; exercise alone cannot | Contextual | SRC-010 | Unchanged |
| 4 | E004 | `ENERGY_IMBALANCE` | may_contribute_to | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | An energy deficit may contribute to FHA | Contextual | SRC-010 | Unchanged |
| 5 | E005 | `BODY_WEIGHT_CONTEXT` | associated_with | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | Weight change is relevant to FHA | Contextual | SRC-010 | Unchanged |
| 6 | E006 | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | involves | `GNRH` | FHA involves reduced GnRH drive | Contextual | SRC-010 | Unchanged |
| 7 | E007 | `GNRH` | regulates | `LH` | GnRH regulates LH | Contextual | SRC-010 | Unchanged |
| 8 | E008 | `GNRH` | regulates | `FSH` | GnRH regulates FSH | Contextual | SRC-010 | Unchanged |
| 9 | E010 | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | may_contribute_to | `OVULATORY_DYSFUNCTION` | FHA is a cause of ovulatory dysfunction | Contextual | SRC-010 | Corrected type |
| 10 | E011 | `LH` | supports | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | Low LH with absent periods supports FHA | Cause-supporting | SRC-010 | Unchanged |
| 11 | E013 | `ESTRADIOL` | supports | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | Low estradiol with FSH not raised and absent periods supports FHA | Cause-supporting | SRC-003, SRC-010 | Unchanged |
| 12 | E014 | `CLINICAL_HYPERANDROGENISM` | supports | `PCOS` | Clinical androgen excess is one PCOS feature | Cause-supporting | SRC-007 | Unchanged |
| 13 | E015 | `BIOCHEMICAL_HYPERANDROGENISM` | supports | `PCOS` | Biochemical androgen excess is one PCOS feature | Cause-supporting | SRC-007 | Unchanged |
| 14 | E016 | `OVULATORY_DYSFUNCTION` | supports | `PCOS` | Ovulatory dysfunction is one PCOS feature | Cause-supporting | SRC-007 | Unchanged |
| 15 | E017 | `POLYCYSTIC_OVARIAN_MORPHOLOGY` | supports | `PCOS` | Polycystic ovaries are one PCOS feature | Cause-supporting | SRC-007 | Unchanged |
| 16 | E018 | `ANDROGEN_ASSESSMENT` | assesses | `BIOCHEMICAL_HYPERANDROGENISM` | Androgen tests assess biochemical androgen excess | Investigation-discovery | SRC-007 | Unchanged |
| 17 | E019 | `PELVIC_ULTRASOUND` | assesses | `POLYCYSTIC_OVARIAN_MORPHOLOGY` | Ultrasound assesses polycystic ovaries | Investigation-discovery | SRC-007 | Unchanged |
| 18 | E020 | `AMH` | indicates | `POLYCYSTIC_OVARIAN_MORPHOLOGY` | AMH can define polycystic ovaries instead of ultrasound in adults | Cause-supporting | SRC-007 | Unchanged |
| 19 | E022 | `TESTOSTERONE` | indicates | `BIOCHEMICAL_HYPERANDROGENISM` | Raised testosterone indicates biochemical androgen excess | Cause-supporting | SRC-007 | Unchanged |
| 20 | E023 | `PITUITARY_GLAND` | produces | `PROLACTIN` | The pituitary produces prolactin | Contextual | SRC-011 | Unchanged |
| 21 | E025 | `PROLACTIN_MEASUREMENT` | assesses | `HYPERPROLACTINEMIA` | Prolactin measurement assesses hyperprolactinemia | Investigation-discovery | SRC-002, SRC-011 | Unchanged |
| 22 | E029 | `PROLACTINOMA` | may_contribute_to | `HYPERPROLACTINEMIA` | Prolactinoma is a possible cause of raised prolactin | Contextual | SRC-011 | Unchanged |
| 23 | E030 | `RENAL_FAILURE` | may_contribute_to | `HYPERPROLACTINEMIA` | Renal failure is a possible cause of raised prolactin | Contextual | SRC-011 | Unchanged |
| 24 | E031 | `THYROID_DYSFUNCTION` | may_contribute_to | `HYPERPROLACTINEMIA` | Hypothyroidism is a possible cause of raised prolactin | Contextual | SRC-011 | Unchanged |
| 25 | E032 | `THYROID_FUNCTION_ASSESSMENT` | assesses | `THYROID_DYSFUNCTION` | Thyroid tests assess thyroid dysfunction | Investigation-discovery | SRC-002, SRC-003 | Unchanged; evidence added |
| 26 | E035 | `MENSTRUAL_PATTERN` | supports | `PREMATURE_OVARIAN_INSUFFICIENCY` | Absent or irregular periods for 4 months before age 40 support POI | Cause-supporting | SRC-009 | Unchanged |
| 27 | E036 | `FSH` | indicates | `PREMATURE_OVARIAN_INSUFFICIENCY` | FSH above 25 IU/L in that context indicates POI | Cause-supporting | SRC-009 | Unchanged |
| 28 | E037 | `ESTRADIOL` | supports | `PREMATURE_OVARIAN_INSUFFICIENCY` | Low estradiol with raised FSH additionally confirms POI | Cause-supporting | SRC-009 | Unchanged |
| 29 | E038 | `PREMATURE_OVARIAN_INSUFFICIENCY` | involves | `OVARIAN_FUNCTION` | POI is a loss of ovarian function before age 40 | Contextual | SRC-009 | Unchanged |
| 30 | E039 | `OVARIAN_RESERVE_ASSESSMENT` | assesses | `DIMINISHED_OVARIAN_RESERVE` | Reserve tests assess diminished ovarian reserve | Investigation-discovery | SRC-003 | Unchanged |
| 31 | E040 | `PELVIC_ULTRASOUND` | assesses | `UTERINE_STRUCTURAL_FINDING` | Ultrasound assesses the uterus | Investigation-discovery | SRC-003 | Unchanged |
| 32 | E041 | `TUBAL_PATENCY_ASSESSMENT` | assesses | `TUBAL_FACTOR_INFERTILITY` | Tubal tests assess a tubal factor | Investigation-discovery | SRC-002, SRC-003, SRC-006 | Unchanged |
| 33 | E042 | `SEMEN_ANALYSIS` | assesses | `MALE_FACTOR_INFERTILITY` | Semen analysis assesses a male factor | Investigation-discovery | SRC-004, SRC-006 | Unchanged |
| 34 | E043 | `PELVIC_ULTRASOUND` | assesses | `ENDOMETRIOSIS` | Ultrasound is part of the work-up of endometriosis | Investigation-discovery | SRC-008 | Unchanged |
| 35 | E044 | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA` | involves | `HYPOTHALAMUS` | FHA is a hypothalamic condition | Contextual | SRC-010 | Unchanged |
| 36 | E045 | `MENSTRUAL_PATTERN` | supports | `UNEXPLAINED_INFERTILITY` | Regular cycles: ovulation domain of the unexplained infertility work-up | Contextual | SRC-003, SRC-006 | Unchanged |
| 37 | E046 | `OVULATION_ASSESSMENT` | supports | `UNEXPLAINED_INFERTILITY` | A confirmed ovulation: ovulation domain of the work-up | Contextual | SRC-003, SRC-006 | Unchanged |
| 38 | E047 | `TUBAL_PATENCY_ASSESSMENT` | supports | `UNEXPLAINED_INFERTILITY` | A normal tubal result: tubal domain | Contextual | SRC-006 | Unchanged |
| 39 | E048 | `PELVIC_ULTRASOUND` | supports | `UNEXPLAINED_INFERTILITY` | A normal cavity result: uterine domain | Contextual | SRC-006 | Unchanged |
| 40 | E049 | `SEMEN_ANALYSIS` | supports | `UNEXPLAINED_INFERTILITY` | A normal semen result: male domain | Contextual | SRC-006 | Unchanged |
| 41 | E052 | `DYSMENORRHEA` | supports | `ENDOMETRIOSIS` | Painful periods raise consideration of endometriosis | Cause-supporting | SRC-008 | Unchanged |
| 42 | E053 | `DEEP_DYSPAREUNIA` | supports | `ENDOMETRIOSIS` | Deep pain during intercourse raises consideration of endometriosis | Cause-supporting | SRC-008 | Unchanged |
| 43 | E054 | `HPA_AXIS_ACTIVATION` | associated_with | `GNRH` | Stress-axis activation is linked to reduced GnRH drive in FHA | Contextual | SRC-010 | Unchanged |
| 44 | E055 | `AMH` | supports | `DIMINISHED_OVARIAN_RESERVE` | Low AMH supports diminished ovarian reserve | Cause-supporting | SRC-003 | Unchanged |
| 45 | E056 | `CHLAMYDIA_INFECTION_HISTORY` | supports | `TUBAL_FACTOR_INFERTILITY` | Past chlamydia raises consideration of a tubal factor | Cause-supporting | SRC-006 | Unchanged |
| 46 | E057 | `ECTOPIC_PREGNANCY_HISTORY` | supports | `TUBAL_FACTOR_INFERTILITY` | A past ectopic pregnancy raises consideration of a tubal factor | Cause-supporting | SRC-002, SRC-006 | Unchanged |
| 47 | E058 | `OVULATION_ASSESSMENT` | assesses | `OVULATORY_DYSFUNCTION` | Ovulation tests clarify irregular or unclear periods | Investigation-discovery | SRC-002, SRC-003 | New |
| 48 | E060 | `GALACTORRHEA` | supports | `HYPERPROLACTINEMIA` | Nipple discharge raises consideration of raised prolactin | Cause-supporting | SRC-003, SRC-011 | Replaces E027 |
| 49 | E061 | `HYPERPROLACTINEMIA` | may_contribute_to | `OVULATORY_DYSFUNCTION` | Raised prolactin or thyroid disease is a listed cause of ovulatory dysfunction | Contextual | SRC-003 | Replaces E028 |
| 50 | E062 | `DRUG_INDUCED_HYPERPROLACTINEMIA` | may_contribute_to | `HYPERPROLACTINEMIA` | Medication is a listed cause of raised prolactin | Contextual | SRC-011 | New |
| 51 | E063 | `THYROID_DYSFUNCTION` | may_contribute_to | `OVULATORY_DYSFUNCTION` | Raised prolactin or thyroid disease is a listed cause of ovulatory dysfunction | Contextual | SRC-003 | New |
| 52 | E064 | `TSH` | supports | `THYROID_DYSFUNCTION` | A TSH outside its range raises consideration of thyroid disease | Cause-supporting | SRC-010 | New |
| 53 | E065 | `TUBAL_OCCLUSION_FINDING` | supports | `TUBAL_FACTOR_INFERTILITY` | A demonstrated occlusion supports a tubal factor | Cause-supporting | SRC-003 | New |
| 54 | E066 | `ABNORMAL_SEMEN_FINDING` | supports | `MALE_FACTOR_INFERTILITY` | Consistently abnormal semen results suggest a male factor | Cause-supporting | SRC-004 | New |
| 55 | E067 | `UTERINE_STRUCTURAL_FINDING` | supports | `UTERINE_FACTOR_INFERTILITY` | Only a finding documented as affecting the cavity supports a uterine factor | Cause-supporting | SRC-003 | New |
| 56 | E068 | `PROLACTIN` | indicates | `HYPERPROLACTINEMIA` | A prolactin result classified as raised indicates hyperprolactinemia | Cause-supporting | SRC-011 | Replaces E026 |
| 57 | E069 | `HYDROXYPROGESTERONE_MEASUREMENT` | assesses | `CONGENITAL_ADRENAL_HYPERPLASIA` | 17-OH progesterone assesses adrenal hyperplasia when androgen excess is present | Investigation-discovery | SRC-003, SRC-007, SRC-010 | Replaces E021 |
| 58 | E070 | `GONADOTROPIN_MEASUREMENT` | assesses | `OVULATORY_DYSFUNCTION` | FSH with LH clarifies the kind of ovulatory disorder when periods are infrequent, absent or irregular | Investigation-discovery | SRC-002, SRC-007 | New |
| 59 | E071 | `HYPERPROLACTINEMIA` | inhibits | `GNRH` | Raised prolactin suppresses GnRH release | Contextual | SRC-010 | Replaces E034 |

Totals: cause-supporting 23, investigation-discovery 12, contextual 24.

#### The 54 nodes

| Type | Count | Nodes |
|---|---|---|
| finding | 15 | `ABNORMAL_SEMEN_FINDING` (new), `BIOCHEMICAL_HYPERANDROGENISM`, `BODY_WEIGHT_CONTEXT`, `CHLAMYDIA_INFECTION_HISTORY`, `CLINICAL_HYPERANDROGENISM`, `DEEP_DYSPAREUNIA`, `DYSMENORRHEA`, `ECTOPIC_PREGNANCY_HISTORY`, `ENERGY_AVAILABILITY_CONTEXT`, `GALACTORRHEA`, `MENSTRUAL_PATTERN`, `OVULATORY_DYSFUNCTION`, `POLYCYSTIC_OVARIAN_MORPHOLOGY`, `TUBAL_OCCLUSION_FINDING` (new), `UTERINE_STRUCTURAL_FINDING` |
| hormone | 8 | `AMH`, `ESTRADIOL`, `FSH`, `GNRH`, `LH`, `PROLACTIN`, `TESTOSTERONE`, `TSH` |
| investigation | 10 | `ANDROGEN_ASSESSMENT`, `GONADOTROPIN_MEASUREMENT` (new), `HYDROXYPROGESTERONE_MEASUREMENT` (new), `OVARIAN_RESERVE_ASSESSMENT`, `OVULATION_ASSESSMENT`, `PELVIC_ULTRASOUND`, `PROLACTIN_MEASUREMENT`, `SEMEN_ANALYSIS`, `THYROID_FUNCTION_ASSESSMENT`, `TUBAL_PATENCY_ASSESSMENT` |
| condition | 11 | `CONGENITAL_ADRENAL_HYPERPLASIA`, `DIMINISHED_OVARIAN_RESERVE`, `DRUG_INDUCED_HYPERPROLACTINEMIA`, `ENDOMETRIOSIS`, `HYPERPROLACTINEMIA`, `MALE_FACTOR_INFERTILITY`, `PROLACTINOMA`, `RENAL_FAILURE`, `THYROID_DYSFUNCTION`, `TUBAL_FACTOR_INFERTILITY`, `UTERINE_FACTOR_INFERTILITY` (new) |
| physiology | 4 | `ENERGY_IMBALANCE`, `HPA_AXIS_ACTIVATION`, `OVARIAN_FUNCTION`, `OVULATION` |
| diagnosis | 4 | `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA`, `PCOS`, `PREMATURE_OVARIAN_INSUFFICIENCY`, `UNEXPLAINED_INFERTILITY` |
| anatomy | 2 | `HYPOTHALAMUS`, `PITUITARY_GLAND` |
| **Total** | **54** | |

**Structure.** No node is isolated and no two edges connect the same pair of nodes. Congenital adrenal hyperplasia and its 17-OH progesterone test form a small separate group. They are linked to the rest only through the condition of E069. No rule requires one connected graph, and no result depends on it.

#### Reconciliation

| Category | Count |
|---|---:|
| Current relationships | 57 |
| Removed | −6 |
| Corrected, count unchanged | 6 |
| Added | +8 |
| **Final proposed typed edges** | **59** |

Check: 45 unchanged + 6 corrected + 8 added = 59. Nodes: 52 − 3 + 5 = 54. Both are within the approved limits of 60 and 55, with one place left in each.

### 5.2 Removals, corrections and additions

#### The four disputed edges

The test for each: **would it be removed if the assignment had no limit?**

| | E004 | E038 | E050 | E051 |
|---|---|---|---|---|
| Meaning | An energy deficit may contribute to FHA | Premature ovarian insufficiency (POI) involves loss of ovarian function | Ovarian function involves the ovary | Tubal tests assess the fallopian tubes |
| Passage | SRC-010 p. 6: energy deficit "appears to be the critical factor in both the weight loss and exerciseinduced forms of FHA" | SRC-009 p. 4: "defined by loss of ovarian activity before the age of 40 years" | The same passage as E038. The edge's own evidence note says that it establishes no general ovarian physiology | SRC-003 p. 7, the passage also cited by E041 |
| Vignettes | **2:** context for running 70 km a week with BMI 18 | **4:** explains why POI is not the same as low reserve | None | 5, 6, 7: the test is relevant, but E041 already says so |
| Beyond them | Every case with a documented energy deficit | Every suspected POI | None | None beyond E041 |
| Redundant, incorrect, unsupported or unevaluated? | Correct and supported; **only not evaluated** | Correct and supported; **only not evaluated** | **Without content:** it says nothing about a patient, disease or test | **Duplicate:** same test, same passage as E041 |
| Lost without it | The difference between reported exercise and an actual deficit. The merged edge E059 would have linked mere exercise history to FHA | The distinction of ovarian activity, which Section 4.4 of the clinical constraints requires | A node for the organ | A node for the organ |
| Was the removal influenced by the count? | **Yes** | **Yes** | It prompted the review, but the reason stands alone | The same |
| **Recommendation** | **Keep,** with E003 unchanged | **Keep** | Remove | Remove |

E050 and E051 fail the graph specification's own test: "A node or edge should be included only when it adds meaningful reasoning capability." E024 and E033 are removed for the same reason. **D-030 decided to keep and connect the ovary and the tubes, so removing them needs your approval.**

#### Two losses found with the same test

| | E002 | Prolactin and GnRH |
|---|---|---|
| Earlier version | Replaced by E058 | Dropped when E034 became E062 |
| Why that was wrong | The graph defines ovulatory dysfunction as "kept distinct from menstrual pattern and from the physiological process of ovulation". Section 4.4 of the clinical constraints also requires the difference | "Resultant hyperprolactinemia then suppresses pulsatile GnRH release" (SRC-010 p. 7) is a central link of the hormonal axis |
| **Recommendation** | **Keep E002, and add E058** | **Correct E034 to this meaning (E071), and add E062** |

#### All six removals

| Edge | Meaning | Why, apart from the count | What keeps the meaning | Vignettes |
|---|---|---|---|---|
| E009 | FHA involves the menstrual pattern | The same passages as E010 (SRC-010 p. 4, 8 to 10) | E010, and the absent periods required by E011 and E013 | No change |
| E012 | Normal FSH, low estradiol and absent periods support FHA | E013 accepts the same facts. In all 27 combinations on the running backend, E012 was never satisfied without E013 | E013, with the same passage (SRC-010 p. 10) | No change |
| E024 | Prolactin measurement assesses prolactin | True by definition | E025, with the same passage (SRC-011 p. 2) | No change, if the link from result to test moves to E025 |
| E033 | Thyroid assessment assesses TSH | True by definition; the passage concerns preconception care (SRC-006 p. 9) | E032 and E064 | No change |
| E050, E051 | See above | See above | E038; E041 | No change |

#### All six corrections

| Edge | From | To | Same meaning? | Passage | Vignettes |
|---|---|---|---|---|---|
| E010 | FHA *involves* ovulatory dysfunction | FHA *may contribute to* it; number kept | **Yes,** more precise | SRC-010 p. 4: "a form of chronic anovulation" | 2: FHA is a listed cause |
| E021 → E069 | Androgen assessment assesses adrenal hyperplasia | *17-OH progesterone measurement* assesses it | **Yes,** narrower test. Today a recorded testosterone hides it | SRC-003 p. 4: "additional screening for 21-hydroxylase deficient nonclassic adrenal hyperplasia should be performed" | 1: new suggestion |
| E026 → E068 | *Elevated prolactin* indicates hyperprolactinemia | *Prolactin, classified as raised,* indicates it | **Yes.** The condition is unchanged. LH, FSH, AMH, testosterone and TSH have the same form | SRC-011 p. 2, rec. 1.1 | 3: no change |
| E027 → E060 | Hyperprolactinemia is associated with discharge | *Discharge supports* hyperprolactinemia | **Different:** the reasoning direction is reversed, as for other symptoms | SRC-011 p. 2: "hyperprolactinemia may result in hypogonadism, infertility, and galactorrhea" | 3: second support |
| E028 → E061 | Hyperprolactinemia is associated with the menstrual pattern | It *may contribute to ovulatory dysfunction* | **Different:** a cause instead of an association | SRC-003 p. 2: causes include "thyroid dysfunction, and hyperprolactinemia" | 1: prolactin suggested |
| E034 → E071 | *Drug-induced* hyperprolactinemia inhibits GnRH | *Hyperprolactinemia* inhibits GnRH | **Corrected:** the start was wrong | SRC-010 p. 7, quoted above | 3: explanation |

An edge whose start or end changes gets a new number, because the schema requires numbers to be "stable once approved".

#### All eight additions

| Edge | Meaning | Passage | Role | Already represented? | Vignettes |
|---|---|---|---|---|---|
| E058 | Ovulation assessment assesses ovulatory dysfunction, if the periods are irregular or unclear | SRC-003 p. 2: tests may be used "when the menstrual history is indeterminate". SRC-002 p. 26, rec. 1.18.8 | Investigation | No. E002 names the process, not the open question | 3: suggestion |
| E062 | Drug-induced hyperprolactinemia may contribute to hyperprolactinemia | SRC-011 p. 3: "excluding medication use, renal failure, hypothyroidism, and parasellar tumors" | Context, listed cause | No | 3: named cause to exclude |
| E063 | Thyroid dysfunction may contribute to ovulatory dysfunction | SRC-003 p. 2, as for E061 | Context, listed cause | E031 covers only raised prolactin | 1: thyroid suggestion |
| E064 | TSH outside its range supports considering thyroid dysfunction | SRC-010 p. 10: "clinicians must consider subclinical hypothyroidism or hypothyroidism" | Cause | No | None as supplied; 3 if TSH is entered |
| E065 | A demonstrated occlusion supports a tubal factor | SRC-003 p. 7: "An HSG can document proximal or distal tubal occlusion" | Cause | E056 and E057 are risk history only | None as supplied; 5 if entered |
| E066 | An abnormal semen result supports a male factor | SRC-004 p. 13: "the consistent presence of abnormal semen parameters suggests the presence of a male factor" | Cause | No | None as supplied; 4 and 7 if entered |
| E067 | A uterine finding that affects the cavity supports a uterine factor | Section 5.7 | Cause | No | 6: first possible cause |
| E070 | FSH with LH assesses ovulatory dysfunction, if the periods are infrequent, absent or irregular | Section 5.6 | Investigation | Only inside ovarian reserve, for another question | 1 and 3: suggestion |

### 5.3 Expected outcome of the seven vignettes

**Expected, not tested.** Section 4 gives the evidence for each.

| # | Without the missing classification | With it | Next steps | Not suggested, and why |
|---|---|---|---|---|
| 1 | PCOS supported: two of three features | PCOS supported: three of three. Other causes not excluded | Before: none, with a request to classify the periods, except 17-OH progesterone. After: also thyroid function, prolactin, FSH with LH | Testosterone, ovary ultrasound, semen: recorded |
| 2 | No supported cause. FHA "cannot be evaluated yet" | **FHA supported. PCOS only to consider: one of three** | None, with the reason | Prolactin, thyroid, FSH with LH, semen: recorded. Androgen tests: note |
| 3 | Hyperprolactinemia supported by prolactin and discharge | The same | Thyroid function. After "irregular": also FSH with LH, ovulation assessment | Prolactin: recorded |
| 4 | Diminished ovarian reserve supported, not as the explanation of infertility | The same | Semen analysis | Reserve tests: AMH recorded. Ovulation test: note. FSH with LH: periods regular |
| 5 | Tubal factor supported by risk history only | The same | Tubal patency | Ovulation: progesterone recorded. Semen: recorded |
| 6 | No supported cause. Uterine factor "cannot be evaluated yet" | **Uterine factor as a possible cause** | None, with the reason | Tubes, ovulation, semen: recorded. Cavity assessment: your decision |
| 7 | Endometriosis supported by two symptoms | The same | Pelvic ultrasound, semen analysis | Tubes: performed. Ovulation and reserve: recorded |

"Supported" always means provisional. No outcome is a diagnosis.

**Single changes** (expected). Everything not named must stay the same.

| ID | Vignette and one change | Expected difference | Kind |
|---|---|---|---|
| C1 | 1: TSH normal added | Thyroid suggestion disappears | Next step |
| C2 | 1: ultrasound finding removed | PCOS stays, with two features after the classification. Ultrasound is not suggested: two features are enough (SRC-007 p. 21, steps 1 and 2) | Evidence |
| C3 | 2: periods classified as absent | FHA goes from "cannot be evaluated yet" to supported. PCOS becomes "to consider" | Evaluation state |
| C4 | 2: FSH raised instead of low | E013 no longer supports FHA; LH still does. POI does not appear, because its criteria have no conditions: a **known gap** | Evidence |
| C5 | 3: TSH raised added | Thyroid dysfunction to consider. Thyroid suggestion disappears | New candidate |
| C6 | 3: prolactin removed | Hyperprolactinemia supported by the discharge alone. Prolactin measurement is suggested | Evidence, next step |
| C7 | 4: semen outside the reference | Male factor for the Male partner. Semen suggestion disappears, with the note on repeating it | New candidate |
| C8 | 4: semen within the reference | Semen suggestion disappears. No new cause | Next step |
| C9 | 4: semen analysis not applicable | Suggestion suppressed with that reason | Next step |
| C10 | 5: both tubes blocked | Demonstrated occlusion added. Suggestion disappears | Added evidence |
| C11 | 5: tubes open | Risk history stays; the open result stands beside it. Suggestion disappears | Evaluation state |
| C12 | 5: tubal test recorded as Unknown | No difference from no record: still suggested | None |
| C13 | 6: finding classified as not affecting the cavity | No uterine factor | Evaluation state |
| C14 | 6: finding unclassified, or "normal uterus" | No uterine factor; a request to classify | Evaluation state |
| C15 | 7: deep pain removed | Endometriosis stays, with one symptom | Evidence |
| C16 | 7: ultrasound performed, no result | Ultrasound suggestion disappears; semen stays | Next step |
| C17 | Any: hemoglobin or another unrelated note added | No difference | None |

### 5.4 From an entered result to a cause

**Fact.** Today none of the three results changes a cause, because no relationship accepts them and the inputs have no field for an interpretation. The needed mechanism exists: the mapping can create a finding only for a chosen classification, as it does for prolactin today.

**Recommendation** (field names are proposals)

| Step | Blocked tubes | Abnormal semen analysis | Raised TSH |
|---|---|---|---|
| 1. The doctor enters | Tubal patency assessment, performed, with the report text | Semen analysis of the Male partner, performed, with the report text | TSH with value, unit and range |
| 2. The doctor classifies | **Open; one side blocked; both sides blocked; unclear** | **Within the WHO reference; outside it; unclear** | **Low; Normal; Raised,** or the range comparison if you approve it |
| 3. Finding | `TUBAL_OCCLUSION_FINDING`, only for "blocked" | `ABNORMAL_SEMEN_FINDING`, only for "outside" | `TSH`, already mapped |
| 4. Edge and condition | E065: one or both sides blocked | E066: outside the reference | E064: Low or Raised |
| 5. Cause | Tubal factor | Male factor, Male partner | Thyroid dysfunction, to consider |
| 6. Shown as | "Demonstrated occlusion", separate from "Risk history" (E056, E057) | "Abnormal semen analysis. No specific condition is identified." | "TSH outside its range. Not a confirmed thyroid disease." |
| 7. Note | One-sided proximal occlusion may need confirmation (SRC-003 p. 8) | Repeat it: a month apart (SRC-004 p. 13), or after at least 11 weeks (SRC-001 p. 8) | Free T4 is not recorded |
| Never | From chlamydia or ectopic pregnancy | A named male condition | Evidence of PCOS. No edge leads there |

**Adding, changing and correcting.** Every confirmed change sends the whole case again, and the result is worked out from the beginning. Nothing is carried over.

| Change | Expected |
|---|---|
| "Both sides blocked" added in vignette 5 | Occlusion added as evidence. The cause was already supported. The tubal suggestion disappears |
| Corrected to "Open" | The occlusion evidence disappears. The risk history stays. "Tubes open" stands beside it as not fitting an occlusion. NICE calls HSG "a reliable test for ruling out tubal occlusion" (SRC-002 p. 28) |
| Semen "outside" added in vignette 4 | Male factor appears as a second possible cause. The suggestion disappears |
| Corrected to "within" | Male factor disappears |
| TSH raised added in vignette 3 | Thyroid dysfunction to consider, also named as a possible cause of the raised prolactin (E031). The thyroid suggestion disappears |
| Corrected to Normal | Thyroid dysfunction disappears. The test stays recorded |
| Two contradictory results | Both stay. The condition is open, and the contradiction is shown |

**Range comparison without a classification.** If you approve it, "Above", "Within" and "Below reference range" satisfy the conditions for Raised, Normal and Low. The doctor's classification always wins. A value within the range never counts against a cause; it only fails to support it. The approved rule "The application never classifies a number." would have to change.

### 5.5 PCOS: two of three

**Fact: what the source says**

- The three features are: "i) clinical/biochemical hyperandrogenism; ii) ovulatory dysfunction; and iii) polycystic ovaries on ultrasound" or, instead, by AMH. Diagnosis "requires the presence of two of the following". "Exclusion of other aetiologies is needed." (SRC-007 p. 4)
- **It is not universal.** "In adolescents, both hyperandrogenism and ovulatory dysfunction are required, with ultrasound and AMH not recommended" (SRC-007 p. 4).
- **It is a rule for diagnosis, not for considering PCOS.** With irregular cycles "a diagnosis of PCOS should be considered and assessed" (SRC-007 p. 5). One feature is therefore enough to *consider* it.

**Conclusion.** The source does not support hiding PCOS below two features. It supports three steps:

| Features recorded | Shown as |
|---|---|
| Two or three | **Supported, provisional.** "Two of three features. Other causes are not excluded." |
| One, others open | **To consider.** "One of three features. Not recorded: …" |
| Fewer than two still possible | **Criteria not met on the recorded findings.** Not an exclusion of PCOS |

**How each feature counts**

| Feature is | Counts as | Reason |
|---|---|---|
| Satisfied | Present | |
| Unknown, not assessed or not recorded | Open | Never absent |
| Contradictory | Open | |
| Recorded but not yet supported by the graph | Open | For example acne |
| Not applicable | Cannot count, and is not absent. If two can no longer be reached for this reason: "cannot be evaluated" | |
| Explicitly absent, for example normal testosterone *and* no clinical signs | Absent | |

So an incomplete assessment stays "to consider", and only recorded findings lead to "criteria not met". Regular cycles stay open, because "Ovulatory dysfunction can still occur with regular cycles" (SRC-007 p. 5).

**Can the existing group represent it?** No. LG001 only joins the two forms of androgen excess with OR. A second group is needed: **at least 2 of LG001, E016 and E017.** The schema already allows "at least" and groups inside groups. The engine supports neither yet. It adds no edge.

**Relation to D-030.** D-030 rejected this group "as a complete diagnostic rule", because the exclusion of other causes is not represented. **That reason stays valid.** The proposed group is not a diagnostic rule. It only decides between "supported" and "to consider", and always says that other causes are not excluded. It changes the approved ranking rule by which one satisfied relationship is enough for the first group.

**Why it is better.** Today one feature shared by many conditions gives PCOS the same place as a fully described FHA. That is less than the source requires.

**Vignette 2**

| | FHA | PCOS |
|---|---|---|
| Before the classification | Open: E011 and E013 lack the menstrual classification | 0 present, 3 open: nothing to show as support |
| After "absent" | **Supported** by low LH, and by low estradiol with FSH not raised | **To consider:** 1 present (ovulatory dysfunction), 2 open. Androgen signs and ovaries are not recorded |

PCOS stays visible and is not excluded. SRC-010 p. 6 even names FHA and PCOS as the most common causes of secondary amenorrhea apart from pregnancy. **FHA comes first because its own findings are present, not because PCOS was removed.**

**Limit.** Age is recorded, but not connected. The rule is for adults, and the text must say so. All vignettes concern adults.

### 5.6 FSH with LH (E070)

| Question | Answer |
|---|---|
| NICE | SRC-002 p. 27, rec. 1.18.10: offer women "with irregular menstrual cycles a blood test to measure serum gonadotrophins (FSH and luteinising hormone)" |
| PCOS guideline | SRC-007 p. 21, Algorithm 1: exclusion of other causes = TSH, prolactin, 17-OH progesterone and **FSH**. LH is not named |
| ASRM | FSH with estradiol in amenorrhea (SRC-003 p. 4). LH is on its list of tests not routinely ordered "unless specifically indicated" (p. 6) |
| One test or two? | **One investigation with two results:** one blood test in NICE. If only one result is recorded, the suggestion stays and names the missing one |
| When? | Periods classified as infrequent, absent or irregular. **Never from infertility alone** |
| Regular cycles? | **No.** No approved passage supports it |
| Vignette 1 | Yes, once the periods are classified as infrequent. 35 to 60 days fits the definition of irregular cycles, "> 35 days" (SRC-007 p. 5) |
| Vignette 2 | Relevant, but both results are recorded |
| Vignette 3 | Yes, once the periods are classified as irregular |
| Vignettes 4 to 7 | No: regular. The FSH in vignette 4 was measured for ovarian reserve |

**Difference from the ovulation test.** E070 asks *why* the cycles are irregular. The ovulation test asks *whether* she ovulates. The guidelines disagree only on the second question, and only for regular cycles, where E070 never applies. That disagreement stays a note.

### 5.7 Fibroid (E067)

**Fact**

- SRC-003 p. 6: "submucous myomas, synechiae) that may impact reproduction", seen in the uterine cavity. Fibroids in general "may play a role in infertility".
- **The evidence is limited.** ESHRE writes: "It is uncertain if surgical removal of fibroids improved clinical pregnancy rates" (SRC-006 p. 87).
- No approved passage equates "bulging into the uterine cavity" with "submucous". Making that link is a medical judgment, so it belongs to the doctor.

| Level | Vignette 6 | Effect |
|---|---|---|
| 1. A fibroid is recorded | Yes | None by itself |
| 2. Cavity involvement is documented in the text | Yes: "bulging into the uterine cavity" | None by itself. The application shows the text and asks for a classification |
| 3. The doctor classifies it: affects the cavity, does not, unclear | Missing | Only "affects the cavity" satisfies E067 |
| 4. Provisional candidate | After level 3 | "Uterine factor, possible cause. It is not established that the finding causes the infertility." |

There is no level "confirmed cause". A further cavity assessment is not suggested, and **your decision stays in force**.

### 5.8 Rules for next steps and missing classifications

#### When an investigation is relevant

| Rule | Definition | Edges |
|---|---|---|
| **1. Open cause** | It assesses a cause that is supported or to consider, or a missing feature of such a cause. The male evaluation is relevant as soon as the time trying to conceive is recorded | E018, E019, E039, E041, E042, E043 |
| **2. Listed cause** | It assesses a cause that the graph lists for a supported cause or for established ovulatory dysfunction | E025, E032 (through E031, E061, E063) |
| **3. Condition** | The edge has its own condition, and the condition is satisfied | E058, E069, E070 |

- Rule 2 goes one step only. It never starts from a question that is merely open.
- **Tests for missing PCOS features (E018, E019)** follow steps 2 and 3 of SRC-007 p. 21. They are not suggested if two features are present, or while FSH or estradiol is recorded as low. In that profile SRC-003 p. 4 points to hypothalamic amenorrhea and asks for a PCOS evaluation with *normal* FSH and estradiol. Without this limit, vignette 2 would be offered androgen tests and an ovary ultrasound.
- E021 no longer exists; E040 only links the uterine report to the ultrasound.

#### What the record does

| Record | Suggested? | Shown |
|---|---|---|
| No record | **Yes** | "No record of this investigation." |
| Explicitly Unknown | **Yes** | "Recorded as unknown whether this was performed." |
| Not performed | **Yes** | "Recorded as not performed." |
| Applicability unknown or not recorded | **Yes** | The question is added |
| Performed, no result | No | "Performed. The result is not recorded." The doctor is asked to enter it |
| Result recorded | No | "Result recorded." |
| Not applicable | No | "Recorded as not applicable." |
| Contradictory records | No, until resolved | "The records contradict each other." Both are shown |
| Related result that answers the question | No | The result is named |
| Related result that answers only a part | **Yes** | The missing part is named, for example LH |

**A missing or unknown record never hides a suggestion.** Everything not suggested stays visible with its reason. Several suggestions stand side by side, without an order.

**Fact: today.** Only "Applicable" together with "Not performed" counts as outstanding. Vignettes 5 and 7 are hidden by "performance unknown", vignettes 4 and 7 by "applicability unknown". Without any record, semen analysis does not appear at all.

#### Each suggestion in the vignettes

| Suggestion | Vignettes | Rule and edge | Source |
|---|---|---|---|
| Thyroid function | 1, 3 | 2: E063 or E031, then E032 | SRC-003 p. 4; SRC-011 p. 3 |
| Prolactin | 1 | 2: E061, then E025 | SRC-003 p. 4 |
| 17-OH progesterone | 1 | 3: E069, testosterone raised | SRC-003 p. 4; SRC-007 p. 21 |
| FSH with LH | 1, 3 | 3: E070 | SRC-002 p. 27 |
| Ovulation assessment | 3 | 3: E058 | SRC-002 p. 26. ASRM does not require it if the history is clearly abnormal |
| Semen analysis | 4, 7 | 1: E042 | SRC-004 p. 2 |
| Tubal patency | 5 | 1: E041 | SRC-006 p. 8 |
| Pelvic ultrasound | 7 | 1: E043 | SRC-008 p. 9 |

#### Missing classifications

For every recorded entry whose classification is missing and could change a result, the application shows:

| Part | Vignette 2 | Vignette 6 |
|---|---|---|
| Which entry | Menstrual pattern: "No period for 8 months" | Uterine finding: "a 3 cm fibroid bulging into the uterine cavity" |
| What is affected | FHA, ovulatory dysfunction, PCOS | Uterine factor |
| What is already established | LH, FSH and estradiol are low. Prolactin and TSH are normal. The pregnancy test is negative | Tubes open, ovulation confirmed, semen normal |
| What the doctor does | Classify: infrequent, absent, regular, irregular, unclear | Classify: affects the cavity, does not affect it, unclear |
| What can change | "These assessments can be completed." After "absent": FHA supported | "This assessment can be completed." After "affects the cavity": uterine factor as a possible cause |

- **Text is never interpreted,** and no choice is suggested or preselected.
- The message does not say in advance which choice leads to which cause. That would steer the answer.
- **All other results stay visible.** Vignette 3 shows hyperprolactinemia and the thyroid suggestion without the menstrual classification.
- "Unclear" is a valid answer. The message then disappears, and the assessment stays open.

### 5.9 Comparison: 50, 54, 55 and 59

| | 50 | 54 | 55 | 59: "55 plus the four" | **59: recommended** |
|---|---|---|---|---|---|
| Candidate causes in the vignettes | Same | Same | Same | Same | Same |
| FSH with LH in 1 and 3 | No | No | Yes | Yes | Yes |
| Renal failure named in 3 (E030) | No | Yes | Yes | Yes | Yes |
| Confirmed ovulation in the work-up, 5 to 7 (E046) | No | Yes | Yes | Yes | Yes |
| AMH for polycystic ovaries (E020), estradiol for POI (E037) | No | Yes | Yes | Yes | Yes |
| Energy deficit separate from exercise (E004) | No | No | No | Yes | Yes |
| Ovarian activity (E038) | No | No | No | Yes | Yes |
| Ovulation as its own concept (E002) | No | No | No | No | Yes |
| Prolactin suppresses GnRH (E071) | No | No | No | No | Yes |
| Edges without content or duplicates (E050, E051) | No | No | No | Yes | No |
| Nodes | 49 | 50 | 51 | 55 | **54** |
| Above the assignment's 50 | 0 | 4 | 5 | 9 | **9** |
| Knowledge removed because of the number | 8 items | 4 items | 4 items | 2 items | **None** |

**Recommendation: 59, in the composition of Section 5.1.**

- **Why not 55?** It works equally well in the vignettes, and it is closer to the assignment. But four of its savings have no reason except the number. Two of them contradict approved constraints: ovarian activity and ovulation must stay distinct.
- **What speaks against 59?** It is nine edges above an explicit instruction, and two more than today. The four extra statements change no vignette result. A strict reviewer may count this against you.
- **If you prefer 55,** it is a safe choice functionally. You would then accept that four sourced statements were left out for size, and Article II.3 of the Constitution would need an exception.

**The three rules together**

| Rule | Says | With 59 |
|---|---|---|
| Assignment | 25 to 50 typed edges | **Not met.** Must be stated and explained in the write-up |
| Constitution, Article II.3 | "The graph shall not be reduced to meet that limit." | **Kept.** Only its number "57" is outdated |
| Constitution, Article II.2 | No removal "without explicit user approval" | Your approval of the six removals satisfies it |

The Constitution already treats exceeding the limit as an approved deviation. That binds this project, not the assignment's authors. Proposed explanation for the write-up:

> The graph has 59 typed edges, nine above the requested range. We removed every duplicate and every edge without clinical content. Each remaining edge cites a guideline passage. 23 can support a cause, 12 describe an investigation, and 24 give the context that the task asks for, such as the hormonal axis. We preferred this to deleting sourced knowledge to reach the number.

### 5.10 Decisions for the Project Owner

| # | Decision | Recommendation |
|---|---|---|
| D1 | **Inventory:** 59 as in Section 5.1, or 55? | 59 |
| D2 | **Changes:** approve the 6 removals, 6 corrections and 8 additions? Removing E050 and E051 reverses part of D-030 | Yes |
| D3 | **PCOS:** "supported" from two features, "to consider" with one? This narrows D-030 and changes the ranking rule | Yes |
| D4 | **Next steps:** the three relevance rules and the record table in Section 5.8, including the limit for PCOS tests? | Yes |
| D5 | **Classifications:** new choices for tubes, semen, TSH and the uterine finding, and "Irregular" for periods? "Irregular" would not establish ovulatory dysfunction by itself | Yes |
| D6 | **Missing classifications:** show the message of Section 5.8? | Yes |
| D7 | **Range comparison:** may it count when the doctor chose no classification? | Yes |
| D8 | **Hirsutism:** may it count as clinical androgen excess (E014)? This reverses part of D-032. SRC-007 p. 6: "hirsutism alone should be considered predictive of biochemical hyperandrogenism and PCOS in adults" | Yes |
| D9 | **Guideline differences:** show a note naming each source for ovulation tests with regular cycles, and for androgen tests in absent periods? | Yes |
| D10 | **Results that do not fit,** such as open tubes: show them beside the cause without removing it? | Yes |
| D11 | **Work-up checklist:** show which of ovulation, tubes, uterus and semen have no record, without suggesting a test? | Yes |
| D12 | **Constitution:** keep Article II.3 and update only the number of edges? | Yes |

## 6. Conflicts with approved documents

These approvals are unchanged. If you approve this proposal, they must be changed first.

| Approved text | Conflict |
|---|---|
| Constitution, Article II.3; REQ-007; knowledge graph contract | The number 57 |
| D-030: keep and connect the ovary and the fallopian tubes | Removing E050 and E051 |
| D-030 and Differential Ranking, DR-017 and DR-027 | Two-of-three group; one satisfied relationship no longer enough for PCOS |
| D-032: hirsutism is not mapped | D8 |
| D-033: no uterine relationship | E067. Its limits of 55 nodes and 60 edges are respected |
| Clinical Input Model, Section 3.2: elevated prolactin is a separate finding | E068 |
| Mapping rule: "The application never classifies a number." | D7 |

No longer in conflict: D-015 (ovulation), the separation of energy imbalance, renal failure, and the POI relationships. Their edges stay.

## 7. Open questions and limits

- **Not tested:** every result marked "expected". Only the statements marked as facts about today were observed.
- **Not reviewed by a doctor:** the expected results, the removals and the prepared classifications.
- **Text only:** passages were read as extracted text. The PCOS algorithm and Table 4 of SRC-003 are figures or tables and were not checked visually.
- **Engine work needed:** "at least" groups, groups inside groups, conditions on investigation edges, listed causes. How the limit on PCOS tests is stored is a Stage 2 question.
- **Edges that still cannot affect a result:** E014 until D8; E020 and E035 to E037, which need assay or numeric limits; E045 to E049, which need a rule for the couple; E003 and E004, which need a doctor's judgment on energy deficit.
- **Known gaps:** raised FSH with absent periods does not yet lead to POI. A raised 17-OH progesterone and endometriosis on ultrasound have no finding. Bone density and the progestin challenge for FHA (SRC-010 p. 2) are outside the graph.
- **Unknown:** how the assignment's authors count edges and how strictly they apply the limit.
