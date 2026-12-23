# Next-Step Prioritization

**Status: Approved**

## 1. Purpose and scope

This specification defines how the application identifies, organizes, and presents potentially relevant further investigations or next clinical actions for an infertility case.

It converts graph-supported unresolved or unassessed evaluation context into potentially relevant investigation suggestions. It does not prescribe a medical test sequence, determine urgency, or replace the doctor's judgment.

The stages remain separate:

- Graph evaluation determines which concepts are satisfied, not satisfied, indeterminate, not evaluable, or unsupported.
- Differential ranking organizes provisional candidate explanations.
- Next-step prioritization identifies and organizes further investigations that may clarify graph concepts or candidate evaluations.

## 2. Graph-driven investigation discovery

The graph defines eight investigation nodes:

- `ANDROGEN_ASSESSMENT`
- `OVARIAN_RESERVE_ASSESSMENT`
- `OVULATION_ASSESSMENT`
- `PELVIC_ULTRASOUND`
- `PROLACTIN_MEASUREMENT`
- `SEMEN_ANALYSIS`
- `THYROID_FUNCTION_ASSESSMENT`
- `TUBAL_PATENCY_ASSESSMENT`

The graph has fourteen directed edges of type `assesses`:

| Edge | Investigation source | Target concept |
|---|---|---|
| E002 | `OVULATION_ASSESSMENT` | `OVULATION` |
| E018 | `ANDROGEN_ASSESSMENT` | `BIOCHEMICAL_HYPERANDROGENISM` |
| E019 | `PELVIC_ULTRASOUND` | `POLYCYSTIC_OVARIAN_MORPHOLOGY` |
| E021 | `ANDROGEN_ASSESSMENT` | `CONGENITAL_ADRENAL_HYPERPLASIA` |
| E024 | `PROLACTIN_MEASUREMENT` | `PROLACTIN` |
| E025 | `PROLACTIN_MEASUREMENT` | `HYPERPROLACTINEMIA` |
| E032 | `THYROID_FUNCTION_ASSESSMENT` | `THYROID_DYSFUNCTION` |
| E033 | `THYROID_FUNCTION_ASSESSMENT` | `TSH` |
| E039 | `OVARIAN_RESERVE_ASSESSMENT` | `DIMINISHED_OVARIAN_RESERVE` |
| E040 | `PELVIC_ULTRASOUND` | `UTERINE_STRUCTURAL_FINDING` |
| E041 | `TUBAL_PATENCY_ASSESSMENT` | `TUBAL_FACTOR_INFERTILITY` |
| E042 | `SEMEN_ANALYSIS` | `MALE_FACTOR_INFERTILITY` |
| E043 | `PELVIC_ULTRASOUND` | `ENDOMETRIOSIS` |
| E051 | `TUBAL_PATENCY_ASSESSMENT` | `FALLOPIAN_TUBES` |

Investigation discovery shall use reverse lookup conceptually: start with an unresolved or relevant target node and find incoming edges whose source is an investigation node. Reverse lookup identifies candidate investigations for consideration; it does not reverse graph edge meaning.

Example: an indeterminate `OVULATION` evaluation has an incoming `assesses` edge E002 from `OVULATION_ASSESSMENT`. The source investigation can be discovered from the target concept. The original direction remains `OVULATION_ASSESSMENT -> OVULATION`.

The investigation must not be presented merely because an incoming edge exists. It requires approved graph meaning, case and subject applicability, and an unresolved or relevant evaluation purpose.

## 3. Relevance determination

An investigation may be presented as relevant only when all relevant conditions below are established or explicitly marked by an approved mapping:

1. A directed graph edge connects an investigation node to a relevant concept.
2. The graph edge's `assesses` meaning and description permit the proposed use.
3. The target concept is relevant to the current candidate or unresolved finding.
4. The subject is approved for that investigation.
5. The clinical-input mapping establishes what result or finding remains missing or unclear.
6. The evaluation state makes additional assessment potentially useful.
7. The edge and target context do not conflict with graph limitations or explicit scope.

The application shall not present an investigation solely because:

- the investigation node exists;
- an `assesses` edge exists;
- a candidate node exists;
- a finding is missing;
- an investigation has not been performed, except under Section 3.0;
- a candidate is in the graph-supported provisional group.

### 3.0 Partner evaluation rule (approved 2026-12-23)

One approved exception opens a target that no finding made relevant. It is stored on edge E042 in `investigation-target-mappings-v1.json` (version 1.1.0) and applies only when all of these hold:

1. The case contains a semen analysis record attributed to the Male partner (partner two), the only partner E042 applies to (GES-048; amended 2026-12-23, TASK-037).
2. No record for that partner states that a semen analysis was performed, reported or has a result, or that it does not apply.
3. The couple's time trying to conceive is recorded, which places the case in an infertility evaluation.

`MALE_FACTOR_INFERTILITY` then becomes an open question for that partner with the basis `PARTNER_EVALUATION`. Section 4 still governs the suggestion: unanswered applicability gives none, and unknown applicability requires clarification. The rule does not make male-factor infertility a candidate and says nothing about its likelihood. It applies to no other investigation.

Source support: SRC-004 PDF p. 2, statements 1 and 2 (concurrent assessment of both partners; one or more semen analyses in the initial evaluation), as cited on E042; also SRC-003 printed p. 1027 and SRC-006 p. 13.

### 3.1 Relevance classes

The version-one model recognizes:

| Class | Meaning |
|---|---|
| **Potentially relevant** | Approved graph context and case applicability establish a potentially useful assessment for an unresolved or relevant concept. |
| **Applicability clarification required** | The graph relationship exists, but subject, mapping, or case applicability cannot yet be established. |
| **Already assessed** | A relevant investigation record and applicable result are present. |
| **Known not applicable** | Approved context establishes that the investigation does not apply to the relevant subject or context. |
| **Unsupported or unresolved** | The relationship or mapping cannot support patient-specific investigation relevance under approved semantics. |

These classes do not imply urgency or diagnostic priority.

Already assessed investigations shall remain visible as completed context. They shall not automatically produce a repeat suggestion.

Known not applicable shall be contextual information only. It shall not be listed as potentially relevant or as requiring applicability clarification.

Unknown applicability shall be classified as Applicability clarification required.

## 4. Applicability, performance, result availability, and result information state

Investigation status is represented by four independent dimensions. They shall not be merged into one positive/negative/unknown label.

### 4.1 Applicability

| Applicability | Meaning |
|---|---|
| Applicable | Approved graph meaning, subject, and clinical mapping establish that the investigation applies. |
| Known not applicable | Approved context establishes that the investigation does not apply. |
| Applicability unknown or unresolved | It cannot be established whether the investigation applies. |

Known not applicable shall not become Potentially relevant or Applicability clarification required.
Applicability unknown or unresolved shall become Applicability clarification required.

### 4.2 Performance

| Performance | Meaning |
|---|---|
| Performed | The investigation was recorded as performed. |
| Not performed | The investigation was recorded as not performed. |
| Performance unknown or not recorded | The record does not establish whether it was performed. |

Performance shall remain separate from result availability.

### 4.3 Result availability

| Availability | Meaning |
|---|---|
| Result/report available and recorded | A report or finding has been supplied. |
| Performed, report unavailable | Performance is established, but no result/report was supplied or retrieved. |
| No result record available | No result record exists; performance may be known or unknown. |
| Result availability cannot be established | The source does not establish whether a result/report is available. |

Availability describes whether a report or result record exists. It does not describe whether the result is positive, negative, unknown, missing, not assessed, or not applicable.

### 4.4 Result information state

When a result or clinical finding is represented, preserve the existing six clinical information states:

| Result information state | Meaning |
|---|---|
| Positive | The recorded result is explicitly positive under an approved result mapping. |
| Negative | The recorded result is explicitly negative under an approved result mapping. |
| Unknown | The report or finding exists, but the result is explicitly unknown. |
| Missing | No result value or state was supplied. |
| Not assessed | The investigation or finding was not performed or reported as assessed. |
| Not applicable | The investigation or result does not apply to the approved subject or context. |

Other typed result values may be preserved only when an approved mapping supports them.

The following table illustrates independent combinations:

| Applicability | Performance | Availability | Information state |
|---|---|---|---|
| Applicable | Performed | Available | Positive |
| Applicable | Performed | Available | Unknown |
| Applicable | Performed | Report unavailable | Missing/unavailable context, not negative |
| Applicable | Not performed | No result record | Not assessed |
| Applicable | Unknown | No result record | Performance and result remain unknown |
| Known not applicable | Not performed | No result record | Not applicable |

These combinations are illustrative, not exhaustive.

An investigation can be performed and its report available while the recorded result is explicitly unknown. It can also be performed while the report is unavailable; performance is established, but no usable clinical result exists.

Availability alone does not establish clinical interpretability.

An already assessed investigation shall not be repeated automatically.

## 5. Repeat testing and validity

The current graph provides limited timing and test-context descriptions, including ovulation timing, FSH cycle timing, thyroid symptom context, tubal method context, and imaging limitations.

The graph and approved specifications do not establish complete:

- retest intervals;
- result validity windows;
- cycle timing rules for every test;
- assay-specific repeat rules;
- result ageing or expiry;
- when a normal or negative prior result requires repetition.

Accordingly:

- the engine shall not recommend repeat testing by default;
- it shall preserve collection date and timing context where available;
- it shall preserve timing or validity as unresolved context where timing or validity is not established;
- it shall not classify an unresolved timing or method issue as unknown applicability unless the graph or approved mapping genuinely leaves applicability unknown;
- it shall not infer that an old or missing result is invalid;
- it shall not invent a retest threshold or cycle rule.

Graph prose, evidence summaries, thresholds, and clinical instructions remain descriptive in version 1. They shall not become executable investigation-selection, applicability, timing, validity, or repeat-testing rules. Executable applicability or timing rules require explicitly structured graph information and approved semantics through a future graph and specification change.

## 6. Partner and couple attribution

Every investigation suggestion shall retain one subject category:

- partner one;
- partner two;
- couple collectively.

Subject attribution shall not be inferred from partner position or investigation node type.

Semen analysis applies to the partner who supplied or was assessed, not to the other partner by default.

An investigation for one partner shall not be suggested based solely on findings from the other partner unless an approved graph relationship and clinical mapping establish the relevance.

Couple-level context may make an investigation generally relevant, but the investigation record shall remain partner-specific or couple-specific according to the approved subject mapping.

## 7. Investigation presentation

A potentially relevant investigation result shall include:

- investigation node identity and name;
- relevant assessed target node;
- candidate or unresolved finding that makes the target relevant;
- original graph edge identifier and source-to-target direction;
- graph relationship description;
- embedded evidence references and locators;
- subject attribution;
- applicability state;
- performance state;
- result availability;
- result information state;
- available result and method context;
- missing information or applicability limitation;
- whether the suggestion is potentially relevant or requires applicability clarification;
- indication that the result is provisional and does not prescribe action.

The output shall not expose an unexplained score or probability.

## 8. Grouping and parallel presentation

Version-one next-step presentation shall use parallel or equally positioned suggestions unless a clinically meaningful sequence is separately approved.

The graph does not establish a complete cost, invasiveness, urgency, timing, or treatment policy table. It also does not establish a universal clinical priority for investigation groups.

Presentation groups may be limited to:

1. Potentially relevant investigations.
2. Investigations requiring applicability clarification.
3. Already assessed investigations with recorded findings.
4. Unsupported or unresolved investigation relationships.
5. Known not applicable investigations, where contextual display is useful.

Already assessed investigations, known not applicable investigations, and unsupported relationships are contextual rather than additional priority tiers.

Stable display order within a category shall not imply clinical priority or sequence.

Known not applicable investigations shall not appear in the potentially relevant or applicability-clarification groups.

### 8.1 Graph coverage overview

The version-one graph coverage overview is a lightweight set view over graph-defined `assesses` relationships. It is not a clinically validated minimum-test panel.

The overview shall:

1. identify relevant unresolved target concepts for the case;
2. identify eligible incoming `assesses` edges whose source is an investigation node;
3. show all relevant target concepts assessed by each investigation;
4. present one investigation node once while retaining each source-to-target edge and evidence reference;
5. enumerate graph-defined combinations of investigation nodes that cover the unresolved target set;
6. identify the smallest combinations by number of distinct investigation nodes;
7. present equally small alternatives as tied alternatives;
8. use only unresolved targets that have approved eligible graph relationships and mappings.

An unresolved target is not automatically included merely because it is a graph diagnosis or condition. It shall be relevant through graph evaluation and approved case context.

A graph-defined coverage set shall count an investigation node once regardless of how many target concepts it assesses.

Already performed investigations count toward graph coverage only when:

- applicability is established;
- the result/report is available;
- the approved result mapping supplies usable information for the relevant target.

Performed investigations with unavailable reports do not cover the target.
Not performed investigations do not cover the target.
Unknown performance or applicability does not count as coverage.

The graph currently provides these one-to-many investigation relationships:

- `PELVIC_ULTRASOUND` -> `POLYCYSTIC_OVARIAN_MORPHOLOGY`, `UTERINE_STRUCTURAL_FINDING`, and `ENDOMETRIOSIS` through E019, E040, and E043.
- `ANDROGEN_ASSESSMENT` -> `BIOCHEMICAL_HYPERANDROGENISM` and `CONGENITAL_ADRENAL_HYPERPLASIA` through E018 and E021.
- `PROLACTIN_MEASUREMENT` -> `PROLACTIN` and `HYPERPROLACTINEMIA` through E024 and E025.
- `THYROID_FUNCTION_ASSESSMENT` -> `THYROID_DYSFUNCTION` and `TSH` through E032 and E033.
- `TUBAL_PATENCY_ASSESSMENT` -> `TUBAL_FACTOR_INFERTILITY` and `FALLOPIAN_TUBES` through E041 and E051.
- `OVULATION_ASSESSMENT`, `SEMEN_ANALYSIS`, and `OVARIAN_RESERVE_ASSESSMENT` assess `OVULATION`, `MALE_FACTOR_INFERTILITY`, and `DIMINISHED_OVARIAN_RESERVE` respectively.

These structures are a graph coverage map, not a clinical minimum panel or recommended test set.

The mechanism shall remain deterministic and lightweight:

- enumerate only subsets relevant to the currently unresolved targets;
- count distinct investigation nodes;
- discard sets that do not cover all currently relevant unresolved targets;
- select the smallest node-count sets;
- mark equally small sets as tied alternatives;
- do not add cost, invasiveness, urgency, probability, or invented weights.

If no graph-defined combination covers the relevant unresolved targets, the overview shall state that no complete graph coverage combination is available.

If the graph has no useful one-to-many coverage, or if required mappings make the target coverage unsupported, the overview shall report that coverage cannot be established rather than manufacturing a panel.

## 9. Discovery of relevant actions

The engine shall perform reverse lookup from relevant indeterminate, missing, or candidate concepts to incoming `assesses` edges.

It shall use the original graph evidence and preserve source-to-target direction.

Example output must identify both:

- the source investigation, such as `OVULATION_ASSESSMENT`;
- the target concept, such as `OVULATION`;
- E002 and its evidence.

The application shall not state that OVULATION causes or produces OVULATION_ASSESSMENT merely because it performs reverse lookup.

The same investigation may assess multiple targets. It shall be shown once per approved investigation action with separate target relationships and evidence.

The engine shall not merge duplicate relationships from:

- repeated findings;
- the same investigation assessing the same target through multiple equivalent records;
- separate but correlated graph paths.

## 10. Avoiding unsupported recommendations

The engine shall not:

- present every graph investigation;
- present an investigation because an investigation node exists;
- infer a medical indication from a relationship label alone;
- convert graph prose thresholds or clinical instructions into executable test rules;
- invent timing, urgency, invasiveness, cost, or repeat interval;
- infer partner applicability from partner position;
- recommend a repeat test automatically;
- suggest an investigation for a target that is known not to apply;
- present a negative, unknown, or missing result as established disease or normality.

## 10.1 Investigation result interpretation

An investigation result shall affect a graph concept only through an approved clinical-input mapping and the graph-evaluation semantics for the relevant target.

The engine shall not infer that:

- a positive result automatically establishes the target concept;
- a negative result automatically excludes the target concept or candidate;
- a normal result is known when no result is recorded;
- completion or performance of an investigation establishes a finding;
- a laboratory, imaging, or other investigation has a universal result interpretation not established by the graph and approved mappings.

Positive and negative investigation results shall produce satisfied or not-satisfied graph evaluation outcomes only where the approved mapping and graph relationship establish that effect. Otherwise they shall remain indeterminate or unsupported.

The graph's existing evaluation outcomes—satisfied, not satisfied, indeterminate, not evaluable, and unsupported or unresolved—remain authoritative.

## 11. Functional requirements

| ID | Requirement | Status / trace |
|---|---|---|
| NSP-001 | The engine shall discover potentially relevant investigations through graph-defined incoming `assesses` relationships from a relevant target concept. | Established; graph contract and assignment |
| NSP-002 | Reverse lookup shall preserve the original investigation-to-target edge direction and meaning. | Established; graph directionality |
| NSP-003 | An investigation shall not be presented merely because it is a graph node or because an `assesses` edge exists. | Established; graph-evaluation safety |
| NSP-004 | Investigation relevance shall require approved graph meaning, target relevance, subject attribution, clinical-input mapping, and evaluation state. | Established; graph-evaluation and case models |
| NSP-005 | The engine shall distinguish Potentially relevant, Applicability clarification required, Already assessed, Known not applicable, and Unsupported or unresolved investigation presentation classes. | Resolved by this update |
| NSP-006 | Investigation applicability, performance, result availability, and result information state shall remain separate and shall not be inferred from one another. | Established; Constitution Article IV |
| NSP-007 | Already assessed investigations shall retain their recorded applicability, performance, method, availability, information state, and timing context where available. | Established; clinical-input model |
| NSP-008 | The engine shall not recommend repeating an investigation automatically. | Resolved safety rule; graph lacks repeat rules |
| NSP-009 | Repeat-testing applicability shall remain unresolved unless a future approved semantic rule establishes timing or validity. | Established unresolved scope |
| NSP-010 | Investigation suggestions shall retain partner one, partner two, or couple subject attribution. | Established; patient and couple case model |
| NSP-011 | The engine shall not infer investigation subject from partner position or another partner's findings. | Established; case model |
| NSP-012 | The engine shall deduplicate equivalent suggestions for the same investigation and target while preserving separate supported target relationships. | Resolved safety requirement |
| NSP-013 | The engine shall not assign urgency, clinical priority, cost, invasiveness, or sequence without an approved framework. | Established; Constitution Article V |
| NSP-014 | Version-one suggestions may be presented together as parallel or equally positioned actions. | Established version-one presentation |
| NSP-015 | Stable display order shall not imply clinical priority or sequence. | Established presentation safety |
| NSP-016 | Every suggestion shall identify the target concept, candidate or unresolved finding, edge, evidence, subject, and state limitations. | Established; `REQ-012`, `REQ-013` |
| NSP-017 | Unsupported or unmapped investigation relationships shall remain traceable but shall not become relevant suggestions. | Established; graph-evaluation semantics |
| NSP-018 | The engine shall not execute graph prose thresholds or clinical instructions as test eligibility rules. | Established; graph prose decision |
| NSP-019 | The engine shall reevaluate investigation relevance when relevant case findings or assessment states change. | Established; `REQ-014` |
| NSP-020 | The engine shall not present an investigation as necessary without approved graph meaning and relevance. | Established safety rule |
| NSP-021 | The graph coverage overview shall identify currently relevant unresolved target concepts and eligible incoming `assesses` relationships. | Resolved lightweight graph-coverage rule |
| NSP-022 | The coverage overview shall present the same investigation once and retain every relevant target, edge, and evidence reference. | Resolved lightweight graph-coverage rule |
| NSP-023 | The coverage overview shall enumerate graph-defined combinations that cover the relevant unresolved target set and select only the smallest distinct-investigation-node sets. | Resolved lightweight graph-coverage rule |
| NSP-024 | Equally small graph coverage alternatives shall remain tied and shall not receive invented priority or ranking. | Resolved lightweight graph-coverage rule |
| NSP-025 | Graph coverage shall not be described as clinically optimal or the fewest clinically necessary tests. | Established safety boundary |
| NSP-026 | A performed investigation with a result/report unavailable shall not count as coverage of a target. | Resolved lightweight graph-coverage rule |
| NSP-027 | A not-performed investigation or unknown-performance investigation shall not count as graph coverage. | Resolved lightweight graph-coverage rule |
| NSP-028 | An already performed investigation shall count as coverage only when applicable and its approved result mapping establishes usable information for the target. | Resolved lightweight graph-coverage rule |
| NSP-029 | Investigation positive or negative result states shall affect a target only through an approved clinical-input mapping and graph-evaluation semantics. | Established; graph-evaluation semantics |
| NSP-030 | Known not applicable investigations shall remain contextual and shall not be Potentially relevant or Applicability clarification required. | Resolved by this update |
| NSP-031 | A semen analysis not yet done for the partner named as its provider shall be suggested only under Section 3.0, attributed to that partner, and without implying male-factor infertility. | Project Owner decision, 2026-12-23; SRC-004 through E042 |

## 12. Acceptance criteria

1. A relevant indeterminate `OVULATION` concept discovers `OVULATION_ASSESSMENT` through reverse lookup from E002 and preserves the original edge direction. **NSP-001, NSP-002**
2. `SEMEN_ANALYSIS` may be discovered for male-factor evaluation through E042, but for an unassessed partner only under Section 3.0. **NSP-003, NSP-004, NSP-010, NSP-031**
3. An investigation node without an incoming `assesses` relationship to the relevant unresolved concept is not suggested. **NSP-001, NSP-003**
4. An unsupported or unmapped `assesses` relationship remains traceable but does not produce a relevant suggestion. **NSP-017**
5. A missing `OVULATION_ASSESSMENT` result for an indeterminate ovulation concept may be Potentially relevant only when the graph and mapping establish applicability. **NSP-004, NSP-005**
6. An explicitly unknown investigation result remains Unknown and is not converted to negative or normal. **NSP-006**
7. A missing result and a not-assessed investigation remain distinct. **NSP-006**
8. A known not-applicable investigation is displayed only as contextual information or omitted, never as Potentially relevant or Applicability clarification required. **NSP-005, NSP-030**
9. A recorded result is shown as Already assessed and does not create an automatic repeat suggestion. **NSP-007, NSP-008**
10. An old or valid-looking result with no approved retest rule does not trigger repeat testing. **NSP-008, NSP-009**
11. One investigation that assesses multiple targets is shown once with separate target traceability. **NSP-012, NSP-016**
12. The same target and investigation discovered through duplicate case records is deduplicated without merging separate evidence records. **NSP-012**
13. A partner-one finding does not create a semen-analysis suggestion for partner two unless the approved subject mapping establishes it. **NSP-010, NSP-011**
14. A couple-level finding is not assigned to a partner unless the source mapping establishes individual applicability. **NSP-010, NSP-011**
15. Suggestions are presented as Potentially relevant or parallel with no urgency score or clinical priority rank. **NSP-013, NSP-014, NSP-015**
16. Each suggestion identifies the target node, candidate or unresolved finding, edge, evidence, subject, and present state. **NSP-016**
17. Graph prose thresholds or method instructions are displayed as context and not executed as new test-eligibility rules. **NSP-018**
18. Changing a finding from missing to explicitly negative updates investigation relevance without presenting the negative state as disease or normality. **NSP-006, NSP-019**
19. No graph investigation is suggested solely because it exists, a candidate exists, or a field is missing. **NSP-003, NSP-020**
20. A performed investigation with an unavailable report retains Performed plus result unavailable and is not presented as already producing a recorded result. **NSP-006, NSP-007**
21. A not-performed investigation has no result; it is not changed to negative or normal. **NSP-006, NSP-008**
22. Unknown performance status remains distinct from not performed and missing result. **NSP-006**
23. A recorded result explicitly unknown remains Unknown and is not treated as missing, negative, or normal. **NSP-006, NSP-029**
24. A missing or unrecorded result is not inferred from a known not-applicable or not-performed investigation. **NSP-006, NSP-030**
25. A positive investigation result creates graph support only under an approved mapping and graph-evaluation semantics. **NSP-029**
26. A negative investigation result does not exclude a target or candidate unless an approved graph relationship or semantic rule establishes that meaning. **NSP-029**
27. The coverage overview identifies relevant unresolved targets and lists one investigation once with every relevant assessed target and edge retained. **NSP-021, NSP-022**
28. The coverage overview enumerates equally small alternative graph investigation sets and shows them as tied alternatives. **NSP-023, NSP-024**
29. A performed investigation with an unavailable report does not count as target coverage. **NSP-026, NSP-028**
30. A not-performed or unknown-performance investigation does not count as target coverage. **NSP-027**
31. An already assessed investigation counts toward coverage only with applicable approved result mapping and usable information for the target. **NSP-028**
32. The coverage overview does not claim that graph-minimal sets are clinically optimal minimum test panels. **NSP-025**
33. A performed investigation with an available positive result retains Performed, Available, and Positive independently. **NSP-006, NSP-007, NSP-029**
34. A performed investigation with an available explicitly unknown result retains Performed, Available, and Unknown without assuming normality or usability. **NSP-006, NSP-007, NSP-029**
35. A performed investigation with a report unavailable retains Performed, Report unavailable, and Missing/unavailable result context rather than a clinical result. **NSP-006, NSP-026**
36. A not-performed investigation retains Not performed and No result record, with Not assessed as the result information state rather than Negative. **NSP-006, NSP-008**
37. Unknown performance with no established result availability retains Unknown performance and unknown/indeterminate availability, not a negative result. **NSP-006, NSP-027**
38. An unresolved timing or method issue remains separate from applicability; only genuinely unknown applicability becomes Applicability clarification required. **NSP-004, NSP-005, NSP-009**
39. Graph prose about timing or validity is displayed as context and is never executed as an eligibility or repeat rule. **NSP-018, NSP-009**
40. With trying duration recorded and a semen analysis record "not performed, applicable" for the Male partner, one suggestion names him, and male-factor infertility is not a candidate. Without the record, with it only under the Female partner, without the trying duration, or with a performed, reported or not applicable semen analysis for that partner, there is none. **NSP-031**

## 13. Prioritization and sequencing

The assignment requires next actions, including parallel actions where applicable, and asks how few tests can clarify or rule out causes. It does not supply a complete cost, invasiveness, or clinical priority model.

Therefore, version-one prioritization shall mean:

- graph-relevant discovery;
- presentation category;
- explicit scope and limitation;
- parallel or equally positioned grouping.

It shall not mean:

- urgency;
- disease importance;
- cost minimization based on invented factors;
- invasive-versus-noninvasive ranking;
- patient-specific probability;
- arbitrary test sequence.

Clinical sequencing requires explicit approved graph semantics or a future clinical policy. It is unresolved until that approval exists.

## 14. Unresolved decisions

### Resolved by this specification

- Investigation discovery uses reverse lookup over incoming `assesses` edges.
- Original edge direction remains source investigation to target concept.
- Eight investigation nodes and fourteen `assesses` edges are available for discovery.
- Version-one suggestions may be parallel or equally positioned.
- Repeat testing is not recommended automatically.
- Investigation subject and result states remain distinct.
- Applicability, performance, result availability, and result information state are separate dimensions.
- Known not applicable is contextual and is not Potentially relevant or Applicability clarification required.
- Unknown applicability is Applicability clarification required.
- Positive and negative results affect targets only through approved mappings and graph-evaluation semantics.
- The graph coverage overview is a deterministic graph coverage mechanism, not a clinical minimum-test recommendation.
- Equally small graph coverage alternatives remain tied.

### Deferred to another named specification

| Matter | Owner |
|---|---|
| Detailed investigation target and input mappings | `clinical-input-model.md` and future `frontend-workflows-input-and-results.md` |
| Investigation timing, assay validity, and cycle context | Clinical input model and future graph-evaluation or clinical policy specification |
| Detailed candidate effect on next investigations | `differential-ranking.md` |
| Candidate and action uncertainty wording | `explainability-and-clinical-safety.md` |
| Graph loading and structural compatibility | `graph-loading-and-validation.md` |
| Investigation result values and target mapping | `clinical-input-model.md` and future graph-evaluation or clinical mapping specification |

### Requires explicit user decision

1. Which `assesses` relationships have sufficient semantics for patient-specific investigation relevance.
2. Whether any future clinical sequence or cost/invasiveness framework is approved.
3. Whether an investigation-specific result value should be interpreted as satisfied, not satisfied, indeterminate, or unsupported.
4. Whether future structured investigation mappings can be approved to add applicability, timing, recency, validity, or repeat-testing semantics. Version-one graph prose remains descriptive and is not executable.

These decisions shall not be inferred from graph node existence or relationship label alone.

### Blocking approval or implementation

No unresolved item prevents drafting this version-one safety and discovery specification.

Implementation of patient-specific suggestions remains blocked until:

- the investigation-to-target mappings are approved;
- subject applicability is established;
- the exact relationship eligibility semantics are approved.

The absence of a clinical sequencing method does not block parallel version-one presentation, if no priority claim is made.

## 15. Traceability

| Requirement / section | Authority |
|---|---|
| Relevant next diagnostic actions | Assignment Scenario and Part 2; `REQ-012` |
| Parallel actions and cited reasons | Assignment Part 2; `REQ-012`, `REQ-013` |
| Missing findings remain unknown | Constitution Article IV; `REQ-004`, `REQ-011` |
| Complete graph and generic interpretation | Constitution Articles II–III; `REQ-007`, `REQ-008` |
| Partner and couple attribution | `REQ-003`; patient-and-couple case model |
| Reevaluation after changes | Assignment Part 2; `REQ-014` |
| No arbitrary urgency or probability | Constitution Article V; `REQ-015` |
| Investigation graph structure | Knowledge graph contract; current graph JSON |

### TASK-015 coverage limits

Coverage presentation distinguishes **existing assessment coverage** (applicable, performed, available result, and approved interpretation supplies usable target information), **potential graph coverage** (approved discovery mapping and established applicability identify an unperformed eligible investigation), and **investigation records requiring clarification** (including unavailable reports, unknown performance, and available results awaiting approved interpretation).

Potential graph coverage describes structural graph-linked investigation possibilities only. It does not establish a clinical recommendation, medical necessity, clinical optimality, result interpretability, or guaranteed ability to establish or exclude a target. All 14 result interpretations are BLOCKED in V1, so these results produce no target outcomes. Unknown performance is not not-performed; unknown applicability does not qualify as potential graph coverage. No automatic repeat suggestions are produced. Graph-minimal alternatives use approved discovery mappings and explicitly established unresolved targets; equal-size alternatives are ties, with no clinical optimality, urgency, necessity, or cost-efficiency claim.

The exact four authorization dimensions and effective discovery gate are specified in the Clinical Input Model and `investigation-target-mappings-v1.json`. E021 remains blocked absent an approved explicit suspicion representation; E032/E033 remain blocked while TASK-011 eligibility is UNRESOLVED.

This amendment is accepted by the Project Owner; the base specification approval history is retained.
