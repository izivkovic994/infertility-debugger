# Proposed Amendment: Clinical Input Forms

**Status: Proposed, ready for acceptance. The Project Owner approved the proposal, the six requirements, F1 to F6, G1 and G3 on 2026-12-24. The interim weight selector (G2) is deferred under the condition set for it (Section 8). Not implemented.** Until this text is accepted and merged into it, the [frontend specification](frontend-workflows-input-and-results.md) applies unchanged.

## 1. Purpose and boundary

> The complexity should exist in the reasoning engine where necessary, not be pushed onto the doctor through unnecessarily complicated forms.

This amendment changes how the doctor enters information. It changes no request or response format, no clinical rule, no input key, no mapping and no investigation status. It is separate from TASK-041 to TASK-051.

**Not included, each a separate future decision:**

- separate inputs for weight, BMI and weight history (Section 8)
- which question an ultrasound or another investigation addressed (Clinical Input Model Section 13.3)
- the meaning of `POSITIVE` and `NEGATIVE` for reported results (frontend specification Section 19.4)
- a classification derived from a number or a reference range
- new menstrual classifications, such as "irregular"
- inputs for previously established diagnoses

## 2. Decisions and coverage

### 2.1 Project Owner decisions

| # | Decision |
|---|---|
| U1 | The section heading establishes the subject. Repeated partner labels are removed. |
| U2 | The form may set an information state from what the doctor entered. Entry never implies patient-reported origin, clinical assessment, absence, normality, applicability or performance. |
| U3 | A field shows only the states that fit it. All six internal states stay. |
| U4, F2, F3 | The origin starts as "Not established". It is preset only when the data-entry context itself establishes a laboratory or imaging report, never because of the field type. |
| U5 | Units and reference ranges appear only where they make sense. |
| U6, F5 | Plain language replaces technical terms. Clinically relevant limitations stay visible. |
| F1 | "Nothing recorded" is not offered for new records. Existing records with this state are kept. |
| F4 | Age is a number in years, without a range and without positive or negative choices. |
| F6 | Weight, BMI and weight history stay separate concepts, to be settled as input-model work. They are not merged into one free-text field. |

### 2.2 The six requirements

| # | Requirement | Where |
|---|---|---|
| UX-001 | Remove repeated partner labels | FCI-110 |
| UX-002 | Sticky partner headings with "Add information" | FCI-111 to FCI-113, Section 3.1 |
| UX-003 | Origin for every field, without needless mandatory choices or invented sources | FCI-119 to FCI-121, Section 5, "Origin" in Section 7.3 |
| UX-004 | States that fit the type of information | FCI-114 to FCI-118, Section 4, "Choices" in Section 7.3 |
| UX-005 | Technical complexity stays inside the application | FCI-114, FCI-122, Sections 4 and 9 |
| UX-006 | A suitable control for every field | Sections 6 to 8 |

## 3. Requirements

| ID | Proposed requirement | Based on |
|---|---|---|
| FCI-110 | In a partner or couple section, the heading states the subject. Records, forms and field labels inside it do not repeat it. The subject is still named where the heading is not visible: in error lists, in the confirmation for removing a record, and in the accessible name of every action. | U1 |
| FCI-111 | While a section is scrolled, its heading and "Add information" stay at the top of the window. | UX-002 |
| FCI-112 | When the next section reaches the top, its heading replaces the previous one. Two headings never cover each other. "Add information" always belongs to the heading beside it. | UX-002 |
| FCI-113 | An opened form is brought into view and receives the focus, wherever its action was used. Scrolling and focus follow Section 3.1. | UX-002 |
| FCI-114 | "Recorded" means only that information was entered. It never stands for its origin, for an assessment, or for a normal or abnormal result. | U2 |
| FCI-115 | The form sets a state only as stated in Sections 4 and 7.2. A state the doctor chose is never replaced by one the form would set. | U2 |
| FCI-116 | Entering information never sets or suggests: absent, normal, a classification, applicability, performance or report availability. | U2 |
| FCI-117 | The form never creates a record for something the doctor did not enter. An unanswered field has no record and is not recorded as unknown. | U2, U3 |
| FCI-118 | An existing record keeps its content, state and origin. Nothing is migrated or deleted. Section 4.4 applies when it is corrected. | F1 |
| FCI-119 | The origin starts as "Not established" and may stay so. It is always shown in the record and can always be changed. It never prevents confirmation. | F2 |
| FCI-120 | The origin may be preset to "Laboratory report" or "Imaging report" only when the doctor has explicitly stated that the information being entered comes from such a report. A field name, a unit, a reference range, typed words, a partner or another record do not state this. | F3 |
| FCI-121 | Version 1 has no such data-entry context, so it presets no origin. | F3 |
| FCI-122 | Input keys, codes, graph terms and mapping status are not shown in the form. Uncertainty, limitations, conflicting records and the origin are never hidden for the sake of simplicity. | U6 |
| FCI-123 | The same entered information gives the same assessment as before. Section 10 lists the only differences in the request. A loaded vignette gives an unchanged request. | Compatibility |

### 3.1 Scrolling and focus

| Situation | Behavior |
|---|---|
| Scrolling down inside a section | Its heading stays visible until the end of the section. |
| Reaching the next section | The next heading pushes the previous one out. This applies to Female partner, Male partner and Couple. |
| "Add information" used far down in a section | The list of inputs opens at the start of that section, is scrolled into view below the heading, and receives the focus. An unfinished edit is protected first, as today (FWF-006). |
| Correct, Add another, or a link from an error or a result | The form opens at its record, is scrolled into view and receives the focus. |
| Moving through fields with the keyboard | The focused field is never covered by the heading. |
| Confirming or cancelling | The focus moves to the record concerned, or to "Add information" if there is none. |
| Narrow window, down to 420 pixels | Heading and action stay on one line or wrap together. |
| Very low window or strong enlargement | The heading scrolls normally, so that it does not take the space the form needs. |

The present page structure supports this. On a test page with the real stylesheet, at 1256 and 492 pixels, a sticky section heading behaved as described in the first two rows. The application itself has not been tested, and it has no scrolling or focus behavior for opened forms yet.

## 4. Information states

### 4.1 States set by the form

This applies to fields where the doctor enters a value, a description or a classification. For a finding, the doctor always chooses Present or Absent. For investigations, Section 7.2 applies.

| The doctor | State sent | Shown as |
|---|---|---|
| enters a value, a description or a classification | `POSITIVE` | Recorded |
| chooses Unknown | `UNKNOWN` | Unknown |
| chooses Not tested or Not assessed | `NOT_ASSESSED` | Not tested or Not assessed |
| chooses Not applicable | `NOT_APPLICABLE` | Not applicable |
| does nothing | The record cannot be confirmed | "Enter the information or choose an answer." |

`POSITIVE` keeps its present, limited meaning: something was recorded (FCI-034, FCI-046). It is never shown as "positive". Every request still contains an explicit state (API-015).

If a value is present and the doctor chooses Not tested, Not assessed or Not applicable, both are kept, and the form asks which is right (FCI-038).

### 4.2 "Nothing recorded"

It is not offered for a new record, because creating no record says the same. The state stays in the model and the API. An existing record that has it keeps it and still shows "Nothing recorded". For an investigation, the form sends the state when no result was entered (Section 7.2), shown as "No result recorded". The doctor does not choose it.

### 4.3 Labels

| State | Fields | Now | Proposed |
|---|---|---|---|
| `POSITIVE` | Findings | Reported present | **Present** |
| `NEGATIVE` | Findings | Reported absent | **Absent** |
| `POSITIVE` | Laboratory results, other results, investigations | Result reported | **Recorded** |
| `POSITIVE` | Background, menstrual pattern, Other information | Information reported | **Recorded** |
| `POSITIVE`, `NEGATIVE` | Pregnancy test | Positive, Negative | **Positive, Negative** (unchanged) |
| `UNKNOWN` | All that offer it | Unknown | **Unknown** (unchanged) |
| `NOT_ASSESSED` | Laboratory results and pregnancy test | Not assessed | **Not tested** |
| `NOT_ASSESSED` | Investigations | Not assessed | **Not assessed** (unchanged). It describes the result only; the performance answer is always shown separately. |
| `NOT_ASSESSED` | All others | Not assessed | **Not assessed** (unchanged) |
| `NOT_APPLICABLE` | All that offer it | Not applicable | **Not applicable** (unchanged) |
| `MISSING_NOT_RECORDED` | Investigations | Nothing recorded | **No result recorded** |
| `MISSING_NOT_RECORDED` | Existing records of other fields | Nothing recorded | **Nothing recorded** (unchanged, not offered) |

### 4.4 Correcting an existing record

- Opening a record changes nothing. Its state and origin are shown, also when the form does not offer them for new records.
- The state stays as it is while the doctor changes only the origin, source, context, unit, range or classification.
- The form sets the state again only when the doctor changes the value, the choice, or an answer about applicability or performance. The new state is visible before confirmation.
- Content that does not fit the control, such as "14 months" in a number field, opens as text exactly as entered.

## 5. Origin

Every record keeps exactly one origin, because the source may differ within one case. There is no origin for the whole case: it would assign a source that nobody stated.

| Level | Fields | Why |
|---|---|---|
| **In the form** | Acne, excess hair growth, milky nipple discharge | An observed sign and a reported symptom are different information. The application has no separate examination input, so only the origin keeps the difference. |
| **In the form** | Laboratory results, pregnancy test, antral follicle count, the two imaging reports | A result from a report and a result from memory are different information. |
| **In the form** | Body weight, BMI or weight history | It may be measured or reported. |
| **In details** | All other fields | The origin is kept when known but is rarely needed to read the entry. |

- At both levels the origin starts as "Not established". No choice is mandatory.
- "In details" means under "Source and details", with the source description and the method, timing or context. A separate origin of a classification stays available there.
- No assessment uses the origin. It serves the doctor and traceability.
- **A preset would need an explicit context**, for example an action "Enter results from a laboratory report" with which the doctor states the source once. Such an action is not part of this amendment.

## 6. Units and reference ranges

| Fields | Unit | Reference range |
|---|---|---|
| Laboratory results | Optional, as reported | Optional, as reported: lower limit, upper limit or text. "The range has a different unit" opens the field for it. |
| Age | Years, fixed by the label and sent as the unit when the doctor enters or changes the age | None |
| Time trying to conceive | Months or years, required with the number | None |
| Body weight, BMI or weight history | Optional, as entered (Section 8) | None |
| Antral follicle count | None; it is a count | None |
| All others | None | None |

The notes "No unit was entered" and "No reference range was entered" are shown only for fields that offer them. For a laboratory result they stay visible.

## 7. Field-specific controls

### 7.1 Rules for groups of fields

- **Findings:** one choice, with optional details in the doctor's own words. Neither the details nor another record sets the choice.
- **Age:** one number in years. It has no state to choose. An unknown age is not recorded. An entry that is not a number cannot be confirmed. Its plausibility is not judged.
- **Time trying to conceive:** a number and a choice of months or years. Both are required, unless the doctor chooses Unknown. An explanation may be added as text under "Source and details". Text alone cannot be confirmed as a duration, and the application never reads a duration from text. Request for 14 months:

  ```json
  { "state": "POSITIVE", "value": 14, "valueAsRecorded": "14", "unit": "months" }
  ```

  An explanation is sent as `provenance.methodOrContext`. The present rule for semen analysis uses only that a duration is recorded. It reads neither the number nor any text and has no threshold. An existing entry such as "14 months" in a vignette stays text, is not converted, and still counts as recorded. To change it, the doctor enters a number and a unit.
- **Laboratory results:** the result as reported. "Not tested" describes this result only. It creates no investigation record, changes no performance answer, and is not a related result. For six results, "How was this result described?" stays a separate question that starts as "Not classified". A person selects Low, Normal or Raised. The number, the range or a word such as "low" never sets or suggests it (FCI-055).
- **Menstrual pattern:** details and classification are separate. "Irregular" or "every 35 to 60 days" is kept as entered and stays "Not classified" until a clinician's classification is recorded (FCI-050).
- **Diagnoses:** no input exists for a previously established diagnosis. It can only be written under Other information, which is not used in the evaluation. Chlamydia treatment and ectopic pregnancy are recorded as history.

### 7.2 Investigations

Three separate facts are asked: Does it apply? Was it performed? What was the result? Each question may stay unanswered. The form fills in none of these answers.

**Information state.** The API requires a state in every record. For investigations it describes only the result. The first row that applies decides:

| Entered by the doctor | State sent |
|---|---|
| "Does not apply" | `NOT_APPLICABLE` |
| "Not performed" | `NOT_ASSESSED` |
| A result | `POSITIVE` |
| None of these, but at least one question is answered | `MISSING_NOT_RECORDED` |
| Nothing at all | No record; it cannot be confirmed |

**The four situations.** Example: a tubal patency assessment of the Female partner. Only the parts that differ are shown. Each record also has `id`, `concept`, `attribution` and `provenance` with the origin `UNRESOLVED` ("Not established") unless the doctor chose another.

**1. Explicitly not performed**

```json
{
  "state": "NOT_ASSESSED",
  "investigationLifecycle": { "performance": "NOT_PERFORMED" }
}
```

**2. Performed, without a recorded result**

```json
{
  "state": "MISSING_NOT_RECORDED",
  "investigationLifecycle": { "performance": "PERFORMED" }
}
```

The form then also asks "Is there a report?". The answers "It exists but cannot be accessed", "No result record" and "Unknown" add `resultAvailability` with `REPORT_UNAVAILABLE`, `NO_RESULT_RECORD` or `UNKNOWN`. Unanswered, it is omitted.

**3. Performed, with a recorded result**

The doctor answered "Performed" and entered the result:

```json
{
  "state": "POSITIVE",
  "value": "tubes open",
  "investigationLifecycle": { "performance": "PERFORMED" }
}
```

The doctor entered the result and left the performance question unanswered:

```json
{
  "state": "POSITIVE",
  "value": "tubes open"
}
```

**4. Performance unknown**

```json
{
  "state": "MISSING_NOT_RECORDED",
  "investigationLifecycle": { "performance": "UNKNOWN" }
}
```

If applicability was answered, each example also contains `applicability`.

**What the doctor sees and what the assessment derives.** The derived status follows Next-Step Prioritization Section 3.1 unchanged. It is shown here for one record, an open question and no related result.

| Situation | Performance shown | Result shown | Derived status after TASK-046 |
|---|---|---|---|
| 1. Not performed | Not performed | Not assessed | Outstanding if it applies; Applicability question if that is unanswered or unknown; Not applicable if it does not apply |
| 2. Performed, no result | Performed | No result recorded | Performed |
| 3. Performed, with a result | Performed | tubes open | Performed |
| 3. Result, performance unanswered | **Unanswered** | tubes open | Performed, because the result is in this investigation's own record (D4) |
| 4. Performance unknown | **Unknown** | No result recorded | Record unclear; Not applicable if it does not apply |
| 4. Performance unknown, with a result | **Unknown** | tubes open | Record unclear, because the explicit answer stands |
| Performance unanswered, no result | **Unanswered** | No result recorded | Record unclear if it applies; Applicability question if applicability is unknown; Not applicable if it does not apply |

**Rules**

- Unknown is an answer and is sent. Unanswered is no answer and is omitted. The form shows them with different words and never changes one into the other.
- **Performance and result state are independent.** Only the performance answer says whether the investigation was performed. The information state never replaces, overrides or fills in that answer.
- `MISSING_NOT_RECORDED` means that no result is recorded. It does not mean that the investigation was not performed.
- `NOT_ASSESSED` does not mean "Not performed" by itself. A record with `NOT_ASSESSED` and the answer "Performed" is Performed. With performance unanswered, it stays unanswered.
- A performed investigation without a result stays Performed.
- The result field stays visible while performance is unanswered or unknown.
- A result recorded in another field, such as an AMH result for an ovarian reserve assessment, changes nothing in this record. The assessment may name it as related. It never shows that the complete investigation was performed.
- If a result is entered together with "Not performed" or "Does not apply", the form keeps both and asks which is right. "Performed" together with "Does not apply" is reported by the backend as today. Nothing is corrected.
- "Report available" is not offered, because an entered result already says it, and the form does not send it. An existing record that contains it keeps it.
- The statement that the male partner provides the specimen of a semen analysis stays (FCI-022).

On 2026-12-24, every request in this section was sent to the unchanged backend. It accepted the four situations and their variants with the answers unchanged, and rejected the contradictory combinations with rules L2, L6, L7 and L13. The derived statuses could not be checked, because they are not implemented yet.

### 7.3 All fields

"In form" and "In details" are the levels of Section 5. "More" holds choices that are rarely needed. "Used" describes the present version and is not shown as a promise (FCI-001).

| # | Field | Section | Type | Control | Choices | Unit and range | Origin | Used |
|---|---|---|---|---|---|---|---|---|
| 1 | Menstrual pattern | Female | Categorical pattern | Details, and a separate classification: Oligomenorrhea, Amenorrhea, Regular, Other or ambiguous, Not classified | Unknown, Not assessed; More: Not applicable | None | In details | Classification only |
| 2 | Chlamydia treatment | Both | Medical history | One choice; details such as when | Present, Absent, Unknown, Not assessed; More: Not applicable | None | In details | Yes, Female partner |
| 3 | Ectopic pregnancy | Female | Medical history | One choice; details such as when | As 2 | None | In details | Yes |
| 4 | Painful periods | Female | Symptom | One choice; details in own words | As 2 | None | In details | Yes |
| 5 | Deep pain during intercourse | Female | Symptom | One choice; details in own words | As 2 | None | In details | Yes |
| 6 | Milky nipple discharge | Both | Symptom or sign | One choice; details | As 2 | None | In form | Recorded, not evaluated |
| 7 | Acne | Both | Symptom or sign | One choice; details | As 2 | None | In form | No |
| 8 | Excess hair growth | Female | Symptom or sign | One choice; details | As 2 | None | In form | No |
| 9 | Age | Both | Numeric attribute | Number, "Age in years" | None | Years; no range | In details | No |
| 10 | Time trying to conceive | Couple | Duration | Number, with months or years; optional explanation | Unknown | Months or years, required; no range | In details | Yes, for the semen analysis question |
| 11 | Body weight, BMI or weight history | Both | Three different facts | Present entry, unchanged until the input-model decision (Section 8) | Unknown | Unit optional; no range | In form | Recorded, not evaluated |
| 12 | Diet, exercise and training | Both | Lifestyle | Description | Unknown, Not assessed; More: Not applicable | None | In details | Recorded, not evaluated |
| 13 | LH result | Both | Laboratory result | Result; description Low, Normal, Raised or Not classified | Not tested, Unknown; More: Not applicable | Both optional | In form | Classification, Female partner |
| 14 | FSH result | Both | Laboratory result | As 13 | As 13 | Both optional | In form | Classification, Female partner |
| 15 | Estradiol result | Both | Laboratory result | As 13 | As 13 | Both optional | In form | Classification, Female partner |
| 16 | AMH result | Female | Laboratory result | As 13 | As 13 | Both optional | In form | Classification |
| 17 | Prolactin result | Both | Laboratory result | As 13 | As 13 | Both optional | In form | Classification |
| 18 | TSH result | Both | Laboratory result | Result, without a classification | As 13 | Both optional | In form | Recorded, not evaluated |
| 19 | Testosterone result | Both | Laboratory result | As 13 | As 13 | Both optional | In form | Classification, Female partner |
| 20 | Progesterone result | Female | Laboratory result | Result, without a classification | As 13 | Both optional | In form | No |
| 21 | Pregnancy test result | Female | Test result | One choice; details | Positive, Negative, Unknown, Not tested; More: Not applicable | None | In form | No |
| 22 | Antral follicle count | Female | Count | Number, or as reported | Unknown, Not assessed; More: Not applicable | None | In form | No |
| 23 | Polycystic ovarian morphology | Female | Imaging finding | One choice; report text as details | As 2 | None | In form | Yes |
| 24 | Uterine structural findings | Female | Imaging report | Report text | Unknown, Not assessed; More: Not applicable | None | In form | Recorded, not evaluated |
| 25 | Ovarian reserve assessment | Female | Investigation | Three questions of Section 7.2 | Applies: Yes, No, Unknown. Performed: Yes, No, Unknown. Both may stay unanswered. | None | In details | Status |
| 26 | Ovulation assessment | Female | Investigation | As 25 | As 25 | None | In details | Status |
| 27 | Androgen assessment | Both | Investigation | As 25 | As 25 | None | In details | Status, Female partner |
| 28 | Prolactin measurement | Both | Investigation | As 25 | As 25 | None | In details | Status |
| 29 | Thyroid function assessment | Both | Investigation | As 25 | As 25 | None | In details | No; its links are blocked |
| 30 | Pelvic ultrasound | Female | Investigation | As 25 | As 25 | None | In details | Status |
| 31 | Tubal patency assessment | Female | Investigation | As 25 | As 25 | None | In details | Status |
| 32 | Semen analysis | Male | Investigation | As 25 | As 25 | None | In details | Status |
| — | Other information | All | Free text | Text, with the privacy warning | Unknown, Not assessed | None | In details | No |

**Set by the form:** the state, under Section 4.1 or 7.2. For findings and the pregnancy test, the doctor's choice is the state.

**Kept for every field:** the state, the entry exactly as typed, unit and range as entered, the classification and its origin, the origin, the source description, the context, and for investigations every answer.

**Time trying to conceive** must stay. That it is recorded is one condition of the semen analysis rule (Next-Step Prioritization Section 3.0). "Unknown" does not meet it.

## 8. Body weight, BMI and weight history

These are three different facts: a measurement, a value calculated from weight and height, and a change over time. The present input holds all three. A bare number such as "31" does not say which is meant.

**Future input-model work, not decided here.** Three separate inputs are the intended direction:

| Input | Control |
|---|---|
| Body weight | Number with a unit |
| BMI | Number |
| Weight history | Description of the change |

This needs new keys in a new version of the input mapping catalog, backend tests and an amended frontend specification. The graph need not change if all three map to the existing `BODY_WEIGHT_CONTEXT`. The request format does not change, but the backend treats new keys as unknown until the catalog contains them. The present key must stay valid, because the seven unchanged vignette files use it. BMI shall not be calculated: height is not recorded, and a calculation needs its own approval.

**The interim selector is deferred.** The Project Owner approved a selector for the three types on the condition that the type stays distinguishable after saving, loading and reassessing, without a change of the API or the input model. The present structure does not ensure this. These are the requests it would have sent:

| Choice | Request, input `context.body_weight` |
|---|---|
| Body weight | `{ "state": "POSITIVE", "value": 72, "valueAsRecorded": "72", "unit": "kg" }` |
| BMI | `{ "state": "POSITIVE", "value": 31, "valueAsRecorded": "31", "unit": "kg/m²" }` |
| Weight history | `{ "state": "POSITIVE", "value": "gaining weight" }` |

- No property holds the chosen type. Weight and BMI would differ only in the optional free text `unit`, so the type would have to be guessed from it.
- Weight history would look like any other text, such as the existing "BMI 31".
- An additional property is rejected as `UNKNOWN_PROPERTY`. A new input key is accepted but treated as `OUT_OF_CONTRACT`.
- Keeping the type only in the frontend would lose it as soon as a case is exported, saved or read from the API. The present version saves no cases.

This was checked with the unchanged backend on 2026-12-24.

**Until the decision on separate inputs,** the present entry stays, with these changes only: no reference range is offered (U5), the state is set under Section 4.1, and the origin follows Section 5. The entry shows the note "Write which one this is, for example BMI 31, 72 kg or gaining weight." The note is guidance and prevents nothing. The application does not read or assign the type. This is not a final design for the three facts.

## 9. Wording

### 9.1 Texts

| # | Situation | Now | Proposed |
|---|---|---|---|
| W1 | Input not used for causes, in the form and the result | This input has no approved graph mapping. It is recorded and submitted in full. / Recorded. No approved graph mapping, so not used. | **Recorded. This version does not use it to evaluate possible causes.** |
| W2 | Time trying to conceive, in the form | As W1 | **It can lead to a question about the male partner's semen analysis. It does not support or exclude a cause.** |
| W3 | Time trying to conceive, when the returned question names it | As W1 | **Recorded. It is one reason for the question about the male partner's semen analysis. It does not support or exclude a cause.** |
| W4 | Time trying to conceive, when no returned question names it | As W1 | **Recorded. It did not lead to a question in this assessment. It does not support or exclude a cause.** |
| W5 | Connected, but not evaluated | Connected to the graph, but not evaluated in this version | **Recorded, but this version cannot evaluate it. This does not show whether it is normal or abnormal.** |
| W6 | Connected, but nothing follows from it | Connected to the graph, but no relationship starts from it in this assessment | **Recorded, but nothing was evaluated from it in this assessment.** |
| W7 | Not used for this partner | Recorded. The approved graph relationships of this input do not apply to this partner, so not used. | **Recorded. This version does not use it for this partner.** |
| W8 | Other information, in the form and the result | Not an approved clinical input. It is not used in the graph-based assessment. | **Recorded in your own words. This version does not use it to evaluate possible causes.** |
| W9 | Description of Other information | Information that has no approved input, in your own words. It is not an approved clinical input and is not used in the graph-based assessment. | **Anything that has no field of its own, in your own words. This version does not use it to evaluate possible causes.** |
| W10 | Privacy warning | Do not enter patient names or contact details. This text is kept and shown, but it is not used in the graph-based assessment. | **Do not enter patient names or contact details. This text is kept and shown, but this version does not use it to evaluate possible causes.** |
| W11 | No search result | No approved input in this section matches this search. It may belong to another section. You can also record it as Other information, below. | **Nothing in this section matches this search. It may belong to another section. You can also record it as Other information, below.** |
| W12 | Nothing entered | Choose a state. | **Enter the information or choose an answer.** |
| W13 | Limitation about progesterone in the result | A progesterone result has no approved graph mapping and is not used. | **This version does not use a progesterone result to evaluate possible causes.** |

**The present text about time trying to conceive is wrong in vignettes 4 and 7**, where it helps to open the semen analysis question. W3 and W4 depend only on the returned `upstreamInputIds`.

The approved messages M1 to M20 are not changed. Headings in the results, such as "Graph-supported provisional candidates", belong to the approved results and are not changed here.

### 9.2 Places to change together

When this amendment is approved, these places in the frontend specification receive the wording of Sections 4.3 and 9.1, so that no old label remains:

| Place | Change |
|---|---|
| Section 17, FCI-014 | W11 |
| Section 19 with 19.1 to 19.3 | Labels; FCI-034, FCI-035, FCI-037 and FCI-046 |
| Section 23, FCI-073 | W8 to W10 |
| Section 25.2 | W1, W2, W8; the count of inputs without a graph mapping is 7, not 10 |
| Section 26, column "State" of all seven tables | Labels only. Facts, codes and values stay. |
| Section 27: CI-8, CI-10, CI-24, CI-28 | Labels, W1 |
| Section 28.1 | Labels |
| Section 32, FAR-023; Section 36, table and FAR-061 | W3 to W8; labels |
| Section 38.1, `INPUT_UNMAPPED` and `INPUT_OUT_OF_CONTRACT` | Meaning as in W1 and W8 |
| Section 40, RS-12, RS-13 and RS-24 | Labels |
| Section 41.2, list of labels | Labels, W3 to W8 |

The technical definitions in Section 15.1 keep the word "mapped", because they are not shown to the doctor.

## 10. Effect on approved requirements

| Document | Items that would change |
|---|---|
| Frontend specification, workflow | FWF-031 and criterion 25: the section heading counts as showing the subject |
| Frontend specification, input | FCI-014, FCI-030, FCI-031, FCI-034, FCI-035, FCI-037, FCI-039, FCI-042, FCI-043, FCI-046, FCI-060, FCI-061, FCI-073, FCI-093, FCI-095, FCI-098; Sections 19, 22 and 24 |
| Frontend specification, input criteria | CI-4, CI-8, CI-10, CI-13, CI-15, CI-23, CI-24, CI-27, CI-28 |
| Frontend specification, results | FAR-023, FAR-061, FAR-064, RS-12, RS-13, RS-24, RS-25 and the tables of Section 9.2 |
| `tasks.md`, TASK-020 record | I3 and C6 (labels), I4 and C1 (origin), C2 (offered states). The record stays; the new decisions would be added. |
| Unchanged | FWF-071 to FWF-073, FCI-022, FCI-033, FCI-038, FCI-050 to FCI-059, FCI-080 to FCI-083, the approved A/B amendment and all backend specifications |

**Differences in the request for the same information**

| Difference | Effect on the assessment |
|---|---|
| The origin may be `UNRESOLVED` without a deliberate choice | None; the origin is not evaluated |
| Age has the unit "years" | None; units are not evaluated |
| A new time trying to conceive is a number with its unit in `unit` | None; the rule uses only that it is recorded |
| "Report available" is not sent | None on the status, because the result itself is the evidence |
| The state of an investigation follows Section 7.2 instead of a separate choice | None beyond the recorded answers; the status rules read the answers and the result |

## 11. Acceptance criteria

1. Inside a section, no record or field repeats the partner. Error lists, removal confirmations and accessible names still state it. **FCI-110**
2. In a long case, the heading of the visible section and its action stay in view, and the next heading takes over, for all three sections. **FCI-111, FCI-112**
3. Every row of Section 3.1 is confirmed with mouse and keyboard, also at a width of 420 pixels. **FCI-113**
4. An age is recorded with one number and one confirmation. No state, origin or range is asked for. **F4**
5. Acne is recorded with one choice and one confirmation. "Observed by a clinician" can be chosen and is shown. **FCI-119**
6. Every new record starts with "Not established", also a laboratory result with a unit and a range. **FCI-119 to FCI-121**
7. "Low", a value outside its range, "irregular" and "every 35 to 60 days" set no classification. **FCI-116**
8. Each of the four investigation situations and its variants sends exactly the request of Section 7.2 and is accepted. Unanswered performance is absent from the request, and unknown performance is present. **Section 7.2**
9. A result leaves applicability and performance unanswered. A performed investigation without a result is shown as Performed. **Section 7.2**
10. After TASK-046, the derived status of each row in Section 7.2 is the one stated there. **Section 7.2**
11. Contradictory answers are kept and explained. **Section 7.2**
12. Leaving a field empty creates no record. **FCI-117**
13. An existing record with "Nothing recorded", or with any other state or origin, is unchanged after it is opened, and after only its context is corrected. **FCI-118, Section 4.4**
14. All seven vignettes load, open in Correct and give an unchanged request. **FCI-123**
15. For every field, the same information in the old and the new form gives the same assessment. **FCI-123**
16. Exactly the 32 fields and Other information are offered, each with the control of Section 7.3. **Section 7.3**
17. In vignettes 4 and 7, time trying to conceive is not described as unused. A new entry needs a number and months or years; "a while" cannot be confirmed as a duration. The entry "14 months" of a vignette is unchanged. **W3, Section 7.1**
18. No old label or text of Sections 4.3 and 9.1 remains in the application or the frontend specification. **Section 9.2**
19. A laboratory result marked "Not tested" creates no investigation record and changes none. **Section 7.1**
20. A record with `NOT_ASSESSED` and the answer "Performed" is shown as Performed, and after TASK-046 has the status Performed for an open question, unless another record contradicts it. **Section 7.2**

## 12. Roadmap and dependencies

| Phase | Content | Starts after |
|---|---|---|
| A/B | TASK-041 to TASK-051, unchanged by this document | Its own authorization |
| **UX 3a** | Partner labels, sticky headings with scrolling and focus, wording | TASK-051 and approval of this amendment |
| **UX 3b** | Field-specific controls, simplified states, origin, investigation form | UX 3a |
| Separate decisions | Weight and BMI inputs, question scope, meaning of `POSITIVE` and `NEGATIVE` | A Project Owner decision for each |

UX 3a and 3b are not implementation tasks yet, and none is proposed here. The A/B tasks contain nothing from this document. The link from an applicability question to the form (TASK-048) must keep working after UX 3b.

## 13. Settled and open points

| # | Point | State |
|---|---|---|
| G1 | Final text and wording | Approved on 2026-12-24 |
| G2 | Interim selector for weight, BMI and weight history | Deferred, because its condition is not met (Section 8) |
| G3 | Explicit action for entering results from a report | Not included, approved on 2026-12-24 |
| — | Separate inputs for weight, BMI and weight history | Open. Best decided before UX 3b, so that this form is built only once. It does not block TASK-041 to TASK-051 or UX 3a. |
