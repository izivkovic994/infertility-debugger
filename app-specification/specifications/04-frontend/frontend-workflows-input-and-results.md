# Frontend Workflows, Input and Results

**Status: Approved by the Project Owner on 2026-12-23 — TASK-019 (Sections 1–14), TASK-020 (Sections 15–28) and TASK-021 (Sections 29–41). Amended the same day by the Project Owner's fixed partner representation.**

> **Amended on 2026-12-24** by the Project Owner: investigation statuses, candidate cards and the coverage notice. The amendment is approved as a specification and **is not implemented**; the current application and release 0.1.0 still behave as described before it. Section 42 lists the changed requirements, and the approval state of each part is in the [common amendment record](../02-reasoning-engine/next-step-prioritization.md#16-amendment-of-2026-12-24-investigation-status-and-result-presentation).

## 1. Purpose and ownership

This specification defines what a doctor can do in the Version 1 frontend and how the application behaves in response. It describes observable behavior. It does not define components, layout, visual design, clinical rules or mappings.

It is one consolidated document with three contributions. All three are approved, and so is the document.

| Contribution | Scope | State |
|---|---|---|
| TASK-019 | Case lifecycle, fixed subjects, editing actions, assessment and reassessment, applicability workflow, errors, placement of safety messages | Approved 2026-12-23, amended the same day for the fixed subjects (Sections 1–14) |
| TASK-020 | Clinical search and input | Approved 2026-12-23, amended the same day for laboratory classification and for input sections (Sections 15–28) |
| TASK-021 | Presentation of assessment results | Approved 2026-12-23, amended the same day for results by subject (Sections 29–41) |

If this document and an approved clinical specification or the REST API contract differ, the approved document governs and the difference shall be reported.

In the **Source** columns, "P1" to "P6" are items 1 to 6 of the Project Owner directive on partner representation of 2026-12-23, recorded in `tasks.md` under TASK-023 to TASK-025. In the requirement tables, the **Source** column names the approved authority. "D1" to "D4", "Labels" and "Availability" are the Project Owner decisions of 2026-12-23 recorded in `tasks.md` under TASK-019. "Owner" marks workflow behavior that no earlier approved source states and that the Project Owner approved on 2026-12-23 after reviewing the draft.

### 1.1 Terms

| Term | Meaning |
|---|---|
| Current case | The one case the doctor is working on, held only in the running frontend. |
| Record | One clinical input in the current case. |
| Person | The female partner or the male partner. |
| Confirmed change | A completed correction, addition or removal of a record that the doctor has confirmed. Typing or an unfinished edit is not a confirmed change. |
| Case revision | The content of the current case after a given confirmed change. It is used only inside the frontend and is not sent to the backend. |
| Stale result | An assessment result that belongs to an earlier case revision than the current one. |

## 2. Governing principles

| ID | Requirement | Source |
|---|---|---|
| FWF-001 | The doctor shall remain responsible for clinical interpretation. No workflow step shall present a candidate as a confirmed diagnosis or a suggestion as an instruction. | Constitution Article I; REQ-009, REQ-017; ECS-006, ECS-027 |
| FWF-002 | The frontend shall not perform medical reasoning. It shall not derive, rank, score or filter candidates or suggestions, interpret a laboratory value, or infer a finding. | REQ-008, REQ-015; plan Section 8 |
| FWF-003 | The frontend shall hold the current case and the latest assessment result in application state only. It shall not write case or result data to browser storage, URLs, files, or any service other than the assessment API. | API-003; REQ-028; plan Section 10; D1 |
| FWF-004 | No workflow step shall convert one information state into another. Unknown, missing or not recorded, not assessed and not applicable shall remain distinguishable. | Constitution Article IV; REQ-004, REQ-005; CIN-004 to CIN-006 |
| FWF-005 | Incomplete, unmapped or unsupported information shall not prevent an assessment and shall not be silently discarded. | API-023, API-025; CIN-009, CIN-014 |

## 3. Workflow overview

1. The doctor starts an empty case or loads a built-in vignette. The case opens directly.
2. The doctor records or edits information under Female partner, Male partner or Couple.
3. The doctor starts the first assessment.
4. The doctor reviews the provisional result.
5. The doctor changes the case. Each confirmed change triggers a reassessment.

| ID | Requirement | Source |
|---|---|---|
| FWF-006 | In an open case, the doctor shall be able to move between case information and results at any time. Moving between them shall not change the case, discard a confirmed change, or start an assessment. An unfinished edit shall not be discarded without the doctor's confirmation. | Owner |
| FWF-007 | The doctor shall be able to start an assessment of an incomplete case, including one without any records. | REQ-002; API-013, API-023 |

## 4. Case lifecycle

### 4.1 Starting a case

| ID | Requirement | Source |
|---|---|---|
| FWF-010 | The doctor shall be able to start an empty case and enter information manually. | REQ-002; D1 |
| FWF-011 | The doctor shall be able to load any of the seven built-in assignment vignettes as the current case and then edit it like any other case. | REQ-002; D1 |
| FWF-012 | Editing a loaded vignette shall change only the current case. Loading the same vignette again shall provide its original content. | Owner |
| FWF-013 | V1 shall not offer file import, saving a case, a list of earlier cases, or restoring a case. | D1; API-003 |
| FWF-014 | Each started or loaded case shall receive a new `caseId`. Every record in it shall have an identifier that is unique within the case. These identifiers shall not identify a person and shall not be used to retrieve anything. | API-012; REST API contract Sections 5.1 and 5.2 |

### 4.2 Vignette content

| ID | Requirement | Source |
|---|---|---|
| FWF-015 | A loaded vignette shall contain only facts stated in its approved source. Reported qualitative results shall stay qualitative; no number, unit or reference range shall be added. | REQ-004; TASK-029 vignette-source decision |
| FWF-016 | A fact the vignette does not state shall have no record. It shall not be loaded as negative, normal or explicitly `UNKNOWN`. | REQ-004; CIN-004 to CIN-006 |
| FWF-017 | Loading a vignette shall not record investigation applicability. Applicability stays unanswered until the doctor answers it. | D3; API-020 |
| FWF-018 | A stated vignette fact that has no approved input shall remain visible to the doctor and shall be identified as not used in the assessment. | CIN-009; ECS-025 |

REQ-004 calls unstated information "unknown". Clinical Input Model Section 5 defines the absence of a record as missing or not recorded, and reserves `UNKNOWN` for an explicit statement. FWF-016 follows that definition.

### 4.3 Replacing, clearing and leaving a case

| ID | Requirement | Source |
|---|---|---|
| FWF-019 | Starting, loading or clearing shall require confirmation when the current case contains any record. Cancelling shall leave the case and its result unchanged. | Owner |
| FWF-020 | Replacing or clearing a case shall remove its records and result together. Nothing from it shall appear in the next case. | PCC-016 |
| FWF-021 | The application shall tell the doctor that the case is not saved and is lost when the page is reloaded or closed. This shall be shown before the doctor first records information in a case. | Plan Section 10; Owner (timing) |

## 5. Fixed subjects

The Project Owner replaced the earlier partner-identification step with fixed roles on 2026-12-23. The doctor does not choose or define them.

| Doctor-facing subject | Internal subject | Request container |
|---|---|---|
| Female partner | `PARTNER_ONE` | `partnerOne.inputs` |
| Male partner | `PARTNER_TWO` | `partnerTwo.inputs` |
| Couple | `COUPLE` | `couple.inputs` |

`unresolvedInputs` stays part of the API contract and is always sent empty.

| ID | Requirement | Source |
|---|---|---|
| FWF-030 | Every case shall have exactly three subjects, shown as Female partner, Male partner and Couple in every workflow, including input, results and errors. "Partner 1", "Partner 2" and the internal identifiers shall not be shown. | P1, P4; REQ-003; CIN-003 |
| FWF-031 | The subject to which information belongs shall be visible wherever that information is entered, edited or shown. | REQ-003; PCC-003, PCC-015 |
| FWF-032 | Starting an empty case or loading a vignette shall open the case directly with the three sections. The doctor shall not be asked to choose, confirm or correct a partner label. | P1 |
| FWF-033 | In a vignette, the woman described shall be the Female partner and her partner the Male partner. | P1 |
| FWF-034 | The table above shall be the only mapping between subjects and internal identifiers. It shall be the same for every case, record and result. | P4 |
| FWF-038 | The section in which a record is created shall determine its subject. The doctor shall not be asked to choose it. | P2; PCC-004; API-016 |
| FWF-039 | Couple information shall be attributed to `COUPLE` and shall not be copied to either partner. | P2; PCC-008 |
| FWF-040 | Subjects in an assessment response or error shall be translated through the same mapping, and never from the order of entries. | P3, P4; PCC-015 |
| FWF-041 | Doctor-facing labels shall not be sent to the backend. The frontend shall not create a `reportedPartnerLabel` from them, because that field preserves wording from a source record. | REST API contract Section 5.4; API-014 |
| FWF-042 | A section shall offer the inputs of Section 18. Being offered shall not be presented as relevance or applicability, and a section shall not preselect or interpret clinical information. | P2; PCC-017 |
| FWF-046 | No section shall be prepopulated with clinical inputs, and an input that was not recorded shall not be shown as expected or outstanding. Facts stated in a loaded vignette are records of that vignette, not prepopulated inputs. | Availability; D1; CIN-004 |

The backend uses the same fixed roles (PCC-005, API-014) and decides which relationships apply to each partner (GES-048). The interface does not check or repeat that decision.

FWF-035 to FWF-037 and FWF-043 to FWF-045 are withdrawn. They described the identification step, label corrections, label suffixes, and information without an established person.

## 6. Editing records

The interface distinguishes three actions.

| Action | Effect on the current case |
|---|---|
| **Correct** | Replaces the selected record. The earlier content is not kept. |
| **Add another** | Keeps the existing record and adds a separate one. |
| **Remove** | Removes the selected record only. |

| ID | Requirement | Source |
|---|---|---|
| FWF-050 | Correct, Add another and Remove shall be distinct actions, and the doctor shall be able to tell which one is being performed before confirming it. | D4 |
| FWF-051 | Entering information for a concept that already has a record shall not replace or merge with that record unless the doctor chose Correct. | D4; CIN-016 |
| FWF-052 | Repeated or conflicting records shall all remain visible and shall all be submitted. The application shall not choose between them. | D4; CIN-016; ECS-020 |
| FWF-053 | The subject of a record shall not change, and no action shall move or copy a record between subjects. Information entered in the wrong section is removed there and recorded in the right one. | P1, P2; PCC-004 |
| FWF-054 | An edit shall affect the case only when the doctor confirms it. Cancelling shall leave the record unchanged. | D2 |
| FWF-055 | An action on one record shall not alter any other record. | PCC-010; D4 |
| FWF-056 | Removing a record shall make the information not recorded. It shall not create a negative, normal or unknown record. | CIN-004, CIN-006 |

## 7. Assessment and reassessment

### 7.1 Triggers

| ID | Requirement | Source |
|---|---|---|
| FWF-060 | The first assessment of a case shall start only when the doctor requests it. Loading a vignette or entering information shall not start it. | D2 |
| FWF-061 | After the doctor has requested the first assessment, every confirmed change shall trigger a reassessment, even if an earlier attempt failed. | D2; REQ-014; plan Section 4 |
| FWF-062 | Typing, unfinished edits, cancelled edits and navigation shall not trigger an assessment. | D2 |
| FWF-063 | Every assessment shall submit the complete current case, including couple and unmapped records. | API-002; PCC-011 |

### 7.2 Result states

| State | Meaning |
|---|---|
| No result | No assessment of this case has succeeded. |
| Current | The result belongs to the current case revision. |
| Stale | The case has changed since the result was produced. |

Whether an assessment is in progress, and whether the latest attempt failed, are shown in addition to these states.

| ID | Requirement | Source |
|---|---|---|
| FWF-064 | A confirmed change shall mark the existing result as stale immediately, before the reassessment completes. | D2 |
| FWF-065 | A stale result may remain visible, but wherever it is shown it shall be identified as not reflecting the current case. | D2; Patient and Couple Case Model Section 8 |
| FWF-066 | A response shall be accepted only if it belongs to the current case and the current case revision. Any other response, successful or not, shall be ignored. | D2; PCC-013, PCC-016 |
| FWF-067 | An accepted result shall replace the previous result completely. Results shall not be merged, and earlier results shall not be kept. | Plan Section 10; PCC-014 |
| FWF-068 | The doctor shall be able to see that an assessment is in progress and to continue working on the case meanwhile. | Owner |

## 8. Investigation applicability

An investigation is suggested only when the doctor recorded that it applies and was not performed (status Outstanding). Without an answer, the result asks whether the linked investigation applies (Applicability question). This is expected, particularly for a newly loaded vignette. The question is not a suggestion, and the investigation is not shown as expected or outstanding (FWF-046).

| ID | Requirement | Source |
|---|---|---|
| FWF-070 | Applicability shall be asked separately for each investigation and each partner concerned. An answer for one partner shall not affect the other. | D3; NSP-010, NSP-011 |
| FWF-071 | No answer shall be preselected or suggested, including from a section, a vignette, a finding or an earlier result. | D3; API-020 |
| FWF-072 | Four situations shall remain distinct (table below), and the doctor shall be able to return an answer to unanswered. | D3; API-007; Clinical Input Model Section 13.1 |
| FWF-073 | Whether an investigation was performed shall be a separate question. Neither answer shall be derived from the other or from a result. A derived status (Section 34) does not change either answer. | D3; NSP-006; Project Owner decision, 2026-12-24 |
| FWF-074 | Semen analysis shall be recorded under the Male partner, who provides the specimen. | P2; PCC-007; Clinical Input Model Section 13.1 |
| FWF-075 | An unresolved target without an Outstanding investigation shall not be presented as a suggestion or as something to do. | D3; API-055 |
| FWF-076 | An Applicability question shall name the investigation and the partner the backend returned, and shall lead to the unanswered applicability question of that investigation. Nothing shall be preselected, and no record shall be created until the doctor confirms one. The application shall not imply that an answer will produce a suggestion, and shall not name an investigation for a target unless the backend returned that link. | API-020, API-055; NSP-003; Project Owner decision, 2026-12-24 |
| FWF-077 | Contradictory answers shall not be corrected automatically. They are reported as validation errors (Section 9). | API-018 |

| Doctor's position | Recorded as |
|---|---|
| Unanswered | `applicability` omitted. If nothing else is recorded about the investigation, there is no record. |
| Unknown | `UNKNOWN` |
| Applicable | `APPLICABLE` |
| Not applicable | `KNOWN_NOT_APPLICABLE` |

## 9. Errors and recovery

### 9.1 General

| ID | Requirement | Source |
|---|---|---|
| FWF-080 | A failed assessment shall not change the case. All confirmed information shall be kept. | CIN-014 |
| FWF-081 | A failure shall not be presented as a clinical result, and it shall not make an existing stale result current. | API-038; Patient and Couple Case Model Section 8 |
| FWF-082 | An `INDETERMINATE`, `NOT_EVALUABLE` or `UNSUPPORTED` outcome, an unmapped input, or an entry in `validationIssues` shall not be presented as a failed assessment. | API-023 |
| FWF-083 | Behavior shall depend on response codes, not on backend message text. That text shall not be shown as approved doctor-facing wording. | REST API contract Section 8.2 |

### 9.2 Behavior by failure

| Failure | Behavior |
|---|---|
| `VALIDATION_FAILED` | Show every returned error. Lead to the affected record where `inputId` or `path` identifies one; otherwise show the error for the case as a whole. |
| `MALFORMED_REQUEST`, `NOT_FOUND`, `METHOD_NOT_ALLOWED`, `NOT_ACCEPTABLE`, `UNSUPPORTED_MEDIA_TYPE` | Report an application problem. Do not ask the doctor to change clinical information. |
| `INTERNAL_ERROR` | Report that the assessment could not be completed and allow a retry. |
| No usable response: backend not running, connection lost, request blocked by the browser, or an unreadable response | Report that no assessment was received and allow a retry. Do not state a specific cause, because the browser does not reveal it reliably. |
| Unrecognized status or code | Treat as `INTERNAL_ERROR`. |

| ID | Requirement | Source |
|---|---|---|
| FWF-084 | The application shall behave as stated in the table above. | API-021, API-022, API-036; REST API contract Sections 9 and 10.1; Owner (doctor-facing behavior) |
| FWF-085 | The application shall not correct, remove or reattribute a rejected record. | CIN-014; API-016, API-018 |
| FWF-086 | Correcting a rejected record is a confirmed change and shall trigger a reassessment under FWF-061. | D2 |
| FWF-087 | A retry shall be started by the doctor and shall submit the current case. | Owner |

## 10. Provisional and safety messages

| ID | Requirement | Source |
|---|---|---|
| FWF-090 | Wherever results are shown, current or stale, the application shall state that they are provisional, support the doctor's decision, and do not confirm a diagnosis. The doctor shall not have to open further detail to see this. | REQ-009, REQ-017; ECS-006, ECS-027; API-035; plan Section 13 |
| FWF-091 | The application shall not require the doctor to accept, rank or confirm a candidate or suggestion. | Constitution Article I; Owner |

The exact wording is not approved (Section 13).

## 11. Acceptance criteria

1. A doctor can start an empty case and can load each of the seven vignettes, and can assess an incomplete or empty case. **FWF-007, FWF-010, FWF-011**
2. Editing a loaded vignette and loading it again shows its original content. **FWF-012**
3. A loaded vignette contains only stated facts. Unstated facts have no record, and no applicability is recorded. **FWF-015 to FWF-018**
4. Replacing or clearing a case with records asks for confirmation. Cancelling changes nothing; confirming leaves no record, association or result from the previous case. **FWF-019, FWF-020**
5. The notice that the case is not saved appears before the first record is entered. After a reload, no case or result is present, and browser storage and the URL contain no case or result data. **FWF-003, FWF-021**
6. Starting an empty case or loading any vignette opens the case directly. No page or dialog asks for a partner or a label, and Female partner, Male partner and Couple are present. **FWF-030, FWF-032, FWF-033**
7. In every vignette and in an empty case, records of the Female partner, Male partner and Couple are sent as `PARTNER_ONE`, `PARTNER_TWO` and `COUPLE` in the matching container, and shown under the same label in input, results and errors. **FWF-034, FWF-040**
8. Recording or correcting a finding never asks the doctor to choose a person. "Partner 1", "Partner 2" and the internal identifiers do not appear. **FWF-030, FWF-038**
9. Couple information is submitted only under `COUPLE`, and `unresolvedInputs` is empty. **FWF-039**
10. No request contains a doctor-facing label or a `reportedPartnerLabel`. **FWF-041**
11. Correct replaces one record, Add another leaves two records, and Remove deletes one record. In each case all other records are unchanged. **FWF-050 to FWF-056**
12. No request is sent before the doctor starts the first assessment. Afterwards, each confirmed change sends the complete case, and typing or cancelling sends nothing. **FWF-060 to FWF-063**
13. After a confirmed change the previous result is identified as stale before any response arrives. **FWF-064, FWF-065**
14. When responses arrive out of order, or after the case was replaced, only a response for the current revision of the current case is shown. **FWF-066, FWF-067**
15. For each investigation and partner, unanswered, unknown, applicable and not applicable can be recorded and told apart. None is preselected, and performance is asked separately. **FWF-070 to FWF-073**
16. When a result has unresolved targets but no Outstanding investigation, no suggestion appears. An Applicability question appears only where the backend returned one, leads to the unanswered question with nothing preselected, and does not promise a suggestion. **FWF-075, FWF-076**
17. A validation failure keeps all information, shows every returned error, and leads to the affected record where one is identified. **FWF-080, FWF-084, FWF-085**
18. When the backend is unavailable or returns `500`, the case is kept, an existing result stays marked as stale where the case has changed, and no clinical result is implied. No retry is sent until the doctor starts one, and it contains the current case. **FWF-080, FWF-081, FWF-084, FWF-087**
19. A case with unmapped inputs and unsupported outcomes is shown as a completed assessment. **FWF-005, FWF-082**
20. The provisional statement is visible with every current or stale result without opening further detail, and no step requires the doctor to accept, rank or confirm a candidate or suggestion. **FWF-001, FWF-090, FWF-091**
21. The six information states of a record are unchanged after loading, editing another record, assessing, navigating and a failed assessment. **FWF-004**
22. The candidates and suggestions shown are those returned by the backend, and the frontend adds no interpretation of its own. **FWF-002**
23. Moving between case information and results changes no record and sends no request. Leaving an unfinished edit asks for confirmation. While an assessment is in progress, this is visible and the doctor can confirm further changes. **FWF-006, FWF-068**
24. No function exists to import, save, list or restore a case. Two cases started in succession have different `caseId` values, and neither contains personal information. **FWF-013, FWF-014**
25. The subject is visible wherever a record is entered, edited or shown. **FWF-031**
26. Semen analysis can be recorded under the Male partner only. **FWF-074**
27. Contradictory applicability answers produce the returned validation errors, and the answers stay as the doctor gave them. Correcting them triggers a reassessment. **FWF-077, FWF-086**
28. Changing only a backend message text, with the same codes, does not change application behavior. **FWF-083**
29. Withdrawn with the label choices.
30. For each application-problem code in Section 9.2, the message does not ask the doctor to change clinical information. An unrecognized status or code is handled like `INTERNAL_ERROR`. **FWF-084**
31. A new empty case contains no clinical input, and no unrecorded input is shown as expected or outstanding. **FWF-042, FWF-046**

## 12. V1 limitations

- **Couples covered.** The interface represents a couple of one female and one male partner. Other couples cannot be represented in V1.
- **Unknown person.** Information cannot be recorded without an established person. When it is not known whom a finding concerns, the doctor clarifies it first or records it as Other information under Couple.
- **Doctor-facing labels are not in API data.** The backend receives and returns only the neutral identifiers. Any future saved or exported output must translate them with the mapping in Section 5. This belongs to TASK-026 and TASK-027.
- **No suggestions without applicability.** A vignette shows applicability questions but no suggested next action until the doctor records that an investigation applies and was not performed.
- **Question scope.** The doctor cannot record which question an earlier investigation addressed (Clinical Input Model Section 13.3). An earlier ultrasound that did not look for endometriosis leaves that question open without a suggestion.
- **No history.** Corrected and removed content and earlier results cannot be recovered.

## 13. Open decisions

None of these affects the approval of the TASK-019 contribution.

| Decision | Owner |
|---|---|
| Exact wording of safety, stale-result, error and out-of-depth messages. Resolved: the Project Owner approved the texts in use on 2026-12-23, and the description added for RS-36 on 2026-12-24. | Project Owner |
| How inputs are found and added under FWF-042 and FWF-046 | TASK-020 |
| Input labels and controls, handling of unfinished or malformed entries, and representation of each vignette fact | TASK-020; claims limits in TASK-033 |
| Presentation of candidates, evidence, suggestions, coverage and limitations | TASK-021 |
| Whether applicability answers may be added when producing the saved vignette outputs. Resolved: no. The Project Owner decided on 2026-12-24 that the reports use only the original case information; a demonstration with added assumptions is separate and labeled as such. | Project Owner |

## 14. Relationship to approved decisions left open elsewhere

- **Patient and Couple Case Model Section 13** left open whether female and male partner labels are stored, derived or only source attributions. For the V1 interface, the Project Owner decided on 2026-12-23 that they are fixed roles. The model is unchanged and its identifiers stay neutral. PCC-009, which keeps ambiguous information unassigned, still governs the backend; this interface offers no way to enter such information.
- **PCC-013 and PCC-014** are marked "Proposed - approval required". Decision D2 settles the frontend behavior: results are tied to the case revision they came from, and earlier results are not kept.
- **Patient and Couple Case Model Section 7** allows earlier information to be erased only through an approved explicit user action. Decision D4 approves Correct and Remove as those actions.
- **TASK-025** says not to add "browser/backend IDs", while the approved REST API contract requires the client to supply `caseId` and record identifiers. FWF-014 follows the contract, and `tasks.md` records this under TASK-025.

# Clinical Search and Input (TASK-020 contribution)

**Approved by the Project Owner on 2026-12-23. The matters in Section 28.2 stay open.** Amended on 2026-12-23 with Project Owner approval: laboratory classification (Sections 16, 20.1, 26 and 27).

## 15. Scope and sources

This contribution defines how a doctor finds an input, records it, and edits the record. It builds on Sections 1–14 and does not change them. Presentation of results belongs to TASK-021.

In the **Source** column, "I1" to "I4" and "A1" to "A10" are Project Owner decisions and requirements of 2026-12-23, and "C1" to "C10" are the Project Owner's final decisions of the same date. All are recorded in `tasks.md` under TASK-020.

### 15.1 Five separate concepts

| Concept | Established by | Does not mean |
|---|---|---|
| Available | An entry in the presentation table | That the input is relevant to this person |
| Recorded | A record the doctor confirmed | That a finding is present or abnormal |
| Applicable | The doctor's explicit answer | That the investigation was performed or is needed |
| Mapped | An approved graph mapping | That the record is used in an evaluation |
| Contributing | The backend's evaluation | A diagnosis |

| ID | Requirement | Source |
|---|---|---|
| FCI-001 | The interface shall not present one of these concepts as another. In particular, it shall not state or imply at entry that a mapped input will contribute to the assessment. | CIN-007 to CIN-009; ECS-024 |

## 16. Input presentation table

The table supplies wording and grouping only. The authoritative inputs, scopes and mappings remain in the clinical input mapping catalog, version 2.2.0. Columns **Scope** and **Graph mapping** repeat that catalog for reference. On 2026-12-23, after this section was approved, the catalog mapped inputs 2, 3 and 24 under the Project Owner authorization for TASK-036; only the version and those three entries were updated here.

- **Value:** `N` number or text; `C` optional recorded classification (Section 20.1); `T` text; `M` menstrual details and classification (Section 21).
- **Wording:** the set of state labels in Section 19: `F` finding, `R` result, `I` information, `P` pregnancy test.

| # | Input key | Group | Name | Description | Search terms | Scope | Value | Wording | Graph mapping |
|---|---|---|---|---|---|---|---|---|---|
| 1 | `history.menstrual_pattern` | History | Menstrual pattern | Reported cycle regularity, cycle length, absence of periods, or bleeding pattern. | periods; menstrual cycle; cycle length; irregular periods; no period; heavy periods | Person | M | I | Yes |
| 2 | `history.chlamydia_treatment` | History | Chlamydia treatment | Reported history of treatment for chlamydia. | chlamydia; treated for chlamydia | Person | T | F | Yes |
| 3 | `history.ectopic_pregnancy` | History | Ectopic pregnancy | Reported history of ectopic pregnancy. | ectopic | Person | T | F | Yes |
| 4 | `symptom.dysmenorrhea` | Symptoms and signs | Painful periods (dysmenorrhea) | Reported painful menstruation. | period pain; dysmenorrhea; dysmenorrhoea; painful menstruation | Person | T | F | Yes |
| 5 | `symptom.deep_dyspareunia` | Symptoms and signs | Deep pain during intercourse (deep dyspareunia) | Reported deep pain with intercourse. | deep dyspareunia; pain during intercourse; painful intercourse | Person | T | F | Yes |
| 6 | `symptom.galactorrhea` | Symptoms and signs | Milky nipple discharge (galactorrhea) | Reported galactorrhea. | galactorrhea; galactorrhoea; nipple discharge; milky discharge | Person | T | F | Yes |
| 7 | `symptom.acne` | Symptoms and signs | Acne | Reported acne. | acne | Person | T | F | No |
| 8 | `symptom.hirsutism` | Symptoms and signs | Excess hair growth (hirsutism) | Reported hirsutism. | hirsutism; excess hair; hair growth | Person | T | F | No |
| 9 | `person.age` | Background | Age | Reported age of this person. | age; years old | Person | N | I | No |
| 10 | `couple.trying_duration` | Background | Time trying to conceive | Reported time for which the couple has been trying to conceive. | trying; trying to conceive; duration | Couple | N | I | No |
| 11 | `context.body_weight` | Background | Body weight, BMI or weight history | Reported body weight, BMI, or change in weight. | weight; BMI; body mass index; weight gain; weight loss | Person | N | I | Yes |
| 12 | `context.reported_diet_exercise_training` | Background | Diet, exercise and training | Reported dietary intake and exercise or training. | diet; exercise; training; running; sport | Person | T | I | Yes |
| 13 | `lab.lh_result` | Laboratory results | LH result | Reported luteinizing hormone result. | LH; luteinizing hormone; luteinising hormone | Person | N, C | R | Yes |
| 14 | `lab.fsh_result` | Laboratory results | FSH result | Reported follicle-stimulating hormone result. | FSH; follicle-stimulating hormone | Person | N, C | R | Yes |
| 15 | `lab.estradiol_result` | Laboratory results | Estradiol result | Reported estradiol result. | estradiol; oestradiol; E2 | Person | N, C | R | Yes |
| 16 | `lab.amh_result` | Laboratory results | AMH result | Reported anti-Müllerian hormone result. | AMH; anti-Müllerian hormone; anti-Mullerian hormone | Person | N, C | R | Yes |
| 17 | `lab.prolactin_result` | Laboratory results | Prolactin result | Reported prolactin result. | prolactin; PRL | Person | N, C | R | Yes |
| 18 | `lab.tsh_result` | Laboratory results | TSH result | Reported thyroid-stimulating hormone result. | TSH; thyroid-stimulating hormone | Person | N | R | Yes |
| 19 | `lab.testosterone_result` | Laboratory results | Testosterone result | Reported testosterone result. | testosterone; total testosterone | Person | N, C | R | Yes |
| 20 | `lab.progesterone_result` | Laboratory results | Progesterone result | Reported progesterone result. | progesterone; mid-luteal progesterone | Person | N | R | No |
| 21 | `test.pregnancy_result` | Other results | Pregnancy test result | Reported result of a pregnancy test for this person. | pregnancy test | Person | T | P | No |
| 22 | `assessment.antral_follicle_count` | Other results | Antral follicle count | Reported antral follicle count. | AFC; antral follicles; follicle count | Person | N | R | No |
| 23 | `imaging.pcom_report` | Imaging reports | Polycystic ovarian morphology | Imaging report about polycystic ovarian morphology. This is an imaging finding, not a diagnosis of PCOS. | PCOM; polycystic ovarian morphology; polycystic ovaries | Person | T | F | Yes |
| 24 | `imaging.uterine_structural_report` | Imaging reports | Uterine structural findings | Reported structural findings on imaging of the uterus. | uterus; uterine; fibroid | Person | T | R | Yes |
| 25 | `investigation.ovarian_reserve_assessment` | Investigations | Ovarian reserve assessment | Record of an ovarian reserve assessment: whether it applies, was performed, and has a result. | ovarian reserve | Person | T | R | Yes |
| 26 | `investigation.ovulation_assessment` | Investigations | Ovulation assessment | Record of an ovulation assessment: whether it applies, was performed, and has a result. | ovulation | Person | T | R | Yes |
| 27 | `investigation.androgen_assessment` | Investigations | Androgen assessment | Record of a named androgen assessment: whether it applies, was performed, and has a result. | androgen; androgens | Person | T | R | Yes |
| 28 | `investigation.prolactin_measurement` | Investigations | Prolactin measurement | Record of a prolactin measurement as an investigation: whether it applies, was performed, and has a result. | prolactin measurement; prolactin test | Person | T | R | Yes |
| 29 | `investigation.thyroid_function_assessment` | Investigations | Thyroid function assessment | Record of a thyroid function assessment: whether it applies, was performed, and has a result. | thyroid; thyroid function; thyroid test | Person | T | R | Yes |
| 30 | `investigation.pelvic_ultrasound` | Investigations | Pelvic ultrasound | Record of a pelvic ultrasound: whether it applies, was performed, and has a result. | ultrasound; pelvic ultrasound; transvaginal ultrasound; TVUS | Person | T | R | Yes |
| 31 | `investigation.tubal_patency_assessment` | Investigations | Tubal patency assessment | Record of a tubal patency assessment: whether it applies, was performed, and has a result. | tubes; fallopian tubes; hysterosalpingography; HSG; HyCoSy | Person | T | R | Yes |
| 32 | `investigation.semen_analysis` | Investigations | Semen analysis | Record of a semen analysis for the person who provides the specimen: whether it applies, was performed, and has a result. | semen; sperm; semen analysis | Specimen provider | T | R | Yes |

"Other information" is not part of this table (Section 23).

| ID | Requirement | Source |
|---|---|---|
| FCI-002 | The interface shall offer exactly the 32 inputs in this table, and Other information. It shall not offer graph nodes, conditions, diagnoses, or derived findings as inputs. | I1, C10; plan Section 8; CIN-008 |
| FCI-003 | Presentation data shall be kept separate from the mapping catalog and the knowledge graph and shall not change either. Its input keys shall match the catalog version it names exactly; a difference shall be detected before the application is delivered. | I1, C7 |
| FCI-004 | Names, descriptions and search terms shall help the doctor find an input. They shall not define thresholds, suggest a diagnosis, or state which results an investigation contains. | I1; Constitution Article II; mapping catalog restrictions |
| FCI-005 | Groups shall be for orientation only and shall not be used as clinical categories. | C7 |

Acne and hirsutism are symptom entries in the catalog. When a clinician observed them on examination, the doctor records this through the origin (Section 22). The catalog has no separate examination inputs.

## 17. Finding an input

| ID | Requirement | Source |
|---|---|---|
| FCI-010 | The doctor shall be able to search names, descriptions and search terms, and to browse all inputs without searching. | Plan Section 8; I1 |
| FCI-011 | The same search in the same section shall give the same inputs in the same order for every case. It shall not depend on recorded findings or earlier results. | A6; FWF-042 |
| FCI-012 | The interface shall not recommend an input. The order of inputs shall be fixed and shall not be described as relevance or priority. | A6; FWF-046 |
| FCI-013 | The doctor shall choose the input. The application shall not select an entry, or replace the search text with a similar one, on its own. | CIN-009 |
| FCI-014 | When nothing matches, the interface shall say that no approved input in this section matches, that it may belong to another section, and point to Other information. | I2; P2; ECS-025 |

## 18. Sections of the inputs

The mapping catalog states whether an input concerns a person, the specimen provider or the couple. It does not state which partner a person-level input suits. The Project Owner directed on 2026-12-23 that inputs are separated by partner, so this table adds a presentation group. It changes neither the catalog nor any mapping.

| Offered under | Inputs (numbers of Section 16) | Count |
|---|---|---|
| Female partner only | 1 Menstrual pattern; 3 Ectopic pregnancy; 4 Painful periods; 5 Deep pain during intercourse; 8 Excess hair growth; 16 AMH result; 20 Progesterone result; 21 Pregnancy test result; 22 Antral follicle count; 23 Polycystic ovarian morphology; 24 Uterine structural findings; 25 Ovarian reserve assessment; 26 Ovulation assessment; 30 Pelvic ultrasound; 31 Tubal patency assessment | 15 |
| Male partner only | 32 Semen analysis | 1 |
| Female partner and Male partner | 2 Chlamydia treatment; 6 Milky nipple discharge; 7 Acne; 9 Age; 11 Body weight, BMI or weight history; 12 Diet, exercise and training; 13 LH; 14 FSH; 15 Estradiol; 17 Prolactin; 18 TSH; 19 Testosterone results; 27 Androgen assessment; 28 Prolactin measurement; 29 Thyroid function assessment | 15 |
| Couple only | 10 Time trying to conceive | 1 |
| Every section | Other information | — |

The Project Owner confirmed this table on 2026-12-23. Androgen assessment stays under both partners because the catalog defines it as the "identity of a named androgen assessment", without naming female hyperandrogenism.

A shared input is available to both partners, but its relationships are not. For the Male partner, only prolactin results and prolactin measurements lead to evaluated or listed conditions; the other shared inputs are recorded without a condition (policy version 1.1.0).

The catalog has no male-specific input other than semen analysis, and no input for a couple-level diagnosis (FCI-002).

| ID | Requirement | Source |
|---|---|---|
| FCI-020 | An input shall be recorded only in the sections this table permits. The backend accepts a record under the other partner but evaluates nothing from it, so the frontend shall prevent it. | P2; A7; mapping catalog; GES-050 |
| FCI-021 | A section shall list only its own inputs. An input of another section shall not appear there, not even as unavailable. | P2 |
| FCI-022 | Before a semen analysis is confirmed, the interface shall say that the record states that the male partner provides the specimen. | A7; P2; PCC-007 |
| FCI-023 | Each of the 32 inputs shall have exactly one of these groups, and every built-in vignette record shall fit its section. | P2 |

## 19. Information states

Every record has exactly one state. The doctor chooses it, except in a record loaded from a vignette (Section 26).

`NEGATIVE` is offered for exactly nine inputs:

- **Reported absent:** `history.chlamydia_treatment`, `history.ectopic_pregnancy`, `symptom.dysmenorrhea`, `symptom.deep_dyspareunia`, `symptom.galactorrhea`, `symptom.acne`, `symptom.hirsutism`, `imaging.pcom_report`
- **Negative:** `test.pregnancy_result`

For the other 23 inputs and Other information, a negative state has no approved meaning and could be read as normal or, for menstrual pattern, as an absence of periods. A result reported in the word "negative" is recorded as Result reported, with that word as its value.

| State | Finding (F) | Result (R) | Information (I) | Pregnancy test (P) |
|---|---|---|---|---|
| `POSITIVE` | Reported present | **Result reported** | Information reported | Positive |
| `NEGATIVE` | Reported absent | Not offered | Not offered | Negative |
| `UNKNOWN` | Unknown | Unknown | Unknown | Unknown |
| `MISSING_NOT_RECORDED` | Nothing recorded | Nothing recorded | Nothing recorded | Nothing recorded |
| `NOT_ASSESSED` | Not assessed | Not assessed | Not assessed | Not assessed |
| `NOT_APPLICABLE` | Not applicable | Not applicable | Not applicable | Not applicable |

| ID | Requirement | Source |
|---|---|---|
| FCI-030 | The doctor shall choose the state explicitly. Nothing shall be preselected, and the state shall not be derived from a value, a text, another answer or another record. | CIN-004 to CIN-006; API-015 |
| FCI-031 | `NEGATIVE` shall be offered only for the nine inputs listed above. The other five states shall be offered for every input and for Other information. All six states shall remain distinguishable when entered, shown, corrected and submitted. | REQ-005; CIN-005; C2 |
| FCI-032 | Having no record shall remain different from a record with the state Nothing recorded. | CIN-005; contract Section 5.3 |
| FCI-033 | Changing the state shall not erase or change the entered value or any other field. The value shall stay visible, and only the doctor may remove it. | A4; CIN-014 |
| FCI-038 | A record with the state Nothing recorded, Not assessed or Not applicable shall not be confirmed while it contains a value, because the two contradict each other. The interface shall say so and keep both until the doctor changes the state or removes the value. It shall do neither itself. This does not apply to Other information, whose text names the subject of the state. | C2; A4; CIN-014; API-018 |
| FCI-039 | Where the backend accepts an investigation answer only together with another, the interface shall say so where the answer is given: the state Not applicable needs the answer that the investigation does not apply (L8), and Report available needs a result (L4). It shall not supply the missing answer. If the record is confirmed without it, Section 9 applies. | C2, C7; API-018; FWF-077 |

### 19.1 "Result reported"

| ID | Requirement | Source |
|---|---|---|
| FCI-034 | For investigation results and measurements, "Result reported" shall be submitted as `POSITIVE`. Here `POSITIVE` means exclusively that a result was explicitly reported. The only exceptions are the two inputs in Section 19.2. | I3, C3 |
| FCI-035 | "Result reported" shall never be displayed or described as positive, abnormal, a clinical finding, or clinically significant. | I3 |
| FCI-036 | The result as reported, for example "normal" or "abnormal", shall be kept separately and unchanged in the value. The application shall not turn it into a state. | I3; CIN-010, CIN-011 |
| FCI-037 | When "Result reported" is chosen without a result, the interface shall say that no result has been entered. This shall not prevent confirmation. | FWF-005; C7 |

This is a representation convention only. For the inputs that use it, it establishes no clinical interpretation, no approved result mapping, no graph support, and no change to backend evaluation.

### 19.2 Exceptions to "Result reported"

Two inputs that report a result intentionally do not use "Result reported":

| Input | `POSITIVE` | `NEGATIVE` | Reason |
|---|---|---|---|
| Pregnancy test result | Positive | Negative | The test result is itself positive or negative. |
| Polycystic ovarian morphology | Reported present | Reported absent | The input names one specific finding. |

These exceptions apply to these two inputs only. They record what was reported and establish no interpretation or result mapping. **C3.**

### 19.3 "Information reported"

| ID | Requirement | Source |
|---|---|---|
| FCI-046 | For age, time trying to conceive, body weight, diet and exercise, menstrual pattern and Other information, "Information reported" shall be submitted as `POSITIVE`. It means only that the information was explicitly recorded. It shall not be displayed or described as abnormal, positive or clinically significant. | C6; Clinical Input Model Section 6.1 |

**V1 representation limitation:** Clinical Input Model Section 5 defines `POSITIVE` as "an explicitly recorded present finding or positive result". An age, a duration or a weight is neither. Section 6.1 of that model supports this use for menstrual pattern only. The approved model is unchanged, and the mismatch is recorded here.

### 19.4 Recorded conflict between approved sources

The approved sources do not agree on the meaning of `POSITIVE` for a reported result. **This conflict remains open.** FCI-034 only lets the frontend record a result; it does not decide which source is right.

| Source | Statement |
|---|---|
| Clinical Input Model Section 5 | `POSITIVE` is "an explicitly recorded present finding or positive result". |
| Clinical Input Model Section 6.1 | For menstrual pattern, `POSITIVE` means the recorded observation. It does not mean ovulatory dysfunction "or mere record existence". |
| REST API contract Section 11.1 | The example sends a TSH value of 2.10 as `POSITIVE`, without saying that it is abnormal. |
| REST API contract rules L7, L12, L13 | An investigation record with details and a value cannot be `NOT_ASSESSED`, `MISSING_NOT_RECORDED` or `NOT_APPLICABLE`. A reported "normal" therefore needs `POSITIVE`, `NEGATIVE` or `UNKNOWN`. |
| Next-Step Prioritization Section 4.4 | An investigation result is `POSITIVE` or `NEGATIVE` only "under an approved result mapping". `UNKNOWN` means that the result is explicitly unknown. Other typed result values need an approved mapping. |
| Clinical Input Model Section 13.1 | All 14 investigation result interpretations are blocked in V1. |

Read literally, Section 4.4 leaves no state for a semen analysis reported as "normal". In V1 the choice does not change an investigation relationship: the backend reports each of them as `UNSUPPORTED` whatever the state. A later result mapping must resolve the conflict first, because it could otherwise read these `POSITIVE` records as positive results.

## 20. Values, units and reference ranges

| ID | Requirement | Source |
|---|---|---|
| FCI-040 | An entry for an `N` input that is a single unambiguous decimal number shall be submitted as a number together with its original text. Any other entry, such as "low" or "<0.5", shall be submitted as text. The entry shall not be changed. | CIN-010, CIN-011; API-049, API-050; contract Section 5.6 |
| FCI-041 | If the entry could be read as two different numbers, such as `1,234`, the application shall ask the doctor to clarify it. It shall not choose a reading or discard the entry. | API-056; CIN-014 |
| FCI-042 | For `N` inputs the doctor shall be able to record a unit and a reference range (lower limit, upper limit, unit, and range text). All are optional and kept as entered. | CIN-010; API-057 |
| FCI-043 | A number without a unit or reference range shall be recordable and shall be submitted. The interface may state neutrally that none was entered. | A2; CIN-012, CIN-015; API-017 |
| FCI-044 | The application shall not convert, round, or complete a value, unit or range, compare a value with its range, or describe a value as normal, abnormal, high or low. A classification recorded by the doctor (Section 20.1) is shown as recorded and is not such a description. | A2; CIN-011, CIN-017; API-053 |
| FCI-045 | No entry shall be rejected or questioned because it seems clinically implausible. | CIN-017 |

### 20.1 Recorded classification of a laboratory result

Applies to the LH, FSH, estradiol, AMH, prolactin and testosterone results, the inputs whose classification an approved relationship uses.

| Shown as | Submitted as |
|---|---|
| Low | `LOW` |
| Normal | `NORMAL` |
| Raised | `RAISED` |
| Not classified | `classification` omitted |

| ID | Requirement | Source |
|---|---|---|
| FCI-054 | For these results the doctor shall be able to record how the laboratory or a clinician described the result: Low, Normal or Raised. The result shall be Not classified until the doctor chooses. Not classified shall not prevent confirmation. | Project Owner decision, 2026-12-23 |
| FCI-055 | Only the doctor shall select a classification. The entry, including words such as "low", its unit and its reference range shall not set, suggest or change it. | Project Owner decision, 2026-12-23; CIN-017 |
| FCI-056 | The choice shall be labeled "How was this result described?" and explained next to it: "Choose what the laboratory or clinician reported. The application does not compare the value with the reference range, and this choice is not a diagnosis." No threshold or definition shall be added. | Project Owner decision, 2026-12-23; Constitution Article II |
| FCI-057 | The result as entered, its unit and its reference range shall be kept and shown separately from the classification. When a classification is recorded, the submitted value shall be an object with the unchanged entry as `reportedDetails` and the choice as `classification`. Otherwise FCI-040 applies. | Project Owner decision, 2026-12-23; CIN-011; contract Section 5.6 |
| FCI-058 | A description other than the three, such as "low-normal", shall stay in the entry, and the result shall stay Not classified. | Project Owner decision, 2026-12-23 |
| FCI-059 | The doctor shall be able to record a separate origin for the classification when it differs from the origin of the result. | As FCI-053 |

## 21. Menstrual pattern

A menstrual pattern record holds free-text details and an optional classification. In the submitted value, the details are `reportedDetails` and the classification is `classification`.

| Shown as | Submitted as |
|---|---|
| Oligomenorrhea | `OLIGOMENORRHEA` |
| Amenorrhea | `AMENORRHEA` |
| Regular | `REGULAR` |
| Other or ambiguous | `OTHER_OR_AMBIGUOUS` |
| Not classified | `classification` omitted |

| ID | Requirement | Source |
|---|---|---|
| FCI-050 | Only the doctor shall select a classification. Cycle length, duration or details shall not set, suggest or change it. | A1; CIN-019 |
| FCI-051 | Not classified shall be shown as such and shall not be treated as a classification. It shall not prevent confirmation. | CIN-019; Clinical Input Model Section 6.1 |
| FCI-052 | The interface shall not add thresholds or definitions to the four classifications. | CIN-017; Constitution Article II |
| FCI-053 | The doctor shall be able to record a separate origin for the classification when it differs from the origin of the details. | Clinical Input Model Section 6.1; contract Section 5.2 |

## 22. Origin, method and timing

| Shown as | Submitted as |
|---|---|
| Reported by the patient | `PATIENT_REPORTED` |
| Observed by a clinician | `CLINICIAN_OBSERVED` |
| Laboratory report | `LABORATORY_REPORTED` |
| Imaging report | `IMAGING_REPORTED` |
| Report of another investigation | `INVESTIGATION_REPORTED` |
| Other | `OTHER` |
| Not established | `UNRESOLVED` |

| ID | Requirement | Source |
|---|---|---|
| FCI-060 | When a doctor creates a record, the origin shall be unselected until the doctor chooses one. This includes Add another and Other information. Only records loaded from a built-in vignette may carry `UNRESOLVED` without a doctor's selection, because their source does not establish an origin. This shall not make Not established a default in data entry. | I4, C1 |
| FCI-061 | The application shall not infer or suggest an origin from the input, its group, a value or another record. An unanswered origin shall not become Not established. | I4 |
| FCI-062 | The doctor shall be able to add an optional source description and an optional text for method, timing or other context, such as cycle day. Both are kept as entered. | CIN-013; API-047 |
| FCI-063 | A date without a time shall be kept as the text the doctor entered. The application shall not add a time, an offset or a timestamp. | A3; API-009, API-047 |
| FCI-064 | V1 shall not ask for structured timestamps. Dates and times of collection, performance or recording go into the context text. | C7 |

When the doctor uses Correct on a loaded record, Not established appears because it is that record's content, not because it is preselected.

## 23. Other information

| ID | Requirement | Source |
|---|---|---|
| FCI-070 | One free-text input named "Other information" shall accept information that has no approved input, in the doctor's own words. | I2 |
| FCI-071 | It shall be submitted under one fixed key outside the mapping catalog, `other.information`, so that the backend reports it as `OUT_OF_CONTRACT`. This key shall not be added to the catalog. | I2; contract Section 7.2; C7 |
| FCI-072 | The text shall be kept and submitted unchanged. It shall not be interpreted, matched to an input, or split. | I2; CIN-009 |
| FCI-073 | Before and after confirmation, the interface shall state that Other information is not an approved clinical input and is not used in the graph-based assessment. | I2; FWF-018 |
| FCI-074 | The interface shall warn the doctor, where the text is entered, not to enter patient names or contact details. | I2; CIN-018 |
| FCI-075 | Other information shall need a state and an origin like every other record. Several separate records are allowed. | I4; API-015; D4 |

`OUT_OF_CONTRACT` is a status the backend assigns. The frontend does not send it.

## 24. Investigations

Each of the eight investigation inputs can hold these separate answers:

| Question | Answers | Submitted as |
|---|---|---|
| Does it apply? | Section 8 | `applicability` |
| Was it performed? | Performed, Not performed, Unknown, or unanswered | `performance` |
| Is there a report? | Report available, Report exists but cannot be accessed, No result record, Unknown, or unanswered | `resultAvailability` |
| What is the state of the result? | Section 19 | `state` |
| What was reported? | Text | `value` |

| ID | Requirement | Source |
|---|---|---|
| FCI-080 | These questions shall be asked separately. An answer or a result shall not set, suggest or change another answer. The first three may stay unanswered, and an unanswered question shall be omitted from the request. | D3; NSP-006; API-060 |
| FCI-081 | Applicability, performance and report questions shall be offered only for the eight investigation inputs. | Clinical Input Model Section 13.1; contract Section 5.7 |
| FCI-082 | Recording a result under another input shall not create or change an investigation record, and recording an investigation shall not create or change a result under another input. The interface may show a result as related to an investigation when the backend returned it as related. It shall never present it as proof that the investigation was performed or that a question was assessed. | A5; NSP-034; Project Owner decision, 2026-12-24 |
| FCI-083 | Contradictory answers to the investigation questions shall be kept as entered and reported as described in Section 9. The interface shall not correct them. Contradictions between a state and a value follow FCI-038. | FWF-077; API-018; C2 |

For example, Prolactin result and Prolactin measurement are separate inputs. A doctor who wants both records creates both.

## 25. Editing records

| Action | Behavior |
|---|---|
| **Correct** | Opens the selected record with its current content. Any field can be changed; the input and the subject cannot (FWF-053). Confirming replaces that record only. |
| **Add another** | Opens a new, empty record for the same input and subject. The existing record stays. Nothing is copied. |
| **Remove** | Deletes the selected record only. |

| ID | Requirement | Source |
|---|---|---|
| FCI-090 | The three actions shall behave as stated above. Fields that the doctor does not change in Correct shall keep their content exactly. | A8; FWF-050 to FWF-056 |
| FCI-091 | Add another shall open an empty record. It shall not copy the value, state, origin or context of an existing record, and V1 shall offer no other way to copy a record. | C4; I4; API-015; CIN-016 |
| FCI-092 | Correct shall not change which input a record belongs to. A record made under the wrong input is removed and recorded again. | C7 |
| FCI-093 | Each record shall show its subject, input name, state, value with unit, origin, and method, timing or context, so that records of the same input can be told apart. Records with identical content shall both stay. | CIN-016; FWF-052 |
| FCI-094 | When records of the same input and subject differ, all shall stay visible. The interface shall not mark one as correct, latest or preferred. | CIN-016; ECS-020 |

### 25.1 Confirming a record

| ID | Requirement | Source |
|---|---|---|
| FCI-095 | A record shall be confirmed only when it has a state and an origin, contains no ambiguous number (FCI-041) and no contradiction under FCI-038, and, for Other information, contains text. Nothing else shall prevent confirmation. | API-013 to API-015; I2, I4, C2; API-056 |
| FCI-096 | When a record cannot be confirmed, the interface shall say why, next to the field concerned, and shall keep everything entered. | CIN-014; FWF-006 |
| FCI-097 | A validation error from the backend shall be shown at the field its `path` identifies, using the input's name and the subject's label. | API-036; FWF-040, FWF-084 |

### 25.2 Missing, unmapped and unsupported information

| Situation | Handling |
|---|---|
| No record | Nothing is submitted. It is not shown as negative, normal, unknown or outstanding. |
| State Unknown, Nothing recorded, Not assessed or Not applicable | Submitted and shown as that state. |
| Optional field left empty | Omitted. No default is supplied. |
| Input without a graph mapping (10 inputs) | Recorded and submitted in full. The interface states that it has no approved graph mapping. |
| Information without an approved input | Other information. |
| Relationship reported as `UNSUPPORTED` | Not an input error. Presentation belongs to TASK-021. |

| ID | Requirement | Source |
|---|---|---|
| FCI-098 | Missing, unmapped and unsupported information shall be handled as stated in the table above, without adding a clinical meaning. | A9; CIN-006, CIN-009; ECS-024 to ECS-026; API-007, API-025 |

## 26. Representation of the vignettes

The wording follows `infertility-debugger-task.html`. "Woman" is the woman the vignette describes and "Partner" is her partner; they are shown as Female partner and Male partner (Section 5). The seven vignettes contain 62 records.

These rules apply to every row:

- **Values are kept exactly as stated.** They follow FCI-040, so an age or a follicle count of 4 is submitted as a number, and all other values as text. No number, unit, reference range or timestamp is added.
- **Origin is Not established** (`UNRESOLVED`), because the vignettes do not say who reported each fact. The doctor can correct it.
- **Applicability is unanswered**, and so are performance and report availability unless a row states otherwise.
- **The menstrual pattern is Not classified**, because no vignette records a clinician's classification.
- **A laboratory result is loaded with the classification the vignette itself states** (Section 20.1): "mildly raised" as Raised and "low for her age" as Low. The stated words stay the reported result.

#### Vignette 1

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 29 years old | Woman | Age (`person.age`) | Information reported (`POSITIVE`) | 29 | — |
| trying for 14 months | Couple | Time trying to conceive (`couple.trying_duration`) | Information reported (`POSITIVE`) | 14 months | — |
| Periods every 35 to 60 days | Woman | Menstrual pattern (`history.menstrual_pattern`) | Information reported (`POSITIVE`) | Details: Periods every 35 to 60 days | — |
| acne | Woman | Acne (`symptom.acne`) | Reported present (`POSITIVE`) | — | — |
| excess hair growth | Woman | Excess hair growth (hirsutism) (`symptom.hirsutism`) | Reported present (`POSITIVE`) | excess hair growth | — |
| BMI 31 | Woman | Body weight, BMI or weight history (`context.body_weight`) | Information reported (`POSITIVE`) | BMI 31 | — |
| Partner's semen analysis normal | Partner | Semen analysis (`investigation.semen_analysis`) | Result reported (`POSITIVE`) | normal | — |
| Transvaginal ultrasound: polycystic ovarian morphology in both ovaries | Woman | Polycystic ovarian morphology (`imaging.pcom_report`) | Reported present (`POSITIVE`) | polycystic ovarian morphology in both ovaries | Context: Transvaginal ultrasound |
| Total testosterone raised | Woman | Testosterone result (`lab.testosterone_result`) | Result reported (`POSITIVE`) | raised | Classification: Raised. Context: Total testosterone |
| No other blood tests yet | Woman | Other information (`other.information`) | Information reported (`POSITIVE`) | No other blood tests yet | — |

#### Vignette 2

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 24 | Woman | Age (`person.age`) | Information reported (`POSITIVE`) | 24 | — |
| trying for 12 months | Couple | Time trying to conceive (`couple.trying_duration`) | Information reported (`POSITIVE`) | 12 months | — |
| No period for 8 months | Woman | Menstrual pattern (`history.menstrual_pattern`) | Information reported (`POSITIVE`) | Details: No period for 8 months | — |
| runs about 70 km a week | Woman | Diet, exercise and training (`context.reported_diet_exercise_training`) | Information reported (`POSITIVE`) | runs about 70 km a week | — |
| BMI 18 | Woman | Body weight, BMI or weight history (`context.body_weight`) | Information reported (`POSITIVE`) | BMI 18 | — |
| Partner's semen analysis normal | Partner | Semen analysis (`investigation.semen_analysis`) | Result reported (`POSITIVE`) | normal | — |
| Pregnancy test negative | Woman | Pregnancy test result (`test.pregnancy_result`) | Negative (`NEGATIVE`) | negative | — |
| LH low | Woman | LH result (`lab.lh_result`) | Result reported (`POSITIVE`) | low | Classification: Low |
| FSH low | Woman | FSH result (`lab.fsh_result`) | Result reported (`POSITIVE`) | low | Classification: Low |
| Estradiol low | Woman | Estradiol result (`lab.estradiol_result`) | Result reported (`POSITIVE`) | low | Classification: Low |
| Prolactin normal | Woman | Prolactin result (`lab.prolactin_result`) | Result reported (`POSITIVE`) | normal | Classification: Normal |
| TSH normal | Woman | TSH result (`lab.tsh_result`) | Result reported (`POSITIVE`) | normal | — |

#### Vignette 3

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 32 | Woman | Age (`person.age`) | Information reported (`POSITIVE`) | 32 | — |
| trying for 18 months | Couple | Time trying to conceive (`couple.trying_duration`) | Information reported (`POSITIVE`) | 18 months | — |
| Irregular periods for a year | Woman | Menstrual pattern (`history.menstrual_pattern`) | Information reported (`POSITIVE`) | Details: Irregular periods for a year | — |
| milky nipple discharge | Woman | Milky nipple discharge (galactorrhea) (`symptom.galactorrhea`) | Reported present (`POSITIVE`) | milky nipple discharge | — |
| tired | Woman | Other information (`other.information`) | Information reported (`POSITIVE`) | tired | — |
| gaining weight | Woman | Body weight, BMI or weight history (`context.body_weight`) | Information reported (`POSITIVE`) | gaining weight | — |
| often feels cold | Woman | Other information (`other.information`) | Information reported (`POSITIVE`) | often feels cold | — |
| Partner's semen analysis normal | Partner | Semen analysis (`investigation.semen_analysis`) | Result reported (`POSITIVE`) | normal | — |
| Prolactin mildly raised | Woman | Prolactin result (`lab.prolactin_result`) | Result reported (`POSITIVE`) | mildly raised | Classification: Raised |
| No other blood tests yet | Woman | Other information (`other.information`) | Information reported (`POSITIVE`) | No other blood tests yet | — |

#### Vignette 4

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 38 | Woman | Age (`person.age`) | Information reported (`POSITIVE`) | 38 | — |
| trying for 7 months | Couple | Time trying to conceive (`couple.trying_duration`) | Information reported (`POSITIVE`) | 7 months | — |
| Regular cycles, shortened from 29 to 24 days over two years | Woman | Menstrual pattern (`history.menstrual_pattern`) | Information reported (`POSITIVE`) | Details: Regular cycles, shortened from 29 to 24 days over two years | — |
| Partner not yet tested | Partner | Semen analysis (`investigation.semen_analysis`) | Not assessed (`NOT_ASSESSED`) | — | Performance: Not performed. Context: Partner not yet tested |
| AMH low for her age | Woman | AMH result (`lab.amh_result`) | Result reported (`POSITIVE`) | low for her age | Classification: Low |
| FSH raised on cycle day 3 | Woman | FSH result (`lab.fsh_result`) | Result reported (`POSITIVE`) | raised | Classification: Raised. Context: Cycle day 3 |
| Antral follicle count 4 | Woman | Antral follicle count (`assessment.antral_follicle_count`) | Result reported (`POSITIVE`) | 4 | — |

#### Vignette 5

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 31 | Woman | Age (`person.age`) | Information reported (`POSITIVE`) | 31 | — |
| trying for 2 years | Couple | Time trying to conceive (`couple.trying_duration`) | Information reported (`POSITIVE`) | 2 years | — |
| Regular 28-day cycles | Woman | Menstrual pattern (`history.menstrual_pattern`) | Information reported (`POSITIVE`) | Details: Regular 28-day cycles | — |
| Treated for chlamydia at 22 | Woman | Chlamydia treatment (`history.chlamydia_treatment`) | Reported present (`POSITIVE`) | at 22 | — |
| ectopic pregnancy at 27 | Woman | Ectopic pregnancy (`history.ectopic_pregnancy`) | Reported present (`POSITIVE`) | at 27 | — |
| Partner's semen analysis normal | Partner | Semen analysis (`investigation.semen_analysis`) | Result reported (`POSITIVE`) | normal | — |
| Mid-luteal progesterone confirms ovulation | Woman | Progesterone result (`lab.progesterone_result`) | Result reported (`POSITIVE`) | confirms ovulation | Context: Mid-luteal |

#### Vignette 6

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 34 | Woman | Age (`person.age`) | Information reported (`POSITIVE`) | 34 | — |
| trying for 15 months | Couple | Time trying to conceive (`couple.trying_duration`) | Information reported (`POSITIVE`) | 15 months | — |
| Regular 28-day cycles; heavy periods for 2 years | Woman | Menstrual pattern (`history.menstrual_pattern`) | Information reported (`POSITIVE`) | Details: Regular 28-day cycles; heavy periods for 2 years | — |
| Partner's semen analysis normal | Partner | Semen analysis (`investigation.semen_analysis`) | Result reported (`POSITIVE`) | normal | — |
| Mid-luteal progesterone confirms ovulation | Woman | Progesterone result (`lab.progesterone_result`) | Result reported (`POSITIVE`) | confirms ovulation | Context: Mid-luteal |
| Tubes open on hysterosalpingography | Woman | Tubal patency assessment (`investigation.tubal_patency_assessment`) | Result reported (`POSITIVE`) | tubes open | Context: Hysterosalpingography |
| Transvaginal ultrasound: a 3 cm fibroid bulging into the uterine cavity | Woman | Uterine structural findings (`imaging.uterine_structural_report`) | Result reported (`POSITIVE`) | a 3 cm fibroid bulging into the uterine cavity | Context: Transvaginal ultrasound |

#### Vignette 7

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 33 | Woman | Age (`person.age`) | Information reported (`POSITIVE`) | 33 | — |
| trying for 16 months | Couple | Time trying to conceive (`couple.trying_duration`) | Information reported (`POSITIVE`) | 16 months | — |
| Regular cycles | Woman | Menstrual pattern (`history.menstrual_pattern`) | Information reported (`POSITIVE`) | Details: Regular cycles | — |
| severe period pain | Woman | Painful periods (dysmenorrhea) (`symptom.dysmenorrhea`) | Reported present (`POSITIVE`) | severe | — |
| deep pain during intercourse | Woman | Deep pain during intercourse (deep dyspareunia) (`symptom.deep_dyspareunia`) | Reported present (`POSITIVE`) | deep pain during intercourse | — |
| Partner not yet tested | Partner | Semen analysis (`investigation.semen_analysis`) | Not assessed (`NOT_ASSESSED`) | — | Performance: Not performed. Context: Partner not yet tested |
| Mid-luteal progesterone confirms ovulation | Woman | Progesterone result (`lab.progesterone_result`) | Result reported (`POSITIVE`) | confirms ovulation | Context: Mid-luteal |
| AMH normal | Woman | AMH result (`lab.amh_result`) | Result reported (`POSITIVE`) | normal | Classification: Normal |
| Tubes open on contrast ultrasound (HyCoSy) | Woman | Tubal patency assessment (`investigation.tubal_patency_assessment`) | Result reported (`POSITIVE`) | tubes open | Context: Contrast ultrasound (HyCoSy) |

### 26.1 Representation choices (approved, C9)

| Vignettes | Choice | Reason |
|---|---|---|
| 1, 3 | "No other blood tests yet" is Other information. | Listing individual tests as not assessed would add facts the text does not state. |
| 3 | "tired" and "often feels cold" are Other information. | No approved input exists. |
| 4, 7 | "Partner not yet tested" is a semen analysis with Not assessed and Not performed. | An untested partner has had no semen analysis. The approved sources use the same reading (Patient and Couple Case Model Section 12, criterion 6; graph node `SEMEN_ANALYSIS`). |
| 5, 6, 7 | "confirms ovulation" is kept as the progesterone result. No ovulation assessment is created. | A5. |
| 1, 6 | An ultrasound finding does not create a pelvic ultrasound record. | A5. |
| 6, 7 | "Tubes open" is the result of the tubal patency assessment, with performance unanswered. | The catalog has no separate input for this result, and FCI-080 does not allow the performance answer to be filled in. The derived status can still be Performed (Section 34); the answer stays unanswered. |
| 6 | "heavy periods" is part of the menstrual pattern. | The catalog entry includes bleeding pattern. |

| ID | Requirement | Source |
|---|---|---|
| FCI-100 | Each built-in vignette shall load exactly the records in its table, under the rules above. | A10, C5, C9; FWF-015 to FWF-018 |
| FCI-101 | Loaded records shall behave like any other record and shall be open to Correct, Add another and Remove. | FWF-011; D4 |

`fertility-knowledge-graph/specs/vignettes.md` paraphrases some facts, for example "Chlamydia infection" for "Treated for chlamydia". This table keeps the assignment wording.

## 27. Acceptance criteria for clinical search and input

These criteria are numbered separately from Section 11.

- **CI-1** Exactly the 32 inputs and Other information can be browsed. Each input is found by its name and by each of its search terms. No graph node, condition or diagnosis is offered. **FCI-002, FCI-010**
- **CI-2** The input keys in the presentation data equal those of the mapping catalog version it names. Removing or adding a key on one side is detected. Neither the catalog nor the graph is changed. **FCI-003**
- **CI-3** The same search in the same section gives the same inputs in the same order in an empty case, after loading each vignette and after an assessment, without a recommendation. **FCI-011, FCI-012**
- **CI-4** A search without a match selects nothing, says that no approved input in this section matches and that it may belong to another section, and points to Other information. **FCI-013, FCI-014**
- **CI-5** No text at entry says that an input is relevant, applicable or used in the assessment because it is available, grouped or mapped. No name, description or search term contains a threshold. **FCI-001, FCI-004, FCI-005**
- **CI-6** Each section offers exactly the inputs of Section 18: 30 for the Female partner, 16 for the Male partner and 1 for the Couple, and Other information in each. **FCI-020, FCI-021, FCI-023**
- **CI-7** Before semen analysis is confirmed, the interface states that the male partner provides the specimen. **FCI-022**
- **CI-8** `NEGATIVE` is offered for exactly the nine inputs in Section 19, as Reported absent for eight and Negative for the pregnancy test. The other five states can be recorded, shown, corrected and submitted for every input and for Other information. No state is preselected. A record with Nothing recorded differs from no record. **FCI-030, FCI-031, FCI-032**
- **CI-9** While a record with a value is edited, changing its state to each other offered state leaves the value and all other fields unchanged. **FCI-033**
- **CI-10** A semen analysis reported as "normal" is submitted with state `POSITIVE` and value "normal", and is shown as "Result reported" and "normal". The words positive and abnormal do not appear for it. Without a result, the interface says that none has been entered. A negative pregnancy test is submitted as `NEGATIVE` and shown as "Negative", and a reported absence of polycystic ovarian morphology as "Reported absent". **FCI-034 to FCI-037**
- **CI-11** `5.20` and `5,20` are submitted with their original text and a number equal to it. "low" and "<0.5" are submitted as text. **FCI-040**
- **CI-12** `1,234` cannot be confirmed as a number until the doctor clarifies it, and the entry is kept. **FCI-041, FCI-095**
- **CI-13** A number can be confirmed and submitted without a unit or range, and a unit and range can be recorded and are submitted as entered. No statement of normal, abnormal, high or low appears, and no value is rejected as implausible. **FCI-042 to FCI-045**
- **CI-14** Entering "35 to 60 days" as menstrual details leaves the pattern Not classified, and the record can be confirmed. Each classification is submitted only after the doctor selects it, is shown without a definition, and can have its own origin. **FCI-050 to FCI-053**
- **CI-15** No record the doctor creates, including through Add another and as Other information, can be confirmed without an origin. None is preselected or suggested, and Not established is submitted as `UNRESOLVED` only when selected. Records of a loaded vignette carry `UNRESOLVED`, and loading one does not change what a new record shows. **FCI-060, FCI-061, FCI-095**
- **CI-16** A date entered without a time is shown and submitted unchanged as text, and the request contains no timestamp for it. **FCI-062 to FCI-064**
- **CI-17** Other information is submitted unchanged and returned as `OUT_OF_CONTRACT`. The privacy warning and the statement that it is not used in the assessment are visible. Two separate records can be kept. **FCI-070 to FCI-075**
- **CI-18** Answering any one investigation question leaves the others unanswered. The three investigation questions appear only for the eight investigation inputs. **FCI-080, FCI-081**
- **CI-19** Recording a prolactin result creates no prolactin measurement, and the reverse. The result may be named as related, with the statement that it does not show that the complete investigation was performed. **FCI-082**
- **CI-20** Contradictory investigation answers stay as entered and lead to the errors the backend returns, shown at the field concerned with the input's name and the subject's label. **FCI-083, FCI-097**
- **CI-21** Correct opens the current content and changes only the edited fields of that record. Add another opens an empty record, and no function copies a record. Remove deletes one record. The input of a record cannot be changed. **FCI-090 to FCI-092**
- **CI-22** Two records of the same input that differ in one field can be told apart, two identical records both stay, and none is marked as preferred. **FCI-093, FCI-094**
- **CI-23** An entry that cannot be confirmed says why at the field concerned and keeps everything entered. Omitting any optional field does not prevent confirmation. **FCI-095, FCI-096**
- **CI-24** Each of the seven inputs without a graph mapping can be recorded in full, is submitted, and is identified as having no approved graph mapping. Empty optional fields are omitted from the request. **FCI-098**
- **CI-25** Loading each vignette gives exactly the records in Section 26, and each can be corrected, added to and removed. The backend accepts all seven cases. **FCI-100, FCI-101**
- **CI-26** A record with a value and the state Nothing recorded, Not assessed or Not applicable cannot be confirmed. The interface names the contradiction and keeps both the state and the value. **FCI-038**
- **CI-27** Choosing Not applicable for an investigation, or Report available without a result, shows which other answer is needed. The interface does not fill it in. If the record is confirmed anyway, the backend's error is shown and nothing is lost. **FCI-039**
- **CI-28** An age is submitted as `POSITIVE` and shown as "Information reported". The words positive and abnormal do not appear for it. **FCI-046**
- **CI-29** The classification is offered for exactly the six results in Section 20.1, with the label and explanation of FCI-056, and starts as Not classified. Entering "low", or a number outside its reference range, leaves it Not classified, and the record can be confirmed. **FCI-054 to FCI-056**
- **CI-30** `5.20` with a unit, a range and Raised is submitted with `reportedDetails` `5.20`, `classification` `RAISED`, and the unit and range as entered. Changing or removing the classification leaves the entry unchanged. **FCI-057, FCI-059**
- **CI-31** "low-normal" is kept as entered and submitted without a classification. **FCI-058**

## 28. Limitations and open points of this contribution

### 28.1 Limitations

- Not every mapped input leads to an evaluated relationship in V1. Those with an approved condition are menstrual pattern, dysmenorrhea, deep dyspareunia, chlamydia treatment, ectopic pregnancy, polycystic ovarian morphology and the six results in Section 20.1.
- No vignette has a menstrual classification, so the relationship that depends on it stays indeterminate until the doctor selects one.
- The backend also reports a missing unit and reference range for numbers such as an age or a follicle count. TASK-021 must word this neutrally.
- The privacy warning cannot prevent a doctor from entering identifying information in free text.
- "Information reported" extends the meaning of `POSITIVE` in the Clinical Input Model (Section 19.3).
- There are no structured timestamps. Dates and times are context text (FCI-064).
- A record cannot be copied (FCI-091).
- The application does not read the meaning of entered text. A record with the state Reported present and the text "denies pain" is evaluated by its state.

### 28.2 Unresolved matters

These two matters stay open. They do not affect the approval of this contribution.

| Matter | Condition |
|---|---|
| The meaning of `POSITIVE` for reported results differs between approved specifications (Section 19.4). | To be resolved before any investigation result mapping is approved |
| Previously established diagnoses and treatments have no approved input. They can only be recorded as Other information. | Needs a separate Project Owner decision and an approved change to the mapping catalog |

# Assessment Results (TASK-021 contribution)

**Approved by the Project Owner on 2026-12-23, including the two limitations in Section 41.1 that Section 41.2 E names.**

## 29. Scope and sources

This contribution defines how a returned assessment is presented to the doctor. It builds on Sections 1–28 and does not change them. It adds no reasoning: everything shown comes from the assessment response, the current case, or approved fixed wording. Layout, visual design, saved outputs and reports are outside its scope.

In the **Source** column, "B1" to "B3" are Project Owner directions of 2026-12-23, recorded in `tasks.md` under TASK-021. "Proposed" marks behavior that no earlier approved source stated; the Project Owner approved it with this contribution.

## 30. Parts of a result

A result is divided into Female partner, Male partner and Couple-level findings. Each of these sections has the first six parts below. Graph coverage, limitations and evidence concern the whole assessment and follow in a last section. The notice of evaluated causes (Section 31.3) stands above all candidates.

| Part | Content | Response property |
|---|---|---|
| Provisional candidates | Possible causes in two groups, and a separate contextual list | `candidates` |
| Findings derived by the application | Intermediate findings the graph derives from a record, such as ovulatory dysfunction | `relationships.reached[].derivedConceptId` |
| Unresolved information | Questions the assessment could not settle | `coverage.unresolvedTargets`; relationships with outcome `INDETERMINATE` |
| Missing or uncertain information | Records that establish no finding | `inputs` with `INFORMATION_NOT_ESTABLISHED` |
| Investigations | Investigations linked to an unresolved question, by status; only Outstanding ones are suggestions | `investigations` |
| Use of recorded information | Every record and what was done with it, including contradictory investigation records | `inputs`, `validationIssues`, `investigationRecordConflicts` |
| Evaluated causes | Which causes this version can evaluate | `causeCoverage` |
| Graph coverage | Combinations of investigations and what they do not cover | `coverage` |
| Limitations and evidence | What the assessment cannot say, and its sources | `limitations`, `graphEdges` |

| ID | Requirement | Source |
|---|---|---|
| FAR-001 | These parts shall be presented separately and named, so that a provisional candidate, unresolved information, missing information and a suggestion cannot be mistaken for one another. | B2; ECS-018, NSP-005 |
| FAR-002 | The interface shall show what the backend returned. It shall not add, remove, merge, reorder by importance, or reinterpret a candidate, outcome, suggestion or limitation. | FWF-002; API-024; DR-003; B3 |
| FAR-003 | A part without content shall say so. It shall not be left out or shown as a normal or reassuring result. | B1; ECS-025; empty-part statement proposed |
| FAR-004 | A concise explanation shall come first and the detailed reasoning shall be available from it. The concise explanation shall be understandable without knowing the graph. | ECS Section 10 |
| FAR-005 | No score, rank number, percentage, probability, likelihood wording, or graphical substitute such as a bar or confidence color shall appear. | DR-005, DR-006; ECS-014; API-026 |
| FAR-006 | Every candidate, relationship, derived finding, open question, suggestion and record shall appear in the section of the subject the backend returned for it, with the labels of Section 5. It shall not be moved to another section. Results for different subjects shall not be combined. | P3; FWF-040; ECS-003; DR-020 |
| FAR-007 | The provisional statement (FWF-090) and the marking of a stale result (FWF-065) shall apply to every part of the result. | FWF-065, FWF-090 |

## 31. Candidates

| Shown as | `category` and `contextCategory` |
|---|---|
| Graph-supported provisional candidates | `GROUP_1_GRAPH_SUPPORTED_PROVISIONAL` |
| Candidates requiring clarification | `GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION` |
| Contextual: Structural or unsupported | `CONTEXTUAL`, `STRUCTURAL_OR_UNSUPPORTED` |
| Contextual: No current graph-supported support from evaluated findings | `CONTEXTUAL`, `NO_CURRENT_GRAPH_SUPPORTED_SUPPORT` |
| Contextual: Not evaluable | `CONTEXTUAL`, `NOT_EVALUABLE` |

| ID | Requirement | Source |
|---|---|---|
| FAR-010 | The first group shall be shown before the second. The contextual list shall be separate from both and shall not look like a third rank. | DR-026, DR-029 |
| FAR-011 | Candidates within a group shall be shown as unranked. The interface shall say that their order has no clinical meaning and shall not say that they are equally likely. | DR-023; ECS-008; API-026 |
| FAR-012 | When the first group is empty, the interface shall say that no candidate has graph support in this assessment, followed by the first sentence of M20. It shall not present the first entry of another group as the leading candidate. | DR-027; B2; statement proposed; M20 added 2026-12-24 |
| FAR-013 | A candidate requiring clarification shall not be described as unlikely, and a contextual candidate shall not be described as suspected, excluded or ruled out. | ECS-007; DR-033 to DR-035 |
| FAR-014 | The contextual list shall explain that a candidate appears there because recorded information is connected to it in the graph, and that this says nothing about whether the recorded result was normal or abnormal. A cause named on a card under FAR-093 stays in this list. | ECS-024, ECS-026; DR-035; statement proposed; last sentence 2026-12-24 |
| FAR-015 | Supporting relationships and records shall be listed, never counted or summed. Relationships that rest on the same records shall be shown as one basis. A logical group shall not appear as support in addition to its members. | DR-007, DR-018, DR-019; API-032 |

| FAR-019 | When a relationship rests only on risk history or another qualification that its graph description states, the concise explanation shall include that statement. The card shows the returned `shortDescription` unchanged, and the detail shows the complete `description`. The interface shall not shorten a description itself. If `shortDescription` is `null` for a relationship on a card, it shall show the complete description. For tubal factor infertility supported by chlamydia or ectopic pregnancy history, it shall say that the basis is risk history and not demonstrated tubal obstruction. | Project Owner authorization for TASK-036, 2026-12-23; ECS-013; amended by the Project Owner, 2026-12-24; ECS-032; API-068 |

FAR-014 matters in practice: a semen analysis reported as "normal" places Male-factor infertility in the contextual list, because V1 does not interpret the result.

### 31.1 Candidates that concern both partners

The backend returns one entry and one group for each candidate, even when records of both partners are connected to it.

| ID | Requirement | Source |
|---|---|---|
| FAR-090 | A candidate shall appear in the section of every person whose reasoning it contains, with the support, relationships and records of that person only. | P3; DR-020 |
| FAR-091 | A candidate shall be shown as graph-supported, or as requiring clarification, only for a person whose own records put it there. For the other person it shall be shown under "Grouped by the other partner's records", with what was returned for that person. | P3; FAR-006 |

### 31.2 Unexplained infertility

The backend presents Unexplained infertility by policy (`PARALLEL_UNRESOLVED_COUPLE_CANDIDATE`) whenever a relationship relevant to it was reached for either partner. It has no support in V1.

| ID | Requirement | Source |
|---|---|---|
| FAR-016 | The entry shall state that it is listed because relevant information was recorded, that it is unresolved, and that it is neither supported nor established. | API-027; ECS-001; approved decision D7.4 |
| FAR-017 | An entry in `support` of kind `D7_4_POLICY_PRESENTATION` shall not be shown as support. | API-027; REST API contract Section 7.4 |
| FAR-049 | Unexplained infertility shall be shown separately from the other candidates, as contextual and explicitly unresolved. It shall never be presented as graph-supported, as a confirmed diagnosis or as a leading candidate. It shall be the last candidate shown, in the Couple-level findings. This shall hold even if the returned group, marker or support changes, so the interface shall recognize it by its marker or by its graph node. The group the backend returned is unchanged. | Project Owner approval of TASK-021, 2026-12-23; P5 |
| FAR-018 | The explanation shall use the partner-level reasoning and limitations of the candidate. `policyRelationships` shall not be used alone to say that a relationship was not reached, because it describes the couple subject only. | API-030, API-031; ECS-005; observed response, proposed |

### 31.3 Candidate card, connected causes and evaluated causes (added 2026-12-24)

| ID | Requirement | Source |
|---|---|---|
| FAR-092 | A graph-supported candidate shall show, without opening further detail and in this order: its name; M18a; M18b; "Based on" with each supporting record and its short relationship description, a recorded classification shown apart from the reported details, and any separate origin or note of that classification (`classificationProvenance`); "What the source says" with the passages of `sourceSummaries` and their citations; and M19 for each connected cause. | ECS-031; Project Owner decision, 2026-12-24 |
| FAR-093 | Each cause in `unevaluatedConnectedCauses` shall be shown with M19, visibly apart from the support, the candidates and the suggestions. The complete text of M19 shall be used, never a shorter form. It shall not look like a candidate, a warning or something to do. Its relationships shall be available in the detail. | ECS-033; DR-038 |
| FAR-094 | M20 shall be shown above the candidates of every result, without opening further detail. Its lists shall be built from `causeCoverage`, and an empty list shall be left out together with its introduction. The causes shall be shown in the returned order, which is graph order. The interface shall not hold its own list of causes. | ECS-034; API-063 |

The cards never show a passage or a cause of the other partner (FAR-006, FAR-090).

## 32. Explanation of a candidate

| Level | Content |
|---|---|
| Concise | For a graph-supported candidate, the card of FAR-092. For every candidate: name; group; for each subject, the records and relationships behind it; what remains unresolved; that it is provisional |
| Detail | For each relationship: the record as entered, the graph concept, the path including derived findings, the relationship and its direction, its description, the outcome, its limitations, and its evidence |

| ID | Requirement | Source |
|---|---|---|
| FAR-020 | Every candidate shall have both levels. A graph-supported candidate shall name every satisfied supporting relationship and the records behind it. The complete graph description, all evidence, qualifications and source references stay in the detail. | ECS-001, ECS-002, ECS-004; DR-022; amended 2026-12-24 |
| FAR-021 | Outcomes other than satisfied shall stay visible in the explanation, including for a graph-supported candidate. | ECS-005; DR-032 |
| FAR-022 | A relationship that was not satisfied shall be shown as such. It shall not be called evidence against the candidate. | ECS-017; DR-014; GES-030 |
| FAR-023 | A record shall be shown with its value as entered, its state label from Section 19, its subject and its origin. The raw value `POSITIVE` shall never be shown to the doctor as "positive" for a record that uses Result reported or Information reported. | I3, C3, C6; ECS-015 |
| FAR-024 | A finding derived by the application shall be labeled as derived and shall name the record it comes from. It shall not appear as a recorded finding or a diagnosis. | GES-031; ECS Section 3.4 |
| FAR-025 | Conflicting records shall be shown together where a relationship used them, and none shall be marked as correct. | ECS-020; GES-034 |

## 33. Relationship outcomes

| `outcome` | Shown as | Shall not suggest |
|---|---|---|
| `SATISFIED` | Condition met | A diagnosis |
| `NOT_SATISFIED` | Condition not met | That the candidate is excluded |
| `INDETERMINATE` | Could not be determined | Negative, normal or unlikely |
| `NOT_EVALUABLE` | Does not apply | Missing or negative |
| `UNSUPPORTED` | Not evaluated: outside what this version supports | Normal, negative, or an input error |
| Not reached | Not reached | Any of the above |

These six labels are approved wording.

| ID | Requirement | Source |
|---|---|---|
| FAR-030 | The five outcomes and not reached shall be shown distinctly and with the same labels everywhere. | ECS-018; API-030, API-031 |
| FAR-031 | For a relationship that could not be determined, the interface shall show the records concerned, including a menstrual pattern that is Not classified. It shall name a reason only when a returned limitation code states it. | ECS Section 6; FWF-002; B3 |
| FAR-032 | An unsupported relationship shall be described as a limit of the application. | ECS-024, ECS-026 |
| FAR-033 | Relationships that were not reached shall be available in the detail only and shall not be shown as missing information. | API-031; FWF-046 |

## 34. Investigations

Amended on 2026-12-24. The backend returns one status for each investigation, person and open question. Next-Step Prioritization Section 3.1 defines the statuses and their precedence; the interface does not derive them. The status is read from each question's own target, never from another question of the same investigation (API-070).

| Shown as | Returned as | Text |
|---|---|---|
| Outstanding | `OUTSTANDING` | M11 |
| Applicability question | `APPLICABILITY_QUESTION` | M12 |
| Record unclear | `RECORD_UNCLEAR` | One text for each returned reason: M13 for `RECORDS_CONTRADICT`, M14 for `RELATED_RESULT_RECORDED`, M15 for `PERFORMANCE_UNKNOWN` or `PERFORMANCE_NOT_RECORDED` (once) |
| Performed | `PERFORMED` | M16 |
| Not applicable | `NOT_APPLICABLE` | M17 |
| Not evaluable | An entry of `unresolvedTargets` with `discoverable` `false` (API-071). A question without an entry is not open and is not shown as Not evaluable. | M2; no investigation is named |

| ID | Requirement | Source |
|---|---|---|
| FAR-040 | Each returned investigation shall be shown once for each person and status, with every question it is linked to, the relationship, the evidence, and the recorded applicability, performance, report and state as separate facts. An unanswered performance question shall be shown as unanswered, also when the status is Performed. Related results shall be shown apart from these facts and named as related. | ECS-009, ECS-010, ECS-021; NSP-016, NSP-022; API-065, API-066 |
| FAR-041 | The statuses shall be shown in separate named groups in the order of the table. Only Outstanding investigations shall be called suggestions. No investigation shall appear in two groups for the same person and question. | NSP-005, NSP-032; REST API contract Section 7.5 |
| FAR-042 | A suggestion shall be described as an investigation linked in the graph to an unresolved question. It shall not be called recommended, necessary, urgent, first, next or best, and the interface shall say that it is not an instruction to order it. | API-028; NSP-013, NSP-020; ECS-028 |
| FAR-043 | Several suggestions shall be shown side by side as parallel. Their order shall be stated to have no clinical meaning. | NSP-014, NSP-015 |
| FAR-044 | The interface shall not suggest repeating an investigation, also when it was performed without an interpreted result, or when an earlier one did not address the question. | NSP-008, NSP-036 |
| FAR-048 | When a question is open only because both partners are being evaluated (`PARTNER_EVALUATION`), the interface shall say so with M10 wherever the question or its suggestion is shown, and shall name the person the investigation concerns. | NSP-031; Project Owner decision, 2026-12-23; wording proposed |
| FAR-095 | Each entry of `investigationRecordConflicts` shall be shown with M13 at the records concerned, in every part that lists them. It shall say what the records disagree about, mark none as correct, and not look like an error the doctor must fix. It shall appear whether or not a question is open, and shall not lead to a suggestion or an open question. | NSP-035; API-067; FWF-052 |
| FAR-096 | The interface shall not state that a performed investigation did or did not address a question. No input for this exists (Clinical Input Model Section 13.3). | NSP-036; CIN-024 |

### 34.1 No suggestion

M1 is shown whenever no investigation is Outstanding for anyone in the case.

| Situation | How it is recognized | Shown |
|---|---|---|
| Nothing unresolved was identified | No entry in `unresolvedTargets` | M1 |
| An unresolved question has no approved investigation link | `discoverable` is `false` | M2, and M1 if nothing is Outstanding |
| An unresolved question has linked investigations, but none is Outstanding | `discoverable` is `true` and no target has the status `OUTSTANDING` | The status of each linked investigation, and M1 if nothing is Outstanding |

M3 is withdrawn. The status and its text now say what is not established.

| ID | Requirement | Source |
|---|---|---|
| FAR-045 | When no investigation is Outstanding, the interface shall say that this does not mean that no investigation is needed. This shall be visible without opening further detail. | B1; API-020; ECS-025 |
| FAR-046 | The three situations shall be told apart as in the table. More than one may apply to the same result. | B1, B2; API-055 |
| FAR-047 | The interface shall not name an investigation that the backend did not return, including in M2. | FWF-076; NSP-003; B3 |

## 35. Graph coverage

| ID | Requirement | Source |
|---|---|---|
| FAR-050 | Every unresolved question in `unresolvedTargets` shall be shown with its subject, the records behind it, and whether an approved investigation link exists. | NSP-021; API-055; ECS-011 |
| FAR-051 | Alternatives shall be shown with the questions they cover. Alternatives marked `tied` shall be shown as tied, and all of them shall be shown. | API-029; NSP-024 |
| FAR-052 | Coverage shall be described as a property of the graph and not as the best or smallest set of tests for the patient. | NSP-025; ECS-011 |
| FAR-053 | A combination covers only the unresolved questions that have an approved investigation link. The questions it does not cover shall be named with it. When the backend reports that no complete combination exists, the interface shall say so and shall still show any suggestions. Combinations contain only Outstanding investigations. | NSP Section 8.1; ECS-011, ECS-025; naming of uncovered questions proposed |

## 36. Recorded, missing and uncertain information

| Returned for a record | Shown as |
|---|---|
| `MAPPED`, with reached relationships that are all `NOT_EVALUABLE` because they do not apply to this partner (the record is in `excludedInputIds`) | Recorded. The approved graph relationships of this input do not apply to this partner, so not used. |
| `MAPPED`, with at least one other reached relationship whose outcome is not `UNSUPPORTED` | Evaluated, with that outcome |
| `MAPPED`, with reached relationships that are all `UNSUPPORTED` | Connected to the graph, but not evaluated in this version |
| `MAPPED`, without reached relationships | Connected to the graph, but no relationship starts from it in this assessment |
| `UNMAPPED` | Recorded. No approved graph mapping, so not used. |
| `OUT_OF_CONTRACT` | Other information. Not an approved clinical input, so not used. |

| ID | Requirement | Source |
|---|---|---|
| FAR-060 | Every record shall appear in the result with one of these descriptions. "Evaluated" shall not imply support. A record shall not be described as used because an unsupported relationship lists it in `contributingInputIds`. | API-025; ECS-024, ECS-025; labels proposed |
| FAR-061 | Records that establish no finding shall be shown with their own state label. Unknown, Nothing recorded, Not assessed and Not applicable shall not be merged into one label. | ECS-015, ECS-016, ECS-019 |
| FAR-065 | A record that an investigation was not performed shall be named among the missing information with its person, whatever its status is. It shall not be described as a finding about that person. | ECS-019; NSP-003; proposed; amended 2026-12-24 |
| FAR-062 | Information that was never recorded shall not be listed as missing for a person. The interface shall state once, for the whole result, that information that was not recorded is not treated as normal or negative. | FWF-046, FWF-056; CIN-006; statement proposed |
| FAR-063 | A value shall be shown as entered, next to its unit and reference range as entered. The application shall not mark it as normal, abnormal, high, low, inside or outside the range. A classification recorded by the doctor shall be shown separately, labeled as recorded. | FCI-044; API-053; CIN-017 |
| FAR-064 | Entries in `validationIssues` shall be stated neutrally as facts about the record, such as "No unit was entered". They shall not be presented as errors or as something the doctor must supply, because the backend reports them for every number, including an age or a follicle count. | API-017; FWF-082; REST API contract Section 7.3 |

## 37. Evidence and identifiers

| ID | Requirement | Source |
|---|---|---|
| FAR-070 | Each relationship shown shall lead to its description and evidence: source identifier, document, year, version, locator, passage summary, and DOI, PMID or URL where recorded. Graph text shall be shown exactly as returned. | ECS-012; REST API contract Sections 7.9 and 8.2 |
| FAR-071 | Evidence shall be described as support for the relationship in general, not for the patient having a condition. | ECS-013; GES-038 |
| FAR-072 | The interface shall say that the application did not open the sources and that no approved classification of evidence certainty exists. | API-033, API-035; ECS Section 5 |
| FAR-073 | The recorded evidence status shall appear in the detail as "Status recorded in the graph", without a color or symbol suggesting certainty. | ECS Sections 5 and 15; proposed |
| FAR-074 | Incomplete evidence shall be shown as a limitation of traceability. It shall not change how a candidate or outcome is presented. | API-034; ECS Section 9 |
| FAR-075 | The doctor shall be able to open a recorded source URL. It shall open only on the doctor's action, separately from the application, and only for a web address (`http` or `https`). The case and the result shall stay as they are, and nothing from them shall be added to the address. | TASK-024 source-opening decision of 2026-12-21; FWF-003; separate opening proposed |
| FAR-076 | The citation shall stay visible whether or not the source opens. The interface shall not claim that opening succeeded or that a source was checked. | TASK-024; API-033 |
| FAR-077 | Relationship and source identifiers such as E052 and SRC-008 shall be visible in the detail and shall not be needed to understand the concise explanation. Response-only labels such as `traceId` shall not be presented as references. | ECS-030; REST API contract Section 7.7; placement proposed |

## 38. Limitations and fixed wording

### 38.1 Limitation codes

| Code | Shown with | Meaning conveyed |
|---|---|---|
| `PROVISIONAL_DECISION_SUPPORT_ONLY` | Whole result; candidate | Provisional; supports the doctor's decision |
| `EVIDENCE_SOURCES_NOT_OPENED` | Evidence | The application did not open the sources |
| `NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION` | Evidence | No approved classification of certainty is available |
| `INPUT_UNMAPPED` | Record | No approved graph mapping |
| `INPUT_OUT_OF_CONTRACT` | Record | Not an approved clinical input |
| `SUBJECT_UNRESOLVED` | Record | The person is not established, so the record was not used |
| `INFORMATION_NOT_ESTABLISHED` | Record; relationship | The record establishes no finding |
| `RELATIONSHIP_INDETERMINATE` | Relationship; candidate | Could not be determined |
| `RELATIONSHIP_UNSUPPORTED` | Relationship; candidate | Outside what this version supports |
| `RELATIONSHIP_NOT_EVALUABLE` | Relationship; candidate | Does not apply |
| `DIFFERING_RECORDS_INDETERMINATE` | Relationship | Records differ, so it could not be determined |
| `GROUP_MEMBER_NOT_REACHED` | Logical group | Part of the group was not reached |
| `EVIDENCE_METADATA_INCOMPLETE` | Evidence | The citation is incomplete |
| `SOURCE_NOT_REGISTERED` | Evidence | The source is not in the registry |
| `SOURCE_REGISTRY_ENTRY_INCOMPLETE` | Evidence | The registry entry is incomplete |
| `SOURCE_LOCATION_NOT_RECORDED` | Evidence | No location is recorded |
| `APPLICABILITY_UNKNOWN` | Investigation record | Whether it applies is not established |
| `PERFORMANCE_UNKNOWN` | Investigation record | Whether it was performed is not established |
| `REPORT_UNAVAILABLE` | Investigation record | The report cannot be accessed |
| `RESULT_INTERPRETATION_NOT_APPROVED` | Investigation record | A result is recorded, but this version does not interpret it |
| `TIMING_NOT_RECORDED` | Investigation record | No time is recorded |
| `NOT_AN_INSTRUCTION_TO_ORDER` | Suggestion | Not an instruction to order |
| `GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY` | Coverage | Describes the graph, not the best tests |
| `TARGET_WITHOUT_APPROVED_INVESTIGATION` | Unresolved question | No approved investigation link |
| `NO_COMPLETE_COVERAGE_COMBINATION` | Coverage | No complete combination is available |

| ID | Requirement | Source |
|---|---|---|
| FAR-080 | Every returned limitation shall be shown with the item it concerns, using its code to select fixed wording with the meaning above. Backend message text shall not be used. | ECS-025; FWF-083; REST API contract Section 8.2 |
| FAR-081 | An unrecognized limitation code shall be shown as an additional limitation, with its code. It shall not be hidden. | ECS-025; proposed |
| FAR-082 | A limitation shall not be available only through color, a symbol, or a pointer action such as hovering. | Proposed |

Because V1 offers no structured timestamps (FCI-064), `TIMING_NOT_RECORDED` can appear although the doctor entered a date as context text. Its wording shall refer to a structured time and shall not say that no date was given.

### 38.2 Approved messages

| ID | Text |
|---|---|
| M1 | No investigation was suggested. This does not mean that no investigation is needed. |
| M2 | This question remains unresolved. This version has no approved investigation link for it. |
| M3 | Withdrawn on 2026-12-24. |
| M4 | No possible cause has graph support in this assessment. This does not exclude any cause. |
| M5 | Listed because information relevant to it was recorded. It is unresolved, and it is neither supported nor established. |
| M6 | Connected to recorded information, but not evaluated in this version. This does not show whether the recorded result was normal or abnormal. |
| M7 | The order within this group has no clinical meaning. |
| M8 | Information that was not recorded is not treated as normal or negative. |
| M9 | This result has no recorded classification, so it was not evaluated. This does not show whether it was normal or abnormal. |
| M10 | This question is open because both partners are being evaluated. No recorded finding points to it. |

Approved on 2026-12-24. `{…}` is replaced by returned names or the recorded result.

| ID | Shown for | Text |
|---|---|---|
| M11 | Outstanding | Recorded as applicable and not performed. Linked in the graph to this question. This is not an instruction to order it. |
| M12 | Applicability question | {Test} is linked in the graph to this question. Does it apply to the {partner}? This is a question, not a recommendation. |
| M13 | Record unclear: contradiction; data-consistency warning | The records for this investigation contradict each other. All are shown, and none is preferred. |
| M14 | Record unclear: related result | A related result is recorded: {result}. It does not show that the complete investigation was performed, or that this question was assessed. |
| M15 | Record unclear: performance | It is not established whether this investigation was performed. |
| M16 | Performed | Recorded as performed. This does not establish that this question was assessed. This version does not interpret the result recorded with this investigation. |
| M17 | Not applicable | Recorded as not applicable. *With a related result, also:* A related result is also recorded: {result}. |
| M18a | Candidate card | Provisional. Not a diagnosis. |
| M18b | Candidate card | At least one recorded finding matches a relationship in the graph. This does not mean that diagnostic criteria are met or that other causes have been excluded. |
| M19 | Connected cause on a card | {Cause} is connected to findings in this case but cannot be evaluated by this version. This does not indicate that {Cause} is present or suspected, and it has not been excluded. |
| M20 | Notice of evaluated causes | The text of Explainability and Clinical Safety Section 3.8. With M4, only its first sentence is repeated: "This version evaluates only some possible causes." |

In M19, `{Cause}` is the abbreviation at the end of the graph name, or the complete name if there is none. For POI the text is: "POI is connected to findings in this case but cannot be evaluated by this version. This does not indicate that POI is present or suspected, and it has not been excluded."

If a related result has no text to show, M14 and M17 name the input instead. The last sentence of M16 is shown only when a result is recorded with the investigation, as defined in Clinical Input Model Section 13.2. A related result never causes it.

M4 applies to FAR-012, M5 to FAR-016, M6 to contextual candidates that are Structural or unsupported (FAR-014), M7 to FAR-011 and FAR-043, and M8 to FAR-062. M9 applies to FAR-060, for each result of Section 20.1 that has no classification, and M10 to FAR-048.

## 39. Results of the seven vignettes

These tables record what the backend returned on 2026-12-23 with graph 2.2.0. They are the basis for checking the presentation, not a clinical validation. Unexplained infertility appears among the candidates requiring clarification in every vignette, by policy, and is left out of the tables.

### 39.1 As loaded under Section 26

| # | Graph-supported | Requiring clarification | Unresolved questions with an approved investigation link | Unresolved questions without one |
|---|---|---|---|---|
| 1 | Polycystic ovary syndrome (PCOS) | None | None | Ovulatory dysfunction; PCOS |
| 2 | None | Functional hypothalamic amenorrhea (FHA) | None | FHA; Ovulatory dysfunction |
| 3 | Hyperprolactinemia | None | Hyperprolactinemia | Ovulatory dysfunction |
| 4 | Diminished ovarian reserve | None | Diminished ovarian reserve; Male-factor infertility (partner) | Ovulatory dysfunction |
| 5 | Tubal factor infertility | None | Tubal factor infertility | Ovulatory dysfunction |
| 6 | None | None | None | Ovulatory dysfunction |
| 7 | Endometriosis | None | Endometriosis; Male-factor infertility (partner) | Ovulatory dysfunction |

| # | Contextual: Structural or unsupported | Contextual: No current graph-supported support |
|---|---|---|
| 1, 3 | FHA; Male-factor infertility; Premature ovarian insufficiency (POI) | None |
| 2, 5 | Male-factor infertility; POI | None |
| 4 | Male-factor infertility; POI | FHA |
| 6 | Male-factor infertility; POI; Tubal factor infertility | None |
| 7 | Male-factor infertility; POI; Tubal factor infertility | Diminished ovarian reserve |

- As loaded, no vignette leads to a suggestion, because applicability is unanswered (Section 8).
- After the amendment of 2026-12-24, the open questions with an approved link have these statuses. The questions without one are Not evaluable. The candidate groups do not change.

| # | Question | Investigation | Status as loaded |
|---|---|---|---|
| 3 | Hyperprolactinemia | Prolactin measurement | Record unclear: related prolactin result |
| 4 | Diminished ovarian reserve | Ovarian reserve assessment | Record unclear: related AMH result |
| 4, 7 | Male-factor infertility (partner) | Semen analysis | Applicability question |
| 5 | Tubal factor infertility | Tubal patency assessment | Applicability question |
| 7 | Endometriosis | Pelvic ultrasound | Applicability question |

- In vignettes 4 and 7, Male-factor infertility is an open question for the partner only because both partners are being evaluated (M10). It is not a candidate.
- In vignette 6, the fibroid is connected to the graph but supports no candidate. It is shown under the use of recorded information (Section 36).

### 39.2 After the doctor's answers

| # | Doctor's answer | Result |
|---|---|---|
| 1 | Classifies the menstrual pattern as Oligomenorrhea. This is the doctor's interpretation of "Periods every 35 to 60 days", not a fact the vignette states. | PCOS gains further support; Ovulatory dysfunction is no longer open |
| 2 | Classifies the menstrual pattern as Amenorrhea | FHA and PCOS are supported and tied (FAR-011) |
| 4, 7 | Semen analysis applies to the partner, not performed | Suggestion: semen analysis for the partner |
| 5 | Tubal patency assessment applies, not performed | Suggestion: tubal patency assessment |
| 7 | Pelvic ultrasound applies, not performed | Suggestion: pelvic ultrasound |

If applicability is answered as unknown, the investigation is an Applicability question and not a suggestion. The [seven reports](../../vignette-assessments/README.md) use the menstrual classifications above and unknown applicability.

## 40. Acceptance criteria for assessment results

These criteria are numbered separately from Sections 11 and 27.

- **RS-1** For each vignette, the three subject sections and the parts of Section 30 can be told apart, contain what Section 39 lists, and a part without content says so. **FAR-001, FAR-002, FAR-003**
- **RS-2** The concise explanation contains no identifier that is needed to understand it. Relationship and source identifiers are in the detail, and `traceId` values are not presented as references. **FAR-004, FAR-077**
- **RS-3** No result contains a score, rank number, percentage, likelihood wording, bar or confidence color. **FAR-005**
- **RS-4** Results of the two people are not combined, and each appears under the label of the subject the backend returned. **FAR-006**
- **RS-5** After a confirmed change, every part is marked as stale, and the provisional statement stays visible. **FAR-007**
- **RS-6** The graph-supported group precedes the group requiring clarification, and the contextual list is separate. Each group states that its order has no clinical meaning, and candidates are not called equally likely. **FAR-010, FAR-011**
- **RS-7** In vignettes 2 and 6 as loaded, the interface says that no possible cause has graph support. In every vignette, Unexplained infertility is identified as unresolved, unsupported and not established, and is not presented as the leading cause. It is shown apart from the other candidates and after all of them. **FAR-012, FAR-016, FAR-017, FAR-049**
- **RS-8** In vignette 1, Male-factor infertility appears only in the contextual list, with the statement that this does not show whether the result was normal or abnormal. It is not called suspected or excluded, and candidates requiring clarification are not called unlikely. **FAR-013, FAR-014**
- **RS-9** In vignette 7, Endometriosis shows E052 and E053 with their two records and no count or total. When two relationships share the same records, they appear as one basis. **FAR-015, FAR-020**
- **RS-10** In vignette 7, no text for Unexplained infertility says that E045, E047 or E049 was not reached, because they were reached for a partner. **FAR-018**
- **RS-11** Every candidate leads from the record as entered to the relationship and its evidence. Outcomes other than satisfied are visible for Endometriosis when one exists. **FAR-020, FAR-021**
- **RS-12** With painful periods recorded as Reported absent and nothing else, E052 is shown as Condition not met, and nothing is called evidence against Endometriosis. **FAR-022**
- **RS-13** A semen analysis reported as "normal" is shown as Result reported with "normal", and an age as Information reported. Neither is shown as positive. **FAR-023**
- **RS-14** When the doctor classifies a menstrual pattern as Oligomenorrhea, Ovulatory dysfunction appears as derived from that record, not as a recorded finding or diagnosis. **FAR-024**
- **RS-15** Painful periods recorded once as present and once as absent are both shown with E052 as Could not be determined, with the reason that the records differ, and neither is marked as correct. **FAR-025, FAR-031**
- **RS-16** The five outcomes and not reached have different labels. In vignette 1, E001 is shown as Could not be determined together with the record and Not classified, without a cause that no code states. **FAR-030, FAR-031**
- **RS-17** An unsupported relationship is described as a limit of the application. Relationships that were not reached appear only in the detail. **FAR-032, FAR-033**
- **RS-18** After pelvic ultrasound is recorded in vignette 7 as applicable and not performed, one suggestion appears with its question, relationship, evidence and separate investigation facts, and the statement that it is not an instruction. It contains none of the words excluded by FAR-042. **FAR-040, FAR-042**
- **RS-19** With applicability answered as unknown instead, no suggestion appears. The investigation is shown as an Applicability question with M12. **FAR-041**
- **RS-20** Several suggestions appear as parallel, and none proposes a repeat. **FAR-043, FAR-044**
- **RS-21** For every vignette as loaded, M1 is visible without opening detail. M2 appears for the questions without an approved link, and the statuses of Section 39.1 appear for the others. Vignettes 1, 2 and 6 name no investigation. **FAR-045 to FAR-047**
- **RS-22** Every unresolved question is shown with its subject and records. All tied alternatives are shown as tied. After tubal patency assessment is recorded in vignette 5 as applicable and not performed, one combination is shown for Tubal factor infertility, and Ovulatory dysfunction is named as not covered. In RS-18, the suggestion is shown although no complete combination exists. No text calls coverage the best or smallest set of tests. **FAR-050 to FAR-053**
- **RS-23** Every record of every vignette appears once with a description from Section 36. An evaluated record is shown with the outcome. In vignette 1, the testosterone result is shown as Condition met with "Raised" labeled as recorded; after its classification is removed, it is shown with M9. **FAR-060, FAR-063**
- **RS-24** Records with each of the four states that establish no finding have four different labels. No unrecorded input is listed as missing, and M8 appears once. **FAR-061, FAR-062**
- **RS-25** A value outside its entered reference range is shown with the range and without any marking. The age in vignette 1 leads at most to neutral statements that no unit or range was entered. **FAR-063, FAR-064**
- **RS-26** Each relationship shown leads to its citation. The interface says that sources were not opened by the application and that no certainty classification exists, and the recorded status carries no color or symbol. **FAR-070 to FAR-073**
- **RS-27** Evidence with incomplete metadata is shown as such, and the candidate's group is unchanged. **FAR-074**
- **RS-28** Opening a source needs an action by the doctor, sends no case data in the address, and leaves the case and result unchanged. When the source does not load, the citation is still visible. An address that is not `http` or `https` cannot be opened. **FAR-075, FAR-076**
- **RS-29** Each of the 25 codes in Section 38.1 leads to its own wording at the item concerned, and an unknown code is shown and not hidden. Changing only backend message text changes nothing. All limitations can be read without color or hovering. **FAR-080 to FAR-082**
- **RS-30** In vignette 5, the concise explanation of Tubal factor infertility says that the basis is risk history and not demonstrated tubal obstruction, and names the two histories separately. No text says that the tubes are blocked. **FAR-015, FAR-019**
- **RS-31** In vignettes 4 and 7, the partner's semen analysis is named as not performed. After it is recorded as applicable, one suggestion names the partner as the person concerned and shows M10. No text calls male-factor infertility suspected or likely. **FAR-013, FAR-048, FAR-065**
- **RS-32** In vignette 6, the 3 cm fibroid is shown as recorded and as connected to the graph. No text calls it a cause of infertility or a diagnosis, says that it affects the uterine cavity beyond the recorded words, or suggests a cavity assessment. **FAR-013, FAR-060**
- **RS-33** For every stored response, each open question, suggestion, derived finding, record and candidate appears in the section of the subject the backend named, and in no other. Pelvic ultrasound is suggested under Female partner and semen analysis under Male partner. **FAR-006**
- **RS-34** When both partners have records connected to the same candidate, neither section shows the other person's records or support, and a candidate supported only by one person's records is not shown as graph-supported for the other. **FAR-090, FAR-091**
- **RS-35** If the backend returned Unexplained infertility in the graph-supported group, without its marker, or with support, it would still be shown only as unresolved and last, without a basis. **FAR-049**
- **RS-36** A record of the Male partner whose relationships do not apply to him, such as a raised testosterone result or a chlamydia history, is shown as recorded and not used. No condition of the Female partner is named in his section. **FAR-006, FAR-060**
- **RS-37** Every graph-supported card of the seven vignettes shows the content and order of FAR-092 without opening detail. The Tubal factor infertility card keeps its risk-history statement. The complete description and all evidence are in the detail. No card text contains "Reasoning contribution". **FAR-019, FAR-020, FAR-092**
- **RS-38** In vignette 1, after the doctor classifies the menstrual pattern as Oligomenorrhea, the card shows "Periods every 35 to 60 days" as reported and Oligomenorrhea as the recorded classification. Then the PCOS card names POI with M19. POI stays in the contextual list and appears in no other group, question or suggestion. As loaded, the card does not name it. **FAR-014, FAR-093**
- **RS-39** M20 is visible above the candidates in every result, including an empty case. A stored response with a changed `causeCoverage` changes the notice. **FAR-094**
- **RS-40** Each of the six statuses is shown with its own label and text. Vignette 4 as loaded shows ovarian reserve assessment as Record unclear and names the AMH result, and does not call it performed or outstanding. **FAR-040, FAR-041**
- **RS-41** A tubal patency assessment with a result, unanswered performance and an open question is shown as Performed, with the performance question unanswered and no repeat suggested. **FAR-040, FAR-044**
- **RS-42** In vignette 6, adding a tubal patency assessment recorded as not performed shows M13 at both records. No question, status or suggestion appears for it. **FAR-095**
- **RS-43** In vignette 7, a pelvic ultrasound recorded as performed is shown as Performed for Endometriosis with M16. No text says that it assessed endometriosis or that it should be repeated. **FAR-044, FAR-096**
- **RS-44** For the prepared cases of vignettes 1 and 2, the cards show the note that a doctor must confirm the menstrual classification. The FHA card shows the complete M19 for POI beside the low FSH record. **FAR-092, FAR-093**
- **RS-45** With a synthetic response in which two questions of one investigation have different statuses, each question is shown with its own status, and the shared records appear unchanged under both. **FAR-041**

## 41. Limitations and open points of this contribution

### 41.1 Limitations

- **Findings against a candidate.** The assignment asks for findings for and against each cause. V1 has no approved rule for contradiction, so the interface can show only conditions that were not met.
- **Laboratory values and reference ranges.** The assignment says that laboratory results are judged against the reference range. In V1 the doctor records that judgment as Low, Normal or Raised. The application compares no number with a range.
- **Ovulatory dysfunction after a Regular pattern.** A menstrual pattern classified as Regular leaves the relationship to ovulatory dysfunction undetermined under the approved rule, so the question stays open. A progesterone result has no approved mapping and does not settle it. The interface says so.
- **Few conditions for the Male partner.** The approved graph and sources hold little about men. For him, V1 can only list hyperprolactinemia and male-factor infertility. The absence of other conditions does not exclude them.
- **Next actions.** As loaded, no vignette leads to a suggestion. A suggestion needs a record that the investigation applies and was not performed. The result asks this where an approved link exists.
- **Earlier investigations.** The application cannot tell which question an earlier investigation addressed, and it does not suggest a repeat.
- **Ranking.** The ranking consists of the two ordered groups. Candidates inside a group are tied, such as FHA and PCOS in vignette 2.

These limits come from approved specifications and artifacts. This contribution presents them and does not remove them.

### 41.2 Decisions of the Project Owner

The Project Owner approved everything in this section on 2026-12-23, and added FAR-049 as a presentation safeguard. By the directive on partner representation of the same date, results are divided by subject (FAR-006, FAR-090, FAR-091, RS-33 to RS-35) and FAR-049 is strengthened. Requirements not listed here restate approved sources. The tables record the decisions of that date. Where Section 42 names a later change, the later text governs.

**A. Approved requirements**

| ID | What was decided | Exact wording |
|---|---|---|
| FAR-003 | The statement that a part is empty | A part without content shall say so. It shall not be left out or shown as a normal or reassuring result. |
| FAR-012 | The statement when no candidate has support | When the first group is empty, the interface shall say that no candidate has graph support in this assessment. It shall not present the first entry of another group as the leading candidate. |
| FAR-014 | The statement for contextual candidates | The contextual list shall explain that a candidate appears there because recorded information is connected to it in the graph, and that this says nothing about whether the recorded result was normal or abnormal. |
| FAR-018 | The whole requirement | The explanation shall use the partner-level reasoning and limitations of the candidate. `policyRelationships` shall not be used alone to say that a relationship was not reached, because it describes the couple subject only. |
| FAR-048 | The wording M10 | When a question is open only because both partners are being evaluated (`PARTNER_EVALUATION`), the interface shall say so with M10 wherever the question or its suggestion is shown, and shall name the person the investigation concerns. |
| FAR-053 | Naming the questions a combination does not cover | A combination covers only the unresolved questions that have an approved investigation link. The questions it does not cover shall be named with it. When the backend reports that no complete combination exists, the interface shall say so and shall still show any suggestions. |
| FAR-060 | The five labels for the use of a record | Every record shall appear in the result with one of these descriptions. "Evaluated" shall not imply support. A record shall not be described as used because an unsupported relationship lists it in `contributingInputIds`. |
| FAR-062 | The statement M8 | Information that was never recorded shall not be listed as missing for a person. The interface shall state once, for the whole result, that information that was not recorded is not treated as normal or negative. |
| FAR-065 | The whole requirement | A record that an investigation was not performed shall be named among the missing information with its person, whether or not a suggestion was returned for it. It shall not be described as a finding about that person. |
| FAR-073 | The whole requirement | The recorded evidence status shall appear in the detail as "Status recorded in the graph", without a color or symbol suggesting certainty. |
| FAR-075 | Opening a source separately from the application | The doctor shall be able to open a recorded source URL. It shall open only on the doctor's action, separately from the application, and only for a web address (`http` or `https`). The case and the result shall stay as they are, and nothing from them shall be added to the address. |
| FAR-077 | Placing identifiers in the detail | Relationship and source identifiers such as E052 and SRC-008 shall be visible in the detail and shall not be needed to understand the concise explanation. Response-only labels such as `traceId` shall not be presented as references. |
| FAR-081 | The whole requirement | An unrecognized limitation code shall be shown as an additional limitation, with its code. It shall not be hidden. |
| FAR-082 | The whole requirement | A limitation shall not be available only through color, a symbol, or a pointer action such as hovering. |

**B. Approved messages**

| ID | Shown for | Exact wording |
|---|---|---|
| M1 | No suggestions | No investigation was suggested. This does not mean that no investigation is needed. |
| M2 | Open question without an approved investigation link | This question remains unresolved. This version has no approved investigation link for it. |
| M3 | Open question with a link but no suggestion | *Withdrawn on 2026-12-24.* Earlier text: This question remains unresolved. Suggestions can depend on whether an investigation is recorded as applicable. |
| M4 | No supported candidate | No possible cause has graph support in this assessment. This does not exclude any cause. |
| M5 | Unexplained infertility | Listed because information relevant to it was recorded. It is unresolved, and it is neither supported nor established. |
| M6 | Contextual candidate | Connected to recorded information, but not evaluated in this version. This does not show whether the recorded result was normal or abnormal. |
| M7 | Order within a group, and of suggestions | The order within this group has no clinical meaning. |
| M8 | Once for the whole result | Information that was not recorded is not treated as normal or negative. |
| M9 | Laboratory result without a classification | This result has no recorded classification, so it was not evaluated. This does not show whether it was normal or abnormal. |
| M10 | Question open only because both partners are being evaluated | This question is open because both partners are being evaluated. No recorded finding points to it. |

**C. Approved labels**

| For | Labels |
|---|---|
| Relationship outcomes (Section 33) | Condition met; Condition not met; Could not be determined; Does not apply; Not evaluated: outside what this version supports; Not reached |
| Use of a record (Section 36) | Evaluated, with that outcome; Recorded. The approved graph relationships of this input do not apply to this partner, so not used. (added with RS-36); Connected to the graph, but not evaluated in this version; Connected to the graph, but no relationship starts from it in this assessment; Recorded. No approved graph mapping, so not used.; Other information. Not an approved clinical input, so not used. |
| Evidence status (Section 37) | Status recorded in the graph |

**D. Relation to approved specifications**

| Requirement | Effect on an approved specification |
|---|---|
| FAR-073, FAR-077 | Settle two points that Explainability and Clinical Safety Section 15 (items 2 and 3) left open: evidence status and identifiers are shown in the detail only |
| FAR-018 | Adds a presentation rule to API-030 and API-031; the API is unchanged |
| FAR-075 | Adds to the source-opening decision of TASK-024 that a source opens separately and only for `http` or `https` |
| FAR-019, FAR-048, FAR-063 | Present decisions the Project Owner made on 2026-12-23: tubal risk history, the partner evaluation rule (NSP-031) and the recorded laboratory classification |

No other requirement changes or extends an approved specification.

**E. Acceptance criteria**

RS-1 to RS-36 cover every requirement, and none is unresolved. The Project Owner explicitly accepted two gaps to the assignment as V1 limitations (Section 41.1): no findings *against* a candidate beyond conditions that were not met, and no comparison of a number with its reference range.

## 42. Amendment of 2026-12-24

**State: approved as a specification. Implementation is not authorized.** The approval state of each part, required versions and compatibility are in the [common amendment record](../02-reasoning-engine/next-step-prioritization.md#16-amendment-of-2026-12-24-investigation-status-and-result-presentation).

| Kind | Items |
|---|---|
| Changed requirements | FWF-073, FWF-075, FWF-076, FCI-080, FCI-082, FAR-012, FAR-014, FAR-019, FAR-020, FAR-040, FAR-041, FAR-044, FAR-045, FAR-047, FAR-053, FAR-065 |
| New requirements | FAR-092 to FAR-096 |
| Changed criteria | Section 11 item 16; CI-19; RS-19, RS-21, RS-22 |
| New criteria | RS-37 to RS-45 |
| Messages | M11 to M20 added, M3 withdrawn |
| Changed tables | Sections 30, 32, 34, 34.1, 38.1 and 39 |

**Decided:** the wording of M11 to M20, including the connected-cause line and the data-consistency warning.

**Needs a separate decision:** a question in the form for whether an investigation addressed an open question, and its wording. This specification contains neither. The meaning is settled (Next-Step Prioritization Section 5.1), and the missing input is described in Clinical Input Model Section 13.3.

The seven vignettes and their 62 records are unchanged. No applicability, performance or result is added to them.
