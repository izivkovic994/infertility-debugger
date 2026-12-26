# Fertility Knowledge Graph — Project Decisions

**Project:** Fertility Knowledge Graph  
**Version:** 0.1.0  
**Status:** Finalized decision register
**Purpose:** Record approved decisions, their rationale and unresolved design questions.

## 1. Purpose

This document records the decisions governing the design and specification of the fertility knowledge graph.

It exists to ensure that the local AI coding agent:

- Respects decisions already made.
- Does not independently reverse approved modelling choices.
- Does not introduce unnecessary complexity.
- Does not invent clinical requirements.
- Requests approval when a decision is unresolved.
- Maintains consistency across the specification documents.

This file is a decision record, not an additional source of clinical evidence.

## 2. Decision statuses

Every decision must have one of the following statuses:

| Status       | Meaning                                                     |
| ------------ | ----------------------------------------------------------- |
| `APPROVED`   | Explicitly agreed and must be followed.                     |
| `PROPOSED`   | Suggested design that has not yet been explicitly approved. |
| `SUPERSEDED` | Replaced by a later approved decision.                      |
| `REJECTED`   | Explicitly considered and not accepted.                     |

The agent must not treat `PROPOSED` decisions as approved requirements.

A change to an approved decision requires explicit user approval and a corresponding update to this document.

## 3. Project structure and workflow decisions

### D-001 — Specification-first development

**Status:** APPROVED

The project will use a specification-first workflow.

Specifications and instructions must be completed and reviewed before the local coding agent begins implementing the knowledge graph.

The current specification phase is not graph construction.

The assistant's role in this phase is to help prepare, review and maintain the specifications. The user will use the resulting specification package with an agentic coding tool for implementation.

### D-002 — Root agent instructions

**Status:** APPROVED

The project must have an `AGENTS.md` file at its root.

It is the main instruction document for the local AI agent and governs its workflow, evidence restrictions, approval requirements and project boundaries.

The current `AGENTS.md` has been finalized.

### D-003 — Project folder organization

**Status:** APPROVED

The agreed initial structure is:

```text
fertility-knowledge-graph/
│
├── AGENTS.md
│
├── specs/
│   ├── source-policy.md
│   ├── clinical-constraints.md
│   ├── graph-specification.md
│   ├── graph-schema.md
│   ├── graph.schema.json
│   ├── node-inventory.md
│   ├── vignettes.md
│   └── decisions.md
│
├── data/
│   └── (generated graph and related data artifacts)
│
└── reports/
    └── graph-validation.md
```

The `specs/` directory contains the requirements, constraints and project decisions.

The `data/` directory is reserved for the graph and related data artifacts produced during the later implementation phase. `reports/graph-validation.md` is reserved for the completed graph's validation report; it is not graph data.

The local agent must not confuse specification documents with generated graph data.

### D-004 — Explicit approval before clinical or graph changes

**Status:** APPROVED

The agent may inspect sources, analyze requirements, identify gaps and propose changes.

It must not independently add, remove or change approved clinical concepts, relationships or evidence.

Explicit user approval is required before adding or modifying clinical graph content.

Routine formatting, validation and non-clinical maintenance may be performed without approval, provided they do not change approved meaning.

### D-005 — Node-first graph construction

**Status:** APPROVED

During the future implementation phase, the agent must establish and obtain approval for the candidate node inventory before proposing dependent edges.

An edge cannot reference a concept that does not have an approved node.

If an additional node is required to represent a proposed relationship, the agent must propose the node first and wait for approval.

The agent must not create edges first and add endpoint nodes afterwards to make those edges valid.

This is a workflow requirement for the future coding agent, not a task for the current specification phase.

## 4. Scope and source decisions

### D-006 — Closed clinical source registry

**Status:** APPROVED

The initial graph must use only the eleven approved sources listed in `source-policy.md`.

The approved registry is:

- SRC-001 — WHO Infertility Guideline (2025).
- SRC-002 — NICE NG257 (2026).
- SRC-003 — ASRM Fertility Evaluation of Infertile Women (2026).
- SRC-004 — AUA/ASRM Diagnosis and Treatment of Infertility in Men (2020, amended 2024).
- SRC-005 — WHO Laboratory Manual for Examination and Processing of Human Semen, sixth edition (2021).
- SRC-006 — ESHRE Unexplained Infertility (2023).
- SRC-007 — International Evidence-Based Guideline for PCOS (2023).
- SRC-008 — ESHRE Endometriosis Guideline (2022).
- SRC-009 — ESHRE Premature Ovarian Insufficiency Guideline (2024).
- SRC-010 — Endocrine Society Functional Hypothalamic Amenorrhea Guideline (2017).
- SRC-011 — Endocrine Society Hyperprolactinemia Guideline (2011).

No additional clinical source may be added without explicit approval.

### D-007 — Passage-level evidence verification

**Status:** APPROVED

Every clinical edge must have verified evidence supporting the complete relationship, its direction and any encoded conditions. Every logical group that encodes a clinical criteria-combination rule must have evidence supporting that combination, not merely duplicate evidence for member edges.

An abstract, search result, general AI knowledge or unverified statement is insufficient.

Only evidence marked `VERIFIED` in accordance with `source-policy.md` may support an approved clinical edge or logical-group rule.

An approved source registry entry only authorizes the source for possible use. A clinical constraint summarizes a modelling boundary and does not automatically verify any graph edge or group. Each edge and clinical combination rule requires its own passage-level verification.

### D-008 — Vignettes are test cases, not evidence

**Status:** APPROVED

The seven patient vignettes are used to evaluate graph coverage and reasoning behaviour.

They must not be used as evidence for clinical relationships or diagnostic criteria.

No clinical edge may be justified solely because a relationship appears relevant to one of the vignettes.

### D-009 — External ontology identifiers are optional

**Status:** APPROVED

HPO and MONDO identifiers may be used for optional concept mapping where useful and verified.

They are not mandatory for every node.

An ontology identifier does not constitute clinical evidence and cannot independently justify an edge.

### D-010 — SemMedDB is not an approved clinical source

**Status:** APPROVED

SemMedDB may be considered as an optional discovery aid.

It is not part of the approved clinical source registry and must not be used as independent justification for a graph relationship.

Any relationship discovered through it must still be verified against an approved source passage and approved through the project workflow.

## 5. Graph design decisions

### D-011 — JSON graph representation

**Status:** APPROVED

The graph will be represented as JSON.

This format is intended to support structured node and edge definitions, evidence metadata, validation and later integration with the application.

The graph data must remain separate from the Markdown specification documents.

The canonical structure is defined in `graph-schema.md` and validated structurally using `../data/graph.schema.json`.

### D-012 — Focused graph scope

**Status:** APPROVED

The graph is not intended to represent all reproductive medicine.

It must cover the clinical concepts and relationships needed for the seven approved vignettes and the specified hormonal and reproductive domains.

The graph must remain small, understandable and evidence-based.

### D-013 — Approximate graph size

**Status:** SUPERSEDED by D-029

Historical decision: the initial design used these targets:

- Approximately 34 nodes.
- Between 25 and 50 typed edges.

The approximate 34-node figure was preliminary and is not a current requirement.

### D-014 — Uncertainty must be preserved

**Status:** APPROVED

The graph's condition model and any future consumer must distinguish:

- Explicitly present information.
- Explicitly negative information.
- Missing or unknown information.

The graph does not store patient records. A missing patient-data field is unknown and must never be interpreted as false, absent, normal, or as satisfying a graph condition. Diagnostic output states and evaluation behavior belong to a future reasoning-engine specification.

## 6. Clinical modelling decisions

### D-015 — No separate recent ovulation node

**Status:** APPROVED

Do not create a separate `recent_ovulation` node.

Use the existing ovulation concept.

Relevant progesterone results, thresholds or timing conditions should be represented through appropriate findings and conditions, supported by approved sources.

### D-016 — No separate low body weight mechanism node

**Status:** APPROVED

Do not create a separate `low_body_weight` mechanism node.

Use `energy_imbalance` where representing the relevant FHA mechanism.

BMI and weight history should be represented as patient findings or contextual observations rather than being treated as a diagnosis or complete physiological mechanism.

### D-017 — PCOM is a finding, not a PCOS diagnosis

**Status:** APPROVED

Polycystic ovarian morphology (PCOM) must initially be represented as an imaging or clinical finding.

It must remain distinct from the diagnosis of PCOS.

PCOM alone must not establish PCOS.

### D-018 — No generic male partner node

**Status:** APPROVED

Do not create a generic `male_partner` node.

Represent relevant male reproductive concepts through findings, investigations, semen parameters and male-factor concepts.

### D-019 — Unexplained infertility is a diagnosis concept

**Status:** APPROVED

Include a dedicated `unexplained_infertility` diagnosis concept.

It must only be considered after the appropriate evaluation has been completed.

An incomplete evaluation or missing investigation cannot establish unexplained infertility.

### D-020 — Diminished ovarian reserve and POI remain distinct

**Status:** APPROVED

Diminished ovarian reserve and premature ovarian insufficiency must not be treated as interchangeable concepts.

The graph must distinguish ovarian reserve findings from a diagnosis of POI; future reasoning behavior is outside the graph specification.

Low AMH or AFC alone must not establish POI.

## 7. Application integration context

### D-021 — Graph is intended to support the application reasoning engine

**Status:** APPROVED

The graph is being specified for use by the fertility application's reasoning engine.

It must therefore preserve clinical meaning, relationship types, diagnostic requirements, evidence references and uncertainty.

The application uses an Angular/TypeScript frontend and Java/Spring Boot backend.

These application technologies provide context only. They do not constrain the graph JSON format and are not implementation tasks under the current graph specification. This document does not prescribe the internal implementation of the reasoning engine or how the graph will be loaded, stored or executed.

Those implementation details must be addressed during the coding phase and must not be invented as graph requirements.

## 8. Finalized schema and evidence decisions

### D-022 — Final controlled graph vocabularies

**Status:** APPROVED

The node types and edge types listed in `graph-schema.md` are the final controlled vocabularies for the current graph version. The same values are enforced by `../data/graph.schema.json`.

### D-023 — Top-level logical groups

**Status:** APPROVED

Logical groups exist only in the top-level `logical_groups` array. Groups reference edges or other groups using typed IDs in `members`; edges have no `logical_group` property. Groups may nest, but cycles are invalid, all members must resolve, and all member relationships must share the group's target node.

A group in this clinical graph represents a source-supported criteria-combination rule and requires evidence for that combination. Edge evidence remains specific to each member relationship; group evidence must not merely duplicate it.

### D-024 — Condition keys and unknown patient data

**Status:** APPROVED

An edge condition's `field` is a stable lower `snake_case` patient-fact key, not a node ID. There is no global field catalogue; only source-supported conditions needed by the graph should introduce keys. Conditions in an edge's `conditions` array are conjunctive.

`present` and `absent` express explicitly documented positive and negative observations; an explicitly false boolean fact may use `equals: false`. A missing fact has no supplied value; an unknown fact is explicitly unavailable or indeterminate. Both are non-evidence and remain distinct from an explicit negative, but both must be treated as unknown when evaluating a condition. The graph contains condition predicates, not patient records. The future consumer's exact encoding and condition-evaluation algorithm remain out of scope.

### D-025 — Reasoning-engine boundary

**Status:** APPROVED

The graph must explicitly represent typed relationships, source-supported conditions, and evidence-backed logical combinations needed for future reasoning. It does not specify rule execution, three-valued propagation algorithms, ranking, or response/output formats. Those implementation details may be specified separately and must not be inferred from this graph schema.

### D-026 — Formal JSON Schema and validation layers

**Status:** APPROVED

`specs/graph.schema.json` is the machine-readable structural schema for graph JSON; `specs/graph-schema.md` explains it. JSON Schema validates document shape, fields, local types, enumerations, and local constraints.

Cross-array ID uniqueness, reference resolution, logical-group cycles and target consistency, duplicate/overlapping relationships, and clinical evidence validity require separate structural-integrity and human evidence review. They are not represented as guarantees of JSON Schema validation.

The final validation report belongs at `reports/graph-validation.md` and records structural-schema results, cross-reference checks, evidence and clinical review, vignette results, and any failures or limitations. This decision defines the report deliverable, not a validation application.

### D-027 — PMID support in evidence records

**Status:** APPROVED

Evidence records support optional `doi`, `pmid`, and `url` properties. DOI and PMID are included when applicable and available; neither replaces the exact passage locator. `source-policy.md` and `../data/graph.schema.json` define the same optional identifiers.

### D-028 — Source version and passage provenance

**Status:** APPROVED

Every graph evidence record identifies the exact source version/edition/material, document, year, locator, passage summary, and `VERIFIED` status. The final graph does not use a separate `passage_verified` boolean; `status: "VERIFIED"` is the single verification marker.

Approval of a source, inclusion of a source-derived clinical constraint, and verification of an individual edge or logical-group rule are distinct. Only examination of the cited passage against that complete claim verifies graph evidence. Other research statuses remain tracking statuses and cannot support final graph content.

### D-029 — Final graph size constraints

**Status:** SUPERSEDED by D-031

D-029 supersedes D-013. The graph may contain no more than 50 nodes and has no fixed node-count target. It must contain 25–50 meaningful, independently evidence-supported edges when that range can be achieved without artificial or redundant relationships. Fifty nodes and fifty edges are not quotas. Prefer the smallest sufficiently comprehensive graph. If the evidence-supported edge count cannot reach 25, report the limitation; if necessary clinical coverage cannot fit within the limits, report the conflict rather than deleting meaningful content.

Historical edge maximum: 50. The 25-edge minimum and 50-node maximum remain in effect; D-031 replaces the edge maximum.

Affected documents: `AGENTS.md` and `graph-specification.md`.

### D-030 — Final inventory reconciliation and patient facts

**Status:** APPROVED

The node inventory removes `PREGNANCY_TEST`, `THYROID_GLAND`, and `UTERUS`; retains and connects `FALLOPIAN_TUBES` and `OVARY`; and adds `DYSMENORRHEA`, `DEEP_DYSPAREUNIA`, and the FHA-scoped `HPA_AXIS_ACTIVATION` concept only with source-verified definitions and relationships.

Pregnancy status, previous chlamydia infection, previous ectopic pregnancy, hormonal-therapy use, dysmenorrhea, and deep dyspareunia remain patient-input facts. Missing or unknown values are never explicit negatives. The two symptoms additionally remain distinct graph findings. Conditions must use the existing edge-condition schema; no conditions are added to logical groups, and no schema change is authorized.

Retain LG001 as a feature-level PCOS subcriterion. Exclude LG002 and LG005 as complete diagnostic rules. Remove LG004 as a logical group while retaining useful individual assessment edges. Exclude LG003 as a complete diagnostic group unless its pregnancy and hormonal-therapy qualifications can be represented accurately through edge conditions; preserve its independently supported member relationships regardless.

Affected documents: `node-inventory.md`, `edge-inventory.md`, `graph-specification.md`, and `data/sources.json`.

**Limited reversal, 2026-12-23:** D-033 replaces this decision only for previous chlamydia infection and previous ectopic pregnancy. Everything else in D-030 stands.

**Limited reversal, 2026-12-26:** D-034 replaces two parts of this decision. `FALLOPIAN_TUBES` and `OVARY` are no longer retained, together with E051 and E050. PCOS features are counted by LG006. LG002 stays excluded as a complete diagnostic rule, for the reason given here, and everything else in D-030 stands.

### D-031 — Approved 54-edge graph maximum

**Status:** SUPERSEDED by D-033 for the size limits

D-031 supersedes the 50-edge maximum in D-029. The approved graph may contain no more than 50 nodes and must contain 25–54 meaningful, evidence-supported edges. There is no fixed node-count target and no requirement to reach the edge maximum. The approved canonical inventories for this graph contain 50 nodes, 54 edges, and one retained logical group, LG001. This decision authorizes the approved 54-edge inventory without changing its clinical content or the existing JSON Schema.

Affected documents: `AGENTS.md`, `graph-specification.md`, `node-inventory.md`, `edge-inventory.md`, and the graph validation report.

### D-032 — Structured conditions on eight existing edges

**Status:** APPROVED IN PART by the Project Owner on 2026-12-23. The two withdrawn items stay withdrawn.

D-032 was first implemented as graph version 2.1.0, which was never committed. Each condition encodes a qualification the edge already stated in prose. Conditions use only recorded findings and recorded classifications; no number is compared.

**Retained**

- E011 requires LH recorded as low, in recorded amenorrhea.
- E012 requires FSH recorded as normal, as its approved text says, with low estradiol in recorded amenorrhea.
- E013 requires estradiol recorded as low, FSH not recorded as raised, and recorded amenorrhea. SRC-003 p. 1030 is added as evidence for the FSH restriction.
- E015 and E022 require testosterone recorded as raised. E022 may derive `BIOCHEMICAL_HYPERANDROGENISM` for E015.
- E016 requires recorded oligomenorrhea or amenorrhea. E017 requires recorded PCOM. E026 requires prolactin recorded as raised.

A recorded classification is low, normal or raised, as the Project Owner decided. "Low-normal" is kept as reported text and does not satisfy a condition.

**Withdrawn by Project Owner decision**

- Hirsutism as `CLINICAL_HYPERANDROGENISM`, with the condition on E014. The approved mapping catalog explicitly excluded this link.
- Low or low-normal FSH satisfying E012, with its added evidence. The approved text of E012 names only normal FSH.

E036 and E037 are unchanged: their FSH and age limits would need automatic threshold logic, which the approved eligibility policy does not authorize.

Affected documents: `edge-inventory.md`, `data/edges.json`, `fertility-knowledge-graph.json` and `reports/graph-validation.md`.

**Limited reversal, 2026-12-26:** D-034 approves the withdrawn hirsutism item (E014), removes E012, and replaces E026 with E068. The other conditions stand.

### D-033 — Ovarian reserve and tubal risk history; new size limits

**Status:** APPROVED by the Project Owner on 2026-12-23 (TASK-036 authorization)

Graph content version 2.2.0. The schema stays at 2.0.0 and the source pack is unchanged.

- **Size limits:** at most 55 nodes and 60 edges. These are ceilings, not targets, and replace the limits in D-031. The graph now has 52 nodes, 57 edges and one logical group.
- **E055:** `AMH` supports `DIMINISHED_OVARIAN_RESERVE` when AMH is recorded as low. Evidence: SRC-003 pp. 1031–1032. It does not establish POI, predict natural conception, or interpret FSH.
- **Limited reversal of D-030:** `CHLAMYDIA_INFECTION_HISTORY` and `ECTOPIC_PREGNANCY_HISTORY` become separate finding nodes. E056 and E057 let each support consideration of `TUBAL_FACTOR_INFERTILITY` as risk history only, never as demonstrated obstruction. Evidence: SRC-006 pp. 8, 34 and 46; SRC-002 p. 28.
- **E040:** the evidence summary now states the conditional wording of SRC-003 p. 1032. No node or edge is added for the uterine finding; the existing `UTERINE_STRUCTURAL_FINDING` is used.

Not included: a uterine cavity assessment suggestion. The Project Owner decided that a recorded fibroid does not lead to one; a future rule needs its own source support and approval. The suggestion of an unperformed semen analysis is a prioritization rule (Next-Step Prioritization Section 3.0) and changes nothing in the graph.

Affected documents: `AGENTS.md`, `graph-specification.md`, `node-inventory.md`, `edge-inventory.md`, `clinical-constraints.md`, `data/nodes.json`, `data/edges.json`, `fertility-knowledge-graph.json` and `reports/graph-validation.md`.

### D-034 — Vignette-driven correction of the graph

**Status:** APPROVED by the Project Owner on 2026-12-26 (Stage 2 authorization). The application code does not implement it yet.

Graph content version 3.0.0. The schema stays at 2.0.0, the source pack is unchanged, and the size limits of D-033 still apply. The graph has 54 nodes, 59 edges and two logical groups.

**Removed (6).** Each edge had no content of its own or repeated another.

| Edge | Reason |
|---|---|
| E009 FHA involves `MENSTRUAL_PATTERN` | The pattern is what the doctor records; E010 states the effect |
| E012 `FSH` supports FHA | Repeats E013, which already requires FSH that is not raised |
| E024 `PROLACTIN_MEASUREMENT` assesses `PROLACTIN` | Test to its own analyte; E025 states the clinical question |
| E033 `THYROID_FUNCTION_ASSESSMENT` assesses `TSH` | Test to its own analyte; E032 states the clinical question |
| E050 `OVARIAN_FUNCTION` involves `OVARY` | No clinical content: it says that ovarian function involves the ovary. It cites the same passage as E038 (SRC-009 PDF p. 4), whose note says that it establishes no general ovarian physiology |
| E051 `TUBAL_PATENCY_ASSESSMENT` assesses `FALLOPIAN_TUBES` | Duplicate of E041: the same test and the same passage (SRC-003 PDF p. 7) |

The nodes `OVARY`, `FALLOPIAN_TUBES` and `ELEVATED_PROLACTIN` had no other use and are removed. No input was mapped to `OVARY` or `FALLOPIAN_TUBES`. `OVARIAN_FUNCTION` stays a separate concept through E038, so ovarian activity remains distinct from ovarian reserve and ovulation.

**Corrected (6)**

| Before | Now | Reason |
|---|---|---|
| E010 `involves` | E010 `may_contribute_to` | FHA is a possible cause of ovulatory dysfunction |
| E021 general androgen assessment for CAH | E069 `HYDROXYPROGESTERONE_MEASUREMENT` | The passage names this test |
| E026 from `ELEVATED_PROLACTIN` | E068 from `PROLACTIN` | One analyte with its result |
| E027 hyperprolactinemia to galactorrhea | E060 galactorrhea supports hyperprolactinemia | The recorded symptom can count as evidence |
| E028 hyperprolactinemia to the menstrual pattern | E061 to `OVULATORY_DYSFUNCTION` | Agrees with the source passage |
| E034 only the drug-induced form inhibits GnRH | E071 hyperprolactinemia inhibits GnRH | The passage states it of the resulting hyperprolactinemia |

**Added (8):** E058 ovulation assessment for irregular or unclear periods; E062 drug-induced form as a cause of hyperprolactinemia; E063 thyroid dysfunction as a cause of ovulatory dysfunction; E064 TSH outside its range; E065 demonstrated tubal occlusion; E066 abnormal semen analysis; E067 uterine finding that affects the cavity; E070 FSH with LH for infrequent, absent or irregular periods. The test is recommended for "irregular menstrual cycles" (SRC-002 PDF p. 27, 1.18.10); SRC-007 PDF p. 5 defines irregular cycles so that infrequent and absent periods are included.

The new nodes are `TUBAL_OCCLUSION_FINDING`, `ABNORMAL_SEMEN_FINDING`, `UTERINE_FACTOR_INFERTILITY`, `HYDROXYPROGESTERONE_MEASUREMENT` and `GONADOTROPIN_MEASUREMENT`.

**Other changes**

- **LG006:** at least two of LG001, E016 and E017. It separates a supported PCOS candidate from one to consider. It is not a diagnostic rule. Under 18 years both LG001 and E016 are required and E017 does not count (SRC-007 PDF p. 4). The application stores this in the eligibility policy, not in the graph. The age of 18 is a project convention of 2026-12-26; no approved source states it.
- **E014:** hirsutism recorded as present counts as clinical hyperandrogenism (SRC-007 PDF p. 6, recommendation 1.3.1).
- **E016:** a regular pattern leaves the feature open (SRC-007 PDF p. 5, recommendation 1.1.5).
- **E032:** SRC-003 PDF p. 4 is added as evidence for TSH testing in anovulation.
- **E067:** the doctor's classification is required. A fibroid, or its location in the report text, has no effect. The decision of D-033 not to suggest a uterine cavity assessment stands.

**Number of edges.** The assignment asks for 25 to 50 typed edges. This graph has 59 and does not meet that number. Every edge that was a duplicate or had no clinical content was removed, and each remaining edge cites an approved passage. Further removals would have deleted sourced knowledge only to reach the number. The deviation is a project decision; it does not change the assignment.

Affected documents: `graph-specification.md`, `node-inventory.md`, `edge-inventory.md`, `clinical-constraints.md`, `data/nodes.json`, `data/edges.json`, `fertility-knowledge-graph.json` and `reports/graph-validation.md`. The reasoning is recorded in `app-specification/graph-inventory-stage-1-proposal.md`.

## 9. Resolved provisional proposals

These proposal IDs are retained for audit history only. Their status is `SUPERSEDED`; the approved decisions shown replace them.

| Proposal | Status | Replaced by |
| --- | --- | --- |
| P-001 — Controlled node type vocabulary | `SUPERSEDED` | D-022 |
| P-002 — Controlled edge type vocabulary | `SUPERSEDED` | D-022 |
| P-003 — Conditional edge representation and field naming | `SUPERSEDED` | D-024 |
| P-004 — Logical groups for diagnostic criteria | `SUPERSEDED` | D-023 |

## 10. Decision maintenance

When a new decision is made:

1. Assign the next available decision ID.
2. Record the decision and its status.
3. Describe the reason for the decision.
4. Identify any affected specification documents.
5. Update the relevant document when necessary.

When an approved decision changes:

- The previous decision must not silently disappear.
- Its status should be changed to `SUPERSEDED`.
- The replacement decision must reference the previous decision where appropriate.
- Related specifications must be reviewed for consistency.

The agent must not resolve conflicting decisions by guessing which one is more recent or convenient. It must report the conflict and request clarification.

## 11. Final principle

This document is the project's decision record.

The agent is responsible for following approved decisions, identifying unresolved questions and proposing changes transparently.

It is not authorized to turn its own suggestions into project requirements.

There are no outstanding proposed decisions for the current graph data structure. Any future structural change must receive an explicit decision status and update all affected specifications and the formal JSON Schema together.
