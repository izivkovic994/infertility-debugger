# Project Instructions

## Purpose

This repository uses Spec-Driven Development (SDD) to design and build the **Infertility Debugger**, a doctor-support application for evaluating incomplete couple-level infertility findings.

The doctor remains responsible for clinical interpretation and decisions. The application is not a substitute for a clinician.

## Mandatory sources of truth

Before project work, read this file and the governing sources for the current stage.

1. Consult `infertility-debugger-task.html` whenever evaluating assignment requirements, deliverables, scope or acceptance criteria.
2. Consult `fertility-knowledge-graph/fertility-knowledge-graph.json` whenever working on clinical concepts, graph interpretation, reasoning logic or medical outputs.
3. Consult `app-specification/constitution.md` after it is approved. The Constitution governs all later specifications, plans and tasks.
4. Consult the approved documents under `app-specification/specifications/` during detailed specification work.
5. Consult `app-specification/implementation-plan.md` before technical implementation decisions.
6. Consult `app-specification/tasks.md` before and during implementation.

These sources have distinct responsibilities and must not be treated as interchangeable:

- The task HTML defines what must be built and handed over.
- The knowledge graph is the sole source of medical knowledge used by the application.
- The Constitution defines non-negotiable project principles.
- Detailed specifications define functional and domain behavior.
- The implementation plan translates approved specifications into technical design.
- The task breakdown controls implementation execution.

## New SDD workflow

Project work must proceed through these stages:

1. **Constitution:** create and approve `app-specification/constitution.md`. Do not begin later stages until this is approved.
2. **Detailed Specifications:** create testable functional and domain specifications under `app-specification/specifications/`.
3. **Technical Implementation Plan:** create `app-specification/implementation-plan.md` from approved specifications.
4. **Actionable Task Breakdown:** create `app-specification/tasks.md` from the approved implementation plan.
5. **Implementation and Execution:** implement one approved task at a time, verify it and update `tasks.md` after completion.

Do not create a later-stage document before the preceding stage is approved.

## Work at each stage

### Constitution

The Constitution contains only non-negotiable principles, constraints and rules. It must not contain detailed application behavior or implementation design.

### Detailed Specifications

Specifications define what the application should do and how it should behave. They must include testable acceptance criteria and be traceable to the task or an approved product decision.

### Technical Implementation Plan

The implementation plan describes architecture, modules, data flow, API contracts, frontend/backend responsibilities, graph integration, security, data handling, dependencies, risks and implementation order.

### Task Breakdown

Tasks must be independently actionable and include a unique ID, dependencies, specification and plan references, implementation outcome, complexity, affected components, acceptance criteria and verification.

### Implementation

Before implementing a task:

1. Read this file.
2. Read the Constitution.
3. Read the relevant specifications.
4. Read the relevant implementation-plan sections.
5. Read the specific task.

Respect task dependencies. Do not add unapproved functionality. Run relevant tests and verification. Record approved deviations only; obtain approval for any unresolved deviation.

## Active folder structure

- `app-specification/AGENTS.md` is the project instruction entry point.
- `app-specification/constitution.md` will contain the approved Constitution.
- `app-specification/specifications/` will contain approved detailed specifications.
- `app-specification/implementation-plan.md` will contain the approved technical plan.
- `app-specification/tasks.md` will contain the approved actionable task breakdown.
- `app-specification/archive/previous-planning/` contains superseded planning work retained for historical reference.

Do not create permanent specification-index or open-decisions registers in the active workflow. Preserve useful information from archived planning documents in Constitution, specifications, implementation plan or tasks as appropriate.

## Folder boundaries

- `Frontend/` is reserved for the Angular application.
- `Backend/` is reserved for the Java 21 / Spring Boot 4 application and reasoning engine.
- `fertility-knowledge-graph/` contains the existing knowledge graph project and its authoritative JSON.
- The application specification workflow is confined to `app-specification/`.
- Do not move or rename existing project folders.
- Do not create duplicate specification folders.
- Do not place application specifications or code in `fertility-knowledge-graph/`, `Frontend/` or `Backend/`.
- Do not modify the knowledge graph or task HTML.

## Technology constraints

The established stack is Java 21 and Spring Boot 4 for the backend, and Angular for the frontend.

Do not introduce a database, external medical knowledge service or hosted infrastructure unless the assignment or an approved specification requires it.

Do not begin implementation until the Constitution, detailed specifications, technical implementation plan and task breakdown are approved.

## Knowledge graph and reasoning rules

The complete approved `fertility-knowledge-graph/fertility-knowledge-graph.json` is the sole source of medical knowledge.

- Use all approved nodes and edges; do not prune or modify the graph.
- Implement generic graph loading, traversal, condition evaluation and logical-group interpretation.
- Do not duplicate disease-specific medical rules in application code.
- Preserve separate node concepts for observations, findings, analytes, investigations, conditions and diagnoses.
- Missing or unknown information must never automatically become negative or normal.
- A risk factor must not be treated as proof of disease.
- An evaluation trigger must not become an established diagnosis.
- Candidate rankings and next actions must remain provisional and explainable.
- Diagnosis ranking and next-investigation prioritization must be defensible and must not use invented weights, arbitrary point systems or unsupported probabilities.
- Explain graph relationships, evidence, missing information, uncertainty and out-of-depth behavior.
- The doctor remains responsible for final clinical interpretation.

## Approved project decisions

- Java 21 and Spring Boot 4 backend.
- Angular frontend.
- Complete approved knowledge graph; no node or edge pruning.
- Intentional deviation from the assignment's earlier 25–50-edge numerical suggestion.
- Graph remains unchanged unless explicit approval is obtained.
- Generic graph-driven reasoning with no hardcoded disease-specific rules.
- Unknown, missing, negative and positive findings remain distinct.
- Defensible ranking and prioritization; no arbitrary scores or unsupported probabilities.
- No database unless an approved specification or assignment requirement requires one.
- No application code before specifications and technical plans are approved.

## Historical planning documents

Archived planning documents are historical reference. They may contain recommendations that were never approved.

- `decisions.md` distinguishes approved decisions from unresolved or deferred decisions.
- `open-decisions.md` identifies unresolved questions for future specifications.
- `decision-analysis.md` contains analysis and recommendations, not automatic approvals.
- `requirements-traceability.md` contains assignment-to-graph traceability that should inform detailed specifications and acceptance criteria.
- `specification-index.md` contains the old proposed specification scope and dependency order.

Do not silently promote an archived recommendation to an approved requirement or Constitution principle.

## Change control

The task HTML and knowledge graph are read-only unless explicitly approved by the user.

Never silently rewrite approved specifications or the Constitution. A deviation requires explicit user approval and must be recorded in `tasks.md` or the governing document only where the implementation workflow requires it.
