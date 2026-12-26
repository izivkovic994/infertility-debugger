# Knowledge Graph and Reasoning Audit

**Status: Historical basis for the decision, 2026-12-26.** The Project Owner approved the final [Stage 1 proposal](graph-inventory-stage-1-proposal.md), which was applied as graph 3.0.0. This audit describes graph 2.2.0. It is not an approved specification.

> **Superseded in part, 2026-12-26:** Option B was chosen as the direction. The inventory and counts of Section 7.1, and the related verdicts in Sections 4 and 5, are replaced by the [Stage 1 proposal](graph-inventory-stage-1-proposal.md): 59 relationships and 54 nodes recommended. In particular, the verdict "Keep" for E050 and E051 in Section 5 no longer applies. E051 is removed as a duplicate of E041 (same test, same passage, SRC-003 p. 7). E050 is removed because it has no clinical content; E038 keeps the concept of ovarian function.

Labels used: **Finding** is what the audit established. **Recommendation** is a suggestion. **Approved** is an existing Project Owner decision. New decisions are listed in Section 9.

Related proposals: [reference ranges and next steps](specifications/02-reasoning-engine/reference-range-and-next-step-amendment.md).

## 1. Conclusion

1. **The graph is structurally valid, and its evidence is mostly sound.** Every relationship cites a passage on its topic. The exceptions: E034 starts at the wrong node, E001 and E021 are narrower than the sources, E033 has weak evidence, and E046 to E049 start at a test where the sources need its normal result (Section 5).
2. **The main weakness is that the debugging loop does not close.** After a suggested test, its result changes nothing. Recording "both tubes blocked" or an abnormal semen analysis leaves the possible causes exactly as they were.
3. **Only 20 of 57 relationships can influence a result today.** 14 can support a cause or an intermediate finding, and 6 can lead to an investigation. The other 37 are context, or are not evaluated.
4. **The proposed additions were partly wrong.** Five of the six links in Part A would say that a thyroid or prolactin test "assesses" PCOS, FHA or hyperprolactinemia. The sources say that these tests exclude or find *other* causes.
5. **Recommendation: Option B, refine the current graph.** The core needs 54 nodes and 60 relationships, which is within the approved limits. A complete redesign is not justified now.

## 2. Inventory

**Finding.** The graph is content version **2.2.0**, schema version 2.0.0, not version 1.0. The repository holds no older graph file except an early draft.

| Kind | Files in `fertility-knowledge-graph/` |
|---|---|
| Graph | `fertility-knowledge-graph.json`; the same content split in `data/nodes.json` and `data/edges.json` (identical) |
| Rules | `AGENTS.md`, `Guidelines.md`, `specs/graph-specification.md`, `specs/graph-schema.md`, `data/graph.schema.json`, `specs/clinical-constraints.md`, `specs/source-policy.md` |
| Content records | `specs/node-inventory.md`, `specs/edge-inventory.md`, `specs/vignettes.md` |
| History | `specs/decisions.md` (D-001 to D-033), `reports/graph-validation.md`, `data/fertility-graph-v0.1.json` (draft) |
| Sources | `data/sources.json`, and 11 PDFs, SRC-001 to SRC-011, in `data/source-documents/` |

| Count | Value |
|---|---|
| Nodes | 52: finding 14, condition 10, hormone 8, investigation 8, anatomy 4, physiology 4, diagnosis 4 |
| Relationships | 57: supports 19, assesses 14, indicates 6, involves 6, may contribute to 4, associated with 4, regulates 2, produces 1, inhibits 1 |
| Logical groups | 1: LG001, clinical **or** biochemical hyperandrogenism, one feature of PCOS |
| Evidence records | 76: 75 on relationships, 1 on the group |
| Evidence per source | SRC-010 17, SRC-006 14, SRC-007 12, SRC-003 11, SRC-011 9, SRC-009 5, SRC-002 4, SRC-008 3, SRC-004 1. **SRC-001 (WHO) and SRC-005 (WHO semen manual): none** |

The graph passes its JSON Schema, has no isolated node, and forms one connected network.

## 3. Vignettes: what really happens

All seven prepared cases were run on the running backend on 2026-12-26. They were also run in the form in which the application loads them, without the menstrual classification and without the "unknown" investigation records.

| # | Supplied | Supported cause, with evidence | Open questions | Next step shown | Verdict |
|---|---|---|---|---|---|
| 1 | Cycles 35 to 60 days, acne, excess hair, BMI 31, polycystic ovaries, raised testosterone, normal semen | PCOS: LG001, E016, E017 | PCOS | None | Cause correct. **Incomplete:** other causes must be excluded, and no test is named |
| 2 | No period for 8 months, 70 km a week, BMI 18, low LH, FSH and estradiol, normal prolactin and TSH | FHA: E011, E013. PCOS: E016 | FHA, PCOS | None | FHA correct. **Questionable:** PCOS stands equal to FHA on one of three features. No next step is defensible, because the linked tests are done |
| 3 | Irregular periods, nipple discharge, tired, cold, weight gain, prolactin mildly raised | Hyperprolactinemia: E026 | Hyperprolactinemia, ovulatory dysfunction | None; the prolactin result is already recorded | **Incomplete:** the source asks to exclude hypothyroidism, and the graph knows it as a cause (E031), but no thyroid test is named |
| 4 | Age 38, regular shorter cycles, low AMH, raised FSH, follicle count 4, partner untested | Diminished ovarian reserve: E055 | Also ovulatory dysfunction, male factor | Semen analysis only as an applicability question | Cause correct. **Next step hidden** by the strict rule. FSH and follicle count are not used |
| 5 | Regular cycles, chlamydia, ectopic pregnancy, ovulation confirmed | Tubal factor: E056, E057 | Also ovulatory dysfunction | Tubal assessment only as "Record unclear" | Cause correct. **Next step hidden.** Ovulation is still open although confirmed |
| 6 | Regular cycles, heavy periods, ovulation confirmed, tubes open, 3 cm fibroid bulging into the cavity | None | Ovulatory dysfunction | None | **Knowledge gap:** the fibroid leads nowhere. The only open question is one the vignette already answers |
| 7 | Severe period pain, deep pain, ovulation confirmed, normal AMH, tubes open, partner untested | Endometriosis: E052, E053 | Also ovulatory dysfunction, male factor | Ultrasound as "Record unclear", semen analysis as a question | Cause correct. **Next steps hidden** |

Unexplained infertility also appears in all seven as "requires clarification", even in vignette 4 after 7 months of trying. The WHO definition requires 12 months (SRC-001 p. 9).

**As loaded in the application, two results are weaker.** The menstrual pattern is loaded without a classification:

- **Vignette 2 shows no supported cause at all** until the doctor classifies "No period for 8 months".
- Vignette 1 loses the support of E016.

This is approved behavior, but it is a likely reason why testing the application feels empty.

### 3.1 Suppressed suggestions

| Suppression | Correct? |
|---|---|
| Vignette 3: prolactin measurement, result recorded | Yes |
| Vignette 4: ovarian reserve assessment, AMH recorded | Yes |
| Vignettes 6 and 7: tubal assessment performed | Yes |
| Vignettes 5 and 7: performance recorded as unknown | **No.** Unknown is not performed |
| Vignettes 4 and 7: semen analysis, applicability unknown | **No** |

### 3.2 Root causes

| Root cause | Kind | Vignettes |
|---|---|---|
| R1. A suggestion needs both "Applicable" and "Not performed" in a record | Next-step rule | 4, 5, 7 |
| R2. A possible cause does not lead to the tests for its own listed causes | Evaluation semantics | 1, 3 |
| R3. The graph names the causes of ovulatory dysfunction only for FHA (E010), although the source names them together (SRC-003 PDF p. 2) | Graph knowledge | 1, 3 |
| R4. A confirmed ovulation (progesterone) has no meaning in the graph | Mapping | 5, 6, 7 |
| R5. Regular cycles leave ovulatory dysfunction open | Condition rule of E001, and disagreeing guidelines | 4 to 7 |
| R6. The uterine finding has no outgoing relationship | Graph knowledge | 6 |
| R7. One satisfied feature is enough for the first group | Ranking semantics | 2 |
| R8. The vignette is loaded without a menstrual classification | Input presentation | 1, 2 |

### 3.3 Tests beyond the seven cases

| Change | Result |
|---|---|
| Vignette 5 plus "both tubes blocked" | Causes unchanged. The same as with "tubes open" |
| Vignette 4 plus an abnormal semen analysis | No male factor appears |
| Vignette 3 plus "TSH raised" | No thyroid cause appears |
| Vignette 3 without prolactin, discharge only | No cause and no prolactin test |
| Vignette 2 with FSH raised instead of low | FHA stays supported by LH. Premature ovarian insufficiency does not appear |
| Vignette 6 with "normal uterus" | Mapped to the same uterine finding as a fibroid |
| 100 single-record cases | Only six investigation links ever open: E018, E025, E039, E041, E043 here and E042 through semen analysis. **E025 opens only after a raised prolactin is recorded, so a prolactin measurement can never be suggested** |

The review session brings an unseen vignette and changes findings live. These gaps are likely to show there.

## 4. Nodes

**Finding.** No node duplicates another. Concerns:

| Node | Role | Concern | Recommendation |
|---|---|---|---|
| `CLINICAL_HYPERANDROGENISM` | Finding | **No input reaches it.** Hirsutism is unmapped by an approved decision (D-032), but the source says hirsutism alone "should be considered predictive of biochemical hyperandrogenism and PCOS in adults" (SRC-007 PDF p. 6, rec. 1.3.1) | Reconsider D-032 for hirsutism, not for acne |
| `UTERINE_STRUCTURAL_FINDING` | Finding | Dead end. Any report text counts, even "normal uterus" | Add a classification and one outgoing link |
| `MALE_FACTOR_INFERTILITY` | Cause | Can never be supported | Add an abnormal semen finding |
| `TUBAL_FACTOR_INFERTILITY` | Cause | Risk history only; no test result counts | Add a tubal occlusion finding |
| `PREMATURE_OVARIAN_INSUFFICIENCY` | Diagnosis | Can never be supported; its three relationships have no conditions | Later: age, duration and FSH conditions from SRC-009 p. 4 |
| `THYROID_DYSFUNCTION` | Cause | Can never be supported; TSH has no classification | Link TSH to it |
| `DRUG_INDUCED_HYPERPROLACTINEMIA` | Cause | Not connected to hyperprolactinemia | Correct E034 |
| `ANDROGEN_ASSESSMENT` | Investigation | Too coarse: a recorded testosterone also hides 17-OH progesterone, a different test | Keep, and state the limit |
| `UNEXPLAINED_INFERTILITY` | Diagnosis | Always "requires clarification" | Show it only as a note on the work-up |
| `ENERGY_IMBALANCE`, `BODY_WEIGHT_CONTEXT`, `ENERGY_AVAILABILITY_CONTEXT` | Context | Never used for vignette 2 | Keep. SRC-010 p. 9 gives "no clear exercise threshold" |
| `HYPOTHALAMUS`, `PITUITARY_GLAND`, `OVARY`, `FALLOPIAN_TUBES`, `OVARIAN_FUNCTION`, `HPA_AXIS_ACTIVATION`, `GNRH`, `OVULATION` | Explanation | Do not affect results | Keep: the assignment asks for the hormonal axis "in depth" |

**Essential and clear, no concern:** `PCOS`, `FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA`, `HYPERPROLACTINEMIA`, `DIMINISHED_OVARIAN_RESERVE`, `ENDOMETRIOSIS`, `OVULATORY_DYSFUNCTION`, `MENSTRUAL_PATTERN`, `BIOCHEMICAL_HYPERANDROGENISM`, `POLYCYSTIC_OVARIAN_MORPHOLOGY`, `ELEVATED_PROLACTIN`, `GALACTORRHEA`, `DYSMENORRHEA`, `DEEP_DYSPAREUNIA`, `CHLAMYDIA_INFECTION_HISTORY`, `ECTOPIC_PREGNANCY_HISTORY`, `LH`, `FSH`, `ESTRADIOL`, `AMH`, `PROLACTIN`, `TSH`, `TESTOSTERONE`, `THYROID_FUNCTION_ASSESSMENT`, `PROLACTIN_MEASUREMENT`, `OVARIAN_RESERVE_ASSESSMENT`, `OVULATION_ASSESSMENT`, `PELVIC_ULTRASOUND`, `TUBAL_PATENCY_ASSESSMENT`, `SEMEN_ANALYSIS`.

**Contextual, sourced, without an input or test:** `RENAL_FAILURE`, `PROLACTINOMA`, `CONGENITAL_ADRENAL_HYPERPLASIA`. They are useful as named alternatives.

**Coverage gap against the graph's own specification.** Section 3.1 of `graph-specification.md` requires "Uterine cavity assessment" and "Relevant semen parameters and abnormal findings". Neither is represented.

## 5. Relationships

"Use" is what the present engine does: **C** can support a cause or intermediate finding; **T** can lead to a test; **D** is only shown, or only links a result to its test; **–** has no effect. "Source" compares the cited passage with the relationship.

| Edge | Relationship | Use | Source | Recommendation |
|---|---|---|---|---|
| E001 | Menstrual pattern → Ovulatory dysfunction | C | Narrower: SRC-003 p. 2 calls oligomenorrhea or amenorrhea "clinically sufficient". "Irregular" is not accepted, although SRC-007 p. 5 defines irregular cycles | Keep; decide on irregular and regular cycles |
| E002 | Ovulation assessment → Ovulation | – | Matches | Keep as context |
| E003 | Energy history → Energy imbalance | – | Matches | Keep; needs a doctor's judgment to be used |
| E004 | Energy imbalance → FHA | – | Matches | Keep |
| E005 | Weight context → FHA | – | Matches; weight change, not BMI | Keep |
| E006 | FHA → GnRH | – | Matches | Keep |
| E007, E008 | GnRH → LH, FSH | – | Matches | Keep |
| E009 | FHA → Menstrual pattern | – | Matches, but says the same as E010 | **Remove: redundant** |
| E010 | FHA → Ovulatory dysfunction | – | Matches; "a form of chronic anovulation" (SRC-010 p. 4) | Use as a cause link |
| E011 | LH low → FHA | C | Matches | Keep |
| E012 | FSH normal and estradiol low → FHA | C | Matches | **Remove: redundant.** Whenever it applies, E013 applies on the same facts, so support would be shown twice |
| E013 | Estradiol low, FSH not raised → FHA | C | Matches | Keep |
| E014 | Clinical hyperandrogenism → PCOS | – | Matches | Keep; no input reaches it |
| E015 | Biochemical hyperandrogenism → PCOS | C | Matches | Keep |
| E016 | Ovulatory dysfunction → PCOS | C | Matches; one of three features | Keep; combine in a group |
| E017 | Polycystic ovaries → PCOS | C | Matches; one of three features | Keep; combine in a group |
| E018 | Androgen assessment → Biochemical hyperandrogenism | T | Matches | Keep |
| E019 | Ultrasound → Polycystic ovaries | D | Matches | Keep |
| E020 | AMH → Polycystic ovaries | – | Matches; no universal cut-off (SRC-003 p. 4) | Keep, not evaluated |
| E021 | Androgen assessment → Congenital adrenal hyperplasia | – | **Narrower:** SRC-010 only when it is suspected; SRC-003 p. 4 says it "should be performed" with clinical signs of androgen excess | Add this evidence |
| E022 | Testosterone raised → Biochemical hyperandrogenism | C | Matches | Keep |
| E023 | Pituitary → Prolactin | – | Matches | Keep |
| E024 | Prolactin measurement → Prolactin | D | True by definition | **Remove: redundant.** E025 can carry its one use |
| E025 | Prolactin measurement → Hyperprolactinemia | T | Matches | Keep; can never be suggested today |
| E026 | Raised prolactin → Hyperprolactinemia | C | Matches | Keep |
| E027 | Hyperprolactinemia → Galactorrhea | – | Direction correct as cause to symptom, but opposite to the other symptoms (E052, E053), so the symptom cannot count | **Replace** with Galactorrhea → supports → Hyperprolactinemia |
| E028 | Hyperprolactinemia → Menstrual pattern | – | SRC-003 p. 2 names it a cause of *ovulatory dysfunction* | **Replace** with that target |
| E029 to E031 | Prolactinoma, renal failure, thyroid dysfunction → Hyperprolactinemia | – | Match (SRC-011 p. 4, Table 1) | Keep; use as listed causes |
| E032 | Thyroid assessment → Thyroid dysfunction | – | Matches for NICE (symptoms only). SRC-003 p. 4 also counts oligo-ovulation or anovulation | Keep, add evidence, unblock |
| E033 | Thyroid assessment → TSH | – | **Weak:** the passage calls TSH good practice in preconception care | **Remove: redundant** with E032 |
| E034 | Drug-induced hyperprolactinemia → inhibits GnRH | – | **Wrong start.** "Resultant hyperprolactinemia then suppresses pulsatile GnRH release" (SRC-010 p. 7) | **Replace** with Hyperprolactinemia → GnRH, and link the drug cause to hyperprolactinemia |
| E035 to E037 | Menstrual pattern, FSH, estradiol → POI | – | Match; the limits are only in prose | Keep; add conditions later |
| E038 | POI → Ovarian function | – | Matches | Keep |
| E039 | Reserve assessment → Diminished reserve | T | Matches | Keep |
| E040 | Ultrasound → Uterine finding | D | Matches | Keep |
| E041 | Tubal assessment → Tubal factor | T | Matches; WHO also suggests it (SRC-001 p. 7) | Keep |
| E042 | Semen analysis → Male factor | T | Matches | Keep |
| E043 | Ultrasound → Endometriosis | T | Matches | Keep |
| E044 | FHA → Hypothalamus | – | Matches | Keep |
| E045 to E049 | Work-up domains → Unexplained infertility | D | **Different meaning:** the sources need *normal results*. E046 to E049 start at a test, not a result. The sources disagree on the uterus: ESHRE includes it, WHO does not list it (SRC-001 p. 9) | Keep; explain as a checklist, never as support |
| E050 | Ovarian function → Ovary | – | Matches | Keep |
| E051 | Tubal assessment → Fallopian tubes | – | Matches; adds little to E041 | Keep: it connects required anatomy |
| E052, E053 | Period pain, deep pain → Endometriosis | C | Match, consideration only | Keep |
| E054 | HPA activation → GnRH | – | Matches | Keep |
| E055 | AMH low → Diminished reserve | C | Matches. Reserve is "a poor predictor of fertility" (SRC-003 p. 7), so it is a weak explanation of infertility | Keep the present limitation text |
| E056, E057 | Chlamydia, ectopic pregnancy → Tubal factor | C | Match, as risk history | Keep |

Count: C 14, T 6, D 8, – 29. Together 57.

**Effect of the changes on the vignettes.** Removing E009, E012, E024 and E033 changes no present result: E009 and E033 are never used, E012 is satisfied in no vignette, and the prolactin link moves to E025. Replacing E027 gives vignette 3 a second support. The other replacements act only with the new rule of Option B.

### 5.1 Logical group and evaluation rules

- **LG001 is correct and correctly evaluated.** Only its testosterone side can ever be satisfied.
- **The two-of-three rule for PCOS is missing.** SRC-007 p. 4 "requires the presence of two of the following". The schema already has `AT_LEAST`; the engine supports only `OR`. This is a sourced criterion, not a score, and it would separate vignette 1 (three of three) from vignette 2 (one of three).
- **Missing information does not become negative anywhere.** No case showed it. The opposite occurs: an answered question stays open (R4, R5).
- **Nothing speaks against a cause.** The type `excludes` is unused, and no approved rule exists. The assignment asks for "the findings for and against each".

## 6. Graph size

| Statement | Status |
|---|---|
| "Build the graph as a data file: JSON, YAML or CSV, with 25 to 50 typed edges" (assignment, Part 2) | An instruction, not a suggestion. The assignment sets no node limit |
| 57 relationships accepted (Constitution, Article II) | **Approved** deviation by the Project Owner. The assignment's authors have not confirmed it |
| At most 55 nodes and 60 relationships (D-033) | **Approved** project limit |

**Why 57.** The first complete graph had 54. D-033 added E055 to E057, which vignettes 4 and 5 need. The excess is therefore not in the additions but in the first design:

- 4 relationships are redundant: E009, E012, E024, E033.
- 5 describe one checklist: E045 to E049.
- 11 only explain physiology or anatomy: E002, E006 to E008, E023, E034, E038, E044, E050, E051 and E054. The assignment asks for this depth.

Removing the four gives 53. Reaching 50 would need the removal of sourced content, which the graph specification forbids for numerical reasons alone. The write-up should state the deviation.

The 52 nodes are justified. The anatomy nodes are light, but the assignment names them.

## 7. Architecture options

| | A. Keep, add links | B. Refine | C. Redesign |
|---|---|---|---|
| Content | Current graph plus the original Parts A and B | Section 7.1 | Separate nodes for results, full criteria sets, exclusion links, test cost, timing and invasiveness |
| Nodes / relationships | 52 / 63; with Part B 54 / 65 | **54 / 60; with a uterine cause 55 / 61** | About 60 to 70 / 80 to 100 (rough estimate) |
| Logical groups | 1 | 2 | 4 or more |
| Engine | Almost unchanged | Two generic rules: listed causes, and `AT_LEAST` | New evaluation contract |
| Specifications and mappings | Limits, policy, mappings | The same, plus evaluation, ranking and next-step rules, and three classifications | Nearly all |
| Vignettes | More tests named; results still change nothing | More tests named; entered results count; PCOS and FHA can be told apart | As B, with more detail |
| Schema | Unchanged | Unchanged | New version |
| Migration and checks | Low | Medium | Very high: every relationship again |
| Main risk | Wrong meaning; grows with each cause | Rule for listed causes must be limited (Section 7.2) | Not finished; working parts lost |

### 7.1 Option B in detail

| Step | Change | Relationships |
|---|---|---|
| Start | | 57 |
| 1 | Remove E009, E012, E024, E033 | 53 |
| 2 | Replace E027, E028 and E034; use E010 as a cause link | 53 |
| 3 | Drug-induced → may contribute to → Hyperprolactinemia (SRC-011 p. 4) | 54 |
| 4 | PCOS and thyroid dysfunction → may contribute to → Ovulatory dysfunction (SRC-003 p. 2) | 56 |
| 5 | Ovulation assessment → assesses → Ovulatory dysfunction | 57 |
| 6 | Tubal occlusion finding → supports → Tubal factor (SRC-003 p. 7) | 58 |
| 7 | Abnormal semen finding → supports → Male factor (SRC-004 p. 13) | 59 |
| 8 | TSH outside its range → supports → Thyroid dysfunction (SRC-010 p. 10) | 60 |
| 9 | Optional: uterine finding affecting the cavity → supports → Uterine factor | 61 |

Steps 6 and 7 each add a node. Step 9 adds a third. One group is added: two of three PCOS features. Removed identifiers are never reused.

### 7.2 The rule for listed causes

> When a cause is supported, or ovulatory dysfunction is established, the investigations that assess its other listed causes are relevant.

The basis is SRC-003 p. 2: "other underlying causes for ovulatory dysfunction should be sought". For hyperprolactinemia it is SRC-011 p. 3, rec. 2.1.

**Limit:** the rule must not start from a question that is open only because information is missing. Otherwise every woman with regular cycles would be offered thyroid and prolactin tests, which SRC-003 p. 6 (Table 3) lists as not routine.

This replaces five of the six links in Part A with two relationships that say what the source says.

### 7.3 Expected effect on the vignettes

Derived by hand from the rules, together with the new next-step rule. **Not run.**

| # | Causes | What to check next |
|---|---|---|
| 1 | PCOS, three of three features | Thyroid function, prolactin |
| 2 | FHA; PCOS with one of three features | None; the results are recorded |
| 3 | Hyperprolactinemia, also through the discharge | Thyroid function, ovulation assessment |
| 4 | Diminished ovarian reserve | Semen analysis |
| 5 | Tubal factor | Tubal patency |
| 6 | Uterine factor, only with step 9 | None |
| 7 | Endometriosis | Pelvic ultrasound, semen analysis |

### 7.4 Recommendation

**Option B.** The problems are real and recur: results without meaning (tubes, semen, thyroid, uterus), causes without their tests (hyperprolactinemia, PCOS, FHA), and mixed directions (E027 against E052). But the existing node types, relationship types and schema can express every correction. That is why Option C is not justified. Option A would add relationships with the wrong meaning and leave the loop open.

Reconsider Option C if test cost, timing and invasiveness become graph content, or if full diagnostic criteria with exclusions are required.

## 8. Not verified and open

1. The original structured vignette file with values, units and ranges is not in the repository.
2. Section 7.3 is a prediction.
3. The cited pages of all relationships were read as extracted text. Tables were not checked visually, and whole guidelines were not read. SRC-005 was not reviewed, because no relationship cites it.
4. No doctor has confirmed the menstrual classifications in the prepared cases, or any finding in this audit.
5. The automated test suites were not run, because no code changed. Behavior was checked against the running backend.
6. AMH reference range: no official page could be opened (see the amendment, Section 5).
7. The sources do not settle whether ovulation should be tested with regular cycles (see the additions proposal, Section 3).

## 9. Decisions for the Project Owner

| # | Decision | Recommendation |
|---|---|---|
| G1 | Which option: A, B or C? | B |
| G2 | Remove E009, E012, E024 and E033? The Constitution forbids removal without your approval | Yes |
| G3 | Correct E034, and replace E027 and E028? | Yes |
| G4 | Add result findings for tubes, semen and TSH (steps 6 to 8)? | Yes; most important for the review session |
| G5 | Allow the rule for listed causes, with its limit? | Yes |
| G6 | Add the two-of-three rule for PCOS, and use it for the order of causes? | Yes |
| G7 | Let hirsutism count as clinical hyperandrogenism? This changes D-032 | Yes |
| G8 | Accept "irregular" as a menstrual classification? | Yes |
| G9 | Regular cycles, uterine factor and cavity assessment | See the additions proposal |
| G10 | Reference ranges and next steps | See the amendment |
| G11 | Update the number of relationships in the Constitution, and the limit if step 9 is approved (61)? | Yes, after G1 to G4 |
