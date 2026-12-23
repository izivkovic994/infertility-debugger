# Explainability and Clinical Safety

**Status: Approved**

## 1. Purpose and scope

This specification defines how the application explains graph-supported reasoning and communicates clinical safety, uncertainty, limitations, and out-of-depth behavior.

It governs explanation of:

- graph evaluation;
- provisional differential presentation;
- graph coverage and next-investigation suggestions;
- exported or saved assessment results.

It does not redefine graph evaluation, candidate aggregation, investigation discovery, ranking, or report layout.

The application is doctor-support decision support. It shall not confirm infertility causes, independently diagnose a couple, prescribe treatment or tests, or replace doctor judgment.

## 2. Explanation model

An explanation shall preserve the reasoning chain rather than presenting a conclusion without its supporting context.

For a candidate result, the chain shall distinguish:

```text
Clinical input
  -> approved graph concept mapping
  -> subject attribution
  -> information state
  -> directed edge or logical-group evaluation
  -> graph evidence
  -> candidate presentation category
  -> limitations and uncertainty
```

For an investigation suggestion, the chain shall distinguish:

```text
Relevant unresolved concept or candidate
  -> incoming assesses relationship
  -> investigation node
  -> subject and applicability
  -> performance and result context
  -> graph evidence
  -> relevance or clarification explanation
```

Reverse lookup does not reverse the graph edge's direction or meaning.

## 3. Candidate explainability

Every candidate in the differential shall preserve, where applicable:

- candidate graph node identity and name;
- presentation group or contextual category;
- reason the candidate is in that category;
- eligible satisfied relationships;
- original clinical inputs;
- partner-one, partner-two, or couple attribution;
- intermediate graph concepts;
- graph edge identifiers and relationship types;
- logical groups and member results;
- relationship descriptions;
- evaluation outcomes;
- embedded evidence references and locators;
- indeterminate, not-satisfied, not-evaluable, unsupported, or unresolved relationships;
- missing information and limitations.

The explanation shall be able to show how an entered finding was mapped to a graph source node and then through a relationship to the candidate.

The doctor shall not see an unexplained score or probability.

If ordering is unresolved, tied candidates shall not be described as equally likely or diagnostically identical.

### 3.1 Group 1 explanations

A candidate in Group 1 shall identify at least one eligible satisfied relationship that provides graph-supported provisional support.

The explanation shall state that Group 1 support is provisional and shall not establish diagnosis or likelihood.

Other indeterminate, not-satisfied, not-evaluable, or unsupported relationships shall remain visible rather than being erased by the satisfied relationship.

### 3.2 Group 2 explanations

A candidate in Group 2 shall explain why no eligible satisfied relationship was available and why at least one relevant relationship remains indeterminate.

Group 2 shall not be described as unlikely or negatively supported.

### 3.3 Contextual candidate categories

Structural or unsupported candidates shall identify the graph relationships that cannot be safely evaluated.

No-current graph-supported support candidates shall identify applicable evaluated relationships that did not provide eligible satisfied support.

Not-evaluable candidates shall identify known inapplicability. Missing applicability shall remain indeterminate, not not-evaluable.

### 3.4 Derived-concept traceability

A derived-concept result must remain linked to the complete source `EdgeEvaluationResult`, including `eligibilityDisposition`, `evaluatedSubject`, `inputTraces`, and the edge outcome. Each contributing `InputEvaluationTrace` must retain its `mappingStatus`, `mappingLookup`, `applicabilityDisposition`, and complete original ClinicalInput. Preserve the original information state, subject attribution, general provenance and timing, and component-level `classificationProvenance` and timing when separate.

Emit such a result only when the edge explicitly declares `targetDerivation`, TASK-011 eligibility permits it, every contributing input trace is `ELIGIBLE`, mapping and attribution satisfy the approved policy, and the edge outcome matches the declared derivation outcome. For E001 this means an `ELIGIBLE_PERSON` evaluation for the appropriate partner using a mapped `MENSTRUAL_PATTERN` input with an eligible same-partner trace. The result is an intermediate derived concept, not a ClinicalInput; it is not inserted into the input collection, does not automatically seed traversal, and grants no downstream availability or E016 evaluation.

TASK-012 propagation is a separate authorization. It shall explain that an E001-derived `OVULATORY_DYSFUNCTION` result is available to E016 only through the explicit V1 traversal rule and only for the same evaluated partner. The downstream E016 edge still requires its own TASK-011 eligibility and GES evaluation. E016 does not establish PCOS and no PCOS node is made an intermediate source from E016. If E016 is reachable but cannot be evaluated, explain it as `RELEVANT_BUT_UNRESOLVED`, distinct from all clinical outcomes.

### 3.5 Traversal provenance

Traversal explanations shall retain the ordered node and edge path, every original input identifier, subject attribution, input state and provenance, upstream derived-result reference where applicable, cycle-boundary events, and processing state. Independent paths remain separate. Shared or correlated inputs shall not become independent support counts. TASK-012 does not aggregate candidate support; the preserved information is available to later TASK-014 aggregation.

## 4. Investigation explainability

Each potentially relevant investigation shall preserve:

- investigation node identity and name;
- assessed target node;
- original `assesses` edge and source-to-target direction;
- candidate or unresolved finding that makes the target relevant;
- relevant clinical inputs and subject attribution;
- applicability state;
- performance state;
- result availability;
- result information state;
- usable result mapping, if any;
- embedded evidence references;
- why the investigation is potentially relevant or requires applicability clarification;
- relevant timing, method, repeat-test, or validity limitations;
- the fact that it is not an instruction to order or prescribe.

An investigation that assesses multiple targets shall present the investigation once while explaining each target relationship separately.

Graph coverage alternatives shall identify:

- relevant unresolved targets;
- the investigations covering them;
- the source edges and evidence;
- which alternatives are tied;
- that graph-minimal coverage is not clinically optimal or clinically necessary.

## 5. Evidence traceability

The application shall preserve graph relationship evidence independently from patient-specific support.

Three concepts shall remain separate:

1. Patient-specific graph support.
2. Certainty or quality of underlying medical evidence.
3. Statistical probability.

Embedded evidence metadata shall be preserved where available:

- source identifier;
- document;
- year;
- source version;
- locator;
- passage summary;
- evidence status;
- URL or DOI.

Evidence describes or supports a graph relationship. It does not establish that an individual patient has a condition.

The application shall not invent evidence-certainty labels or weights. If no approved evidence-certainty classification exists, the output shall state that no approved evidence-certainty classification is available. Available raw evidence metadata may still be displayed as recorded. Absence of an approved classification shall not be misrepresented as proof that the underlying medical evidence has no certainty.

## 6. Information states and uncertainty

Explanations shall use the six approved clinical information states:

- positive;
- negative;
- unknown;
- missing;
- not assessed;
- not applicable.

The explanation shall also distinguish graph evaluation outcomes:

- satisfied;
- not satisfied;
- indeterminate;
- not evaluable;
- unsupported or unresolved.

An explicitly negative finding shall not become candidate-level contradiction or an alternative diagnosis unless an approved graph or clinical semantic rule establishes that meaning.

Missing and unknown findings shall not be displayed as negative or normal.

Not assessed shall not be described as negative.

Known not applicable shall be described as not applicable, not missing.

Conflicting clinical inputs shall remain visible with available source and timing. The explanation shall not silently select one.

If information is insufficient:

- state what is insufficient;
- identify the relevant missing or indeterminate relationship;
- remain provisional;
- do not imply that the candidate is unlikely.

## 7. Investigation applicability and result communication

Applicability, performance, result availability, and result information state shall remain separate.

The explanation shall communicate:

- whether the investigation applies;
- whether performance is known;
- whether a report is available;
- whether the result state is positive, negative, unknown, missing, not assessed, or not applicable;
- whether a result has usable graph mapping.

A performed investigation with an unavailable report shall not be described as having a recorded result.

A result explicitly unknown shall not be described as missing, negative, or normal.

Positive and negative result labels shall affect graph concepts only through approved clinical-input mappings and graph-evaluation semantics.

No positive result shall universally establish a target. No negative result shall universally exclude a target or candidate.

## 8. Clinical safety boundaries

The application shall:

- provide clinical decision support;
- communicate that results are provisional;
- leave interpretation and decisions to the doctor;
- not confirm infertility causes;
- not independently prescribe tests or treatment;
- not infer medical relationships absent from the graph;
- not convert graph prose into executable rules;
- not invent probabilities, diagnostic scores, urgency, or clinical priority;
- not convert risk factors or evaluation triggers into diagnosis proof;
- not convert missing information into negative findings;
- not present unsupported relationships as established patient-specific conclusions;
- not infer partner attribution or reproductive roles;
- not hide conflicting or incomplete information.

The doctor remains responsible for clinical interpretation and decisions.

## 9. Out-of-depth and unsupported cases

The application shall communicate an out-of-depth or unsupported case when:

- a clinical input has no approved graph mapping;
- a graph relationship has unsupported semantics;
- a condition or logical-group operator is unsupported;
- candidate placement depends on structural graph context only;
- an investigation relationship cannot establish patient-specific relevance;
- conflicting inputs prevent safe evaluation;
- the graph does not cover the entered clinical concept.

The explanation shall preserve the original input and identify the limitation.

It shall not invent an alternative explanation to fill the gap.

Unsupported evaluation shall remain distinct from clinical negative information.

Required subject applicability that is unknown shall produce an applicability-clarification state. It shall explain what subject or context information is missing and shall not automatically become unsupported clinical evaluation or a negative result. Known inapplicability remains not applicable and is distinct from both unknown applicability and unsupported graph semantics.

An unsupported or invalid graph reference that prevents safe graph interpretation shall remain an unsupported graph evaluation or an invalid graph-reference limitation. An evidence reference or source locator that is unavailable, incomplete, or cannot be opened shall produce an evidence-incomplete or traceability limitation. It shall not automatically invalidate an otherwise supported graph evaluation or turn a candidate into an unsupported candidate. Raw evidence metadata shall be preserved as recorded, and the application shall not claim that an unavailable source was inspected.

## 10. Explainability presentation principles

The interface shall use:

- a concise explanation first;
- an expandable or inspectable reasoning detail;
- visible missing and uncertain information;
- visible relationship, edge, and evidence identifiers;
- direct traceability from clinical input to graph concept and candidate or investigation;
- explicit provisional and out-of-depth labels;
- no unexplained ranking numbers;
- no probabilities or decorative confidence indicators.

The normal presentation shall be understandable to a doctor who does not know the graph structure. Graph identifiers shall support inspection without overwhelming the concise explanation.

Detailed visual layout belongs to the future frontend specifications.

## 11. Reports and exported explanations

Saved or exported assessments shall preserve:

- case and assessment context;
- assessment date or snapshot context where approved;
- provisional candidate presentation groups;
- candidate explanations and supporting findings;
- partner and couple subject attribution;
- missing and indeterminate information;
- investigation suggestions and explanations;
- graph coverage alternatives, if included;
- relevant evidence references;
- limitations and unsupported or out-of-depth states;
- the non-diagnostic nature of the result.

Explainability shall not disappear merely because results are exported.

Detailed export formats and report layout belong to reporting specifications.

## 12. Functional requirements

| ID | Requirement | Status / trace |
|---|---|---|
| ECS-001 | The application shall explain why each candidate is in its differential presentation group. | Established; assignment and approved differential ranking |
| ECS-002 | A candidate explanation shall trace its supporting input through an approved graph mapping and relationship to the candidate. | Established; `REQ-010`, `REQ-013` |
| ECS-003 | Candidate explanations shall preserve partner-one, partner-two, and couple subject attribution. | Established; patient and couple case model |
| ECS-004 | Candidate explanations shall show eligible satisfied relationships and relevant intermediate concepts. | Established; graph-evaluation semantics |
| ECS-005 | Candidate explanations shall show indeterminate, not-satisfied, not-evaluable, unsupported, and unresolved relationships separately. | Established; graph-evaluation semantics |
| ECS-006 | A Group 1 candidate shall remain provisional and shall not be described as confirmed or most likely. | Established; Constitution Article I; differential ranking |
| ECS-007 | A Group 2 candidate shall not be described as unlikely or negatively supported. | Established; differential ranking |
| ECS-008 | Candidate explanations shall not imply that tied candidates have equal diagnostic probability. | Approved differential-ranking decision |
| ECS-009 | An investigation explanation shall identify the investigation, target, edge, relevance reason, subject, evidence, and limitations. | Established; `REQ-012`, `REQ-013`; next-step prioritization |
| ECS-010 | When one investigation assesses multiple targets, the explanation shall preserve each target relationship without duplicating the investigation. | Established; next-step prioritization |
| ECS-011 | Graph coverage alternatives shall explain covered unresolved targets and shall remain labeled as graph coverage, not clinical optimality. | Established; next-step prioritization |
| ECS-012 | Every graph relationship explanation shall preserve edge identity, direction, description, and embedded evidence references. | Established; knowledge graph contract |
| ECS-013 | Evidence shall be presented as support for graph relationships, not patient-specific diagnosis certainty. | Established; Constitution Article V |
| ECS-014 | The application shall not invent evidence-certainty scores or patient probabilities. | Established; Constitution Article V |
| ECS-015 | The six clinical information states shall be presented distinctly and consistently. | Established; Constitution Article IV; clinical input model |
| ECS-016 | Missing and unknown findings shall not be displayed as negative or normal. | Established; Constitution Article IV |
| ECS-017 | A negative finding shall not independently contradict or exclude a candidate unless approved semantics establish that meaning. | Approved graph-evaluation and differential decisions |
| ECS-018 | Not satisfied, indeterminate, not evaluable, and unsupported shall not be conflated. | Established; graph-evaluation semantics |
| ECS-019 | Known inapplicable information shall not be described as missing. | Established; graph-evaluation semantics |
| ECS-020 | Conflicting inputs shall remain visible and shall not be silently resolved by precedence. | Established; clinical input model |
| ECS-021 | Investigation applicability, performance, result availability, and result information state shall remain separate in explanations. | Established; next-step prioritization |
| ECS-022 | A performed investigation with an unavailable report shall not be described as having usable information. | Established; next-step prioritization |
| ECS-023 | Positive and negative investigation results shall be explained only through approved mappings and graph-evaluation semantics. | Established; next-step prioritization |
| ECS-024 | The application shall not present unsupported mappings or graph relationships as established conclusions. | Established; Constitution Articles II–III |
| ECS-025 | Out-of-depth cases shall preserve the original input and explain the limitation. | Established; Constitution Articles III–IV |
| ECS-026 | Unsupported evaluation shall not be described as a clinical negative or normal result. | Established; graph-evaluation safety |
| ECS-027 | The application shall communicate that it does not replace the doctor or confirm diagnoses. | Established; Constitution Article I |
| ECS-028 | The application shall not present urgent, invasive, cost, probability, or priority claims without approved semantics. | Established; Constitution Article V |
| ECS-029 | Exported assessments shall preserve provisional status, candidates, findings, investigations, evidence, and limitations. | Established; assignment reporting requirements |
| ECS-030 | Graph identifiers may be exposed for traceability without being required to understand the concise explanation. | Proposed presentation requirement; requires frontend review |

## 13. Acceptance criteria

1. A candidate explanation traces at least one clinical input through an approved graph mapping and edge to the candidate and preserves subject attribution. **ECS-002, ECS-003**
2. A candidate in Group 1 identifies eligible satisfied support and does not claim diagnosis or likelihood. **ECS-001, ECS-006**
3. A candidate in Group 2 explains indeterminate evidence and does not claim negative or unlikely status. **ECS-005, ECS-007**
4. Satisfied and indeterminate relationships remain visible together in one candidate explanation. **ECS-004, ECS-005**
5. An explicit negative result is shown as Not satisfied for the applicable condition and not as candidate-level contradiction. **ECS-017, ECS-018**
6. Missing or unknown information remains Missing or Unknown and is never rendered as Negative or Normal. **ECS-015, ECS-016**
7. Known inapplicable information is labeled Not applicable and is not described as Missing. **ECS-019**
8. Conflicting inputs remain visible and no value is silently chosen. **ECS-020**
9. An explanation includes edge identity, direction, relationship description, and available evidence metadata. **ECS-012**
10. Evidence links support graph relationships but do not establish patient diagnosis probability. **ECS-013**
11. The output contains no invented certainty score, probability, percentage, or decorative confidence indicator. **ECS-014**
12. An investigation explanation identifies the node, target, edge, candidate or unresolved finding, subject, and state limitations. **ECS-009**
13. An investigation assessing multiple targets explains all target relationships without presenting duplicate investigation actions. **ECS-010**
14. A graph coverage alternative identifies covered unresolved targets and states that it is graph coverage rather than a clinically optimal panel. **ECS-011**
15. An unsupported clinical mapping is preserved as unsupported or unmapped and does not produce graph-supported explanation. **ECS-024, ECS-025**
16. An unsupported relationship produces an out-of-depth explanation, not a clinical negative. **ECS-026**
17. A performed investigation with an unavailable report is shown with Performed and Report unavailable, not Already producing a usable result. **ECS-021, ECS-022**
18. Positive and negative investigation results are explained only through approved mappings and graph semantics. **ECS-023**
19. Exported results preserve candidate groups, findings, subject attribution, investigations, evidence, limitations, and provisional status. **ECS-029**
20. The concise explanation identifies the engine as decision support and leaves clinical interpretation with the doctor. **ECS-027**

## 14. Out-of-depth and unresolved-detail handling

Out-of-depth handling shall be explicit and shall not hide technical ambiguity.

The application shall distinguish:

- unsupported graph structure;
- unmapped clinical input;
- unresolved method or timing context;
- conflicting input;
- graph coverage beyond supported target relationships.

Unknown applicability shall trigger applicability clarification and shall identify the missing subject or context. It shall not trigger an unsupported clinical negative.

Timing or method uncertainty shall remain timing or method context unless approved semantics establish applicability changes.

Unavailable or unopenable evidence shall remain an evidence-incomplete or traceability limitation. Invalid or unsupported graph references that prevent interpretation remain graph-structure or graph-reference limitations and shall not be treated as evidence-access limitations.

## 15. Unresolved decisions

### Resolved by this specification

- Candidate and investigation explanations shall retain graph evidence and subject attribution.
- Evidence certainty shall remain separate from patient support and probability.
- Missing, unknown, and negative findings shall remain distinct.
- Unsupported and out-of-depth cases shall be explained rather than forced.
- Group 1 and Group 2 candidates shall remain provisional.
- Exported explanations shall preserve limitations and non-diagnostic status.

### Deferred to another named specification

| Matter | Owner |
|---|---|
| Frontend workflows, input/search, and assessment results | `04-frontend/frontend-workflows-input-and-results.md` |
| Report content and layout | `05-reporting/report-content-and-layout.md` |
| Export formats and file handling | `05-reporting/export-and-file-handling.md` |
| Vignette validation and claims limits | `06-quality-and-delivery/clinical-validation-and-vignettes.md` |

### Requires explicit user approval

1. Exact concise explanation wording and required out-of-depth warning language.
2. Whether evidence status or certainty metadata shall be displayed and under which approved framework.
3. Whether graph identifiers are always visible or selectively expandable.
4. Whether any future validated evidence-strength framework may affect ranking or support display.

These decisions shall not be resolved by invented clinical wording or uncertainty scales.

### Blocking approval or implementation

The following implementation dependencies remain:

- approved clinical-input and graph mappings;
- approved graph-evaluation semantics;
- approved differential presentation categories;
- approved next-investigation relevance mappings;
- approved export and reporting scope.

This specification does not block drafting or conceptual implementation planning, but visible implementation requires the owning mapping and reporting specifications to be approved.

## 16. Traceability

| Requirement / section | Authority |
|---|---|
| Doctor-facing graph explanations | Assignment Scenario and Part 2; `REQ-010` |
| Missing, uncertain, and negative information | Constitution Article IV; `REQ-004`, `REQ-005`, `REQ-011` |
| Evidence and source traceability | Assignment Part 2; `REQ-013`; knowledge graph contract |
| Provisional candidates and no confirmed diagnosis | Constitution Article I; `REQ-009`, `REQ-017` |
| No probability or arbitrary ranking | Constitution Article V; `REQ-015` |
| Investigation explanations | Assignment Part 2; `REQ-012`; next-step prioritization |
| Two-group differential presentation | Approved differential-ranking decision |
| Report and export preservation | Assignment Part 2, item 3; project reporting requirements |
