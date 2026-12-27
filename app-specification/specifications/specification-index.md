# Detailed Specification Index

**Status: Draft â€” not approved**

This Draft index temporarily records the Stage 2 specification map and individual document statuses. The Implementation Plan retains its base approval history; its TASK-015 amendment is accepted by the Project Owner. `graph-loading-and-validation.md` is Approved; the index itself remains unapproved and does not authorize implementation.

## Status definitions

- **Planned** â€” identified in the specification structure but not drafted.
- **Draft** â€” drafting has begun; review and approval are pending.
- **In Review** â€” submitted for review; approval is pending.
- **Approved** â€” explicitly approved by the user.

## Domain

| Document | Purpose and scope | Area | Important dependencies | Status |
|---|---|---|---|---|
| [`01-domain/project-requirements.md`](01-domain/project-requirements.md) | Define application purpose, users, end-to-end capability, boundaries, top-level requirements, acceptance criteria and source traceability. | Whole application | Assignment; Constitution; approved project decisions | Approved |
| `glossary.md` | Establish consistent meanings for project, case, clinical, graph and reasoning terms used across specifications. | Cross-cutting terminology | Project requirements; graph contract; clinical input model | Planned |
| [`01-domain/knowledge-graph-contract.md`](01-domain/knowledge-graph-contract.md) | Specify the authoritative graph's data structures, identifiers, node and edge fields, evidence, conditions, logical groups, completeness and compatibility requirements. | Knowledge graph | Project requirements; authoritative graph JSON | Approved; TASK-015 amendment accepted |
| [`01-domain/clinical-input-model.md`](01-domain/clinical-input-model.md) | Specify doctor-entered observations, histories, investigations, results, information states, attribution and mapping boundaries to graph concepts. | Clinical input | Approved project requirements; knowledge graph contract | Approved; TASK-015 amendment accepted; laboratory classification amendment Approved 2026-12-23 |
| [`01-domain/guided-input-amendment.md`](01-domain/guided-input-amendment.md) | Specify structured answers, number limits, units, notes and original wording for every doctor input. | Clinical input; API; frontend | Clinical input model; REST API contract; frontend specification | Approved |
| [`01-domain/patient-and-couple-case-model.md`](01-domain/patient-and-couple-case-model.md) | Specify the couple case and the scope and ownership of partner one, partner two and couple-level information. | Case and patient domain | Project requirements; clinical input model | Approved |

## Reasoning engine

| Document | Purpose and scope | Area | Important dependencies | Status |
|---|---|---|---|---|
| [`02-reasoning-engine/reasoning-engine-requirements.md`](02-reasoning-engine/reasoning-engine-requirements.md) | Define reasoning inputs, outputs, reevaluation behavior, supported scope and generic engine-level obligations. | Reasoning behavior | Project requirements; graph contract; clinical input model; patient and couple case model | Approved |
| [`02-reasoning-engine/graph-evaluation-semantics.md`](02-reasoning-engine/graph-evaluation-semantics.md) | Specify directed traversal, relationship handling, conditions, logical groups, evidence collection and ambiguous or unsupported graph semantics. | Graph interpretation | Graph contract; clinical input model; reasoning requirements | Approved; TASK-015 amendment accepted |
| [`02-reasoning-engine/differential-ranking.md`](02-reasoning-engine/differential-ranking.md) | Resolve and specify candidate ordering, support descriptions, uncertainty and separation from evidence certainty or statistical probability. | Differential output | Graph evaluation; clinical input model; clinical safety | Approved |
| [`02-reasoning-engine/next-step-prioritization.md`](02-reasoning-engine/next-step-prioritization.md) | Specify how graph-supported missing assessments become explainable next-investigation suggestions and how any ordering is justified. | Further investigation | Graph evaluation; differential ranking; clinical safety | Approved; TASK-015 amendment accepted; partner evaluation rule Approved 2026-12-23 |
| [`02-reasoning-engine/explainability-and-clinical-safety.md`](02-reasoning-engine/explainability-and-clinical-safety.md) | Specify provisional language, reasoning traceability, uncertainty, limitations, risk-factor handling and out-of-scope behavior. | Safety and explanations | Graph contract; input model; ranking; prioritization | Approved |

## Backend

| Document | Purpose and scope | Area | Important dependencies | Status |
|---|---|---|---|---|
| [`03-backend/graph-loading-and-validation.md`](03-backend/graph-loading-and-validation.md) | Specify required graph loading, integrity validation, completeness and failure behavior. | Graph runtime behavior | Graph contract; implementation plan | Approved |
| [`03-backend/rest-api-contract.md`](03-backend/rest-api-contract.md) | Define externally observable request and response behavior for cases, reassessment and results, and the API-facing security and privacy requirements. | API behavior; security and privacy | Case model; reasoning outputs; implementation plan Sections 9, 10 and 13 | Approved |
| `03-backend/security-and-privacy.md` | Not a separate document: the Project Owner folded this scope into `rest-api-contract.md` on 2026-12-23 (TASK-031). | Security and privacy | `rest-api-contract.md` | Folded into the approved API contract |

## Frontend

| Document | Purpose and scope | Area | Important dependencies | Status |
|---|---|---|---|---|
| [`04-frontend/frontend-workflows-input-and-results.md`](04-frontend/frontend-workflows-input-and-results.md) | Define V1 user workflows, approved concept search/input, subject and state handling, and provisional assessment results. | Frontend interaction | Project requirements; API contract; case/input models; safety specification; approved mappings | Approved 2026-12-23 (TASK-019, TASK-020 as amended, TASK-021 with FAR-049); amended 2026-12-23 for fixed Female partner, Male partner and Couple sections and for partner eligibility (TASK-037); UX amendment (UX-001 to UX-009) accepted 2026-12-25; amendment of 2026-12-26; both implemented |
| [`04-frontend/case-files-and-cards-amendment.md`](04-frontend/case-files-and-cards-amendment.md) | Specify one case structure, complete vignettes, saving and opening a case, simpler cards and collapsible partner sections. | Frontend; API; vignettes | Guided-input amendment; REST API contract; frontend specification | Approved |

## Reporting

| Document | Purpose and scope | Area | Important dependencies | Status |
|---|---|---|---|---|
| `05-reporting/report-content-and-layout.md` | Specify the content and readability requirements for clinical reports and assignment write-ups. | Reporting | Project requirements; reasoning outputs; explainability | Planned |
| `05-reporting/export-and-file-handling.md` | Specify required app-independent vignette outputs, export behavior, file handling and report reproducibility. | Reporting and exports | Report content; API contract; approved persistence decisions | Planned |

## Quality and delivery

| Document | Purpose and scope | Area | Important dependencies | Status |
|---|---|---|---|---|
| `06-quality-and-delivery/testing-and-verification-requirements.md` | Define required verification outcomes, including graph integrity, information-state behavior, change propagation and platform requirements. | Quality | All behavior specifications | Planned |
| `06-quality-and-delivery/clinical-validation-and-vignettes.md` | Define use and limits of the seven vignettes using the approved limited source alternative, review-session demonstrations and responsible validation claims; distinguish this from the missing structured laboratory fixture. | Validation | Project requirements; reasoning; safety; testing requirements | Planned |
| `06-quality-and-delivery/acceptance-criteria.md` | Consolidate measurable system-level acceptance criteria and trace them to requirement IDs. | Acceptance and delivery | Project requirements; all detailed specifications | Planned |
| [`06-quality-and-delivery/windows-desktop-package.md`](06-quality-and-delivery/windows-desktop-package.md) | Define the Windows desktop package: installation, backend lifecycle, origin, security and packaged data. | Delivery | Constitution Article VI; API contract; graph loading; packaging proposal | Approved 2026-12-24; implemented and verified (TASK-039 Complete) |

## Structure notes

- The proposed areas are retained. The assignment's graph design, debugger loop, validation, reporting, saved outputs, and hand-in constraints have owners in this structure.
- No separate active decision register or open-decisions register is planned. Unresolved matters will be recorded in the relevant specification and identified as unresolved.
- Requirement identifiers and source links are established in `project-requirements.md`; component-level criteria will be elaborated in the relevant specifications and consolidated in `acceptance-criteria.md`.
- This existing index is retained temporarily as a Draft navigation aid under owner instruction, not as a permanent register. Its eventual transition must address existing references through approved change control; do not create a replacement index.
