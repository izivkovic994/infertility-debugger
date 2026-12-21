# Knowledge Graph Contract

**Status: Approved**

## 1. Purpose and authority

This specification defines the data contract between the application and its authoritative medical knowledge graph. It describes the graph's actual structure and the integrity required to preserve it. It does not define the clinical evaluation algorithm.

The authoritative file is:

`fertility-knowledge-graph/fertility-knowledge-graph.json`

Its metadata identifies graph version `1.0.0` and schema version `1.0.0`. The graph is the sole source of medical knowledge used by the reasoning engine. Application code may provide generic data loading, reference checking, traversal, condition handling and explanation, but must not independently introduce disease-specific medical knowledge or silently override graph content.

The current approved graph contains 50 nodes and 54 directed edges. Use the complete graph. Its 54 edges are an explicitly approved deviation from the assignment's upper limit of 50; no edge may be removed to satisfy that limit.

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

The schema defines a broader structural vocabulary than the current snapshot, including optional node properties (`aliases`, `external_references`, and `tags`); relationship labels not present in the snapshot; multiple condition forms and operators; `AND`, `OR`, and `AT_LEAST` logical-group operators with schema-defined `required_count` support; edge and logical-group member references; and optional evidence metadata. These are schema-permitted structures, not evidence that the Version 1 reasoning engine supports them. Within the condition and logical-group constructs, approved Version 1 support is limited to `present` conditions and `OR` logical-group behavior as specified in `graph-evaluation-semantics.md`; this does not replace or expand separately approved relationship semantics.

### Metadata

The current `metadata` object contains:

| Field | Current value | Data form |
|---|---|---|
| `id` | `fertility-knowledge-graph` | String |
| `version` | `1.0.0` | String |
| `title` | `Fertility Knowledge Graph` | String |
| `description` | `Evidence-based graph for infertility-related clinical reasoning.` | String |
| `created` | `2026-12-19` | Date-formatted string |
| `schema_version` | `1.0.0` | String |

The graph version and schema version are distinct fields, even though both currently have the same value.

## 3. Node contract

Every current node is an object with these fields:

| Field | Current form | Contract role |
|---|---|---|
| `id` | String | Node identifier. Edges and logical groups refer to nodes by this value. |
| `name` | String | Human-readable node label. |
| `type` | String | Node category. |
| `description` | String | Graph-authored description of the concept and, where provided, important scope distinctions. |

All four fields occur on all 50 nodes in the current graph. No other node field occurs in this graph version. Node identifiers are unique within the node collection.

The seven node types present, with their current counts, are:

| Type | Count |
|---|---:|
| `finding` | 12 |
| `condition` | 10 |
| `hormone` | 8 |
| `investigation` | 8 |
| `anatomy` | 4 |
| `physiology` | 4 |
| `diagnosis` | 4 |

These are the values present in version `1.0.0`; this list does not imply a medical or software behavior for a type beyond its graph data. A changed or additional type requires an approved graph change and a corresponding schema/specification review.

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
| `conditions` | Array, when present | Attached condition objects; present on two current edges only. |

The `source` and `target` values must resolve to node `id` values. Edges are directed from `source` to `target`; the JSON does not declare a reverse edge implicitly.

The nine relationship-type values currently present are:

| Type | Count |
|---|---:|
| `supports` | 16 |
| `assesses` | 14 |
| `indicates` | 6 |
| `involves` | 6 |
| `may_contribute_to` | 4 |
| `associated_with` | 4 |
| `regulates` | 2 |
| `produces` | 1 |
| `inhibits` | 1 |

This contract records the stored type labels; it does not define how they are interpreted in a patient's assessment. The meaning assigned to a relationship during reasoning belongs in `graph-evaluation-semantics.md`.

## 5. Conditions and logical groups

### Edge conditions

Only edges `E052` and `E053` contain `conditions`. Each has an array with one object containing:

| Field | Current value |
|---|---|
| `field` | `dysmenorrhea` on `E052`; `deep_dyspareunia` on `E053` |
| `operator` | `present` |

No other condition fields, operators, value types, or condition-combination structure occur in the current graph. The `field` values are not node IDs. The JSON does not define a separate registry mapping condition fields to doctor-entered data.

### Logical groups

The graph contains one logical group, `LG001`, with these fields:

| Field | Current value or form |
|---|---|
| `id` | `LG001` |
| `target_node` | `PCOS` |
| `operator` | `OR` |
| `members` | Array of reference objects |
| `description` | String |
| `evidence` | Array of evidence objects |

Each current member reference has `ref_type: "edge"` and a `ref_id` identifying an edge. `LG001` references `E014` and `E015`. The target node must resolve to a node ID, and each current edge member must resolve to an edge ID.

This describes the current snapshot only. The schema permits additional condition/group operators and reference forms, but within those constructs Version 1 reasoning supports only the `present` condition operator and `OR` logical-group behavior. Other schema-valid condition/group forms must not be interpreted as supported reasoning behavior; they remain unsupported or unresolved until explicitly specified and approved. Relationship semantics remain governed by `graph-evaluation-semantics.md`.

## 6. Evidence and source references

Evidence objects are stored in the `evidence` arrays nested within edges and logical groups. The current file has 68 edge-level evidence objects and one group-level evidence object.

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

Evidence attached to a relationship or logical group must remain associated with that exact graph element when displayed or exported. The application must preserve the available identifier, document/version, locator, summary, status, and URL/DOI values rather than replacing them with an untraceable paraphrase. How evidence contributes to clinical evaluation is outside this contract.

## 7. Structural integrity requirements

### Schema and graph-level integrity

The graph JSON must validate against `fertility-knowledge-graph/data/graph.schema.json` using its declared Draft 2020-12 dialect. This is the structural contract for required fields, optional fields, permitted values, and schema-defined condition and logical-group variants. Schema validation does not establish cross-record reference integrity, source-registry integrity, snapshot completeness, or reasoning-engine support.

In addition to schema validation, graph-level validation must verify that node, edge, and logical-group identifiers are unique within their respective collections; every edge endpoint and logical-group target resolves to a node; and each logical-group member resolves according to its declared reference type (edge or logical group). Evidence `source_id` registry resolution is a separate integrity check against `data/sources.json`. These checks do not test PDF or URL availability.

Schema-valid constructs outside the Version 1 reasoning semantics must not be silently coerced, dropped, or treated as supported. The complete graph data must be preserved; unsupported reasoning constructs remain explicit and unresolved pending approval. This requirement does not add graph fields or clinical interpretation.

### Snapshot consistency checks

The current approved snapshot contains 50 unique node IDs, 54 unique edge IDs (`E001`–`E054`), one unique logical-group ID, and no dangling edge endpoints, group target or current edge-member references. The current values are `version: "1.0.0"` and `schema_version: "1.0.0"`. Validation should detect an unexpected mismatch from the approved snapshot rather than silently accepting a partial or altered graph.

The JSON metadata does not declare the collection counts or an integrity hash. Count and completeness comparison therefore requires an approved expected snapshot or other approved integrity reference; the application must not pretend those values are embedded in the metadata.

### Limits of what can be inferred

The formal JSON Schema is the structural authority for the graph format, while this contract defines graph-level integrity and the boundary between stored structure and approved Version 1 reasoning. The schema does not define registry-reference resolution, current-snapshot completeness, source availability, or clinical meaning. Any schema or graph-format change requires explicit review and approval; schema permission alone does not expand reasoning semantics.

## 8. Versioning and change control

The graph identifies its content version in `metadata.version` and its data format version in `metadata.schema_version`. Its authoritative location is the path in Section 1. The application must use the complete approved graph, including all 54 edges; the assignment's 25–50-edge limit is intentionally superseded by explicit user approval.

No graph node, edge, relationship type, condition, logical-group member, or evidence reference may be added, removed, or modified without explicit user approval. An approved change must preserve the authoritative file as the source of truth and be reviewed for corresponding contract, evaluation and validation changes. This document does not prescribe a versioning process beyond requiring the graph's own version fields to be respected.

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
| Graph as sole medical-knowledge authority, complete graph and approved 54-edge deviation | Constitution, Article II; approved project decision; `REQ-007` |
| Preserve graph traceability in explanations | Constitution, Articles II–III; `REQ-010` and `REQ-013` |
| Actual metadata, nodes, edges, evidence, conditions and group | Current JSON at `fertility-knowledge-graph/fertility-knowledge-graph.json`, version `1.0.0` |

The following remain unresolved for the relevant later specifications:

- How condition `field` names map to approved clinical input fields and how patient-specific relationship eligibility and subject applicability are established.
- How investigation-to-target/subject mappings and reported investigation-result interpretations are approved.
- Whether a future graph version may introduce new node types, relationship types, condition operators, or member-reference types, and how compatibility is handled.
- How evidence status labels are presented or interpreted; this contract does not assign them a clinical certainty scale.
- What approved snapshot/hash mechanism, if any, should detect content changes beyond metadata and structural checks.
- Whether local PDF fallback is available and permitted, and whether any source PDFs may be redistributed, separately from the approved URL-first review workflow.

The schema does not resolve these clinical-mapping, compatibility, or source-presentation decisions; they must not be guessed here.
