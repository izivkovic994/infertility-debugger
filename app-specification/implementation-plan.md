# Technical Implementation Plan

**Status: Approved.** Amended on 2026-12-26 for graph 3.0.0 on the instruction of the Project Owner ([Section 19](#19-amendment-of-2026-12-26-graph-300)).

> **State on 2026-12-26:** Section 19 is implemented with TASK-058 to TASK-068. Where Sections 1 to 17 and Section 19 differ, Section 19 governs. Parts of the design that belong to open tasks, such as reports and export in the application, do not exist. `tasks.md` holds the state of every task. Section 18 is the historical record of the first milestone.

> **Amended on 2026-12-26:** [Section 20](#20-amendment-of-2026-12-26-guided-doctor-input), guided doctor input (TASK-069).

## 1. Purpose and scope

This Stage 3 document translates the approved Constitution and Stage 2 specifications into a technical design. It defines the application architecture, module boundaries, data flow, interfaces and implementation order. It does not implement source code, alter the knowledge graph or approve any unresolved clinical mapping.

The plan is governed by:

- `constitution.md`;
- `specifications/01-domain/project-requirements.md`;
- `specifications/01-domain/knowledge-graph-contract.md`;
- `specifications/01-domain/clinical-input-model.md`;
- `specifications/01-domain/patient-and-couple-case-model.md`;
- `specifications/02-reasoning-engine/reasoning-engine-requirements.md`;
- `specifications/02-reasoning-engine/graph-evaluation-semantics.md`;
- `specifications/02-reasoning-engine/differential-ranking.md`;
- `specifications/02-reasoning-engine/next-step-prioritization.md`;
- `specifications/02-reasoning-engine/explainability-and-clinical-safety.md`.

## 2. Current repository state

The repository has the following relevant existing state:

- `infertility-debugger-frontend/` was present without application files when this plan was written. It has contained the Angular 22 application since 2026-12-23 (TASK-022).
- `infertility-debugger-backend/` is the existing Java application scaffold. It is distinct from the reserved project folder name `Backend/` described by project instructions.
- The backend uses Java 21, Spring Boot `4.2.1`, Maven Wrapper, Spring Web MVC, validation and Actuator. The POM contains starter dependencies and a context-load test.
- The backend application class is `com.infertilitydebugger.backend.InfertilityDebuggerBackendApplication`.
- No Angular project files were found at that time, including `package.json` or `angular.json`.
- No existing REST controllers or reasoning components were found.
- The authoritative graph is at `fertility-knowledge-graph/fertility-knowledge-graph.json`.
- A graph schema and source registry exist under `fertility-knowledge-graph/data/`.
- Eleven source PDFs are present under `fertility-knowledge-graph/data/source-documents/SRC-001/` through `SRC-011/`.
- No application test suite beyond the generated Spring context-load test was found.
- No README for the application or existing startup scripts for the frontend was found.

Existing scaffolding shall be preserved. Angular shall be created inside `infertility-debugger-frontend/` rather than replacing the backend or moving existing folders. The backend scaffold shall be reused. If a future implementation decision requires changing the backend directory name or moving the scaffold, it requires approval because the project instructions preserve existing folder boundaries.

## 3. Overall architecture

```text
Doctor / browser
      |
      v
Angular frontend
  - case and partner/couple state
  - clinical input and search
  - assessment submission
  - differential and investigation display
  - report viewing and export
      |
      | local REST/JSON
      v
Spring Boot backend
  - graph loading and validation
  - request and clinical input validation
  - condition and relationship evaluation
  - logical-group evaluation
  - cycle-safe graph traversal
  - candidate aggregation
  - investigation discovery and graph coverage
  - explanation assembly
      |
      v
Authoritative graph JSON
  fertility-knowledge-graph/fertility-knowledge-graph.json
```

The frontend owns the current subject-attributed case and latest assessment in application state. The backend owns graph validation, graph interpretation, deterministic candidate presentation and traceable explanations, but does not retain cases or assessments between requests. The browser shall not become a second reasoning engine or maintain an independent copy of graph medical rules.

Version 1 uses stateless assessment evaluation: each evaluation request contains the complete current case, and the response contains the complete assessment. No backend case or assessment repository, database, or server-side persistence is introduced.

## 4. End-to-end data flow

1. Angular creates or loads the current case (including an assignment vignette), and retains the complete subject-attributed case in application state.
2. The frontend submits that complete case in a stateless evaluation request.
3. The backend validates request structure and clinical input states without inventing missing or negative findings.
4. The backend resolves only approved application-level input mappings to graph concept IDs.
5. The graph loader supplies the immutable in-memory graph model.
6. A deterministic worklist traversal starts from mapped clinical concepts and evaluates only relevant, reachable relationships under approved semantics. Intermediate concepts become available for downstream traversal only when those semantics permit it.
7. The condition evaluator applies only approved conditions and generic operators.
8. The relationship evaluator preserves separate paths and their input provenance, and records the applicable outcome without counting repeated or correlated paths as independent support.
9. Cycle detection prevents a path from revisiting a concept and generating self-reinforcing conclusions.
10. The logical-group evaluator applies approved logical-group semantics, including `OR` (LG001) and `AT_LEAST` with nested groups and an age rule (LG006).
11. The candidate aggregation service places candidates in the approved two-group differential and contextual categories.
12. The investigation discovery service reverse-looks incoming `assesses` edges, validates subject applicability and approved mappings, and produces presentation classes.
13. The graph coverage service enumerates smallest graph-defined investigation-node combinations for relevant unresolved targets.
14. The explanation builder attaches evaluated graph paths, original clinical inputs, conditions, logical groups, evidence metadata and subject/state limitations.
15. The backend returns the complete assessment response to Angular; Angular retains it beside the current case and renders all result sections.
16. On a case change, Angular submits the updated complete case again. Report generation/export consumes the current case and assessment explicitly; it does not retrieve server-side state.

## 5. Java backend design

### 5.1 Package layout

A proposed implementation package structure is:

```text
com.infertilitydebugger.backend
  application
    AssessmentService
    CandidateAggregationService
    InvestigationDiscoveryService
    ExplanationBuilder
    ReportService
  graph
    GraphLoader
    GraphValidator
    KnowledgeGraph
    GraphNode
    GraphEdge
    LogicalGroup
    EvidenceReference
  case_model
    ClinicalCase
    Partner
    SubjectAttribution
    ClinicalInput
    ClinicalInformationState
  mapping
    ClinicalInputGraphMapping
    MappingRegistry
    ClinicalInputValueVocabularyRegistry
    CrossArtifactConsistencyValidator
  reasoning
    ConditionEvaluator
    RelationshipEvaluator
    LogicalGroupEvaluator
    EvaluationOutcome
  api
    AssessmentController
    optional stateless ReportController
    DTO classes
  config
    GraphProperties
    Web configuration
  error
    ApiError
    Exception handling
```

Package names are implementation details for the plan and may be refined during implementation tasks. They shall not add disease-specific classes or hardcoded graph-ID logic.

### 5.2 Graph loader and validator

`GraphLoader` shall:

- read the configured path to `fertility-knowledge-graph/fertility-knowledge-graph.json`;
- deserialize it into immutable graph model objects;
- validate JSON shape and required fields against the approved graph contract and schema version 2.0.0; graph content version 3.0.0 is represented independently of the schema version;
- validate node, edge and logical-group identifiers for uniqueness;
- validate edge endpoints;
- validate logical-group targets and members;
- preserve and structurally validate conditions, `conditionOutcomePolicy`, `targetDerivation`, and all edge evidence metadata from the loaded graph models rather than duplicating graph content in application definitions;
- validate embedded evidence objects against the graph schema, and verify that each structurally required `source_id` resolves in the source registry;
- report invalid JSON, schema/contract violations, duplicate identifiers, dangling references and unresolved required source identifiers as explicit graph or registry integrity failures; fail graph loading rather than substituting an empty or alternate graph;
- report unavailable source documents, inaccessible URLs/DOIs, and present-but-incomplete locators as evidence availability/traceability limitations, not structural graph failures;
- keep the loaded graph unchanged during runtime.

The existing `data/graph.schema.json` is the structural reference for the graph JSON. Its required evidence fields and source-ID enum are structural; optional source locators such as URL/DOI and local PDF availability are not prerequisites for loading. A source ID that is required by the schema but absent from `data/sources.json` is a distinct registry-reference integrity failure, not an unavailable-PDF condition. A locator field that is missing or empty where the schema requires it is structural failure; a present locator that does not identify a sufficiently precise passage is evidence-incomplete. Runtime implementation should use one consistent validation mechanism and avoid diverging rules between the JSON Schema and Java validation. No validation dependency is approved by this plan.

At startup, individually load and structurally validate the graph, the mapping catalog v3.0.0 (`clinical-input-to-graph-v2.json`), the Clinical Input Model vocabulary registry v1.3.0 (`clinical-input-value-vocabularies-v1.json`), the TASK-011 eligibility-policy snapshot v1.2.0, the investigation mapping catalog v2.1.0, the passage selection v1.1.0, and the TASK-012 traversal-propagation-policy v1 (`traversal-propagation-policy-v1.json`). Then run cross-artifact consistency validation before accepting evaluation requests. Verify exact condition-to-mapping resolution by (`edgeId`, `conditionField`), each mapping's graph condition, each categorical mapping's unique vocabulary definition by (`inputKey`, `valuePath`), selected value-type compatibility, `one_of` subset membership, unique mapping and vocabulary composite keys, per-edge evidence identity uniqueness (`source_id`, `document`, `year`, `source_version`, `locator`), and agreement among graph, schema, catalog, registry, policy and approved specification versions/structures. For traversal rules, verify unique upstream/downstream keys, edge existence, endpoint consistency, upstream `targetDerivation`, matching required outcome, `SATISFIED` for V1, and applicable TASK-011 policy entries. Missing, duplicate, dangling, ambiguous or incompatible configuration fails startup as a configuration inconsistency, not a clinical nonmatch. JSON Schema does not replace these cross-artifact checks.

The legacy mapping v1 resources remain unchanged for compatibility/history. TASK-035 has completed the approved runtime migration contract; traversal implementation must load the V2 mapping, V1 vocabulary, TASK-011 policy, and TASK-012 propagation policy together.

### 5.3 Knowledge graph model

The graph model shall retain:

- metadata and graph/schema versions;
- 54 node objects;
- 59 edge objects;
- 88 embedded evidence objects (85 on edges, 3 on logical groups);
- edge conditions;
- condition-to-edge outcome policies and explicit target-derivation declarations;
- logical groups;
- evidence objects;
- edge source/target direction;
- relationship type;
- graph-authored description.

The model shall not add graph clinical fields, execute prose thresholds or expose a mutable graph mutation API.

### 5.4 Clinical input and case model

The Java case model shall represent:

- one complete case evaluation request;
- partner one;
- partner two;
- couple-level context;
- clinical inputs;
- approved input-to-graph mappings;
- structured menstrual history with its clinician-recorded classification, original reported details, classification-specific provenance and timing;
- the Clinical Input Model vocabulary registry, whose recognized values are separate from graph condition qualifiers;
- all six information states;
- subject attribution;
- available provenance and timing context;
- current evaluation context and result data only for the lifetime of the request/response.

Partner one is the Female partner and partner two the Male partner (PCC-005). The mapping shall not infer findings, anatomy or primary-patient status from that role. Which partner a relationship applies to is stated by the eligibility policy, not by the mapping. It shall reject or report unsupported concepts instead of inventing mappings.

### 5.5 Condition evaluator

The condition evaluator shall use generic condition fields and operators. Approved `present` and `one_of` semantics shall be graph-driven:

- resolve condition mappings by (`edgeId`, `conditionField`), then use the selected `inputKey` and optional RFC 6901 JSON Pointer `valuePath`;
- for `present`, preserve the approved explicit-positive/explicit-negative/unknown/missing/not-assessed/not-applicable behavior and use identity condition-to-edge mapping only when `conditionOutcomePolicy` is absent;
- for value-based conditions, require a consistent `POSITIVE` input, resolve and type-check its selected value, and validate it against the Clinical Input Model vocabulary keyed by (`inputKey`, `valuePath`);
- evaluate `one_of` by comparing a recognized value to graph-authored qualifying values; recognized nonmatch is condition `NOT_SATISFIED`, unknown value or malformed type is `UNSUPPORTED`, and a `one_of` condition requires a complete explicit `conditionOutcomePolicy`;
- map condition outcomes to edge outcomes separately; malformed/incomplete policies fail closed and never use a default fallback;
- keep missing, unknown, negative, not-assessed, conflicting and known-inapplicable inputs distinct under approved state and scope semantics.

Graph prose thresholds and instructions shall remain descriptive. No numeric threshold or repeat rule shall be inferred from prose.

`E001`, `E052` and `E053` shall be evaluated generically from graph conditions and edge-scoped mappings; the implementation shall not hardcode edge IDs or field names as disease-rule switches. Unknown categorical strings remain preservable and report as unsupported, not rejected by an input enum.

### 5.6 Relationship and logical-group evaluation

The relationship evaluator shall:

- preserve edge direction and identity;
- evaluate relevant edges only when their source concept is available from a directly mapped input or an approved upstream evaluation;
- apply the approved mapping and subject applicability;
- evaluate the relationship description and type without universal patient semantics;
- produce the approved five-outcome result model while keeping evaluation status separate from the clinical outcome.

Emit a derived-concept result only from the complete `EdgeEvaluationResult` when the edge declares `targetDerivation`, the declared edge outcome matches, TASK-011 eligibility permits evaluation, and each contributing `InputEvaluationTrace` has `applicabilityDisposition: ELIGIBLE` with mapped status, resolved lookup and allowed subject attribution. For E001 require `ELIGIBLE_PERSON`, the appropriate evaluated partner, mapped `MENSTRUAL_PATTERN` input and same-partner attribution permitted by the approved policy. Preserve the original ClinicalInput, including `classificationProvenance` and its separate timing. The derived result is not a ClinicalInput, is not inserted into the input collection, is not an automatic traversal seed, and grants no downstream availability or E016 evaluation.

Traversal/reachability and downstream availability remain TASK-012 responsibilities; the evaluator does not attach traversal states or infer that a derived result is reachable.

The logical-group evaluator shall evaluate groups using generic group and edge-member references: `OR` with deterministic precedence, and `AT_LEAST` with groups as members (Section 19.3). It shall not derive a complete PCOS diagnosis or double-count E014 and E015.

### 5.7 Cycle-safe graph traversal

The approved graph 3.0.0 contains one directed cycle, `E006 -> E007 -> E011 -> E006`; traversal must therefore not assume a DAG. (Graph 2.2.0 had a second one through E012, which was removed.) `E071` enters `GNRH` but is not itself part of a directed cycle.

TASK-012 uses a separate versioned traversal-propagation-policy v1 artifact for intermediate availability. The policy uses `ESTABLISHES_INTERMEDIATE` for explicit permission and `UNRESOLVED` as the default-deny result for unlisted relationships. It does not infer permission from relationship labels or a satisfied edge outcome.

The initial explicit rule permits E001-derived `OVULATORY_DYSFUNCTION` to become available as the source for E016 only for the same evaluated partner. It does not satisfy E016 or establish PCOS. E016 retains independent TASK-011 eligibility and GES evaluation. E016 has no `targetDerivation`; PCOS must not become an intermediate traversal source from E016.

Startup validation requires unique `(upstreamEdgeId, downstreamEdgeId)` keys and verifies edge existence, derived-node endpoints, upstream `targetDerivation`, matching required outcome, `SATISFIED` as the V1 required outcome, and both applicable TASK-011 policy entries. A malformed or unresolved rule fails startup as a configuration inconsistency.

Use deterministic worklist seeds from approved direct mappings. Retain evaluated subject, directly mapped node ID, original input IDs and complete records, information states, provenance, empty initial edge/node paths, and `DIRECT_MAPPING` availability. Unmapped and out-of-contract inputs do not seed traversal.

Authorized intermediate work items are created only from a valid TASK-035 derived result, an explicit `ESTABLISHES_INTERMEDIATE` rule, a matching upstream outcome, consistent subject attribution, and an independently evaluable downstream edge. Preserve the upstream `EdgeEvaluationResult` and `DerivedConceptResult`.

Queue ordering is:

1. evaluated subject;
2. node ID;
3. sorted original input IDs;
4. ordered edge-ID path;
5. current outgoing edge ID.

Process outgoing edges in ascending edge-ID order. Preserve independent alternative paths as separate work items and never infer a deterministic order from unordered collection iteration.

The path identity is `(subject, ordered edge IDs, ordered node IDs, set of original input IDs)`. It provides traceability, not an evidence count. Process a concrete edge reached through the same original input and identical edge path once. Preserve distinct record IDs and their provenance, retain independent paths, and do not count shared or correlated paths as independent evidence. TASK-012 shall preserve this provenance for later TASK-014 use but shall not implement candidate support counts or aggregation.

Use path-local cycle detection. Maintain nodes visited on the current path. If an outgoing edge targets an already visited node, record a cycle-boundary event and do not enqueue it. Preserve independent paths and never use a global visited-node set or permit a cycle to create another conclusion.

For each assessment, retain a processing state distinct from the five graph-evaluation outcomes:

- **NOT_REACHED_OR_NOT_RELEVANT:** no patient-specific evaluation was attempted because the relationship was outside the relevant reachable subgraph. It is not Unsupported or unresolved.
- **RELEVANT_BUT_UNRESOLVED:** the relationship is relevant and reachable, but required mapping or semantics are not approved or cannot be resolved. It remains distinct from clinical outcomes. E016 must use this status when it cannot be independently evaluated under approved semantics.
- **EVALUATED:** processing completed under approved semantics and retains its clinical outcome and full provenance.

### 5.8 Candidate aggregation

The candidate aggregation service shall consume relationship outcomes and place candidates using the two approved main groups:

1. Graph-supported provisional candidates.
2. Candidates requiring clarification.

Contextual categories shall remain:

- Structural or unsupported;
- No current graph-supported support from evaluated findings;
- Not evaluable.

Candidates within groups shall remain tied. No probabilities, edge counts, weights or individual ranks shall be generated.

### 5.9 Investigation discovery and graph coverage

The discovery service shall reverse-look incoming `assesses` relationships from relevant unresolved targets. It shall require:

- approved graph meaning;
- target relevance;
- approved subject and applicability mapping;
- approved clinical-input mapping;
- approved evaluation state.

Every suggestion shall preserve applicability, performance, result availability and result information state separately. It shall not repeat an assessment automatically or execute graph prose timing/validity rules.

The coverage service shall enumerate subsets of investigation nodes and cover relevant unresolved targets. It shall:

- deduplicate investigation nodes;
- count distinct nodes;
- select smallest node-count combinations;
- mark equally small alternatives as tied;
- not claim cost, urgency or clinical optimality.

### 5.10 Explanation builder

The explanation builder shall assemble traceable candidate and investigation explanations. It shall retain:

- clinical input identifiers;
- subject attribution;
- information state;
- graph node and edge identifiers;
- relationship type and description;
- condition and logical-group outcomes;
- evidence metadata;
- missing, conflict and applicability limitations.

If source material cannot be opened or a present locator is incomplete, it shall preserve the embedded evidence metadata and record an evidence-incomplete/traceability limitation. A missing required evidence field or a required source ID that fails registry resolution is a separate structural/reference validation failure. Evidence access limitations shall not invalidate an otherwise structurally valid graph evaluation.

### 5.11 Report assembly

The report service shall consume the current case and complete assessment supplied explicitly by the frontend, then produce a view model or export response without looking up a case or assessment in server-side storage. No report format is implemented before the approved reporting specifications. The frontend may also produce an artifact directly from its retained assessment state if that is the approved export design; neither approach introduces backend persistence.

## 6. Deterministic reasoning execution sequence

```text
assessment request
  -> validate request structure and subject attribution
  -> preserve all original clinical inputs and their information states
  -> resolve approved input-to-graph mappings as initial concept context
  -> initialize deterministic worklist from direct-mapping seeds
  -> select relevant outgoing relationships reachable from current context
  -> evaluate conditions and relationships under approved semantics
  -> add eligible intermediate concepts only when approved semantics establish them
  -> record each evaluated edge, input provenance, and distinct graph path
  -> stop path propagation at detected cycles; do not generate self-support
  -> evaluate logical groups from their member outcomes
  -> aggregate candidate presentation categories without counting paths
  -> discover relevant investigations from unresolved targets
  -> separate applicability, performance, availability and result state
  -> enumerate graph coverage combinations
  -> build explanations and evidence limitations
  -> return the complete assessment response; retain no server-side case state
```

Pseudocode:

```text
evaluate(case, graph):
    context = validateAndPreserveCompleteCase(case)
    traversalPolicy = loadAndValidateTraversalPropagationPolicy(graph)
    mappedSeeds = resolveApprovedDirectMappings(context.inputs)
    worklist = deterministicQueue(mappedSeeds)
    evaluated = {}
    unresolved = {}
    paths = {}

    while worklist has entries:
        current = worklist.removeNext()
        for edge in relevantOutgoingEdges(current.concept, context, graph):
            if this exact (edge, input provenance, path) was already processed:
                continue

            if requiredMappingOrSemanticsAreUnresolved(edge, current, context):
                recordRelevantUnsupportedEdge(unresolved, edge, current.provenance)
                continue

            outcome = evaluateUnderApprovedSemantics(edge, current, context)
            recordEdgeOutcome(evaluated, edge, outcome, current.provenance)
            recordDistinctPath(paths, edge, outcome, current.provenance)

            if traversalPolicy.establishesIntermediate(edge, outcome, current.subject):
                if current.path already contains edge.target:
                    recordCycleBoundary(edge, current.path)
                    continue
                worklist.add(targetWithExtendedProvenance(edge, current))

    markAllOtherEdgesNotReachedOrNotRelevant(evaluated, unresolved, graph)
    groupResults = evaluateLogicalGroupsFromMemberResults(graph.logicalGroups, evaluated)
    candidates = aggregateCandidatesWithoutPathCounts(graph, evaluated, groupResults)
    investigations = discoverRelevantInvestigations(context, graph, evaluated)
    coverage = enumerateGraphCoverage(investigations, context.relevantUnresolvedTargets)
    return buildCompleteAssessment(context, candidates, investigations, coverage,
                                   evaluated, unresolved, paths)
```

The pseudocode describes a deterministic execution shape, not an approved clinical relationship rule. Each exact `(edge, input provenance, path)` state is processed at most once, and a path may not revisit a node; because the graph is finite and paths are simple, the worklist terminates even when the graph contains cycles. The implementation must not infer that every satisfied edge makes its target concept available: propagation occurs only where the approved relationship semantics authorize it. A graph edge with a source that is not directly mapped may still be evaluated after that source concept is established by an approved upstream path. A missing direct mapping for such an intermediate concept is not, on its own, grounds to mark the edge unsupported.

An edge outside the assessment's relevant reachable subgraph remains Not reached / not relevant; it is not assigned the clinical outcome Unsupported or unresolved. Unsupported / unresolved applies only to a relevant edge whose needed mapping or semantics cannot be established. Successfully evaluated edges retain their approved outcome and complete provenance. Every original input remains available in the returned trace, even if unmapped or not used by an evaluated path. Separate paths remain inspectable, while shared inputs and correlated paths never become independent support counts or ranking weights.

## 7. Graph data and source strategy

### 7.1 Runtime graph

The authoritative runtime file shall remain:

`fertility-knowledge-graph/fertility-knowledge-graph.json`

For local development, configure a graph file path (for example `app.graph.path`, with an environment-variable override such as `INFERTILITY_DEBUGGER_GRAPH_PATH`). Its documented default shall be `../fertility-knowledge-graph/fertility-knowledge-graph.json`, resolved relative to the backend process working directory used by the documented Maven Wrapper command. An explicit configuration override may point to the same approved authoritative file in another local checkout. If the configured file is missing, unreadable, invalid, or fails structural validation, startup shall fail clearly and name the configured location and validation category. The loader shall not silently load an empty graph, a stale graph, or an alternate file.

The approved graph content version `3.0.0` and schema version `2.0.0` are independently preserved in the existing metadata fields. The snapshot check shall verify 54 nodes, 59 edges, two logical groups, 88 embedded evidence records, E001's structured condition/outcome/derivation declarations, the 22 edges with conditions, LG001's OR membership and LG006's `AT_LEAST` 2 membership. The V1 mapping catalog/schema remain unchanged; the new mapping v2 resources are not runtime-compatible until the separately authorized TASK-035 migration. A future graph change requires explicit approval and an updated expected snapshot; the current counts are not permission to prune, mutate, or silently substitute graph content.

For future packaging, supply the same authoritative graph as one verified build artifact derived from the repository file (or include that exact file as a single packaged resource). Do not maintain a separately edited graph copy in Java resources or frontend assets. Packaging verification shall compare the packaged bytes or approved content digest and graph/schema versions with the authoritative source. If the graph cannot be verified as the approved snapshot, packaging or startup must fail rather than fall back to another graph.

### 7.2 Evidence sources and review-session access

The project contains eleven source PDFs in `fertility-knowledge-graph/data/source-documents/` and a registry in `fertility-knowledge-graph/data/sources.json`.

Version 1 shall use:

- the authoritative JSON graph for operational reasoning;
- embedded graph evidence metadata for source identifiers, document names, locators and summaries;
- `sources.json` as the registry for required evidence source-identifier resolution and source availability metadata;
- no runtime PDF parsing, OCR, indexing, RAG or vector database;
- no runtime LLM or external medical-knowledge service.

The graph's embedded evidence `source_id` values are required by the graph schema and must resolve to entries in `data/sources.json`. An unresolved required identifier is reported as a graph/source-registry reference integrity failure, distinct from source-material availability. The registry's local availability records and optional PDF files do not determine whether an otherwise structurally valid graph can be loaded.

The review session shall allow the reviewer to open the cited sources for the three selected graph edges. For each cited edge, present its edge ID and embedded evidence metadata, including source ID, document/version, year, locator, passage summary, status, and recorded URL/DOI. Resolve the source ID against `sources.json` to display bibliographic metadata and the registry's recorded external URL; do not replace or paraphrase the edge-specific locator.

Open the recorded external URL first. If it cannot be opened, preserve the citation and clearly report that the source was unavailable; do not claim the source or passage was inspected. An optional local PDF fallback may be offered only when the registered file is confirmed available and applicable access/redistribution rights permit its use. Local path resolution shall be configuration-based and verified; no file location or source link shall be invented. The PDF is for reviewer access only, not runtime medical reasoning.

No PDF redistribution or bundling right is inferred. Do not include PDFs in the hand-in unless distribution rights are explicitly confirmed. Source-opening failures and absent PDF fallback do not invalidate graph or source-registry integrity.

PDF inspection is not part of the first implementation milestone and shall not become a runtime dependency. The loader verifies evidence-object structure and source-identifier resolution, not that every source document can be opened.

## 8. Angular frontend architecture

The frontend shall be an Angular application created in the existing `infertility-debugger-frontend/` directory. Angular version shall align with the approved Constitution's Angular 22 technology decision.

### Major components and services

- `CaseShellComponent`: owns the current case selection and assessment state in Angular.
- `PartnerInputComponent`: manages the Female partner and Male partner sections, mapped to the backend's partner one and partner two.
- `CoupleInputComponent`: manages couple-level context.
- `ClinicalSearchComponent`: searches only an approved input catalog; it shall not expose raw graph nodes.
- `ClinicalInputComponent`: captures categorical, numeric, laboratory, investigation and provenance values.
- `AssessmentSubmitComponent`: validates and submits the current case.
- `DifferentialResultsComponent`: renders Groups 1 and 2 and contextual categories.
- `EvidenceTraceComponent`: displays graph node, edge, condition, logical-group and source details.
- `InvestigationSuggestionsComponent`: presents investigations by status (Next-Step Prioritization Section 3.1, as amended).
- `GraphCoverageComponent`: renders tied graph-defined coverage alternatives.
- `ReportViewComponent`: displays or downloads an approved report format.
- `AssessmentApiService`: calls the backend.
- `CaseStateService`: maintains current case and assessment state.
- `ClinicalInputCatalogService`: loads or retains the approved frontend input catalog.

The frontend shall:

- preserve clinical information states;
- retain the complete current case and partner/couple attribution in application state;
- preserve original lab values and units;
- display explicit unknown/missing/not-assessed/not-applicable states;
- show provisional, out-of-depth and evidence-incomplete limitations;
- submit the complete current case to the backend for evaluation and retain the complete returned assessment in application state;
- call the evaluation operation again with the updated complete case after relevant changes;
- avoid duplicate local medical reasoning.

**User experience (added 2026-12-25).** The accepted [UX amendment](specifications/04-frontend/clinical-input-forms-amendment.md), merged into the frontend specification, governs entry, record cards, wording and visibility. It changes no architecture, request, response or backend module. TASK-052 to TASK-057 implement it in this order, before TASK-050 and TASK-051:

- Case Information, record cards and their actions stay in the components that manage partner and couple input.
- Fixed wording stays in one place, separate from the components that show it.
- Technical content, such as identifiers, original descriptions, conditions and evidence, is shown only in "Reference details". `EvidenceTraceComponent` provides it.
- What is shown or left out follows only from returned lists, codes and recorded fields. The frontend evaluates nothing.
- An automated inventory of every stored response detects a record, finding, answer, open question or limitation that is no longer visible.
- The form sets information states only as the specification states. The assessment of the same information stays the same.

## 9. REST API design

The V1 API shall remain local and stateless. Approved project requirements require case entry/loading, reassessment after changes, and saved vignette outputs; they do not require server-side case history, assessment retrieval, or persistent case repositories. Therefore Angular owns the current case and latest assessment, and Java evaluates each complete subject-attributed case request independently.

The API contract in this plan is:

| Method | Endpoint | Responsibility |
|---|---|---|
| `POST` | `/api/assessments/evaluate` | Accept the complete current case, validate and evaluate it, and return the complete assessment response. |
| `POST` | `/api/reports/export` (only if backend report generation is selected) | Accept the current case and complete assessment data explicitly and return an approved report/export artifact without server-side lookup. |

No backend-generated case or assessment IDs, case/assessment repository, or GET endpoint requiring server-side state is part of V1. Reassessment repeats the evaluation request with the entire updated case. Angular retains the current case and latest response in application state; it may keep local UI references for selected vignette/session state, but those do not establish server storage or retrieval semantics.

The complete evaluation response shall include the provisional candidate groups and contextual categories, relevant investigations, graph coverage, explanations, graph/evidence traceability, evaluated-edge/path coverage, and limitations. A report/export operation must receive the current case and assessment contents in its request (or the frontend may render/export from its retained state); no assessment ID lookup is used. Detailed request/response field definitions and report formats remain for the focused API and reporting specifications before integration. This plan specifies the lifecycle, not endpoints or DTO implementation.

### DTO responsibilities

Request and response DTOs shall be explicit and separate from graph domain objects.

- evaluation request: complete case context, two partner slots, couple-level context and all current clinical inputs;
- clinical input DTO: mapping or approved catalog key, value, state, subject and provenance;
- laboratory DTO: original value, unit, reference range, collection/cycle context;
- assessment response: candidate groups, intermediate evaluations, investigated/reachable edge status, distinct graph paths and input provenance, investigations, graph coverage, explanations and limitations;
- evidence DTO: source ID, document, year, version, locator, summary, status and URL/DOI.

The API shall:

- validate structurally invalid requests;
- preserve missing and unknown values instead of filling defaults;
- return field-level validation details;
- return relevant unsupported semantic states explicitly and distinguish them from edges not reached or not relevant;
- never include stack traces or internal clinical inference logs;
- use CORS only for the approved local frontend origin.

## 10. Persistence and storage

Version 1 shall use stateless backend assessment evaluation and avoid a database, backend case/assessment repository, server-side case history, and hosted storage.

Static data:

- `fertility-knowledge-graph.json` remains the read-only runtime graph;
- `sources.json` is optional static source registry data;
- PDF files remain external optional source assets.

Clinical data:

- remains in Angular's current application state and is sent to the backend only in the evaluation request (or an explicitly requested export request);
- is processed for the request and is not retained in a backend repository or session store;
- shall not be written to logs or transmitted to external services;
- remains on the frontend only as long as that application state is retained; reload/restart persistence is not part of V1.

Assessment results:

- are returned in full and retained beside the current case in Angular application state;
- are replaced by the latest response after reassessment; historical assessment snapshots are not stored by the backend.

Reports:

- shall be generated on demand from the current case and assessment data, either by the frontend or by a stateless backend request carrying those data;
- shall not require assessment ID lookup or backend persistence;
- detailed report and export format remain deferred to the approved reporting specifications.

The following persistence decisions require approval:

- any future local case retention across sessions;
- any future retained assessment history;
- report file storage beyond the current user-initiated export;
- source-PDF bundling rights and distribution.

## 11. Testing and verification

### Graph tests

- parse the current JSON;
- validate all required top-level, metadata, node, edge, condition, logical-group and evidence structures against the current schema;
- verify graph content version `3.0.0` and schema version `2.0.0`;
- verify 54 nodes, 59 edges, two logical groups and 88 embedded evidence records;
- verify unique node, edge and logical-group IDs;
- verify all edge endpoints, logical-group targets, member types and referenced members;
- verify E001 retains its `one_of`, complete `conditionOutcomePolicy`, explicit `targetDerivation`, and embedded SRC-003 evidence; verify E052 and E053 each retain the expected `field` and `present` operator;
- validate mapping catalog v3.0.0 and its schema independently from the preserved v1 resources; verify all approved direct and unmapped TASK-010 entries remain in the v2 catalog, except for the owner-approved changes recorded under TASK-036;
- validate the Clinical Input Model vocabulary registry/schema v1.3.0 and cross-artifact condition mappings, recognized-vocabulary subset, composite-key uniqueness, per-edge evidence identity uniqueness, and graph/catalog/registry/policy/specification version consistency;
- verify LG001 retains `OR` and references E014/E015, and LG006 retains `AT_LEAST` 2 with LG001, E016 and E017;
- verify every required evidence `source_id` resolves in the 11-entry source registry;
- preserve graph descriptions, edge types/direction, conditions, logical-group structure and every evidence field;
- verify that missing/unavailable source PDFs or inaccessible URLs/DOIs do not fail graph loading;
- verify missing required evidence fields and unresolved source IDs are reported as structural/reference errors, separately from evidence-incomplete availability;
- verify complete expected graph snapshot;
- test no graph mutation or pruning.

### Clinical input tests

- positive, negative, unknown, missing, not assessed and not applicable states;
- partner one, partner two and couple attribution;
- numeric values with original units and reference ranges;
- missing units/ranges;
- unmapped inputs;
- conflicting and repeated inputs.

### Reasoning tests

- all nine relationship types use approved eligibility only;
- condition `present` for E052/E053 through generic field evaluation;
- unsupported condition and unmapped fields;
- LG001 `OR` precedence; `AT_LEAST`, nested groups and the age rule (Section 19.6);
- cycle-safe graph propagation;
- candidate group aggregation;
- tied candidates;
- missing and negative findings;
- relevant unsupported graph structures and unreached/not-relevant edges as distinct states;
- deterministic worklist traversal, intermediate concept propagation only under approved semantics, preservation of independent paths, deduplication of shared-input support, and termination on the actual graph cycle;
- evidence traceability.

### Investigation tests

- reverse lookup for the thirteen `assesses` edges;
- subject applicability;
- relevance rules and the statuses of Next-Step Prioritization Section 3.1;
- already assessed, unavailable report and unknown result combinations;
- no automatic repeat;
- graph prose remains non-executable;
- one investigation with many targets;
- graph coverage combinations and tied alternatives;
- no minimum-clinically-necessary claim.

### API and frontend tests

- complete evaluation-request validation and response contract;
- reassessment by resubmitting the updated complete case;
- absence of backend case/assessment retrieval and persistence;
- Angular state preservation;
- local-browser integration;
- evidence display;
- out-of-depth and evidence-incomplete presentation;
- report/export behavior from frontend-retained case and assessment data once formats are approved.

Deterministic unit and JSON fixture tests shall verify exact result states and graph/evidence identifiers. Vignette tests shall be expected-state and traceability tests, not clinical-accuracy claims.

## 12. Build, startup and packaging

The existing Maven Wrapper shall start the backend from `infertility-debugger-backend/`:

```text
cd infertility-debugger-backend
./mvnw spring-boot:run
```

After Angular implementation, the frontend shall be initialized with tooling under `infertility-debugger-frontend/` and receive a documented package script. A single local start command may be implemented by an approved build task or root script later. No root startup script shall be created during planning.

Version-one verification shall include:

- backend Maven tests;
- Angular unit tests and integration tests;
- frontend build;
- backend package;
- graph fixture validation;
- clean-start local smoke test;
- seven-vignette execution and app-independent outputs.

The local graph-path default is relative to that documented backend working directory. `app.graph.path` shall be externally configurable (with an environment-variable override), and a missing/invalid configured graph shall produce an explicit startup failure. Packaged execution shall include only a verified copy of the authoritative graph, with build-time content/version verification and no divergent maintained graph copy.

The final packaging design remains contingent on report/export decisions and source-PDF rights.

### 12.1 Windows desktop package (approved and completed 2026-12-24, TASK-039)

`infertility-debugger-desktop/` packages the unchanged application for Windows with Electron, electron-builder (NSIS) and a bundled Java 21 runtime. Requirements are in the [desktop package specification](specifications/06-quality-and-delivery/windows-desktop-package.md), and the design is in the [packaging proposal](windows-packaging-proposal.md). Two additions touch existing parts, and neither affects a start from source:

- **Frontend:** a `desktop` build configuration with its own entry file, `src/main.desktop.ts`, which makes the API address relative.
- **Backend:** `ManagedDesktopMode`, active only with the argument `--app.desktop.managed=true`.

## 13. Security, privacy and clinical data handling

The application is local decision support and shall not add authentication or user accounts without an approved requirement.

The backend shall:

- avoid logging clinical values or free-text input content;
- avoid external HTTP calls for medical reasoning;
- use local CORS only for the approved frontend origin (the desktop package does not widen it; its page never calls the backend directly);
- validate payloads and fail safely on unknown mappings;
- process case data only for the current request and do not retain it in a backend case/assessment store;
- avoid exposing source or graph internals beyond the approved result DTO.

Reports may contain sensitive clinical case information. Exported files shall remain local and shall preserve the provisional/non-diagnostic label. Encryption, access control and retention belong to a separately approved security specification.

The UI shall clearly state that it supports rather than replaces doctor judgment.

## 14. APIs and modules interaction

The main backend interface is:

```text
AssessmentController
-> AssessmentService
  -> GraphLoader/GraphValidator
  -> MappingRegistry
  -> Subject-attributed case model
  -> ConditionEvaluator
  -> RelationshipEvaluator
  -> LogicalGroupEvaluator
  -> CandidateAggregationService
  -> InvestigationDiscoveryService
  -> GraphCoverageService
  -> ExplanationBuilder
  -> optional stateless ReportService
```

The graph loader supplies read-only graph data to reasoning components. Mapping and evaluation services consume the same clinical state; they shall not mutate case data or graph data.

## 15. Source control and implementation boundaries

No implementation change shall:

- modify the JSON graph or source PDFs;
- add medical rules outside the graph;
- add arbitrary rankings or probabilities;
- add a database or hosted service;
- add runtime text mining or ML;
- create a task breakdown or write source code in this planning stage.

## 16. Unresolved decisions and implementation blockers

### 16.1 Approved decisions

- Java 21 and Spring Boot backend.
- Angular frontend.
- Complete 54-node, 59-edge graph with two logical groups and 88 embedded evidence records. The assignment asks for at most 50 typed edges; the graph does **not** meet that limit. This is an approved deviation (Constitution Article II.3, graph decision D-034).
- No graph modification or pruning by the application. The graph changes only by an approved graph decision, the last being D-034.
- Generic graph reasoning under approved semantics: `present` and `one_of` conditions, the E001 condition-outcome/target-derivation declarations, LG001 `OR` behavior, and LG006 `AT_LEAST` with its age rule. Other schema-permitted condition/group constructs remain unsupported unless separately specified and approved.
- Two-group differential with contextual categories.
- Parallel or equally positioned version-one investigation suggestions.
- No probability, ranking score or automatic repeat testing.
- No database, backend case/assessment repository, server-side history, or hosted service for version 1.

### 16.2 Architecture choices proposed by this plan

- reuse `infertility-debugger-backend/`;
- create Angular in existing `infertility-debugger-frontend/`;
- use Spring REST and JSON;
- use stateless evaluation requests containing the complete subject-attributed case;
- keep the current case and latest assessment in Angular application state, without server-side case or assessment storage;
- load the authoritative graph from a configurable path, with a repository-relative local default and verified packaging;
- use no runtime PDF retrieval subsystem.

These choices require approval of this Stage 3 plan but do not add clinical decisions.

### 16.3 Items requiring explicit approval

- approved clinical-input-to-graph catalog mappings;
- E052/E053 field mappings;
- patient-specific relationship eligibility;
- investigation-to-target and subject mappings;
- investigation result interpretation mappings;
- export format;
- PDF fallback access and any source-PDF redistribution or bundling rights.

### 16.4 Deferred items

- detailed UI layout;
- final Angular dependency versions within the approved stack;
- any future persistence decision (not part of V1);
- future structured graph applicability/timing/validity fields;
- future ranking method or individual ordering;
- future clinical sequencing/cost framework;
- one consolidated frontend workflow, input/search, and assessment-results specification before those frontend features are implemented;
- a focused REST API contract before backend/frontend integration, unless this plan is expanded and approved as the sufficiently detailed contract.

No separate generic backend-functional-requirements or frontend-architecture specification is planned. The plan owns overall architecture and backend module boundaries; existing approved requirements and focused behavior specifications define the necessary responsibilities. One consolidated frontend workflow/input/results specification shall replace the three separate frontend specifications and be approved before its corresponding UI implementation. A focused REST API contract remains required before backend/frontend integration.

### 16.5 Implementation blockers

The first graph-loader milestone is not blocked by the unresolved clinical mappings.
It is also not blocked by the consolidated frontend workflow/input/results specification or the later API integration contract.

The following implementation tasks are blocked until mappings are approved:

- clinical input matching;
- E052/E053 condition evaluation against cases;
- patient-specific relationship eligibility;
- candidate aggregation for real cases;
- investigation discovery and applicability;
- investigation result interpretation;
- report content tied to final result data.

## 17. Implementation sequence

The implementation sequence shall be incremental and verifiable:

1. **Load and validate the existing authoritative JSON knowledge graph in Java.**
   - load the exact authoritative file through the configurable path;
   - validate graph structure, identifiers, endpoints, logical-group references, conditions, evidence objects and source-registry references;
   - verify the approved snapshot counts and key structures detailed in Section 18;
   - fail clearly on structural/reference errors without requiring source PDFs to be available.

2. Add graph snapshot and structural integrity tests.

3. Implement immutable case and clinical-input state models.

4. Implement subject and six-state clinical input validation.

5. Implement a mapping registry only after approved mappings exist.

6. Implement condition and relationship evaluation under approved GES semantics; schema permission alone does not establish support. TASK-035 requires separate authorization before implementing the V2 categorical evaluator, cross-artifact validator, or derived-result emission.

7. Implement generic LG001/OR evaluation. (`AT_LEAST` follows in Section 19.7.)

8. Implement candidate aggregation and two-group presentation.

9. Implement investigation discovery and graph coverage.

10. Implement explanation assembly and evidence traceability.

11. Establish/approve the focused REST API contract (or expand and approve this plan as that contract), then add a stateless evaluation endpoint and explicit request/response DTOs.

12. Initialize Angular in `infertility-debugger-frontend/`.

13. Implement case entry and approved search/input controls (TASK-023), then the assessment results interface (TASK-024).

14. Integrate frontend with the approved stateless assessment API (TASK-025). The consolidated frontend workflow/input/results specification must be approved before implementing its user-facing workflows, but does not block the earlier graph-loader milestone.

15. Add report view and approved export behavior.

16. Run vignette fixtures and saved-output verification.

17. Add clean-start, build and hand-in documentation.

No later milestone shall be started until the required dependencies and mappings are approved.

## 18. Milestone 1 detail

> **Historical.** Versions, counts, edge numbers and statuses in this section belong to earlier graphs. Section 19 governs graph 3.0.0.

The first coding milestone is:

**Load and validate the existing authoritative JSON knowledge graph in Java.**

Acceptance for this milestone:

> The original TASK-007 completion evidence below records validation of graph/schema version 1.0.0 before the separately approved V2 E001 artifact change. It is retained as historical evidence; V2 evaluator, catalog migration, vocabulary loading, and cross-artifact checks are pending TASK-035 and separate implementation authorization.

- the exact configured authoritative file `fertility-knowledge-graph/fertility-knowledge-graph.json` is loaded; the local default, explicit override, and missing/invalid-file failure are verified;
- metadata preserves graph version `1.0.0` and schema version `1.0.0`;
- the approved snapshot contains exactly 52 nodes, 57 edges, one logical group and 76 embedded evidence records (75 edge-level and one group-level);
- node, edge and logical-group IDs are unique;
- every edge source and target resolves to a node;
- every logical-group target and member reference resolves to the correct graph collection and reference type;
- E052 and E053 preserve their `field` and `present` condition structures;
- LG001 preserves its `OR` operator and E014/E015 edge membership;
- every required evidence field is structurally validated against the graph schema, every evidence object is preserved, and all required `source_id` values resolve in the 11-entry source registry;
- graph metadata, node descriptions, relationship types and direction, conditions, logical groups, and all embedded evidence metadata remain unchanged in the loaded model;
- invalid JSON, schema/required-structure violations, duplicate IDs, dangling endpoints/references, and required source IDs missing from the registry are reported explicitly and block successful graph loading;
- missing PDFs, inaccessible URLs/DOIs, and present but incomplete locators are reported as evidence-incomplete/source-unavailable limitations and do not by themselves block loading or patient-specific evaluation;
- no graph node, edge, relationship, condition, logical-group member or evidence record is added, removed, rewritten or pruned, and no disease-specific rules are introduced.

The 69 evidence records are embedded graph objects; they are not 69 locally required PDF files. The loader milestone validates their structure and source identity, not source-document access or independent verification of medical claims.

TASK-015 uses `app-specification/investigation-target-mappings-v1.json` and its JSON Schema. Validate its envelope, exact edge set, statuses, uniqueness, graph version, edge endpoints, source references, and consistency with TASK-011 before use. Patient-specific discovery requires all discovery-side authorization gates, established actual applicability, satisfied conditions, and no conflicting TASK-011 restriction. E021 is blocked until an approved machine-readable explicit suspicion representation exists; E032/E033 are blocked while unresolved in TASK-011. All 14 result interpretations remain blocked and discovery produces no target outcomes.

The optional `investigationLifecycle` on ClinicalInput has optional `applicability`, `performance`, `resultAvailability`, and `performedAt` fields. Omission means no assertion; `UNKNOWN` means explicitly assessed but unknown; `KNOWN_NOT_APPLICABLE` means established inapplicability. NOT_PERFORMED rejects AVAILABLE, REPORT_UNAVAILABLE, and UNKNOWN availability; it permits NO_RESULT_RECORD or omitted availability. PERFORMED permits AVAILABLE, NO_RESULT_RECORD, REPORT_UNAVAILABLE, or UNKNOWN. REPORT_UNAVAILABLE requires PERFORMED and means an existing report cannot be accessed. NO_RESULT_RECORD means no result record is in the submitted case and does not imply non-performance. AVAILABLE requires an associated result record. KNOWN_NOT_APPLICABLE rejects PERFORMED, AVAILABLE, and REPORT_UNAVAILABLE. Investigation ClinicalInput.state NOT_APPLICABLE requires KNOWN_NOT_APPLICABLE; that lifecycle state carries no result record or positive/negative/unknown result state. All contradictory or unlisted combinations fail validation. Preserve original values, units, precision, ranges, methodology and provenance. `performedAt` is performance time; reuse matching existing timestamps and do not duplicate source-record recording time. No INCONCLUSIVE clinical state.

The discovery/coverage service planned in Section 5.9 is not authorized by this amendment for implementation. Its later implementation must preserve the statuses, coverage rules and limitations in Next-Step Prioritization. The amendment of 2026-12-24 replaced the original three coverage classes with six statuses; implementing it needs a separate authorization. No automatic repeat suggestions.

This amendment is accepted by the Project Owner; the base specification approval history is retained.

## 19. Amendment of 2026-12-26: graph 3.0.0

### 19.1 Basis and state

Governing documents: graph decision D-034, the [amendment record](specifications/02-reasoning-engine/reference-range-and-next-step-amendment.md), and the specifications it names in Section 7. This section says how to build them. It adds no clinical rule. It was written before the implementation, and TASK-058 to TASK-068 carried it out.

The code requires exactly the approved versions. The middle column shows the versions before the change.

| Artifact | Before | Approved and current |
|---|---|---|
| Knowledge graph (schema 2.0.0 unchanged) | 2.2.0 | 3.0.0 |
| Eligibility policy | 1.1.0 | 1.2.0 |
| Clinical input mapping catalog | 2.2.0 | 3.0.0 |
| Value vocabulary | 1.2.0 | 1.3.0 |
| Investigation mapping catalog | 1.2.0 | 2.0.0; since the follow-up to TASK-064: 2.1.0 |
| Passage selection | 1.0.0 | 1.1.0 |
| Traversal propagation policy | 1.1.0 | 1.1.0 |

### 19.2 Graph structure

| Item | 2.2.0 | 3.0.0 |
|---|---|---|
| Nodes / edges | 52 / 57 | 54 / 59 |
| Logical groups | LG001 | LG001, LG006 |
| Evidence records | 76 | 88 |
| Edges with conditions | 14 | 22 |

- **Removed without replacement:** E009, E012, E024, E033, E050, E051.
- **Corrected:** E010 has a new type. E068, E069, E060, E061 and E071 replace E026, E021, E027, E028 and E034.
- **Added:** E058, E062 to E067, E070.
- The derived concepts and their propagation (E001 to E016, E022 to E015) are unchanged.

### 19.3 Backend changes by module

| Module | Change | Rule |
|---|---|---|
| `graph` | Expected versions and counts; `AT_LEAST` groups with `requiredCount` and groups as members in the model; reject a member cycle, a missing member and an impossible count | Graph Evaluation Semantics 7.2 |
| `graph.CrossArtifactValidator` | New versions; policy descriptions, conditions and evidence equal the graph; `groupAgeRules` name existing groups, and members of that group only | Eligibility policy |
| `reasoning.RelationshipEligibilityPolicy` | Read `contributionLimit` and `groupAgeRules` | DR-042, GES-054 |
| `reasoning.ConditionEvaluator` | Use a range comparison only if no classification is recorded; `inconclusiveValues` stay Indeterminate; conditions on `assesses` edges | RRC-007, RRC-012; amendment 2.2, 5.1 |
| New: range comparison | Exact decimal comparison with the entered range only; result returned beside the record, never written into it | RRC-001 to RRC-012 |
| `reasoning.LogicalGroupEvaluator` | `AT_LEAST`, nested groups, members that were not reached, age rule | CCR-001 to CCR-008, GES-054 |
| `reasoning.CandidateAggregator` | Members of a counted group support only through the group; `CONSIDERATION_ONLY` leads to Group 2; results that do not fit | DR-039 to DR-042 |
| `investigation` | Relevance rules, related results with `answers`, `withheldWhen`, `missingFeatureOfGroup`, new status table; coverage from Outstanding only | NSR-001 to NSR-010, NSP-030 to NSP-039 |
| `application` | Missing classifications, work-up without a record, guideline notes G1 to G4, derived cause notice with "can only be considered" | MCR-001 to MCR-006; amendment 6 |
| `api` | Required age, `reportedValue`, new response parts and statuses | API-071 to API-077, contract Section 16 |

No class, method or branch may name an edge, a group, a disease or a vignette. Whatever differs between causes is read from the artifacts.

**PCOS and age.** The case keeps the age as an input of partner one. The group evaluator receives the usable age of the evaluated partner and the rule from the policy:

1. From `adultMinimumAge` (18 years) it counts LG001, E016 and E017 and needs two.
2. Below, it counts LG001 and E016 and needs both. E017, and with it ultrasound and AMH, does not count and is returned in `notCounted`.
3. Without a usable age the group is at most Indeterminate.

The age of 18 is a project convention. It exists only as policy data, is never a constant in the code, and is never shown as a statement of a source.

**TSH.** E064 is evaluated like every relationship. The policy marks it `CONSIDERATION_ONLY`, so thyroid dysfunction is at most to consider.

**Withheld.** `WITHHELD` is a status of one question, not of the whole investigation. It is not a suggestion, not Performed and not Not applicable, and it returns its reason and source.

### 19.4 Input and API

- **Age of partner one:** exactly one usable age is required. The API answers `400` with `AGE_REQUIRED` or `AGE_NOT_UNIQUE` (API-077). The age of partner two is optional and never used for partner one.
- **Two new investigations** (17-hydroxyprogesterone; FSH and LH measurement), and classifications for TSH, tubal patency, semen analysis and uterine findings, plus Irregular for periods.
- **Every evaluation starts from the complete case.** No earlier result is an input. Correcting or removing a record therefore removes everything that depended on it, without extra code for undoing.
- The request and response change is breaking. Backend, frontend, stored responses and desktop package change together. The API keeps one operation and no version.

### 19.5 Frontend

- Required age of the Female partner with W15; no request without it; the record can be edited, not removed or duplicated (FWF-092, FCI-130).
- New classification choices, nothing preselected; missing classifications (M33) lead to the record.
- Range comparison beside the value and apart from the doctor's classification, which is never changed.
- "To consider" and "supported" as returned; PCOS criteria named with M37 or M38; statuses with M31 and M32.
- All decisions come from the response. The frontend counts no features, compares no range and applies no age rule.

### 19.6 Tests

- Every changed count and version in the snapshot and cross-artifact tests. A wrong version, age rule or marker prevents startup.
- Range comparison: all 18 rows of the amendment record, Section 8.3.
- `AT_LEAST`: all combinations of present, open, absent and cannot-count members, for LG006 and for a synthetic group with another target.
- Age: 17, 17.9, 18, 24, missing, Unknown, text, 0, another unit, an age of partner two only, and two records. Each with androgen excess plus ovulatory dysfunction, androgen excess plus polycystic ovaries, and one feature.
- `CONSIDERATION_ONLY` with a synthetic relationship; `WITHHELD` beside an Outstanding question of the same investigation.
- Investigation status: an independently written table for all combinations of records (it replaces the present one where the rules changed).
- Change and removal: each scenario of the Stage 1 proposal, Section 5.4 and its result table, compared with a fresh evaluation of the changed case.
- The seven vignettes against Section 44.4 of the frontend specification. **That table was worked out by hand.** A difference is examined and reported; neither the table nor the code is adjusted silently.
- Existing tests are updated to the approved behavior, not weakened. Test requests without an age of partner one get one; the source data of the vignettes stay unchanged.

### 19.7 Order of work

1. Artifact loading: versions, counts, new properties and cross-checks. The backend starts again.
2. Conditions, vocabulary and range comparison.
3. Counted groups, age rule and ranking, including `CONSIDERATION_ONLY`.
4. Relevance, status and `WITHHELD`.
5. Explanation, API with the required age, and stored responses.
6. Frontend input, then results.
7. Vignettes, scenarios, reports, README and desktop package.

Steps 1 to 4 build on each other. Between step 1 and step 5 the application is not released, because results would mix old and new rules. This order is a proposal for the later task breakdown.

### 19.8 Risks

| Risk | Measure |
|---|---|
| Old rules applied to the new graph | One release for all parts; the version checks stay strict |
| The policy copy of graph text drifts from the graph | Automatic comparison at startup (19.3) |
| Hand-worked expectations contain an error | Report each difference to the Project Owner |
| "To consider" is read as a diagnosis | Fixed texts, review of the wording by a doctor before release |

### 19.9 Limitations that remain

- 59 edges against the assignment's maximum of 50.
- 18 years for the PCOS criteria is a convention. Maturity and the age at the first period are not considered, and an implausible age is not detected.
- Hirsutism without raised testosterone does not lead to 17-hydroxyprogesterone, and its result leads to no finding.
- Raised FSH with absent periods does not lead to premature ovarian insufficiency: E035 to E037 have no executable conditions.
- Endometriosis seen on ultrasound has no finding.
- Free T4 is not part of the graph, so TSH only raises consideration.
- The exclusion of other causes is named for PCOS, but not evaluated.
- Units are not converted, and ranges written as text are not compared.
- Couple-level aggregation for unexplained infertility (E045 to E049) stays unresolved.
- No doctor has reviewed the results.

The gaps for 17-hydroxyprogesterone, premature ovarian insufficiency and endometriosis on ultrasound need their own proposal and are not part of this amendment.

## 20. Amendment of 2026-12-26: guided doctor input

> **Changed on 2026-12-27 (TASK-071):** one `description` replaces `originalWording` and `note`, and the vignettes are seven files that follow a schema. The [case files amendment](specifications/04-frontend/case-files-and-cards-amendment.md) governs.

**Approved by the Project Owner.** Governing document: the [guided-input amendment](specifications/01-domain/guided-input-amendment.md). It is one task, TASK-069, with three internal phases. The phases order the work; none of them is released or completed alone, because the request format changes in all parts together.

### 20.1 Phase 1: data model and backend

| Part | Change |
|---|---|
| `resources/clinical-inputs/` | New `clinical-input-value-rules-v1.json` with schema: for each input the value form, limits, whole numbers, units and their source, and whether a unit is required. Vocabulary 1.4.0 |
| `resources/mappings/` | Catalog 4.0.0: `context.bmi`, `context.weight` and `context.weight_change` instead of `context.body_weight`. BMI and weight change to `BODY_WEIGHT_CONTEXT`, weight without a mapping |
| `mapping`, `graph.CrossArtifactValidator` | Load and check the new versions. Every catalog input has exactly one value rule, and every choice exists in the vocabulary. Startup fails otherwise |
| `casemodel.ClinicalInput` | `originalWording` and `note`. No evaluation reads them |
| `api` | New properties; one generic check driven by the value rules, with API-078 to API-081. No rule for a single input in Java |
| `reasoning.RangeComparison` | A result with a `comparator` is `NOT_COMPARED`. Nothing else in the reasoning changes |
| Prepared cases, `generate_reports.py`, seven reports | Converted by a script that proves GDI-040 to GDI-042; the reports are generated from the running backend |

### 20.2 Phase 2: frontend forms

- One shared number field with its own up and down controls and exact text. A native number field is not used: it drops or rewrites entries such as `5,20` depending on the browser language, and reacts to the mouse wheel.
- One shared unit list with "Choose unit" and "Other".
- `input-form.ts` describes the control of each input; the editor has no branch for a single input beyond that description. A test compares it with the value rules and the vocabulary.
- The same checks as the backend, at the field and before sending.
- `vignettes.ts` with structured answers and original wording.

### 20.3 Phase 3: results presentation

- Card title from one function for form, card and results, so that the words cannot differ.
- Original wording and note below the title; missing classifications; I1 to I3.
- Texts that quote an entry (M14, M17, M33, evidence) use the structured answer and original wording. The response is not interpreted further.

### 20.4 Verification

| Check | When |
|---|---|
| Focused tests of the changed classes | During the work |
| Limits, units, choices, comparators and codes: a table for each input, in the backend and the form | Phases 1 and 2 |
| Same request with and without note and original wording | Phase 1 |
| Vignettes, prepared cases and three scenarios against the present expected results, which are not edited except for the names of changed inputs | Phase 1, and at the end through the packaged application |
| Stored regression requests: converted by the same script and compared with the answers from before | Phase 1 |
| Complete backend, frontend, desktop and packaged suites and production builds | **Once**, at the end. Justified because the request format changes in all parts. Repeated only after a failure |

A test whose subject is a rejected text or unknown choice moves to the new rule; the engine keeps its test for `UNSUPPORTED`. No test is weakened.

### 20.5 Risks

| Risk | Measure |
|---|---|
| A converted request loses information | Automatic comparison of every original wording |
| A suggestion changes unnoticed | Complete comparison of the assessments before and after; each difference is explained |
| A label says "information only" for a record that changes something | Comparison with and without the record, for each input and partner |
| Limits are read as medical rules | GDI-008; the texts say that they check the entry |
