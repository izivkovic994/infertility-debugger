# Amendment: Guided Doctor Input

**Status: Approved by the Project Owner on 2026-12-26, with the decisions of Section 13.** Implemented as one task, [TASK-069](../../tasks.md#task-069--guided-doctor-input).

This document governs wherever an older sentence differs. Section 12 lists the affected items.

> **Changed on 2026-12-27** by the Project Owner: the [case files amendment](../04-frontend/case-files-and-cards-amendment.md) replaces the note and the original wording with one description, gives every vignette its answers, and governs where this document differs. Implemented with TASK-071. Below, "note" means the description.

## 1. Purpose and boundary

The doctor enters an answer by choosing it or by entering a number. Text is a note and never the answer.

**Why:** the reasoning engine has never read text, but any entry counted as a recorded result. A test on 2026-12-26 with the unchanged backend showed that "asdf" as a semen analysis, or as FSH and LH results, removed the suggestion of the test. No text led to a supported cause.

**Unchanged:** the knowledge graph, its conditions, the eligibility policy, the investigation catalog, the ranking, the status rules and the seven vignettes of the assignment.

**Not included:** weight loss or exercise as evidence for a cause; unit conversion; reference ranges of the application; reading the meaning of a note; a result field for 17-hydroxyprogesterone.

## 2. Terms

These six situations are different in the form, in the request and in the results. None is changed into another.

| Shown as | Meaning | Request |
|---|---|---|
| **No record** (missing) | The doctor entered nothing | No input |
| **Not classified yet** | A result is reported, but the choice that the application needs is missing | State `POSITIVE`, no `classification` |
| **Unknown** | The doctor asked or looked, and the information is not known | State `UNKNOWN` |
| **Unclear** | The report exists, but does not allow one of the choices | `classification` `UNCLEAR`. For polycystic ovarian morphology, which has no classification: state `UNKNOWN` |
| **Other** | The answer exists but is not in the list | Unit: the text the doctor entered. Menstrual pattern: `OTHER_OR_AMBIGUOUS` |
| **Not applicable** | The question does not apply to this person | State `NOT_APPLICABLE` |

An investigation that was performed and has no recorded result is a further case: "performed, no result recorded". It is neither Not classified nor Unknown.

## 3. General rules

| ID | Rule |
|---|---|
| GDI-001 | Each input shall offer only the control of Section 4. The answer shall come first and the note after it. |
| GDI-002 | A note shall never set, suggest or replace an answer, a classification, a number, a state or an answer about an investigation. A note alone shall not make a record of a structured input confirmable. |
| GDI-003 | Nothing shall be preselected: no choice, no unit and no classification. The unit list shall start with "Choose unit". |
| GDI-004 | A record shall keep two things apart: the **structured answer** and the **description** (changed on 2026-12-27, CFC-010 and CFC-011). |
| GDI-005 | Withdrawn on 2026-12-27. Original wording no longer exists (CFC-010). |
| GDI-006 | The description shall not be evaluated. The same request with and without it shall give the same causes, groups, relationship outcomes, statuses and suggestions. |
| GDI-007 | The frontend and the backend shall both apply the rules of Section 5. The backend shall not rely on the frontend. |
| GDI-008 | The numeric limits detect typing errors. They are project conventions, not medical rules, and shall never be shown as a statement of a source. |

## 4. Fields

"Note" means an optional description. Since 2026-12-27, every input offers it except the two whose answer is a text (CFC-011). Every field also keeps origin, source description and context.

| Input | Control | Value in the request |
|---|---|---|
| Age | Number in years | Number, unit `years` |
| Time trying to conceive | Number, with months or years; or Unknown | Number, unit `months` or `years` |
| Menstrual pattern | Oligomenorrhea, Amenorrhea, Regular, Irregular, Other or ambiguous; or Unknown. Optional: shortest and longest cycle in days. Note | `classification`, `shortestCycleDays`, `longestCycleDays` |
| Chlamydia treatment, ectopic pregnancy, acne, excess hair growth, milky nipple discharge | Yes, No, Unknown. Note | State only |
| Painful periods, deep pain during intercourse | Yes, No, Unknown, Not applicable. Note | State only |
| Polycystic ovarian morphology | Present, Absent, Unclear. Note | State only |
| Pregnancy test | Positive, Negative, Unknown. Note | State only |
| Uterine structural findings | Affects the cavity, Does not affect the cavity, Unclear. Note | `classification` |
| LH, FSH, estradiol, AMH, prolactin, TSH, testosterone | Section 6; or Not tested, Unknown | Section 6 |
| Progesterone | Section 6, with its own choices; or Not tested, Unknown | Section 6 |
| Antral follicle count | Whole number; or Unknown. Note | Number |
| **BMI** `context.bmi` (new) | Number in kg/m²; or Unknown | Number, unit `kg/m²` |
| **Weight** `context.weight` (new) | Number, with kg or lb; or Unknown | Number, unit `kg` or `lb` |
| **Weight change** `context.weight_change` (new) | Loss, Gain, Stable; or Unknown. Note | `classification` `LOSS`, `GAIN` or `STABLE` |
| Semen analysis, tubal patency assessment | Does it apply? Was it performed? Then the choices of Clinical Input Model Section 6.5. Note | `classification` |
| The other eight investigations | Does it apply? Was it performed? Note | No value |
| Diet, exercise and training; Other information | Text | Text |

- **"Yes" and "No"** are the words for the states `POSITIVE` and `NEGATIVE` of history and symptoms, in the form, on cards and in results.
- **"Not assessed" is no longer offered** for history, symptoms, the menstrual pattern, polycystic ovarian morphology, uterine findings, the pregnancy test and the follicle count. The doctor leaves the input out. "Not applicable" is offered only for the two inputs above and in the applicability question. All six states stay in the data model (Constitution Article IV), and a loaded record keeps its state.
- **Cycle lengths** never set or suggest a classification, and no threshold is shown (FCI-050, FCI-052). They need no unit choice.
- **Semen analysis and tubal patency:** the result choices are offered unless the doctor answered "Not performed" or "Does not apply". Choosing a result does not answer whether the test was performed (FCI-080).
- **"Is there a report?"** stays for a performed investigation without a recorded result.

### 4.1 Weight

`context.body_weight` is replaced by the three inputs. No node, relationship or condition is added. Each input is mapped only if the present graph node `BODY_WEIGHT_CONTEXT` ("Contextual patient information including BMI and weight history") genuinely describes it:

| Input | Mapping | Reason |
|---|---|---|
| BMI | `BODY_WEIGHT_CONTEXT`, as before | Named in the description of the node |
| Weight change | `BODY_WEIGHT_CONTEXT`, as before | It is weight history, and E005 concerns "documented weight change/loss" |
| Weight | None | A single body weight is neither a BMI nor a weight history |

E005, the only relationship of this node, stays `UNSUPPORTED`, because it has no condition that can be evaluated. No weight entry therefore supports a cause, not even weight loss. As today, a BMI or a weight change can list functional hypothalamic amenorrhea (FHA) among the related causes. This is context and never evidence. BMI is never calculated, and weight change is never derived from two weights.

## 5. Number and unit rules

| Input | Limits | Decimals | Unit |
|---|---|---|---|
| Age, both partners | 10 to 100, inclusive | Yes, for example 17.9 | `years`, or omitted |
| Time trying to conceive | Above 0, up to 30 years or 360 months | Yes | Required: `months` or `years` |
| BMI | Above 0 | Yes | `kg/m²`, or omitted |
| Weight | Above 0 | Yes | Required: `kg` or `lb` |
| Antral follicle count | 0 or more | No | None |
| Shortest and longest cycle | 1 or more; shortest not above longest | No | Days, no unit field |
| Laboratory number | 0 or more | Yes | Optional; Section 6 |
| Limits of a reference range | 0 or more | Yes | Section 6 |

| ID | Rule |
|---|---|
| GDI-010 | A number field shall accept digits and one decimal separator, and no letters. Where whole numbers are required, it shall accept digits only. `,` and `.` are both decimal separators. A number that can be read in two ways, such as `1,234`, shall be clarified by the doctor (FCI-041). |
| GDI-011 | It shall have an up and a down control, which also work with the arrow keys. They shall stop at the limits. Whole numbers, age, durations, BMI and weight change by 1, and a laboratory number by one unit of its last entered decimal place. An empty field starts at the lowest allowed whole number; age, BMI and weight start at the values of CFC-001 (changed on 2026-12-27, [amendment](../04-frontend/case-files-and-cards-amendment.md)). |
| GDI-012 | The mouse wheel shall never change a number, also when the field has the focus. |
| GDI-013 | The number shall be kept exactly as entered, including `5.20`. No value shall be rounded or corrected. A value outside the limits shall be refused with a text at the field, and shall stay visible. |
| GDI-014 | The adult limit of 18 years is unchanged and exact: 17.9 is below it (GES-054). |

## 6. Laboratory results

A result has a **number**, a **classification**, or both. They are separate fields, and neither is derived from the other.

| Part | Control | Request |
|---|---|---|
| Number | Exactly, Less than, More than, and the number. "Exactly" needs no choice | `reportedValue`; `comparator` `LESS_THAN` or `MORE_THAN`, omitted for exactly; `reportedDetails` holds the number as entered |
| Unit | List below, with "Other" | `unit` |
| Classification | Low, Normal, Raised, or Not classified | `classification` |
| Classification of progesterone | Confirms ovulation, Does not establish ovulation, Unclear, or Not classified | `CONFIRMS_OVULATION`, `DOES_NOT_ESTABLISH_OVULATION`, `UNCLEAR` |
| Reference range | Lower limit, upper limit; a different unit only if the doctor says so | `referenceRange` with `low`, `high`, `unit` |

| ID | Rule |
|---|---|
| GDI-020 | A new record with a result shall contain a number, a classification, or both. |
| GDI-021 | The classification of the doctor shall take precedence over the range comparison, as today (RRC-007). If they differ, both shall be shown. |
| GDI-022 | Only an exact number shall be compared with the range. A result with a `comparator` shall return `NOT_COMPARED` with the reason `NOT_A_SINGLE_NUMBER`. |
| GDI-023 | No unit shall be converted or treated as equal to a differently written one. A number without a unit can be confirmed; it is not compared, and the interface says that no unit was entered (FCI-043). |
| GDI-024 | "Other" shall require the unit as text. The same list shall be offered for the range. |
| GDI-025 | In the form, a lower limit above the upper limit shall be corrected by the doctor. The API keeps returning `LIMITS_REVERSED`. The form no longer offers a range as text; the property `text` stays in the API. |
| GDI-026 | The progesterone choice shall be information only. It shall have no mapping, and change no relationship, status or suggestion. The approved rule for the record itself stays: any recorded progesterone result answers the question about an ovulation assessment (investigation catalog, E058). |

**Units offered.** A unit is a way to write down a result and no medical statement. Pages are PDF pages.

| Result | Units from the approved sources | Added by the Project Owner, not in the sources |
|---|---|---|
| LH | IU/L (SRC-010 p. 11) | mIU/mL |
| FSH | IU/L (SRC-010 p. 11), mIU/mL (SRC-004 p. 22) | — |
| Estradiol | pg/mL (SRC-010 p. 11) | pmol/L |
| Progesterone | ng/mL (SRC-010 p. 11), nmol/L (SRC-006 p. 20) | — |
| AMH | ng/mL (SRC-010 p. 11), pmol/L (SRC-006 p. 23) | — |
| Prolactin | ng/mL (SRC-010 p. 11), µg/L and mIU/L (SRC-011 p. 2) | — |
| TSH | µU/mL (SRC-010 p. 11), mIU/L (SRC-006 p. 63) | — |
| Testosterone | ng/dL (SRC-010 p. 11) | nmol/L |

## 7. Request and validation

The change is breaking. Backend, frontend, stored responses, prepared cases and desktop package change together, as in earlier amendments.

**New optional property of every input:** `description`, a non-blank string. It is returned unchanged and never evaluated or logged. (Until 2026-12-27: `originalWording` and `note`.)

**Record without a value.** A record with the state `POSITIVE` and `originalWording`, but without a `value`, means: a result is reported, but not classified. It counts as recorded, so an investigation is Performed or its related result is recorded, and no duplicate test is suggested. This is how a vignette states "semen analysis normal".

This needs no new rule in the engine. On 2026-12-26 the text values were removed from the seven form requests and the seven prepared cases and sent to the unchanged backend. All 14 assessments were identical, apart from the returned input itself.

| ID | Rule |
|---|---|
| API-078 | `value` shall have the form of Section 4 for each input of the mapping catalog. A text in place of a structured answer shall be rejected. Text stays valid for `context.reported_diet_exercise_training` and for inputs outside the catalog. |
| API-079 | Numbers, units and choices shall be checked against Sections 4 to 6. An unknown choice shall be rejected. The engine keeps its own rule and reports an unknown choice as `UNSUPPORTED` if a case reaches it in another way. |
| API-080 | A record with the state `POSITIVE` of an input that takes a value shall contain the value or, for an investigation, `performance` `PERFORMED`. A `description` does not suffice (changed on 2026-12-27). |
| API-081 | All errors shall be returned together (API-021) with the path of the field. No submitted value shall appear in a message or log. |

| Situation | Code |
|---|---|
| Text or another form instead of the structured value; a value where only a state is allowed | `VALUE_FORM_NOT_ALLOWED` |
| Number outside the limits, not whole where required, or shortest cycle above longest | `VALUE_OUT_OF_LIMITS` |
| Required unit missing, or not one of the allowed units | `UNIT_NOT_ALLOWED` |
| Choice that is not in the list | `CHOICE_NOT_RECOGNIZED` |
| Recorded result without a value and without a performed investigation | `RESULT_NOT_SUPPLIED` |

`AGE_REQUIRED` and `AGE_NOT_UNIQUE` stay. An age outside 10 to 100 gives `VALUE_OUT_OF_LIMITS`. The rules L1 to L14 and their table of 1,920 combinations are unchanged; they check an investigation record for contradictions. API-080 applies in addition.

**Authority.** Number limits, whole numbers, units and their sources are stored once, in a new versioned backend file with a schema, `clinical-inputs/clinical-input-value-rules-v1.json`. Choices stay in the vocabulary registry. A frontend test compares the form with both files, as for the mapping catalog (FCI-003).

| Artifact | Now | After |
|---|---|---|
| Input mapping catalog | 3.0.0, 34 inputs | 4.0.0, 36 inputs |
| Value vocabulary | 1.3.0 | 1.4.0: progesterone and weight change |
| Value rules | — | 1.0.0 |
| Graph, eligibility policy, investigation catalog, passage selection, propagation policy, guideline notes | — | Unchanged |

## 8. Cards and results

| ID | Rule |
|---|---|
| GDI-030 | The title of a card shall contain the structured answer. |
| GDI-031 | Below it, "Description" shall be shown, only if present, less prominent than the title (changed on 2026-12-27). |
| GDI-032 | A missing classification shall be visible in the title, in words and not only by color. In the results, M33 stays and names the number or the cycle lengths (changed on 2026-12-27). |
| GDI-033 | Where a text of the results quotes a recorded entry, it shall use the structured answer. It shall not present a description as a result. |
| GDI-034 | All explanations, evidence, statuses, groups and limitations shall stay as they are. |

| Situation | Title |
|---|---|
| Choice | Polycystic ovarian morphology: Present |
| Number | FSH result: 12.0 IU/L, Raised |
| Number with comparator | Estradiol result: less than 20 pg/mL, not classified yet |
| Reported, no choice | Semen analysis: not classified yet |
| Performed, nothing recorded | Semen analysis: performed, no result recorded |
| Not performed | Semen analysis: not performed |
| Investigation without result choices | Pelvic ultrasound: performed |
| Unknown | Weight change: Unknown |

**Information-only texts.** A label shall be true for the input and the partner.

| # | Inputs | Text |
|---|---|---|
| I1 | Acne, pregnancy test, antral follicle count, weight, diet, exercise and training, age of the Male partner; BMI and weight change of the Male partner; other inputs that change nothing for this partner | For information only. This version does not use it to evaluate possible causes. |
| I2 | BMI and weight change of the Female partner | For information only. It can list a related cause, but does not support or exclude one. |
| I3 | Progesterone | What this result says is for information only and is not evaluated. A recorded result counts as an answer to the question about an ovulation assessment. |
| — | Time trying to conceive | No such label; W2 to W4 stay, because it can lead to the semen analysis suggestion |
| — | Age of the Female partner | No label; it decides which PCOS criteria apply |

I1 to I3 replace W1, W5 and W7 for these inputs; W13 stays. "Not classified yet" is not shown for progesterone, because no evaluation needs its choice.

## 9. Vignettes and prepared cases

The assignment (`infertility-debugger-task.html`) and `fertility-knowledge-graph/specs/vignettes.md` are not changed. The seven vignettes keep their 62 records, and no fact is added or removed.

> **Replaced on 2026-12-27:** GDI-040 to GDI-042, the table below and Section 10 record the state of TASK-069. The [case files amendment](../04-frontend/case-files-and-cards-amendment.md), Section 5, now holds the answers, descriptions and expected results.

| ID | Rule |
|---|---|
| GDI-040 | Every text that a vignette or prepared case holds today as its value or reported detail shall be kept, character for character, as `originalWording`. |
| GDI-041 | A structured answer shall be added only where the wording states it directly, as listed below. All other entries stay Not classified. |
| GDI-042 | An automated comparison with the present files shall prove GDI-040, and that identifiers, subjects, states, origins, contexts, answers and existing classifications are unchanged. |

| Wording | Structured answer |
|---|---|
| "14 months", "2 years" and the other durations | 14 months, 2 years |
| "BMI 31", "BMI 18" | BMI 31, BMI 18 |
| "gaining weight" | Weight change: Gain |
| "Periods every 35 to 60 days" | Shortest 35, longest 60 days; the classification stays as it is today |
| "Regular 28-day cycles" | Shortest and longest 28 days; the classification stays as it is today |
| "Regular cycles, shortened from 29 to 24 days over two years" | No cycle lengths, because the two numbers describe a change |
| Progesterone "confirms ovulation" | Confirms ovulation |
| Semen analysis "normal", "tubes open", TSH "normal", the fibroid | **None. The doctor classifies them** |

The other classifications of laboratory results and the menstrual classifications of the prepared cases stay exactly as they are.

## 10. Expected effect on results

| Result | Expected change |
|---|---|
| Supported causes, causes to consider, related causes, criteria, evidence | None |
| Statuses and suggestions of the seven vignettes, as loaded and after classification (frontend Section 44.4) | None |
| The three result-driven scenarios (tubes, semen, TSH) | None |
| Texts that quote an entry; the seven reports | Durations, weight entries and original wording are shown in the new form |

**Legitimate changes of an investigation status** can occur only for new input, and only for these reasons:

1. Text alone can no longer be recorded as a result, so it no longer hides a suggestion.
2. An investigation without result choices is Performed because the doctor says so, and not because a text was entered.

Any other difference is examined and reported to the Project Owner. Neither the expected results nor the rules are adjusted silently.

## 11. Acceptance criteria

1. Each input offers exactly the control and the choices of Section 4. Nothing is preselected.
2. For each number field: letters cannot be entered; the up and down controls, the arrow keys and the limits work; the mouse wheel changes nothing with and without focus.
3. Age: 9.9 and 100.1 are refused and 10, 17.9, 18 and 100 accepted, in the form and by the API, for both partners. 17.9 uses the PCOS criteria below 18.
4. Time trying: 0, 30.1 years and 361 months are refused; 0.5 years, 30 years and 360 months are accepted.
5. `5.20` and `5,20` are kept as entered. `1,234` must be clarified.
6. Each unit list equals Section 6, starts with "Choose unit" and ends with "Other". No unit is converted.
7. A number and a classification can be recorded together and changed separately. If they differ, the classification decides and both are shown. "Less than" and "More than" are not compared.
8. "asdf" cannot be recorded as a result of any structured input in the form, and the API rejects it as a value with the code of Section 7. As a note it changes nothing: responses with and without notes and original wording differ only in these two properties.
9. The six situations of Section 2, and "performed, no result recorded", are told apart in the form, on the card, in the request and in the results.
10. A semen analysis with only original wording, or performed without a result, is not suggested again. The first is named as not classified.
11. BMI, weight and weight change are separate, are mapped as in Section 4.1 and support no cause. No other mapping changes.
12. The progesterone choice changes nothing but its own display.
13. Every original wording equals the text in the present files. The assignment, the graph and `vignettes.md` are unchanged.
14. The seven vignettes, as loaded and after classification, the seven prepared cases and the three scenarios give the results of Section 10.
15. Titles, original wording, notes and the texts I1 to I3 are as in Section 8. Each label is true for its input and partner, proven by comparing assessments with and without the record.
16. All seven reports are generated again from the running backend. Each difference is one of Section 10.
17. All new controls work with the keyboard, have labels, and fit a width of 420 pixels.

## 12. Affected items after approval

| Document | Items |
|---|---|
| Clinical Input Model | Sections 3.2, 6.1, 6.2, 6.5, 6.6 and 8 (rules 1, 2 and 8); CIN-017 (limits of Section 5 only), CIN-019 |
| REST API contract | Sections 5.2, 5.6, 5.6.2, 6, 14 and 16; API-017, API-018 (API-080 applies beside it) |
| Frontend specification | FCI-002, FCI-030, FCI-031, FCI-034 to FCI-037, FCI-040, FCI-042, FCI-045, FCI-057, FCI-058, FCI-095, FCI-129; Sections 16, 18 to 21, 24, 25.2 to 25.4, 26, 38.2 and 44.4; CI-1, CI-6, CI-8, CI-10, CI-11, CI-13, CI-14, CI-24, CI-25, CI-28 to CI-31; 34 becomes 36 inputs, 34 for the Female and 18 for the Male partner |
| UX amendment | Sections 7.2, 7.3 and 8. The deferred weight inputs are decided here |
| Implementation plan | Section 20 |

## 13. Decisions of the Project Owner (2026-12-26)

| # | Decision |
|---|---|
| R1 | The backend rejects arbitrary text and unknown choices as structured answers. Unknown and Unclear stay valid where defined. Original wording and notes never establish a classification |
| R2 | The age of both partners is 10 to 100 years, inclusive, with decimals. It is required for the Female and optional for the Male partner |
| R3 | BMI and weight above 0; laboratory numbers 0 or more; follicle count a whole number, 0 or more. No upper limit. Values are finite, and their precision is kept |
| R4 | The vignettes load the cycle lengths they state. Both are positive, and the shortest is not above the longest. They never assign a menstrual classification |
| R5 | BMI keeps its present relationship. Weight and weight change get one only where its meaning genuinely matches (Section 4.1). Context never becomes evidence |
| R6 | A recorded progesterone result means that the test was performed, so it is not suggested again, whatever the interpretation. "Does not establish ovulation" does not mean that ovulation did not occur, and Unclear stays distinct. No recommendation or inference follows from the choice |
