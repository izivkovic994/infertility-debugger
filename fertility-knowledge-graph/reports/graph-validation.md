# Graph Validation Report

## Current state

**Current state (graph 3.0.0, checked 2026-12-26): 54 nodes, 59 edges, two logical groups and 88 evidence records, with no schema or reference errors.** The approved limits are 55 nodes and 60 edges (D-033). The counts in the sections below that describe 50 nodes and 54 edges record the original validation of graph 2.0.0.

## Original result (graph 2.0.0)

**PASS — the approved graph has been serialized and validated.** The canonical graph contains 50 nodes, 54 edges, and one logical group (LG001). The canonical content is based on the approved [node inventory](../specs/node-inventory.md) and [edge inventory](../specs/edge-inventory.md). The previous 50-edge maximum remains documented as superseded by D-031 in [decisions.md](../specs/decisions.md).

## Generated files

- [nodes.json](../data/nodes.json) — 50 nodes.
- [edges.json](../data/edges.json) — 54 edges.
- [fertility-knowledge-graph.json](../fertility-knowledge-graph.json) — metadata, nodes, edges, and LG001.

The standalone node and edge arrays exactly match the corresponding arrays in the complete graph. The existing [graph.schema.json](../data/graph.schema.json) was not changed.

## JSON Schema validation

The complete graph was validated against the existing JSON Schema Draft 2020-12 using `jsonschema` 4.26.0 with format checking enabled.

- **Result:** passed; no schema errors.
- The schema rejected no unsupported properties.
- No edge-level `logical_group` property is present.
- Schema validation establishes structural conformance; it does not establish clinical validity or enforce project-level graph-size limits.

## Structural and semantic-reference checks

All 18 final automated checks passed:

- Exactly 50 unique node IDs and 54 unique edge IDs.
- Every edge source and target resolves to a node.
- No duplicate directed source/target/type triples.
- The three JSON files are mutually consistent.
- Exactly one logical group exists: LG001, targeting `PCOS`, using `OR`, with members E014 and E015.
- All group member and target references resolve; no group-reference cycles exist.
- The approved node IDs, names, types, and definitions match the node inventory.
- The approved edge IDs, directions, types, and serialized descriptions match the edge inventory.
- All seven vignette coverage rows and all six focus-area concept lists resolve to graph IDs.

The project-level count rules are satisfied independently of the schema: at most 50 nodes and 25–54 meaningful, evidence-supported edges.

## Evidence and provenance checks

The graph contains **69 evidence objects**: 68 on edges and one independent LG001 group reference. All were checked for required fields (`source_id`, `document`, `year`, `source_version`, `locator`, `passage_summary`, and `status`), a resolvable source ID, and matching title/year/version metadata in [sources.json](../data/sources.json). Each referenced registry source is approved and available locally; each serialized evidence status is `VERIFIED`. The locators are populated with page-, section-, recommendation-, or table-style references.

These are distinct states: registry approval identifies permitted material, local availability identifies the source file, and `VERIFIED` identifies a passage-level review recorded in the approved inventory. The status does **not** claim that any full source document was exhaustively reviewed. This validation checked serialized metadata and references; it did not repeat the underlying clinical review of all PDF passages.

The two explicitly mapped symptom-input conditions are preserved:

- E052: `dysmenorrhea` is `present`.
- E053: `deep_dyspareunia` is `present`.

Other approved qualifications remain in edge descriptions where the inventory does not define an exact patient-data field and predicate. No conditions were added to LG001. These descriptions do not implement a reasoning engine.

## Vignette coverage reference checks

The approved vignette edge and node references resolve for V1–V7. This is a coverage-reference check, not a test of diagnostic outcomes.

| Vignette | Represented scope | Remaining limitation recorded in the inventory |
|---|---|---|
| V1 | Menstrual/ovulatory findings, PCOS features, androgen and PCOM assessment, alternative endocrine assessment, and semen investigation. | Alternative aetiologies remain unexcluded; LG002 is not retained as a complete diagnostic rule. |
| V2 | Energy/weight context, FHA-related mechanisms, hormonal findings, thyroid/prolactin assessment, pregnancy as patient input, and the scoped HPA/GnRH relationship. | Pregnancy remains patient data; FHA is not represented as a complete diagnostic group, and organic causes remain open. |
| V3 | Prolactin finding/measurement, galactorrhea, and possible thyroid, medication, renal, and pituitary considerations. | Exact result and sampling conditions are unknown; no cause is established and other investigation is incomplete. |
| V4 | Ovarian-reserve assessment, ovarian function, POI concepts, and partner assessment. | The vignette does not confirm the specified FSH threshold or POI menstrual criterion; the partner is untested. |
| V5 | Chlamydia/ectopic histories as patient inputs, tubal-factor concepts, patency assessment, ovulation, and semen result. | Patency is unassessed; history alone does not establish obstruction. |
| V6 | Menstrual/ovulatory assessment, tubal patency, uterine structural finding, pelvic ultrasound, and semen analysis. | The fibroid's causal contribution remains undetermined; other infertility factors are not excluded. |
| V7 | Dysmenorrhea and deep dyspareunia as findings, symptom-level endometriosis consideration, and relevant investigation domains. | Symptoms do not confirm endometriosis; imaging and partner testing are unreported, and negative imaging would not exclude all disease. |

## Hormonal and focus-area coverage

All six focus-area concept lists in the approved node inventory resolve to graph nodes: hypothalamus, pituitary, thyroid, adrenal/HPA axis, ovary, and weight/energy. The coverage is intentionally limited to the relationships documented in the approved inventory; it does not imply a general adrenal-androgen or HPA-axis physiology model.

## Limitations

- No clinical reasoning engine or diagnosis/recommendation behavior was implemented or tested.
- Vignette checks confirm documented concept/reference coverage only; they do not prove that the graph reaches clinically correct conclusions.
- Passage-level `VERIFIED` statuses are inherited from the approved inventories and are not an assertion of exhaustive source review.
- The existing JSON Schema validates structure but does not itself enforce the node/edge count constraints.

## Version 2.2.0 update (2026-12-23)

Statements above describe version 2.0.0. Version 2.2.0 contains the retained part of D-032 and all of D-033; version 2.1.0 was an uncommitted intermediate state.

- **Counts:** 52 nodes, 57 edges, one logical group and 76 evidence records (75 on edges, one on LG001), within the D-033 limits of 55 and 60.
- **Schema:** the graph passes the unchanged JSON Schema 2.0.0.
- **Integrity:** IDs are unique, all endpoints and evidence sources resolve, and `nodes.json` and `edges.json` match the complete graph.
- **Evidence:** the passages behind the new evidence records were read in the local PDFs. No external source was used.

These checks establish structure and traceability, not clinical validity.

## Version 3.0.0 update (2026-12-26)

Version 3.0.0 contains D-034. The statements above describe earlier versions.

- **Counts:** 54 nodes, 59 edges, two logical groups and 88 evidence records (85 on edges, three on groups), within the D-033 limits of 55 and 60. The assignment's maximum of 50 edges is not met.
- **Schema:** the graph passes the unchanged JSON Schema 2.0.0.
- **Integrity:** IDs are unique, all endpoints, group members and evidence sources resolve, no two edges connect the same pair of nodes, no node is isolated, and `nodes.json` and `edges.json` match the complete graph.
- **Removed IDs:** no edge, node, mapping, eligibility policy or investigation mapping refers to a removed ID.
- **Conditions:** 22 edges have conditions. Each condition field has exactly one input mapping, and each accepted value is in the vocabulary.
- **Evidence:** the passages behind the new and changed records were read in the local PDFs. No external source was used.

The checks were run once with a temporary script outside the repository. At that time the application could not start with this version. Since TASK-058 it requires it and checks it at every start. These checks establish structure and traceability, not clinical validity.
