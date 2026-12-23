# Graph proposal for vignettes 4, 5 and 6

**Status: superseded.** The Project Owner decided on 2026-12-23. The approved, smaller result is in [graph-change-review.md](graph-change-review.md). The text below is kept as history.

**Original status: proposed, not approved and not loaded.** The graph, schemas, source pack, specifications and backend are unchanged. The exact entries, ready to copy, are in [`graph-proposal-v4-v6.json`](graph-proposal-v4-v6.json).

## Summary

Five nodes and six relationships give each of the three vignettes a supported, provisional finding. Vignettes 5 and 6 also gain an investigation suggestion. All evidence comes from SRC-001, 002, 003, 006 and 008.

| Vignette | Supported finding | Investigation suggestion |
|---|---|---|
| 4 | Diminished ovarian reserve | None; see section 10 |
| 5 | Tubal factor infertility, on risk history only | Tubal patency assessment |
| 6 | Suspected uterine cavity disorder | Uterine cavity assessment |

Both suggestions first ask the doctor to establish whether the investigation was done and applies, because the vignettes do not say.

**Four decisions are needed:**

1. **Raise the graph limits to 55 nodes and 60 relationships.** The current maximums, 50 and 54, are both binding project rules (`fertility-knowledge-graph/AGENTS.md` section 7.1, D-029, D-031). The graph is already at both, so even one new node breaks a limit. The assignment itself suggests 25–50 relationships and sets no node limit.
2. **Partly reverse D-030.** It deliberately removed a tubal-risk-history node and kept both histories as patient inputs only. The nodes proposed here are two separate histories, and neither states obstruction.
3. **Let a risk history support a provisional candidate.** `associated_with` would be more cautious, but approved rules do not count it as support, so vignette 5 would stay empty. The approved rules allow a risk factor to be "support or consideration only". Endometriosis already works this way from period pain (E052).
4. **Change four mapping restrictions and add one input.** The approved catalog keeps these four inputs unmapped: chlamydia, ectopic pregnancy, antral follicle count and the uterine report. The new input is the uterine cavity assessment.

**Version correction:** the request describes graph 1.0.0. The committed graph is 2.0.0, and the uncommitted working copy is 2.1.0. Both have 50 nodes and 54 relationships. This proposal builds on 2.1.0, which itself still awaits confirmation (D-032), and would become 2.2.0 under a new decision, D-033.

## 1. New nodes

| ID | Name | Type | Description | Source |
|---|---|---|---|---|
| `ANTRAL_FOLLICLE_COUNT` | Antral follicle count (AFC) | finding | Ultrasound count of antral follicles, kept distinct from AMH, from polycystic ovarian morphology and from any interpretation of ovarian reserve. The number alone carries no classification. | SRC-003, 2026, p. 1031; SRC-002, 2026, rec. 1.18.4 |
| `CHLAMYDIA_INFECTION_HISTORY` | History of chlamydia infection | finding | Reported past chlamydia infection. A risk history only; it does not establish current infection, tubal damage or tubal obstruction. | SRC-006, 2023, p. 34 |
| `ECTOPIC_PREGNANCY_HISTORY` | History of ectopic pregnancy | finding | Reported previous ectopic pregnancy. A risk history only; it does not establish its location, how it was treated, tubal damage or tubal obstruction. | SRC-006, 2023, p. 46; SRC-002, 2026, recs. 1.18.13, 1.18.15 |
| `UTERINE_CAVITY_DISORDER` | Suspected uterine cavity disorder | condition | Provisional concept for a suspected abnormality affecting the uterine cavity. It does not state a lesion subtype, that infertility is caused by it, or that treatment is indicated. | SRC-001, 2025, p. 8 |
| `UTERINE_CAVITY_ASSESSMENT` | Uterine cavity assessment | investigation | Dedicated assessment of the uterine cavity, such as saline infusion sonohysterography, three-dimensional ultrasound or hysteroscopy. Distinct from a general pelvic ultrasound; method choice remains with the doctor. | SRC-001, 2025, p. 8; SRC-003, 2026, p. 1032 |

The schema has no evidence field on nodes. Node sources are therefore recorded here and on the relationships that use them.

## 2. New relationships

| ID | Relationship | Condition |
|---|---|---|
| E055 | `AMH` supports `DIMINISHED_OVARIAN_RESERVE` | `amh_classification` is recorded as `LOW` |
| E056 | `ANTRAL_FOLLICLE_COUNT` supports `DIMINISHED_OVARIAN_RESERVE` | `afc_classification` is recorded as `LOW` |
| E057 | `CHLAMYDIA_INFECTION_HISTORY` supports `TUBAL_FACTOR_INFERTILITY` | `chlamydia_history` is present |
| E058 | `ECTOPIC_PREGNANCY_HISTORY` supports `TUBAL_FACTOR_INFERTILITY` | `ectopic_pregnancy_history` is present |
| E059 | `UTERINE_STRUCTURAL_FINDING` supports `UTERINE_CAVITY_DISORDER` | `uterine_cavity_relationship` is recorded as `INVOLVES_CAVITY` |
| E060 | `UTERINE_CAVITY_ASSESSMENT` assesses `UTERINE_CAVITY_DISORDER` | None |

No relationship contains a number. A result counts only when the doctor has recorded its classification.

## 3. Changes to existing entries

No existing node, relationship, condition, evidence record or logical group changes. Only the graph version changes.

## 4. Clinical input mappings

| Input | Now | Proposed node | Used by | Classification values |
|---|---|---|---|---|
| `lab.amh_result` | `AMH` | unchanged | E055 | `LOW`, `LOW_NORMAL`, `NORMAL`, `RAISED`, `OTHER_OR_AMBIGUOUS` |
| `assessment.antral_follicle_count` | unmapped | `ANTRAL_FOLLICLE_COUNT` | E056 | the same five values |
| `history.chlamydia_treatment` | unmapped | `CHLAMYDIA_INFECTION_HISTORY` | E057 | not needed |
| `history.ectopic_pregnancy` | unmapped | `ECTOPIC_PREGNANCY_HISTORY` | E058 | not needed |
| `imaging.uterine_structural_report` | unmapped | `UTERINE_STRUCTURAL_FINDING` (existing) | E059 | `INVOLVES_CAVITY`, `DOES_NOT_INVOLVE_CAVITY`, `OTHER_OR_AMBIGUOUS` |
| `investigation.uterine_cavity_assessment` | does not exist | `UTERINE_CAVITY_ASSESSMENT` | E060 | not needed |

The catalog would go from 23 mapped and 9 unmapped inputs to 28 and 5, and from 17 to 22 condition mappings. The value vocabulary gains three definitions.

## 5. Investigation-target mappings

| Relationship | Investigation | Target | Change |
|---|---|---|---|
| E060 | `UTERINE_CAVITY_ASSESSMENT` | `UTERINE_CAVITY_DISORDER` | New. Suggestion approved; result interpretation stays blocked, as for every other entry |
| E041 | `TUBAL_PATENCY_ASSESSMENT` | `TUBAL_FACTOR_INFERTILITY` | None; it already exists and starts to work once the target is open |
| E039 | `OVARIAN_RESERVE_ASSESSMENT` | `DIMINISHED_OVARIAN_RESERVE` | None |

Entries go from 14 to 15. Each new relationship also needs an eligibility-policy entry limited to the same person; all six are in the JSON file.

## 6. Evidence records

Every quoted passage was located on the stated page of the local PDF.

### E055: `AMH` supports `DIMINISHED_OVARIAN_RESERVE`

- **Meaning:** Reserve marker, qualified by a recorded classification. Raises consideration of diminished ovarian reserve only when the AMH result is recorded as low for the reported context; no numeric cut-off is applied. It does not predict natural conception, does not establish POI and does not by itself explain infertility. Reasoning contribution: Represents one reserve marker as provisional evidence for treatment planning.
- **Limits of the evidence:** No source gives an agreed cut-off. WHO (SRC-001, p. 7) prefers age over tests for diagnosing low reserve. Reserve is defined by response to stimulation, which this case does not record.

| Source | Title, year | Locator | What the passage says |
|---|---|---|---|
| SRC-003 | Fertility evaluation of infertile women: a committee opinion, 2026 | PDF pp. 5–6, printed pp. 1031–1032; Ovarian Reserve | AMH is a named biochemical ovarian-reserve test, reported superior to FSH and estradiol as an ovarian age marker. It must be interpreted with age, risk factors and prior treatment, and is a poor predictor of spontaneous pregnancy. |
| SRC-002 | Fertility problems: assessment and treatment, 2026 | PDF p. 26, printed p. 26; recommendations 1.18.3–1.18.4 | AMH may be used as a predictor of ovarian response in assisted conception, but not as a predictor of pregnancy through spontaneous conception. |
| SRC-006 | ESHRE evidence-based guideline on unexplained infertility, 2023 | PDF pp. 23 and 26–27, printed pp. 23 and 26–27; Ovarian reserve, AMH evidence and justification | Cohort evidence treats low AMH as a low-reserve category. With regular cycles, conception over 6 to 12 months was similar across reserve categories, so decreased reserve per se is not regarded as a reason for infertility. |

### E056: `ANTRAL_FOLLICLE_COUNT` supports `DIMINISHED_OVARIAN_RESERVE`

- **Meaning:** Reserve marker, qualified by a recorded classification. Raises consideration of diminished ovarian reserve only when the count is recorded as low by the clinician; no numeric cut-off is applied. It does not predict natural conception, does not establish POI and does not by itself explain infertility. Reasoning contribution: Represents a second, separately recorded reserve marker.
- **Limits of the evidence:** The direction (low count, lower reserve) is stated explicitly only in a post-surgery context (SRC-008). This is the weakest of the six.

| Source | Title, year | Locator | What the passage says |
|---|---|---|---|
| SRC-003 | Fertility evaluation of infertile women: a committee opinion, 2026 | PDF p. 5, printed p. 1031; Ovarian Reserve | Follicular-phase antral follicle count by transvaginal ultrasound is a named ovarian-reserve test; all reserve tests are interpreted in the entire clinical picture. |
| SRC-002 | Fertility problems: assessment and treatment, 2026 | PDF p. 26, printed p. 26; recommendation 1.18.4 | AMH or AFC may be used as predictors of ovarian response in assisted conception. |
| SRC-008 | ESHRE guideline: Endometriosis, 2022 | PDF p. 100, printed p. 100; surgery before ART, evidence discussion | A reduced antral follicle count and a higher FSH dose requirement are described as suggesting a negative impact on ovarian reserve. The context is endometrioma surgery, so this supports only the direction of the marker. |

### E057: `CHLAMYDIA_INFECTION_HISTORY` supports `TUBAL_FACTOR_INFERTILITY`

- **Meaning:** Risk history that calls for assessment. Raises consideration of a tubal factor that still requires assessment. Risk history only: it neither establishes tubal damage or obstruction nor identifies the cause of infertility. Reasoning contribution: Makes the tubal question visible and traceable while no patency result exists.
- **Limits of the evidence:** High risk is not disease. Recommendation 9 is a good practice point, not trial evidence. The guideline concerns unexplained infertility.

| Source | Title, year | Locator | What the passage says |
|---|---|---|---|
| SRC-006 | ESHRE evidence-based guideline on unexplained infertility, 2023 | PDF p. 34, printed p. 34; tubal-patency justification | Past chlamydia infection is listed among histories placing a patient at high risk for tubal occlusion. |
| SRC-006 | ESHRE evidence-based guideline on unexplained infertility, 2023 | PDF p. 8, printed p. 8; recommendation 9 (GPP) | In patients at high risk for tubal abnormality, visual demonstration of tubal patency is necessary. |

### E058: `ECTOPIC_PREGNANCY_HISTORY` supports `TUBAL_FACTOR_INFERTILITY`

- **Meaning:** Risk history that calls for assessment. Raises consideration of a tubal factor that still requires assessment. Risk history only: it neither establishes tubal damage or obstruction nor identifies the cause of infertility, and the location and treatment of the ectopic pregnancy are not inferred. Reasoning contribution: Keeps this history separate from chlamydia history as its own recorded fact.
- **Limits of the evidence:** SRC-006 p. 34 names ectopic pregnancy only through salpingectomy. The vignette does not record the treatment, so p. 46 is used instead.

| Source | Title, year | Locator | What the passage says |
|---|---|---|---|
| SRC-006 | ESHRE evidence-based guideline on unexplained infertility, 2023 | PDF p. 46, printed p. 46; Laparoscopy, justification | Previous ectopic pregnancy is named among histories that place women at risk for tubo-peritoneal disease. |
| SRC-002 | Fertility problems: assessment and treatment, 2026 | PDF p. 28, printed p. 28; recommendations 1.18.13 and 1.18.15 | Previous ectopic pregnancy is an example of a comorbidity that changes tubal assessment: hysterosalpingography is for women not known to have such comorbidities, and laparoscopy and dye is offered to those thought to have them. |

### E059: `UTERINE_STRUCTURAL_FINDING` supports `UTERINE_CAVITY_DISORDER`

- **Meaning:** Reported imaging finding, qualified by cavity involvement. Raises consideration of a uterine cavity disorder only when the imaging report records that the finding involves the uterine cavity. Not every fibroid qualifies, size alone is not a criterion, and neither infertility causation nor a link to bleeding is asserted. Reasoning contribution: Lets a reported cavity finding be considered without calling it the cause.
- **Limits of the evidence:** Sources say "may". They do not define "bulging into the cavity" as a category, so the doctor records the cavity relationship.

| Source | Title, year | Locator | What the passage says |
|---|---|---|---|
| SRC-003 | Fertility evaluation of infertile women: a committee opinion, 2026 | PDF p. 6, printed p. 1032; Uterine Abnormalities | Leiomyomas are among uterine pathologies visible on transvaginal ultrasound that may play a role in infertility; submucous myomas are among acquired cavity abnormalities that may impact reproduction. The wording is conditional. |
| SRC-001 | WHO guideline for the prevention, diagnosis and treatment of infertility: summary of recommendations (2025), 2025 | PDF p. 8, printed p. 8; diagnosis of infertility due to uterine cavity disorder | Suspected uterine cavity disorder is a recognized assessment context in females with infertility. The recommendations address how to assess it; they do not define it by fibroid type or size. |

### E060: `UTERINE_CAVITY_ASSESSMENT` assesses `UTERINE_CAVITY_DISORDER`

- **Meaning:** Investigation to concept. Assesses the cavity when a cavity disorder is suspected. Methods differ in accuracy, invasiveness and availability; this does not call for repeating a completed ultrasound and does not state that treatment is needed. Reasoning contribution: Separates dedicated cavity assessment from the general pelvic ultrasound.
- **Limits of the evidence:** WHO recommendations are conditional, with low to very low certainty. Method choice is not resolved by the graph.

| Source | Title, year | Locator | What the passage says |
|---|---|---|---|
| SRC-001 | WHO guideline for the prevention, diagnosis and treatment of infertility: summary of recommendations (2025), 2025 | PDF p. 8, printed p. 8; diagnosis of infertility due to uterine cavity disorder | For suspected uterine cavity disorder, suggests saline infusion sonohysterography rather than 2D ultrasound, 3D ultrasound or HSG; 3D ultrasound may be preferred where already available. Conditional recommendations, low to very low certainty. |
| SRC-003 | Fertility evaluation of infertile women: a committee opinion, 2026 | PDF p. 6, printed p. 1032; Uterine Abnormalities | Sonohysterography better defines cavity size and shape and detects submucous myomas; further imaging most often characterizes findings of an initial study; hysteroscopy is the definitive method for intrauterine pathologies. |
| SRC-002 | Fertility problems: assessment and treatment, 2026 | PDF p. 28, printed p. 28; recommendation 1.18.16 | Hysteroscopy is not offered unless a uterine or endometrial abnormality is clinically suspected. |

### Where the sources disagree

| Question | Positions | Handling |
|---|---|---|
| FSH as a reserve marker | SRC-003 (p. 1031) and SRC-001 (p. 7) list it. SRC-002 rec. 1.18.5 says not to use it to predict ovarian response. | No relationship proposed |
| Tubal assessment after ectopic pregnancy | SRC-002 recs. 1.18.13 and 1.18.15 point to laparoscopy and dye. SRC-006 rec. 9 asks for visual demonstration of patency and accepts HSG or HyCoSy. | The suggestion names patency assessment, not a method |
| First choice for the uterine cavity | SRC-001 (p. 8) suggests saline sonohysterography. SRC-003 (p. 1032) calls hysteroscopy definitive. SRC-006 (p. 43) prioritizes HyCoSy over hysteroscopy when further assessment is needed. | The suggestion names cavity assessment, not a method |

### Considered and not proposed

| Candidate relationship | Reason |
|---|---|
| Shortened cycles to reduced reserve | No supporting passage found in SRC-001 to SRC-011 |
| Raised FSH to diminished reserve | The sources conflict, as above |
| Raised FSH to POI, made countable | SRC-009 (p. 4) requires disordered cycles and FSH above 25 IU/L; neither is recorded |
| Fibroid or cavity finding to infertility as its cause | Sources say only "may". SRC-006 (p. 87) finds insufficient evidence on fibroid treatment |
| Fibroid size as a criterion | The only size found is a trial's surgical criterion for intramural fibroids, under 4 cm (SRC-006, p. 87). It is not a threshold for infertility |
| Heavy bleeding to infertility | SRC-003 (p. 1032) gives a higher prevalence of uterine abnormalities with abnormal bleeding, not a cause of infertility |

## 7. Resulting counts

| | Now | Proposed |
|---|---|---|
| Nodes | 50 | 55 |
| Relationships | 54 | 60 |
| Logical groups | 1 | 1 |
| Evidence records | 71 | 86 |

If a smaller set is preferred, E056 and its node can be dropped without losing the vignette 4 result (54 nodes, 59 relationships). The count of 4 would then remain unused.

## 8. Compatibility check

The proposal was applied to an isolated copy of the project and run there.

- The extended graph is valid against the unchanged graph schema.
- No reasoning code changed. Only the expected counts in three validation classes did.
- The first full run of 258 tests had 24 failures, all from expectations of the old counts or results. With those expectations updated in the copy, all 258 tests pass.
- The copy kept version label 2.1.0. A real change also needs the 2.2.0 label in the version checks and schemas.

| Check in the copy | Result |
|---|---|
| Vignettes 1, 2, 3 and 7 | Same supported findings and same suggestions |
| Both histories unknown | Tubal factor needs clarification; not treated as negative |
| Both histories reported absent | No tubal candidate and no suggestion |
| Histories belong to the partner | Evaluated for the partner only |
| Patency or cavity assessment applicable and not done | Suggested directly |
| Fibroid recorded as not involving the cavity | No candidate and no suggestion |
| Fibroid without a recorded cavity relationship | Needs clarification |
| AMH recorded as normal | AMH gives no support |

**Vignette 7 needs one case-file change.** Its AMH is written as free text, "normal". Under the proposal that would add diminished ovarian reserve as needing clarification. Recording the same result as `NORMAL` prevents this. The same applies to any case with an unclassified AMH.

## 9. Effect on each vignette

### Vignette 4

| Stage | Result |
|---|---|
| Input | AMH "low for her age", recorded as `LOW`; antral follicle count 4, no classification given |
| Mapping and node | `AMH` and `ANTRAL_FOLLICLE_COUNT` |
| Relationship and evaluation | E055 satisfied; E056 cannot be decided until the doctor classifies the count |
| Candidate | Diminished ovarian reserve, provisional. POI is not supported |
| Investigation | None. The reserve markers have already been measured |
| Explanation | AMH result, relationship and three sources; the undecided count is shown |
| Still missing | Classification of the count, semen analysis, tubal and uterine assessment |

Raised FSH on cycle day 3 stays recorded with its cycle day, and supports nothing.

### Vignette 5

| Stage | Result |
|---|---|
| Input | Chlamydia treated at 22; ectopic pregnancy at 27 |
| Mapping and node | `CHLAMYDIA_INFECTION_HISTORY` and `ECTOPIC_PREGNANCY_HISTORY` |
| Relationship and evaluation | E057 and E058 satisfied, kept as two separate reasons |
| Candidate | Tubal factor infertility, provisional, on risk history only |
| Investigation | Tubal patency assessment, through existing E041 |
| Explanation | Each history with its own sources; obstruction is not stated |
| Still missing | Whether patency was assessed, its result, and how the ectopic pregnancy was treated |

### Vignette 6

| Stage | Result |
|---|---|
| Input | Fibroid bulging into the cavity, recorded as `INVOLVES_CAVITY` |
| Mapping and node | `UTERINE_STRUCTURAL_FINDING` |
| Relationship and evaluation | E059 satisfied |
| Candidate | Suspected uterine cavity disorder, provisional; not stated as the cause |
| Investigation | Uterine cavity assessment. The completed ultrasound is not suggested again |
| Explanation | Reported finding, relationship and two sources |
| Still missing | Whether the cavity was assessed separately, and the clinical significance of the fibroid |

## 10. What the sources cannot resolve

- **Vignette 4, next step:** semen analysis is the obvious gap, but the application suggests an investigation only for an open question, and nothing recorded opens the male-factor question. This needs a prioritization decision, not a new relationship.
- **Vignette 4, meaning:** SRC-006 (p. 27) does not regard decreased reserve alone as a reason for infertility in women with regular cycles. The finding matters for treatment planning, not as an explanation.
- **Vignette 4, shortened cycles:** they stay recorded but unused.
- **Vignette 5:** no source shows whether this patient's tubes are open, and the sources disagree on the preferred method.
- **Vignette 6:** no source establishes that this fibroid causes the infertility or that removing it would help.
- **Progesterone confirming ovulation:** it stays unmapped in vignettes 5 and 6. "Ovulatory dysfunction" therefore remains listed as an open question in all three reports.

## If approved

These would change together: the graph and its decision, inventory and validation documents; the limits in the graph `AGENTS.md` and specification; the input mappings, vocabulary, eligibility policy and investigation mappings with their schemas; expected counts and tests; the case files; and the reports. The knowledge-graph contract, next-step prioritization and frontend workflow specifications also need amending, because the last one fixes the list at 32 inputs.
