# Specification Index

## Status Definitions

- **Planned**: the specification has a defined responsibility but has not been drafted.
- **In progress**: work on the specification has started.
- **Approved**: the specification has been reviewed and approved for implementation use.

All status values below are `Planned` until a specification is approved.

## Governance

| Specification | Purpose and scope | Requirements addressed | Inputs and dependencies | Depends on | Status |
|---|---|---|---|---|---|
| `00-governance/specification-index.md` | Master specification inventory and writing/dependency plan. | All assignment sections, documentation organization. | `AGENTS.md`, task HTML | No specification dependencies | Planned |
| `00-governance/requirements-traceability.md` | Trace assignment requirements to graph structures, specifications, components, and tests. | Task parts, practical constraints, scenario, vignettes, deliverables. | Assignment HTML, graph JSON, specification index | Specification index | Planned |
| `00-governance/decisions.md` | Record approved and open architectural and clinical decisions. | Governance and safety requirements. | Source analysis and user decisions | `AGENTS.md` | Planned |
| `00-governance/open-decisions.md` | Record unresolved decisions and blockers before detailed specification approval. | Graph semantics, input mapping, ranking, prioritization, explainability, and validation. | Graph, task, current decisions | Specification index | Planned |

## Domain Specifications

| Specification | Purpose and scope | Requirements addressed | Inputs and dependencies | Depends on | Status |
|---|---|---|---|---|---|
| `01-domain/graph-contract.md` | Define the complete graph-loading, validation, node, edge, condition, evidence, logical-group, and identifier contract. | Graph data file and complete approved graph use; explainable edge/source tracing. | Authoritative graph JSON | Governance decisions | Planned |
| `01-domain/patient-case-model.md` | Define patient/couple case data, separate person roles, observations, history, symptoms, labs, imaging, investigations, and unknown/negative/positive states. | Doctor-entered couple findings, missing findings, lab values/units/reference ranges, partner semen information. | Task scenario and graph concepts | Graph contract | Planned |
| `01-domain/clinical-safety-model.md` | Define safety invariants, uncertainty, out-of-depth behavior, and the distinction between risk, trigger, finding, candidate, and confirmed diagnosis. | Doctor support, no definitive diagnosis, missing unknowns, graph-safe results. | Graph contract, patient case model | Graph contract; patient case model | Planned |

## Reasoning-Engine Specifications

| Specification | Purpose and scope | Requirements addressed | Inputs and dependencies | Depends on | Status |
|---|---|---|---|---|---|
| `02-reasoning-engine/ranking-methodology.md` | Investigate established defensible frameworks and specify separate candidate ranking, evidence-strength assessment, and next-investigation prioritization; explicitly identify where patient probabilities or predictions cannot be derived. | Ranked, provisional differential; explained score; no arbitrary probabilities or weights. | Graph contract, patient case model, clinical safety model, approved medical sources | Graph contract; patient case model; clinical safety model | Planned |
| `02-reasoning-engine/graph-evaluation.md` | Define generic traversal, edge-condition evaluation, logical-group AND/OR semantics, matching, evidence collection, missing evidence, and result updates. | Graph-driven reasoning, update behavior, chain of reasoning. | Graph contract, patient case model, ranking methodology decision | Graph contract; patient case model; ranking methodology | Planned |
| `02-reasoning-engine/next-investigation.md` | Define how graph-supported and clinically contexted investigations become next actions or parallel actions. | Minimize tests, timing/cost/invasiveness, cited reasons, updated recommendations. | Graph evaluation, graph evidence, patient case model | Graph evaluation | Planned |
| `02-reasoning-engine/explainable-output.md` | Define output structures for for/against findings, graph chains, missing information, uncertainty, evidence locators, and out-of-depth indicators. | Explain each cause and next action; link each step to edge and source. | Graph evaluation, next-investigation output | Graph evaluation; next-investigation | Planned |

## Backend Specifications

| Specification | Purpose and scope | Requirements addressed | Inputs and dependencies | Depends on | Status |
|---|---|---|---|---|---|
| `03-backend/runtime-and-architecture.md` | Specify Java 21 / Spring Boot 4 service structure, graph loading, reasoning integration, local runtime, and configuration. | Local app, CPU operation, clean startup. | Graph contract, approved reasoning specifications | Graph contract and reasoning specifications | Planned |
| `03-backend/api-contract.md` | Specify local REST or equivalent application interfaces for cases, graph results, vignette loading, and exports. | Doctor entry, case updates, live result updates. | Patient case model, backend architecture, reasoning outputs | Patient case model; runtime architecture; reasoning output contract | Planned |
| `03-backend/local-persistence-and-export.md` | Specify any approved local storage and file-generation boundaries; default to no database until separately approved. | Local use, reproducible results, report/file export. | Task practical constraints, reporting specifications | API contract; reporting decisions | Planned |

## Frontend Specifications

| Specification | Purpose and scope | Requirements addressed | Inputs and dependencies | Depends on | Status |
|---|---|---|---|---|---|
| `04-frontend/application-architecture.md` | Specify the Angular application structure, state flow, API integration, and local operating assumptions. | Browser usability and live updates. | Backend API contract | API contract | Planned |
| `04-frontend/case-entry-and-vignettes.md` | Define couple/patient input controls, partner state, vignette loading, finding changes, lab entry, units, and reference ranges. | Hands-on doctor workflow and all seven vignettes. | Patient case model, backend API contract | Patient case model; API contract | Planned |
| `04-frontend/results-and-explainability.md` | Define ranked candidate presentation, evidence for/against, missing information, next actions, source links, and uncertainty indicators. | Debugger output and source traceability. | Explainable-output contract | Explainable-output; application architecture | Planned |

## Reporting Specifications

| Specification | Purpose and scope | Requirements addressed | Inputs and dependencies | Depends on | Status |
|---|---|---|---|---|---|
| `05-reporting/result-export.md` | Specify app-independent saved output for each vignette and structured export formats. | Saved vignette results without requiring the app. | Explainable-output contract, local export decision | Explainable-output; local persistence/export | Planned |
| `05-reporting/delivery-artifacts.md` | Define README, graph figure, write-up, and delivery layout. | Hand-in package, reproducible run, output, figure, 900-word write-up. | Approved application and acceptance criteria | All implementation specifications | Planned |

## Quality and Delivery Specifications

| Specification | Purpose and scope | Requirements addressed | Inputs and dependencies | Depends on | Status |
|---|---|---|---|---|---|
| `06-quality-and-delivery/vignette-validation.md` | Define expected behavioral checks for all seven vignettes, unknown handling, and change/rerun behavior. | Seven vignette runs, incomplete cases, live updates. | Patient case model, graph evaluation, frontend workflow | Patient case model; graph evaluation; frontend workflows | Planned |
| `06-quality-and-delivery/validation-and-safety.md` | Define graph integrity checks, source/edge checks, safety tests, uncertainty tests, and clean-laptop validation. | Validation and safety, review traceability, CPU/clean-start constraints. | Graph contract, clinical safety model, acceptance artifacts | Domain and implementation specifications | Planned |
| `06-quality-and-delivery/acceptance-criteria.md` | Consolidate measurable acceptance criteria and review-session demonstrations. | All hand-in and review requirements. | Traceability matrix, all implementation specifications | Requirements traceability; all detailed specifications | Planned |

## Recommended Writing Order

1. Approve unresolved governance decisions and any required ranking-methodology direction.
2. Draft `01-domain/graph-contract.md`.
3. Draft `01-domain/patient-case-model.md`.
4. Draft `01-domain/clinical-safety-model.md`.
5. Draft `02-reasoning-engine/ranking-methodology.md`.
6. Draft `02-reasoning-engine/graph-evaluation.md`.
7. Draft `02-reasoning-engine/next-investigation.md`.
8. Draft `02-reasoning-engine/explainable-output.md`.
9. Draft `03-backend/runtime-and-architecture.md`.
10. Draft `03-backend/api-contract.md`.
11. Draft `03-backend/local-persistence-and-export.md` only after the local storage/export decision is approved.
12. Draft `04-frontend/application-architecture.md`.
13. Draft `04-frontend/case-entry-and-vignettes.md`.
14. Draft `04-frontend/results-and-explainability.md`.
15. Draft `05-reporting/result-export.md`.
16. Draft `06-quality-and-delivery/vignette-validation.md`.
17. Draft `06-quality-and-delivery/validation-and-safety.md`.
18. Draft `05-reporting/delivery-artifacts.md`.
19. Draft `06-quality-and-delivery/acceptance-criteria.md`.

This order ensures graph interpretation and patient-input semantics are fixed before ranking and result behavior, and frontend/API/reporting work follows stable reasoning contracts.
