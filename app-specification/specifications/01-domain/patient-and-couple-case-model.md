# Patient and Couple Case Model

**Status: Approved**

## 1. Purpose and scope

This specification defines the conceptual organization of an infertility evaluation: the clinical case, the couple, the individual partners, and the information attributed to each subject. It does not define a database schema, software classes, API data shapes, or frontend structure.

The application needs a case-level model because an infertility evaluation is performed for a couple, but the available information can belong to an individual partner or to the couple collectively. A case provides the stable context that keeps these subjects, their clinical inputs, assessments, reasoning results, and reports together.

Both partners are clinically relevant participants. The model shall not designate one partner as the primary patient or treat the other as supplemental. Subject attribution is independent of partner ordering.

This model depends on:

- `clinical-input-model.md` for the structure, information states, provenance, value representation, and subject-attribution requirement for individual clinical inputs.
- `knowledge-graph-contract.md` for graph concepts and evidence but not for partner identity or case organization.
- Future reasoning specifications for graph evaluation, differential ranking, and investigation prioritization.
- Future reporting specifications for clinical-report content and layout.

This specification does not add medical knowledge, graph concepts, diagnostic rules, or laboratory thresholds.

## 2. Core conceptual entities

| Entity | Conceptual responsibility |
|---|---|
| **Clinical case** | Represents one infertility evaluation and associates the couple, clinical information, assessments, reasoning results, and reports. |
| **Couple** | Represents the two partners collectively for one case. It is not synonymous with legal marriage and is not a third clinical person. |
| **Individual partner** | Represents one participant in the case and owns the partner-specific clinical inputs attributed to that person. |
| **Clinical information** | A recorded finding or context belonging to an individual partner or to the couple; it follows the state, provenance, mapping, and validation rules in `clinical-input-model.md`. |
| **Assessment** | A point-in-time evaluation of the clinical information currently available for the case. |

The central relationship is:

```text
Clinical case
  belongs to one Couple
    contains Partner one
    contains Partner two
  owns or references case-associated Clinical information
  may contain Assessment snapshots or evaluation context
  associates with reasoning results and clinical reports
```

An independent patient entity is not required outside the partner. Partner-specific clinical information belongs to a partner within the case; it shall not become a separate couple member after it is entered.

A couple-level clinical-information record is required. It represents information about both partners collectively or about their shared reproductive context. It does not duplicate partner-specific records.

## 3. Clinical case

A clinical case is the overall unit of infertility evaluation. It shall have a case identifier that is distinguishable from partner identifiers and the couple itself.

The case shall associate with:

1. exactly two partner slots for the couple;
2. couple-level clinical information;
3. individual clinical information attributable to each partner;
4. assessment context and results produced for that case; and
5. report or saved-output context, where reporting is supported.

The assignment requires loading or creating vignettes and changing findings to re-evaluate. It does not require a general case-management system, multiple users, or a requirement that every couple have many cases. Multiple cases for the same couple remain unresolved unless a later approved requirement establishes a need.

Minimal case metadata consists of case identity and, if available, the date or context needed to associate the evaluation with the vignette or clinical session. Complex lifecycle history is not established. A case may be active or completed only as a future implementation concept; no assignment requirement establishes detailed states or transitions.

The following are established from the project:

- A case is associated with exactly one couple for the evaluation.
- It can contain incomplete clinical information.
- It can be evaluated with findings from both partners.
- It can be updated and re-evaluated when findings change.
- Results and saved reports shall remain associated with the case from which they were produced.

The following are not established:

- whether case data is persistent across sessions;
- how a case is titled or identified for retrieval;
- whether a couple can have more than one case;
- permitted case lifecycle transitions; or
- a case-closing workflow.

These matters require approval before they are specified.

## 4. Couple representation

A couple is represented as the two partners collectively in the context of one clinical case. It shall not require either partner to be legally married and shall not imply any particular reproductive anatomy or family structure.

Couple-level information may include shared context, such as trying duration or other context that explicitly applies to the couple rather than an individual. Couple-level information shall be distinguished from partner-specific history, examination, laboratory, imaging, and semen-analysis findings.

Examples of required attribution:

| Information | Subject |
|---|---|
| A partner's menstrual pattern or hormones | The relevant individual partner |
| Semen-analysis result or specimen context | The partner who provided the specimen |
| Trying duration or shared pregnancy history | The couple |
| Ovulation, tubal, imaging, or other clinical findings | The partner or couple to which the source record assigns them |

The couple representation shall not duplicate partner findings, and partner findings shall not be copied into couple-level information merely for convenience. A genuinely couple-level result may affect the shared evaluation while remaining identifiable as couple-level.

If subject attribution is absent or ambiguous, it remains unresolved and shall not be assigned to partner one or partner two by default.

## 5. Individual partner representation

Each partner is represented as a distinct participant in the case. Stable partner slots should be used for identity within the case, such as partner one and partner two, rather than labels that infer clinical or reproductive attributes.

Each partner shall have:

- A case-local partner identifier or position;
- Any personal or demographic context needed by an established clinical input, such as the age supplied for a vignette; and
- All clinical information attributed to that partner.

The assignment supplies age for some vignettes and partner-specific semen-analysis or testing context. It does not require names, addresses, government identifiers, contact details, or extensive patient history fields.

The model shall not collect or infer:

- anatomy, history or findings from the fixed role of a partner (PCC-005);
- marital status;
- whether a partner is the "patient";
- a diagnosis or clinical state that is absent from the source record.

Clinically relevant role information shall be recorded only when it is supplied or separately approved. If the source describes "the woman" or "the female partner" and that attribution is clinically relevant, it may be preserved as an explicit domain label. A label shall not contradict the fixed role of PCC-005 and shall never move a record to the other partner. Semen-analysis information belongs to partner two, the Male partner.

## 6. Subject attribution

Every clinical input and derived finding presented to the reasoning engine shall retain a subject category:

- **Partner one**;
- **Partner two**; or
- **Couple collectively**.

The subject category is application/case metadata. It does not alter or reinterpret the clinical input. Detailed input states and mapping remain defined by `clinical-input-model.md`.

Attribution shall preserve:

- The partner that owns each individual finding;
- The distinction between a partner finding and the couple context;
- The investigation or specimen context where relevant;
- The case in which the information was recorded;
- Any explicit source or provenance available for the input.

When clinical information is passed to the reasoning engine:

1. the case is identified;
2. partner one and partner two findings remain separately attributable;
3. couple-level findings remain separately identifiable;
4. missing or not-assessed information remains distinct from negative or normal information; and
5. no partner finding is copied or merged into the other partner.

Reasoning and report results shall refer back to the attributed subject. Graph explanations shall not describe partner one evidence as partner two evidence, and they shall not imply that a couple-level finding belongs to only one partner.

If the assignment or vignettes use "female partner" or "male partner" labels, those labels are explicit source attributions. They correspond to the fixed roles of PCC-005 and shall not be used to infer unrecorded characteristics of either partner.

## 7. Relationship with the clinical input model

Inputs are associated with a clinical case and with one subject category. The case model organizes inputs; it does not redefine their categories or values.

The following relationships apply:

- A case may contain multiple inputs attributed to one partner.
- A case may contain inputs for both partners.
- A case may contain couple-level inputs.
- Each input retains its state, value, source context, provenance, and approved graph mapping from `clinical-input-model.md`.
- A partner or couple subject shall not be inferred for an unmapped input if the source attribution is unknown.
- Repeated findings remain distinct if their dates or contexts differ.
- A changed or additional input updates the available assessment context; it does not erase or silently rewrite earlier case information unless an explicit later user action is approved.

The case context provides where an input belongs. The clinical input model defines what was reported and in which information state. The reasoning engine decides how approved mappings are evaluated, using separate graph-evaluation specifications.

## 8. Assessment and temporal context

An assessment is a point-in-time evaluation of the clinical information available in a case. The initial evaluation and later reassessment are the only lifecycle forms established as necessary:

- **Initial assessment**: the evaluation performed from the case and findings initially available.
- **Reassessment**: a new evaluation after clinical information is added or changed.

The assignment requires that results update when a finding changes. It does not establish a detailed longitudinal patient record or require preserving every interim result.

The assessment shall associate with:

- The case;
- The clinical information available at evaluation time;
- Its reasoning results; and
- The report or saved output produced from those results, if reporting is required.

Preserving earlier assessment results is a proposed behavior that supports reproducibility and avoids misleading report comparisons. It is not established as mandatory persistence:

- The need to retain earlier assessments is unresolved.
- The need to distinguish case information edited after an assessment from the information used in that assessment is unresolved.
- The permitted reassessment lifecycle and whether an assessment can be reopened or finalized remain unresolved.

The active model shall at minimum identify which current case information was evaluated. It shall not claim that an earlier result reflects current information after the case changes.

## 9. Relationship with the reasoning engine and reporting

The case supplies one evaluation context containing:

- both partners' relevant individual findings;
- couple-level findings;
- explicit missing, unknown, negative, positive, not-assessed, and not-applicable states;
- approved clinical-input-to-graph mappings;
- available provenance and timing context.

The reasoning engine receives the subject-attributed case context and shall preserve attribution while:

- matching case information to graph concepts;
- explaining graph-supported candidate relationships;
- identifying relevant missing information;
- selecting or prioritizing graph-supported next actions; and
- producing results only for the evaluated case.

Candidate ranking and graph semantics are outside this specification.

Clinical reports shall identify the case and shall present individual findings under the correct partner or couple subject. The report shall not combine partner one and partner two findings under an undifferentiated "patient" label unless the report explicitly describes the information as couple-level.

If report support is saved independently, the saved result shall remain linked to the case and assessment context from which it was generated.

## 10. Privacy and data minimization

The case model shall collect only the couple context and clinical information needed for the approved infertility evaluation.

Requirements include:

- No names, contact information, government identifiers, or other identifying information solely to reproduce an assignment vignette.
- Partner demographics only when clinically necessary and supplied, not inferred.
- Clear association of every partner and clinical input with exactly one case.
- Separation of clinical information between cases so that one case cannot mix findings or results from another.
- Preservation of subject attribution while results and reports are associated with the case.

Authentication, authorization, encryption, storage technology, retention duration, access control, and export security belong in security and privacy specifications and implementation decisions. They are not prescribed here.

## 11. Functional requirements

| ID | Requirement | Status |
|---|---|---|
| PCC-001 | The application shall represent an infertility evaluation as a clinical case associated with exactly one couple. | Established |
| PCC-002 | A couple shall contain two distinct partner participants and shall not require legal marriage or imply a primary patient. | Established |
| PCC-003 | The case shall keep partner one, partner two, and couple-level clinical information distinguishable. | Established |
| PCC-004 | The case shall associate clinical inputs with the correct partner or with the couple collectively. | Established |
| PCC-005 | In Version 1 the two partners have fixed roles: partner one is the Female partner and partner two is the Male partner. The role decides only which relationships apply (GES-048). It shall not be used to infer anatomy, history, a finding or a primary patient. | Amended by the Project Owner on 2026-12-23 (TASK-037) |
| PCC-006 | The model shall collect only partner or demographic details required by an approved clinical input, and shall not require names or other unnecessary identifiers. | Established |
| PCC-007 | A semen-analysis or other partner-specific finding shall remain attributed to the partner who supplied or was assessed, even if that partner is not labeled by the other partner's position. | Established |
| PCC-008 | Couple-level information shall represent shared context or findings explicitly belonging to the couple, and shall not duplicate partner-specific findings. | Proposed - approval required |
| PCC-009 | A clinical input with unknown or ambiguous subject attribution shall remain unresolved and shall not be assigned to a partner by default. | Established |
| PCC-010 | Multiple clinical inputs may belong to the same partner, and each shall retain the states, provenance, values, and graph mappings required by `clinical-input-model.md`. | Established |
| PCC-011 | When an assessment is performed, the case shall provide both partners' relevant information and all relevant couple-level information without merging or transferring attribution. | Established |
| PCC-012 | When a finding changes, the application shall be able to create or update the reassessment context using the changed case information. | Established |
| PCC-013 | An assessment shall be associated with the case information available at evaluation time and shall not silently relabel current or earlier information. | Proposed - approval required |
| PCC-014 | Preserving earlier assessment results for longitudinal review shall not be assumed unless persistence or reassessment history is separately approved. | Proposed - approval required |
| PCC-015 | Reasoning results and clinical reports shall identify the correct case and shall present findings under the correct partner or couple subject. | Established |
| PCC-016 | The case model shall prevent information from one case from being mixed into another case. | Established |
| PCC-017 | A couple, partner, or case shall not be inferred to have unrecorded clinical findings, diagnoses, demographics, or testing states. | Established |
| PCC-018 | The age shall belong to one partner. The case shall have no common age. The age of partner one is required for an assessment (Clinical Input Model Section 6.6), and a rule for one partner shall use only the age of that partner. | Project Owner decision, 2026-12-26 |

## 12. Acceptance criteria

The case model is acceptable when the following scenarios can be verified:

1. A case can be created for two partners in their fixed roles, with each partner represented independently and no partner designated as primary. **PCC-001, PCC-002, PCC-005**
2. A partner-specific finding can be associated with partner one or partner two, and it remains separate from the other partner's findings. **PCC-003, PCC-004, PCC-007**
3. A couple-level finding or shared context can be associated with the couple rather than either partner. **PCC-008**
4. Changing one partner's finding does not alter or duplicate the other partner's findings. **PCC-010, PCC-012**
5. A case containing findings from both partners can be evaluated with each finding retaining its subject attribution. **PCC-011, PCC-015**
6. A semen-analysis result for one partner is reported separately from an absent partner test. An absent semen-analysis record is not converted to normal or negative. **PCC-007, PCC-009, PCC-017**
7. An incomplete partner record is evaluated, apart from the required age of partner one (PCC-018), without inventing age, sex, anatomy, reproductive role, history, or findings not supplied. **PCC-006, PCC-017**
8. A couple-level duration or shared history is not presented as an individual finding for either partner. **PCC-008**
9. Reasoning results and reports can be traced to the correct case and identify partner-specific versus couple-level evidence. **PCC-015, PCC-016**
10. When one case is updated or reassessed, findings and results from another case remain isolated. **PCC-012, PCC-016**
11. If reassessment behavior is implemented, a new evaluation reflects changed information while the model clearly identifies whether prior assessment results are preserved. **PCC-013, PCC-014**
12. Ambiguous subject attribution is preserved as unresolved and is not assigned to a partner solely by default. **PCC-009, PCC-005**
13. A case with an age only for partner two is refused. Its age is not used for partner one. **PCC-018**

## 13. Traceability and unresolved decisions

### Established requirements

- A couple is the unit of infertility evaluation and both partners' information shall be distinguishable. **Assignment, Scenario; `REQ-003`; Constitution Articles I and IV.**
- The doctor enters history, examination, hormone, imaging, and semen-analysis information, with positive/negative/unknown/missing/not-assessed/not-applicable distinctions preserved. **Assignment, Scenario and vignettes; `REQ-002`, `REQ-004`, `REQ-005`; `CIN-003`–`CIN-006`.**
- Semen analysis is partner-specific and an untested partner remains unassessed rather than normal. **Assignment Patient vignettes; `REQ-003`; `REQ-004`; graph node `SEMEN_ANALYSIS`.**
- When information changes, the application shall update the assessment outputs. **Assignment, Part 2 item 2; `REQ-014`.**
- The graph is the sole medical-knowledge authority and no partner identity or sex assumption shall alter graph content. **Constitution Articles II–III; knowledge graph contract.**
- Results and reports shall remain interpretable in the correct clinical context and shall preserve provisional, non-autonomous clinical use. **Constitution Articles I and III; `REQ-009`–`REQ-013`, `REQ-017`.**
- Personal information shall be limited to approved application purpose. **Constitution Article VI; `CIN-018`.**

### Graph facts used

- `SEMEN_ANALYSIS` is a male-factor assessment concept; it is not a generic partner node.
- `MALE_FACTOR_INFERTILITY` is a graph diagnosis/condition concept; it shall not be used to infer partner identity or assign a result.
- Individual, investigation, imaging, history, and couple-context nodes do not establish which partner supplied an observation.
- Subject attribution is application/case metadata and shall not be added to graph nodes or edges.

### Proposed decisions requiring approval

- Couple-level clinical information should be explicitly supported as a first-class subject category for genuinely shared context.
- An assessment should identify the case information available at evaluation time.
- Earlier assessment snapshots may be preserved to improve reproducibility, but this is not established by the assignment.
- Assessments may need statuses or lifecycle transitions in a later implementation specification.

### Unresolved decisions

- Whether a couple can have more than one clinical case.
- Whether case or assessment data persists and, if so, for how long.
- Exact case and assessment identifiers, titles, and lifecycle states.
- Whether repeated or conflicting measurements should be grouped into an assessment snapshot or remain only as current case inputs.
- Whether and how earlier reassessment results are retained, reopened, finalized, or displayed.

These unresolved matters shall not be silently decided by implementation.
