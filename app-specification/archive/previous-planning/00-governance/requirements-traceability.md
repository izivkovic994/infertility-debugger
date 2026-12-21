# Requirements Traceability

## Traceability Sources

- **Assignment HTML**: `Infertility Debugger Task.html`
- **Knowledge graph**: `fertility-knowledge-graph/fertility-knowledge-graph.json`
- **Project rules**: `specifications/AGENTS.md`

Traceability entries below reference assignment sections by heading and actual requirements. No external requirements are added.

| Task requirement | Actual task source | Graph structures | Planned specifications | Future implementation components | Acceptance tests |
|---|---|---|---|---|---|
| Support doctors investigating why a couple cannot conceive. | Scenario | Directed graph of findings, investigations, mechanisms, conditions, and diagnoses; diagnosis and condition nodes. | `01-domain/patient-case-model.md`, `01-domain/clinical-safety-model.md`, `02-reasoning-engine/graph-evaluation.md` | Backend case service, reasoning engine, Angular case workflow | Run a couple case and verify provisional, source-linked candidates appear. |
| Rank possible causes with an explained chain of reasoning. | Scenario; Part 2, item 2 | Incoming edges to diagnosis/condition nodes; edge descriptions and evidence; logical groups. | `02-reasoning-engine/ranking-methodology.md`, `02-reasoning-engine/graph-evaluation.md`, `02-reasoning-engine/explainable-output.md` | Ranking output, evidence-chain builder | All seven vignettes show ordered candidates and graph chains. |
| Say what to check next and why, minimizing tests. | Scenario; Part 1, question 2 | Investigation nodes and `assesses`/`indicates` edges; edge conditions and evidence. | `02-reasoning-engine/next-investigation.md`, `02-reasoning-engine/explainable-output.md` | Next-action selector and result UI | Verify recommended actions are graph-supported and cite edge/source reasons. |
| Point to guidelines and papers behind every step. | Scenario; Part 2, items 1–2 | Every edge has evidence records with source IDs, documents, locators, summaries, status, DOI or URL. | `01-domain/graph-contract.md`, `02-reasoning-engine/explainable-output.md`, `04-frontend/results-and-explainability.md` | Evidence resolver, source-link UI | Open a candidate/action and verify linked edge and source locator. |
| Keep doctor decision and responsibility explicit. | Scenario constraints | Graph descriptions distinguish associations, support, and indications from diagnosis. | `01-domain/clinical-safety-model.md`, `04-frontend/results-and-explainability.md` | Result labels and uncertainty UI | Verify output is provisional and not presented as definitive. |
| Treat test cost, invasiveness, timing and surgery constraints. | Scenario constraints | Edge descriptions and investigation nodes contain limited timing/context information; graph entries are not a complete cost model. | `02-reasoning-engine/next-investigation.md`, open-decision approval | Next-action output with available graph context | Verify actions include graph-supported timing/context or an explicitly unresolved limitation. |
| Accept incomplete couple findings; unknown is not negative. | Scenario constraints; vignette section | Node/edge matching and graph condition semantics do not currently define patient absence as negative. | `01-domain/patient-case-model.md`, `01-domain/clinical-safety-model.md`, `02-reasoning-engine/graph-evaluation.md` | Three-valued or richer case-field state | Change an unstated finding and verify it remains unknown, not normal/negative. |
| Use a graph data file. | Part 2, item 1 | Complete `nodes`, `edges`, `logical_groups`, and metadata in the authoritative JSON. | `01-domain/graph-contract.md` | Graph loader and validator | Load graph and verify all approved graph structures are preserved and count no longer pruned. |
| Cover hormone-axis and all vignette causes sufficiently. | Part 2, item 1 | Complete graph node and edge coverage is the authoritative source. | `01-domain/graph-contract.md`, `02-reasoning-engine/graph-evaluation.md` | Generic graph traversal | Validate every graph node/edge is retained and vignette concepts map through approved input semantics. |
| Cite every graph edge to an opened passage and retain conditions. | Part 2, item 1 | Evidence array and optional `conditions` arrays. | `01-domain/graph-contract.md`, `06-quality-and-delivery/validation-and-safety.md` | Graph validation and source trace | For a sample edge set, resolve each evidence locator and verify condition fields. |
| Load a vignette or enter couple findings. | Part 2, item 2 | Graph concepts map to case information through approved model rules. | `01-domain/patient-case-model.md`, `04-frontend/case-entry-and-vignettes.md`, `03-backend/api-contract.md` | Vignette loader, Angular case form, case API | Load each vignette and allow direct finding changes. |
| Show findings for and against, missing information, and next actions. | Part 2, item 2 | Edge sources/targets, conditions, evidence, and investigation relationships. | `02-reasoning-engine/graph-evaluation.md`, `02-reasoning-engine/explainable-output.md`, `04-frontend/results-and-explainability.md` | Evidence breakdown, missing-data analysis, action UI | Candidate output includes support, contrary/missing data, and source-linked actions. |
| Update ranking and actions after findings change. | Part 2, item 2 | Graph conditions and edge traversal enable reevaluation. | `02-reasoning-engine/graph-evaluation.md`, `03-backend/api-contract.md`, `04-frontend/results-and-explainability.md` | Re-evaluation endpoint and reactive UI | Modify one finding and verify candidate/action output changes without restart. |
| Enter laboratory values with value, unit, and reference range. | Part 2, item 2; Practical; vignettes | Lab analyte nodes remain distinct from findings and diagnoses. | `01-domain/patient-case-model.md`, `04-frontend/case-entry-and-vignettes.md` | Lab input and comparison logic | Add equivalent and mismatched units/ranges and verify reporting against clinic ranges. |
| Start locally with one README command on CPU-only laptop. | Part 2, item 2; Practical | Not graph-specific. | `03-backend/runtime-and-architecture.md`, `05-reporting/delivery-artifacts.md`, `06-quality-and-delivery/validation-and-safety.md` | Spring Boot/Angular local startup scripts | Clean environment follows README and reaches app with one command workflow. |
| Work on Mac/Linux with current Chrome, Firefox or Safari. | Part 2, item 2 | Not graph-specific. | `04-frontend/application-architecture.md`, `05-reporting/delivery-artifacts.md`, `06-quality-and-delivery/validation-and-safety.md` | Standard Angular browser app | Run clean-browser smoke tests on available targets. |
| Save app-independent output for all seven vignettes. | Part 2, item 3 | Every vignette must be traceable to graph concepts and evidence. | `05-reporting/result-export.md`, `06-quality-and-delivery/vignette-validation.md` | Export files and stored vignette reports | Verify seven readable result artifacts exist and match app output. |
| Produce one graph or hormonal-subgraph figure. | Part 2, item 4 | Complete graph or a documented hormonal subset for the figure. | `05-reporting/delivery-artifacts.md` | Figure source/rendered asset | Verify one figure is included and traceable to graph IDs. |
| Write a 900-word-or-less explanation of graph, ranking, next action and uncertainty. | Part 2, item 5 | Graph evidence and reasoning structures. | `05-reporting/delivery-artifacts.md`, `06-quality-and-delivery/acceptance-criteria.md` | Documentation and write-up artifact | Verify write-up limit and coverage of construction, ranking, actions and vignette uncertainty. |
| Run all seven supplied vignettes. | Patient vignettes | Graph concepts are used without assumptions for unstated findings. | `04-frontend/case-entry-and-vignettes.md`, `06-quality-and-delivery/vignette-validation.md` | Vignette fixtures and runner | Execute and save one result set for each numbered vignette. |
| Use no text mining, training or calibrated probabilities. | Part 2 after vignette table | Graph evidence and relationship descriptions must support explanation. | `02-reasoning-engine/ranking-methodology.md` | Deterministic or explicitly defined explained ordering | Verify no probability model or text mining/training dependency is required. |
| Hand in app, graph, code, README, vignette outputs, figure, and write-up. | Hand in | Authoritative graph JSON must remain available and used. | `05-reporting/delivery-artifacts.md`, `06-quality-and-delivery/acceptance-criteria.md` | Repository/archive deliverables | Review hand-in package against the explicit checklist. |
| Disclose tools and AI assistants used, if applicable. | Practical | Not graph-specific. | `05-reporting/delivery-artifacts.md` | README or hand-in disclosure | Verify disclosure is included if AI tools were used. |

## Vignette Coverage

| Vignette | Task-stated facts | Primary graph areas to be mapped in domain specification |
|---|---|---|
| 1 | Irregular cycles, acne, excess hair growth, BMI 31, normal semen result, PCOM, raised testosterone. | Menstrual pattern, clinical/biochemical hyperandrogenism, PCOM, PCOS, testosterone, pelvic ultrasound, partner semen assessment. |
| 2 | 8 months amenorrhea, high exercise, BMI 18, negative pregnancy test, low LH/FSH/estradiol, normal prolactin/TSH, normal semen result. | Amenorrhea, energy/weight context, FHA mechanism, GnRH/LH/FSH/estradiol, prolactin/thyroid investigations, semen assessment. |
| 3 | Irregular periods, galactorrhea, tiredness/weight gain/cold sensitivity, mildly raised prolactin, normal semen result. | Prolactin measurement/result, hyperprolactinemia, galactorrhea, thyroid differential, menstrual/ovulatory context, possible pituitary cause. |
| 4 | Age 38, shortened cycles, low AMH, day-3 raised FSH, AFC 4, partner untested. | Ovarian reserve assessment, diminished ovarian reserve, POI, partner semen unknown. |
| 5 | Regular cycles, ovulation confirmed, chlamydia history, ectopic history, normal semen result. | Tubal risk/history, tubal patency assessment, male and ovulatory exclusions, unexplained infertility eligibility. |
| 6 | Regular cycles, ovulation confirmed, open tubes, cavity-bulging fibroid, normal semen result. | Ovulation assessment, uterine structural finding, tubal patency, uterine domain for unexplained infertility. |
| 7 | Regular cycles, ovulation confirmed, severe dysmenorrhea, deep dyspareunia, normal AMH, open tubes, partner untested. | Endometriosis symptoms, imaging limits, unexplained infertility exclusion requirements, partner semen unknown. |

## Future Implementation Components

- **Graph loader/validator**: loads the complete approved JSON and verifies references and evidence.
- **Case model/API**: preserves patient/partner findings and unknown states.
- **Generic reasoning engine**: traverses graph edges, evaluates conditions/groups, and builds explainable evidence.
- **Differential ranking component**: candidate ordering only after an approved methodology decision.
- **Next-action component**: graph-supported action prioritization after a separate approved prioritization decision.
- **Angular debugger UI**: case entry, vignette loading, candidate/evidence/action views.
- **Reporting/export component**: app-independent vignette results and delivery artifacts.
