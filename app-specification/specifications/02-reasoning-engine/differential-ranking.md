# Differential Ranking

**Status: Approved**

**Amended on 2026-12-24** by the Project Owner: Section 14 and DR-038, presentation only. Groups, order and support rules are unchanged. Implemented with TASK-041 to TASK-049; see the [amendment record](next-step-prioritization.md#16-amendment-of-2026-12-24-investigation-status-and-result-presentation).

**Amended on 2026-12-26** by the Project Owner: criteria that need a number of features (Sections 4, 7 and 11; DR-017, DR-018, DR-039 to DR-041). Implemented with TASK-058 to TASK-068; see the [amendment record](reference-range-and-next-step-amendment.md).

## 1. Purpose and scope

This specification defines how graph-supported provisional infertility candidates are organized and, if the project provides a defensible basis, presented relative to one another in a differential.

It consumes graph-evaluation results. It does not re-evaluate graph relationships, reinterpret graph evidence, or alter a relationship's evaluation outcome.

The stages remain separate:

- Graph evaluation determines whether an edge or logical group is satisfied, not satisfied, indeterminate, not evaluable, or unsupported.
- Differential ranking determines the candidate presentation categories and any approved relative ordering derived from those evaluation results.
- Next-step prioritization determines which further investigations are presented, grouped, or sequenced.

The differential is clinical decision support. It shall remain provisional and shall not confirm a diagnosis or replace the doctor's judgment.

### 1.1 Assignment interpretation

The assignment explicitly requires the app to show the “possible causes” as “ranked” and “provisional”:

- The opening overview states: “The tool ranks the possible causes.”
- The Scenario states: “It shows the possible causes that fit what is known, ranked, with the chain of reasoning behind each.”
- Part 2, item 2 states: “The app shows the possible causes, ranked and provisional, with the findings for and against each, the missing information, and the next action or parallel actions.”
- Part 1, item 2 asks how the tool “rank[s] the possible causes.”

The wording requires an ordered differential presentation, but it does not define whether every candidate must receive a unique relative position or whether candidates may be tied within ordered groups. It also does not provide an accepted ranking formula.

For a lightweight version-one application, this specification interprets the requirement as two ordered main presentation groups, with:

- Graph-supported provisional candidates first.
- Candidates requiring clarification second.

Candidates within each group remain tied. The three contextual categories are Structural or unsupported, No current graph-supported support from evaluated findings, and Not evaluable. They remain separate from the two main differential groups. Stable presentation-only ordering inside or across categories shall not imply clinical rank.

## 2. Authority and methodological constraints

The method shall comply with:

- the approved Constitution;
- `project-requirements.md`;
- `graph-evaluation-semantics.md`;
- `clinical-input-model.md`;
- `patient-and-couple-case-model.md`;
- `reasoning-engine-requirements.md`;
- the authoritative graph.

The ranking method shall not use:

- arbitrary numerical scores;
- invented edge weights;
- edge-count scoring;
- arbitrary point systems;
- unsupported probabilities or percentages;
- unvalidated statistical prediction;
- a score that assigns every relationship the same diagnostic significance;
- a score that treats repeated or correlated evidence as independent.

The graph and existing specifications do not establish prevalence, sensitivity, specificity, likelihood ratios, diagnostic probabilities, or a complete diagnostic criterion model for all candidates. Therefore, no statistical probability or precision not supplied by the graph or an independently approved clinical framework may be added.

GRADE, PROBAST, and TRIPOD+AI shall not be repurposed as ranking formulas. GRADE may assess evidence certainty only through a separately approved mapping. PROBAST and TRIPOD+AI concern prediction-model or study appraisal and do not supply patient-specific diagnosis weights. None establishes a patient-specific rank.

## 3. Three concepts that must remain separate

### 3.1 Patient-specific diagnostic support

Patient-specific diagnostic support is the extent to which available case findings satisfy graph-supported relationships that have been approved for patient-level evaluation.

It shall preserve:

- partner or couple subject;
- original clinical input state;
- graph edge or logical-group identity;
- graph relationship meaning;
- intermediate concepts;
- approved evaluation outcome.

### 3.2 Certainty or quality of medical evidence

Certainty or quality describes the strength or limitation of the graph's underlying evidence records. It shall remain graph/document metadata or a separately approved evidence framework output.

It shall not be converted into:

- a numeric ranking weight;
- a patient-specific probability;
- independent patient support;
- a universal candidate priority.

The graph contract preserves evidence references but does not establish a universal evidence-certainty scale. Evidence status labels shall not receive an invented certainty weight in this specification.

### 3.3 Statistical probability

Statistical probability is the estimated likelihood that a patient or couple has a condition.

No probability is currently established by the graph or approved specifications. The differential shall not emit or imply a probability or percentage.

## 4. Candidate representation categories

A candidate is a graph diagnosis or condition node that may be relevant to the case. Candidate inclusion and presentation shall be based on graph evaluation plus the candidate-specific facts below.

The draft uses two main differential presentation groups and three contextual categories. The main groups are ordered, but candidates within a group are tied. The contextual categories do not add ranking precision.

| Category | Meaning | Not implied |
|---|---|---|
| **Group 1 — Graph-supported provisional candidates** | At least one relationship provides eligible patient-specific support through an approved meaning and mapping. | It does not establish the candidate, probability, or individual ranking within the group. |
| **Group 2 — Candidates requiring clarification** | No eligible patient-specific relationship has satisfied support, but at least one relevant relationship is indeterminate because information is missing, unknown, not assessed, conflicting, or applicability cannot be established. This includes a counted criterion with at least one present feature that is not yet met (Section 7.1), shown as "to consider". It also includes a cause whose only satisfied relationships may raise consideration but not support (Section 7.2). | It does not imply that the candidate is less likely or negatively supported. |
| **Structural or unsupported** | Graph relationships exist for the candidate, but patient-specific evaluation is unsupported, unresolved, or not established under approved semantics. | It does not mean that the candidate is false or clinically irrelevant. |
| **No current graph-supported support from evaluated findings** | Applicable relevant relationships have been evaluated, but none provides eligible satisfied candidate support. This may include explicitly not-satisfied relationships. | It does not mean false, excluded, or contradicted. |
| **Not evaluable** | Relevant relationships are known not to apply to the available subject or context. | It does not mean missing or negative, and it does not by itself exclude the candidate. |

A graph candidate with no relevant graph context or meaningful patient-specific connection need not be presented merely because its node exists in the graph.

Unknown, missing, or not-assessed information shall not place a candidate into No-current-support or Not-evaluable. Known inapplicability belongs in Not-evaluable only. Candidates in the contextual categories are not promoted into either main differential group.

## 5. Differential ordering

The proposed version-one model is an ordered presentation of groups, not a numerical or individual-candidate ranking.

The only approved relative presentation rule is:

1. Group 1 — Graph-supported provisional candidates.
2. Group 2 — Candidates requiring clarification.

No category shall be used as a numerical tier or probability. Candidates within a group are tied and shall not receive an individual clinical rank.

Stable candidate listing order may be used only for presentation. It shall not imply clinical priority or likely diagnosis unless a separately approved ordering method establishes that meaning.

The approved version-one interpretation is that this ordered two-group presentation satisfies the assignment's requirement for a ranked provisional differential. Individual clinical ordering within either group is outside version-one scope. It would require a separately approved method and shall not be inferred from stable display order.

## 6. Relationship-type contribution

Candidate support shall reflect approved relationship meaning. The nine relationship types shall not be treated as equally informative.

### 6.1 Direct candidate-support relationships

Where graph descriptions and approved mappings establish that a relationship provides patient-specific support:

- `supports` and `indicates` may contribute support only within the qualification of their exact edge descriptions;
- the edge must be satisfied;
- an `indicates` result shall not become confirmation;
- a `supports` result shall not establish a complete diagnostic criterion unless approved.

### 6.2 Assessment relationships

An `assesses` relationship shall connect an investigation to the concept it evaluates. It shall not turn a completed or missing investigation into a positive or negative clinical finding.

An existing finding or investigation result shall influence a candidate only through an approved input-to-node mapping and edge semantics.

### 6.3 Contribution, association, and involvement

`may_contribute_to`, `associated_with`, and `involves` relationships:

- shall remain limited to their graph-authored meaning;
- shall not automatically become direct diagnostic evidence;
- shall not be automatically assumed stronger or weaker than other relationship types;
- shall not be used to infer confirmation or causation.

### 6.4 Mechanistic relationships

`regulates`, `produces`, and `inhibits` describe graph mechanisms. Their patient-specific contribution shall remain unresolved unless approved semantics establish a clinically meaningful case relationship.

They shall not:

- establish a diagnosis;
- be counted as direct support;
- be automatically listed ahead of findings or direct candidate relationships.

No relationship type receives a default ranking weight.

### 6.5 Candidate-support eligibility boundary

A relationship contributes to Graph-supported provisional candidates only when all of the following are established:

- the exact graph-authored meaning permits patient-specific consideration;
- the relationship's source and target context apply to the available case;
- an approved clinical-input mapping links the relevant information to the relationship;
- the relationship evaluation outcome is Satisfied;
- the relationship type and edge description have approved semantics for patient-specific candidate support.

This is a per-relationship eligibility boundary, not an edge-ID allowlist.

- `supports` and `indicates` may contribute only within exact edge descriptions and approved mappings.
- `assesses` shall not convert investigation existence or completion into a positive candidate-finding.
- `may_contribute_to`, `associated_with`, and `involves` shall not become direct support without separately approved semantics.
- `regulates`, `produces`, and `inhibits` shall not become direct candidate support without separately approved semantics.
- Unsupported or unresolved relationships shall not contribute candidate support.

If the graph or approved specifications do not establish whether a relationship can provide patient-specific candidate support, the ambiguity remains unresolved and shall not be converted into support.

## 7. Candidate-level aggregation

The candidate-level presentation category is determined separately from each relationship outcome. The following precedence is deterministic and applies to relevant relationships belonging to one candidate:

1. If at least one eligible relationship has Satisfied support, the candidate belongs in **Group 1 — Graph-supported provisional candidates**.
2. Otherwise, if at least one relevant relationship is Indeterminate, the candidate belongs in **Group 2 — Candidates requiring clarification**.
3. Otherwise, if at least one relevant relationship is Unsupported or unresolved, the candidate belongs in **Structural or unsupported**.
4. Otherwise, if every relevant relationship is known not to apply, the candidate belongs in **Not evaluable**.
5. Otherwise, if applicable relationships have been evaluated but none provides eligible satisfied support, the candidate belongs in **No current graph-supported support from evaluated findings**.
6. Otherwise, if the candidate has no relevant graph context or meaningful patient-specific connection, the candidate need not be presented.

When a satisfied relationship exists, other Not satisfied, Indeterminate, Not evaluable, or Unsupported outcomes remain visible as secondary information. The satisfied relationship does not erase or override those outcomes.

When no satisfied relationship exists, the presence of an Indeterminate relationship takes precedence over Unsupported, Not satisfied, or Not evaluable results for the primary category. Missing applicability information does not create Not evaluable.

Structural or unsupported precedes no-current-support only after satisfied and indeterminate outcomes have been excluded. It does not make an otherwise evaluable negative or not-satisfied relationship candidate-level contradiction.

No-current-support requires at least one applicable relationship to have been evaluated and means none of those applicable relationships provides eligible candidate support. It includes explicit Not satisfied conditions but does not include candidates with unknown applicability.

Not evaluable applies only when all relevant candidate relationships are known not to apply. It shall not apply to an empty relationship set or to missing applicability information.

The following table covers important mixed combinations:

| Candidate relationship outcomes | Primary category | Secondary information retained |
|---|---|---|
| At least one eligible Satisfied | Group 1 — Graph-supported provisional candidates | All Not satisfied, Indeterminate, Not evaluable, and Unsupported outcomes |
| No eligible Satisfied; at least one Indeterminate | Group 2 — Candidates requiring clarification | Satisfied relationships that are ineligible, all Not satisfied, Not evaluable, and Unsupported outcomes |
| No eligible Satisfied or Indeterminate; at least one Unsupported or unresolved | Structural or unsupported | Original relationship evidence and all applicable Not satisfied or Not evaluable outcomes |
| Every relevant relationship Not evaluable | Not evaluable | Known-inapplicability reasons; no missing or negative claim |
| Applicable relationships evaluated; none eligible Satisfied | No current graph-supported support from evaluated findings | Explicitly Not satisfied, inapplicable, and any other evaluated outcomes |
| All relevant relationships explicitly Not satisfied | No current graph-supported support from evaluated findings | The condition-specific Not satisfied results |
| Mixed Not satisfied and Not evaluable, no Satisfied, Indeterminate, or Unsupported | No current graph-supported support from evaluated findings | Applicable negative conditions and known inapplicable relationships |
| Mixed Satisfied and Indeterminate | Group 1 | Indeterminate relationship remains visible |
| Mixed Satisfied and Unsupported | Group 1 | Unsupported relationship remains visible and contributes no support |
| Mixed Indeterminate and Unsupported | Group 2 | Unsupported relationship remains visible |
| Empty or no relevant relationship set | Candidate omitted | No candidate support is inferred from graph-node existence |

### 7.1 Causes with a counted criterion

A relationship that belongs, directly or through a nested group, to an `AT_LEAST` group of a candidate contributes to that candidate only through the group. The group's outcome (Graph Evaluation Semantics Section 7.2) then takes the place of its members in the precedence above:

| Group outcome | Category of the cause |
|---|---|
| Satisfied | Group 1 |
| Indeterminate, at least one feature present | Group 2, shown as "to consider" with the present and open features |
| Indeterminate, no feature present | Group 2 as an open question. No support is stated, and it is not shown as "to consider". |
| Unsupported or unresolved | Structural or unsupported |
| Not evaluable | Not evaluable |
| Not satisfied | No current graph-supported support, with the text "Criteria not met on the recorded findings". This is not an exclusion. |

If the candidate also has relationships outside the group, the precedence applies to the group and these relationships together. The members and their outcomes stay visible.

### 7.2 Relationships that only raise consideration

The eligibility policy can mark a relationship with `contributionLimit: CONSIDERATION_ONLY`. Its evaluation and its outcome do not change. In the precedence above, however, its Satisfied outcome is not eligible support:

1. If another relationship or a satisfied counted group supports the candidate, it stays in Group 1, and the marked result is shown beside the support.
2. Otherwise a Satisfied marked relationship puts the candidate in **Group 2**, shown as "to consider". It takes precedence over steps 2 to 6.
3. If a marked relationship is not Satisfied, its outcome counts like any other.

The text shall name the result and say that it does not confirm the cause. With graph 3.0.0 only E064 is marked. For a TSH recorded as raised or low it reads: "To consider. TSH is outside its reference range. This does not confirm a thyroid disease. Free T4 is not part of this application." The rule names no disease, and no such cause is ever called supported or diagnosed.

The primary category shall never erase secondary relationship details. It shall not convert Not satisfied into candidate-level contradiction or exclusion, Indeterminate into negative evidence, or Unsupported into missing or negative evidence.

## 8. Positive and satisfied findings

A positive or satisfied graph relationship may contribute patient-specific support only when:

- the input maps to the source concept through an approved mapping;
- the subject attribution is correct;
- the graph relationship is applicable;
- the edge condition, if any, is satisfied;
- the edge's description permits patient-specific support;
- the relationship is not contradicted or made complete/confirmed by an absent graph rule.

A satisfied relationship is not confirmation. Repeated evidence or an LG001 logical group shall not create independent support beyond the underlying clinical information.

## 9. Explicit negative findings

For an applicable `present` condition, an explicit negative finding produces Not satisfied for that condition.

It shall not:

- independently contradict a candidate;
- exclude a candidate;
- lower a candidate's position;
- support an alternative diagnosis;
- be displayed as candidate-level negative evidence.

Candidate-level contradiction or exclusion requires a separately approved graph relationship or explicit clinical semantic rule. Until approved, the negative condition result remains condition-specific information.

## 10. Missing, unknown, indeterminate, and not-evaluable information

Missing, unknown, and not-assessed findings shall not be negative evidence or a ranking penalty.

Indeterminate candidate support means that relevant relationships could not be resolved as satisfied or not satisfied. It shall remain visible as incomplete evidence.

Not evaluable means the relevant relationship is known not to apply. It shall not be converted from missing applicability and shall not automatically exclude or penalize a candidate.

Where an evaluation cannot support a conclusion, the candidate should remain in Candidates requiring clarification, Structural or unsupported, No current graph-supported support, or Not evaluable according to the approved presentation category. The group or position shall not imply that missing evidence makes the candidate less likely.

## 11. LG001, LG006 and PCOS

LG001 is one feature, androgen excess, through its E014 and E015 members. LG006 asks for at least two of three features: LG001, ovulatory dysfunction (E016) and polycystic ovarian morphology (E017). PCOS is supported only when LG006 is satisfied. With one present feature it is to consider.

LG001 shall not:

- establish PCOS;
- represent the complete PCOS criterion set;
- imply that ovulatory dysfunction or PCOM criteria are complete;
- replace graph relationships that evaluate other features;
- create independent evidence when E014 or E015 has already supplied the same clinical information.

LG001's OR outcome and the individual E014/E015 relationships shall be presented with both forms of traceability. The logical group is an aggregate presentation of the same underlying feature; it shall not add weight or create a second count.

LG006 shall not establish PCOS either. Its source also requires the exclusion of other causes (SRC-007 PDF p. 4). Every PCOS result shall say so, name the features, and state whether the criteria for adults or for adolescents were used. The recorded age decides this (Graph Evaluation Semantics Section 7.2).

| Features | Text |
|---|---|
| From 18 years: two or three present | Supported, provisional. {n} of three features. Other causes are not excluded. |
| Under 18 years: androgen excess and ovulatory dysfunction present | Supported, provisional. Both required features. Other causes are not excluded. |
| One counted feature present, others open | To consider. One of {three, two} features. Not recorded: {features}. |
| Under 18 years: polycystic ovaries recorded | In addition: Recorded, but not counted under 18 years. |
| No usable age (safeguard) | At most to consider. The age is needed to choose the criteria. |
| The required number can no longer be reached | Criteria not met on the recorded findings. This does not exclude the cause. |

The number of features is the criterion of the source. It shall not order causes or stand for likelihood.

## 12. Multiple paths and correlated evidence

Several graph relationships leading to one candidate shall remain individually traceable.

The differential shall not assume:

- that more paths mean stronger support;
- that repeated edges mean independent evidence;
- that separate downstream paths all add patient-specific support;
- that shared intermediate concepts or common evidence create independent support;
- that edge evidence can be counted by source or relationship.

Each path shall retain its source finding, subject, edge identity, relationship meaning, intermediate nodes, condition results, and evidence references.

Overlapping or correlated paths shall be grouped as one traceable support basis rather than multiplied. The exact grouping algorithm requires future approval before implementation.

## 13. Partner and couple attribution

The ranking presentation shall retain subject attribution for every finding:

- partner one;
- partner two;
- couple collectively.

Partner findings shall not be copied or merged. Semen-analysis findings shall remain attributable to the assessed partner. Couple-level findings shall not be assigned to either partner.

A candidate shall be listed for a partner only through relationships that apply to that partner (GES-048). A candidate may use only findings approved for the applicable subject and candidate relationship.

## 14. Candidate presentation and explainability

Every candidate in the differential shall show or provide traceability to:

- candidate graph node identity and name;
- presentation category;
- relevant satisfied graph relationships;
- relevant not-satisfied, indeterminate, not-evaluable, unsupported, or unresolved relationships;
- supporting clinical inputs and their subjects;
- relevant intermediate concepts;
- edge identifiers and relationship types;
- embedded evidence references and locators where applicable;
- limitations affecting support or ordering;
- the fact that the result is provisional.

The display shall not show an unexplained score or probability.

If ordering is unresolved, candidates may be tied or explicitly shown as unresolved. The presentation shall not imply that tied candidates have equal clinical likelihood.

The distinction between graph evidence quality and patient-specific support shall remain visible or explicitly unavailable; the specification shall not imply that evidence certainty has been converted into patient probability.

A Group 1 candidate shall be shown with the card of Explainability and Clinical Safety Section 3.6. The card can name another cause that this version cannot evaluate (its Section 3.7). That line is a limitation and not a candidate. It does not add, remove, move or rank a candidate, and it is not support for or against one. The named cause keeps the category that Section 7 gives it.

Investigation statuses and data-consistency warnings shall not influence candidate support, groups or order.

## 15. Functional requirements

| ID | Requirement | Status / trace |
|---|---|---|
| DR-001 | The differential shall contain graph candidate nodes relevant to the available case and shall not present graph nodes solely because they exist. | Established; `REQ-009`, `REQ-010` |
| DR-002 | Candidate presentation shall be provisional and shall not confirm a diagnosis or replace doctor judgment. | Established; Constitution Articles I and IV |
| DR-003 | The ranking process shall consume graph-evaluation outcomes and shall not re-evaluate or reinterpret graph relationships. | Established; graph evaluation semantics |
| DR-004 | The differential shall distinguish patient-specific support, evidence certainty or quality, and statistical probability. | Established; Constitution Article V; `REQ-015` |
| DR-005 | The differential shall emit no unsupported probability or percentage. | Established; Constitution Article V; `REQ-015` |
| DR-006 | The differential shall emit no numerical score, point system, edge weight, or edge-count rank. | Established; Constitution Article V |
| DR-007 | The differential shall not treat repeated or correlated evidence as independent support. | Established safety rule; graph-evaluation semantics |
| DR-008 | Candidate positions or categories shall reflect the graph-authored meaning of each evaluated relationship. | Established; graph-evaluation semantics |
| DR-009 | `supports` or `indicates` relationships shall contribute only within their exact graph description and shall not establish confirmation. | Established; graph evidence and graph-evaluation semantics |
| DR-010 | `assesses` relationships shall not convert an assessment or missing investigation into a positive or negative finding. | Established; graph-evaluation semantics |
| DR-011 | `may_contribute_to`, `associated_with`, and `involves` relationships shall not automatically become direct diagnostic evidence or ranked as stronger than direct relationships. | Established safety interpretation |
| DR-012 | Mechanistic relationships `regulates`, `produces`, and `inhibits` shall not be used as direct patient-support evidence unless separately approved semantics establish such use. | Established; graph-evaluation semantics |
| DR-013 | A satisfied condition shall contribute support only when the case mapping, subject, applicability, and relationship meaning are approved and applicable. | Established; graph-evaluation semantics |
| DR-014 | An explicit negative result for an applicable `present` condition shall remain condition-specific Not satisfied and shall not contradict, exclude, lower, or penalize a candidate. | Approved project decision; graph-evaluation semantics |
| DR-015 | Missing, unknown, missing/not-recorded, and not-assessed information shall not be negative evidence or ranking penalties. | Established; Constitution Article IV; `REQ-004`, `REQ-011` |
| DR-016 | Not evaluable shall remain distinct from Indeterminate and shall not be inferred from missing applicability. | Approved graph-evaluation outcome |
| DR-017 | LG001 shall provide only feature-level support for provisional PCOS. PCOS shall be supported only when LG006 is satisfied. Neither shall establish PCOS. | Project Owner decision, 2026-12-26 (D3); SRC-007 PDF p. 4 |
| DR-018 | E014 and E015 shall remain individually identifiable and shall not be double-counted through LG001. | Approved project decision |
| DR-019 | Multiple graph paths shall remain individually traceable and shall not automatically increase candidate strength. | Resolved safety requirement |
| DR-020 | The differential shall preserve partner one, partner two, and couple-level subject attribution for supporting inputs. | Established; `PCC-003`, `PCC-015` |
| DR-021 | Unsupported or unresolved graph relationships shall not influence candidate ranking or candidate support. | Established; graph-evaluation semantics |
| DR-022 | Every candidate shall provide traceable support, evidence, uncertainty, limitations, and relevant intermediate concepts. | Established; `REQ-010`, `REQ-013` |
| DR-023 | Candidates within a main group shall remain tied unless a separately approved method establishes individual ordering. | Approved version-one decision |
| DR-024 | GRADE, PROBAST, and TRIPOD+AI shall not be used as candidate-ranking formulas or patient probability methods. | Established methodological constraint |
| DR-025 | The approved version-one qualitative presentation is the two ordered groups; no numerical or individual-candidate ranking is performed. | Approved version-one decision |
| DR-026 | The ordered main differential shall present Group 1 before Group 2, while candidates within each group remain tied unless an approved method establishes individual ordering. | Approved version-one decision |
| DR-027 | Group 1 shall include only candidates with at least one eligible Satisfied patient-specific relationship. | Established aggregation rule |
| DR-028 | Group 2 shall include only candidates with no eligible Satisfied relationship and at least one relevant Indeterminate relationship. | Established aggregation rule |
| DR-029 | Structural or unsupported, No current graph-supported support, and Not evaluable shall remain contextual categories separate from the two main groups. | Established aggregation rule |
| DR-030 | Candidate aggregation shall be deterministic and shall preserve all secondary outcomes rather than erasing uncertainty. | Established aggregation rule |
| DR-031 | Candidates with no relevant graph context shall not be presented solely because a graph node exists. | Established; candidate relevance and graph-evaluation semantics |
| DR-032 | A candidate with both eligible Satisfied and Indeterminate relationships shall remain in Group 1 with the Indeterminate relationship displayed as secondary information. | Established aggregation rule |
| DR-033 | A candidate with only explicitly Not satisfied relationships shall be in No current graph-supported support and shall not be presented as contradicted or excluded. | Established aggregation rule |
| DR-034 | A candidate whose relevant relationships are all known not to apply shall be Not evaluable rather than missing or negative. | Established aggregation rule |
| DR-035 | A candidate with only Unsupported or unresolved relevant relationships shall be Structural or unsupported and shall not contribute candidate support. | Established aggregation rule |
| DR-036 | After excluding eligible Satisfied, relevant Indeterminate, and relevant Unsupported or unresolved outcomes, a candidate shall be No current graph-supported support from evaluated findings when at least one applicable relationship has been evaluated and none provides eligible satisfied support. | Established aggregation rule |
| DR-037 | A relationship that does not apply to the evaluated partner shall not list, support or place a candidate, not even in the contextual list. DR-034 concerns relationships that apply to the partner but not to the recorded context. | Amended by the Project Owner on 2026-12-23 (TASK-037); GES-048 |
| DR-038 | A connected cause named on a candidate card, an investigation status or a data-consistency warning shall not change candidate support, group or order. | Project Owner decision, 2026-12-24 |
| DR-039 | A relationship in an `AT_LEAST` group shall contribute to the group's candidate only through the group, under Section 7.1. | Project Owner decision, 2026-12-26 (D3) |
| DR-040 | The number of present features shall be shown only as the state of the criterion, never as a rank or likelihood. | Project Owner decision, 2026-12-26; Constitution Article V |
| DR-041 | A recorded result that does not meet the condition of a cause supported by something else shall be shown beside that cause. It shall not change its category. | Project Owner decision, 2026-12-26 (D10) |
| DR-042 | A Satisfied relationship marked `CONSIDERATION_ONLY` shall place its candidate "to consider" in Group 2, never in Group 1 by itself. | Stage 1 proposal Section 5.4; reconciliation of 2026-12-26 |

## 16. Acceptance criteria

The differential-ranking specification is acceptable for later implementation only when the following scenarios can be tested:

1. Two candidate nodes have distinct graph relationships, but no relationship-specific semantics establish a difference in strength; both remain tied or unresolved rather than numerically ranked. **DR-023**
2. A satisfied `supports` edge contributes only the scope stated in that edge description and does not confirm the target diagnosis. **DR-008, DR-009**
3. An `assesses` edge does not create positive candidate support merely because an investigation exists. **DR-010**
4. A mechanistic relationship does not add direct patient-support evidence unless an approved semantic rule establishes it. **DR-012**
5. An explicit negative result for an applicable `present` condition is reported as Not satisfied for the condition and does not lower or exclude the candidate. **DR-014**
6. Missing, unknown, and not-assessed findings remain indeterminate or missing and are not shown as negative evidence or ranking penalties. **DR-015**
7. Known not-applicable relationships remain not evaluable and are not converted from missing applicability. **DR-016**
8. LG001 is satisfied through E014 or E015 and contributes one feature of PCOS, not support by itself, without double-counting or full-criterion inference. **DR-017, DR-018**
9. One patient finding used by both LG001 and an individual member edge is presented only once as a support basis. **DR-018**
10. Two graph paths to one candidate do not increase support merely because two edges exist. **DR-019**
11. Repeated or correlated evidence is not counted as independent evidence. **DR-007**
12. Partner-one and partner-two findings remain separately attributable in candidate explanations. **DR-020**
13. A couple-level finding remains couple-level and is not assigned to a partner. **DR-020**
14. An unsupported graph relationship remains traceable as structural context and has no effect on ranking or support. **DR-021**
15. A candidate shows its graph node identity, relevant relationships, clinical inputs, subjects, evidence references, limitations, and provisional status. **DR-022**
16. No candidate output contains a probability, percentage, arbitrary score, edge-count score, or invented weight. **DR-005, DR-006**
17. GRADE, PROBAST, or TRIPOD+AI metadata is not converted into a candidate weight or probability. **DR-024**
18. A candidate with no patient-specific support but only unresolved structural graph relationships is placed in Structural or unsupported, not Graph-supported provisional candidates. **DR-001, DR-021**
19. A candidate with relevant missing relationships remains in Candidates requiring clarification and does not receive a negative penalty. **DR-015, DR-023, DR-028**
20. Where candidate ordering has no approved defensible basis, the candidates are tied or explicitly unresolved. **DR-023, DR-025**
21. A candidate with at least one eligible Satisfied relationship is in Group 1 even if it also has Indeterminate or Unsupported secondary outcomes. **DR-027, DR-030, DR-032**
22. A candidate with no eligible Satisfied relationship and at least one Indeterminate relationship is in Group 2, not Group 1 or No current support. **DR-028, DR-030**
23. A candidate with no Satisfied or Indeterminate outcome and one Unsupported relationship is Structural or unsupported. **DR-035**
24. A candidate with only explicitly Not satisfied applicable relationships is No current graph-supported support and is not described as excluded or contradicted. **DR-033, DR-036**
25. A candidate with mixed Not satisfied and Not evaluable relationships and no Satisfied, Indeterminate, or Unsupported outcome is No current graph-supported support. **DR-029, DR-030, DR-034, DR-036**
26. A candidate whose every relevant relationship is known not to apply is Not evaluable, not Indeterminate or missing. **DR-034**
27. A candidate with no relevant graph context is omitted rather than presented as supported. **DR-031**
28. Candidates within Group 1 and Group 2 remain tied and receive no individual clinical rank unless an approved method exists. **DR-023, DR-026**
29. A candidate's main category does not erase its supporting, negative, indeterminate, not-evaluable, or unsupported secondary details. **DR-030**
30. A relationship's mere existence or relationship label does not qualify it for candidate support unless the approved eligibility boundary is met. **DR-013, DR-027**
31. Naming POI on a PCOS card leaves POI in its contextual category and every group unchanged. **DR-038**
32. At 18 years or older: with one present feature, PCOS is in Group 2 and shown as to consider. With two it is in Group 1, and with none no support is stated. **DR-017, DR-039**
33. In vignette 2 with absent periods, FHA is in Group 1 and PCOS is not tied with it. **DR-039**
34. A tubal result recorded as open stays beside a tubal factor supported by risk history, whose group is unchanged. **DR-041**
35. TSH recorded as raised puts thyroid dysfunction into Group 2 as "to consider". Recorded as normal it adds no support, and no text calls it a diagnosis. A test graph with another marked relationship behaves the same. **DR-042**
36. At 17 years, androgen excess with polycystic ovaries leaves PCOS in Group 2; at 18 years it is in Group 1. Without a usable age it is never in Group 1. **DR-039**; Graph Evaluation Semantics Section 7.2

## 17. Unresolved decisions

### Resolved by this specification

- A differential shall distinguish candidate support, evidence quality, and statistical probability.
- It shall not use scores, weights, edge counts, probabilities, or prediction models.
- It shall not treat missing or negative condition results as general candidate contradiction.
- LG001 provides feature-level support only. PCOS needs two of three features (LG006).
- Multiple paths shall not automatically increase support.
- Unsupported relationships shall not affect ranking.
- Ties or unresolved ordering are permitted when available evidence does not justify a position.
- The approved version-one presentation is two ordered main groups: Group 1 before Group 2, with candidates tied within each group.
- Individual clinical ordering within either group is outside version-one scope and requires a separate approved method.
- Candidate-level aggregation and contextual categories are resolved as safety and presentation rules.

### Deferred to another named specification

| Matter | Owner |
|---|---|
| Investigation selection, grouping, or sequencing | `next-step-prioritization.md` |
| Detailed candidate or uncertainty wording and clinical-safety presentation | `explainability-and-clinical-safety.md` |
| Input catalog and exact graph-node mappings | `clinical-input-model.md` and future `frontend-workflows-input-and-results.md` |
| Laboratory threshold and range semantics | Clinical input specifications and graph-evaluation semantics |
| A future individual ordering within Group 1 or Group 2 | Requires a separate approved ranking method |

### Requires explicit user decision

The following are genuine ranking decisions that the available graph and specifications do not establish:

1. Whether any relationship class may be considered more diagnostically informative than another for candidate support.
2. Whether evidence status or evidence certainty may be shown alongside candidates as separate metadata, and if so under an approved framework.
3. How overlapping graph paths or correlated evidence should be grouped for detailed presentation.
4. Whether all ambiguous relationship types can receive an approved patient-specific support eligibility rule.
5. Whether a future method can provide individual clinical ordering within a group.

These questions must not be resolved through invented weights, edge counts, or external medical assumptions.

### Blocking approval or implementation

The exact method for candidate-support eligibility across every relationship type is unresolved where graph descriptions and approved mappings do not establish patient-specific semantics. This does not invalidate the approved version-one presentation model, but it limits candidate placement until the relevant mappings and relationship semantics are approved.

Individual ordering within a group remains outside version-one scope and does not block implementation of the approved two-group presentation.

## 18. Traceability

| Requirement / section | Authority |
|---|---|
| Provisional ordered differential | Assignment Scenario and Part 2; `REQ-009` |
| Evidence, missing information, and next action separation | `REQ-010`–`REQ-013` |
| No arbitrary ranking or probability | Constitution Article V; `REQ-015` |
| Generic graph interpretation | Constitution Article II–III; `REQ-007`, `REQ-008` |
| Negative and missing information safety | Constitution Article IV; `REQ-004`, `REQ-005`, `REQ-011`; graph-evaluation semantics |
| Partner and couple attribution | `REQ-003`; patient-and-couple case model |
| LG001 and LG006 | Approved graph-evaluation semantics; graph logical groups LG001 and LG006 |
| Relationship and evidence traceability | Constitution Articles II–III; `REQ-013`; knowledge graph contract |
