# Frontend Workflows, Input and Results

**Status: In Review — TASK-019 contribution Approved by the Project Owner on 2026-12-23; TASK-020 and TASK-021 contributions not started**

## 1. Purpose and ownership

This specification defines what a doctor can do in the Version 1 frontend and how the application behaves in response. It describes observable behavior. It does not define components, layout, visual design, clinical rules or mappings.

It is one consolidated document with three contributions. Only the first is written so far. Its approval does not approve the consolidated document, which stays In Review until all three contributions are approved.

| Contribution | Scope | State |
|---|---|---|
| TASK-019 | Case lifecycle, partner identification, editing actions, assessment and reassessment, applicability workflow, errors, placement of safety messages | Approved 2026-12-23 (this text) |
| TASK-020 | Clinical search and input | Not started |
| TASK-021 | Presentation of assessment results | Not started |

If this document and an approved clinical specification or the REST API contract differ, the approved document governs and the difference shall be reported.

In the requirement tables, the **Source** column names the approved authority. "D1" to "D4", "Labels" and "Availability" are the Project Owner decisions of 2026-12-23 recorded in `tasks.md` under TASK-019. "Owner" marks workflow behavior that no earlier approved source states and that the Project Owner approved on 2026-12-23 after reviewing the draft.

### 1.1 Terms

| Term | Meaning |
|---|---|
| Current case | The one case the doctor is working on, held only in the running frontend. |
| Record | One clinical input in the current case. |
| Person | One of the two partners in the current case, whatever label the doctor gives them. |
| Confirmed change | A completed correction, addition or removal of a record that the doctor has confirmed. Typing, an unfinished edit or a corrected partner label is not a confirmed change. |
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

1. The doctor starts an empty case or loads a built-in vignette.
2. The doctor labels each of the two people in the couple (Section 5).
3. The doctor records or edits information for either partner or the couple.
4. The doctor starts the first assessment.
5. The doctor reviews the provisional result.
6. The doctor changes the case. Each confirmed change triggers a reassessment.

| ID | Requirement | Source |
|---|---|---|
| FWF-006 | After partner identification, the doctor shall be able to move between case information and results at any time. Moving between them shall not change the case, discard a confirmed change, or start an assessment. An unfinished edit shall not be discarded without the doctor's confirmation. | Owner |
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
| FWF-020 | Replacing or clearing a case shall remove its records, partner identification and result together. Nothing from it shall appear in the next case. | PCC-016 |
| FWF-021 | The application shall tell the doctor that the case is not saved and is lost when the page is reloaded or closed. This shall be shown before the doctor first records information in a case. | Plan Section 10; Owner (timing) |

## 5. Partner identification and subject context

### 5.1 Labels

Each of the two people is labeled **Female partner**, **Male partner** or **Not specified**. Shared information is labeled **Couple**.

| Labels chosen by the doctor | Shown as |
|---|---|
| One female, one male | Female partner, Male partner |
| Both female | Female partner A, Female partner B |
| Both male | Male partner A, Male partner B |
| One not specified | The other person's label, and Not specified |
| Both not specified | Not specified A, Not specified B |

| ID | Requirement | Source |
|---|---|---|
| FWF-030 | The interface shall use Female partner, Male partner and Couple as the primary subject labels in every workflow, including input, results and errors. It shall not use "Partner 1" or "Partner 2", or the internal identifiers, as primary labels. Where both people have the same label, a neutral suffix shall distinguish them. A person whose label is not specified shall be shown as such. | Labels; REQ-003; CIN-003 |
| FWF-031 | The subject to which information belongs shall be visible wherever that information is entered, edited or shown. | REQ-003; PCC-003, PCC-015 |
| FWF-045 | The suffixes A and B shall be used only while both labels are the same, and shall stay with the same person while they are shown. They are visual identifiers only and shall not imply or be described as sex, anatomy, reproductive role, entry order or clinical applicability. | Labels; PCC-002, PCC-005 |

### 5.2 Identification step

| ID | Requirement | Source |
|---|---|---|
| FWF-032 | When a case is started or loaded, the doctor shall explicitly label each of the two people as Female partner, Male partner or Not specified. Both may have the same label. Nothing shall be preselected. | Labels; PCC-002, PCC-005 |
| FWF-033 | Partner-specific information shall not be recorded, and a loaded vignette shall not become the current case, until this step is complete. | Labels; Owner (vignettes) |
| FWF-034 | On completion, the application shall associate each person with a different internal partner identifier for this case and store that person's label. | Labels; PCC-002 |
| FWF-035 | Every later use of a partner label or internal identifier shall read this stored association. No code or text shall assume that `PARTNER_ONE` or `PARTNER_TWO` represents a particular sex. | Labels; PCC-005; API-014 |
| FWF-036 | The association and the labels shall not be derived from entry order, from an input's type, or from a finding. | Labels; PCC-005, PCC-009 |
| FWF-037 | The association between a person and an internal identifier shall not change during the life of the case. The doctor may explicitly correct a person's label. This shall not move or change any record, and shall not trigger a reassessment. Information recorded under the wrong person is corrected record by record (Section 6). | Owner; Labels |

Choosing Not specified completes the step. Which internal identifier a person receives is arbitrary, and the application shall behave the same for either allocation. The doctor is not shown the identifiers and is not asked to choose between them.

For a vignette, the two people are the woman described in it and her partner. The assignment text does not itself call the partner male, so the labels come from the doctor's identification and not from the vignette text.

### 5.3 Mapping to existing internal identifiers

| Doctor-facing subject | Internal subject | Request container |
|---|---|---|
| Either person, under the label the doctor chose | The identifier associated with that person in this case: `PARTNER_ONE` or `PARTNER_TWO` | The matching `partnerOne.inputs` or `partnerTwo.inputs` |
| Couple | `COUPLE` | `couple.inputs` |
| Subject not established (Section 5.4) | `UNRESOLVED` | `unresolvedInputs` |

"Not specified" describes a person's label. It is different from information whose subject is not established: a record of a person labeled Not specified still belongs to that person.

| ID | Requirement | Source |
|---|---|---|
| FWF-038 | Information entered in a person's section shall be attributed to that person's associated internal identifier without asking the doctor to choose a subject for each finding. | Labels; PCC-004; API-016 |
| FWF-039 | Couple information shall be attributed to `COUPLE` and shall not be copied to either partner. | Labels; PCC-008 |
| FWF-040 | Subjects in an assessment response or error shall be translated to the doctor-facing labels through the same association. | Labels; PCC-015 |
| FWF-041 | The association and the labels shall not be sent to the backend. The frontend shall not create a `reportedPartnerLabel` from them, because that field preserves wording from a source record. | REST API contract Section 5.4; API-014 |
| FWF-042 | A partner label shall not add, preselect or interpret clinical information. The frontend shall not decide from a label that an input is appropriate or inappropriate for a person. Input availability shall follow approved definitions only, and availability shall not be presented as relevance or applicability. | Availability; PCC-005, PCC-017 |
| FWF-046 | Neither person's section shall be prepopulated with clinical inputs, and an input that was not recorded shall not be shown as expected or outstanding for a person. Facts stated in a vignette the doctor loads are records of that vignette, not prepopulated inputs. | Availability; D1; CIN-004 |

The approved mapping catalog states whether an input concerns a person, the specimen provider or the couple. It does not state which partner a person-level input suits, and this specification adds no such rule.

### 5.4 Information without an established subject

| ID | Requirement | Source |
|---|---|---|
| FWF-043 | The doctor shall be able to keep information whose subject is absent or ambiguous without assigning it to a partner or the couple. It shall be visibly separate from both people and the couple. | PCC-009; CIN-003; API-016 |
| FWF-044 | Only an explicit correction by the doctor shall give such a record a subject. | PCC-009; D4 |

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
| FWF-053 | Changing the subject of a record shall require the Correct action. No other action shall move or copy a record between subjects. | D4; PCC-004, PCC-009 |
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
| FWF-063 | Every assessment shall submit the complete current case, including couple, unresolved and unmapped records. | API-002; PCC-011 |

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

The backend suggests an investigation only from a record whose applicability is `APPLICABLE` or `UNKNOWN`. Without the doctor's answer there may be unresolved targets but no suggestions. This is expected, particularly for a newly loaded vignette. An unanswered question is not shown as outstanding (FWF-046).

| ID | Requirement | Source |
|---|---|---|
| FWF-070 | Applicability shall be asked separately for each investigation and each partner concerned. An answer for one partner shall not affect the other. | D3; NSP-010, NSP-011 |
| FWF-071 | No answer shall be preselected or suggested, including from a partner label, a vignette, a finding or an earlier result. | D3; API-020 |
| FWF-072 | Four situations shall remain distinct (table below), and the doctor shall be able to return an answer to unanswered. | D3; API-007; Clinical Input Model Section 13.1 |
| FWF-073 | Whether an investigation was performed shall be a separate question. Neither answer shall be derived from the other. | D3; NSP-006 |
| FWF-074 | Semen analysis shall concern the partner who provided or would provide the specimen, as stated by the doctor or source. | PCC-007; Clinical Input Model Section 13.1 |
| FWF-075 | An unresolved target without a suggestion shall not be presented as a suggestion or as something to do. | D3; API-055 |
| FWF-076 | For unresolved targets that the backend marks as discoverable but that have no suggestion, the application may explain that suggestions can depend on recorded applicability, without implying that an answer will produce one, and lead to the investigation questions. It shall not name an investigation for a target unless the backend returned that link. | API-020, API-055; NSP-003; Owner (prompt) |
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
6. In an empty case, partner information cannot be recorded until both people are labeled, and a loaded vignette does not become the current case until then. Nothing is preselected, and Not specified completes the step for a person. **FWF-032, FWF-033**
7. With the same person associated with `PARTNER_ONE` in one case and `PARTNER_TWO` in another, the same entries appear under the same doctor-facing label in input, results and errors, and each request places them in the associated container. **FWF-030, FWF-034, FWF-035, FWF-038, FWF-040**
8. Recording several findings for one person never asks the doctor to choose a partner for each finding. "Partner 1" and "Partner 2" do not appear as primary labels, and a case with one female and one male partner shows exactly Female partner and Male partner, without a suffix. **FWF-030, FWF-038, FWF-045**
9. Couple information is submitted only under `COUPLE`, and information without an established subject only under `UNRESOLVED`, until the doctor corrects it. **FWF-039, FWF-043, FWF-044, FWF-053**
10. No request contains a partner label, or a `reportedPartnerLabel` created from the partner identification. **FWF-041**
11. Correct replaces one record, Add another leaves two records, and Remove deletes one record. In each case all other records are unchanged. **FWF-050 to FWF-056**
12. No request is sent before the doctor starts the first assessment. Afterwards, each confirmed change sends the complete case, and typing or cancelling sends nothing. **FWF-060 to FWF-063**
13. After a confirmed change the previous result is identified as stale before any response arrives. **FWF-064, FWF-065**
14. When responses arrive out of order, or after the case was replaced, only a response for the current revision of the current case is shown. **FWF-066, FWF-067**
15. For each investigation and partner, unanswered, unknown, applicable and not applicable can be recorded and told apart. None is preselected, and performance is asked separately. **FWF-070 to FWF-073**
16. When a result has unresolved targets but no suggestions, no suggestion or investigation name is created for them. Any prompt appears only for targets marked as discoverable and does not promise a suggestion. **FWF-075, FWF-076**
17. A validation failure keeps all information, shows every returned error, and leads to the affected record where one is identified. **FWF-080, FWF-084, FWF-085**
18. When the backend is unavailable or returns `500`, the case is kept, an existing result stays marked as stale where the case has changed, and no clinical result is implied. No retry is sent until the doctor starts one, and it contains the current case. **FWF-080, FWF-081, FWF-084, FWF-087**
19. A case with unmapped inputs and unsupported outcomes is shown as a completed assessment. **FWF-005, FWF-082**
20. The provisional statement is visible with every current or stale result without opening further detail, and no step requires the doctor to accept, rank or confirm a candidate or suggestion. **FWF-001, FWF-090, FWF-091**
21. The six information states of a record are unchanged after loading, editing another record, assessing, navigating and a failed assessment. **FWF-004**
22. The candidates and suggestions shown are those returned by the backend, and the frontend adds no interpretation of its own. **FWF-002**
23. Moving between case information and results changes no record and sends no request. Leaving an unfinished edit asks for confirmation. While an assessment is in progress, this is visible and the doctor can confirm further changes. **FWF-006, FWF-068**
24. No function exists to import, save, list or restore a case. Two cases started in succession have different `caseId` values, and neither contains a partner label or other personal information. **FWF-013, FWF-014**
25. The subject is visible wherever a record is entered, edited or shown. The partner association is the same after any sequence of entries. Correcting a person's label changes the label shown, changes no record and sends no request. **FWF-031, FWF-036, FWF-037**
26. Semen analysis is recorded under the partner the doctor or source names as specimen provider, and is not placed under a partner automatically. **FWF-074**
27. Contradictory applicability answers produce the returned validation errors, and the answers stay as the doctor gave them. Correcting them triggers a reassessment. **FWF-077, FWF-086**
28. Changing only a backend message text, with the same codes, does not change application behavior. **FWF-083**
29. A case in which both people have the same label, or in which one or both are Not specified, can be recorded and assessed. The two people stay distinguishable in input, results and errors. When the labels stop being the same, the suffixes disappear. **FWF-030, FWF-032, FWF-045**
30. For each application-problem code in Section 9.2, the message does not ask the doctor to change clinical information. An unrecognized status or code is handled like `INTERNAL_ERROR`. **FWF-084**
31. After labeling the two people, a new empty case contains no clinical input for either. Changing only the labels changes neither the inputs available nor any statement about their relevance, and no unrecorded input is shown as expected or outstanding. **FWF-042, FWF-046**

## 12. V1 limitations

- **Couples covered.** Any couple of two people can be recorded. This says nothing about whether the graph's clinical content covers their situation.
- **Partner labels are not in API data.** The backend receives and returns only the neutral identifiers. Any future saved or exported output must include each person's label to be readable with the doctor-facing labels. This belongs to TASK-026 and TASK-027.
- **No suggestions without applicability.** A vignette may show no suggested next action until the doctor records applicability.
- **No history.** Corrected and removed content and earlier results cannot be recovered.

## 13. Open decisions

None of these affects the approval of the TASK-019 contribution.

| Decision | Owner |
|---|---|
| Exact wording of safety, stale-result, error and out-of-depth messages, and of the label for information without an established subject | Project Owner, before the consolidated specification is approved |
| Any restriction of person-level inputs to particular partners. V1 has none. A later rule needs a separately approved, versioned specification. | Project Owner, if ever needed |
| How inputs are found and added under FWF-042 and FWF-046 | TASK-020 |
| Input labels and controls, handling of unfinished or malformed entries, and representation of each vignette fact | TASK-020; claims limits in TASK-033 |
| Presentation of candidates, evidence, suggestions, coverage and limitations | TASK-021 |
| Whether applicability answers may be added when producing the saved vignette outputs | TASK-033, before TASK-029 |

## 14. Relationship to approved decisions left open elsewhere

- **Patient and Couple Case Model Section 13** left open whether female and male partner labels are stored, derived or only source attributions. For the V1 interface, the Project Owner decided that the doctor supplies them explicitly, may give both people the same label, and may leave a label unspecified. The model itself is unchanged and its identifiers stay neutral.
- **PCC-013 and PCC-014** are marked "Proposed - approval required". Decision D2 settles the frontend behavior: results are tied to the case revision they came from, and earlier results are not kept.
- **Patient and Couple Case Model Section 7** allows earlier information to be erased only through an approved explicit user action. Decision D4 approves Correct and Remove as those actions.
- **TASK-025** says not to add "browser/backend IDs", while the approved REST API contract requires the client to supply `caseId` and record identifiers. FWF-014 follows the contract. The TASK-025 wording should be clarified before that task starts.
