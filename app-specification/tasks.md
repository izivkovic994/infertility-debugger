# Stage 4 Actionable Task Breakdown

**Status: Stage 4 — Draft, not approved**

This document translates the approved [implementation plan](implementation-plan.md) into an ordered execution sequence. It does not authorize implementation while it remains Draft. After approval, execute one task at a time and only after its dependencies are complete.

## Readiness and execution rules

- **Ready** — may be selected after this task breakdown is approved.
- **Dependent** — may be selected only after the listed tasks are complete.
- **Blocked** — cannot proceed until the named mapping, decision, or approval is resolved.
- **Deferred** — requires a separate approved specification or a later project stage.
- Readiness describes dependencies, not completion status. All tasks are **Not started**.
- Complexity is a relative scope indicator, not a time estimate.
- If an implementation requirement is absent, ambiguous, or conflicts with an approved source, stop and request clarification. Do not infer clinical rules or change approved specifications.

## Full project roadmap

| Order | Tasks | Workstream and dependency |
|---|---|---|
| 1 | TASK-001–TASK-007 | Load and validate the authoritative graph in Java. This milestone is independent of all clinical mappings and frontend specifications. |
| 2 | TASK-008–TASK-009 | Create case, clinical-input, information-state, and subject-attribution models after graph loading is verified. |
| 3 | TASK-010 | Add only explicitly approved clinical-input-to-graph mappings; blocked until mappings are approved. |
| 4 | TASK-011–TASK-012 | Implement approved condition/relationship evaluation and deterministic, cycle-safe traversal; blocked by missing mappings. The cycle-example documentation discrepancy is resolved and recorded under TASK-012. |
| 5 | TASK-013–TASK-014 | Evaluate logical groups, aggregate provisional candidates, and present differential categories after evaluation semantics and mappings are settled. |
| 6 | TASK-015 | Discover investigations and graph coverage only after investigation-to-target, subject-applicability, and result-interpretation mappings are approved. |
| 7 | TASK-016 | Assemble explanations and evidence traceability from evaluated results, preserving limitations and provenance. |
| 8 | TASK-017–TASK-018 | Approve a detailed stateless REST API contract, then implement the backend API. No IDs, retrieval endpoints, or persistence are introduced. |
| 9 | TASK-019–TASK-025 | Approve the consolidated frontend workflow/input/results specification, initialize Angular in the existing `frontend/`, implement workflows/results, and integrate with the approved API. |
| 10 | TASK-026–TASK-028 | Approve reporting and export specifications, then implement the approved on-demand report/export behavior without server-side persistence. |
| 11 | TASK-029 | Verify the seven vignettes using the approved limited source alternative and traceability requirements; do not claim full structured-laboratory or clinical validation. |
| 12 | TASK-030 | Verify packaging, clean start, and hand-in documentation. Source-PDF bundling requires separate rights approval. |

## Milestone 1 — Load and validate the existing authoritative JSON knowledge graph in Java

**Milestone outcome:** The backend loads the exact authoritative file, preserves its complete schema-defined content, validates graph and registry integrity, verifies the approved snapshot, and fails clearly instead of using an empty or substitute graph. Evidence-document availability is reported separately and is not required for loading.

### TASK-001 — Verifying backend and dependency baseline

- **Readiness:** Ready after this task breakdown is approved.
- **Objective:** Establish the actual Java/Maven baseline before graph work.
- **Description:** Inspect Java version, Spring Boot scaffold, Maven Wrapper, current tests, and resolved dependencies. Verify whether Jackson is already available for JSON parsing and whether a compatible Draft 2020-12 JSON Schema validator is already present. Record findings in the task completion report; do not alter the build.
- **Dependencies:** None.
- **Specification references:** [Graph Loading and Validation](specifications/03-backend/graph-loading-and-validation.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md); [Constitution](constitution.md).
- **Implementation-plan references:** Sections 2, 5.2, 11, and 18.
- **Components:** Backend build and test baseline.
- **Affected/expected files:** Inspect `infertility-debugger-backend/pom.xml`, `infertility-debugger-backend/.mvn/wrapper/`, `infertility-debugger-backend/src/`, and current Maven dependency resolution. No files need to change.
- **Expected outcome:** A verified baseline and dependency inventory, including whether the existing dependencies provide a suitable schema-validation mechanism.
- **Acceptance criteria:** Java 21 is available; Maven Wrapper runs; the existing context-load test passes; dependency tree identifies the available JSON parser and any JSON Schema validator without guessing from the POM alone.
- **Tests and verification commands:** From `infertility-debugger-backend/`, run `java -version`, `.\mvnw.cmd test`, and `.\mvnw.cmd dependency:tree`. Expect Java 21, a successful baseline test, and a dependency tree.
- **Out of scope:** Editing the POM, adding dependencies, creating graph classes, or changing the scaffold.
- **Completion conditions:** Commands and findings are recorded, with no build or source changes.
- **Complexity:** Small.

### TASK-002 — Selecting the graph-schema validation mechanism

- **Readiness:** Ready as a discovery and recommendation task; implementation requiring a new dependency remains blocked pending approval.
- **Objective:** Identify one reliable mechanism for validating the actual JSON Schema Draft 2020-12 contract.
- **Description:** Use TASK-001's dependency inventory to determine whether an already available validator supports the schema's actual features, including `oneOf`, conditional `if/then/else`, formats, and `additionalProperties`. If no suitable validator exists, present a concise recommendation and dependency impact for user approval before changing the POM. Do not implement a partial JSON Schema engine or silently replace schema validation with incomplete DTO checks.
- **Dependencies:** TASK-001.
- **Specification references:** [Graph Loading and Validation](specifications/03-backend/graph-loading-and-validation.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md).
- **Implementation-plan references:** Sections 5.2, 7.1, and 18.
- **Components:** Backend graph validation and dependency policy.
- **Affected/expected files:** Inspect `fertility-knowledge-graph/data/graph.schema.json` and `infertility-debugger-backend/pom.xml`; record the decision in the task completion report. No files need to change.
- **Expected outcome:** A verified existing validator choice or a user-approved dependency decision.
- **Acceptance criteria:** The selected mechanism validates the actual Draft 2020-12 schema without diverging from it. Any materially expanding dependency is justified and explicitly approved before addition. If approval is pending, validation implementation tasks remain Blocked.
- **Tests and verification commands:** From `infertility-debugger-backend/`, run `.\mvnw.cmd dependency:tree`; verify schema-dialect and feature support against `graph.schema.json`. Do not add a dependency or run implementation tests in this discovery task.
- **Out of scope:** Editing the POM, graph schema, graph JSON, or source registry; deciding clinical semantics.
- **Completion conditions:** User has approved the validation mechanism, or the task is recorded Blocked with the required decision.
- **Complexity:** Small.

### TASK-003 — Modeling the complete graph contract

- **Readiness:** Dependent.
- **Objective:** Create immutable Java models that represent every field defined by the authoritative graph schema.
- **Description:** Model metadata and separate graph/schema versions; nodes and optional schema-defined node properties; directed edges, relationship types, conditions and all condition variants; logical groups, operators, optional `required_count` and member-reference variants; and every required and optional evidence field. Do not narrow the models to properties currently populated in the snapshot. Reject or preserve schema-unknown properties explicitly rather than silently dropping them.
- **Dependencies:** TASK-001.
- **Specification references:** [Graph Loading and Validation](specifications/03-backend/graph-loading-and-validation.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md).
- **Implementation-plan references:** Sections 5.3 and 18.
- **Components:** `graph` domain model.
- **Affected/expected files:** Java graph model classes under `infertility-debugger-backend/src/main/java/com/infertilitydebugger/backend/graph/`; focused model tests under `src/test/java/`.
- **Expected outcome:** Immutable, type-safe graph models that round-trip or otherwise preserve all schema-defined graph data without disease-specific types.
- **Acceptance criteria:** All graph/schema-version metadata, node properties, edge direction/type/description/conditions, logical-group properties/member variants, and evidence metadata including optional DOI/PMID/URL are represented. Deserialization does not silently ignore data.
- **Tests and verification commands:** Add focused deserialization and preservation tests; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Graph traversal, clinical mappings, evaluation behavior, graph mutation, and dependency changes.
- **Completion conditions:** Model tests pass and demonstrate preservation of the actual graph structures and schema-defined optional fields.
- **Complexity:** Medium.

### TASK-004 — Configuring authoritative graph-file loading

- **Readiness:** Dependent.
- **Objective:** Load only the configured authoritative graph file and report path or parse failures clearly.
- **Description:** Implement `app.graph.path` with the environment override `INFERTILITY_DEBUGGER_GRAPH_PATH` and the repository-relative local default `../fertility-knowledge-graph/fertility-knowledge-graph.json`, resolved from the documented backend working directory. Read and parse the configured file using the verified existing JSON mechanism. Do not fall back to an empty graph, packaged alternative, or another path.
- **Dependencies:** TASK-001, TASK-003.
- **Specification references:** [Graph Loading and Validation](specifications/03-backend/graph-loading-and-validation.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md).
- **Implementation-plan references:** Sections 5.2, 7.1, 12, and 18.
- **Components:** Graph path configuration and loader.
- **Affected/expected files:** Backend graph loader/configuration classes, `infertility-debugger-backend/src/main/resources/application.properties`, and focused tests.
- **Expected outcome:** A loader with an explicit property, environment override, documented repository-relative default, and clear failures.
- **Acceptance criteria:** Default and explicit override load the specified file; a missing, unreadable, or invalid-JSON file fails with the configured location and failure category; no fallback graph is used.
- **Tests and verification commands:** Add temporary-file tests for default path, property/environment override, missing/unreadable file, and malformed JSON; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Schema/reference validation (TASK-005), Spring lifecycle integration (TASK-006), and graph asset changes.
- **Completion conditions:** All path and parse tests pass, and the canonical graph is read-only.
- **Complexity:** Medium.

### TASK-005 — Validating graph structure, references, and evidence records

- **Readiness:** Blocked until TASK-002's schema-validation mechanism is approved.
- **Objective:** Reject structurally invalid graph or registry data while keeping evidence availability separate.
- **Description:** Validate the graph against the actual Draft 2020-12 schema and approved contract. Validate required graph metadata and collections; all required node/edge/group/evidence properties; unique node, edge and logical-group IDs; edge endpoints; logical-group targets, member reference types and members; condition structures; and required evidence `source_id` resolution against `fertility-knowledge-graph/data/sources.json`. Report a schema-valid but unresolved registry reference distinctly. Preserve embedded evidence metadata. Do not open PDFs or require external URLs/DOIs to be reachable.
- **Dependencies:** TASK-002 approval, TASK-003, TASK-004.
- **Specification references:** [Graph Loading and Validation](specifications/03-backend/graph-loading-and-validation.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md).
- **Implementation-plan references:** Sections 5.2, 7.1–7.2, 11, and 18.
- **Components:** Graph validator and source-registry reference validation.
- **Affected/expected files:** Backend graph validation classes and fixtures/tests under `infertility-debugger-backend/src/`; read-only inputs are `fertility-knowledge-graph/data/graph.schema.json`, `fertility-knowledge-graph/data/sources.json`, and the authoritative graph JSON.
- **Expected outcome:** Explicit structural and registry-reference validation with evidence-availability limitations reported separately.
- **Acceptance criteria:** Invalid JSON/schema/required structure, duplicate IDs, dangling endpoints, invalid logical-group references, missing required evidence fields, malformed registry structure, or unresolved required `source_id` prevent a successful load with clear categorized errors. Missing PDFs, inaccessible optional URL/DOI, and present-but-incomplete locators do not invalidate an otherwise structurally valid graph. A required `source_id` not resolving in the registry is not mislabeled as a missing PDF.
- **Tests and verification commands:** Add isolated fixtures for each invalid category and source-availability case; run `.\mvnw.cmd test` from `infertility-debugger-backend/`. No test may modify the authoritative graph or registry.
- **Out of scope:** PDF parsing, network access, clinical evidence review, and medical-rule interpretation.
- **Completion conditions:** Structural and registry fixtures pass with distinct failure categories; no external source document is required to load the graph.
- **Complexity:** Large.

> **Graph-contract reconciliation recorded:** On 2026-12-21, the user approved the focused update to `knowledge-graph-contract.md` distinguishing snapshot structure, schema vocabulary, V1 reasoning semantics, registry-reference integrity, and independent source availability. The same approval requires no expansion of clinical semantics; `implementation-plan.md` §16.1 now clarifies that condition/group support is limited to `present` and `OR`. The graph and source IDs were not changed; TASK-005 validation responsibilities remain as listed above.

### TASK-006 — Failing application startup on graph-load errors

- **Readiness:** Dependent; blocked until TASK-005 is complete.
- **Objective:** Ensure the Spring Boot application cannot start with a missing, invalid, or substitute graph.
- **Description:** Integrate successful loading and validation into application startup using the configured graph path. Surface actionable startup errors with the path and failure category; do not catch errors and continue with an empty graph.
- **Dependencies:** TASK-004, TASK-005.
- **Specification references:** [Graph Loading and Validation](specifications/03-backend/graph-loading-and-validation.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md).
- **Implementation-plan references:** Sections 5.2, 7.1, 12, and 18.
- **Components:** Spring Boot configuration and application lifecycle.
- **Affected/expected files:** Backend graph configuration/loader integration and Spring context tests.
- **Expected outcome:** A running context has one successfully loaded and validated graph; graph failures prevent startup.
- **Acceptance criteria:** Context starts with the valid authoritative graph and fails clearly for missing, invalid, or structurally rejected configured input. No silent fallback exists.
- **Tests and verification commands:** Add Spring context tests for success and failure cases; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** API endpoints, patient case persistence, and graph modification.
- **Completion conditions:** Lifecycle tests pass and failure cases cannot produce a successful empty-graph startup.
- **Complexity:** Medium.

### TASK-007 — Verifying the approved graph snapshot

- **Readiness:** Dependent.
- **Objective:** Prove that the loaded model preserves the complete approved graph snapshot.
- **Description:** Add snapshot tests against the exact repository graph and verify structure, counts, key conditions, group membership, registry resolution, versions, direction, descriptions, relationship types, and all embedded evidence metadata.
- **Dependencies:** TASK-003, TASK-005, TASK-006.
- **Specification references:** [Graph Loading and Validation](specifications/03-backend/graph-loading-and-validation.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md).
- **Implementation-plan references:** Sections 5.3, 7, 11, and 18.
- **Components:** Graph snapshot tests.
- **Affected/expected files:** Backend graph snapshot tests and, only if fixtures are necessary, test resources under `infertility-debugger-backend/src/test/`.
- **Expected outcome:** Automated verification of graph version `1.0.0`, schema version `1.0.0`, 50 nodes, 54 edges, one logical group, 69 embedded evidence records (68 edge-level and one group-level), and all approved key structures.
- **Acceptance criteria:** Tests verify unique IDs; valid endpoints and logical-group target/member references; E052 and E053 each retain the expected field and `present` operator; LG001 retains `OR` with E014/E015 edge membership; all required source IDs resolve to the 11-entry registry; all evidence records and graph-authored metadata remain preserved. The tests do not require any of the eleven PDFs to open.
- **Tests and verification commands:** Run the focused graph tests and `.\mvnw.cmd test` from `infertility-debugger-backend/`; both must pass.
- **Out of scope:** Changing expected counts to hide differences, modifying/pruning/rewriting the graph, hardcoding disease-specific logic, or verifying clinical truth.
- **Completion conditions:** Snapshot and full backend tests pass against the unchanged authoritative asset.
- **Complexity:** Medium.

## Subsequent implementation tasks

### TASK-008 — Modeling subject-attributed cases and clinical inputs

- **Readiness:** Dependent.
- **Objective:** Represent one complete couple-level case and its subject-attributed inputs in Java.
- **Description:** Implement immutable case, partner, couple-context, input, provenance, and subject-attribution models aligned with the approved case and clinical-input specifications. Preserve partner distinctions and avoid inferred sex, gender, reproductive role, or primary-patient assumptions.
- **Dependencies:** TASK-007.
- **Specification references:** [Patient and Couple Case Model](specifications/01-domain/patient-and-couple-case-model.md); [Clinical Input Model](specifications/01-domain/clinical-input-model.md); [Reasoning Engine Requirements](specifications/02-reasoning-engine/reasoning-engine-requirements.md).
- **Implementation-plan references:** Sections 5.4 and 17.
- **Components:** Backend case model.
- **Affected/expected files:** Backend `case_model` Java classes and unit tests.
- **Expected outcome:** Complete subject-attributed case data can be represented without losing source values or provenance.
- **Acceptance criteria:** Couple, partner-one, partner-two, and input attribution remain distinct; no unsupported demographic inference or storage behavior is introduced.
- **Tests and verification commands:** Add model validation tests; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Graph mappings, persistence, API DTOs, and reasoning conclusions.
- **Completion conditions:** Case-model tests pass for partner/couple attribution and preservation.
- **Complexity:** Medium.

### TASK-009 — Preserving clinical information states

- **Readiness:** Dependent.
- **Objective:** Validate inputs while distinguishing all approved information states.
- **Description:** Implement generic validation and representation for positive, negative, unknown, missing, not-assessed, and not-applicable states, including values, units, reference ranges, subject, and provenance where specified.
- **Dependencies:** TASK-008.
- **Specification references:** [Clinical Input Model](specifications/01-domain/clinical-input-model.md); [Explainability and Clinical Safety](specifications/02-reasoning-engine/explainability-and-clinical-safety.md).
- **Implementation-plan references:** Sections 5.4 and 11.
- **Components:** Clinical input model and validation.
- **Affected/expected files:** Backend case/input classes and focused tests.
- **Expected outcome:** Input states and original reported data remain explicit and validated.
- **Acceptance criteria:** Missing or unknown is never converted to negative/normal; input ownership and recorded values are retained; invalid structures are reported rather than silently defaulted.
- **Tests and verification commands:** Add six-state, subject-attribution, numeric-value/unit, and missing-data tests; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Assigning clinical meaning or graph mappings to any input.
- **Completion conditions:** State and validation tests pass without defaulting missing information.
- **Complexity:** Medium.

### TASK-010 — Adding approved clinical-input mappings

- **Readiness:** Blocked.
- **Objective:** Map only explicitly approved input concepts to graph concepts.
- **Description:** Implement a mapping registry from the approved mapping deliverable. Keep mappings separate from graph data and generic evaluation code. Do not invent, infer, or hardcode disease-specific mappings.
- **Dependencies:** TASK-009 and explicit approval of the clinical-input-to-graph mapping catalog.
- **Specification references:** [Clinical Input Model](specifications/01-domain/clinical-input-model.md); [Graph Evaluation Semantics](specifications/02-reasoning-engine/graph-evaluation-semantics.md); [Clinical Mapping Proposal](clinical-mapping-proposal.md) (unapproved review input only).
- **Implementation-plan references:** Sections 5.4, 5.6, 16.3, and 16.5.
- **Components:** Mapping registry.
- **Affected/expected files:** Backend `mapping` classes, approved mapping data location to be decided in the mapping approval, and mapping tests. The unapproved [Clinical Mapping Proposal](clinical-mapping-proposal.md) is not implementation authority.
- **Expected outcome:** Deterministic lookup of approved mappings with explicit unmapped/unsupported results.
- **Acceptance criteria:** Every implemented mapping is traceable to an approved mapping entry; no graph node is inferred from free text or unapproved similarity.
- **Tests and verification commands:** Add positive, negative, unknown, and unmapped mapping tests after approval; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Creating or approving clinical mappings; adding medical rules.
- **Completion conditions:** Mapping approval exists and all registry tests pass; otherwise remain Blocked.
- **Complexity:** Medium.

### TASK-011 — Evaluating approved conditions and relationships

- **Readiness:** Blocked.
- **Objective:** Implement generic condition and relationship evaluation using only approved semantics.
- **Description:** Implement approved operators and relationship outcomes, preserving edge direction, relevance, subject applicability, and separate evaluation status versus clinical outcome. E052/E053 must use generic condition evaluation based on approved field mappings; do not special-case their edge IDs or hardcode disease-specific switches.
- **Dependencies:** TASK-009, TASK-010, and approval of E052/E053 field mappings and patient-specific relationship eligibility.
- **Specification references:** [Graph Evaluation Semantics](specifications/02-reasoning-engine/graph-evaluation-semantics.md); [Reasoning Engine Requirements](specifications/02-reasoning-engine/reasoning-engine-requirements.md).
- **Implementation-plan references:** Sections 5.5–5.6 and 16.3–16.5.
- **Components:** Condition evaluator and relationship evaluator.
- **Affected/expected files:** Backend `reasoning` classes and unit tests.
- **Expected outcome:** Generic evaluator returns approved outcomes with reasons and provenance, while unresolved semantics remain explicit.
- **Acceptance criteria:** The five approved outcomes remain distinct from processing status; relevant unresolved edges are not treated as clinical negatives; unapproved mappings or semantics are not guessed.
- **Tests and verification commands:** Add tests from the approved semantics and mapping fixtures; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Candidate ranking, disease-specific algorithms, or invented condition-field mappings.
- **Completion conditions:** Required mappings and eligibility decisions are approved and all outcome tests pass; otherwise remain Blocked.
- **Complexity:** Large.

### TASK-012 — Traversing graph paths with provenance and cycle control

- **Readiness:** Blocked.
- **Objective:** Propagate intermediate concepts only through approved upstream semantics and terminate safely on cycles.
- **Description:** Implement the deterministic worklist/queue model described in the approved plan. Seed it only from mapped inputs, evaluate relevant reachable relationships, preserve every original input and separate path provenance, avoid counting repeated/correlated paths as independent support, and prevent a cycle from creating new or self-reinforcing conclusions. Distinguish unreached/not relevant, relevant-but-unresolved, and evaluated edges.
- **Dependencies:** TASK-010 and TASK-011.
- **Specification references:** [Graph Evaluation Semantics](specifications/02-reasoning-engine/graph-evaluation-semantics.md); [Explainability and Clinical Safety](specifications/02-reasoning-engine/explainability-and-clinical-safety.md).
- **Implementation-plan references:** Sections 5.6–5.7 and 6.
- **Components:** Graph traversal and path/provenance model.
- **Affected/expected files:** Backend reasoning traversal classes and focused graph-cycle fixtures/tests.
- **Expected outcome:** Deterministic, finite traversal that permits approved intermediate propagation without inventing relationship semantics.
- **Acceptance criteria:** No direct mapping is required for an intermediate concept when an approved upstream path establishes it. Unreached edges are not labeled Unsupported. Each path and original input is retained; revisiting a node does not create self-support. Tests use actual cycles from the immutable graph.
- **Tests and verification commands:** Test deterministic queue order, path separation, same-input deduplication, unreached/unresolved/evaluated distinctions, and termination on actual graph cycles; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Changing approved traversal rules, graph content, or adding disease-specific relationship semantics.
- **Completion conditions:** The cycle discrepancy is resolved without silently editing the approved plan, and traversal tests pass.
- **Complexity:** Large.

> **Cycle discrepancy resolved by controlled change:** On 2026-12-21, the user approved correcting the example in the approved implementation plan's Section 5.7. It now identifies `E006 -> E007 -> E011 -> E006` and `E006 -> E008 -> E012 -> E006`, and clarifies that `E034` enters `GNRH` but is not part of a directed cycle. This records the authorized documentation correction; it does not change TASK-012's Blocked readiness or authorize implementation. TASK-012 remains blocked by its clinical-mapping dependencies.

### TASK-013 — Evaluating logical groups

- **Readiness:** Dependent.
- **Objective:** Evaluate graph-declared logical groups generically from member outcomes.
- **Description:** Implement group resolution by declared member reference type and operator, including the approved LG001 `OR` behavior and deterministic precedence specified by the approved reasoning documents.
- **Dependencies:** TASK-011 and TASK-012.
- **Specification references:** [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md); [Graph Evaluation Semantics](specifications/02-reasoning-engine/graph-evaluation-semantics.md).
- **Implementation-plan references:** Sections 5.6, 6, and 17.
- **Components:** Logical-group evaluator.
- **Affected/expected files:** Backend logical-group evaluator and tests.
- **Expected outcome:** Group results preserve target, operator, member references, evidence, and member provenance.
- **Acceptance criteria:** LG001 evaluates as declared from E014/E015; a group result is not itself a complete PCOS diagnosis; unsupported group structures remain explicit.
- **Tests and verification commands:** Add tests for LG001 and generic supported operators/reference validation; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Adding group members/operators or inferring clinical criteria.
- **Completion conditions:** Group tests pass using graph-driven members and approved semantics.
- **Complexity:** Medium.

### TASK-014 — Aggregating provisional candidate presentation

- **Readiness:** Blocked until the mapping and evaluation tasks are complete.
- **Objective:** Present candidates using the approved differential groups without scores or unsupported rankings.
- **Description:** Aggregate evaluated graph paths and logical-group results into the approved candidate groups and contextual categories. Preserve ties; do not use path counts, arbitrary scores, or probabilities.
- **Dependencies:** TASK-010–TASK-013.
- **Specification references:** [Differential Ranking](specifications/02-reasoning-engine/differential-ranking.md); [Explainability and Clinical Safety](specifications/02-reasoning-engine/explainability-and-clinical-safety.md).
- **Implementation-plan references:** Sections 5.8, 6, and 17.
- **Components:** Candidate aggregation.
- **Affected/expected files:** Backend candidate aggregation service and tests.
- **Expected outcome:** Provisional candidates are grouped and explained according to approved categories.
- **Acceptance criteria:** Supporting paths sharing inputs are not counted as independent support; candidates in a group remain tied unless an approved methodology states otherwise; uncertainty and out-of-scope limitations remain visible.
- **Tests and verification commands:** Add expected-state tests from approved reasoning fixtures; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Probabilities, weights, invented individual ranks, or confirmed diagnosis claims.
- **Completion conditions:** Approved candidate rules are implemented and expected-state tests pass.
- **Complexity:** Large.

### TASK-015 — Discovering investigations and graph coverage

- **Readiness:** Blocked.
- **Objective:** Produce graph-supported investigation suggestions and coverage without inventing applicability or results.
- **Description:** Reverse-look applicable `assesses` relationships for relevant unresolved targets, preserve subject/applicability/performance/result states, and enumerate smallest graph-defined investigation-node combinations with ties.
- **Dependencies:** TASK-010–TASK-013 and approval of investigation-to-target mappings, subject applicability, and result interpretation.
- **Specification references:** [Next-Step Prioritization](specifications/02-reasoning-engine/next-step-prioritization.md); [Graph Evaluation Semantics](specifications/02-reasoning-engine/graph-evaluation-semantics.md).
- **Implementation-plan references:** Sections 5.9, 6, 16.3–16.5, and 17.
- **Components:** Investigation discovery and graph coverage.
- **Affected/expected files:** Backend investigation/coverage services and tests.
- **Expected outcome:** Traceable suggestions and graph coverage alternatives without implied urgency, cost, or clinical optimality.
- **Acceptance criteria:** Only approved mappings/applicability/results are interpreted; absent results are not normal; no automatic repeat is proposed; equal-size coverage alternatives are tied.
- **Tests and verification commands:** Add approved mapping/result fixtures and coverage tests; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Creating mappings, interpreting graph prose as executable rules, or assigning urgency/cost.
- **Completion conditions:** All required decisions are approved and investigation/coverage tests pass; otherwise remain Blocked.
- **Complexity:** Large.

### TASK-016 — Assembling explanations and evidence traceability

- **Readiness:** Dependent.
- **Objective:** Explain candidates and investigations with complete graph, input, and evidence provenance.
- **Description:** Assemble original input IDs, subjects, states, graph paths, evaluated edge status/outcome, condition/group results, evidence metadata, and limitations. Report missing/inaccessible source material as an evidence limitation without invalidating structurally valid evaluation.
- **Dependencies:** TASK-012–TASK-015.
- **Specification references:** [Explainability and Clinical Safety](specifications/02-reasoning-engine/explainability-and-clinical-safety.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md).
- **Implementation-plan references:** Sections 5.10, 6–7, and 17.
- **Components:** Explanation builder and evidence traceability.
- **Affected/expected files:** Backend explanation builder and tests.
- **Expected outcome:** Complete explainable assessment data suitable for API serialization and reporting.
- **Acceptance criteria:** Unreached edges are distinguishable from unsupported/unresolved and evaluated edges; every explanation links to the original input and graph evidence; evidence availability limitations remain explicit.
- **Tests and verification commands:** Add traceability tests across multiple paths and evidence limitations; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Altering evidence content, claiming independent source verification, or final report layout.
- **Completion conditions:** Explanation tests verify all trace links and limitations.
- **Complexity:** Large.

### TASK-017 — Specifying the stateless REST API contract

- **Readiness:** Deferred until backend output structures are stable; required before API implementation or frontend/backend integration.
- **Objective:** Define one approved request/response contract for stateless assessment evaluation.
- **Description:** Create the focused API contract specification for a complete subject-attributed case request and complete assessment response. Define errors, validation, CORS/local boundary, and evidence/coverage/explanation payload responsibilities. Use no case/assessment IDs, retrieval GET endpoints, repositories, or persistence. Define report/export request lifecycle only to the level allowed by approved reporting decisions.
- **Dependencies:** TASK-008–TASK-016 and approval of required request/output semantics.
- **Specification references:** [Patient and Couple Case Model](specifications/01-domain/patient-and-couple-case-model.md); approved reasoning specifications; planned API entry in [Specification Index](specifications/specification-index.md).
- **Implementation-plan references:** Sections 3–4, 9–10, 14, and 16.4.
- **Components:** API contract specification.
- **Affected/expected files:** `app-specification/specifications/03-backend/rest-api-contract.md`; update the existing specification index only as that document is drafted/approved.
- **Expected outcome:** Approved, testable API contract for full-case evaluation and stateless report input.
- **Acceptance criteria:** Reassessment resubmits the entire updated case; response contains the complete agreed assessment; Angular owns current case/result state; no server-side retrieval or persistence is implied.
- **Tests and verification commands:** Specification review against the plan and approved domain/reasoning documents; no build command.
- **Out of scope:** Implementing controllers/DTOs, adding IDs or persistence, and deciding report formats not yet specified.
- **Completion conditions:** Contract is reviewed and explicitly approved before TASK-018 or TASK-025.
- **Complexity:** Medium.

> **Backend-specification scope decision recorded:** On 2026-12-21, the user approved folding the standalone backend-functional-requirements document into the approved plan and focused behavior specifications. The stateless REST API contract remains required; the separate security/privacy specification remains Planned pending its own review.

### TASK-018 — Implementing stateless assessment API

- **Readiness:** Blocked until TASK-017 and required backend services are approved and complete.
- **Objective:** Expose the approved evaluation operation through Spring MVC.
- **Description:** Implement explicit request/response DTOs and API handling exactly as specified. Validate complete requests, invoke the assessment service, return complete results and field-level errors, and avoid logging clinical inputs.
- **Dependencies:** TASK-016, TASK-017.
- **Specification references:** Approved REST API contract; the planned Security and Privacy specification listed in the [Specification Index](specifications/specification-index.md), once approved.
- **Implementation-plan references:** Sections 9, 13–14, and 17.
- **Components:** Backend API and DTOs.
- **Affected/expected files:** Backend `api` classes, DTOs, validation/error handling, and API tests.
- **Expected outcome:** Local, stateless assessment API with no backend case or assessment storage.
- **Acceptance criteria:** Contract tests confirm full-case evaluation and complete response; invalid request details are explicit; no GET retrieval, generated IDs, persistence, clinical-data logging, or stack-trace response is added.
- **Tests and verification commands:** Run API/controller tests and `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Frontend integration, report formats, databases, and unapproved API fields.
- **Completion conditions:** Contract tests and full Maven tests pass.
- **Complexity:** Large.

### TASK-019 — Specifying consolidated frontend workflows

- **Readiness:** Deferred until frontend work approaches.
- **Objective:** Define approved user workflows before implementing user-facing behavior.
- **Description:** Specify the doctor workflow, case selection/loading, reassessment, navigation, errors, and provisional/safety messaging using the approved case and API lifecycles. TASK-020 and TASK-021 add input/search and results requirements to this same consolidated specification.
- **Dependencies:** TASK-017 and approved project requirements.
- **Specification references:** Planned consolidated frontend interaction entry in [Specification Index](specifications/specification-index.md); [Project Requirements](specifications/01-domain/project-requirements.md).
- **Implementation-plan references:** Sections 8, 9, and 16.4.
- **Components:** Frontend UX specification.
- **Affected/expected files:** `app-specification/specifications/04-frontend/frontend-workflows-input-and-results.md`; update the existing index as appropriate.
- **Expected outcome:** Approved, testable UX/workflow requirements.
- **Acceptance criteria:** Workflows preserve doctor responsibility, local/stateless case lifecycle, error handling, and provisional language.
- **Tests and verification commands:** Specification review; no build command.
- **Out of scope:** Angular components, visual design implementation, and medical rule decisions.
- **Completion conditions:** Specification is approved before corresponding workflow implementation.
- **Complexity:** Medium.

### TASK-020 — Specifying clinical search and input

- **Readiness:** Deferred until frontend input implementation approaches and mapping catalog decisions are available.
- **Objective:** Define searchable input and editing behavior using approved concepts only.
- **Description:** Specify the clinical-input portion of the consolidated frontend interaction specification: approved catalog contents, partner/couple attribution, all information states, value/unit entry, editing, validation, and unsupported/unmapped concept behavior.
- **Dependencies:** TASK-009, TASK-010 approval, TASK-019.
- **Specification references:** Planned consolidated frontend interaction entry in [Specification Index](specifications/specification-index.md); [Clinical Input Model](specifications/01-domain/clinical-input-model.md).
- **Implementation-plan references:** Sections 8 and 16.4–16.5.
- **Components:** Frontend clinical input specification.
- **Affected/expected files:** `app-specification/specifications/04-frontend/frontend-workflows-input-and-results.md`; update the existing index as appropriate.
- **Expected outcome:** Approved testable input/catalog and editing requirements.
- **Acceptance criteria:** No raw unapproved graph concepts or guessed mappings are exposed; input states and subject attribution are preserved.
- **Tests and verification commands:** Specification review against approved case and mapping documents; no build command.
- **Out of scope:** Implementing Angular components or creating mappings.
- **Completion conditions:** Specification and mapping dependencies are approved before implementation.
- **Complexity:** Medium.

### TASK-021 — Specifying assessment results interface

- **Readiness:** Deferred until result semantics and frontend implementation approach are ready.
- **Objective:** Define how the complete assessment and its limitations are presented.
- **Description:** Specify the assessment-results portion of the consolidated frontend interaction specification: provisional candidate groups, contextual categories, investigations, coverage, paths, evidence, missing information, uncertainty, and evidence-incomplete/out-of-depth states.
- **Dependencies:** TASK-016, TASK-017, TASK-019.
- **Specification references:** Planned consolidated frontend interaction entry in [Specification Index](specifications/specification-index.md); [Differential Ranking](specifications/02-reasoning-engine/differential-ranking.md); [Explainability and Clinical Safety](specifications/02-reasoning-engine/explainability-and-clinical-safety.md).
- **Implementation-plan references:** Sections 8 and 16.4.
- **Components:** Frontend results specification.
- **Affected/expected files:** `app-specification/specifications/04-frontend/frontend-workflows-input-and-results.md`; update the existing index as appropriate.
- **Expected outcome:** Approved, testable results display requirements.
- **Acceptance criteria:** The interface does not overstate provisional results, count correlated paths, or hide limitations.
- **Tests and verification commands:** Specification review; no build command.
- **Out of scope:** Implementing results components or modifying reasoning semantics.
- **Completion conditions:** Specification is approved before results-interface implementation.
- **Complexity:** Medium.

> **Frontend-scope reconciliation recorded:** On 2026-12-21, the user approved consolidating the previously planned workflow, search/input, and results specifications into `frontend-workflows-input-and-results.md`. `implementation-plan.md` §16.4, the Draft index, and cross-references in approved domain/reasoning specifications reflect this choice. TASK-019–TASK-021 remain separate documentation work items for sections of that one specification; task statuses and implementation authorization are unchanged.

### TASK-022 — Initializing Angular in the existing frontend

- **Readiness:** Dependent.
- **Objective:** Create the Angular application in the existing `frontend/` directory.
- **Description:** Initialize the approved Angular 22 application in place, retain repository folder boundaries, and establish documented package scripts and baseline unit/build commands.
- **Dependencies:** TASK-017 and approval of frontend scaffold/tooling details.
- **Specification references:** [Constitution](constitution.md); approved API contract.
- **Implementation-plan references:** Sections 2, 8, 12, and 17.
- **Components:** Frontend scaffold.
- **Affected/expected files:** Existing `frontend/` directory, including generated Angular configuration and tests; no duplicate frontend directory.
- **Expected outcome:** Buildable Angular 22 scaffold with repeatable test/build commands.
- **Acceptance criteria:** Scaffold remains in `frontend/`; no application UX or clinical behavior is implemented prematurely.
- **Tests and verification commands:** From `frontend/`, run the scaffold's documented `npm test` and `npm run build`; both must pass.
- **Out of scope:** Backend API integration, clinical search, results UI, and unrelated dependency expansion.
- **Completion conditions:** Baseline Angular tests/build pass and commands are documented.
- **Complexity:** Medium.

### TASK-023 — Implementing case and clinical-input workflows

- **Readiness:** Deferred.
- **Objective:** Implement approved case setup, subject-attributed input, search, and editing workflows.
- **Description:** Build the UI only from TASK-019 and TASK-020 requirements and the approved mapping/catalog. Preserve complete case state and submit updates without local medical reasoning.
- **Dependencies:** TASK-009, TASK-010, TASK-019, TASK-020, TASK-022.
- **Specification references:** Approved consolidated frontend workflow/input/results specification.
- **Implementation-plan references:** Sections 8 and 17.
- **Components:** Angular case, partner/couple, search, and input workflows.
- **Affected/expected files:** Angular feature components/services and focused tests under `frontend/`.
- **Expected outcome:** User can create/edit the current case with explicit subject and information-state data.
- **Acceptance criteria:** All inputs use approved catalog/mappings; no missing state is converted to negative; Angular retains current case state.
- **Tests and verification commands:** Run frontend unit tests and `npm run build` from `frontend/`; exact scripts established in TASK-022.
- **Out of scope:** Assessment logic, result display, and API behavior not in the approved contract.
- **Completion conditions:** Workflow tests and build pass against approved specifications.
- **Complexity:** Large.

### TASK-024 — Implementing assessment results interface

- **Readiness:** Deferred.
- **Objective:** Render the complete assessment in accordance with approved safety and results requirements.
- **Description:** Display candidates, investigation suggestions, coverage, explanations, graph/evidence traceability, uncertainty, and limitations from the API response without recomputing clinical conclusions. For review sources, show the edge/source IDs, bibliographic metadata, evidence locator, and recorded external URL; support opening the URL and report access failures without losing citation details.
- **Dependencies:** TASK-018, TASK-021, TASK-022.
- **Specification references:** Approved consolidated frontend workflow/input/results specification.
- **Implementation-plan references:** Sections 8–9 and 17.
- **Components:** Angular assessment/results interface.
- **Affected/expected files:** Angular results, evidence, investigations, coverage, and component tests under `frontend/`.
- **Expected outcome:** Complete, traceable assessment presentation.
- **Acceptance criteria:** Provisional language and limitation states are visible; no client-side duplicate medical reasoning or fabricated evidence is used. For the three selected review edges, source links open the recorded external URL; failures remain visible with citation metadata preserved. A local PDF fallback is allowed only after availability and rights are confirmed; PDFs are not bundled by implication.
- **Tests and verification commands:** Run frontend component tests and `npm run build` from `frontend/`.
- **Out of scope:** Changing API or reasoning semantics and implementing report formats.
- **Completion conditions:** UI tests cover approved result states and build passes.
- **Complexity:** Large.

> **Source-opening decision recorded:** On 2026-12-21, the user approved URL-first opening for the review session. A local PDF is an optional fallback only when it is confirmed available and rights permit; PDF redistribution/bundling remains unapproved.

### TASK-025 — Integrating frontend with stateless assessment API

- **Readiness:** Blocked until API and frontend specifications are approved.
- **Objective:** Connect the complete current case to backend evaluation and retain the returned assessment in Angular state.
- **Description:** Submit the complete subject-attributed case, retain the full response, and reassess by resubmitting the updated case. Do not add browser/backend IDs or server-side retrieval assumptions.
- **Dependencies:** TASK-018, TASK-023, TASK-024.
- **Specification references:** Approved REST API contract and consolidated frontend interaction specification.
- **Implementation-plan references:** Sections 4, 8–10, and 17.
- **Components:** Angular API service and end-to-end assessment flow.
- **Affected/expected files:** Angular API/state services and integration tests; backend API tests may be extended only as required by the contract.
- **Expected outcome:** End-to-end stateless case evaluation and reassessment.
- **Acceptance criteria:** Request carries the full updated case; response is retained with that case; no backend repository or GET-by-ID retrieval is introduced.
- **Tests and verification commands:** Run frontend tests/build, backend `.\mvnw.cmd test`, and approved local integration/smoke tests.
- **Out of scope:** Persistent history, accounts, databases, and unapproved report/export behavior.
- **Completion conditions:** Contract-driven integration tests and local smoke test pass.
- **Complexity:** Large.

### TASK-026 — Specifying report content and layout

- **Readiness:** Deferred.
- **Objective:** Define approved content and presentation requirements for reports and assignment write-ups.
- **Description:** Specify required case/result/evidence/limitation content and provisional wording, using current case and assessment data.
- **Dependencies:** TASK-016 and approved project/reporting requirements.
- **Specification references:** Planned report-content entry in [Specification Index](specifications/specification-index.md).
- **Implementation-plan references:** Sections 5.11, 9–10, and 16.4.
- **Components:** Reporting specification.
- **Affected/expected files:** `app-specification/specifications/05-reporting/report-content-and-layout.md`; update the existing index as appropriate.
- **Expected outcome:** Approved report-content and layout requirements.
- **Acceptance criteria:** Requirements define traceability, uncertainty, and non-diagnostic language without choosing unapproved formats.
- **Tests and verification commands:** Specification review; no build command.
- **Out of scope:** Implementing report generation or export.
- **Completion conditions:** Specification is approved before report implementation.
- **Complexity:** Small.

### TASK-027 — Specifying export and file handling

- **Readiness:** Deferred.
- **Objective:** Define app-independent vignette outputs, export behavior, and file handling.
- **Description:** Decide which current case/assessment data is exported, the user-initiated flow, local file handling, and any reproducibility requirements. Do not introduce backend persistence or PDF bundling by implication.
- **Dependencies:** TASK-017, TASK-026, and approval of persistence/export decisions.
- **Specification references:** Planned export entry in [Specification Index](specifications/specification-index.md).
- **Implementation-plan references:** Sections 9–10, 12, and 16.3–16.4.
- **Components:** Export specification.
- **Affected/expected files:** `app-specification/specifications/05-reporting/export-and-file-handling.md`; update the existing index as appropriate.
- **Expected outcome:** Approved export/file-handling behavior.
- **Acceptance criteria:** Stateless data flow is explicit; file retention and PDF rights are not assumed.
- **Tests and verification commands:** Specification review; no build command.
- **Out of scope:** Implementing export, adding persistence, or packaging source PDFs.
- **Completion conditions:** Specification and any required rights decisions are approved.
- **Complexity:** Small.

### TASK-028 — Implementing approved reporting and export

- **Readiness:** Deferred.
- **Objective:** Generate the approved report/export from current case and assessment data.
- **Description:** Implement only the output format and handling approved in TASK-026 and TASK-027. The frontend may export from retained state or a stateless backend request may carry complete data; neither path may rely on server-side lookup.
- **Dependencies:** TASK-025–TASK-027.
- **Specification references:** Approved reporting and export specifications; approved REST API contract if backend generation is selected.
- **Implementation-plan references:** Sections 5.11, 9–10, and 17.
- **Components:** Frontend and, only if selected, stateless backend report service.
- **Affected/expected files:** Approved Angular/backend report and export files plus tests.
- **Expected outcome:** On-demand report/export with complete approved content and local file handling.
- **Acceptance criteria:** Output reproduces the current case and assessment, retains provisional/evidence limitations, and requires no assessment-ID lookup or server persistence.
- **Tests and verification commands:** Run the relevant frontend tests/build and/or backend `.\mvnw.cmd test` according to the approved implementation.
- **Out of scope:** Unapproved report formats, stored history, hosted storage, and PDF distribution.
- **Completion conditions:** Export tests match the approved content and handling specifications.
- **Complexity:** Medium.

### TASK-029 — Verifying limited vignette behavior and outputs

- **Readiness:** Dependent.
- **Objective:** Verify application behavior against the seven vignette descriptions using the approved limited source alternative, without claiming equivalence to the missing structured fixture.
- **Description:** Use only facts present in `infertility-debugger-task.html` and `fertility-knowledge-graph/specs/vignettes.md`. Preserve stated qualitative results and unknown/missing states; do not reconstruct numeric laboratory values, units, reference ranges, expected diagnoses, or result interpretations. Verify only behaviors supported by approved mappings/semantics and retain explicit limitations in the app-independent outputs. This is not full structured-laboratory validation or a claim of clinical validity.
- **Dependencies:** TASK-025, TASK-028, and approval of testing/verification and vignette specifications.
- **Specification references:** Planned testing and verification, clinical validation and vignettes, and acceptance criteria entries in [Specification Index](specifications/specification-index.md).
- **Implementation-plan references:** Sections 11–12 and 17.
- **Components:** Backend/frontend integration and delivery verification.
- **Affected/expected files:** Backend/frontend test fixtures and approved output location; do not modify assignment materials or graph assets.
- **Expected outcome:** Reproducible, limited verification evidence for all seven cases based only on the approved source material.
- **Acceptance criteria:** No invented patient or laboratory data is used; unsupported mappings/results remain explicit; every asserted state is traceable to an approved input mapping and semantic rule; no medical accuracy or outcome guarantee is claimed.
- **Tests and verification commands:** Run backend `.\mvnw.cmd verify` from `infertility-debugger-backend/`, frontend tests/build from `frontend/`, and the approved vignette verification command established by the test specification.
- **Out of scope:** Changing vignettes, graph content, clinical rules, or expected states without approval.
- **Completion conditions:** Limited verification and required app-independent outputs are produced for all seven cases where approved mappings permit; the absent structured fixture and resulting quantitative-validation limitation are disclosed.
- **Complexity:** Large.

> **Vignette-source decision recorded:** On 2026-12-21, the user approved the limited alternative using the assignment HTML and `vignettes.md`. This does not make `vignettes.md` equivalent to the original structured fixture or supply missing laboratory values, units, or ranges.

### TASK-030 — Packaging and completing hand-in documentation

- **Readiness:** Dependent; source-PDF bundling is separately blocked on rights approval.
- **Objective:** Produce a reproducible local package and complete assignment hand-in documentation.
- **Description:** Document clean startup/build/test steps, verify packaged graph bytes or approved digest and versions against the authoritative repository graph, and prepare required hand-in artifacts. Preserve source IDs, bibliographic metadata, locators, and recorded external URLs in the review materials. Do not maintain a separately edited graph copy. Include PDFs only if distribution rights are explicitly approved.
- **Dependencies:** TASK-007, TASK-025, TASK-028, TASK-029, and any packaging/source-rights approvals.
- **Specification references:** Approved project requirements, test/verification specification, and export specification.
- **Implementation-plan references:** Sections 7, 12, and 17.
- **Components:** Packaging, startup, graph verification, and hand-in documentation.
- **Affected/expected files:** Approved build/package configuration, startup documentation, and assignment hand-in outputs; no graph source modification.
- **Expected outcome:** Clean-startable package with verified authoritative graph and complete hand-in materials.
- **Acceptance criteria:** Clean build and startup pass; packaged graph matches the authoritative source and expected versions; no alternate graph is used; source-opening failures are disclosed without dropping citations; hand-in materials satisfy approved requirements. PDFs are not bundled unless distribution rights are explicitly approved.
- **Tests and verification commands:** Run backend `.\mvnw.cmd clean verify` from `infertility-debugger-backend/`, frontend build/tests from `frontend/`, and documented clean-start/package verification.
- **Out of scope:** Modifying the authoritative graph, silently copying divergent graph data, or bundling PDFs without approval.
- **Completion conditions:** Reproducible package and hand-in checklist are verified; all remaining rights or infrastructure blockers are reported.
- **Complexity:** Large.

## Unresolved dependencies and decisions

The following are explicit blockers and do not block Milestone 1's baseline, graph-model, path-loading, or snapshot work:

- **Graph schema validator:** TASK-001 must establish the actual resolved dependencies. If no suitable Draft 2020-12 validator is already available, user approval is required before adding a materially expanding dependency or selecting a different validation approach.
- **Clinical-input-to-graph mappings:** The unapproved [Clinical Mapping Proposal](clinical-mapping-proposal.md) identifies candidates and gaps; explicit mapping approval is still required before TASK-010 and downstream patient-specific reasoning.
- **E052/E053 field mappings:** Required before condition evaluation in TASK-011.
- **Patient-specific relationship eligibility:** Required before TASK-011 and TASK-012.
- **Investigation-to-target mappings, subject applicability, and result interpretation:** Required before TASK-015.
- **REST API contract:** Required and must be approved before backend/frontend integration; no server-side IDs, retrieval, or persistence are part of V1.
- **Consolidated frontend workflow/input/results specification:** Required before its corresponding UI features; it does not block the graph-loader milestone. Clinical catalog and mapping decisions remain unresolved.
- **Reporting content/layout and export/file-handling specifications:** Required before report/export implementation.
- **Structured vignette fixture:** The original structured file is unavailable in the repository. The limited alternative using assignment HTML and `vignettes.md` was approved; it does not provide missing numeric laboratory data or full quantitative validation.
- **PDF distribution rights:** URL-first source opening is approved. Rights approval remains required before local PDF fallback where rights are uncertain or any PDF bundling/distribution.
- **Security/privacy specification:** The Draft index still lists a standalone specification and TASK-018 depends on it. Whether to retain that document or incorporate its narrow requirements into the REST API contract remains for owner review.
- **Specification index governance:** The existing Draft index is temporarily retained under user instruction. Its conflict with the no-permanent-index rule in `AGENTS.md` and existing plan/task references still requires a transition plan; do not create a replacement index or promote the current one.

## Copilot execution governance

1. Work on one approved task at a time and respect its dependencies.
2. Before starting, read both repository `AGENTS.md` files, the approved Constitution, task-relevant approved specifications, relevant implementation-plan sections, and the selected task.
3. Inspect the affected files and current worktree before editing.
4. Implement only the selected task; do not perform unrelated refactoring or implement future tasks preemptively.
5. Add and run the task's relevant tests and verification commands.
6. Report files changed, acceptance results, test commands, and any deviations.
7. Update task status only after its acceptance criteria are verified.
8. Stop and request user direction when an approved requirement, mapping, dependency decision, or conflict is unresolved.
9. This Stage 4 Draft does not authorize TASK-001 execution. Wait for explicit approval of this task breakdown.
