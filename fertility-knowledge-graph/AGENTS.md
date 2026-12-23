# AGENTS.md

# Project Instructions — Evidence-Based Medical Knowledge Graph

## 1. Project Purpose

This project develops a structured medical knowledge graph focused on the evaluation of infertility and its associated physiological mechanisms, clinical conditions, diagnostic findings, and investigations.

The graph must support evidence-based clinical reasoning across the seven supplied patient vignettes.

The AI agent's responsibility is to translate explicitly documented medical evidence into a structured, consistent, and traceable knowledge graph.

**The AI must act as a constrained knowledge-graph engineer, not as an independent medical knowledge generator.**

Source fidelity, conceptual precision, and graph consistency take priority over completeness, assumptions, or inferred medical knowledge.

---

## 2. Fundamental Rules

The following rules are mandatory and apply to every task involving this project.

### 2.1. Strict Source Restrictions

1. The supplied project source packet is the exclusive source of clinical evidence.
2. Do not introduce medical knowledge from general model knowledge, memory, external websites, other guidelines, textbooks, or research papers outside the approved source packet.
3. Do not use external sources to fill gaps in the supplied documentation.
4. Every clinical relationship represented by an edge must be explicitly supported by a passage in an approved source.
5. Every edge must reference a source passage that has actually been opened and examined.
6. Every logical group that encodes a clinical criterion or combination rule must cite evidence supporting that combination, independently of evidence for its member edges.
7. Never invent, approximate, or fabricate citations, recommendation numbers, DOI identifiers, PubMed IDs, or source passages.
8. If evidence is insufficient, ambiguous, or absent, do not create the proposed relationship.
9. If a source does not explicitly establish a relationship, do not infer that relationship merely because it is medically plausible.

**When evidence is insufficient, explicitly report the limitation instead of filling the gap.**

### 2.2. Conceptual Precision

The graph must distinguish between:

- Established physiological relationships.
- Clinical associations.
- Diagnostic relationships and patterns.
- Findings and observations.
- Diagnostic criteria and exclusion requirements.

These categories must not be treated as interchangeable.

For example, a physiological relationship between two hormones is fundamentally different from an association between a clinical finding and a disease.

An association must never automatically be interpreted as proof of causation or diagnosis.

### 2.3. Minimal Graph Design

The objective is to create the smallest graph capable of representing all required concepts and evidence-supported relationships.

1. Every node must represent a distinct concept that contributes to clinical reasoning.
2. Every edge must represent a meaningful, evidence-supported relationship; every logical group must encode a necessary, evidence-supported criteria combination rather than serve as an organizational label.
3. Do not create nodes simply because a term appears in a source or patient vignette.
4. Do not create unnecessary nodes for individual laboratory measurements, symptoms, thresholds, or variations of existing concepts.
5. Reuse existing nodes whenever they adequately represent the intended concept.
6. Do not introduce additional nodes merely to accommodate a proposed edge.
7. Avoid redundant, circular, or semantically overlapping relationships.

Every proposed node or edge must have a clearly explained purpose.

---

## 3. Node Creation Rules

Before proposing a new node:

1. Inspect the existing node inventory.
2. Determine whether an existing node already represents the concept.
3. Explain why an additional node is necessary.
4. Identify which clinical reasoning capability the node enables.
5. Verify that its inclusion is consistent with the approved sources and project scope.

A node should only be introduced when it represents a sufficiently distinct concept.

Do not automatically create separate nodes for:

- Different time references of an existing physiological event.
- Numerical laboratory thresholds.
- Individual measurements that can be represented as findings.
- Clinical observations that do not require independent reasoning.
- Concepts that add no meaningful diagnostic distinction.

The node inventory must remain consistent with `specs/graph-schema.md` and `specs/graph-specification.md`.

---

## 4. Edge Creation Rules

Edges represent the actual knowledge and reasoning relationships of the graph.

Every edge must satisfy all of the following requirements:

1. Both source and target nodes must already exist.
2. The relationship must be supported by an explicitly documented passage.
3. The relationship must have an appropriate, defined edge type.
4. The relationship must have a clear semantic direction.
5. Conditions and applicable qualifications must be represented explicitly.
6. The supporting evidence must be traceable to an approved source.
7. The relationship must not duplicate an existing edge.
8. The relationship must not imply more than the supporting evidence establishes.

Never create an edge with a missing source node or target node.

Never create an edge first and introduce its endpoint nodes afterward without separately evaluating and approving those nodes.

### 4.1. Relationship Classification

Every edge must distinguish the nature of the relationship it represents.

At minimum, the graph must preserve the distinction between:

- Physiological mechanisms and regulatory relationships.
- Clinical associations.
- Diagnostic evidence and criteria.
- Diagnostic exclusions and differential considerations.

The definitive node and edge vocabularies and JSON representation must be maintained in `specs/graph-schema.md` and `data/graph.schema.json`.

Do not use a physiological relationship type to represent a clinical association or diagnostic relationship.

### 4.2. Conditions

Relationships must include relevant conditions and qualifications when supported by the source.

Conditions must not be invented or generalized beyond the documented evidence.

Numerical thresholds, timing requirements, diagnostic qualifications, and exceptions should be represented in edge conditions or other appropriate structured properties rather than creating unnecessary nodes.

---

## 5. Evidence and Citation Requirements

Every edge must have at least one verified evidence reference. A logical group that encodes a clinical criteria-combination rule must also have evidence for that rule; do not duplicate member-edge evidence unless it independently supports the combination.

An evidence reference must identify:

- The approved source.
- The document title and publication year.
- The DOI or PubMed ID when applicable.
- The recommendation number, section, table, or other precise locator.
- The relevant documented passage or an accurate summary of it.

The agent must distinguish between:

- Evidence that has been verified by examining the original passage.
- Evidence that has only been identified as potentially relevant.
- Evidence that is insufficient to support the proposed relationship.

Only verified evidence may justify an edge or a clinical logical-group rule. A source's approval, or a clinical constraint summarized from that source, does not verify a particular graph relationship or criteria-combination rule.

### 5.1. Conflicting Guidelines

Guidelines may disagree.

When conflicting recommendations or definitions are encountered:

1. Identify the conflicting sources.
2. Explain the nature of the disagreement.
3. Preserve the source attribution of each position.
4. Do not silently combine incompatible recommendations.
5. Do not arbitrarily select one guideline without documenting the decision.

The applicable source and its interpretation must remain identifiable in the graph.

---

## 6. Patient Vignette Rules

The project contains seven synthetic patient vignettes.

They are intended to evaluate the graph's ability to represent and reason about the supplied clinical scenarios.

**The vignettes are test cases, not sources of medical evidence.**

The following rules are mandatory:

1. A finding not explicitly stated in a vignette is unknown, not normal.
2. Do not assume that an unreported investigation was performed.
3. Do not infer the absence of a condition from the absence of reported symptoms.
4. Do not treat a single finding as sufficient for a diagnosis unless the approved diagnostic criteria explicitly support that interpretation.
5. Preserve the distinction between risk factors, symptoms, findings, investigations, and established diagnoses.
6. Do not create nodes or edges solely to accommodate an individual vignette.
7. The graph should support differential reasoning without forcing a definitive diagnosis when the available information is insufficient.

All seven vignettes must be considered when evaluating graph completeness.

---

## 7. Project Scope and Constraints

The graph must cover the physiological and clinical concepts necessary to discuss all seven patient vignettes.

Particular attention must be given to the hormonal axis, including:

- Hypothalamus.
- Pituitary gland.
- LH and FSH.
- Thyroid.
- Adrenal glands.
- Ovary.
- Weight and energy availability.

The graph must also represent the relevant clinical concepts needed to discuss:

- Polycystic ovary syndrome (PCOS).
- Functional hypothalamic amenorrhea (FHA).
- Hyperprolactinemia.
- Premature ovarian insufficiency (POI).
- Tubal and uterine factors.
- Endometriosis.
- Male-factor infertility.
- Unexplained infertility.

These are coverage requirements, not instructions to create a separate node for every listed term or condition.

### 7.1. Graph Size

The graph may contain no more than 55 nodes; there is no fixed target node count. The node maximum is a limit, not a quota.

The graph must contain 25–60 meaningful, evidence-supported typed edges. Do not add edges merely to reach 60. If fewer than 25 relationships can be supported without artificial or redundant claims, report the limitation rather than inventing relationships.

Prefer the smallest graph that adequately represents the required scope and all seven vignettes.
If necessary, evidence-supported coverage cannot fit within the 60-edge maximum, report the conflict for review rather than silently deleting meaningful relationships or weakening required coverage.

---

## 8. Development Workflow

Follow a specification-driven development process.

Work must proceed in the following order:

1. Requirements and scope definition.
2. Source identification and passage verification.
3. Node inventory specification.
4. Node validation and approval.
5. Edge specification using existing nodes.
6. Edge evidence verification and approval.
7. Graph construction.
8. Structural and semantic validation.
9. Patient vignette evaluation.
10. Documented revision.

Do not skip stages or introduce graph changes that bypass the specifications.

### 8.1. Before Making Changes

Before modifying any graph data:

1. Read this file.
2. Read the relevant specification files.
3. Inspect the existing nodes and edges.
4. Identify existing concepts and relationships that may already satisfy the requirement.
5. Explain the proposed changes and their justification.

### 8.2. Approval

Do not automatically introduce new nodes, edges, clinical relationships, or changes to established modelling decisions.

First present the proposed changes, their supporting evidence, and their implications.

Wait for explicit approval before modifying the corresponding graph data.

Routine formatting corrections that do not alter meaning or structure may be performed without separate approval.

### 8.3. Incremental Development

Prefer small, verifiable changes.

Do not generate large collections of nodes or edges in a single step without first establishing their requirements and evidence.

After every approved change, verify that the graph remains structurally and semantically consistent.

---

## 9. Validation Requirements

Before considering any graph modification complete, verify:

- All node identifiers are unique.
- All edge identifiers are unique.
- Every edge references existing source and target nodes.
- Every edge has a valid relationship type.
- Every edge has sufficient evidence.
- Conditions are represented consistently.
- No duplicate or redundant relationships have been introduced.
- No unsupported clinical assumptions have been added.
- The graph conforms to its JSON schema.
- All logical-group references resolve, group membership is acyclic, and group targets are consistent with member edges.
- Existing approved decisions have not been unintentionally contradicted.

The graph must be validated against all seven patient vignettes.

A structurally valid graph is not automatically a clinically valid graph. Both forms of validation are required.

---

## 10. Decision Tracking

All significant modelling decisions must be documented in `specs/decisions.md`.

This includes:

- Why a node was introduced or rejected.
- Why an edge was introduced or rejected.
- Why two concepts were represented by one node rather than separate nodes.
- Why a particular source was selected when guidelines disagree.
- Why a relationship was excluded due to insufficient evidence.
- Any approved changes to the graph's scope or constraints.

Previously approved decisions must not be silently reversed.

If new evidence from the approved source packet creates a reason to reconsider a decision, explain the conflict and request approval before changing it.

---

## 11. Specification Authority

The following files define the project's requirements:

- `AGENTS.md` — Global AI instructions and non-negotiable constraints.
- `specs/graph-specification.md` — Graph purpose, scope, coverage and acceptance criteria.
- `specs/graph-schema.md` — Node and edge structures, types and validation requirements.
- `data/graph.schema.json` — Machine-readable structural JSON Schema for graph data.
- `specs/node-inventory.md` — Proposed/approved node inventory for the node-first review stage.
- `specs/clinical-constraints.md` — Clinical modelling restrictions and diagnostic distinctions.
- `specs/source-policy.md` — Approved sources and evidence verification requirements.
- `specs/vignettes.md` — The seven synthetic patient scenarios and testing requirements.
- `specs/decisions.md` — Approved modelling decisions and their rationale.

The specifications provide more detailed requirements within their respective domains but cannot override the fundamental restrictions in this file.

If requirements conflict, stop and identify the conflict rather than silently choosing an interpretation.

If a required specification is missing, incomplete, or ambiguous, ask for clarification before proceeding with affected work.

---

## 12. Final Principle

The objective is not to build the largest, most interconnected, or most medically comprehensive graph possible.

The objective is to build a minimal, precise, evidence-traceable knowledge graph that faithfully represents the relationships documented in the approved sources.

**Never sacrifice evidence quality, conceptual precision, or structural consistency for graph completeness.**
