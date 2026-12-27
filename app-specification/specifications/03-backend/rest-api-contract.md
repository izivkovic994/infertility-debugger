# REST API Contract

**Status: Approved** (Project Owner, 2026-12-23; amended the same day for the fixed partner roles, TASK-037; amended 2026-12-24 for investigation statuses and result presentation)

**Amended on 2026-12-26** by the Project Owner: range comparison, classifications, suggestions, counted criteria and further texts. The backend implements it since TASK-063. Section 16 holds the new response parts and the list of differences; see the [amendment record](../02-reasoning-engine/reference-range-and-next-step-amendment.md).

> **Which text applies**
>
> - **Current contract (normative):** Sections 1 to 14 and 16, with the examples of Section 11. The backend returns it since TASK-063.
> - **Earlier formats (not normative):** release 0.1.0 returns the response as it was before 2026-12-24. An interim format of 2026-12-24 was never released. The frontend reads the current contract since TASK-066.
>
> If they differ, the current contract governs. Sections 15 and 16.3 list every difference.

> **Amended on 2026-12-26** by the Project Owner: guided doctor input, TASK-069. The [amendment](../01-domain/guided-input-amendment.md) changes the request (Sections 5.2, 5.6, 5.6.2 and 6) and adds API-078 to API-081; Section 17 summarizes it. It governs where the text below differs.
>
> **Amended on 2026-12-27** by the Project Owner: TASK-071. `description` replaces `originalWording` and `note`, and API-080 needs the value itself. Section 18 summarizes it.

## 1. Purpose and authority

This specification defines the Version 1 HTTP contract between the Angular frontend and the Spring Boot backend: one stateless operation that evaluates a complete couple case and returns the complete assessment. It also holds the API-facing security and privacy requirements (Section 10), following the Project Owner's TASK-031 scope decision of 2026-12-23.

It transports the approved case model and assessment results. It does not define or change clinical meaning, evaluation semantics, mappings, ranking, or doctor-facing wording. If this contract and an approved clinical specification differ, the clinical specification governs and the difference shall be reported.

Approval of this document does not implement the API. Implementation belongs to TASK-018.

"Shall" marks a requirement. Requirement identifiers (`API-…`) are used for traceability in Sections 12 and 13.

## 2. Lifecycle

- **API-001** The API shall be stateless. Each request contains the complete current case, and each response contains the complete assessment. Nothing from one request shall be available to another.
- **API-002** Reassessment after any change shall resubmit the entire updated case to the same operation. There is no partial update.
- **API-003** The frontend owns the current case and the latest assessment. The backend shall offer no operation to store, list, retrieve, update or delete a case or an assessment.
- **API-004** Identical requests evaluated with the same graph and policy artifacts shall produce equal assessments. The backend shall not add a clock value to the response.

## 3. Operation

| Property | Value |
|---|---|
| Method and path | `POST /api/assessments/evaluate` |
| Request body | `application/json`, UTF-8: the case (Section 5) |
| Success | `200 OK`, `application/json`: the assessment (Section 7) |
| Failure | Section 9 |

- **API-005** This shall be the only application operation in this contract.

A report or export operation is not defined here because its content and format are not approved. If one is approved later, it shall receive the case and assessment in its request and shall not look them up by identifier (implementation plan, Section 9).

## 4. JSON conventions

- **API-006** Property names are camelCase and enumeration values are the exact upper-case names listed here.
- **API-007** For an optional request property, omission and `null` are equivalent: no value was supplied. Neither shall be replaced by a default, by `UNKNOWN`, or by a negative or normal value. Explicit `null` shall not count as a supplied `value` in lifecycle validation.
- **API-008** Unknown request properties and duplicate JSON property names shall be rejected rather than ignored, so that supplied information is never silently lost. Unknown properties inside `value` are allowed, because its content is preserved as supplied. Duplicate property names are rejected everywhere.
- **API-009** Timestamps are ISO 8601 date-times with an explicit offset or `Z`. The response returns the same instant in UTC. A date without a time shall be rejected, not completed with an invented time.
- **API-010** JSON numbers in `value` and `referenceRange` shall be read and returned as decimals without rounding, unit conversion, or loss of the digits received, including trailing zeros.
- **API-011** Every response property defined here shall be present. An absent value is `null` and an empty collection is `[]`.

## 5. Request

### 5.1 Case

| Property | Type | Required | Meaning |
|---|---|---|---|
| `caseId` | string | Yes | Opaque client-supplied case identifier. |
| `evaluationContext` | object | No | `evaluatedAt` (timestamp) and `description` (string), both optional. |
| `partnerOne` | object | Yes | `inputs`: records attributed to partner one. |
| `partnerTwo` | object | Yes | `inputs`: records attributed to partner two. |
| `couple` | object | Yes | `inputs`: records attributed to the couple collectively. |
| `unresolvedInputs` | array | Yes | Records whose subject is absent or ambiguous. |

- **API-012** `caseId` shall be a non-blank string. No other format is required. The backend shall echo it unchanged and shall not generate it, persist it, use it to look anything up, or treat it as a credential.
- **API-013** All four input arrays shall be present. `partnerOne.inputs` needs at least the age (API-077). The others may be empty.
- **API-077** `partnerOne.inputs` shall contain exactly one record with the concept `person.age`. It shall have the state `POSITIVE`, a numeric `value` greater than 0, and the `unit` `years` or none. A missing or unusable age shall be rejected with `AGE_REQUIRED`, and a second age record of partner one with `AGE_NOT_UNIQUE`. The age of `partnerTwo` is optional and shall never be used for partner one. No default age shall be supplied.
- **API-014** `PARTNER_ONE` is the Female partner and `PARTNER_TWO` is the Male partner. The roles are fixed in Version 1 and no property selects them. They decide only which relationships apply (GES-048). They shall not imply anatomy, findings or a primary patient, and the contract has no field for names or contact details.

The client should choose a `caseId` that does not identify a person, because it is echoed and may appear in saved output.

### 5.2 Clinical input

| Property | Type | Required | Meaning |
|---|---|---|---|
| `id` | string | Yes | Non-blank and unique in the whole case. |
| `concept` | string | Yes | Non-blank input key, for example `symptom.dysmenorrhea`. It need not be mapped. |
| `state` | enum | Yes | Information state (Section 5.3). |
| `value` | any JSON | No | The value as reported: number, string, boolean, object or array. |
| `valueAsRecorded` | string | No | Original text of a numeric `value` (Section 5.6.1). |
| `attribution` | object | Yes | Subject (Section 5.4). |
| `provenance` | object | Yes | Origin (Section 5.5). |
| `unit` | string | No | Unit as reported. |
| `referenceRange` | object | No | Laboratory reference range as reported (Section 5.6.2). |
| `classificationProvenance` | object | No | Provenance of a clinician-recorded classification when it differs from `provenance`. |
| `investigationLifecycle` | object | No | Investigation facts (Section 5.7). |
| `description` | string | No | A text about this record. It is returned unchanged and never evaluated (CFC-012). |

### 5.3 Information states

| `state` | Meaning |
|---|---|
| `POSITIVE` | Explicitly recorded present finding or positive result. |
| `NEGATIVE` | Explicitly recorded absent finding or negative result. |
| `UNKNOWN` | Explicitly recorded as unknown or uncertain. |
| `MISSING_NOT_RECORDED` | The record exists but no finding was recorded. |
| `NOT_ASSESSED` | Not performed or not reported as assessed. |
| `NOT_APPLICABLE` | Does not apply to the person or context. |

- **API-015** `state` shall always be explicit. The backend shall not derive it from `value`, from absence, or from other records.
- A finding with no record at all is simply not in the request. It is not reported as negative or normal.

### 5.4 Subject attribution

`attribution` contains `subject` (required) and `reportedPartnerLabel` (optional).

| Container | Required `subject` |
|---|---|
| `partnerOne.inputs` | `PARTNER_ONE` |
| `partnerTwo.inputs` | `PARTNER_TWO` |
| `couple.inputs` | `COUPLE` |
| `unresolvedInputs` | `UNRESOLVED` |

`reportedPartnerLabel` preserves an explicit source label: `label` (`FEMALE_PARTNER` or `MALE_PARTNER`) and non-blank `sourceText`. It is never used to choose a partner and is not allowed with `COUPLE`.

- **API-061** A `reportedPartnerLabel` that contradicts the fixed role of its container (`MALE_PARTNER` in `partnerOne`, `FEMALE_PARTNER` in `partnerTwo`) shall be rejected with `PARTNER_LABEL_ROLE_MISMATCH`. The backend shall not move the record.

- **API-016** A `subject` that differs from its container shall be rejected. The backend shall not move or reattribute the record.
- An unresolved subject is valid input. It stays unresolved and is not assigned to a partner.

### 5.5 Provenance

| Property | Type | Required | Meaning |
|---|---|---|---|
| `origin` | enum | Yes | `PATIENT_REPORTED`, `CLINICIAN_OBSERVED`, `LABORATORY_REPORTED`, `IMAGING_REPORTED`, `INVESTIGATION_REPORTED`, `OTHER` or `UNRESOLVED`. |
| `sourceDescription` | string | No | Description of the source. |
| `sourceReference` | string | No | Reference within the source. |
| `recordedAt` | timestamp | No | When the source recorded the information. |
| `methodOrContext` | string | No | Method, assay, specimen, collection date, cycle day or other timing context, as reported. |

No reliability score is accepted or returned.

- **API-047** In V1, a collection date, cycle day, duration or date without a time is supplied as free text in `methodOrContext`. That text shall be preserved and returned unchanged. It is not parsed or structurally validated, and an implausible or inconsistent date in it is not detected.
- **API-048** The backend shall not use timing information for automatic temporal reasoning. This covers the free text above and the structured timestamps (`recordedAt`, `performedAt`, `evaluatedAt`), whose format is checked but whose meaning is not evaluated. No ordering of records, result age, validity period, cycle-day suitability or repeat-test interval is derived.

### 5.6 Laboratory values

A laboratory result uses the same input record: `value`, `valueAsRecorded`, `unit`, `referenceRange` and `provenance`.

- **API-017** A numeric value without a unit or reference range is valid. It shall be evaluated normally and reported in `validationIssues` (Section 7.3). The backend shall not guess a unit or range, or infer normality.
- A categorical result is supplied as an object with a `classification`. A bounded result such as `<0.5` is an object with `reportedDetails` "0.5", `reportedValue` 0.5 and the `comparator` `LESS_THAN`. Text is no value (Section 17).
- The limits of the guided-input amendment, Section 5, apply (`VALUE_OUT_OF_LIMITS`). No other plausibility is judged.

`history.menstrual_pattern` uses an object value with an optional string `classification` and the optional numbers `shortestCycleDays` and `longestCycleDays`. A classification outside the approved vocabulary is rejected with `CHOICE_NOT_RECOGNIZED`.

The LH, FSH, estradiol, AMH, prolactin, testosterone and TSH results may use the same form: an object with `reportedDetails` (the number as entered), an optional number `reportedValue` (the same result, for the range comparison) and an optional `classification` of `LOW`, `NORMAL` or `RAISED`. The tubal patency assessment, the semen analysis and the uterine structural report may use the same form with their own values (Clinical Input Model Section 6.5). The backend never derives a classification.

#### 5.6.1 Original decimal text

A JSON number does not reliably keep trailing zeros: a browser sends `5.20` as `5.2`. `valueAsRecorded` keeps the original text, as `CIN-011` requires.

- **API-049** `valueAsRecorded` shall contain only a decimal number: an optional sign, digits, an optional fraction, and an optional exponent. The decimal separator is one `.` or one `,`, with digits on both sides. Units, spaces and digit grouping are errors.
- **API-056** A comma that could also be a thousands separator shall be rejected, even if one reading matches `value`. This is the case when one to three digits that do not start with `0` come before it and exactly three digits follow. The backend shall not guess which reading was meant.

| Text | Result |
|---|---|
| `5.20`, `5,20`, `0,125`, `1234,5` | Accepted if equal to `value` |
| `1,234`, `12,500` | Rejected: ambiguous |
| `1,234.5`, `1.234,5`, `1 234` | Rejected: digit grouping |

- **API-050** `valueAsRecorded` requires a numeric `value`. Both shall represent exactly the same quantity: they are compared as decimals, without rounding or tolerance, so `5.2` matches `"5.20"` and `"5,20"` but not `"5.21"`. A mismatch is an error, and neither field is corrected.
- **API-051** `value` alone is used for evaluation. `valueAsRecorded` shall never override it, and the number of decimal places shall not influence any outcome, evidence statement, ordering or limitation.
- **API-052** `valueAsRecorded` shall be returned unchanged, including its decimal separator, or as `null` if it was not supplied. The backend shall not construct it from `value`.
- When the original text is available and has digits that the JSON number would lose, the client shall supply it.

Numbers inside an object `value` have no such field; a client that must keep their original text supplies them as strings. For a reference range, the original text belongs in `referenceRange.text`. If the original text is ambiguous, such as `1,234`, the client omits `valueAsRecorded` and may keep the text in `provenance.methodOrContext`.

#### 5.6.2 Units and reference ranges

`referenceRange` has four optional properties:

| Property | Type | Meaning |
|---|---|---|
| `low` | number | Lower limit as reported. |
| `high` | number | Upper limit as reported. |
| `unit` | string | Unit of the range as reported. |
| `text` | string | Original text of the range, for example a one-sided or descriptive range. |

- **API-057** Every supplied property shall be returned unchanged. The backend shall not derive one property from another, parse `text`, fill in a missing limit or unit, convert units, or decide whether a limit is inclusive.
- **API-058** A range that has neither `low`, `high` nor non-blank `text` counts as not supplied for the purpose of `validationIssues`. It is still returned.
- **API-059** When `unit` and `referenceRange.unit` are both non-blank and their text is not identical, the backend shall report `REFERENCE_RANGE_UNIT_DIFFERS` in `validationIssues`. This states only that the texts differ. It does not say whether the units are clinically equivalent or incompatible, does not invalidate the request, and changes no evaluation result.

`CIN-015` states: "Missing measurement units, missing reference ranges, or inconsistent value/range units shall be identified as incomplete or inconsistent and shall not be guessed or silently compared." V1 supports this only in part:

| Capability | V1 | Behavior |
|---|---|---|
| Preserve the reported unit | Supported | `unit` is returned unchanged. No conversion or correction. |
| Detect a missing unit | Partly supported | Reported for every numeric `value` whose `unit` is absent or blank. String, categorical and object values are not checked. The backend does not know whether a value needs a unit, so a value such as an age is reported too. |
| Preserve the reference range | Supported | All four properties are returned as supplied. |
| Detect a missing reference range | Partly supported | Reported for every numeric `value` without a range. Other values are not checked. |
| Detect inconsistent units | Partly supported | A difference in unit text is reported. A range without `unit`, or a unit written only in `text`, is not checked. |
| Decide whether units are equivalent or incompatible | **Not supported** | Differently written equivalent units are reported as different, and no verdict is given. |
| Validate a reference range | **Not supported** | Only types are checked, not, for example, that `low` is below `high`. |
| Compare a value with its range | Yes, since TASK-063 | The position of the number relative to the entered range (Section 16.1). |

- **API-053** The API shall not state that units are equivalent or incompatible. It shall compare a value only with the range submitted in the same record, only if the unit texts allow it, and return the position without calling it normal, low or raised. The absence of a validation issue shall not be described as confirmation that units or ranges are consistent.

V1 therefore does not fully meet `CIN-015`. Section 14 lists the remaining limitations.

### 5.7 Investigation lifecycle

`investigationLifecycle` holds two separate kinds of fact:

- **Applicability**: `applicability`. Does the investigation apply to this person or context?
- **Performance and report details**: `performance`, `resultAvailability` and `performedAt`.

| Property | Values |
|---|---|
| `applicability` | `APPLICABLE`, `KNOWN_NOT_APPLICABLE`, `UNKNOWN` |
| `performance` | `PERFORMED`, `NOT_PERFORMED`, `UNKNOWN` |
| `resultAvailability` | `AVAILABLE`, `REPORT_UNAVAILABLE`, `NO_RESULT_RECORD`, `UNKNOWN` |
| `performedAt` | Timestamp of performance, not of recording |

Each property is optional. Omission means that no assertion was supplied; it is not the same as `UNKNOWN`.

- **API-060** An omitted `resultAvailability` means only that the request says nothing about whether a result or report exists. It shall be returned as `null`. It shall not be interpreted as a negative or normal finding, as `REPORT_UNAVAILABLE`, as `NO_RESULT_RECORD`, or as `UNKNOWN`.

An investigation record is an input that has an `investigationLifecycle`, or whose `concept` is mapped to an investigation node in the graph.

#### 5.7.1 Investigations that do not apply

- **API-019** An investigation record with state `NOT_APPLICABLE` shall state `applicability: KNOWN_NOT_APPLICABLE`. All performance and report details may be omitted, and their absence is not an error. Omitting the applicability, or the whole `investigationLifecycle`, is an error (rule L8).

This is a complete, valid record:

```json
{
  "id": "p2-ultrasound",
  "concept": "investigation.pelvic_ultrasound",
  "state": "NOT_APPLICABLE",
  "attribution": {
    "subject": "PARTNER_TWO"
  },
  "provenance": {
    "origin": "CLINICIAN_OBSERVED"
  },
  "investigationLifecycle": {
    "applicability": "KNOWN_NOT_APPLICABLE"
  }
}
```

It satisfies both Clinical Input Model Section 13.1, which requires `KNOWN_NOT_APPLICABLE` for this state, and the Project Owner's decision that performance details may be omitted. Section 13.1 makes every lifecycle property optional, so no amendment is needed.

The rule does not apply to other inputs. For example, a symptom with state `NOT_APPLICABLE` needs no lifecycle. An input without a lifecycle whose `concept` is unmapped or outside the catalog cannot be recognized as an investigation, so it is accepted and reported as unmapped.

#### 5.7.2 Combination rules

- **API-018** Every investigation record shall be checked against rules L1–L14 before evaluation, whether its `concept` is mapped, unmapped or outside the catalog. A combination is invalid if it violates at least one rule, and valid otherwise. Each violated rule is one error, and nothing is normalized.

| Rule | Invalid combination | Basis |
|---|---|---|
| L1 | `NOT_PERFORMED` with `AVAILABLE`, `REPORT_UNAVAILABLE` or `UNKNOWN` availability | Stated in 13.1 |
| L2 | `NOT_PERFORMED` with a `value` | Derived |
| L3 | `REPORT_UNAVAILABLE` without `PERFORMED` | Stated in 13.1 |
| L4 | `AVAILABLE` without a `value` | Stated in 13.1 |
| L5 | `NO_RESULT_RECORD` with a `value` | Stated in 13.1 |
| L6 | `KNOWN_NOT_APPLICABLE` with `PERFORMED`, `AVAILABLE` or `REPORT_UNAVAILABLE` | Stated in 13.1 |
| L7 | `KNOWN_NOT_APPLICABLE` with a `value`, or with state `POSITIVE`, `NEGATIVE` or `UNKNOWN` | Stated in 13.1 |
| L8 | State `NOT_APPLICABLE` without `KNOWN_NOT_APPLICABLE` | Stated in 13.1 |
| L9 | `UNKNOWN` performance with `AVAILABLE` or `UNKNOWN` availability | Unlisted in 13.1; owner-approved |
| L10 | A `value` with `REPORT_UNAVAILABLE` or `UNKNOWN` availability | Derived; owner-approved |
| L11 | State `POSITIVE` or `NEGATIVE` with `REPORT_UNAVAILABLE`, `NO_RESULT_RECORD` or `UNKNOWN` availability | Derived; owner-approved |
| L12 | State `POSITIVE`, `NEGATIVE` or `UNKNOWN` with `NOT_PERFORMED` | Derived; owner-approved |
| L13 | State `MISSING_NOT_RECORDED` or `NOT_ASSESSED` with a `value`, when a lifecycle is supplied | Derived; owner-approved |
| L14 | `performedAt` with `NOT_PERFORMED`, `UNKNOWN` performance or `KNOWN_NOT_APPLICABLE` | Derived; owner-approved |

"Stated in 13.1" means that Clinical Input Model Section 13.1 says so directly. "Derived" means that the approved definitions of the two values contradict each other (Clinical Input Model Section 5; Next-Step Prioritization Section 4). L1–L8 follow approved text or existing behavior. The Project Owner approved L9–L14 as API validation rules on 2026-12-23, for these reasons:

| Rule | Rationale |
|---|---|
| L9 | Section 13.1 lists what each performance value may be combined with and ends with "Unlisted or contradictory combinations fail validation". These two pairs are not listed. |
| L10 | A `value` is a result record, so the report cannot be inaccessible, and its availability is not unknown. |
| L11 | A positive or negative state is a recorded result, so the record cannot also say that no usable result exists or that its existence is unknown. |
| L12 | An investigation that was not performed has no clinical result. Its state is `NOT_ASSESSED` or `MISSING_NOT_RECORDED`. |
| L13 | These states say that no result was supplied, while a `value` supplies one. |
| L14 | A time of performance says that the investigation was performed. |

These rules check that a record is consistent. They are not clinical rules and do not amend the Clinical Input Model.

`UNKNOWN` performance with `UNKNOWN` availability is invalid in V1. If neither is known, the client sends `performance: UNKNOWN` and omits `resultAvailability`, with the meaning defined in API-060.

#### 5.7.3 Complete combination matrix

- **API-054** The table classifies every combination of applicability, performance, availability, `value`, state and `performedAt`. Anything not shown as valid is invalid.

Valid states are abbreviated: **P** `POSITIVE`, **N** `NEGATIVE`, **U** `UNKNOWN`, **M** `MISSING_NOT_RECORDED`, **A** `NOT_ASSESSED`, **X** `NOT_APPLICABLE`. "—" means that no combination is valid.

| `performance` | `resultAvailability` | Applicability `APPLICABLE`, `UNKNOWN` or omitted | Applicability `KNOWN_NOT_APPLICABLE` | `performedAt` |
|---|---|---|---|---|
| omitted | omitted | with value: P N U; without: P N U M A | without value: M A X | Allowed¹ |
| omitted | `AVAILABLE` | with value: P N U | — | Allowed |
| omitted | `REPORT_UNAVAILABLE` | — | — | — |
| omitted | `NO_RESULT_RECORD` | without value: U M A | without value: M A X | Allowed¹ |
| omitted | `UNKNOWN` | without value: U M A | without value: M A X | Allowed¹ |
| `PERFORMED` | omitted | with value: P N U; without: P N U M A | — | Allowed |
| `PERFORMED` | `AVAILABLE` | with value: P N U | — | Allowed |
| `PERFORMED` | `REPORT_UNAVAILABLE` | without value: U M A | — | Allowed |
| `PERFORMED` | `NO_RESULT_RECORD` | without value: U M A | — | Allowed |
| `PERFORMED` | `UNKNOWN` | without value: U M A | — | Allowed |
| `NOT_PERFORMED` | omitted | without value: M A | without value: M A X | Not allowed |
| `NOT_PERFORMED` | `AVAILABLE` | — | — | — |
| `NOT_PERFORMED` | `REPORT_UNAVAILABLE` | — | — | — |
| `NOT_PERFORMED` | `NO_RESULT_RECORD` | without value: M A | without value: M A X | Not allowed |
| `NOT_PERFORMED` | `UNKNOWN` | — | — | — |
| `UNKNOWN` | omitted | with value: P N U; without: P N U M A | without value: M A X | Not allowed |
| `UNKNOWN` | `AVAILABLE` | — | — | — |
| `UNKNOWN` | `REPORT_UNAVAILABLE` | — | — | — |
| `UNKNOWN` | `NO_RESULT_RECORD` | without value: U M A | without value: M A X | Not allowed |
| `UNKNOWN` | `UNKNOWN` | — | — | — |

¹ Not allowed with `KNOWN_NOT_APPLICABLE`.

Counting a value and `performedAt` as present or absent and an omitted property as one option, there are 1,920 combinations: 288 valid and 1,632 invalid.

A valid combination only means that the record is consistent. It does not mean that an investigation is relevant, or that its result can be interpreted.

#### 5.7.4 Suggestions

- **API-020** Only an investigation with the status `OUTSTANDING` (Section 7.5) is a suggestion. It does not need a record: a missing, unknown or unanswered record is returned as a reason of the suggestion and shall not hide it. The backend shall not assume applicability or performance, and the client shall not fill in an answer that the doctor did not give. (Changed on 2026-12-26.)
- **API-055** An unresolved target does not require a suggestion. Every unresolved target shall be returned in `coverage.unresolvedTargets` even if no investigation is suggested for it, and no suggestion shall be created to fill the gap.

How the frontend asks the doctor about applicability is defined in the frontend specification, Section 8.

## 6. Request validation

Validation decides whether the request can be evaluated faithfully. It never decides clinical significance.

- **API-021** Validation shall run in two stages. Stage 1 checks JSON, types, required properties, enumerations and unknown properties. Stage 2 checks identifiers, attribution, the age of partner one, lifecycle, `valueAsRecorded` against `value` and `reportedValue` against `reportedDetails`, and runs only if stage 1 finds no errors. All errors found in the failing stage shall be returned together, except that malformed JSON may stop at the first error.
- **API-022** If validation fails, the response shall be `400` and nothing shall be evaluated. No partial assessment is returned.

In the table, `MALFORMED_REQUEST` is the response code. The other `400` codes are entries in `errors` of a `VALIDATION_FAILED` response (Section 9).

| Condition | Result |
|---|---|
| Malformed JSON, or a duplicate property name | `400`, `MALFORMED_REQUEST` |
| Missing required property, or a blank required string | `400`, `REQUIRED` |
| Wrong JSON type | `400`, `INVALID_TYPE` |
| Unrecognized enumeration value, or an invalid timestamp | `400`, `INVALID_VALUE` |
| Unknown property | `400`, `UNKNOWN_PROPERTY` |
| Input `id` repeated anywhere in the case, across both partners, the couple and unresolved inputs | `400`, `DUPLICATE_INPUT_ID` |
| `subject` differs from its container | `400`, `SUBJECT_ATTRIBUTION_MISMATCH` |
| `reportedPartnerLabel` on a couple input | `400`, `PARTNER_LABEL_ON_COUPLE_INPUT` |
| `reportedPartnerLabel` contradicts the fixed role of the partner | `400`, `PARTNER_LABEL_ROLE_MISMATCH` |
| A finding recorded for a partner to whom its relationships do not apply | Accepted; the relationships are `NOT_EVALUABLE` and yield no candidate |
| Lifecycle rule L1–L14 violated | `400`, `CONTRADICTORY_INVESTIGATION_LIFECYCLE`, with the rule |
| `valueAsRecorded` is not a decimal number, or its comma is ambiguous | `400`, `INVALID_VALUE` |
| `valueAsRecorded` without a numeric `value` | `400`, `VALUE_AS_RECORDED_WITHOUT_NUMERIC_VALUE` |
| `valueAsRecorded` and `value` are different quantities | `400`, `VALUE_AS_RECORDED_MISMATCH` |
| `reportedValue` and `reportedDetails` are both numbers and differ (API-074) | `400`, `REPORTED_VALUE_MISMATCH` |
| `concept` unmapped or outside the mapping catalog | Accepted; mapping status and a limitation are returned |
| Numeric value without a unit or reference range | Accepted; returned in `validationIssues` |
| Value and range units with different text | Accepted; returned in `validationIssues` |
| Unrecognized menstrual classification | Accepted; relationship is `UNSUPPORTED` |
| Repeated or conflicting findings with different `id` values | Accepted; all records are kept |
| No age record of partner one, or one that is not usable (API-077) | `400`, `AGE_REQUIRED` |
| More than one age record of partner one | `400`, `AGE_NOT_UNIQUE` |
| Other unknown, missing or unassessed information; a case with only the age | Accepted |

- **API-023** An `INDETERMINATE`, `NOT_EVALUABLE` or `UNSUPPORTED` outcome is a normal result of a valid request. It shall be returned with `200` and never as a request error.

## 7. Response

The response states each fact once and refers to it by identifier. Input identifiers are unique because duplicates are rejected.

### 7.1 Assessment

| Property | Content |
|---|---|
| `caseId` | The request value, unchanged. |
| `evaluationContext` | The request value, or `null`. |
| `limitations` | Limitations of the whole assessment (Section 8). |
| `inputs` | Every submitted record and how it was used (7.2). |
| `validationIssues` | Accepted laboratory data that is incomplete or has differing units (7.3). |
| `candidates` | Provisional candidates (7.4). |
| `causeCoverage` | Which causes this version can evaluate for each partner (7.4.1). |
| `missingClassifications` | Results that need a classification before they can be evaluated (16.2). |
| `workupWithoutRecord` | Parts of the basic work-up without a record (16.2). |
| `guidelineNotes` | Guideline notes that apply (16.2). |
| `investigations` | Investigations linked to an open question, with their status (7.5). |
| `investigationRecordConflicts` | Contradictory records of one investigation (7.5.2). |
| `coverage` | Unresolved targets and graph coverage (7.6). |
| `relationships` | Reached and unreached relationships (7.7). |
| `logicalGroups` | Evaluated logical groups (7.8). |
| `cycleBoundaries` | Where traversal stopped at a cycle: `edgeId`, `repeatedNodeId`, `nodePath`, `edgePath`. |
| `graphEdges` | Definition and evidence of every edge the response refers to, except edges listed only in `notReached` (7.9). |

`{id, name}` below is a graph node reference: its exact graph identifier and name.

- **API-024** The response shall contain the results of the reasoning components unchanged. The API layer shall not evaluate, rank, filter, merge or reword them.

### 7.2 Inputs

Each entry contains `input` (the complete submitted record), `mapping` (`status`, `graphNodeIds`, `subjectScope`, `restrictions`), `reachedEdgeIds`, `rangeComparison` (16.1; `null` for anything but a laboratory result) and `limitations`.

| `mapping.status` | Meaning |
|---|---|
| `MAPPED` | An approved graph mapping exists. |
| `UNMAPPED` | The input key is in the catalog, without an approved graph mapping. |
| `OUT_OF_CONTRACT` | The input key is not in the catalog. |

- **API-025** Every submitted record shall appear exactly once, in the order partner one, partner two, couple, unresolved, including records that were unmapped or unused.

### 7.3 Validation issues

Each entry contains `inputId`, `field`, `code` and `message`. The codes describe the recorded data, not a clinical interpretation:

| `code` | Meaning |
|---|---|
| `NUMERIC_UNIT_NOT_SUPPLIED` | A numeric value has no unit. |
| `NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED` | A numeric value has no reference range. |
| `REFERENCE_RANGE_UNIT_DIFFERS` | The unit texts of the value and its range differ. Equivalence is not determined. |

The first two apply to any numeric value, because the input model does not decide which values need a unit. There is no code for an invalid range or incompatible units, because V1 does not determine them (Section 5.6.2).

### 7.4 Candidates

| Property | Content |
|---|---|
| `node` | Candidate `{id, name}`. |
| `category` | `GROUP_1_GRAPH_SUPPORTED_PROVISIONAL`, `GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION` or `CONTEXTUAL`. |
| `contextCategory` | `NONE`, `STRUCTURAL_OR_UNSUPPORTED`, `NO_CURRENT_GRAPH_SUPPORTED_SUPPORT` or `NOT_EVALUABLE`. |
| `presentation` | `ORDINARY` or `PARALLEL_UNRESOLVED_COUPLE_CANDIDATE`. |
| `provisional` | Always `true`. |
| `toConsider` | `true` if the cause is only to consider: it is relevant and not supported (Differential Ranking). Never `true` in Group 1. |
| `consideration`, `criterion`, `notFitting` | Section 16.2. |
| `support` | Supporting results: `kind` (`EDGE_RESULT`, `LOGICAL_GROUP_RESULT`, `D7_4_POLICY_PRESENTATION`), `subject`, `edgeId`, `logicalGroupId`, `originalInputIds`. |
| `reasoning` | Per subject: `subject`, `traceIds`, `logicalGroupTraceIds`. Subjects are never combined. |
| `policyRelationships` | Couple-level relationships behind a policy-presented candidate: `edgeId`, `subject`, `processingStatus`, `traceId` (`null` if unreached). |
| `sourceSummaries` | Per subject: `subject`, `passages`. Each passage names an `edgeId` and an `evidenceIndex`, the zero-based position in that edge's `evidence` (7.9). `[]` outside Group 1. |
| `unevaluatedConnectedCauses` | Per subject: `subject`, `causes`. Each cause has `node` and `edgeIds`, the relationships that connect it. `[]` outside Group 1. |
| `limitationText` | Existing backend text (Section 8.2). |
| `limitations` | Limitation codes. |

- **API-026** No score, rank number, percentage or probability shall be returned. Candidates in the same category are not ranked against each other, and their array order shall not be presented as likelihood.
- **API-027** Unexplained infertility shall appear only as a provisional, unresolved Group 2 candidate, and only when at least one of E045–E049 was reached. Otherwise it is absent, and its absence is not an error or a finding.
- **API-062** `sourceSummaries` and `unevaluatedConnectedCauses` shall follow Explainability and Clinical Safety Sections 3.6 and 3.7. They shall contain only what belongs to the named subject, and shall not change `category`, `support` or the order of candidates.

#### 7.4.1 Cause coverage

`causeCoverage` contains:

- `supportable`: one entry for `PARTNER_ONE` and one for `PARTNER_TWO`, each with `subject` and `causes` (`{id, name}`).
- `considerOnly`: the same form, for causes that can only be raised for consideration and never be supported. They are not repeated in `supportable`.
- `notEvaluated`: the causes (`{id, name}`) that can be neither supported nor raised for consideration for either partner.

- **API-063** `causeCoverage` shall be derived from the loaded artifacts under Explainability and Clinical Safety Section 3.8. It shall not depend on the case and shall be returned for every case, including an empty one. Unexplained infertility is not part of it. `causes`, `notEvaluated` and the causes of `unevaluatedConnectedCauses` shall follow the order of the nodes in the knowledge graph.

### 7.5 Investigations

`investigations` has one entry for each investigation and partner that is relevant under Next-Step Prioritization Section 3, also when the case contains no record of it. An entry is not a suggestion unless its status is `OUTSTANDING`.

| Property | Content |
|---|---|
| `node`, `subject` | The investigation and the partner. |
| `targets` | One entry for each unresolved target it is linked to, each with its own `status` (below). |
| `records` | Every record of this investigation for this partner: `inputId` and `limitations`. `[]` if there is none. The answers are in the referenced input, unchanged. |
| `relatedResults` | Related results of this partner: `inputId` and `edgeId`, the basis of the association. `[]` if there is none. |
| `limitations` | Limitation codes. |

Each target contains `targetNodeId`, `edgeId`, `status`, `reasons`, `missingInputKeys` and `withheld` (16.2), and `relevance` (API-072).

| `status` | Meaning |
|---|---|
| `OUTSTANDING` | Relevant, and nothing recorded settles it. The only suggestion. |
| `RECORD_UNCLEAR` | The records contradict each other. |
| `RESULT_RECORDED` | Related results answer this question. |
| `WITHHELD` | The mapping catalog withholds this test in the recorded situation. |
| `PERFORMED` | Recorded as performed. The target is not thereby assessed. |
| `NOT_APPLICABLE` | Recorded as not applicable. |

The status Not evaluable belongs to an open question without an approved link. No investigation entry exists for it. It is returned as `discoverable: false` on the unresolved target (7.6).

`APPLICABILITY_QUESTION` is withdrawn (2026-12-26).

`records` and `relatedResults` are facts about the investigation, so they are listed once. The status belongs to the combination of investigation, partner and open question, so it is on each target.

| `reasons` | Meaning |
|---|---|
| `RECORDS_CONTRADICT` | The records contradict each other. |
| `NO_RECORD` | There is no record of the investigation. |
| `PERFORMANCE_UNKNOWN` | A record states that performance is unknown. |
| `PERFORMANCE_NOT_RECORDED` | A record exists, and performance is unanswered. |
| `NOT_PERFORMED` | A record states that it was not performed. |
| `APPLICABILITY_UNKNOWN` | A record states that applicability is unknown. |
| `APPLICABILITY_NOT_RECORDED` | A record exists, and applicability is unanswered. |
| `PARTIAL_RELATED_RESULT` | Only a part of the related results is recorded; `missingInputKeys` names the rest. |
| `RELATED_RESULT_RECORDED` | Related results answer the question. |

- **API-028** A suggestion shall not be described as necessary, urgent, prioritized or ordered.
- **API-064** `status` and `reasons` shall follow Next-Step Prioritization Section 3.1. `reasons` shall contain every reason that applies, in the order above, for `OUTSTANDING`, `RECORD_UNCLEAR` and `RESULT_RECORDED`, and shall otherwise be `[]`. A `WITHHELD` target returns its reason under Section 16.2.
- **API-072** Each target shall return `relevance` (`OPEN_CAUSE`, `LISTED_CAUSE`, `CONDITION`, `PARTNER_EVALUATION`) and the edges that made it relevant. It is a list, because several rules can apply to one target. Each entry has `rule` and `edgeIds`; `edgeIds` is `[]` for `PARTNER_EVALUATION`. `OPEN_CAUSE` covers a supported cause and a cause to consider; the candidate says which. It is also returned for an indication (amendment record Section 3.1), with the indicating relationship in `edgeIds`.
- **API-065** A derived status shall not change a returned input. In particular, `performance` stays `null` when it was not supplied, also when the status is `PERFORMED`.
- **API-066** `relatedResults` shall be returned with every status, including `PERFORMED` and `NOT_APPLICABLE`. It shall not be presented as this investigation's result.
- **API-070** Every relevant open question shall have its own target with its own `status` and `reasons`, also when several questions share one investigation and have the same status. The backend shall not merge them or return one status for the whole investigation. A client shall read the status from the target and shall not transfer it to another question. Section 11.6.1 shows an example.

#### 7.5.1 Question scope

The response has no property for whether an investigation addressed a target, and the request accepts none. Both need the separate input-model decision of Clinical Input Model Section 13.3. If it is approved, the request gains `investigationLifecycle.questionScope`, and each target gains the recorded answers with their `inputId`, beside `status` and without changing it.

#### 7.5.2 Contradictory records

Each entry of `investigationRecordConflicts` contains `node`, `subject`, `inputIds` and `kinds`.

| `kinds` | The records state |
|---|---|
| `PERFORMANCE` | Performed and not performed |
| `APPLICABILITY` | Applicable and not applicable |
| `PERFORMED_AND_NOT_APPLICABLE` | Performed, and not applicable |

- **API-067** Every contradiction of Next-Step Prioritization Section 3.2 shall be returned, whether or not a target is open. `inputIds` names the records concerned, in request order. An entry shall not create a target, a status, a suggestion or coverage, and shall not be a request error.

### 7.6 Coverage

- `unresolvedTargets`: `node`, `subject`, `bases` (`INDETERMINATE_RELATIONSHIP`, `GROUP_1_CANDIDATE`, `GROUP_2_CANDIDATE`, `PARTNER_EVALUATION`, `LISTED_CAUSE`, `RELATIONSHIP_CONDITION`), `discoverable` (see API-071), `upstreamInputIds`, `upstreamEdgeIds`.
- `alternatives`: each smallest covering combination of `OUTSTANDING` investigations, with `investigationIds`, `coveredTargetIds`, `coveringEdges` (`edgeId`, `subject`) and `tied`. The subject of each investigation is read from `coveringEdges`.
- `limitations`: limitation codes.

- **API-029** All equally small alternatives shall be returned with `tied: true`. Coverage describes graph structure, not the clinically best or fewest necessary tests.
- **API-071** `discoverable` exists only on an entry of `unresolvedTargets`, so it always describes a question that is open in this case. `true` means that at least one investigation link is approved for this question and partner; the question has a target with a status in `investigations` if the relevance rule of a link applies. `false` means that no such link is approved. Only this is Not evaluable.

| Situation | How it is returned |
|---|---|
| Open question with a relevant investigation | Entry with `discoverable: true`, and a status in `investigations`, also when nothing is recorded about the investigation |
| Open question with an approved link whose relevance rule does not apply | Entry with `discoverable: true`, and no entry in `investigations` for it |
| Open question without an approved link (**Not evaluable**) | Entry with `discoverable: false`, and no entry in `investigations` for it |
| The question is not open in this case | No entry in `unresolvedTargets`. This is not Not evaluable. |
| Discovery cannot run | No assessment at all: an invalid mapping catalog stops startup, and an unexpected failure returns `500` (Section 9). It is never returned as `discoverable: false`. |

### 7.7 Relationships

`relationships.reached` has one entry per edge, subject and path:

| Property | Content |
|---|---|
| `traceId` | Label unique within this response only. It is not a stored identifier. |
| `edgeId`, `subject` | The graph edge and the subject it was evaluated for. |
| `processingStatus`, `outcome` | See below. |
| `conditionOutcome` | Outcome of the edge condition, or `null` if none was evaluated. |
| `eligibilityDisposition` | `ELIGIBLE_PERSON`, `ELIGIBLE_COUPLE`, `STRUCTURAL_ONLY` or `UNRESOLVED`. |
| `originalInputIds` | Inputs through which the edge was reached. |
| `contributingInputIds`, `excludedInputIds` | Inputs used and not used by the evaluation. |
| `inputApplicability` | `inputId` and `disposition` (`ELIGIBLE`, `NOT_EVALUABLE`, `INDETERMINATE`, `UNSUPPORTED`). |
| `availability` | `DIRECT_MAPPING` or `AUTHORIZED_DERIVED_INTERMEDIATE`. |
| `nodePath`, `edgePath` | The path before this edge. |
| `upstreamTraceId` | The trace that established a derived source concept, or `null`. |
| `derivedConceptId` | The concept derived by this edge, or `null`. |
| `explanation` | Existing backend text (Section 8.2). |
| `limitations` | Limitation codes. |

`relationships.notReached` lists, for `PARTNER_ONE`, `PARTNER_TWO` and `COUPLE`, the `edgeIds` that were not reached.

| Situation | Where | `processingStatus` | `outcome` |
|---|---|---|---|
| Not reached or not relevant | `notReached` | implied `NOT_REACHED_OR_NOT_RELEVANT` | none |
| Evaluated | `reached` | `EVALUATED` | `SATISFIED` or `NOT_SATISFIED` |
| Unresolved: information is insufficient or conflicting | `reached` | `EVALUATED` or `RELEVANT_BUT_UNRESOLVED` | `INDETERMINATE` |
| Not evaluable for the available inputs | `reached` | `EVALUATED` or `RELEVANT_BUT_UNRESOLVED` | `NOT_EVALUABLE` |
| Unsupported: no approved semantics | `reached` | `RELEVANT_BUT_UNRESOLVED` | `UNSUPPORTED` |

- **API-030** `processingStatus` and `outcome` shall both be returned and shall not be combined into one status.
- **API-031** For each of the three subjects, every graph edge shall appear in `reached` or `notReached`, never in both. An unreached edge shall not be reported as unsupported, negative or not satisfied.
- **API-032** Entries that share the same original inputs are not independent support, and the response shall not present a count of them as such.

### 7.8 Logical groups

Each entry contains `logicalGroupTraceId` (unique within the response), `groupId`, `subject`, `target` (`{id, name}`), `operator`, `description`, `outcome`, `requiredCount` (`null` for `OR`), `members` (`memberId`, `refType`: `EDGE` or `LOGICAL_GROUP`, `traceId` or `null` if unreached, `outcome`, `countsAs`: `PRESENT`, `ABSENT`, `CANNOT_COUNT` or `OPEN`, and `null` in an `OR` group or for a member that does not count at the recorded age), `evidence` (as in 7.9) and `limitations`. A group appears for a partner only when at least one member was reached for that partner. Partners are never combined.

### 7.9 Graph edges and evidence

Each `graphEdges` entry contains `id`, `type`, `source`, `target` (`{id, name}`), `description`, `shortDescription` and `evidence`. Direction is always `source` to `target`.

- **API-068** `description` is the complete graph text. `shortDescription` is the text of Explainability and Clinical Safety Section 3.6 for a relationship of type `supports` or `indicates`, and `null` for every other type. Only the 17 supporting relationships of that section are checked at startup. For any other one whose description does not allow a short text, it shall be `null`. It shall never hold a partial text that the rule does not allow.

`graphEdges` also contains the edges named in `sourceSummaries`, `unevaluatedConnectedCauses`, `consideration`, `notFitting`, `relevance` and `relatedResults`.

Each evidence entry contains the citation recorded in the graph (`sourceId`, `document`, `year`, `sourceVersion`, `locator`, `passageSummary`, `status`, `doi`, `pmid`, `url`), `limitations`, and `registry`, which is `null` if the source is not registered:

| `registry` property | Content |
|---|---|
| `title`, `sourceVersion`, `publicationYear`, `url`, `doi` | Registry metadata, or `null`. |
| `availability` | `AVAILABLE` or `INCOMPLETE`. |
| `recordedStatus` | The status text in the registry, or `null`. |
| `locationRecorded` | Whether a local location is recorded. The location itself is not returned. |
| `missingFields` | Registry fields that are absent. |

- **API-033** Availability is what the registry records. The backend shall not open or check a source, and the response shall not claim that it did.
- **API-034** An evidence limitation shall not change an outcome or a candidate category.

## 8. Limitations and text

### 8.1 Limitation codes

A limitation is `{code, relatedIds}`, where `relatedIds` names the inputs, edges, nodes, subjects or sources concerned.

| Scope | Codes |
|---|---|
| Assessment | `PROVISIONAL_DECISION_SUPPORT_ONLY`, `EVIDENCE_SOURCES_NOT_OPENED`, `NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION` |
| Inputs | `INPUT_UNMAPPED`, `INPUT_OUT_OF_CONTRACT`, `SUBJECT_UNRESOLVED`, `INFORMATION_NOT_ESTABLISHED` |
| Relationships and groups | `RELATIONSHIP_INDETERMINATE`, `RELATIONSHIP_UNSUPPORTED`, `RELATIONSHIP_NOT_EVALUABLE`, `DIFFERING_RECORDS_INDETERMINATE`, `GROUP_MEMBER_NOT_REACHED` |
| Evidence | `EVIDENCE_METADATA_INCOMPLETE`, `SOURCE_NOT_REGISTERED`, `SOURCE_REGISTRY_ENTRY_INCOMPLETE`, `SOURCE_LOCATION_NOT_RECORDED` |
| Investigations and coverage | `APPLICABILITY_UNKNOWN`, `PERFORMANCE_UNKNOWN`, `REPORT_UNAVAILABLE`, `RESULT_INTERPRETATION_NOT_APPROVED`, `TIMING_NOT_RECORDED`, `NOT_AN_INSTRUCTION_TO_ORDER`, `GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY`, `TARGET_WITHOUT_APPROVED_INVESTIGATION`, `NO_COMPLETE_COVERAGE_COMBINATION` |

- **API-035** Every assessment shall include the three assessment-level codes.
- **API-069** `NOT_AN_INSTRUCTION_TO_ORDER` shall be returned for an entry of `investigations` with an `OUTSTANDING` target. `RESULT_INTERPRETATION_NOT_APPROVED` shall be returned for a record of the investigation that contains a result as defined in Clinical Input Model Section 13.2, and never because of a related result. A limitation describes a record and never replaces a status or a reason. The limitation code `PERFORMANCE_UNKNOWN` and the reason of the same name are separate values.

### 8.2 Text

Graph text (`name`, `description`, `passageSummary`) is returned exactly as authored. The backend also returns its existing technical text in `limitationText`, `explanation`, `restrictions` and `validationIssues[].message`. That text is not approved doctor-facing wording. Clients shall base behavior on codes, not on text.

## 9. Errors

| Status | `code` | When |
|---|---|---|
| `400` | `MALFORMED_REQUEST` | The body is absent or is not acceptable JSON. |
| `400` | `VALIDATION_FAILED` | The request violates Section 5; see `errors`. |
| `404` | `NOT_FOUND` | Unknown path under `/api`. |
| `405` | `METHOD_NOT_ALLOWED` | Another method on this path. |
| `406` | `NOT_ACCEPTABLE` | The client does not accept `application/json`. |
| `415` | `UNSUPPORTED_MEDIA_TYPE` | The body is not `application/json`. |
| `500` | `INTERNAL_ERROR` | Unexpected failure. |

The body contains `code`, `message` and `errors`. `errors` is empty unless `code` is `VALIDATION_FAILED`. A cross-origin request rejected by CORS may be answered with `403` and no body.

| `errors[]` property | Content |
|---|---|
| `code` | Code from Section 6. |
| `path` | JSON Pointer to the property, for example `/partnerOne/inputs/0/state`. |
| `inputId` | Identifier of the record, or `null` if it is not available. |
| `rule` | `L1`–`L14` for a lifecycle error, otherwise `null`. |
| `message` | Fixed technical description. |

- **API-036** For `DUPLICATE_INPUT_ID`, one error shall be returned for each occurrence after the first, pointing at that record's `id`. For attribution errors, `path` points at the attribution property. For lifecycle errors, it points at `investigationLifecycle`, or at the record if it has none. For `valueAsRecorded` errors, it points at that property. For `AGE_REQUIRED`, it points at the unusable record, or at `/partnerOne/inputs` with `inputId: null` if there is none. For `AGE_NOT_UNIQUE`, one error is returned for each age record after the first.
- **API-037** Error responses shall not contain stack traces, exception or class names, file paths, or submitted values. Only the property path and `inputId` may be repeated. `500` shall return a fixed message.
- **API-038** Error responses shall not contain assessment results, and evaluation outcomes shall not be used as error codes.

## 10. Security and privacy

The governing sources are implementation plan Sections 10 and 13. This section states what they require of the API and adds no account, encryption or retention feature.

- **API-039 Local only.** The backend shall listen on the loopback interface by default, so that other machines cannot connect to it.
- **API-040 No external transmission.** Evaluating a request shall not send case data to, or fetch medical knowledge from, an external service.
- **API-041 No persistence.** Case data and assessments shall be processed in memory for the current request only. They shall not be written to a database, file, cache or session.
- **API-042 No clinical data in logs.** Logs shall not contain request or response bodies, input values, free text, `caseId` or input identifiers. This includes messages of parsing and validation exceptions, which can quote submitted content. Logs may contain the method, path, status and error codes.
- **API-043 No internal details.** Section 9 shall hold in every run configuration, including when development tooling is active.
- **API-044 Data minimization.** The contract shall not request names, contact details or government identifiers. Free-text fields are for clinical context, and the client should not place such details in them.
- **API-045 No accounts.** V1 has no user accounts, authentication or authorization. `caseId`, `Origin` and CORS shall not be treated as credentials.

### 10.1 CORS

| Setting | Value |
|---|---|
| Allowed origin | `http://localhost:4200` by default; configurable in the application configuration |
| Allowed method | `POST` (`OPTIONS` is answered for preflight) |
| Allowed request header | `Content-Type` |
| Credentials | Not allowed |
| Exposed response headers | None |

- **API-046** The configured origin shall be exact. A wildcard, including a wildcard pattern, shall be refused at startup. No other origin is allowed by default; `http://127.0.0.1:4200` is a different origin.

CORS only controls which web pages a browser lets read the API. It does not make the application local-only, does not stop non-browser programs on the same machine, and does not authenticate anyone. The loopback requirement (API-039) provides the local boundary.

## 11. Examples

### 11.1 Request

```json
{
  "caseId": "example-1",
  "evaluationContext": {"evaluatedAt": "2026-12-23T11:00:00Z"},
  "partnerOne": {
    "inputs": [
      {
        "id": "p1-age",
        "concept": "person.age",
        "state": "POSITIVE",
        "value": 33,
        "attribution": {"subject": "PARTNER_ONE"},
        "provenance": {
          "origin": "PATIENT_REPORTED",
          "sourceDescription": "History",
          "recordedAt": "2026-12-22T10:00:00Z"
        },
        "unit": "years"
      },
      {
        "id": "p1-dysmenorrhea",
        "concept": "symptom.dysmenorrhea",
        "state": "POSITIVE",
        "attribution": {"subject": "PARTNER_ONE"},
        "provenance": {
          "origin": "PATIENT_REPORTED",
          "sourceDescription": "History",
          "recordedAt": "2026-12-22T10:00:00Z"
        }
      },
      {
        "id": "p1-tsh",
        "concept": "lab.tsh_result",
        "state": "POSITIVE",
        "value": 2.1,
        "valueAsRecorded": "2.10",
        "attribution": {"subject": "PARTNER_ONE"},
        "provenance": {
          "origin": "LABORATORY_REPORTED",
          "sourceDescription": "Laboratory report",
          "recordedAt": "2026-12-22T10:00:00Z"
        },
        "unit": "mIU/L"
      },
      {
        "id": "p1-ultrasound",
        "concept": "investigation.pelvic_ultrasound",
        "state": "NOT_ASSESSED",
        "attribution": {"subject": "PARTNER_ONE"},
        "provenance": {
          "origin": "CLINICIAN_OBSERVED",
          "sourceDescription": "Clinic record",
          "recordedAt": "2026-12-22T10:00:00Z"
        },
        "investigationLifecycle": {
          "applicability": "APPLICABLE",
          "performance": "NOT_PERFORMED",
          "resultAvailability": "NO_RESULT_RECORD"
        }
      }
    ]
  },
  "partnerTwo": {
    "inputs": [
      {
        "id": "p2-semen-analysis",
        "concept": "investigation.semen_analysis",
        "state": "NOT_ASSESSED",
        "attribution": {"subject": "PARTNER_TWO"},
        "provenance": {
          "origin": "CLINICIAN_OBSERVED",
          "sourceDescription": "Clinic record",
          "recordedAt": "2026-12-22T10:00:00Z"
        },
        "investigationLifecycle": {
          "applicability": "APPLICABLE",
          "performance": "NOT_PERFORMED",
          "resultAvailability": "NO_RESULT_RECORD"
        }
      }
    ]
  },
  "couple": {
    "inputs": [
      {
        "id": "c-duration",
        "concept": "couple.trying_duration",
        "state": "UNKNOWN",
        "attribution": {"subject": "COUPLE"},
        "provenance": {
          "origin": "PATIENT_REPORTED",
          "sourceDescription": "History",
          "recordedAt": "2026-12-22T10:00:00Z"
        }
      }
    ]
  },
  "unresolvedInputs": []
}
```

### 11.2 Response, abridged

This is engine output for the request above, arranged in the response shape. It was produced on 2026-12-26 with graph 3.0.0. For length only, it omits: the inputs other than `p1-dysmenorrhea`, `p1-tsh` and `c-duration`; the contextual candidate `MALE_FACTOR_INFERTILITY`; the reached traces for E019, E040 and E042; the edge definitions other than E052; and most `notReached` identifiers. A real response contains all of them. The test `AssessmentResponseTests.contractExampleProducesTheDocumentedResponse` compares this example with the real response. The complete response is stored in `infertility-debugger-backend/src/test/resources/contract-example/complete-response.json`.

```json
{
  "caseId": "example-1",
  "evaluationContext": {"evaluatedAt": "2026-12-23T11:00:00Z", "description": null},
  "limitations": [
    {"code": "PROVISIONAL_DECISION_SUPPORT_ONLY", "relatedIds": []},
    {"code": "EVIDENCE_SOURCES_NOT_OPENED", "relatedIds": []},
    {"code": "NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION", "relatedIds": []}
  ],
  "inputs": [
    {
      "input": {
        "id": "p1-dysmenorrhea",
        "concept": "symptom.dysmenorrhea",
        "state": "POSITIVE",
        "value": null,
        "valueAsRecorded": null,
        "attribution": {"subject": "PARTNER_ONE", "reportedPartnerLabel": null},
        "provenance": {
          "origin": "PATIENT_REPORTED",
          "sourceDescription": "History",
          "sourceReference": null,
          "recordedAt": "2026-12-22T10:00:00Z",
          "methodOrContext": null
        },
        "unit": null,
        "referenceRange": null,
        "classificationProvenance": null,
        "investigationLifecycle": null,
        "description": null
      },
      "mapping": {
        "status": "MAPPED",
        "graphNodeIds": ["DYSMENORRHEA"],
        "subjectScope": "PERSON",
        "restrictions": [
          "Does not establish endometriosis. The E052 condition-field association is separate from this node mapping and does not itself evaluate the edge."
        ]
      },
      "reachedEdgeIds": ["E052"],
      "rangeComparison": null,
      "limitations": []
    },
    {
      "input": {
        "id": "p1-tsh",
        "concept": "lab.tsh_result",
        "state": "POSITIVE",
        "value": 2.1,
        "valueAsRecorded": "2.10",
        "attribution": {"subject": "PARTNER_ONE", "reportedPartnerLabel": null},
        "provenance": {
          "origin": "LABORATORY_REPORTED",
          "sourceDescription": "Laboratory report",
          "sourceReference": null,
          "recordedAt": "2026-12-22T10:00:00Z",
          "methodOrContext": null
        },
        "unit": "mIU/L",
        "referenceRange": null,
        "classificationProvenance": null,
        "investigationLifecycle": null,
        "description": null
      },
      "mapping": {
        "status": "MAPPED",
        "graphNodeIds": ["TSH"],
        "subjectScope": "PERSON",
        "restrictions": [
          "Analyte identity only. Thyroid dysfunction is considered only as E064 requires; a normal result does not exclude thyroid disease."
        ]
      },
      "reachedEdgeIds": ["E064"],
      "rangeComparison": {
        "position": "NOT_COMPARED",
        "reason": "NO_RANGE",
        "differsFromClassification": false,
        "usedInEvaluation": false
      },
      "limitations": []
    },
    {
      "input": {
        "id": "c-duration",
        "concept": "couple.trying_duration",
        "state": "UNKNOWN",
        "value": null,
        "valueAsRecorded": null,
        "attribution": {"subject": "COUPLE", "reportedPartnerLabel": null},
        "provenance": {
          "origin": "PATIENT_REPORTED",
          "sourceDescription": "History",
          "sourceReference": null,
          "recordedAt": "2026-12-22T10:00:00Z",
          "methodOrContext": null
        },
        "unit": null,
        "referenceRange": null,
        "classificationProvenance": null,
        "investigationLifecycle": null,
        "description": null
      },
      "mapping": {
        "status": "UNMAPPED",
        "graphNodeIds": [],
        "subjectScope": "COUPLE",
        "restrictions": ["Keep couple-attributed; do not map to a diagnosis or apply an unapproved threshold."]
      },
      "reachedEdgeIds": [],
      "rangeComparison": null,
      "limitations": [
        {"code": "INPUT_UNMAPPED", "relatedIds": ["c-duration"]},
        {"code": "INFORMATION_NOT_ESTABLISHED", "relatedIds": ["c-duration"]}
      ]
    }
  ],
  "validationIssues": [
    {
      "inputId": "p1-age",
      "field": "referenceRange",
      "code": "NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED",
      "message": "No reference range was supplied; no normality or abnormality is inferred."
    },
    {
      "inputId": "p1-tsh",
      "field": "referenceRange",
      "code": "NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED",
      "message": "No reference range was supplied; no normality or abnormality is inferred."
    }
  ],
  "candidates": [
    {
      "node": {"id": "ENDOMETRIOSIS", "name": "Endometriosis"},
      "category": "GROUP_1_GRAPH_SUPPORTED_PROVISIONAL",
      "contextCategory": "NONE",
      "presentation": "ORDINARY",
      "provisional": true,
      "toConsider": false,
      "support": [
        {
          "kind": "EDGE_RESULT",
          "subject": "PARTNER_ONE",
          "edgeId": "E052",
          "logicalGroupId": null,
          "originalInputIds": ["p1-dysmenorrhea"]
        }
      ],
      "consideration": [],
      "criterion": null,
      "notFitting": [],
      "reasoning": [{"subject": "PARTNER_ONE", "traceIds": ["T1", "T4"], "logicalGroupTraceIds": []}],
      "policyRelationships": [],
      "sourceSummaries": [{"subject": "PARTNER_ONE", "passages": [{"edgeId": "E052", "evidenceIndex": 0}]}],
      "unevaluatedConnectedCauses": [],
      "limitationText": "Provisional graph-supported candidate; no diagnosis is established.",
      "limitations": [
        {"code": "PROVISIONAL_DECISION_SUPPORT_ONLY", "relatedIds": ["ENDOMETRIOSIS"]},
        {"code": "RELATIONSHIP_UNSUPPORTED", "relatedIds": ["E043"]}
      ]
    },
    {
      "node": {"id": "THYROID_DYSFUNCTION", "name": "Thyroid dysfunction"},
      "category": "GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION",
      "contextCategory": "NONE",
      "presentation": "ORDINARY",
      "provisional": true,
      "toConsider": false,
      "support": [],
      "consideration": [],
      "criterion": null,
      "notFitting": [],
      "reasoning": [{"subject": "PARTNER_ONE", "traceIds": ["T6"], "logicalGroupTraceIds": []}],
      "policyRelationships": [],
      "sourceSummaries": [],
      "unevaluatedConnectedCauses": [],
      "limitationText": "Relevant information is incomplete or conflicting; candidate remains provisional.",
      "limitations": [
        {"code": "PROVISIONAL_DECISION_SUPPORT_ONLY", "relatedIds": ["THYROID_DYSFUNCTION"]},
        {"code": "RELATIONSHIP_INDETERMINATE", "relatedIds": ["E064"]}
      ]
    },
    {
      "node": {"id": "UNEXPLAINED_INFERTILITY", "name": "Unexplained infertility"},
      "category": "GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION",
      "contextCategory": "NONE",
      "presentation": "PARALLEL_UNRESOLVED_COUPLE_CANDIDATE",
      "provisional": true,
      "toConsider": false,
      "support": [],
      "consideration": [],
      "criterion": null,
      "notFitting": [],
      "reasoning": [
        {"subject": "PARTNER_ONE", "traceIds": ["T5"], "logicalGroupTraceIds": []},
        {"subject": "PARTNER_TWO", "traceIds": ["T8"], "logicalGroupTraceIds": []}
      ],
      "policyRelationships": [
        {
          "edgeId": "E045",
          "subject": "COUPLE",
          "processingStatus": "NOT_REACHED_OR_NOT_RELEVANT",
          "traceId": null
        },
        {
          "edgeId": "E046",
          "subject": "COUPLE",
          "processingStatus": "NOT_REACHED_OR_NOT_RELEVANT",
          "traceId": null
        },
        {
          "edgeId": "E047",
          "subject": "COUPLE",
          "processingStatus": "NOT_REACHED_OR_NOT_RELEVANT",
          "traceId": null
        },
        {
          "edgeId": "E048",
          "subject": "COUPLE",
          "processingStatus": "NOT_REACHED_OR_NOT_RELEVANT",
          "traceId": null
        },
        {
          "edgeId": "E049",
          "subject": "COUPLE",
          "processingStatus": "NOT_REACHED_OR_NOT_RELEVANT",
          "traceId": null
        }
      ],
      "sourceSummaries": [],
      "unevaluatedConnectedCauses": [],
      "limitationText": "Parallel unresolved couple-level candidate; incomplete or missing E045-E049 sufficiency does not establish unexplained infertility.",
      "limitations": [
        {"code": "PROVISIONAL_DECISION_SUPPORT_ONLY", "relatedIds": ["UNEXPLAINED_INFERTILITY"]},
        {"code": "RELATIONSHIP_UNSUPPORTED", "relatedIds": ["E048"]},
        {"code": "RELATIONSHIP_UNSUPPORTED", "relatedIds": ["E049"]}
      ]
    }
  ],
  "causeCoverage": {
    "supportable": [
      {
        "subject": "PARTNER_ONE",
        "causes": [
          {"id": "PCOS", "name": "Polycystic ovary syndrome (PCOS)"},
          {"id": "FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", "name": "Functional hypothalamic amenorrhea (FHA)"},
          {"id": "HYPERPROLACTINEMIA", "name": "Hyperprolactinemia"},
          {"id": "DIMINISHED_OVARIAN_RESERVE", "name": "Diminished ovarian reserve"},
          {"id": "ENDOMETRIOSIS", "name": "Endometriosis"},
          {"id": "TUBAL_FACTOR_INFERTILITY", "name": "Tubal factor infertility"},
          {"id": "UTERINE_FACTOR_INFERTILITY", "name": "Uterine factor infertility"}
        ]
      },
      {
        "subject": "PARTNER_TWO",
        "causes": [
          {"id": "HYPERPROLACTINEMIA", "name": "Hyperprolactinemia"},
          {"id": "MALE_FACTOR_INFERTILITY", "name": "Male-factor infertility"}
        ]
      }
    ],
    "considerOnly": [
      {
        "subject": "PARTNER_ONE",
        "causes": [{"id": "THYROID_DYSFUNCTION", "name": "Thyroid dysfunction"}]
      },
      {"subject": "PARTNER_TWO", "causes": []}
    ],
    "notEvaluated": [
      {"id": "DRUG_INDUCED_HYPERPROLACTINEMIA", "name": "Drug-induced hyperprolactinemia"},
      {"id": "RENAL_FAILURE", "name": "Renal failure"},
      {"id": "PROLACTINOMA", "name": "Prolactinoma"},
      {"id": "CONGENITAL_ADRENAL_HYPERPLASIA", "name": "Congenital adrenal hyperplasia"},
      {"id": "PREMATURE_OVARIAN_INSUFFICIENCY", "name": "Premature ovarian insufficiency (POI)"}
    ]
  },
  "missingClassifications": [
    {
      "inputId": "p1-tsh",
      "subject": "PARTNER_ONE",
      "causes": [{"id": "THYROID_DYSFUNCTION", "name": "Thyroid dysfunction"}],
      "findings": [],
      "recognizedValues": ["LOW", "NORMAL", "RAISED"]
    }
  ],
  "workupWithoutRecord": [
    {"node": {"id": "OVULATION_ASSESSMENT", "name": "Ovulation assessment"}, "subject": "PARTNER_ONE"},
    {"node": {"id": "TUBAL_PATENCY_ASSESSMENT", "name": "Tubal patency assessment"}, "subject": "PARTNER_ONE"}
  ],
  "guidelineNotes": [],
  "investigations": [
    {
      "node": {"id": "PELVIC_ULTRASOUND", "name": "Pelvic ultrasound"},
      "subject": "PARTNER_ONE",
      "targets": [
        {
          "targetNodeId": "ENDOMETRIOSIS",
          "edgeId": "E043",
          "status": "OUTSTANDING",
          "reasons": ["NOT_PERFORMED"],
          "missingInputKeys": [],
          "withheld": null,
          "relevance": [{"rule": "OPEN_CAUSE", "edgeIds": ["E052"]}]
        }
      ],
      "records": [{"inputId": "p1-ultrasound", "limitations": []}],
      "relatedResults": [],
      "limitations": [{"code": "NOT_AN_INSTRUCTION_TO_ORDER", "relatedIds": ["PELVIC_ULTRASOUND"]}]
    }
  ],
  "investigationRecordConflicts": [],
  "coverage": {
    "unresolvedTargets": [
      {
        "node": {"id": "ENDOMETRIOSIS", "name": "Endometriosis"},
        "subject": "PARTNER_ONE",
        "bases": ["GROUP_1_CANDIDATE"],
        "discoverable": true,
        "upstreamInputIds": ["p1-dysmenorrhea"],
        "upstreamEdgeIds": ["E052"]
      },
      {
        "node": {"id": "THYROID_DYSFUNCTION", "name": "Thyroid dysfunction"},
        "subject": "PARTNER_ONE",
        "bases": ["INDETERMINATE_RELATIONSHIP", "GROUP_2_CANDIDATE"],
        "discoverable": true,
        "upstreamInputIds": ["p1-tsh"],
        "upstreamEdgeIds": ["E064"]
      }
    ],
    "alternatives": [
      {
        "investigationIds": ["PELVIC_ULTRASOUND"],
        "coveredTargetIds": ["ENDOMETRIOSIS"],
        "coveringEdges": [{"edgeId": "E043", "subject": "PARTNER_ONE"}],
        "tied": false
      }
    ],
    "limitations": [{"code": "GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY", "relatedIds": []}]
  },
  "relationships": {
    "reached": [
      {
        "traceId": "T1",
        "edgeId": "E052",
        "subject": "PARTNER_ONE",
        "processingStatus": "EVALUATED",
        "outcome": "SATISFIED",
        "conditionOutcome": "SATISFIED",
        "eligibilityDisposition": "ELIGIBLE_PERSON",
        "originalInputIds": ["p1-dysmenorrhea"],
        "contributingInputIds": ["p1-dysmenorrhea"],
        "excludedInputIds": [],
        "inputApplicability": [{"inputId": "p1-dysmenorrhea", "disposition": "ELIGIBLE"}],
        "availability": "DIRECT_MAPPING",
        "nodePath": ["DYSMENORRHEA"],
        "edgePath": [],
        "upstreamTraceId": null,
        "derivedConceptId": null,
        "explanation": "Outcome reflects only the approved structured edge condition; it does not establish the target diagnosis.",
        "limitations": []
      },
      {
        "traceId": "T4",
        "edgeId": "E043",
        "subject": "PARTNER_ONE",
        "processingStatus": "RELEVANT_BUT_UNRESOLVED",
        "outcome": "UNSUPPORTED",
        "conditionOutcome": null,
        "eligibilityDisposition": "ELIGIBLE_PERSON",
        "originalInputIds": ["p1-ultrasound"],
        "contributingInputIds": [],
        "excludedInputIds": ["p1-ultrasound"],
        "inputApplicability": [{"inputId": "p1-ultrasound", "disposition": "ELIGIBLE"}],
        "availability": "DIRECT_MAPPING",
        "nodePath": ["PELVIC_ULTRASOUND"],
        "edgePath": [],
        "upstreamTraceId": null,
        "derivedConceptId": null,
        "explanation": "Investigation identity is retained as context, not as a result.",
        "limitations": [{"code": "RELATIONSHIP_UNSUPPORTED", "relatedIds": ["E043"]}]
      },
      {
        "traceId": "T5",
        "edgeId": "E048",
        "subject": "PARTNER_ONE",
        "processingStatus": "RELEVANT_BUT_UNRESOLVED",
        "outcome": "UNSUPPORTED",
        "conditionOutcome": null,
        "eligibilityDisposition": "ELIGIBLE_COUPLE",
        "originalInputIds": ["p1-ultrasound"],
        "contributingInputIds": [],
        "excludedInputIds": ["p1-ultrasound"],
        "inputApplicability": [{"inputId": "p1-ultrasound", "disposition": "NOT_EVALUABLE"}],
        "availability": "DIRECT_MAPPING",
        "nodePath": ["PELVIC_ULTRASOUND"],
        "edgePath": [],
        "upstreamTraceId": null,
        "derivedConceptId": null,
        "explanation": "Evaluated subject does not match the policy evaluation scope.",
        "limitations": [{"code": "RELATIONSHIP_UNSUPPORTED", "relatedIds": ["E048"]}]
      },
      {
        "traceId": "T6",
        "edgeId": "E064",
        "subject": "PARTNER_ONE",
        "processingStatus": "EVALUATED",
        "outcome": "INDETERMINATE",
        "conditionOutcome": "INDETERMINATE",
        "eligibilityDisposition": "ELIGIBLE_PERSON",
        "originalInputIds": ["p1-tsh"],
        "contributingInputIds": ["p1-tsh"],
        "excludedInputIds": [],
        "inputApplicability": [{"inputId": "p1-tsh", "disposition": "ELIGIBLE"}],
        "availability": "DIRECT_MAPPING",
        "nodePath": ["TSH"],
        "edgePath": [],
        "upstreamTraceId": null,
        "derivedConceptId": null,
        "explanation": "Outcome reflects only the approved structured edge condition; it does not establish the target diagnosis.",
        "limitations": [{"code": "RELATIONSHIP_INDETERMINATE", "relatedIds": ["E064"]}]
      },
      {
        "traceId": "T8",
        "edgeId": "E049",
        "subject": "PARTNER_TWO",
        "processingStatus": "RELEVANT_BUT_UNRESOLVED",
        "outcome": "UNSUPPORTED",
        "conditionOutcome": null,
        "eligibilityDisposition": "ELIGIBLE_COUPLE",
        "originalInputIds": ["p2-semen-analysis"],
        "contributingInputIds": [],
        "excludedInputIds": ["p2-semen-analysis"],
        "inputApplicability": [{"inputId": "p2-semen-analysis", "disposition": "NOT_EVALUABLE"}],
        "availability": "DIRECT_MAPPING",
        "nodePath": ["SEMEN_ANALYSIS"],
        "edgePath": [],
        "upstreamTraceId": null,
        "derivedConceptId": null,
        "explanation": "Evaluated subject does not match the policy evaluation scope.",
        "limitations": [{"code": "RELATIONSHIP_UNSUPPORTED", "relatedIds": ["E049"]}]
      }
    ],
    "notReached": [
      {"subject": "PARTNER_ONE", "edgeIds": ["E001", "E002", "E003"]},
      {"subject": "PARTNER_TWO", "edgeIds": ["E001", "E002", "E003"]},
      {"subject": "COUPLE", "edgeIds": ["E001", "E002", "E003"]}
    ]
  },
  "logicalGroups": [],
  "cycleBoundaries": [],
  "graphEdges": [
    {
      "id": "E052",
      "type": "supports",
      "source": {"id": "DYSMENORRHEA", "name": "Dysmenorrhea"},
      "target": {"id": "ENDOMETRIOSIS", "name": "Endometriosis"},
      "description": "Raises consideration of endometriosis only; symptom-based prediction is weak and incomplete, and the symptom does not confirm the condition. Reasoning contribution: Represents symptom-level clinical relevance while preserving diagnostic uncertainty.",
      "shortDescription": "Raises consideration of endometriosis only; symptom-based prediction is weak and incomplete, and the symptom does not confirm the condition.",
      "evidence": [
        {
          "sourceId": "SRC-008",
          "document": "ESHRE guideline: Endometriosis",
          "year": 2022,
          "sourceVersion": "2022 ESHRE guideline",
          "locator": "PDF p. 9, printed p. 9; Chapter I, Recommendation 1; qualification at PDF p. 22, printed p. 22",
          "passageSummary": "Dysmenorrhea is a symptom for which clinicians should consider endometriosis; the evidence discussion cautions that symptoms alone have weak/incomplete predictive value.",
          "status": "VERIFIED",
          "doi": null,
          "pmid": null,
          "url": "https://www.eshre.eu/Guideline/Endometriosis",
          "registry": {
            "title": "ESHRE guideline: Endometriosis",
            "sourceVersion": "2022 ESHRE guideline",
            "publicationYear": 2022,
            "url": "https://www.eshre.eu/Guideline/Endometriosis",
            "doi": null,
            "availability": "AVAILABLE",
            "recordedStatus": "AVAILABLE_LOCALLY",
            "locationRecorded": true,
            "missingFields": []
          },
          "limitations": []
        }
      ]
    }
  ]
}
```

### 11.3 Several validation errors

`p2-semen-analysis` repeats an identifier used by partner one, names the wrong subject, and is recorded as not performed with an available result but no value.

```json
{
  "code": "VALIDATION_FAILED",
  "message": "The request contains invalid or contradictory data.",
  "errors": [
    {
      "code": "DUPLICATE_INPUT_ID",
      "path": "/partnerTwo/inputs/0/id",
      "inputId": "p2-semen-analysis",
      "rule": null,
      "message": "Input identifier is already used in this case."
    },
    {
      "code": "SUBJECT_ATTRIBUTION_MISMATCH",
      "path": "/partnerTwo/inputs/0/attribution/subject",
      "inputId": "p2-semen-analysis",
      "rule": null,
      "message": "Subject does not match the container of the record."
    },
    {
      "code": "CONTRADICTORY_INVESTIGATION_LIFECYCLE",
      "path": "/partnerTwo/inputs/0/investigationLifecycle",
      "inputId": "p2-semen-analysis",
      "rule": "L1",
      "message": "NOT_PERFORMED conflicts with the result availability."
    },
    {
      "code": "CONTRADICTORY_INVESTIGATION_LIFECYCLE",
      "path": "/partnerTwo/inputs/0/investigationLifecycle",
      "inputId": "p2-semen-analysis",
      "rule": "L4",
      "message": "AVAILABLE requires a value."
    }
  ]
}
```

### 11.4 Unavailable report with a result value

This record is invalid because the report is said to be inaccessible while its content is supplied (rule L10):

```json
{
  "id": "p1-ultrasound",
  "concept": "investigation.pelvic_ultrasound",
  "state": "UNKNOWN",
  "value": {
    "text": "Report text"
  },
  "attribution": {
    "subject": "PARTNER_ONE"
  },
  "provenance": {
    "origin": "IMAGING_REPORTED"
  },
  "investigationLifecycle": {
    "applicability": "APPLICABLE",
    "performance": "PERFORMED",
    "resultAvailability": "REPORT_UNAVAILABLE"
  }
}
```

Response, `400`:

```json
{
  "code": "VALIDATION_FAILED",
  "message": "The request contains invalid or contradictory data.",
  "errors": [
    {
      "code": "CONTRADICTORY_INVESTIGATION_LIFECYCLE",
      "path": "/partnerOne/inputs/0/investigationLifecycle",
      "inputId": "p1-ultrasound",
      "rule": "L10",
      "message": "A value conflicts with the result availability."
    }
  ]
}
```

### 11.5 Decimal comma, reference range and free-text timing

The numbers and units are illustrative and have no clinical meaning here. This record is valid. `value` is evaluated, and every other property is returned unchanged:

```json
{
  "id": "p1-tsh",
  "concept": "lab.tsh_result",
  "state": "POSITIVE",
  "value": 5.2,
  "valueAsRecorded": "5,20",
  "unit": "mIU/L",
  "referenceRange": {
    "low": 0.4,
    "high": 4.0,
    "unit": "µIU/mL",
    "text": "0,40 - 4,00 µIU/mL"
  },
  "attribution": {
    "subject": "PARTNER_ONE"
  },
  "provenance": {
    "origin": "LABORATORY_REPORTED",
    "methodOrContext": "Collected 12 March, cycle day 3"
  }
}
```

The two unit texts differ, so the `200` response includes this entry in `validationIssues`. It makes no statement about equivalence or about the value and its limits:

```json
{
  "inputId": "p1-tsh",
  "field": "referenceRange.unit",
  "code": "REFERENCE_RANGE_UNIT_DIFFERS",
  "message": "The unit texts of the value and the reference range differ; their equivalence was not determined."
}
```

With `"valueAsRecorded": "5,21"`, the response is `400`:

```json
{
  "code": "VALIDATION_FAILED",
  "message": "The request contains invalid or contradictory data.",
  "errors": [
    {
      "code": "VALUE_AS_RECORDED_MISMATCH",
      "path": "/partnerOne/inputs/0/valueAsRecorded",
      "inputId": "p1-tsh",
      "rule": null,
      "message": "valueAsRecorded and value are different quantities."
    }
  ]
}
```

### 11.6 Further examples (approved 2026-12-24)

These examples were produced by the backend on 2026-12-26 and show only the parts named. Tests compare them with the real response.

#### 11.6.1 One investigation, two questions

Partner one is 30 years old. Dysmenorrhea is present, testosterone is recorded as raised, there is a uterine report, and one pelvic ultrasound was performed. Two questions linked to it are open. A third question, PCOS, is open but has no approved link. The ultrasound record and the related uterine report are listed once, and each question has its own status:

```json
{
  "investigations": [
    {
      "node": {"id": "PELVIC_ULTRASOUND", "name": "Pelvic ultrasound"},
      "subject": "PARTNER_ONE",
      "targets": [
        {
          "targetNodeId": "POLYCYSTIC_OVARIAN_MORPHOLOGY",
          "edgeId": "E019",
          "status": "PERFORMED",
          "reasons": [],
          "missingInputKeys": [],
          "withheld": null,
          "relevance": [{"rule": "OPEN_CAUSE", "edgeIds": ["E015"]}]
        },
        {
          "targetNodeId": "ENDOMETRIOSIS",
          "edgeId": "E043",
          "status": "PERFORMED",
          "reasons": [],
          "missingInputKeys": [],
          "withheld": null,
          "relevance": [{"rule": "OPEN_CAUSE", "edgeIds": ["E052"]}]
        }
      ],
      "records": [
        {
          "inputId": "p1-ultrasound",
          "limitations": [{"code": "RESULT_INTERPRETATION_NOT_APPROVED", "relatedIds": ["p1-ultrasound"]}]
        }
      ],
      "relatedResults": [{"inputId": "p1-uterine-report", "edgeId": "E040"}],
      "limitations": []
    }
  ],
  "coverage": {
    "unresolvedTargets": [
      {"node": {"id": "ENDOMETRIOSIS", "name": "Endometriosis"}, "subject": "PARTNER_ONE", "discoverable": true},
      {
        "node": {"id": "PCOS", "name": "Polycystic ovary syndrome (PCOS)"},
        "subject": "PARTNER_ONE",
        "discoverable": false
      },
      {
        "node": {"id": "POLYCYSTIC_OVARIAN_MORPHOLOGY", "name": "Polycystic ovarian morphology (PCOM)"},
        "subject": "PARTNER_ONE",
        "discoverable": true
      }
    ]
  }
}
```

- `PERFORMED` on both targets does not say that either question was assessed.
- The two statuses are equal because Version 1 has no input that distinguishes the questions (Next-Step Prioritization Sections 3.1 and 5.1). They stay separate values, and a client shall not rely on their being equal.
- PCOS is Not evaluable. It has `discoverable: false` and appears in no investigation entry.
- The uterine report is related to the ultrasound (E040). It is only context: E040 opens no question, and the report answers neither question.
- For length, the other investigations and open questions, `bases`, `upstreamInputIds`, `upstreamEdgeIds` and the other coverage properties are omitted.

#### 11.6.2 Related result and a record without an open question

It continues the case of Section 11.2 and adds two records for partner one: `p1-pcom`, a report of polycystic ovarian morphology, and `p1-tubal`, a tubal patency assessment with the classification `OPEN`. The report about the ovaries is listed as a related result, but it does not answer the question of endometriosis, so the ultrasound stays `OUTSTANDING`. The androgen assessment, which the report also makes relevant, is omitted here. The tubal assessment has no open target, so it has no entry. Semen analysis has no open target, because the trying duration is recorded as unknown.

```json
{
  "investigations": [
    {
      "node": {"id": "PELVIC_ULTRASOUND", "name": "Pelvic ultrasound"},
      "subject": "PARTNER_ONE",
      "targets": [
        {
          "targetNodeId": "ENDOMETRIOSIS",
          "edgeId": "E043",
          "status": "OUTSTANDING",
          "reasons": ["NOT_PERFORMED"],
          "missingInputKeys": [],
          "withheld": null,
          "relevance": [{"rule": "OPEN_CAUSE", "edgeIds": ["E052"]}]
        }
      ],
      "records": [{"inputId": "p1-ultrasound", "limitations": []}],
      "relatedResults": [{"inputId": "p1-pcom", "edgeId": "E019"}],
      "limitations": [{"code": "NOT_AN_INSTRUCTION_TO_ORDER", "relatedIds": ["PELVIC_ULTRASOUND"]}]
    }
  ],
  "investigationRecordConflicts": []
}
```

#### 11.6.3 Candidate properties

In the case of Section 11.6.1, PCOS is a cause to consider: one of the two required features is present, and nothing supports it yet. Some of its properties are:

```json
{
  "toConsider": true,
  "support": [],
  "consideration": [],
  "criterion": {
    "groupId": "LG006",
    "requiredCount": 2,
    "present": ["LG001"],
    "absent": [],
    "open": ["E016", "E017"],
    "cannotCount": [],
    "notCounted": [],
    "ageGroup": "ADULT",
    "ageInputIds": ["p1-age"],
    "adultMinimumAge": 18
  },
  "notFitting": [],
  "sourceSummaries": [],
  "unevaluatedConnectedCauses": []
}
```

#### 11.6.4 Withheld investigation

In the prepared request of vignette 2, FSH (`r7`) and estradiol (`r8`) are recorded as low. The target of the androgen assessment is:

```json
{
  "targetNodeId": "BIOCHEMICAL_HYPERANDROGENISM",
  "edgeId": "E018",
  "status": "WITHHELD",
  "reasons": [],
  "missingInputKeys": [],
  "withheld": {
    "reason": "FSH or estradiol is recorded as low. The source asks for this evaluation when FSH and estradiol are normal.",
    "inputIds": ["r7", "r8"],
    "sourceReference": "SRC-003",
    "locator": "PDF p. 4, printed p. 1030"
  },
  "relevance": [{"rule": "OPEN_CAUSE", "edgeIds": ["E016"]}]
}
```

#### 11.6.5 Range comparison

TSH of partner one, recorded as `{"reportedDetails": "5,20", "reportedValue": 5.2}` with the unit `mIU/L`, the range 0.4 to 4.0 `mIU/L` and no classification. The entry in `inputs` has this `rangeComparison`, and the returned `input` stays as it was sent:

```json
{"position": "ABOVE", "reason": null, "differsFromClassification": false, "usedInEvaluation": true}
```

## 12. Acceptance criteria

The implementation satisfies this contract when tests demonstrate that:

1. A complete case with both partners, couple and unresolved inputs returns `200` with every section of 7.1. **API-001, API-011, API-013**
2. `caseId` is returned unchanged; a missing or blank one returns `400`. No operation accepts it for lookup. **API-003, API-012**
3. Changing one finding and resubmitting the whole case changes the result, and the earlier request has no effect on it. Repeating a request returns an equal assessment. **API-001, API-002, API-004**
4. Each of the six states is accepted and echoed unchanged, and no state is supplied for an absent record. **API-007, API-015**
5. The JSON number `5.20` is returned as `5.20`, with its unit, reference range and provenance unchanged. **API-010**
6. A numeric value without a unit or range returns `200` with the matching validation issues. **API-017**
7. A duplicate `id` returns `400` with the correct path when it is repeated within one container, across the two partners, and across partner, couple and unresolved inputs. **API-021, API-036**
8. Each attribution mismatch, and a partner label on a couple input, returns `400`; nothing is reattributed. **API-016**
9. Every combination in the 5.7.3 matrix is tested: the 288 valid ones are accepted, and the 1,632 invalid ones return `400` with every violated rule. Each rule is also tested for a mapped, an unmapped and an out-of-catalog concept. **API-018, API-054**
10. Several errors in one stage are returned together, and nothing is evaluated. **API-021, API-022**
11. Unknown and duplicate properties are rejected. Explicit `null` behaves like omission. **API-007, API-008**
12. Unmapped and out-of-catalog inputs return `200` and appear with their mapping status and limitation. **API-025**
13. `INDETERMINATE`, `NOT_EVALUABLE` and `UNSUPPORTED` results return `200` with an empty error channel. **API-023, API-038**
14. For each subject, `reached` and `notReached` together contain all edges of the loaded graph (57 with graph 2.2.0, 59 with 3.0.0) without overlap, and unreached, unresolved, unsupported and evaluated relationships are distinguishable. **API-030, API-031**
15. Every `traceId`, `logicalGroupTraceId`, input identifier and edge identifier used in the response resolves within it, and every referenced edge carries its evidence. **API-024, API-033**
16. A case with only the age of partner one returns `200` with no candidates; unexplained infertility appears only under API-027. **API-013, API-027**
17. Equally small coverage alternatives are all returned as tied, and no score, rank or probability property exists. **API-026, API-029**
18. A relevant investigation without a record is `OUTSTANDING` with `NO_RECORD`. One recorded as not performed is `OUTSTANDING` when it is relevant, unless a related result answers its question. **API-020, API-055, API-064**
19. Error responses, including a forced `500` and malformed JSON, contain no stack trace, class name, file path or submitted value, also with development tooling active. **API-037, API-043**
20. Log output captured during successful, invalid and failing requests contains no submitted value, free text or identifier. **API-042**
21. The server listens on loopback by default, and no database, file or session holds case data after a request. **API-039, API-041**
22. Preflight succeeds for the configured origin and fails for any other. A wildcard origin prevents startup. **API-046**
23. A timestamp without a time or offset returns `400`; one with an offset is returned as the same instant in UTC. **API-009**
24. Every assessment, including a case with only the age, carries the three assessment-level limitation codes, and an evidence limitation leaves outcomes and categories unchanged. **API-034, API-035**
25. No outbound network connection is made while evaluating a request. **API-040**
26. Review of the implemented request and response confirms exact enumeration names; no extra application operation; no name, contact, account or credential field; no property or text presenting priority, urgency, or a count of related traces as support. **API-005, API-006, API-014, API-028, API-032, API-044, API-045**
27. The record in 5.7.1 returns `200`. Without `applicability`, or without `investigationLifecycle`, it returns `400` with rule L8. A `NOT_APPLICABLE` symptom without a lifecycle returns `200`. **API-019**
28. `5.2` with `"5.20"` and with `"5,20"` is accepted, and the text is returned unchanged. `"5.21"`, `"5,21"`, `"5.20 mIU/L"`, and `valueAsRecorded` without a numeric `value` each return `400`. When it is omitted, `null` is returned. **API-049, API-050, API-052**
29. Two cases that differ only in `valueAsRecorded` (`"5.2"` and `"5.20"`) give assessments that differ only in that echoed text. **API-051**
30. Free-text timing is returned unchanged, and changing it or a timestamp changes no outcome, candidate, suggestion or coverage. An existing limitation that reports a missing performance time may change. **API-047, API-048**
31. A numeric value with an absent or blank unit, or without a range, is reported. No validation issue contains an in-range, low, high, equivalent-unit or incompatible-unit statement. A position relative to the entered range is returned only in `rangeComparison`. **API-017, API-053**
32. `0,125` with `0.125` is accepted. `1,234` is rejected with both `1.234` and `1234`, and `1,234.5`, `1.234,5` and `1 234` are rejected. **API-049, API-056**
33. A range with any subset of `low`, `high`, `unit` and `text` is returned unchanged with nothing added. A non-numeric limit or an unknown property returns `400`. `low` above `high` is accepted. **API-008, API-057**
34. A numeric value whose range is `{}` or contains only `unit` is reported as having no range; a range with only `text` is not. **API-058**
35. Different unit texts produce `REFERENCE_RANGE_UNIT_DIFFERS` with status `200`, and evaluation results equal those of the same case without a range, because the value is not compared (Section 16.1). Identical texts, or a missing unit on either side, do not produce it. **API-059**
36. `performance: UNKNOWN` with omitted `resultAvailability` returns `200` with `resultAvailability: null`, and nothing in the response reports the result as negative or the report as unavailable. The same record with `UNKNOWN` availability returns `400` with rule L9. **API-018, API-060**
37. A label that matches the role of its container is accepted. One that contradicts it returns `400` with `PARTNER_LABEL_ROLE_MISMATCH`. **API-061**
38. The seven vignettes sent with both partners exchanged, and with an age added for partner one, return no condition or suggestion for the wrong partner, and every record is returned unchanged. **API-014**
39. For all 288 valid single records, with and without a related result, `status` and `reasons` match an independently written table, and every input is returned unchanged. **API-064, API-065**
40. Record order, duplicates and dates change no `status`, `reasons` or conflict. **API-064, API-067**
41. Contradictory records of an investigation without an open target give an entry in `investigationRecordConflicts` and no entry in `investigations`. The response is `200`. **API-067**
42. An AMH result is listed in `relatedResults` of the ovarian reserve assessment for the same partner only, with `RESULT_RECORDED`, and no record is created. **API-064, API-066**
43. No `alternatives` entry contains an investigation that is not `OUTSTANDING` for the partner concerned. **API-029, API-064**
44. `causeCoverage` is identical for a case with only the age and all seven vignettes. It names seven causes for `PARTNER_ONE`, two for `PARTNER_TWO`, Thyroid dysfunction as `considerOnly` for `PARTNER_ONE` and five in `notEvaluated`, including Premature ovarian insufficiency (POI). Every list is in graph order. **API-063**
45. Every `evidenceIndex` resolves within the response, and `shortDescription` ends before the marker for each supporting relationship while `description` stays complete. **API-062, API-068**
46. A request with `questionScope` is rejected with `UNKNOWN_PROPERTY` until that input is approved. **API-008**
47. With two open questions for one investigation, the entry has two targets with their own `status` and `reasons`, and each record and related result appears once. **API-070**
48. Each entry with `discoverable: true` and a relevance rule that applies has at least one target in `investigations` for the same partner. Each entry with `discoverable: false` has none. A question that is not open appears in neither. An invalid mapping catalog prevents startup, and a forced failure returns `500` without an assessment. **API-071**
49. A case without an age of partner one, with an age only for partner two, the couple or `unresolvedInputs`, or with an age that is Unknown, text, 0, negative or in months returns `400` with `AGE_REQUIRED` and no assessment. Two ages of partner one return `AGE_NOT_UNIQUE`. All seven vignettes are accepted unchanged, although none has an age of partner two. **API-077**
50. `reportedValue` 5.20 with `reportedDetails` "5.2" or "5,20" is accepted, and both are returned unchanged. With "5.21" the request returns `400` with `REPORTED_VALUE_MISMATCH`. A text that is no unambiguous number, such as "<0.5" or "1,234", returns `400` (Section 17). **API-074**
51. `rangeComparison` appears beside `input` for every laboratory result and only there. A recorded classification stays the basis of the evaluation when it differs from the position. **API-073**
52. Every part of Section 16.2 is returned for a case in which it applies, and is `null` or `[]` otherwise. Without these parts, the assessment is the same. **API-011, API-075, API-076**

## 13. Traceability

| Section | Governing source |
|---|---|
| 2, 3 | Implementation plan Sections 3, 4, 9 and 10; `REQ-014`, `REQ-028`; `PCC-012`; `RER-022` |
| 4 | Clinical Input Model Sections 6 and 8; `CIN-011`, `CIN-014` |
| 5.1 `caseId` | Patient and Couple Case Model Section 3; `PCC-015`, `PCC-016`; owner decision 2026-12-23 |
| 5.1 `evaluationContext`, 5.2 | Patient and Couple Case Model Sections 7 and 8; Clinical Input Model Sections 5–7; `PCC-010`, `PCC-011`; `CIN-001`, `CIN-002` |
| 5.1 partners, 5.4 | `REQ-003`; `PCC-002`–`PCC-009`; `CIN-003`; owner decision 2026-12-23 (rejection) |
| 5.3 | `REQ-004`, `REQ-005`; `CIN-004`–`CIN-006`; Constitution Article IV |
| 5.5 | `CIN-013`, `CIN-016`; Clinical Input Model Sections 6.3 and 7; Next-Step Prioritization Section 5, `NSP-009` (no timing or validity rules) |
| 5.6 | `REQ-006` (accepting values, units and ranges; interpretation is not met, see Section 14); `CIN-010`, `CIN-012`, `CIN-014`, `CIN-017`, `CIN-019`, `CIN-020`; plan Section 9 (laboratory DTO) |
| 5.6.1 | `CIN-011`; owner decisions 2026-12-23 |
| 5.6.2 | `CIN-010`, `CIN-012`; `CIN-015`, met in part (see Section 14); Clinical Input Model Sections 6.2 and 8; owner decisions 2026-12-23 |
| 5.7 | Clinical Input Model Section 13.1; Next-Step Prioritization Section 4; `NSP-001`, `NSP-003`, `NSP-004`, `NSP-006`, `NSP-021`; TASK-016 acceptance and TASK-017 review decisions |
| 6, 9 | Plan Section 9; `CIN-009`, `CIN-014`, `CIN-016`, `CIN-017`; `RER-023`, `RER-024`; owner decision 2026-12-23 |
| 7.2, 7.3 | `CIN-009`, `CIN-015`, met in part (see Section 14); `RER-005`, `RER-023` |
| 7.4, 7.4.1 | Differential Ranking Section 14; Explainability and Clinical Safety Sections 3.6 to 3.8; `REQ-009`, `REQ-010`, `REQ-015`–`REQ-017`; DR-031 |
| 7.5, 7.6 | Next-Step Prioritization Sections 3.1, 3.2, 5.1 and 7 and "TASK-015 coverage limits"; Clinical Input Model Sections 13.2 and 13.3; `REQ-012`; `NSP-005`, `NSP-010`, `NSP-012`–`NSP-016`, `NSP-021`–`NSP-025`, `NSP-032`–`NSP-036` |
| 7.7, 7.8 | Graph Evaluation Semantics; `RER-010`, `RER-026`, `RER-034` |
| 7.9 | `REQ-013`; Explainability and Clinical Safety (evidence limitations) |
| 8 | Explainability and Clinical Safety Sections 14–15; `RER-027` |
| 10 | Plan Sections 9, 10 and 13; `REQ-028`; `CIN-018`; `PCC-006`; Constitution Article VI |

### 13.1 TASK-031 requirements

| Requirement (plan Sections 9, 10 and 13) | Contract location |
|---|---|
| Do not log clinical values or free text | API-042 |
| No external HTTP calls for medical reasoning; no transmission of case data | API-040 |
| Local CORS only for the approved origin | API-046, Section 10.1 |
| Validate payloads; fail safely on unknown mappings | Section 6, API-018, API-025 |
| Process case data for the current request only; no store | API-001, API-003, API-041 |
| Do not expose source or graph internals beyond the result | API-037, `locationRecorded` in 7.9 |
| No stack traces or internal logs in responses | API-037, API-043 |
| No authentication or accounts without approval | API-045 |
| Local application boundary | API-039 |

Three plan Section 13 obligations are outside the API: file handling for exported reports (TASK-026 to TASK-028), the visible statement that the tool supports the doctor's judgment (TASK-019), and any encryption, access control or retention, which requires a separately approved specification.

## 14. Approved V1 limitations

The Project Owner approved this contract with the following limitations on 2026-12-23. Full compliance with `CIN-015` and `REQ-006` shall not be claimed while they remain.

| Requirement | Met in V1 | Not met in V1 | Needed to close it |
|---|---|---|---|
| `CIN-015` | Missing units and ranges are reported for numeric values. Differing unit texts are reported. Nothing is guessed or converted. | Whether units are equivalent or incompatible is not determined. Non-numeric values, a range without `unit`, and units inside `text` are not checked. | An approved unit vocabulary, and rules for which inputs need a unit. |
| `REQ-006` | Value, unit and range are accepted and returned as reported. | The backend returns the position relative to the entered range (Section 16.1). The frontend does not show it yet. | Presentation in the frontend (TASK-066). |

Other limitations:

- Dates and cycle day are free text and are not used for temporal reasoning (API-047, API-048).
- Original text with an ambiguous comma cannot be kept in `valueAsRecorded` (API-056).
- `UNKNOWN` performance with `UNKNOWN` availability cannot be recorded explicitly (rule L9).
- An investigation outside the mapping catalog that has no lifecycle cannot be recognized as an investigation (Section 5.7.1).
- Backend text returned by the API is not approved doctor-facing wording (Section 8.2).
- The API cannot state which question a performed investigation addressed (Section 7.5.1).

Closing any of these requires a separate approval. This contract amends no approved specification.

## 15. Amendment of 2026-12-24: differences and compatibility

| Part | Before | After |
|---|---|---|
| `investigations` | Only investigations with a record whose applicability is `APPLICABLE` or `UNKNOWN` | Every linked investigation, also without a record |
| Target | `targetNodeId`, `edgeId`, `records` | `targetNodeId`, `edgeId`, `status`, `reasons` |
| Records of an investigation | On each target, with `classification`, `explanation`, `limitations` | Once per investigation, with `inputId` and `limitations` |
| `classification` and its three values | Returned | Removed |
| `relatedResults`, `investigationRecordConflicts`, `causeCoverage` | — | New |
| Candidate | — | New: `sourceSummaries`, `unevaluatedConnectedCauses` |
| Graph edge | — | New: `shortDescription` |
| `alternatives` | From applicable, unperformed records | From `OUTSTANDING` investigations |
| Contradictory semen analysis records | Can close the question without a notice | The question stays open as `RECORD_UNCLEAR`, and the conflict is returned |

The request, its validation, the error format and all evaluation results are unchanged.

**This is a breaking change.** The contract has one operation and no version in its path or body, and API-005 stays. The frontend is the only client, and the desktop package ships both parts together. Backend, frontend, stored test responses and reports therefore change in one step. The same step replaces the earlier example of Section 11.2 and updates the test that reads it. No parallel format is offered.

The approval state of each part, and the version of the investigation catalog, are in the [common amendment record](../02-reasoning-engine/next-step-prioritization.md#16-amendment-of-2026-12-24-investigation-status-and-result-presentation).

## 16. Amendment of 2026-12-26: new response parts and differences

The [amendment record](../02-reasoning-engine/reference-range-and-next-step-amendment.md) defines the rules. This section defines how they are returned.

### 16.1 Range comparison

Each entry of `inputs` (Section 7.2) for a laboratory result gains `rangeComparison`:

| Property | Content |
|---|---|
| `position` | `BELOW`, `WITHIN`, `ABOVE`, `NOT_ABOVE_UPPER`, `NOT_BELOW_LOWER` or `NOT_COMPARED` |
| `reason` | For `NOT_COMPARED`: `NO_RANGE`, `NO_UNIT`, `UNITS_DIFFER`, `NOT_A_SINGLE_NUMBER`, `LIMITS_REVERSED`, `NOT_POSITIVE`. Otherwise `null` |
| `differsFromClassification` | `true` if the recorded classification and the position differ |
| `usedInEvaluation` | `true` if a condition used the comparison because no classification was recorded |

- **API-073** `rangeComparison` shall never be written into `input`, and shall never be returned as a classification.
- **API-074** If `reportedValue` is supplied, `reportedDetails` shall keep the original text. If both are numbers and differ, the request shall be rejected. Since Section 17, `reportedDetails` is always a number under the rules of Section 5.6.1.

### 16.2 Other parts

| Part | Content |
|---|---|
| Target: `withheld` | For `WITHHELD`: `reason`, `inputIds`, `sourceReference`, `locator`. Otherwise `null` |
| Target: `missingInputKeys` | For `PARTIAL_RELATED_RESULT`: the inputs without a record |
| Candidate: `criterion` | For a cause with an `AT_LEAST` group: `groupId`, `requiredCount`, the present, absent, open and cannot-count members, `notCounted` for members that do not count at the recorded age, and `ageGroup`: `ADULT`, `ADOLESCENT` or `NOT_ESTABLISHED`, with `ageInputIds` and `adultMinimumAge`. For a group without an age rule, `ageGroup` is `null`. `requiredCount` is the number for this age group. Otherwise `null` |
| Candidate: `consideration` | Satisfied relationships marked `CONSIDERATION_ONLY`, in the form of `support`. They are not repeated in `support` |
| Candidate: `notFitting` | Recorded results that do not meet the condition of a relationship to this cause: `edgeId`, `inputIds` |
| `missingClassifications` | `inputId`, `subject`, the affected `causes` and `findings`, and `recognizedValues` |
| `workupWithoutRecord` | The investigations of the basic work-up without a record, in graph order, each with `node` and `subject` |
| `guidelineNotes` | The identifiers `G1` to `G4` that apply, each with its `subject` and `sourceReferences`, the identifiers of its registered sources |

- **API-075** These parts are information. They shall not change a candidate, its group, a status or a suggestion.
- **API-076** The backend decides when a part applies. The client shall not derive it.

### 16.3 Differences

| Part | Before | After |
|---|---|---|
| Statuses | `APPLICABILITY_QUESTION`; `RECORD_UNCLEAR` also for unknown performance and related results | Withdrawn; `RECORD_UNCLEAR` only for contradictions; new `RESULT_RECORDED` and `WITHHELD` |
| Suggestion | Needs a record "applicable and not performed" | Needs relevance; a missing or unknown record does not hide it |
| Logical group | `OR` with edge members | Also `AT_LEAST` and groups as members |
| Request | — | Optional `reportedValue`, and classifications for four more inputs. **The age of partner one is required** (API-077), so an earlier request without it is rejected. |

The response change is breaking. As in Section 15, backend, frontend, stored responses and reports change together.

## 17. Amendment of 2026-12-26: guided input

**Approved by the Project Owner.** The [guided-input amendment](../01-domain/guided-input-amendment.md) holds the rules, limits, units and error codes (Sections 4 to 7). They govern where Sections 5, 6, 11, 12 and 14 differ.

| Part | Before | After |
|---|---|---|
| Input properties | — | Optional `originalWording` and `note`, returned unchanged and never evaluated |
| `value` of a catalog input | Any JSON | Only the structured form of the input; otherwise `VALUE_FORM_NOT_ALLOWED` |
| Laboratory `value` | Number, text, or object with `reportedDetails`, `reportedValue`, `classification` | Number, or object with these properties and an optional `comparator`. No text |
| Menstrual pattern `value` | `reportedDetails`, `classification` | `classification`, `shortestCycleDays`, `longestCycleDays` |
| Unknown choice | Accepted; relationship `UNSUPPORTED` | Rejected with `CHOICE_NOT_RECOGNIZED` |
| Numbers and units | Type only | Also `VALUE_OUT_OF_LIMITS` and `UNIT_NOT_ALLOWED` |
| Recorded result without value | Accepted | Needs `originalWording`, or `PERFORMED` for an investigation; otherwise `RESULT_NOT_SUPPLIED` |
| `context.body_weight` | One input | `context.bmi`, `context.weight`, `context.weight_change` |
| Progesterone | No classification | Three choices, information only |
| Response | — | No new part. `input` returns the new properties |

**As implemented (TASK-069):**

- The other eight investigations have no result form, so they accept no `value`. A performed test is recorded with `performance`. The availability `AVAILABLE` needs a `value` (L4), so it cannot be sent for them.
- An unusable age of partner one is still reported as `AGE_REQUIRED` (API-077).
- `reportedDetails` may stand without `reportedValue`, for a number with more digits than a client can send exactly. It is then not compared.

The request change is breaking. All clients and stored files change together.

## 18. Amendment of 2026-12-27: description

**Approved by the Project Owner.** The [case files amendment](../04-frontend/case-files-and-cards-amendment.md), Section 3, governs where Section 17 differs.

| Part | Before | After |
|---|---|---|
| Input properties | Optional `originalWording` and `note` | One optional `description`, returned unchanged and never evaluated. The two earlier names are rejected with `UNKNOWN_PROPERTY` |
| Recorded result without value (API-080) | Needs `originalWording`, or `PERFORMED` for an investigation | Needs the value, or `PERFORMED` for an investigation; otherwise `RESULT_NOT_SUPPLIED` |

The change is breaking. No other part of the request or the response changes, and the backend does not know the structure of a case file (CFC-023).
