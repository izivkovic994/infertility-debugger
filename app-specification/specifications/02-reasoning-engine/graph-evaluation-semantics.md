# Graph Evaluation Semantics

**Status: Approved**

**Amended on 2026-12-26** by the Project Owner: inconclusive values (Section 6.2), range comparison in a condition (Section 6.7), and counted and nested groups (Section 7.2). Approved as a specification, not implemented; see the [amendment record](reference-range-and-next-step-amendment.md).

## 1. Purpose and evaluation model

This specification defines how the reasoning engine evaluates subject-attributed clinical information against the authoritative fertility knowledge graph.

Graph evaluation connects the clinical input model to graph nodes and edges. It determines whether a graph relationship can be considered satisfied, not satisfied, indeterminate, not evaluable, or unsupported on the basis of the available case.

The conceptual flow is:

```text
Clinical case
  -> approved clinical input to graph-concept mappings
  -> preserve input subject and information state
  -> evaluate applicable graph conditions
  -> evaluate directed graph relationships
  -> evaluate logical groups where applicable
  -> preserve intermediate evidence and origins
  -> provide graph-supported candidate and investigation context
```

Graph evaluation provides the evidence state for reasoning. It does not rank candidates or prioritize investigations. Candidate ordering belongs to `differential-ranking.md`, and further-investigation grouping or sequencing belongs to `next-step-prioritization.md`.

Evaluation shall be generic and graph-driven. It shall use node identifiers, edge identifiers, relationship labels, edge descriptions, conditions, logical-group structure, and evidence references from the authoritative graph. It shall not reproduce disease-specific graph paths or criteria as independent application rules.

## 2. Clinical input mapping to graph concepts

A clinical input is associated with a graph concept through an approved application-level mapping. The mapping identifies:

- the clinical input;
- the graph node or nodes relevant to it;
- whether the input is a direct observation, a reported result, or a derived concept;
- the subject to which it belongs;
- the input's information state;
- available provenance and timing context.

The mapping shall not rewrite the graph node or merge distinct concepts.

### 2.1 Direct and derived concepts

A directly observed or reported input may map to a graph finding or analyte, for example a menstrual pattern, symptom, laboratory analyte, imaging finding, or investigation result.

An engine-inferred or derived concept shall remain distinguishable from the raw input. For example:

- testosterone is an analyte, not automatically biochemical hyperandrogenism;
- PCOM is an imaging finding, not the PCOS diagnosis;
- menstrual pattern is not ovulation;
- an investigation result is not the investigation concept itself;
- exercise and weight context is not the physiology concept of energy imbalance.

The exact direct-versus-derived mapping remains governed by `clinical-input-model.md`. If no approved mapping exists, the input is unmapped and shall not be attached to a graph node.

### 2.2 Subject attribution

Each mapping shall preserve whether the input belongs to:

- partner one;
- partner two; or
- the couple collectively.

A map shall not copy a finding between partners or infer attribution from partner position or graph node type.

Semen-analysis findings remain associated with the partner for whom the specimen or assessment applies. An untested partner remains unassessed rather than negative or normal.

### 2.3 Multiple inputs

Multiple inputs may map to the same graph concept. They shall remain separate and shall retain their input dates, sources, values, and states where available.

When repeated or conflicting inputs map to one concept:

- all available inputs shall remain represented;
- positive inputs shall not be silently replaced by negative inputs;
- duplicate inputs shall not be treated as independent support merely because several records exist;
- conflicting positive and negative inputs shall produce an indeterminate or unresolved state rather than an arbitrary selected result;
- conflict-resolution rules require explicit clinical approval.

### 2.4 Unmapped and unsupported mappings

An unmapped input shall remain visible as an unsupported or unmapped case fact. It shall not create a graph relationship or contribute to candidate support.

An ambiguous mapping shall remain unresolved and shall not be downgraded to a merely similar graph concept.

## 3. Relationship evaluation

An edge is evaluated from its source node to its target node. Edge direction is significant. The engine shall not imply a reverse relationship from an edge that does not contain one.

Evaluating an edge requires:

- a valid source node and target node;
- the edge's relationship label and description;
- the applicable source mapping and information state;
- any conditions attached to the edge;
- enough context to interpret the edge without exceeding the graph description.

The graph currently contains nine relationship types:

| Relationship type | Count | Evaluation boundary |
|---|---:|---|
| `supports` | 19 | Source supports consideration or a graph-defined feature or target; the edge description and evidence qualify the relationship. |
| `assesses` | 14 | Source investigation assesses or evaluates the target concept or process. A performed investigation does not itself establish a result. |
| `indicates` | 6 | Source may indicate the target according to the edge description. It does not confirm the target. |
| `involves` | 6 | The source participates in or presents with the target concept. It does not by itself establish diagnosis or causation. |
| `may_contribute_to` | 4 | The source may contribute to the target; causation or individual diagnosis is not established. |
| `associated_with` | 4 | The source and target are associated only within the graph's described scope. |
| `regulates` | 2 | Mechanistic relationship explicitly described by the graph. |
| `produces` | 1 | Mechanistic relationship explicitly described by the graph. |
| `inhibits` | 1 | Mechanistic relationship explicitly described by the graph. |

The relationship label alone does not assign universal patient-state semantics. Each edge shall retain its graph-authored description and evidence, and evaluation shall remain within that description.

An unconditioned edge may contribute to patient-specific evaluation only when all of the following are established through explicitly approved semantics and mappings:

1. the edge's graph-authored meaning;
2. its applicability to the particular case and subject;
3. an approved mapping from the relevant clinical input to the edge's source and, where relevant, target context;
4. an approved interpretation of the relationship type for patient-specific evaluation.

The existence of a source node or the presence of an outgoing edge shall not automatically satisfy the edge. The existence of a graph relationship shall not prove that it applies to an individual patient. A relationship label shall not create patient-specific meaning by itself, and descriptive prose shall not become an executable clinical rule.

The nine relationship types shall not receive identical patient-state semantics. If the engine cannot establish a safe patient-specific evaluation under approved semantics and mappings, it shall retain the graph relationship and its evidence as structural context and mark the patient-specific evaluation unsupported or unresolved.

Four separate facts shall remain distinguishable:

1. the relationship exists in the knowledge graph;
2. it has graph-authored clinical meaning;
3. it is applicable and evaluable against the particular couple's clinical information;
4. the evaluation outcome is satisfied, not satisfied, indeterminate, not evaluable, or unsupported or unresolved.

The engine shall not:

- convert `associated_with` into `supports`;
- convert `may_contribute_to` into proof of cause;
- convert an `assesses` edge into a positive or negative finding;
- convert `regulates`, `produces`, or `inhibits` into a patient diagnosis;
- infer causation from a source and target merely because an edge is directed.

An edge relationship result shall retain:

- edge identifier;
- source and target identifiers;
- relationship type;
- edge description;
- evaluated condition result, if any;
- relevant clinical input identifiers;
- subject attribution;
- evidence references;
- the evaluation outcome.

Unknown relationship types, new edge types, or relationship structures outside the approved semantics shall be marked unsupported. They shall not affect support or candidate ranking.

### 3.1 Fail-closed extension policy

Only explicitly approved relationship types, condition operators, logical-group operators, and reference types may participate in evaluation.

An unknown or unapproved graph structure shall produce unsupported or unresolved. It shall not contribute to candidate support, candidate contradiction, ranking, or investigation relevance. Its original graph information shall remain preserved and traceable.

A relationship type, operator, or reference type becomes supported only after its semantics are documented, reviewed, approved, and covered by appropriate acceptance criteria. The engine shall not infer semantics from a name or from conventions used outside the approved graph schema.

Detailed graph schema-version compatibility and loading behavior are outside this specification and belong to `graph-loading-and-validation.md`.

## 4. Evaluation outcomes

The outcome of an edge, condition, or intermediate graph evaluation shall be one of:

| Outcome | Meaning | Not implied |
|---|---|---|
| **Satisfied** | Available approved information meets the graph relationship or condition as currently specified. | It does not confirm a diagnosis or prove a probability. |
| **Not satisfied** | The available information explicitly does not meet the relationship or condition. | It does not mean the opposite disease is established or that all related criteria are false. |
| **Indeterminate** | Available information is insufficient or conflicting to determine whether the relationship is satisfied. | It does not mean false or negative. |
| **Not evaluable** | The relationship or condition is known not to apply to the available subject or context. | It does not mean missing or negative. Unknown or missing applicability is indeterminate, not not evaluable. |
| **Unsupported or unresolved** | The graph structure, condition, mapping, or relationship type cannot be interpreted safely under approved semantics. | It does not create support or contradiction. |

The following distinctions are mandatory:

- Indeterminate is not evidence against a relationship.
- Not satisfied is based on explicit available information, not silence.
- Not evaluable is based only on known inapplicability.
- Unsupported or unresolved is a semantic or mapping limitation, not a clinical negative.
- A satisfied edge does not establish the target node as a confirmed diagnosis.

These outcomes describe relationship evaluation. They are distinct from the clinical input's information state and from candidate ranking status.

## 5. Clinical information states

The input states in `clinical-input-model.md` are mapped only by the evaluation effect of an approved condition or mapping.

| Information state | Effect on evaluation |
|---|---|
| **Positive** | May satisfy a positive or `present` condition. It establishes only what the source record says and does not establish a diagnosis. |
| **Negative** | Does not satisfy a positive or `present` condition. It may produce a not-satisfied condition only when the negation is explicit and applicable. It is not automatically contradiction. |
| **Unknown** | Cannot satisfy or falsify a condition. Produces indeterminate unless an approved mapping establishes a more specific result. |
| **Missing** | No input exists. It cannot satisfy or falsify a condition and produces indeterminate. |
| **Not assessed** | The relevant investigation or examination was not performed or reported as assessed. It produces indeterminate or missing-evaluation context, never negative. |
| **Not applicable** | The input or condition does not apply. Produces not evaluable and shall not create support or a missing-investigation requirement. |

An explicit negative finding shall remain distinguishable from unknown, missing, and not assessed. The fact that a source is negative does not by itself establish contradiction with a candidate unless the graph description or an approved semantic mapping explicitly defines that contrary relationship.

For an applicable `present` condition, an explicit negative finding produces **Not satisfied** for that condition. This result does not independently contradict or exclude the candidate, lower the candidate ranking, or support an alternative diagnosis. Candidate-level contradiction or exclusion requires a separately approved graph relationship or explicit clinical semantic rule.

Positive information shall not automatically establish a target diagnosis. For example, a positive symptom can satisfy a `present` condition for a relationship that says the symptom raises consideration of a target, while the target remains provisional.

## 6. Conditions and conditional relationships

E052 uses `dysmenorrhea` with operator `present`; E053 uses `deep_dyspareunia` with operator `present`; E001 uses `menstrual_classification` with operator `one_of`. The conditions added by D-032 to D-034 use the same two operators and are listed in the Knowledge Graph Contract. When an edge has several conditions, all must be satisfied by records of the same evaluated partner, and their order does not affect the outcome.

Condition fields are generic condition fields, not node IDs. Their associations are defined in the mapping catalog and keyed by (`edgeId`, `conditionField`); graph descriptions are not used to infer mappings.

The approved mapping catalog identifies how `dysmenorrhea` and `deep_dyspareunia` relate to case inputs. The mapping must preserve the reported symptom, subject, and information state.

### 6.1 Generic condition evaluation

A condition object contains:

- `field`: the condition field name;
- `operator`: the condition operator.

The approved operators are `present` and `one_of`. Their generic mapping and value-selection behavior is defined below.

For `present`:

| Field input state | Condition outcome |
|---|---|
| Explicit positive | Satisfied |
| Explicit negative | Not satisfied |
| Unknown | Indeterminate |
| Missing | Indeterminate |
| Not assessed | Indeterminate |
| Not applicable | Not evaluable |

A positive result for `present` evaluates the condition only. It does not evaluate or confirm a target diagnosis.

An unknown or missing field shall not satisfy `present`. An unrecorded finding shall not be converted to explicit negative.

Unsupported operators shall not be interpreted by inferring a conventional meaning. They shall produce unsupported or unresolved. A missing, duplicate, or dangling condition-field mapping is a cross-artifact configuration inconsistency and fails startup; it is not a clinical condition outcome.

Graph prose thresholds and conditions are descriptive unless explicitly structured in the graph. A laboratory threshold, clinical instruction, unit, range, or interpretation mentioned only in a graph description or evidence summary shall be preserved and displayed but shall not be converted into an executable condition or threshold. The engine shall not infer missing units, ranges, operators, or clinical interpretations from prose.

Executable conditions require explicitly structured graph content, approved condition semantics, and an approved clinical-input mapping. A future structured condition shall become supported only through an explicit graph and specification change with associated acceptance criteria.

The exact handling of E052 and E053 shall not be implemented as special-case ID rules. They shall be evaluated by the generic field/operator structure and their approved input mappings.

### 6.2 Condition-field mappings and categorical values

Each condition-field mapping is identified by (`edgeId`, `conditionField`) and selects an `inputKey` and, optionally, an RFC 6901 JSON Pointer `valuePath`. The mapping catalog selects the input field only; the graph declares the operator and qualifying values, and the Clinical Input Model owns recognized input vocabularies. These authorities must not be duplicated or inferred from input text, graph descriptions, or neighboring mappings.

Each artifact is first validated independently against its own structural JSON Schema. Before the application starts, cross-artifact validation must verify that every evaluated graph condition has exactly one mapping, every mapping resolves to a real edge condition, each categorical mapping resolves to exactly one vocabulary definition by (`inputKey`, `valuePath`), selected types are compatible, every `one_of` value is recognized, mapping and vocabulary keys are unique, evidence identity tuples are unique within each edge, and graph/catalog/registry/policy/specification versions and structures agree. Any missing, duplicate, dangling, ambiguous, or incompatible configuration fails closed as a configuration inconsistency, never as a clinical nonmatch. Runtime validation separately handles actual input states, values, pointer resolution, conflicts, and unsupported records.

For a value-based condition, evaluation requires a consistent input whose information state is `POSITIVE`. Resolve the selected value using the mapping's pointer, then require its type to match the authoritative vocabulary definition keyed by (`inputKey`, `valuePath`) and require the value to belong to that recognized vocabulary. For `one_of`, compare that recognized value against the graph-declared qualifying values:

- A recognized match produces condition outcome `SATISFIED`.
- A recognized nonmatch that the vocabulary lists under `inconclusiveValues`, such as `UNCLEAR`, produces `INDETERMINATE`. Every other recognized nonmatch produces `NOT_SATISFIED`.
- An unrecognized value, malformed selected value type, unsupported operator, or unsupported condition configuration produces `UNSUPPORTED`.
- For a laboratory result without a classification, Section 6.7 applies first.
- Missing value, unknown information, negative state, not-assessed information, or conflicting records produces `INDETERMINATE`.
- Known inapplicability produces `NOT_EVALUABLE` only when supported by the approved scope policy.
- The classification value never overrides a contradictory or non-positive information state.

Unknown categorical strings remain preserved and reportable as `UNSUPPORTED`; they are not rejected by an input JSON Schema enum. The recognized vocabulary for menstrual history is owned by the Clinical Input Model registry. The graph owns only condition-specific qualifying values.

### 6.3 Condition outcomes and edge outcomes

Condition outcomes and edge outcomes are separate. The edge's optional `conditionOutcomePolicy` maps all five condition outcomes (`SATISFIED`, `NOT_SATISFIED`, `INDETERMINATE`, `NOT_EVALUABLE`, `UNSUPPORTED`) to valid edge outcomes.

When the policy is absent, the only default is identity mapping for `present` conditions. This preserves E052/E053 behavior. A `one_of` condition requires an explicit complete policy. A malformed or incomplete policy is `UNSUPPORTED`; it must not fall back to the default. E001 explicitly maps condition `NOT_SATISFIED` to edge `INDETERMINATE`, so a recognized regular, irregular or other/ambiguous classification does not produce a negative edge result. E016 has the same mapping, because ovulatory dysfunction can still occur with regular cycles (SRC-007 PDF p. 5).

### 6.4 Derived-concept result

A graph edge may emit a derived-concept result only when it explicitly declares `targetDerivation`, the edge outcome equals the declared `onEdgeOutcome`, and TASK-011 eligibility permits evaluation. Use the complete `EdgeEvaluationResult` as the source evaluation, including `eligibilityDisposition`, `evaluatedSubject`, and `inputTraces`; do not create duplicate eligibility or outcome fields.

Every contributing `InputEvaluationTrace` must have `applicabilityDisposition: ELIGIBLE`; its `mappingStatus`, `mappingLookup`, and subject attribution must satisfy the approved mapping and edge eligibility policy. For E001 this requires `ELIGIBLE_PERSON`, the appropriate evaluated partner, a mapped input to `MENSTRUAL_PATTERN`, an eligible input trace, and same-partner attribution permitted by policy. The original ClinicalInput remains traceable in full, including `classificationProvenance` and its timing when separate from general input provenance.

A derived result is not a ClinicalInput, is not inserted into the input collection, is not an automatic traversal seed, grants no downstream availability, and does not authorize E016 evaluation. No other edge receives target-derivation permission in this change.

### 6.5 Intermediate propagation authorization

Derived-result emission and intermediate propagation are separate stages. The separate TASK-012 traversal-propagation-policy v1 artifact is the sole authority for downstream availability.

The policy uses `ESTABLISHES_INTERMEDIATE` as the only explicit V1 permission and `UNRESOLVED` as the default for every unlisted relationship. A `SATISFIED` upstream edge, a relationship label, or graph reachability alone does not authorize propagation.

For each explicit rule, startup validation requires:

- a unique `(upstreamEdgeId, downstreamEdgeId)` key;
- existing upstream and downstream edges;
- `derivedNodeId` equal to the upstream edge target;
- `derivedNodeId` equal to the downstream edge source;
- an upstream edge `targetDerivation`;
- `targetDerivation.onEdgeOutcome` equal to `requiredUpstreamOutcome`;
- `requiredUpstreamOutcome: SATISFIED`;
- applicable TASK-011 policy entries for both edges.

Missing, duplicate, dangling, malformed, or inconsistent policy configuration is a startup configuration inconsistency, not a clinical nonmatch.

For E001 → E016, the explicit rule makes `OVULATORY_DYSFUNCTION` available as E016's source for the same evaluated partner. It does not satisfy E016 or establish PCOS. E016 retains independent TASK-011 eligibility and GES evaluation. E016 has no `targetDerivation` and PCOS must not become an intermediate traversal source from E016.

### 6.6 Processing status and ownership

TASK-011 evaluates an edge only when invoked with an applicable evaluation context. The existing `EdgeEvaluationResult.processingStatus` is separate from `outcome` and `conditionOutcome` and uses only the existing values `NOT_REACHED_OR_NOT_RELEVANT`, `RELEVANT_BUT_UNRESOLVED`, and `EVALUATED`. TASK-012 owns determining and attaching traversal/reachability states; TASK-011 must not infer them from clinical outcomes or add processing-status values. None of these statuses is one of the five clinical outcomes.

Traversal propagation preserves the evaluated subject. A PARTNER_ONE-derived concept may enter only PARTNER_ONE downstream paths, and a PARTNER_TWO-derived concept may enter only PARTNER_TWO downstream paths. Couple-attributed evidence remains couple-attributed. Every downstream edge independently reapplies TASK-011 eligibility and attribution checks.

### 6.7 Range comparison in a condition

If a laboratory result has no recorded classification, a `one_of` condition on its classification may use the comparison of the number with the range entered from the same report. The [amendment record](reference-range-and-next-step-amendment.md#2-reference-range-comparison) defines when a comparison is possible and which values each position can stand for. The condition is `SATISFIED` if every possible value qualifies, `NOT_SATISFIED` if none does, and `INDETERMINATE` otherwise or when nothing was compared.

A recorded classification always takes precedence. A recorded classification that is unrecognized stays `UNSUPPORTED` and is not replaced by a comparison. The trace shall name the comparison as the basis; it is not a classification and has no provenance of a person.

## 7. Logical groups

Logical groups may reference graph elements and combine evaluation member results.

The current graph contains LG001 and LG006. LG001 has:

- target node: PCOS;
- operator: OR;
- member E014;
- member E015;
- E014 source: CLINICAL_HYPERANDROGENISM;
- E015 source: BIOCHEMICAL_HYPERANDROGENISM.

LG001 describes a feature-level relationship for PCOS. It does not establish PCOS diagnosis by itself. It does not combine PCOS's complete criteria or replace the graph and evidence for PCOS diagnosis.

LG006 has the target PCOS, the operator `AT_LEAST`, `required_count` 2 and the members LG001, E016 and E017.

Membership is represented by references. `ref_type` is `edge` or `logical_group`, and `ref_id` is the identifier of that element.

### 7.1 OR evaluation

An empty OR group has no member evidence or edge outcome from which to establish a result. The engine shall check emptiness before ordinary precedence and shall produce **Unsupported or unresolved**.

For a non-empty OR group, member outcomes are combined deterministically in this precedence:

1. If at least one member is satisfied, the group is **Satisfied**. Other member outcomes do not negate a satisfied result.
2. Otherwise, if at least one member is unsupported or unresolved, the group is **Unsupported or unresolved**. The unsupported member shall not be assumed to mean satisfied or not satisfied.
3. Otherwise, if at least one member is indeterminate, the group is **Indeterminate**.
4. Otherwise, if every member is not evaluable, the group is **Not evaluable**.
5. Otherwise, the group is **Not satisfied** only when every member is either explicitly not satisfied or definitively not applicable, and at least one member is explicitly not satisfied.

This precedence produces the following outcome combinations:

| Member outcomes present | Group outcome |
|---|---|
| Any satisfied member, regardless of every other outcome | Satisfied |
| No satisfied member; at least one unsupported or unresolved member | Unsupported or unresolved |
| No satisfied or unsupported member; at least one indeterminate member | Indeterminate |
| All members not evaluable | Not evaluable |
| Every member explicitly not satisfied or definitively not applicable, with at least one explicitly not satisfied member | Not satisfied |
| No members | Unsupported or unresolved |

The result is precedence-based rather than averaging or counting member outcomes.

**Not evaluable** means that the member is known not to apply. **Indeterminate** means that whether the member applies or is satisfied cannot be established from available information.

Missing information about applicability shall not be interpreted as proof that a member is not applicable. Missing or unknown applicability therefore contributes indeterminate, not not evaluable.

The OR result is a relationship-membership result. LG001 may provide feature-level support for a provisional PCOS candidate, but it shall not establish PCOS or represent a complete PCOS criterion set.

No AND operator is present in the current graph. The engine shall not invent AND behavior without an approved future graph schema or explicit user decision.

LG001 shall not:

- merge clinical and biochemical hyperandrogenism into one duplicate finding;
- count both members twice;
- interpret E014 or E015 as confirming PCOS;
- interpret one member's outcome as an independent duplicate source of PCOS feature-level support;
- infer a missing third criterion or exclusion criterion.

### 7.2 AT_LEAST evaluation and nested groups

A nested group is evaluated first, for the same partner, and enters the outer group with its outcome as one member.

Each member counts once:

| Member outcome | Counts as |
|---|---|
| Satisfied | Present |
| Not satisfied | Absent |
| Not evaluable | Cannot count |
| Indeterminate, Unsupported or unresolved, or not reached | Open |

**Members that were not reached.** A member that was not reached is normally open, also inside an `OR` group that is a member of another group. There is one exception: if its source is a finding that only the application derives, and every relationship that can derive it was evaluated for this partner as Not satisfied, the member counts as Not satisfied. Example: with testosterone recorded as normal, biochemical androgen excess is absent. If hirsutism is also recorded as absent, LG001 is Not satisfied. If hirsutism is not recorded, LG001 stays open.

With *k* = `required_count`, the first rule that applies decides:

1. **Satisfied** if at least *k* members are present.
2. **Indeterminate** if the present and open members together reach *k*.
3. **Not evaluable** if the present, open and cannot-count members together reach *k*.
4. **Not satisfied** otherwise.

An empty group, or one with *k* missing, below 1 or above the number of members, is **Unsupported or unresolved**. Missing information therefore never leads to Not satisfied. The count is a criterion stated by the cited source. It is not a score and is not compared between causes.

**Age rule of a counted group.** `groupAgeRules` in the eligibility policy can state, by age, which members of a group count and how many are required. The evaluator reads this rule and knows no group or disease. LG006 has the only rule:

| Recorded age of the same partner | Members that count | Required |
|---|---|---|
| 18 years or older: criteria for adults | LG001 (androgen excess), E016 (ovulatory dysfunction), E017 (polycystic ovaries) | 2 of 3 |
| Under 18 years: criteria for adolescents | LG001 and E016 | Both |
| No usable age | At most **Indeterminate**, also when enough members are present. The missing age is named, and no test for a missing feature is suggested | — |

- **Basis of the criteria:** "In adolescents, both hyperandrogenism and ovulatory dysfunction are required, with ultrasound and AMH not recommended due to poor specificity" (SRC-007 PDF p. 4).
- **Basis of the age:** 18 years is an operational convention of this project, set by the Project Owner on 2026-12-26. No approved source states an age, and no text shall present 18 as a statement of a source.
- After the members are chosen, the count above applies unchanged. An unknown or unassessed member stays open and is never absent.
- A member that does not count is neither present, open nor absent. Its record stays visible and is named as not counted. This covers polycystic ovaries by ultrasound and by AMH, because both reach the group only through E017.
- The age is a decimal comparison without rounding: 17.9 is under 18.

The age comes from `person.age` of the same partner. It is required for partner one, and Clinical Input Model Section 6.6 defines a usable age. The last row is a safeguard for a case that reaches the engine without that check. The age changes no other relationship.

LG006 shall not establish PCOS or represent the exclusion of other causes, at any age. A satisfied LG001 counts as one feature, whatever number of its members is satisfied.

If member edge evidence or condition semantics are ambiguous, the group shall preserve member ambiguity and shall not turn it into satisfied or not satisfied.

## 8. Supporting and contradicting information

The engine shall identify supporting information only for an edge relationship that is satisfied or relevant under its graph-authored description.

Support may include:

- a positive mapped finding that satisfies a source condition;
- an investigation result that is linked by an approved mapping;
- an intermediate concept that is supported by upstream relationship evaluation;
- a couple-level or partner-level input with preserved attribution.

The support label shall describe the relationship's graph-defined scope. It shall not turn support into confirmation or probability.

Contradicting information shall be identified only when an approved graph or mapping explicitly establishes a contrary relationship or result.

No current edge declares a general contradiction operator or a negative-edge condition. Therefore:

- an explicit negative finding is not, by itself, contradiction against a candidate;
- it may make a particular positive condition not satisfied;
- a negative investigation result shall not become contradiction unless the relevant graph description or approved mapping establishes that interpretation;
- missing, unknown, and not-assessed findings shall never be listed as contradicting evidence.

A negative condition result for an applicable `present` condition is retained as not satisfied for that condition. It shall not independently lower a candidate ranking, eliminate a candidate, support an alternative diagnosis, or be listed as candidate-level contradiction.

Risk factors and evaluation triggers shall remain support or consideration only. They shall not become diagnosis evidence by themselves.

All support or contradiction output shall retain the clinical input, subject, edge, relationship, condition, and evidence references involved.

## 9. Evaluation propagation and dependencies

An evaluated relationship may contribute to evaluating a downstream or connected graph concept. The engine shall preserve the origin and dependency of each result.

An intermediate concept shall remain an intermediate graph concept, not a directly observed clinical finding, unless there is an approved direct input mapping.

When upstream information is indeterminate or missing:

- downstream evaluation shall not assume the upstream concept;
- direct evidence for the downstream target shall remain separately evaluable;
- downstream uncertainty shall be preserved and attributable to the missing dependency;
- no unsupported diagnosis chain shall be completed.

When multiple paths lead to a target:

- they shall remain separate graph relationships;
- the engine shall not silently combine unequal relationship types or evidence;
- it shall not add a path because a reverse edge or implicit medical assumption exists;
- it shall not convert multiple paths into a score or probability.

Cycle handling and implementation traversal belong to graph evaluation code, but the conceptual requirement is that each visited relationship remain traceable and that cycle presence does not create a new clinical conclusion.

## 10. Conflicting and incomplete information

### 10.1 Conflicting findings

Conflicting inputs shall remain separate with their available source and timing. If multiple inputs map to a source concept and conflict, the relationship shall remain indeterminate unless an approved conflict-resolution rule exists.

The engine shall not:

- discard one value;
- choose the latest value automatically;
- choose the positive value automatically;
- choose a partner's result for another partner;
- convert conflict into negative or normal.

### 10.2 Duplicate findings

Duplicate or repeated inputs shall not create independent edge support by repetition alone. The exact handling of repeated measurements and a later-versus-earlier conflict remains under clinical-input and graph-evaluation mapping decisions.

### 10.3 Incomplete information

Incomplete information shall produce indeterminate relationship or missing-information output. It shall not produce not satisfied solely because a field is empty.

### 10.4 Unsupported mappings

Unsupported mappings shall remain unmapped and shall not affect graph evaluation. This applies to concepts without approved graph mappings and to ambiguous direct-versus-derived interpretations.

### 10.5 Ambiguous graph structures

Unsupported relationship types, condition operators, logical-group operators, or reference types shall remain unresolved. They shall not affect candidate support or investigation relevance.

### 10.6 Multiple possible outcomes

If conflicting or incomplete evidence permits more than one evaluation outcome, the engine shall preserve the uncertainty and shall not select the most favorable outcome.

## 11. Evidence and traceability

Every meaningful evaluated result shall preserve:

- the clinical input or mapped input set used;
- the subject attribution;
- the applicable graph source node;
- the applicable graph target node;
- the evaluated edge identifier;
- the relationship type;
- any condition identifier or field/operator;
- any logical group used;
- edge or group evidence references.

Evidence references shall retain embedded graph fields, including source identifier, document, year, source version, locator, passage summary, status, and URL or DOI where available.

Evidence is attached to graph structure. It shall not be interpreted as evidence that an individual patient has the target condition.

A result shall distinguish:

- the graph's relationship and evidence;
- the patient's available clinical finding;
- the evaluation outcome;
- downstream candidate or investigation relevance.

If embedded evidence cannot be resolved or is incomplete, the relationship shall remain traceable but shall be marked evidence-incomplete or unresolved where applicable. It shall not silently create a stronger result.

## 12. Evaluation boundaries and safety

Graph evaluation shall not establish a confirmed diagnosis.

The engine shall:

- interpret relationships according to their graph descriptions;
- preserve graph evidence and uncertainty;
- preserve all six clinical information states;
- preserve partner and couple attribution;
- reject unsupported mappings;
- avoid invented medical relationships or thresholds;
- avoid disease-specific evaluation code;
- avoid converting missing or unknown information into negative findings;
- avoid converting candidate support into statistical probability;
- communicate insufficient and out-of-depth information.

The doctor remains responsible for interpreting the evaluated result and deciding clinical action.

## 13. Functional requirements

| ID | Requirement | Status / trace |
|---|---|---|
| GES-001 | Clinical inputs shall be evaluated only through an approved mapping to graph node or nodes. | Established; `CIN-007`–`CIN-009` |
| GES-002 | A mapping shall preserve the input subject, state, source context, and timing where provided. | Established; `CIN-003`, `CIN-013`; `PCC-004` |
| GES-003 | Partner-specific and couple-level mappings shall remain distinguishable during graph evaluation. | Established; `PCC-003`, `PCC-011`; RER-005 |
| GES-004 | The engine shall not infer subject attribution from partner position or graph node type. Which partner a relationship applies to is stated by the policy (GES-048). | Established; `PCC-005`, `PCC-007` |
| GES-005 | Multiple inputs mapped to the same graph concept shall remain distinguishable and shall not be silently discarded or counted as separate support. | Established; `CIN-016`; `PCC-010` |
| GES-006 | An unmapped or ambiguous input shall not create graph support or contradiction. | Established; `CIN-009`; RER-023 |
| GES-007 | Direct observations, reported measurements, derived findings, investigations, mechanisms, and diagnoses shall remain distinct during mapping and evaluation. | Established; `CIN-008`; graph node descriptions |
| GES-008 | Every evaluated edge shall preserve source node, target node, edge identifier, direction, relationship type, description, and evidence. | Established; knowledge graph contract; RER-010 |
| GES-009 | The engine shall evaluate edges from source to target and shall not infer an unrecorded reverse relationship. | Graph-established; knowledge graph contract; directed edge semantics |
| GES-010 | Relationship labels shall be retained and interpreted only within the bounded meanings established by edge descriptions and this specification. | Established by graph contract boundary; historical relationship-vocabulary analysis is not a clinical approval |
| GES-011 | The engine shall not translate mechanism relationships into patient findings or diagnoses. | Established; Constitution Article II; graph physiology/anatomy descriptions |
| GES-012 | An `assesses` edge shall evaluate a relevant assessment or result without converting a completed investigation into a positive finding. | Graph relationship fact; exact result mapping deferred to clinical input model |
| GES-013 | An edge shall produce satisfied, not satisfied, indeterminate, known-inapplicability as not evaluable, or unsupported/unresolved outcome. Unknown or missing applicability shall produce indeterminate. | Resolved by this specification |
| GES-014 | A satisfied edge shall not be interpreted as diagnostic confirmation or statistical probability. | Established; Constitution Articles I and V |
| GES-015 | Missing or unknown information shall produce indeterminate, not false or negative. | Established; Constitution Article IV; `REQ-004`, `REQ-011` |
| GES-016 | Known not-applicable information shall produce not evaluable; unknown or missing applicability shall produce indeterminate and shall not create missing-investigation requirements. | Established; `CIN-005`, `CIN-006` |
| GES-017 | For an applicable `present` condition, an explicit negative result shall produce not satisfied for that condition. | Resolved by approved project decision |
| GES-018 | A negative condition result shall not independently contradict or exclude a candidate, lower its ranking, or support an alternative diagnosis; candidate-level contradiction requires separately approved semantics. | Resolved by approved project decision |
| GES-019 | Positive findings shall not establish a diagnosis unless approved graph semantics support that result. | Established; Constitution Article IV |
| GES-020 | The engine shall evaluate approved condition operators generically by field and state; E052/E053 use `present`, and E001 uses `one_of` with a recognized categorical value. | Resolved by this specification |
| GES-021 | E052 and E053 condition fields shall not be hardcoded as special-case IDs or node mappings. | Resolved by this specification |
| GES-022 | Unsupported condition operators produce unsupported or unresolved; missing, duplicate, or dangling condition-field mappings fail startup as configuration inconsistencies. | Resolved safety rule and cross-artifact validation contract |
| GES-023 | The engine shall not execute prose laboratory thresholds or graph text as machine conditions or thresholds without an explicitly structured graph condition and approved mapping. | Resolved by approved project decision |
| GES-024 | The engine shall evaluate every logical group using generic membership, `OR` and `AT_LEAST` semantics, allowing feature-level support for provisional PCOS without complete diagnostic inference. | Resolved by approved project decision |
| GES-025 | LG001 shall keep E014 and E015 individually identifiable, shall not merge or double-count them, and neither LG001 nor LG006 shall establish PCOS diagnosis. | Resolved by approved project decision |
| GES-026 | Empty OR groups shall be unsupported or unresolved; non-empty OR groups shall use the deterministic precedence in Section 7.1 for satisfied, unsupported, indeterminate, not evaluable, and not satisfied mixed outcomes. `AT_LEAST` groups shall use Section 7.2. | Resolved by this specification |
| GES-027 | No AND or other logical, condition, relationship, or reference operator absent from approved graph semantics shall be invented or used. | Resolved by fail-closed extension policy |
| GES-028 | Supporting information shall be associated only with a satisfied or graph-supported relationship and shall retain subject, edge, condition, and evidence. | Established; RER-013, RER-026 |
| GES-029 | Contradicting information shall not be inferred from missing, unknown, or not-assessed information. | Established; Constitution Article IV |
| GES-030 | Contradiction shall be reported only where an approved graph relationship or explicit clinical semantic rule establishes it. | Resolved; negative condition results are not contradiction |
| GES-031 | Intermediate graph concepts shall remain distinguishable from direct clinical observations. | Established; `CIN-008`; graph node types |
| GES-032 | Indeterminate upstream information shall make downstream conclusions indeterminate or unsupported rather than assuming an intermediate concept. | Resolved by this specification |
| GES-033 | Multiple graph paths shall remain separate and shall not be combined into scores or probabilities. | Established; Constitution Article V |
| GES-034 | Conflicting inputs shall remain separate and shall not be resolved by invented precedence rules. | Established; `CIN-016`; RER-024 |
| GES-035 | Duplicate inputs shall not increase support merely by repetition. | Resolved safety rule |
| GES-036 | Unsupported mappings and graph structures shall remain visible or explicitly marked unresolved. | Established; `CIN-009`; RER-023 |
| GES-037 | Every meaningful evaluation result shall preserve clinical inputs, subject, graph nodes and edges, conditions, logical groups, and evidence references where applicable. | Established; `REQ-013`; RER-010, RER-026 |
| GES-038 | Evidence embedded in graph relationships shall not be converted into individual-patient certainty. | Established; Constitution Article V |
| GES-039 | Graph evaluation shall not establish a confirmed diagnosis or replace doctor judgment. | Established; Constitution Articles I and IV |
| GES-040 | Graph evaluation shall not add medical relationships, thresholds, weights, probabilities, disease-specific rules, or semantics for unapproved graph structures. | Resolved; Constitution Articles II and V |
| GES-041 | An unconditioned edge shall contribute to patient-specific evaluation only through established graph meaning, applicability, clinical-input mappings, and approved relationship semantics; otherwise its graph structure and evidence shall remain while patient-specific evaluation is unsupported or unresolved. | Resolved by this specification |
| GES-042 | Condition mappings shall be keyed by (`edgeId`, `conditionField`) and select only an approved `inputKey` and optional RFC 6901 `valuePath`; the mapping catalog shall not duplicate graph operators/qualifying values or Clinical Input Model vocabularies. | Approved V2 artifact boundary |
| GES-043 | Categorical condition evaluation shall validate positive consistent state, selected value type, and recognized vocabulary before comparing against graph-authored `one_of` values; recognized nonmatches are condition-level `NOT_SATISFIED`, or `INDETERMINATE` for inconclusive values, and unknown strings are `UNSUPPORTED`. | Clinical Input Model registry and graph condition |
| GES-044 | Condition outcomes shall remain distinct from edge outcomes; absent policy defaults only `present` conditions to identity mapping, while `one_of` requires a complete explicit policy and malformed policies fail closed. | Graph contract V2 |
| GES-045 | Cross-artifact startup validation shall fail closed on missing, duplicate, dangling, ambiguous, or incompatible graph, mapping, vocabulary, evidence-identity, policy, or version configuration. | Knowledge Graph Contract §7 |
| GES-046 | A derived-concept result shall be emitted only by explicit `targetDerivation` and only when edge eligibility, evaluated subject, every contributing input trace, mapping, applicability, attribution, and declared edge outcome satisfy TASK-011 policy. | TASK-011 eligibility policy and graph declaration |
| GES-047 | A derived-concept result shall retain its source `EdgeEvaluationResult` and original clinical input/provenance, shall not be a `ClinicalInput`, and shall not create TASK-012 traversal availability. | RER-027; Explainability and Clinical Safety |
| GES-048 | A relationship shall be evaluated for a partner only when the relationship eligibility policy lists that partner as eligible. For the other partner its outcome is Not evaluable. It shall then derive nothing, support or list no candidate, take part in no logical group, open no question and lead to no investigation suggestion. | Project Owner authorization of 2026-12-23 (TASK-037); `PCC-005` |
| GES-049 | Partner eligibility shall be read from the policy for every relationship. The engine shall contain no rule for a named concept, condition or input. | Project Owner authorization of 2026-12-23 (TASK-037) |
| GES-050 | A record under a partner to whom none of its relationships apply shall be kept with its state and attribution, and shall not be treated as negative, missing or as evidence for the other partner. | Project Owner authorization of 2026-12-23 (TASK-037); `CIN-003` |
| GES-051 | A counted group shall treat unknown, unrecorded, contradictory, unsupported and unreached members as open, never as absent. The only exception is a finding whose derivation was evaluated as not satisfied (Section 7.2). | Project Owner decision, 2026-12-26 (D3); SRC-007 through LG006 |
| GES-052 | Without a recorded classification, a condition may use the range comparison under Section 6.7, and the trace shall say so. | Project Owner decision, 2026-12-26 (D7) |
| GES-053 | An assessment shall be evaluated from the submitted case only. A changed or removed record shall leave nothing of an earlier result. | Project Owner decision, 2026-12-26; RER-022 |
| GES-054 | A counted group with an age rule shall count only the members its rule names for the recorded age of the same partner. Without a usable age it shall not be satisfied. An unknown age shall never be treated as adult. | Project Owner decision, 2026-12-26 (18 years, a project convention); SRC-007 PDF p. 4 (criteria) |

## 14. Acceptance criteria

The graph-evaluation contract is acceptable when the following scenarios can be verified:

1. A positive clinical input mapped to a graph source node satisfies an applicable relationship condition and produces a traceable satisfied outcome. **GES-001, GES-013, GES-019**
2. An explicit negative input for a `present` condition produces not satisfied for that condition, remains distinct from unknown/missing/not-assessed, and does not lower or exclude the candidate. **GES-017, GES-018**
3. An unknown input produces indeterminate and is not converted to negative or normal. **GES-013, GES-015**
4. A missing or unrecorded input produces indeterminate and adds a relevant missing-information state. **GES-015**
5. A not-assessed investigation or finding produces indeterminate and is not listed as negative. **GES-015, GES-016**
6. A not-applicable input produces not evaluable and does not create support or a next-investigation requirement. **GES-016**
7. A relationship with all required source and condition information available is satisfied or not satisfied according only to explicit case and graph evidence. **GES-008, GES-013**
8. A relationship with missing source information produces indeterminate and retains the relevant graph edge and missing state. **GES-013, GES-015, GES-037**
9. A conditional relationship with a positive mapped field for the `present` operator evaluates as satisfied without confirming the target. **GES-020, GES-019**
10. An unsupported condition operator produces unsupported or unresolved; a missing/dangling condition mapping fails startup and never becomes a clinical nonmatch. **GES-022**
11. LG001's members remain separately identifiable, and an OR outcome is derived from the two member outcomes without confirming PCOS. **GES-024, GES-025, GES-026**
12. LG001 with one satisfied member and one indeterminate member produces satisfied. **GES-026**
13. LG001 with no satisfied member and at least one indeterminate member produces indeterminate. **GES-026**
14. A supported relationship from an intermediate concept retains the upstream path and does not present the intermediate concept as direct case evidence. **GES-031, GES-032, GES-037**
15. Conflicting positive and negative inputs mapped to one source node remain visible and produce indeterminate rather than selecting one arbitrarily. **GES-034**
16. Duplicate positive inputs do not increase support merely through repetition. **GES-005, GES-035**
17. An unmapped clinical input is retained as unmapped and does not affect candidate support or graph evaluation. **GES-006, GES-036**
18. A valid edge evaluation can be traced to its clinical inputs, edge, source/target nodes, conditions, logical groups, and embedded evidence. **GES-037**
19. A graph-supported positive symptom or association remains provisional and does not create a confirmed diagnosis or probability. **GES-014, GES-039**
20. A relationship with a relationship label absent from the approved relationship semantics is marked unsupported and has no effect on candidate support. **GES-010, GES-036**
21. An OR group containing one satisfied member and any mix of unsupported, indeterminate, not satisfied, or not evaluable members produces satisfied. **GES-026**
22. An OR group with no satisfied member and at least one unsupported or unresolved member produces unsupported or unresolved, even if it also contains indeterminate, not satisfied, or not evaluable members. **GES-026**
23. An OR group with no satisfied or unsupported member and at least one indeterminate member produces indeterminate, including mixtures with not satisfied or not evaluable members. **GES-026**
24. An OR group in which every member is not evaluable produces not evaluable. **GES-026**
25. An OR group in which applicable members are all explicitly not satisfied and remaining members are definitively not applicable produces not satisfied. **GES-026**
26. An OR group in which every member is not satisfied produces not satisfied. **GES-026**
27. An empty OR group produces unsupported or unresolved rather than not evaluable. **GES-026**
28. Missing or unknown information about whether an OR member applies produces indeterminate for that member and shall not be converted to not evaluable. **GES-013, GES-016, GES-026**
29. An unconditioned relationship with no established graph meaning, applicability, or approved clinical-input mapping is retained structurally with evidence but produces unsupported or unresolved for patient-specific evaluation. **GES-041**
30. An unconditioned relationship shall not acquire patient-specific meaning solely from its relationship label or the existence of a source finding. **GES-010, GES-041**
31. E001's recognized `OLIGOMENORRHEA` or `AMENORRHEA` classification with consistent `POSITIVE` state satisfies the condition; `REGULAR` and `IRREGULAR` are recognized nonmatches, `OTHER_OR_AMBIGUOUS` is inconclusive, and the explicit condition policy maps `NOT_SATISFIED` to edge `INDETERMINATE`. **GES-043, GES-044**
32. An unknown menstrual classification string remains preservable and produces condition `UNSUPPORTED`; a malformed selected type is unsupported, while missing, unknown, negative, not-assessed, conflicting, or known-inapplicable inputs follow the distinct approved state/scope behavior. **GES-043**
33. A classification cannot override a non-positive or conflicting information state; the application does not classify raw measurements, durations, or free text. A range comparison is not a classification. **GES-043, GES-052**
34. An incomplete `conditionOutcomePolicy`, absent policy for `one_of`, duplicate/dangling mapping, graph qualifying value outside the recognized vocabulary, or inconsistent artifact versions fails startup validation instead of producing a clinical nonmatch; an unknown submitted input string is instead reported at runtime as unsupported. **GES-045**
35. A derived result is emitted only for an eligible E001 edge evaluation with the required mapped input trace and same-partner attribution; it retains the original input and `classificationProvenance` but does not become a ClinicalInput or traversal seed. **GES-046, GES-047**
36. A valid derived result is not sufficient for downstream traversal; only an explicit traversal-propagation rule may authorize availability, and all unlisted relationships default to `UNRESOLVED`.
37. E001-derived `OVULATORY_DYSFUNCTION` may make E016 available only for the same partner. E016 retains independent eligibility and evaluation and does not establish PCOS or seed PCOS traversal.
38. A raised testosterone result of partner two (Male partner) gives no PCOS candidate, and a chlamydia history of partner two gives no tubal factor candidate. The same records of partner one give both. **GES-048**
39. With all approved inputs recorded for partner two, only relationships eligible for him yield candidates, open questions or suggestions; a semen analysis recorded for partner one yields none. **GES-048, GES-049**
40. A finding recorded under a partner it does not apply to is returned unchanged with Not evaluable relationships, and the results of the other partner stay the same. **GES-050**
41. Startup fails when a relationship is eligible for a partner that one of its partner-specific concepts excludes, or when the partner roles of the policy and the case model differ. **GES-045, GES-048**
42. For `AT_LEAST` 2 of three members: two satisfied give satisfied; one satisfied with one open give indeterminate; one satisfied with two not satisfied give not satisfied; one satisfied, one not satisfied and one not evaluable give not evaluable. The same holds for another group with another target. **GES-026, GES-051**
43. A feature recorded as Unknown and the same feature not recorded give the same group outcome. **GES-051**
44. With normal testosterone and hirsutism recorded as absent, the androgen feature is absent. With normal testosterone and hirsutism not recorded, it is open. **GES-051**
45. Raised testosterone and recorded hirsutism together are one present feature of LG006. **GES-025**
46. A number above its entered range satisfies a condition for raised only while no classification is recorded. With the classification Normal, the condition is not satisfied. **GES-052**
47. Androgen excess with polycystic ovaries satisfies LG006 at 18 and not at 17, where ovulatory dysfunction stays open. Androgen excess with ovulatory dysfunction satisfies it at both ages. Without a usable age it is indeterminate in every combination. A synthetic group with another age and other members behaves the same. **GES-054**

An OR group containing only missing information about whether a member applies produces indeterminate, not not evaluable. It shall not derive inapplicability from missing applicability information.

## 15. Dependencies and unresolved decisions

### Resolved by this specification

- The graph uses directed source-to-target relationships.
- Evaluation outcomes distinguish satisfied, not satisfied, indeterminate, not evaluable, and unsupported or unresolved.
- Missing and unknown inputs cannot become negative.
- Explicit negative, positive, unknown, missing, not-assessed, and not-applicable states remain distinct.
- The graph uses only `present` and `one_of`; every edge with `one_of` has a complete explicit condition-outcome policy.
- The current logical group profile uses LG001 with OR, E014, and E015, and LG006 with AT_LEAST 2 of LG001, E016 and E017.
- Special-casing of E052, E053, or LG001 is prohibited.
- An explicit negative finding for an applicable `present` condition produces not satisfied for that condition.
- A negative condition result does not independently contradict or penalize a candidate diagnosis.
- LG001 provides feature-level support for provisional PCOS without establishing PCOS or complete diagnostic criteria.
- E014 and E015 remain individually identifiable and are not double-counted.
- Graph prose thresholds and instructions are descriptive only unless represented by an approved structured condition and generic semantics.
- Unknown relationship types, condition operators, logical-group operators, and reference types fail closed as unsupported or unresolved.
- Intermediate concepts remain distinct from observed findings.

### Deferred to named specifications

| Unresolved issue | Owner |
|---|---|
| Exact candidate status categories and ordering | `differential-ranking.md` |
| How satisfied relationships affect a provisional differential | `differential-ranking.md` |
| Investigation selection, grouping, and sequencing | `next-step-prioritization.md` |
| Detailed explanation wording, uncertainty presentation, and out-of-depth behavior | `explainability-and-clinical-safety.md` |
| Direct versus derived input catalog and exact graph-node mappings | `clinical-input-model.md` and future `frontend-workflows-input-and-results.md` |
| Laboratory units, reference-range interpretation, assay context, and cycle timing | Clinical input and future frontend/engine specifications |
| Whether and how assessment snapshots preserve evaluation-time inputs | Patient and couple case model and future reporting specifications |

### Requires explicit user decision

- The approved mapping catalog v2 supplies one field mapping for every graph condition. Generic condition evaluation does not authorize any other mappings.
- A new candidate-level contradiction or exclusion rule absent from the graph requires explicit clinical semantic approval before implementation.
- A future graph change that introduces a new relationship type, condition operator, logical-group operator, or reference type requires explicit semantics and acceptance criteria before it may participate in evaluation.

These items require approval only through their owning or future specifications. They shall not be implemented as implicit clinical or graph rules.

### Blocking approval of this specification

No unresolved item listed above blocks approval of this specification's overall evaluation outcome model. The approved condition-level behavior and LG001 feature-level boundary are complete for this specification.

The approved application-level mappings for the E052 and E053 condition fields, candidate-ranking behavior, and investigation-prioritization behavior remain separately blocking for their respective implementation work. They do not prevent this specification from establishing conservative evaluation semantics.

## 16. Traceability

| Requirement / section | Authority |
|---|---|
| Directed graph and complete graph use | Constitution Article II; `REQ-007`; knowledge graph contract |
| Generic graph interpretation | Constitution Article III; `REQ-008`; reasoning-engine requirements RER-008 and RER-009 |
| Input mapping and unmapped concepts | `CIN-007`–`CIN-009`; reasoning-engine requirements RER-002 and RER-023 |
| Partner and couple subject preservation | `REQ-003`; `PCC-003`–`PCC-007`; RER-005 and RER-006 |
| Six information states | Constitution Article IV; `REQ-004`–`REQ-005`; `CIN-004`–`CIN-006` |
| Provisional candidate support | Assignment Scenario and Part 2; `REQ-009`–`REQ-011`; RER-011–RER-015 |
| Evidence and relationship traceability | Assignment Part 2; `REQ-013`; knowledge graph contract; RER-010 and RER-026 |
| No unsupported probability or ranking | Constitution Article V; `REQ-015`; RER-019 and RER-028 |
| No risk-factor or trigger confirmation | Constitution Article IV; `REQ-016`; RER-021 |
| E052 and E053 conditions | Current graph JSON; knowledge graph contract condition description |
| LG001 and PCOS feature-level OR | Current graph JSON; knowledge graph contract logical-group description |
| Intermediate-concept and input distinctions | `CIN-008`; graph node descriptions |

### TASK-015 investigation interpretation boundary

For each of the 13 investigation mappings, `resultInterpretationAuthorization` is `BLOCKED`. Preserve original clinical results and provenance, but do not derive a graph target outcome, normality, abnormality, target exclusion, or candidate support from these investigation results. In particular, normal semen analysis does not exclude male-factor infertility, and negative ultrasound does not exclude endometriosis. Discovery authorization identifies a structural graph-linked option only and does not authorize interpretation. Unsupported interpretation remains explicitly unsupported/awaiting approval; no clinical `INCONCLUSIVE` state is introduced.

This amendment is accepted by the Project Owner; the base specification approval history is retained.
