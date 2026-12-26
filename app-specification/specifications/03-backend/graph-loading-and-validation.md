# Graph Loading and Validation

**Status: Approved**

## 1. Purpose and authority

This specification defines the observable requirements for loading and validating the complete authoritative knowledge graph before it is made available to application services. It complements, rather than replaces, the structural data contract in `../01-domain/knowledge-graph-contract.md` and the technical loading design in `../../implementation-plan.md`, Sections 5.2–5.3 and 7.1–7.2.

The authoritative inputs are:

- `fertility-knowledge-graph/fertility-knowledge-graph.json` — complete graph data;
- `fertility-knowledge-graph/data/graph.schema.json` — Draft 2020-12 structural schema;
- `fertility-knowledge-graph/data/sources.json` — source-ID registry.

This specification does not define clinical mappings, patient-specific relationship eligibility, condition evaluation, logical-group reasoning beyond the approved Version 1 semantics, or source-opening behavior. Approval does not authorize application implementation; implementation remains gated by the task breakdown, required decisions, and explicit authorization.

## 2. Loading requirements

1. The loader shall read the configured authoritative graph file described in the approved implementation plan. It shall load the complete document and shall not substitute a packaged copy, stale graph, empty graph, or partial graph when the configured file is missing or invalid.
2. The loader shall parse the file as JSON and validate it against the actual `graph.schema.json` using Draft 2020-12 semantics. It shall not implement a partial hand-written substitute for the schema. Selection of a validation library or new dependency remains subject to TASK-002 and explicit approval.
3. The application-facing graph model shall preserve all graph data permitted by the schema, including optional fields and evidence metadata. Loading shall not prune, rewrite, normalize away, or add clinical content to the authoritative graph.
4. The successfully loaded model shall be immutable to runtime application services. The graph file itself shall remain unchanged by loading and validation.

## 3. Integrity validation

Validation shall distinguish the following independent checks:

### 3.1 JSON Schema structure

- Reject malformed JSON and graph documents that do not validate against the approved Draft 2020-12 schema.
- Enforce required fields, types, permitted values, conditional schema rules, and the schema's unknown-property restrictions using the schema itself.
- Report schema-version or schema-dialect incompatibility as a structural validation failure; do not silently downgrade validation.

### 3.2 Graph references and snapshot

- Require node IDs, edge IDs, and logical-group IDs to be unique within their respective collections.
- Require each edge `source` and `target`, and each logical-group `target_node`, to resolve to a node ID.
- Resolve each logical-group member according to its declared `ref_type`; edge references must resolve to edge IDs and logical-group references must resolve to logical-group IDs. Do not reinterpret one reference type as another.
- Permit directed graph cycles; cycle handling during clinical traversal belongs to the approved reasoning specification and is not a graph-structure error.
- Verify the approved snapshot recorded by the implementation plan and `tasks.md`: graph version `3.0.0`, schema version `2.0.0`, 54 nodes, 59 edges, two logical groups, and 88 embedded evidence records (approved on 2026-12-26; the current code still verifies 2.2.0). A mismatch shall be reported rather than silently accepted as the approved snapshot.

### 3.3 Evidence and registry references

- Validate embedded evidence records structurally through the graph JSON Schema.
- Parse `sources.json` as the source registry and require each evidence `source_id` to resolve unambiguously to a registry record. An invalid registry structure, duplicate registry identifier, or unresolved source ID shall be reported as a registry/reference integrity failure.
- Keep schema validity and registry resolution distinct: a schema-valid evidence object whose `source_id` has no registry record is still an invalid graph/registry reference.
- Do not require a PDF to exist, a local path to be readable, a URL or DOI to be reachable, or a passage locator to be opened in order for the graph to load. Those are source availability or presentation concerns, not graph/reference validity.

## 4. Unsupported reasoning constructs

Schema validity does not imply support by the Version 1 reasoning engine. Within condition and logical-group constructs, approved Version 1 semantics support `present` conditions and `OR` logical-group behavior only; relationship semantics remain governed by the approved graph-evaluation specification. The loader shall preserve all schema-valid data without converting unsupported structures into supported forms or discarding them. Any schema-valid construct without approved reasoning semantics must remain explicitly unsupported or unresolved to downstream reasoning; it must not be evaluated through guessed behavior.

This boundary does not expand approved relationship semantics or approve additional condition operators, group operators, reference semantics, or patient-specific mappings.

## 5. Failure behavior and diagnostics

- A graph that is missing, unreadable, malformed, schema-invalid, reference-invalid, registry-invalid, or inconsistent with the approved snapshot shall not be exposed as a successfully loaded graph.
- The application shall fail graph initialization/startup clearly rather than continue with an empty, partial, defaulted, or alternate graph.
- Diagnostics shall identify the configured graph or registry location, the failure category, and the relevant field or reference location when available. They shall not misclassify inaccessible source material as a graph or registry-reference failure.
- A source-availability limitation shall not invalidate an otherwise structurally and referentially valid graph.

## 6. Acceptance criteria

The specification is satisfied when verification demonstrates that:

1. The complete configured graph loads only after JSON parsing and Draft 2020-12 schema validation succeed.
2. Duplicate graph identifiers, dangling edge endpoints, dangling logical-group targets or members, invalid evidence structures, malformed registry data, and unresolved source IDs each prevent successful graph initialization with a distinguishable failure category.
3. The approved snapshot versions, counts, conditions, logical-group membership, edge directions, descriptions, relationship types, and all 69 evidence records are preserved.
4. Schema-valid optional fields and member-reference variants are preserved; unsupported reasoning constructs are not silently dropped, transformed, or evaluated as supported.
5. Directed cycles in the graph are accepted by structural validation.
6. Missing PDFs, inaccessible URLs/DOIs, and unopenable or incomplete source locators do not prevent loading when schema and registry-reference checks pass.
7. Missing, unreadable, malformed, or invalid graph input cannot result in a successful empty-graph or fallback startup.
8. Neither the authoritative graph nor source registry is modified by loading, validation, or snapshot verification.

These criteria verify structural integrity and data preservation; they do not establish clinical validity of the graph or its cited sources.

## 7. Dependencies and implementation boundary

- Approved `knowledge-graph-contract.md` and the authoritative graph/schema/registry files.
- Approved implementation-plan Sections 5.2–5.3 and 7.1–7.2 for technical configuration and graph packaging boundaries.
- `tasks.md` TASK-001–TASK-007 for implementation sequencing and verification.
- TASK-002 approval of the Draft 2020-12 validation mechanism before implementing schema validation.

Approval of this specification does not authorize a graph-loading task. Implementation remains gated by approval of the required detailed specifications, the implementation plan, and the task breakdown, as well as explicit implementation authorization.