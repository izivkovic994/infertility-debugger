# Frontend Workflows, Input and Results

**Status: Approved by the Project Owner on 2026-12-23 — TASK-019 (Sections 1–14), TASK-020 (Sections 15–28) and TASK-021 (Sections 29–41). Amended the same day by the Project Owner's fixed partner representation.**

> **Amended on 2026-12-24** by the Project Owner: investigation statuses, candidate cards and the coverage notice. Implemented with TASK-041 to TASK-049. Release 0.1.0 still behaves as described before it. Section 42 lists the changed requirements, and the approval state of each part is in the [common amendment record](../02-reasoning-engine/next-step-prioritization.md#16-amendment-of-2026-12-24-investigation-status-and-result-presentation).

> **Amended on 2026-12-25** by the Project Owner: the doctor-facing user experience, UX-001 to UX-009. Implemented with TASK-052 to TASK-057. Section 43 lists every changed item. The complete text, field table, traceability and criteria are in the [UX amendment](clinical-input-forms-amendment.md).

> **Amended on 2026-12-26** by the Project Owner: classifications, range comparison, suggestions, counted criteria and further texts. Implemented with TASK-058 to TASK-068. Section 44 lists every changed item and governs where an older sentence differs.

> **Amended on 2026-12-26** by the Project Owner: guided doctor input, TASK-069. The [amendment](../01-domain/guided-input-amendment.md) changes the controls, units, cards and vignette records; Section 45 lists the changed items. It governs where the text below differs.

> **Amended on 2026-12-27** by the Project Owner: case files, complete vignettes and clearer sections, TASK-070 to TASK-074. The [amendment](case-files-and-cards-amendment.md) governs where the text below differs, from the task that implements each part. Section 46 lists the changed items.

## 1. Purpose and ownership

This specification defines what a doctor can do in the Version 1 frontend and how the application behaves in response. It describes observable behavior. It does not define components, layout, visual design, clinical rules or mappings.

It is one consolidated document with three contributions. All three are approved, and so is the document.

| Contribution | Scope | State |
|---|---|---|
| TASK-019 | Case lifecycle, fixed subjects, editing actions, assessment and reassessment, applicability workflow, errors, placement of safety messages | Approved 2026-12-23, amended the same day for the fixed subjects (Sections 1–14) |
| TASK-020 | Clinical search and input | Approved 2026-12-23, amended the same day for laboratory classification and for input sections (Sections 15–28) |
| TASK-021 | Presentation of assessment results | Approved 2026-12-23, amended the same day for results by subject (Sections 29–41) |

If this document and an approved clinical specification or the REST API contract differ, the approved document governs and the difference shall be reported.

In the **Source** columns, "P1" to "P6" are items 1 to 6 of the Project Owner directive on partner representation of 2026-12-23, recorded in `tasks.md` under TASK-023 to TASK-025. In the requirement tables, the **Source** column names the approved authority. "D1" to "D4", "Labels" and "Availability" are the Project Owner decisions of 2026-12-23 recorded in `tasks.md` under TASK-019. "UX", "U", "F", "V" and "H" refer to the requirements and decisions in the [UX amendment](clinical-input-forms-amendment.md), Sections 2 and 19. "Owner" marks workflow behavior that no earlier approved source states and that the Project Owner approved on 2026-12-23 after reviewing the draft.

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
| FWF-003 | The frontend shall hold the current case and the latest assessment result in application state only. It shall not write case or result data to browser storage, URLs, or any service other than the assessment API. It shall write a case to a file only when the doctor saves it (changed on 2026-12-27, CFC-050 and CFC-056). | API-003; REQ-028; plan Section 10; D1 |
| FWF-004 | No workflow step shall convert one information state into another. Unknown, missing or not recorded, not assessed and not applicable shall remain distinguishable. | Constitution Article IV; REQ-004, REQ-005; CIN-004 to CIN-006 |
| FWF-005 | Apart from the required age of the Female partner (FWF-092), incomplete, unmapped or unsupported information shall not prevent an assessment and shall not be silently discarded. | API-023, API-025; CIN-009, CIN-014 |

## 3. Workflow overview

1. The doctor starts an empty case or loads a built-in vignette. The case opens directly.
2. The doctor records or edits information under Female partner, Male partner or Couple.
3. The doctor starts the first assessment.
4. The doctor reviews the provisional result.
5. The doctor changes the case. Each confirmed change triggers a reassessment.

| ID | Requirement | Source |
|---|---|---|
| FWF-006 | In an open case, the doctor shall be able to move between case information and results at any time. Moving between them shall not change the case, discard a confirmed change, or start an assessment. An unfinished edit shall not be discarded without the doctor's confirmation. | Owner |
| FWF-007 | The doctor shall be able to start an assessment of an incomplete case, including one with only the age of the Female partner. | REQ-002; API-013, API-023, API-077 |
| FWF-092 | An assessment shall start only when a usable age of the Female partner is recorded. Without it, W15 shall name what is missing and lead to the age field, and nothing shall be sent. All other information can be recorded first, in any order. | Project Owner decision, 2026-12-26; CIN-025 |

## 4. Case lifecycle

### 4.1 Starting a case

| ID | Requirement | Source |
|---|---|---|
| FWF-010 | The doctor shall be able to start an empty case and enter information manually. | REQ-002; D1 |
| FWF-011 | The doctor shall be able to load any of the seven built-in assignment vignettes as the current case and then edit it like any other case. | REQ-002; D1 |
| FWF-012 | Editing a loaded vignette shall change only the current case. Loading the same vignette again shall provide its original content. | Owner |
| FWF-013 | The application shall not offer a list of earlier cases or restore a case by itself. The doctor may save the current case as a file and open such a file (changed on 2026-12-27, CFC-050 to CFC-057). | D1; API-003 |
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
| FWF-021 | The application shall tell the doctor that a case is kept only if it is saved as a file, and is otherwise lost when the page is reloaded or closed (changed on 2026-12-27, CFC-055). This shall be shown before the doctor first records information in a case. | Plan Section 10; Owner (timing) |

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
| FWF-031 | The subject to which information belongs shall be clear wherever that information is entered, edited or shown. Inside a partner or couple section, its heading states the subject (FCI-110, FAR-110). | REQ-003; PCC-003, PCC-015; Project Owner decision, 2026-12-25 |
| FWF-032 | Starting an empty case or loading a vignette shall open the case directly with the three sections. The doctor shall not be asked to choose, confirm or correct a partner label. | P1 |
| FWF-033 | In a vignette, the woman described shall be the Female partner and her partner the Male partner. | P1 |
| FWF-034 | The table above shall be the only mapping between subjects and internal identifiers. It shall be the same for every case, record and result. | P4 |
| FWF-038 | The section in which a record is created shall determine its subject. The doctor shall not be asked to choose it. | P2; PCC-004; API-016 |
| FWF-039 | Couple information shall be attributed to `COUPLE` and shall not be copied to either partner. | P2; PCC-008 |
| FWF-040 | Subjects in an assessment response or error shall be translated through the same mapping, and never from the order of entries. | P3, P4; PCC-015 |
| FWF-041 | Doctor-facing labels shall not be sent to the backend. The frontend shall not create a `reportedPartnerLabel` from them, because that field preserves wording from a source record. | REST API contract Section 5.4; API-014 |
| FWF-042 | A section shall offer the inputs of Section 18. Being offered shall not be presented as relevance or applicability, and a section shall not preselect or interpret clinical information. | P2; PCC-017 |
| FWF-046 | No section shall be prepopulated with clinical inputs, and an input that was not recorded shall not be shown as expected or outstanding, except the required age of the Female partner. Facts stated in a loaded vignette or an opened case are records of that case, not prepopulated inputs. | Availability; D1; CIN-004 |

The backend uses the same fixed roles (PCC-005, API-014) and decides which relationships apply to each partner (GES-048). The interface does not check or repeat that decision.

FWF-035 to FWF-037 and FWF-043 to FWF-045 are withdrawn. They described the identification step, label corrections, label suffixes, and information without an established person.

## 6. Editing records

The interface distinguishes three actions.

| Action | Effect on the current case |
|---|---|
| **Edit** | Replaces the selected record. The earlier content is not kept. |
| **Add information** | Keeps every existing record and adds a separate one. |
| **Remove** | Removes the selected record only. |

| ID | Requirement | Source |
|---|---|---|
| FWF-050 | Editing, adding a further record and removing shall be distinct actions, and the doctor shall be able to tell which one is being performed before confirming it. | D4; Project Owner decision, 2026-12-25 |
| FWF-051 | Entering information for a concept that already has a record shall not replace or merge with that record unless the doctor chose Edit. | D4; CIN-016; Project Owner decision, 2026-12-25 |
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

An investigation is suggested when it is relevant and nothing recorded settles it (status Outstanding). A missing or unknown record does not hide it; the reason names it. The answers below refine or remove a suggestion. (Changed on 2026-12-26; until then a suggestion needed the answers "applies" and "not performed".)

| ID | Requirement | Source |
|---|---|---|
| FWF-070 | Applicability shall be asked separately for each investigation and each partner concerned. An answer for one partner shall not affect the other. | D3; NSP-010, NSP-011 |
| FWF-071 | No answer shall be preselected or suggested, including from a section, a finding or an earlier result. The answers of a loaded vignette are records of that vignette (changed on 2026-12-27, CFC-030 and CFC-031). | D3; API-020 |
| FWF-072 | Four situations shall remain distinct (table below), and the doctor shall be able to return an answer to unanswered. | D3; API-007; Clinical Input Model Section 13.1 |
| FWF-073 | Whether an investigation was performed shall be a separate question. Neither answer shall be derived from the other or from a result. A derived status (Section 34) does not change either answer. | D3; NSP-006; Project Owner decision, 2026-12-24 |
| FWF-074 | Semen analysis shall be recorded under the Male partner, who provides the specimen. | P2; PCC-007; Clinical Input Model Section 13.1 |
| FWF-075 | An unresolved target without an Outstanding investigation shall not be presented as a suggestion or as something to do. | D3; API-055 |
| FWF-076 | A suggestion shall name the investigation and the partner the backend returned, and shall lead to the investigation questions. Nothing shall be preselected, and no record shall be created until the doctor confirms one. An unanswered or unknown applicability shall be shown as such. The application shall not name an investigation for a target unless the backend returned it. | D3; API-020; NSP-037 |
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

1. A doctor can start an empty case and can load each of the seven vignettes, and can assess an incomplete case as soon as the age of the Female partner is recorded. **FWF-007, FWF-010, FWF-011, FWF-092**
2. Editing a loaded vignette and loading it again shows its original content. **FWF-012**
3. A loaded vignette contains only stated facts. Unstated facts have no record, and no applicability is recorded. **FWF-015 to FWF-018**
4. Replacing or clearing a case with records asks for confirmation. Cancelling changes nothing; confirming leaves no record, association or result from the previous case. **FWF-019, FWF-020**
5. The notice that a case is kept only if it is saved appears before the first record is entered. After a reload, no case or result is present, and browser storage and the URL contain no case or result data. **FWF-003, FWF-021**
6. Starting an empty case or loading any vignette opens the case directly. No page or dialog asks for a partner or a label, and Female partner, Male partner and Couple are present. **FWF-030, FWF-032, FWF-033**
7. In every vignette and in an empty case, records of the Female partner, Male partner and Couple are sent as `PARTNER_ONE`, `PARTNER_TWO` and `COUPLE` in the matching container, and shown under the same label in input, results and errors. **FWF-034, FWF-040**
8. Recording or correcting a finding never asks the doctor to choose a person. "Partner 1", "Partner 2" and the internal identifiers do not appear. **FWF-030, FWF-038**
9. Couple information is submitted only under `COUPLE`, and `unresolvedInputs` is empty. **FWF-039**
10. No request contains a doctor-facing label or a `reportedPartnerLabel`. **FWF-041**
11. Edit replaces one record, adding the same field again through "Add information" leaves two records, and Remove deletes one record. In each case all other records are unchanged. **FWF-050 to FWF-056**
12. No request is sent before the doctor starts the first assessment. Afterwards, each confirmed change sends the complete case, and typing or cancelling sends nothing. **FWF-060 to FWF-063**
13. After a confirmed change the previous result is identified as stale before any response arrives. **FWF-064, FWF-065**
14. When responses arrive out of order, or after the case was replaced, only a response for the current revision of the current case is shown. **FWF-066, FWF-067**
15. For each investigation and partner, unanswered, unknown, applicable and not applicable can be recorded and told apart. None is preselected, and performance is asked separately. **FWF-070 to FWF-073**
16. When a result has unresolved targets but no Outstanding investigation, no suggestion appears. A suggestion without a record says "No record of this investigation." and leads to the unanswered questions with nothing preselected. **FWF-075, FWF-076**
17. A validation failure keeps all information, shows every returned error, and leads to the affected record where one is identified. **FWF-080, FWF-084, FWF-085**
18. When the backend is unavailable or returns `500`, the case is kept, an existing result stays marked as stale where the case has changed, and no clinical result is implied. No retry is sent until the doctor starts one, and it contains the current case. **FWF-080, FWF-081, FWF-084, FWF-087**
19. A case with unmapped inputs and unsupported outcomes is shown as a completed assessment. **FWF-005, FWF-082**
20. The provisional statement is visible with every current or stale result without opening further detail, and no step requires the doctor to accept, rank or confirm a candidate or suggestion. **FWF-001, FWF-090, FWF-091**
21. The six information states of a record are unchanged after loading, editing another record, assessing, navigating and a failed assessment. **FWF-004**
22. The candidates and suggestions shown are those returned by the backend, and the frontend adds no interpretation of its own. **FWF-002**
23. Moving between case information and results changes no record and sends no request. Leaving an unfinished edit asks for confirmation. While an assessment is in progress, this is visible and the doctor can confirm further changes. **FWF-006, FWF-068**
24. A case is saved and opened only by the doctor, as a file. No function exists to list earlier cases or to restore one. Two cases started in succession have different `caseId` values, and neither contains personal information. **FWF-013, FWF-014**
25. The subject is clear wherever a record is entered, edited or shown. **FWF-031**
26. Semen analysis can be recorded under the Male partner only. **FWF-074**
27. Contradictory applicability answers produce the returned validation errors, and the answers stay as the doctor gave them. Correcting them triggers a reassessment. **FWF-077, FWF-086**
28. Changing only a backend message text, with the same codes, does not change application behavior. **FWF-083**
29. Withdrawn with the label choices.
30. For each application-problem code in Section 9.2, the message does not ask the doctor to change clinical information. An unrecognized status or code is handled like `INTERNAL_ERROR`. **FWF-084**
31. A new empty case contains no clinical input, and no unrecorded input is shown as expected or outstanding, except the age of the Female partner. **FWF-042, FWF-046, FWF-092**
32. Without the age of the Female partner, no request is sent, and W15 leads to the field. An age of the Male partner does not change this. Each vignette can be assessed as loaded. **FWF-092, FCI-130**

## 12. V1 limitations

- **Couples covered.** The interface represents a couple of one female and one male partner. Other couples cannot be represented in V1.
- **Unknown person.** Information cannot be recorded without an established person. When it is not known whom a finding concerns, the doctor clarifies it first or records it as Other information under Couple.
- **Doctor-facing labels are not in API data.** The backend receives and returns only the neutral identifiers. Any future saved or exported output must translate them with the mapping in Section 5. This belongs to TASK-026 and TASK-027.
- **Suggestions without a record.** A vignette can show suggestions as loaded. Each says what is not recorded. The vignettes themselves state no applicability.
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
- **Patient and Couple Case Model Section 7** allows earlier information to be erased only through an approved explicit user action. Decision D4 approves Correct, now named Edit, and Remove as those actions.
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

### 15.2 Simple entry (added 2026-12-25)

> The complexity should exist in the reasoning engine where necessary, not be pushed onto the doctor through unnecessarily complicated forms.

| ID | Requirement | Source |
|---|---|---|
| FCI-114 | "Recorded" means only that information was entered. It never stands for its origin, for an assessment, or for a normal or abnormal result. | U2 |
| FCI-116 | Entering information never sets or suggests: absent, normal, a classification, applicability, performance or report availability. | U2 |
| FCI-117 | The form never creates a record for something the doctor did not enter. An unanswered field has no record and is not recorded as unknown. | U2, U3 |
| FCI-122 | Input keys, codes, graph terms and mapping status are not shown in the form. Uncertainty, limitations, conflicting records and the origin are never hidden for the sake of simplicity. | U6 |
| FCI-123 | The same entered information gives the same assessment as before. Section 13.4 of the UX amendment lists the only differences in the request. A loaded vignette gives an unchanged request. | Compatibility |

The control, choices, unit, range and origin level of each input and of Other information are in Section 7.3 of the [UX amendment](clinical-input-forms-amendment.md). The table there is binding.

## 16. Input presentation table

> **Changed on 2026-12-26 (TASK-069):** input 11 is replaced by BMI, Weight and Weight change, so there are 36 inputs. The [guided-input amendment](../01-domain/guided-input-amendment.md), Section 4, holds the control of each input.

> **Changed on 2026-12-27 (TASK-070):** the form and the list show a description only for the menstrual pattern, BMI, polycystic ovarian morphology and Other information ([CFC-003](case-files-and-cards-amendment.md)). "Blood test", "stable weight" and "dietary intake" became search terms, so the search still finds these inputs.

The table supplies wording and grouping only. The authoritative inputs, scopes and mappings remain in the clinical input mapping catalog, version 3.0.0. Columns **Scope** and **Graph mapping** repeat that catalog for reference. On 2026-12-23, after this section was approved, the catalog mapped inputs 2, 3 and 24 under the Project Owner authorization for TASK-036; only the version and those three entries were updated here.

- **Value:** `N` number or text; `C` optional recorded classification (Sections 20.1 and 20.2); `T` text; `M` menstrual details and classification (Section 21).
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
| 8 | `symptom.hirsutism` | Symptoms and signs | Excess hair growth (hirsutism) | Reported hirsutism. | hirsutism; excess hair; hair growth | Person | T | F | Yes |
| 9 | `person.age` | Background | Age | Reported age of this person. | age; years old | Person | N | I | No |
| 10 | `couple.trying_duration` | Background | Time trying to conceive | Reported time for which the couple has been trying to conceive. | trying; trying to conceive; duration | Couple | N | I | No |
| 11 | `context.body_weight` | Background | Body weight, BMI or weight history | Reported body weight, BMI, or change in weight. | weight; BMI; body mass index; weight gain; weight loss | Person | N | I | Yes |
| 12 | `context.reported_diet_exercise_training` | Background | Diet, exercise and training | Reported dietary intake and exercise or training. | diet; exercise; training; running; sport | Person | T | I | Yes |
| 13 | `lab.lh_result` | Laboratory results | LH result | Reported luteinizing hormone result. | LH; luteinizing hormone; luteinising hormone | Person | N, C | R | Yes |
| 14 | `lab.fsh_result` | Laboratory results | FSH result | Reported follicle-stimulating hormone result. | FSH; follicle-stimulating hormone | Person | N, C | R | Yes |
| 15 | `lab.estradiol_result` | Laboratory results | Estradiol result | Reported estradiol result. | estradiol; oestradiol; E2 | Person | N, C | R | Yes |
| 16 | `lab.amh_result` | Laboratory results | AMH result | Reported anti-Müllerian hormone result. | AMH; anti-Müllerian hormone; anti-Mullerian hormone | Person | N, C | R | Yes |
| 17 | `lab.prolactin_result` | Laboratory results | Prolactin result | Reported prolactin result. | prolactin; PRL | Person | N, C | R | Yes |
| 18 | `lab.tsh_result` | Laboratory results | TSH result | Reported thyroid-stimulating hormone result. | TSH; thyroid-stimulating hormone | Person | N, C | R | Yes |
| 19 | `lab.testosterone_result` | Laboratory results | Testosterone result | Reported testosterone result. | testosterone; total testosterone | Person | N, C | R | Yes |
| 20 | `lab.progesterone_result` | Laboratory results | Progesterone result | Reported progesterone result. | progesterone; mid-luteal progesterone | Person | N | R | No |
| 21 | `test.pregnancy_result` | Other results | Pregnancy test result | Reported result of a pregnancy test for this person. | pregnancy test | Person | T | P | No |
| 22 | `assessment.antral_follicle_count` | Other results | Antral follicle count | Reported antral follicle count. | AFC; antral follicles; follicle count | Person | N | R | No |
| 23 | `imaging.pcom_report` | Imaging reports | Polycystic ovarian morphology | Imaging report about polycystic ovarian morphology. This is an imaging finding, not a diagnosis of PCOS. | PCOM; polycystic ovarian morphology; polycystic ovaries | Person | T | F | Yes |
| 24 | `imaging.uterine_structural_report` | Imaging reports | Uterine structural findings | Reported structural findings on imaging of the uterus. | uterus; uterine; fibroid | Person | T, C | R | Yes |
| 25 | `investigation.ovarian_reserve_assessment` | Investigations | Ovarian reserve assessment | Record of an ovarian reserve assessment: whether it applies, was performed, and has a result. | ovarian reserve | Person | T | R | Yes |
| 26 | `investigation.ovulation_assessment` | Investigations | Ovulation assessment | Record of an ovulation assessment: whether it applies, was performed, and has a result. | ovulation | Person | T | R | Yes |
| 27 | `investigation.androgen_assessment` | Investigations | Androgen assessment | Record of a named androgen assessment: whether it applies, was performed, and has a result. | androgen; androgens | Person | T | R | Yes |
| 28 | `investigation.prolactin_measurement` | Investigations | Prolactin measurement | Record of a prolactin measurement as an investigation: whether it applies, was performed, and has a result. | prolactin measurement; prolactin test | Person | T | R | Yes |
| 29 | `investigation.thyroid_function_assessment` | Investigations | Thyroid function assessment | Record of a thyroid function assessment: whether it applies, was performed, and has a result. | thyroid; thyroid function; thyroid test | Person | T | R | Yes |
| 30 | `investigation.pelvic_ultrasound` | Investigations | Pelvic ultrasound | Record of a pelvic ultrasound: whether it applies, was performed, and has a result. | ultrasound; pelvic ultrasound; transvaginal ultrasound; TVUS | Person | T | R | Yes |
| 31 | `investigation.tubal_patency_assessment` | Investigations | Tubal patency assessment | Record of a tubal patency assessment: whether it applies, was performed, and has a result. | tubes; fallopian tubes; hysterosalpingography; HSG; HyCoSy | Person | T, C | R | Yes |
| 32 | `investigation.semen_analysis` | Investigations | Semen analysis | Record of a semen analysis for the person who provides the specimen: whether it applies, was performed, and has a result. | semen; sperm; semen analysis | Specimen provider | T, C | R | Yes |
| 33 | `investigation.gonadotropin_measurement` | Investigations | FSH and LH measurement | Record of a blood test for FSH and LH: whether it applies, was performed, and has a result. | FSH; LH; gonadotropins; follicle-stimulating hormone; luteinizing hormone | Person | T | R | Yes |
| 34 | `investigation.hydroxyprogesterone_measurement` | Investigations | 17-hydroxyprogesterone measurement | Record of a blood test for 17-hydroxyprogesterone: whether it applies, was performed, and has a result. | 17-OH progesterone; 17-OHP; 17-hydroxyprogesterone | Person | T | R | Yes |

"Other information" is not part of this table (Section 23).

| ID | Requirement | Source |
|---|---|---|
| FCI-002 | The interface shall offer exactly the 34 inputs in this table, and Other information. It shall not offer graph nodes, conditions, diagnoses, or derived findings as inputs. | I1, C10; plan Section 8; CIN-008 |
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
| FCI-014 | When nothing matches, the interface shall show W11 (Section 25.3). | I2; P2; ECS-025; Project Owner decision, 2026-12-25 |

## 18. Sections of the inputs

> **Changed on 2026-12-26 (TASK-069):** BMI, Weight and Weight change are offered for both partners, in the place of input 11. The Female partner has 34 inputs, the Male partner 18 and the Couple 1.

The mapping catalog states whether an input concerns a person, the specimen provider or the couple. It does not state which partner a person-level input suits. The Project Owner directed on 2026-12-23 that inputs are separated by partner, so this table adds a presentation group. It changes neither the catalog nor any mapping.

| Offered under | Inputs (numbers of Section 16) | Count |
|---|---|---|
| Female partner only | 1 Menstrual pattern; 3 Ectopic pregnancy; 4 Painful periods; 5 Deep pain during intercourse; 8 Excess hair growth; 16 AMH result; 20 Progesterone result; 21 Pregnancy test result; 22 Antral follicle count; 23 Polycystic ovarian morphology; 24 Uterine structural findings; 25 Ovarian reserve assessment; 26 Ovulation assessment; 30 Pelvic ultrasound; 31 Tubal patency assessment; 33 FSH and LH measurement; 34 17-hydroxyprogesterone measurement | 17 |
| Male partner only | 32 Semen analysis | 1 |
| Female partner and Male partner | 2 Chlamydia treatment; 6 Milky nipple discharge; 7 Acne; 9 Age; 11 Body weight, BMI or weight history; 12 Diet, exercise and training; 13 LH; 14 FSH; 15 Estradiol; 17 Prolactin; 18 TSH; 19 Testosterone results; 27 Androgen assessment; 28 Prolactin measurement; 29 Thyroid function assessment | 15 |
| Couple only | 10 Time trying to conceive | 1 |
| Every section | Other information | — |

The Project Owner confirmed this table on 2026-12-23. On 2026-12-26 the Project Owner assigned the two new inputs 33 and 34 to the Female partner only, because the relationship eligibility policy (version 1.2.0) makes their relationships E070 and E069 eligible for this partner only. The table therefore holds 34 inputs. The LH and FSH results (13 and 14) stay available to both partners. Androgen assessment stays under both partners because the catalog defines it as the "identity of a named androgen assessment", without naming female hyperandrogenism.

A shared input is available to both partners, but its relationships are not. For the Male partner, only prolactin results and prolactin measurements lead to evaluated or listed conditions; the other shared inputs are recorded without a condition (policy version 1.1.0).

The catalog has no male-specific input other than semen analysis, and no input for a couple-level diagnosis (FCI-002).

| ID | Requirement | Source |
|---|---|---|
| FCI-020 | An input shall be recorded only in the sections this table permits. The backend accepts a record under the other partner but evaluates nothing from it, so the frontend shall prevent it. | P2; A7; mapping catalog; GES-050 |
| FCI-021 | A section shall list only its own inputs. An input of another section shall not appear there, not even as unavailable. | P2 |
| FCI-022 | Before a semen analysis is confirmed, the interface shall say that the record states that the male partner provides the specimen. | A7; P2; PCC-007 |
| FCI-023 | Each of the 34 inputs shall have exactly one of these groups, and every built-in vignette record shall fit its section. | P2 |

### 18.1 Section headings, scrolling and focus (added 2026-12-25)

| ID | Requirement | Source |
|---|---|---|
| FCI-110 | In a partner or couple section, the heading states the subject. Records, forms and field labels inside it do not repeat it. The subject is still named where the heading is not visible: in error lists, in the confirmation for removing a record, and in the accessible name of every action. | U1 |
| FCI-111 | While a section is scrolled, its heading and "Add information" stay at the top of the window. | UX-002 |
| FCI-112 | When the next section reaches the top, its heading replaces the previous one. Two headings never cover each other. "Add information" always belongs to the heading beside it. | UX-002 |
| FCI-113 | An opened form is brought into view and receives the focus, wherever its action was used. Scrolling and focus follow the table below. | UX-002 |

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

## 19. Information states

> **Changed on 2026-12-26 (TASK-069):** a finding is answered with Yes, No or Unknown, and polycystic ovarian morphology with Present, Absent or Unclear. Text no longer counts as a result (GDI-001).

Every record has exactly one state. For a finding and the pregnancy test, the doctor chooses it. For the other inputs, the form sets it from what the doctor entered or answered (Sections 19.5 and 24.1). A record loaded from a vignette has the state of Section 26.

`NEGATIVE` is offered for exactly nine inputs:

- **Absent:** `history.chlamydia_treatment`, `history.ectopic_pregnancy`, `symptom.dysmenorrhea`, `symptom.deep_dyspareunia`, `symptom.galactorrhea`, `symptom.acne`, `symptom.hirsutism`, `imaging.pcom_report`
- **Negative:** `test.pregnancy_result`

For the other 25 inputs and Other information, a negative state has no approved meaning and could be read as normal or, for menstrual pattern, as an absence of periods. A result reported in the word "negative" is shown as Recorded, with that word as its value.

| State | Finding (F) | Result (R) | Information (I) | Pregnancy test (P) |
|---|---|---|---|---|
| `POSITIVE` | Present | **Recorded** | Recorded | Positive |
| `NEGATIVE` | Absent | Not offered | Not offered | Negative |
| `UNKNOWN` | Unknown | Unknown | Unknown | Unknown |
| `MISSING_NOT_RECORDED` | Nothing recorded | Nothing recorded; for investigations No result recorded | Nothing recorded | Nothing recorded |
| `NOT_ASSESSED` | Not assessed | Not assessed; for laboratory results Not tested | Not assessed | Not tested |
| `NOT_APPLICABLE` | Not applicable | Not applicable | Not applicable | Not applicable |

"Nothing recorded" is not offered for a new record, because creating no record says the same. An existing record that has it keeps it (F1). For an investigation, "Not assessed" describes the result only; the performance answer is always shown separately.

| ID | Requirement | Source |
|---|---|---|
| FCI-030 | For a finding and the pregnancy test, the doctor shall choose the state explicitly, and nothing shall be preselected. For the other inputs, the form shall set the state only as stated in Sections 19.5 and 24.1. It shall never set or suggest absent, normal, a classification, applicability, performance or report availability. | CIN-004 to CIN-006; API-015; U2; FCI-115, FCI-116 |
| FCI-031 | `NEGATIVE` shall be offered only for the nine inputs listed above. Of the other states, a new record shall be offered only those that fit the input, as Section 7.3 of the UX amendment lists. All six states shall remain distinguishable when shown, edited and submitted. | REQ-005; CIN-005; C2; U3, F1 |
| FCI-032 | Having no record shall remain different from a record with the state Nothing recorded. | CIN-005; contract Section 5.3 |
| FCI-033 | Changing the state shall not erase or change the entered value or any other field. The value shall stay visible, and only the doctor may remove it. | A4; CIN-014 |
| FCI-038 | A record with the state Nothing recorded, Not assessed or Not applicable shall not be confirmed while it contains a value, because the two contradict each other. The interface shall say so and keep both until the doctor changes the state or removes the value. It shall do neither itself. This does not apply to Other information, whose text names the subject of the state. | C2; A4; CIN-014; API-018 |
| FCI-039 | Where the backend accepts an investigation answer only together with another, the form shall send a consistent request: "Does not apply" is sent with the state `NOT_APPLICABLE` (L8), and "Report available" is not offered, because an entered result already says it (L4). If the doctor's own answers contradict each other, the form shall keep them and ask which is right. It shall not supply or change an answer. If the record is confirmed anyway, Section 9 applies. | C2, C7; API-018; FWF-077; U2 |

### 19.1 "Recorded" for a result

| ID | Requirement | Source |
|---|---|---|
| FCI-034 | For investigation results and measurements, "Recorded" shall be submitted as `POSITIVE`. Here `POSITIVE` means exclusively that a result was explicitly reported. The only exceptions are the two inputs in Section 19.2. | I3, C3; Project Owner decision, 2026-12-25 |
| FCI-035 | "Recorded" shall never be displayed or described as positive, abnormal, a clinical finding, or clinically significant. | I3; Project Owner decision, 2026-12-25 |
| FCI-036 | The result as reported, for example "normal" or "abnormal", shall be kept separately and unchanged in the value. The application shall not turn it into a state. | I3; CIN-010, CIN-011 |
| FCI-037 | A new record of a result shall need a result or an answer (W12). An existing record without a result shall say that no result has been entered. | FWF-005; C7; U2 |

This is a representation convention only. For the inputs that use it, it establishes no clinical interpretation, no approved result mapping, no graph support, and no change to backend evaluation.

### 19.2 Exceptions to "Recorded"

Two inputs that report a result intentionally do not use "Recorded":

| Input | `POSITIVE` | `NEGATIVE` | Reason |
|---|---|---|---|
| Pregnancy test result | Positive | Negative | The test result is itself positive or negative. |
| Polycystic ovarian morphology | Present | Absent | The input names one specific finding. |

These exceptions apply to these two inputs only. They record what was reported and establish no interpretation or result mapping. **C3.**

### 19.3 "Recorded" for other information

| ID | Requirement | Source |
|---|---|---|
| FCI-046 | For age, time trying to conceive, body weight, diet and exercise, menstrual pattern and Other information, "Recorded" shall be submitted as `POSITIVE`. It means only that the information was explicitly recorded. It shall not be displayed or described as abnormal, positive or clinically significant. | C6; Clinical Input Model Section 6.1; Project Owner decision, 2026-12-25 |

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

### 19.5 States set by the form (added 2026-12-25)

> **Changed on 2026-12-26 (TASK-069):** a chosen classification and the cycle lengths are answers like a number. Choosing or removing one sets the state again, also in an existing record. A note never does (GDI-002).

This applies to inputs where the doctor enters a value, a description or a classification. For investigations, Section 24.1 applies.

| The doctor | State sent | Shown as |
|---|---|---|
| enters a value, a description or a classification | `POSITIVE` | Recorded |
| chooses Unknown | `UNKNOWN` | Unknown |
| chooses Not tested or Not assessed | `NOT_ASSESSED` | Not tested or Not assessed |
| chooses Not applicable | `NOT_APPLICABLE` | Not applicable |
| does nothing | The record cannot be confirmed | "Enter the information or choose an answer." |

`POSITIVE` keeps its present, limited meaning: something was recorded (FCI-034, FCI-046). It is never shown as "positive". Every request still contains an explicit state (API-015).

If a value is present and the doctor chooses Not tested, Not assessed or Not applicable, both are kept, and the form asks which is right (FCI-038).

| ID | Requirement | Source |
|---|---|---|
| FCI-115 | The form sets a state only as stated in this section and Section 24.1. A state the doctor chose is never replaced by one the form would set. | U2 |
| FCI-118 | An existing record keeps its content, state and origin. Nothing is migrated or deleted. The rules below apply when it is edited. | F1 |

**Editing an existing record**

- Opening a record changes nothing. Its state and origin are shown, also when the form does not offer them for new records.
- The state stays as it is while the doctor changes only the origin, source, context, unit, range or classification.
- The form sets the state again only when the doctor changes the value, the choice, or an answer about applicability or performance. The new state is visible before confirmation.
- Content that does not fit the control, such as "14 months" in a number field, opens as text exactly as entered.

## 20. Values, units and reference ranges

> **Changed on 2026-12-26 (TASK-069):** numbers have limits, letters cannot be typed, and units are chosen from a list; see the [guided-input amendment](../01-domain/guided-input-amendment.md), Sections 5 and 6. "Less than" and "More than" replace entries such as "<0.5".

| ID | Requirement | Source |
|---|---|---|
| FCI-040 | An entry for an `N` input that is a single unambiguous decimal number shall be submitted as a number together with its original text. Any other entry, such as "low" or "<0.5", shall be submitted as text. The entry shall not be changed. | CIN-010, CIN-011; API-049, API-050; contract Section 5.6 |
| FCI-041 | If the entry could be read as two different numbers, such as `1,234`, the application shall ask the doctor to clarify it. It shall not choose a reading or discard the entry. | API-056; CIN-014 |
| FCI-042 | The doctor shall be able to record a unit and a reference range only where the table below offers them. For a laboratory result, both are optional and kept as entered: lower limit, upper limit, unit and range text. | CIN-010; API-057; U5 |
| FCI-043 | A laboratory number without a unit or reference range shall be recordable and shall be submitted. The interface shall state neutrally that none was entered (FAR-111). It shall not say so for any other input. | A2; CIN-012, CIN-015; API-017; H2 |
| FCI-044 | The application shall not convert, round, or complete a value, unit or range, or describe a value as normal, abnormal, high or low. It shall show the comparison with the entered range only as the backend returned it (Section 44.2). A classification recorded by the doctor (Section 20.1) is shown as recorded and is not such a description. | A2; CIN-011, CIN-017; API-053 |
| FCI-045 | No entry shall be rejected or questioned because it seems clinically implausible. | CIN-017 |

**Units and reference ranges by input (added 2026-12-25)**

| Fields | Unit | Reference range |
|---|---|---|
| Laboratory results | Optional, as reported | Optional, as reported: lower limit, upper limit or text. "The range has a different unit" opens the field for it. |
| Age | Years, fixed by the label and sent as the unit when the doctor enters or changes the age | None |
| Time trying to conceive | Months or years, required with the number | None |
| Body weight, BMI or weight history | Optional, as entered (Section 8 of the UX amendment) | None |
| Antral follicle count | None; it is a count | None |
| All others | None | None |

An age is one number in years, greater than 0; another entry cannot be confirmed, and its plausibility is not judged. It is required for the Female partner (FCI-130). A new time trying to conceive needs a number and a unit, unless the doctor chooses Unknown. The application never reads a duration from text. An existing entry such as "14 months" stays as it is and still counts as recorded.

### 20.1 Recorded classification of a laboratory result

Applies to the LH, FSH, estradiol, AMH, prolactin, testosterone and TSH results, the inputs whose classification an approved relationship uses.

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
| FCI-056 | The choice shall be labeled "How was this result described?" and explained next to it: "Choose what the laboratory or clinician reported. If you choose nothing, the application may use the comparison with the entered range. This choice is not a diagnosis." No threshold or definition shall be added. | Project Owner decision, 2026-12-23; Constitution Article II |
| FCI-057 | The result as entered, its unit and its reference range shall be kept and shown separately from the classification. When a classification is recorded, the submitted value shall be an object with the unchanged entry as `reportedDetails` and the choice as `classification`. Otherwise FCI-040 applies. | Project Owner decision, 2026-12-23; CIN-011; contract Section 5.6 |
| FCI-058 | A description other than the three, such as "low-normal", shall stay in the entry, and the result shall stay Not classified. | Project Owner decision, 2026-12-23 |
| FCI-059 | The doctor shall be able to record a separate origin for the classification when it differs from the origin of the result. | As FCI-053 |

### 20.2 Recorded classification of tubes, semen and uterus (added 2026-12-26)

| Input | Choices | Submitted as |
|---|---|---|
| Tubal patency assessment | Open; One side blocked; Both sides blocked; Unclear | `OPEN`; `ONE_SIDE_BLOCKED`; `BOTH_SIDES_BLOCKED`; `UNCLEAR` |
| Semen analysis | Within the WHO reference; Outside the WHO reference; Unclear | `WITHIN_WHO_REFERENCE`; `OUTSIDE_WHO_REFERENCE`; `UNCLEAR` |
| Uterine structural findings | Affects the cavity; Does not affect the cavity; Unclear | `AFFECTS_CAVITY`; `DOES_NOT_AFFECT_CAVITY`; `UNCLEAR` |

FCI-055, FCI-057 and FCI-059 apply. For the two investigations the choice is offered only with an entered result, inside the same record. Unclear is an answer and differs from Not classified.

## 21. Menstrual pattern

> **Changed on 2026-12-26 (TASK-069):** the form asks for the shortest and longest cycle in days and the classification. A description is a note.

A menstrual pattern record holds free-text details and an optional classification. In the submitted value, the details are `reportedDetails` and the classification is `classification`.

| Shown as | Submitted as |
|---|---|
| Oligomenorrhea | `OLIGOMENORRHEA` |
| Amenorrhea | `AMENORRHEA` |
| Regular | `REGULAR` |
| Irregular (added 2026-12-26) | `IRREGULAR` |
| Other or ambiguous | `OTHER_OR_AMBIGUOUS` |
| Not classified | `classification` omitted |

| ID | Requirement | Source |
|---|---|---|
| FCI-050 | Only the doctor shall select a classification. Cycle length, duration or details shall not set, suggest or change it. | A1; CIN-019 |
| FCI-051 | Not classified shall be shown as such and shall not be treated as a classification. It shall not prevent confirmation. | CIN-019; Clinical Input Model Section 6.1 |
| FCI-052 | The interface shall not add thresholds or definitions to the classifications. | CIN-017; Constitution Article II |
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
| FCI-060 | The origin of a new record shall start as Not established, submitted as `UNRESOLVED`, and may stay so (FCI-119). This includes a further record of the same input and Other information. | I4, C1; F2 |
| FCI-061 | The application shall not infer or suggest an origin from the input, its group, a value, a unit, a range or another record (FCI-120). | I4; F3 |
| FCI-062 | The doctor shall be able to add an optional source description and an optional text for method, timing or other context, such as cycle day. Both are kept as entered. | CIN-013; API-047 |
| FCI-063 | A date without a time shall be kept as the text the doctor entered. The application shall not add a time, an offset or a timestamp. | A3; API-009, API-047 |
| FCI-064 | V1 shall not ask for structured timestamps. Dates and times of collection, performance or recording go into the context text. | C7 |

**Origin in the form, on cards and in results (added 2026-12-25)**

| ID | Requirement | Source |
|---|---|---|
| FCI-119 | The origin starts as "Not established" and may stay so. The form always shows it, and it can always be changed. It never prevents confirmation. Cards and results show it only if an origin is established or a source description was entered. | F2, V4 |
| FCI-120 | The origin may be preset to "Laboratory report" or "Imaging report" only when the doctor has explicitly stated that the information being entered comes from such a report. A field name, a unit, a reference range, typed words, a partner or another record do not state this. | F3 |
| FCI-121 | Version 1 has no such data-entry context, so it presets no origin. | F3 |

| Level | Fields | Why |
|---|---|---|
| **In the form** | Acne, excess hair growth, milky nipple discharge | An observed sign and a reported symptom are different information. The application has no separate examination input, so only the origin keeps the difference. |
| **In the form** | Laboratory results, pregnancy test, antral follicle count, the two imaging reports | A result from a report and a result from memory are different information. |
| **In the form** | Body weight, BMI or weight history | It may be measured or reported. |
| **In details** | All other fields | The origin is kept when known but is rarely needed to read the entry. |

- At both levels the origin starts as "Not established". No choice is mandatory.
- "In details" means under "Source and details", with the source description and the method, timing or context. A separate origin of a classification stays available there.
- No assessment uses the origin. It serves the doctor and traceability.

## 23. Other information

| ID | Requirement | Source |
|---|---|---|
| FCI-070 | One free-text input named "Other information" shall accept information that has no approved input, in the doctor's own words. | I2 |
| FCI-071 | It shall be submitted under one fixed key outside the mapping catalog, `other.information`, so that the backend reports it as `OUT_OF_CONTRACT`. This key shall not be added to the catalog. | I2; contract Section 7.2; C7 |
| FCI-072 | The text shall be kept and submitted unchanged. It shall not be interpreted, matched to an input, or split. | I2; CIN-009 |
| FCI-073 | Before and after confirmation, the interface shall state with W8 to W10 that this version does not use Other information to evaluate possible causes. | I2; FWF-018; Project Owner decision, 2026-12-25 |
| FCI-074 | The interface shall warn the doctor, where the text is entered, not to enter patient names or contact details. | I2; CIN-018 |
| FCI-075 | Other information shall need text or an explicit answer (Unknown or Not assessed), and shall have an origin like every other record (FCI-119). Several separate records are allowed. | I4; API-015; D4; F2 |

`OUT_OF_CONTRACT` is a status the backend assigns. The frontend does not send it.

## 24. Investigations

> **Changed on 2026-12-26 (TASK-069):** text is no result. Tubal patency and semen analysis have choices; the other investigations record whether they were performed, with a note.

Each of the ten investigation inputs can hold these separate answers. The state is not asked; the form sets it under Section 24.1.

| Question | Answers | Submitted as |
|---|---|---|
| Does it apply? | Section 8 | `applicability` |
| Was it performed? | Performed, Not performed, Unknown, or unanswered | `performance` |
| Is there a report? Asked only for a performed investigation without a result. | It exists but cannot be accessed, No result record, Unknown, or unanswered | `resultAvailability` |
| What was the result? | Text | `value` |

| ID | Requirement | Source |
|---|---|---|
| FCI-080 | These questions shall be asked separately. An answer or a result shall not set, suggest or change another answer. The first three may stay unanswered, and an unanswered question shall be omitted from the request. | D3; NSP-006; API-060 |
| FCI-081 | Applicability, performance and report questions shall be offered only for the ten investigation inputs. | Clinical Input Model Section 13.1; contract Section 5.7 |
| FCI-082 | Recording a result under another input shall not create or change an investigation record, and recording an investigation shall not create or change a result under another input. The interface may show a result as related to an investigation when the backend returned it as related. It shall never present it as proof that the investigation was performed or that a question was assessed. | A5; NSP-034; Project Owner decision, 2026-12-24 |
| FCI-083 | Contradictory answers to the investigation questions shall be kept as entered and reported as described in Section 9. The interface shall not correct them. Contradictions between a state and a value follow FCI-038. | FWF-077; API-018; C2 |

For example, Prolactin result and Prolactin measurement are separate inputs. A doctor who wants both records creates both.

### 24.1 Investigation form (added 2026-12-25)

The API requires a state in every record. For an investigation it describes only the result. The first row that applies decides:

| Entered by the doctor | State sent |
|---|---|
| "Does not apply" | `NOT_APPLICABLE` |
| "Not performed" | `NOT_ASSESSED` |
| A result | `POSITIVE` |
| None of these, but at least one question is answered | `MISSING_NOT_RECORDED` |
| Nothing at all | No record; it cannot be confirmed |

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

Section 7.2 of the [UX amendment](clinical-input-forms-amendment.md) shows the exact request of each situation and the status the backend derives from it.

**The way from a suggestion to its questions** (FWF-076) shall keep these properties whenever the form changes:

1. The link names only the partner and the investigation. It names no control of the form.
2. "Does it apply?" stays a visible question of every investigation form. It is not placed under "More" or "Source and details".
3. Following the link opens the investigation of the right partner and puts the focus on "Does it apply?". Nothing is preselected.
4. With no record it opens an empty form, with one record that record, and with several the choice between them.
5. No record exists before the doctor confirms one, and cancelling changes nothing.
6. "Not applicable", "Performed" or a result removes the suggestion. Deleting that record brings it back.
7. The warning about contradictory records stays at every place that lists them.

## 25. Editing records

| Action | Behavior |
|---|---|
| **Edit** (pencil icon) | Opens the selected record with its current content. Any field can be changed; the input and the subject cannot (FWF-053). Confirming replaces that record only. |
| **Add information** | Opens a new, empty record. If the input already has a record for this subject, W14 says so. The existing records stay. Nothing is copied. |
| **Remove** (trash icon) | Deletes the selected record only, after confirmation. |

| ID | Requirement | Source |
|---|---|---|
| FCI-090 | Editing, adding and removing shall behave as stated above. Fields that the doctor does not change shall keep their content exactly. | A8; FWF-050 to FWF-056; V2 |
| FCI-091 | A further record of the same field shall open empty. It shall not copy the value, state, origin or context of an existing record, and V1 shall offer no other way to copy a record. | C4; I4; API-015; CIN-016; V2 |
| FCI-092 | Edit shall not change which input a record belongs to. A record made under the wrong input is removed and recorded again. | C7; H6 |
| FCI-093 | Each record shall show its name and everything recorded in it (FCI-129), so that records of the same input can be told apart. Records with identical content shall both stay. | CIN-016; FWF-052; V5 |
| FCI-094 | When records of the same input and subject differ, all shall stay visible. The interface shall not mark one as correct, latest or preferred. | CIN-016; ECS-020 |

### 25.1 Confirming a record

| ID | Requirement | Source |
|---|---|---|
| FCI-095 | A new record shall be confirmed only when it contains an entry or an explicit answer that fits the input (W12), no ambiguous number (FCI-041) and no contradiction under FCI-038. An age needs a number, and a time trying to conceive a number with its unit or the answer Unknown. An origin is never required. Nothing else shall prevent confirmation. An existing record may always be confirmed with the content it already had. | API-013 to API-015; I2, I4, C2; API-056; U2, F2, F4; FCI-118 |
| FCI-130 | The age field of the Female partner shall be marked as required, in words. This partner shall have one age record: it can be edited, but not added a second time or removed. Unknown shall not be offered. The age of the Male partner stays optional and shall be labeled as his. | Project Owner decision, 2026-12-26; CIN-025, PCC-018 |
| FCI-096 | When a record cannot be confirmed, the interface shall say why, next to the field concerned, and shall keep everything entered. | CIN-014; FWF-006 |
| FCI-097 | A validation error from the backend shall be shown at the field its `path` identifies, using the input's name and the subject's label. | API-036; FWF-040, FWF-084 |

### 25.2 Missing, unmapped and unsupported information

> **Changed on 2026-12-26 (TASK-069):** the texts I1 to I3 of the [guided-input amendment](../01-domain/guided-input-amendment.md), Section 8, replace W1 and W7 and, for progesterone, W5.

| Situation | Handling |
|---|---|
| No record | Nothing is submitted. It is not shown as negative, normal, unknown or outstanding. |
| State Unknown, Nothing recorded, Not assessed or Not applicable | Submitted and shown as that state. |
| Optional field left empty | Omitted. No default is supplied. |
| Input without a graph mapping (6 inputs) | Recorded and submitted in full. The interface shows W1 if this version has no approved use for the input, and W2 for time trying to conceive. The age of the Female partner has neither text, because it decides which PCOS criteria apply (Graph Evaluation Semantics Section 7.2). The age of the Male partner has no such use and shows W1. |
| Information without an approved input | Other information, with W8. |
| Relationship reported as `UNSUPPORTED` | Not an input error. Presentation belongs to TASK-021. |

| ID | Requirement | Source |
|---|---|---|
| FCI-098 | Missing, unmapped and unsupported information shall be handled as stated in the table above, without adding a clinical meaning. | A9; CIN-006, CIN-009; ECS-024 to ECS-026; API-007, API-025 |

### 25.3 Approved texts of the form and of unused information (added 2026-12-25)

> **Changed on 2026-12-26 (TASK-069):** see the note at Section 25.2.

| # | Situation | Text |
|---|---|---|
| W1 | Input not used for causes, in the form and the result | Recorded. This version does not use it to evaluate possible causes. |
| W2 | Time trying to conceive, in the form | It can lead to a question about the male partner's semen analysis. It does not support or exclude a cause. |
| W3 | Time trying to conceive, when the returned question names it | Recorded. It is one reason for the question about the male partner's semen analysis. It does not support or exclude a cause. |
| W4 | Time trying to conceive, when no returned question names it | Recorded. It did not lead to a question in this assessment. It does not support or exclude a cause. |
| W5 | Connected, but not evaluated | Recorded, but this version cannot evaluate it. This does not show whether it is normal or abnormal. |
| W6 | Connected, but nothing follows from it | Recorded, but nothing was evaluated from it in this assessment. |
| W7 | Not used for this partner | Recorded. This version does not use it for this partner. |
| W8 | Other information, in the form and the result | Recorded in your own words. This version does not use it to evaluate possible causes. |
| W9 | Description of Other information | Anything that has no field of its own, in your own words. This version does not use it to evaluate possible causes. |
| W10 | Privacy warning | Do not enter patient names or contact details. This text is kept and shown, but this version does not use it to evaluate possible causes. |
| W11 | No search result | Nothing in this section matches this search. It may belong to another section. You can also record it as Other information, below. |
| W12 | Nothing entered | Enter the information or choose an answer. |
| W13 | Limitation about progesterone in the result | This version does not use a progesterone result to evaluate possible causes. |
| W14 | The field already has a record for this subject | {Field} is already recorded for the {partner}. This adds another record and does not replace the existing one. |
| W15 | The age of the Female partner is missing | Enter the age of the Female partner to start the assessment. |

W3 and W4 depend only on the returned `upstreamInputIds`.

### 25.4 Record cards (added 2026-12-25)

> **Changed on 2026-12-26 (TASK-069):** the structured answer is the title of the card. The description stands below it (GDI-030 to GDI-034).
>
> **Changed on 2026-12-27 (TASK-071):** "Applies" and "Performed" are shown only if the title neither says nor implies the answer, and "Applicable" alone is never shown (CFC-013, CFC-014).

| ID | Requirement | Source |
|---|---|---|
| FCI-124 | A record card shall have two actions, as icons in its upper-right corner: a pencil for editing and, apart from it, a trash icon for removing. The card shall have no text buttons. | UX-007 |
| FCI-125 | Each icon shall have a clickable area of about 40 × 40 pixels, a visible focus, and a tooltip that appears on hover and on keyboard focus and closes with Escape. Its meaning shall not depend on color. The keyboard order is edit, then remove. | UX-007 |
| FCI-126 | The accessible name shall state the action, the field and the partner, for example "Edit Age, Female partner". If the section has several records of the field, it shall also state which one, for example "Edit Menstrual pattern, record 2 of 2, Female partner". | UX-007, FCI-110 |
| FCI-127 | Remove shall ask for confirmation. The question shall name the field, the partner and the entry, so that two records of one field can be told apart. Cancelling changes nothing and returns the focus to the icon. | UX-007; FWF-055 |
| FCI-128 | "Add another" is no longer an action of a card. A further record of the same field is added through "Add information". If the field already has a record for this partner, the form shall say so before confirmation with W14. It opens empty and copies nothing, and all records stay. | UX-007; FWF-051, FWF-052; FCI-091 |
| FCI-129 | A card shall show only what was recorded: the entry, the state, unit and range, classification, answers, origin, source and context, each only if present. It shall not show "Unanswered" or an origin that is not established. "Not classified" shall stay visible for a recorded menstrual pattern and for a recorded result of the ten other fields that offer a classification: the LH, FSH, estradiol, AMH, prolactin, TSH and testosterone results (Section 20.1), tubal patency assessment, semen analysis and uterine structural findings (Section 20.2). The classification can decide whether and how the record is evaluated. | UX-009; FCI-051 |

While a record is open in the form, the form replaces its card and icons. The choice between several records of one investigation keeps its text buttons, because it is a selection and not a card.

## 26. Representation of the vignettes

> **Changed on 2026-12-26 (TASK-069):** the texts in the column of the entry are now the original wording of the record, unchanged. The structured answers beside them are listed in the [guided-input amendment](../01-domain/guided-input-amendment.md), Section 9. `context.body_weight` in the tables below is now `context.bmi` (vignettes 1 and 2) or `context.weight_change` (vignette 3).
>
> **Replaced on 2026-12-27 (TASK-071):** the seven files in `infertility-debugger-frontend/src/app/model/vignettes/` are the only source of the vignettes. They hold these 62 records with the answers and descriptions of the [case files amendment](case-files-and-cards-amendment.md), Section 5. The rules "The menstrual pattern is Not classified" and "A laboratory result …", and the texts in the column "Value", are kept below as a record of the earlier state. Section 26.1 stays.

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
| 29 years old | Woman | Age (`person.age`) | Recorded (`POSITIVE`) | 29 | — |
| trying for 14 months | Couple | Time trying to conceive (`couple.trying_duration`) | Recorded (`POSITIVE`) | 14 months | — |
| Periods every 35 to 60 days | Woman | Menstrual pattern (`history.menstrual_pattern`) | Recorded (`POSITIVE`) | Details: Periods every 35 to 60 days | — |
| acne | Woman | Acne (`symptom.acne`) | Present (`POSITIVE`) | — | — |
| excess hair growth | Woman | Excess hair growth (hirsutism) (`symptom.hirsutism`) | Present (`POSITIVE`) | excess hair growth | — |
| BMI 31 | Woman | Body weight, BMI or weight history (`context.body_weight`) | Recorded (`POSITIVE`) | BMI 31 | — |
| Partner's semen analysis normal | Partner | Semen analysis (`investigation.semen_analysis`) | Recorded (`POSITIVE`) | normal | — |
| Transvaginal ultrasound: polycystic ovarian morphology in both ovaries | Woman | Polycystic ovarian morphology (`imaging.pcom_report`) | Present (`POSITIVE`) | polycystic ovarian morphology in both ovaries | Context: Transvaginal ultrasound |
| Total testosterone raised | Woman | Testosterone result (`lab.testosterone_result`) | Recorded (`POSITIVE`) | raised | Classification: Raised. Context: Total testosterone |
| No other blood tests yet | Woman | Other information (`other.information`) | Recorded (`POSITIVE`) | No other blood tests yet | — |

#### Vignette 2

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 24 | Woman | Age (`person.age`) | Recorded (`POSITIVE`) | 24 | — |
| trying for 12 months | Couple | Time trying to conceive (`couple.trying_duration`) | Recorded (`POSITIVE`) | 12 months | — |
| No period for 8 months | Woman | Menstrual pattern (`history.menstrual_pattern`) | Recorded (`POSITIVE`) | Details: No period for 8 months | — |
| runs about 70 km a week | Woman | Diet, exercise and training (`context.reported_diet_exercise_training`) | Recorded (`POSITIVE`) | runs about 70 km a week | — |
| BMI 18 | Woman | Body weight, BMI or weight history (`context.body_weight`) | Recorded (`POSITIVE`) | BMI 18 | — |
| Partner's semen analysis normal | Partner | Semen analysis (`investigation.semen_analysis`) | Recorded (`POSITIVE`) | normal | — |
| Pregnancy test negative | Woman | Pregnancy test result (`test.pregnancy_result`) | Negative (`NEGATIVE`) | negative | — |
| LH low | Woman | LH result (`lab.lh_result`) | Recorded (`POSITIVE`) | low | Classification: Low |
| FSH low | Woman | FSH result (`lab.fsh_result`) | Recorded (`POSITIVE`) | low | Classification: Low |
| Estradiol low | Woman | Estradiol result (`lab.estradiol_result`) | Recorded (`POSITIVE`) | low | Classification: Low |
| Prolactin normal | Woman | Prolactin result (`lab.prolactin_result`) | Recorded (`POSITIVE`) | normal | Classification: Normal |
| TSH normal | Woman | TSH result (`lab.tsh_result`) | Recorded (`POSITIVE`) | normal | — |

#### Vignette 3

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 32 | Woman | Age (`person.age`) | Recorded (`POSITIVE`) | 32 | — |
| trying for 18 months | Couple | Time trying to conceive (`couple.trying_duration`) | Recorded (`POSITIVE`) | 18 months | — |
| Irregular periods for a year | Woman | Menstrual pattern (`history.menstrual_pattern`) | Recorded (`POSITIVE`) | Details: Irregular periods for a year | — |
| milky nipple discharge | Woman | Milky nipple discharge (galactorrhea) (`symptom.galactorrhea`) | Present (`POSITIVE`) | milky nipple discharge | — |
| tired | Woman | Other information (`other.information`) | Recorded (`POSITIVE`) | tired | — |
| gaining weight | Woman | Body weight, BMI or weight history (`context.body_weight`) | Recorded (`POSITIVE`) | gaining weight | — |
| often feels cold | Woman | Other information (`other.information`) | Recorded (`POSITIVE`) | often feels cold | — |
| Partner's semen analysis normal | Partner | Semen analysis (`investigation.semen_analysis`) | Recorded (`POSITIVE`) | normal | — |
| Prolactin mildly raised | Woman | Prolactin result (`lab.prolactin_result`) | Recorded (`POSITIVE`) | mildly raised | Classification: Raised |
| No other blood tests yet | Woman | Other information (`other.information`) | Recorded (`POSITIVE`) | No other blood tests yet | — |

#### Vignette 4

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 38 | Woman | Age (`person.age`) | Recorded (`POSITIVE`) | 38 | — |
| trying for 7 months | Couple | Time trying to conceive (`couple.trying_duration`) | Recorded (`POSITIVE`) | 7 months | — |
| Regular cycles, shortened from 29 to 24 days over two years | Woman | Menstrual pattern (`history.menstrual_pattern`) | Recorded (`POSITIVE`) | Details: Regular cycles, shortened from 29 to 24 days over two years | — |
| Partner not yet tested | Partner | Semen analysis (`investigation.semen_analysis`) | Not assessed (`NOT_ASSESSED`) | — | Performance: Not performed. Context: Partner not yet tested |
| AMH low for her age | Woman | AMH result (`lab.amh_result`) | Recorded (`POSITIVE`) | low for her age | Classification: Low |
| FSH raised on cycle day 3 | Woman | FSH result (`lab.fsh_result`) | Recorded (`POSITIVE`) | raised | Classification: Raised. Context: Cycle day 3 |
| Antral follicle count 4 | Woman | Antral follicle count (`assessment.antral_follicle_count`) | Recorded (`POSITIVE`) | 4 | — |

#### Vignette 5

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 31 | Woman | Age (`person.age`) | Recorded (`POSITIVE`) | 31 | — |
| trying for 2 years | Couple | Time trying to conceive (`couple.trying_duration`) | Recorded (`POSITIVE`) | 2 years | — |
| Regular 28-day cycles | Woman | Menstrual pattern (`history.menstrual_pattern`) | Recorded (`POSITIVE`) | Details: Regular 28-day cycles | — |
| Treated for chlamydia at 22 | Woman | Chlamydia treatment (`history.chlamydia_treatment`) | Present (`POSITIVE`) | at 22 | — |
| ectopic pregnancy at 27 | Woman | Ectopic pregnancy (`history.ectopic_pregnancy`) | Present (`POSITIVE`) | at 27 | — |
| Partner's semen analysis normal | Partner | Semen analysis (`investigation.semen_analysis`) | Recorded (`POSITIVE`) | normal | — |
| Mid-luteal progesterone confirms ovulation | Woman | Progesterone result (`lab.progesterone_result`) | Recorded (`POSITIVE`) | confirms ovulation | Context: Mid-luteal |

#### Vignette 6

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 34 | Woman | Age (`person.age`) | Recorded (`POSITIVE`) | 34 | — |
| trying for 15 months | Couple | Time trying to conceive (`couple.trying_duration`) | Recorded (`POSITIVE`) | 15 months | — |
| Regular 28-day cycles; heavy periods for 2 years | Woman | Menstrual pattern (`history.menstrual_pattern`) | Recorded (`POSITIVE`) | Details: Regular 28-day cycles; heavy periods for 2 years | — |
| Partner's semen analysis normal | Partner | Semen analysis (`investigation.semen_analysis`) | Recorded (`POSITIVE`) | normal | — |
| Mid-luteal progesterone confirms ovulation | Woman | Progesterone result (`lab.progesterone_result`) | Recorded (`POSITIVE`) | confirms ovulation | Context: Mid-luteal |
| Tubes open on hysterosalpingography | Woman | Tubal patency assessment (`investigation.tubal_patency_assessment`) | Recorded (`POSITIVE`) | tubes open | Context: Hysterosalpingography |
| Transvaginal ultrasound: a 3 cm fibroid bulging into the uterine cavity | Woman | Uterine structural findings (`imaging.uterine_structural_report`) | Recorded (`POSITIVE`) | a 3 cm fibroid bulging into the uterine cavity | Context: Transvaginal ultrasound |

#### Vignette 7

| Stated fact | Subject | Input | State | Value | Other fields |
|---|---|---|---|---|---|
| 33 | Woman | Age (`person.age`) | Recorded (`POSITIVE`) | 33 | — |
| trying for 16 months | Couple | Time trying to conceive (`couple.trying_duration`) | Recorded (`POSITIVE`) | 16 months | — |
| Regular cycles | Woman | Menstrual pattern (`history.menstrual_pattern`) | Recorded (`POSITIVE`) | Details: Regular cycles | — |
| severe period pain | Woman | Painful periods (dysmenorrhea) (`symptom.dysmenorrhea`) | Present (`POSITIVE`) | severe | — |
| deep pain during intercourse | Woman | Deep pain during intercourse (deep dyspareunia) (`symptom.deep_dyspareunia`) | Present (`POSITIVE`) | deep pain during intercourse | — |
| Partner not yet tested | Partner | Semen analysis (`investigation.semen_analysis`) | Not assessed (`NOT_ASSESSED`) | — | Performance: Not performed. Context: Partner not yet tested |
| Mid-luteal progesterone confirms ovulation | Woman | Progesterone result (`lab.progesterone_result`) | Recorded (`POSITIVE`) | confirms ovulation | Context: Mid-luteal |
| AMH normal | Woman | AMH result (`lab.amh_result`) | Recorded (`POSITIVE`) | normal | Classification: Normal |
| Tubes open on contrast ultrasound (HyCoSy) | Woman | Tubal patency assessment (`investigation.tubal_patency_assessment`) | Recorded (`POSITIVE`) | tubes open | Context: Contrast ultrasound (HyCoSy) |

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
| FCI-101 | Loaded records shall behave like any other record: they can be edited and removed, and further records can be added. | FWF-011; D4; V2 |

`fertility-knowledge-graph/specs/vignettes.md` paraphrases some facts, for example "Chlamydia infection" for "Treated for chlamydia". This table keeps the assignment wording.

## 27. Acceptance criteria for clinical search and input

These criteria are numbered separately from Section 11. Criteria 1 to 20, 22 to 26 and 42 of the [UX amendment](clinical-input-forms-amendment.md), Section 16, also belong to this section.

- **CI-1** Exactly the 34 inputs and Other information can be browsed. Each input is found by its name and by each of its search terms. No graph node, condition or diagnosis is offered. **FCI-002, FCI-010**
- **CI-2** The input keys in the presentation data equal those of the mapping catalog version it names. Removing or adding a key on one side is detected. Neither the catalog nor the graph is changed. **FCI-003**
- **CI-3** The same search in the same section gives the same inputs in the same order in an empty case, after loading each vignette and after an assessment, without a recommendation. **FCI-011, FCI-012**
- **CI-4** A search without a match selects nothing, shows W11. **FCI-013, FCI-014**
- **CI-5** No text at entry says that an input is relevant, applicable or used in the assessment because it is available, grouped or mapped. No name, description or search term contains a threshold. **FCI-001, FCI-004, FCI-005**
- **CI-6** Each section offers exactly the inputs of Section 18: 32 for the Female partner, 16 for the Male partner and 1 for the Couple, and Other information in each. FSH and LH measurement and 17-hydroxyprogesterone measurement are offered for the Female partner only. **FCI-020, FCI-021, FCI-023**
- **CI-7** Before semen analysis is confirmed, the interface states that the male partner provides the specimen. **FCI-022**
- **CI-8** `NEGATIVE` is offered for exactly the nine inputs in Section 19, as Absent for eight and Negative for the pregnancy test. A new record offers only the choices that fit its input, and none is preselected. Records with each of the six states are shown, edited and submitted without loss. A record with Nothing recorded differs from no record. **FCI-030, FCI-031, FCI-032**
- **CI-9** While a record with a value is edited, changing its state to each other offered state leaves the value and all other fields unchanged. **FCI-033**
- **CI-10** A semen analysis reported as "normal" is submitted with state `POSITIVE` and value "normal", and is shown as "Recorded" and "normal". The words positive and abnormal do not appear for it. A new result cannot be confirmed without a result or an answer. A negative pregnancy test is submitted as `NEGATIVE` and shown as "Negative", and an absent polycystic ovarian morphology as "Absent". **FCI-034 to FCI-037**
- **CI-11** `5.20` and `5,20` are submitted with their original text and a number equal to it. "low" and "<0.5" are submitted as text. **FCI-040**
- **CI-12** `1,234` cannot be confirmed as a number until the doctor clarifies it, and the entry is kept. **FCI-041, FCI-095**
- **CI-13** A laboratory number can be confirmed and submitted without a unit or range, and a unit and range can be recorded and are submitted as entered. Other inputs offer only the units of Section 20. No statement of normal, abnormal, high or low appears, and no value is rejected as implausible. **FCI-042 to FCI-045**
- **CI-14** Entering "35 to 60 days" as menstrual details leaves the pattern Not classified, and the record can be confirmed. Each classification is submitted only after the doctor selects it, is shown without a definition, and can have its own origin. **FCI-050 to FCI-053**
- **CI-15** Every record the doctor creates, including a further record and Other information, starts with the origin Not established, can be confirmed with it, and is then submitted as `UNRESOLVED`. No other origin is preselected or suggested, whatever is entered. The origin can always be changed. **FCI-060, FCI-061, FCI-095, FCI-119 to FCI-121**
- **CI-16** A date entered without a time is shown and submitted unchanged as text, and the request contains no timestamp for it. **FCI-062 to FCI-064**
- **CI-17** Other information is submitted unchanged and returned as `OUT_OF_CONTRACT`. The privacy warning and the statement that it is not used in the assessment are visible. Two separate records can be kept. **FCI-070 to FCI-075**
- **CI-18** Answering any one investigation question leaves the others unanswered. The three investigation questions appear only for the ten investigation inputs. **FCI-080, FCI-081**
- **CI-19** Recording a prolactin result creates no prolactin measurement, and the reverse. The result may be named as related, with the statement that it does not show that the complete investigation was performed. **FCI-082**
- **CI-20** Contradictory investigation answers stay as entered and lead to the errors the backend returns, shown at the field concerned with the input's name and the subject's label. **FCI-083, FCI-097**
- **CI-21** Edit opens the current content and changes only the edited fields of that record. Adding the same field again opens an empty record with W14, and no function copies a record. Remove asks first and deletes one record. The input of a record cannot be changed. **FCI-090 to FCI-092, FCI-128**
- **CI-22** Two records of the same input that differ in one field can be told apart, two identical records both stay, and none is marked as preferred. **FCI-093, FCI-094**
- **CI-23** An entry that cannot be confirmed says why at the field concerned and keeps everything entered. Omitting any optional field or the origin does not prevent confirmation. **FCI-095, FCI-096**
- **CI-24** Each of the six inputs without a graph mapping can be recorded in full, and is submitted. Acne, progesterone result, pregnancy test result, antral follicle count and the age of the Male partner show W1. Time trying to conceive shows W2. The age of the Female partner shows neither, because it decides which PCOS criteria apply. Empty optional fields are omitted from the request. **FCI-098**
- **CI-25** Loading each vignette gives exactly the records in Section 26, and each can be edited, added to and removed. The backend accepts all seven cases. **FCI-100, FCI-101**
- **CI-26** A record with a value and the state Nothing recorded, Not assessed or Not applicable cannot be confirmed. The interface names the contradiction and keeps both the state and the value. **FCI-038**
- **CI-27** "Does not apply" for an investigation is submitted with the state `NOT_APPLICABLE` and accepted. "Report available" is not offered, and an existing record that contains it keeps it. A result entered together with "Not performed" or "Does not apply" is kept, and the form asks which is right. If the record is confirmed anyway, the backend's error is shown and nothing is lost. **FCI-039**
- **CI-28** An age is submitted as `POSITIVE` and shown as "Recorded". The words positive and abnormal do not appear for it. **FCI-046**
- **CI-29** The classification is offered for exactly the seven results in Section 20.1, with the label and explanation of FCI-056, and starts as Not classified. Entering "low", or a number outside its reference range, leaves it Not classified, and the record can be confirmed. **FCI-054 to FCI-056**
- **CI-30** `5.20` with a unit, a range and Raised is submitted with `reportedDetails` `5.20`, `classification` `RAISED`, and the unit and range as entered. Changing or removing the classification leaves the entry unchanged. **FCI-057, FCI-059**
- **CI-31** "low-normal" is kept as entered and submitted without a classification. **FCI-058**

## 28. Limitations and open points of this contribution

### 28.1 Limitations

- Not every mapped input leads to an evaluated relationship in V1. Those with an approved condition are menstrual pattern, dysmenorrhea, deep dyspareunia, chlamydia treatment, ectopic pregnancy, polycystic ovarian morphology, galactorrhea, hirsutism, the seven results in Section 20.1 and the three in Section 20.2.
- No vignette has a menstrual classification, so the relationship that depends on it stays indeterminate until the doctor selects one.
- The backend also reports a missing unit and reference range for numbers such as an age or a follicle count. The interface shows these notes only for laboratory results (FAR-111).
- The privacy warning cannot prevent a doctor from entering identifying information in free text.
- "Recorded" for other information extends the meaning of `POSITIVE` in the Clinical Input Model (Section 19.3).
- There are no structured timestamps. Dates and times are context text (FCI-064).
- A record cannot be copied (FCI-091).
- The application does not read the meaning of entered text. A record with the state Present and the text "denies pain" is evaluated by its state.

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

> **Changed on 2026-12-27 (TASK-072):** the sections have a color and an icon, they open and close, and the third one is named "Couple" as in Case information. CFC-040 to CFC-047 govern.

> **Changed on 2026-12-27 (TASK-075):** each of the three sections begins with four groups that start closed: supported causes, causes to consider, entries to classify and suggested investigations. The other causes and investigations follow under "Other causes" and "Other investigations". The parts below them open and close in the same way. The part "Evaluated causes" is removed: a short sentence stands at the top, and M20 under "Limitations". CFC-060 to CFC-065 govern, also for FAR-080, FAR-102, FAR-104 and the headings of M33 and of the causes to consider.

A result begins with the statements that concern everyone. Three sections follow, for the Female partner, the Male partner and the couple, and then the part for the whole assessment. This is the order:

1. The provisional statement; M4 or M22 if no cause is supported; the short form of the notice (M20, CFC-065); M8; M1 if no investigation is Outstanding.
2. For each of the three subjects, the first six parts of the table, each only with content. If no cause is supported, M21 or M22 stands there (FAR-103). M21 does not replace the causes listed as related or needing clarification.
3. For the whole assessment, the last three parts of the table.

A case with only the age of the Female partner shows M21 for her and M22 for the Male partner. An empty case is not assessed (FWF-092).

| Part | Content | Response property |
|---|---|---|
| Possible causes | Possible causes in two groups, and a separate list of related causes | `candidates` |
| Findings the application concluded from the records | Intermediate findings, such as ovulatory dysfunction | `relationships.reached[].derivedConceptId` |
| Questions still open | Questions the assessment could not settle, and what the doctor can do | `coverage.unresolvedTargets`; relationships with outcome `INDETERMINATE` |
| Missing or uncertain information | Records that establish no finding | `inputs` with `INFORMATION_NOT_ESTABLISHED` |
| Investigations | Investigations linked to an open question, by status; only Outstanding ones are suggestions | `investigations` |
| Other recorded information | Every record that was not used or appears in no other part of the section (FAR-101) | `inputs`, `validationIssues`, `investigationRecordConflicts` |
| Investigation options for the open questions | Combinations of investigations and what they do not cover; only if one was returned (FAR-109) | `coverage` |
| Limitations | What the assessment cannot say | `limitations` |
| Reference details | The technical content of the whole assessment (FAR-098) | All, with `graphEdges` |

"Limitations" also shows which causes this version can evaluate, with the complete notice M20 (`causeCoverage`, Section 31.3).

| ID | Requirement | Source |
|---|---|---|
| FAR-001 | These parts shall be presented separately and named, so that a provisional candidate, unresolved information, missing information and a suggestion cannot be mistaken for one another. | B2; ECS-018, NSP-005 |
| FAR-002 | The interface shall show what the backend returned. It shall not add, remove, merge, reorder by importance, or reinterpret a candidate, outcome, suggestion or limitation. | FWF-002; API-024; DR-003; B3 |
| FAR-003 | Withdrawn on 2026-12-25. FAR-102 replaces it. | B1; ECS-025; empty-part statement proposed |
| FAR-004 | A concise explanation shall come first and the detailed reasoning shall be available from it. The concise explanation shall be understandable without knowing the graph. | ECS Section 10 |
| FAR-005 | No score, rank number, percentage, probability, likelihood wording, or graphical substitute such as a bar or confidence color shall appear. | DR-005, DR-006; ECS-014; API-026 |
| FAR-006 | Every candidate, relationship, derived finding, open question, suggestion and record shall appear in the section of the subject the backend returned for it, with the labels of Section 5. It shall not be moved to another section. Results for different subjects shall not be combined. | P3; FWF-040; ECS-003; DR-020 |
| FAR-007 | The provisional statement (FWF-090) and the marking of a stale result (FWF-065) shall apply to every part of the result. | FWF-065, FWF-090 |

### 30.1 Doctor-facing language (added 2026-12-25)

| ID | Requirement | Source |
|---|---|---|
| FAR-097 | Doctor-facing screens shall not use technical terms of the application. These are: graph, node, edge, relationship (between medical concepts), mapping, traversal, identifiers such as E016, LG001 and SRC-007, and arrows between concepts. The rule covers visible text, accessible names, tooltips and error messages. It does not cover "Reference details", the doctor's own entries or quoted source passages. | UX-008 |
| FAR-098 | Each explanation shall have exactly one closed section named "Reference details". It holds everything technical that belongs to the explanation: identifiers, the complete original description, path, outcome, conditions, logical groups, all evidence with links, and every returned limitation that is not shown above it. Its accessible name shall also state what it belongs to. One further section of this name holds the technical content of the whole assessment. | UX-008; ECS-012; assignment: "each step links to its edge and source" |
| FAR-099 | A change of wording shall change no meaning. The situations of Section 30.1 shall keep different texts. | Project Owner, 2026-12-25 |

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
| The doctor recorded that it was not assessed | State `NOT_ASSESSED` | "Not assessed" or "Not tested" (Section 19) |

Established abbreviations may stand alone: AMH, FHA, FSH, LH, PCOS, POI and TSH. Every other medical name appears in full, with its abbreviation where it has one.

### 30.2 What is shown (added 2026-12-25)

| # | Information | Rule | Recognized by |
|---|---|---|---|
| 1 | Reported positive finding | Always shown | A record with `POSITIVE` |
| 2 | Reported negative finding | Always shown, for example "Acne: Absent". It is never described as excluding a cause. | A record with `NEGATIVE` |
| 3 | Classification or conclusion | Shown, with who made it: "Recorded as …" for a person, "concluded by the application" for the application | `classification`; `derivedConceptId` |
| 4 | Empty or unrecorded field, empty part | Not shown | No content |
| 5 | Finding that could not be derived | Not shown, unless it leaves a question open. Then rule 6 applies. | No `derivedConceptId`; no open question and no `INDETERMINATE` outcome |
| 6 | Missing information that needs the doctor | Explained once, with what is open and what the doctor can do | Section 30.3 |

Unknown, Not assessed, Not tested and Not applicable are answers of the doctor. They are always shown, each with its own label. The rules read only returned lists, codes and recorded fields. They evaluate nothing.

| ID | Requirement | Source |
|---|---|---|
| FAR-100 | **Every record shall appear at least once in the results of its own section, with its entry and its state, without opening "Reference details".** | UX-009; ECS-025 |
| FAR-101 | "Other recorded information" shall list every record that this version did not use (W1, W4 to W8), and every other record that appears in no other part of its section. Each has one line and one text. An evaluated record without a cause to stand under is shown with M25, M26 or M27. | UX-009; FAR-060 |
| FAR-102 | A part without content shall be left out together with its heading. An absence shall never be shown as a normal or reassuring result. | UX-009; replaces FAR-003 |
| FAR-103 | For a partner or the couple without a supported cause, M21 or M22 shall be shown once. M22 is not used for the couple, because an empty case is not assessed (FWF-092). | TASK-049 |
| FAR-104 | These statements shall stay visible for every result without opening anything, each once: the provisional statement, M8, the short form of M20 (CFC-065), and M1 whenever no investigation is Outstanding for anyone. | FAR-045, FAR-062, FAR-094; FWF-090 |
| FAR-105 | "Questions still open" shall have one entry for each returned open question. It names the question, why it is open as far as the response says so, the records behind it, and what the doctor can do (Section 30.3). An `INDETERMINATE` outcome belongs to the entry of its target. If its target has no entry, it has an entry of its own. | UX-009; FAR-031, FAR-050 |
| FAR-106 | The complete explanation of an open question shall appear once. A card of a possible cause may refer to it in one line. Investigations stay a separate part, because a question is not a suggestion. | UX-009; FAR-001, FAR-041 |
| FAR-107 | Unmet and unsettled conditions of a possible cause shall stay visible on its card. | FAR-021; TASK-049 |
| FAR-108 | On an investigation card, an unanswered applicability or performance question shall be shown as Unanswered, because the investigation is linked to an open question. Everywhere else, unanswered questions are not shown. Unknown is an answer and is always shown. | UX-009; FAR-040; NSP-006 |
| FAR-109 | "Investigation options for the open questions" shall appear only when the response contains at least one combination. Leaving it out hides nothing else: M20, every individual investigation with its status, every open question, and every limitation that needs the doctor's attention stay visible. Only its secondary limitations are then in the "Reference details" of the whole assessment (FAR-080). | UX-009; FAR-053; H5 |
| FAR-110 | The partner shall be named on a record or question in the results only where it differs from the section, for example the couple's time trying to conceive behind a question about the Male partner. Investigations and the texts M10, M12 and M19 keep naming the person as today. | UX-001; FAR-006, FAR-048 |
| FAR-111 | The notes about a missing unit or reference range shall be shown for a laboratory result entered as a number, and for no other record. The same applies to the note that the units of the value and the range differ. | CIN-012, CIN-015 |

Section 12.5 of the [UX amendment](clinical-input-forms-amendment.md) records which findings would disappear without FAR-100 and FAR-101. Its Section 17 defines the checks that detect such a loss.

### 30.3 What is open and what the doctor can do (added 2026-12-25)

| Situation | Text | Action |
|---|---|---|
| The record behind the question is not classified | M28 | — |
| The records differ | M30 | — |
| The record says Unknown | The state label and M29 | — |
| No record, unknown or not performed | M31 | "Go to the investigation questions" |
| Record unclear | M13. M30 is not shown in addition to M13, which already says that the records contradict each other and that none is preferred. | — |
| No investigation can be named | M2 | None; the decision is the doctor's |

No text says that an answer will lead to support or to a suggestion (FWF-076). A reason is stated only if a returned code or the record itself states it.

## 31. Candidates

| Shown as | `category` and `contextCategory` |
|---|---|
| Possible causes supported by the recorded information | `GROUP_1_GRAPH_SUPPORTED_PROVISIONAL` |
| Possible causes that need clarification | `GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION` |
| Related to the recorded information, but not supported: This version cannot evaluate these | `CONTEXTUAL`, `STRUCTURAL_OR_UNSUPPORTED` |
| Related to the recorded information, but not supported: Evaluated, but not supported | `CONTEXTUAL`, `NO_CURRENT_GRAPH_SUPPORTED_SUPPORT` |
| Related to the recorded information, but not supported: Cannot currently be assessed | `CONTEXTUAL`, `NOT_EVALUABLE` |

| ID | Requirement | Source |
|---|---|---|
| FAR-010 | The first group shall be shown before the second. The contextual list shall be separate from both and shall not look like a third rank. | DR-026, DR-029 |
| FAR-011 | Candidates within a group shall be shown as unranked. The interface shall say that their order has no clinical meaning and shall not say that they are equally likely. | DR-023; ECS-008; API-026 |
| FAR-012 | When no cause is supported, the interface shall say so with M4, M21 or M22 (FAR-103). It shall not present the first entry of another group as the leading candidate. | DR-027; B2; Project Owner decision, 2026-12-25 |
| FAR-013 | A candidate requiring clarification shall not be described as unlikely, and a contextual candidate shall not be described as suspected, excluded or ruled out. | ECS-007; DR-033 to DR-035 |
| FAR-014 | The list "Related to the recorded information, but not supported" shall explain that an entry appears there because recorded information is related to it, and that this says nothing about whether the recorded result was normal or abnormal. A cause named on a card under FAR-093 stays in this list. | ECS-024, ECS-026; DR-035; Project Owner decision, 2026-12-25 |
| FAR-015 | Supporting relationships and records shall be listed, never counted or summed. Relationships that rest on the same records shall be shown as one basis. A logical group shall not appear as support in addition to its members. | DR-007, DR-018, DR-019; API-032 |

| FAR-019 | When a relationship rests only on risk history or another qualification that its graph description states, the concise explanation shall include that statement. The card shows the returned `shortDescription` unchanged, and the detail shows the complete `description`. The interface shall not shorten a description itself. If `shortDescription` is `null` for a relationship on a card, it shall show the complete description. For tubal factor infertility supported by chlamydia or ectopic pregnancy history, it shall say that the basis is risk history and not demonstrated tubal obstruction. | Project Owner authorization for TASK-036, 2026-12-23; ECS-013; amended by the Project Owner, 2026-12-24; ECS-032; API-068 |

FAR-014 matters in practice: a semen analysis reported as "normal" places Male-factor infertility in this list, because V1 does not interpret the result.

### 31.1 Candidates that concern both partners

The backend returns one entry and one group for each candidate, even when records of both partners are connected to it.

| ID | Requirement | Source |
|---|---|---|
| FAR-090 | A candidate shall appear in the section of every person whose reasoning it contains, with the support, relationships and records of that person only. | P3; DR-020 |
| FAR-091 | A candidate shall be shown as supported, or as needing clarification, only for a person whose own records put it there. For the other person it shall be shown under "Grouped by the other partner's records", with what was returned for that person and the sentence: "This possible cause is shown here because of information recorded for the other partner, not this partner." | P3; FAR-006; Project Owner decision, 2026-12-25 |

### 31.2 Unexplained infertility

The backend presents Unexplained infertility by policy (`PARALLEL_UNRESOLVED_COUPLE_CANDIDATE`) whenever a relationship relevant to it was reached for either partner. It has no support in V1.

| ID | Requirement | Source |
|---|---|---|
| FAR-016 | The entry shall state that it is listed because relevant information was recorded, that it is unresolved, and that it is neither supported nor established. | API-027; ECS-001; approved decision D7.4 |
| FAR-017 | An entry in `support` of kind `D7_4_POLICY_PRESENTATION` shall not be shown as support. | API-027; REST API contract Section 7.4 |
| FAR-049 | Unexplained infertility shall be shown separately from the other candidates, as contextual and explicitly unresolved. It shall never be presented as graph-supported, as a confirmed diagnosis or as a leading candidate. It shall be the last candidate shown, in the section Couple. This shall hold even if the returned group, marker or support changes, so the interface shall recognize it by its marker or by its graph node. The group the backend returned is unchanged. | Project Owner approval of TASK-021, 2026-12-23; P5 |
| FAR-018 | The explanation shall use the partner-level reasoning and limitations of the candidate. `policyRelationships` shall not be used alone to say that a relationship was not reached, because it describes the couple subject only. | API-030, API-031; ECS-005; observed response, proposed |

### 31.3 Candidate card, connected causes and evaluated causes (added 2026-12-24)

| ID | Requirement | Source |
|---|---|---|
| FAR-092 | A graph-supported candidate shall show, without opening further detail and in this order: its name; M18a; M18b; "Based on" with each supporting record and its short relationship description, a recorded classification shown apart from the reported details, and any separate origin or note of that classification (`classificationProvenance`); "What the source says" with the passages of `sourceSummaries` and their citations; and M19 for each connected cause. Unmet and unsettled conditions follow (FAR-107). | ECS-031; Project Owner decision, 2026-12-24 |
| FAR-093 | Each cause in `unevaluatedConnectedCauses` shall be shown with M19, visibly apart from the support, the candidates and the suggestions. The complete text of M19 shall be used, never a shorter form. It shall not look like a candidate, a warning or something to do. Its relationships shall be available in the detail. | ECS-033; DR-038 |
| FAR-094 | M20 shall be shown above the candidates of every result, without opening further detail. Its lists shall be built from `causeCoverage`, and an empty list shall be left out together with its introduction. The causes shall be shown in the returned order, which is graph order. The interface shall not hold its own list of causes. | ECS-034; API-063 |

The cards never show a passage or a cause of the other partner (FAR-006, FAR-090).

## 32. Explanation of a candidate

| Level | Content |
|---|---|
| Concise | For a graph-supported candidate, the card of FAR-092. For every candidate: name; group; for each subject, the records and relationships behind it; what remains unresolved; that it is provisional |
| Reference details | For each relationship: the record as entered, the graph concept, the path including derived findings, the relationship and its direction, its description, the outcome, its limitations, and its evidence |

| ID | Requirement | Source |
|---|---|---|
| FAR-020 | Every candidate shall have both levels. The detail is the closed section "Reference details" (FAR-098). A graph-supported candidate shall name every satisfied supporting relationship and the records behind it. The complete graph description, all evidence, qualifications and source references stay in the detail. | ECS-001, ECS-002, ECS-004; DR-022; amended 2026-12-24 |
| FAR-021 | Outcomes other than satisfied shall stay visible in the explanation, including for a graph-supported candidate, with M25, M26 or M27. An unsupported relationship is covered by the sentence "Some related information cannot be evaluated by this version. See the detail." | ECS-005; DR-032; Project Owner decision, 2026-12-25 |
| FAR-022 | A relationship that was not satisfied shall be shown with M25. It shall not be called evidence against the candidate. | ECS-017; DR-014; GES-030; Project Owner decision, 2026-12-25 |
| FAR-023 | A record shall be shown with its value as entered, its state label from Section 19, its subject where FAR-110 requires it, and its origin if one is established. The raw value `POSITIVE` shall never be shown to the doctor as "positive" for a record that uses Recorded. | I3, C3, C6; ECS-015; V4 |
| FAR-024 | A finding concluded by the application shall be labeled as "concluded by the application" and shall name the record it comes from. It shall not appear as a recorded finding or a diagnosis. | GES-031; ECS Section 3.4; Project Owner decision, 2026-12-25 |
| FAR-025 | Conflicting records shall be shown together where a relationship used them, and none shall be marked as correct. | ECS-020; GES-034 |

## 33. Relationship outcomes

| `outcome` | Shown in "Reference details" as | Shall not suggest |
|---|---|---|
| `SATISFIED` | Condition met | A diagnosis |
| `NOT_SATISFIED` | Condition not met | That the candidate is excluded |
| `INDETERMINATE` | Could not be determined | Negative, normal or unlikely |
| `NOT_EVALUABLE` | Cannot currently be assessed | Missing, negative or not applicable |
| `UNSUPPORTED` | Not evaluated: outside what this version supports | Normal, negative, or an input error |
| Not reached | Not reached | Any of the above |

These six labels are approved wording. Outside "Reference details", M25 to M27 and the other texts of Section 30.1 are used.

| ID | Requirement | Source |
|---|---|---|
| FAR-030 | The five outcomes and not reached shall be shown distinctly. Outside "Reference details" they use the texts of Section 30.1, inside it the labels of this section. | ECS-018; API-030, API-031; Project Owner decision, 2026-12-25 |
| FAR-031 | For a relationship that could not be determined, the interface shall show the records concerned, including a menstrual pattern that is Not classified. It shall name a reason only when a returned limitation code states it. | ECS Section 6; FWF-002; B3 |
| FAR-032 | An unsupported relationship shall be described as a limit of the application. | ECS-024, ECS-026 |
| FAR-033 | Relationships that were not reached shall be available in the detail only and shall not be shown as missing information. | API-031; FWF-046 |

## 34. Investigations

Amended on 2026-12-24. The backend returns one status for each investigation, person and open question. Next-Step Prioritization Section 3.1 defines the statuses and their precedence; the interface does not derive them. The status is read from each question's own target, never from another question of the same investigation (API-070).

| Shown as | Returned as | Text |
|---|---|---|
| Outstanding | `OUTSTANDING` | M31, with one reason text for each returned reason |
| Record unclear | `RECORD_UNCLEAR` | M13 |
| Performed | `PERFORMED` | M16 |
| Result recorded | `RESULT_RECORDED` | M14 |
| Withheld | `WITHHELD` | M32 |
| Not applicable | `NOT_APPLICABLE` | M17 |

An entry of `unresolvedTargets` with `discoverable` `false` (API-071) has no investigation. It is shown under "Questions still open" with M2, and no investigation is named. A question without an entry is not open.

| ID | Requirement | Source |
|---|---|---|
| FAR-040 | Each returned investigation shall be shown once for each person and status, with every question it is linked to, the relationship, the evidence, and the recorded applicability, performance, report and state as separate facts. An unanswered applicability or performance question shall be shown as unanswered, also when the status is Performed. An unanswered report question is left out. Related results shall be shown apart from these facts and named as related. | ECS-009, ECS-010, ECS-021; NSP-016, NSP-022; API-065, API-066; H3 |
| FAR-041 | The statuses shall be shown in separate named groups in the order of the table. Only Outstanding investigations shall be called suggestions. No investigation shall appear in two groups for the same person and question. | NSP-005, NSP-032; REST API contract Section 7.5 |
| FAR-042 | A suggestion shall be described as an investigation linked to an open question. It shall not be called recommended, necessary, urgent, first, next or best, and the interface shall say that it is not an instruction to order it. | API-028; NSP-013, NSP-020; ECS-028 |
| FAR-043 | Several suggestions shall be shown side by side as parallel. Their order shall be stated to have no clinical meaning. | NSP-014, NSP-015 |
| FAR-044 | The interface shall not suggest repeating an investigation, also when it was performed without an interpreted result, or when an earlier one did not address the question. | NSP-008, NSP-036 |
| FAR-048 | When a question is open only because both partners are being evaluated (`PARTNER_EVALUATION`), the interface shall say so with M10 wherever the question or its suggestion is shown, and shall name the person the investigation concerns. | NSP-031; Project Owner decision, 2026-12-23; wording proposed |
| FAR-095 | Each entry of `investigationRecordConflicts` shall be shown with M13 at the records concerned, in every part that lists them. It shall say what the records disagree about, mark none as correct, and not look like an error the doctor must fix. It shall appear whether or not a question is open, and shall not lead to a suggestion or an open question. | NSP-035; API-067; FWF-052 |
| FAR-096 | The interface shall not state that a performed investigation did or did not address a question. No input for this exists (Clinical Input Model Section 13.3). | NSP-036; CIN-024 |

### 34.1 No suggestion

M1 is shown once for the whole result whenever no investigation is Outstanding for anyone in the case (FAR-104).

| Situation | How it is recognized | Shown |
|---|---|---|
| Nothing unresolved was identified | No entry in `unresolvedTargets` | M1 |
| An unresolved question has no approved investigation link | `discoverable` is `false` | M2, and M1 if nothing is Outstanding |
| An unresolved question has linked investigations, but none is Outstanding | `discoverable` is `true` and no target has the status `OUTSTANDING` | The status of each linked investigation, and M1 if nothing is Outstanding |

M3 is withdrawn. The status and its text now say what is not established.

| ID | Requirement | Source |
|---|---|---|
| FAR-045 | When no investigation is Outstanding for anyone in the case, the interface shall say once that this does not mean that no investigation is needed. This shall be visible without opening further detail. | B1; API-020; ECS-025; H4 |
| FAR-046 | The three situations shall be told apart as in the table. More than one may apply to the same result. | B1, B2; API-055 |
| FAR-047 | The interface shall not name an investigation that the backend did not return, including in M2. | FWF-076; NSP-003; B3 |

## 35. Open questions and investigation options

| ID | Requirement | Source |
|---|---|---|
| FAR-050 | Every entry of `unresolvedTargets` shall be shown as FAR-105 states, with M2 if no approved investigation link exists. | NSP-021; API-055; ECS-011; Project Owner decision, 2026-12-25 |
| FAR-051 | Alternatives shall be shown with the questions they cover. Alternatives marked `tied` shall be shown as tied, and all of them shall be shown. | API-029; NSP-024 |
| FAR-052 | Investigation options shall be described as reflecting the investigations associated with the questions that remain open, and not as the best or smallest set of tests for the patient. | NSP-025; ECS-011; Project Owner decision, 2026-12-25 |
| FAR-053 | A combination covers only the unresolved questions that have an approved investigation link. The questions it does not cover shall be named with it. When a combination is returned and the backend reports that none is complete, the interface shall say so. When no combination is returned, FAR-109 applies. Any suggestion shall be shown in both cases. Combinations contain only Outstanding investigations. | NSP Section 8.1; ECS-011, ECS-025; naming of uncovered questions proposed |

## 36. Recorded, missing and uncertain information

| Returned for a record | Shown as |
|---|---|
| `MAPPED`, with reached relationships that are all `NOT_EVALUABLE` because they do not apply to this partner (the record is in `excludedInputIds`) | W7 |
| `MAPPED`, with at least one other reached relationship whose outcome is not `UNSUPPORTED` | At the cause, conclusion or question it concerns. If there is none, under "Other recorded information" with M25, M26 or M27. |
| `MAPPED`, with reached relationships that are all `UNSUPPORTED` | W5 |
| `MAPPED`, without reached relationships | W6 |
| `UNMAPPED` | W1, but not for the age of the Female partner (Section 25.2); for time trying to conceive W3 or W4 |
| `OUT_OF_CONTRACT` | W8 |

| ID | Requirement | Source |
|---|---|---|
| FAR-060 | Every record shall appear in the result (FAR-100). A record that was not used shall have the text W1 or W4 to W8. A record shall not be described as used because an unsupported relationship lists it in `contributingInputIds`. | API-025; ECS-024, ECS-025; H1 |
| FAR-061 | Records that establish no finding shall be shown with their own state label. Unknown, Nothing recorded or No result recorded, Not assessed or Not tested, and Not applicable shall not be merged into one label. | ECS-015, ECS-016, ECS-019 |
| FAR-065 | A record that an investigation was not performed shall be named among the missing information with its person, whatever its status is. It shall not be described as a finding about that person. | ECS-019; NSP-003; proposed; amended 2026-12-24 |
| FAR-062 | Information that was never recorded shall not be listed as missing for a person. The interface shall state once, for the whole result, that information that was not recorded is not treated as normal or negative. | FWF-046, FWF-056; CIN-006; statement proposed |
| FAR-063 | A value shall be shown as entered, next to its unit and reference range as entered. The application shall not mark it as normal, abnormal, high or low. The returned range comparison is shown with the texts of Section 44.2. A classification recorded by the doctor shall be shown separately, labeled as recorded. | FCI-044; API-053; CIN-017 |
| FAR-064 | Entries in `validationIssues` shall be stated neutrally as facts about the record, only as FAR-111 states. They shall not be presented as errors or as something the doctor must supply. | API-017; FWF-082; REST API contract Section 7.3; H2 |

## 37. Evidence and identifiers

| ID | Requirement | Source |
|---|---|---|
| FAR-070 | Each relationship shown shall lead to its description and evidence: source identifier, document, year, version, locator, passage summary, and DOI, PMID or URL where recorded. Graph text shall be shown exactly as returned. | ECS-012; REST API contract Sections 7.9 and 8.2 |
| FAR-071 | Evidence shall be described as support for the relationship in general, not for the patient having a condition. | ECS-013; GES-038 |
| FAR-072 | The interface shall say that the application did not open the sources and that no approved classification of evidence certainty exists. | API-033, API-035; ECS Section 5 |
| FAR-073 | The recorded evidence status shall appear in "Reference details" as "Recorded status of the source", without a color or symbol suggesting certainty. | ECS Sections 5 and 15; Project Owner decision, 2026-12-25 |
| FAR-074 | Incomplete evidence shall be shown as a limitation of traceability. It shall not change how a candidate or outcome is presented. | API-034; ECS Section 9 |
| FAR-075 | The doctor shall be able to open a recorded source URL. It shall open only on the doctor's action, separately from the application, and only for a web address (`http` or `https`). The case and the result shall stay as they are, and nothing from them shall be added to the address. | TASK-024 source-opening decision of 2026-12-21; FWF-003; separate opening proposed |
| FAR-076 | The citation shall stay visible whether or not the source opens. The interface shall not claim that opening succeeded or that a source was checked. | TASK-024; API-033 |
| FAR-077 | Relationship and source identifiers such as E052 and SRC-008 shall be visible in "Reference details" and shall not be needed to understand the concise explanation. Response-only labels such as `traceId` shall not be presented as references. | ECS-030; REST API contract Section 7.7; Project Owner decision, 2026-12-25 |

## 38. Limitations and fixed wording

### 38.1 Limitation codes

| Code | Shown with | Meaning conveyed |
|---|---|---|
| `PROVISIONAL_DECISION_SUPPORT_ONLY` | Whole result; candidate | Provisional; supports the doctor's decision |
| `EVIDENCE_SOURCES_NOT_OPENED` | Evidence | The application did not open the sources |
| `NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION` | Evidence | No approved classification of certainty is available |
| `INPUT_UNMAPPED` | Record | As W1; not used to evaluate possible causes |
| `INPUT_OUT_OF_CONTRACT` | Record | As W8; recorded in the doctor's own words and not used |
| `SUBJECT_UNRESOLVED` | Record | The person is not established, so the record was not used |
| `INFORMATION_NOT_ESTABLISHED` | Record; relationship | The record establishes no finding |
| `RELATIONSHIP_INDETERMINATE` | Relationship; candidate | Could not be determined |
| `RELATIONSHIP_UNSUPPORTED` | Relationship; candidate | Outside what this version supports |
| `RELATIONSHIP_NOT_EVALUABLE` | Relationship; candidate | Cannot currently be assessed |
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
| `GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY` | Coverage | Reflects the open questions, not the right tests for the patient |
| `TARGET_WITHOUT_APPROVED_INVESTIGATION` | Open question | M2 |
| `NO_COMPLETE_COVERAGE_COMBINATION` | Coverage | No complete combination is available |

| ID | Requirement | Source |
|---|---|---|
| FAR-080 | Every returned limitation shall be available with the item it concerns, using its code to select fixed wording. A limitation that needs the doctor's attention shall be visible without opening anything. Only these secondary limitations may stand exclusively in "Reference details": `EVIDENCE_METADATA_INCOMPLETE`, `SOURCE_NOT_REGISTERED`, `SOURCE_REGISTRY_ENTRY_INCOMPLETE`, `SOURCE_LOCATION_NOT_RECORDED`, `GROUP_MEMBER_NOT_REACHED`, `TIMING_NOT_RECORDED`, and, when no combination is returned, `GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY` and `NO_COMPLETE_COVERAGE_COMBINATION`. Backend message text shall not be used. | ECS-025; FWF-083; REST API contract Section 8.2; H5 |
| FAR-081 | An unrecognized limitation code shall be shown as an additional limitation. Its code shall be in "Reference details". It shall not be hidden. | ECS-025; Project Owner decision, 2026-12-25 |
| FAR-082 | A limitation shall not be available only through color, a symbol, or a pointer action such as hovering. | Proposed |

Because V1 offers no structured timestamps (FCI-064), `TIMING_NOT_RECORDED` can appear although the doctor entered a date as context text. Its wording shall refer to a structured time and shall not say that no date was given.

### 38.2 Approved messages

> **Changed on 2026-12-26 (TASK-069):** I1 to I3 replace W1, W5 and W7 where the [guided-input amendment](../01-domain/guided-input-amendment.md), Section 8, names them. A record is quoted by its answer.

| ID | Text |
|---|---|
| M1 | No investigation was suggested. This does not mean that no investigation is needed. |
| M2 | This question remains unresolved. This version cannot name an investigation for it. |
| M3 | Withdrawn on 2026-12-24. |
| M4 | The recorded information does not support any of the causes this version evaluates. This does not exclude any cause. |
| M5 | Listed because information relevant to it was recorded. It is unresolved, and it is neither supported nor established. |
| M6 | Connected to recorded information, but not evaluated in this version. This does not show whether the recorded result was normal or abnormal. |
| M7 | The order within this group has no clinical meaning. |
| M8 | Information that was not recorded is not treated as normal or negative. |
| M9 | This result has no recorded classification, so it was not evaluated. This does not show whether it was normal or abnormal. |
| M10 | This question is open because both partners are being evaluated. No recorded finding points to it. |

Approved on 2026-12-24. `{…}` is replaced by returned names or the recorded result.

| ID | Shown for | Text |
|---|---|---|
| M11 | Withdrawn on 2026-12-26; replaced by M31 | Recorded as applicable and not performed. It is linked to this question. This is not an instruction to order it. |
| M12 | Withdrawn on 2026-12-26 with its status | {Test} is linked to this question. Does it apply to the {partner}? This is a question, not a recommendation. |
| M13 | Record unclear: contradiction; data-consistency warning | The records for this investigation contradict each other. All are shown, and none is preferred. |
| M14 | Result recorded | A related result is recorded: {result}. It does not show that the complete investigation was performed. |
| M15 | Withdrawn on 2026-12-26; replaced by the reasons of M31 | It is not established whether this investigation was performed. |
| M16 | Performed | Recorded as performed. This does not establish that this question was assessed. This version does not interpret the result recorded with this investigation. |
| M17 | Not applicable | Recorded as not applicable. *With a related result, also:* A related result is also recorded: {result}. |
| M18a | Candidate card | Provisional. Not a diagnosis. |
| M18b | Candidate card | At least one recorded finding matches the evidence this application uses for this cause. This does not mean that diagnostic criteria are met or that other causes have been excluded. |
| M19 | Connected cause on a card | {Cause} is connected to findings in this case but cannot be evaluated by this version. This does not indicate that {Cause} is present or suspected, and it has not been excluded. |
| M20 | Notice of evaluated causes | The text of Explainability and Clinical Safety Section 3.8. The complete notice also follows M4 and M22. |

Approved on 2026-12-25.

| ID | Shown for | Text |
|---|---|---|
| M21 | A person or the couple with records, but without a supported cause | The recorded information does not support any cause this application can currently evaluate for the {Female partner, Male partner, couple}. This does not exclude any cause. |
| M22 | A person without records | No patient information has been recorded for the {Female partner, Male partner, couple}. |
| M23 | A cause that cannot be assessed | This cause cannot currently be assessed by the application. |
| M24 | A cause that was evaluated and is not supported | The recorded information does not support this cause in this assessment. This does not exclude it. |
| M25 | A condition that is not met | {Finding}: the recorded information does not meet the condition for supporting {cause}. |
| M26 | A condition that could not be settled | {Finding}: It could not be determined whether the recorded information supports {cause}. |
| M27 | A condition that cannot be assessed | {Finding}: The application cannot currently assess whether this information supports {cause}. |
| M28 | An open question whose record is not classified | No classification is recorded. If a clinician has assigned one, you can add it to this record. |
| M29 | An open question whose record says Unknown | You can edit this record when you have more information. |
| M30 | Records that differ, except contradictory investigation records (M13) | These records differ. You can review them under Case information. The application has not chosen between them. |

Approved on 2026-12-26.

| ID | Shown for | Text |
|---|---|---|
| M31 | Outstanding | {Reasons.} It is linked to this question: {question}. Suggestions for your decision, not instructions to order a test. |
| M32 | Withheld | Not suggested while {FSH or estradiol} is recorded as low. The cited source describes the evaluation of PCOS with normal FSH and estradiol. This does not exclude PCOS, and it does not mean that the test was done or can never be useful. The decision is yours. |
| M33 | Missing classification | {Cause} cannot be evaluated yet. Classify {record}: {entry}. This assessment can be completed. |
| M34 | Result that does not fit | {Result} is recorded. It does not support this cause. |
| M35 | Work-up without a record | No record: {parts}. This is an overview, not a suggestion to order a test. |
| M36 | Safeguard: a returned result without a usable age | The age decides which PCOS criteria apply. No usable age is recorded for the {partner}, so PCOS is at most to consider. |
| M37 | PCOS criterion, under 18 years | The criteria for adolescents are used, because the recorded age is {age}: androgen excess and ovulatory dysfunction must both be present. *If recorded:* Polycystic ovaries are recorded, but do not count. *Always:* The limit of 18 years is a convention of this application, not of the cited source. This does not exclude PCOS. |
| M38 | PCOS criterion, from 18 years | The criteria for adults are used, because the recorded age is {age}: two of three features. The limit of 18 years is a convention of this application, not of the cited source. |

The reasons of M31, the range comparison texts, the PCOS texts and the guideline notes G1 to G4 are defined once, in the [amendment record](../02-reasoning-engine/reference-range-and-next-step-amendment.md) and Differential Ranking Section 11.

In M19, `{Cause}` is the abbreviation at the end of the graph name, or the complete name if there is none. For POI the text is: "POI is connected to findings in this case but cannot be evaluated by this version. This does not indicate that POI is present or suspected, and it has not been excluded."

If a related result has no text to show, M14 and M17 name the input instead. The last sentence of M16 is shown only when a result is recorded with the investigation, as defined in Clinical Input Model Section 13.2. A related result never causes it.

In M14 and M17, `{result}` is the input name with the recorded entry and its classification, for example "AMH result: “low for her age”, recorded as Low".

M4 applies to FAR-012, M5 to FAR-016, M6 to causes this version cannot evaluate (FAR-014), M7 to FAR-011 and FAR-043, and M8 to FAR-062. M9 applies to FAR-060, for each result of Section 20.1 that has no classification, and M10 to FAR-048. M21 and M22 apply to FAR-103, M23 and M24 to FAR-014, M25 to M27 to FAR-021, FAR-022 and FAR-101, and M28 to M30 to FAR-105. M28 proposes no classification and does not say that one would lead to support.

### 38.3 Other approved texts (added 2026-12-25)

| Shown for | Text |
|---|---|
| Above the related causes | These entries appear because recorded information is related to them. This says nothing about whether a recorded result was normal or abnormal. |
| A cause grouped by the other partner's records | This possible cause is shown here because of information recorded for the other partner, not this partner. |
| Above the linked investigations | An investigation linked to an open question: |
| Relationships of a card that are outside this version | Some related information cannot be evaluated by this version. See the detail. |
| `RELATIONSHIP_INDETERMINATE` | This could not be determined. |
| `RELATIONSHIP_UNSUPPORTED` | This version cannot evaluate this. |
| `RELATIONSHIP_NOT_EVALUABLE` | The application cannot currently assess this. |
| `GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY` | These options reflect the investigations associated with the questions that remain open. They do not identify which tests are right for the patient. |
| `NO_COMPLETE_COVERAGE_COMBINATION` | No combination of the recorded investigations covers all open questions for which this version can name an investigation. |
| Menstrual pattern recorded as Regular | A menstrual pattern classified as Regular does not settle whether ovulatory dysfunction is present: this version leaves that open. *W13 follows.* |
| Unrecognized limitation code (FAR-081) | An additional limitation was returned. Its code is in "Reference details". |
| Rejected entry with an unrecognized code | This was not accepted by the assessment. The code is in a closed "Reference details" section below the list of errors. |
| Choice between several records; link to a record | Choose the one to edit. / Edit this record |
| Finding concluded by the application | {Finding} – concluded by the application for {subject}. It is not a recorded finding and not a diagnosis. |

### 38.4 Display decisions of TASK-047 to TASK-049 (added 2026-12-26)

The Project Owner approved these decisions on 2026-12-25. They are in use and are recorded here as far as no later amendment replaced them.

- **Notice.** A cause name inside the notice begins with a small letter, except an abbreviation. "Only" is used for a partner with fewer than three causes.
- **Suggestions.** The note above them ends with: "The suggestions are parallel. The order within this group has no clinical meaning."
- **Basis of a card.** The relationships follow graph order. A record shows its entry, context and classification first; state, partner and origin follow in a smaller line.
- **Classification with a note.** A returned note (`classificationProvenance.methodOrContext`) is always shown. After it stands: "The support based on this record depends on this classification." For a cause that is only to consider: "What this record points to depends on this classification." The form has no field for this note.
- **The same record again** on a card: "The same {input} record as above." If a card has several records of one input, each is shown in full.
- **Sources.** A card cites title, year and location. Identifier and link are in "Reference details", and a missing part is left out.
- **Connected cause (M19).** Its relationships are in "Reference details" under "Connection to {cause}, which this version cannot evaluate".
- **Contradictory records.** After M13, the text says what they disagree about: "The records disagree about whether it was performed.", "The records disagree about whether it applies." or "The records show it both as performed and as not applicable." If a result matters to the contradiction, this follows: "A result recorded with the investigation counts as evidence that it was performed."
- **Link to an investigation.** "Go to the investigation questions" names the investigation and the partner in its accessible name. With exactly one record, that record opens with its answers unchanged. With several, none is selected.

## 39. Results of the seven vignettes

These tables record what the backend returned on 2026-12-23 with graph 2.2.0. **They are kept as a record and do not describe the current application.** Its results are in Section 44.4. They are the basis for checking the presentation, not a clinical validation. Unexplained infertility appears among the candidates requiring clarification in every vignette, by policy, and is left out of the tables. The column names were updated on 2026-12-25; the results were not.

### 39.1 As loaded under Section 26

| # | Supported | Need clarification | Open questions with an approved investigation link | Open questions without one |
|---|---|---|---|---|
| 1 | Polycystic ovary syndrome (PCOS) | None | None | Ovulatory dysfunction; PCOS |
| 2 | None | Functional hypothalamic amenorrhea (FHA) | None | FHA; Ovulatory dysfunction |
| 3 | Hyperprolactinemia | None | Hyperprolactinemia | Ovulatory dysfunction |
| 4 | Diminished ovarian reserve | None | Diminished ovarian reserve; Male-factor infertility (partner) | Ovulatory dysfunction |
| 5 | Tubal factor infertility | None | Tubal factor infertility | Ovulatory dysfunction |
| 6 | None | None | None | Ovulatory dysfunction |
| 7 | Endometriosis | None | Endometriosis; Male-factor infertility (partner) | Ovulatory dysfunction |

| # | Related: This version cannot evaluate these | Related: Evaluated, but not supported |
|---|---|---|
| 1, 3 | FHA; Male-factor infertility; Premature ovarian insufficiency (POI) | None |
| 2, 5 | Male-factor infertility; POI | None |
| 4 | Male-factor infertility; POI | FHA |
| 6 | Male-factor infertility; POI; Tubal factor infertility | None |
| 7 | Male-factor infertility; POI; Tubal factor infertility | Diminished ovarian reserve |

- As loaded, no vignette leads to a suggestion, because applicability is unanswered (Section 8).
- After the amendment of 2026-12-24, the open questions with an approved link have these statuses. The questions without one are shown with M2. The candidate groups do not change.

| # | Question | Investigation | Status as loaded |
|---|---|---|---|
| 3 | Hyperprolactinemia | Prolactin measurement | Record unclear: related prolactin result |
| 4 | Diminished ovarian reserve | Ovarian reserve assessment | Record unclear: related AMH result |
| 4, 7 | Male-factor infertility (partner) | Semen analysis | Applicability question |
| 5 | Tubal factor infertility | Tubal patency assessment | Applicability question |
| 7 | Endometriosis | Pelvic ultrasound | Applicability question |

- In vignettes 4 and 7, Male-factor infertility is an open question for the partner only because both partners are being evaluated (M10). It is not a candidate.
- In vignette 6, the fibroid is connected to the graph but supports no candidate. It is shown under "Other recorded information" with W5 or W6, as returned (Section 36).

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

These criteria are numbered separately from Sections 11 and 27. Criteria 21 and 27 to 41 of the [UX amendment](clinical-input-forms-amendment.md), Section 16, also belong to this section.

- **RS-1** For each vignette, the three subject sections and the parts of Section 30 can be told apart, stand in the stated order, and contain what Section 39 lists. A part without content is left out with its heading. **FAR-001, FAR-002, FAR-102**
- **RS-2** The concise explanation contains no identifier. Relationship and source identifiers are in "Reference details", and `traceId` values are not presented as references. **FAR-004, FAR-077, FAR-097**
- **RS-3** No result contains a score, rank number, percentage, likelihood wording, bar or confidence color. **FAR-005**
- **RS-4** Results of the two people are not combined, and each appears under the label of the subject the backend returned. **FAR-006**
- **RS-5** After a confirmed change, every part is marked as stale, and the provisional statement stays visible. **FAR-007**
- **RS-6** The supported causes precede those that need clarification, and the related causes are separate. Each group states that its order has no clinical meaning, and candidates are not called equally likely. **FAR-010, FAR-011**
- **RS-7** In vignettes 2 and 6 as loaded, the interface shows M4 at the top and M21 in the sections without a supported cause. In every vignette, Unexplained infertility is identified as unresolved, unsupported and not established, and is not presented as the leading cause. It is shown apart from the other candidates and after all of them. **FAR-012, FAR-016, FAR-017, FAR-049, FAR-103**
- **RS-8** In vignette 1, Male-factor infertility appears only under "Related to the recorded information, but not supported", with the statement that this does not show whether the result was normal or abnormal. It is not called suspected or excluded, and candidates requiring clarification are not called unlikely. **FAR-013, FAR-014**
- **RS-9** In vignette 7, Endometriosis shows E052 and E053 with their two records and no count or total. When two relationships share the same records, they appear as one basis. **FAR-015, FAR-020**
- **RS-10** In vignette 7, no text for Unexplained infertility says that E045, E047 or E049 was not reached, because they were reached for a partner. **FAR-018**
- **RS-11** Every candidate leads from the record as entered to the relationship and its evidence. Outcomes other than satisfied are visible for Endometriosis when one exists. **FAR-020, FAR-021**
- **RS-12** With painful periods recorded as Absent and nothing else, the condition is shown with M25, E052 has the label Condition not met in "Reference details", and nothing is called evidence against Endometriosis. **FAR-022**
- **RS-13** A semen analysis reported as "normal" is shown as Recorded with "normal", and an age as Recorded. Neither is shown as positive. **FAR-023**
- **RS-14** When the doctor classifies a menstrual pattern as Oligomenorrhea, Ovulatory dysfunction appears as concluded by the application from that record, not as a recorded finding or diagnosis. **FAR-024**
- **RS-15** Painful periods recorded once as present and once as absent are both shown at the open condition, with the reason that the records differ and M30, and neither is marked as correct. **FAR-025, FAR-031**
- **RS-16** The five outcomes and not reached have different texts, and different labels in "Reference details". In vignette 1, the open question about ovulatory dysfunction shows the menstrual record, Not classified and M28, without a cause that no code states. **FAR-030, FAR-031, FAR-105**
- **RS-17** An unsupported relationship is described as a limit of the application. Relationships that were not reached appear only in "Reference details". **FAR-032, FAR-033**
- **RS-18** After pelvic ultrasound is recorded in vignette 7 as applicable and not performed, one suggestion appears with its question, relationship, evidence and separate investigation facts, and the statement that it is not an instruction. It contains none of the words excluded by FAR-042. **FAR-040, FAR-042**
- **RS-19** With applicability recorded as unknown instead, the suggestion stays and says so. With Not applicable it disappears. **FAR-041, NSP-037**
- **RS-20** Several suggestions appear as parallel, and none proposes a repeat. **FAR-043, FAR-044**
- **RS-21** M1 is visible once without opening detail for every case without an Outstanding investigation, such as vignettes 2 and 6. M2 appears for the questions without an approved link. **FAR-045 to FAR-047**
- **RS-22** Every open question is shown once with its records, under its subject. All tied alternatives are shown as tied. After tubal patency assessment is recorded in vignette 5 as applicable and not performed, one combination is shown for Tubal factor infertility, and Ovulatory dysfunction is named as not covered. In RS-18, the suggestion is shown although no complete combination exists. Without any combination the part is left out, and every investigation, status and open question stays visible. No text calls the options the best, smallest or right set of tests. **FAR-050 to FAR-053, FAR-109**
- **RS-23** Every record of every vignette appears at least once in its section with its entry and state, without opening "Reference details". A record that was not used has its text from Section 36. In vignette 1, the testosterone result supports PCOS with "Raised" labeled as recorded; after its classification is removed, it is shown with M9. **FAR-060, FAR-063, FAR-100, FAR-101**
- **RS-24** Records with each of the four states that establish no finding have four different labels. No unrecorded input is listed as missing, and M8 appears once. **FAR-061, FAR-062**
- **RS-25** A value outside its entered reference range is shown with the range and without any marking. The age in vignette 1 leads to no note about a unit or range. A laboratory number without them says so neutrally. **FAR-063, FAR-064, FAR-111**
- **RS-26** Each relationship shown leads to its citation. The interface says that sources were not opened by the application and that no certainty classification exists, and the recorded status carries no color or symbol. **FAR-070 to FAR-073**
- **RS-27** Evidence with incomplete metadata is shown as such, and the candidate's group is unchanged. **FAR-074**
- **RS-28** Opening a source needs an action by the doctor, sends no case data in the address, and leaves the case and result unchanged. When the source does not load, the citation is still visible. An address that is not `http` or `https` cannot be opened. **FAR-075, FAR-076**
- **RS-29** Each of the 25 codes in Section 38.1 leads to its own wording with the item concerned. Only the codes FAR-080 names may appear exclusively in "Reference details". An unknown code is shown as an additional limitation, with the code in "Reference details". Changing only backend message text changes nothing. All limitations can be read without color or hovering. **FAR-080 to FAR-082**
- **RS-30** In vignette 5, the concise explanation of Tubal factor infertility says that the basis is risk history and not demonstrated tubal obstruction, and names the two histories separately. No text says that the tubes are blocked. **FAR-015, FAR-019**
- **RS-31** In vignettes 4 and 7, the partner's semen analysis is named as not performed. After it is recorded as applicable, one suggestion names the partner as the person concerned and shows M10. No text calls male-factor infertility suspected or likely. **FAR-013, FAR-048, FAR-065**
- **RS-32** In vignette 6, the 3 cm fibroid is shown as recorded, with W5 or W6 as returned. No text calls it a cause of infertility or a diagnosis, says that it affects the uterine cavity beyond the recorded words, or suggests a cavity assessment. **FAR-013, FAR-060**
- **RS-33** For every stored response, each open question, suggestion, derived finding, record and candidate appears in the section of the subject the backend named, and in no other. Pelvic ultrasound is suggested under Female partner and semen analysis under Male partner. **FAR-006**
- **RS-34** When both partners have records connected to the same candidate, neither section shows the other person's records or support, and a candidate supported only by one person's records is not shown as graph-supported for the other. **FAR-090, FAR-091**
- **RS-35** If the backend returned Unexplained infertility in the graph-supported group, without its marker, or with support, it would still be shown only as unresolved and last, without a basis. **FAR-049**
- **RS-36** A record of the Male partner whose relationships do not apply to him, such as a raised testosterone result or a chlamydia history, is shown with W7. No condition of the Female partner is named in his section. **FAR-006, FAR-060**
- **RS-37** Every graph-supported card of the seven vignettes shows the content and order of FAR-092 without opening detail. The Tubal factor infertility card keeps its risk-history statement. The complete description and all evidence are in "Reference details". No card text contains "Reasoning contribution". **FAR-019, FAR-020, FAR-092**
- **RS-38** In vignette 1, after the doctor classifies the menstrual pattern as Oligomenorrhea, the card shows "Periods every 35 to 60 days" as reported and Oligomenorrhea as the recorded classification. Then the PCOS card names POI with M19. POI stays among the related causes and appears in no other group, question or suggestion. As loaded, the card does not name it. **FAR-014, FAR-093**
- **RS-39** M20 is visible above the candidates in every result, including a case with only the age. A stored response with a changed `causeCoverage` changes the notice. **FAR-094**
- **RS-40** Each of the five statuses is shown with its own label and text, and a question without an investigation with M2. Vignette 4 as loaded shows ovarian reserve assessment as Record unclear and names the AMH result, and does not call it performed or outstanding. **FAR-040, FAR-041**
- **RS-41** A tubal patency assessment with a result, unanswered performance and an open question is shown as Performed, with the performance question unanswered and no repeat suggested. **FAR-040, FAR-044**
- **RS-42** In vignette 6, adding a tubal patency assessment recorded as not performed shows M13 at both records. No question, status or suggestion appears for it. **FAR-095**
- **RS-43** In vignette 7, a pelvic ultrasound recorded as performed is shown as Performed for Endometriosis with M16. No text says that it assessed endometriosis or that it should be repeated. **FAR-044, FAR-096**
- **RS-44** For the prepared cases of vignettes 1 and 2, the cards show the note that a doctor must confirm the menstrual classification. The FHA card shows the complete M19 for POI beside the low FSH record. **FAR-092, FAR-093**
- **RS-45** With a synthetic response in which two questions of one investigation have different statuses, each question is shown with its own status, and the shared records appear unchanged under both. **FAR-041**

## 41. Limitations and open points of this contribution

### 41.1 Limitations

- **Findings against a candidate.** The assignment asks for findings for and against each cause. V1 has no approved rule for contradiction, so the interface can show only conditions that were not met.
- **Laboratory values and reference ranges.** The assignment says that laboratory results are judged against the reference range. In V1 the doctor records that judgment as Low, Normal or Raised. The application compares a single number with the range the doctor entered, if both have the same unit. It has no range of its own and converts no unit.
- **Ovulatory dysfunction after a Regular pattern.** A menstrual pattern classified as Regular leaves the relationship to ovulatory dysfunction undetermined under the approved rule, so the question stays open. A progesterone result has no approved mapping and does not settle it. The interface says so.
- **Few conditions for the Male partner.** The approved graph and sources hold little about men. For him, V1 can only list hyperprolactinemia and male-factor infertility. The absence of other conditions does not exclude them.
- **Next actions.** As loaded, vignettes 2 and 6 lead to no suggestion. The results name the entries that need a classification first.
- **Earlier investigations.** The application cannot tell which question an earlier investigation addressed, and it does not suggest a repeat.
- **Ranking.** The ranking consists of the two ordered groups. Candidates inside a group are tied.

These limits come from approved specifications and artifacts. This contribution presents them and does not remove them.

### 41.2 Decisions of the Project Owner

The Project Owner approved everything in this section on 2026-12-23, and added FAR-049 as a presentation safeguard. By the directive on partner representation of the same date, results are divided by subject (FAR-006, FAR-090, FAR-091, RS-33 to RS-35) and FAR-049 is strengthened. Requirements not listed here restate approved sources. The tables record the decisions of that date. Where Section 42 or 43 names a later change, the later text governs, and the replaced wording is no longer repeated here.

**A. Approved requirements**

| ID | What was decided | Exact wording |
|---|---|---|
| FAR-003 | The statement that a part is empty | *Withdrawn on 2026-12-25. FAR-102 replaces it.* |
| FAR-012 | The statement when no candidate has support | *Changed on 2026-12-25; FAR-012 governs.* |
| FAR-014 | The statement for contextual candidates | *Changed on 2026-12-25; FAR-014 governs.* |
| FAR-018 | The whole requirement | The explanation shall use the partner-level reasoning and limitations of the candidate. `policyRelationships` shall not be used alone to say that a relationship was not reached, because it describes the couple subject only. |
| FAR-048 | The wording M10 | When a question is open only because both partners are being evaluated (`PARTNER_EVALUATION`), the interface shall say so with M10 wherever the question or its suggestion is shown, and shall name the person the investigation concerns. |
| FAR-053 | Naming the questions a combination does not cover | *Changed on 2026-12-25; FAR-053 governs.* |
| FAR-060 | The five labels for the use of a record | *Changed on 2026-12-25; FAR-060 governs.* |
| FAR-062 | The statement M8 | Information that was never recorded shall not be listed as missing for a person. The interface shall state once, for the whole result, that information that was not recorded is not treated as normal or negative. |
| FAR-065 | The whole requirement | A record that an investigation was not performed shall be named among the missing information with its person, whether or not a suggestion was returned for it. It shall not be described as a finding about that person. |
| FAR-073 | The whole requirement | *Changed on 2026-12-25; FAR-073 governs.* |
| FAR-075 | Opening a source separately from the application | The doctor shall be able to open a recorded source URL. It shall open only on the doctor's action, separately from the application, and only for a web address (`http` or `https`). The case and the result shall stay as they are, and nothing from them shall be added to the address. |
| FAR-077 | Placing identifiers in the detail | *Changed on 2026-12-25; FAR-077 governs.* |
| FAR-081 | The whole requirement | *Changed on 2026-12-25; FAR-081 governs.* |
| FAR-082 | The whole requirement | A limitation shall not be available only through color, a symbol, or a pointer action such as hovering. |

**B. Approved messages**

| ID | Shown for | Exact wording |
|---|---|---|
| M1 | No suggestions | No investigation was suggested. This does not mean that no investigation is needed. |
| M2 | Open question without an approved investigation link | *Changed on 2026-12-25; Section 38.2 governs.* |
| M3 | Open question with a link but no suggestion | *Withdrawn on 2026-12-24.* Earlier text: This question remains unresolved. Suggestions can depend on whether an investigation is recorded as applicable. |
| M4 | No supported candidate | *Changed on 2026-12-25; Section 38.2 governs.* |
| M5 | Unexplained infertility | Listed because information relevant to it was recorded. It is unresolved, and it is neither supported nor established. |
| M6 | Contextual candidate | Connected to recorded information, but not evaluated in this version. This does not show whether the recorded result was normal or abnormal. |
| M7 | Order within a group, and of suggestions | The order within this group has no clinical meaning. |
| M8 | Once for the whole result | Information that was not recorded is not treated as normal or negative. |
| M9 | Laboratory result without a classification | This result has no recorded classification, so it was not evaluated. This does not show whether it was normal or abnormal. |
| M10 | Question open only because both partners are being evaluated | This question is open because both partners are being evaluated. No recorded finding points to it. |

**C. Approved labels**

| For | Labels |
|---|---|
| Relationship outcomes (Section 33) | Condition met; Condition not met; Could not be determined; Cannot currently be assessed (changed on 2026-12-25); Not evaluated: outside what this version supports; Not reached |
| Use of a record (Section 36) | *Changed on 2026-12-25; W1 and W3 to W8 of Section 25.3 govern.* |
| Evidence status (Section 37) | Recorded status of the source (changed on 2026-12-25) |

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

**State: implemented with TASK-041 to TASK-049.** Section 44 changed parts of it later. The approval state of each part, required versions and compatibility are in the [common amendment record](../02-reasoning-engine/next-step-prioritization.md#16-amendment-of-2026-12-24-investigation-status-and-result-presentation).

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

## 43. Amendment of 2026-12-25: user experience

**State: accepted by the Project Owner on 2026-12-25 and merged into this document. Implemented with TASK-052 to TASK-057.** The complete amendment, with the reconciliation of conflicts, traceability, criteria and acceptance record, is the [UX amendment](clinical-input-forms-amendment.md).

| Kind | Items |
|---|---|
| Changed requirements, workflows | FWF-031, FWF-050, FWF-051 |
| Changed requirements, input | FCI-014, FCI-030, FCI-031, FCI-034, FCI-035, FCI-037, FCI-039, FCI-042, FCI-043, FCI-046, FCI-060, FCI-061, FCI-073, FCI-075, FCI-090 to FCI-093, FCI-095, FCI-101 |
| Changed requirements, results | FAR-012, FAR-014, FAR-020 to FAR-024, FAR-030, FAR-040, FAR-042, FAR-045, FAR-050, FAR-052, FAR-053, FAR-060, FAR-061, FAR-064, FAR-073, FAR-077, FAR-080, FAR-081, FAR-091, FAR-092 |
| Withdrawn | FAR-003, replaced by FAR-102 |
| New requirements | FCI-110 to FCI-129, FAR-097 to FAR-111 |
| Changed criteria | Section 11 items 11 and 25; CI-4, CI-8, CI-10, CI-13, CI-15, CI-21, CI-23, CI-24, CI-25, CI-27, CI-28; RS-1, RS-2, RS-6 to RS-8, RS-12 to RS-17, RS-21 to RS-23, RS-25, RS-29, RS-32, RS-36 to RS-38, RS-40 |
| New criteria | Criteria 1 to 42 of the UX amendment, Section 16 |
| Messages and texts | M2, M4, M11, M12, M18b and M20 changed; M21 to M30 and W1 to W14 added; Section 38.3 added |
| Changed tables and sections | Sections 6, 19 to 19.3, 20, 22, 24, 25, 25.2, 26 (state labels only), 28.1, 30, 31, 32, 33, 34, 34.1, 35, 36, 38.1, 39 (column names), 41.2 |
| New sections | 15.2, 18.1, 19.5, 24.1, 25.3, 25.4, 30.1 to 30.3, 38.3 |

**Unchanged:** the 32 inputs, their keys and sections, the 62 vignette records with their codes and values, the request format, the statuses, the groups and their order, and all backend specifications.

## 44. Amendment of 2026-12-26: classifications, ranges, suggestions and criteria

**Approved by the Project Owner. Implemented with TASK-058 to TASK-068.** The [amendment record](../02-reasoning-engine/reference-range-and-next-step-amendment.md) holds the rules.

### 44.1 Changed items

| Kind | Items |
|---|---|
| Changed requirements | FWF-005, FWF-007, FWF-046, FWF-076, FCI-002, FCI-023, FCI-044, FCI-052, FCI-056, FCI-081, FCI-129, FAR-063 |
| New requirements | FWF-092, FCI-130, FAR-112 to FAR-117 |
| Changed criteria | Section 11 items 1, 16 and 31; CI-1, CI-6, CI-18, CI-24, CI-29; RS-19, RS-21, RS-39 |
| New criteria | Section 11 item 32; RS-46 to RS-51 |
| Texts | M31 to M38 and W15 added; M14 changed; M11, M12 and M15 replaced or withdrawn |
| Changed sections | 8, 16, 18, 19, 20.1, 21, 24, 24.1, 25.2, 28.1, 30.3, 34, 36, 38.2, 39, 41.1 |
| New section | 20.2 |

The two new inputs are offered for the Female partner only (Section 18). They need no vignette record. The seven vignettes and their 62 records are unchanged.

### 44.2 Presentation

| ID | Requirement | Source |
|---|---|---|
| FAR-112 | The returned range comparison shall be shown beside the value, apart from the doctor's classification, in the words Below, Within or Above reference range. If it was used for a cause, the text shall say so. | RRC-003, RRC-008, RRC-012 |
| FAR-113 | A cause with a counted criterion shall name its present and open features. Below the required number it shall be called "to consider", not supported. The same applies to a cause in `consideration`, and to a criterion whose age group is not established (M36). The card shall say which criteria were used, with M37 or M38, and name features that do not count. | DR-039, DR-042; GES-054; CCR-005, CCR-007 |
| FAR-114 | A missing classification shall be shown with M33 near the top of the partner's results. It shall lead to the record, and shall not state which choice leads to which cause. | MCR-001 to MCR-006 |
| FAR-115 | A result that does not fit shall be shown with M34 on the card of the cause. | DR-041 |
| FAR-116 | M35 and the guideline notes shall be shown apart from the suggestions. | Amendment record Sections 6.2 and 6.3 |
| FAR-117 | Relevant investigations that are not suggested shall stay visible with their reason, closed by default if there are several. | NSR-009 |

### 44.3 Criteria

- **RS-46** A card or suggestion never shows the words Normal, Low or Raised for a comparison. **FAR-112**
- **RS-47** M33 disappears after any choice, including Unclear, and no choice is preselected. **FAR-114**
- **RS-48** Correcting "Both sides blocked" to "Open" in vignette 5 removes the occlusion from the card, keeps the risk history and shows M34. **FAR-115**
- **RS-49** M35 names no test as due. **FAR-116**
- **RS-50** With TSH recorded as raised in vignette 3, thyroid dysfunction appears as to consider, below the supported hyperprolactinemia. Neither "supported" nor "diagnosis of" is used for it. **FAR-113**
- **RS-51** A stored response whose `ageGroup` is `NOT_ESTABLISHED` shows PCOS as "to consider" with its reason, also with two or three features. One with `ADOLESCENT` shows M37 and names polycystic ovaries as not counted, and one with `ADULT` shows M38. **FAR-113**

### 44.4 Expected results of the seven vignettes

> **Changed on 2026-12-27 (TASK-071):** the vignettes are loaded with their answers, so the column "After the doctor's classification" is now the result as loaded, and no entry of a vignette lacks a classification. The [case files amendment](case-files-and-cards-amendment.md), Section 5, holds the expected results. The column "As loaded" and the second table are kept as a record of the earlier state.

Worked out by hand from the approved rules before the implementation. TASK-064 compared them with the backend and TASK-068 with the packaged application, and both gave these results. This is no clinical validation.

| # | As loaded | After the doctor's classification |
|---|---|---|
| 1 | PCOS supported, 2 of 3 features. Next: 17-hydroxyprogesterone | Infrequent: 3 of 3. Also thyroid function, prolactin, FSH and LH |
| 2 | No supported cause. FHA cannot be evaluated yet | Absent: FHA supported; PCOS to consider, 1 of 3. No suggestion, with reasons |
| 3 | Hyperprolactinemia supported. Next: thyroid function | Irregular: also FSH and LH, ovulation assessment |
| 4 | Diminished ovarian reserve supported. Next: semen analysis | Regular: note G1 |
| 5 | Tubal factor supported by risk history. Next: tubal patency assessment | Regular: unchanged |
| 6 | No supported cause. The uterine finding needs a classification | Affects the cavity: uterine factor as a possible cause. No suggestion |
| 7 | Endometriosis supported by symptoms. Next: pelvic ultrasound, semen analysis | Regular: unchanged |

The records are stored without these classifications, so M33 names them as loaded (MCR-001). The words "normal" or "open" in a report are not read:

| # | Entries without a classification |
|---|---|
| 1, 3, 5 | Menstrual pattern; partner's semen analysis |
| 2 | Menstrual pattern; TSH; partner's semen analysis |
| 4 | Menstrual pattern |
| 6 | Menstrual pattern; uterine finding; tubal patency; partner's semen analysis |
| 7 | Menstrual pattern; tubal patency |

## 45. Amendment of 2026-12-26: guided input

**Approved by the Project Owner.** The [guided-input amendment](../01-domain/guided-input-amendment.md) holds the rules, texts and criteria. They govern where the sections named here differ.

| Kind | Items |
|---|---|
| Changed requirements | FCI-002, FCI-030, FCI-031, FCI-034 to FCI-037, FCI-040, FCI-042, FCI-045, FCI-057, FCI-058, FCI-095, FCI-129 |
| New requirements | GDI-001 to GDI-042 |
| Changed sections | 16, 18 to 21, 24, 25.2 to 25.4, 26, 38.2; the entries quoted in 44.4 |
| Changed criteria | CI-1, CI-6, CI-8, CI-10, CI-11, CI-13, CI-14, CI-24, CI-25, CI-28 to CI-31 |
| Texts | I1 to I3 added; W1, W5 and W7 replaced where I1 to I3 apply |
| Unchanged | The results of Section 44.4, the explanations of Sections 29 to 38, and all statuses |

There are 36 inputs instead of 34: 34 for the Female partner, 18 for the Male partner and 1 for the Couple.

## 46. Amendment of 2026-12-27: case files, complete vignettes and clearer sections

**Approved by the Project Owner.** The [case files amendment](case-files-and-cards-amendment.md) holds the rules, texts and criteria. They govern where the sections named here differ. Each part applies from the task that implements it.

| Kind | Items | Task |
|---|---|---|
| Changed requirements, input and cards | FWF-071, FCI-093, FCI-129; M33 names the number or the cycle lengths | TASK-071 |
| Changed sections | 18, 25.4, 26, 44.4, 45 | TASK-071 |
| Sections of the partners and the couple | FCI-110, FAR-080, FAR-110 | TASK-072 |
| Groups inside the results | FAR-080, FAR-102; headings of Sections 30, 31 and 34 | TASK-075 |
| Saving and opening a case | FWF-003, FWF-013, FWF-021, FWF-031, FWF-046; criterion 24 of Section 11 | TASK-073 |
| New requirements | CFC-001 to CFC-071 | TASK-070 to TASK-073, TASK-075 |
