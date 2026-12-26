# Project Requirements

**Status: Approved**

## 1. Purpose and authority

This specification establishes the Infertility Debugger's functional foundation and overall scope. It describes required outcomes, not the technical architecture used to achieve them.

Source labels used below:

- **[Assignment]** — mandatory or explicitly described in `infertility-debugger-task.html`.
- **[Constitution]** — principle in the Constitution, approved by the user for Stage 2 in this session.
- **[Approved decision]** — project decision recorded in the central project instructions and confirmed by the user.
- **[Unresolved]** — a matter that must be resolved in a later specification; this label does not create a requirement or approval.

The assignment defines the take-home deliverables and application behavior. The Constitution governs safety and project principles. The complete JSON graph is the sole source of medical knowledge. These sources have distinct roles.

## 2. Application overview

The Infertility Debugger is a doctor-support application for investigating why a couple has not conceived. The intended users are doctors in the fertility-clinic scenario described in the assignment. The doctor supplies known couple history and findings, including examination information, hormone results, imaging and semen-analysis results; the case may be incomplete.

The application organizes the supplied information against an evidence-cited cause graph. It presents a provisional, ordered differential, explains the graph-supported basis and limitations of each output, and identifies relevant information or investigations to consider next. It supports the doctor's reasoning; the doctor retains responsibility for clinical interpretation and decisions.

For the assignment, the application is exercised on seven invented vignettes, not real patient data. The assignment describes infertility as commonly defined by no pregnancy after 12 months of regular unprotected intercourse and describes earlier evaluation thresholds; those statements are assignment context, not a new independent diagnostic rule specified here.

## 3. High-level workflow

1. A doctor starts a couple assessment by loading one of the supplied vignettes or entering known findings.
2. The doctor records information in its appropriate person or couple context and indicates when information is unknown, unrecorded, or not assessed rather than implying a negative or normal result.
3. Laboratory results are entered with the value, unit and laboratory reference range as reported.
4. The application evaluates the case against the complete approved graph and presents provisional candidate causes, the available reasoning and evidence, relevant missing information, and graph-supported next assessments.
5. When the doctor adds or changes information, the application updates the assessment outputs.
6. The doctor reviews and interprets the results. The application can produce the required readable, app-independent output for each vignette.

This workflow does not prescribe page layouts, component design, API design, graph algorithms, ranking formulas or internal architecture.

## 4. Functional capabilities

The application must support:

- Loading a supplied vignette and entering a couple's findings.
- Keeping the two partners' and couple-level information distinguishable.
- Recording incomplete information without treating absence of an entry as a negative or normal finding.
- Accepting laboratory results in the clinic-reported form required by the assignment.
- Evaluating and re-evaluating the case using the complete, unchanged, authoritative graph.
- Presenting a provisional ordered differential with the reasoning, findings for and against where supported, missing information and cited next actions.
- Preserving the distinction between case-specific support, certainty of underlying evidence and statistical probability.
- Providing an explanation of limitations and uncertainty and leaving clinical decisions to the doctor.
- Producing saved results readable without the running application for all seven vignettes.
- Meeting the assignment's local run, browser, CPU and hand-in requirements.

The structure and measurable requirements for each capability are listed in Section 8. The specific ranking and investigation-prioritization methods remain unresolved; the requirement to provide an ordered differential does not approve an algorithm.

## 5. Clinical reasoning outputs

At a functional level, the assessment output must:

- Show possible causes in an order required by the assignment, while clearly identifying them as provisional.
- Explain the graph-supported path or relationships relevant to each candidate and show supporting and contradicting findings only where the graph and case data support doing so.
- Identify relevant information that is missing or not assessed, without representing it as negative or normal.
- Suggest relevant next diagnostic actions with a cited reason and, where available, identify parallel actions.
- Communicate uncertainty, unsupported or ambiguous graph interpretation, and limitations in the information available.

The graph has 54 typed nodes, 59 directed edges, evidence records, machine-readable conditions on 22 edges and two logical groups (`LG001`, `OR`; `LG006`, `AT_LEAST` 2). The full graph is an approved intentional deviation from the assignment's numerical maximum of 50 edges. It must not be pruned or modified to meet that maximum. The assignment asks for 25 to 50 typed edges, so this number is not met. Duplicates and edges without clinical content were removed on 2026-12-26 (graph decision D-034); each remaining edge cites an approved passage, and further removal would delete sourced knowledge only to reach the number. The deviation is a project decision and shall be stated in the write-up.

No diagnosis-ranking formula, probability, point system, edge-count score, or test-priority algorithm is established by this document. The graph's descriptions and evidence must not be converted into unsupported patient-specific certainty. Detailed specifications must resolve the applicable semantics and identify any behavior the graph cannot support.

## 6. Case and patient scope

The unit of assessment is a couple. The case must allow information to belong to the female partner, the male partner, or the couple, without requiring the doctor to enter the same assessment twice. For example, partner semen-analysis status must remain distinct from the female partner's findings, and untested information must remain unassessed rather than normal.

The precise case schema, patient identity fields, data retention and graph-to-input mapping are deferred to the domain specifications. The assignment supplies no real patient records.

## 7. Reporting and delivery scope

The application and hand-in must support useful result reports and saved outputs as required by the assignment. At a minimum, each of the seven vignette results must be readable without the application. The assignment also requires:

- A design document of no more than 1,800 words with a graph-structure diagram.
- A graph or hormonal-subgraph figure.
- A write-up of no more than 900 words explaining graph construction, ranking, next-action selection, and uncertainty or errors on the vignettes.
- A README with the command and instructions needed to start the application and reproduce results.
- The application, graph file, code, vignette outputs, figure and write-up in the hand-in.
- If an AI assistant was used, a note of no more than 250 words describing what it got wrong and how that was discovered, as well as disclosure of tools used.
- A review-session demonstration in which a vignette is run, results are traced to the graph and code, three edge sources are opened, findings are changed, and an additional unseen vignette is discussed.

Detailed report fields, file formats, layout, and file handling are deferred to the reporting specifications. The assignment also refers to a structured vignette file; no separate structured vignette file was found in the current project directories, so its availability or replacement source remains unresolved.

## 8. Scope boundaries

### In scope

- Doctor-facing decision support for the assignment's infertility-evaluation scenario.
- Entry or loading of the seven supplied vignette cases and editing of findings.
- Generic interpretation of the complete approved graph, with explainable, provisional outputs.
- Relevant next diagnostic assessments supported by the graph.
- Local application operation and required reports and hand-in artifacts.

### Out of scope or prohibited without further approval

- Replacing the doctor, making autonomous or confirmed diagnoses, or treating a graph association, risk factor or evaluation trigger as proof of disease.
- Introducing medical knowledge or disease-specific rules not present in the authoritative graph.
- Modifying or pruning the graph without explicit user approval.
- Presenting unsupported diagnostic probabilities, arbitrary weights, simple counts of matching edges, or an unvalidated prediction model.
- Inventing laboratory reference ranges, thresholds, or test recommendations.
- Prescribing treatment: the assignment asks for diagnostic investigation and decision support, not treatment selection.
- Adding a database, hosted service, external medical service or other infrastructure without an established requirement and approval.
- Using text mining, model training or calibrated probabilities as a project requirement; the assignment says these are not needed.

## 9. Functional requirements

| ID | Requirement | Source and trace |
|---|---|---|
| REQ-001 | The application shall support a doctor investigating why a couple has not conceived by organizing known clinical information and presenting decision-support results. | [Assignment] Scenario; [Constitution] Article I |
| REQ-002 | The application shall let the doctor load a supplied vignette or enter a couple's findings, including history, examination, laboratory, imaging and semen-analysis information. | [Assignment] Scenario; Part 2, item 2 |
| REQ-003 | The application shall keep findings associated with the female partner, male partner or couple distinguishable. | [Assignment] Scenario and vignettes; [Constitution] Articles I and IV |
| REQ-004 | The application shall represent information not stated in a vignette as unknown, not as normal or negative. | [Assignment] Patient vignettes; [Constitution] Article IV; [Approved decision] distinct clinical information states |
| REQ-005 | The application shall preserve positive, negative, unknown, not-recorded, not-assessed and not-applicable states as distinct where applicable to the entered information. | [Constitution] Article IV; [Approved decision] distinct clinical information states |
| REQ-006 | The application shall accept laboratory results with the reported value, unit and laboratory reference range, and present interpretation relative to that supplied range without inventing a range. | [Assignment] Part 2, item 2; [Constitution] Articles II and IV |
| REQ-007 | The application shall use the complete approved knowledge graph, preserving its nodes, edges, evidence, conditions and logical groups; it shall not prune or modify the graph to satisfy the assignment's 25–50-edge suggestion. | [Approved decision]; [Constitution] Article II; assignment deviation explicitly approved |
| REQ-008 | The application shall evaluate graph knowledge through generic graph interpretation and shall not hardcode disease-specific medical rules outside the graph. | [Constitution] Articles II–III; [Approved decision] generic graph-driven reasoning |
| REQ-009 | The application shall present an ordered list of possible causes as provisional candidates, not confirmed diagnoses. | [Assignment] Scenario and Part 2, item 2; [Constitution] Articles I and V |
| REQ-010 | For each candidate, the application shall explain relevant graph-supported reasoning and present supporting or contradicting case findings where the graph semantics and entered information support those descriptions. | [Assignment] Part 2, item 2; [Constitution] Articles II–III |
| REQ-011 | The application shall identify relevant missing or unassessed information without treating its absence as evidence of a negative or normal result. | [Assignment] Part 2, item 2 and Patient vignettes; [Constitution] Article IV |
| REQ-012 | The application shall suggest relevant next diagnostic action(s), including parallel actions where applicable, and provide a cited reason for each suggestion. | [Assignment] Scenario; Part 1, question 2; Part 2, item 2 |
| REQ-013 | Each graph-supported reasoning step and next action shall be traceable to the relevant graph edge and cited source information. | [Assignment] Scenario; Part 2, items 1–2 |
| REQ-014 | When a doctor adds or changes a finding, the application shall update the candidate differential and next-action output to reflect the changed case. | [Assignment] Part 2, item 2 |
| REQ-015 | The application shall distinguish case-specific candidate support from evidence certainty and from statistical diagnostic probability; it shall not emit unsupported probabilities or arbitrary ranking scores. | [Constitution] Articles III and V; [Approved decision] defensible ranking |
| REQ-016 | The application shall not treat a risk factor, association or evaluation trigger as proof of a disease, and shall communicate uncertainty and relevant limitations. | [Constitution] Articles III–V |
| REQ-017 | The application shall leave clinical interpretation and decisions with the doctor and shall not present itself as a substitute for clinical judgment. | [Assignment] Scenario constraints; [Constitution] Article I |
| REQ-018 | The application shall be run on each of the seven assignment vignettes, and one result for each shall be saved in a form readable without the running application. | [Assignment] Part 2, items 2–3; Hand in |
| REQ-019 | The hand-in shall include one figure depicting the graph or its hormonal portion. | [Assignment] Part 2, item 4; Hand in |
| REQ-020 | The hand-in shall include a write-up of at most 900 words explaining graph construction, the ranking and next-action approach, and where the tool is wrong or uncertain on the vignettes. | [Assignment] Part 2, item 5 |
| REQ-021 | The hand-in shall include a design document of at most 1,800 words with one diagram of the graph's structure. | [Assignment] Part 1 |
| REQ-022 | The README shall name required installations and provide a one-command workflow to start the application and reproduce its results on a clean supported machine. | [Assignment] Part 2, item 2; Practical |
| REQ-023 | The application shall operate on a CPU laptop without a hosted service or paid service and shall be startable on a clean Mac or Linux laptop using the README instructions. | [Assignment] Practical; Part 2, item 2 |
| REQ-024 | The application shall be usable in a current Chrome, Firefox or Safari browser on the supported clean-laptop scenario. | [Assignment] Part 2, item 2 |
| REQ-025 | The hand-in shall include the application, graph file, code, README, vignette outputs, figure and write-up. | [Assignment] Practical; Hand in |
| REQ-026 | If an AI assistant was used, the hand-in shall include the required tools disclosure and an AI note of no more than 250 words describing an error and how it was found. | [Assignment] Practical |
| REQ-027 | The application and its outputs shall support the specified review-session demonstration: run a vignette, trace results to graph and code, open three cited edge sources, change findings, and discuss an additional unseen vignette. | [Assignment] Review session |
| REQ-028 | The project shall not introduce a database, hosted infrastructure, external medical service or external medical knowledge source unless separately required and approved. | [Constitution] Articles II and VI; [Approved decision] avoid database or external service absent need |

## 10. High-level acceptance criteria

The application is ready for system-level acceptance only when all of the following are demonstrated:

1. Each of the seven supplied vignettes can be run and has a saved result readable without the application.
2. A doctor can enter or change case findings; information states and partner/couple ownership remain distinguishable.
3. Laboratory values, units and the supplied reference ranges are represented without substituting an invented range.
4. Results include provisional, ordered possible causes, graph-supported explanations, relevant supporting/contradicting and missing information, and cited next actions where supported.
5. Changing a finding updates the differential and next actions.
6. Graph-related outputs can be traced to graph edges and their cited sources; unsupported or ambiguous behavior is not silently presented as established medical reasoning.
7. The graph remains complete and unchanged, and the engine does not introduce disease-specific rules outside it.
8. The local run and reproducibility instructions meet the CPU-only, no-hosted-service, clean Mac/Linux and current-browser conditions in the assignment.
9. All assignment artifacts are present, including the word-limited documents, graph figure, README and seven vignette outputs; any required AI disclosure is included if applicable.
10. The review-session demonstration can be completed using the delivered application and artifacts.

These are system-level criteria. Component-level test cases, graph-integrity checks, vignette-specific expected behavior and technical verification methods belong in the relevant later specifications. Acceptance of an ordered differential does not validate any particular ranking method; that method remains subject to a separate specification and approval.

## 11. Traceability and unresolved matters

The requirement table identifies the relevant assignment section or approved project principle for each requirement. More detailed traceability from each requirement to graph elements, interface behavior and tests will be added in the relevant specifications and consolidated in `06-quality-and-delivery/acceptance-criteria.md`.

The following are not resolved by this document and must not be inferred from its requirements:

- The algorithm or non-numeric method that orders the provisional differential.
- How graph edge conditions and logical groups affect candidate status.
- How next-investigation suggestions are grouped or ordered, especially where cost, invasiveness or timing is not represented in the graph.
- Which graph concepts are directly enterable observations versus internal or derived concepts.
- Detailed partner, clinical-state, laboratory, report and export schemas.
- Whether a structured vignette file exists or can be supplied; none was present in the inspected project directories.
- Detailed validation claims: running the vignettes and verifying traceability does not, by itself, establish clinical accuracy.
