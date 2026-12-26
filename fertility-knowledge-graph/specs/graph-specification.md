# Fertility Knowledge Graph Specification

**Project:** Fertility Knowledge Graph  
**Version:** 0.1.0  
**Status:** Finalized graph specification
**Size constraints:** Maximum 55 nodes; 25–60 meaningful, evidence-supported typed edges; no fixed node-count target

## 1. Purpose

The purpose of the fertility knowledge graph is to represent a small, evidence-based network of reproductive anatomy, physiological mechanisms, clinical findings, investigations, conditions and diagnoses.

The graph is a structured evidence resource intended to support future clinical reasoning. This specification defines the knowledge and logical relationships the data must represent; it does not specify or implement a reasoning engine or application.

The graph must support the seven approved patient vignettes without introducing unsupported clinical assumptions.

It is not intended to be a complete representation of reproductive medicine.

## 2. Primary objectives

The graph must:

1. Represent the clinically relevant concepts required by the seven vignettes.
2. Connect those concepts through typed and evidence-supported relationships.
3. Preserve the distinction between physiology, clinical association, diagnostic evidence and diagnostic criteria.
4. Support multi-factor reasoning rather than relying on a single symptom or test.
5. Preserve missing and uncertain information.
6. Allow every edge and clinical criteria-combination rule to be traced back to an examined passage in an approved source.
7. Remain small and understandable enough to be reviewed and maintained manually.

## 3. Scope

### 3.1. Included clinical domains

The initial graph must cover the following domains.

**A. Reproductive hormonal regulation**

- Hypothalamus.
- Pituitary gland.
- Relevant hypothalamic-pituitary signalling.
- GnRH, LH and FSH where supported.
- Ovarian function and relevant reproductive hormones.
- Ovulation and menstrual function.

**B. Endocrine and metabolic contributors**

- Thyroid function and thyroid-related ovulatory dysfunction.
- Prolactin and hyperprolactinemia.
- Adrenal-related androgen excess and relevant differential diagnoses.
- Energy availability and its relationship to reproductive function.
- Stress/HPA-axis relationships where supported by the approved FHA source.

The adrenal scope is intentionally limited to the relationships supported by the approved source packet. The graph must not become a general adrenal disease knowledge base.

**C. Female reproductive conditions**

- PCOS.
- FHA.
- POI.
- Diminished ovarian reserve as a concept distinct from POI.
- Hyperprolactinemia.
- Endometriosis.

**D. Female reproductive anatomy and structural factors**

- Ovaries.
- Uterine cavity.
- Relevant uterine abnormalities, including fibroids.
- Fallopian tubes.
- Tubal patency and tubal disease.
- Relevant pelvic/peritoneal factors and adhesions.

**E. Male reproductive factors**

- Semen analysis.
- Relevant semen parameters and abnormal findings.
- Male-factor infertility.
- Additional male assessment where indicated.

**F. Diagnostic assessment**

- Menstrual history and ovulatory status.
- Relevant hormonal tests.
- Ovarian reserve assessment.
- Ultrasound findings.
- Tubal patency investigations.
- Uterine cavity assessment.
- Semen analysis.
- Diagnostic criteria and required exclusions.

**G. Unexplained infertility**

- A distinct diagnosis concept.
- The required evaluation domains.
- The distinction between a completed negative evaluation and an incomplete evaluation.

### 3.2. Excluded scope

Unless explicitly approved in a future specification, the graph will not attempt to represent:

- Every known cause of male or female infertility.
- Complete reproductive endocrinology.
- Every possible genetic or congenital condition.
- Complete treatment guidelines and medication protocols.
- Detailed IVF, IUI or assisted reproduction treatment selection.
- Pregnancy management.
- General internal medicine outside the relevance of the approved fertility source packet.
- Clinical probabilities or predictive scores that are not explicitly supported by the approved sources.

## 4. Graph design principles

### 4.1. Small, focused concept set

The graph should include only concepts that are necessary to represent a relevant clinical mechanism, finding, investigation, relationship or diagnosis.

A node must not be added simply because it is mentioned in a source.

The graph may contain no more than 55 nodes. There is no fixed target node count; the maximum is a limit, not a quota. The approved content has 54 nodes and 59 edges (D-034). The edge count exceeds the assignment's 25–50 by nine; D-034 gives the reasons. Prefer the smallest concept set that adequately represents the required scope and all seven vignettes.

### 4.2. Node-first construction

All candidate nodes must be proposed, reviewed and approved before dependent edges are created.

An edge must never introduce a concept that does not already have an approved node.

If an edge requires a missing concept, the graph specification and node inventory must be reviewed first.

### 4.3. Meaningful relationships

Every edge must express one clear, meaningful relationship.

The graph must distinguish:

- Physiological relationships.
- Clinical associations.
- Diagnostic criteria or patterns.
- Investigation-to-finding relationships.
- Evidence that supports or weakens a diagnostic possibility.
- Required exclusions or dependencies.

These categories must not be collapsed into a generic `related_to` relationship.

Exact node and edge type names and the canonical JSON representation are defined in `graph-schema.md` and `../data/graph.schema.json`.

### 4.4. Direction and causality

An edge's direction must reflect the relationship supported by the source.

An association must not be represented as a causal physiological mechanism.

A diagnostic relationship must not be represented as proof of a diagnosis.

The graph must not introduce inverse relationships automatically unless the source supports them.

### 4.5. No unsupported concepts

The graph must not contain clinical claims based only on:

- General AI knowledge.
- Assumptions about physiology.
- Unverified search snippets.
- Patient vignette details.
- Relationships inferred from two nodes merely being connected.
- An external source not present in the approved registry.

## 5. Clinical evidence requirements

Every clinical edge must contain verified evidence from at least one approved source. Every logical group that encodes a clinical criteria-combination rule must have evidence supporting that combination. An edge's evidence supports that edge's relationship; group evidence supports the rule combining its members and must not merely duplicate member-edge evidence.

The evidence must support:

1. The existence of the relationship.
2. Its direction.
3. Its relationship type.
4. Any diagnostic condition, threshold or limitation encoded in the edge.

An edge cannot be approved merely because the two endpoint concepts are individually supported by a source.

Each edge and clinical logical-group rule must have a verified evidence record following `source-policy.md`.

The graph must preserve the distinction between:

- Established physiological mechanism.
- Clinical association.
- Diagnostic criterion.
- Diagnostic investigation.
- Differential diagnosis or exclusion.

If the source does not support a proposed relationship, the edge must not be included.

## 6. Requirements for diagnostic reasoning

The graph must support reasoning across multiple pieces of evidence.

A diagnosis may require:

- Multiple findings.
- A combination of criteria.
- A particular test result.
- Exclusion of alternative causes.
- Completion of relevant investigations.

The graph must represent source-supported conditions on edges and source-supported combinations in top-level logical groups. A logical group references edge or logical-group IDs; no edge carries a logical-group property. Group operators describe the documented combination, not a generic inference policy.

The graph format does not define how software evaluates, ranks, or reports diagnostic possibilities. Those execution details belong in a future reasoning-engine specification and must not alter or weaken the evidence represented in the graph.

## 7. Required vignette coverage

The graph must be able to represent all seven vignettes.

| Vignette | Required graph coverage                                                                           | Expected reasoning behaviour                                                                          |
| -------- | ------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------- |
| 1        | Ovulatory dysfunction, hyperandrogenism, PCOM, PCOS and its differential                          | Recognize a PCOS-compatible pattern while preserving the need to consider alternative causes.         |
| 2        | Amenorrhea, exercise, energy availability, hypothalamic-pituitary function, LH, FSH and estradiol | Recognize a pattern compatible with FHA without diagnosing it from BMI or exercise alone.             |
| 3        | Prolactin, galactorrhea, menstrual dysfunction, pituitary and thyroid-related differential        | Recognize possible hyperprolactinemia and avoid automatically assigning prolactinoma.                 |
| 4        | AMH, AFC, FSH, ovarian reserve, age and POI                                                       | Distinguish ovarian reserve findings from a confirmed POI diagnosis.                                  |
| 5        | Chlamydia history, previous ectopic pregnancy, tubal/peritoneal factors and ovulation             | Recognize relevant tubal risk history without assuming obstruction.                                   |
| 6        | Uterine cavity, fibroid, ovulation and tubal patency                                              | Represent the structural finding without automatically claiming it caused infertility.                |
| 7        | Dysmenorrhea, deep dyspareunia, endometriosis, ovarian reserve and tubal patency                  | Recognize possible endometriosis while preserving uncertainty and the missing male-factor assessment. |

### 7.1. Incomplete patient information

The graph must be structured so that future consumers can preserve missing information; the graph itself does not store patient cases.

Examples:

- An untested partner does not have a normal semen analysis.
- A missing prolactin result is unknown, not normal.
- An unreported tubal investigation cannot be treated as evidence of patent tubes.
- A missing test does not satisfy a diagnostic exclusion.

The graph specification does not force a diagnosis simply because a vignette was written around a particular clinical theme.

### 7.2. Expected output

The graph must contain enough distinctions to allow a future consumer to represent outcomes such as:

- Supported by available findings.
- Possible or suspected.
- Not supported by the available evidence.
- Insufficient information.
- Cannot assess because a required investigation is missing.

The graph specification does not define the evaluation algorithm or output format. It is acceptable for a vignette to remain unresolved.

## 8. Graph size and complexity

The graph size constraints are:

| Element    | Requirement |
| ---------- | ----------- |
| Nodes      | Maximum 55; no fixed target |
| Edges      | 25–60 meaningful, evidence-supported relationships |
| Edge types | A small, explicitly defined set |
| Evidence   | Required for every edge and every clinical criteria-combination rule |
| Vignettes  | 7 |

The graph must not be expanded just to reach the 55-node maximum or 60-edge upper bound. There is no requirement to reach the edge maximum. If fewer than 25 non-redundant, supported edges can be established, report the shortfall rather than inventing relationships.

A node or edge should be included only when it adds meaningful reasoning capability.

If the graph cannot represent a vignette within the node maximum and edge range, first review whether existing concepts can be reused or whether a modelling decision is unnecessarily granular.

Do not remove a clinically necessary concept or relationship solely to satisfy a numerical target. If required coverage cannot be preserved within the limits, report the conflict for review.

## 9. Validation requirements

The completed graph must pass structural checks defined by `../data/graph.schema.json`, cross-reference checks defined in `graph-schema.md`, and evidence and clinical review defined by `source-policy.md` and `clinical-constraints.md`.

### 9.1. Structural validation

- Every node has a unique identifier.
- Every edge has a unique identifier.
- Every edge references existing source and target nodes.
- Every top-level logical group references existing target nodes, edges, and groups.
- Logical-group references are acyclic; all referenced member edges and nested groups have the same target node as their containing group.
- No edge contains a logical-group property; logical groups exist only in the top-level `logical_groups` array.
- No duplicate edges express the same relationship without a documented reason.
- All node, edge, condition, logical-group, and evidence fields conform to the canonical JSON Schema.
- All required fields are present.
- All node IDs, edge IDs, and logical-group IDs are unique within their respective collections.

### 9.2. Evidence validation

- Every clinical edge has at least one evidence record.
- Every logical group encoding a clinical combination rule has evidence supporting that combination.
- Every cited source belongs to the approved registry.
- Every evidence passage has been examined.
- The passage supports the complete relationship and direction, or the complete logical rule and its conditions.
- Evidence status is `VERIFIED` before an edge or logical-group rule can be approved.
- Unsupported or conflicting relationships are not silently included.

### 9.3. Clinical validation

- Findings are not confused with diagnoses.
- Associations are not confused with causes.
- Diagnostic combinations and exclusions are preserved.
- Unknown information is not interpreted as normal.
- Ovarian reserve and POI remain distinct.
- PCOM alone cannot produce a PCOS diagnosis.
- Symptoms alone cannot produce an endometriosis diagnosis.
- An incomplete evaluation cannot produce unexplained infertility.

### 9.4. Vignette validation

Each of the seven vignettes must be used as a test case.

Validation must confirm that:

- All reported findings can be represented.
- Missing information remains missing.
- Relevant graph relationships can be traversed.
- Diagnostic criteria are not bypassed.
- The graph preserves the criteria and unknown information needed for a future consumer to avoid a forced conclusion; outcome generation is outside this specification.
- No diagnosis is forced by the vignette's intended theme.

## 10. Deliverables

The graph project should produce:

1. `graph.json` — the approved knowledge graph.
2. `source-policy.md` — approved source registry and evidence requirements.
3. `clinical-constraints.md` — clinical modelling and interpretation constraints.
4. `graph-specification.md` — this document.
5. `graph-schema.md` — exact JSON structure for nodes, edges and evidence.
6. `../data/graph.schema.json` — machine-readable JSON Schema for structural validation.
7. `node-inventory.md` — the reviewed and approved node inventory, completed before edge specification.
8. `vignettes.md` — the seven test cases and expected graph-coverage boundaries.
9. `decisions.md` — approved modelling decisions and their rationale.
10. `reports/graph-validation.md` — a validation report recording structural, reference-integrity, evidence, clinical, and seven-vignette validation results, including failures and unresolved limitations.

## 11. Dependencies and authority

The documents have distinct responsibilities:

| Document                  | Responsibility                                         |
| ------------------------- | ------------------------------------------------------ |
| `AGENTS.md`               | Instructions and working rules for the local AI agent. |
| `source-policy.md`        | Approved sources and evidence verification.            |
| `clinical-constraints.md` | Clinical interpretation and modelling constraints.     |
| `graph-specification.md`  | What the graph must represent and accomplish.          |
| `graph-schema.md`         | Exact node, edge and evidence data structures.         |
| `../data/graph.schema.json`       | Machine-readable structural validation for `graph.json`. |
| `node-inventory.md`       | Node candidates and their approved inventory status; it is not graph data or clinical evidence. |
| `vignettes.md`            | Test-case inputs and expected reasoning boundaries.    |
| `decisions.md`            | Record of explicit project decisions.                  |

When a conflict occurs, the AI must stop and report it rather than silently changing an approved requirement.

JSON Schema validation covers document shape, field types, required properties, enumerated values, and local constraints. Identifier uniqueness across collections, reference resolution, group acyclicity, target consistency, passage verification, and clinical meaning require additional checks and review; they are not claimed to be enforced by JSON Schema alone.

The completed validation report belongs at `reports/graph-validation.md`. It must identify the graph and schema versions and record pass/fail/not-run results for JSON Schema validation, cross-reference and logical-group integrity, evidence verification, clinical review, and each of the seven vignette checks. It must list failures, limitations, and unresolved evidence gaps rather than reporting only an overall pass.

## 12. Final acceptance principle

The graph is complete when it can represent the required clinical concepts, express the approved relationships, preserve uncertainty and pass the structural, evidence and vignette validation checks.

The objective is not to build the largest possible graph.

The objective is to build the smallest graph that can support the required reasoning without losing clinically important distinctions or introducing unsupported claims.
