# Amendment: Reference Ranges, Next Steps, PCOS Criteria and Classifications

**Status: Approved by the Project Owner on 2026-12-26 as a specification. Not implemented.** Implementation needs its own approved tasks.

This is the common record of the changes that follow from the [Stage 1 proposal](../../graph-inventory-stage-1-proposal.md) and graph decision D-034. The approved documents in Section 7 are updated and refer to it. If they differ, the difference shall be reported.

**Correction approved by the Project Owner on 2026-12-26,** after the check of the vignettes (TASK-064): galactorrhea without a prolactin result makes the prolactin measurement relevant (Section 3.1, indication; NSR-011). It resolves the conflict with row C6 of the Stage 1 proposal, Section 5.3. It is implemented.

## 1. Purpose

| Assignment (Part 2) | Before | Now specified |
|---|---|---|
| Lab results "are judged against the reference range" | A number was never compared with its range | Section 2 |
| The app shows "the next action or parallel actions, each with a cited reason" | None for any vignette as loaded | Section 3 |
| Findings for and against each cause | Only conditions that were not met | Sections 4 to 6 |

All rules are generic. Which cause, finding or test they apply to is stated only in the graph, the mapping catalog, the vocabulary and the investigation catalog. The seven vignettes and their stored data do not change.

## 2. Reference range comparison

### 2.1 Rules

| ID | Requirement |
|---|---|
| RRC-001 | The application shall contain no reference range, default or unit conversion. The only range is the one entered from the laboratory report. |
| RRC-002 | The backend shall compare a number with its entered range if the state is `POSITIVE`. Numbers are exact decimals. A value equal to a limit is within the range. |
| RRC-003 | The result is shown as **Below reference range**, **Within reference range** or **Above reference range**. It is never shown as "Normal", "Low" or "Raised". |
| RRC-004 | The unit of the result must be entered. If the range has its own unit, both texts must be identical apart from surrounding spaces. If it has none, it counts as the same. |
| RRC-005 | If no comparison is possible, the reason is shown (Section 2.3). Nothing is guessed. "<0.1", words and ranges written only as text are not compared. |
| RRC-006 | With one limit only, the application states only what it settles: above or below that limit, or "Not above the entered upper limit" or "Not below the entered lower limit". |
| RRC-007 | The doctor's classification is authoritative. It is never changed, filled in or removed by a comparison. |
| RRC-008 | If the doctor's classification and the comparison differ, both are shown together. The doctor's is used. |
| RRC-009 | The comparison is returned separately from the record, and is never presented as entered by a person. |
| RRC-010 | Changing the number, a unit or a limit renews the comparison with the next assessment. |
| RRC-011 | A comparison is not a diagnosis. The text shall say that the range may not fit the cycle day or age. |
| RRC-012 | Without a doctor's classification, a comparison may be used in a graph condition (Section 2.2). The result shall say so. |

They differ if the doctor chose Low and the result is not below, Normal and it is not within, or Raised and it is not above.

### 2.2 Use in a condition

Applies only to the laboratory results with a Low, Normal or Raised classification, and only when none is recorded.

| Comparison | Values it can stand for |
|---|---|
| Below | Low |
| Within | Normal |
| Above | Raised |
| Not above the upper limit | Low or Normal |
| Not below the lower limit | Normal or Raised |
| Not compared | None; the condition stays Indeterminate |

The condition is Satisfied if it accepts every possible value, Not satisfied if it accepts none, and Indeterminate otherwise. A value within its range never counts against a cause. The comparison is never stored as a classification.

### 2.3 Texts

| Case | Text |
|---|---|
| Comparison | Within reference range. (Below reference range. Above reference range.) |
| Used for a cause | The comparison with the entered range was used, because no classification is recorded. |
| Difference | You classified this as Normal. The number is above the entered range. Your classification is used. |
| No range | Not compared: no reference range is entered. |
| No unit | Not compared: no unit is entered for the result. |
| Different units | Not compared: the result and the range have different units. |
| Not a number | Not compared: the result is not a single number. |
| Limits reversed | Not compared: the lower limit is above the upper limit. |

### 2.4 Data

- **Response:** each laboratory input gains `rangeComparison` with `position` (`BELOW`, `WITHIN`, `ABOVE`, `NOT_ABOVE_UPPER`, `NOT_BELOW_LOWER`, `NOT_COMPARED`), `reason`, `differsFromClassification` and `usedInEvaluation`.
- **Request:** a classified result is sent as an object whose `reportedDetails` is text. An optional numeric `reportedValue` carries the number for the comparison. This part leaves existing requests valid.
- **TSH** can now be classified and compared. **Progesterone** can be compared, but not classified, and no relationship uses it.
- "IU/L" and "mIU/mL" are different texts and are not treated as the same unit.

## 3. What to check next

### 3.1 When an investigation is relevant

`relevanceRule` in `investigation-target-mappings-v1.json` states which rule applies to each `assesses` relationship.

| Rule | An investigation is relevant when | Relationships |
|---|---|---|
| `OPEN_CAUSE` | it assesses a cause that is supported or to consider, or an open feature of such a cause. The partner evaluation rule (Next-Step Prioritization Section 3.0) also makes it relevant | E018, E019, E039, E041, E042, E043 |
| `LISTED_CAUSE` | it assesses a cause that the graph lists, by `may_contribute_to`, for a supported cause or for a finding the application derived as established | E025, E032 |
| `CONDITION` | the relationship has its own condition, and the condition is Satisfied | E058, E069, E070 |
| `NONE` | never; the relationship gives context only | E002, E040 |

- **To consider** means that a counted criterion has at least one present feature and is not yet met (Section 4), or that a result marked `CONSIDERATION_ONLY` is satisfied (Differential Ranking Section 7.2). A cause that is only an open question, without any present feature or satisfied relationship, does not make a test relevant.
- `LISTED_CAUSE` goes one step only and never starts from a question that is merely open. The listed cause does not become a candidate.
- A relevant investigation is a suggestion only if the records allow it (Section 3.2).

**Indication.** `indicatedBy` in the catalog names a supporting relationship of the same target, with the source passage that states the indication. While this relationship is satisfied for a partner and no result of the investigation is recorded for that partner, the investigation is also relevant. It is used once:

| Investigation | Indicated by | Source |
|---|---|---|
| Prolactin measurement (E025) | Galactorrhea recorded as present (E060) | SRC-003 PDF p. 4: prolactin "is not recommended as part of the routine infertility evaluation, but is indicated in the setting of galactorrhea, oligomenorrhea, or amenorrhea" |

- The symptom only makes the measurement relevant. It is not a laboratory result, gives no prolactin value and confirms nothing biochemically. Causes are evaluated as before.
- A result is recorded if a prolactin result exists, or if the measurement is recorded as performed with a result. The indication then ends, and the other rules still apply. A contradictory measurement record without a prolactin result stays visible as `RECORD_UNCLEAR`.
- Performed without a result, Not applicable, Unknown, Not performed and no record follow Section 3.2 unchanged. Only the last three are suggestions.
- Galactorrhea that is absent, unknown, not assessed or contradictory indicates nothing.
- Infrequent and absent periods stay with the listed cause (E061). If both rules apply, both are returned.
- SRC-003 is about women. For the Male partner the rule rests on SRC-011, cited on E060 and E025: hyperprolactinemia may result in galactorrhea (PDF p. 2), and one serum prolactin measurement is recommended to establish it (recommendation 1.1). Neither passage is limited to women, and the eligibility policy applies both relationships to both partners.

**Features counted by a group.** `missingFeatureOfGroup` marks a test for one feature of a counted group (Section 4). It is relevant only while the cause is to consider, the required number is not reached, this feature is open and it counts at the recorded age (Section 4.1).

**Withheld tests.** `withheldWhen` withholds only its own entry (Section 3.5).

### 3.2 What the record does

The first row that applies decides:

| # | Record | Status | Suggested? | Shown |
|---|---|---|---|---|
| 1 | The question has no approved investigation link | Not evaluable | No | M2 |
| 2 | Records contradict each other | `RECORD_UNCLEAR` | No, until resolved | "The records contradict each other." Both are shown |
| 3 | Its own record contains a result | `PERFORMED` | No | "Result recorded." |
| 4 | Performed, no result | `PERFORMED` | No | "Performed. The result is not recorded." The doctor is asked to enter it |
| 5 | Not applicable | `NOT_APPLICABLE` | No | "Recorded as not applicable." |
| 6 | A related result answers the question | `RESULT_RECORDED` | No | The result is named |
| 7 | `withheldWhen` applies | `WITHHELD` | No | The reason and its source |
| 8 | Not performed, Unknown, or no record | `OUTSTANDING` | **Yes** | The reason below |

| Recorded | Reason shown with a suggestion |
|---|---|
| Nothing | No record of this investigation. |
| Explicitly Unknown | Recorded as unknown whether this was performed. |
| Not performed | Recorded as not performed. |
| Applicability unknown | It is recorded as unknown whether it applies. |
| Applicability not recorded | Nobody has recorded whether it applies. |
| Only a part of the result | Recorded: {FSH}. Not recorded: {LH}. |

These situations stay distinct in the record, the status and the text. A missing or unknown record never hides a suggestion, and no answer is changed or filled in.

**Related results.** `resultAssociations` states with `answers` whether a result answers the question of that relationship (`COMPLETE`) or only a part (`PART`). Parts complete the question when all of them are recorded for the same partner. A result answers only the relationship it names: polycystic ovaries on a scan do not answer the question of endometriosis.

### 3.3 Requirements

| ID | Requirement |
|---|---|
| NSR-001 | Relevance and status shall follow Sections 3.1 and 3.2, and every reason that applies shall be returned. |
| NSR-002 | Each entry shall show directly: investigation, partner, open question, reason, and source with page or recommendation. |
| NSR-003 | If guidelines differ, each position shall be named (Section 6.3). |
| NSR-004 | An entry shall lead to the investigation questions. "Not applicable", "Performed" or a result removes the suggestion; deleting that record brings it back. The safeguards of TASK-048 stay. |
| NSR-005 | Entries stand side by side, without priority or urgency. One text states: "Suggestions for your decision, not instructions to order a test." |
| NSR-006 | If nothing is linked, the application says so. No suggestion is made up. |
| NSR-007 | A suggestion never sets or changes an answer. |
| NSR-008 | Coverage combinations use Outstanding investigations only. |
| NSR-009 | A relevant investigation that is not suggested shall stay visible with its reason. |
| NSR-010 | "Applicability question" is withdrawn as a status. Whether the investigation applies stays a question in the form. |
| NSR-011 | An indication shall make an investigation relevant only while its relationship is satisfied for the same partner and no result of the investigation is recorded for that partner. It shall change no cause, result or other investigation. |

### 3.4 Semen analysis

The partner evaluation rule applies when the time trying to conceive is recorded, also without any semen analysis record. Source: both partners are assessed at the same time, with one or more semen analyses for the man (SRC-004 PDF p. 2, statements 1 and 2).

### 3.5 Withheld tests

E018 (androgen assessment) and E019 (ultrasound for polycystic ovaries) are withheld while FSH or estradiol is low for the same partner. Low means the doctor's classification or, without one, a comparison below the entered range. Differing records of the same result do not establish low, so they withhold nothing.

Basis: "In women with normal FSH and estradiol levels in the setting of oligomenorrhea or anovulation, evaluation for PMOS is warranted" (SRC-003 PDF p. 4). PMOS is that source's name for PCOS. **Limit:** the source states when the evaluation is warranted. It does not say that the test is wrong or useless with low values.

| Question | Behavior |
|---|---|
| Is it a recommended next step? | No. It is not among the suggestions and not part of a coverage combination |
| Is it visible? | Yes, in the group of investigations that are not suggested, with its own heading "Withheld" |
| Status | `WITHHELD` for this question only. The same ultrasound can be Outstanding for endometriosis at the same time |
| What does the doctor read? | M32: which result is low, what the source says, and that the test is neither excluded nor done |
| What if the test was performed, or recorded as not applicable? | That status comes first (Section 3.2, rows 3 to 6) |
| When does it end? | When the low result is changed or removed. The test is then suggested if it is still relevant |
| Other investigations | Unchanged. Thyroid function, prolactin, FSH with LH, 17-hydroxyprogesterone and all others follow their own rules |

| Status | Meaning beside "Withheld" |
|---|---|
| Outstanding | Relevant and suggested |
| **Withheld** | Relevant, but not suggested in this situation |
| Not applicable | The doctor recorded that it does not apply |
| Performed, Result recorded | Something was done or a result exists |

An investigation that is not relevant at all has no status and is not called withheld.

## 4. Counted criteria: at least a number of features

LG006 asks for at least 2 of LG001 (androgen excess), E016 (ovulatory dysfunction) and E017 (polycystic ovaries). Under 18 years it asks for both LG001 and E016 (Section 4.1). The evaluation is generic for every `AT_LEAST` group.

| ID | Requirement |
|---|---|
| CCR-001 | A member is an edge or another logical group and counts once. LG001 is one feature, also when both of its relationships are satisfied. |
| CCR-002 | A member is **present** if Satisfied, **absent** only if Not satisfied, and **cannot count** if Not evaluable. In every other case, including Unknown, not recorded, contradictory, unsupported and not reached, it is **open**. A finding that only the application derives is absent if its derivation was evaluated as Not satisfied: testosterone recorded as normal together with hirsutism recorded as absent makes androgen excess absent. |
| CCR-003 | With `required_count` *k*: Satisfied if at least *k* are present; otherwise Indeterminate if present and open together reach *k*; otherwise Not evaluable if members that cannot count would be needed to reach *k*; otherwise Not satisfied. |
| CCR-004 | A relationship that belongs to an `AT_LEAST` group of a cause supports that cause only through the group. |
| CCR-005 | Satisfied: the cause is supported. Indeterminate with at least one present member: the cause is to consider. Indeterminate with none: the question is open, and no support is shown. Not satisfied: "Criteria not met on the recorded findings", which is not an exclusion. |
| CCR-006 | The result shall name the present, open and absent features, and say that other causes are not excluded. |
| CCR-007 | The recorded age of the same partner shall decide which PCOS criteria apply: from 18 years two of the three features; under 18 years both androgen excess and ovulatory dysfunction, and polycystic ovaries and AMH do not count. An unknown age is never treated as adult (Section 4.1). |
| CCR-008 | The limit of 18 years shall be described as a convention of this application. It shall not be attributed to a source. |

Source: PCOS "requires the presence of two of the following", and "Exclusion of other aetiologies is needed" (SRC-007 PDF p. 4). With irregular cycles "a diagnosis of PCOS should be considered" (PDF p. 5). One feature is therefore enough to consider PCOS, not to support it. The number of features is a published criterion, not a score, and it does not rank causes.

A regular pattern leaves ovulatory dysfunction open, not absent: it "can still occur with regular cycles" (SRC-007 PDF p. 5).

### 4.1 Age group of the PCOS criterion

**Decision of the Project Owner, 2026-12-26:** 18 years is the operational boundary between adults and adolescents. It is a **project convention**. The approved PCOS guideline separates the two groups, but states no age.

| Female partner | Criteria | PCOS is supported when | Does not count |
|---|---|---|---|
| 18 years or older | Adults | two of three features are present: androgen excess, ovulatory dysfunction, polycystic ovaries | — |
| Under 18 years | Adolescents | androgen excess **and** ovulatory dysfunction are present | Polycystic ovaries, by ultrasound or AMH |

- With fewer features, but at least one that counts, PCOS is to consider while the others are open. A feature that is unknown or not assessed is open, never absent.
- The age is required (Clinical Input Model Section 6.6). The rule uses only the age of the Female partner, the only person the criterion applies to. The Male partner's age is optional, because no rule uses it.
- The rule is data in the eligibility policy (`groupAgeRules`). Changing the convention needs no change of code or graph.
- Example at 17 years: raised testosterone with polycystic ovaries is to consider, and the ovaries are shown as not counted. At 18 years the same records support PCOS. Raised testosterone with infrequent periods supports it at both ages.
- All seven vignettes concern women of 24 to 38 years. Their expected results do not change.

**What the sources say**

| Passage | Wording | Context |
|---|---|---|
| SRC-007 PDF p. 4 | "In adolescents, both hyperandrogenism and ovulatory dysfunction are required, with ultrasound and AMH not recommended due to poor specificity" | PCOS diagnosis. Basis of the two rules. No age |
| SRC-007 PDF p. 21, Algorithm 1 | Only irregular cycles or androgen excess: "Adolescents ultrasound is not indicated"; "Adults - request ultrasound" | PCOS diagnosis. No age |
| SRC-007 PDF p. 5, 1.1.4 | "full reproductive maturity, 8 years post menarche" | A time after the first period, not an age |
| SRC-008 PDF pp. 123 and 128 | Adolescents "under the age of 20 years"; "aged between 10 and 21 years" | Study groups of endometriosis; not used for PCOS |

**Limits:** maturity differs between persons of the same age, and the age at the first period is not an input. The source defines irregular cycles differently in the first three years after it (SRC-007 PDF p. 5, 1.1.1); the application uses the doctor's classification of the periods.

## 5. Classifications

### 5.1 New choices

Only the doctor chooses, and nothing is preselected or suggested. Text is never interpreted.

| Record | Choices | Used by |
|---|---|---|
| Menstrual pattern | **Irregular** is added | E058, E070. It does not establish ovulatory dysfunction by itself |
| TSH result | Low, Normal, Raised | E064 |
| Tubal patency assessment, result | Open, One side blocked, Both sides blocked, Unclear | E065 |
| Semen analysis, result | Within the WHO reference, Outside the WHO reference, Unclear | E066, Male partner |
| Uterine structural findings | Affects the cavity, Does not affect the cavity, Unclear | E067 |

"Unclear", like "Other or ambiguous", is a valid answer. Where a condition does not accept it, the condition stays Indeterminate (`inconclusiveValues` in the vocabulary).

For a fibroid three facts stay separate: the finding is documented, the report describes its place in the cavity, and the doctor classifies it. Only the third can satisfy E067. The result is a possible cause; it is not established that the finding causes the infertility. No further cavity assessment is suggested.

### 5.2 Missing classification

| ID | Requirement |
|---|---|
| MCR-001 | For every recorded entry whose classification is missing and could change a result, the application shall show: the entry, the causes and findings concerned, what is already established, and the choices. |
| MCR-002 | The text shall be neutral: "{Cause} cannot be evaluated yet. Classify {record}: {entry}." and "This assessment can be completed." It shall not say which choice leads to which cause. |
| MCR-003 | It shall lead to the record. No choice shall be preselected or suggested. |
| MCR-004 | All other results shall stay visible. |
| MCR-005 | It shall disappear once any choice, including Unclear, is recorded. For a laboratory result it shall also not appear while a comparison decides the condition. |
| MCR-006 | "Could change a result" is read from the graph conditions and the mapping catalog, not from a list of causes. |

A relationship that could not be evaluated because the classification is missing is Indeterminate. That is different from an absent finding, and the text shall not suggest otherwise.

### 5.3 Changes to a record

Every confirmed change sends the whole case again. The assessment starts from the beginning, and nothing is carried over from an earlier result. Correcting or removing a result therefore removes exactly the findings, causes and statuses that depended on it.

### 5.4 What the three results show

| Result | Cause and group | Text |
|---|---|---|
| Tube recorded as blocked | Tubal factor, Group 1 | Demonstrated occlusion, shown apart from risk history. A one-sided proximal occlusion may need confirmation (SRC-003 PDF p. 8) |
| Semen outside the WHO reference | Male factor of the Male partner, Group 1 | A possible cause. No specific condition is identified. Repeat a month apart (SRC-004 PDF p. 13) or after at least 11 weeks (SRC-001 PDF p. 8) |
| TSH raised or low | **Thyroid dysfunction, Group 2, to consider** | TSH outside its range. Not a confirmed thyroid disease. Never evidence of PCOS |

## 6. Other information shown with a cause

### 6.1 Results that do not fit

If a recorded classification or comparison does not meet the condition of a supporting relationship to a cause that is supported by something else, it shall be shown beside that cause: "{Result} is recorded. It does not support this cause." It does not remove the cause, change its group or count as evidence against it. Example: open tubes beside a tubal factor that rests on risk history.

### 6.2 Work-up without a record

The application shall list which of the parts of the basic work-up have no record: ovulation, tubes, uterus and semen (SRC-006 PDF pp. 8 and 9). The parts are the investigations that E046 to E049 connect to unexplained infertility. A related result counts as a record. The text shall be: "No record: {parts}. This is an overview, not a suggestion to order a test." It names no test as due and is separate from the suggestions.

### 6.3 Where guidelines differ

These notes are approved presentation texts. They change no evaluation, suggestion or order.

| Note | Shown when | Text |
|---|---|---|
| G1 | The pattern is recorded as Regular, and there is no record about ovulation | Guidelines differ on testing ovulation when periods are regular. NICE offers a progesterone test (SRC-002 PDF p. 26, recommendation 1.18.7). WHO suggests progesterone to confirm ovulation (SRC-001 PDF p. 6). ESHRE does not recommend routine tests (SRC-006 PDF p. 8, recommendations 1 and 2). ASRM does not require one when the history is clearly normal (SRC-003 PDF p. 7, Table 4). No test is suggested here. |
| G2 | The pattern is recorded as Amenorrhea or Oligomenorrhea, and there is no record of testosterone, excess hair growth or 17-hydroxyprogesterone | Guidelines differ on androgen tests here. ASRM lists testosterone and 17-hydroxyprogesterone with signs of androgen excess or infrequent or absent periods (SRC-003 PDF p. 7, Table 4). The Endocrine Society limits testosterone to clinical signs of androgen excess, and 17-hydroxyprogesterone to suspected late-onset adrenal hyperplasia (SRC-010 PDF p. 10). |
| G3 | Ovulation assessment is suggested for a pattern recorded as Irregular | ASRM does not require this test when the history is clearly abnormal (SRC-003 PDF p. 7, Table 4). NICE offers it for prolonged irregular cycles (SRC-002 PDF p. 26, recommendation 1.18.8). |
| G4 | Thyroid function is suggested because of ovulatory dysfunction | NICE offers thyroid tests only with symptoms of thyroid disease (SRC-002 PDF p. 27, recommendation 1.18.12). ASRM counts anovulation among the reasons (SRC-003 PDF p. 4). |

## 7. Changed documents

| Document | Changed |
|---|---|
| Knowledge graph decisions | D-034; parts of D-030, D-032 and D-033 |
| Constitution | Article II.3, only the number of edges |
| Project requirements; knowledge graph contract; graph loading | Counts, versions, group, artifacts |
| Clinical Input Model | Sections 3.2, 6.1, 6.2, 6.5, 6.6, 13.1, 13.2; CIN-015, CIN-017, CIN-020, CIN-021, CIN-025 |
| Patient and couple case model | PCC-018, criteria 7 and 13: the required age |
| Graph Evaluation Semantics | Sections 6.2, 6.7 and 7.2; GES-024 to GES-027, GES-043, GES-051 to GES-054 |
| Differential Ranking | Sections 4, 7 and 11; DR-017, DR-039 to DR-042 |
| Reasoning Engine Requirements | Section 4 and criterion 18 |
| Next-Step Prioritization | Sections 2, 3, 4.1, 8, 14, 16.6; NSP-005, NSP-030 to NSP-039 |
| Explainability and Clinical Safety | Sections 3.2, 3.6 to 3.10, 4, 9, 14; ECS-036 |
| REST API contract | Sections 5.1, 5.6, 5.6.2, 5.7.4, 6, 7.2 to 7.8, 8.1, 14 and 16 |
| Frontend specification and UX amendment | Section 44 of the frontend specification |
| Eligibility policy, mapping catalog, vocabulary, investigation catalog, passage selection | New versions; see Next-Step Prioritization Section 16.6 |
| Implementation plan | Versions, counts and Section 19 |

## 8. Test data

### 8.1 What the vignettes contain

**No vignette contains a laboratory number.** LH, FSH, estradiol, AMH, prolactin, TSH, testosterone and progesterone are given as words. The only numbers are age, cycle length, BMI, kilometers and the follicle count. The assignment mentions a structured file with values, units and ranges. It would be the best test data, but it is not in the repository.

### 8.2 Published ranges

**Laboratory:** Department of Clinical Biochemistry, Oxford University Hospitals NHS Foundation Trust. **Accessed:** 2026-12-26. **Specimen:** serum. **Sources:** [Reference Ranges for common analytes](https://www.ouh.nhs.uk/media/22pfm4ac/biochemistry-reference-ranges.pdf), document BIO-JCH-LD-RefRangesDoc v2.11, November 2026, and the page of each test.

These are test data only. They must never become defaults, graph content or medical evidence.

| Test | Population | Range | Method on the test page | PDF page | Synthetic results: below, within, above |
|---|---|---|---|---|---|
| [FSH](https://www.ouh.nhs.uk/biochemistry/tests/tests-catalogue/fsh/) | Women, follicular phase | 3.0 to 8.1 IU/L | Direct sandwich immunoassay | 10 | 2.0, 5.5, 12.0 |
| [LH](https://www.ouh.nhs.uk/biochemistry/tests/tests-catalogue/luteinising-hormone/) | Women, follicular phase | 1.8 to 11.8 IU/L | Direct sandwich immunoassay | 15 | 1.0, 6.0, 15.0 |
| [Estradiol](https://www.ouh.nhs.uk/biochemistry/tests/tests-catalogue/oestradiol/) | Women, follicular phase | 77 to 921 pmol/L | Competitive immunoassay | 16 | 50, 300, 1000 |
| [Prolactin](https://www.ouh.nhs.uk/biochemistry/tests/tests-catalogue/prolactin/) | Women | 110 to 560 mIU/L | Immunoassay | 18 | 80, 300, 700 |
| [Testosterone, total](https://www.ouh.nhs.uk/biochemistry/tests/tests-catalogue/testosterone/) | Women over 18 | 0 to 1.9 nmol/L | Competitive immunoassay | Test page | None, 1.2, 2.6 |
| [TSH](https://www.ouh.nhs.uk/biochemistry/tests/tests-catalogue/tsh/) | Over 18 | 0.35 to 4.94 mIU/L | Direct sandwich immunoassay | 20 | 0.10, 2.0, 7.5 |
| [Progesterone](https://www.ouh.nhs.uk/biochemistry/tests/tests-catalogue/progesterone/) | Women, follicular or after menopause | Below 2 nmol/L | Competitive immunoassay | 18 | One limit only: 1.0, 5.0 |

**Limits of this source**

- Oxford calls the FSH and LH values for women "interpretative guidance", not reference intervals.
- The test pages do not name the manufacturer of the assay.
- Prolactin is given in mIU/L in the PDF and mU/L on the test page. This is a realistic case for different unit texts.
- For testosterone the PDF and the test page differ in the older age bands. The test page is used, because it names women over 18.
- **AMH is not in the Oxford document.** Mayo Clinic Laboratories publishes ranges by age, but its site refused automated access, so no value is recorded here. Until a person checks an official page, AMH tests should use an obviously invented range, labeled "invented for testing".

### 8.3 Test matrix

FSH in IU/L with the range 3.0 to 8.1, unless stated otherwise.

| # | Case | Input | Expected |
|---|---|---|---|
| 1 | Below | 2.0 | Below reference range |
| 2 | Within | 5.5 | Within reference range; the word "Normal" does not appear |
| 3 | Above | 12.0 | Above reference range |
| 4 | On a limit | 3.0; 8.1; 8.10 | Within reference range |
| 5 | Just outside | 2.99; 8.11 | Below; above |
| 6 | No range | 5.5 | Not compared: no reference range |
| 7 | No unit | 5.5 without a unit | Not compared: no unit |
| 8 | Different units | Prolactin 300 mU/L, range in mIU/L | Not compared: different units |
| 9 | One limit | Progesterone 1.0 and 5.0 nmol/L, upper limit 2 | Not above the entered upper limit; above |
| 10 | Limits reversed | 8.1 to 3.0 | Not compared |
| 11 | Not a number | "<0.1"; "low" | Not compared |
| 12 | Doctor differs | 12.0, classified Normal | Both shown; Normal is used and stays in the record |
| 13 | Doctor agrees | 12.0, classified Raised | No difference shown |
| 14 | Range edited | 9.0, then upper limit changed from 8.1 to 10.0 | Above, then within; the classification is untouched |
| 15 | Range removed | Case 3, then both limits deleted | Not compared: no reference range |
| 16 | No classification | Prolactin 700 mIU/L, range 110 to 560 | Above. Hyperprolactinemia is supported through E068, with the note that the range comparison was used |
| 17 | TSH, not classified | 7.5 mIU/L | Above. Thyroid dysfunction is to consider through E064, with the same note |
| 18 | Unknown result | State Unknown with a range | No comparison, and nothing negative |

The data belong in separate test files that name the laboratory and state "synthetic result, not a patient".

## 9. Acceptance criteria

1. All rows of Section 8.3 pass in the backend and are shown correctly. **RRC-002 to RRC-012**
2. A search of code, graph and configuration finds no built-in range. **RRC-001**
3. A condition accepting Low and Normal is Satisfied by "Not above the upper limit"; one accepting only Low is Indeterminate. **Section 2.2**
4. The status matches an independently written table for all combinations of records. **NSR-001**
5. Vignettes 4, 5 and 7 as loaded show semen analysis, tubal patency, and pelvic ultrasound with semen analysis. Each has its reason and source. **NSR-002**
6. An explicit Unknown never removes a suggestion and gives the same suggestion as no record, with a different reason. **Section 3.2**
7. A contradiction, Performed, Not applicable or a complete related result removes a suggestion. Deleting that record brings it back. **NSR-004**
8. With FSH recorded and LH not, the FSH and LH measurement stays suggested and names LH. **Section 3.2**
9. With low FSH, the androgen assessment and the ultrasound for ovarian morphology are Withheld with their reason. Every other suggestion of the case is unchanged. **Section 3.1**
10. At 18 years or older, PCOS with two present features is supported, with one is to consider, and with none shows no support. Recording a feature as Unknown gives the same group result as not recording it. **CCR-002 to CCR-005**
11. An `AT_LEAST` group with other members and another target is evaluated by the same code. **CCR-001 to CCR-004**
12. Vignette 2 without the menstrual classification shows that FHA cannot be evaluated yet. After Amenorrhea, FHA is supported and PCOS is to consider. **MCR-001, CCR-005**
13. No missing-classification text names the choice that would lead to a cause. **MCR-002**
14. A fibroid without a classification, or with text that says "normal uterus", gives no uterine factor. **Section 5.1**
15. "Both sides blocked", "Outside the WHO reference" and "Raised" for TSH each add their cause; correcting or deleting the entry removes it. **Section 5.3**
16. Open tubes in vignette 5 leave the risk history in place and appear beside it. **Section 6.1**
17. No text says necessary, urgent or "not performed" when nothing is recorded. **NSR-005**
18. TSH recorded as raised puts thyroid dysfunction to consider, not supported. **DR-042**
19. A case without a usable age of the Female partner is refused. If it reaches the engine in another way, PCOS is at most to consider, also with two or three features. **CCR-007, CIN-025**
20. Raised testosterone with polycystic ovaries: PCOS is supported at 18 years and to consider at 17. Adding infrequent periods supports it at 17. The ultrasound for polycystic ovaries is not suggested at 17. No text attributes 18 years to a source. **CCR-007, CCR-008**
21. Vignette 3 without the prolactin result: the prolactin measurement is suggested, with the galactorrhea relationship as its reason. With a prolactin result, or without galactorrhea, this rule makes nothing relevant. **NSR-011**

## 10. Decisions

Approved by the Project Owner on 2026-12-26: D1 to D12 of the Stage 1 proposal, Section 5.10, with the recommendations stated there. They include the questions of the earlier draft of this document:

| Question | Decision |
|---|---|
| T1. May a comparison be used without a classification? | Yes (D7) |
| T2. How is the number sent for a classified result? | `reportedValue` |
| T3. Do "IU/L" and "mIU/mL" count as the same unit? | No |
| T4. Is a missing unit of the result always a barrier? | Yes |
| T5. Does a related result hide the test? | Yes, for the question it answers, and it is named. 17-hydroxyprogesterone is now a separate test and is not hidden by testosterone |
| T6. Is the status "Applicability question" withdrawn? | Yes |
| T7. May a listed cause lead to its test? | Yes, one step |

The earlier task order is withdrawn. New tasks are written only after a separate approval.

## 11. Limits

- **Not tested.** No behavior in this document has been implemented. A doctor has not reviewed it.
- **The current code does not accept the new artifacts.** It requires graph 2.2.0 and the earlier artifact versions, so the backend does not start with them until it is changed.
- **17-hydroxyprogesterone** is suggested only with raised testosterone. SRC-003 PDF p. 4 names "clinical signs of androgen excess"; hirsutism alone does not lead to the test, because the conditions of one relationship are combined with "and". Its result has no finding.
- **Raised FSH with absent periods** does not lead to premature ovarian insufficiency.
- **Endometriosis on ultrasound** has no finding.
- **Free T4** is not part of the graph, so TSH alone raises consideration only.
- **Age boundary.** The limit of 18 years for the PCOS criteria is a project convention. No approved source states an age (Section 4.1).
