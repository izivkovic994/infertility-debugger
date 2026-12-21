# Fertility Knowledge Graph — JSON Data Specification

**Project:** Fertility Knowledge Graph  
**Version:** 1.0.0  
**Status:** Final  
**Format:** JSON

## 1. Purpose and authority

This document explains the canonical graph data model. The machine-readable structural schema is [graph.schema.json](../data/graph.schema.json). If prose and that file differ on JSON shape, required fields, primitive types, or enumerated values, the JSON Schema is authoritative for structural validation; update both documents together when changing the model.

This specification defines data representation, not clinical approval. Clinical concepts and relationships remain governed by [graph-specification.md](./graph-specification.md), [clinical-constraints.md](./clinical-constraints.md), [source-policy.md](./source-policy.md), and the approved decisions in [decisions.md](./decisions.md).

## 2. Canonical top-level structure

One graph is stored in one JSON document with exactly these top-level properties:

```json
{
  "metadata": {
    "id": "fertility-knowledge-graph",
    "version": "1.0.0",
    "title": "Fertility Knowledge Graph",
    "description": "Evidence-based graph for infertility-related clinical reasoning.",
    "created": "2026-12-18",
    "schema_version": "1.0.0"
  },
  "nodes": [],
  "edges": [],
  "logical_groups": []
}
```

`metadata.schema_version` identifies this data format and must match the version specified for the graph. The graph content `version` changes independently. The current schema version is `1.0.0`.

`logical_groups` exists only at the top level. An edge has no `logical_group` property. A logical group refers to its members by their IDs.

## 3. Nodes

A node represents one distinct concept. Its required fields are `id`, `name`, `type`, and `description`. `aliases`, `external_references`, and `tags` are optional arrays.

The final node type vocabulary is:

| Type | Meaning |
| --- | --- |
| `anatomy` | Anatomical structure |
| `physiology` | Physiological process or mechanism |
| `hormone` | Hormone or hormonal signal |
| `finding` | Patient observation, symptom, sign, or test finding |
| `investigation` | Clinical test or assessment |
| `condition` | Clinical condition |
| `diagnosis` | Diagnostic classification |

External references are optional concept mappings, not clinical evidence. The allowed systems are `HPO` and `MONDO`, as specified in [source-policy.md](./source-policy.md).

## 4. Edges

An edge represents one directed, clinically meaningful relationship between existing nodes. Required fields are `id`, `source`, `target`, `type`, `description`, and a non-empty `evidence` array. `conditions` is optional and contains atomic predicates; all predicates in that array apply together (AND).

The final edge type vocabulary is:

| Type | Meaning and restriction |
| --- | --- |
| `regulates` | Physiological regulation; direction must be evidenced. |
| `stimulates` | Physiological stimulation; direction must be evidenced. |
| `inhibits` | Physiological inhibition; direction must be evidenced. |
| `produces` | An anatomical structure produces a substance; direction must be evidenced. |
| `involves` | A condition or process involves a concept. |
| `associated_with` | Clinical association without asserting causation. |
| `may_contribute_to` | A source-supported possible causal contribution; not proof of cause in an individual. |
| `indicates` | A finding or result provides diagnostic evidence; not an automatic diagnosis. |
| `assesses` | An investigation evaluates a concept; does not encode the result. |
| `supports` | A finding or criterion supports a diagnostic possibility; not automatically sufficient. |
| `excludes` | A finding or result helps exclude a differential only to the source-supported extent. |

Do not add another type or use a type to imply more than its definition. If no type accurately expresses a supported relationship, the schema and decision register require review before that relationship is represented.

## 5. Conditions and patient-data fields

A condition is an atomic comparison with `field`, `operator`, and, except for presence checks, `value`; `unit` is optional. The `field` is a stable lower `snake_case` key naming a patient fact expected by a future consumer. It is not a node ID. The project does not define a global patient-field catalogue: add only keys needed by source-supported graph conditions.

Allowed operators are:

- `equals`, `not_equals`
- `greater_than`, `greater_than_or_equal`
- `less_than`, `less_than_or_equal`
- `present`, `absent`
- `within_range`, `outside_range`

For `within_range` and `outside_range`, `value` is an object containing numeric `min` and `max` bounds, and `min` must not exceed `max`. `within_range` includes both bounds; `outside_range` means strictly below `min` or above `max`. For numeric comparisons, `value` is numeric. Equality operators accept a string, number, or boolean and compare that value exactly. `present` and `absent` do not have a `value`; they mean an explicitly documented positive or negative observation, not a missing input. Use equality with `false` for an explicitly false boolean fact.

The graph stores conditions, not patient records. A future consumer supplies patient data. A missing fact means no value was supplied; an unknown fact means the value or status is explicitly unavailable or indeterminate. Both are non-evidence and neither is an explicitly negative observation. A missing or unknown fact must not be interpreted as false, as satisfying `absent`, or as satisfying any other condition. The exact patient-record encoding and evaluation/propagation algorithm are outside this graph specification; a future consumer may distinguish the two input states, but must preserve both as unknown for condition evaluation.

## 6. Logical groups

Logical groups are top-level records that represent source-supported combinations of edge relationships and/or other logical groups. They are the only representation for combining graph relationships; edges never point to a group.

Each group has:

- `id`: stable group identifier.
- `target_node`: the node whose criterion or conclusion the group represents.
- `operator`: `AND`, `OR`, or `AT_LEAST`.
- `required_count`: required only for `AT_LEAST`.
- `members`: at least two references, each identifying an `edge` or another `logical_group` by `ref_type` and `ref_id`.
- `description`: concise description of the represented rule.
- `evidence`: at least one verified evidence record for the combined criterion or rule.

`AND` requires every member; `OR` requires at least one; `AT_LEAST` requires `required_count` members. For `AT_LEAST`, the count must be between one and the number of members. A group may nest another group to express a more complex source-supported combination. Cycles are invalid.

The Boolean operator is a structural mechanism; choosing a particular membership and combination to represent a clinical criterion is a clinical assertion. Group evidence supports that combination rule. Member-edge evidence supports each edge relationship. Do not copy member-edge citations into a group unless those passages independently support the combination itself. Do not add organizational-only groups that have no clinical reasoning role.

Every directly referenced edge and nested group must have the same `target`/`target_node` as its containing group. JSON Schema validates each group's local shape; cross-reference and consistency checks are defined in this document's validation section.

## 7. Evidence records and provenance

Every edge and every clinical logical group must have at least one evidence record. The record must identify:

| Property | Requirement |
| --- | --- |
| `source_id` | One ID from the closed registry in `source-policy.md`. |
| `document` | Recognizable title of the document actually examined. |
| `year` | Publication year of the cited document/version. |
| `source_version` | Exact edition, amendment, update, or approved material used, as identified by the source. |
| `locator` | Exact recommendation, section, table, figure, page, or paragraph. |
| `passage_summary` | Faithful summary of the examined passage and its support for this claim. |
| `status` | `VERIFIED` only in the final graph. |
| `doi`, `pmid`, `url` | Optional identifiers or source URL, when available. |

The source registry authorizes a document for possible use; it does not verify a claim. A clinical constraint summarizes a modelling boundary; it does not automatically verify any edge or group. Evidence is verified only after the actual source version and passage have been opened, examined, and checked against the complete claim, including direction, conditions, and (for groups) the combination rule.

The final graph contains only `VERIFIED` evidence. The other statuses in `source-policy.md` are for research tracking and do not belong as support for an approved edge or clinical group.

## 8. Identifiers

- Node IDs are uppercase descriptive identifiers using underscores where needed, for example `HYPOTHALAMUS`.
- Edge IDs use `E` followed by at least three digits, for example `E001`.
- Logical-group IDs use `LG` followed by at least three digits, for example `LG001`.

IDs must be unique within their respective collections and stable once approved. The prefixes keep edge and group references distinguishable from node IDs.

## 9. Validation boundary

Use [graph.schema.json](../data/graph.schema.json) to validate overall JSON shape, required and optional properties, primitive types, enumerated node/edge/group/condition/evidence values, and local constraints. Its evidence-source ID enum must remain identical to the registry in [source-policy.md](./source-policy.md).

JSON Schema does not validate uniqueness of object IDs across arrays or resolve IDs against other arrays. A separate structural-integrity review must check:

1. Node, edge, and logical-group IDs are unique in their collections.
2. Every edge `source` and `target` references an existing node.
3. Every group's `target_node` references an existing node.
4. Every group member reference resolves to exactly one edge or group of the declared `ref_type`.
5. Group references are acyclic; each `AT_LEAST` count is valid against its member count.
6. Every range has `min` less than or equal to `max`.
7. Every member edge/group target equals the containing group's `target_node`.
8. No edge contains a `logical_group` property.
9. No duplicate or semantically redundant relationships are present without a documented reason.
10. Evidence is verified against the exact approved source version and supports the entire edge or group claim.

Structural validity does not establish clinical validity. Evidence and clinical meaning require human review under [source-policy.md](./source-policy.md) and [clinical-constraints.md](./clinical-constraints.md).
