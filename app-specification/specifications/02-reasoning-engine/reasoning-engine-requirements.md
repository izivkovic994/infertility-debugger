# Reasoning Engine Requirements

**Status: Approved**

## 1. Purpose and scope

This specification establishes the overall functional contract for the Infertility Debugger reasoning engine. The engine interprets a structured couple clinical case against the complete, authoritative fertility knowledge graph and produces explainable provisional reasoning about possible infertility explanations and relevant further investigations.

The engine is one responsibility within a larger application. It is not the clinical input system, the couple/case management model, the graph loader, the user interface, or the reporting/export component.

The engine shall:

- receive a subject-attributed clinical case;
- use approved mappings between case information and graph concepts;
- interpret the graph's typed nodes, directed relationships, evidence, conditions, and logical groups generically;
- identify graph-supported provisional candidate explanations;
- identify available support and, where graph semantics justify it, relevant contradictory information;
- identify incomplete, unknown, missing, or not-assessed information;
- support a separately specified ordered provisional differential;
- support graph-supported further-investigation suggestions;
- retain traceability between case inputs, graph elements, evidence references, and produced results.

The engine shall remain clinical decision support. It shall not diagnose a couple autonomously or replace the doctor's clinical judgment.

This specification defines what the engine must do and must not do. It does not define graph traversal algorithms, relationship interpretation, diagnostic-ranking methodology, investigation prioritization, or detailed explanation presentation. Those responsibilities belong to the specifications named in Section 14.

## 2. Boundaries

### 2.1 Engine responsibilities

The engine is responsible for conceptual reasoning operations, including:

- consuming subject-attributed clinical information;
- matching only approved mappings to graph concepts;
- interpreting graph structures according to approved evaluation semantics;
- determining which graph-supported explanations are relevant to the available case;
- collecting graph-supported support, contradiction, missing information, and uncertainty;
- providing candidate and investigation information in a traceable form;
- reevaluating when the clinical case changes.

### 2.2 Outside engine responsibilities

The engine shall not:

- collect or edit clinical inputs;
- define or manage partner identity or case lifecycle;
- load, validate, or persist the authoritative graph file;
- decide the exact categories or values of doctor-entered inputs;
- present graphs or candidate details in a specific frontend layout;
- format or export clinical reports;
- implement database or infrastructure behavior;
- introduce disease-specific rules outside the graph;
- decide laboratory normality from invented ranges or thresholds;
- make an autonomous diagnosis;
- prescribe treatment.

Graph loading and integrity behavior belongs to later backend specifications. Input entry belongs to the clinical input and frontend specifications. Case organization belongs to the patient and couple case model.

## 3. Reasoning engine inputs

The engine shall receive a clinical evaluation context containing:

- the identity of the case being evaluated;
- both partners and their relevant findings;
- couple-level findings;
- clinical input values and information states;
- approved mappings from inputs to graph concepts;
- provenance or timing context where the case model provides it and it is relevant;
- the complete authoritative graph available to the application.

The engine shall distinguish:

- partner one findings;
- partner two findings;
- couple-level findings.

It shall preserve the following information states independently:

- positive;
- negative;
- unknown;
- missing/not recorded;
- not assessed;
- not applicable.

No engine input state shall be silently converted to another state. In particular, unknown, missing, not-recorded, and not-assessed information shall not become negative or normal.

The engine shall also receive enough case context to avoid mixing information from a different case. Reassessment context and preservation of prior assessments do not determine the engine's core case input contract; those matters are addressed by the patient and couple case model and remain unresolved where persistent assessment history is concerned.

Detailed input fields, laboratory representations, graph mappings, and partner-role vocabulary remain governed by:

- `01-domain/clinical-input-model.md`;
- `01-domain/patient-and-couple-case-model.md`.

The engine shall treat unresolved or unmapped inputs as unsupported or unmapped. It shall not guess a graph mapping or use a similar concept without an approved mapping.

## 4. Knowledge graph interaction

The knowledge graph is the sole source of medical knowledge used by the engine.

The engine shall use the complete graph snapshot identified by `knowledge-graph-contract.md`, including:

- 54 typed nodes;
- 59 directed edges;
- edge evidence references;
- the conditions on 22 edges, including the explicit condition-outcome declarations of `one_of` conditions and the target-derivation declarations of `E001` and `E022`;
- logical groups `LG001`, with its `OR` operator and its edge references, and `LG006`, with its `AT_LEAST` operator, its count and its edge and group references.

The graph's node types currently include findings, hormones, investigations, diagnoses, conditions, physiology concepts, and anatomy concepts. The graph's relationship types are:

- `supports`;
- `assesses`;
- `indicates`;
- `involves`;
- `may_contribute_to`;
- `associated_with`;
- `regulates`;
- `produces`;
- `inhibits`.

These structures are a graph contract, not a permission to assume patient-specific meanings or numerical certainty. The engine shall interpret relationship types through approved generic semantics rather than a hardcoded switch for a relationship label or disease.

The engine shall:

- preserve edge direction;
- preserve node and edge identifiers;
- preserve conditions and logical-group references;
- preserve evidence association with the exact graph element;
- accommodate graph structures described in future or reviewed graph versions generically to the approved schema;
- use graph evidence only in the form and scope supplied by the graph;
- report unsupported, ambiguous, or out-of-contract graph structures rather than silently interpreting them.

The engine shall not depend on a hardcoded list of particular graph IDs, except in graph-loader validation or approved snapshot consistency checks. It shall not add graph nodes or edges, prune graph elements, or rewrite graph descriptions.

Detailed edge traversal, relationship-type semantics, condition evaluation, contradictory evidence, and logical-group interpretation belong in `graph-evaluation-semantics.md`.

## 5. Overall reasoning capabilities

The engine shall provide the following high-level capabilities:

1. **Case interpretation**

   Interpret available findings in relation to relevant graph concepts and paths.

2. **Candidate identification**

   Identify graph-supported provisional candidate explanations that are relevant to the available case.

3. **Relationship assessment**

   Consider graph relationships between available findings, investigations, mechanisms, conditions, and candidate explanations without inferring a relationship absent from the graph.

4. **Supporting information**

   Identify a relevant case finding as supporting a candidate only where graph and approved evaluation semantics support that interpretation.

5. **Contradicting information**

   Identify relevant contradicting information only where the graph or approved semantics establish a meaningful contrary relationship. The engine shall not interpret every negative or missing result as contradiction.

6. **Incomplete evidence**

   Recognize when candidate support is incomplete because positive, negative, unknown, missing, or not-assessed information is unavailable.

7. **Missing-information identification**

   Identify relevant information or assessments that could contribute to evaluating a candidate or graph path.

8. **Differential support**

   Supply evidence, states, and limitations needed for a separately specified ordered provisional differential.

9. **Further-investigation support**

   Identify graph-supported investigations that are relevant to the current case or missing information.

10. **Reevaluation**

    Reevaluate the relevant candidate and investigation context when the case's clinical findings change.

These capabilities describe engine responsibilities, not a requirement to implement a particular category system or numeric ranking.

## 6. Reasoning results and outputs

Conceptually, the engine shall produce a reasoning result containing the following relevant items:

- the case and assessment context being evaluated;
- provisional candidate explanations;
- the relative order, once approved by `differential-ranking.md`;
- supporting findings for each candidate where graph-supported;
- contradicting findings where graph-supported;
- missing, unknown, or not-assessed information relevant to each candidate or the overall evaluation;
- graph concepts and relationships used in the reasoning;
- graph evidence references relevant to each relationship;
- relevant further-investigation suggestions;
- explanation of why a result was or was not considered sufficiently supported;
- limitations or ambiguity affecting the result;
- indication that the output is provisional and that clinical interpretation remains with the doctor.

The result shall allow a reader to trace:

- which case input was considered;
- its partner or couple subject;
- its information state;
- the graph node or mapping to which it was linked;
- the graph relationship or logical group used;
- the graph evidence identifier, document, locator, summary, and available source reference.

The engine shall not present evidence references as independent clinical proof or assign patient-specific certainty that the graph does not establish.

### 6.1 Derived-concept result contract

A derived-concept result may be emitted only when the graph edge explicitly declares `targetDerivation`, TASK-011 eligibility permits evaluation, every contributing input trace is eligible, mapping status/lookup and subject attribution satisfy the approved TASK-011 policy, and the edge outcome matches `targetDerivation.onEdgeOutcome`.

Use the existing complete `EdgeEvaluationResult` as the source evaluation, including `eligibilityDisposition`, `evaluatedSubject`, and `inputTraces`; each `InputEvaluationTrace` retains `mappingStatus`, `mappingLookup`, and `applicabilityDisposition`. Do not introduce duplicate eligibility or outcome fields or another disposition/status model.

For E001, the gate requires `ELIGIBLE_PERSON`, the appropriate evaluated partner, an input mapped to `MENSTRUAL_PATTERN`, an eligible input trace, and same-partner attribution permitted by policy. Preserve the original ClinicalInput, including `classificationProvenance` and its timing when separate from general input provenance.

A derived result is not a ClinicalInput, is not inserted into the input collection, is not an automatic traversal seed, grants no downstream availability, and does not authorize E016 evaluation. No other edge is granted derivation permission by this change.

## 7. Insufficient, incomplete, ambiguous, and conflicting information

The engine shall handle incomplete or ambiguous case information explicitly.

### 7.1 Incomplete or unknown information

Unknown, missing/not-recorded, and not-assessed findings shall remain unavailable for a reasoning conclusion. The engine shall:

- preserve those states;
- identify relevant missing information;
- avoid forced positive or negative candidate support;
- avoid presenting absence as normal or negative.

### 7.2 Not-applicable information

Not-applicable findings shall not create support, contradiction, or an automatically required assessment.

### 7.3 Unsupported input

An unmapped or unsupported concept shall remain identifiable as unsupported. It shall not be silently associated with a similar graph node or presented as graph-supported evidence.

### 7.4 Conflicting information

Conflicting clinical records shall remain distinguishable. The engine shall not select one as true using an invented precedence rule unless a separately approved conflict-resolution rule exists.

The engine may identify that a conflict makes the conclusion uncertain or that additional investigation or clarification is relevant.

### 7.5 Ambiguous graph structures

If a graph relationship, condition, logical group, evidence reference, or interpretation is ambiguous or unsupported by the approved graph-evaluation specification, the engine shall preserve the ambiguity and shall not silently assume a general rule.

### 7.6 No sufficiently supported candidate

If no candidate can be supported sufficiently under the approved evaluation and ranking specifications, the engine shall communicate that the case is insufficient or inconclusive. It shall not manufacture a candidate or force all graph concepts into a ranking.

The engine may return a limitation and missing-information list instead of a candidate-only result.

## 8. Differential diagnosis support

The engine shall support a provisional ordered differential for infertility explanations.

A candidate shall be included only if the graph and available case information support its relevance under approved evaluation semantics. The engine shall not include graph nodes solely because they exist in the graph.

Candidate ordering shall use a defensible, explainable methodology approved in `differential-ranking.md`. The engine shall not use:

- unsupported patient diagnostic probabilities;
- arbitrary numerical scores;
- simple counts of matching graph edges;
- invented weights;
- unapproved calibration or prediction models;
- evidence certainty as a substitute for case support;
- case support as a substitute for evidence certainty.

The engine shall distinguish at minimum:

- whether the candidate is supported by the current case;
- whether the relevant graph relationship or evidence is sufficiently established;
- whether the result is uncertain or incomplete;
- whether an underlying evidence strength framework, if approved, is separate from candidate fit.

A risk factor or evaluation trigger shall not be converted into established disease. A supporting finding shall not be treated as diagnostic confirmation.

## 9. Further-investigation support

The engine shall identify relevant further investigations based on graph-supported relationships and the current case.

Further-investigation suggestions shall:

- reference the missing or incomplete information they address;
- identify the graph concept and relationship supporting the suggestion;
- cite the available graph evidence;
- distinguish an existing finding or completed investigation from a proposed investigation;
- communicate relevant timing or method context already supplied by the graph;
- remain relevant to the candidate or evaluation context.

The engine shall not present every missing or unrecorded finding as an automatically necessary investigation. It shall not infer cost, invasiveness, timing, or treatment priority unless an approved graph relationship or approved specification establishes it.

Exact grouping or ordering belongs to `next-step-prioritization.md`.

## 10. Explainability and traceability

Every candidate and further-investigation result shall be explainable with sufficient information for a doctor to understand the result.

Explanations shall identify, where applicable:

- which case findings were considered;
- the subject of each finding;
- which graph nodes and directed relationships were used;
- any condition or logical group that affected the result;
- the graph evidence references supporting the relationship;
- why information is missing or considered uncertain;
- why contradictory information is relevant, if present;
- why an investigation is relevant;
- why the candidate or suggestion remains provisional or insufficient.

Explanations shall not claim more than the graph descriptions, evidence, and approved evaluation semantics establish. Relationship presence shall not be translated into a probability or confirmed diagnosis.

Detailed explanation wording and clinical safety presentation belong in `explainability-and-clinical-safety.md`.

## 11. Clinical safety and limitations

The reasoning engine shall comply with the following non-negotiable limitations:

- no autonomous confirmed diagnosis;
- no autonomous treatment decision;
- no invented medical knowledge;
- no hardcoded disease-specific rules;
- no invented laboratory thresholds or reference ranges;
- no arbitrary ranking scores or unsupported probabilities;
- no conflation of diagnostic support, evidence certainty, and statistical probability;
- no conversion of missing or unknown findings into negative or normal findings;
- no conversion of risk factors or evaluation triggers into proof of disease;
- no unsupported medical recommendations;
- no transfer or merger of partner or couple subject attribution;
- no claim that graph-supported reasoning replaces doctor judgment.

The engine shall communicate uncertainty and relevant limitations. It shall identify when evidence is outside the graph-supported scope or when the input mapping or graph interpretation is insufficient.

The doctor remains responsible for clinical interpretation and final decisions.

## 12. Functional requirements

| ID | Requirement | Status / trace |
|---|---|---|
| RER-001 | The engine shall accept a clinical case containing partner one, partner two, and couple-level context for an infertility evaluation. | Established; Assignment, Scenario; `REQ-001`, `REQ-003`; `PCC-003`, `PCC-011` |
| RER-002 | The engine shall consume the available clinical input values and approved graph mappings without redefining the input model or case model. | Established; `CIN-007`–`CIN-009`; `PCC-004` |
| RER-003 | The engine shall preserve positive, negative, unknown, missing/not-recorded, not-assessed, and not-applicable states. | Established; Constitution Article IV; `REQ-004`, `REQ-005`; `CIN-004`–`CIN-006` |
| RER-004 | The engine shall not infer negative or normal findings from missing, unknown, or unassessed information. | Established; Constitution Article IV; `REQ-004`, `REQ-011`; `CIN-006` |
| RER-005 | The engine shall preserve partner and couple subject attribution for every finding used in reasoning or included in an explanation. | Established; `REQ-003`; `PCC-003`, `PCC-009`, `PCC-015` |
| RER-006 | The engine shall prevent findings or specimens from partner one from being transferred or merged with partner two or couple-level findings. | Established; Constitution Article IV; `PCC-007`, `PCC-009`, `PCC-016` |
| RER-007 | The engine shall use the complete authoritative graph and shall not prune or modify graph nodes or edges. | Established; Constitution Article II; `REQ-007`; knowledge graph contract |
| RER-008 | The engine shall interpret graph nodes, directed edges, edge evidence, conditions, and logical groups generically. | Established; Constitution Article III; `REQ-008`; knowledge graph contract |
| RER-009 | The engine shall not hardcode disease-specific rules or depend on particular graph IDs for ordinary reasoning behavior. | Established; Constitution Article II; `REQ-008` |
| RER-010 | The engine shall preserve edge direction, graph identifiers, conditions, logical-group references, and evidence associations in its reasoning trace. | Established; `REQ-013`; knowledge graph contract |
| RER-011 | The engine shall identify graph-supported provisional candidate explanations relevant to the current case. | Established; Assignment Scenario and Part 2; `REQ-009`, `REQ-010` |
| RER-012 | The engine shall distinguish graph-supported candidate relevance from evidence certainty and statistical probability. | Established; Constitution Article V; `REQ-015` |
| RER-013 | The engine shall identify relevant supporting information only when graph and approved evaluation semantics permit it. | Established; `REQ-010`; knowledge graph contract |
| RER-014 | The engine shall identify relevant contradicting information only when graph and approved evaluation semantics permit it. | Established; Assignment Part 2; `REQ-010` |
| RER-015 | The engine shall identify unknown, missing, not-recorded, and not-assessed information relevant to the evaluation. | Established; `REQ-011`; Constitution Article IV |
| RER-016 | The engine shall identify relevant further investigations supported by graph relationships and missing case information. | Established; Assignment Scenario and Part 2; `REQ-012`, `REQ-013` |
| RER-017 | The engine shall distinguish existing findings and completed investigations from proposed further investigations. | Established; Assignment Part 2; `REQ-012` |
| RER-018 | The engine shall not present every missing finding as an automatically necessary investigation. | Established; `REQ-011`, `REQ-012` |
| RER-019 | The engine shall support an ordered provisional differential without unsupported probabilities, arbitrary scores, or edge-count rankings. | Established; Assignment and Constitution; `REQ-009`, `REQ-015` |
| RER-020 | The engine shall treat each candidate and investigation recommendation as provisional and shall not present confirmed diagnosis. | Established; Constitution Articles I and IV; `REQ-009`, `REQ-016`, `REQ-017` |
| RER-021 | The engine shall not treat a risk factor or evaluation trigger as proof of disease. | Established; Constitution Article IV; `REQ-016` |
| RER-022 | The engine shall reevaluate relevant results when a finding or case context changes. | Established; Assignment Part 2; `REQ-014` |
| RER-023 | The engine shall report unsupported or unmapped input concepts rather than silently attaching them to graph concepts. | Established; `CIN-009`; graph contract; Constitution Article II |
| RER-024 | The engine shall preserve and expose conflicting clinical records rather than resolving them by an invented precedence rule. | Established; `CIN-016`; Constitution Article IV |
| RER-025 | The engine shall communicate ambiguity or insufficient support instead of forcing a candidate when the case is inconclusive. | Established; Constitution Article III; `REQ-016` |
| RER-026 | The engine shall produce traceable results linking case findings to graph concepts, relationships, and evidence references. | Established; Assignment Part 2; `REQ-010`, `REQ-013` |
| RER-027 | The engine shall communicate limitations and remain within the graph-supported scope of the available evidence. | Established; Constitution Articles III and IV; `REQ-016` |
| RER-028 | The engine shall not introduce an AI/ML statistical prediction model or patient probability without separate approval and validation. | Established; Constitution Article V; project requirements |
| RER-029 | The exact relationship evaluation semantics, including conditions and logical groups, shall remain defined by `graph-evaluation-semantics.md`. | Deferred; graph contract unresolved issue |
| RER-030 | The exact candidate ordering methodology shall remain defined by `differential-ranking.md`. | Deferred; `REQ-015`; ranking unresolved |
| RER-031 | The exact investigation grouping and prioritization methodology shall remain defined by `next-step-prioritization.md`. | Deferred; `REQ-012`; next-step unresolved |
| RER-032 | Detailed explanation wording and uncertainty presentation shall remain defined by `explainability-and-clinical-safety.md`. | Deferred; Constitution Article III; assignment review traceability |
| RER-033 | Derived-concept results shall be emitted only under explicit graph `targetDerivation`, TASK-011 edge eligibility, eligible mapped input traces, approved subject attribution, and a matching edge outcome. | GES §6.4; TASK-011 V1 Relationship Eligibility Policy |
| RER-034 | A derived-concept result shall retain its complete source `EdgeEvaluationResult` and original clinical input/provenance, and shall not be a `ClinicalInput` or create TASK-012 traversal/downstream availability. | GES §6.4; Constitution Articles II–IV |

## 13. Acceptance criteria

The reasoning engine requirements are acceptable when the following scenarios can be verified:

1. A case containing relevant findings from both partners produces a result that preserves partner one and partner two attribution. **RER-001, RER-005, RER-006**
2. A couple-level finding is available to the engine and is identified as couple-level, not assigned to a partner. **RER-001, RER-005**
3. A graph-supported case produces at least one traceable provisional candidate with linked graph concept and relationship information. **RER-011, RER-026**
4. A candidate display identifies relevant supporting information and its correct subject only when graph semantics support it. **RER-013, RER-005**
5. Contradicting information is shown only for an approved contrary relationship and is clearly distinguished from missing or unknown information. **RER-014, RER-003, RER-004**
6. Unknown, missing/not-recorded, and not-assessed findings remain distinct and are not treated as negative or normal. **RER-003, RER-004, RER-015**
7. A not-applicable finding does not create support or trigger an investigation. **RER-003, RER-018**
8. An unmapped concept is reported as unsupported and is not silently attached to a nearby graph concept or candidate. **RER-023**
9. Conflicting records remain visible and the engine does not use an invented precedence rule to remove one record. **RER-024**
10. A case with insufficient or ambiguous information produces limitation or missing-information output rather than a forced candidate. **RER-025, RER-027**
11. A no-supported-candidate case clearly communicates that no sufficiently supported conclusion was reached. **RER-011, RER-025**
12. Each candidate or investigation result can be traced to the exact graph relationship and cited evidence used. **RER-010, RER-026**
13. A graph-supported investigation suggestion distinguishes the missing information, target concept, evidence, and proposed assessment. **RER-016, RER-017**
14. A missing finding does not automatically become a mandatory investigation unless graph-supported evaluation makes it relevant. **RER-018**
15. Changing a partner or couple finding updates the relevant engine result context without transferring that finding to the other partner. **RER-005, RER-022**
16. The engine produces no patient-specific probability or arbitrary ranking score in a run. **RER-019, RER-028**
17. The engine does not present a candidate or next action as confirmed disease or as replacing the doctor's decision. **RER-020, RER-021, RER-027**
18. The complete 54-node, 59-edge graph is available to the engine without graph modification or pruning. **RER-007, RER-008**
19. A derived-concept result is emitted only when the edge declares `targetDerivation`, TASK-011 eligibility and all contributing input traces permit evaluation, and the edge outcome matches the declared outcome. **RER-033**
20. E001's derived result preserves the eligible partner, mapping/lookup, original input, information state, `classificationProvenance` and timing; it is not added to the ClinicalInput collection and does not seed traversal or authorize E016. **RER-034**

## 14. Dependencies and unresolved decisions

| Decision or dependency | Classification | Owner |
|---|---|---|
| The engine uses the complete approved graph, version 3.0.0, with 54 nodes and 59 edges. | Resolved by approved project decisions and this specification | This specification; graph contract |
| Engine shall be generic and graph-driven, with no hardcoded disease rules or ordinary graph-ID behavior. | Resolved by this specification | This specification |
| Partner one, partner two, couple attribution, and data-minimization boundaries. | Resolved at the conceptual case level; implementation mapping may depend on future input work | Patient and couple case model; unresolved role vocabulary identified there |
| Six-state clinical information model. | Approved project safety principle; exact operational edge-state semantics deferred | Clinical input model; `graph-evaluation-semantics.md` |
| How edge conditions and logical groups affect candidate and missing-information states. | Deferred; materially affects detailed evaluation only | `graph-evaluation-semantics.md` |
| Exact graph relationship-type semantics, including contradictory evidence and directed traversal. | Deferred | `graph-evaluation-semantics.md` |
| Candidate status categories, candidate ordering, and tie-breaking. | Deferred; requires explicit user decision | `differential-ranking.md` |
| Evidence certainty versus candidate case support. | Deferred; requires explicit user decision | `differential-ranking.md` |
| Investigation grouping, sequencing, parallel actions, and cost/timing/invasiveness handling. | Deferred; requires explicit user decision | `next-step-prioritization.md` |
| Detailed result explanation fields and uncertainty language. | Deferred | `explainability-and-clinical-safety.md` |
| Trigger conditions and wording for out-of-depth warnings. | Deferred | `explainability-and-clinical-safety.md` |
| Laboratory units, conversion, clinic-reference-range semantics, and assay/cycle context. | Deferred; exact input behavior unresolved | Clinical input model and future frontend/engine specifications |
| Direct versus derived graph-concept mappings. | Deferred; materially affects case matching | Clinical input model and `graph-evaluation-semantics.md` |
| Whether the app can use a prediction model or patient probability. | Requiring explicit user decision | Separate future approval process; prohibited unless approved |
| Case persistence and historical assessment snapshots. | Not blocking this engine contract | Patient and couple case model; reporting/export specifications |
| Export formats and saved-result presentation. | Not blocking this engine contract | Reporting and export specifications |

No unresolved item in this section prevents drafting this overall engine contract. Detailed ranking, graph evaluation, and next-step specifications remain blocked until their respective approved semantics are available.

## 15. Traceability

| Requirement / section | Authority |
|---|---|
| Engine purpose and doctor decision support | Assignment Scenario; Constitution Article I; `REQ-001`, `REQ-017` |
| Complete graph use and generic graph interpretation | Constitution Articles II–III; `REQ-007`, `REQ-008`; approved graph and graph contract |
| Case, partner, and couple input context | Assignment Patient vignettes; `REQ-002`, `REQ-003`; clinical input model; patient and couple case model |
| Distinct information states and missing-information safety | Constitution Article IV; `REQ-004`, `REQ-005`, `REQ-011`; clinical input model |
| Ordered provisional differential | Assignment Scenario and Part 2 item 2; Constitution Article V; `REQ-009`, `REQ-015` |
| Supporting and contradicting findings | Assignment Part 2 item 2; `REQ-010` |
| Further investigations and cited reasons | Assignment Scenario and Part 2 item 2; `REQ-012`, `REQ-013` |
| Reevaluation after finding changes | Assignment Part 2 item 2; `REQ-014` |
| Risk-factor and diagnosis safety | Constitution Articles I and IV; `REQ-016`, `REQ-017` |
| Evidence and source traceability | Assignment Part 2 item 2; knowledge graph contract; `REQ-013` |
| No arbitrary ranking or unsupported probability | Constitution Article V; `REQ-015` |
