# Initial Decision Register

## Approved Decisions

| ID | Decision | Source | Rationale |
|---|---|---|---|
| D-001 | Use Java 21 for the backend. | `specifications/AGENTS.md`; approved project plan | Established intended technology stack. |
| D-002 | Use Spring Boot 4 for the backend. | `specifications/AGENTS.md`; approved project plan | Established intended technology stack. |
| D-003 | Use Angular for the frontend. | `specifications/AGENTS.md`; approved project plan | Established intended technology stack. |
| D-004 | Use Spec-Driven Development and require specification approval before implementation. | `specifications/AGENTS.md`; task process | Prevents premature coding and preserves traceability. |
| D-005 | Use the complete approved knowledge graph; do not prune nodes or edges for the assignment's earlier 25–50-edge size suggestion. | User's Phase 2 decision | The graph is the authority and complete approved graph use is explicitly required. |
| D-006 | Keep `fertility-knowledge-graph/fertility-knowledge-graph.json` unchanged. | `specifications/AGENTS.md`; user boundary | The graph is a read-only authoritative project asset unless separately approved. |
| D-007 | Treat the knowledge graph as the sole source of medical knowledge used by the application. | `specifications/AGENTS.md`; task graph requirement | Prevents independent disease-rule invention. |
| D-008 | Build a generic graph-interpreting reasoning engine rather than hardcoded disease-specific medical rules. | `specifications/AGENTS.md`; task graph requirement | The engine may implement traversal, conditions, matching and explanation only. |
| D-009 | Do not add a database unless the assignment or an approved decision requires it. | `specifications/AGENTS.md`; user decision | The assignment permits a plain local application and no database is currently required. |
| D-010 | Do not add an external medical knowledge service or hosted service. | `specifications/AGENTS.md`; task practical constraints | The app must run locally on a CPU laptop. |
| D-011 | Missing or unknown information must not become negative or normal automatically. | `specifications/AGENTS.md` | Unknown facts must remain unknown and must not support normality by absence. |
| D-012 | Risk factors and evaluation triggers are not diagnosis proofs. | `specifications/AGENTS.md`; task safety constraint | The app must preserve uncertainty and doctor responsibility. |
| D-013 | Keep ranking, findings, missing information and next actions provisional and explainable. | Task Scenario and Part 2; `specifications/AGENTS.md` | The assignment requires ranked and explained support for doctors, not definitive diagnosis. |
| D-014 | Preserve separate graph concepts for analytes, findings, conditions, diagnoses and investigations. | Graph JSON structure; `specifications/AGENTS.md` | Prevents conflating a test, result, finding and diagnosis. |
| D-015 | Save app-independent outputs for all seven vignettes. | Task Part 2, item 3 and Hand in | Required even without a running app. |
| D-016 | The app and hand-in must run without paid or GPU-hosted dependencies. | Task Practical and Part 2 | CPU laptop and local operation are explicit assignment constraints. |
| D-017 | Use all nodes and edges in the complete approved graph and make no graph-pruning exception for the assignment's numerical 25–50-edge suggestion. | User's confirmed Phase 3 decision | This is an intentional, user-approved deviation from the original numerical graph-size limit. The graph remains unchanged and complete. |

## Decisions Requiring Approval

| ID | Open decision | Why it matters | Blocks detailed specification work? |
|---|---|---|---|
| O-001 | Which established, clinically validated ranking methodology or framework will be used for candidate ordering? | Candidate ranking is a core output and must not rely on arbitrary points, probabilities or percentages. | Yes |
| O-002 | How GRADE or another evidence framework will be used without treating it as a patient-specific diagnosis probability or universal ranking formula. | GRADE addresses evidence certainty, not individual differential probabilities. | Yes |
| O-003 | Whether and how source/evidence strength can be represented in ranking or output separately from candidate fit. | Evidence strength and candidate fit are different concepts. | Yes |
| O-004 | What neutral or explicit method prioritizes next investigations? | The task requires explained prioritization but not a universal score or test-selection formula. | Yes |
| O-005 | Whether graph conditions and logical groups require additional structured semantics beyond the current JSON fields. | The engine cannot evaluate incomplete condition models consistently. | Yes |
| O-006 | How graph concepts map to specific doctor-entered fields and person roles. | Direct graph-to-input mapping could otherwise be guessed or improperly conflated. | Yes |
| O-007 | How the app models lab units and clinic reference ranges. | Lab interpretation must use reported values and ranges, not invented thresholds. | Yes |
| O-008 | Whether local case data should be persistent and in which file format. | A persistence choice affects backend scope and export behavior. | No, if an in-memory local case workflow is approved initially |
| O-009 | What format and content are required for app-independent vignette reports. | Reporting specifications depend on a stable accepted export shape. | No for engine design; yes for reporting implementation |

## Resolved Technical Recommendations Pending User Approval

The detailed analysis in `00-governance/decision-analysis.md` recommends:

- generic relationship-vocabulary traversal with explicit unsupported/ambiguous states;
- a separate application input catalog rather than exposing raw graph nodes;
- separate female, male and couple assessments;
- a clinic-range-driven laboratory model with no invented thresholds;
- a shared six-state clinical evidence model;
- separate patient-support and evidence-certainty concepts;
- graph-derived candidate status categories rather than scores or probabilities;
- graph-linked parallel or grouped next assessments rather than arbitrary test prioritization.

These recommendations are not approved decisions until the user confirms them.

## Explicitly Deferred from This Phase

- No detailed ranking formula is approved.
- No arbitrary weights or probabilities are approved.
- No new disease rules are approved.
- No database or hosted infrastructure is approved.
- No graph modification is approved.
- No implementation architecture or API is approved beyond the Java/Spring Boot and Angular technology decisions.
