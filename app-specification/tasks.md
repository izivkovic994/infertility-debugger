# Stage 4 Actionable Task Breakdown

**Status: Stage 4 — Approved**

This document translates the approved [implementation plan](implementation-plan.md) into an ordered execution sequence. It does not authorize implementation while it remains Draft. After approval, execute one task at a time and only after its dependencies are complete.

## Readiness and execution rules

- **Ready** — may be selected after this task breakdown is approved.
- **Dependent** — may be selected only after the listed tasks are complete.
- **Blocked** — cannot proceed until the named mapping, decision, or approval is resolved.
- **Deferred** — requires a separate approved specification or a later project stage.
- Readiness describes dependencies, not completion status. All tasks are **Not started** unless their status is explicitly marked **Complete** or **Blocked**.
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
| 8 | TASK-031 | Resolve the planned security/privacy specification scope and complete its approved specification path before API implementation. |
| 9 | TASK-017–TASK-018 | Approve a detailed stateless REST API contract, then implement the backend API; API implementation also depends on TASK-031. No backend-generated IDs, retrieval endpoints, or persistence are introduced. |
| 10 | TASK-019–TASK-025 | Approve the consolidated frontend workflow/input/results specification, resolve the frontend-root discrepancy, then initialize Angular and implement workflows/results and API integration. This work remains blocked until its required specifications and folder location are approved. |
| 11 | TASK-026–TASK-028 | Approve reporting and export specifications, then implement the approved on-demand report/export behavior without server-side persistence. |
| 12 | TASK-032–TASK-034 | Complete the separately planned verification, vignette-validation, and acceptance specifications after the relevant behavior specifications are settled. |
| 13 | TASK-029 | Verify the seven vignettes using the approved limited source alternative and traceability requirements; do not claim full structured-laboratory or clinical validation. |
| 14 | TASK-030 | Verify packaging, clean start, and hand-in documentation. Source-PDF bundling requires separate rights approval. |
| 15 | TASK-039 | Package the application for Windows. **Complete** on 2026-12-24. |
| 16 | TASK-040 | Provide one start command for Windows, macOS and Linux. **Complete** on 2026-12-28; verified on Windows 11, Linux and macOS. |
| 17 | TASK-041–TASK-051 | Implement the approved investigation statuses, candidate cards and coverage notice. Breakdown approved on 2026-12-24. TASK-041 to TASK-051 are **Complete**. TASK-050 and TASK-051 follow TASK-052 to TASK-057. Each task needs its own authorization. |
| 18 | TASK-052–TASK-057 | Doctor-facing user experience, UX-001 to UX-009. [UX amendment](specifications/04-frontend/clinical-input-forms-amendment.md) and breakdown **approved** on 2026-12-25; see the [tasks](#ux-tasks-task-052-to-task-057). TASK-052 to TASK-057 are **Complete**. All come **before** TASK-050 and TASK-051. Each task needs its own authorization. |
| 19 | Separate inputs for weight, BMI and weight history (no task) | Deferred on 2026-12-25. Decided by the Project Owner on 2026-12-26: the field is split as part of TASK-069. |
| 20 | TASK-058–TASK-068, then TASK-050 and TASK-051 | Implement graph 3.0.0 and the amendment of 2026-12-26. Breakdown **approved** on 2026-12-26; see the [breakdown](#implementation-of-graph-300-task-058-to-task-068-task-050-and-task-051). TASK-058 (accepted on 2026-12-26), TASK-059, TASK-060, TASK-061, TASK-062, TASK-063, TASK-064, TASK-065, TASK-066, TASK-067, TASK-068, TASK-050 and TASK-051 are **Complete**. This order replaces the position of TASK-050 and TASK-051 in rows 17 and 18. |
| 21 | TASK-069 | [Guided doctor input](#task-069--guided-doctor-input): structured answers, number fields, units, notes and card titles. One task with three internal phases. **Complete** on 2026-12-26. |
| 22 | TASK-070–TASK-074 | [Case files and clearer sections](#case-files-and-clearer-sections-task-070-to-task-074), for version 2.1.0. **Approved** on 2026-12-27. Each task ends with a local commit and a stop for review. TASK-075 was added on the same day. TASK-070 to TASK-073 and TASK-075 are **Complete**. TASK-074 is **Complete**. Since 2026-12-27, a task runs only the tests of what it changes; TASK-074 runs all suites, the packaged test and the comparison with 2.0.0. |

## Milestone 1 — Load and validate the existing authoritative JSON knowledge graph in Java

**Milestone outcome:** The backend loads the exact authoritative file, preserves its complete schema-defined content, validates graph and registry integrity, verifies the approved snapshot, and fails clearly instead of using an empty or substitute graph. Evidence-document availability is reported separately and is not required for loading.

### TASK-001 — Verifying backend and dependency baseline

- **Status:** Complete.
- **Readiness:** Ready after this task breakdown is approved.
- **Objective:** Establish the repository and Java/Maven baseline before graph work.
- **Description:** Inspect the existing backend scaffold, Java version, Spring Boot version, Maven Wrapper, current tests, and resolved dependencies. Inspect the authoritative graph, schema, and source-registry locations and verify the current graph snapshot facts needed by later tasks. Determine whether Jackson is already available for JSON parsing and whether a compatible Draft 2020-12 JSON Schema validator is already present. Record findings in the task completion report; do not alter the build or graph assets.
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

#### TASK-001 completion report

- **Backend baseline:** Java 21 is Temurin 21.0.13.1. Maven 3.10.2 ran under that JDK. The backend POM targets Java 21 and Spring Boot 4.2.1.
- **Test verification:** The existing Spring Boot context-load test passed through direct Maven invocation: 1 test, 0 failures, 0 errors; build successful.
- **Resolved dependencies:** The successful `dependency:tree` output includes `org.springframework.boot:spring-boot-starter-jackson:4.2.1`, `tools.jackson.core:jackson-databind:3.1.9`, `tools.jackson.core:jackson-core:3.1.9`, and `com.fasterxml.jackson.core:jackson-annotations:2.21`. The filtered tree search found no NetworkNT, Everit, or other obvious JSON Schema validator dependency; therefore no Draft 2020-12 compatible validator is identified among the resolved dependencies.
- **Graph snapshot:** Graph version 1.0.0; schema version 1.0.0; 50 nodes; 54 edges; one logical group; 69 embedded evidence records (68 edge-level and one group-level); 11 source registry entries. All graph evidence source IDs resolve in the registry. E052 and E053 retain their `present` conditions; LG001 retains `OR` and members E014/E015.
- **Approved verification deviation:** Maven Wrapper verification was replaced by direct invocation of the available Maven 3.10.2 distribution under JDK 21, as explicitly approved by the owner. The direct test and dependency-tree commands both completed successfully.
- **Separate maintenance issue:** Maven Wrapper 3.3.4 is `only-script`. Its Windows launcher contains an unguarded `.Target[0]` expression at `mvnw.cmd` line 92 (and again at line 95), which fails when the Maven user home is a normal directory. Wrapper files were not changed.
- **Change boundary:** No application source, tests, POM, wrapper, graph JSON, schema, or registry files were modified.

### TASK-002 — Selecting the graph-schema validation mechanism

- **Status:** Complete — owner approved the selected mechanism and dependency impact.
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

#### TASK-002 discovery report

- **Existing dependencies:** TASK-001's resolved dependency tree contains Jackson 3 (`tools.jackson.core:jackson-databind:3.1.9`, `jackson-core:3.1.9`) and Jackson annotations 2.21, but no JSON Schema validator. No validator artifact/version is available in the current dependency set.
- **Actual schema:** `graph.schema.json` declares Draft 2020-12 and uses `oneOf`, `if`/`then`/`else`, `format` (`date`, `uri`), and `additionalProperties: false`.
- **Recommendation:** Add `com.networknt:json-schema-validator:3.0.9` after owner approval. The maintainer documents the 3.x line for Java 17+ with Jackson 3, Draft 2020-12 support, and support for `oneOf`, `if`/`then`/`else`, and `additionalProperties`. The library's 3.0.9 POM declares Jackson 3.1.8, Jackson YAML 3.1.8, and `com.ethlo.time:itu:1.14.0`; dependency mediation with the application's Jackson 3.1.9 must be reviewed when added. Optional Joni/GraalJS engines are only needed for fully ECMA-262-compatible regular-expression behavior; the current schema's patterns are simple anchored character classes and digits.
- **Format behavior:** Under Draft 2020-12, `format` is annotation-only by default in NetworkNT. Enable `formatAssertionsEnabled(true)` to assert the schema's `date` and `uri` formats.
- **Dependency change boundary:** Selection is approved; adding the dependency remains reserved for the later graph-validation implementation task. No dependency or source change was made in TASK-002.
- **Owner decision:** Approved `com.networknt:json-schema-validator:3.0.9` for V1 on 2026-12-21. This is the selected V1 JSON Schema validation mechanism. Add it only in the later graph-validation implementation task; TASK-002 does not change `pom.xml`.
- **Implementation requirements carried forward:** Select Draft 2020-12 explicitly; enable `formatAssertionsEnabled(true)`; keep schema loading local/offline with no automatic external retrieval; inspect Jackson 3.1.8 mediation against Spring Boot-managed Jackson 3.1.9 without arbitrary overrides or a Boot downgrade; exclude `jackson-dataformat-yaml` if the exact dependency permits it because validation uses JSON only; do not add Joni or GraalJS unless the graph schema's patterns require ECMA-262 behavior beyond the JDK-compatible subset, and document that limitation. Preserve the existing graph-schema and clinical-semantic boundaries.
- **YAML exclusion check:** NetworkNT's 3.0.9 documentation lists `jackson-dataformat-yaml` as an automatically included dependency that may be excluded when YAML processing is not required; JSON-only use permits the exclusion. [NetworkNT README, 3.0.9 dependency guidance](https://github.com/networknt/json-schema-validator/blob/master/README.md).
- **References:** [NetworkNT README](https://github.com/networknt/json-schema-validator/blob/master/README.md); [NetworkNT compatibility and keyword support](https://github.com/networknt/json-schema-validator/blob/master/doc/compatibility.md); [Maven Central artifact](https://central.sonatype.com/artifact/com.networknt/json-schema-validator).

### TASK-003 — Modeling the complete graph contract

- **Status:** Complete — implementation and acceptance criteria verified.
- **Readiness:** Dependent.
- **Objective:** Deserialize the complete graph into immutable Java models that represent every field defined by the authoritative graph schema.
- **Description:** Model metadata and separate graph/schema versions; nodes and optional schema-defined node properties; directed edges, relationship types, conditions and all condition variants; logical groups, operators, optional `required_count` and member-reference variants; and every required and optional evidence field. Do not narrow the models to properties currently populated in the snapshot. Preserve all schema-defined data, including constructs that have no approved V1 reasoning semantics; schema validation, rather than silent DTO omission, rejects properties not allowed by the schema.
- **Dependencies:** TASK-001.
- **Specification references:** [Graph Loading and Validation](specifications/03-backend/graph-loading-and-validation.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md).
- **Implementation-plan references:** Sections 5.3 and 18.
- **Components:** `graph` domain model.
- **Affected/expected files:** Java graph model classes under `infertility-debugger-backend/src/main/java/com/infertilitydebugger/backend/graph/`; focused model tests under `src/test/java/`.
- **Expected outcome:** Immutable, type-safe graph models that round-trip or otherwise preserve all schema-defined graph data without disease-specific types.
- **Acceptance criteria:** All graph/schema-version metadata, node properties, edge direction/type/description/conditions, logical-group properties/member variants, and evidence metadata including optional DOI/PMID/URL are represented. Deserialization does not silently ignore schema-defined data or imply that preserved unsupported constructs are evaluated.
- **Tests and verification commands:** Test deserialization of the authoritative graph and schema-valid fixtures exercising optional fields and member-reference variants; verify unsupported constructs are preserved without exercising reasoning behavior. Run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Graph traversal, clinical mappings, evaluation behavior, graph mutation, and dependency changes.
- **Completion conditions:** Model tests pass and demonstrate preservation of the actual graph structures and schema-defined optional fields.
- **TASK-003 completion report:** Implemented immutable Java 21 records for the complete schema-defined graph structure, including metadata, optional node properties, all condition operator forms and JSON operands, logical-group member variants, and required/optional evidence metadata. `Condition.value` uses Jackson `@JsonInclude(NON_NULL)` so schema-defined omitted values for `PRESENT`/`ABSENT` remain absent during serialization; non-null operands are retained. Focused tests cover the authoritative graph snapshot, schema-valid optional fields, condition forms, member variants, omitted condition values, evidence DOI/PMID/URL preservation, and complete round-trip equality. Owner reports both `-Dtest=KnowledgeGraphModelTests test` and the full `test` suite passed in the verified Windows Maven 3.10.2/JDK 21 environment with no failures or errors. No dependencies or authoritative graph assets were changed.
- **Complexity:** Medium.

### TASK-004 — Configuring authoritative graph-file loading

- **Status:** Complete.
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
- **TASK-004 completion report:** Implemented `app.graph.path` with the documented backend-working-directory default and `INFERTILITY_DEBUGGER_GRAPH_PATH` override, resolved through an injectable environment map. The loader reads and deserializes only the configured file and reports missing, unreadable, and invalid-JSON/deserialization failures with the configured location and category; it has no fallback graph. Owner reports the focused `GraphLoader` tests and complete backend test suite passed successfully in the normal Windows environment. Schema/reference validation remains TASK-005, and Spring lifecycle integration remains TASK-006. No dependencies or authoritative graph assets were changed.
- **Complexity:** Medium.

### TASK-005 — Validating graph structure, references, and evidence records

- **Status:** Complete.
- **Readiness:** Dependent.
- **Objective:** Reject structurally invalid graph or registry data while keeping evidence availability separate.
- **Description:** Validate the graph against the actual Draft 2020-12 schema and approved contract. Validate required graph metadata and collections; all required node/edge/group/evidence properties; unique node, edge and logical-group IDs; edge endpoints; logical-group targets, member reference types and members; condition structures; and required evidence `source_id` resolution against `fertility-knowledge-graph/data/sources.json`. Report a schema-valid but unresolved registry reference distinctly. Preserve embedded evidence metadata. Do not open PDFs or require external URLs/DOIs to be reachable.
- **Dependencies:** TASK-002 approval, TASK-003, TASK-004.
- **Specification references:** [Graph Loading and Validation](specifications/03-backend/graph-loading-and-validation.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md).
- **Implementation-plan references:** Sections 5.2, 7.1–7.2, 11, and 18.
- **Components:** Graph validator and source-registry reference validation.
- **Affected/expected files:** Backend graph validation classes and fixtures/tests under `infertility-debugger-backend/src/`; read-only inputs are `fertility-knowledge-graph/data/graph.schema.json`, `fertility-knowledge-graph/data/sources.json`, and the authoritative graph JSON.
- **Expected outcome:** Explicit structural and registry-reference validation with evidence-availability limitations reported separately.
- **Acceptance criteria:** Invalid JSON/schema/required structure, duplicate IDs, dangling endpoints, invalid logical-group references, missing required evidence fields, malformed registry structure, or unresolved required `source_id` prevent a successful load with clear categorized errors. Missing PDFs, inaccessible optional URL/DOI, and present-but-incomplete locators do not invalidate an otherwise structurally valid graph. A required `source_id` not resolving in the registry is not mislabeled as a missing PDF.
- **Tests and verification commands:** Add isolated fixtures for each invalid category and a no-source-access case (for example, absent local PDF or unreachable-URL metadata) proving availability does not block loading; tests must not make network/PDF calls. Run `.\mvnw.cmd test` from `infertility-debugger-backend/`. No test may modify the authoritative graph or registry.
- **Out of scope:** PDF parsing, network access, clinical evidence review, and medical-rule interpretation.
- **Completion conditions:** Structural and registry fixtures pass with distinct failure categories; no external source document is required to load the graph.
- **TASK-005 completion report:** Implemented schema, structural, snapshot, and source-registry validation through the validated graph-loading path. NetworkNT `json-schema-validator` 3.0.9 is used with Jackson Databind/Core 3.1.9 resolved; Jackson YAML is excluded. Draft 2020-12 is selected explicitly, the local schema is loaded without remote retrieval, and format assertions are enabled. Tests cover the authoritative graph, schema/type/required-property/condition/evidence and date/URI failures, duplicate IDs, dangling edge and logical-group references, malformed/duplicate/unresolved registry entries, source-availability independence, and validated loading. Owner reports the focused GraphValidator/GraphLoader tests and complete backend test suite passed in the IntelliJ/Windows environment. Missing PDFs and unavailable URLs are not accessed and do not block validation. The schema's patterns use simple character classes and digits; no Joni/GraalJS dependency is needed. No authoritative graph, schema, or registry content was changed. TASK-006 startup integration remains separate.
- **Complexity:** Large.

> **Graph-contract reconciliation recorded:** On 2026-12-21, the user approved the focused update to `knowledge-graph-contract.md` distinguishing snapshot structure, schema vocabulary, V1 reasoning semantics, registry-reference integrity, and independent source availability. The same approval requires no expansion of clinical semantics; `implementation-plan.md` §16.1 now clarifies that condition/group support is limited to `present` and `OR`. The graph and source IDs were not changed; TASK-005 validation responsibilities remain as listed above.

### TASK-006 — Failing application startup on graph-load errors

- **Status:** Complete.
- **Readiness:** Dependent.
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
- **TASK-006 completion report:** Integrated validated graph loading into Spring context creation. The application publishes a `KnowledgeGraph` bean only after the configured graph passes JSON parsing, Draft 2020-12 schema validation, structural/snapshot checks, and source-registry reference validation. Startup propagates fatal failures with the configured graph path and category; no empty or substitute graph is provided. Owner reports the complete Maven test suite finished with BUILD SUCCESS in IntelliJ/Windows. During final review, malformed JSON was found to be categorized as `SCHEMA` because graph parsing shared the schema setup catch. Graph parsing now reports `INVALID_JSON` separately, and focused validator/startup tests assert this distinction. Schema errors remain `SCHEMA`; structural and registry failures remain distinct. TASK-007 was not started, and no authoritative graph/schema/registry content was changed.
- **Complexity:** Medium.

### TASK-007 — Verifying the approved graph snapshot

- **Status:** Complete.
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

#### TASK-007 completion report

- **Snapshot verification:** The integrated Spring graph bean is compared with the complete authoritative JSON deserialized into the graph model. Tests verify graph/schema versions `1.0.0`, 50 nodes, 54 directed edges, one logical group, and 69 evidence records (68 edge-level and one group-level); unique IDs and resolved edge/group references; E052/E053 conditions; LG001 `OR` membership E014/E015; and evidence source references against the 11-entry registry. The model equality check verifies preservation of graph-defined properties, descriptions, conditions, direction, relationship types, and evidence metadata.
- **Evidence availability:** A startup test supplies registry metadata marking source documents unavailable, removes local locations, and uses unreachable URL metadata; loading succeeds without opening PDFs or accessing URLs/DOIs.
- **Verification:** Owner reports both `mvnw.cmd -Dtest=GraphSnapshotTests test` and `mvnw.cmd test` passed in the normal Windows/IntelliJ environment.
- **Asset integrity:** The authoritative graph, schema, and source registry have no working-tree changes.

## Subsequent implementation tasks

### TASK-008 — Modeling subject-attributed cases and clinical inputs

- **Status:** Complete — implementation and acceptance criteria verified.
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

#### TASK-008 completion report

- **Model:** Added immutable case, neutral partner-slot, couple-context, clinical-input, provenance, subject-attribution, information-state, and current evaluation-context records/enums under the backend `casemodel` package. Inputs are held with their canonical partner, couple, or unresolved attribution; mismatched attribution and duplicate case-local input identifiers are rejected. Explicitly source-reported female/male labels are represented separately with the source wording preserved and do not determine partner slots. Values use defensively copied Jackson JSON nodes; collections are copied to immutable lists. No mappings, persistence, or lifecycle behavior were introduced.
- **Tests:** Six focused tests cover distinct partner/couple attribution, input value and provenance/context preservation, six distinct states, missing/absent information, unresolved attribution and explicit labels, immutable collections/values, and rejection of cross-subject attribution and duplicate input identifiers.
- **Verification:** `mvnw.cmd -Dtest=ClinicalCaseModelTests test` passed (6 tests, 0 failures/errors). `mvnw.cmd test` passed (41 tests, 0 failures/errors). Maven compiled with `--release 21`; the available runtime in this environment was Temurin 25.0.5.
- **Scope:** No specifications, implementation plan, graph assets, dependencies, or other task statuses were changed.

### TASK-009 — Preserving clinical information states

- **Status:** Complete — implementation and acceptance criteria verified.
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

#### TASK-009 completion report

- **Model:** Extended `ClinicalInput` with an optional verbatim unit string and optional defensively copied JSON reference range. Numeric values remain generic JSON nodes; `ClinicalInput.decimalValue(BigDecimal)` constructs arbitrary-precision `DecimalNode` values without float/double conversion. The original six information states remain unchanged.
- **Validation:** Added deterministic, non-mutating validation results and issues identifying input ID, field, code, and message. Validation reports repeated input IDs, subject/container mismatches, non-finite numeric JSON values, and absent unit/reference-range metadata for numeric nodes. It does not parse text labels as numbers, infer whether a unit is required, interpret ranges, alter states, or modify supplied values. Duplicate/conflicting records remain in their original containers; identity duplicates produce issues rather than deduplication.
- **Tests:** Focused tests cover all six states and attribution forms, exact decimal scale, unit/range preservation, missing unit/range reporting, non-finite numbers, text values not treated as measurements, structural issues, repeated/conflicting records, provenance, and immutability.
- **Verification:** With Temurin Java 21.0.13.1, `mvnw.cmd -Dtest=ClinicalCaseModelTests test` passed (10 tests, 0 failures/errors), and `mvnw.cmd test` passed (45 tests, 0 failures/errors).
- **Scope:** No dependencies, graph assets, specifications, implementation-plan content, mappings, persistence, API, or other task statuses were changed.

### TASK-010 — Adding approved clinical-input mappings

- **Status:** Complete — owner approval recorded and implementation acceptance criteria verified.
- **Readiness:** Ready.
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

#### TASK-010 completion report

- **Owner approval:** On 2026-12-22, the project owner explicitly approved the V1 Clinical Input-to-Graph Mapping Approval Package and the catalog-creation corrections. The approved catalog is `infertility-debugger-backend/src/main/resources/mappings/clinical-input-to-graph-v1.json`.
- **Catalog:** Version 1.0.0 contains 22 mapped graph-node entries, 10 explicit unmapped entries, and two separate E052/E053 condition-field associations. `OUT_OF_CONTRACT` is returned for keys absent from the V1 catalog; it is not stored as a catalog-entry status. The retired `context.energy_availability` key is not an alias.
- **Registry:** Added immutable catalog and lookup models, local resource/schema loading, Draft 2020-12 structural validation, unique-key/count validation, graph-node and condition-field reference validation, deterministic graph-node lookup, and separate condition-field metadata lookup. Condition information-state descriptions remain catalog data and are not executed by the registry. Catalog validation is required for application startup.
- **Tests:** Added focused tests for approved and unmapped lookups, out-of-contract keys, the replacement energy-context key, multiple targets, condition-field separation, invalid catalog structures and graph references, and non-mutating lookup with repeated/conflicting input records. Added startup coverage proving the registry is loaded with the application. Existing graph loader and validator tests remain intact.
- **Verification:** With Temurin Java 21.0.13.1 and Maven 3.10.2, `mvnw.cmd "-Dtest=MappingRegistryTests,MappingRegistryStartupTests" test` passed (12 tests, 0 failures/errors), and `mvnw.cmd test` passed (57 tests, 0 failures/errors). `git diff --check` passed. Maven required the process-local `MAVEN_USER_HOME` and `MAVEN_OPTS=-Duser.home=...` settings to access the existing user cache; no project build configuration was changed.
- **Scope:** No graph, graph schema, source registry, source documents, dependencies, POM, Java case/input model, frontend, or unrelated task status was changed. TASK-011 remains Blocked.

### TASK-011 — Evaluating approved conditions and relationships

- **Readiness:** Complete. Final acceptance confirmed all TASK-011 criteria. Investigation consideration/performance, result availability and qualified recorded results remain fail-closed in TASK-011 pending TASK-015 authority. E045–E049 sufficient-completion and couple-level aggregation remain future-owned; those target outcomes must remain unresolved and do not authorize an aggregation implementation in this task.
- **Project Owner-approved task-boundary decision:** 2026-12-22. TASK-011 owns generic relationship/condition evaluation, mapping-status preservation, evaluation outcomes and complete graph/input traceability. TASK-012 owns traversal reachability states. TASK-014 owns candidate aggregation and D7.4 parallel-candidate presentation. TASK-015 owns investigation discovery, investigation-to-target mappings and result interpretation. TASK-016 owns complete assessment explanation assembly.
- **Objective:** Implement generic condition and relationship evaluation using only approved semantics.
- **Description:** Implement approved operators and relationship outcomes, preserving edge direction, relevance, subject applicability, graph/evidence metadata, original input identity and mapping status, and separate evaluation status versus clinical outcome. E052/E053 must use generic condition evaluation based on approved field mappings; do not special-case their edge IDs or hardcode disease-specific switches.
- **Dependencies:** TASK-009, TASK-010, and the owner-approved V1 Relationship Eligibility Policy (D1–D7).
- **Specification references:** [Graph Evaluation Semantics](specifications/02-reasoning-engine/graph-evaluation-semantics.md); [Reasoning Engine Requirements](specifications/02-reasoning-engine/reasoning-engine-requirements.md); `task-011-relationship-eligibility-decision.md`; `task-011-graph-relationship-applicability-assessment.md`; approved `task-011-v1-relationship-eligibility-policy.md` and JSON/schema artifacts.
- **Implementation-plan references:** Sections 5.5–5.6 and 16.3–16.5.
- **Components:** Condition evaluator and relationship evaluator.
- **Affected/expected files:** Backend `reasoning` classes and unit tests.
- **Expected outcome:** Generic evaluator returns approved outcomes with reasons and provenance, while unresolved semantics remain explicit.
- **Acceptance criteria:** (1) Generic approved relationship and condition evaluation is graph-driven, including edge-specific subject eligibility and approved `present` condition behavior and LG001 `OR` behavior. (2) Mapping status (`MAPPED`, `UNMAPPED`, `OUT_OF_CONTRACT`), eligibility disposition, processing status and the five clinical outcomes (`Satisfied`, `Not satisfied`, `Indeterminate`, `Not evaluable`, `Unsupported`) remain distinct. Mapping failure is never `Not satisfied`. (3) Every meaningful edge result retains edge identifier, directed source/target nodes, relationship type, graph-authored description/qualification, conditions and condition result, embedded graph evidence or complete references, original input IDs, subject attribution, information states, provenance and timing. (4) Person evidence stays with the same explicitly identified partner; couple evidence remains couple-attributed; partner records are never transferred, merged, duplicated or re-attributed for E045–E049. (5) Unresolved or ambiguous input subject/applicability produces `Indeterminate`; unresolved eligibility/scope semantics produce `Unsupported`; known inapplicability under an approved rule produces `Not evaluable`; none becomes `Not satisfied`. (6) E045–E049 are parameterized tests for `ELIGIBLE_COUPLE`, couple target scope, both approved partner-to-couple combinations, separately retained partner records and unresolved couple targets; no aggregation formula or unexplained-infertility outcome is introduced. (7) E042 retains actual specimen-provider attribution and never infers partner identity from graph labels. (8) Investigation identity, consideration/performance, result availability and actual recorded result remain distinct; performance is not a finding and absent mappings/results remain `Unsupported` or unresolved. (9) Repeated/conflicting records remain separate and repeated evidence is not double-counted. (10) Structural-only and unresolved-policy edges do not emit patient-specific findings or negatives. (11) Unsupported/unresolved semantics fail closed and graph evidence/provenance remain traceable. (12) Traversal reachability is not represented as a clinical outcome and is not implemented here.
- **Tests and verification commands:** Add tests from the approved semantics and mapping fixtures; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Candidate ranking, disease-specific algorithms, or invented condition-field mappings.
- **Completion conditions:** Required mappings and eligibility decisions are approved and all outcome tests pass; otherwise remain Blocked. Sufficient-completion and aggregation semantics for E045–E049 remain explicitly future-owned and unresolved; no V1 result may establish the couple-level unexplained-infertility target without that authority.
- **Complexity:** Large.

### TASK-012 — Traversing graph paths with provenance and cycle control

- **Readiness:** Complete. Deterministic traversal, path provenance, cycle control, policy loading and the E001/E016 integration tests are implemented and verified. Final acceptance evidence: complete actual-cycle fixtures for E006-E007-E011-E006 and E006-E008-E012-E006, independent converging paths, identical/distinct input provenance, path identity, and E001/E016/PCOS boundary tests pass; full backend suite reports 87 tests with 0 failures/errors/skipped.
- **Objective:** Propagate intermediate concepts only through approved upstream semantics and terminate safely on cycles.
- **Description:** Implement the deterministic worklist/queue model described in the approved plan. Seed only directly mapped concepts. Make derived concepts available only through explicit traversal-policy rules. Preserve every original input and separate path provenance, avoid counting repeated/correlated paths as independent support, and prevent a cycle from creating new or self-reinforcing conclusions. Distinguish unreached/not relevant, relevant-but-unresolved, and evaluated edges.
- **Dependencies:** TASK-010 Complete, TASK-011 Complete, TASK-035 Complete, and the approved TASK-012 traversal-propagation-policy v1 and controlled specification package. TASK-012 implementation requires separate Project Owner authorization.
- **Specification references:** [Graph Evaluation Semantics](specifications/02-reasoning-engine/graph-evaluation-semantics.md); [Explainability and Clinical Safety](specifications/02-reasoning-engine/explainability-and-clinical-safety.md).
- **Implementation-plan references:** Sections 5.6–5.7 and 6.
- **Components:** Graph traversal and path/provenance model.
- **Affected/expected files:** Backend reasoning traversal classes and focused graph-cycle fixtures/tests.
- **Expected outcome:** Deterministic, finite traversal that permits approved intermediate propagation without inventing relationship semantics.
- **Acceptance criteria:** An intermediate concept requires explicit propagation authorization in addition to a valid derived result and satisfied upstream outcome. Worklist ordering is deterministic. Same-subject attribution is mandatory. Unreached edges are not labeled Unsupported. Each path and original input is retained; revisiting a node does not create self-support. E001/E016 uses the explicit E001 rule only to make `OVULATORY_DYSFUNCTION` available to E016 for the same partner; E016 remains independently evaluated and PCOS is not established or seeded by E016. Tests use the actual cycles and preserve TASK-014's candidate aggregation boundary.
- **Tests and verification commands:** Test deterministic queue order, path separation, same-input deduplication, unreached/unresolved/evaluated distinctions, subject-preserving E001/E016 availability, and termination on the actual graph cycles; run `.\mvnw.cmd test` from `infertility-debugger-backend/` after implementation authorization.
- **Out of scope:** Changing approved traversal rules, graph content, candidate support counts, candidate aggregation, ranking, investigation discovery, or adding disease-specific relationship semantics.
- **TASK-011 boundary:** Processing vocabulary and traversal reachability states belong to TASK-012. TASK-011 must not encode traversal states as clinical outcomes.
- **Completion conditions:** The cycle discrepancy is resolved without silently editing the approved plan, and traversal tests pass.
- **Complexity:** Large.

> **Cycle discrepancy resolved by controlled change:** On 2026-12-21, the user approved correcting the example in the approved implementation plan's Section 5.7. It now identifies `E006 -> E007 -> E011 -> E006` and `E006 -> E008 -> E012 -> E006`, and clarifies that `E034` enters `GNRH` but is not part of a directed cycle. This records the authorized documentation correction; it does not change TASK-012's Blocked readiness or authorize implementation. TASK-012 additionally depends on TASK-035's completion and approval of the V1 traversal-propagation policy; E001 derivation does not itself grant traversal availability.

### TASK-013 — Evaluating logical groups

- **Readiness:** Complete. Graph-driven LG001 member resolution, provenance-bearing OR results, missing-member handling and unsupported-operator preservation are implemented and verified.
- **Objective:** Evaluate graph-declared logical groups generically from member outcomes.
- **Description:** Implement group resolution by declared member reference type and operator, limited to the approved LG001 `OR` behavior and deterministic precedence specified by the approved reasoning documents. Preserve but do not evaluate schema-valid unsupported operators.
- **Dependencies:** TASK-011 and TASK-012.
- **Specification references:** [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md); [Graph Evaluation Semantics](specifications/02-reasoning-engine/graph-evaluation-semantics.md).
- **Implementation-plan references:** Sections 5.6, 6, and 17.
- **Components:** Logical-group evaluator.
- **Affected/expected files:** Backend logical-group evaluator and tests.
- **Expected outcome:** Group results preserve target, operator, member references, evidence, and member provenance.
- **Acceptance criteria:** LG001 evaluates as declared from E014/E015; a group result is not itself a complete PCOS diagnosis; operators without approved V1 semantics remain explicit and unevaluated.
- **Tests and verification commands:** Add tests for LG001 `OR`, member-reference resolution, and unsupported-operator handling; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Adding group members/operators or inferring clinical criteria.
- **Completion conditions:** Group tests pass using graph-driven members and approved semantics.
- **Complexity:** Medium.

### TASK-014 — Aggregating provisional candidate presentation

- **Readiness:** Complete. Focused candidate aggregation tests and the complete backend suite verify the two-group presentation, contextual categories, LG001 deduplicated support, repeated/distinct input provenance, and the D7.4 unresolved UNEXPLAINED_INFERTILITY Group 2 override.
- **Objective:** Present candidates using the approved differential groups without scores or unsupported rankings.
- **Description:** Aggregate evaluated graph paths and logical-group results into the approved candidate groups and contextual categories. Preserve ties; do not use path counts, arbitrary scores, or probabilities.
- **Dependencies:** TASK-010–TASK-013.
- **Specification references:** [Differential Ranking](specifications/02-reasoning-engine/differential-ranking.md); [Explainability and Clinical Safety](specifications/02-reasoning-engine/explainability-and-clinical-safety.md).
- **Implementation-plan references:** Sections 5.8, 6, and 17.
- **Components:** Candidate aggregation.
- **Affected/expected files:** Backend candidate aggregation service and tests.
- **Expected outcome:** Provisional candidates are grouped and explained according to approved categories.
- **Acceptance criteria:** Supporting paths sharing inputs are not counted as independent support; candidates in a group remain tied unless an approved methodology states otherwise; uncertainty and out-of-scope limitations remain visible. Preserve D7.4: an abnormal individual result must not automatically suppress the parallel unresolved unexplained-infertility candidate; retain the individual possible cause and unresolved couple-level candidate as distinguishable candidates where applicable.
- **Tests and verification commands:** Add expected-state tests from approved reasoning fixtures; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Probabilities, weights, invented individual ranks, or confirmed diagnosis claims.
- **Completion conditions:** Approved candidate rules are implemented and expected-state tests pass.
- **Complexity:** Large.

### TASK-015 — Discovering investigations and graph coverage

- **Readiness:** Complete. Focused TASK-015 tests report 24 passed; the full backend suite reports 124 passed, 0 failures/errors/skipped. Mapping, lifecycle, authorization, subject isolation, clarification, coverage tie and provenance tests pass.
- **Objective:** Produce graph-supported investigation suggestions and coverage without inventing applicability or results.
- **Description:** Reverse-look applicable `assesses` relationships for relevant unresolved targets, preserve subject/applicability/performance/result states, and enumerate smallest graph-defined investigation-node combinations with ties.
- **Dependencies:** TASK-010–TASK-013; Project Owner acceptance of TASK-015 amendments and mapping artifacts recorded.
- **Specification references:** [Next-Step Prioritization](specifications/02-reasoning-engine/next-step-prioritization.md); [Graph Evaluation Semantics](specifications/02-reasoning-engine/graph-evaluation-semantics.md).
- **Implementation-plan references:** Sections 5.9, 6, 16.3–16.5, and 17.
- **Components:** Investigation discovery and graph coverage.
- **Affected/expected files:** Backend investigation/coverage services and tests.
- **Expected outcome:** Traceable suggestions and graph coverage alternatives without implied urgency, cost, or clinical optimality.
- **Acceptance criteria:** Only approved mappings/applicability/results are interpreted; absent results are not normal; no automatic repeat is proposed; equal-size coverage alternatives are tied.
- **Tests and verification commands:** Add approved mapping/result fixtures and coverage tests; run `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Creating mappings, interpreting graph prose as executable rules, or assigning urgency/cost.
- **TASK-011 boundary:** TASK-015 alone owns investigation-to-target mappings, investigation lifecycle distinctions and result interpretation. TASK-011 must retain investigation information fail-closed where approved authority is absent.
- **Completion conditions:** All required decisions are approved and investigation/coverage tests pass; otherwise remain Blocked.
- **Complexity:** Large.

### TASK-016 — Assembling explanations and evidence traceability

- **Readiness:** Complete. Accepted by the Project Owner on 2026-12-23. The full backend suite reports 171 passed, 0 failures/errors/skipped. Acceptance evidence is recorded in the implementation report below.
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
- **TASK-011 boundary:** TASK-016 owns assembly of complete explanations and overall-assessment evidence traceability. TASK-011 supplies graph context and input traces but does not assemble a complete assessment explanation.
- **Completion conditions:** Explanation tests verify all trace links and limitations.
- **Complexity:** Large.

#### TASK-016 implementation report

Implemented on 2026-12-23 under the Project Owner's approval of the design, sequence and rules below.

**Approved rules applied**

- Direct seeds group all inputs of one subject for one graph node, so conflicting records are evaluated together. This corrects `GraphTraversalEngine` (TASK-012 code), which previously evaluated each record alone and could report conflicting findings as satisfied.
- A logical group is evaluated per partner, and only when at least one member edge was reached for that partner.
- Unresolved investigation targets are the targets of `INDETERMINATE` edges plus ordinary Group 1 and Group 2 candidates, for the same partner only. The unresolved couple-level candidate is excluded.
- Unexplained infertility is presented only when at least one of E045–E049 was reached for the case; otherwise it is omitted under DR-031. This corrects `CandidateAggregator` (TASK-014 code), which previously presented it for every case, including an empty one.
- Every investigation record is validated before traversal, mapping and discovery. A contradictory lifecycle is rejected with `IllegalArgumentException` whether its input key is mapped, unmapped or outside the catalog. This is an input error, not an `INDETERMINATE` outcome.
- `AVAILABLE_LOCALLY` is the only recognized source status. Any other, missing, empty or malformed status is reported as incomplete. A missing location does not override the recorded status and is reported separately.

**Behaviors confirmed at acceptance**

- An investigation recorded as `NOT_PERFORMED` may reach one of E045–E049 and keep unexplained infertility as a provisional, unresolved Group 2 candidate without support. Its lifecycle state stays visible (`ExplanationBuilderTests.notPerformedInvestigationKeepsUnexplainedInfertilityUnresolvedWithoutSupport`).
- An investigation recorded as `NOT_APPLICABLE` may omit lifecycle details and is not rejected for that reason (`ExplanationBuilderTests.notApplicableInvestigationMayOmitLifecycleDetails`).

**Acceptance evidence**

| Criterion | Evidence |
|---|---|
| Unreached edges are distinguishable from unsupported/unresolved and evaluated edges | `ExplanationBuilderTests.unreachedUnresolvedAndEvaluatedEdgesStayDistinctPerPartner` |
| Every explanation links to the original input and graph evidence | `ExplanationBuilderTests`: `everyReachedTraceLinksToOriginalInputsAndGraphEvidence`, `candidateLinksToOriginalInputMappingEdgeAndEvidence`, `derivedConceptKeepsItsUpstreamChain`, `investigationExplanationKeepsTargetEdgeEvidenceAndLifecycleSeparate`. The couple-level candidate links to the input that reached one of E045–E049 (`coupleCandidateExplainsItsUnresolvedPolicyRelationships`). |
| Evidence availability limitations remain explicit | `ExplanationBuilderTests.evidenceLimitationsAreExplicitAndNeverChangeOutcomes`; `SourceRegistryTests.onlyAvailableLocallyIsRecognizedAsAvailable` |
| Traceability across multiple paths (required tests) | `ExplanationBuilderTests.equalResultsFromDifferentPathsStaySeparate`; `AssessmentServiceTests.distinctPathsToAGroupMemberAreEvaluatedSeparately` |
| Conflicts and partner separation (approved rules) | `GraphTraversalEngineTests`: four conflict, repetition and partner tests; `AssessmentServiceTests`: empty case, per-partner LG001 and per-partner targets |
| Unexplained infertility relevance (DR-031) | `CandidateAggregatorTests`: `unexplainedInfertilityIsOmittedWhenNoneOfItsRelationshipsWasReached`, `eachUnexplainedInfertilityRelationshipCanMakeTheCandidateRelevant`; `AssessmentServiceTests.unexplainedInfertilityIsOmittedUnlessOneOfItsRelationshipsIsReached` |
| Investigation record validation | `AssessmentServiceTests`: `contradictoryInvestigationRecordsAreRejectedWhateverTheirMappingStatus`, `contradictoryRecordsAreRejectedBeforeTraversalAndDiscovery`, `indeterminateFindingsCompleteNormallyAndAreNotValidationFailures`; `ExplanationBuilderTests.validUnmappedInvestigationRecordsStayVisibleWithTheirMappingStatus` |

**Known limits**

- LG001 cannot be reached with the V1 mappings, because E014 and E015 have no mapped or derived source. Its integration is verified with synthetic edge results.
- Every V1 target has a single approved investigation, so tied coverage is verified with a synthetic mapping catalog.
- Limitations are codes. Doctor-facing wording still requires approval (Explainability and Clinical Safety, section 15).

### TASK-017 — Specifying the stateless REST API contract

- **Readiness:** Complete. Accepted by the Project Owner on 2026-12-23. `rest-api-contract.md` is Approved.
- **Objective:** Define one approved request/response contract for stateless assessment evaluation.
- **Description:** Create the focused API contract specification for a complete subject-attributed case request and complete assessment response. Define errors, validation, CORS/local boundary, and evidence/coverage/explanation payload responsibilities. Use no backend-generated case/assessment IDs, retrieval GET endpoints, repositories, or persistence; the client-supplied `caseId` is only echoed (owner decision, 2026-12-23). Define report/export request lifecycle only to the level allowed by approved reporting decisions.
- **Dependencies:** TASK-008–TASK-016, TASK-031, and approval of required request/output semantics.
- **Specification references:** [Patient and Couple Case Model](specifications/01-domain/patient-and-couple-case-model.md); approved reasoning specifications; API and security/privacy scope established by TASK-031.
- **Implementation-plan references:** Sections 3–4, 9–10, 14, and 16.4.
- **Components:** API contract specification.
- **Affected/expected files:** `app-specification/specifications/03-backend/rest-api-contract.md`; update the existing specification index only as that document is drafted/approved.
- **Expected outcome:** Approved, testable API contract for full-case evaluation and stateless report input.
- **Acceptance criteria:** Reassessment resubmits the entire updated case; response contains the complete agreed assessment; Angular owns current case/result state; no server-side retrieval or persistence is implied.
- **Tests and verification commands:** Specification review against the plan and approved domain/reasoning documents; no build command.
- **Out of scope:** Implementing controllers/DTOs, adding IDs or persistence, and deciding report formats not yet specified.
- **Completion conditions:** Contract is reviewed and explicitly approved before TASK-018 or TASK-025.
- **Complexity:** Medium.

#### TASK-017 drafting record

**Project Owner decisions, 2026-12-23**

- API-facing security and privacy requirements are part of the REST API contract (TASK-031 scope choice).
- The client supplies an opaque `caseId`. The backend validates that it is present and echoes it; it does not generate, persist, look up or trust it. This replaces the earlier "no case IDs" wording, which now applies to backend-generated identifiers.
- Duplicate input identifiers, contradictory partner attribution and contradictory investigation lifecycles are rejected with `400` and field-level errors. Unmapped inputs and missing units or reference ranges are accepted.
- The default CORS origin is `http://localhost:4200`, configurable and never a wildcard.

**Project Owner review decisions, 2026-12-23**

- `NOT_APPLICABLE` investigations state `KNOWN_NOT_APPLICABLE` and may omit all performance and report details. This satisfies Clinical Input Model Section 13.1 without amendment.
- Discovery semantics are unchanged. Unresolved targets are always returned and suggestions are never invented. Asking the doctor about applicability is deferred to TASK-019.
- Every lifecycle combination is classified as valid or invalid (contract Section 5.7.3), and invalid ones return `400`.
- The optional `valueAsRecorded` field preserves the original decimal text and must equal `value`.
- Dates and cycle day are free text in V1, not validated or used for temporal reasoning.
- Unit support is documented as partial.

**Project Owner acceptance, 2026-12-23**

- Lifecycle rules L9–L14 are approved API validation rules. `UNKNOWN` performance with `UNKNOWN` availability stays invalid in V1. Omitted availability means only that nothing was stated.
- `valueAsRecorded` accepts an unambiguous decimal comma, such as `5,20`; ambiguous text such as `1,234` is rejected.
- `referenceRange` is an optional object with `low`, `high`, `unit` and `text`. Differing unit texts are reported without deciding equivalence.
- The remaining `CIN-015` and `REQ-006` limitations are accepted for V1.

**Differences TASK-018 must close (backend unchanged by TASK-017)** — all closed by TASK-018 on 2026-12-23

- The lifecycle validator enforces L1–L7, and L8 only when a lifecycle is supplied. It accepts 420 of the 1,632 invalid combinations (rules L9–L14).
- `ExplanationBuilderTests.notApplicableInvestigationMayOmitLifecycleDetails` accepts a record without any lifecycle, which L8 rejects. Its second record, with `KNOWN_NOT_APPLICABLE` only, stays valid.
- `ClinicalInput` has no `valueAsRecorded`, and its `referenceRange` accepts any JSON. A blank unit or an empty range is not reported as missing, and differing unit texts are not reported.
- Duplicate identifiers and attribution mismatches are reported but not rejected, and the server is not configured to listen on loopback only.

**Acceptance evidence**

| Acceptance criterion | Contract location |
|---|---|
| Reassessment resubmits the entire updated case | API-002 |
| The response contains the complete agreed assessment | Section 7; API-011, API-024, API-025, API-031 |
| Angular owns current case and result state | API-003 |
| No server-side retrieval or persistence is implied | API-001, API-003, API-005, API-012, API-041 |
| Invalid combinations are defined completely | Sections 5.7.2 and 5.7.3; API-018, API-054 |

**Outstanding limitations for future work** (contract Section 14)

- `CIN-015` is met only in part: unit equivalence or incompatibility is not determined, and some missing units are not detected.
- `REQ-006` is met only in part: no interpretation relative to the laboratory range is presented.
- Dates and cycle day are free text without temporal reasoning.
- Doctor-facing wording still requires approval.

> **Backend-specification scope decision recorded:** On 2026-12-21, the user approved folding the standalone backend-functional-requirements document into the approved plan and focused behavior specifications. The stateless REST API contract remains required; the separate security/privacy specification remained Planned at that time; its scope was decided on 2026-12-23 (TASK-031).

### TASK-018 — Implementing stateless assessment API

- **Status:** Complete. Accepted by the Project Owner on 2026-12-23. See the completion record below.
- **Readiness:** Dependencies complete (TASK-016, TASK-017, TASK-031). Implementation plan approved by the Project Owner on 2026-12-23.
- **Objective:** Expose the approved evaluation operation through Spring MVC.
- **Description:** Implement explicit request/response DTOs and API handling exactly as specified. Validate complete requests, invoke the assessment service, return complete results and field-level errors, and avoid logging clinical inputs.
- **Dependencies:** TASK-016, TASK-017, TASK-031.
- **Specification references:** Approved REST API contract and the security/privacy outcome approved through TASK-031.
- **Implementation-plan references:** Sections 9, 13–14, and 17.
- **Components:** Backend API and DTOs.
- **Affected/expected files:** Backend `api` classes, DTOs, validation/error handling, and API tests.
- **Expected outcome:** Local, stateless assessment API with no backend case or assessment storage.
- **Acceptance criteria:** Contract tests confirm full-case evaluation and complete response; invalid request details are explicit; no GET retrieval, generated IDs, persistence, clinical-data logging, or stack-trace response is added; approved local-boundary and privacy requirements are met.
- **Tests and verification commands:** Run API/controller tests and `.\mvnw.cmd test` from `infertility-debugger-backend/`.
- **Out of scope:** Frontend integration, report formats, databases, and unapproved API fields.
- **Completion conditions:** Contract tests and full Maven tests pass.
- **Complexity:** Large.

#### TASK-018 completion record

**Implemented**

- `POST /api/assessments/evaluate` in the backend `api` package, with explicit request and response DTOs. It reads raw JSON strictly, validates in the two contract stages, and calls the existing `AssessmentService` once.
- The domain lifecycle validator enforces L1–L14, so `AssessmentService` also rejects invalid records when it is called without the API. A `NOT_APPLICABLE` record without a lifecycle is recognized as an investigation by its approved mapping.
- `ClinicalInput` carries `valueAsRecorded`. Blank units, empty ranges and differing unit texts are reported as validation issues.
- `AssessmentExplanation` also exposes its existing logical-group traces, so that every evaluated group is returned.
- Structured errors apply only to paths under `/api`. They are logged with status and code only; an unexpected failure also logs the exception type and code locations, never its message.
- The server binds to `127.0.0.1`. Startup fails for a non-loopback address, for a separate management port, and for an allowed origin that is not one exact origin. `/actuator/health` returns only its status, and no other Actuator endpoint is available.

**Project Owner conditions, 2026-12-23**

- `ExplanationBuilderTests` was updated as approved: an investigation marked `NOT_APPLICABLE` must state `KNOWN_NOT_APPLICABLE`.
- Non-API routes keep the framework's own error handling and are outside the contract.
- The knowledge graph, clinical mappings and reasoning semantics are unchanged, and no dependency was added. The only specification change is the example correction below.

**Project Owner acceptance, 2026-12-23**

Acceptance was given on condition that a limited close-out review passed. The review found:

- Contract Section 11.2 was corrected as authorized: the outdated remark about `valueAsRecorded` was removed and the `p1-tsh` record was added to the example. No requirement changed, and all nine JSON examples parse.
- Explicit `null` and omission behave as API-007 requires. One discrepancy was corrected: an `evaluationContext` supplied as `{}` was returned as `null` instead of the request value (contract Section 7.1).
- Logical-group results are required by contract Sections 7.1 and 7.8. The response contains exactly the groups that were evaluated.

**Verification**

- `./mvnw.cmd test -DforkCount=2 -DreuseForks=true`: 251 tests, 0 failures, 0 errors, 0 skipped (171 before this task).
- The rule list of all 1,920 lifecycle combinations was compared with an independent implementation of the contract rules: no difference.
- The application was started with development tooling active and checked over HTTP: one listener on `127.0.0.1`, no access through an external address, and no submitted value in the log.

**Acceptance evidence** (contract Section 12)

| # | Criterion | Evidence |
|---|---|---|
| 1 | Complete case returns every section | `AssessmentApiTests.completeCaseReturnsEverySection` |
| 2 | `caseId` unchanged, required, not used for lookup | `completeCaseReturnsEverySection`, `structuralErrorsAreReportedTogetherWithTheirPaths`, `protocolErrorsAreStructuredForEveryApiPath` |
| 3 | Independent and repeatable requests | `requestsAreIndependentAndRepeatable`, `repeatedAssessmentsAreWrittenIdentically` |
| 4 | Six states echoed, none invented | `everyInformationStateIsEchoedAndNoneIsInvented` |
| 5 | Exact decimals, unit, range, provenance | `decimalsAndRangesAreReturnedExactlyAsReceived`, `completeCaseIsReadWithoutLoss` |
| 6 | Missing unit or range returns 200 with issues | `missingUnitsAndDifferingUnitTextsAreReportedWithoutInterpretation` |
| 7 | Duplicate identifiers | `duplicateIdentifiersAreRejectedAcrossTheWholeCase`, `duplicateIdentifiersAndAttributionErrorsReturnTheirPaths` |
| 8 | Attribution errors | `contradictoryAttributionIsRejectedAndNotReassigned` |
| 9 | Complete lifecycle matrix, three mapping statuses | `InvestigationLifecycleMatrixTests`, `lifecycleMatrixIsEnforcedOverHttp`, `everyLifecycleCombinationGetsTheApprovedVerdict`, `serviceEnforcesTheCompleteLifecycleMatrixWhateverTheMappingStatus` |
| 10 | Errors reported together, nothing evaluated | `contradictionsAreReportedTogetherButOnlyAfterTheStructureIsValid`, `rejectedRequestsAreNeverEvaluated` |
| 11 | Unknown and duplicate properties; null equals omission | `malformedJsonAndDuplicatePropertiesAreRejected`, `explicitNullGivesTheSameAssessmentAsOmission`, `explicitNullMeansNotSuppliedOnlyForPropertiesAndIsKeptInsideAValue` |
| 12 | Unmapped and out-of-catalog inputs | `unmappedInputsAreKeptWithTheirStatus` |
| 13 | Unresolved outcomes are not errors | `unresolvedOutcomesAreResultsAndNotErrors` |
| 14 | 54 edges per subject, statuses distinguishable | `ResponseAssertions.assertConsistent`, `actualOutcomesStayDistinguishable` |
| 15 | All references resolve, edges carry evidence | `ResponseAssertions.assertConsistent`, `logicalGroupKeepsItsUnreachedMemberWithoutATrace` |
| 16 | Empty case; unexplained infertility | `emptyCaseIsAssessedWithoutCandidates`, `unexplainedInfertilityAppearsOnlyWhenOneOfItsRelationshipsWasReached` |
| 17 | Tied coverage; no score | `equallySmallCoverageAlternativesAreAllTied`, `responsesContainNoScoreOrInterpretationProperty` |
| 18 | Suggestions only when recorded | `investigationsAreSuggestedOnlyWhenRecordedAsNotPerformed` |
| 19 | Error responses reveal nothing | `ApiFailureTests`, `nothingSubmittedIsLoggedOrRepeatedInErrors`, live run with devtools |
| 20 | Logs contain nothing submitted | `nothingSubmittedIsLoggedOrRepeatedInErrors`, `unexpectedFailuresRevealNothing`, live run with devtools |
| 21 | Loopback only; nothing stored | `defaultServerIsReachableOnlyThroughLoopback`, `evaluationUsesNoSocketAndWritesNoFile`, `noSessionOrCookieIsCreated`; no database dependency |
| 22 | CORS | `corsAllowsOnlyTheConfiguredOrigin`, `wildcardOriginStopsTheApplication`, `inexactOriginsPreventStartup` |
| 23 | Timestamps | `timingIsReturnedButNeverChangesTheEvaluation` |
| 24 | Assessment-level codes; evidence limitation changes nothing | `ResponseAssertions.assertConsistent`, `unregisteredEvidenceIsReportedWithoutChangingTheAssessment` |
| 25 | No outbound connection | `evaluationUsesNoSocketAndWritesNoFile` (JVM socket events) |
| 26 | Names, single operation, no excluded fields or wording | `evaluationIsTheOnlyApplicationOperation`, `contractExampleProducesTheDocumentedResponse`, `responsesContainNoScoreOrInterpretationProperty`, and review of the DTOs |
| 27 | `NOT_APPLICABLE` investigations | `documentedLifecycleExamplesBehaveAsDescribed`, `notApplicableInvestigationMustStateItsApplicability` |
| 28 | `valueAsRecorded` accepted and rejected forms | `originalDecimalTextMustBeUnambiguousAndEqualToTheValue`, `originalDecimalTextChangesNothingButItsEcho` |
| 29 | `valueAsRecorded` changes only its echo | `originalDecimalTextChangesNothingButItsEcho` |
| 30 | Timing changes no evaluation | `timingIsReturnedButNeverChangesTheEvaluation` |
| 31 | Unit and range reporting without interpretation | `missingUnitsAndDifferingUnitTextsAreReportedWithoutInterpretation`, `ReferenceRangeIssueTests` |
| 32 | Decimal comma and thousands separators | `originalDecimalTextMustBeUnambiguousAndEqualToTheValue` |
| 33 | Any subset of a range | `anySubsetOfAReferenceRangeIsReturnedWithNothingAdded` |
| 34 | Empty or unit-only range | `anySubsetOfAReferenceRangeIsReturnedWithNothingAdded`, `ReferenceRangeIssueTests` |
| 35 | Differing unit texts | `missingUnitsAndDifferingUnitTextsAreReportedWithoutInterpretation`, `ReferenceRangeIssueTests` |
| 36 | `UNKNOWN` performance with omitted availability | `documentedLifecycleExamplesBehaveAsDescribed` |

**Remaining limitations**

- The accepted V1 limitations in contract Section 14 still apply.
- Logical groups, tied coverage and cycle boundaries cannot be produced by the V1 mappings or catalog through a request, so their response form is tested with synthetic results.
- Requests rejected by the web server before they reach the application, such as an invalid HTTP request line, receive the web server's own error page.
- The API has not been used from a browser client; that belongs to TASK-025.

### TASK-019 — Specifying consolidated frontend workflows

- **Readiness:** Complete. The TASK-019 contribution was approved by the Project Owner on 2026-12-23. The consolidated specification was approved with TASK-021 on the same day.
- **Objective:** Define approved user workflows before implementing user-facing behavior.
- **Deferred from TASK-017:** Define how the doctor is asked about investigation applicability. The workflow must not fill in applicability or present an unresolved target as a suggestion.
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

#### TASK-019 drafting record

**Project Owner decisions, 2026-12-23**

- **D1:** V1 supports starting an empty case, loading any of the seven built-in vignettes, and editing a loaded vignette. No file import, case saving, backend persistence or browser storage.
- **D2:** The doctor starts the first assessment. Afterwards every confirmed change triggers reassessment of the complete case. The previous result is marked stale immediately, and an earlier response never replaces a result of a newer case revision. Nothing is submitted on keystrokes or incomplete edits.
- **D3:** Applicability is recorded per investigation and relevant partner, with nothing preselected. Unanswered, `UNKNOWN`, applicable and not applicable stay distinct, and performance is asked separately. Applicability and suggestions are not invented from vignettes, and an unresolved target is not presented as an actionable suggestion merely because it exists in the graph.
- **D4:** Correct, Add another and Remove are distinct actions. Separate records are never silently merged or overwritten.
- **Labels:** The primary doctor-facing labels are Female partner, Male partner and Couple. The doctor identifies the partners explicitly when creating a case, and the interface associates them with the unchanged neutral internal identifiers. The association is never inferred.

**Project Owner decisions after the clarification review, 2026-12-23**

- **Labels, extended:** Each person is labeled Female partner, Male partner or Not specified, with nothing preselected. Both may have the same label; only then are A/B suffixes shown, as purely visual identifiers. This replaces the drafted limitation to one female and one male partner, which the approved case model does not contain.
- **Availability:** Clinical inputs are presented neutrally. Neither partner's section is prepopulated, and relevance or applicability is not inferred from labels. Approved subject scopes and mappings are followed. Any future partner-specific restriction needs a separately approved, versioned specification.
- **Workflow requirements:** FWF-006, 012, 019, 021, 033, 037, 068, 076, 084, 087 and 091 are approved with the wording and acceptance-criteria corrections from the clarification review.

**Project Owner final approval, 2026-12-23**

- The TASK-019 contribution is approved with all 70 requirements (FWF-001 to FWF-091, not numbered consecutively) and 31 acceptance criteria, including FWF-045 and FWF-046.
- The approval covers this contribution only. It does not approve the consolidated specification or authorize TASK-020, TASK-021 or frontend implementation.
- Open points are listed in Section 13 of the specification. The TASK-025 identifier wording was clarified on 2026-12-23. The frontend directory discrepancy remains a prerequisite for TASK-022.

No approved domain model, API contract, mapping or reasoning behavior changes. The requirements and their sources are in the [consolidated frontend specification](specifications/04-frontend/frontend-workflows-input-and-results.md).

### TASK-020 — Specifying clinical search and input

- **Readiness:** Complete. The TASK-020 contribution was approved by the Project Owner on 2026-12-23. The consolidated specification was approved with TASK-021 on the same day.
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

#### TASK-020 decision record

**Project Owner decisions, 2026-12-23**

- **I1:** The specification contains a presentation table for all 32 approved inputs, with doctor-facing names, descriptions and search terms. It stays separate from the input catalog and the knowledge graph, which are not modified for presentation needs.
- **I2:** One free-text field, "Other information", for information without an approved input. It is reported as `OUT_OF_CONTRACT`, preserved, excluded from graph-based assessment, and carries a warning against entering patient names or contact details.
- **I3, with clarification:** The doctor-facing choice "Result reported" is submitted as `POSITIVE`. In this context `POSITIVE` means exclusively that an investigation result was explicitly reported. It is never interpreted or displayed as an abnormal result, a positive clinical finding or a clinically significant outcome. The reported result is preserved separately and unchanged. This is a representation convention only: no clinical interpretation, result mapping, graph support or change to backend evaluation.
- **I4:** Every recorded item has an explicitly selected origin, with nothing preselected or inferred. "Not established" is submitted as `UNRESOLVED`.

**Additional Project Owner requirements, 2026-12-23**

- **A1:** Cycle details do not determine the menstrual classification; the doctor selects it.
- **A2:** Numbers are recordable without a unit or reference range and are not interpreted.
- **A3:** Dates without times stay dates; no timestamps are invented.
- **A4:** Changing a state does not silently erase the value.
- **A5:** Recording a result does not create an investigation record, or the reverse.
- **A6:** Input discovery and recommendations do not depend on partner labels, earlier findings or previous results.
- **A7:** Permitted subject scopes are defined: individual person, couple and specimen provider.
- **A8:** Correcting, duplicating and removing records is defined.
- **A9:** Missing, unsupported and unmapped information is handled without inventing clinical meaning.
- **A10:** All seven vignettes are represented by their stated facts only.

**Final Project Owner decisions, 2026-12-23**

- **C1:** Records the doctor creates start without an origin. Built-in vignette records may carry `UNRESOLVED`, because their source is unknown.
- **C2:** `NEGATIVE` is offered for exactly nine inputs: eight findings (Reported absent) and the pregnancy test (Negative). The six backend states are unchanged. Contradictory states and values are handled by explicit validation, never by erasing a value, and missing answers the API needs are communicated.
- **C3:** Pregnancy test result and polycystic ovarian morphology are intentional exceptions to "Result reported".
- **C4:** Duplication in A8 means Add another, which creates an empty independent record. V1 does not copy records.
- **C5:** The age in vignette 1 is recorded as 29.
- **C6:** "Information reported" is approved for non-investigation information. Its difference from the Clinical Input Model is recorded as a V1 representation limitation; the model is unchanged.
- **C7:** FCI-003, FCI-005, FCI-022, FCI-037, FCI-064, FCI-071 and FCI-092 are included. FCI-064 is a V1 limitation. Backend validation constraints are preserved.
- **C8:** The field name `reportedDetails` is approved.
- **C9:** The vignette representation choices in Section 26.1 are approved.
- **C10:** The names, descriptions and search terms are approved, with the state labels as corrected by C2.

**Unresolved matters kept open**


- The Clinical Input Model, the REST API contract example and Next-Step Prioritization Section 4.4 do not agree on the meaning of `POSITIVE` for a reported result. Decision I3 does not resolve this. The conflict is recorded in Section 19.4 of the [consolidated frontend specification](specifications/04-frontend/frontend-workflows-input-and-results.md) and must be resolved before any investigation result mapping is approved.
- Previously established diagnoses and treatments have no approved input concept.

**Verification, 2026-12-23**

- The 32 input keys, scopes and mapping flags match the approved mapping catalog, version 2.0.0. `NEGATIVE` is offered for exactly the nine approved inputs.
- The 62 vignette records match the assignment text, with no stated fact missing. The unmodified backend accepted all seven cases for either partner association and returned every state and value unchanged.
- The unmodified backend confirmed rules L4 and L8 as described in FCI-039.
- All 60 requirements have a source and an acceptance criterion. The approved TASK-019 requirements are unchanged.
- Specification work only: no build or automated test was run, and no code, API, graph or catalog was changed.

#### TASK-020 amendment: laboratory classification

Approved by the Project Owner on 2026-12-23. A doctor can record the LH, FSH, estradiol, AMH, prolactin and testosterone results as Low, Normal or Raised. The reported result is kept separately, and nothing is derived from a number or range. TASK-020 stays Complete.

Coordinated changes: Sections 16, 20.1, 26, 27 and 28.1 of the frontend specification; Clinical Input Model Section 6.5; REST API Contract Section 5.6; vocabulary registry 1.2.0; graph conditions of E011 and E013; and the mapping catalog, which represents a prolactin result as elevated only when it is recorded as raised.

#### TASK-020 amendment: user experience

Accepted by the Project Owner on 2026-12-25 with the [UX amendment](specifications/04-frontend/clinical-input-forms-amendment.md). The decisions above stay as the record of 2026-12-23. These changes govern now; TASK-052 to TASK-057 implemented them. TASK-020 stays Complete.

| Earlier decision | Now |
|---|---|
| I3, C3, C6: labels "Result reported" and "Information reported" | "Recorded". The meaning and the submitted state `POSITIVE` are unchanged. |
| C2: "Reported absent"; five other states offered for every input | "Present" and "Absent". A new record offers only the states that fit its input. All six backend states stay. |
| I4, C1: the origin must be chosen, with nothing preselected | The origin starts as "Not established", is never required and can always be changed. No other origin is preset or suggested. |
| A8, C4: "Add another" on a record | "Add information" adds a further, empty record and says that it does not replace the existing one. V1 still copies no record. |
| C2: the doctor chooses every state | The doctor chooses it for findings and the pregnancy test. For other inputs the form sets it from what was entered, never as absent or normal. |

### TASK-021 — Specifying assessment results interface

- **Readiness:** Complete. Approved by the Project Owner on 2026-12-23, including every requirement, message, label and acceptance criterion in Section 41.2.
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

#### TASK-021 drafting record

**Project Owner directions, 2026-12-23**

- **B1:** The absence of a suggestion is not presented as proof that no investigation is needed.
- **B2:** Provisional findings, unresolved information, missing information and available investigation suggestions are distinguished.
- **B3:** No clinical interpretations, ranking scores or investigation recommendations are invented.

The contribution is in Sections 29–41 of the [consolidated frontend specification](specifications/04-frontend/frontend-workflows-input-and-results.md). The decided wording is in its Section 41.2.

**Project Owner approval, 2026-12-23**

- Section 41.2 and criteria RS-1 to RS-32 are approved.
- Two limitations are accepted for V1 and stay visible in Section 41.1: no comprehensive structured findings against every candidate, and no comparison of numeric results with reference ranges.
- Added safeguard: Unexplained infertility stays contextual and explicitly unresolved (FAR-049).

> **Frontend-scope reconciliation recorded:** On 2026-12-21, the user approved consolidating the previously planned workflow, search/input, and results specifications into `frontend-workflows-input-and-results.md`. `implementation-plan.md` §16.4, the Draft index, and cross-references in approved domain/reasoning specifications reflect this choice. TASK-019–TASK-021 remain separate documentation work items for sections of that one specification; task statuses and implementation authorization are unchanged.

### TASK-022 — Initializing Angular in the existing frontend

- **Readiness:** Complete, 2026-12-23. Authorized by the Project Owner on that date, together with the first working prototype described below.
- **Objective:** Create the Angular application only in the owner-approved existing frontend directory.
- **Description:** Initialize the approved Angular 22 application in the owner-approved existing frontend directory, retain repository folder boundaries, and establish documented package scripts and baseline unit/build commands. Do not create a duplicate frontend directory or rename an existing folder to resolve the current plan/repository mismatch without approval.
- **Dependencies:** TASK-017, TASK-019–TASK-021. The scaffold, tooling and directory were approved on 2026-12-23.
- **Specification references:** [Constitution](constitution.md); approved API contract.
- **Implementation-plan references:** Sections 2, 8, 12, and 17.
- **Components:** Frontend scaffold.
- **Affected/expected files:** Generated Angular configuration and tests in `infertility-debugger-frontend/` only.
- **Expected outcome:** Buildable Angular 22 scaffold with repeatable test/build commands.
- **Acceptance criteria:** The scaffold is created only in the explicitly approved directory; no existing folder is renamed and no duplicate frontend is created; no application UX or clinical behavior is implemented prematurely.
- **Tests and verification commands:** From the approved frontend directory, run the scaffold's documented `npm test` and `npm run build`; both must pass.
- **Out of scope:** Backend API integration, clinical search, results UI, and unrelated dependency expansion.
- **Completion conditions:** Baseline Angular tests/build pass and commands are documented.
- **Complexity:** Medium.

#### TASK-022 readiness record (2026-12-23)

Nothing was created or installed. Checked: `infertility-debugger-frontend/` contains only `.gitkeep`. The local Node 24.18.0 and npm 11.16.0 meet the published requirement of Angular CLI 22.3.2 (Node 24.15 or later in the 24 line).

**Project Owner decisions, 2026-12-23**

- **Directory:** the existing `infertility-debugger-frontend/`. No differently named directory is created.
- **Tooling:** Angular 22 with npm, and no additional libraries for now.
- **First prototype (TASK-022 to TASK-024):** create a patient and couple case, enter the approved clinical information, record laboratory classifications, submit to the existing API, and show provisional findings, evidence, missing information and investigation suggestions.
- **Not in V1:** authentication, a database, case history, persistence, or unnecessary infrastructure.

#### TASK-022 completion evidence (2026-12-23)

- Angular 22.3 was generated in the existing `infertility-debugger-frontend/`. No other folder was created or renamed. The generated test and `npm run build` passed before any feature was added.
- `@angular/router` and `@angular/forms` were removed as unused. No library was added.
- Commands and local start are documented in `infertility-debugger-frontend/README.md`.

### TASK-023 — Implementing case and clinical-input workflows

- **Readiness:** Complete on 2026-12-24. The acceptance criteria are met with the evidence in the verification record below, under the Project Owner's final authorization of the same date.
- **Objective:** Implement approved case setup, subject-attributed input, search, and editing workflows.
- **Description:** Build the UI only from TASK-019 and TASK-020 requirements and the approved mapping/catalog. Preserve complete case state and submit updates without local medical reasoning.
- **Dependencies:** TASK-009, TASK-010, TASK-019, TASK-020, TASK-022, TASK-037.
- **Specification references:** Approved consolidated frontend workflow/input/results specification.
- **Implementation-plan references:** Sections 8 and 17.
- **Components:** Angular case, partner/couple, search, and input workflows.
- **Affected/expected files:** Angular feature components/services and focused tests under the frontend directory approved in TASK-022.
- **Expected outcome:** User can create/edit the current case with explicit subject and information-state data.
- **Acceptance criteria:** All inputs use approved catalog/mappings; no missing state is converted to negative; Angular retains current case state.
- **Tests and verification commands:** Run frontend unit tests and `npm run build` from the directory approved in TASK-022; exact scripts are established there.
- **Out of scope:** Assessment logic, result display, and API behavior not in the approved contract.
- **Completion conditions:** Workflow tests and build pass against approved specifications.
- **Complexity:** Large.

### TASK-024 — Implementing assessment results interface

- **Readiness:** Complete on 2026-12-24. The acceptance criteria are met with the evidence in the verification record below, under the Project Owner's final authorization of the same date.
- **Objective:** Render the complete assessment in accordance with approved safety and results requirements.
- **Description:** Display candidates, investigation suggestions, coverage, explanations, graph/evidence traceability, uncertainty, and limitations from the API response without recomputing clinical conclusions. For review sources, show the edge/source IDs, bibliographic metadata, evidence locator, and recorded external URL; support opening the URL without losing citation details. In V1 a source that cannot be reached fails in its own browser tab; the application does not monitor access (Project Owner, 2026-12-23).
- **Dependencies:** TASK-018, TASK-021, TASK-022, TASK-037.
- **Specification references:** Approved consolidated frontend workflow/input/results specification.
- **Implementation-plan references:** Sections 8–9 and 17.
- **Components:** Angular assessment/results interface.
- **Affected/expected files:** Angular results, evidence, investigations, coverage, and component tests under the frontend directory approved in TASK-022.
- **Expected outcome:** Complete, traceable assessment presentation.
- **Acceptance criteria:** Provisional language and limitation states are visible; no client-side duplicate medical reasoning or fabricated evidence is used. For the three selected review edges (E052, E055 and E056), source links open the recorded external URL; the citation stays visible if the source cannot be accessed. A local PDF fallback is allowed only after availability and rights are confirmed; PDFs are not bundled by implication.
- **Tests and verification commands:** Run frontend component tests and `npm run build` from the directory approved in TASK-022.
- **Out of scope:** Changing API or reasoning semantics and implementing report formats.
- **Completion conditions:** UI tests cover approved result states and build passes.
- **Complexity:** Large.

> **Source-opening decision recorded:** On 2026-12-21, the user approved URL-first opening for the review session. A local PDF is an optional fallback only when it is confirmed available and rights permit; PDF redistribution/bundling remains unapproved.

### TASK-025 — Integrating frontend with stateless assessment API

- **Readiness:** Complete on 2026-12-24. The acceptance criteria are met with the evidence in the verification record below, under the Project Owner's final authorization of the same date.
- **Objective:** Connect the complete current case to backend evaluation and retain the returned assessment in Angular state.
- **Description:** Submit the complete subject-attributed case, retain the full response, and reassess by resubmitting the updated case. Send the `caseId` and record identifiers the API contract requires (FWF-014), and add no other identifiers or server-side retrieval assumptions.
- **Dependencies:** TASK-018, TASK-023, TASK-024, TASK-037.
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

#### Project Owner directive on partner representation, TASK-023 to TASK-025 (2026-12-23)

- **P1:** The subjects of a case are fixed as Female partner, Male partner and Couple. The partner-identification step, the label choices, Correct labels and "Person not established" are removed.
- **P2:** Inputs are separated by section (frontend specification, Section 18). The section determines the subject.
- **P3:** Results and suggestions are shown under the subject the backend returned.
- **P4:** This change is frontend only. The later backend change is TASK-037. Female partner is always `PARTNER_ONE` and Male partner always `PARTNER_TWO`.
- **P5:** Unexplained infertility comes after all other candidates, and its safeguard no longer depends on the returned group or marker (FAR-049).
- **P6:** The review edges are E052, E055 and E056. Opening their sources is not verified until the Project Owner has done it.
- **Regular menstrual pattern:** the approved rule stays, and no progesterone mapping is added.

The definitions in this file are authoritative: TASK-023 is case and clinical input, TASK-024 is the results interface, and TASK-025 is the API integration.

#### Verification record, TASK-023 to TASK-025 (2026-12-23)

- **Unit tests:** cover the case state, request, input sections, entry and results against real backend responses of the seven vignettes and 14 further cases (`src/testing/scenarios.ts`).
- **Unchanged requests:** after the change, the backend returned byte-identical responses for every earlier scenario that still exists.
- **Browser check:** headless Chrome against the running backend. An empty case and all seven vignettes opened directly with three sections and were assessed. Records, suggestions and requests kept their subject. A stopped backend left the case intact. The script is not part of the repository.
- **Corrected on the way:** a candidate supported through a logical group now names the satisfied relationships and records of that group (FAR-015, FAR-020).
- **Replaced tests:** the tests of label choices, label correction, label suffixes and exchanged internal identifiers were removed with that behavior.
- **Missing information:** the backend does not mark a record with the state Not applicable as `INFORMATION_NOT_ESTABLISHED`. The frontend lists it by its recorded state, as RS-24 requires.

**Project Owner decisions of 2026-12-23 on the open points**

- Conditions of one partner must not be returned for the other: TASK-037, on which TASK-023 to TASK-025 now depend.
- The input placements are confirmed. Excess hair growth moves to the Female partner. Androgen assessment stays under both, because its catalog definition is general.
- The user-facing texts of the review package and of the partner representation are approved.

**Final Project Owner authorization of 2026-12-24**

- E003, E007, E008, E018, E021, E022, E032, E034 and E054 stay limited to the Female partner in this version, because their cited sources discuss women. This does not say that men cannot have these conditions.
- The text "Recorded. The approved graph relationships of this input do not apply to this partner, so not used." is approved.

**Follow-up items, which do not block these tasks**

- **Owner review of sources:** the Project Owner opens and reviews the sources of E052, E055 and E056. The application shows their titles and links; the pages and their contents are not verified.
- **Later task:** revisit the nine relationships above when evidence that covers men is available.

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
- **Dependencies:** TASK-025, TASK-028, TASK-032–TASK-034, and approval of the mappings and behavior specifications required for each asserted vignette state.
- **Specification references:** Approved testing and verification, clinical validation and vignettes, and acceptance criteria specifications.
- **Implementation-plan references:** Sections 11–12 and 17.
- **Components:** Backend/frontend integration and delivery verification.
- **Affected/expected files:** Backend test fixtures, frontend test fixtures under the owner-approved frontend directory, and approved output location; do not modify assignment materials or graph assets.
- **Expected outcome:** Reproducible, limited verification evidence for all seven cases based only on the approved source material.
- **Acceptance criteria:** No invented patient or laboratory data is used; unsupported mappings/results remain explicit; every asserted state is traceable to an approved input mapping and semantic rule; no medical accuracy or outcome guarantee is claimed.
- **Tests and verification commands:** Run backend `.\mvnw.cmd verify` from `infertility-debugger-backend/`, frontend tests/build from the owner-approved frontend directory, and the approved vignette verification command established by the test specification.
- **Out of scope:** Changing vignettes, graph content, clinical rules, or expected states without approval.
- **Completion conditions:** Limited verification and required app-independent outputs are produced for all seven cases where approved mappings permit; the absent structured fixture and resulting quantitative-validation limitation are disclosed.
- **Complexity:** Large.

> **Vignette-source decision recorded:** On 2026-12-21, the user approved the limited alternative using the assignment HTML and `vignettes.md`. This does not make `vignettes.md` equivalent to the original structured fixture or supply missing laboratory values, units, or ranges.

### TASK-030 — Packaging and completing hand-in documentation

- **Readiness:** Dependent; source-PDF bundling is separately blocked on rights approval.
- **Objective:** Produce a reproducible local package and complete assignment hand-in documentation.
- **Description:** Document clean startup/build/test steps, verify packaged graph bytes or approved digest and versions against the authoritative repository graph, and prepare required hand-in artifacts. Preserve source IDs, bibliographic metadata, locators, and recorded external URLs in the review materials. Do not maintain a separately edited graph copy. Include PDFs only if distribution rights are explicitly approved.
- **Dependencies:** TASK-007, TASK-025, TASK-028–TASK-029, TASK-032–TASK-034, and any packaging/source-rights approvals.
- **Specification references:** Approved project requirements, testing and verification specification, acceptance criteria, and export specification.
- **Implementation-plan references:** Sections 7, 12, and 17.
- **Components:** Packaging, startup, graph verification, and hand-in documentation.
- **Affected/expected files:** Approved build/package configuration, startup documentation, and assignment hand-in outputs; no graph source modification.
- **Expected outcome:** Clean-startable package with verified authoritative graph and complete hand-in materials.
- **Acceptance criteria:** Clean build and startup pass; packaged graph matches the authoritative source and expected versions; no alternate graph is used; source-opening failures are disclosed without dropping citations; hand-in materials satisfy approved requirements. PDFs are not bundled unless distribution rights are explicitly approved.
- **Tests and verification commands:** Run backend `.\mvnw.cmd clean verify` from `infertility-debugger-backend/`, frontend build/tests from the owner-approved frontend directory, and documented clean-start/package verification.
- **Out of scope:** Modifying the authoritative graph, silently copying divergent graph data, or bundling PDFs without approval.
- **Completion conditions:** Reproducible package and hand-in checklist are verified; all remaining rights or infrastructure blockers are reported.
- **Complexity:** Large.

### TASK-031 — Resolving security/privacy specification scope

- **Readiness:** Complete on 2026-12-23, with the Project Owner's approval of `rest-api-contract.md`. The Project Owner chose to fold the bounded requirements into that contract (Section 10; requirement table in Section 13.1).
- **Acceptance evidence:** The approved path is explicit (this entry and the specification index). Each required privacy and local-boundary obligation has one location in the contract (Section 13.1). TASK-018 was gated on this approval, which is now given. File handling for exports remains with TASK-026–TASK-028, and the visible decision-support statement with TASK-019.
- **Objective:** Establish an approved security/privacy requirements path without duplicating existing requirements.
- **Description:** Review the planned standalone specification against project requirements and implementation-plan Section 13. Present the scope choice for owner approval; if standalone is retained, complete and obtain approval for that specification. If the owner approves folding its bounded requirements into the API contract, record that decision and ensure TASK-017 owns those requirements. Do not invent controls or alter approved privacy decisions.
- **Dependencies:** Approved project requirements, implementation-plan Section 13, and the current Draft index; the owner decision is this task's required outcome.
- **Specification references:** Planned Security and Privacy entry in the existing [Specification Index](specifications/specification-index.md); [Project Requirements](specifications/01-domain/project-requirements.md).
- **Implementation-plan references:** Sections 9, 13, 16, and 17.
- **Components:** Specification governance and privacy requirements.
- **Affected/expected files:** If separately retained, `app-specification/specifications/03-backend/security-and-privacy.md` and the existing index; if folded, the approved decision and later `rest-api-contract.md` scope. Do not create a replacement index or duplicate requirements.
- **Expected outcome:** One owner-approved, reviewable location for the V1 security/privacy requirements.
- **Acceptance criteria:** The owner-approved path is explicit; required privacy/local-boundary obligations are covered once; TASK-018 is gated on approval of the selected requirements path.
- **Tests and verification commands:** Specification review against the approved plan and project requirements; no build or application tests.
- **Out of scope:** Authentication, accounts, encryption, persistence, or other controls not required or approved.
- **Completion conditions:** The chosen specification path is recorded and its required approval is complete before TASK-018.
- **Complexity:** Small.

### TASK-032 — Specifying testing and verification requirements

- **Readiness:** Deferred until the behavior specifications and their acceptance boundaries are settled.
- **Objective:** Define the verification methods and test outcomes required for the approved Version 1 behavior.
- **Description:** Specify component and integration verification for graph integrity, case/input states, approved reasoning, stateless API, frontend behavior, reports/exports, packaging, and clean startup. Distinguish deterministic implementation verification from clinical validation claims; do not create or run application tests in this specification task.
- **Dependencies:** TASK-007, TASK-017, TASK-019–TASK-021, TASK-026–TASK-027, TASK-031, and approval of the relevant behavior specifications.
- **Specification references:** Planned testing and verification entry in the [Specification Index](specifications/specification-index.md); approved graph-loading and reasoning specifications.
- **Implementation-plan references:** Sections 11–12 and 17–18.
- **Components:** Quality and verification specification.
- **Affected/expected files:** `app-specification/specifications/06-quality-and-delivery/testing-and-verification-requirements.md`; update the existing index only as approved.
- **Expected outcome:** Approved verification scope, evidence requirements, and test/acceptance boundaries for implementation and delivery.
- **Acceptance criteria:** Required test levels, graph fixtures, deterministic expected states, platform/build checks, and limits on clinical claims are clear and traceable to approved requirements; no test assumes unapproved mappings.
- **Tests and verification commands:** Specification review against approved requirements and behavior specifications; no build or application tests.
- **Out of scope:** Production test code, invented expected clinical outputs, or redefining approved semantics.
- **Completion conditions:** The specification is reviewed and approved before TASK-029 or TASK-030.
- **Complexity:** Medium.

### TASK-033 — Specifying vignette validation and claims limits

- **Readiness:** Deferred until the verification specification is approved.
- **Objective:** Define the allowed use of the approved limited vignette source and the limits of resulting validation claims.
- **Description:** Specify reproducible use of facts available in `infertility-debugger-task.html` and `fertility-knowledge-graph/specs/vignettes.md`, explicitly distinguishing them from the unavailable structured laboratory fixture. Define traceability, treatment of unmapped facts, and reporting of unsupported or unavailable expected states without reconstructing values, units, ranges, diagnoses, or interpretations.
- **Dependencies:** TASK-032; the owner-approved limited-source alternative; relevant approved reasoning and safety specifications.
- **Specification references:** Planned clinical validation and vignettes entry in the [Specification Index](specifications/specification-index.md); [Project Requirements](specifications/01-domain/project-requirements.md).
- **Implementation-plan references:** Sections 11, 16, and 17.
- **Components:** Vignette validation specification.
- **Affected/expected files:** `app-specification/specifications/06-quality-and-delivery/clinical-validation-and-vignettes.md`; update the existing index only as approved.
- **Expected outcome:** Approved vignette-use rules and explicit limits on quantitative and clinical-validity claims.
- **Acceptance criteria:** The original structured fixture is not implied to exist; only verified source facts may be used; unresolved mappings remain unresolved; permitted claims and unavailable data are explicit.
- **Tests and verification commands:** Specification review against the assignment, `vignettes.md`, and approved reasoning/safety documents; no build or application tests.
- **Out of scope:** Reconstructing the fixture, generating expected diagnoses, or claiming clinical validation from vignette execution alone.
- **Completion conditions:** The specification is reviewed and approved before TASK-029.
- **Complexity:** Small.

### TASK-034 — Specifying consolidated acceptance criteria

- **Readiness:** Deferred until the behavior and quality specifications are settled.
- **Objective:** Consolidate measurable system acceptance criteria with traceability to the approved requirement IDs.
- **Description:** Map approved functional and delivery requirements to observable acceptance evidence, drawing from the detailed specifications without replacing or restating their rules. Record unresolved or blocked requirements as such; do not mark implementation complete or lower acceptance thresholds.
- **Dependencies:** TASK-017, TASK-019–TASK-021, TASK-026–TASK-027, TASK-031–TASK-033, and approval of the applicable behavior specifications.
- **Specification references:** Planned acceptance-criteria entry in the [Specification Index](specifications/specification-index.md); [Project Requirements](specifications/01-domain/project-requirements.md).
- **Implementation-plan references:** Sections 11–12 and 17–18.
- **Components:** System acceptance and traceability.
- **Affected/expected files:** `app-specification/specifications/06-quality-and-delivery/acceptance-criteria.md`; update the existing index only as approved.
- **Expected outcome:** Approved, measurable acceptance criteria traceable to REQ identifiers and supporting verification evidence.
- **Acceptance criteria:** Each in-scope requirement has an observable acceptance result or an explicit approved deferral; criteria preserve the approved graph, reasoning, privacy, and delivery boundaries.
- **Tests and verification commands:** Specification review and requirement-traceability check; no build or application tests.
- **Out of scope:** Implementing features, changing requirements, or treating unresolved mapping/fixture decisions as satisfied.
- **Completion conditions:** The specification is reviewed and approved before final TASK-029/TASK-030 acceptance.
- **Complexity:** Medium.

### TASK-035 — Implementing approved categorical conditions and derived-concept results (TASK-011 follow-up)

- **Readiness:** Complete. Focused TASK-035 tests and the complete backend suite pass after migration to the approved V2/V1 resources.
- **Objective:** Implement the approved generic V2 condition, vocabulary, startup-validation, and derived-result contracts without changing TASK-012 traversal ownership.
- **Description:** Load and structurally validate the Clinical Input Model vocabulary registry and mapping catalog v2; perform cross-artifact startup validation; evaluate generic RFC 6901 value paths and `one_of` conditions with state/value consistency and recognized-vocabulary checks; implement condition-to-edge outcome policy defaults and fail-closed handling; emit derived-concept results separately from ClinicalInputs only through the explicit graph declaration and complete TASK-011 eligibility, applicability, mapping, and attribution gate; preserve original inputs and component-level provenance/timing.
- **Dependencies:** TASK-010 and TASK-011 (Complete); review/approval of the controlled E001 graph, schema, mapping, vocabulary and specification artifacts; explicit Project Owner authorization for implementation.
- **Specification references:** [Clinical Input Model](specifications/01-domain/clinical-input-model.md); [Knowledge Graph Contract](specifications/01-domain/knowledge-graph-contract.md); [Graph Evaluation Semantics](specifications/02-reasoning-engine/graph-evaluation-semantics.md); [Reasoning Engine Requirements](specifications/02-reasoning-engine/reasoning-engine-requirements.md); [Explainability and Clinical Safety](specifications/02-reasoning-engine/explainability-and-clinical-safety.md); approved TASK-011 relationship-eligibility policy.
- **Implementation-plan references:** Sections 5.2 and 5.4–5.6.
- **Components:** Mapping/vocabulary registries, cross-artifact validator, condition evaluator, relationship evaluator and derived-concept result handling.
- **Affected/expected files:** Backend mapping, validation and reasoning implementation and focused tests; migrate runtime resources from preserved mapping v1 to approved mapping v2 only after separate implementation authorization.
- **Expected outcome:** Generic, fail-closed categorical condition evaluation and a traceable, eligibility-gated derived result, with no traversal or downstream-availability behavior.
- **Acceptance criteria:** (1) Registry schema/version and definition-pair uniqueness are validated; mappings resolve one-to-one to graph conditions and categorical definitions resolve uniquely by (`inputKey`, `valuePath`). (2) `one_of` values are validated as a subset of the recognized Clinical Input Model vocabulary; unknown strings remain preservable and are reported `UNSUPPORTED`, not rejected by an input enum. (3) JSON Pointer resolution, malformed types, missing values, all information states, conflicts, and classification/state consistency follow GES. (4) E001 recognizes only `OLIGOMENORRHEA`/`AMENORRHEA` as condition matches; `REGULAR`/`OTHER_OR_AMBIGUOUS` map from condition `NOT_SATISFIED` to edge `INDETERMINATE`. (5) E052/E053 continue to use `present` with the identity default when no policy is present; incomplete/malformed policies and missing `one_of` policies fail closed without fallback. (6) Mapping status, lookup, eligibility disposition, evaluated subject, input applicability, processing status and clinical outcome remain separate; use only the existing processing-status vocabulary, and derivation requires eligible mapped traces and policy-permitted same-subject attribution. (7) Derived output retains the complete source `EdgeEvaluationResult`, original ClinicalInput, `classificationProvenance` and timing, and is not inserted into inputs or made available as a traversal seed. (8) Tests cover duplicate/dangling artifact keys, version mismatches, every E001 categorical/state outcome, both E052/E053 defaults, policy failures, mapping/attribution gates, and provenance preservation.
- **Tests and verification commands:** Add the focused registry, cross-artifact, categorical evaluator, policy, derivation-gate and traceability tests above; run targeted backend tests and the backend suite after implementation authorization.
- **Out of scope:** TASK-012 traversal/reachability states or downstream availability; candidate aggregation, D7.4 presentation, investigation discovery/results, complete assessment explanation assembly, new clinical semantics, or any derivation permission for another edge.
- **Completion conditions:** Controlled artifacts are approved, separate implementation authorization is granted, all focused acceptance tests pass, and no TASK-012 work or authority is added.
- **Complexity:** Large.

### TASK-036 — Completing the reasoning for the seven vignettes

- **Readiness:** Complete. Implemented under the Project Owner authorizations of 2026-12-23, including the later decisions on laboratory classification, the prolactin mapping and the semen analysis rule.
- **Objective:** Produce seven complete, traceable assessment reports from the one generic reasoning engine.
- **Record:** Results and remaining limitations are in [Vignette assessments](vignette-assessments/README.md). Every graph and mapping change, with its evidence and authority, is in the [graph change review](vignette-assessments/graph-change-review.md). The graph decisions are D-032 (retained in part) and D-033.
- **Versions:** Graph 2.2.0 (52 nodes, 57 edges, 76 evidence records), mapping catalog 2.2.0, vocabulary registry 1.2.0, propagation policy 1.1.0 and investigation links 1.1.0. The graph schema stays at 2.0.0.
- **Approved documents updated:** Only versions, counts, mappings and condition lists were brought in line: Knowledge Graph Contract, Clinical Input Model (with the new Section 6.5), Graph Evaluation Semantics, Reasoning Engine Requirements, Project Requirements, Graph Loading and Validation, REST API Contract (one count), Implementation Plan, TASK-011 policy, and Section 16 of the frontend specification.
- **Constitution:** Article II now says 57 edges, by Project Owner authorization. Next-Step Prioritization gained Section 3.0 and NSP-031.

### TASK-037 — Enforcing partner eligibility of relationships in the backend

- **Readiness:** Complete on 2026-12-24. Implemented under the Project Owner authorization of 2026-12-23; the nine relationships limited by their evidence were approved on 2026-12-24.
- **Objective:** Ensure that conditions and investigations of one partner are never evaluated or returned for the other, also for direct API requests.
- **Dependencies:** TASK-011 (policy), TASK-012 (traversal), TASK-013 and TASK-014 (groups and candidates), TASK-015 (investigations), TASK-018 (API) and TASK-036 (graph 2.2.0). TASK-023 to TASK-025 depend on this task.
- **Specification references:** PCC-005; GES-048 to GES-050; DR-037; NSP-031; API-014 and API-061; [relationship eligibility policy](task-011-v1-relationship-eligibility-policy.md) 1.1.0; frontend specification Section 18 and RS-36.
- **Implementation:** The policy states the eligible partners of each of the 57 relationships, with the basis. The evaluator returns `NOT_EVALUABLE` for the other partner. Traversal therefore derives nothing, and candidates, logical groups, open questions and suggestions skip such relationships. The Java code names no condition or input.
- **Contract change:** The request format is unchanged. `PARTNER_ONE` and `PARTNER_TWO` have fixed roles, and a `reportedPartnerLabel` that contradicts them is rejected with the new code `PARTNER_LABEL_ROLE_MISMATCH`.
- **Out of scope:** Graph, graph schema, source pack, input mappings, new medical relationships.
- **Acceptance criteria:**
  1. No condition of the Female partner is a candidate, open question or suggestion for the Male partner, whatever is recorded for him.
  2. Male-factor infertility and semen analysis are never a candidate, open question or suggestion for the Female partner.
  3. Correctly attributed findings of both partners give the same results as before; the seven vignette responses are unchanged.
  4. Shared findings stay available to both partners and lead only to eligible relationships.
  5. Unexplained infertility stays an unresolved couple-level candidate.
  6. A record under the wrong partner is kept, is never negative evidence, and does not change the other partner's result.
  7. The policy does not load when its partner rules contradict each other or the case model.
- **Verification:** `PartnerEligibilityTests`, `VignetteAssessmentTests` (vignettes with exchanged partners sent to the API), `AssessmentRequestValidationTests` and the complete backend suite.
- **Replaced expectations:** Tests that expected symmetric partners now expect the approved roles, for example a semen analysis suggestion for either partner.
- **Complexity:** Medium.

### TASK-038 — Writing the root README

- **Readiness:** Complete on 2026-12-24, authorized by the Project Owner on the same date.
- **Objective:** Give developers and technical reviewers verified instructions to run the application from source and reproduce the seven vignettes, and describe the planned Windows installer honestly.
- **Description:** Create the root `README.md`. Documentation only. This covers part of the README that TASK-030 requires; TASK-030 keeps its status, dependencies and remaining scope.
- **Dependencies:** TASK-023 to TASK-025, TASK-036, TASK-037.
- **Specification references:** REQ-022 and REQ-023 (partly, see the record); [vignette assessments](vignette-assessments/README.md); frontend specification Section 39.
- **Implementation-plan references:** Section 12.
- **Affected/expected files:** `README.md`; `tasks.md`; the proposal named in TASK-039.
- **Acceptance criteria:** Every documented command was run from a fresh clone, or is marked as not verified; the seven outcomes match the implementation; links and paths resolve; the installer is described as not available; no application, graph, policy or contract file changes.
- **Out of scope:** Changing behavior, a start script, packaging, and the other hand-in documents.
- **Verification:** Fresh clone with empty Maven and npm caches on Windows 11: installation, start, 299 backend and 77 frontend tests, both builds, the API block, the report script, and every vignette result and follow-up answer through the interface. Not verified: `Ctrl+C` in an interactive terminal, an installation on macOS or Linux, and a computer with an older JDK.
- **Open gaps:** REQ-022 asks for one start command and REQ-023 for macOS and Linux. The README names both as limitations; TASK-040 tracks them.
- **Complexity:** Small.

### TASK-039 — Packaging the application for Windows

- **Readiness:** Approved by the Project Owner on 2026-12-24 with four decisions, recorded in Section 7 of the [packaging proposal](windows-packaging-proposal.md). Implemented on the same date. **Complete** on 2026-12-24, after the Project Owner's clean, offline Windows test and the correction of criterion 6 described below. All 15 acceptance criteria are met.
- **Objective:** Let a non-technical Windows user install and start the application without developer tools.
- **Description:** Electron window around the existing frontend, managed backend on a bundled Java runtime, unchanged graph file, and a one-click per-user installer built from the source.
- **Dependencies:** TASK-023 to TASK-025, TASK-036 to TASK-038.
- **Specification references:** [Windows desktop package](specifications/06-quality-and-delivery/windows-desktop-package.md) (WDP-001 to WDP-016); Constitution Article VI, as amended.
- **Implementation-plan references:** Sections 12.1 and 13.
- **Affected/expected files:** `infertility-debugger-desktop/`; backend `ManagedDesktopMode`, its test and the application class; frontend `main.desktop.ts` and `angular.json`; the documents named in Section 8 of the proposal.
- **Acceptance criteria:** Section 9 of the proposal.
- **Out of scope:** Automatic updates, code signing, macOS and Linux packages, source PDFs, and any clinical, graph or API contract change.
- **Verification:** On 2026-12-24, in two environments. **Development computer** (Windows 11): 304 backend, 77 frontend and 11 desktop tests, 31 checks of the packaged application, and the separate checks named below. **Clean computer** (Windows 11 24H2, build 26100, no developer tools, no network): 16 of 16 checks passed, carried out by the Project Owner. The report is preserved in [Section 10 of the proposal](windows-packaging-proposal.md#10-clean-windows-test).

  | Criterion | Result | Evidence |
  |---|---|---|
  | 1 One command builds the installer | Met | Development computer, from a fresh clone |
  | 2 Clean Windows, no tools, no network, no questions, no administrator rights | Met | Clean computer: no tools, no network, installed and working. Development computer: installed as a standard user without administrator rights, and it opened without any question |
  | 3 Shortcuts | Met | Both |
  | 4 Backend start and readiness | Met | Both |
  | 5 Seven vignettes | Met | Both; on the clean computer compared by the Project Owner |
  | 6 Identical graph and policy files | Met | Identity: both, by SHA-256. Failing build: development computer, see the table below |
  | 7 Missing or damaged graph gives a message | Met | Development computer: missing graph and changed graph, no backend started |
  | 8 No process remains | Met | Both |
  | 9 Port 8080 in use, second start | Met | Development computer |
  | 10 Install over, uninstall | Met | Development computer: over an older version (0.0.9 to 0.1.0) and over the open application |
  | 11 Start from source | Met | Development computer, with all tests and all seven vignettes |
  | 12 No PDF, patient data, secret or developer path | Met | Inspection of the package |
  | 13 Origin | Met | Development computer; loopback address also on the clean computer |
  | 14 Electron security | Met | Development computer |
  | 15 Cleanup | Met | Normal and forced end on both; graceful shutdown, forced end during startup and unaffected source start on the development computer |

- **Correction of criterion 6 (2026-12-24):** A targeted test showed that a build with a changed or missing packaged graph failed, but left a normal-looking installer in `dist`, because the files were compared only after the installer had been created. An earlier completion record was therefore premature. Now the `afterPack` hook of electron-builder compares the assembled application with the source before the installer is created. The build works in `build\package`, publishes only a finished and verified installer to `dist`, and never replaces an installer there. Only build tooling changed.

  Verified with the real `npm run dist` in disposable clones:

  | Build | Exit code | Installer created | Installer published to `dist` |
  |---|---|---|---|
  | Unchanged | 0 | Yes; it installed as a standard user, and the application passed all 31 checks | Yes |
  | Packaged graph changed | 1 | No | No |
  | Packaged graph missing | 1 | No | No |
  | Packaged eligibility policy changed | 1 | No | No |
  | Packaged investigation policy missing | 1 | No | No |
  | Source graph missing | 1, stopped by the backend tests | No | No; an older installer in `dist` stayed unchanged |
  | Same version built again | 1, refused at the start | No | No; the existing installer stayed unchanged |

  The original graph, policy files and the installer of the clean Windows test were unchanged afterwards. That installer was built before the correction; its packaged files were verified as identical by its own build and again by the clean Windows test.
- **Known limitations:** Listed in the desktop README: unsigned, a frozen Java process after a crash, and installation paths outside the Windows character set.
- **Complexity:** Large.

### TASK-040 — One start command for Windows, macOS and Linux

- **Readiness:** Complete (2026-12-28). Approved by the Project Owner on the same day, with the automatic test on Linux and macOS.
- **Objective:** Start backend and frontend from source with one documented command on Windows, macOS and Linux.
- **Description:** A small cross-platform launcher that uses the tools the project already needs, preferably a Node.js script without new packages. It starts the Maven Wrapper and the Angular server, waits until both are ready, and stops both together. The README then documents macOS and Linux.
- **Dependencies:** TASK-038.
- **Specification references:** REQ-022, REQ-023.
- **Implementation-plan references:** Section 12.
- **Affected/expected files:** One launcher script; root `README.md`; `tasks.md`.
- **Acceptance criteria:** One command from the repository root starts the application on Windows and on macOS or Linux; a missing prerequisite or occupied port gives a clear message; stopping the command leaves no process; the existing two-terminal start still works; each documented system was tested, or is marked as not verified.
- **Out of scope:** The Windows installer, containers, and any change in application behavior.
- **Complexity:** Small.
- **Result:** `start.mjs` in the repository root, run with `node start.mjs`, without new packages. It builds the backend jar and runs it directly, and starts the Angular server without npm in between, so that it can stop both. Both end when their connection to the script closes, also when the script itself is ended by force: the backend with its standard input, which is the existing managed mode of TASK-039, and the frontend with the message channel of Node.js. The application did not change.
- **Verification on Windows 11, 2026-12-28:** fresh clone in a folder with a space and with empty npm, Maven and library caches: started, and vignette 1 was assessed with the page address as origin. `Ctrl+C` when ready and during the build, and ending the script by force: no process and no used port left. Clear message and exit code 1 for: wrong `JAVA_HOME`, no Java, an old Node.js, port 8080 or 4200 in use, a failed build, a backend that stops. The commands for two terminals are unchanged.
- **Verification on Linux and macOS, 2026-12-28:** `.github/workflows/start-command.yml` runs on fresh GitHub machines, Linux x86-64 and macOS on Apple silicon, with JDK 21 and Node.js 24: start, page, assessment of vignette 1, `Ctrl+C`, second start, end by force, nothing left running. Both passed with commit `70d4244`. The first runs failed: after an end by force, the frontend kept running on both systems. The script was corrected; the test was not weakened.
- **Not verified:** the pages in Firefox and Safari, and use by a person on macOS or Linux. The machines of GitHub have more tools installed than a new laptop.

### Investigation status and result presentation: TASK-041 to TASK-051

The Project Owner approved these tasks and decisions D1 to D5 on 2026-12-24. **TASK-041 to TASK-051 are Complete.** Approval of this breakdown does not authorize implementation; each task needs its own authorization.

**Governing amendment:** [Next-Step Prioritization Section 16](specifications/02-reasoning-engine/next-step-prioritization.md#16-amendment-of-2026-12-24-investigation-status-and-result-presentation), including the clarifications in Section 16.5. **Implementation-plan references for all tasks:** Sections 5.9 to 5.11, 8 and 11. Where the plan still names the earlier investigation classes, the approved specifications govern.

**Order**

```
041 ─┬─ 042 ── 043 ── 044 ─┐
     └─ 045 ───────────────┴─ 046 ─┬─ 047 ─┬─ 048 ─┐
                                   │       └─ 049 ─┼─ 051
                                   └─ 050 ─────────┘
```

Since 2026-12-25, TASK-052 to TASK-057 come between TASK-049 and TASK-050; see the [UX tasks](#ux-tasks-task-052-to-task-057).

**Integration (D5)**

- Each task has its own review, tests and commit.
- TASK-046 and TASK-047 are integrated as one coordinated transition of backend and frontend. Between them, the frontend cannot read the backend response.
- No incompatible intermediate state is merged into the development baseline.
- The feature branch for this work is integrated into `post-prototype` only after TASK-051 is complete and accepted. The branch is created only when the Project Owner authorizes it.

**Rules for every task**

- **Not included:** Proposal C, evaluation of POI, numerical evaluation, new clinical pathways, the question-scope input, the form changes proposed in [Clinical Input Forms](specifications/04-frontend/clinical-input-forms-amendment.md), other interface changes, a new installer or release.
- **Not changed:** the knowledge graph, its schema and sources, the eligibility policy, the input mapping catalog, the vocabularies, the propagation policy, the request format and the seven case files. The meaning of `POSITIVE` and `NEGATIVE` for reported results stays unresolved.
- **Verification:** the complete test suite of every changed part, the baseline of TASK-041, and unchanged hashes of the graph and the seven case files.
- **Completion evidence:** changed files, test totals and a table that links each acceptance criterion to its test, in addition to what the task names. The status changes only after the Project Owner accepts the task.
- **Completed tasks:** TASK-014 to TASK-016, TASK-018, TASK-023 to TASK-025, TASK-036 and TASK-037 keep their status, scope and acceptance criteria. The new behavior is recorded here only.

### TASK-041 — Recording the regression baseline

- **Readiness:** **Complete.** Accepted by the Project Owner on 2026-12-25. See the completion record below.
- **Objective:** Fix the current evaluation results before anything changes, and tell intended changes apart from unintended ones.
- **Description:** Store request and result of 28 cases, the 21 interface scenarios and the seven prepared cases, plus the semen analysis cases below. Compare candidates, their groups, order, support and reasoning, relationship outcomes, logical groups, cited evidence, returned inputs, validation issues and open questions.
- **Dependencies:** None.
- **Specification references:** Explainability Section 13, criterion 26; DR-038; Next-Step Prioritization Sections 3.0, 16.1 and 16.5.
- **Affected/expected files:** Backend tests and test resources only.
- **Intended changes:** Only these may differ from the baseline.

  | Change | Limited to | Basis |
  |---|---|---|
  | Old investigation classifications are replaced by statuses. Entries exist for linked investigations without a record. | `investigations` | Next-Step 3.1, 8.1 |
  | Coverage contains only Outstanding investigations. | Coverage part of the response | Next-Step 9 |
  | New response properties, and new edges and sources that these properties refer to. | The properties named in REST API contract Section 15 | REST API contract 7, 15 |
  | The semen analysis question opens or stays closed under the amended rule. | The male-factor question with the basis `PARTNER_EVALUATION`, and only in the four situations below | Next-Step 3.0 |

  | Semen analysis record, with the time trying to conceive recorded | Before | After |
  |---|---|---|
  | Records contradict each other, for example performed and not performed | Closed | Open, Record unclear |
  | `POSITIVE` or `NEGATIVE`, with performance recorded as unknown | Closed | Open |
  | A value with the state `UNKNOWN`, and performance unanswered | Open | Closed, Performed |
  | A `performedAt` time without a result, and performance unanswered | Open | Closed, Performed |

- **Acceptance criteria:**
  1. All cases match the current backend. Each of the four semen analysis situations has a case with its present result.
  2. A changed candidate group, order, support, outcome or evidence record makes the test fail. No intended change can exclude these from the comparison.
  3. Each permitted difference is listed with the case, the part of the response, the expected new result and the approved requirement. A difference that is not listed fails.
  4. A listed difference that does not occur also fails once TASK-046 is implemented, so the list cannot hide anything.
  5. None of the 28 cases needs a permitted difference in its open questions. If one does, work stops and the Project Owner is asked.
- **Tests:** The baseline test, and tests that alter stored data to show that criteria 2 to 4 are detected.
- **Completion evidence:** The commit the baseline was taken from, the case list and the list of permitted differences.
- **Out of scope:** Production code.
- **Complexity:** Small.

#### TASK-041 completion record

**Baseline:** taken from commit `f8503c2` on `post-prototype`. Only backend tests and test resources were added.

**Files,** under `infertility-debugger-backend/src/test/`

- `java/com/infertilitydebugger/backend/api/RegressionBaseline.java`: the comparison.
- `java/com/infertilitydebugger/backend/api/RegressionBaselineTests.java`: 134 tests.
- `resources/regression-baseline/approved-differences.json`: the complete list of permitted differences, reviewed by the Project Owner.
- `resources/regression-baseline/cases/`: 35 stored requests and responses.

**Cases**

- 21 interface scenarios: `vignette-1` to `vignette-7`, `vignette-1-oligomenorrhea`, `vignette-1-testosterone-unclassified`, `vignette-2-amenorrhea`, `vignette-4-semen-applicable`, `vignette-5-tubal-applicable`, `vignette-7-ultrasound-applicable`, `vignette-7-ultrasound-unknown`, `vignette-7-both-applicable`, `pain-absent`, `pain-conflicting`, `states-without-finding`, `prolactin-with-range`, `both-partners` and `empty`. Their files start with `interface-`.
- Seven prepared cases: `prepared-vignette-1` to `prepared-vignette-7`.
- Seven additional semen analysis cases: `semen-performed-and-not-performed`, `semen-applicable-and-not-applicable` and `semen-performed-and-not-applicable` (contradictory records); `semen-positive-performance-unknown` and `semen-negative-performance-unknown`; `semen-value-with-unknown-state`; `semen-performed-at-only`.

**Acceptance criteria**

| Criterion | Test in `RegressionBaselineTests` |
|---|---|
| 1 All cases match; each semen analysis situation has a case | `theBackendGivesTheStoredResult`, `exactlyThe28ScenariosAndTheSemenAnalysisCasesAreStored` |
| 2 Changed candidates, order, support, outcomes or evidence fail, without exemptions | `aDeliberateChangeIsDetected`, `everySingleAlterationIsDetected`, `anAlteredRequestIsDetectedInTheInputsAndTheCandidates` |
| 3 Permitted differences are listed; any other fails | `onlyThePropertiesOfTheApprovedContractMayBeAdded`, `theApprovedResponseIsAcceptedInFull`, `aWrongInvestigationStatusOrReasonIsDetected`, `anApprovedDifferenceBeforeTheNewResponseFormatFails` |
| 4 A listed difference that does not occur fails | `anApprovedDifferenceThatDoesNotOccurFails` |
| 5 None of the 28 cases needs a difference in its open questions | `onlyTheFourApprovedSituationsMayChangeAnOpenQuestion` |

**Verification**

- Complete backend suite: 438 tests, 0 failures, 0 errors, 0 skipped. 134 of them are new.
- Six stored files were altered on disk: exactly those six cases failed. The files were restored and verified by checksum.
- `theGraphAndThePreparedVignettesAreTheOriginalOnes` confirms the hashes of the graph, its schema and sources, and the seven case files.

**Limitations: what later tasks must validate**

| Not shown by this baseline | To be validated in |
|---|---|
| The contents of the new response properties. The baseline requires `causeCoverage`, `investigationRecordConflicts`, `sourceSummaries`, `unevaluatedConnectedCauses` and `shortDescription` to be present, but does not check their contents. | TASK-043 (record contradictions), TASK-045 (cards and coverage notice) and TASK-046 (the returned response) |
| The computed status Performed for a semen analysis value with the state `UNKNOWN`, and for a `performedAt` time without a result. A closed question has no status in the response, so the baseline shows only that the question closes. | TASK-043, directly on the status component. TASK-046 confirms that the question closes. |
| The comparison with a real response in the new format. Until that format exists, it is tested with constructed responses. The expected statuses were derived from the approved rules. | TASK-046 |

### TASK-042 — Adding result associations to the investigation catalog

- **Readiness:** **Complete** on 2026-12-25; all four acceptance criteria are met. Accepted by the Project Owner on 2026-12-25. See the completion record below.
- **Objective:** Move the investigation catalog and its schema from version 1.1.0 to 1.2.0.
- **Description:** Add the five approved `resultAssociations`, load them and validate them at startup. Update version references that describe the actual file.
- **Dependencies:** TASK-041.
- **Specification references:** Clinical Input Model Section 13.2 (CIN-023); Next-Step Prioritization Section 16.3.
- **Affected/expected files:** `investigation-target-mappings-v1.json` and its schema; backend catalog loader; focused tests.
- **Acceptance criteria:**
  1. Exactly the five approved associations load, and the 14 entries are identical to version 1.1.0.
  2. Startup fails for an unknown input, a missing edge, an edge of another investigation or without approved discovery, an unregistered source, and a repeated pair.
  3. A file of version 1.1.0 is rejected.
  4. API responses are unchanged.
- **Tests:** Schema tests, one test for each startup failure, and startup with the real files.
- **Completion evidence:** The difference between the two catalog versions.
- **Out of scope:** Using the associations; changing the 14 entries.
- **Complexity:** Small.

#### TASK-042 completion record

**Difference between catalog versions 1.1.0 and 1.2.0:** the version and the new required list `resultAssociations`. The 14 entries are unchanged.

| Result input | Investigation | Edge | Source |
|---|---|---|---|
| `lab.prolactin_result` | `PROLACTIN_MEASUREMENT` | E024 | SRC-011 |
| `imaging.pcom_report` | `PELVIC_ULTRASOUND` | E019 | SRC-007 |
| `imaging.uterine_structural_report` | `PELVIC_ULTRASOUND` | E040 | SRC-003 |
| `lab.testosterone_result` | `ANDROGEN_ASSESSMENT` | E018 | SRC-007 |
| `lab.amh_result` | `OVARIAN_RESERVE_ASSESSMENT` | E039 | SRC-003 |

Each `limitation` states what Clinical Input Model Section 13.2 says the result does not show. That section names a source only for E018 and E039; for the other three, the source is the only one recorded on the edge.

**Files**

- `app-specification/investigation-target-mappings-v1.json` and `investigation-target-mappings-v1.schema.json`
- Backend `investigation` package: `InvestigationTargetMappingCatalog`, `InvestigationTargetMappingLoader` and `InvestigationMappingConfiguration`
- Tests: `InvestigationResultAssociationTests` (new), `InvestigationTargetMappingSchemaTests` and `InvestigationDiscoveryCoverageTests`
- Version statements in Next-Step Prioritization Sections 3.0 and 16.3 and Clinical Input Model Section 13.2

**Acceptance criteria**

| Criterion | Evidence |
|---|---|
| 1 Exactly five associations, identical entries | `startupLoadsExactlyTheFiveApprovedAssociations`, `theFourteenEntriesAreIdenticalToVersion110`, `requiresExactlyFiveResultAssociations` |
| 2 Startup failures | `anUnknownInputFails`, `aMissingEdgeFails`, `anEdgeOfAnotherInvestigationFails`, `anEdgeWithoutApprovedDiscoveryFails`, `anUnregisteredSourceFails`, `aRepeatedPairFailsEvenWithAnotherEdgeAndLimitation` |
| 3 Version 1.1.0 rejected | `version110IsRejectedByTheSchemaAndByTheLoader`, `rejectsVersion110` |
| 4 API responses unchanged | All 134 tests in `RegressionBaselineTests` |

**Verification**

- Complete backend suite: 455 tests, 0 failures, 0 errors, 0 skipped. 17 of them are new.
- The built application was also started with copies of the catalog. It started with the unchanged copy and refused to start for each of the six errors of criterion 2 and for the original 1.1.0 file.

**Limitations**

- Nothing uses the associations yet. That belongs to TASK-043 and later tasks.
- Startup checks the rules of Section 13.2, not which five associations were approved. A different association that follows all rules would load; the test of criterion 1 detects it.

**Version references reconciled (2026-12-25):** With the Project Owner's authorization, Next-Step Prioritization Sections 3.0 and 16.3 and Clinical Input Model Section 13.2 now name 1.2.0 as the current catalog version. Only version statements changed. No deviation remains open.

### TASK-043 — Calculating investigation statuses and record contradictions

- **Readiness:** **Complete** on 2026-12-25; all eight acceptance criteria are met. Accepted by the Project Owner on 2026-12-25. See the completion record below.
- **Objective:** Implement the approved status rules as a separate, tested component.
- **Description:** Determine the five statuses of a linked investigation with their precedence and reasons, own results as evidence of performance, related results, and the three kinds of contradiction.
- **Dependencies:** TASK-042.
- **Specification references:** Next-Step Prioritization Sections 3.1 and 3.2 (NSP-005, NSP-006, NSP-032 to NSP-035); Clinical Input Model Section 13.2 (CIN-022, CIN-023).
- **Affected/expected files:** Backend `investigation` package and focused tests.
- **Acceptance criteria:**
  1. All 288 valid single records, with and without a related result, match a table that was written independently of the code.
  2. Every reason that applies is returned, in the approved order.
  3. The order of records, duplicates and dates change nothing.
  4. "Tubes open" with unanswered performance gives Performed, and the answer stays unanswered. With performance recorded as unknown it does not give Performed.
  5. A performed investigation without a recorded result is Performed.
  6. A value, `POSITIVE`, `NEGATIVE` or an available report counts only in the investigation's own record. A related result never gives Performed.
  7. The status is the same for `POSITIVE` and `NEGATIVE`.
  8. The records of one partner never affect the other partner's status.
- **Tests:** The 288-record table, combinations of records, and both partners.
- **Completion evidence:** The table and how it was produced.
- **Out of scope:** Connecting the component to the assessment. The sixth status, Not evaluable, comes from a missing link and belongs to TASK-044.
- **Complexity:** Medium.

#### TASK-043 completion record

**Files**

- `InvestigationStatusCalculator` (new), backend `investigation` package. The running assessment does not use it yet.
- `InvestigationStatusCalculatorTests` (new), 16 tests of the rules.
- `InvestigationStatusBaselineTests` (new), 8 tests with the cases of TASK-041.

**The table and how it was produced:** `InvestigationStatusCalculatorTests.APPROVED` has 18 rows. It was written by hand from Next-Step Prioritization Section 3.1 and Clinical Input Model Section 13.2. Each row gives the status and reasons with and without a related result, and the number of valid records it covers. These numbers were counted from the table in REST API contract Section 5.7.3. The test applies the rows to all 288 valid records and checks the numbers.

**Acceptance criteria**

| Criterion | Test |
|---|---|
| 1 All 288 records, with and without a related result | `all288ValidRecordsMatchTheApprovedTableWithAndWithoutARelatedResult` |
| 2 Every reason, in order | The same test, `contradictionsAreUnclearAndNamedByKind` |
| 3 Order, duplicates and dates | `orderDuplicatesAndDatesChangeNothing`: every pair of the 288 records |
| 4 "Tubes open" | `aResultInTheOwnRecordShowsPerformanceOnlyWhileTheAnswerIsMissing` |
| 5 Performed without a result | `aPerformedInvestigationWithoutARecordedResultIsPerformed` |
| 6 Own record and related result | The tests of criteria 1 and 4, `eachApprovedAssociationMakesOnlyItsOwnInvestigationUnclear` |
| 7 `POSITIVE` and `NEGATIVE` | `positiveAndNegativeAlwaysGiveTheSameStatus` |
| 8 Partners | `onePartnersRecordsAndResultsNeverAffectTheOther` |

**Limitation of TASK-041 resolved:** `theSemenAnalysisSituationsHaveTheApprovedStatus` checks the computed status of all seven semen analysis cases, including Performed for situations 3 and 4. All 39 investigation statuses that TASK-041 lists for the stored cases are calculated with the same reasons.

**Verification**

- Complete backend suite: 479 tests, 0 failures, 0 errors, 0 skipped. 24 of them are new.
- API responses are unchanged: all 134 tests in `RegressionBaselineTests` pass.
- 14 deliberate mistakes in the rules, made in a separate copy, were each detected by the new tests.

**Interpretations accepted by the Project Owner on 2026-12-25**

1. An unanswered performance field beside an explicit "not performed" record does not prevent Outstanding. Records are combined before a rule is applied, so `PERFORMANCE_NOT_RECORDED` applies only if a record says applicable and no record answers or shows performance.
2. When applicability records contradict each other and performance is unanswered, both reasons are kept: `RECORDS_CONTRADICT` and `PERFORMANCE_NOT_RECORDED`.
3. A result in the investigation's own record can contradict another record that says "not performed". The conflict is preserved and reported, not silently resolved.

**Limitations and later integration**

- The calculator is implemented and tested, but not connected to the running assessment. The API response is unchanged at this stage.
- Not evaluable belongs to TASK-044, because it is the outcome of an open question without an approved investigation link.
- Opening and closing questions in the running assessment, including the semen analysis question, belongs to TASK-046.
- In Version 1, all open questions of one partner that share an investigation get the same status (Next-Step Prioritization Section 3.1). Each status is still calculated separately and keeps its own question.

### TASK-044 — Discovering investigations and coverage by status

- **Readiness:** **Complete** on 2026-12-25; all five acceptance criteria are met. Accepted by the Project Owner on 2026-12-25. See the completion record below.
- **Objective:** Build the investigation result from open questions instead of from records.
- **Description:** One entry for each investigation and partner, a separate status for every open question, records and related results listed once, linked investigations without a record included, and coverage from Outstanding only.
- **Dependencies:** TASK-043.
- **Specification references:** Next-Step Prioritization Sections 8.1 and 9 (NSP-002, NSP-003, NSP-036); API-070, API-071.
- **Affected/expected files:** Backend `investigation` package and focused tests.
- **Acceptance criteria:**
  1. Two synthetic open questions for one pelvic ultrasound have their own status and reasons, and shared records appear once.
  2. A question without an approved link names no investigation.
  3. Coverage contains only Outstanding investigations, and equal alternatives stay tied.
  4. A performed pelvic ultrasound produces no suggestion to repeat it.
  5. Every original record and result is preserved unchanged.
- **Tests:** Shared investigations, missing records, blocked links, partner separation and tied coverage.
- **Completion evidence:** Unchanged API responses.
- **Out of scope:** Replacing the service used by the running assessment; interpreting results.
- **Complexity:** Medium.

#### TASK-044 completion record

**Files**

- `InvestigationDiscoveryService` (new), backend `investigation` package. The running assessment does not use it yet.
- `InvestigationStatusCalculator`: its method that selects the records of one investigation is now visible inside the package. Its behavior is unchanged.
- `InvestigationDiscoveryServiceTests` (new), 12 tests of the rules.
- `InvestigationDiscoveryBaselineTests` (new), 35 tests, one for each case of TASK-041.

**Acceptance criteria**

| Criterion | Test |
|---|---|
| 1 Two questions for one ultrasound | `aSharedInvestigationHasOneEntryWithAStatusForEachQuestion` |
| 2 No approved link, no investigation | `anOpenQuestionWithoutAnApprovedLinkNamesNoInvestigation`, `notEvaluableIsNeitherAnAbsentQuestionNorAnError` |
| 3 Only Outstanding, ties | `onlyOutstandingInvestigationsAreCoverage`, `coverageIsCompleteAndLeavesOutQuestionsThatAreNotEvaluable`, `equallySmallAlternativesStayTiedAndLargerOnesAreLeftOut` |
| 4 No repeat of a performed ultrasound | `aPerformedUltrasoundIsNotSuggestedAgainForAnyQuestion` |
| 5 Records and results unchanged | `theApprovedResultIsDiscovered` compares every input with the submitted one; the test of criterion 1 checks that the original record is returned |

Further tests cover all 11 approved links for both partners, missing records, blocked links, partner separation, repeated questions and changed catalog links.

**Verification**

- Complete backend suite: 526 tests, 0 failures, 0 errors, 0 skipped. 47 of them are new.
- API responses are unchanged: all 134 tests in `RegressionBaselineTests` pass.
- For the approved open questions of all 35 cases, the result equals the approved one: every status and reason, every Not evaluable question and every coverage alternative.
- 13 deliberate mistakes, made in a separate copy, were each detected by the new tests.

**Project Owner decision on investigations shared by both partners (2026-12-25)**

Next-Step Prioritization Section 8.1 counts distinct investigation nodes but does not mention two partners. The Project Owner decided:

1. Coverage counts distinct graph investigation nodes. An investigation that both partners need, such as `PROLACTIN_MEASUREMENT`, counts once in a combination, not once for each partner.
2. Each partner keeps their own question, applicability, status, records, related results and evidence. Counting the node once never means that one partner's investigation satisfies the other partner's need.
3. If the investigation is Performed for one partner and Outstanding for the other, both statuses are kept. The first partner gets no repeat suggestion, and the second partner's question is not satisfied.
4. **Consequence:** in this mixed situation there is no complete coverage combination, because combinations use only Outstanding investigations and must cover every open question with an approved link. The second partner's Outstanding investigation is still returned as an individual suggestion.

The implementation already followed this decision and was not changed. Tests: `partnersStaySeparate` and `anInvestigationPerformedForOnePartnerStaysOutstandingForTheOther`.

**Limitations and later integration**

- The service receives the open questions. Opening and closing them, and using the service in the running assessment, belongs to TASK-046.
- The causes that can or cannot be evaluated for each partner belong to TASK-045.
- With the current catalog, each question has one investigation, so ties and two questions for one ultrasound are tested with synthetic links or questions.

### TASK-045 — Deriving the candidate-card and coverage information

- **Readiness:** **Complete** on 2026-12-25; all six acceptance criteria are met. Accepted by the Project Owner on 2026-12-25, with the four interpretations recorded below. See the completion record below.
- **Objective:** Provide the content of the candidate cards and the coverage notice from the loaded artifacts.
- **Description:** Short relationship descriptions, the approved evidence selection as a new backend resource (version 1.0.0), connected causes that are not evaluated, and the causes that can be evaluated for each partner.
- **Dependencies:** TASK-041.
- **Specification references:** Explainability Sections 3.6 to 3.8 (ECS-031 to ECS-034), with D1 to D3; DR-038.
- **Affected/expected files:** Backend `application` package, one new resource with its schema, and focused tests.
- **Acceptance criteria:**
  1. The derived supporting relationships are exactly E011, E012, E013, E015, E016, E017, E026, E052, E053, E055, E056 and E057. Each has the approved short text and evidence.
  2. Startup fails if one of the 12 has no entry, if an entry names another relationship, if an entry matches no record or several, if a passage or citation is empty, or if a description of the 12 is malformed. The other 13 `supports` and `indicates` relationships need no entry.
  3. A relationship without conditions never makes a cause supportable, also in a test graph.
  4. The result is six causes for the Female partner, one for the Male partner and seven not evaluated, among them POI. All lists follow graph order.
  5. A changed test graph or policy changes the result.
  6. In the stored cases, POI is the only connected cause that is named, on PCOS and FHA cards, and never for the other partner.
- **Tests:** The real graph, altered test graphs and policies, startup failures and partner separation.
- **Completion evidence:** The derived lists and texts, and unchanged API responses.
- **Out of scope:** API and interface changes; any rule in code that names a condition.
- **Complexity:** Large.

#### TASK-045 completion record

**Files**

- `CauseCoverage` (new), backend `application` package: which causes can find support for each partner, and the supporting relationships.
- `ShortDescription` (new): the short relationship description.
- `SourcePassageSelection` (new), with the resource `explanations/source-passage-selection-v1.json` (version 1.0.0) and its schema: the approved evidence for each supporting relationship, as references only.
- `CandidateCardBuilder` (new): the content of the Group 1 cards for each partner. The running assessment does not use it yet.
- `AssessmentConfiguration`: loads the coverage and the selection at startup, because criterion 2 requires startup to fail.
- `ConditionEvaluator`, backend `reasoning` package: new method `canExecute`, so that the supported operators stay defined in one place. The evaluation is unchanged.
- `CauseCoverageTests` (new, 7 tests), `SourcePassageSelectionTests` (new, 8 tests) and `CandidateCardTests` (new, 42 tests, 35 of them one for each case of TASK-041).

**Acceptance criteria**

| Criterion | Test |
|---|---|
| 1 The 12 relationships, texts and evidence | `theLoadedArtifactsGiveTheApprovedCauses`, `theTwelveRelationshipsHaveTheApprovedText`, `theTwelveRelationshipsHaveTheApprovedEvidence` |
| 2 Startup failures; the other 13 need no entry | `entriesMustBeExactlyTheSupportingRelationships`, `eachReferenceMustMatchExactlyOneCompleteRecord`, `aMalformedDescriptionOfTheTwelveIsRejected`, `theApplicationDoesNotStartWithAMalformedDescription`, `otherRelationshipsNeverHaveAPartialText` |
| 3 No conditions, no support | `aRelationshipWithoutConditionsNeverMakesACauseSupportable` |
| 4 Six, one and seven causes in graph order | `theLoadedArtifactsGiveTheApprovedCauses`, `theListsFollowTheOrderOfTheGraphNodes` |
| 5 Changed graph or policy | `CauseCoverageTests` |
| 6 Only POI, only on PCOS and FHA cards | `storedCases`, `onlyARecordThatSupportsTheCardConnectsACause`, `onlyAnUnsupportedRelationshipOfTheSamePartnerConnectsACause`, `partnersStaySeparate` |

**Verification**

- Complete backend suite: 583 tests, 0 failures, 0 errors, 0 skipped. 57 of them are new.
- API responses are unchanged: all 134 tests in `RegressionBaselineTests` pass.
- For all 35 cases, the cards are the stored Group 1 candidates in their order, and the supporting records of each partner equal the stored ones.
- 17 deliberate mistakes, made in a separate copy, were each detected by the new tests.

**Project Owner decisions (2026-12-25)**

1. A cause that is not evaluated has no reason field. For a connected cause, the reason stays in the existing result of its relationship. The API contract and the approved wording are unchanged.
2. An identical passage with the same citation is returned once per card and partner, by the backend, for the first supporting relationship in graph order. Every relationship keeps its own evidence in the detailed reasoning.

**Interpretations accepted by the Project Owner (2026-12-25)**

- `canExecute` stays in the `reasoning` package, so that the supported condition operators are defined in one place.
- Unexplained infertility is left out because the eligibility policy marks it as an unresolved couple-level target. No code names it.
- A relationship from an investigation cannot give support, because the evaluator treats an investigation as context and not as a result. In graph 2.2.0 this changes nothing.
- The citation of a passage is its source, document, year, version and locator.

**Limitations and later integration**

- The API properties `causeCoverage`, `sourceSummaries`, `unevaluatedConnectedCauses` and `shortDescription` belong to TASK-046.
- The texts of the notice and of the connected-cause line belong to TASK-049.

### TASK-046 — Switching the backend to the new response contract

- **Readiness:** **Complete.** Implemented on the branch `feature/investigation-status` and accepted by the Project Owner on 2026-12-25. See the completion record below.
- **Objective:** Return the approved response.
- **Description:** Connect TASK-043 to TASK-045 and remove the old classifications. Apply the amended semen analysis rule. Return `investigations`, `investigationRecordConflicts`, `causeCoverage`, `sourceSummaries`, `unevaluatedConnectedCauses` and `shortDescription`. Replace the legacy example of REST API contract Section 11.2 together with the test that reads it.
- **Dependencies:** TASK-044 and TASK-045.
- **Specification references:** REST API contract Sections 7, 8.1, 11.2, 12 and 15 (API-062 to API-071); Next-Step Prioritization Section 3.0.
- **Affected/expected files:** Backend `application` and `api` packages and their tests; REST API contract Section 11.2 and its status notes.
- **Acceptance criteria:**
  1. REST API contract criteria 18 and 39 to 48 are met.
  2. The baseline of TASK-041 holds. Every permitted difference occurs as listed, and there is no other.
  3. The four semen analysis situations of TASK-041 give the approved result. None of them is a suggestion.
  4. Every submitted record is returned unchanged, and an unanswered performance stays `null`.
  5. The request format is unchanged, and `questionScope` is rejected.
  6. The new example equals real output.
- **Tests:** API, contract, vignette and partner tests, semen analysis combinations and the complete backend suite. Tests that expect the old classifications, or no entry without a record, change to the approved result.
- **Completion evidence:** The list of replaced test expectations with the reason for each.
- **Out of scope:** The request and error format, a parallel old format and frontend changes.
- **Complexity:** Large.

#### TASK-046 completion record

**Files**

- `AssessmentService`: opens the questions, applies the amended semen analysis rule and uses the status calculator and discovery service of TASK-043 and TASK-044.
- `AssessmentResult`, `AssessmentExplanation`, `ExplanationBuilder`, `AssessmentConfiguration`: carry the statuses, conflicts, cards and cause coverage, and the limitations of records.
- `AssessmentResponse`, `AssessmentResponseMapper`: the approved response format.
- `InvestigationStatusCalculator`, `InvestigationDiscoveryService`, `InvestigationMappingConfiguration`: now used by the running application. The status rules are unchanged; two existing checks became accessible.
- `InvestigationDiscoveryCoverageService` with the old classifications, and its test class: removed.
- `InvestigationResponseTests` (new, 47 tests, 35 of them one for each case of TASK-041).
- REST API contract: the example of Section 11.2, its status notes, the headings of Sections 11.2 and 11.6, and the order of the two questions in the example of Section 11.6.1.

**Acceptance criteria**

| Criterion | Test |
|---|---|
| 1 REST API contract criteria 18 and 39 | `all288ValidRecordsAreReturnedUnchangedWithTheApprovedStatusReasonsAndLimitations` |
| 1 Criteria 40, 41, 42 | `orderDuplicatesAndDatesChangeNoStatusReasonOrConflict`, `contradictionsWithoutAnOpenQuestionAreReturnedAndCreateNothing`, `anAmhResultIsRelatedToTheOvarianReserveAssessmentOfItsOwnPartnerOnly` |
| 1 Criteria 43, 45, 48 | `everyStoredCaseIsConsistent`; the checks in `ResponseAssertions` also run for most other API tests. Criterion 48 also: `InvestigationResultAssociationTests` (an invalid catalog is rejected when it is loaded) and `ApiFailureTests` (forced `500`) |
| 1 Criteria 44, 46, 47 | `causeCoverageIsTheSameForEveryCase`, `theQuestionScopeIsRejected`, `twoQuestionsOfOneInvestigationKeepTheirOwnStatus` |
| 2 Baseline | `RegressionBaselineTests`; its stored cases and approved differences are unchanged |
| 3 Semen analysis | `theBackendGivesTheStoredResult` for the seven stored cases, `theRecordsTakenTogetherDecideWhetherTheQuestionIsOpen`, `theSemenQuestionIsOpenExactlyWhenTheRecordIsNeitherPerformedNorNotApplicable` |
| 4 Records unchanged | `everyStoredCaseIsConsistent` and the test of the 288 records |
| 5 Request format | `AssessmentRequestValidationTests` (unchanged), `theQuestionScopeIsRejected` |
| 6 Example | `contractExampleProducesTheDocumentedResponse`; the examples of Section 11.6 are compared too |

**Verification**

- Complete backend suite: 615 tests, 0 failures, 0 errors, 0 skipped.
- The semen analysis rule before and after was compared once in a separate copy, for all 288 valid records and all 82,944 ordered pairs of them. Every difference is one of the four approved situations, and none gives coverage.
- 20 deliberate mistakes, made in a separate copy, were each detected by the tests.

**Replaced test expectations**

| Test | Before | Now | Reason |
|---|---|---|---|
| `AssessmentApiTests`, sections of the response | 12 properties | 14 properties | API contract 7.1 |
| `AssessmentApiTests`, investigation without a record | No entry | Applicability question, no suggestion | API contract 7.5 |
| `AssessmentApiTests` and `ExplanationBuilderTests`, applicable and not performed | `POTENTIAL_GRAPH_COVERAGE` | `OUTSTANDING` | API contract 7.5 |
| `ExplanationBuilderTests`, unclear records | `REQUIRES_CLARIFICATION` | Not Outstanding, and no suggestion limitation. The record limitations are unchanged. | API contract 7.5, API-069 |
| `ExplanationBuilderTests`, record marked not applicable | No entry | Not applicable, without a warning | API contract 7.5; decision 2 below |
| `ExplanationBuilderTests`, record of the other partner only | No entry | Applicability question without a record | API contract 7.5 |
| `AssessmentServiceTests`, input outside the catalog | No entry | Applicability question without a record | API contract 7.5 |
| `PartnerEvaluationRuleTests`, unknown applicability | `REQUIRES_CLARIFICATION` | Applicability question | Next-Step Prioritization 3.1 |
| `PartnerEvaluationRuleTests`, not performed beside a positive record | Question closed | Open, Record unclear | Next-Step Prioritization 3.0 (situation 1) |
| `PartnerEligibilityTests`, raised prolactin of the Male partner | Measurement suggested | Record unclear | Next-Step Prioritization 3.1 (related result) |
| `VignetteAssessmentTests`, prepared vignettes 3, 4, 5 and 7 | Suggested investigations | The status of each linked investigation; none is a suggestion | Next-Step Prioritization 3.1 |
| `VignetteAssessmentTests`, vignette 3 with partners exchanged | No entry | Prolactin measurement of partner two, Record unclear | E025 applies to both partners; API contract 7.5 |
| `AssessmentResponseTests`, contract example | Earlier format | Approved format | API contract 15 |

The 17 tests of the removed service are covered by `InvestigationStatusCalculatorTests`, `InvestigationDiscoveryServiceTests` and `InvestigationLifecycleMatrixTests`. The check of the 14 links and blocked interpretations moved to `InvestigationDiscoveryServiceTests`.

**Project Owner decisions (2026-12-25)**

1. TASK-046 to TASK-051 are implemented on the branch `feature/investigation-status`, created from `12545be`. It joins `post-prototype` only after TASK-051 (D5).
2. `PERFORMANCE_UNKNOWN` is returned for a record whose performance is recorded as unknown, or unanswered without anything in the record that shows performance. It is not returned for a record marked not applicable. `APPLICABILITY_UNKNOWN` is returned only for a recorded unknown. Neither changes a status, suggestion or coverage.
3. Not applicable takes precedence over `PERFORMANCE_UNKNOWN`. Six of the 288 valid records are marked not applicable and also have performance recorded as unknown. They get no warning, and the recorded answers are returned unchanged (`aRecordMarkedNotApplicableHasNoPerformanceWarningAndKeepsTheUnknownAnswer`).
4. Catalog order is the approved order within each partner. It has no clinical meaning. The example of Section 11.6.1 now shows E019 before E043, and the test compares the order too.
5. `TIMING_NOT_RECORDED` is returned only for a record that states performed and has no `performedAt`. A result that alone shows performance does not cause it.
6. The service tests of TASK-044 are enough for the mixed-partner case with the current graph and mappings. If a later graph or mapping change makes the case possible through the API, an API regression test is added with that change.
7. The documentation cleanup stays in TASK-051 and covers the five specifications, the implementation plan, the README of the vignette reports and `CLAUDE.md`.

**Accepted interpretation**

- An investigation entry does not repeat the limitations of its records. `RESULT_INTERPRETATION_NOT_APPROVED` names the record only. Both follow the contract examples.

**Limitations and later integration**

- The frontend and the desktop package cannot read the new response until TASK-047. No installer is built and the vignette reports are not generated before then.
- With graph 2.2.0, a question about hyperprolactinemia opens only through a prolactin result, so the measurement cannot be Outstanding for it. The mixed case of TASK-044 is therefore tested in the discovery service and not through the API.
- `CLAUDE.md` still names the removed service. Status notes in five specifications, the implementation plan and the README of the vignette reports still say that the amendment is not implemented. TASK-051 covers this cleanup.

### TASK-047 — Showing investigation statuses in the frontend

- **Readiness:** **Complete.** Implemented on the branch `feature/investigation-status` and accepted by the Project Owner on 2026-12-25; all seven acceptance criteria are met. See the completion record below.
- **Objective:** Make the application work with the new response and show every status correctly.
- **Description:** Response types, separate status groups, reasons, related results and coverage; messages M11 to M17, with M3 removed. Refresh the 21 stored responses and add the scenarios that the approved criteria need.
- **Dependencies:** TASK-046, directly after it and integrated with it (D5).
- **Specification references:** Frontend specification Sections 34, 34.1, 35 and 38 (FAR-040 to FAR-048, FAR-053, FAR-065, FAR-096); RS-18 to RS-22, RS-31 (M10), RS-40, RS-41, RS-43 and RS-45.
- **Affected/expected files:** Frontend `api`, `results` and `testing` folders and their tests.
- **Acceptance criteria:**
  1. Only Outstanding investigations are called suggestions.
  2. Every question shows its own status, also when questions share an investigation.
  3. Unanswered performance is shown as unanswered, also under Performed. A performed investigation without a result is shown as Performed.
  4. M1 appears whenever nothing is Outstanding.
  5. The last sentence of M16 appears only for a result in the investigation's own record.
  6. No text suggests a repeat or says that a question was assessed.
  7. Every built-in vignette can be assessed again.
- **Tests:** Component tests on stored real responses, one synthetic response with different statuses, the build, and a browser check with the backend.
- **Completion evidence:** The refreshed and added responses, and the browser results of the seven vignettes.
- **Out of scope:** Links into the form and record warnings (TASK-048); candidate cards and the notice (TASK-049).
- **Complexity:** Large.

#### TASK-047 completion record

**Files** (`infertility-debugger-frontend/src`)

- `app/api/contract.ts`, `app/api/assessment-api.ts`: the types of the approved response. A response without the new lists is not accepted.
- `app/results/result-view.ts`: groups the returned statuses and selects the approved texts. It derives no status or reason.
- `app/results/investigation-card.ts`: replaces `suggestion-card.ts`, because only Outstanding investigations are suggestions.
- `app/results/subject-results.html` and `.ts`: the part "Investigations" with one group for each status, and Not evaluable.
- `app/results/wording.ts`: M11 to M17 added, M3 removed.
- `testing/`: the 21 stored responses refreshed and 8 real responses added.
- Tests: `results.spec.ts` and `case-state.spec.ts`.

**Acceptance criteria**

| Criterion | Evidence |
|---|---|
| 1 Only Outstanding is a suggestion | Tests for RS-18 and RS-19, and the text check on every stored response |
| 2 Own status for each question | Test for RS-45 with a synthetic response |
| 3 Unanswered performance; performed without a result | Tests for RS-41 and RS-43 on real responses |
| 4 M1 | Tests for RS-21 and FAR-045 on every stored response and section |
| 5 Last sentence of M16 | Tests for RS-41 and RS-43. It follows the returned limitation `RESULT_INTERPRETATION_NOT_APPROVED`, which concerns the investigation's own record only. |
| 6 No repeat, no assessed question | Text check on every stored response |
| 7 Every vignette works | Tests on the stored responses, and the browser check |

**Verification**

- Frontend: 89 tests, 0 failures. The production build succeeds.
- Browser: Chrome with the running backend. All seven vignettes show the statuses of frontend specification Section 39.1. Five further answers in vignettes 5 and 7 were checked, without a page error.
- Stored responses: apart from the approved new parts and the `graphEdges` entries of newly returned investigations, the 21 refreshed responses equal the earlier ones.
- 16 deliberate mistakes, made in a separate copy, were each detected by the tests.

**Changed test expectations** (`results.spec.ts`)

| Test | Change | Reason |
|---|---|---|
| Parts of a result | "Investigation suggestions" is now "Investigations" | Frontend specification Section 30 |
| Items under their subject | One card for each investigation and status; Not evaluable entries are counted too | FAR-040, FAR-041 |
| RS-18, RS-19 | "Applicable and not performed" and "Requiring clarification" are now "Outstanding" and "Applicability question" | Section 34 |
| RS-21 | The statuses of Section 39.1 instead of M3 | M3 is withdrawn |
| RS-31, RS-34 | The new heading, and additional checks of status, M10 and related results | Sections 30 and 34 |
| FAR-080 | Two limitations may appear through M11 and M16 | Decision 1 below |
| RS-3 | The sentence "This is a question, not a recommendation." is exempt from the check for the word "recommend" | Approved wording of M12 |

**Project Owner decisions (2026-12-25)**

1. A warning is not repeated on a card whose status message already states it: `NOT_AN_INSTRUCTION_TO_ORDER` with M11, `PERFORMANCE_UNKNOWN` with M15, and `RESULT_INTERPRETATION_NOT_APPROVED` with the last sentence of M16. All other warnings stay visible.
2. `{result}` in M14 and M17 is the input name with the recorded entry, or only the name.
3. Text without a record: "Nothing is recorded about this investigation. Whether it applies and whether it was performed are unanswered."
4. "Go to the investigation questions" stays for Applicability questions. TASK-048 makes it open the exact question.
5. M1 is shown in every section without an Outstanding investigation.
6. Not evaluable is a group of its own, and M2 also stays at the open question.
7. The note above Outstanding investigations says "The suggestions are parallel" instead of "The entries are parallel", because it appears only there. Its meaning is unchanged.

**Limitations and later integration**

- Contradictory records without an open question are not marked until TASK-048.
- The candidate cards and the notice of evaluated causes are not shown until TASK-049. The response types already contain them.
- Decisions 2 and 3 are recorded here and not yet in the frontend specification. TASK-051 adds them.

### TASK-048 — Adding applicability questions and record warnings

- **Readiness:** **Complete.** Implemented on the branch `feature/investigation-status` and accepted by the Project Owner on 2026-12-25; all five acceptance criteria are met. See the completion record below.
- **Objective:** Let the doctor answer an Applicability question and see contradictory records.
- **Description:** Open the matching investigation question for the right partner from the result. Show M13 at the records concerned wherever they are listed.
- **Dependencies:** TASK-047.
- **Specification references:** FWF-073, FWF-075, FWF-076; FCI-080, FCI-082; FAR-095; RS-42.
- **Affected/expected files:** Frontend `case`, `results` and `shared` folders and their tests.
- **Acceptance criteria:**
  1. The question opens the right investigation and partner, with nothing preselected.
  2. No record exists until the doctor confirms one, and cancelling changes nothing.
  3. Only "applicable" together with "not performed" leads to a suggestion.
  4. The warning also appears without an open question. It prefers no record and suggests nothing.
  5. The link names only the partner and the investigation, so a later change of the form does not affect it.
- **Tests:** Navigation, cancelling, reassessment, and warnings with and without an open question.
- **Completion evidence:** Browser results for vignettes 5, 6 and 7.
- **Out of scope:** New input fields, question scope and changes of the form.
- **Complexity:** Medium.

#### TASK-048 completion record

**Files** (`infertility-debugger-frontend/src`)

- `app/shared/investigation-link.ts` (new): the link, which names only the partner and the investigation, and is used once.
- `app/case/case-information.ts` and `.html`: open the only record, an empty form, or the choice between several records.
- `app/case/record-editor.ts` and `.html`: move to "Does it apply?", only when opened through the link.
- `app/results/record-conflicts.ts` (new): the warning about contradictory records.
- `app/results/record-list.ts` (new): one-line records with the warning once below them. It replaces six copies of the same list.
- `app/results/result-view.ts`, `wording.ts`, `results`, `subject-results`, `investigation-card.ts`, `candidate-card`, `relationship-detail.ts`: show the links and warnings.
- `app/app.ts` and `.html`: lead from the result to the case information.
- `app/model/input-catalog.ts`: the graph name of each of the eight investigations.
- `testing/`: 5 scenarios with real responses. The 29 earlier responses are unchanged.
- Tests: `app.spec.ts`, `results.spec.ts` and `input-catalog.spec.ts`.

**Acceptance criteria**

| Criterion | Evidence |
|---|---|
| 1 Right investigation and partner, nothing preselected | Tests with no record, one record, several records, and a record of the other partner; browser, vignettes 5 and 7 |
| 2 No record before confirmation; cancelling changes nothing | Tests for cancelling, discarding and confirming, including that no request is sent; browser, vignette 5 |
| 3 Only applicable and not performed gives a suggestion | Browser with the backend: unknown applicability and unanswered performance give none; both answers together give Outstanding |
| 4 Warning without an open question | Tests for RS-42 and all three kinds on real responses; browser, vignette 6 |
| 5 Link independent of the form | Test of the exact content of the link; graph names compared with the backend's mapping |

**Verification**

- Frontend: 103 tests, 0 failures. The production build succeeds.
- Browser: Chrome with the running backend. The seven vignettes as loaded show the same statuses as before and no warning. The links, answers and warnings were checked in vignettes 5, 6 and 7, without a page error.
- 21 deliberate mistakes were made in a separate copy. Two were not detected at first (a record of the other partner, and the explanatory sentence despite an answer), so a test was added for each. All 21 are detected now.
- No earlier test expectation was changed.

**Project Owner decisions (2026-12-25)**

1. If exactly one record exists, it opens for correction with its answers unchanged.
2. If several exist, none is selected: "Several records exist for this investigation. Choose the one to correct."
3. After M13, the warning says what the records disagree about: "The records disagree about whether it was performed.", "The records disagree about whether it applies." or "The records show it both as performed and as not applicable." The sentence "A result recorded with the investigation counts as evidence that it was performed." follows only when such a result matters to the contradiction.
4. The warning stands at each full record and once below each one-line list, only in Results. A card that shows M13 does not repeat it.
5. The button "Go to the investigation questions" is at the open question and on the investigation card. Its accessible name adds the investigation and the partner.
6. Only this link scrolls and moves the focus. General behavior belongs to TASK-052.
7. The graph names of the investigations are kept in the input catalog of the frontend.

**Accepted interpretations (Project Owner, 2026-12-25)**

1. A card that shows M13 also says what the records disagree about, because FAR-095 requires it in every part that lists the records. M13 itself is not repeated.
2. The explanatory sentence appears only when the investigation's own record contains a result and its performance question is unanswered. Without an open question, the response does not mark which record contains a result, so the frontend reads this from the submitted record. It does not calculate a status, a contradiction or a suggestion; these come only from the backend.
3. The warning below a one-line list names the investigation and the partner, because such a list can contain several investigations.
4. Case information changed only for the link and the choice between existing records. The warnings stay in Results.

**For later work:** TASK-057 may change the form, but must keep a place for "Does it apply?" that the link can open.

### TASK-049 — Presenting candidate cards and the coverage notice

- **Readiness:** **Complete.** Implemented on the branch `feature/investigation-status` and accepted by the Project Owner on 2026-12-25; all five acceptance criteria are met. See the completion record below.
- **Objective:** Show each supported cause with its basis and its limits.
- **Description:** Card content and order, short descriptions, source passages, the recorded classification apart from the reported details, the complete connected-cause text (M19), and the coverage notice (M20) above all candidates.
- **Dependencies:** TASK-047.
- **Specification references:** Explainability Sections 3.6 to 3.9; FAR-012, FAR-014, FAR-019, FAR-020, FAR-092 to FAR-094; RS-37 to RS-39 and RS-44.
- **Affected/expected files:** Frontend `results` folder and its tests.
- **Acceptance criteria:**
  1. The PCOS and FHA cards of the prepared cases match Explainability Section 3.9.
  2. "Periods every 35 to 60 days" and the recorded oligomenorrhea are shown separately, with "a doctor must confirm it" where the record says so.
  3. The complete POI text is shown, apart from candidates and suggestions.
  4. The notice appears for every result, including an empty case, and follows the returned lists and their order.
  5. Complete descriptions and all evidence stay in the detail.
- **Tests:** Every supported card of the seven vignettes, both prepared cases, a changed `causeCoverage` and an empty case.
- **Completion evidence:** Screenshots of the PCOS, FHA and empty results.
- **Out of scope:** Other visual changes; a list of causes kept in the frontend.
- **Complexity:** Medium.

#### TASK-049 completion record

**Files** (`infertility-debugger-frontend`)

- `src/app/results/supporting-record.ts` (new): one record behind the support, with its classification and note apart from the entry.
- `src/app/results/coverage-notice.ts` (new): the notice of evaluated causes (M20).
- `src/app/results/candidate-card.ts` and `.html`: the six parts of the card in the approved order.
- `src/app/results/result-view.ts`: support in graph order, source passages, connected causes and the lists of the notice, all from the response.
- `src/app/results/results.ts` and `.html`: the part "Evaluated causes".
- `src/app/results/subject-results.ts` and `.html`: the statement for a person or the couple without a supported cause.
- `src/app/results/wording.ts`: M18a, M18b, M19, M20 and the two texts below.
- `src/styles.css`: spacing of the records, and lines that set M19 apart.
- `src/testing/prepared-cases.ts` (new), `scenarios.ts`, `responses.ts`, four new responses, and `tools/capture-responses.ts`: send the two prepared cases unchanged.
- `src/app/results/results.spec.ts`: 30 new tests.

**Acceptance criteria**

| Criterion | Evidence |
|---|---|
| 1 PCOS and FHA cards match Section 3.9 | The complete visible text of both cards, tested on real responses to the unchanged prepared cases; browser |
| 2 Classification apart from the reported details, with the note | Tests with and without a note, and for a note of another record; browser |
| 3 Complete POI text, apart from candidates and suggestions | Exact text on every card concerned; POI only in the contextual list, and in no question or investigation |
| 4 Notice for every result | Exact text for all 38 responses, including the empty case; changed, reordered and empty lists |
| 5 Complete descriptions and all evidence in the detail | Test of every supported card in all 38 responses |

**Verification**

- Frontend: 133 tests, 0 failures. The production build succeeds. The 34 earlier responses are unchanged.
- Browser: Chrome with the running backend, all seven vignettes, both classified cases and an empty case, without a page error. The form cannot record a note, so the check added it to the request.
- The browser check found a missing space between the name of a record and its entry, and an unmet condition that seemed to belong to the POI text. Both are corrected; the space has its own test.
- For the corrections below, 16 more deliberate mistakes were made and are all detected.
- Every situation of the table below was entered through the form with the real backend, also after the only record was removed again. All API answers were 200, without page errors.
- 30 deliberate mistakes were made in a separate copy, and the tests detect all of them. One of the first 30 changed no behavior and was replaced by a real one.

**Changed test expectations**

1. The list of headings (RS-1) and the number of parts (RS-5, from 20 to 21) include "Evaluated causes".
2. The check for likelihood and recommendation words (RS-3) leaves out the quoted source title and location, as it already did for quoted graph text, and the exact text of M19. One title begins with "Recommendations", and M19 says "suspected".

**Project Owner decisions (2026-12-25), for the frontend specification in TASK-051**

1. The note of a classification is shown whenever the backend returns one (`classificationProvenance.methodOrContext`). The form gets no field for it.
2. After a note: "The support based on this record depends on this classification."
3. Supporting relationships follow graph order. The order of candidates does not change.
4. The card cites a source by title, year and location. Identifier and link are in the detail. A missing part is left out.
5. A supporting record shows entry, context and classification first, and state, partner and origin in a smaller line. The same record further down the card is shown as "The same {input} record as above."
6. The names of satisfied relationships and "Condition met" are in "Reference details". Unmet conditions and open questions stay visible below the six parts.
7. The part "Evaluated causes" stands at the top of Results, below the provisional statement. Without any support it begins with M4, followed by the complete notice.
8. In the notice, a cause name begins with a small letter; a name for which that is wrong needs a review before it enters the graph. "Only" is used for a partner with exactly one cause. Male-factor infertility is recognized by its identifier, has its own sentence and is not in the general list.

**Accepted interpretations (Project Owner, 2026-12-25)**

1. If a card has several records of the same input, each is shown in full, because "as above" would not say which one is meant.
2. The entry stands in quotation marks after a colon, as in the other lists of the results.
3. "Reference details" of a card adds the relationships of a connected cause under "Connection to {cause}, which this version cannot evaluate", because FAR-093 requires them there.
4. A supporting record without a classification says "Not classified." (FCI-051).

**Accepted presentation corrections (Project Owner, 2026-12-25)**

They follow from UX-008 and UX-009 and replace earlier approved texts. They are merged into the specifications with the UX amendment of 2026-12-25.

| # | Before | Now | Specification to reconcile |
|---|---|---|---|
| 1 | M18b: "At least one recorded finding matches a relationship in the graph." | "At least one recorded finding matches the evidence this application uses for this cause." The second sentence is unchanged. | M18b; Explainability Sections 3.6 and 3.9 |
| 2 | M20: "Also in the graph, but not evaluated:" and "Some causes are not in the graph at all." | "Known to the application, but not evaluated:" and "Some causes are not covered at all." | M20; Explainability Section 3.8 |
| 3 | M4: "No possible cause has graph support in this assessment." | "The recorded information does not support any of the causes this version evaluates. This does not exclude any cause." For one person: "The recorded information does not support any cause this application can currently evaluate for the {Female/Male} partner. This does not exclude any cause." See the table of the empty case below. | M4; FAR-012 |
| 4 | "{Finding} → supports → {Cause}: Condition not met" | "{Finding}: the recorded information does not meet the condition for supporting {Cause}." | FAR-021, FAR-022, Section 33 |
| 5 | "Some connected relationships are outside what this version of the application can evaluate. They are in the detail." | "Some related information cannot be evaluated by this version. See the detail." | Section 32 |
| 6 | "origin: Not established" | Not shown in cards and one-line records of Results. A known origin and an entered source description stay. | FAR-023; FCI-119 of the form amendment |

The detail of every candidate card is one closed section, "Reference details". It holds the identifiers, the complete original texts, all evidence and the links.

**The empty case (accepted as implemented on 2026-12-25).** An empty case is never presented as if information had been evaluated.

| Recorded | Top of the results | Female or Male partner | Couple |
|---|---|---|---|
| Nothing at all | "No patient information has been recorded for the couple." | "No patient information has been recorded for the {Female/Male} partner." | "No patient information has been recorded for the couple." |
| Something, but nothing for this partner | M4 | "No patient information has been recorded for the {Female/Male} partner." | "The recorded information does not support any cause this application can currently evaluate for the couple. This does not exclude any cause." |
| Something, and no evaluated cause is supported | M4 | "The recorded information does not support any cause this application can currently evaluate for the {Female/Male} partner. This does not exclude any cause." | As above |

Unknown, Not assessed and Not applicable are answers, so they count as recorded. The findings of the couple can rest on the records of both partners. Therefore the couple has no recorded information only if the whole case is empty.

**Approved wording (Project Owner, 2026-12-25)**

1. A condition that could not be settled: "{Finding}: It could not be determined whether the recorded information supports {cause}."
2. A condition that cannot be evaluated: "{Finding}: The application cannot currently assess whether this information supports {cause}." The two stay distinct.
3. The couple has its own versions of the statements above.
4. Only established abbreviations stand alone: AMH, FHA, FSH, LH, PCOS, POI and TSH. Every other name is shown in full. The full name with its abbreviation is preferred on first use where available; correction 4 keeps its approved form "FSH: …".

Two scenarios were added with real backend responses: `only-couple` and `only-male`. The 36 earlier responses are unchanged.

Changed test expectations: only the replaced texts, the removed "Not established", the wording of an unmet condition, and the statement at the top of an empty case. No test was removed.

**Deferred to the Results step (UX-008 and UX-009), by decision of the Project Owner.** These are not defects of TASK-049. The UX specification amendment and its tasks must include them:

1. The remaining technical headings and texts, such as "Graph-supported provisional candidates" and "Graph coverage".
2. The empty parts, also in an empty case, such as "No finding was derived from the recorded information."
3. The first line of a card that cannot be assessed: "Connected to recorded information that does not apply." becomes "This cause cannot currently be assessed by the application."

**For later work:** Only prepared cases contain a note. A field for it in the form needs a separate decision.

#### UX decisions of 2026-12-25

The Project Owner added three requirements to UX-001 to UX-006 of the [form amendment](specifications/04-frontend/clinical-input-forms-amendment.md) and approved the direction below. The UX amendment was accepted on 2026-12-25 with decisions H1 to H7 and governs where it is more specific. **Nothing in this section is implemented, except the TASK-049 corrections above.** Each step needs its own authorization.

| # | Requirement |
|---|---|
| UX-007 | Compact card actions: a pencil (Edit) and a trash icon (Remove) in the upper-right corner, with accessible names, tooltips, keyboard use and suitable click areas. Remove still asks first. |
| UX-008 | No technical terms, such as graph, node, edge, relationship or mapping, in the doctor-facing application. |
| UX-009 | Only information that was recorded, that the application concluded, or that needs the doctor's attention. |

**Decisions**

1. The UX work comes before TASK-050 and TASK-051.
2. "Add another" leaves the cards. "Add information" keeps its function and says when a second record does not replace the existing one.
3. Identifiers, sources and original texts stay in one closed section, "Reference details".
4. "Not established" as an origin is hidden on cards and in Results, and stays in the form. Explicit answers such as Unknown or Not assessed are never discarded.
5. Empty parts are not shown. This replaces the empty-part rule of FAR-003 with FAR-102.
6. The single body-weight field stays. Separate inputs are a deferred decision, to be reviewed before the form is changed (TASK-056).
7. The vignette reports may keep technical terms, because they serve traceability.

**Visibility rules (UX-009)**

| Information | Rule |
|---|---|
| Reported positive finding | Visible |
| Reported negative finding | Visible; never an exclusion of a cause |
| Unknown, Not assessed or Not applicable, chosen by the doctor | Visible |
| Recorded classification, conclusion of the application | Visible, and clearly distinguished |
| Unrecorded field, empty part | Hidden |
| Finding that could not be derived | Hidden, unless the doctor has to act on the uncertainty |
| Important missing information | Shown once, with what is open and what the doctor can do |

The safety statements, the coverage notice and the list of recorded information that was not used stay.

**Wording safeguards:** "Not evaluable" becomes "This cause cannot currently be assessed by the application.", never "Does not apply to the recorded information". "Graph coverage" becomes "Investigation options for the open questions". Related but not supported, evaluated but not supported, not currently assessable, not applicable and not assessed stay distinct. No wording changes a clinical meaning or a backend classification.

**Revised sequence**

1. TASK-049, with the corrections above. **Complete** on 2026-12-25.
2. One UX specification amendment: the form amendment and UX-007 to UX-009. **Accepted** on 2026-12-25 and merged.
3. Case Information: UX-001, UX-002, UX-007 and the content of the cards.
4. Results: UX-008 and UX-009.
5. Entry form, simple fields: UX-003 to UX-006.
6. Entry form, investigations.
7. TASK-050.
8. TASK-051.

Steps 3 to 6 are the tasks TASK-052 to TASK-057 below.

### UX tasks: TASK-052 to TASK-057

**The Project Owner approved these tasks and their order on 2026-12-25 (H7). TASK-052 to TASK-057 are Complete.** Approval of this breakdown does not authorize implementation. The requirements are in the [frontend specification](specifications/04-frontend/frontend-workflows-input-and-results.md), and the criteria, field table and loss checks in the [UX amendment](specifications/04-frontend/clinical-input-forms-amendment.md). These tasks replace the phases UX 3a and UX 3b.

**Merged first:** the accepted amendment is merged into the approved documents, so that no two conflicting texts apply. That change has its own commit, which the Project Owner authorizes separately.

**For every task**

- Separate authorization, review, acceptance and commit.
- Frontend only. The backend, API, graph, policies, mappings, medical sources and prepared cases stay unchanged.
- Stored responses are never edited. New ones come only from the unchanged backend.
- The complete frontend suite, the production build and a browser check with the real backend pass. Every changed test expectation is explained and names its requirement.
- Deliberate mistakes in a separate copy are detected. From TASK-053 on, the inventory test (amendment Section 17) passes and never becomes shorter.

| Order | Task | Depends on | Complexity |
|---|---|---|---|
| 1 | TASK-052 Case Information: partner labels and sticky headings | TASK-049 (Complete); merged amendment | Medium |
| 2 | TASK-053 Record cards and their actions | TASK-052 (Complete) | Medium |
| 3 | TASK-054 Wording and "Reference details" | TASK-053 (Complete) | Medium |
| 4 | TASK-055 Visibility and structure of the results | TASK-054 (Complete) | High |
| 5 | TASK-056 Form for simple fields | TASK-055; review of the body-weight question | High |
| 6 | TASK-057 Form for investigations | TASK-056 | High |
| 7 | TASK-050 Vignette reports | TASK-046 (Complete), TASK-057 | Medium |
| 8 | TASK-051 Final verification | TASK-048 and TASK-049 (Complete), TASK-050, TASK-052 to TASK-057 | Medium |

### TASK-052 — Case Information: partner labels and sticky headings

- **Readiness:** **Complete.** Implemented on the branch `feature/investigation-status` and accepted by the Project Owner on 2026-12-26; the acceptance criteria are met. See the completion record below.
- **Objective:** Let the doctor always see whose information is shown and add to it from anywhere.
- **Description:** Remove the repeated partner labels in Case Information, keep the section heading and "Add information" in view, and bring an opened form into view with the focus.
- **Dependencies:** TASK-049 (Complete); merged amendment.
- **Specification references:** UX-001, UX-002; FCI-110 to FCI-113; amendment Section 3.1.
- **Affected/expected files:** Frontend `case`, `shared`, `styles.css` and their tests.
- **Acceptance criteria:** Amendment criteria 1 to 3. The partner is still named in error lists, removal questions and accessible names. The results still name it as today.
- **Tests:** Each row of Section 3.1 by mouse and keyboard; all three sections; 1256 and 420 pixels; a very low window; the link of TASK-048 with no record, one record and several.
- **Completion evidence:** Screenshots of a long case while scrolling, in both widths.
- **Out of scope:** Icons, wording, fields of the form, sticky headings in the results.
- **Complexity:** Medium.

#### TASK-052 completion record

Implemented and accepted on 2026-12-26. Only the frontend changed.

**Changed files** (in `infertility-debugger-frontend/`)

- `src/app/case/case-information.html` and `.ts`: no repeated partner label; accessible names with the partner; scrolling and focus after opening, confirming, cancelling and removing.
- `src/app/case/record-editor.html` and `.ts`, `src/app/case/input-picker.ts`: the opened form or list comes into view and receives the focus. A followed link still leads to "Does it apply?".
- `src/app/shared/record-summary.ts`: the partner label is optional. The results still show it.
- `src/app/shared/bring-into-view.ts` (new): scrolls to an element and gives it the focus.
- `src/styles.css`: sticky section headings in Case Information only.
- `src/app/app.spec.ts`: 13 new tests.

**Acceptance criteria**

| Criterion | Verified by |
|---|---|
| 1 The partner is not repeated in a section, and is still named in error lists, removal questions and accessible names | Tests with all seven vignettes and all three sections |
| 2 Heading and action stay, and the next heading replaces them | Browser, all three sections, at 1256 × 900, 420 × 800 and 1256 × 500 pixels |
| 3 Every row of Section 3.1 | Tests, and the browser by mouse and keyboard in the same sizes. **Except W14**, which belongs to TASK-053 |

**Verification**

- Complete frontend suite: 146 tests pass. The production build succeeds.
- 165 browser checks with the real backend pass, including the link with no record, one record and several. All seven vignettes are assessed.
- 14 deliberate mistakes were detected: 12 in a separate copy by the tests and 2 in the styles by the browser check.

**Changed test expectations:** four form headings no longer name the partner (FCI-110). The check that a form opened without a link does not take the focus is reversed, because FCI-113 requires the focus.

**Implementation details and limits**

1. Below a window height of 30rem (480 pixels at the normal text size), the heading scrolls with the page.
2. The specimen statement still names the partner, as FCI-022 requires.
3. When the doctor cancels the question about discarding changes, the form and its content stay, but the focus does not return to the form. This was so before, and Section 3.1 does not cover it.
4. An enlargement of 200 % was simulated by a smaller window.

### TASK-053 — Record cards and their actions

- **Readiness:** **Complete.** Implemented on the branch `feature/investigation-status` and accepted by the Project Owner on 2026-12-26; the acceptance criteria are met. See the completion record below.
- **Objective:** Make cards short without losing an action or an entry.
- **Description:** First add the inventory test, the additional stored responses and the stored requests. Then replace the three buttons with two icons, move the function "Add another" to "Add information", and show only recorded content on a card.
- **Dependencies:** TASK-052.
- **Specification references:** UX-007, UX-009, UX-003 (display); FCI-124 to FCI-129; amendment Sections 10 and 17.
- **Affected/expected files:** Frontend `case`, `shared`, `testing`, `tools`, `styles.css` and their tests.
- **Acceptance criteria:**
  1. Amendment criteria 22 to 26.
  2. The inventory test passes on the display before this task and after it.
  3. The investigation card in the results still shows "Unanswered" (FAR-108).
  4. The seven vignette requests are unchanged.
- **Tests:** Both icons by mouse and keyboard; tooltip; two and three records of one field; cancelling; an unfinished edit; each removed line of a card against each kept one.
- **Completion evidence:** Cards of vignette 1 before and after, and the list of what the inventory test checks.
- **Out of scope:** Fields of the form, wording other than Section 10 and W14, parts of the results.
- **Complexity:** Medium.

#### TASK-053 completion record

Implemented and accepted on 2026-12-26. Only the frontend changed.

**Changed files** (in `infertility-debugger-frontend/src/`)

- `app/case/case-information.html` and `.ts`, `app/case/record-editor.html` and `.ts`: two icons on each card instead of three buttons; a further record of the same field is added through "Add information" and never replaces the first.
- `app/shared/icon-button.ts` (new): an icon with its accessible name and tooltip.
- `app/shared/record-summary.ts`: a card in Case Information shows only recorded content. The results are unchanged.
- `styles.css`: the cards and icons.
- `app/case/record-cards.spec.ts` (new), `app/app.spec.ts`: tests of the cards.
- `app/results/inventory.spec.ts`, `testing/inventory.ts` (new): the permanent inventory test.
- `testing/requests.ts` and the seven vignette requests (new), nine further stored responses, `testing/scenarios.ts`, `testing/responses.ts`.

**Verification**

- Complete frontend suite: 322 tests pass. The production build succeeds.
- The inventory test passed on the display before the card change and passes after it.
- 209 browser checks with the real backend pass. The 38 earlier stored responses are reproduced unchanged.
- 28 deliberate mistakes in a separate copy were detected.

**Limit of the inventory test, accepted by the Project Owner:** it checks every record with its entry, state and classification, but not its context, source, origin or reference range. It can take the unit of a range for the unit of the value. All of these are shown today, and `results.spec.ts` covers them with single examples. A test of every field was decided to be outside this task.

### TASK-054 — Wording and "Reference details"

- **Readiness:** **Complete.** Implemented on the branch `feature/investigation-status` and accepted by the Project Owner on 2026-12-26; the acceptance criteria are met. See the completion record below.
- **Objective:** Use language a doctor understands without knowing the application.
- **Description:** Replace the texts and labels of amendment Sections 4.3, 9.1 and 11.3 everywhere at once, and collect technical content in closed "Reference details". No part is moved or hidden.
- **Dependencies:** TASK-053.
- **Specification references:** UX-008, UX-005 (wording), UX-004 (labels); FAR-097 to FAR-099.
- **Affected/expected files:** Frontend `results`, `case`, `model`, `shared` and their tests.
- **Acceptance criteria:**
  1. Amendment criteria 17 (texts), 18, and 27 to 30.
  2. Each situation of Section 11.2 keeps its own text.
  3. The number and order of parts, candidates, questions and investigations are unchanged.
- **Tests:** A search for technical terms in every stored response, with visible text, accessible names and errors; a comparison of all technical content before and after.
- **Completion evidence:** A list of every changed text with its approval.
- **Out of scope:** Hiding or moving a part; controls of the form.
- **Complexity:** Medium.

#### TASK-054 completion record

Implemented and accepted on 2026-12-26. Only the frontend changed.

**What changed** (in `infertility-debugger-frontend/src/app/`)

- `model`, `results/wording.ts`, `shared/unused-information.ts` (new): the texts and labels of amendment Sections 4.3, 9.1 and 11.3. Their approval is recorded there.
- `results`: unmet and unsettled conditions are stated with M25 to M27 outside "Reference details". W3 and W4 follow the returned `upstreamInputIds`.
- `shared/reference-details.ts` (new): one closed "Reference details" for each explanation with technical content, and one for the whole assessment. Its accessible name says what it belongs to. Unknown limitation and error codes stand only there.
- `case`: "Edit" instead of "Correct", W1, W2, W8 to W12, and the text for an unknown error code.
- The tests and `testing/inventory.ts` follow the approved texts.

**Verification**

- Complete frontend suite: 330 tests pass, 8 of them new. The production build succeeds.
- No technical term of FAR-097 remains in the results outside "Reference details" and quoted text, in all 47 stored responses, including accessible names.
- The technical content of all 47 responses was compared before and after: nothing is missing, and the number and order of parts, causes, questions, investigations and records are unchanged.
- The Project Owner accepted the task after targeted browser checks.

**Left for later tasks**

1. TASK-055: "Other recorded information" still lists every record, "Questions still open" is also a heading under Investigations, and the hint about an approved investigation link remains.
2. TASK-056: W12 also appears when a value is entered without a state, because the present form asks for the state separately.
3. The README still says "Correct" in three places.

### TASK-055 — Visibility and structure of the results

- **Readiness:** **Complete.** Implemented on the branch `feature/investigation-status` and accepted by the Project Owner on 2026-12-26; the acceptance criteria are met. See the completion record below.
- **Objective:** Show only meaningful information and lose none.
- **Description:** Leave out empty parts, bring open questions together, replace "Use of recorded information" with "Other recorded information", and show each safety statement once.
- **Dependencies:** TASK-054.
- **Specification references:** UX-009, UX-001 (results); FAR-100 to FAR-111; amendment Sections 12 and 17.
- **Affected/expected files:** Frontend `results` and its tests, `styles.css`.
- **Acceptance criteria:**
  1. Amendment criteria 21 and 31 to 41.
  2. Candidates, their groups and order, support, investigation statuses and the notice are unchanged.
  3. Every contradiction warning and the button to the investigation questions stay.
  4. When the investigation options are left out, M20, every investigation with its status, every open question and every limitation that FAR-080 does not name as secondary stay visible.
- **Tests:** The inventory test on all responses; every kind of empty part; a response with an unsettled condition without an open question; one hidden item at a time as deliberate mistakes.
- **Completion evidence:** Height and number of lines of each vignette before and after; screenshots of vignettes 1, 6 and 7 and the empty case.
- **Out of scope:** New explanations, the form.
- **Complexity:** High.

#### TASK-055 completion record

Implemented and accepted on 2026-12-26. Only the frontend changed.

**What changed** (in `infertility-debugger-frontend/src/`)

- `app/results`: a part without content is left out with its heading (FAR-102). "Questions still open" has one entry for each question, with its reason, records and next step, including M28 to M30 (FAR-105). "Other recorded information" lists only records that were not used or that no other part of their section shows (FAR-101).
- The provisional statement, M8 and M20 stand once in every result, and M1 once whenever no investigation is Outstanding for anyone (FAR-104). The investigation options appear only with a combination; otherwise only the two secondary limitations move to "Reference details" (FAR-109).
- `app/shared/record-summary.ts`: "Unanswered" appears on investigation cards only (FAR-108).
- `testing/inventory.ts`: follows the approved places and the one-line form of a record. Its list did not become shorter.

**Verification**

- Complete frontend suite: 384 tests pass. The production build succeeds.
- The inventory test finds nothing missing in all 47 stored responses.
- M1 is shown once, outside "Reference details", in the 42 stored cases without a suggestion, and not in the 5 with one.
- Browser check of the empty case and vignettes 1, 6 and 7: no console error and no horizontal overflow.
- Visible lines before and after: empty 75 and 26; vignettes 1 to 7: 171 and 109, 183 and 107, 170 and 113, 189 and 138, 162 and 105, 135 and 82, 204 and 150. They were counted before a last revision that removed a few repeated sentences.

**Known limits**

1. A record that was not used can stand both at a related cause and under "Other recorded information", as FAR-101 requires.
2. The inventory test does not check context, source, origin or reference range. One separate test checks them for the one-line form.

### TASK-056 — Form for simple fields

- **Readiness:** **Complete.** Implemented on the branch `feature/investigation-status` and accepted by the Project Owner on 2026-12-26; the acceptance criteria are met. No decision on separate inputs for weight, BMI and weight history was made, so the present field stays. See the completion record below.
- **Objective:** Give each field a natural control and ask only what fits it.
- **Description:** New controls for the 24 fields without investigation questions and for Other information. The form sets the state and starts the origin as "Not established".
- **Dependencies:** TASK-055; review of the body-weight question.
- **Specification references:** UX-003 to UX-006; FCI-114 to FCI-123; amendment Sections 4 to 6, 7.1, 7.3 and 8.
- **Affected/expected files:** Frontend `case`, `model`, `api/request.ts` and their tests.
- **Acceptance criteria:**
  1. Amendment criteria 4 to 7, 12, 13, 17 and 19, and criteria 14 to 16 and 42 for these fields.
  2. No field sets a classification, a negative finding or an origin by itself.
  3. The investigation form works as before, including the link of TASK-048.
- **Tests:** Each field with every choice; old and new form compared by their assessment on the real backend; every existing record opened and confirmed unchanged.
- **Completion evidence:** A table of all fields with control, request and result of the comparison.
- **Out of scope:** Investigations; new input keys; entering results from a report in one step.
- **Complexity:** High. If the review shows that it is too large, it is split into findings and background, and laboratory and imaging results.

#### TASK-056 completion record

Implemented and accepted on 2026-12-26. Only the frontend changed.

**What changed** (in `infertility-debugger-frontend/src/app/`)

- `model/input-form.ts` (new): what the form of each of the 24 fields and Other information asks, as in Section 7.3 of the UX amendment.
- `case/record-editor`: shows only that. Entering something sets "Recorded"; an answer the doctor chose is never replaced. The origin starts as "Not established".
- `model/record-validation.ts`: an entry or an answer is needed, for an age a number, and for a duration a number with months or years. What an existing record already contained never prevents confirmation.
- The form for investigations is unchanged.

**Verification**

- Complete frontend suite: 472 tests pass, 88 of them new. The production build succeeds.
- The requests of all seven vignettes are unchanged.
- Old and new form on the real backend: 168 pairs for all 25 forms, with no difference in the assessment. The requests differ only in the origin, the unit of an age, and the number and unit of a duration (amendment Section 13.4).
- Browser check of six forms, two of them also at 420 pixels: no console error and no horizontal overflow.

**Details accepted with the task**

1. Messages that the specification does not contain: "Enter the age as a number, in years.", "Enter a number, and choose months or years." and "Choose months or years."
2. "Recorded" appears among the choices once something is entered, so that a mistaken answer can be taken back.
3. If an existing record has a text and the answer Unknown, changing the text keeps Unknown (FCI-115).

### TASK-057 — Form for investigations

- **Readiness:** **Complete.** Implemented on the branch `feature/investigation-status` and accepted by the Project Owner on 2026-12-26; the acceptance criteria are met. See the completion record below.
- **Objective:** Ask the three separate facts clearly and keep the way from a question to its answer.
- **Description:** The form of amendment Section 7.2 for the eight investigations, with the safeguards of Section 14.
- **Dependencies:** TASK-056.
- **Specification references:** UX-004 to UX-006; FCI-080 to FCI-083; FWF-070 to FWF-077; amendment Sections 7.2 and 14.
- **Affected/expected files:** Frontend `case`, `model`, `api/request.ts` and their tests.
- **Acceptance criteria:**
  1. Amendment criteria 8 to 11 and 20, and criteria 14 to 16 and 42 for these fields.
  2. All seven safeguards of Section 14 hold, with the present tests of TASK-048 checking the same things.
  3. Unanswered and Unknown stay different in the form, the request and the results.
- **Tests:** Every row of Section 7.2 against the real backend, including the derived status; contradictory answers; the link from vignettes 5 and 7 with no record, one and several, for the right partner.
- **Completion evidence:** The table of Section 7.2 with the actual requests and statuses.
- **Out of scope:** Which question an investigation addressed; interpreting results.
- **Complexity:** High.

#### TASK-057 completion record

Implemented and accepted on 2026-12-26. Only the frontend changed.

**What changed** (in `infertility-debugger-frontend/src/app/`)

- `case/record-editor`: asks "Does it apply?", "Was it performed?" and "What was the result?". "Is there a report?" follows only for a performed investigation without a result. The state is not asked; it is shown before confirmation. The origin starts as "Not established" under "Source and details".
- `model/input-form.ts`: sets the state as in Section 24.1. An existing record keeps its state until its applicability, performance or result is changed.
- `model/record-validation.ts`: an origin is not required, and contradictory answers do not prevent confirmation (FCI-039).

**Verification**

- Complete frontend suite: 505 tests pass, 33 of them new. The production build succeeds. The tests of TASK-048 check the same safeguards.
- 37 combinations were entered through the form for a tubal patency assessment in vignette 5 and sent to the real backend. Changing only the origin changed no assessment.

| Situation | State sent | Lifecycle answers sent | Status or rule |
|---|---|---|---|
| Not performed | `NOT_ASSESSED` | `NOT_PERFORMED` | Applicability question |
| Applies and not performed | `NOT_ASSESSED` | `APPLICABLE`, `NOT_PERFORMED` | Outstanding |
| Performed, without a result, with each report answer or none | `MISSING_NOT_RECORDED` | `PERFORMED`, the report answer if given | Performed |
| Performed, with a result | `POSITIVE` | `PERFORMED` | Performed |
| Result, performance unanswered | `POSITIVE` | None | Performed |
| Performance unknown, with or without a result | `POSITIVE` or `MISSING_NOT_RECORDED` | `UNKNOWN` | Record unclear |
| Does not apply, with performance unanswered, not performed or unknown | `NOT_APPLICABLE` | `KNOWN_NOT_APPLICABLE`, the performance answer if given | Not applicable |
| Only "Applicable" | `MISSING_NOT_RECORDED` | `APPLICABLE` | Record unclear |
| Only applicability unknown | `MISSING_NOT_RECORDED` | `UNKNOWN` | Applicability question |
| Existing record with "Performed" | `NOT_ASSESSED` | `PERFORMED` | Performed |
| Result and not performed | `NOT_ASSESSED` | `NOT_PERFORMED` | Rejected: L2, L13 |
| Result and does not apply | `NOT_APPLICABLE` | `KNOWN_NOT_APPLICABLE` | Rejected: L7 |
| Performed and does not apply | `NOT_APPLICABLE` | `KNOWN_NOT_APPLICABLE`, `PERFORMED` | Rejected: L6 |

- Browser check, also at 420 pixels: no console error and no horizontal overflow. A rejected contradiction stayed as entered.

**Details accepted with the task**

1. The specification gives no text for contradictory answers. The form names the conflict and adds: "Which is right? Both are kept until you change one of them."
2. The report question stands below the result, so that the result field does not move while the doctor types.

**Effect on the existing tasks:** The content of TASK-050 is unchanged. TASK-051 also checks the criteria of TASK-052 to TASK-057. The texts of TASK-049 are merged as far as the amendment contains them; TASK-051 adds the rest.

### TASK-050 — Regenerating the seven vignette reports

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-050-completion-record). **Revised and approved on 2026-12-26.** The text approved on 2026-12-24 described graph 2.2.0, for example that no investigation is Outstanding. It is in the Git history.
- **Objective:** Produce the seven reports under the new rules from the unchanged cases.
- **Description:** Adapt `generate_reports.py` to the new response, regenerate the reports, and replace the outdated results and limitations in their README with the actual ones.
- **Dependencies:** TASK-064. It is placed after TASK-068 in the [current order](#order-and-dependencies).
- **Specification references:** Frontend specification Section 44.4; Next-Step Prioritization Sections 3 and 16.6; Explainability Sections 3.6 to 3.10.
- **Implementation-plan references:** Sections 19.6 and 19.7 step 7.
- **Affected/expected files:** `vignette-assessments/`, except its `cases` folder.
- **Acceptance criteria:**
  1. The seven case files are byte-identical.
  2. Causes, groups, evidence, statuses and suggestions match the accepted results of TASK-064 for the same requests.
  3. Every suggestion and every withheld test has a cited reason, and each report without a suggestion says why.
  4. A menstrual classification chosen when the case was prepared is marked as needing a doctor's confirmation, and support that rests on it as conditional.
  5. PCOS reports name the criteria used and the 18-year convention.
  6. The README states the known limitations, and does not call the results a clinical validation.
  7. A second run gives identical files.
- **Tests:** Checksums of the cases, a repeated run, and an automatic comparison with the results of TASK-064.
- **Completion evidence:** A short comparison of the old and new reports.
- **Out of scope:** Changing a case, adding an answer to obtain a suggestion, and code for a single vignette.
- **Complexity:** Medium.

#### TASK-050 completion record

Completed on 2026-12-26. Only the reports, their script, their README and this file changed. The case files, graph, policies, mappings, backend, frontend and desktop package are unchanged.

**Result:** [`vignette-1.md`](vignette-assessments/vignette-1.md) to [`vignette-7.md`](vignette-assessments/vignette-7.md) in `app-specification/vignette-assessments/`, in Markdown, with the same sections in the same order. `generate_reports.py` was rewritten for the current response. It rearranges the answer and has no clinical logic and no branch for a vignette. It takes the input names and guideline notes from the frontend, so that both use the same approved words.

| Criterion | Evidence |
|---|---|
| 1 | The SHA-256 checksums of the seven case files are equal before and after, and Git shows no change since commit `f8c4e4a` |
| 2 | An automatic comparison with the seven "Prepared case" entries of the TASK-064 results: causes with their relationships, PCOS features, statuses, suggestions, missing classifications and guideline notes. 268 checks, none failed |
| 3 | The same comparison checks the reason and main citation of every suggestion and the citation of every withheld test. Reports 2 and 6 have no suggestion and say why |
| 4 | Every prepared menstrual classification is marked. Each cause, suggestion or withheld test that rests on it is called conditional |
| 5 | Reports 1 and 2 name the adult criteria, the counted features and the 18-year convention |
| 6 | The README states the results, limits and that this is no clinical validation |
| 7 | A second run gave seven identical files |

**Old and new reports.** The [README](vignette-assessments/README.md#compared-with-the-earlier-reports) compares them. The main changes: PCOS in vignette 2 is only to consider instead of tied with FHA, and vignettes 1, 3, 4, 5 and 7 now have suggestions with sources.

**Reading pass.** All seven reports were read once and then corrected; the source tables were checked automatically against the graph. Corrections: the summary now names every cause that waits for a classification, passage summaries no longer look like quotations, and two choice labels use the approved words.

**Observations, no rule changed**

- Section 44.4 expects note G1 for vignette 4 with regular periods. That row describes the input form, where nothing is recorded about ovulation. Prepared case 4 records it as unknown, so the approved condition "no record about ovulation" is not met. TASK-064 accepted both results.
- The earlier README said that each case records the note "a doctor must confirm it". Only cases 1 and 2 do. The cases stay unchanged; the reports add the note for cases 4 to 7.
- Vignette 3 has a prolactin result, so its report has no prolactin suggestion. A temporary copy without that result returned prolactin measurement as Outstanding by E060, with hyperprolactinemia supported provisionally.
- The root README still shows the earlier results of the seven cases. It is outside the files of this task and belongs to TASK-051.

**Not run:** the backend, frontend, desktop and packaged test suites, because no application code changed.

### TASK-051 — Verifying the complete change and closing the documentation

- **Readiness:** Complete (2026-12-26), with a reduced test scope set by the Project Owner. See the [completion record](#task-051-completion-record). **Revised and approved on 2026-12-26.** The earlier text is in the Git history.
- **Objective:** Confirm the whole change and make the documents describe what exists.
- **Description:** Run everything from a clean state. Replace "specified, not implemented" notes with the actual state in the specifications, implementation plan, README, `CLAUDE.md`, vignette README and this file. Also add the approved display decisions still missing in the frontend specification: from TASK-047 the message for an investigation without a record and the format of `{result}` in M14 and M17, and the texts of TASK-048 and TASK-049, as far as they still apply.
- **Dependencies:** TASK-050 and TASK-058 to TASK-068.
- **Specification references:** Amendment record Section 9; Next-Step Prioritization Section 16; all criteria that this amendment, the amendment of 2026-12-24 and the UX amendment added or changed.
- **Implementation-plan references:** Sections 11, 12, 19.6 and 19.9.
- **Affected/expected files:** Documentation. Code only for a correction the Project Owner approves.
- **Acceptance criteria:**
  1. Every new or changed criterion has evidence. The 20 criteria of the amendment record are listed one by one.
  2. All backend, frontend and desktop tests pass from a clean checkout, and all production builds succeed.
  3. The application runs locally with the documented commands. All seven vignettes and the three scenarios were checked in it.
  4. The regression baseline holds, and every recorded difference from graph 2.2.0 has its requirement.
  5. The graph, policy, mapping and vocabulary files and the seven case files are unchanged since commit `f8c4e4a`.
  6. No document describes old behavior as current. The known limitations and the 59 edges are named in the README and the final report.
  7. A search finds no edge, group, disease or vignette used in a rule of the code.
  8. The working tree contains only intended files.
- **Tests:** All suites, all builds, the README commands, and a browser check including keyboard use and 420 pixels.
- **Completion evidence:** The final criterion table, test totals, checksums and remaining limitations.
- **Out of scope:** New behavior or requirements, publishing an installer and a release.
- **Complexity:** Medium.

#### TASK-051 completion record

**Scope set by the Project Owner (2026-12-26):** no repetition of complete test suites that had passed, and no production build for documentation. The frontend suite was run once. This replaces "Run everything from a clean state" and the clean checkout in criterion 2.

**Result:** the documents describe the application as it is. No code, clinical rule, graph, mapping or prepared case was changed.

**Changed documents:** root README; `CLAUDE.md`; status notes in the specifications, the specification index and the implementation plan; this file; dated notes in the Stage 1 proposal, the graph change review, graph decision D-034 and the graph validation report. The frontend specification received the missing display decisions of TASK-047 to TASK-049 (Section 38.2, `{result}`, and Section 38.4). The texts for an investigation without a record are the reasons of M31 since 2026-12-26.

**Acceptance criteria**

| # | State | Evidence |
|---|---|---|
| 1 | Met | Table below. Criteria of the amendment of 2026-12-24 and the UX amendment: completion records of TASK-041 to TASK-049 and TASK-052 to TASK-057 |
| 2 | Met in the reduced scope | Not run from a clean checkout. See the test table |
| 3 | Met by earlier evidence | TASK-068: the packaged application with all vignettes and three scenarios, through its forms. In this task only the backend was started, and the README example for the API gave the results of the README. The browser was not used again |
| 4 | Met | `VignetteValidationTests` and the difference tables of TASK-058 to TASK-064 |
| 5 | Met, with one approved exception | Since `f8c4e4a` only the investigation catalog and its schema changed: 2.0.0 to 2.1.0, commit `aa2d510`, approved by the Project Owner. The guideline notes are a new file of TASK-062. The checksums of the seven case files are unchanged |
| 6 | Met | Search for outdated status notes; README, "Version 1 limitations" and "Assignment: state and deviations" |
| 7 | Met | See "Search of the code" |
| 8 | Met | Only documents are changed |

**Criteria of the amendment record, Section 9**

There are 21; number 21 was added with the correction after TASK-064. The names are automated tests. States in quotation marks belong to `VignetteValidationTests`.

| # | Evidence |
|---|---|
| 1 | `RangeComparisonTests`, `CompleteResponseTests.everyPositionIsReturnedBesideTheUnchangedRecord`; frontend `results.spec.ts` |
| 2 | Search in this task: code and data files hold only the range that is entered |
| 3 | `ClassificationConditionTests.aConditionIsDecidedOnlyIfEveryPossibleValueAgrees` |
| 4 | `InvestigationStatusCalculatorTests.all288ValidRecordsMatchTheApprovedTable` |
| 5 | "Vignette 4, 5 and 7, as loaded"; `everySuggestionNamesItsReasonAndAPassage` |
| 6 | "C12"; prepared cases, compared with the vignettes as loaded |
| 7 | `InvestigationRelevanceTests.aSuggestionEndsWithARecordAndReturnsWithoutIt` |
| 8 | `InvestigationRelevanceTests.fshAloneLeavesTheMeasurementSuggestedAndNamesLh` |
| 9 | `InvestigationRelevanceTests.lowFshWithholdsOnlyTheTwoTestsOfItsRule` |
| 10 | `CountedCriterionTests`, `CountedGroupTests` |
| 11 | `CountedGroupTests.anotherGroupIsEvaluatedByTheSameCode` |
| 12 | "Vignette 2, as loaded" and "Vignette 2, Amenorrhea" |
| 13 | Frontend `results.spec.ts`, FAR-114 and RS-47 |
| 14 | `StructuredConditionReasoningTests`, uterine report without a recorded effect; "C14" |
| 15 | Scenarios "Tubes", "Semen" and "TSH" |
| 16 | "Tubes: corrected to open" |
| 17 | Frontend `results.spec.ts`, wording of the investigation cards |
| 18 | `CountedCriterionTests.tshOnlyRaisesConsiderationAndNeverCountsForPcos` |
| 19 | `AssessmentRequestValidationTests.partnerOneNeedsExactlyOneUsableAge`; `CountedGroupTests`, age that is not usable |
| 20 | `CountedGroupTests.theAgeLimitIsExactAndNeverRounded`, `CompleteResponseTests.theAgeOfPartnerOneDecidesWhichFeaturesCount` |
| 21 | "C6" and the states "Prolactin" |

**Tests**

| Suite | Result | Run |
|---|---|---|
| Frontend | 723 passed, none failed | Once in this task |
| Backend, the README command for the vignettes | 80 passed, none failed | In this task |
| Backend, complete | 904 passed | Follow-up to TASK-064. The backend has not changed since (`aa2d510`) |
| Desktop, packaged application, production build | 11 passed; 2,723 checks passed; build succeeded | TASK-068. The application has not changed since (`79d95de`) |

**Frontend test that failed once:** in TASK-068, one of four runs had one failed test. Its name was not recorded, and the cause is unknown. Three later runs and the run in this task passed. A time limit on a busy computer is likely, but not proven, and nothing was changed for it.

**Other checks:** the seven reports were generated again and are identical to the committed ones; the README tables agree with the expected results of `VignetteValidationTests`; all relative links and anchors in the Markdown files outside the archive resolve; the commands named in the README exist.

**Search of the code:** no rule of the reasoning, investigation or API code names an edge, a group, a disease or a vignette. Such names remain in these places:

- `GraphValidator` compares the loaded file with the approved snapshot (E001, E052, E053, LG001, LG006).
- `CandidateAggregator` names E045 to E049 in a text.
- The frontend chooses approved texts and form links by name, for example for LG001, male factor and thyroid dysfunction. It decides no result with them.

**Remaining limitations**

- No clinical validation, and no review by a doctor.
- The clinical limitations and the deviation of 59 instead of 25 to 50 relationships are in the README.
- The installer 0.1.0 contains graph 2.2.0. No installer of the current version exists, and the version number is still 0.1.0.
- The current version was not tested on a clean computer, on macOS, Linux or Windows 10, or in Firefox or Safari.
- **Missing for the hand-in:** design document with diagram, graph figure, write-up, list of tools with the AI note, and one start command (TASK-040, Proposed). They were not part of this task. Reports and export inside the application are deferred.

## Implementation of graph 3.0.0: TASK-058 to TASK-068, TASK-050 and TASK-051

**The Project Owner approved these tasks and their order on 2026-12-26.** They are implemented one at a time, each only when the Project Owner asks for it. A finished task is committed locally with its completion record and reported; nothing is pushed.

**Governing documents:** [implementation plan Section 19](implementation-plan.md#19-amendment-of-2026-12-26-graph-300), the [amendment record](specifications/02-reasoning-engine/reference-range-and-next-step-amendment.md) and the specifications it names in Section 7. If this breakdown and a specification differ, the specification governs and the difference is reported.

### Order and dependencies

| Order | Task | Depends on | Complexity |
|---|---|---|---|
| 1 | TASK-058 Load graph 3.0.0 and its data files | — | High |
| 2 | TASK-059 Classifications, conditions and range comparison | TASK-058 | Medium |
| 3 | TASK-060 Counted groups, PCOS age rule and "to consider" | TASK-059 | High |
| 4 | TASK-061 Relevance and statuses of investigations | TASK-060 | High |
| 5 | TASK-062 Explanations and further information | TASK-061 | Medium |
| 6 | TASK-063 API: required age and new response | TASK-062 | High |
| 7 | TASK-064 Backend validation: seven vignettes and three scenarios | TASK-063 | Medium |
| 8 | TASK-065 Frontend input: required age and new classifications | TASK-063 | High |
| 9 | TASK-066 Frontend results: new contract and investigations | TASK-064, TASK-065 | High |
| 10 | TASK-067 Frontend results: causes, criteria and ranges | TASK-066 | High |
| 11 | TASK-068 Automated validation of the complete application | TASK-067 | Medium |
| 12 | [TASK-050](#task-050--regenerating-the-seven-vignette-reports) Vignette reports | TASK-064; placed after TASK-068 | Medium |
| 13 | [TASK-051](#task-051--verifying-the-complete-change-and-closing-the-documentation) Final verification and documentation | All above | Medium |

**Why this order**

- The backend cannot start with the approved graph, so loading comes first.
- Each reasoning step uses the one before: a group counts evaluated conditions, and an investigation is relevant because of an evaluated cause.
- The response changes once, in TASK-063, after its content exists.
- TASK-064 compares the hand-worked vignette results with the real backend **before** frontend work on the results begins. An error in a rule or an expectation is then found early.

### Rules for every task

- **Not changed:** the graph, its schema and sources, the policy, mapping, vocabulary and catalog files, medical rules, the seven case files, and the vignette records in the frontend. If a task seems to need such a change, work stops and the Project Owner is asked.
- **Generic code:** no class, method or branch names an edge, a group, a disease or a vignette. Tests with synthetic data show this.
- **Tests belong to the task.** At the end of each task, the complete suite of every changed part passes, without disabled or weakened tests. An expectation that changes is listed with the approved requirement behind it.
- **Regression baseline (TASK-041):** its stored results describe graph 2.2.0. Whenever a task changes results on purpose, it records them again and gives a list of the differences per case, each with its requirement. A difference without a requirement is an error and is not recorded. The comparison itself stays as strict as it is. The earlier baseline stays in the Git history.
- **Transition:** from TASK-058 to TASK-062 the backend starts, but mixes old and new rules. From TASK-063 to TASK-066 the frontend cannot read the backend response. No intermediate state is released or merged (D5 of 2026-12-24).
- **Completion evidence:** changed files, test totals, and a table that links each acceptance criterion to its test. The status and the completion record are updated before the local commit.
- **Not included in any task:** new medical relationships, unit conversion, reports or export (TASK-026 to TASK-028), a start command for all systems (TASK-040), and a release.

### TASK-058 — Loading graph 3.0.0 and its data files

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-058-completion-record).
- **Objective:** The backend starts with the approved graph and data files, and still refuses invalid ones.
- **Description:** Read, validate and cross-check the approved artifacts. Every new property is loaded and available to later tasks, but not yet used in the evaluation.
- **Specification references:** Graph Loading and Validation; Graph Evaluation Semantics Section 7.2; Next-Step Prioritization Section 16.6; eligibility policy.
- **Implementation-plan references:** Sections 5.2, 5.3, 7, 19.1 to 19.3 and 19.7 step 1.
- **Affected/expected files:** Backend packages `graph`, `mapping`, `reasoning` (policy loader), `investigation` (catalog loader), `application` (passage selection) and their tests.
- **Acceptance criteria:**
  1. The application starts with graph 3.0.0, policy 1.2.0, mapping catalog 3.0.0, vocabulary 1.3.0, investigation catalog 2.0.0, passage selection 1.1.0 and the unchanged propagation policy 1.1.0.
  2. The snapshot holds: 54 nodes, 59 edges, LG001 and LG006 with their members and count, 88 evidence records, and 22 edges with conditions.
  3. `AT_LEAST` groups and groups as members load. A missing member, a cycle of groups, and a count that cannot be reached prevent startup.
  4. Startup also fails for an earlier version of any file, a policy copy that differs from the graph (description, condition or evidence), an age rule for an unknown group or with a member the group does not have, and an unknown marker, relevance rule or inconclusive value.
  5. The new properties are readable with their exact content: `contributionLimit`, `groupAgeRules`, `inconclusiveValues`, `relevanceRule`, `missingFeatureOfGroup`, `withheldWhen` and `answers`.
  6. Until TASK-060, a group with `AT_LEAST` stays `UNSUPPORTED`; nothing is guessed.
  7. Error responses and logs still show no paths or internal details.
- **Tests:** Snapshot; startup with the real files; one test for each startup failure of criteria 3 and 4; traversal with the one remaining cycle; existing loader tests.
- **Completion evidence:** Versions and counts of the running application, and the baseline difference list.
- **Out of scope:** Using the new properties in the evaluation.
- **Complexity:** High.

#### TASK-058 completion record

Implemented on 2026-12-26. Only the backend and its tests changed. The graph, the data files, the seven cases and the frontend are unchanged.

**What changed** (in `infertility-debugger-backend/src/main/java/.../backend/`)

- `graph`: versions and counts of graph 3.0.0; a group may not contain itself, and a required count may not exceed the number of members.
- `mapping`: catalog 3.0.0, vocabulary 1.3.0 and its `inconclusiveValues`.
- `reasoning`: policy 1.2.0 with `contributionLimit` and `groupAgeRules`. The description, conditions and evidence that the policy repeats must equal the graph.
- `investigation`: catalog 2.0.0 with `relevanceRule`, `missingFeatureOfGroup`, `withheldWhen` and `answers`. The code no longer names the blocked relationships.
- The passage selection and the propagation policy needed no change in the code.

**Running application** (own instance on port 18090): it starts and reports `UP`. Graph 3.0.0 with 54 nodes, 59 edges, 2 groups, 88 evidence records and 22 edges with conditions; policy 1.2.0; mapping 3.0.0; vocabulary 1.3.0; investigation catalog 2.0.0; passage selection 1.1.0; propagation policy 1.1.0.

**Verification:** the complete backend suite passes: 638 tests, none skipped.

| Criterion | Tests |
|---|---|
| 1 Start with the approved versions | `GraphStartupIntegrationTests.startsWithValidatedAuthoritativeGraphAndPublishesGraphBean` |
| 2 Snapshot | `GraphSnapshotTests` |
| 3 Counted groups | `GraphValidatorTests.rejectsMissingAndCircularMemberGroupsAndCountsThatCannotBeReached`, `GraphStartupIntegrationTests.aMissingMemberACircularGroupOrAnUnreachableCountPreventsStartup` |
| 4 Earlier versions | `GraphValidatorTests`, `RelationshipEligibilityPolicyLoaderTests`, `VocabularyRegistryLoaderTests`, `MappingRegistryTests`, `InvestigationResultAssociationTests`, `SourcePassageSelectionTests`, `TraversalPolicyTests` |
| 4 Policy copy, age rule, marker | `RelationshipEligibilityPolicyLoaderTests`, `GraphStartupIntegrationTests.aPolicyThatDiffersFromTheGraphPreventsStartup` |
| 4 Relevance rule, inconclusive value | `InvestigationTargetMappingSchemaTests`, `InvestigationResultAssociationTests`, `VocabularyRegistryLoaderTests` |
| 5 New properties | `RelationshipEligibilityPolicyLoaderTests`, `VocabularyRegistryLoaderTests`, `InvestigationResultAssociationTests` |
| 6 `AT_LEAST` unsupported | `LogicalGroupEvaluatorTests.theCountedGroupOfTheGraphStaysUnsupported`, `AssessmentServiceTests` |
| 7 No internal details | `ApiFailureTests`, `ApiIsolationTests`, `AssessmentApiTests`, unchanged |
| One remaining cycle | `GraphTraversalEngineTests.theCompleteActualCycleRecordsBoundaryAndDoesNotEnqueueRepeatedFHA`, `theGraphHasNoOtherCycleAndFshLeadsNowhereBack` |

**Regression baseline, recorded again.** Every difference from graph 2.2.0 belongs to one of these kinds:

| Kind | Difference | Requirement |
|---|---|---|
| A | E012, E021, E024, E033 and E051 are gone. With E012 or E021, a contextual candidate that rested only on it is gone too (FHA, CAH) | Graph 3.0.0; plan 19.2 |
| B | Prolactin counts through E068 instead of E026. A normal result is now evaluated as Not satisfied | Graph 3.0.0; Clinical Input Model, decisions of 2026-12-26 |
| C | Galactorrhea reaches E060 | Graph 3.0.0, E060 |
| D | Hirsutism is mapped and satisfies E014 | Clinical Input Model, decisions of 2026-12-26 |
| E | TSH reaches E064. Without a classification it is Indeterminate, so thyroid dysfunction is in Group 2 and thyroid function assessment is linked | Graph 3.0.0, E064; amendment 5.2; catalog 2.0.0, E032 |
| F | The uterine report reaches E067. Without a classification it is Indeterminate, so uterine factor is in Group 2 | Graph 3.0.0, E067; amendment 5.2 |
| G | LG006 is listed as Unsupported | Criterion 6 |
| H | The open question about ovulatory dysfunction has two linked investigations, E058 and E070, and coverage is stated accordingly. E058 is also reached from a record of ovulation assessment | Catalog 2.0.0; Next-Step Prioritization 16.6 |
| I | The combination of outstanding investigations is gone, because the question of kind H is not Outstanding | Existing coverage rule with kind H |
| J | A record of thyroid function assessment is eligible as context | Policy 1.2.0, E032 |
| K | Texts of mapping restrictions and changed relationships, lists of relationships not reached, and trace numbers | Mapping 3.0.0, graph 3.0.0 |

| Case | Kinds |
|---|---|
| `interface-empty`, `interface-pain-absent`, `interface-pain-conflicting`, all seven `semen-` cases | K |
| `interface-states-without-finding` | C, K, with a link to prolactin measurement (E025) |
| `interface-prolactin-with-range` | B, K |
| `interface-both-partners` | A, B, G, K |
| `interface-vignette-1`, `-testosterone-unclassified` | D, G, H, K |
| `interface-vignette-1-oligomenorrhea` | D, G, K |
| `interface-vignette-2` | A, B, E, H, K |
| `interface-vignette-2-amenorrhea` | A, B, E, G, K |
| `interface-vignette-3` | B, C, H, K |
| `interface-vignette-4`, `-semen-applicable` | A, H, K |
| `interface-vignette-5` | H, K |
| `interface-vignette-5-tubal-applicable` | A, H, I, K |
| `interface-vignette-6` | A, F, H, K |
| `interface-vignette-7`, `-ultrasound-applicable`, `-ultrasound-unknown` | A, H, K |
| `interface-vignette-7-both-applicable` | A, H, I, K |
| `prepared-vignette-1` | A, D, G, H (E058 reached only), J, K |
| `prepared-vignette-2` | A, B, E, G, H (E058 reached only), K |
| `prepared-vignette-3` | A, B, C, H, J, K |
| `prepared-vignette-4`, `-5`, `-7` | A, H, J, K |
| `prepared-vignette-6` | A, F, H, J, K |

The Group 1 causes of the seven prepared vignettes are the same as before. The comparison is as strict as before. No stored case has a combination of outstanding investigations until TASK-061; other tests cover combinations.

**Changed expectations in other tests**

| Test | Change | Requirement |
|---|---|---|
| Hirsutism, FSH in the FHA profile, prolactin, uterine report (`StructuredConditionReasoningTests`) | Follow E014, E013, E068 and E067 | Kinds A, B, D, F |
| Causes that can be evaluated | Uterine factor and male factor added. Thyroid dysfunction is listed too; TASK-062 marks it as "to consider" only | Explainability 3.8 |
| Short texts and passages | 17 relationships instead of 12 | Explainability 3.6; selection 1.1.0 |
| Investigation links | 11 open and 2 blocked (E002, E040) of 13; nine related results | Catalog 2.0.0; Clinical Input Model 13.2 |
| Partners of the relationships | As in the policy | Policy 1.2.0 |
| Second cycle | Replaced by a check that the graph has exactly one cycle | Graph 3.0.0 without E012 |
| Investigation statuses of the vignettes | **Interim:** the earlier status rules with the new links. This is not the approved vignette result, which TASK-061 implements and TASK-064 checks | Transition rule above |
| Contract examples 11.2 and 11.6.2 | They still show graph 2.2.0. The tests compare them without the TSH record and check that record separately | API contract 16; TASK-063 replaces the examples |

**For the Project Owner and later tasks**

1. Clinical Input Model 13.2 contradicts itself. One sentence says that every related result needs a relationship approved for suggestions. The approved table and catalog of the same section link the uterine report to E040, which is context only. The code follows the table and catalog and accepts only a relationship with the rule `NONE` in addition. The sentence is unchanged and should be corrected.
2. The PCOS example in Explainability 3.9 does not list hirsutism, although the vignette records it and it now supports the cause through E014. To be corrected before or with TASK-062.
3. As approved, the results mix new relationships with old rules until TASK-062. This state must not be released.

### TASK-059 — Classifications, conditions and range comparison

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-059-completion-record).
- **Objective:** Evaluate the new classifications and compare a number with its entered range.
- **Description:** Extend the condition evaluation to the new classifications, inconclusive values and the conditions of `assesses` relationships. Add the comparison as a separate result beside the record.
- **Dependencies:** TASK-058.
- **Specification references:** Amendment record Sections 2, 5.1, 5.3 and 8.3 (RRC-001 to RRC-012); Graph Evaluation Semantics Sections 6.2 and 6.7 (GES-043, GES-052, GES-053); CIN-015, CIN-017, CIN-020.
- **Implementation-plan references:** Sections 5.5, 19.3 and 19.7 step 2.
- **Affected/expected files:** Backend `reasoning` (`ConditionEvaluator`, `RelationshipEvaluator`), a new comparison component, and tests.
- **Acceptance criteria:**
  1. All 18 rows of amendment Section 8.3 give the expected comparison. Decimals stay exact; units are never converted.
  2. The doctor's classification is always used and never changed. A comparison is used only when no classification is recorded, and the result says so.
  3. A comparison with one limit follows the table of amendment Section 2.2. A value within its range never counts against a cause.
  4. Tubes blocked on one or both sides, semen outside the WHO reference, TSH low or raised, and a uterine finding that affects the cavity satisfy their relationship. The opposite value does not.
  5. "Unclear" and a missing classification are Indeterminate. An unknown word stays Unsupported. Two contradictory results are Indeterminate, and both are kept.
  6. Report text such as "normal" or "tubes open" is never interpreted.
  7. A search finds no reference range, default or unit conversion in code or configuration.
- **Tests:** The matrix of Section 8.3, with test data named as synthetic; each classification with each value; Unknown, negative, missing, not applicable and contradictory records; "Irregular" does not establish ovulatory dysfunction.
- **Completion evidence:** The matrix with the actual results.
- **Out of scope:** Showing the comparison in the API or frontend; ranking.
- **Complexity:** Medium.

#### TASK-059 completion record

Implemented on 2026-12-26. Only the backend and its tests changed. The graph, the data files, the seven cases, the stored regression cases and the frontend are unchanged.

**What changed** (in `infertility-debugger-backend/src/main/java/.../backend/`)

- `reasoning/RangeComparison` (new): compares a recorded number with the range entered with it and gives a position or the reason why nothing was compared. It is separate from the record. No text is read and no unit is converted.
- `reasoning/ConditionEvaluator`: uses the comparison only if the result has no classification, only for results classified as Low, Normal or Raised, and only as far as the position settles the condition. A value listed as inconclusive leaves a condition open unless the condition accepts it.
- `reasoning/EdgeEvaluationResult`: names the comparisons a condition used.
- `reasoning/RelationshipEvaluator.evaluateCondition`: evaluates the condition of an `assesses` relationship without a record of the investigation. TASK-061 will use it. A record of an investigation still counts as context only.
- `application/AssessmentResult`: holds one comparison for each laboratory result, with `usedInEvaluation`. The API does not return it until TASK-063.

**Verification:** the complete backend suite passes: 721 tests, none skipped. All 35 stored regression cases are answered as before, so the baseline has no difference.

Matrix of amendment Section 8.3, with the actual results. The data are in `src/test/resources/range-comparison/oxford-synthetic-results.json`, which names the laboratory and states that the results are synthetic.

| # | Input | Result |
|---|---|---|
| 1 | FSH 2.0 | `BELOW` |
| 2 | 5.5 | `WITHIN` |
| 3 | 12.0 | `ABOVE` |
| 4 | 3.0; 8.1; 8.10 | `WITHIN` each |
| 5 | 2.99; 8.11 | `BELOW`; `ABOVE` |
| 6 | No range | `NOT_COMPARED`, `NO_RANGE` |
| 7 | No unit | `NOT_COMPARED`, `NO_UNIT` |
| 8 | Prolactin in mU/L, range in mIU/L | `NOT_COMPARED`, `UNITS_DIFFER` |
| 9 | Progesterone 1.0; 5.0, upper limit 2 | `NOT_ABOVE_UPPER`; `ABOVE` |
| 10 | Limits 8.1 to 3.0 | `NOT_COMPARED`, `LIMITS_REVERSED` |
| 11 | "<0.1"; "low" | `NOT_COMPARED`, `NOT_A_SINGLE_NUMBER` |
| 12 | 12.0, classified Normal | `ABOVE`, differs. The record keeps Normal. Checked in an assessment with prolactin 700: Normal is used and E068 is Not satisfied |
| 13 | 12.0, classified Raised | `ABOVE`, no difference |
| 14 | 9.0, upper limit 8.1, then 10.0 | `ABOVE`, then `WITHIN` |
| 15 | 12.0, limits deleted | `NOT_COMPARED`, `NO_RANGE` |
| 16 | Prolactin 700, not classified | `ABOVE`. E068 is Satisfied, hyperprolactinemia is supported, and the comparison is named as used |
| 17 | TSH 7.5, not classified | `ABOVE`. E064 is Satisfied and the comparison is named as used. "To consider" follows with TASK-060 |
| 18 | Unknown, with a range | `NOT_COMPARED`, `NOT_POSITIVE`; nothing negative |

| Criterion | Tests |
|---|---|
| 1 | `RangeComparisonTests` |
| 2 | `ClassificationConditionTests`: prolactin number, unrecognized word |
| 3 | `ClassificationConditionTests`: every possible value must agree; a value within its range |
| 4, 5 | `ClassificationConditionTests`: every value of the four new classifications, every information state, contradictions, correction and removal |
| 6 | `ClassificationConditionTests.reportTextIsNeverInterpreted`, `RangeComparisonTests.onlyANumberIsComparedNotTheReportedText` |
| 7 | Search of the backend code and its configuration: no range, default or conversion. The graph has "FSH above 25 IU/L" only in descriptions and evidence texts, which are not executed |

**Changed expectation:** `AssessmentApiTests.missingUnitsAndDifferingUnitTextsAreReportedWithoutInterpretation` expected the same evaluation for equal and different units. Equal units now allow the comparison (RRC-002, RRC-004, RRC-012). Different units give the same result as no range.

**Details not stated by a specification**

1. If several reasons apply, one is given, in this order: not positive, not a number, no range, limits reversed, no unit, different units.
2. With one limit only, "differs from the classification" is stated only if the position rules the classification out. "Not above the upper limit" does not differ from Low, because the result may be low.
3. Several results of the same test: two of them contradict each other if no value can be true for both. If one of them cannot be compared and has no classification, the condition stays open.

**For later tasks**

1. For TASK-062: a tubal or semen result that is Unclear or has no classification does not reach E065 or E066, because the approved mapping gives it no finding. Evaluated directly, the condition is Indeterminate, as required. The assessment therefore lists no open relationship for it, and the note about a missing classification must be read from the condition and the mapping.
2. Until TASK-063 the API uses the comparison but does not show it. This interim state must not be released.
3. Still open from TASK-058, and not touched here: the sentence in Clinical Input Model 13.2, and the missing hirsutism in the example of Explainability 3.9 (before or with TASK-062).

### TASK-060 — Counted groups, the PCOS age rule and "to consider"

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-060-completion-record).
- **Objective:** Decide correctly between a supported cause, a cause to consider, and no support.
- **Description:** Evaluate `AT_LEAST` groups with groups as members, apply `groupAgeRules`, and use `CONSIDERATION_ONLY` in the ranking. Keep the details needed for the explanation.
- **Dependencies:** TASK-059.
- **Specification references:** Graph Evaluation Semantics Section 7.2 (GES-024 to GES-027, GES-051, GES-054); amendment Section 4 (CCR-001 to CCR-008); Differential Ranking Sections 4, 7 and 11 (DR-017, DR-018, DR-039 to DR-042).
- **Implementation-plan references:** Sections 5.6, 5.8, 19.3 and 19.7 step 3.
- **Affected/expected files:** Backend `reasoning` (`LogicalGroupEvaluator`, `CandidateAggregator`), `application` (`AssessmentService`), and tests.
- **Acceptance criteria:**
  1. From 18 years, PCOS is supported with two or three of its three features. With one and others open, it is to consider. With none, no support is shown.
  2. Under 18 years, androgen excess and ovulatory dysfunction are both required. Polycystic ovaries, by ultrasound or AMH, do not count and are returned as not counted.
  3. The limit is exact: 17 and 17.9 are under 18; 18 is not. It is read from the policy and appears nowhere in the code.
  4. Without a usable age PCOS is at most to consider, with any number of features. The age of partner two is never used.
  5. An unknown, unrecorded, contradictory or unreached feature is open, never absent.
  6. One relationship of a counted group never makes the cause supported by itself, and LG001 counts as one feature.
  7. Raised or low TSH puts thyroid dysfunction to consider, never supported. The marker works the same for a synthetic relationship.
  8. Results that do not fit a supported cause are kept beside it and change nothing (DR-041).
  9. A synthetic group with other members, count, age and target is evaluated by the same code.
- **Tests:** All combinations of present, open, absent and cannot-count members, for LG006 and a synthetic group; the ages of plan Section 19.6 with each pair of features; order and ties inside a group.
- **Completion evidence:** The combination table for LG006, and the baseline difference list.
- **Out of scope:** Texts, API and suggestions.
- **Complexity:** High.

#### TASK-060 completion record

Implemented on 2026-12-26. Only the backend, its tests and the stored regression cases changed. The graph, the data files, the specifications, the seven case files and the frontend are unchanged.

**What changed** (in `infertility-debugger-backend/src/main/java/.../backend/`)

- `reasoning/LogicalGroupEvaluator`: evaluates `AT_LEAST` groups, groups as members and the age rule of the policy. The result of a counted group has a `Criterion`: required number, present, open, absent, cannot-count and not-counted members, age group and age record. An operator without approved semantics (`AND`) stays `UNSUPPORTED`.
- `reasoning/CandidateAggregator`: members of a counted group contribute only through it. A Group 2 cause is `toConsider`, or only an open question. A satisfied `CONSIDERATION_ONLY` relationship is kept in `considerationTraces` and is never support.
- `application/AssessmentService`: evaluates nested groups for each partner, and finds relationships that count as absent because every way to derive their finding was evaluated as Not satisfied.
- `application/AssessmentResult.notFitting`: recorded classifications or comparisons that do not meet a condition of a cause the same partner's records support (DR-041). They change nothing.
- No group, relationship, cause or age limit is named in this code.

**Verification:** the complete backend suite passes: 765 tests, none skipped.

Combination table of LG006. P is present, O open (Indeterminate, Unsupported or not reached), A absent, C cannot count. The order of the features does not matter. All 125 combinations of outcomes were evaluated at 18 and 17 years and without an age.

| From 18 years, two of three | Result |
|---|---|
| PPP, PPO, PPA, PPC | Satisfied: supported |
| POO, POA, POC | Indeterminate: to consider |
| OOO, OOA, OOC | Indeterminate: open question only |
| PAC, PCC, OAC, OCC, ACC, CCC | Not evaluable |
| PAA, OAA, AAA, AAC | Not satisfied: no current support, not an exclusion |

| Under 18 years, androgen excess and ovulatory dysfunction | Result |
|---|---|
| PP | Satisfied: supported |
| PO | Indeterminate: to consider |
| OO | Indeterminate: open question only |
| PC, OC, CC | Not evaluable |
| PA, OA, AA, AC | Not satisfied |

| Criterion | Tests |
|---|---|
| 1, 2 | `CountedGroupTests` (table), `CountedCriterionTests.theFeaturesAndTheAgeDecideTogether` (every pair, all three, one feature) |
| 3 | `CountedGroupTests.theAgeLimitIsExactAndNeverRounded`; search of the code |
| 4 | `CountedGroupTests.anAgeThatIsNotUsableIsNamedAndNeverTreatedAsAdult` (missing, Unknown, text, 0, negative, several numbers, another unit, two records), `CountedCriterionTests.theAgeOfTheOtherPartnerIsNeverUsed` |
| 5 | `CountedCriterionTests`: unknown, not assessed, not recorded, contradictory and unclear features; both ways to androgen excess |
| 6 | `CandidateAggregatorTests`, `CountedGroupTests.theNestedFeatureCountsOnceAndKeepsItsRelationships` |
| 7 | `CountedCriterionTests.tshOnlyRaisesConsiderationAndNeverCountsForPcos`, `CountedGroupTests.aMarkedRelationshipOnlyRaisesConsiderationForAnyCause` |
| 8 | `CountedCriterionTests`: open tubes beside a supported tubal factor, normal LH beside FHA |
| 9 | `CountedGroupTests.anotherGroupIsEvaluatedByTheSameCode` (256 combinations, three of four, limit 40.5, a counted group inside) and the placement of another cause |

**Differences of the stored baseline.** 7 of 35 cases changed, only for PCOS. The other 28 are identical. No investigation or status changed in any case.

| Case | Before | After | Requirement |
|---|---|---|---|
| `prepared-vignette-1`, `interface-vignette-1-oligomenorrhea` | Supported by three separate entries | Supported by LG006 with three of three | DR-039, CCR-001, CCR-005 |
| `interface-vignette-1`, `interface-vignette-1-testosterone-unclassified` | Supported by two separate entries | Supported by LG006 with two of three, ovulation open | DR-039, CCR-001, CCR-005 |
| `prepared-vignette-2`, `interface-vignette-2-amenorrhea`, `interface-both-partners` | PCOS supported by absent periods alone | To consider with one of three. FHA stays supported. The basis of the open question is now `GROUP_2_CANDIDATE` | CCR-004, CCR-005 |
| All seven | LG006 `UNSUPPORTED` | LG006 evaluated | GES-051 |

**Changed expectations.** These tests expected one PCOS relationship to be support by itself, or LG006 to be unsupported: `VignetteAssessmentTests` (vignette 2), `CandidateCardTests`, `InvestigationResponseTests`, `PartnerEligibilityTests`, `StructuredConditionReasoningTests`, `AssessmentServiceTests`, `AssessmentResponseTests` and `LogicalGroupEvaluatorTests` (DR-039). General rules in `CandidateAggregatorTests` are now shown with endometriosis, which has no counted group. In `ClassificationConditionTests`, TSH raises consideration instead of support (DR-042). No test was disabled.

**Details not stated by a specification**

1. Without a usable age, both count rules are evaluated. An outcome that both share is used, except Satisfied. Everything else is open.
2. A symptom recorded as absent is not a "result that does not fit". Only classifications and range comparisons are, as in the example of the amendment.
3. If the only record of a counted group does not count at the recorded age, the cause stays an open question and names that record.
4. AMH has no approved interpretation for polycystic ovaries (E020), so it never makes that feature present at any age.

**For later tasks**

1. Until TASK-062, a card may list the finding of polycystic ovaries among the supporting findings of a person under 18, although it is not counted.
2. Until TASK-063, the API does not return the criterion, "to consider", or results that do not fit. It returns LG001 as a member of LG006 with its outcome and without a trace. This interim state must not be released.
3. The stored cases without an age keep PCOS at most to consider. TASK-063 adds the ages.
4. The frontend fixtures still hold the earlier responses.
5. Still open from TASK-058, and not touched here: the sentence in Clinical Input Model 13.2, and the missing hirsutism in the example of Explainability 3.9.

### TASK-061 — Relevance and statuses of investigations

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-061-completion-record).
- **Objective:** Suggest the right investigations with their reasons, and explain the others.
- **Description:** Replace the earlier status rules. Relevance follows the rule of each catalog entry. The status follows the first matching row of amendment Section 3.2. Coverage uses Outstanding investigations only.
- **Dependencies:** TASK-060.
- **Specification references:** Next-Step Prioritization Sections 2 to 4, 8 and 9 (NSP-005, NSP-030 to NSP-039); amendment Section 3 (NSR-001 to NSR-010); Clinical Input Model Section 13.2.
- **Implementation-plan references:** Sections 5.9, 19.3 and 19.7 step 4.
- **Affected/expected files:** Backend `investigation` (`InvestigationStatusCalculator`, `InvestigationDiscoveryService`), `application`, and tests.
- **Acceptance criteria:**
  1. The status equals an independently written table for all combinations of records.
  2. No record, Unknown and Not performed each give a suggestion, with different reasons. "Applicability question" no longer exists.
  3. Performed, Not applicable, a contradiction or a complete related result ends the suggestion for the question concerned. Without that record the suggestion is back.
  4. With only FSH recorded, the FSH and LH measurement stays suggested and names LH.
  5. `OPEN_CAUSE`, `LISTED_CAUSE`, `CONDITION`, `NONE` and the partner evaluation rule each work. `LISTED_CAUSE` goes one step only and makes no candidate.
  6. A test for a missing PCOS feature is relevant only while that feature is open and counts at the recorded age. Under 18 the ultrasound is not suggested for PCOS, but still for endometriosis.
  7. With low FSH or estradiol, the androgen assessment and the ultrasound for polycystic ovaries are `WITHHELD`, with the records and source that caused it. Another open question of the same investigation keeps its own status.
  8. Withheld is never returned as Performed, Not applicable or a suggestion, and is not part of the coverage.
  9. Contradictory investigation records are still reported independently of a status.
- **Tests:** The table of criterion 1; every rule and `withheldWhen` with real and synthetic entries; both partners; unchanged tests for the smallest coverage combinations and their ties.
- **Completion evidence:** The status table and the baseline difference list.
- **Out of scope:** API and texts.
- **Complexity:** High.

#### TASK-061 completion record

Implemented on 2026-12-26. Only the backend, its tests and the stored regression cases changed. The graph, the data files, the specifications, the seven case files and the frontend are unchanged.

**What changed** (in `infertility-debugger-backend/src/main/java/.../backend/`)

- `application/InvestigationRelevance` (new): applies the `relevanceRule`, `missingFeatureOfGroup` and `partnerEvaluationRule` of each catalog entry, for each partner. It keeps why a link is relevant, with its records and relationships.
- `investigation/InvestigationStatusCalculator`: the approved order of statuses, with `RESULT_RECORDED` and `WITHHELD`; every reason that applies; the missing part of a related result; the records that withhold a test. `APPLICABILITY_QUESTION` is removed.
- `investigation/InvestigationDiscoveryService`: gives a status only to relevant links. Coverage uses Outstanding investigations and the questions with a relevant investigation.
- `reasoning/ConditionEvaluator.recordedLow`: "recorded low" is read by the same code as a condition on a classification, so a contradiction, an unknown record or a number without a range is not low.
- `application/AssessmentService`: a relevant investigation opens its question. New bases: `LISTED_CAUSE` and `RELATIONSHIP_CONDITION`.
- No relationship, investigation, cause, result or age limit is named in this code.

**Verification:** the complete backend suite passes: 783 tests, none skipped.

Status table for one record. It was written by hand from the specifications and checked for all 288 valid records of the approved lifecycle table.

| Record of the investigation | No related result | Part of it recorded | Complete related result | Withheld by the catalog |
|---|---|---|---|---|
| None | Outstanding: no record | Outstanding, also: only a part | Result recorded | Withheld |
| Performance not answered, nothing that shows it | Outstanding: performance not recorded | Outstanding, also: only a part | Result recorded | Withheld |
| Performance unknown | Outstanding: performance unknown | Outstanding, also: only a part | Result recorded | Withheld |
| Not performed | Outstanding: not performed | Outstanding, also: only a part | Result recorded | Withheld |
| Performed, or a result or date that shows it | Performed | Performed | Performed | Performed |
| Not applicable | Not applicable | Not applicable | Not applicable | Not applicable |

- Applicability that is unknown or not answered adds its own reason and never changes the status.
- For two records, all 225 pairs of valid answers were checked. Any contradiction gives Record unclear.
- A complete related result comes before Withheld.

| Criterion | Tests |
|---|---|
| 1 | `InvestigationStatusCalculatorTests` (table of 288 records in four situations, 225 pairs); `InvestigationResponseTests` (the same table through the API) |
| 2 | The same table; `PartnerEvaluationRuleTests.unknownAnswersNeverHideTheSuggestion` |
| 3 | `InvestigationRelevanceTests.aSuggestionEndsWithARecordAndReturnsWithoutIt`, `InvestigationStatusCalculatorTests.eachRelatedResultAnswersOnlyItsOwnQuestion` |
| 4 | `InvestigationRelevanceTests.fshAloneLeavesTheMeasurementSuggestedAndNamesLh`, `InvestigationStatusCalculatorTests.aPartOfTheResultNamesWhatIsMissing` |
| 5 | `InvestigationRelevanceTests`: one test for each rule, and `theRuleOfTheEntryDecidesForAnyLink` with synthetic entries; `PartnerEvaluationRuleTests` |
| 6 | `InvestigationRelevanceTests.theTestOfAMissingFeatureIsRelevantOnlyWhileTheFeatureIsOpenAndCounts` and `underTheLimitTheUltrasoundIsStillSuggestedForEndometriosis` |
| 7 | `InvestigationRelevanceTests.lowFshWithholdsOnlyTheTwoTestsOfItsRule`, `InvestigationStatusCalculatorTests.onlyAnEstablishedLowResultOfTheSamePartnerWithholdsATest` and `aSyntheticRuleWithholdsAnotherInvestigation` |
| 8 | `InvestigationDiscoveryServiceTests.aWithheldQuestionIsNoCoverageAndLeavesTheOtherQuestionAsItIs` |
| 9 | `InvestigationResponseTests.contradictionsWithoutAnOpenQuestionAreReturnedAndCreateNothing`, and the last part of the criterion 3 test |

**Differences of the stored baseline.** No candidate, group or evaluated relationship changed in any case. Two cases are identical: `interface-empty` and `interface-pain-absent`. In the others, the list of investigations changed. In 21 of them, the stored coverage changed too. `graphEdges` follows from both.

| Case | After | Requirement |
|---|---|---|
| `interface-vignette-1` | Suggested: 17-hydroxyprogesterone. Before: questions about ovulation assessment and FSH and LH | NSR-001, `CONDITION` |
| `prepared-vignette-1`, `interface-vignette-1-oligomenorrhea` | Suggested: 17-hydroxyprogesterone, thyroid function, prolactin, FSH and LH. Before: none | `CONDITION`, `LISTED_CAUSE` |
| `interface-vignette-1-testosterone-unclassified` | None. Before: three questions or unclear records | An open question alone is not enough |
| `interface-vignette-2` | None. Before: three | As above |
| `prepared-vignette-2`, `interface-vignette-2-amenorrhea` | No suggestion. Withheld: androgen assessment, ultrasound for polycystic ovaries. Result recorded: thyroid function, prolactin, FSH and LH | Amendment 3.2 and 3.5 |
| `prepared-vignette-3`, `interface-vignette-3` | Suggested: thyroid function. Before: prolactin, ovulation assessment, FSH and LH, none as a suggestion | `LISTED_CAUSE` |
| Vignette 4, three cases | Suggested: semen analysis. Ovarian reserve: Result recorded | Clinical Input Model 13.2, NSP 3.1 |
| Vignette 5, three cases | Suggested: tubal patency assessment, also with unknown answers | NSP 3.1 |
| Vignette 6, two cases | None. Before: ovulation assessment, FSH and LH, none as a suggestion | An open question alone is not enough |
| Vignette 7, five cases | Suggested: pelvic ultrasound and semen analysis, also without a record or with unknown answers | NSP 3.1 |
| `interface-both-partners` | Suggested for her: prolactin, thyroid function, FSH and LH with FSH missing. For him: semen analysis, and no longer a prolactin measurement | `LISTED_CAUSE`, `CONDITION`, one partner only |
| `interface-prolactin-with-range` | Suggested: thyroid function. Before: prolactin with an unclear record | `LISTED_CAUSE` |
| `interface-pain-conflicting`, `interface-states-without-finding` | None. Before: questions about applicability | An open question alone is not enough |
| `semen-*`, seven cases | Pelvic ultrasound suggested without a record. Semen analysis with unknown performance is suggested. Contradictory records stay Record unclear and now give every reason | NSP 3.0 and 3.1, REST API contract 7.5 |

These results agree with the table worked out by hand in Frontend Specification 44.4.

**Changed expectations.** Tests that expected the withdrawn status, no reasons for Outstanding, or an investigation for a question that is only open were changed under NSP Section 3 and contract 7.5: `InvestigationStatusCalculatorTests`, `InvestigationDiscoveryServiceTests`, `PartnerEvaluationRuleTests`, `PartnerEligibilityTests`, `AssessmentServiceTests`, `ExplanationBuilderTests`, `AssessmentApiTests`, `AssessmentResponseTests`, `InvestigationResponseTests`, `VignetteAssessmentTests`, `ResponseAssertions` and the two baseline tests of investigations. The tests for the smallest combinations and their ties have the same expected combinations. Because a missing record is now a suggestion, they end a suggestion with a performed record instead of leaving it out. No test was disabled.

**Details not stated by a specification**

1. The question about a missing feature has the basis `GROUP_2_CANDIDATE`, because it belongs to a cause to consider. The approved list has no separate value.
2. If one record leaves a question unanswered and another answers it, "not recorded" is not a reason.
3. If two FSH records of the same partner differ, low FSH is not established and FSH withholds nothing. The same holds for estradiol. Either result alone is enough to withhold.
4. A relevant question that is performed, answered, withheld or unclear still prevents a complete coverage combination, as before. In vignette 4, semen analysis is therefore suggested without a combination.

**For later tasks**

1. Until TASK-063, the API returns the new statuses, reasons and bases, but not why a test is withheld, which part is missing, or why an investigation is relevant. This interim state must not be released.
2. The contract examples 11.2 and 11.6.2 still show the earlier status and reasons. The tests name each difference. TASK-063 replaces the examples.
3. The frontend and its fixtures still use the earlier statuses.
4. Still open from TASK-058, and not touched here: the sentence in Clinical Input Model 13.2, and the missing hirsutism in the example of Explainability 3.9.

### TASK-062 — Explanations and further information

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-062-completion-record).
- **Objective:** Provide everything the doctor needs to understand a result.
- **Description:** Add the information of amendment Sections 5.2 and 6 to the assessment explanation, and adapt the cards and the coverage notice to counted groups and to causes to consider. These parts only describe results.
- **Dependencies:** TASK-061.
- **Specification references:** Amendment Sections 5.2 and 6 (MCR-001 to MCR-006); Explainability Sections 3.2, 3.6 to 3.10 and 9 (ECS-036); API-075.
- **Implementation-plan references:** Sections 5.10, 5.11 and 19.3.
- **Affected/expected files:** Backend `application` (`ExplanationBuilder`, `CandidateCardBuilder`, `CauseCoverage`, `AssessmentExplanation`), and tests.
- **Acceptance criteria:**
  1. A recorded entry without a classification that could change a result is named with the causes and findings concerned. This is read from the graph and mappings, and never says which choice leads to which cause.
  2. The entry disappears after any choice, including Unclear, and while a range comparison decides the condition.
  3. PCOS returns its criterion: age group, required number, and the present, open, absent and not counted features.
  4. Parts of the basic work-up without a record are listed, without calling a test due.
  5. The notes G1 to G4 appear exactly under their conditions.
  6. Thyroid dysfunction is described as a cause this version can only consider.
  7. Every cited passage belongs to the graph evidence of its relationship.
  8. Removing all of these parts would change no cause, group, status or suggestion.
- **Tests:** Each part shown and not shown; each vignette row of missing classifications in Section 44.4 of the frontend specification; evidence and passages for new and changed relationships.
- **Completion evidence:** One example of each part.
- **Out of scope:** The response format.
- **Complexity:** Medium.

#### TASK-062 completion record

Implemented on 2026-12-26. The graph, the approved data files, the seven case files, the stored regression cases and the frontend are unchanged. One specification example was corrected, see below.

**What changed** (in `infertility-debugger-backend/src/main/java/.../backend/`)

- `application/FurtherInformation` and `FurtherInformationBuilder` (new): missing classifications, the work-up without a record, and the notes that apply. They are derived from the finished assessment.
- `application/GuidelineNotes` (new), with `resources/explanations/guideline-notes-v1.json` and its schema: the conditions and sources of G1 to G4. A reference that does not fit the graph, mappings, vocabulary or source registry stops the start.
- `application/ExplanationBuilder` and `AssessmentExplanation`: the criterion of each partner, the results that do not fit, and the range comparison beside its record.
- `application/CandidateCardBuilder`: a finding that does not count at the recorded age is no longer a basis of the card. A cause to consider has its own card content, apart from supported causes.
- `application/CauseCoverage`: causes that can only be considered are separate from causes that can find support.
- `mapping/VocabularyRegistry`: keeps the choices in the order of the vocabulary. `reasoning/ConditionEvaluator.recordedAs`: a note reads a classification by the same rule as a condition.
- No relationship, group, cause, input or vignette is named in this code.

**Corrected example.** Explainability Section 3.9, PCOS in vignette 1, left out the recorded excess hair growth, which supports PCOS through E014. The finding and its passage are added, with the statement that excess hair growth and raised testosterone are one feature. It stays three of three features, and two of three without the menstrual classification. The Project Owner requested this correction with TASK-062.

**Verification:** the complete backend suite passes: 811 tests, none skipped. All 35 stored responses are unchanged.

| Criterion | Tests (`FurtherInformationTests`, unless another class is named) |
|---|---|
| 1 | `everyVignetteAsLoadedNamesItsUnclassifiedEntries` (the seven rows of 44.4), `onlyACauseThatTheOtherRecordsStillAllowIsNamed`, `anEntryThatCouldWithholdASuggestedTestNamesTheFindingOfThatTest`, `theChoicesAreCompleteAndTheEntryKeepsItsPartner` |
| 2 | `anyChoiceRemovesTheEntryAlsoUnclear`, `aRangeComparisonThatDecidesTheConditionNeedsNoClassification`, `anUnclassifiedRecordBesideAContradictionChangesNothing` |
| 3 | `theCriterionNamesPresentOpenAbsentAndNotCountedFeatures`, `aFindingThatDoesNotCountIsNeverABasisOfTheCard` |
| 4 | `theWorkupListsOnlyPartsWithoutARecord` |
| 5 | The four tests `noteG1…` to `noteG4…`; `GuidelineNotesTests` |
| 6 | `thyroidDysfunctionCanOnlyBeConsidered`; `CauseCoverageTests.theLoadedArtifactsGiveTheApprovedCauses` and `onlyThePolicyLimitMakesACauseConsiderOnly` |
| 7 | `everyPassageBelongsToARelationshipOfItsOwnCard`; `CandidateCardTests`; `SourcePassageSelectionTests` |
| 8 | `theExplanationChangesNoResult`; `RegressionBaselineTests` |

**One example of each part**

| Part | Example |
|---|---|
| Missing classification | Vignette 2 as loaded: the menstrual pattern concerns PCOS, FHA and ovulatory dysfunction. TSH concerns thyroid dysfunction |
| Criterion | Age 17, raised testosterone, polycystic ovaries: two required; androgen excess present; ovulatory dysfunction open; polycystic ovaries not counted |
| Cause to consider | Age 30, raised testosterone alone: PCOS to consider, with E015 as its basis and no support |
| Result that does not fit | Open tubes beside a tubal factor that rests on an ectopic pregnancy |
| Work-up without a record | Only the age recorded: ovulation assessment, tubal patency, pelvic ultrasound, and semen analysis for the Male partner |
| Notes | Regular periods without an ovulation record: G1. Oligomenorrhea alone: G2 and G4. Irregular periods: G3 |
| Coverage notice | Seven causes can find support for the Female partner; thyroid dysfunction can only be considered; two causes for the Male partner |

**Changed expectations.** `CauseCoverageTests` expects thyroid dysfunction as consider-only instead of supportable (Explainability 3.8). `CandidateCardTests` uses the new name `basis` for the same content. Constructors were adapted in two other test classes. No test was weakened or disabled.

**Details not stated by a specification**

1. A cause is named only if a choice could still change one of its relationships with the other recorded facts. In vignette 1, FHA is not named, because no LH or estradiol is recorded. A cause that this version cannot evaluate is never named.
2. A classification that could withhold a suggested test names the finding of that test. This is the mapping-catalog part of MCR-006.
3. If the laboratory gives only one limit, the comparison can leave two classifications possible. The entry is then named only if these two differ in effect.
4. An explicit "unknown" or "not performed" is a record. "Not recorded" is not.
5. The conditions of the notes are stored as a data file, so that no code names a clinical concept. The texts stay in the amendment record.

**Clinical Input Model 13.2.** The sentence there says that the relationship of each result association has approved discovery. The table and the catalog also link the uterine report to pelvic ultrasound through E040, which is context only. TASK-062 does not authorize a change, so nothing was changed. The code follows the table and the catalog: a uterine report counts as a record of the ultrasound, as vignette 6 needs. If the sentence were to prevail instead, vignette 6 would list pelvic ultrasound as a part without a record. The Project Owner decides which one is corrected.

**For later tasks**

1. Until TASK-063, the API returns none of these new parts. Its `causeCoverage` still lists thyroid dysfunction among the supportable causes, because the format has no other place for it. This interim state must not be released.
2. A missing classification can concern a cause that is already supported, such as PCOS in vignette 1. The text "{Cause} cannot be evaluated yet" does not fit that case. The frontend task needs to use "This assessment can be completed." there.
3. "What is already established" (MCR-001) is not a separate part, because contract 16.2 has no field for it. It can be read from the records of the relationships concerned.

### TASK-063 — API: required age and the new response

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-063-completion-record).
- **Objective:** Implement the approved request and response once, completely.
- **Description:** Validate the required age and `reportedValue`, and return all new parts and statuses. Update the regression cases for the new contract.
- **Dependencies:** TASK-062.
- **Specification references:** REST API contract Sections 5 to 8 and 16 (API-013, API-070 to API-077, criteria 14, 16, 24, 38, 44 and 47 to 49).
- **Implementation-plan references:** Sections 9, 13, 19.4 and 19.7 step 5.
- **Affected/expected files:** Backend `api` and its tests, including the stored baseline cases.
- **Acceptance criteria:**
  1. A missing or unusable age of partner one returns `400` with `AGE_REQUIRED`: Unknown, text, 0, negative, months, or an age only for partner two, the couple or without a person. Two ages of partner one return `AGE_NOT_UNIQUE`.
  2. An age of partner two is optional and changes no result. No default age exists.
  3. `reportedValue` works as in API-074; contradictory numbers are rejected. Decimals stay exact.
  4. Every part of contract Section 16 is returned as defined, and `rangeComparison` never appears inside the input.
  5. Withdrawn statuses and reasons no longer exist in the response.
  6. All errors of a request are reported together, without submitted values, paths or exception texts.
  7. The rules for local access, privacy and isolation of requests still hold.
  8. The 13 stored cases without an age receive one. Those with vignette data stay unchanged, and are accepted as they are.
- **Tests:** Each criterion; the contract examples; requests that change or remove a record give the same result as a first request with the same content.
- **Completion evidence:** One full request and response, and the baseline difference list.
- **Out of scope:** The frontend, which cannot read the response until TASK-066.
- **Complexity:** High.

#### TASK-063 completion record

Implemented on 2026-12-26. The graph, the approved data files, the seven case files and the frontend are unchanged.

**What changed** (in `infertility-debugger-backend/src/main/java/.../backend/`)

- `api/AssessmentRequestValidator` and `ApiError`: the age of partner one is required and must be unique. A `reportedValue` that contradicts its original text is rejected. New codes: `AGE_REQUIRED`, `AGE_NOT_UNIQUE`, `REPORTED_VALUE_MISMATCH`.
- `reasoning/AgeInYears` (new): the one rule for a usable age, used by the request check and by the counted criterion.
- `api/AssessmentResponse` and `AssessmentResponseMapper`: all parts of contract Section 16 and the extended logical groups.
- `application/AssessmentExplanation` and `ExplanationBuilder`: each investigation carries the reasons that made it relevant.
- No relationship, group, cause or vignette is named in this code.

**Corrected specifications.** REST API contract: the parts below, outdated status notes, examples 11.1, 11.2 and 11.6 made again from the real backend, and criteria 18, 31, 35, 42, 44, 47 and 48, which contradicted the rules approved on 2026-12-26. Clinical Input Model 13.2: a relationship may be context only. A uterine report counts as a record of a pelvic ultrasound for the work-up, but it is no evidence for a cause. The Project Owner requested this correction with TASK-063; the mapping and its behavior are unchanged.

**Verification:** the complete backend suite passes: 838 tests, none skipped.

| Criterion | Tests |
|---|---|
| 1 | `AssessmentRequestValidationTests.partnerOneNeedsExactlyOneUsableAge`, `anAgeOfAnyoneElseIsNeverUsedForPartnerOne`, `everyFurtherAgeOfPartnerOneIsReported` |
| 2 | `CompleteResponseTests.theAgeOfPartnerTwoIsOptionalAndChangesNoResult`, `theAgeOfPartnerOneDecidesWhichFeaturesCount` |
| 3 | `AssessmentRequestValidationTests.aReportedValueMustNotContradictItsOriginalText`; `CompleteResponseTests.theClassificationOfTheDoctorStaysTheBasisWhenItDiffers` |
| 4 | The other tests of `CompleteResponseTests`; `ResponseAssertions.assertInformationParts` on every tested response, including the 35 stored cases |
| 5 | The status check in `ResponseAssertions`; the six statuses and nine reasons are the only ones the code has |
| 6 | `AssessmentRequestValidationTests.theAgeIsReportedTogetherWithTheOtherContradictions`; `AssessmentApiTests.nothingSubmittedIsLoggedOrRepeatedInErrors` |
| 7 | `ApiStartupTests`, `ApiIsolationTests`, `ApiFailureTests` and the CORS and session tests of `AssessmentApiTests`; `CompleteResponseTests.aChangedOrRemovedRecordLeavesNoTrace` |
| 8 | `RegressionBaselineTests`; `VignetteAssessmentTests` |

**One full request and response:** the request is contract Section 11.1. The complete response is `infertility-debugger-backend/src/test/resources/contract-example/complete-response.json`, compared exactly by `AssessmentResponseTests.contractExampleProducesTheDocumentedResponse`.

**Baseline differences**

| Stored cases | Difference | Requirement |
|---|---|---|
| The 22 cases with an age | None in the stored results | — |
| The 13 cases without an age | One added record, `added-age`, 30 years, in the request and in `inputs`; its `validationIssues` entry, because a number has no reference range | API-077; contract 7.3 |
| `interface-both-partners` only | PCOS can now be evaluated by the adult criterion. Androgen assessment and pelvic ultrasound become relevant and are suggested, with their open questions, coverage and relationships E018 and E019 | Differential Ranking 11; Next-Step Prioritization 3 |
| All | The new properties, listed in `approved-differences.json` and checked by the tests above | Contract 7.4, 7.8 and 16 |

**Changed expectations.** Test requests without an age receive one of 30 years as the last record of partner one. Two tests about a single question use the age of 15 instead, so that a report of the ovaries opens no question about PCOS. The number of compared stored statuses is 59 instead of 57 (two new ones in `interface-both-partners`). Cause coverage expects thyroid dysfunction as consider-only. The check for score-like names allows the four approved names of the counted criterion. No test was weakened or disabled.

**Details not stated by a specification.** They are now in the contract.

1. `REPORTED_VALUE_MISMATCH` is the code for API-074. A text that is no unambiguous number, such as "<0.5" or "1,234", is kept and not compared.
2. `causeCoverage.considerOnly` returns the causes that can only be considered. Explainability 3.8 needs them, and the contract had no field.
3. `toConsider` on a candidate. Group 2 also holds causes whose information is only incomplete, and the client must not derive the difference (API-076).
4. `relevance` is a list of `rule` and `edgeIds`, because several rules can apply to one question.
5. `countsAs` is `null` in an `OR` group, and for a feature that does not count at the recorded age. The criterion names that feature in `notCounted`.
6. `guidelineNotes` also return the identifiers of their sources, as the Project Owner asked with this task.

**For later tasks**

1. The frontend cannot use this backend until TASK-066. This interim state must not be released.
2. For TASK-067: replace the text "{Cause} cannot be evaluated yet" where the cause is already supported (Project Owner, 2026-12-26). It is criterion 10 there.
3. For TASK-066: every request now has an age without a reference range, so every response has the remark `NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED` for it. The contract requires the remark for any number. It is not useful for an age, and the frontend task needs to decide how to show it.

### TASK-064 — Backend validation: seven vignettes and three scenarios

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-064-completion-record).
- **Objective:** Check for the first time whether the application gives the hand-worked results.
- **Description:** Add automated tests that send each case over HTTP to the started backend and compare the answer with the approved expectations. They are written from the specification, not from the output.
- **Dependencies:** TASK-063.
- **Specification references:** Frontend specification Section 44.4; [Stage 1 proposal](graph-inventory-stage-1-proposal.md) Section 5.4; amendment Sections 5.3, 5.4 and 9.
- **Implementation-plan references:** Sections 11 and 19.6.
- **Affected/expected files:** Backend tests and test resources only.
- **The seven vignettes,** each as loaded and after the doctor's classification of Section 44.4. The records as loaded are the stored `interface-vignette-*` requests:

  | # | Supported or to consider, as loaded | Suggested, as loaded | After the classification |
  |---|---|---|---|
  | 1 | PCOS supported, 2 of 3 | 17-hydroxyprogesterone | 3 of 3; also thyroid function, prolactin, FSH and LH |
  | 2 | None; FHA cannot be evaluated yet | None | FHA supported; PCOS to consider, 1 of 3; none suggested, with reasons |
  | 3 | Hyperprolactinemia supported | Thyroid function | Also FSH and LH, ovulation assessment |
  | 4 | Diminished ovarian reserve supported | Semen analysis | Note G1 |
  | 5 | Tubal factor supported by risk history | Tubal patency assessment | Unchanged |
  | 6 | None; the uterine finding needs a classification | None | Uterine factor as a possible cause; none suggested |
  | 7 | Endometriosis supported by symptoms | Pelvic ultrasound, semen analysis | Unchanged |

- **The three scenarios.** Each step sends the whole case, and is compared with the same case sent for the first time:

  | Scenario | After the result | After the correction |
  |---|---|---|
  | Tubes, vignette 5 | Both sides blocked: occlusion is added as evidence for the tubal factor; the tubal suggestion ends | Open: the occlusion is gone, the risk history stays, and "Open" is shown as not fitting |
  | Semen, vignette 4 | Outside the WHO reference: male factor of the Male partner is supported, without a named condition; the suggestion ends | Within: male factor is gone |
  | TSH, vignette 3 | Raised: thyroid dysfunction is to consider, not supported; the thyroid suggestion ends | Normal: thyroid dysfunction is gone; the result stays recorded |

  In each scenario, removing the entered result ends its effect and brings the suggestion back. If the investigation already had a record in the vignette, as in vignette 4, two ways are tested: restoring that record gives the original result, and deleting it gives the same suggestion with the reason "No record of this investigation."
- **Acceptance criteria:**
  1. All 14 vignette states and all steps of the three scenarios are automated and compared with causes, groups, evidence, statuses, reasons and missing classifications.
  2. A result that differs from the expectation is reported to the Project Owner with its cause. Neither the expectation nor the code is changed silently, and the task is not complete while a difference is unexplained.
  3. The seven case files and the vignette records are unchanged, confirmed by checksum. Added classifications are part of the test and named as the doctor's answer.
  4. The prepared cases in `vignette-assessments/cases/` are also run, and give the state that fits their own classification.
  5. The five gaps under [Known limitations](#known-limitations-that-stay) are fixed by tests: no finding, cause or suggestion appears for them.
- **Tests:** As described; also a couple with findings in both partners, and a contradictory pair of results.
- **Completion evidence:** A table of expected and actual results for every state. Section 44.4 may be called "tested" only after acceptance.
- **Out of scope:** New rules, the frontend and the written reports.
- **Complexity:** Medium.

#### TASK-064 completion record

Completed on 2026-12-26. Only tests, test data and this file changed. The graph, policies, mappings, case files, production code and frontend are unchanged.

**What was added**

- `src/test/resources/vignette-validation/expected-results.json`: 46 cases. Each names the stored case, the changes made to it, the reference and the expected result.
- `api/VignetteValidationTests`: sends every case over HTTP to the started backend. It compares causes with their relationships, the PCOS criterion, causes that cannot be evaluated yet, results that do not fit, every investigation with status, reasons and rule, missing classifications, work-up without a record and guideline notes. The comparison is exact. Cited passages are compared by one main passage per suggestion.

The expectations were written before the first run, from Section 44.4, the amendment and the Stage 1 proposal. Section "Differences" names every later correction.

**Seven vignettes.** Input: the stored `interface-vignette-*` request, and the same request with the doctor's answer. In every row the actual result is the expected one.

| # | Doctor's answer | Expected and actual: causes | Expected and actual: next steps | Result |
|---|---|---|---|---|
| 1 | — | PCOS supported, 2 of 3 (E014 and E015 as one feature, E017); ovulation open | Suggested: 17-hydroxyprogesterone | Pass |
| 1 | Oligomenorrhea | PCOS supported, 3 of 3 (also E016) | Also thyroid function, prolactin, FSH and LH; note G4 | Pass |
| 2 | — | None supported. FHA and thyroid dysfunction cannot be evaluated yet | None suggested; menstrual pattern and TSH need a classification | Pass |
| 2 | Amenorrhea | FHA supported (E011, E013); PCOS to consider, 1 of 3 | None suggested. Withheld because FSH and estradiol are low: androgen assessment, ultrasound for polycystic ovaries. Result recorded: thyroid function, prolactin, FSH and LH; note G2 | Pass |
| 3 | — | Hyperprolactinemia supported (E060, E068) | Suggested: thyroid function | Pass |
| 3 | Irregular | Unchanged | Also FSH and LH, ovulation assessment; note G3 | Pass |
| 4 | — | Diminished ovarian reserve supported (E055) | Suggested: semen analysis (not performed). Ovarian reserve: result recorded | Pass |
| 4 | Regular | Unchanged | Unchanged; note G1 | Pass |
| 5 | — | Tubal factor supported by risk history (E056, E057) | Suggested: tubal patency assessment (no record) | Pass |
| 5 | Regular | Unchanged | Unchanged | Pass |
| 6 | — | None supported. Uterine factor cannot be evaluated yet | None suggested; the uterine finding needs a classification | Pass |
| 6 | Affects the cavity | Uterine factor supported as a possible cause (E067) | None suggested | Pass |
| 7 | — | Endometriosis supported (E052, E053) | Suggested: pelvic ultrasound, semen analysis | Pass |
| 7 | Regular | Unchanged | Unchanged | Pass |

Missing classifications match the second table of Section 44.4 in all seven vignettes. The seven prepared cases also pass, with the same causes and suggestions as the state of their own classification. Their reasons differ, because they record Unknown explicitly.

**Three scenarios**

| Step | Input | Expected and actual | Result |
|---|---|---|---|
| Tubes 1 | Vignette 5, both sides blocked | E065 added beside E056 and E057; tubal assessment Performed | Pass |
| Tubes 2 | Corrected to Open | E065 gone, risk history stays, Open shown as not fitting | Pass |
| Tubes 3 | Result removed | As vignette 5 | Pass |
| Semen 1 | Vignette 4, outside the WHO reference | Male factor supported for the Male partner (E066), no named condition; semen analysis Performed | Pass |
| Semen 2 | Corrected to Within | Male factor gone, no suggestion | Pass |
| Semen 3a | Original record restored | Response equal to vignette 4 | Pass |
| Semen 3b | Record deleted | Suggested, "No record of this investigation" | Pass |
| TSH 1 | Vignette 3, raised | Thyroid dysfunction to consider (E064), never supported; thyroid function: result recorded; hyperprolactinemia unchanged | Pass |
| TSH 2 | Corrected to Normal | Thyroid dysfunction gone, result stays recorded, no suggestion | Pass |
| TSH 3 | Result removed | As vignette 3 | Pass |

Also tested: one side blocked, tubal result Unclear, and a TSH number above its entered range without a classification. Every step returns the same response again after the other steps, so nothing is carried over.

**Further cases**

- Single changes C1, C2, C4, C6, C9 and C12 to C17 of Stage 1 Section 5.3. The others are vignette states or scenario steps. All pass except C6.
- Findings in both partners: each keeps their own causes and investigations.
- TSH recorded as raised and as normal: no cause is supported or to consider, and thyroid dysfunction cannot be evaluated yet.

**Differences**

| # | Difference | Cause | Decision |
|---|---|---|---|
| 1 | **Resolved by the [follow-up](#task-064-follow-up-prolactin-measurement-with-galactorrhea).** C6: vignette 3 without the prolactin result. Stage 1 expects a prolactin suggestion. The application makes none | Two approved texts disagree. Amendment 3.1 and the catalog make E025 relevant only as a listed cause (`LISTED_CAUSE`), not when hyperprolactinemia itself is supported. The code follows them | For the Project Owner. Milky discharge without a prolactin result gives no prolactin suggestion, for either partner, unless ovulatory dysfunction is also established. SRC-003 PDF p. 4, cited on E060, says that the test is indicated with galactorrhea. The seven vignettes are not affected. The test keeps the Stage 1 expectation, names the conflict and fails when either side changes |
| 2 | Stage 1 lists only tubes and uterus as work-up without a record for vignettes 1 to 4, and semen for 4 and 7 | The later amendment 6.2 defines it differently: ovulation has no record in vignettes 1 to 4; the ovarian ultrasound report of vignette 1 and the "not performed" semen record of 4 and 7 are records | The amendment applies. Expected so before the run |
| 3 | Stage 1 says that unexplained infertility does not apply in vignette 6. The application shows it as an unresolved question of the couple | E045 to E049 are not evaluated in this version (approved) | No change. It is never supported or to consider |
| 4 | Three expectations of the first run were wrong: a second rule for the thyroid test after a TSH result, estradiol beside raised FSH as not fitting FHA (C4), and the order of the causes of one missing classification | The catalog gives E032 one rule. Amendment 6.1 names only the result that misses the condition. The order has no meaning | Expectations corrected from these texts |
| 5 | The first version of the expectations did not contain "cannot be evaluated yet" | Omitted when written. Added after the first run from Section 44.4 and Differential Ranking (Group 2) | Added for vignettes 2 and 6 and their variants |

A trial change for difference 1, not kept, gave the C6 suggestion. It changed no other suggestion in the 46 cases; vignette 3 would also show prolactin as "Result recorded".

**Acceptance criteria**

| # | Checked by |
|---|---|
| 1 | `everyStateGivesTheExpectedResult`, `noStepOfAScenarioLeavesATrace` |
| 2 | The table above; `onlyOneStateHasAnOpenConflictBetweenApprovedTexts` |
| 3 | `theVignetteRecordsAreTheOriginalOnes`; `RegressionBaselineTests` for the seven case files. The 62 records also equal those of the frontend |
| 4 | The seven "Prepared case" states |
| 5 | `theKnownLimitationsStayClosed` |

- **Age:** `theAgeIsNeverTreatedAsAResult`. In all seven vignettes the age has no range comparison, no graph node and no relationship. Another adult age, even with a reference range, changes nothing outside its own record. The remark "No reference range was supplied" is only a text and stays with TASK-066.
- **Usefulness:** every suggestion has a reason, a rule and a verified passage (`everySuggestionNamesItsReasonAndAPassage`).
- **Tests:** 890, none failed, none skipped (before: 838).

**For later tasks**

1. Difference 1 needed a decision of the Project Owner. It was made and implemented on 2026-12-26; see the [follow-up](#task-064-follow-up-prolactin-measurement-with-galactorrhea).
2. Section 44.4 may be called "tested" after acceptance of this task. This is agreement with approved rules, not clinical validation.

#### TASK-064 follow-up: prolactin measurement with galactorrhea

Completed on 2026-12-26. TASK-064 stays complete. **Decision of the Project Owner:** when galactorrhea is recorded and no prolactin result is available, prolactin measurement is a relevant recommended investigation. Source: SRC-003 PDF p. 4, checked in the document: prolactin "is indicated in the setting of galactorrhea, oligomenorrhea, or amenorrhea".

This resolves difference 1 above. Row C6 of the Stage 1 proposal now agrees with the amendment. The proposal, the graph, the policies, the case files and the frontend are unchanged.

**What changed**

- **Specifications:** amendment Section 3.1 (indication), NSR-011 and criterion 21; Next-Step Prioritization Sections 2, 3 and 16.6 and criterion 48; API-072. The catalog version is updated in the knowledge graph contract, the Clinical Input Model and the implementation plan.
- **Mapping catalog 2.1.0** (before: 2.0.0) and its schema: the entry E025 has `indicatedBy` with relationship E060, SRC-003 and the page. Its rule `LISTED_CAUSE` and all other entries are unchanged.
- **`InvestigationRelevance`:** an investigation is also relevant while its indicating relationship supports the target for the same partner and no result is recorded. The code names no symptom, test or cause.
- **`InvestigationTargetMappingLoader`:** startup fails if the relationship does not exist, does not support the same target, or does not hold the cited passage.
- **Response format:** unchanged. The reason is returned as `OPEN_CAUSE` with E060.

**Scope**

- The rule ends as soon as a prolactin result is recorded, as the decision says. Vignette 3 therefore stays exactly as it was, including its combination of investigations.
- It applies to both partners. SRC-003 is about women. For the Male partner the basis is SRC-011, already cited on E060 and E025, and the eligibility policy.

**Comparison before and after.** Complete responses of the running backend for the 46 cases and the 35 stored baseline cases: **80 of 81 are identical.** Only C6 differs: the prolactin measurement is suggested ("No record of this investigation") and joins thyroid function in the combination. Causes, groups, evidence and the other suggestions are the same.

**Records tested with vignette 3 without its prolactin result**

| Record | Prolactin measurement | Result |
|---|---|---|
| None | Suggested | Pass |
| Unknown | Suggested, reason "unknown whether performed" | Pass |
| Not performed | Suggested, reason "not performed" | Pass |
| Performed, no result | Performed, not suggested | Pass |
| Performed, with a result | Not relevant by this rule | Pass |
| Not applicable | Not applicable, not suggested | Pass |
| Performed and not performed | Record unclear, not suggested | Pass |
| Result entered as normal | Not relevant by this rule. The normal result is shown as not fitting | Pass |
| That result removed again | Suggested | Pass |
| Galactorrhea removed too | Not relevant | Pass |

Also tested: the Male partner with galactorrhea; galactorrhea absent, unknown, not assessed or contradictory; the other partner's result; infrequent periods and galactorrhea together; another catalog entry with an indication.

**Changed expectations.** Of the 46 cases only C6 changed. Its suggestion is the one Stage 1 expected; its rule and passage now follow the corrected amendment. The mark of the open conflict and the test that kept it are removed, because the conflict no longer exists. Ten cases were added (56 in total).

**Tests:** 904, none failed, none skipped (before: 890).

**For later tasks:** none. The frontend already receives this rule name in the response format that TASK-066 implements.

### TASK-065 — Frontend input: required age and new classifications

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-065-completion-record).
- **Objective:** Let the doctor enter everything the new rules need, in simple forms.
- **Description:** Extend the present forms; do not rebuild them. The accepted forms of TASK-056 and TASK-057, their safeguards and their order stay.
- **Dependencies:** TASK-063.
- **Specification references:** Frontend specification Sections 16, 20.1, 20.2, 21, 24, 24.1 and 25 (FWF-005, FWF-007, FWF-046, FWF-092; FCI-002, FCI-023, FCI-052, FCI-056, FCI-081, FCI-130; W15); [UX amendment](specifications/04-frontend/clinical-input-forms-amendment.md).
- **Implementation-plan references:** Sections 8, 19.4 and 19.5.
- **Affected/expected files:** Frontend `case`, `model`, `api/request.ts`, test scenarios and tests.
- **Acceptance criteria:**
  1. The Female partner's age is marked as required in words. Without a usable age, W15 names it and leads to the field, and nothing is sent.
  2. This partner has one age record that can be edited, but not added twice or removed. The Male partner's age stays optional.
  3. The 34 inputs are offered, including 17-hydroxyprogesterone and the FSH and LH measurement.
  4. The choices for TSH, tubes, semen, uterus and "Irregular" are offered. Nothing is preselected, and Unclear differs from Not classified.
  5. A classification of tubes or semen is offered only with an entered result, inside the same record.
  6. A classified number is sent as text and as `reportedValue`, without rounding.
  7. A result can be entered, corrected, replaced and removed. Each confirmed change sends the whole case once.
  8. `AGE_REQUIRED` and `AGE_NOT_UNIQUE` lead to the age field with a useful message, and entered data are kept.
  9. The new controls work with the keyboard, have labels that a screen reader announces, and cause no horizontal scrolling at 420 pixels.
- **Tests:** Component and interaction tests for each criterion; the sent request for every new choice, checked against the real backend; the present tests for forms and safeguards.
- **Completion evidence:** A table of entries and sent requests.
- **Out of scope:** Showing results, which still use stored responses of the earlier contract until TASK-066.
- **Complexity:** High.

#### TASK-065 completion record

Completed on 2026-12-26. Only the frontend and this file changed. The backend, graph, policies, mappings, vocabulary, stored requests and responses, and vignette records are unchanged.

**What changed**

- **Required age (FWF-092, FCI-130):** The field says "Age in years (required)". Without a usable age, W15 stands on both screens with "Enter the age". That button and "Assess this case" open the field with the focus, and nothing is sent. Usable means the same as for the API: recorded, a number above 0, in years or without a unit.
- **One age record:** It has no remove icon. Choosing Age again opens the existing record. The age of the Male partner stays optional: "Age of the Male partner in years (optional)".
- **34 inputs:** 17-hydroxyprogesterone measurement, and FSH and LH measurement. The catalog version is 3.0.0, and hirsutism is mapped.
- **Classifications:** TSH, tubes, semen, uterus and "Irregular". For tubes and semen the choice appears only with an entered result. If that result is deleted, the choice stays visible and the form asks for the result or "Not classified".
- **Numbers:** A classified number is sent as text and as `reportedValue`. An entry that is no certain, exact number is sent as text only.
- **Errors:** `AGE_REQUIRED`, `AGE_NOT_UNIQUE` and `REPORTED_VALUE_MISMATCH` have a text and lead to the field.

**Entries and sent requests.** Every request was built by the frontend and sent to the real backend.

| Entry | Sent `value` | Answer |
|---|---|---|
| Age 29 | `29`, `valueAsRecorded` "29", unit `years` | 200 |
| 7 laboratory results, "6,10", each of Low, Normal, Raised | `reportedDetails` "6,10", `reportedValue` 6.1, `classification` | 200, 21 of 21 |
| TSH "<0.5", Low | `reportedDetails` "<0.5", `classification`; no `reportedValue` | 200 |
| Menstrual pattern, 5 choices including Irregular | `reportedDetails`, `classification` | 200, 5 of 5 |
| Tubes, 4 choices | `reportedDetails`, `classification` | 200, 4 of 4 |
| Semen, 3 choices, Male partner | `reportedDetails`, `classification` | 200, 3 of 3 |
| Uterus, 3 choices; also Unclear without a text | `reportedDetails` if entered, `classification` | 200, 4 of 4 |
| Two new investigations: not performed, with a result, not applicable | Text, or no value with the answers | 200, 6 of 6 |
| Seven vignettes as loaded | Unchanged | 200, 7 of 7 |
| Only the age of the Female partner | `30` | 200 |
| No age; only an age of the Male partner; age 0 (the form sends none of these) | — | 400 `AGE_REQUIRED` |
| Two ages (the form cannot create them) | — | 400 `AGE_NOT_UNIQUE` |

**Criteria**

| # | Test |
|---|---|
| 1, 2 | `required-age-and-choices.spec.ts`, "the age of the Female partner"; `case-state.spec.ts`, seven unusable ages |
| 3 | `input-catalog.spec.ts` against the backend catalog; `required-age-and-choices.spec.ts`, the two new investigations |
| 4 | Every choice against the backend vocabulary; every choice through the form to the request; Not classified differs from Unclear |
| 5 | Classification only with a result, for tubes and semen |
| 6 | `request.spec.ts`, `reportedValue` |
| 7 | Enter, correct, replace and remove, with one request each |
| 8 | "errors about the age" |
| 9 | Labels and native controls; browser check below |

**Checks:** 581 frontend tests passed (before: 503 passed and 2 failed, because the backend catalog was newer). Production and desktop builds succeeded. Browser check of the built application with the real backend: focus and announced names, choice by Tab and arrow keys, seven forms at 420 pixels without horizontal scrolling, no console error. No backend test was run, because no backend file changed.

**Changed tests:** Tests that removed or duplicated the age of the Female partner use another record, and tests that assessed an empty case first record an age. Counts follow the 34 inputs. No test was removed.

**Decisions within the approved texts**

- Section 18 of the frontend specification does not name a partner section for the two new inputs, and CI-6 still counts 30 inputs for the Female partner. Both are offered to the Female partner only, because the policy makes E069 and E070 eligible for this partner only and FCI-020 excludes an input that leads to nothing. She has 32 inputs, the Male partner 16 as in CI-6. **Resolved on 2026-12-26; see the clarification below.**
- W1 ("does not use it") is not shown at the age of the Female partner, because this age decides which PCOS criteria apply (Clinical Input Model). It stays for the Male partner.
- Section 20.2 gives no explanation for its choices. FCI-056 mentions a range, which these results do not have. The form says: "Choose what the report or clinician stated. This choice is not a diagnosis."

**Clarification of 2026-12-26 (documentation only).** The Project Owner decided that both new measurements belong to the Female partner only, as implemented. Changed in the frontend specification:

- Section 18 names inputs 33 and 34 for the Female partner only: 17 inputs for her only, 1 for the Male partner only, 15 for both and 1 for the Couple, together 34. CI-6 now says 32 for the Female partner, 16 for the Male partner and 1 for the Couple.
- Dependent counts: 25 inputs without a negative state (Section 19, before 23), and 6 without a graph mapping (Section 25.2 and CI-24, before 7, because hirsutism is mapped since catalog 3.0.0). Section 44.1 lists the changes, and criterion 16 of the UX amendment has a note.

Code, tests, policy, mappings and the API contract are unchanged.

**Second clarification of 2026-12-26 (documentation only).** Two passages of the frontend specification now match the forms:

- **FCI-129:** "Not classified" stays visible for menstrual pattern and for ten other fields, not six: seven laboratory results, tubes, semen and uterus.
- **CI-24, with Sections 25.2 and 36:** W1 applies only to inputs without an approved use. The age of the Female partner has no graph mapping, but it decides which PCOS criteria apply, so it shows neither W1 nor W2. The age of the Male partner keeps W1.

The form already behaves this way. The results still show W1 at the age of the Female partner; this belongs to TASK-066. Code, tests, policy, mappings and the API contract are unchanged.

**For TASK-066:** The results still use the wording of the earlier contract. Known: W1 at the age of the Female partner, M9 for a result that the backend evaluated by its range, and no display of missing classifications, range comparisons and guideline notes.

### TASK-066 — Frontend results: the new contract and investigations

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-066-completion-record).
- **Objective:** Read the new response and show clearly what to check next.
- **Description:** Adopt the contract, store new responses from the real backend, and adapt the investigation part of the results.
- **Dependencies:** TASK-064 and TASK-065.
- **Specification references:** Frontend specification Sections 34, 35, 38.2 and 44 (FAR-112 to FAR-117, FWF-076; M1, M2, M13, M14, M16, M17, M31, M32, M35); amendment Section 3 and NSR-002 to NSR-009.
- **Implementation-plan references:** Sections 8 and 19.5.
- **Affected/expected files:** Frontend `api/contract.ts`, `results`, `shared`, stored responses and tests.
- **Acceptance criteria:**
  1. The frontend reads the complete new response. Stored responses come only from the real backend and are never edited.
  2. A suggestion shows investigation, partner, question, reason and source, without priority or urgency, and leads to the investigation questions with nothing preselected.
  3. No record, Unknown, Not performed and a partial result show their different reasons.
  4. A withheld test is visible, apart from the suggestions, with M32 and its source. It is not called performed, not applicable or unnecessary.
  5. Relevant investigations that are not suggested stay visible with their reason.
  6. The work-up overview (M35) and the guideline notes stand apart from the suggestions.
  7. After a change, only the result of the current case is shown. A late or failed answer never appears as current.
  8. The texts of the withdrawn statuses are gone.
  9. The links, focus, partner headings and safeguards of TASK-048, TASK-052 and TASK-055 still work.
- **Tests:** Component tests with stored responses for every status and reason; suggestion, answer, correction and removal; the inventory test, extended by the new parts; browser check with the real backend.
- **Completion evidence:** Status and reason with the text shown.
- **Out of scope:** Causes, criteria and range comparisons, whose new parts are tolerated but not yet shown.
- **Complexity:** High.

#### TASK-066 completion record

Completed on 2026-12-26. Only the frontend and this file changed. The backend, graph, policies, mappings, vocabulary and vignette records are unchanged.

**What changed**

- **Contract:** The frontend reads the complete new response. All stored responses were captured again from the real backend, with nine new cases. None was edited.
- **Investigations:** Each investigation shows its returned status and reason. Only Outstanding is a suggestion. It names the partner, the question, the reason, why it is relevant and the source with its page, and leads to the investigation questions with nothing preselected.
- **Questions still open:** A suggestion stands at its question with its reason. For every other status, the question names the status and points to "Investigations".
- **New parts:** "Basic work-up without a record" (M35) and "Where guidelines differ" (G1 to G4) stand after the investigations, apart from the suggestions.
- **Age of the Female partner:** "Recorded. The age decides which PCOS criteria apply." replaces W1. The remark about a missing reference range is shown only for laboratory numbers; a test now covers this for the age.
- **M9** no longer stands at a result that the backend evaluated by its range. The statement that this version compares no ranges was removed, because it is no longer true.
- **PCOS card:** Its records are found again, although the criteria are now returned as nested groups.

**Status, reason and shown text**

| Status | Reason | Text |
|---|---|---|
| Outstanding | No record | No record of this investigation. |
| Outstanding | Performance Unknown | Recorded as unknown whether this was performed. |
| Outstanding | Performance not answered | Nobody has recorded whether it was performed. |
| Outstanding | Not performed | Recorded as not performed. |
| Outstanding | Applicability Unknown | It is recorded as unknown whether it applies. |
| Outstanding | Applicability not answered | Nobody has recorded whether it applies. |
| Outstanding | Partial result | Recorded: FSH result. Not recorded: LH result. |
| Record unclear | Contradiction | M13 |
| Performed | With or without a result | M16; without a result, "The result is not recorded with this investigation. You can add it when you have it." and the link |
| Result recorded | Related result | M14 with the result |
| Withheld | Low FSH and estradiol | M32 with source and page |
| Not applicable | — | M17 |

**Criteria**

| # | Test |
|---|---|
| 1 | `inventory.spec.ts`, all stored responses; `assessment-api.ts` rejects an incomplete response |
| 2 | `results.spec.ts`, RS-18, "says why a suggestion is relevant"; `app.spec.ts`, "the link from a suggestion" |
| 3 | "gives each reason of a suggestion its own text"; "keeps the texts of all reasons and statuses apart" |
| 4 | "shows a withheld test with M32 and its source"; "never calls a range comparison low" |
| 5 | Every status in `inventory.spec.ts`; RS-21; RS-40 |
| 6 | "shows the work-up overview and the guideline notes apart from the suggestions" |
| 7 | `app.spec.ts`, "shows only the result of the current case after an answer, a correction and a removal" |
| 8 | The texts no longer exist in the code; the labels are checked in the status order |
| 9 | Existing tests of TASK-048, TASK-052 and TASK-055 |

The prolactin measurement after recorded galactorrhea has tests for no record, Unknown, Not performed, Performed, Not applicable, contradictory records and a recorded result.

**Checks:** 638 frontend tests passed (before: 581). The production build succeeded. The built application was checked in a browser with the real backend: all seven vignettes, and galactorrhea entered by hand, first without a prolactin measurement and then with one performed. No console error, and no horizontal scrolling at 420 pixels for vignette 7. The withheld test was checked with stored real responses, not in the browser. No backend test was run, because no backend file changed.

**Changed tests:** Expectations follow the real responses of graph 3.0.0 and Section 44.4. No test was disabled. Four were replaced, because their subject changed: the applicability question, the reasons of an unclear record, the tied candidates of vignette 2 and the completely empty case.

**Wording without an approved text:** the reasons for an unanswered performance, the three relevance sentences ("Relevant because …"), the text for an open question without a suggestion, and the sentence about the age. They were kept neutral. The Project Owner can change them in `wording.ts`.

**For TASK-067:** Not yet shown: missing classifications (M33), range comparisons beside the value, M34, the criteria (M36 to M38), and causes that can only be considered in the notice (`considerOnly`). Without the last one, the notice names thyroid dysfunction neither as evaluated nor as not evaluated. A record that only completes another condition, such as FSH, can still carry W5 under "Other recorded information".

### TASK-067 — Frontend results: causes, criteria and ranges

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-067-completion-record).
- **Objective:** Show why a cause is supported or only to consider, and what is missing.
- **Description:** Extend the cards, the open questions and the record display. The frontend shows what the backend returned, and decides nothing itself.
- **Dependencies:** TASK-066.
- **Specification references:** Frontend specification Sections 30 to 33, 36 to 38 and 44 (FAR-063, FAR-112 to FAR-115; M33, M34, M36 to M38; RS-46 to RS-51); amendment Sections 2.3, 5.2, 5.4 and 6.1; Explainability Sections 3.6 to 3.10.
- **Implementation-plan references:** Sections 8 and 19.5.
- **Affected/expected files:** Frontend `results`, `shared`, stored responses and tests.
- **Acceptance criteria:**
  1. Supported causes and causes to consider are clearly apart. Thyroid dysfunction is never called supported or diagnosed.
  2. PCOS names its present, open and not counted features and the criteria used (M37 or M38). The limit of 18 years is named as a convention of the application.
  3. A missing classification is shown near the top with M33 and leads to the record. It disappears after any choice, including Unclear.
  4. The range comparison stands beside the value and apart from the doctor's classification. If both differ, both are shown, and the doctor's is named as the one used.
  5. A comparison is never called Normal, Low or Raised.
  6. A result that does not fit is shown on the card (M34). Demonstrated occlusion and risk history are shown apart.
  7. Evidence, passages and "Reference details" are complete for every new relationship.
  8. No text claims a diagnosis or a function listed under Known limitations.
  9. New parts are readable at 420 pixels, keep the heading order, and do not depend on color alone.
  10. "{Cause} cannot be evaluated yet", or an equal text, is not used for a cause that is already supported. There the text says that one or more related findings still need classification (Project Owner, 2026-12-26).
- **Tests:** RS-46 to RS-51; ages 17 and 18 with stored real responses; each comparison text; the inventory test; the tests of TASK-049, TASK-054 and TASK-055; browser check with the real backend.
- **Completion evidence:** Pictures of a supported cause, a cause to consider and a differing classification.
- **Out of scope:** A new visual design.
- **Complexity:** High.

#### TASK-067 completion record

Completed on 2026-12-26. Only the frontend and this file changed. The backend, graph, policies, mappings, vocabulary and vignette records are unchanged. The frontend shows what the response says and evaluates nothing itself.

**What changed**

- **Groups:** "Possible causes to consider" stands between the supported causes and those that need clarification. It follows the returned `toConsider`. A card there names what points to the cause and its sources, and never speaks of support.
- **Thyroid dysfunction:** Its card says that this version can only raise it for consideration. The notice now says the same (`considerOnly`).
- **PCOS:** The card names the criteria used with the age (M36 to M38), how many features are present and required, and each feature as present, absent, open, not countable or not counted at this age. Hirsutism and raised testosterone are one feature. An open feature names its record as Unknown, not classified, or without any record.
- **Missing classifications:** "Entries that need a classification" is the first part of a partner's results. Each entry names the causes and findings concerned, what is already established, and the choices. Its link opens the record at the classification, with nothing chosen.
- **Results that do not fit:** M34 stands on the card, with the sentence that this does not count as evidence against the cause.
- **Ranges:** The comparison stands beside the entered range of a laboratory result, with the reason if there is none, whether it was used, and whether it differs from the classification.
- **FSH:** A record that completes the condition of another one is shown with the cause. "This version cannot evaluate it" no longer stands at it.

**Criteria**

| # | Test (`results.spec.ts`, "cause results (TASK-067)", unless named) |
|---|---|
| 1 | "names every returned cause to consider so"; "raises thyroid dysfunction only for consideration" (RS-50) |
| 2 | "uses the criteria of the recorded age on both sides of 18 years"; "never bases PCOS on polycystic ovaries under 18 years"; "counts hirsutism and raised testosterone as one feature"; "keeps absent, unknown and missing features apart"; "shows PCOS at most to consider without an established age" (RS-51) |
| 3 | "lists each missing classification without proposing a choice"; "drops the entry after any choice" (RS-47, with Unclear); `app.spec.ts`, "opens the unclassified record at its classification" |
| 4, 5 | "names the comparison that was used, the one that differs, and its limits" (RS-46); "has a text for each comparison and reason, and none beside other values" |
| 6 | "keeps the risk history and shows M34 after a correction to Open" (RS-48) |
| 7 | "shows every supported card in the approved order" and `inventory.spec.ts`, all stored responses |
| 8 | "never says that a supported or considered cause cannot be evaluated"; RS-3; FAR-097 |
| 9 | Browser check at 420 pixels; every state is written as text |
| 10 | "never says that a supported or considered cause cannot be evaluated" |

**Checks:** 715 frontend tests passed (before: 638). The production build succeeded. 15 new responses were captured from the real backend; the existing ones came back unchanged. The built application was checked in a browser with the real backend: all seven vignettes; PCOS at 17 and 18 years; vignette 3 with a TSH result above its range; vignette 2 classified as Amenorrhea through the new link, with both withheld tests, their reason and source; galactorrhea, for which the prolactin measurement is suggested until a result is recorded; and a prolactin result whose classification differs from its range. No console error, and no horizontal scrolling at 420 pixels. No backend test was run, because no backend file changed.

**Changed tests:** Expectations changed where the approved text did: the new part and group, the notice, the range texts and the PCOS card. The inventory test covers six further kinds of information. Its slowest test has a longer time limit. No test was disabled.

**Wording without an approved text:** the headings and introductions of the new group and part, the labels of the features, "Androgen excess (…)" as the name of LG001, the sentence for an entry that concerns findings only, the sentence after M34, and the text for a record that completes another condition. They are kept neutral and stand in `wording.ts`.

**For TASK-068:** `NOT_ESTABLISHED` is tested only with a changed response, because the application requires the age of the Female partner. The heading of the notice "Evaluated causes" follows the page title without a level between them; this was so before.

**Follow-up (2026-12-26): investigations that are not suggested (FAR-117).** TASK-066 had left this open.

- If a person has several investigations that are not suggested, each starts closed. Its status, name, questions, reason and source stay visible, as FAR-117 and NSR-009 require. "More about this investigation" opens the rest: the answers, related results, contradictions, the link to the questions and "Reference details". It works with mouse and keyboard, for one card at a time.
- Suggested investigations, and a single one that is not suggested, are shown as before.
- A record that only a closed card would show is also listed under "Other recorded information" (FAR-100).
- **Tests:** four new tests in `results.spec.ts`, "several investigations that are not suggested (FAR-117)", and one new response from the real backend. The test of FAR-098 now allows for the new closed part; it still requires one "Reference details" for each explanation. The inventory test is unchanged and passes. 723 frontend tests passed, and the production build succeeded. Vignette 2 classified as Amenorrhea was checked in the browser with the real backend: all five cards start closed and open one at a time, without horizontal scrolling at 420 pixels.
- "More about this investigation" has no approved text.

### TASK-068 — Automated validation of the complete application

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-068-completion-record).
- **Objective:** Prove the vignettes and scenarios in the real application, from the form to the shown result.
- **Description:** Extend the existing test that drives the built application (`npm run test:packaged`). It uses the real frontend and backend and needs no new package.
- **Dependencies:** TASK-067.
- **Specification references:** Frontend specification Sections 11, 40 and 44; the tables of TASK-064.
- **Implementation-plan references:** Sections 11, 12.1 and 19.6.
- **Affected/expected files:** `infertility-debugger-desktop/test/`; build scripts only if a check requires it.
- **Acceptance criteria:**
  1. Each of the seven vignettes is loaded in the interface and assessed, as loaded and after its classification. Causes, groups and suggestions match TASK-064.
  2. The three scenarios are entered through the forms: enter, correct, remove. After each step the evidence and suggestions match TASK-064.
  3. A new case without an age is not sent, and becomes assessable after the age is entered.
  4. No console error and no wrong or old result appears.
  5. The production builds succeed, and the package contains the approved data files, confirmed by checksum.
  6. The existing checks for local access, start, stop and backend failure still pass.
- **Tests:** The extended test, the desktop unit tests, and a deliberate wrong expectation that is detected.
- **Completion evidence:** The complete output of the run.
- **Out of scope:** Publishing or replacing an installer or release.
- **Complexity:** Medium.

#### TASK-068 completion record

Completed on 2026-12-26. Only the desktop test, a build option and documentation changed. The backend, frontend, graph, policies, case files and vignette records are unchanged. No package was added.

**What was added**

- `infertility-debugger-desktop/test/acceptance/vignettes.mjs`: the facts of the assignment (frontend Section 26) and the expected results (Section 44.4, the tables of TASK-064, the amendment and the graph conditions).
- `test/acceptance/page.mjs`: uses the page with real mouse clicks and typed text. An element that is hidden, covered or not unique is an error. Only the options of native selection lists are set directly.
- `test/acceptance/journeys.mjs`: 23 journeys, and one that proves the detection of a wrong expectation.
- `test/packaged.mjs`: runs the journeys and checks the data files by checksum. Its old vignette checks looked for headings that TASK-066 and TASK-067 had replaced; the journeys replace them.
- `npm run build:unpacked`: the production application without an installer. The installer of version 0.1.0 is unchanged (same checksum).

**After every assessment** the test compares the page with the received answer: causes, groups, statuses and the number of missing classifications. It confirms that no cause is shown that was not returned, and that every entry is readable without "Reference details". It sends the same request to the packaged backend again and expects the same answer.

**Seven vignettes.** Each is entered in the forms and, separately, loaded. The request holds exactly the stated facts. The classification is given through "Go to this record".

| # | As loaded | After the doctor's answer | Entered | Loaded |
|---|---|---|---|---|
| 1 | PCOS supported, 2 of 3. Suggested: 17-hydroxyprogesterone | Oligomenorrhea: 3 of 3. Also thyroid function, prolactin, FSH and LH; G4 | Pass | Pass |
| 2 | None supported; FHA and thyroid dysfunction cannot be evaluated yet | Amenorrhea: FHA supported, PCOS to consider, 1 of 3. None suggested, two withheld; G2 | Pass | Pass |
| 3 | Hyperprolactinemia. Suggested: thyroid function | Irregular: also FSH and LH, ovulation assessment; G3 | Pass | Pass |
| 4 | Diminished ovarian reserve. Suggested: semen analysis | Regular: G1 | Pass | Pass |
| 5 | Tubal factor by risk history. Suggested: tubal patency | Regular: unchanged | Pass | Pass |
| 6 | None supported; uterine factor cannot be evaluated yet | Affects the cavity: uterine factor. None suggested | Pass | Pass |
| 7 | Endometriosis. Suggested: pelvic ultrasound, semen analysis | Regular: unchanged | Pass | Pass |

**Scenarios and interaction**

| Journey | Steps | Result |
|---|---|---|
| Blocked tubes | Both sides, one side, corrected to open, removed. The last answer equals the first | Pass |
| Abnormal semen analysis | Outside, corrected to within, removed, first record entered again | Pass |
| Raised TSH | Raised, corrected to normal, removed (equals the first answer), number above the entered range | Pass |
| Galactorrhea and prolactin | No result: suggested. Raised or normal result: ends. Removed: suggested again. Galactorrhea absent: ends | Pass |
| Age | Nothing is sent without the age of the Female partner; the field opens. The age of the Male partner is optional | Pass |
| PCOS | Two features at 18: supported. At 17: to consider. With infrequent periods at 17: supported | Pass |
| New inputs | 17-hydroxyprogesterone not applicable, performed, removed; FSH and LH not performed; FSH without LH | Pass |
| Unclear classifications | Uterus, tubes, semen, periods. Each ends the request for a classification and adds no cause | Pass |
| Investigations not suggested | Five closed; each opens and closes alone, also with the keyboard | Pass |
| Wrong expectation | Reported with vignette, partner, expected and actual result | Pass |

**Differences.** None in the application. The first runs showed four errors in the test expectations. Each was corrected from an approved text:

| Expectation | Approved text |
|---|---|
| FHA rests on LH and estradiol only | E011 and E013 also read FSH and the recorded amenorrhea |
| The prolactin suggestion of vignette 1 shows SRC-003 p. 4 | That page is the indication for galactorrhea. E025 itself cites SRC-011 p. 2 |
| The thyroid and prolactin suggestions show the passage of the listed cause directly | The card shows the source of the test (NSR-002). The passage of the listed cause is under "Makes it relevant" in "Reference details" |
| "Other or ambiguous" periods make no investigation relevant | E058 accepts it. In vignette 6 the progesterone result answers it: Result recorded |

**Acceptance criteria**

| # | Checked by |
|---|---|
| 1, 2, 3 | The tables above |
| 4 | "no error or policy violation in the page"; "the result is current" after every assessment |
| 5 | Both production builds; "the package contains the 7 approved data files" |
| 6 | The other checks of `packaged.mjs`; backend failure in `backend.test.mjs` |

**Results:** packaged application 2,723 checks, none failed, repeated with the same result. Desktop unit tests: 11 passed. Frontend: 723 passed, and the production build succeeded. Backend tests were not run, because nothing in the backend changed.

**Limitations**

- One of four complete frontend runs had one failed test. Its name was not kept. Three later runs passed, one of them under load. The frontend was not changed. A time limit on a busy computer is likely, but not proven.
- The test runs on Windows only and uses the unpacked application, not an installed one. No new installer was made.
- The results agree with approved rules. This is not clinical validation.

**Complete output of the run**

```text
ok   the package contains the 7 approved data files
ok   the backend ends after a forced end during startup
     backend ended 112 ms after Electron
     ready after 4.3 s
ok   the backend runs on the packaged runtime
ok   the backend listens only on the loopback address
ok   the backend ends after a forced end of Electron
     backend ended 1502 ms after Electron
ok   Vignette 1, entered in the forms
ok   Vignette 1, loaded
ok   Vignette 2, entered in the forms
ok   Vignette 2, loaded
ok   Vignette 3, entered in the forms
ok   Vignette 3, loaded
ok   Vignette 4, entered in the forms
ok   Vignette 4, loaded
ok   Vignette 5, entered in the forms
ok   Vignette 5, loaded
ok   Vignette 6, entered in the forms
ok   Vignette 6, loaded
ok   Vignette 7, entered in the forms
ok   Vignette 7, loaded
ok   Scenario, blocked fallopian tubes
ok   Scenario, abnormal semen analysis
ok   Scenario, raised TSH
ok   Galactorrhea and prolactin
ok   Age of both partners
ok   PCOS criteria at 17 and 18 years
ok   New classification and investigation inputs
ok   Unclear classifications
ok   Investigations that are not suggested, opened one by one
ok   A deliberately wrong expectation is detected
ok   one private origin
ok   no error or policy violation in the page
ok   no Node.js or Electron in the page
ok   the backend still refuses other origins
ok   the page cannot call the backend or the web directly
ok   the page cannot run text as code
ok   no new window opens
ok   the page cannot navigate away
ok   a second start opens no second instance
ok   the first instance keeps its backend
ok   closing the window ends the application
ok   closing the window ends the backend
ok   the backend shut down gracefully
2723 checks, 0 failed
ALL OK
```

### Coverage of implementation-plan Section 19

| Section | Covered by |
|---|---|
| 19.1 Versions; 19.2 Graph structure | TASK-058 |
| 19.3 `graph`, cross-checks, policy | TASK-058 |
| 19.3 Conditions and range comparison | TASK-059 |
| 19.3 Groups, PCOS and age, TSH, ranking | TASK-060 |
| 19.3 Investigations, Withheld | TASK-061 |
| 19.3 `application` | TASK-062 |
| 19.3 `api`; 19.4 Input and API | TASK-063, TASK-065 |
| 19.5 Frontend | TASK-065 to TASK-067 |
| 19.6 Tests | Every task; vignettes and scenarios in TASK-064 and TASK-068 |
| 19.7 Order | Steps 1 to 4: TASK-058 to TASK-061; step 5: TASK-062 to TASK-064; step 6: TASK-065 to TASK-067; step 7: TASK-068, TASK-050, TASK-051 |
| 19.8 Risks | Strict versions and policy comparison: TASK-058. Expectations checked early: TASK-064. Wording: TASK-067. The review by a doctor stays open |
| 19.9 Limitations | Fixed by tests in TASK-064; named in TASK-050 and TASK-051 |

### Known limitations that stay

No task adds a relationship to close these gaps. The documentation names them, and the application does not claim them:

1. Hirsutism alone does not lead to 17-hydroxyprogesterone testing.
2. A raised 17-hydroxyprogesterone result gives no finding.
3. Raised FSH with absent periods does not lead to premature ovarian insufficiency.
4. Endometriosis seen on ultrasound gives no finding.
5. Free T4 is not in the graph. TSH can only raise thyroid dysfunction for consideration.

Also: 59 edges against the assignment's maximum of 50, the project convention of 18 years, no unit conversion, unresolved couple-level relationships (E045 to E049), and no review by a doctor. Plan Section 19.9 has the complete list.

### Earlier open tasks

| Task | Decision proposed |
|---|---|
| TASK-050, TASK-051 | Kept with their IDs, because completed tasks refer to them. Their content is revised for graph 3.0.0 and moved to the end |
| TASK-029 | Not started and unchanged. Its vignette checks are done by TASK-064, TASK-068 and TASK-050. Its outputs still depend on TASK-026 to TASK-028 and TASK-032 to TASK-034 |
| TASK-026 to TASK-028, TASK-030, TASK-032 to TASK-034 | Unchanged: Deferred or Dependent. They concern reports, export, quality specifications and hand-in, not Section 19 |
| TASK-040 | Was unchanged at that time. Approved and implemented on 2026-12-28; see the [task](#task-040--one-start-command-for-windows-macos-and-linux) |

## Guided doctor input: TASK-069

**One task with three internal phases.** The phases are not separate tasks, are not completed or approved separately, and get no identifiers of their own.

### TASK-069 — Guided doctor input

- **Readiness:** Complete (2026-12-26). See the [completion record](#task-069-completion-record). **Approved** by the Project Owner on 2026-12-26 with the decisions R1 to R6 of the amendment, Section 13.
- **Objective:** The doctor answers with choices and numbers. Text is a note and never counts as an answer. The clinical evaluation stays the same.
- **Dependencies:** TASK-051 (Complete).
- **Specification references:** [Guided-input amendment](specifications/01-domain/guided-input-amendment.md), complete; REST API contract Section 17; frontend specification Sections 44.4 and 45; Clinical Input Model.
- **Implementation-plan references:** Section 20.
- **Phase 1 — Data model and backend:**
  - separate inputs for BMI, weight and weight change
  - `originalWording`, `note`, `comparator`, cycle lengths and the progesterone choices in the data model and API
  - validation of all structured inputs from one versioned rules file
  - numbers, limits, units and reference ranges
  - converted prepared cases with unchanged original wording
  - all seven reports generated again
- **Phase 2 — Frontend forms:**
  - the control of each input, with number fields, unit lists and validation
  - optional notes; original wording visible and not editable
  - No record, Not classified, Unknown, Unclear, Other and Not applicable kept apart
  - no change of a number by the mouse wheel
- **Phase 3 — Results presentation:**
  - the structured answer in the card title, with original wording and note below
  - missing classifications clearly named
  - true information-only labels
  - explanations and evaluation unchanged
- **Affected/expected files:** backend `resources/clinical-inputs/`, `resources/mappings/`, `casemodel`, `mapping`, `api`, `graph.CrossArtifactValidator`, `reasoning.RangeComparison` and tests; frontend `model/`, `case/`, `api/`, `shared/`, `results/` and `testing/`; desktop acceptance tests; prepared cases, report script and reports; the specifications named in the amendment, Section 12; README and `CLAUDE.md`.
- **Not changed:** the assignment, the knowledge graph and its `vignettes.md`, the eligibility policy, the investigation catalog, passage selection, propagation policy, guideline notes, and the version number.
- **Acceptance criteria:** the 17 criteria of the amendment, Section 11, and:
  18. Supported causes, causes to consider and related causes are the same as before for all vignettes, prepared cases and scenarios. Every changed investigation status is listed with its reason; only the two reasons of the amendment, Section 10, are allowed.
  19. The specifications, contract, plan, README and `CLAUDE.md` describe the implemented state, and no document describes the former text entry as current.
  20. All suites and production builds pass in one final run.
- **Tests:** Plan Section 20.4. Focused tests during the work, one broad run at the end, one focused revision pass, and a review of the complete diff.
- **Completion evidence:** One completion record with the criterion table, the comparison before and after, the proof of the unchanged wording, test totals, status differences and remaining limitations.
- **Out of scope:** New evidence for a cause, unit conversion, reference ranges, interpreting notes, a result field for 17-hydroxyprogesterone, an installer or release, TASK-040.
- **Complexity:** High.

**Execution:** all three phases are completed before the task is reported as finished, without a stop for approval between them. The work stops only if an approved rule conflicts or a clinical decision is needed. One local commit at the end; no push and no AI co-author attribution.

### TASK-069 completion record

**Result.** The doctor answers with choices and numbers. Text is a note, or the original wording of a loaded case, and is never evaluated. No cause, relationship, criterion, status or suggestion of an existing case changed.

**What changed**

| Part | Change |
|---|---|
| Data model and API | `originalWording`, `note`, `comparator`, cycle lengths; five error codes; mapping catalog 4.0.0 with 36 inputs; vocabulary 1.4.0; new value rules 1.0.0 with the form, limits and units of each input |
| Weight | `context.body_weight` is replaced. BMI and weight change keep the node of the former input. Weight has no relationship. None of them supports a cause (R5) |
| Forms | Number fields with their own up and down controls, unit lists, cycle lengths, progesterone and weight-change choices, notes, read-only original wording |
| Cards and results | The answer is the title; original wording and note stand below it; "not classified yet"; information-only texts I1 to I3 |
| Reports | All seven generated again, with the answer and the original wording in separate columns |

**Comparison before and after**

| Compared | Difference |
|---|---|
| 72 stored responses: vignettes, prepared cases, scenarios and special cases | Two texts only. The mapping note of BMI is worded for the new input. Durations and BMI are now numbers, so the API adds its usual remark about a missing range |
| Seven reports | Presentation of the entries only |
| Seven vignettes in the packaged application | The results of frontend Section 44.4, as loaded and after classification |
| Prepared and loaded vignettes, 14 cases | Every text is kept, character for character. Only the answers of the amendment, Section 9, were added |

**Changed investigation statuses:** none in an existing case. For new input, only the two reasons of the amendment, Section 10, apply:

1. A word such as "normal" can no longer be entered as a result, so it no longer hides a suggestion.
2. An investigation without result choices is Performed because the doctor says so.

**Criteria**

| # | Checked by |
|---|---|
| 1, 6 | `record-forms.spec.ts` (every field against a written table), `input-catalog.spec.ts` (forms, limits, units and choices against the backend files) |
| 2 | `record-forms.spec.ts` for each number field; letters, wheel and arrow keys also in the packaged application |
| 3, 4, 5, 7 | `StructuredValueTests`, `record-validation.spec.ts`, `numbers.spec.ts`, `request.spec.ts`. PCOS at 17.9 and 18 years also in the packaged application |
| 8 | `StructuredValueTests`: text is rejected for every structured input. Notes and wording that contradict the answers change nothing in 14 cases |
| 9 | `record-forms.spec.ts`: ten situations with ten different titles |
| 10, 12 | `StructuredValueTests`; packaged application: progesterone as a number only, then with each of its three choices. The ovulation assessment is not suggested again, and the causes stay the same |
| 11 | `StructuredValueTests.noWeightInputSupportsACause` |
| 13 | `StructuredValueTests` and `record-cards.spec.ts` against the stored records from before; no change in the assignment and the graph folder |
| 14, 18 | `VignetteValidationTests`, `VignetteAssessmentTests`, packaged application, comparison above |
| 15 | `StructuredValueTests`: assessments with and without each information-only input; `inventory.spec.ts`: nothing returned disappears |
| 16 | Comparison above |
| 17 | Measured at 420 pixels for a laboratory result, menstrual pattern, weight and tubal patency: nothing is cut off, and every control has a name |
| 19 | Notes at each changed section; README files, `CLAUDE.md`, contract and Clinical Input Model |
| 20 | Results below |

A corrected and a removed answer re-evaluate the whole case: after a removal, the answer equals the first one (`StructuredValueTests`; scenarios in the packaged application).

**Results:** backend 985 tests, frontend 772, desktop 11, none failed. Production build succeeded. Packaged application: 2,541 checks, none failed. TASK-068 had 2,723: a vignette entered in the forms is now fully answered at once, so it has one state to check instead of two.

**Corrected during the work**

- Removing the classification of an existing record left it as Recorded without any answer. A classification now counts as an answer there too.
- A helper of the packaged test looked for the question about replacing a case before it was drawn. It now waits.

**Changed test paths.** The form takes no unclassified words any more. The scenarios for tubes, semen, TSH, prolactin and unclear results therefore start from the loaded vignette. Their expected results are unchanged.

**Remaining limitations**

- Vignette results without a classification, such as "normal" for the semen analysis, still wait for the doctor.
- The other eight investigations have no result choices. The API accepts no value for them, so their report cannot be marked as available.
- Units are not converted, and a number with "less than" or "more than" is not compared with a range.
- The existing installer was not replaced and does not contain this change.
- No doctor has reviewed the forms or the results.

## Case files and clearer sections: TASK-070 to TASK-074

**Approved by the Project Owner on 2026-12-27.** Requirements: [case files and cards amendment](specifications/04-frontend/case-files-and-cards-amendment.md).

Order: 070, 071, 072, 075, 073, 074. After each task: its tests, a local commit, no push, and a stop for review. Each task updates the documents of Section 9 that it affects.

### TASK-070 — Start values and hints

- **Readiness:** Complete (2026-12-27).
- **Outcome:** The first step of the age field gives 18, of BMI 20 and of weight 60 or 130. Hints that repeat the name are gone.
- **Dependencies:** None.
- **Specification references:** Section 2; criteria 1 and 2.
- **Components:** Frontend `model/numbers.ts`, `model/value-rules.ts`, `model/input-catalog.ts`, `case/`.
- **Verification:** Frontend tests and production build.
- **Complexity:** Small.
- **Completion record:** Criteria 1 and 2 are met: `record-forms.spec.ts`, `numbers.spec.ts` and `input-catalog.spec.ts`. The first step gives the start value in both directions, and without a step or entry nothing can be confirmed. 33 of 37 hints are gone, and three phrases of them became search terms. One earlier expectation changed: the first step of age, BMI and weight (CFC-001 in place of GDI-011). Frontend: 777 tests passed, production build without errors.

### TASK-071 — Case structure, complete vignettes and clean cards

- **Readiness:** Complete (2026-12-27).
- **Outcome:** One case structure with a schema; seven vignette files as the only source; Description in place of original wording and note; cards without needless lines.
- **Dependencies:** TASK-070.
- **Specification references:** Sections 3 to 5; criteria 3 to 8 (criterion 7 for the Windows application with the packaged test, criterion 8 for reading and writing the structure).
- **Components:** Backend `api`, `casemodel` and tests; frontend `model/`, `api/`, `case/`, `shared/`, `results/`, `testing/`; prepared requests, report script and reports; desktop acceptance tests.
- **Verification:** Backend and frontend suites, packaged test, comparison of the vignette results with Section 5, links.
- **Complexity:** High.
- **Completion record:** Criteria 3 to 7 are met, and criterion 8 for reading and writing the structure. Backend: 977 tests. Frontend: 826 tests and production build. Desktop: 11 unit tests, and 2,312 checks in the packaged application, with each vignette entered by hand and loaded. All seven vignettes give the results of Section 5. The scenarios of the frontend were sent to the unchanged backend of 2.0.0 and to the new one: the answers differ only in the renamed texts, so no reasoning changed. The graph, the policies and the assignment are untouched.
- **Addition to Section 4:** the optional record property `classification`. It is used only when a choice stands beside Unknown or Not tested, which the API and existing records allow. Without it, saving would lose one of the two (CFC-022).
- **Test dependency:** `ajv` 8.20.0, already installed through Angular, checks the vignette files against the schema. It is not part of the application.
- **Changed expectations (criterion 13):**

| Tests | Change | Rule |
|---|---|---|
| Records, forms, requests, API | `description` in place of `originalWording` and `note`; offered on every input except the two text inputs | CFC-010, CFC-011 |
| API validation | A positive record without a value is rejected with `RESULT_NOT_SUPPLIED`, also with a description. The 1,920 lifecycle combinations keep their verdicts; those without a result get this error in addition | API-080 |
| Cards and investigation cards | No "Applicable", and no "Performed" or "Not performed" that the title already says | CFC-013 to CFC-015 |
| Results of vignettes 1, 2, 3 and 6 as loaded; regression baseline; expected results; reports | The results of Section 5, and no missing classification | CFC-030, CFC-031 |
| Vignettes 4, 5 and 7 as loaded | The same causes and suggestions, and no missing classification | CFC-031 |
| M33 | Names the number or the cycle lengths. It is tested with the new scenario `unclassified-entries` | Section 3 |
| Texts of the assignment | Compared with the text of the case file, no longer with each record | CFC-030, CFC-032 |
| Prepared requests | 62 records; no additional "unknown" entries; identifiers `r1` and following | CFC-030, S6 |

### TASK-072 — Partner sections

- **Readiness:** Complete (2026-12-27).
- **Outcome:** Three clearly different sections that open and close, on both pages.
- **Dependencies:** TASK-071.
- **Specification references:** Section 6; criteria 11 and 12.
- **Components:** Frontend `case/`, `results/`, `shared/`, `styles.css`; desktop acceptance tests.
- **Verification:** Frontend tests, packaged test, a look at both pages at 420 pixels and at 200 percent.
- **Complexity:** Medium.
- **Completion record:** Criteria 11 and 12 are met in the browser. `sections.spec.ts` tests CFC-040 to CFC-047 with all seven vignettes. The tests of the changed files pass. Both pages were looked at with the stored answer of vignette 1 at 1,100 pixels, at 420 pixels and at 200 percent, and a section was opened and closed with Enter and Space. **Moved to TASK-074 by the Project Owner:** the complete frontend suite and the packaged test.
- **Changed expectations (criterion 13):**

| Tests | Change | Rule |
|---|---|---|
| Results, inventory, packaged test | The third section is named "Couple", not "Couple-level findings" | CFC-040 |
| `app.spec.ts` | The heading of a section is itself a button; the content stands one level deeper; "Collapse all" and "Expand all" stand above the sections | CFC-042 |

### TASK-075 — Groups inside the results

- **Readiness:** Complete (2026-12-27). Approved by the Project Owner on the same day.
- **Outcome:** The results of each section begin with four groups that start closed, name their entries and say what they are for.
- **Dependencies:** TASK-072.
- **Specification references:** Section 6.1; criterion 14.
- **Components:** Frontend `results/result-group.ts`, `subject-results`, `wording.ts`, `shared/open-sections.ts`, `styles.css`; desktop acceptance tests.
- **Verification:** Tests of the changed files, a look at the results at 1,100 and 420 pixels. The packaged test follows in TASK-074.
- **Complexity:** Medium.
- **Completion record:** Criterion 14 is met in the browser: `sections.spec.ts` compares the names and numbers of every group with its cards for all seven vignettes. The inventory test still finds every returned item. No result, status or order of entries changed. The desktop acceptance tests were adapted, but not run.
- **Changed expectations (criterion 13):**

| Tests | Change | Rule |
|---|---|---|
| Results, inventory, packaged test | Supported causes, causes to consider, entries to classify and suggestions are looked up in their group. The groups stand first, also without entries | CFC-060 |
| Results | The remaining parts are named "Other causes" and "Other investigations" | CFC-064 |
| Results | The link on the card of a suggestion now stands before the link in the open question | CFC-060 |

**Observations of the Project Owner before TASK-074 (2026-12-27):**

- **C8:** The part "Evaluated causes" is removed from the top of the results. A short sentence stays there, and the complete text stands under "Limitations" (CFC-065).
- **C9:** Every part below the four groups opens and closes in the same way, for both partners and the couple (CFC-064).
- **C10:** "Case information" and "Results" are tabs directly above the sections, with "Collapse all" and "Expand all" at the right end of the row (CFC-070, CFC-071).

| Tests | Change | Rule |
|---|---|---|
| Results, sections | The short sentence is expected at the top, and the complete text under "Limitations" | CFC-065 |
| Results, inventory, packaged test | The other parts are looked up as groups. Their number, names and sentence are part of the text | CFC-064 |
| Results | "No vignette is left with an entry to classify" looked for a part that no longer existed, so it could not fail. It now checks that the group has 0 entries | Section 5 |
| App | Between the text of a vignette and the sections stands the row with the tabs. The text is also shown on Results | CFC-070, CFC-071 |

### TASK-073 — Save case and open case

- **Readiness:** Complete (2026-12-27).
- **Outcome:** A case can be saved as a file and opened again, in the browser and in the Windows application.
- **Dependencies:** TASK-071.
- **Specification references:** Section 7; criteria 8 to 10.
- **Components:** Frontend `case/` and `model/`; desktop `main.mjs` (one permitted download) and tests.
- **Verification:** Frontend and desktop tests, packaged test with a saved and reopened case.
- **Complexity:** Medium.
- **Completion record:** Criteria 8 to 10 are met.
  - `case-file.spec.ts` saves and opens every input in every way the form offers, also with a report that is available or unavailable.
  - `case-file-reader.spec.ts` tests each reason of CFC-053. It also changes every place of a vignette and requires that each file the schema refuses is refused, with `ajv` as the comparison.
  - `save-and-open.spec.ts` tests the pages: the notices, the questions before unsaved changes are lost, and that the current case stays after a refused file.
  - The part of the packaged test for saving and opening ran in the Windows application: the dialog of Windows opens, the file equals the file of the vignette, it opens again, and two other downloads are blocked. The vignette file is the one the browser build uses, so a file of either opens in the other.
- **Details decided during implementation:** At most ten reasons are shown for a refused file, and the number of the others. A file name has at most 100 characters of the title. A case larger than 1 MB is not saved, because it could not be opened again. After saving, the page names the file; it cannot know whether the doctor cancelled the dialog of Windows, so the message says so.
- **Changed expectations (criterion 13):**

| Tests | Change | Rule |
|---|---|---|
| App | The notice at the top says that a case is kept only if it is saved | CFC-055 |

### TASK-074 — Release 2.1.0

- **Readiness:** Complete (2026-12-27). The Project Owner tested the installer and approved the tag `v2.1.0` and the release.
- **Outcome:** Version 2.1.0 with README, release notes and installer, ready for the manual test of the Project Owner.
- **Dependencies:** TASK-070 to TASK-073 and TASK-075 accepted.
- **Specification references:** All 14 criteria.
- **Verification:** All suites in one run, packaged test, comparison with the backend of 2.0.0, installer check. Publishing needs a separate approval. The complete frontend suite and the packaged test were moved here from TASK-072.
- **Complexity:** Small.
- **Completion record:** All 14 criteria are met.
  - All suites pass: 977 backend tests, 918 frontend tests, 13 desktop tests. The packaged test passes with 2,320 checks on the release build.
  - 110 cases (vignettes, stored cases and the regression baseline) give the same results on the backends of 2.0.0 and 2.1.0. Only the description field differs. The graph, the policies and the mappings are unchanged, and the seven reports were generated again without a difference.
  - Installer `Infertility-Debugger-Setup-2.1.0.exe`, 161 MB, SHA-256 `9c2c44c990ad96ed05fcf53fd0500b082fe4d895531d0a70738d4e63edd15b59`. The packaged data files are identical to the source. The installers of 0.1.0 and 2.0.0 are unchanged.
  - The tests of this task found no defect.
- **Manual test:** passed, Project Owner, 2026-12-27. A fresh installation on a clean Windows was not repeated.

## Unresolved dependencies and decisions

The following are explicit blockers and do not block Milestone 1's baseline, graph-model, path-loading, or snapshot work:

- **Graph schema validator:** TASK-001 must establish the actual resolved dependencies. If no suitable Draft 2020-12 validator is already available, user approval is required before adding a materially expanding dependency or selecting a different validation approach.
- **Clinical-input-to-graph mappings:** TASK-010's V1 direct mappings are approved and complete. V2 adds the approved E001 condition-field association; runtime migration from preserved v1 resources remains a TASK-035 implementation dependency. Other unapproved clinical mappings remain deferred.
- **E052/E053 field mappings:** Approved by TASK-010 and required for generic condition evaluation in TASK-011.
- **Patient-specific relationship eligibility:** D1–D7 and the V1 Relationship Eligibility Policy were approved by the owner on 2026-12-22, and TASK-011 has passed final acceptance. Sufficient-completion and couple-target aggregation semantics for E045–E049 remain explicitly unresolved/future-owned; those edges cannot establish unexplained infertility until the semantics are specified and approved.
- **Investigation-to-target mappings, subject applicability, and result interpretation:** Required before TASK-015.
- **REST API contract:** Approved on 2026-12-23 (TASK-017); no server-side IDs, retrieval, or persistence are part of V1.
- **Consolidated frontend workflow/input/results specification:** Required before its corresponding UI features; it does not block the graph-loader milestone. Clinical catalog decisions outside the approved TASK-010 mappings remain unresolved.
- **Reporting content/layout and export/file-handling specifications:** Required before report/export implementation.
- **Structured vignette fixture:** The original structured file is unavailable in the repository. The limited alternative using assignment HTML and `vignettes.md` was approved; it does not provide missing numeric laboratory data or full quantitative validation.
- **PDF distribution rights:** URL-first source opening is approved. Rights approval remains required before local PDF fallback where rights are uncertain or any PDF bundling/distribution.
- **Security/privacy specification:** The Draft index lists a planned standalone document, while the implementation plan defines baseline privacy constraints. The Project Owner decided on 2026-12-23 to bound those requirements within the API contract (TASK-031). That contract is approved, and TASK-031 is complete.
- **Frontend root:** Resolved on 2026-12-23. The Project Owner approved the existing `infertility-debugger-frontend/`, and the implementation plan now names it.
- **Quality specifications:** The index still lists separate testing/verification, vignette-validation, and consolidated-acceptance specifications. TASK-032–TASK-034 make these prerequisites explicit; TASK-029/TASK-030 remain blocked until the relevant specifications are approved.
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
