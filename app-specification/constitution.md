# Infertility Debugger Project Constitution

**Status: Approved**

This Constitution establishes mandatory principles for the Infertility Debugger project. It governs later specifications, the technical implementation plan, tasks, and implementation. It does not replace the assignment or the authoritative medical knowledge graph, and it does not prescribe detailed behavior or technical architecture.

## Article I — Purpose and Clinical Role

1. The application shall support doctors evaluating infertility in a couple by organizing relevant clinical information, presenting provisional possible causes, explaining graph-supported reasoning, and identifying relevant next steps.
2. The application is clinical decision support, not an autonomous diagnostic system. It shall not present a provisional possibility as a confirmed diagnosis or replace the doctor’s clinical interpretation and decisions.
3. The application’s required functionality and deliverables are defined by `infertility-debugger-task.html`, except where an explicit, approved project decision records a deviation.

## Article II — Authority of Medical Knowledge

1. `fertility-knowledge-graph/fertility-knowledge-graph.json` is the authoritative and sole source of medical knowledge used by the reasoning engine.
2. The complete approved graph shall be used. No node or edge may be pruned or changed without explicit user approval.
3. The project intentionally accepts the complete graph, including its 57 edges, as an approved deviation from the assignment’s numerical maximum of 50 edges. The graph shall not be reduced to meet that limit.
4. The reasoning engine shall interpret graph knowledge using generic application logic. Application code shall not invent, independently introduce, or hardcode disease-specific medical rules absent from the graph.
5. Clinical conclusions and recommendations shall remain traceable to the graph relationships and their evidence. Application logic shall not silently change the meaning or scope of graph knowledge.

## Article III — Generic, Explainable Reasoning

1. The reasoning engine shall accommodate the graph’s typed nodes, directed relationships, conditions, logical groups, and evidence references through generic interpretation.
2. Medical knowledge and generic computation shall remain separate. Disease-specific diagnostic algorithms shall not be duplicated in code.
3. The application shall explain the graph-supported basis for its provisional results and recommendations, identify relevant missing information, and communicate when available information is insufficient or outside the supported scope.
4. Detailed graph-evaluation semantics and output behavior belong in approved specifications, not in this Constitution.

## Article IV — Clinical Safety and Information Integrity

1. Positive, negative, unknown, missing, not-assessed, and not-applicable information shall remain distinguishable. Missing or unknown information shall never be treated automatically as negative or normal.
2. A risk factor or evaluation trigger shall not be treated as proof of disease. A supporting finding shall not, by itself, be treated as diagnostic confirmation.
3. The application shall communicate uncertainty and shall not overstate what the graph or case information supports.
4. The doctor remains responsible for clinical interpretation and decisions.
5. Detailed information-state semantics, input mapping, and safety behavior shall be established in approved specifications without inventing medical rules.

## Article V — Differential Ranking and Next Steps

1. The application shall present an ordered, provisional differential and relevant next diagnostic steps as required by the assignment.
2. Candidate support from an individual case, certainty of the underlying medical evidence, and prioritization of investigations are distinct concepts and shall not be conflated.
3. The project shall not use arbitrary scores, invented weights, simple counts of matching graph edges, or unsupported diagnostic probabilities or percentages.
4. Any ranking or investigation-prioritization methodology shall have a defensible clinical or methodological basis, remain explainable, and be explicitly approved in the detailed specifications before implementation.
5. A statistical prediction model shall not be used unless it is separately developed, appropriately validated, and explicitly approved. The graph alone does not establish patient-specific diagnostic probabilities.

## Article VI — Technology, Architecture, and Data Handling

1. The established technology stack is Java 21 and Spring Boot 4 for the backend and Angular 22 for the frontend. By Project Owner amendment of 2026-12-24, Electron may be used in `infertility-debugger-desktop/`, and only to provide the desktop window, the packaged start, the backend process lifecycle and the Windows distribution. It shall not replace or change the application architecture or contain medical knowledge or reasoning.
2. The application shall maintain clear, maintainable, modular, and testable boundaries between frontend responsibilities, backend responsibilities, reasoning logic, and medical knowledge.
3. Additional frameworks, infrastructure, databases, or external services shall not be introduced without justification and approval. A database shall be avoided unless the assignment or an approved specification establishes a genuine need.
4. Patient information shall be limited to what is needed for the application’s approved purpose and shall not be unnecessarily transmitted to external services.
5. Concrete security, privacy, storage, export, and technical architecture requirements belong in approved specifications and the implementation plan.

## Article VII — Specification-Driven Development

1. The mandatory project workflow is:
   1. Constitution;
   2. detailed specifications;
   3. technical implementation plan;
   4. actionable task breakdown;
   5. implementation and execution.
2. Each stage shall be completed and approved before work proceeds to the next stage.
3. Application implementation shall not begin until the Constitution, detailed specifications, technical implementation plan, and actionable tasks are approved.
4. Implementation shall proceed one task at a time, in dependency order. Before starting a task, agents shall read the project instructions, Constitution, relevant approved specifications, relevant implementation-plan sections, and the task itself.
5. Each completed task shall be verified against its acceptance criteria with appropriate tests. Task status and relevant documentation shall be updated before the task is considered complete.
6. No agent shall silently change this Constitution, an approved specification, or an approved implementation decision. Material deviations require explicit user approval.

## Article VIII — Compliance and Change Control

1. All specifications, plans, tasks, and code changes shall comply with this Constitution, the assignment, and the authoritative graph, subject to explicitly approved deviations.
2. The assignment HTML and knowledge graph are read-only unless the user explicitly approves a change.
3. Archived planning documents are historical references. Their recommendations are not approved requirements unless separately approved; no such recommendation may be promoted silently.
4. If a requirement or graph relationship is ambiguous or insufficient to support a proposed capability, the ambiguity shall be raised for resolution. The project shall not fill the gap by inventing clinical knowledge.
