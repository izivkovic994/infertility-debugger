# Knowledge Graph Contract

**Status: Approved**

**Amended on 2026-12-26** by the Project Owner: graph version 3.0.0 (graph decision D-034), its counts, conditions and logical groups, and the new artifact versions. Approved as a specification, not implemented; see the [amendment record](../02-reasoning-engine/reference-range-and-next-step-amendment.md). The current application code still requires graph 2.2.0.

## 1. Purpose and authority

This specification defines the data contract between the application and its authoritative medical knowledge graph. It describes the graph's actual structure and the integrity required to preserve it. It does not define the clinical evaluation algorithm.

The authoritative file is:

`fertility-knowledge-graph/fertility-knowledge-graph.json`

Its metadata identifies graph content version `3.0.0` and schema version `2.0.0`. The graph is the sole source of medical knowledge used by the reasoning engine. Application code may provide generic data loading, reference checking, traversal, condition handling and explanation, but must not independently introduce disease-specific medical knowledge or silently override graph content.

The current approved graph contains 54 nodes and 59 directed edges. Use the complete graph. Its 59 edges are an explicitly approved deviation from the assignment's upper limit of 50, which the graph does not meet; no edge may be removed to satisfy that limit.

## 2. Current graph structure

The JSON document has exactly four top-level properties:

| Property | Current representation | Purpose |
|---|---|---|
| `metadata` | Object | Identifies the graph and its version. |
| `nodes` | Array of node objects | Defines concepts referenced by edges and logical groups. |
| `edges` | Array of directed edge objects | Defines typed relationships between nodes and carries descriptions and evidence. |
| `logical_groups` | Array of logical-group objects | Groups references to graph elements under a declared operator. |

There is no top-level source/evidence registry, explicit node/edge count, or additional top-level property in the current file. Evidence is embedded under edges and logical groups. The separate structural schema is `fertility-knowledge-graph/data/graph.schema.json`, which declares JSON Schema Draft 2020-12.

### Structural schema vocabulary

The schema defines a broader structural vocabulary than the current snapshot, including optional node properties (`aliases`, `external_references`, and `tags`); relationship labels not present in the snapshot; multiple condition forms and operators; optional condition-to-edge outcome policies and target derivation declarations; `AND`, `OR`, and `AT_LEAST` logical-group operators with schema-defined `required_count` support; edge and logical-group member references; and optional evidence metadata. Schema permission does not by itself approve runtime semantics. Approved V2 condition and derivation behavior is specified in `graph-evaluation-semantics.md`.

### Metadata

The current `metadata` object contains:

| Field | Current value | Data form |
|---|---|---|
| `id` | `fertility-knowledge-graph` | String |
| `version` | `3.0.0` | String |
| `title` | `Fertility Knowledge Graph` | String |
| `description` | `Evidence-based graph for infertility-related clinical reasoning.` | String |
| `created` | `2026-12-19` | Date-formatted string |
| `schema_version` | `2.0.0` | String |

The graph version and schema version are distinct fields.

## 3. Node contract

Every current node is an object with these fields:

| Field | Current form | Contract role |
|---|---|---|
| `id` | String | Node identifier. Edges and logical groups refer to nodes by this value. |
| `name` | String | Human-readable node label. |
| `type` | String | Node category. |
| `description` | String | Graph-authored description of the concept and, where provided, important scope distinctions. |

All four fields occur on all 54 nodes in the current graph. No other node field occurs in this graph version. Node identifiers are unique within the node collection.

The seven node types present, with their current counts, are:

| Type | Count |
|---|---:|
| `finding` | 15 |
| `condition` | 11 |
| `hormone` | 8 |
| `investigation` | 10 |
| `anatomy` | 2 |
| `physiology` | 4 |
| `diagnosis` | 4 |

These are the values present in version `3.0.0`; this list does not imply a medical or software behavior for a type beyond its graph data. A changed or additional type requires an approved graph change and a corresponding schema/specification review.

## 4. Edge contract

Every current edge contains:

| Field | Current form | Contract role |
|---|---|---|
| `id` | String | Edge identifier, unique within the edge collection. |
| `source` | String | Identifier of the source node. |
| `target` | String | Identifier of the target node. |
| `type` | String | Relationship-type label. |
| `description` | String | Graph-authored relationship qualification and explanation. |
| `evidence` | Array of evidence objects | Sources and locators supporting the edge. |
| `conditions` | Array, when present | Attached condition objects; present on E001, E011, E013–E017, E022, E052, E053, E055–E058, E060, E064–E070. |
| `conditionOutcomePolicy` | Object, optional | Complete mapping from every condition outcome to a valid edge outcome; present for every edge with a `one_of` condition. |
| `targetDerivation` | Object, optional | Explicit generic declaration of the edge outcome that permits deriving its target; present for E001 and E022. |

The `source` and `target` values must resolve to node `id` values. Edges are directed from `source` to `target`; the JSON does not declare a reverse edge implicitly.

The nine relationship-type values currently present are:

| Type | Count |
|---|---:|
| `supports` | 23 |
| `assesses` | 13 |
| `may_contribute_to` | 8 |
| `indicates` | 6 |
| `involves` | 3 |
| `associated_with` | 2 |
| `regulates` | 2 |
| `produces` | 1 |
| `inhibits` | 1 |

This contract records the stored type labels; it does not define how they are interpreted in a patient's assessment. The meaning assigned to a relationship during reasoning belongs in `graph-evaluation-semantics.md`.

## 5. Conditions and logical groups

### Edge conditions

Twenty-two edges contain `conditions`. E014, E017, E052, E053, E056, E057 and E060 each have one `present` condition. The others have `one_of` conditions, each with a non-empty array of unique, non-empty string qualifying values. The graph owns those condition-specific qualifying values; the Clinical Input Model owns the general recognized categorical vocabulary.

Condition field mappings are edge-scoped and are identified by (`edgeId`, `conditionField`); they select an `inputKey` and may select a value using an RFC 6901 JSON Pointer `valuePath`. This association is stored in the mapping catalog, not inferred from condition prose.

`conditionOutcomePolicy`, when present, must contain exactly the five condition-outcome keys `SATISFIED`, `NOT_SATISFIED`, `INDETERMINATE`, `NOT_EVALUABLE` and `UNSUPPORTED`; each value must be a valid edge outcome. E001 and E016 map `NOT_SATISFIED` to `INDETERMINATE`. `targetDerivation`, when present, contains `onEdgeOutcome` with a valid edge outcome. Neither field belongs in the eligibility-policy snapshot or mapping catalog.

### Logical groups

The graph contains two logical groups with these fields:

| Field | `LG001` | `LG006` |
|---|---|---|
| `id` | `LG001` | `LG006` |
| `target_node` | `PCOS` | `PCOS` |
| `operator` | `OR` | `AT_LEAST` |
| `required_count` | Absent | `2` |
| `members` | `E014`, `E015` | `LG001`, `E016`, `E017` |
| `description` | String | String |
| `evidence` | Array of evidence objects | Array of evidence objects |

A member reference has a `ref_type`, `"edge"` or `"logical_group"`, and a `ref_id` identifying that element. The target node must resolve to a node ID and each member to an edge or group ID. Group references must not form a cycle. The IDs LG002 to LG005 belong to excluded proposals and are not reused.

This describes the current snapshot only. Approved reasoning supports `present`, `one_of` with an explicit complete condition-outcome policy, `OR`, and `AT_LEAST` with nested groups (Graph Evaluation Semantics Section 7). Other schema-valid condition/group forms must not be interpreted as supported reasoning behavior; they remain unsupported or unresolved until explicitly specified and approved. Relationship semantics remain governed by `graph-evaluation-semantics.md`.

## 6. Evidence and source references

Evidence objects are stored in the `evidence` arrays nested within edges and logical groups. The current file has 85 edge-level evidence objects and three group-level evidence objects.

Every evidence object in the current file contains:

| Field | Data form |
|---|---|
| `source_id` | String reference/label, such as `SRC-003` |
| `document` | String |
| `year` | Number |
| `source_version` | String |
| `locator` | String |
| `passage_summary` | String |
| `status` | String |
| `url` | String |
| `doi` | Optional string; it is absent from some current evidence objects |

The graph does not embed a source registry. The JSON Schema validates evidence-record structure and constrains `source_id` to its declared identifier set; independently, every evidence `source_id` must resolve to a record in `fertility-knowledge-graph/data/sources.json` (11 records in the current registry). A missing registry record is an evidence-reference integrity failure, distinct from whether a source PDF or URL is available or accessible. A valid registry reference does not establish that the cited passage has been independently revalidated by the application.

Evidence attached to a relationship or logical group must remain associated with that exact graph element when displayed or exported. Within an edge, evidence identity is the tuple (`source_id`, `document`, `year`, `source_version`, `locator`); those tuples must be unique within that edge. The application must preserve the available identifier, document/version, locator, summary, status, and URL/DOI values rather than replacing them with an untraceable paraphrase. How evidence contributes to clinical evaluation is outside this contract.

## 7. Structural integrity requirements

### Schema and graph-level integrity

**Structural validation:** The graph JSON, mapping catalog, Clinical Input Model vocabulary registry, TASK-011 eligibility-policy snapshot, and TASK-012 traversal-propagation-policy are each validated independently against their own Draft 2020-12 JSON Schemas. Structural validation checks each document's shape; it does not establish cross-artifact consistency or runtime clinical-input validity.

**Cross-artifact startup validation:** After all five artifacts are loaded and structurally validated, startup validation must fail closed as a configuration inconsistency unless all of the following hold:

- every evaluated graph condition resolves to exactly one mapping keyed by (`edgeId`, `conditionField`), and every such mapping resolves to an actual condition on its graph edge;
- each categorical mapping resolves to exactly one Clinical Input Model vocabulary definition keyed by (`inputKey`, `valuePath`), with a compatible selected value type;
- every graph `one_of` qualifying value belongs to that recognized vocabulary;
- mapping keys and vocabulary field-definition pairs are unique;
- each edge's evidence identity tuples are unique within that edge;
- graph, schema, mapping catalog, vocabulary registry, eligibility-policy snapshot, and approved specification versions and structures are consistent.

Missing, duplicate, dangling, ambiguous or incompatible configuration is not a clinical nonmatch. JSON Schema alone is not used to check cross-artifact vocabulary membership, composite mapping/vocabulary keys, evidence tuple uniqueness or source-registry resolution.

The separately owned TASK-012 traversal-propagation-policy v1 artifact is loaded and structurally validated in addition to the graph and evaluation artifacts. It must not be inferred from graph relationship labels or stored in the graph. For every rule, startup validation must verify a unique `(upstreamEdgeId, downstreamEdgeId)` key, existing upstream/downstream edges, endpoint consistency, upstream `targetDerivation`, matching required-upstream outcome, `SATISFIED` as the V1 required outcome, and applicable TASK-011 eligibility entries for both edges. Missing or duplicate rules, invalid endpoints, or inconsistent derivation/policy declarations fail startup as configuration inconsistencies. Unlisted relationships default to `UNRESOLVED` and have no propagation permission.

Graph-level integrity validation must additionally verify that node, edge and logical-group identifiers are unique within their respective collections; every edge endpoint and logical-group target resolves to a node; each logical-group member resolves according to its declared reference type; and evidence `source_id` values resolve against `data/sources.json`. These checks do not test PDF or URL availability.

**Runtime validation:** Actual clinical input states, values, RFC 6901 pointer resolution, conflicts, unsupported values and inconsistent records are evaluated at runtime under `graph-evaluation-semantics.md`. Unknown submitted strings remain preservable and are reported as `UNSUPPORTED`; they are not rejected by a request-schema enum.

Schema-valid constructs outside the approved reasoning semantics must not be silently coerced, dropped, or treated as supported. The complete graph data must be preserved; unsupported reasoning constructs remain explicit and unresolved pending approval. This requirement does not add graph fields or clinical interpretation.

### Snapshot consistency checks

The current approved snapshot contains 54 unique node IDs, 59 unique edge IDs (between `E001` and `E071`; removed and unused IDs are listed in the edge inventory), two unique logical-group IDs, and no dangling edge endpoints, group target or current edge-member references. The current values are `version: "3.0.0"` and `schema_version: "2.0.0"`. Validation should detect an unexpected mismatch from the approved snapshot rather than silently accepting a partial or altered graph.

The JSON metadata does not declare the collection counts or an integrity hash. Count and completeness comparison therefore requires an approved expected snapshot or other approved integrity reference; the application must not pretend those values are embedded in the metadata.

### Limits of what can be inferred

The formal JSON Schema is the structural authority for the graph format, while this contract defines graph-level integrity and the boundary between stored structure and approved reasoning. The schema does not define registry-reference resolution, cross-artifact vocabulary membership, current-snapshot completeness, source availability, or clinical meaning. Any schema or graph-format change requires explicit review and approval; schema permission alone does not expand reasoning semantics.

## 8. Versioning and change control

The graph identifies its content version in `metadata.version` and its data format version in `metadata.schema_version`; they are `3.0.0` and `2.0.0`, and they remain independent version fields. The mapping catalog is `clinical-input-to-graph-v2.json` at catalog version `3.0.0`; its schema is `clinical-input-to-graph-v2.schema.json` at schema version `2.0.0`. The Clinical Input Model vocabulary registry is version `1.3.0`; its schema gained the optional property `inconclusiveValues`, at their approved resource paths. The TASK-012 traversal propagation policy is version `1.1.0` and its structural schema version `1.0.0`. The legacy mapping catalog/schema v1 files remain unchanged for compatibility/history.

These artifacts use Semantic Versioning (`MAJOR.MINOR.PATCH`): MAJOR denotes incompatible semantic or structural changes, MINOR denotes backward-compatible additions, and PATCH denotes backward-compatible corrections that do not change the contract or interpretation. Graph content, graph schema, mapping catalog, mapping schema, vocabulary registry, vocabulary schema, and traversal propagation policy/schema are versioned independently using their existing metadata or resource-identifier conventions.

No graph node, edge, relationship type, condition, logical-group member, or evidence reference may be added, removed, or modified without explicit user approval. An approved change must preserve the authoritative file as the source of truth and be reviewed for corresponding contract, evaluation and validation changes.

## 9. Graph/application boundary

- The graph stores the project's medical knowledge and its graph-authored descriptions and source references.
- Application logic may interpret the structures generically, but must not duplicate or hardcode disease-specific rules.
- The application must preserve edge direction, identifiers, descriptions, conditions, logical-group references and evidence traceability.
- This contract does not prescribe graph traversal, clinical-input matching, condition evaluation, result categorization, differential ranking or investigation prioritization.
- The graph's presence of a relationship is not, by itself, a statistical probability or a confirmed diagnosis.
- Loading and runtime error handling are specified in `graph-loading-and-validation.md`; reasoning semantics are specified in `graph-evaluation-semantics.md`.

## 10. Traceability and unresolved questions

| Contract topic | Trace |
|---|---|
| Graph data file and typed relationships | Assignment, Part 2 item 1; `REQ-007` |
| Edge citations and conditions | Assignment, Part 2 item 1; `REQ-013` |
| Generic graph use and no hardcoded disease-specific rules | Constitution, Articles II–III; `REQ-008` |
| Graph as sole medical-knowledge authority, complete graph and approved deviation in edge count | Constitution, Article II; approved project decision; `REQ-007` |
| Preserve graph traceability in explanations | Constitution, Articles II–III; `REQ-010` and `REQ-013` |
| Actual metadata, nodes, edges, evidence, conditions and group | Current JSON at `fertility-knowledge-graph/fertility-knowledge-graph.json`, version `3.0.0` |

The following remain unresolved for the relevant later specifications:

- How patient-specific relationship eligibility and subject applicability are established; field mappings are stored in the versioned mapping catalog and recognized categorical vocabularies are owned by the Clinical Input Model.
- How investigation-to-target/subject mappings and reported investigation-result interpretations are approved.
- Whether a future graph version may introduce new node types, relationship types, condition operators, or member-reference types, and how compatibility is handled.
- How evidence status labels are presented or interpreted; this contract does not assign them a clinical certainty scale.
- What approved snapshot/hash mechanism, if any, should detect content changes beyond metadata and structural checks.
- Whether local PDF fallback is available and permitted, and whether any source PDFs may be redistributed, separately from the approved URL-first review workflow.

The schema does not resolve these clinical-mapping, compatibility, or source-presentation decisions; they must not be guessed here.

### TASK-015 V1 investigation mapping authorization

The versioned `investigation-target-mappings-v1.json` catalog (version 2.1.0) contains exactly the 13 graph `assesses` edges and references their graph edge, investigation node, target node, and embedded source identifiers. It is separate from the V2 Clinical Input-to-Graph identity catalog and contains no medical descriptions, evidence prose, or clinical rules. Four dimensions are independent: `catalogueInclusion`, `discoveryAuthorization`, `subjectApplicabilityAuthorization`, and `resultInterpretationAuthorization`.

Patient-specific discovery requires approved catalogue inclusion, discovery authorization, and subject applicability authorization; established case applicability; satisfied conditional requirements; and no conflicting TASK-011 restriction. Result interpretation authorization is independent. All 13 interpretations are BLOCKED: performing an investigation, or its report text, never derives a target outcome. A finding exists only when the doctor classified the result and the mapping catalog links that classification to a finding (E065 and E066). E002 and E040 are discovery BLOCKED because they give context only. `relevanceRule`, `missingFeatureOfGroup` and `withheldWhen` state when an investigation is relevant (Next-Step Prioritization Section 3). Subject attribution follows explicit Partner One/Partner Two case inputs; E042 follows the actual semen specimen provider. No default couple attribution or cross-partner inference.

This amendment is accepted by the Project Owner; the base specification approval history is retained.
