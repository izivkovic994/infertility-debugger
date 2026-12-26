# Next-Step Prioritization

**Status: Approved**

**Amended on 2026-12-24** by the Project Owner: one investigation status per open question (Sections 3 to 5, 7 and 8). Implemented with TASK-041 to TASK-049. Release 0.1.0 still behaves as described before it. Section 16 holds the amendment record.

**Amended on 2026-12-26** by the Project Owner: when an investigation is relevant, and which records allow a suggestion (Sections 2, 3, 4.1, 8, 14 and 16.6). A missing or unknown record no longer hides a suggestion. Implemented with TASK-058 to TASK-068; see the [amendment record](reference-range-and-next-step-amendment.md).

## 1. Purpose and scope

This specification defines how the application identifies, organizes, and presents potentially relevant further investigations or next clinical actions for an infertility case.

It converts graph-supported unresolved or unassessed evaluation context into potentially relevant investigation suggestions. It does not prescribe a medical test sequence, determine urgency, or replace the doctor's judgment.

The stages remain separate:

- Graph evaluation determines which concepts are satisfied, not satisfied, indeterminate, not evaluable, or unsupported.
- Differential ranking organizes provisional candidate explanations.
- Next-step prioritization identifies and organizes further investigations that may clarify graph concepts or candidate evaluations.

## 2. Graph-driven investigation discovery

The graph defines ten investigation nodes:

- `ANDROGEN_ASSESSMENT`
- `GONADOTROPIN_MEASUREMENT` (FSH and LH)
- `HYDROXYPROGESTERONE_MEASUREMENT`
- `OVARIAN_RESERVE_ASSESSMENT`
- `OVULATION_ASSESSMENT`
- `PELVIC_ULTRASOUND`
- `PROLACTIN_MEASUREMENT`
- `SEMEN_ANALYSIS`
- `THYROID_FUNCTION_ASSESSMENT`
- `TUBAL_PATENCY_ASSESSMENT`

The graph has thirteen directed edges of type `assesses`. The mapping catalog states the relevance rule of each (Section 3).

| Edge | Investigation source | Target concept | Relevance rule |
|---|---|---|---|
| E002 | `OVULATION_ASSESSMENT` | `OVULATION` | None; context only |
| E018 | `ANDROGEN_ASSESSMENT` | `BIOCHEMICAL_HYPERANDROGENISM` | Open cause |
| E019 | `PELVIC_ULTRASOUND` | `POLYCYSTIC_OVARIAN_MORPHOLOGY` | Open cause |
| E025 | `PROLACTIN_MEASUREMENT` | `HYPERPROLACTINEMIA` | Listed cause; also indicated by galactorrhea (E060) while no prolactin result is recorded |
| E032 | `THYROID_FUNCTION_ASSESSMENT` | `THYROID_DYSFUNCTION` | Listed cause |
| E039 | `OVARIAN_RESERVE_ASSESSMENT` | `DIMINISHED_OVARIAN_RESERVE` | Open cause |
| E040 | `PELVIC_ULTRASOUND` | `UTERINE_STRUCTURAL_FINDING` | None; context only |
| E041 | `TUBAL_PATENCY_ASSESSMENT` | `TUBAL_FACTOR_INFERTILITY` | Open cause |
| E042 | `SEMEN_ANALYSIS` | `MALE_FACTOR_INFERTILITY` | Open cause |
| E043 | `PELVIC_ULTRASOUND` | `ENDOMETRIOSIS` | Open cause |
| E058 | `OVULATION_ASSESSMENT` | `OVULATORY_DYSFUNCTION` | Condition: periods recorded as irregular, or as other or ambiguous |
| E069 | `HYDROXYPROGESTERONE_MEASUREMENT` | `CONGENITAL_ADRENAL_HYPERPLASIA` | Condition: testosterone recorded as raised |
| E070 | `GONADOTROPIN_MEASUREMENT` | `OVULATORY_DYSFUNCTION` | Condition: periods recorded as irregular, infrequent or absent |

Investigation discovery shall use reverse lookup conceptually: start with an unresolved or relevant target node and find incoming edges whose source is an investigation node. Reverse lookup identifies candidate investigations for consideration; it does not reverse graph edge meaning.

Example: a supported `ENDOMETRIOSIS` candidate has an incoming `assesses` edge E043 from `PELVIC_ULTRASOUND`. The source investigation can be discovered from the target concept. The original direction remains `PELVIC_ULTRASOUND -> ENDOMETRIOSIS`.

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
- an investigation has not been performed or has no record, unless a relevance rule applies;
- records of an investigation contradict each other;
- a candidate is in the graph-supported provisional group.

**Relevance rules.** Section 3.1 of the [amendment record](reference-range-and-next-step-amendment.md#31-when-an-investigation-is-relevant) defines them. In short:

- **Open cause:** the investigation assesses a cause that is supported or to consider, or an open feature of such a cause.
- **Listed cause:** it assesses a cause that the graph lists for a supported cause or an established derived finding. One step only, and never from a question that is merely open.
- **Condition:** its relationship has its own condition, and the condition is satisfied.
- **Indication** (added by the approved correction of 2026-12-26): the catalog names a supporting relationship of the same target. It is satisfied for the partner, and no result of the investigation is recorded. Used only for prolactin measurement with galactorrhea (SRC-003 PDF p. 4). The symptom is not a result.

A test for one feature of a counted criterion is relevant only while that criterion is not met and the feature is open. A feature that does not count at the recorded age is not a missing feature: under 18 years the ultrasound for polycystic ovaries is not suggested for PCOS, while the androgen assessment can be. Without a usable age neither is suggested (Graph Evaluation Semantics Section 7.2). An ultrasound for another question, such as endometriosis, is not affected.

The androgen assessment and the ultrasound for ovarian morphology are withheld while FSH or estradiol is low (SRC-003 PDF p. 4). This affects no other investigation. The [amendment record](reference-range-and-next-step-amendment.md#35-withheld-tests) defines the behavior.

Every investigation that is relevant under these rules receives a status (Section 3.1). Being linked, or having a status, is not a suggestion. Only an Outstanding investigation is one.

### 3.0 Partner evaluation rule (approved 2026-12-23)

One approved exception opens a target that no finding made relevant. It is stored on edge E042 in `investigation-target-mappings-v1.json` and applies only when all of these hold (conditions 1 and 2 amended 2026-12-26):

1. The Male partner (partner two) is the subject, the only partner E042 applies to (GES-048). A semen analysis record is not needed.
2. His semen analysis records, if any, are neither Performed nor Not applicable under Section 3.1. Contradictory records therefore open the question, with the status Record unclear.
3. The couple's time trying to conceive is recorded, which places the case in an infertility evaluation.

`MALE_FACTOR_INFERTILITY` then becomes an open question for that partner with the basis `PARTNER_EVALUATION`. Section 3.1 governs the status, and only Outstanding is a suggestion. The text says "No record of this investigation.", never that it was not performed. The rule does not make male-factor infertility a candidate and says nothing about its likelihood. It applies to no other investigation.

Source support: SRC-004 PDF p. 2, statements 1 and 2 (concurrent assessment of both partners; one or more semen analyses in the initial evaluation), as cited on E042; also SRC-003 printed p. 1027 and SRC-006 p. 13.

### 3.1 Investigation status (amended 2026-12-24 and 2026-12-26)

Each combination of relevant investigation, partner and open question has exactly one status:

| Status | Meaning |
|---|---|
| **Outstanding** | Relevant, and nothing recorded settles it: not performed, explicitly unknown, or no record. The only status that is a suggestion. |
| **Record unclear** | The records contradict each other. |
| **Performed** | Recorded as performed, with or without a result. This does not establish that the question was assessed. |
| **Result recorded** | A related result recorded elsewhere answers this question. It does not show that the complete investigation was performed. |
| **Withheld** | Relevant, but a rule of the mapping catalog withholds the suggestion in the recorded situation. It is not a suggestion, not Not applicable and not Performed. The reason and source are shown. |
| **Not applicable** | Recorded as not applicable to this partner. |
| **Not evaluable** | This version has no approved investigation link for the question. No investigation is named. |

A status does not imply urgency or diagnostic priority.

**Inputs.** The status uses all records of the investigation for that partner, and related results of the same partner. Clinical Input Model Section 13.2 defines both, and when a record's own result is evidence that it was performed.

**Open questions only.** Every status, including Not evaluable, needs a question that is open in the case. A question that is not open has no status, and a failure of the application is an error, not a status. If several open questions share an investigation, each has its own status.

**Precedence.** The first rule that applies decides:

| # | Situation | Status |
|---|---|---|
| 1 | The question has no approved investigation link | Not evaluable |
| 2 | The records contradict each other: performed and not performed, applicable and not applicable, or performed and not applicable | Record unclear |
| 3 | A record establishes that the investigation was performed | Performed |
| 4 | A record states that it is not applicable | Not applicable |
| 5 | Related results answer the question completely | Result recorded |
| 6 | The mapping catalog withholds the test (`withheldWhen`) | Withheld |
| 7 | Anything else: no record, unknown or unanswered performance or applicability, or not performed | Outstanding |

**Reasons.** An Outstanding investigation shall name every reason that applies: no record, performance recorded as unknown, performance not recorded, recorded as not performed, applicability recorded as unknown, applicability not recorded, or only a part of the related results recorded. These facts stay distinct from each other and from a negative result. The texts are in the [amendment record](reference-range-and-next-step-amendment.md#32-what-the-record-does).

"Applicability question" was a status until 2026-12-26. It is withdrawn, because a missing answer hid every next step. Whether the investigation applies stays a question of its form, and the answer "Not applicable" removes the suggestion.

**Rules for combining records**

- Unknown is not a contradiction. A performed record and one with unknown performance together give Performed.
- Dates, the order of records and duplicates never change the status. No record is preferred over another.
- Records are never changed, merged or created. One partner's records never affect the other partner's status.
- An investigation's own records give the same status for every open question of one partner, because no input states which question it addressed (Section 5.1). Only related results and withheld tests differ by question.

**What a status does not do**

- An investigation without an open question has no status. Its records stay visible, and contradictory records are marked under Section 3.2. No question is opened because records contradict each other, except as Section 3.0 states for semen analysis.
- A performed investigation is shown as Performed, whether or not its result is available or interpreted. Missing interpretation is a separate limitation. In this version, a performed investigation never counts as coverage.
- Performed and Not applicable are context. They never produce a suggestion or a repeat suggestion.
- A related result affects only the question of the relationship it names. It does not affect another question of the same investigation.

### 3.2 Contradictory investigation records (added 2026-12-24)

When one partner's records of one investigation contradict each other as in rule 2, a neutral data-consistency warning shall appear with those records. It does not depend on an open question or a status. It shall name the records and what they disagree about, prefer none, and not ask for a new investigation. It shall not open a question, create a suggestion, or count as coverage. Contradictory records can come from different times; the application does not decide this from dates.

## 4. Applicability, performance, result availability, and result information state

Investigation status is represented by four independent dimensions. They shall not be merged into one positive/negative/unknown label.

### 4.1 Applicability

| Applicability | Meaning |
|---|---|
| Applicable | Approved graph meaning, subject, and clinical mapping establish that the investigation applies. |
| Known not applicable | Approved context establishes that the investigation does not apply. |
| Applicability unknown or unresolved | It cannot be established whether the investigation applies. |

Known not applicable shall never become Outstanding.
Unknown or unanswered applicability shall stay visible as a reason of an Outstanding investigation and shall not hide it.

### 4.2 Performance

| Performance | Meaning |
|---|---|
| Performed | The investigation was recorded as performed. |
| Not performed | The investigation was recorded as not performed. |
| Performance unknown or not recorded | The record does not establish whether it was performed. |

Performance shall remain separate from result availability.

The recorded answer and the derived status are different things. A result recorded in the investigation's own record can establish the derived status Performed, although the performance question was not answered (Clinical Input Model Section 13.2). The answer itself stays unanswered and is shown so. A related result recorded elsewhere never establishes Performed.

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

A performed investigation shall not be repeated automatically.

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

### 5.1 Question a performed investigation addressed (added 2026-12-24)

One investigation can be linked to several questions. A pelvic ultrasound is linked to polycystic ovarian morphology, uterine structural findings and endometriosis. That it was performed does not show which of them it assessed.

This is a **question scope**, a separate fact beside the status. It is not a seventh status.

| Question scope | Meaning |
|---|---|
| Addressed | The doctor recorded that the investigation addressed this question. |
| Not addressed | The doctor recorded that it did not address this question. |
| Unknown | The doctor recorded that this is not known. |
| Not recorded | Nobody answered. This is not the same as Unknown. |

Rules:

- Only the doctor may state the scope, on the investigation's own record. It shall never be derived from the existence of a record, a result, a related result or its text.
- The scope never changes the status, the suggestions or the coverage. Performed stays Performed, also when the question was not addressed. Addressed does not mean that the question is answered or that its result is interpreted.
- Not addressed shall not lead to a repeat suggestion. A repeat needs a separately approved clinical rule (NSP-008, NSP-009).
- Differing answers are shown side by side, and none is preferred.
- The earlier investigation and all its results stay recorded and visible.

**Approval state.** These rules are approved. The input they need does not exist: no current field can hold the answer, and none shall be derived. Adding it is a separate input-model decision (Clinical Input Model Section 13.3). Until then the scope is always Not recorded, and the wording for Performed states the limit: "This does not establish that this question was assessed."

**Consequence.** An earlier ultrasound that did not look for endometriosis leaves that question open without a suggestion. The doctor sees the ultrasound, the open question and the limitation.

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

Each investigation with a status shall include:

- investigation node identity and name;
- relevant assessed target node;
- candidate or unresolved finding that makes the target relevant;
- status and, for Record unclear, its reasons;
- related results, marked as related;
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
- indication that the result is provisional and does not prescribe action.

The output shall not expose an unexplained score or probability.

## 8. Grouping and parallel presentation

Version-one next-step presentation shall use parallel or equally positioned suggestions unless a clinically meaningful sequence is separately approved.

The graph does not establish a complete cost, invasiveness, urgency, timing, or treatment policy table. It also does not establish a universal clinical priority for investigation groups.

Presentation groups may be limited to:

1. Outstanding investigations, the only suggestions.
2. Investigations with contradictory records.
3. Performed investigations, and those whose question is answered by a related result.
4. Withheld investigations.
5. Investigations that are not applicable.
6. Open questions that are not evaluable.

These groups are not priority tiers. Group 2 asks the doctor to resolve the records, and groups 3 to 6 are context.

Stable display order within a category shall not imply clinical priority or sequence.

Not applicable investigations shall not appear among Outstanding investigations.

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
8. use only unresolved targets that have approved eligible graph relationships and mappings;
9. use only Outstanding investigations as potential coverage.

An unresolved target is not automatically included merely because it is a graph diagnosis or condition. It shall be relevant through graph evaluation and approved case context.

A graph-defined coverage set shall count an investigation node once regardless of how many target concepts it assesses.

Already performed investigations count toward graph coverage only when:

- applicability is established;
- the result/report is available;
- the approved result mapping supplies usable information for the relevant target.

Performed investigations with unavailable reports do not cover the target.
Not performed investigations do not cover the target. An Outstanding investigation is only potential coverage.
Unknown performance or applicability does not count as existing coverage. An investigation with an unclear record does not count, even as potential coverage.
No result interpretation is approved in Version 1, so no performed investigation counts.

The graph currently provides these one-to-many investigation relationships:

- `PELVIC_ULTRASOUND` -> `POLYCYSTIC_OVARIAN_MORPHOLOGY`, `UTERINE_STRUCTURAL_FINDING`, and `ENDOMETRIOSIS` through E019, E040, and E043.
- `OVULATION_ASSESSMENT` -> `OVULATION` and `OVULATORY_DYSFUNCTION` through E002 and E058.
- Every other investigation assesses one target.

E002 and E040 give context only and are not used for discovery or coverage.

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
| NSP-005 | The engine shall give each combination of relevant investigation, partner and open question exactly one of the statuses Outstanding, Record unclear, Performed, Result recorded, Withheld, Not applicable, and Not evaluable, by the precedence of Section 3.1. | Project Owner decisions, 2026-12-24 and 2026-12-26 (D5, D6) |
| NSP-006 | Investigation applicability, performance, result availability, and result information state shall remain separate recorded facts, and no recorded answer shall be set or changed from another. The derived status may use a result in the investigation's own record as evidence of performance (Clinical Input Model Section 13.2). | Established; Constitution Article IV; clarified by the Project Owner, 2026-12-24 |
| NSP-007 | Performed investigations shall retain their recorded applicability, performance, method, availability, information state, and timing context where available. | Established; clinical-input model |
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
| NSP-028 | An already performed investigation shall count as coverage only when applicable and its approved result mapping establishes usable information for the target. No such mapping is approved in Version 1. | Resolved lightweight graph-coverage rule |
| NSP-029 | Investigation positive or negative result states shall affect a target only through an approved clinical-input mapping and graph-evaluation semantics. | Established; graph-evaluation semantics |
| NSP-030 | Not applicable investigations shall remain contextual and shall not be Outstanding. | Resolved by this update; terms amended 2026-12-26 |
| NSP-031 | A semen analysis not yet done for the partner named as its provider shall be suggested only under Section 3.0, attributed to that partner, and without implying male-factor infertility. | Project Owner decision, 2026-12-23; SRC-004 through E042; conditions 1 and 2 amended 2026-12-26 |
| NSP-032 | Only an Outstanding investigation shall be a suggestion or potential coverage. | Project Owner decision, 2026-12-24 |
| NSP-033 | An Outstanding investigation shall name every reason that applies, and the status shall not depend on dates, record order or duplicates. | Project Owner decision, 2026-12-26 |
| NSP-034 | A related result that answers a question completely shall prevent Outstanding for that question only. A partial one shall not, and the missing part shall be named. Neither shall establish that the investigation was performed. | Project Owner decision, 2026-12-26 |
| NSP-035 | Contradictory investigation records shall be marked with a neutral data-consistency warning, independently of any status and without a suggestion or coverage. | Project Owner decision, 2026-12-24 |
| NSP-036 | Whether a performed investigation addressed a question shall be a separate fact stated only by the doctor. It shall not change the status, produce a suggestion or count as coverage. | Project Owner decision, 2026-12-24; the input needs separate approval |
| NSP-037 | A missing or explicitly unknown record shall never hide a relevant investigation. | Project Owner decision, 2026-12-26 |
| NSP-038 | Relevance shall follow the rule stated for each relationship in the mapping catalog. The engine shall contain no rule for a named investigation or cause. | Project Owner decision, 2026-12-26; Constitution Article III |
| NSP-039 | A withheld test shall stay visible with its reason and source. It shall not be called recommended, not applicable, performed or unnecessary, and shall not count as coverage. Withholding it shall not affect any other investigation. | Project Owner decision, 2026-12-26; SRC-003 PDF p. 4 |

## 12. Acceptance criteria

1. A supported `ENDOMETRIOSIS` candidate discovers `PELVIC_ULTRASOUND` through reverse lookup from E043 and preserves the original edge direction. **NSP-001, NSP-002**
2. `SEMEN_ANALYSIS` may be discovered for male-factor evaluation through E042, but for an unassessed partner only under Section 3.0. **NSP-003, NSP-004, NSP-010, NSP-031**
3. An investigation node without an incoming `assesses` relationship to the relevant unresolved concept is not suggested. **NSP-001, NSP-003**
4. An unsupported or unmapped `assesses` relationship remains traceable but does not produce a relevant suggestion. **NSP-017**
5. Periods recorded as Irregular make `OVULATION_ASSESSMENT` relevant. Without a record it is Outstanding with "No record of this investigation." **NSP-004, NSP-005, NSP-037**
6. An explicitly unknown investigation result remains Unknown and is not converted to negative or normal. **NSP-006**
7. A missing result and a not-assessed investigation remain distinct. **NSP-006**
8. An investigation that is not applicable is displayed only as contextual information, never as Outstanding. **NSP-005, NSP-030**
9. An investigation with a result in its own record is shown as Performed unless another record contradicts it or its performance is recorded as unknown. It does not create an automatic repeat suggestion. **NSP-006, NSP-007, NSP-008**
10. An old or valid-looking result with no approved retest rule does not trigger repeat testing. **NSP-008, NSP-009**
11. One investigation that assesses multiple targets is shown once with separate target traceability. **NSP-012, NSP-016**
12. The same target and investigation discovered through duplicate case records is deduplicated without merging separate evidence records. **NSP-012**
13. A partner-one finding does not create a semen-analysis suggestion for partner two unless the approved subject mapping establishes it. **NSP-010, NSP-011**
14. A couple-level finding is not assigned to a partner unless the source mapping establishes individual applicability. **NSP-010, NSP-011**
15. Suggestions are presented as parallel with no urgency score or clinical priority rank. **NSP-013, NSP-014, NSP-015**
16. Each suggestion identifies the target node, candidate or unresolved finding, edge, evidence, subject, and present state. **NSP-016**
17. Graph prose thresholds or method instructions are displayed as context and not executed as new test-eligibility rules. **NSP-018**
18. Changing a finding from missing to explicitly negative updates investigation relevance without presenting the negative state as disease or normality. **NSP-006, NSP-019**
19. No graph investigation is suggested solely because it exists, a candidate exists, or a field is missing, without a relevance rule that applies. **NSP-003, NSP-020, NSP-038**
20. A performed investigation with an unavailable report has the status Performed, retains result unavailable, and is not presented as already producing a recorded result. **NSP-006, NSP-007**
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
31. A performed investigation counts toward coverage only with applicable approved result mapping and usable information for the target. **NSP-028**
32. The coverage overview does not claim that graph-minimal sets are clinically optimal minimum test panels. **NSP-025**
33. A performed investigation with an available positive result retains Performed, Available, and Positive independently. **NSP-006, NSP-007, NSP-029**
34. A performed investigation with an available explicitly unknown result retains Performed, Available, and Unknown without assuming normality or usability. **NSP-006, NSP-007, NSP-029**
35. A performed investigation with a report unavailable retains Performed, Report unavailable, and Missing/unavailable result context rather than a clinical result. **NSP-006, NSP-026**
36. A not-performed investigation retains Not performed and No result record, with Not assessed as the result information state rather than Negative. **NSP-006, NSP-008**
37. Unknown performance with no established result availability retains Unknown performance and unknown/indeterminate availability, not a negative result. **NSP-006, NSP-027**
38. An unresolved timing or method issue remains separate from applicability and does not change a status. **NSP-004, NSP-005, NSP-009**
39. Graph prose about timing or validity is displayed as context and is never executed as an eligibility or repeat rule. **NSP-018, NSP-009**
40. With trying duration recorded, one suggestion names the Male partner for semen analysis, with "not performed, applicable", with explicit Unknown and without any record, each with its own reason. Male-factor infertility is not a candidate. Without the trying duration, or with a semen analysis for him whose status is Performed or Not applicable, there is none. **NSP-031, NSP-037**
41. Each of the 288 valid single investigation records gives the status of an independently written table, without a related result and with a partial and a complete one. **NSP-005, NSP-006, NSP-033**
42. Changing the order of records, repeating a record, or changing any date leaves every status unchanged. **NSP-033**
43. Two semen analysis records, performed and not performed, with trying duration recorded, open the question as Record unclear, without a suggestion. **NSP-031, NSP-035**
44. An AMH result with an ovarian reserve assessment recorded as applicable and not performed gives Result recorded, not Outstanding or Performed. **NSP-032, NSP-034**
45. A tubal patency assessment with the result "tubes open" and unanswered performance gives Performed. The returned record still has no performance answer. **NSP-006**
46. Contradictory records of an investigation without an open question show the warning. No question, status or suggestion appears. **NSP-035**
47. A pelvic ultrasound recorded as performed is Performed for every linked open question, and no repeat is suggested. **NSP-008, NSP-036**
48. Galactorrhea without a prolactin result makes the prolactin measurement Outstanding, also when the measurement is recorded as unknown or not performed. Performed or Not applicable is no suggestion. **NSP-037, NSP-038; NSR-011**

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
- Ten investigation nodes and thirteen `assesses` edges exist. Eleven are available for discovery; E002 and E040 give context only.
- Version-one suggestions may be parallel or equally positioned.
- Repeat testing is not recommended automatically.
- Investigation subject and result states remain distinct.
- Applicability, performance, result availability, and result information state are separate dimensions.
- Each relevant investigation has one status per open question, and only Outstanding is a suggestion (2026-12-24, amended 2026-12-26).
- Not applicable is contextual. Unknown or unanswered applicability does not hide a suggestion.
- A result in an investigation's own record can show that it was performed. A related result recorded elsewhere cannot (2026-12-24).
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
5. Whether an input for the question scope is added (Section 5.1, Clinical Input Model Section 13.3).
6. Whether any clinical rule permits a repeat suggestion, for example after an investigation that did not address the question.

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

Amended on 2026-12-24. Status and coverage are separate. The status comes from Section 3.1. **Potential graph coverage** comes only from Outstanding investigations. **Existing assessment coverage** would need an applicable, performed investigation whose approved interpretation supplies usable target information (NSP-028); no interpretation is approved, so Version 1 never produces it. A performed investigation with an unavailable report, or with a result that is not interpreted, is Performed and not a record requiring clarification. This replaces the three earlier coverage classes and resolves their conflict with NSP-005.

Potential graph coverage describes structural graph-linked investigation possibilities only. It does not establish a clinical recommendation, medical necessity, clinical optimality, result interpretability, or guaranteed ability to establish or exclude a target. All 13 result interpretations are BLOCKED, so these results produce no target outcomes. Unknown performance is not not-performed; unknown or unanswered applicability does not qualify as potential graph coverage. No automatic repeat suggestions are produced. Graph-minimal alternatives use approved discovery mappings and explicitly established unresolved targets; equal-size alternatives are ties, with no clinical optimality, urgency, necessity, or cost-efficiency claim.

The exact four authorization dimensions and effective discovery gate are specified in the Clinical Input Model and `investigation-target-mappings-v1.json`. Since 2026-12-26, E002 and E040 are blocked for discovery, and E032 is relevant only as a listed cause for the Female partner.

This amendment is accepted by the Project Owner; the base specification approval history is retained.

## 16. Amendment of 2026-12-24: investigation status and result presentation

The Project Owner approved this amendment on 2026-12-24. It covers this document and the amended sections of the [Clinical Input Model](../01-domain/clinical-input-model.md), [Explainability and Clinical Safety](explainability-and-clinical-safety.md), [Differential Ranking](differential-ranking.md), the [REST API contract](../03-backend/rest-api-contract.md) and the [frontend specification](../04-frontend/frontend-workflows-input-and-results.md). This section is the common record for all of them.

### 16.1 Unchanged

The knowledge graph, its schema and sources, relationship evaluation, partner eligibility, traversal, candidate groups and their order, the input mappings, the request format, the seven vignettes, and the rule that recording a result creates no investigation record (`tasks.md`, TASK-020, A5).

### 16.2 State of each part

| Part | State |
|---|---|
| Six statuses, precedence, reasons, related results, semen analysis rule, contradiction warning | Approved. Implemented with TASK-041 to TASK-049 |
| Candidate card, connected-cause line, coverage notice, short relationship descriptions | Approved. Implemented with TASK-041 to TASK-049 |
| Question scope: meaning and rules (Section 5.1) | Approved specification |
| Question scope: input field, validation and form question | **Separate input-model decision needed** |
| Repeat suggestion after an investigation that did not address a question | **Separate clinical decision needed** |
| Interpretation of an investigation result | **Separate clinical decision needed**; all 14 stay blocked |
| Numeric comparisons, premature ovarian insufficiency, further clinical pathways, simplified input model | **Not part of this amendment.** Each needs its own decision. |

### 16.3 Versions and compatibility

This section records the versions at the time of this amendment. Section 16.6 names the current ones.

| Artifact | Actual version now | Required target for the implementation |
|---|---|---|
| `investigation-target-mappings-v1.json` and its schema | **1.2.0**, implemented with TASK-042 | **1.2.0**: a new required list `resultAssociations` (Clinical Input Model Section 13.2). The 14 entries stay unchanged. The schema fixes the version and rejects unknown properties, so catalog, schema and backend change together. |
| Evidence selection for candidate cards | Does not exist | New backend resource, version 1.0.0 (Explainability Section 3.6) |
| REST API response | As implemented | Breaking change (REST API contract Section 15). The request is unchanged. |
| Graph 2.2.0, eligibility policy 1.1.0, input mapping catalog 2.2.0, vocabulary 1.2.0, propagation policy 1.1.0 | Current | No change |

The mapping catalog is at version 1.2.0, implemented with TASK-042. Before that it was at version 1.1.0.

Backend, frontend, stored test responses, contract examples and vignette reports belong to one coordinated change. It is one integration, not one task: it consists of TASK-041 to TASK-051, each with its own review, tests and commit. The new backend response and the frontend that reads it (TASK-046 and TASK-047) are integrated together, and no incompatible intermediate state enters the development baseline (Section 16.5). It includes the legacy example of REST API contract Section 11.2 and the backend test that reads it. An older frontend cannot read the new response, and the reverse. The desktop package contains both, so an installed version always matches itself. Release 0.1.0 keeps its behavior.

### 16.4 Assignment requirement REQ-012

REQ-012 asks for relevant next diagnostic actions, each with a cited reason. The assignment sets no minimum number of suggestions for a vignette, and says that a finding that is not stated is unknown. The vignettes do not say whether an unmentioned investigation applies. The application therefore asks this question, with the cited graph relationship, and suggests the investigation once the doctor confirms that it applies and was not performed. An unanswered question is not a suggestion and shall not be reported as one.

### 16.5 Clarifications before implementation (2026-12-24)

The Project Owner approved these clarifications when approving TASK-041 to TASK-051. They make the amendment precise and add no behavior.

| # | Clarification | Place |
|---|---|---|
| D1 | A relationship counts as evaluable or able to give support only with at least one explicitly defined condition that can be executed. | Explainability Section 3.8 |
| D2 | The evidence selection covers and checks exactly the 12 supporting relationships, not all 25 `supports` and `indicates` relationships. | Explainability Section 3.6; REST API contract API-068 |
| D3 | Lists of causes derived from the graph follow graph order. The coverage notice changed only in the order of its causes. | Explainability Sections 3.7 and 3.8; API-063; FAR-094 |
| D4 | A result is recorded with an investigation only in that investigation's own record. A related result never shows that the complete investigation was performed. | Clinical Input Model Section 13.2; API-069; frontend specification Section 38.2 |
| D5 | One coordinated change means one integration of separately reviewed tasks. | Section 16.3; `tasks.md`, TASK-041 to TASK-051 |

The meaning of `POSITIVE` and `NEGATIVE` for reported results stays unresolved. Implementation of each task still needs its own authorization.

### 16.6 Amendment of 2026-12-26

Sections 16.1 to 16.5 record the amendment of 2026-12-24 and keep its versions and wording. The Project Owner approved the next change on 2026-12-26 as a specification. It was implemented with TASK-058 to TASK-068 on the same date. The [amendment record](reference-range-and-next-step-amendment.md) holds its rules, criteria, decisions and limits.

| Artifact | Before | Current |
|---|---|---|
| Knowledge graph | 2.2.0 | 3.0.0 |
| Eligibility policy | 1.1.0 | 1.2.0 |
| Investigation mapping catalog | 1.2.0 | 2.0.0; 2.1.0 with the indication of prolactin measurement |
| Clinical input mapping catalog | 2.2.0 | 3.0.0 |
| Value vocabulary | 1.2.0 | 1.3.0 |
| Passage selection | 1.0.0 | 1.1.0 |
| Propagation policy | 1.1.0 | Unchanged |

The code requires exactly the current versions. With others, the backend does not start.
