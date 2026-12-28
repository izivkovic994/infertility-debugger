# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

The authoritative project instructions (workflow, sources of truth, change control, clinical rules) are imported here; do not duplicate them in this file:

@app-specification/AGENTS.md

When working on the knowledge graph itself, also read `fertility-knowledge-graph/AGENTS.md`.

## Commands

`node start.mjs` in the repository root starts the backend and the frontend together (ports 8080 and 4200) and stops both with Ctrl+C. It runs the backend jar with `--app.desktop.managed=true`, so that the backend ends with the script. `.github/workflows/start-command.yml` tests it on Linux and macOS after a push that changes it.

Run the backend commands from `infertility-debugger-backend/` (Java 21, Maven wrapper). The working directory matters: the graph, schemas and policies are resolved through `../` paths and `user.dir`, so launching from the repository root fails at startup.

```powershell
.\mvnw.cmd test                                      # full suite
.\mvnw.cmd test '-Dtest=GraphLoaderTests'            # one class (keep the quotes in PowerShell)
.\mvnw.cmd test '-Dtest=GraphLoaderTests#methodName' # one method
.\mvnw.cmd spring-boot:run                           # start the application
.\mvnw.cmd package                                   # build the jar
```

Frontend, from `infertility-debugger-frontend/`:

```powershell
npm start                                            # http://localhost:4200 (the only origin the API accepts)
npm test -- --watch=false                            # all unit tests
npx ng test --watch=false --include src/app/api/request.spec.ts   # one file
npm run build
npm run fixtures                                     # refresh stored API responses; needs the backend on port 8080
npm run prepared-cases                               # rewrite the requests of the seven vignettes from their files
npx prettier --write src                             # formatting
```

Windows installer, from `infertility-debugger-desktop/` (needs `JAVA_HOME` at a JDK 21):

```powershell
npm test                                             # unit tests of the Electron shell
npm run dist                                         # all tests, full build, installer in dist\ (never replaces one)
npm run build:unpacked                               # builds only the application, no installer, no other tests
npm run test:packaged                                # drives the built application; run dist or build:unpacked first
```

- The backend has no linter or formatter.
- `Application run failed` errors in the test log are expected: `GraphStartupIntegrationTests` deliberately starts the application with invalid configuration. Trust the Surefire summary.

## Current state

- `app-specification/tasks.md` holds the status of every task, the open blockers and the boundaries between tasks. Check it before assuming something is missing by accident.
- The backend, the stateless assessment API, the Angular 22 frontend in `infertility-debugger-frontend/` and the Windows package exist and use graph 3.0.0. The hand-in documents of the assignment (design document, figure, write-up, AI note) are open.
- `AGENTS.md` refers to `Frontend/` and `Backend/`; the actual folders are `infertility-debugger-frontend/` and `infertility-debugger-backend/`. The Project Owner approved `infertility-debugger-frontend/` for the Angular application, so do not rename the folder or create a duplicate.

## Architecture

The backend is a generic interpreter. Medical knowledge and the authority to act on it live in versioned JSON artifacts, each paired with a JSON Schema; the Java code only loads, cross-checks and evaluates them. A change in clinical behavior normally means an owner-approved artifact change, not a new branch in Java.

### Artifacts and where they load from

| Artifact | Location | Role |
|---|---|---|
| Knowledge graph, schema, source registry | `fertility-knowledge-graph/` (paths set in `application.properties`; `INFERTILITY_DEBUGGER_GRAPH_PATH` overrides the graph path) | Nodes, directed edges, conditions, logical groups, evidence |
| Relationship eligibility policy | `app-specification/task-011-v1-relationship-eligibility-policy.json` | Per edge: whether, and for which partner, it may be evaluated |
| Investigation target mappings | `app-specification/investigation-target-mappings-v1.json` | Which investigations may be suggested for which targets |
| Clinical input to graph mappings | backend `resources/mappings/` (v2 is loaded; v1 is preserved and used only by tests) | Input concepts to nodes, input fields to edge conditions |
| Value vocabularies and value rules | backend `resources/clinical-inputs/` | Recognized categorical values; form, limits and units of each input |
| Traversal propagation policy | backend `resources/traversal/` | Which derived concepts may feed downstream edges |
| Source passages and guideline notes | backend `resources/explanations/` | Which evidence a cause card shows, and when a guideline note applies |

The JSON files in `app-specification/` are therefore runtime dependencies, not just documentation.

All of these load as Spring beans and fail startup when invalid. `CrossArtifactValidator` additionally checks that the graph, mappings and vocabulary agree, and pins their exact versions, so a version bump needs matching changes there and in `GraphSnapshotTests`, which also pins node, edge and evidence counts.

### Reasoning pipeline

1. **`casemodel`**: a `ClinicalCase` holds inputs attributed to partner one, partner two, the couple, or left unresolved. Each input carries an information state and provenance.
2. **`mapping`**: `MappingRegistry` resolves input concepts to graph nodes. Being unmapped is its own status, never a negative finding.
3. **`traversal`**: `GraphTraversalEngine` runs a deterministic worklist seeded from directly mapped inputs. It calls `RelationshipEvaluator` per edge and continues to a derived node only when the edge is satisfied and the propagation policy authorizes it. Cycles end as recorded `CycleBoundary` entries.
4. **`reasoning`**: `RelationshipEvaluator` evaluates one edge for one subject (eligibility policy first, then `ConditionEvaluator`). `LogicalGroupEvaluator` combines edge results; `OR` and the counted operator `AT_LEAST` are supported, and a group may contain a group. The eligibility policy holds the age rule of a counted group and marks relationships that only raise consideration. `RangeComparison` compares a number with the entered range only. `CandidateAggregator` places candidates into two provisional groups plus a contextual list, with no scores.
5. **`investigation`**: `InvestigationStatusCalculator` gives each relevant investigation one status per open question (only `OUTSTANDING` is a suggestion). `InvestigationDiscoveryService` enumerates the smallest covering combinations, preserving ties. The catalog states when an investigation is relevant or withheld.

6. **`application`**: `AssessmentService` runs the whole pipeline (logical groups per partner, unresolved targets, `InvestigationRelevance`, discovery), and `ExplanationBuilder` wraps the unchanged results in an `AssessmentExplanation` with limitation codes. The builder never evaluates or changes an outcome.
7. **`api`**: `POST /api/assessments/evaluate`, the only application operation, defined by `app-specification/specifications/03-backend/rest-api-contract.md`. `AssessmentRequestReader` checks structure and `AssessmentRequestValidator` contradictions, each reporting all its errors together; `AssessmentResponseMapper` only rearranges the explanation.

### Frontend

`case/case-state.ts` holds the current case, its revision and the latest result in memory; every confirmed change resubmits the whole case, and only a response for the current revision is accepted. `api/request.ts` builds the request, and `results/result-view.ts` looks up and groups the response without evaluating it. `shared/subject-section.ts` is the one collapsible section of both pages, and `shared/open-sections.ts` holds in memory which are closed. `results/wording.ts` holds approved texts, so change them only with the specification. `model/input-catalog.ts` and `model/value-rules.ts` mirror the backend catalog and value rules; tests compare them with the backend files. The seven files in `model/vignettes/` are the only source of the vignettes. They follow `model/case-file.schema.json`, which only `model/case-file.ts` reads and writes; `model/case-file-reader.ts` checks a file the doctor opens, and must accept exactly what the form can confirm; after a change run `npm run prepared-cases`, which rewrites the requests in `app-specification/vignette-assessments/cases/`. After an approved graph, mapping or API change, refresh the fixtures.

### Windows desktop package

`infertility-debugger-desktop/` is only a packaging layer (Constitution Article VI); never put application behavior there. Electron serves the `desktop` frontend build at `app://infertility-debugger` and forwards only the assessment operation, so do not widen CORS for it. The backend ends when its standard input closes, but only with `--app.desktop.managed=true` (`ManagedDesktopMode`). The packaged `resources` folder repeats the repository layout because the backend resolves `../` paths. `src/case-download.mjs` permits one download, the saved case; keep every other one blocked. A new runtime data file must be added to `src/data-files.mjs`, and a new Java module to `scripts/build.mjs`. `scripts/verify-package.mjs` must keep running as the `afterPack` hook, before the installer is created.

### API constraints that are easy to break

- The controller takes and returns raw JSON through `ApiJson.MAPPER`, which keeps decimals exact (`5.20`) and rejects duplicate names. It is deliberately not a Spring bean, so do not replace it with data binding or the shared mapper.
- A `value` has only the structured form of its input. Text belongs in `description`, which may never influence an evaluation or a mapping.
- Never log or return exception messages, paths, or submitted values. `ApiExceptionResolver` handles every error under `/api`.
- Startup fails for a non-loopback `server.address`, a separate management port, or an inexact `app.api.allowed-origin`.
- Investigation lifecycle rules (L1–L14) live in `InvestigationLifecycleValidator`, not in the API. `InvestigationLifecycleMatrixTests` holds the approved table of all 1,920 combinations.

### Semantics that span the code

- Mapping status, eligibility disposition, processing status and `EvaluationOutcome` (`SATISFIED`, `NOT_SATISFIED`, `INDETERMINATE`, `NOT_EVALUABLE`, `UNSUPPORTED`) are separate dimensions. Do not collapse one into another.
- Anything without approved semantics fails closed as `UNSUPPORTED` with a reason. This is why unconditioned edges and couple-level aggregation (E045–E049) return `UNSUPPORTED`; it is not an unfinished stub.
- `PARTNER_ONE` is always the Female partner and `PARTNER_TWO` the Male partner. The policy lists `eligiblePartners` for every edge; for the other partner the edge is `NOT_EVALUABLE` and yields no candidate, group, open question or suggestion (GES-048). Change the policy, never add such a rule in Java.
- Results retain original input IDs, subject, path and graph evidence. Paths sharing the same inputs are not independent support, and one partner's evidence never satisfies an edge for the other.

Jackson 3 is in use: import from `tools.jackson.*`, and use `asString()` rather than `asText()`.
