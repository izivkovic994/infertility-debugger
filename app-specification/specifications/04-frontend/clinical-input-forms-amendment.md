# Amendment: Doctor-Facing User Experience (UX-001 to UX-009)

**Status: Accepted by the Project Owner on 2026-12-25, with decisions H1 to H7, and merged into the approved documents (Section 20). Implemented with TASK-052 to TASK-057.**

> **Changed on 2026-12-26:** the [frontend specification, Section 44](frontend-workflows-input-and-results.md#44-amendment-of-2026-12-26-classifications-ranges-suggestions-and-criteria) adds classifications, including "Irregular", the range comparison and two inputs. It withdraws the status Applicability question and M12. The tables below keep the wording of 2026-12-25; where they differ, Section 44 governs.

> **Changed on 2026-12-26 (TASK-069):** the [guided-input amendment](../01-domain/guided-input-amendment.md) replaces the field table of Section 7.3 and decides the separate weight inputs that Section 8 leaves open.

This is the complete amendment. The [frontend specification](frontend-workflows-input-and-results.md#43-amendment-of-2026-12-25-user-experience) contains its requirements, texts and rules. Sections 7.2, 7.3, 12.5 and 14 to 17 of this document stay in force as details of that specification. The "Now" columns and Section 13 describe the state before the amendment. If the two documents differ, the difference shall be reported.

This document began as the amendment for the input forms (UX-001 to UX-006), which the Project Owner approved as a proposal on 2026-12-24. Sections 3 to 9 still contain it. Sections 10 to 19 add UX-007 to UX-009, the reconciliation with approved requirements, and the plan. The file keeps its name so that existing links stay valid.

## 1. Purpose and boundary

> The complexity should exist in the reasoning engine where necessary, not be pushed onto the doctor through unnecessarily complicated forms.

This amendment changes how the doctor enters information and how the application presents it. It changes no request or response format, no clinical rule, no input key, no mapping, no candidate, no support and no investigation status.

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

F6 describes the later goal. On 2026-12-25 the Project Owner decided to keep the present single field for now (Section 8).

**Decisions of 2026-12-25**

| # | Decision |
|---|---|
| V1 | The UX work comes before TASK-050 and TASK-051. |
| V2 | A card has a pencil and a trash icon. "Add another" becomes part of "Add information". |
| V3 | Technical terms do not appear in the application. Identifiers, sources and original texts stay in one closed section, "Reference details". |
| V4 | An origin that is not established is hidden on cards and in results, and stays in the form. |
| V5 | Empty parts are not shown. Negative findings, answers such as Unknown, and uncertainty that needs the doctor stay. |
| V6 | "Not evaluable" is never worded as "does not apply". |

### 2.2 The nine requirements

| # | Requirement | Where |
|---|---|---|
| UX-001 | Remove repeated partner labels | FCI-110 |
| UX-002 | Sticky partner headings with "Add information" | FCI-111 to FCI-113, Section 3.1 |
| UX-003 | Origin for every field, without needless mandatory choices or invented sources | FCI-119 to FCI-121, Section 5, "Origin" in Section 7.3 |
| UX-004 | States that fit the type of information | FCI-114 to FCI-118, Section 4, "Choices" in Section 7.3 |
| UX-005 | Technical complexity stays inside the application | FCI-114, FCI-122, Sections 4 and 9 |
| UX-006 | A suitable control for every field | Sections 6 to 8 |
| UX-007 | Simple actions on a record card, without losing one | Section 10 |
| UX-008 | No technical language; one closed section "Reference details" | Section 11 |
| UX-009 | Only meaningful information, without hiding findings or uncertainty | Section 12 |

## 3. Requirements

| ID | Requirement | Based on |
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
| FCI-119 | The origin starts as "Not established" and may stay so. The form always shows it, and it can always be changed. It never prevents confirmation. Cards and results show it only if an origin is established or a source description was entered. | F2, V4 |
| FCI-120 | The origin may be preset to "Laboratory report" or "Imaging report" only when the doctor has explicitly stated that the information being entered comes from such a report. A field name, a unit, a reference range, typed words, a partner or another record do not state this. | F3 |
| FCI-121 | Version 1 has no such data-entry context, so it presets no origin. | F3 |
| FCI-122 | Input keys, codes, graph terms and mapping status are not shown in the form. Uncertainty, limitations, conflicting records and the origin are never hidden for the sake of simplicity. | U6 |
| FCI-123 | The same entered information gives the same assessment as before. Section 13.4 lists the only differences in the request. A loaded vignette gives an unchanged request. | Compatibility |

### 3.1 Scrolling and focus

| Situation | Behavior |
|---|---|
| Scrolling down inside a section | Its heading stays visible until the end of the section. |
| Reaching the next section | The next heading pushes the previous one out. This applies to Female partner, Male partner and Couple. |
| "Add information" used far down in a section | The list of inputs opens at the start of that section, is scrolled into view below the heading, and receives the focus. An unfinished edit is protected first, as today (FWF-006). |
| Edit, or a link from an error or a result | The form opens at its record, is scrolled into view and receives the focus. |
| Moving through fields with the keyboard | The focused field is never covered by the heading. |
| "Add information" for a field that is already recorded | The empty form opens at the start of the section with W14 and receives the focus. |
| Confirming or cancelling | The focus moves to the record concerned, or to "Add information" if there is none. |
| Removing a record | The focus moves to the edit icon of the next record, else of the previous one, else to "Add information". |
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

| State | Fields | Now | New |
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

> **Changed on 2026-12-26 (TASK-069):** a classification is an answer, so choosing or removing one sets the state again. "14 months" can no longer be recorded as a number; it stands as the original wording.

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

The notes "No unit was entered" and "No reference range was entered" are shown only for a laboratory result entered as a number (FAR-111).

## 7. Field-specific controls

### 7.1 Rules for groups of fields

- **Findings:** one choice, with optional details in the doctor's own words. Neither the details nor another record sets the choice.
- **Age:** one number in years. It has no state to choose. An unknown age is not recorded. Since 2026-12-26 the age of the Female partner is required for an assessment (frontend specification, FWF-092 and FCI-130). An entry that is not a number cannot be confirmed. Its plausibility is not judged.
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

**What the doctor sees and what the assessment derives.** "Unanswered" is shown in the form and on the investigation card, not on the record card (FAR-108). The derived status follows Next-Step Prioritization Section 3.1 unchanged. It is shown here for one record, an open question and no related result.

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

On 2026-12-24, every request in this section was sent to the unchanged backend. It accepted the four situations and their variants with the answers unchanged, and rejected the contradictory combinations with rules L2, L6, L7 and L13. The derived statuses have been implemented since then (TASK-041 to TASK-046) and are to be checked with the new form.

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

> **Changed on 2026-12-26 (TASK-069):** decided. The three separate inputs exist, and `context.body_weight` is withdrawn. The text below is kept as the reason.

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

| # | Situation | Now | New |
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

The messages, headings and other texts of the results are in Section 11.3.

### 9.2 Places to change together

These places in the frontend specification received the wording of Sections 4.3 and 9.1, so that no old label remains there. Section 13.2 lists the further changes.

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

## 10. Record cards in Case Information (UX-007, UX-009)

| ID | Requirement | Based on |
|---|---|---|
| FCI-124 | A record card shall have two actions, as icons in its upper-right corner: a pencil for editing and, apart from it, a trash icon for removing. The card shall have no text buttons. | UX-007 |
| FCI-125 | Each icon shall have a clickable area of about 40 × 40 pixels, a visible focus, and a tooltip that appears on hover and on keyboard focus and closes with Escape. Its meaning shall not depend on color. The keyboard order is edit, then remove. | UX-007 |
| FCI-126 | The accessible name shall state the action, the field and the partner, for example "Edit Age, Female partner". If the section has several records of the field, it shall also state which one, for example "Edit Menstrual pattern, record 2 of 2, Female partner". | UX-007, FCI-110 |
| FCI-127 | Remove shall ask for confirmation. The question shall name the field, the partner and the entry, so that two records of one field can be told apart. Cancelling changes nothing and returns the focus to the icon. | UX-007; FWF-055 |
| FCI-128 | "Add another" is no longer an action of a card. A further record of the same field is added through "Add information". If the field already has a record for this partner, the form shall say so before confirmation with W14. It opens empty and copies nothing, and all records stay. | UX-007; FWF-051, FWF-052; FCI-091 |
| FCI-129 | A card shall show only what was recorded: the entry, the state, unit and range, classification, answers, origin, source and context, each only if present. It shall not show "Unanswered" or an origin that is not established. "Not classified" shall stay visible for a recorded menstrual pattern and for a recorded result of the six fields that offer a classification, because it decides whether the record can be evaluated. Since 2026-12-26 this applies to ten fields (frontend specification, FCI-129). | UX-009; FCI-051 |

- While a record is open in the form, its card and icons are replaced by the form, as today.
- The choice between several records of one investigation (TASK-048) keeps its text buttons. It is a selection and not a card.
- The icons are part of the application. No package or font is added.

## 11. Doctor-facing language (UX-008)

### 11.1 Requirements

| ID | Requirement | Based on |
|---|---|---|
| FAR-097 | Doctor-facing screens shall not use technical terms of the application. These are: graph, node, edge, relationship (between medical concepts), mapping, traversal, identifiers such as E016, LG001 and SRC-007, and arrows between concepts. The rule covers visible text, accessible names, tooltips and error messages. It does not cover "Reference details", the doctor's own entries or quoted source passages. | UX-008 |
| FAR-098 | Each explanation shall have exactly one closed section named "Reference details". It holds everything technical that belongs to the explanation: identifiers, the complete original description, path, outcome, conditions, logical groups, all evidence with links, and every returned limitation that is not shown above it. Its accessible name shall also state what it belongs to. One further section of this name holds the technical content of the whole assessment. | UX-008; ECS-012; assignment: "each step links to its edge and source" |
| FAR-099 | A change of wording shall change no meaning. The situations of Section 11.2 shall keep different texts. | Project Owner, 2026-12-25 |

The vignette reports may keep technical terms, because they serve traceability.

### 11.2 Situations that must stay distinct

| Situation | Recognized by | Shown as |
|---|---|---|
| Nothing is recorded for the partner or the couple | No record | M22 |
| Something is recorded, but it supports no evaluated cause | Records exist; first group is empty | M4, M21 |
| Related, but this version cannot evaluate the cause | `STRUCTURAL_OR_UNSUPPORTED` | "This version cannot evaluate these", with M6 |
| Evaluated, but not supported | `NO_CURRENT_GRAPH_SUPPORTED_SUPPORT` | "Evaluated, but not supported", with M24 |
| The cause cannot be assessed with this information | Context category `NOT_EVALUABLE` | "Cannot currently be assessed", with M23 |
| A condition is not met | `NOT_SATISFIED` | M25 |
| A condition could not be settled | `INDETERMINATE` | M26 |
| A condition cannot be assessed | `NOT_EVALUABLE` | M27 |
| This version has no rule for it | `UNSUPPORTED` | "Some related information cannot be evaluated by this version. See the detail." |
| The information is not used for this partner | All results of the record exclude it | W7 |
| No investigation can be named for a question | `discoverable` is `false` | M2 |
| The doctor recorded that it does not apply | State `NOT_APPLICABLE`, or the applicability answer | "Not applicable"; M17 for an investigation |
| The doctor recorded that it was not assessed | State `NOT_ASSESSED` | "Not assessed" or "Not tested" (Section 4.3) |

### 11.3 Wording

**State:** *In use* was approved and implemented with TASK-049. *Approved* was approved with this amendment and implemented with TASK-052 to TASK-057, unless Section 44 of the frontend specification replaced it. *Refined* texts have the exact wording the Project Owner gave on acceptance.

**Messages**

| ID | Text | State |
|---|---|---|
| M2 | This question remains unresolved. This version cannot name an investigation for it. | Approved |
| M4 | The recorded information does not support any of the causes this version evaluates. This does not exclude any cause. | In use |
| M11 | Recorded as applicable and not performed. It is linked to this question. This is not an instruction to order it. | Approved |
| M12 | {Test} is linked to this question. Does it apply to the {partner}? This is a question, not a recommendation. | Approved |
| M18b | At least one recorded finding matches the evidence this application uses for this cause. This does not mean that diagnostic criteria are met or that other causes have been excluded. | In use |
| M20 | As Explainability Section 3.8, with "Known to the application, but not evaluated:" and "Some causes are not covered at all." | In use |
| M21 | The recorded information does not support any cause this application can currently evaluate for the {Female partner, Male partner, couple}. This does not exclude any cause. | In use |
| M22 | No patient information has been recorded for the {Female partner, Male partner, couple}. | In use |
| M23 | This cause cannot currently be assessed by the application. | Approved |
| M24 | The recorded information does not support this cause in this assessment. This does not exclude it. | Approved |
| M25 | {Finding}: the recorded information does not meet the condition for supporting {cause}. | In use |
| M26 | {Finding}: It could not be determined whether the recorded information supports {cause}. | In use |
| M27 | {Finding}: The application cannot currently assess whether this information supports {cause}. | In use |
| M28 | No classification is recorded. If a clinician has assigned one, you can add it to this record. | Approved, refined |
| M29 | You can edit this record when you have more information. | Approved, refined |
| M30 | These records differ. You can review them under Case information. The application has not chosen between them. | Approved, refined |

M1, M5 to M10, M13 to M17, M18a and M19 are unchanged. M28 proposes no classification and does not say that one would lead to support.

**Headings and labels**

| Now | New | State |
|---|---|---|
| Provisional candidates | Possible causes | Approved |
| Graph-supported provisional candidates | Possible causes supported by the recorded information | Approved |
| Candidates requiring clarification | Possible causes that need clarification | Approved |
| Contextual list | Related to the recorded information, but not supported | Approved |
| Contextual: Structural or unsupported | This version cannot evaluate these | Approved |
| Contextual: No current graph-supported support from evaluated findings | Evaluated, but not supported | Approved |
| Contextual: Not evaluable | Cannot currently be assessed | Approved, from M23 |
| Findings derived by the application | Findings the application concluded from the records | Approved |
| … derived by the application for … | … concluded by the application for … The rest of the sentence stays: "It is not a recorded finding and not a diagnosis." | Approved |
| Unresolved information; Open questions; Relationships that could not be determined; Not evaluable | Questions still open | Approved |
| Use of recorded information | Other recorded information | Approved |
| Graph coverage | Investigation options for the open questions | Approved |
| Limitations and evidence | Limitations | Approved |
| Detailed reasoning; Relationship and evidence; All relationships in this result; Relationships that were not reached | Reference details | Approved |
| Status recorded in the graph (in "Reference details") | Recorded status of the source | Approved |
| Does not apply, as the outcome `NOT_EVALUABLE` (in "Reference details") | Cannot currently be assessed | Approved, because "not evaluable" and "not applicable" differ |

**Other sentences**

| Now | New | State |
|---|---|---|
| These entries appear because recorded information is connected to them in the graph. | These entries appear because recorded information is related to them. The rest stays: "This says nothing about whether a recorded result was normal or abnormal." | Approved |
| The assessment grouped this candidate by the other partner's records, not by the records in this section. | This possible cause is shown here because of information recorded for the other partner, not this partner. | Approved, refined |
| An investigation that the graph links to an unresolved question: | An investigation linked to an open question: | Approved |
| Some connected relationships are outside … | Some related information cannot be evaluated by this version. See the detail. | In use |
| This relationship could not be determined. | This could not be determined. | Approved |
| This relationship is outside what this version of the application can evaluate. | This version cannot evaluate this. | Approved |
| This relationship does not apply to the recorded information. | The application cannot currently assess this. | Approved |
| Coverage describes links in the knowledge graph. It does not say which tests suit the patient. | These options reflect the investigations associated with the questions that remain open. They do not identify which tests are right for the patient. | Approved, refined |
| No combination of the recorded investigations covers all open questions that have an approved link. | No combination of the recorded investigations covers all open questions for which this version can name an investigation. | Approved |
| … the approved rule leaves it undetermined. | … this version leaves that open. W13 follows. | Approved |
| Additional limitation ({code}). | An additional limitation was returned. Its code is in "Reference details". | Approved |
| This was not accepted by the assessment ({code}). | This was not accepted by the assessment. The code is in a closed "Reference details" section below the list of errors. | Approved |
| Correct; Correct: {field} | Edit; Edit: {field} | Approved |
| Choose the one to correct. / Correct this record | Choose the one to edit. / Edit this record | Approved, so that one action has one name |

**Form text W14** (FCI-128): "{Field} is already recorded for the {partner}. This adds another record and does not replace the existing one." **Approved** (H6): the earlier text "A Menstrual pattern record already exists. This adds a second one and does not replace it." does not fit a third record or a name such as "Age".

**Abbreviations:** AMH, FHA, FSH, LH, PCOS, POI and TSH may stand alone. Every other medical name appears in full, with its abbreviation where it has one (approved with TASK-049).

## 12. What is shown (UX-009)

### 12.1 The six rules

| # | Information | Rule | Recognized by |
|---|---|---|---|
| 1 | Reported positive finding | Always shown | A record with `POSITIVE` |
| 2 | Reported negative finding | Always shown, for example "Acne: Absent". It is never described as excluding a cause. | A record with `NEGATIVE` |
| 3 | Classification or conclusion | Shown, with who made it: "Recorded as …" for a person, "concluded by the application" for the application | `classification`; `derivedConceptId` |
| 4 | Empty or unrecorded field, empty part | Not shown | No content |
| 5 | Finding that could not be derived | Not shown, unless it leaves a question open. Then rule 6 applies. | No `derivedConceptId`; no open question and no `INDETERMINATE` outcome |
| 6 | Missing information that needs the doctor | Explained once, with what is open and what the doctor can do | Section 12.3 |

Unknown, Not assessed, Not tested and Not applicable are answers of the doctor. They are always shown, each with its own label. The rules read only returned lists, codes and recorded fields. They evaluate nothing.

### 12.2 Requirements

| ID | Requirement | Based on |
|---|---|---|
| FAR-100 | **Every record shall appear at least once in the results of its own section, with its entry and its state, without opening "Reference details".** | UX-009; ECS-025 |
| FAR-101 | "Other recorded information" shall list every record that this version did not use (W1, W4 to W8), and every other record that appears in no other part of its section. Each has one line and one text. An evaluated record without a cause to stand under is shown with M25, M26 or M27. | UX-009; FAR-060 |
| FAR-102 | A part without content shall be left out together with its heading. An absence shall never be shown as a normal or reassuring result. | UX-009; replaces FAR-003 |
| FAR-103 | For a partner or the couple without a supported cause, M21 or M22 shall be shown once. M22 is used for the couple only if the whole case is empty. | TASK-049 |
| FAR-104 | These statements shall stay visible for every result without opening anything, each once: the provisional statement, M8, M20, and M1 whenever no investigation is Outstanding for anyone. | FAR-045, FAR-062, FAR-094; FWF-090 |
| FAR-105 | "Questions still open" shall have one entry for each returned open question. It names the question, why it is open as far as the response says so, the records behind it, and what the doctor can do (Section 12.3). An `INDETERMINATE` outcome belongs to the entry of its target. If its target has no entry, it has an entry of its own. | UX-009; FAR-031, FAR-050 |
| FAR-106 | The complete explanation of an open question shall appear once. A card of a possible cause may refer to it in one line. Investigations stay a separate part, because a question is not a suggestion. | UX-009; FAR-001, FAR-041 |
| FAR-107 | Unmet and unsettled conditions of a possible cause shall stay visible on its card. | FAR-021; TASK-049 |
| FAR-108 | On an investigation card, an unanswered applicability or performance question shall be shown as Unanswered, because the investigation is linked to an open question. Everywhere else, unanswered questions are not shown. Unknown is an answer and is always shown. | UX-009; FAR-040; NSP-006 |
| FAR-109 | "Investigation options for the open questions" shall appear only when the response contains at least one combination. Leaving it out hides nothing else: M20, every individual investigation with its status, every open question, and every limitation that needs the doctor's attention stay visible. Only its secondary limitations are then in the "Reference details" of the whole assessment (FAR-080). | UX-009; FAR-053; H5 |
| FAR-110 | The partner shall be named on a record or question in the results only where it differs from the section, for example the couple's time trying to conceive behind a question about the Male partner. Investigations and the texts M10, M12 and M19 keep naming the person as today. | UX-001; FAR-006, FAR-048 |
| FAR-111 | The notes about a missing unit or reference range shall be shown for a laboratory result entered as a number, and for no other record. The same applies to the note that the units of the value and the range differ. | CIN-012, CIN-015 |

### 12.3 What is open and what the doctor can do

| Situation | Text | Action |
|---|---|---|
| The record behind the question is not classified | M28 | — |
| The records differ | M30 | — |
| The record says Unknown | The state label and M29 | — |
| Applicability question | M12 | "Go to the investigation questions" |
| Record unclear | M13, M14 or M15. M30 is not shown in addition to M13, which already says that the records contradict each other and that none is preferred. | — |
| No investigation can be named | M2 | None; the decision is the doctor's |

No text says that an answer will lead to support or to a suggestion (FWF-076). A reason is stated only if a returned code or the record itself states it.

### 12.4 Order of the results

1. Provisional statement; Evaluated causes, with M4 or M22 if no cause is supported, and always the notice (M20); M8; M1 if no investigation is Outstanding.
2. For the Female partner, the Male partner and the couple: Possible causes, or M21 or M22 if none is supported (FAR-103); Findings the application concluded from the records; Questions still open; Missing or uncertain information; Investigations; Other recorded information. Each part only with content. M21 does not replace the causes listed as related or needing clarification.
3. Whole assessment: Investigation options for the open questions, if any; Limitations; Reference details.

In an empty case, each of the three sections contains only M22.

### 12.5 Why "Other recorded information" is needed

On 2026-12-25, the unchanged backend and the 38 stored responses were checked for records that appear in no other part of the results.

| Recorded | Appears elsewhere? |
|---|---|
| Absent acne, excess hair growth or milky nipple discharge; negative pregnancy test | **No** |
| Normal testosterone result: evaluated, condition not met | **No** |
| Normal prolactin result; TSH result; uterine findings | **No** |
| Unknown age, acne, pregnancy test or TSH result | Only under "Missing or uncertain information" |
| Record of the Male partner that is not used for him | **No** |

Removing the present part "Use of recorded information" without a replacement would therefore hide explicit negative findings. FAR-100 prevents this.

## 13. Reconciliation with approved requirements

### 13.1 Conflicts and their resolution

| # | Conflict | Resolution | State |
|---|---|---|---|
| R1 | FAR-003 requires every empty part to say so. UX-009 hides empty parts. | FAR-102 replaces FAR-003. Its purpose, no false reassurance, is kept by FAR-103 and FAR-104. | Approved |
| R2 | One text covered an empty case and a case without support. | M22 and M21 (FAR-103) | Approved, in use |
| R3 | "Not evaluable" was also shown as "Does not apply". | Section 11.2; M23 and M27 | Approved |
| R4 | FAR-060 requires every record in "Use of recorded information". The approved direction keeps only the list of unused information. | FAR-100 and FAR-101. The list alone would lose a normal testosterone result. | Approved (H1) |
| R5 | The approved review hides "No unit was entered". CIN-012 and CIN-015 require a missing unit or range of a laboratory result to be identified, and Section 6 keeps the notes for them. | FAR-111: kept for numeric laboratory results, hidden for age, follicle count and all others | Approved (H2) |
| R6 | FCI-119 showed every origin in the record. The approved decision hides an origin that is not established. | FCI-119 is changed. The form always shows it. An entered source description stays visible. A deliberately chosen "Not established" cannot be told from the starting value and is hidden too. | Approved |
| R7 | FAR-040 and Section 7.2 show unanswered questions. UX-009 hides unanswered fields. | FAR-108 | Approved (H3) |
| R8 | FWF-050 has three actions. UX-007 leaves two on a card. | FCI-124, FCI-128 and W14. Three effects stay distinct: replace, add, remove. | Approved |
| R9 | FAR-041 lists "Not evaluable" among the investigations, where no investigation exists. | It is shown at the open question with M2 (FAR-105). | Approved |
| R10 | FAR-045 shows M1 for each person. Section 34.1 defines it for the whole case. | Once for the whole result (FAR-104) | Approved (H4) |
| R11 | FAR-053 always states that no complete combination exists. The response says so in most cases, also when nothing could be combined. | FAR-109 | Approved (H5) |
| R12 | FAR-080 shows every limitation at its item. | Every limitation is still available: visible where the doctor needs it, otherwise in "Reference details" (FAR-098). | Approved (H5) |
| R13 | The statement "The assessment identified no open question. This does not mean that everything is settled." is lost with its empty part. | M1, M4 and the notice already say that nothing is excluded. | Approved (H4) |
| R14 | FAR-023 names the subject at every record. | FAR-110 | Follows from UX-001 |
| R15 | The new investigation form must keep the target of the link from an Applicability question (FWF-076, TASK-048). | Section 14 | Safeguard |

### 13.2 New text of changed requirements

These texts replaced the earlier ones on 2026-12-25. Requirements not listed stay as they are.

**Frontend specification**

| ID | New text |
|---|---|
| FWF-031 | The subject to which information belongs shall be clear wherever that information is entered, edited or shown. Inside a partner or couple section, its heading states the subject (FCI-110, FAR-110). |
| Section 6, FWF-050 | Editing, adding a further record and removing shall be distinct actions, and the doctor shall be able to tell which one is being performed before confirming it. *Table:* **Edit** replaces the selected record. **Add information** keeps every existing record and adds a separate one. **Remove** removes the selected record only. |
| FWF-051 | As now, with "Edit" for "Correct". |
| FCI-090 | Editing, adding and removing shall behave as stated above. Fields that the doctor does not change shall keep their content exactly. |
| FCI-091 | A further record of the same field shall open empty. It shall not copy the value, state, origin or context of an existing record, and V1 shall offer no other way to copy a record. |
| FCI-093 | Each record shall show its name and everything recorded in it (FCI-129), so that records of the same input can be told apart. Records with identical content shall both stay. |
| FCI-101 | Loaded records shall behave like any other record: they can be edited and removed, and further records can be added. |
| FAR-003 | Replaced by FAR-102. |
| FAR-012 | When no cause is supported, the interface shall say so with M4, M21 or M22 (FAR-103). It shall not present the first entry of another group as the leading candidate. |
| FAR-014 | The list "Related to the recorded information, but not supported" shall explain that an entry appears there because recorded information is related to it, and that this says nothing about whether the recorded result was normal or abnormal. A cause named on a card under FAR-093 stays in this list. |
| FAR-023 | A record shall be shown with its value as entered, its state label from Section 19, its subject where FAR-110 requires it, and its origin if one is established. The raw value `POSITIVE` shall never be shown to the doctor as "positive" for a record that uses Recorded. |
| FAR-024 | As now, with "concluded by the application" for "derived". |
| FAR-030 | The five outcomes and not reached shall be shown distinctly. Outside "Reference details" they use the texts of Section 11.2, inside it the labels of Section 33. |
| FAR-040 | As now, except: an unanswered applicability or performance question shall be shown as unanswered on the investigation card, also when the status is Performed. An unanswered report question is left out. |
| FAR-041 | As now, without the row "Not evaluable". An open question without an investigation is shown under FAR-105. |
| FAR-042 | As now, with "an investigation linked to an open question" for "an investigation linked in the graph to an unresolved question". |
| FAR-045 | When no investigation is Outstanding for anyone in the case, the interface shall say once that this does not mean that no investigation is needed. This shall be visible without opening further detail. |
| FAR-050 | Every entry of `unresolvedTargets` shall be shown as FAR-105 states, with M2 if no approved investigation link exists. |
| FAR-052 | Investigation options shall be described as reflecting the investigations associated with the questions that remain open, and not as the best or smallest set of tests for the patient. |
| FAR-053 | As now, except: when no combination is returned, FAR-109 applies. |
| FAR-060 | Every record shall appear in the result (FAR-100). A record that was not used shall have the text W1 or W4 to W8. A record shall not be described as used because an unsupported relationship lists it in `contributingInputIds`. |
| FAR-064 | Entries in `validationIssues` shall be stated neutrally as facts about the record, only as FAR-111 states. They shall not be presented as errors or as something the doctor must supply. |
| FAR-073 | The recorded evidence status shall appear in "Reference details" as "Recorded status of the source", without a color or symbol suggesting certainty. |
| FAR-077 | As now, with "Reference details" for "the detail". |
| FAR-080 | Every returned limitation shall be available with the item it concerns, using its code to select fixed wording. A limitation that needs the doctor's attention shall be visible without opening anything. Only these secondary limitations may stand exclusively in "Reference details": `EVIDENCE_METADATA_INCOMPLETE`, `SOURCE_NOT_REGISTERED`, `SOURCE_REGISTRY_ENTRY_INCOMPLETE`, `SOURCE_LOCATION_NOT_RECORDED`, `GROUP_MEMBER_NOT_REACHED`, `TIMING_NOT_RECORDED`, and, when no combination is returned, `GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY` and `NO_COMPLETE_COVERAGE_COMBINATION`. Backend message text shall not be used. |
| FAR-081 | An unrecognized limitation code shall be shown as an additional limitation. Its code shall be in "Reference details". It shall not be hidden. |

**Other approved documents**

| Document | Change |
|---|---|
| Frontend specification, Sections 30, 31, 33 to 36, 38.1, 38.2 and 41.2 | Headings, labels and messages of Section 11.3; order of Section 12.4 |
| Frontend specification, criteria 11 and 25; CI-21, CI-22, CI-25; RS-1, RS-2, RS-6, RS-7, RS-8, RS-16, RS-21 to RS-25, RS-29, RS-32, RS-36 | New actions, labels, places and hidden empty parts. No criterion is removed. |
| Explainability and Clinical Safety, Sections 3.6, 3.8 and 3.9 | M18b and M20 as in use since TASK-049 |
| Explainability and Clinical Safety, Section 10 | "Visible relationship, edge, and evidence identifiers" are in "Reference details" |
| Implementation plan, Section 8 | A reference to this amendment. No architecture change. |
| REST API contract, graph, policies, mappings, Clinical Input Model | **None** |

### 13.3 Changes for the form

| Document | Changed items |
|---|---|
| Frontend specification, input | FCI-014, FCI-030, FCI-031, FCI-034, FCI-035, FCI-037, FCI-039, FCI-042, FCI-043, FCI-046, FCI-060, FCI-061, FCI-073, FCI-095, FCI-098; Sections 19, 22 and 24 |
| Frontend specification, input criteria | CI-4, CI-8, CI-10, CI-13, CI-15, CI-23, CI-24, CI-27, CI-28 |
| Frontend specification, results | FAR-061, RS-12, RS-13, RS-24, RS-25 and the tables of Section 9.2 |
| `tasks.md`, TASK-020 record | I3 and C6 (labels), I4 and C1 (origin), C2 (offered states). The record stays; the new decisions were added. |
| Unchanged | FWF-071 to FWF-073, FCI-022, FCI-033, FCI-038, FCI-050 to FCI-059, FCI-080 to FCI-083, the approved A/B amendment and all backend specifications |

### 13.4 Differences in the request for the same information

| Difference | Effect on the assessment |
|---|---|
| The origin may be `UNRESOLVED` without a deliberate choice | None; the origin is not evaluated |
| Age has the unit "years" | None; units are not evaluated |
| A new time trying to conceive is a number with its unit in `unit` | None; the rule uses only that it is recorded |
| "Report available" is not sent | None on the status, because the result itself is the evidence |
| The state of an investigation follows Section 7.2 instead of a separate choice | None beyond the recorded answers; the status rules read the answers and the result |

Sections 10 to 12 change no request.

## 14. Safeguards for the investigation link (TASK-048)

1. The link names only the partner and the investigation. It names no control of the form.
2. "Does it apply?" stays a visible question of every investigation form. It is not placed under "More" or "Source and details".
3. Following the link opens the investigation of the right partner and puts the focus on "Does it apply?". Nothing is preselected.
4. With no record it opens an empty form, with one record that record, and with several the choice between them.
5. No record exists before the doctor confirms one, and cancelling changes nothing.
6. Only the answers "applies" and "not performed" together can lead to a suggestion. The application promises none.
7. The warning about contradictory records stays at every place that lists them.

The present tests for these points stay. A change of the form may adapt how a test finds a control, but not what it checks.

## 15. Traceability

| # | Screens | Components | Requirements | Criteria | Task |
|---|---|---|---|---|---|
| UX-001 | Case Information, form, Results | `case-information`, `record-summary`, `record-editor`, `subject-results`, `record-list` | FCI-110, FAR-110; FWF-031, FAR-023 | 1, 21 | TASK-052, TASK-055 |
| UX-002 | Case Information | `case-information`, `record-editor`, `input-picker`, `styles.css` | FCI-111 to FCI-113, Section 3.1 | 2, 3 | TASK-052 |
| UX-003 | Form, cards, Results | `record-editor`, `record-summary`, `result-view`, `case.ts` | FCI-119 to FCI-121, FCI-129; FCI-060, FCI-061 | 5, 6, 26 | TASK-053, TASK-056 |
| UX-004 | Form, all labels | `record-editor`, `case.ts`, `record-validation` | FCI-114 to FCI-118, Section 4 | 4, 7, 12, 13, 18, 42 | TASK-054, TASK-056, TASK-057 |
| UX-005 | Form, Results | `record-editor`, `input-catalog`, `wording` | FCI-114, FCI-122, FCI-123, Section 9 | 15, 17, 18, 42 | TASK-054, TASK-056, TASK-057 |
| UX-006 | Form | `record-editor`, `input-catalog`, `request` | Sections 6 to 8 | 4, 8 to 11, 14 to 17, 19, 20 | TASK-056, TASK-057 |
| UX-007 | Case Information | `case-information`, `record-editor`, `prompts` | FCI-124 to FCI-128; FWF-050, FCI-090, FCI-091 | 22 to 25 | TASK-053 |
| UX-008 | All | `wording`, `result-view`, all result components, `api-errors`, `input-picker` | FAR-097 to FAR-099, Section 11 | 27 to 30 | TASK-054 |
| UX-009 | Case Information, Results | `record-summary`, `results`, `subject-results`, `investigation-card`, `result-view` | FCI-129, FAR-100 to FAR-111, Section 12 | 26, 31 to 41 | TASK-053, TASK-055 |

## 16. Acceptance criteria

1. Inside a section, no record or field repeats the partner. Error lists, removal confirmations and accessible names still state it. **FCI-110**
2. In a long case, the heading of the visible section and its action stay in view, and the next heading takes over, for all three sections. **FCI-111, FCI-112**
3. Every row of Section 3.1 is confirmed with mouse and keyboard, also at a width of 420 pixels. **FCI-113**
4. An age is recorded with one number and one confirmation. No state, origin or range is asked for. **F4**
5. Acne is recorded with one choice and one confirmation. "Observed by a clinician" can be chosen and is shown. **FCI-119**
6. Every new record starts with "Not established", also a laboratory result with a unit and a range. **FCI-119 to FCI-121**
7. "Low", a value outside its range, "irregular" and "every 35 to 60 days" set no classification. **FCI-116**
8. Each of the four investigation situations and its variants sends exactly the request of Section 7.2 and is accepted. Unanswered performance is absent from the request, and unknown performance is present. **Section 7.2**
9. A result leaves applicability and performance unanswered. A performed investigation without a result is shown as Performed. **Section 7.2**
10. The derived status of each row in Section 7.2 is the one stated there. **Section 7.2**
11. Contradictory answers are kept and explained. **Section 7.2**
12. Leaving a field empty creates no record. **FCI-117**
13. An existing record with "Nothing recorded", or with any other state or origin, is unchanged after it is opened, and after only its context is corrected. **FCI-118, Section 4.4**
14. All seven vignettes load, open for editing and give an unchanged request. **FCI-123**
15. For every field, the same information in the old and the new form gives the same assessment. **FCI-123**
16. Exactly the 32 fields and Other information are offered, each with the control of Section 7.3. **Section 7.3** Since 2026-12-26 there are 34: FSH and LH measurement and 17-hydroxyprogesterone measurement are added for the Female partner only, with the form of Section 7.2 (frontend specification, Section 18).
17. In vignettes 4 and 7, time trying to conceive is not described as unused. A new entry needs a number and months or years; "a while" cannot be confirmed as a duration. The entry "14 months" of a vignette is unchanged. **W3, Section 7.1**
18. No old label or text of Sections 4.3, 9.1 and 11.3 remains in the application or the frontend specification. **Sections 9.2, 13.2**
19. A laboratory result marked "Not tested" creates no investigation record and changes none. **Section 7.1**
20. A record with `NOT_ASSESSED` and the answer "Performed" is shown as Performed, and has the status Performed for an open question, unless another record contradicts it. **Section 7.2**
21. In the results, the couple's time trying to conceive is named as the couple's behind a question about the Male partner. No other record repeats the partner of its section. **FAR-110**
22. A card has no text button. Its two icons work by mouse, touch and keyboard, measure about 40 × 40 pixels, and show a tooltip on hover and focus. **FCI-124, FCI-125**
23. With two records of one field, the accessible names and the removal questions of the two differ. **FCI-126, FCI-127**
24. Adding a field that is already recorded shows W14, opens empty, and leaves the first record unchanged. Both records are submitted. **FCI-128**
25. Removing asks first. Cancelling keeps the record and the focus. After removal the focus moves as Section 3.1 states. **FCI-127, FCI-113**
26. A card shows no "Unanswered" and no "Not established". It shows an established origin, a source description, "Unknown", and "Not classified" where FCI-129 requires it. **FCI-129**
27. For every stored response, no screen shows a term of FAR-097 outside "Reference details", quoted passages and entered text. Accessible names and error messages are included. **FAR-097**
28. For every stored response, every relationship identifier, source identifier, complete description, evidence entry and limitation code text that is available now is still available in some "Reference details", which starts closed. **FAR-098**
29. Each situation of Section 11.2 is shown with its own text, and no two share one. **FAR-099**
30. M4, M18b, M19, M20 to M22 and M25 to M27 are unchanged from TASK-049. **Section 11.3**
31. For every stored response and for the cases of Section 17, every record appears in its section with its entry and state, without opening anything. **FAR-100**
32. Each of the nine fields that can be negative is visible as "Absent" or "Negative" after it is recorded, and no text says that it excludes a cause. **Rule 2**
33. Unknown, Not assessed or Not tested, Not applicable and No result recorded are visible with four different labels. **ECS-015**
34. A normal testosterone result is visible with M25. **FAR-101**
35. No part is empty, and no sentence only says that something is absent, except M1, M4, M8, M21 and M22. **FAR-102 to FAR-104**
36. Every returned open question and every `INDETERMINATE` outcome is visible. The complete explanation of a question appears once. **FAR-105, FAR-106**
37. Every unmet or unsettled condition of a possible cause, every contradiction and every investigation status is visible without opening anything. **FAR-107; FAR-095; FAR-041**
38. A laboratory result entered as a number without a unit says so. An age does not. **FAR-111**
39. An empty case shows the notice, M8, M1 and M22, and no part heading of Section 12.4, item 2. **FAR-102, FAR-103**
    Since 2026-12-26 an empty case is not assessed; the criterion applies to a case with only the age of the Female partner, who then has M21 (FWF-092).
40. An unanswered applicability or performance question is shown as Unanswered on the investigation card, also when the status is Performed, and nowhere else in the results. **FAR-108**
41. "Investigation options for the open questions" appears for a response with a combination and is absent for one without. In the second case its secondary limitations are in "Reference details", and M20, every investigation with its status, every open question and every other limitation are still visible. **FAR-109, FAR-080**
42. For every field, the form offers only the questions and choices of Section 7.3, and shows no term that FCI-122 excludes. **FCI-114, FCI-115, FCI-122**

## 17. How a loss is detected

The danger of UX-008 and UX-009 is information that quietly disappears. Four independent checks cover it.

| Check | What it does | When |
|---|---|---|
| **Inventory test** | Reads each stored response and lists what must be visible: every record with entry and state, negative finding, answer such as Unknown, conclusion, open question, unsettled or unmet condition, contradiction, investigation status and safety statement. It then looks for each in the results, with "Reference details" closed. A second list covers what must be in "Reference details". The list comes from the response, not from the display code. | Written first, in TASK-053, and passing on the present display. It stays in every later task. |
| **More cases** | The 38 stored responses contain few negative findings and answers. New responses from the unchanged backend are added: all nine negative findings; all six results as normal; each answer such as Unknown for a finding, a result and an investigation; records of the Male partner that are not used for him; a menstrual pattern classified as Regular; a numeric result without a unit. | TASK-053 |
| **Unchanged requests** | The requests of all seven vignettes are stored and compared before and after each task. For every field, the old and the new form are compared by their assessment. | TASK-053, TASK-056, TASK-057 |
| **Deliberate mistakes** | In a separate copy, one item at a time is hidden or relabeled, for example negative findings, one open question or the contradiction warning. Every mistake must make a test fail. | Every task |

The expected list never becomes shorter to make a test pass. If an item is deliberately moved, the change names the approved requirement. All vignettes and the new cases are also checked in the browser with the real backend.

## 18. Implementation sequence

The tasks are defined in [tasks.md](../../tasks.md#ux-tasks-task-052-to-task-057). They replace the earlier phases UX 3a and UX 3b.

| Order | Task | Content |
|---|---|---|
| 0 | Documentation only | Merge this amendment into the approved documents. **Done** (Section 20). |
| 1 | TASK-052 | Case Information: partner labels, sticky headings, scrolling and focus |
| 2 | TASK-053 | Record cards, icons, further records; the inventory test |
| 3 | TASK-054 | Wording of the whole application, "Reference details" |
| 4 | TASK-055 | Visibility and structure of the results |
| 5 | TASK-056 | Form for the 24 fields without investigation questions, and Other information |
| 6 | TASK-057 | Form for the 8 investigations |
| 7 | TASK-050 | Vignette reports |
| 8 | TASK-051 | Final verification and documentation |

**Why not 3a and 3b:** 3a mixed layout with wording, and 3b put all 32 fields into one change. Wording and visibility are separated, because a changed text and a missing item are different mistakes and are easier to find one at a time. The investigation form is separate, because it carries the greatest risk for the request and the link.

## 19. Settled and open points

**Settled**

| # | Point | State |
|---|---|---|
| G1 | Wording of Sections 4.3 and 9.1 | Approved on 2026-12-24 |
| G2 | Interim selector for weight, BMI and weight history | Deferred, because its condition is not met (Section 8) |
| G3 | Explicit action for entering results from a report | Not included, approved on 2026-12-24 |
| G4 | UX-007 to UX-009 and their direction; the work comes before TASK-050 | Approved on 2026-12-25 |
| G5 | The single body-weight field stays | Approved on 2026-12-25 |

**Approved by the Project Owner on 2026-12-25**

| # | Decision | State |
|---|---|---|
| H1 | Every record appears at least once; "Other recorded information" also holds evaluated records that stand nowhere else (R4) | Approved |
| H2 | Missing unit or range stays visible for numeric laboratory results (R5) | Approved |
| H3 | "Unanswered" only on the investigation card (R7) | Approved |
| H4 | M1 once for the whole result (R10), and no separate statement that no question is open (R13) | Approved |
| H5 | Investigation options and rarely needed limitations only where they say something, otherwise in "Reference details" (R11, R12) | Approved, with the safeguard of FAR-080 and FAR-109 |
| H6 | The texts that were new in Section 11.3, including W14 and "Edit" for "Correct" everywhere | Approved, with five refined texts |
| H7 | The six tasks, their order and the merging step (Section 18) | Approved |

**Deferred:** separate inputs for weight, BMI and weight history. To be reviewed before TASK-056, so that this form is built only once. Without a decision, TASK-056 keeps the present field.

## 20. Acceptance record

The Project Owner accepted this amendment on 2026-12-25, with decisions H1 to H7 and the sequence of Section 18. The approval names the replacement of FAR-003 by FAR-102, the preservation of every record under FAR-100 and FAR-101, and the distinction of missing, negative, unknown, not assessed, not applicable and not evaluable information.

**Changed on acceptance**

| Change | Where |
|---|---|
| Exact wording of M28, M29 and M30, the sentence about the other partner, and the sentence about investigation options | Section 11.3 |
| The difference between records is stated once: M30 alone where records differ, and M13 without M30 for contradictory investigation records | Section 12.3 |
| M4, M21 and M22 named where each applies | Section 12.4 |
| Leaving out the investigation options hides nothing else, and only secondary limitations may stand exclusively in "Reference details" | FAR-080, FAR-109, criterion 41 |

**Made explicit while merging, following from approved rules**

- FAR-080 lists the secondary limitations by code, so that the safeguard can be tested. Every code not listed stays visible.
- FAR-111 also covers differing units of a value and its range, because CIN-015 requires them to be identified.
- "Edit" replaces "Correct" as the name of the action also in FCI-092, which Section 13.2 did not list.

**Merged into**

- the frontend specification (its Section 43 lists every changed item)
- Explainability and Clinical Safety, Sections 3.6, 3.8, 3.9 and 10
- the implementation plan, Section 8
- `tasks.md`: the TASK-020 record, the roadmap and TASK-050 to TASK-057

**Not changed:** the REST API contract, the backend specifications, the knowledge graph, the policies, the mappings, the medical sources and the prepared cases.
