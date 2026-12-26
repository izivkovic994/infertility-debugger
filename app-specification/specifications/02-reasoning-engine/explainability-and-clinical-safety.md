# Explainability and Clinical Safety

**Status: Approved**

**Amended on 2026-12-24** by the Project Owner: candidate cards, connected causes and the coverage notice (Sections 3.6 to 3.8), and investigation statuses (Sections 4, 7, 9 and 14). Implemented with TASK-041 to TASK-049; see the [amendment record](next-step-prioritization.md#16-amendment-of-2026-12-24-investigation-status-and-result-presentation).

**Amended on 2026-12-25** by the Project Owner: doctor-facing wording in Sections 3.6, 3.8 and 3.9, in use since TASK-049, and the place of technical content in Section 10, implemented with TASK-052 to TASK-057. The meaning of the texts is unchanged. See the [UX amendment](../04-frontend/clinical-input-forms-amendment.md).

**Amended on 2026-12-26** by the Project Owner: the lists that follow from graph 3.0.0 (Sections 3.6 to 3.9), Section 3.10, and the withdrawn Applicability question (Sections 4, 9 and 14). Implemented with TASK-058 to TASK-068; see the [amendment record](reference-range-and-next-step-amendment.md).

## 1. Purpose and scope

This specification defines how the application explains graph-supported reasoning and communicates clinical safety, uncertainty, limitations, and out-of-depth behavior.

It governs explanation of:

- graph evaluation;
- provisional differential presentation;
- graph coverage and next-investigation suggestions;
- exported or saved assessment results.

It does not redefine graph evaluation, candidate aggregation, investigation discovery, ranking, or report layout.

The application is doctor-support decision support. It shall not confirm infertility causes, independently diagnose a couple, prescribe treatment or tests, or replace doctor judgment.

## 2. Explanation model

An explanation shall preserve the reasoning chain rather than presenting a conclusion without its supporting context.

For a candidate result, the chain shall distinguish:

```text
Clinical input
  -> approved graph concept mapping
  -> subject attribution
  -> information state
  -> directed edge or logical-group evaluation
  -> graph evidence
  -> candidate presentation category
  -> limitations and uncertainty
```

For an investigation linked to an open question, the chain shall distinguish:

```text
Relevant unresolved concept or candidate
  -> incoming assesses relationship
  -> investigation node
  -> subject and applicability
  -> performance, own result and related results
  -> status and its reasons
  -> graph evidence
  -> explanation of the status
```

Reverse lookup does not reverse the graph edge's direction or meaning.

## 3. Candidate explainability

Every candidate in the differential shall preserve, where applicable:

- candidate graph node identity and name;
- presentation group or contextual category;
- reason the candidate is in that category;
- eligible satisfied relationships;
- original clinical inputs;
- partner-one, partner-two, or couple attribution;
- intermediate graph concepts;
- graph edge identifiers and relationship types;
- logical groups and member results;
- relationship descriptions;
- evaluation outcomes;
- embedded evidence references and locators;
- indeterminate, not-satisfied, not-evaluable, unsupported, or unresolved relationships;
- missing information and limitations.

The explanation shall be able to show how an entered finding was mapped to a graph source node and then through a relationship to the candidate.

The doctor shall not see an unexplained score or probability.

If ordering is unresolved, tied candidates shall not be described as equally likely or diagnostically identical.

### 3.1 Group 1 explanations

A candidate in Group 1 shall identify at least one eligible satisfied relationship that provides graph-supported provisional support.

The explanation shall state that Group 1 support is provisional and shall not establish diagnosis or likelihood.

Other indeterminate, not-satisfied, not-evaluable, or unsupported relationships shall remain visible rather than being erased by the satisfied relationship.

### 3.2 Group 2 explanations

A candidate in Group 2 shall explain why no eligible satisfied relationship was available and why at least one relevant relationship remains indeterminate.

Group 2 shall not be described as unlikely or negatively supported.

A cause with a counted criterion that is not yet met shall name its present and its open features (Differential Ranking Section 11). The present feature shall be called a feature, not support. A cause that is only raised for consideration shall name the result and say what it does not confirm (Differential Ranking Section 7.2). Neither shall use the card text "supported".

### 3.3 Contextual candidate categories

Structural or unsupported candidates shall identify the graph relationships that cannot be safely evaluated.

No-current graph-supported support candidates shall identify applicable evaluated relationships that did not provide eligible satisfied support.

Not-evaluable candidates shall identify known inapplicability. Missing applicability shall remain indeterminate, not not-evaluable.

### 3.4 Derived-concept traceability

A derived-concept result must remain linked to the complete source `EdgeEvaluationResult`, including `eligibilityDisposition`, `evaluatedSubject`, `inputTraces`, and the edge outcome. Each contributing `InputEvaluationTrace` must retain its `mappingStatus`, `mappingLookup`, `applicabilityDisposition`, and complete original ClinicalInput. Preserve the original information state, subject attribution, general provenance and timing, and component-level `classificationProvenance` and timing when separate.

Emit such a result only when the edge explicitly declares `targetDerivation`, TASK-011 eligibility permits it, every contributing input trace is `ELIGIBLE`, mapping and attribution satisfy the approved policy, and the edge outcome matches the declared derivation outcome. For E001 this means an `ELIGIBLE_PERSON` evaluation for the appropriate partner using a mapped `MENSTRUAL_PATTERN` input with an eligible same-partner trace. The result is an intermediate derived concept, not a ClinicalInput; it is not inserted into the input collection, does not automatically seed traversal, and grants no downstream availability or E016 evaluation.

TASK-012 propagation is a separate authorization. It shall explain that an E001-derived `OVULATORY_DYSFUNCTION` result is available to E016 only through the explicit V1 traversal rule and only for the same evaluated partner. The downstream E016 edge still requires its own TASK-011 eligibility and GES evaluation. E016 does not establish PCOS and no PCOS node is made an intermediate source from E016. If E016 is reachable but cannot be evaluated, explain it as `RELEVANT_BUT_UNRESOLVED`, distinct from all clinical outcomes.

### 3.5 Traversal provenance

Traversal explanations shall retain the ordered node and edge path, every original input identifier, subject attribution, input state and provenance, upstream derived-result reference where applicable, cycle-boundary events, and processing state. Independent paths remain separate. Shared or correlated inputs shall not become independent support counts. TASK-012 does not aggregate candidate support; the preserved information is available to later TASK-014 aggregation.

### 3.6 Candidate card (added 2026-12-24)

The concise explanation of a Group 1 candidate shall contain, in this order and without opening further detail:

1. The name.
2. "Provisional. Not a diagnosis."
3. "At least one recorded finding matches the evidence this application uses for this cause. This does not mean that diagnostic criteria are met or that other causes have been excluded."
4. **Based on:** for each supporting relationship, the records behind it and the short relationship description. A recorded classification is shown apart from the reported details, as recorded. If the record states a separate origin or note for the classification, such as "a doctor must confirm it", that note is shown with it.
5. **What the source says:** the selected passage summaries with their citations.
6. The connected-cause line of Section 3.7, if it applies, set apart from the support.

**Supporting relationships.** In this section, these are the relationships that can give a cause support, or only raise its consideration (E064), under Section 3.8. Graph 3.0.0 has 29 `supports` and `indicates` relationships, and exactly these 17 qualify: E011, E013 to E017, E052, E053, E055 to E057, E060 and E064 to E068. The other 12 lead to a finding or a mechanism, or have no condition. The startup checks below apply to the 17 only.

**Short relationship description.** Graph descriptions of supporting relationships contain a clinical part, then the marker `Reasoning contribution:`, then technical notes. The short description is the text before the marker, without surrounding spaces and otherwise unchanged.

| Description | Result |
|---|---|
| One marker, and text before it that ends with a full stop | The text before the marker |
| No marker | The complete description, unchanged |
| Empty description, more than one marker, or no complete sentence before the marker | Startup fails and names the relationship |

The rule names no relationship or condition. A shortened text shall never be shown in place of a description that fails the rule. The complete description stays in the detail. All 17 supporting relationships of graph 3.0.0 have exactly one marker. The text after it holds only reasoning notes and the structured condition, so no clinical qualification, limitation or source is lost from the card.

**Selected source passages.** An approved list names, for each supporting relationship, the graph evidence shown on the card. It includes passages that state what the finding means for this cause or limit that meaning. It excludes passages about test methods, checking notes and the choice of a test. These stay in the detail.

| Relationships | Evidence shown |
|---|---|
| E011, E015, E016, E017, E052, E053, E055, E056, E060, E064, E066, E067, E068 | The first evidence record |
| E013 | Both records (SRC-010, PDF p. 10; SRC-003, PDF p. 4) |
| E014 | Both records (SRC-007, PDF pp. 4 and 6) |
| E065 | Both records (SRC-003, PDF pp. 7 and 8) |
| E057 | The second record (SRC-006, PDF p. 46) |

The list is a separate presentation resource. It identifies each record by relationship, source and locator and never copies its text. Its relationships shall be exactly the supporting relationships derived under Section 3.8. Startup shall fail if one of them has no entry, if an entry names any other relationship, if an entry matches no record or more than one, or if a named passage or its citation is empty. An identical passage with the same citation is shown once per card. Changing the list needs Project Owner approval.

### 3.7 Connected causes that are not evaluated (added 2026-12-24)

A Group 1 card shall name another cause only when all of these hold for the same partner:

- A supporting relationship (`supports` or `indicates`) to that cause was reached from a record that supports the card.
- That relationship was not evaluated because it is unsupported in this version.
- This version cannot find support for that cause for this partner (Section 3.8).
- It is not Unexplained infertility.

The text, with the name or its abbreviation, shall be: "{Cause} is connected to findings in this case but cannot be evaluated by this version. This does not indicate that {Cause} is present or suspected, and it has not been excluded."

It shall be clearly distinguished from supported candidates and from suggestions. It is not a candidate, does not change the group or order of any candidate, opens no question and leads to no investigation. The cause also stays in the contextual list. Several causes on one card follow graph order (Section 3.8). The rule names no condition. In graph 3.0.0, only premature ovarian insufficiency (POI) meets it, on the cards of PCOS and FHA. It is shown even where its own criteria would not fit, because this version cannot evaluate them.

`{Cause}` is the abbreviation in parentheses at the end of the graph name, or the complete graph name if it has none. The coverage notice above the candidates gives the complete name.

The line states a connection in the graph and nothing about clinical suspicion. It shall not be shortened to a list of causes that are "not evaluated", because that leaves the difference out.

### 3.8 Causes this version can evaluate (added 2026-12-24)

Every result shall state, above the candidates and without opening further detail, which causes this version can evaluate. With graph 3.0.0 the text is:

> **This version evaluates only some possible causes.** **Female partner:** it can find support for polycystic ovary syndrome (PCOS), functional hypothalamic amenorrhea (FHA), hyperprolactinemia, diminished ovarian reserve, endometriosis, tubal factor infertility and uterine factor infertility. A TSH result can only raise consideration of thyroid dysfunction. **Male partner:** it can find support only for hyperprolactinemia and male-factor infertility. **Known to the application, but not evaluated:** drug-induced hyperprolactinemia, renal failure, prolactinoma, congenital adrenal hyperplasia and premature ovarian insufficiency (POI). A cause that is not shown, or has no support, has not been excluded. Some causes are not covered at all.

The lists shall be derived from the loaded artifacts, not written by hand. A cause can find support for a partner only when at least one `supports` or `indicates` relationship to it meets all of these:

- The eligibility policy makes it eligible for that partner and does not mark it `CONSIDERATION_ONLY`. If a cause has only marked relationships that meet the other conditions, the notice says that it can only be raised for consideration.
- It has at least one explicitly defined condition, and all its conditions can be executed: they use supported operators and are mapped to inputs.
- Its source concept can be reached from a mapped input or an approved derived finding.

A relationship without conditions is never evaluated successfully because nothing contradicts it. It stays unsupported because no approved semantics exist for it (GES-041), and it cannot make a cause supportable. POI is the example: its three relationships have no conditions, so POI is listed as not evaluated. It can still be named under Section 3.7 with the complete text.

**Graph order.** Every list of causes derived from the graph follows the order of the nodes in the knowledge graph. This covers the lists of this notice and the causes of Section 3.7. The order has no clinical meaning. The order of candidates is not affected; it stays as Differential Ranking defines it.

Causes are the graph nodes of type `diagnosis` and `condition`, except Unexplained infertility. A cause that can find support for neither partner is listed as not evaluated. The earlier sentence that male-factor infertility is not evaluated appears only with a graph for which that is the case. The derivation uses no patient data, so the notice is the same for every case.

### 3.9 Examples of candidate cards (added 2026-12-24)

These cards use the records of the prepared cases for vignettes 1 and 2. They show content and order, not layout, and are not clinical validation. They were updated by hand for graph 3.0.0 on 2026-12-26 and are not output of the application.

**PCOS, vignette 1**

> **Polycystic ovary syndrome (PCOS)**
>
> Provisional. Not a diagnosis. Three of three features; two are required. Other causes are not excluded. The criteria for adults are used, because the recorded age is 29. The limit of 18 years is a convention of this application, not of the cited source.
>
> At least one recorded finding matches the evidence this application uses for this cause. This does not mean that diagnostic criteria are met or that other causes have been excluded.
>
> **Based on**
>
> - Excess hair growth (hirsutism): "excess hair growth". "Adult pathway; hirsutism is predictive, while acne in isolation is a weak predictor and must not be substituted for the criterion."
> - Testosterone result: raised (total testosterone). Recorded as Raised. "Adult pathway; assess with source-recommended methods and assay-specific reference ranges."
> - Menstrual pattern: "Periods every 35 to 60 days". Recorded as Oligomenorrhea. *Chosen when the case was prepared; a doctor must confirm it.* "One possible PCOS feature; it is not sufficient by itself."
> - Polycystic ovarian morphology: "polycystic ovarian morphology in both ovaries" (transvaginal ultrasound). "PCOM is one criterion only; PCOM alone must not establish PCOS."
>
> **What the source says**
>
> - "Adult diagnosis requires two of clinical/biochemical hyperandrogenism, ovulatory dysfunction, and PCOM; other aetiologies require exclusion." (SRC-007, PDF p. 4)
> - "Clinical hyperandrogenism guidance identifies hirsutism as relevant and cautions that isolated acne is a weak predictor." (SRC-007, PDF p. 6)
>
> *POI is connected to findings in this case but cannot be evaluated by this version. This does not indicate that POI is present or suspected, and it has not been excluded.*

Excess hair growth and the raised testosterone are one feature, androgen excess (LG001). The four findings are therefore three features, not four. The recorded acne is not part of the basis.

The vignette states only "Periods every 35 to 60 days". Oligomenorrhea is an interpretation made when the case was prepared, not a stated or established fact. The application never derives it from the cycle length (CIN-019). Until a doctor confirms it, the support that rests on it is conditional on that confirmation, and an explanation or report shall say so. Without the classification, as when the vignette is loaded in the application, the menstrual line and the POI line are absent. The candidate then rests on excess hair growth, the testosterone result and the ovarian morphology, which are two of three features.

**FHA, vignette 2**

> **Functional hypothalamic amenorrhea (FHA)**
>
> Provisional. Not a diagnosis.
>
> At least one recorded finding matches the evidence this application uses for this cause. This does not mean that diagnostic criteria are met or that other causes have been excluded.
>
> **Based on**
>
> - LH result: low. Recorded as Low. Menstrual pattern: "No period for 8 months". Recorded as Amenorrhea. *Chosen when the case was prepared; a doctor must confirm it.* "Low or low-normal LH is part of the characteristic profile described; interpret with the full evaluation, not alone."
> - Estradiol result: low. Recorded as Low. FSH result: low. Recorded as Low. The same menstrual pattern record. "Estradiol below 50 pg/mL is described as characteristic; the source explicitly states that no single estradiol value confirms FHA."
>
> **What the source says**
>
> - "Characteristic profile includes low/low-normal LH, normal FSH usually higher than LH, and estradiol below 50 pg/mL; the passage expressly states that no single estradiol value confirms FHA." (SRC-010, PDF p. 10)
> - "In amenorrhea, serum FSH and estradiol can distinguish premature ovarian insufficiency (FSH above 25 IU/L) from hypothalamic amenorrhea (low or normal FSH and low estradiol)." (SRC-003, PDF p. 4)
>
> *POI is connected to findings in this case but cannot be evaluated by this version. This does not indicate that POI is present or suspected, and it has not been excluded.*

FSH is recorded as low here. The POI line appears only because the menstrual pattern, FSH and estradiol records are connected to POI in the graph. It does not mean that the low FSH points to POI. The source passage describes a raised FSH in POI, but the application does not evaluate that criterion, so it also does not state that POI is excluded. The amenorrhea classification needs a doctor's confirmation in the same way as in vignette 1, and all support for this candidate depends on it.

### 3.10 Further texts (added 2026-12-26)

The [amendment record](reference-range-and-next-step-amendment.md) defines these texts. They change no candidate, group, status or suggestion.

| Text | Section |
|---|---|
| A cause that cannot be evaluated yet because a classification is missing | 5.2 |
| A recorded result that does not fit a supported cause | 6.1 |
| Parts of the basic work-up without a record | 6.2 |
| Notes where guidelines differ | 6.3 |
| Range comparison, and its use for a cause | 2.3 |

They shall stay visible where the doctor needs them to understand the result, and shall not be hidden in technical detail.

## 4. Investigation explainability

Each investigation linked to an open question shall preserve:

- investigation node identity and name;
- assessed target node;
- original `assesses` edge and source-to-target direction;
- candidate or unresolved finding that makes the target relevant;
- relevant clinical inputs and subject attribution;
- applicability state;
- performance state;
- result availability;
- result information state;
- usable result mapping, if any;
- embedded evidence references;
- its status and every reason (Next-Step Prioritization Section 3.1);
- related results, described as related and not as this investigation's result;
- relevant timing, method, repeat-test, or validity limitations;
- the fact that it is not an instruction to order or prescribe.

An investigation that assesses multiple targets shall present the investigation once while explaining each target relationship separately.

Graph coverage alternatives shall identify:

- relevant unresolved targets;
- the Outstanding investigations that could cover them;
- the source edges and evidence;
- which alternatives are tied;
- that graph-minimal coverage is not clinically optimal or clinically necessary.

## 5. Evidence traceability

The application shall preserve graph relationship evidence independently from patient-specific support.

Three concepts shall remain separate:

1. Patient-specific graph support.
2. Certainty or quality of underlying medical evidence.
3. Statistical probability.

Embedded evidence metadata shall be preserved where available:

- source identifier;
- document;
- year;
- source version;
- locator;
- passage summary;
- evidence status;
- URL or DOI.

Evidence describes or supports a graph relationship. It does not establish that an individual patient has a condition.

The application shall not invent evidence-certainty labels or weights. If no approved evidence-certainty classification exists, the output shall state that no approved evidence-certainty classification is available. Available raw evidence metadata may still be displayed as recorded. Absence of an approved classification shall not be misrepresented as proof that the underlying medical evidence has no certainty.

## 6. Information states and uncertainty

Explanations shall use the six approved clinical information states:

- positive;
- negative;
- unknown;
- missing;
- not assessed;
- not applicable.

The explanation shall also distinguish graph evaluation outcomes:

- satisfied;
- not satisfied;
- indeterminate;
- not evaluable;
- unsupported or unresolved.

An explicitly negative finding shall not become candidate-level contradiction or an alternative diagnosis unless an approved graph or clinical semantic rule establishes that meaning.

Missing and unknown findings shall not be displayed as negative or normal.

Not assessed shall not be described as negative.

Known not applicable shall be described as not applicable, not missing.

Conflicting clinical inputs shall remain visible with available source and timing. The explanation shall not silently select one.

If information is insufficient:

- state what is insufficient;
- identify the relevant missing or indeterminate relationship;
- remain provisional;
- do not imply that the candidate is unlikely.

## 7. Investigation applicability and result communication

Applicability, performance, result availability, and result information state shall remain separate.

The explanation shall communicate:

- whether the investigation applies;
- whether performance is known;
- whether a report is available;
- whether the result state is positive, negative, unknown, missing, not assessed, or not applicable;
- whether a result has usable graph mapping;
- whether a result comes from the investigation's own record or is only related;
- that a performed investigation does not show that the question was assessed.

Each status shall have its own wording and shall not be described as another. Contradictory records of one investigation shall carry a neutral data-consistency warning, whether or not a question is open (Next-Step Prioritization Section 3.2).

An earlier investigation that did not address a question shall not be described as a reason to repeat it.

A performed investigation with an unavailable report shall not be described as having a recorded result.

A result explicitly unknown shall not be described as missing, negative, or normal.

Positive and negative result labels shall affect graph concepts only through approved clinical-input mappings and graph-evaluation semantics.

No positive result shall universally establish a target. No negative result shall universally exclude a target or candidate.

## 8. Clinical safety boundaries

The application shall:

- provide clinical decision support;
- communicate that results are provisional;
- leave interpretation and decisions to the doctor;
- not confirm infertility causes;
- not independently prescribe tests or treatment;
- not infer medical relationships absent from the graph;
- not convert graph prose into executable rules;
- not invent probabilities, diagnostic scores, urgency, or clinical priority;
- not convert risk factors or evaluation triggers into diagnosis proof;
- not convert missing information into negative findings;
- not present unsupported relationships as established patient-specific conclusions;
- not infer partner attribution or reproductive roles;
- not hide conflicting or incomplete information.

The doctor remains responsible for clinical interpretation and decisions.

## 9. Out-of-depth and unsupported cases

The application shall communicate an out-of-depth or unsupported case when:

- a clinical input has no approved graph mapping;
- a graph relationship has unsupported semantics;
- a condition or logical-group operator is unsupported;
- candidate placement depends on structural graph context only;
- an open question has no approved investigation link (Not evaluable);
- a connected cause cannot be evaluated by this version;
- conflicting inputs prevent safe evaluation;
- the graph does not cover the entered clinical concept.

The explanation shall preserve the original input and identify the limitation.

It shall not invent an alternative explanation to fill the gap.

Unsupported evaluation shall remain distinct from clinical negative information.

Investigation applicability that is unknown or unanswered shall be named as such with the investigation. It shall not hide a relevant investigation and shall not automatically become unsupported clinical evaluation or a negative result. Known inapplicability remains not applicable and is distinct from both unknown applicability and unsupported graph semantics.

An unsupported or invalid graph reference that prevents safe graph interpretation shall remain an unsupported graph evaluation or an invalid graph-reference limitation. An evidence reference or source locator that is unavailable, incomplete, or cannot be opened shall produce an evidence-incomplete or traceability limitation. It shall not automatically invalidate an otherwise supported graph evaluation or turn a candidate into an unsupported candidate. Raw evidence metadata shall be preserved as recorded, and the application shall not claim that an unavailable source was inspected.

## 10. Explainability presentation principles

The interface shall use:

- a concise explanation first;
- an expandable or inspectable reasoning detail;
- visible missing and uncertain information;
- relationship, edge, and evidence identifiers that the doctor can open in the closed section "Reference details" of each explanation;
- direct traceability from clinical input to graph concept and candidate or investigation;
- explicit provisional and out-of-depth labels;
- no unexplained ranking numbers;
- no probabilities or decorative confidence indicators.

The normal presentation shall be understandable to a doctor who does not know the graph structure. Graph identifiers shall support inspection without overwhelming the concise explanation. Outside "Reference details", the interface shall not use technical terms of the application such as graph, node, edge or mapping (FAR-097). Identifiers, original descriptions, evidence and source references shall all stay available there (FAR-098).

Detailed visual layout belongs to the future frontend specifications.

## 11. Reports and exported explanations

Saved or exported assessments shall preserve:

- case and assessment context;
- assessment date or snapshot context where approved;
- provisional candidate presentation groups;
- candidate explanations and supporting findings;
- partner and couple subject attribution;
- missing and indeterminate information;
- investigation suggestions and explanations;
- graph coverage alternatives, if included;
- relevant evidence references;
- limitations and unsupported or out-of-depth states;
- the non-diagnostic nature of the result.

Explainability shall not disappear merely because results are exported.

Detailed export formats and report layout belong to reporting specifications.

## 12. Functional requirements

| ID | Requirement | Status / trace |
|---|---|---|
| ECS-001 | The application shall explain why each candidate is in its differential presentation group. | Established; assignment and approved differential ranking |
| ECS-002 | A candidate explanation shall trace its supporting input through an approved graph mapping and relationship to the candidate. | Established; `REQ-010`, `REQ-013` |
| ECS-003 | Candidate explanations shall preserve partner-one, partner-two, and couple subject attribution. | Established; patient and couple case model |
| ECS-004 | Candidate explanations shall show eligible satisfied relationships and relevant intermediate concepts. | Established; graph-evaluation semantics |
| ECS-005 | Candidate explanations shall show indeterminate, not-satisfied, not-evaluable, unsupported, and unresolved relationships separately. | Established; graph-evaluation semantics |
| ECS-006 | A Group 1 candidate shall remain provisional and shall not be described as confirmed or most likely. | Established; Constitution Article I; differential ranking |
| ECS-007 | A Group 2 candidate shall not be described as unlikely or negatively supported. | Established; differential ranking |
| ECS-008 | Candidate explanations shall not imply that tied candidates have equal diagnostic probability. | Approved differential-ranking decision |
| ECS-009 | An investigation explanation shall identify the investigation, target, edge, relevance reason, subject, evidence, and limitations. | Established; `REQ-012`, `REQ-013`; next-step prioritization |
| ECS-010 | When one investigation assesses multiple targets, the explanation shall preserve each target relationship without duplicating the investigation. | Established; next-step prioritization |
| ECS-011 | Graph coverage alternatives shall explain covered unresolved targets and shall remain labeled as graph coverage, not clinical optimality. | Established; next-step prioritization |
| ECS-012 | Every graph relationship explanation shall preserve edge identity, direction, description, and embedded evidence references. | Established; knowledge graph contract |
| ECS-013 | Evidence shall be presented as support for graph relationships, not patient-specific diagnosis certainty. | Established; Constitution Article V |
| ECS-014 | The application shall not invent evidence-certainty scores or patient probabilities. | Established; Constitution Article V |
| ECS-015 | The six clinical information states shall be presented distinctly and consistently. | Established; Constitution Article IV; clinical input model |
| ECS-016 | Missing and unknown findings shall not be displayed as negative or normal. | Established; Constitution Article IV |
| ECS-017 | A negative finding shall not independently contradict or exclude a candidate unless approved semantics establish that meaning. | Approved graph-evaluation and differential decisions |
| ECS-018 | Not satisfied, indeterminate, not evaluable, and unsupported shall not be conflated. | Established; graph-evaluation semantics |
| ECS-019 | Known inapplicable information shall not be described as missing. | Established; graph-evaluation semantics |
| ECS-020 | Conflicting inputs shall remain visible and shall not be silently resolved by precedence. | Established; clinical input model |
| ECS-021 | Investigation applicability, performance, result availability, and result information state shall remain separate in explanations. | Established; next-step prioritization |
| ECS-022 | A performed investigation with an unavailable report shall not be described as having usable information. | Established; next-step prioritization |
| ECS-023 | Positive and negative investigation results shall be explained only through approved mappings and graph-evaluation semantics. | Established; next-step prioritization |
| ECS-024 | The application shall not present unsupported mappings or graph relationships as established conclusions. | Established; Constitution Articles II–III |
| ECS-025 | Out-of-depth cases shall preserve the original input and explain the limitation. | Established; Constitution Articles III–IV |
| ECS-026 | Unsupported evaluation shall not be described as a clinical negative or normal result. | Established; graph-evaluation safety |
| ECS-027 | The application shall communicate that it does not replace the doctor or confirm diagnoses. | Established; Constitution Article I |
| ECS-028 | The application shall not present urgent, invasive, cost, probability, or priority claims without approved semantics. | Established; Constitution Article V |
| ECS-029 | Exported assessments shall preserve provisional status, candidates, findings, investigations, evidence, and limitations. | Established; assignment reporting requirements |
| ECS-030 | Graph identifiers may be exposed for traceability without being required to understand the concise explanation. | Proposed presentation requirement; requires frontend review |
| ECS-031 | A Group 1 candidate card shall show the content and order of Section 3.6. | Project Owner decision, 2026-12-24 |
| ECS-032 | Short relationship descriptions shall follow the deterministic rule of Section 3.6. A malformed description or evidence selection shall stop startup and shall never appear as an incomplete explanation. | Project Owner decision, 2026-12-24 |
| ECS-033 | A connected cause that cannot be evaluated shall be shown only under Section 3.7, with its wording, apart from candidates and suggestions. | Project Owner decision, 2026-12-24 |
| ECS-034 | Every result shall state which causes this version can evaluate, derived under Section 3.8. | Project Owner decision, 2026-12-24 |
| ECS-035 | Investigation statuses, related results and contradictory records shall be explained as Next-Step Prioritization Sections 3.1 and 3.2 define them. | Project Owner decision, 2026-12-24 |
| ECS-036 | The texts of Section 3.10 shall be shown under the conditions of the amendment record, neutrally and without stating which entry would lead to a cause. | Project Owner decision, 2026-12-26 (D6, D9 to D11) |

## 13. Acceptance criteria

1. A candidate explanation traces at least one clinical input through an approved graph mapping and edge to the candidate and preserves subject attribution. **ECS-002, ECS-003**
2. A candidate in Group 1 identifies eligible satisfied support and does not claim diagnosis or likelihood. **ECS-001, ECS-006**
3. A candidate in Group 2 explains indeterminate evidence and does not claim negative or unlikely status. **ECS-005, ECS-007**
4. Satisfied and indeterminate relationships remain visible together in one candidate explanation. **ECS-004, ECS-005**
5. An explicit negative result is shown as Not satisfied for the applicable condition and not as candidate-level contradiction. **ECS-017, ECS-018**
6. Missing or unknown information remains Missing or Unknown and is never rendered as Negative or Normal. **ECS-015, ECS-016**
7. Known inapplicable information is labeled Not applicable and is not described as Missing. **ECS-019**
8. Conflicting inputs remain visible and no value is silently chosen. **ECS-020**
9. An explanation includes edge identity, direction, relationship description, and available evidence metadata. **ECS-012**
10. Evidence links support graph relationships but do not establish patient diagnosis probability. **ECS-013**
11. The output contains no invented certainty score, probability, percentage, or decorative confidence indicator. **ECS-014**
12. An investigation explanation identifies the node, target, edge, candidate or unresolved finding, subject, and state limitations. **ECS-009**
13. An investigation assessing multiple targets explains all target relationships without presenting duplicate investigation actions. **ECS-010**
14. A graph coverage alternative identifies covered unresolved targets and states that it is graph coverage rather than a clinically optimal panel. **ECS-011**
15. An unsupported clinical mapping is preserved as unsupported or unmapped and does not produce graph-supported explanation. **ECS-024, ECS-025**
16. An unsupported relationship produces an out-of-depth explanation, not a clinical negative. **ECS-026**
17. A performed investigation with an unavailable report is shown with Performed and Report unavailable, not as producing a usable result. **ECS-021, ECS-022**
18. Positive and negative investigation results are explained only through approved mappings and graph semantics. **ECS-023**
19. Exported results preserve candidate groups, findings, subject attribution, investigations, evidence, limitations, and provisional status. **ECS-029**
20. The concise explanation identifies the engine as decision support and leaves clinical interpretation with the doctor. **ECS-027**
21. Each of the 17 supporting relationships gives a short description that ends before the marker, and the complete description is in the detail. A test graph without the marker shows the complete description. One with an empty clinical part or two markers does not start. **ECS-031, ECS-032**
22. The Tubal factor infertility card still says "Risk history only, not demonstrated tubal obstruction." **ECS-032**
23. Removing an entry from the evidence selection, pointing it at no record, or adding an entry for a relationship outside the 17, such as E035, stops startup. The other 12 `supports` and `indicates` relationships need no entry. **ECS-032**
24. A PCOS card reached from recorded amenorrhea names POI with the complete wording of Section 3.7, and so does the FHA card of vignette 2 with a low FSH. No card uses a shorter form. POI is in no candidate group because of it, and opens no question or suggestion. One partner's records never add a cause to the other partner's card. **ECS-033**
25. The derived notice names seven causes that can find support for the Female partner, and thyroid dysfunction as one that can only be considered. It names two for the Male partner. When a test graph or policy changes what can be evaluated, the notice changes. A test graph in which a cause has only relationships without conditions lists that cause as not evaluated. All lists follow graph order. **ECS-034**
26. Candidate groups, their order, relationship outcomes and evidence are identical before and after the amendment of 2026-12-24 for every stored case. **ECS-031, ECS-033, ECS-034**
27. The cards for the prepared cases of vignettes 1 and 2 have the content of Section 3.9. The note that a doctor must confirm the menstrual classification is visible on them without opening detail. **ECS-031**

## 14. Out-of-depth and unresolved-detail handling

Out-of-depth handling shall be explicit and shall not hide technical ambiguity.

The application shall distinguish:

- unsupported graph structure;
- unmapped clinical input;
- unresolved method or timing context;
- conflicting input;
- graph coverage beyond supported target relationships.

Unknown or unanswered applicability shall be shown for the partner concerned. It shall not trigger an unsupported clinical negative.

Timing or method uncertainty shall remain timing or method context unless approved semantics establish applicability changes.

Unavailable or unopenable evidence shall remain an evidence-incomplete or traceability limitation. Invalid or unsupported graph references that prevent interpretation remain graph-structure or graph-reference limitations and shall not be treated as evidence-access limitations.

## 15. Unresolved decisions

### Resolved by this specification

- Candidate and investigation explanations shall retain graph evidence and subject attribution.
- Evidence certainty shall remain separate from patient support and probability.
- Missing, unknown, and negative findings shall remain distinct.
- Unsupported and out-of-depth cases shall be explained rather than forced.
- Group 1 and Group 2 candidates shall remain provisional.
- Exported explanations shall preserve limitations and non-diagnostic status.
- The Group 1 card, the connected-cause line and the coverage notice have approved content and wording (2026-12-24).

### Deferred to another named specification

| Matter | Owner |
|---|---|
| Frontend workflows, input/search, and assessment results | `04-frontend/frontend-workflows-input-and-results.md` |
| Report content and layout | `05-reporting/report-content-and-layout.md` |
| Export formats and file handling | `05-reporting/export-and-file-handling.md` |
| Vignette validation and claims limits | `06-quality-and-delivery/clinical-validation-and-vignettes.md` |

### Requires explicit user approval

1. Exact concise explanation wording and out-of-depth warning language beyond Sections 3.6 to 3.8 and the approved frontend messages.
2. Whether evidence status or certainty metadata shall be displayed and under which approved framework.
3. Whether graph identifiers are always visible or selectively expandable.
4. Whether any future validated evidence-strength framework may affect ranking or support display.

These decisions shall not be resolved by invented clinical wording or uncertainty scales.

### Blocking approval or implementation

The following implementation dependencies remain:

- approved clinical-input and graph mappings;
- approved graph-evaluation semantics;
- approved differential presentation categories;
- approved next-investigation relevance mappings;
- approved export and reporting scope.

This specification does not block drafting or conceptual implementation planning, but visible implementation requires the owning mapping and reporting specifications to be approved.

## 16. Traceability

| Requirement / section | Authority |
|---|---|
| Doctor-facing graph explanations | Assignment Scenario and Part 2; `REQ-010` |
| Missing, uncertain, and negative information | Constitution Article IV; `REQ-004`, `REQ-005`, `REQ-011` |
| Evidence and source traceability | Assignment Part 2; `REQ-013`; knowledge graph contract |
| Provisional candidates and no confirmed diagnosis | Constitution Article I; `REQ-009`, `REQ-017` |
| No probability or arbitrary ranking | Constitution Article V; `REQ-015` |
| Investigation explanations | Assignment Part 2; `REQ-012`; next-step prioritization |
| Two-group differential presentation | Approved differential-ranking decision |
| Report and export preservation | Assignment Part 2, item 3; project reporting requirements |
