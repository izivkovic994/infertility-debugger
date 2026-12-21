# Source Policy
## Evidence Management and Verification Requirements

## 1. Purpose

This document defines the rules governing the use, verification, interpretation, and citation of clinical evidence in the medical knowledge graph.

Its purpose is to ensure that every clinical relationship represented in the graph is traceable to an explicitly documented passage in an approved source.

The AI agent must treat the source packet as a closed evidence system.

**A medically plausible relationship is not sufficient. A relationship must be explicitly supported by an approved source before it can be included in the graph.**

This document supplements `AGENTS.md` and must be followed whenever researching, proposing, reviewing, or modifying nodes, edges, or clinical logical groups.

An approved source registry entry only authorizes that document as a possible source. A source-derived clinical constraint is a modelling safeguard, not evidence for every graph relationship. Each edge and each logical group that encodes a clinical criteria-combination rule must be verified against its own supporting passage.

---

## 2. Approved Source Registry

Only the following sources are approved for establishing clinical knowledge in this project.

### SRC-001 — WHO infertility guideline (summary of recommendations, 2025)

- Organization: World Health Organization.
- Document: WHO guideline for the prevention, diagnosis and treatment of infertility: summary of recommendations (2025).
- Year: 2025.
- Approved material: Summary of recommendations only; this is not the full WHO guideline.
- Official URL: [https://www.who.int/publications/i/item/B09599](https://www.who.int/publications/i/item/B09599)
- Primary coverage: Global recommendations on infertility diagnosis and treatment.

### SRC-002 — NICE NG257 (2026)

- Organization: National Institute for Health and Care Excellence.
- Document: Fertility problems: assessment and treatment.
- Guideline: NG257.
- Year: 2026.
- Official URL: [https://www.nice.org.uk/guidance/NG257](https://www.nice.org.uk/guidance/NG257)
- Primary coverage: Investigation procedures, diagnostic assessment, and recommended investigation order.

### SRC-003 — ASRM Fertility Evaluation (2026)

- Organization: American Society for Reproductive Medicine.
- Document: Fertility evaluation of infertile women: a committee opinion.
- Year: 2026.
- Publication date: 2026-10-01.
- DOI: 10.1016/j.fertnstert.2026.08.686.
- Official DOI URL: [https://doi.org/10.1016/j.fertnstert.2026.08.686](https://doi.org/10.1016/j.fertnstert.2026.08.686)
- Official URL: [https://www.asrm.org/practice-guidance/practice-committee-documents/fertility-evaluation-of-infertile-women-a-committee-opinion-2026/](https://www.asrm.org/practice-guidance/practice-committee-documents/fertility-evaluation-of-infertile-women-a-committee-opinion-2026/)
- Primary coverage: Female fertility evaluation and indications for investigation.

### SRC-004 — AUA/ASRM Male Infertility Guideline

- Organizations: American Urological Association and American Society for Reproductive Medicine.
- Document: Diagnosis and treatment of infertility in men.
- Original publication: 2020.
- Amendment: 2024.
- Official URL: [https://www.auanet.org/guidelines-and-quality/guidelines/male-infertility](https://www.auanet.org/guidelines-and-quality/guidelines/male-infertility)
- Primary coverage: Male infertility assessment and diagnostic evaluation.

### SRC-005 — WHO semen laboratory manual (sixth edition, 2021)

- Organization: World Health Organization.
- Document: WHO laboratory manual for the examination and processing of human semen.
- Edition: Sixth edition.
- Year: 2021.
- Official URL: [https://www.who.int/publications/i/item/9789240030787](https://www.who.int/publications/i/item/9789240030787)
- Primary coverage: Semen analysis, laboratory procedures, and interpretation.

### SRC-006 — ESHRE unexplained infertility guideline (2023)

- Organization: European Society of Human Reproduction and Embryology.
- Document: ESHRE evidence-based guideline on unexplained infertility.
- Year: 2023.
- Official URL: [https://www.eshre.eu/guideline/UI](https://www.eshre.eu/guideline/UI)
- Primary coverage: Required basic investigations and conditions for classifying infertility as unexplained.

### SRC-007 — International PCOS guideline (2023)

- Organization: International PCOS Guideline.
- Document: Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome.
- Year: 2023.
- DOI: 10.1093/humrep/dead156
- Official DOI URL: [https://doi.org/10.1093/humrep/dead156](https://doi.org/10.1093/humrep/dead156)
- Primary coverage: PCOS diagnostic criteria, diagnostic features, and exclusion of alternative causes.

### SRC-008 — ESHRE endometriosis guideline (2022)

- Organization: European Society of Human Reproduction and Embryology.
- Document: ESHRE guideline: Endometriosis.
- Year: 2022.
- Official URL: [https://www.eshre.eu/Guideline/Endometriosis](https://www.eshre.eu/Guideline/Endometriosis)
- Primary coverage: Endometriosis diagnosis, imaging, and surgical assessment.

### SRC-009 — ESHRE premature ovarian insufficiency guideline (2024)

- Organization: European Society of Human Reproduction and Embryology.
- Document: Evidence-based guideline: premature ovarian insufficiency.
- Year: 2024.
- DOI: 10.1093/hropen/hoae065
- Official DOI URL: [https://doi.org/10.1093/hropen/hoae065](https://doi.org/10.1093/hropen/hoae065)
- Primary coverage: Premature ovarian insufficiency, diagnostic criteria, and causes.

### SRC-010 — Endocrine Society functional hypothalamic amenorrhea guideline (2017)

- Organization: Endocrine Society.
- Document: Functional Hypothalamic Amenorrhea: An Endocrine Society Clinical Practice Guideline.
- Year: 2017.
- DOI: 10.1210/jc.2017-00131
- Official DOI URL: [https://doi.org/10.1210/jc.2017-00131](https://doi.org/10.1210/jc.2017-00131)
- Primary coverage: Functional hypothalamic amenorrhea, hypothalamic mechanisms, and associated factors.

### SRC-011 — Endocrine Society hyperprolactinemia guideline (2011)

- Organization: Endocrine Society.
- Document: Diagnosis and Treatment of Hyperprolactinemia: An Endocrine Society Clinical Practice Guideline.
- Year: 2011.
- DOI: 10.1210/jc.2010-1692
- Official DOI URL: [https://doi.org/10.1210/jc.2010-1692](https://doi.org/10.1210/jc.2010-1692)
- Primary coverage: Hyperprolactinemia, potential causes, diagnostic evaluation, and associated reproductive effects.

### 2.1. Source Registry Restrictions

1. These eleven entries constitute the complete approved source registry.
2. The AI must not introduce additional clinical references without explicit user approval.
3. Search engines, abstracts, bibliographies, and related publications may help locate passages within approved documents, but cannot independently establish clinical evidence.
4. If an approved source links to another publication, that publication is not automatically an approved source.
5. Different editions, amendments, and updates must not be silently substituted.
6. The exact document version, edition, amendment, or approved material used to support an edge or logical-group rule must be identifiable.

If a source is unavailable, inaccessible, or does not contain sufficient information, report the limitation.

Do not replace it with an alternative source.

---

## 3. Evidence Verification Requirements

### 3.1. Passage-Level Verification

Every proposed clinical edge and every logical group that encodes a clinical criteria-combination rule must be supported by a verified passage from an approved source.

A passage is considered verified only when:

1. The approved document has been accessed.
2. The relevant recommendation, section, table, or paragraph has been opened.
3. The actual wording has been examined.
4. The proposed relationship or criteria-combination rule has been compared with the passage.
5. The proposed claim does not extend beyond what the passage establishes.

A search result, abstract, citation title, or recommendation summary that has not been examined is not sufficient evidence.

### 3.2. Evidence Must Support the Entire Relationship

The evidence must support the actual meaning and direction of the edge.

For example, if a source establishes an association between a clinical factor and a condition, it cannot automatically support an edge claiming that the factor directly causes the condition.

Similarly:

- Association does not establish causation.
- A risk factor does not establish a diagnosis.
- A diagnostic finding does not necessarily establish a disease.
- A recommended investigation does not automatically establish a physiological mechanism.
- A normal result does not automatically exclude every related condition.

The AI must preserve these distinctions when translating source passages into graph relationships.

### 3.3. Multiple Supporting Sources

An edge may reference multiple approved sources when they independently support the same relationship or provide complementary qualifications.

However:

1. Each source must be individually verified.
2. Each source must have its own locator.
3. Sources must not be combined to create a relationship that neither source establishes.
4. Conflicting evidence must be documented rather than averaged or merged.

A single strong and directly relevant source is preferable to several indirect references.

---

## 4. Evidence Classification

Every proposed edge must be evaluated according to the nature of its supporting evidence.

The following distinctions are mandatory.

### 4.1. Established Physiological Relationships

Evidence describing established physiological processes, regulatory mechanisms, hormonal interactions, and biological functions.

Examples of relevant subject areas include:

- Hypothalamic regulation.
- Pituitary hormone secretion.
- LH and FSH functions.
- Thyroid function.
- Adrenal hormone production.
- Ovarian function.
- Energy availability and reproductive regulation.

Only explicitly documented physiological relationships may be represented as established mechanisms.

### 4.2. Clinical Associations

Evidence describing associations between clinical factors, symptoms, findings, risk factors, and conditions.

An association must not be represented as a proven causal mechanism unless the approved source explicitly supports causation.

### 4.3. Diagnostic Evidence

Evidence describing how clinical findings, laboratory results, imaging, history, or other investigations contribute to establishing or excluding a diagnosis.

The AI must distinguish between:

- Findings that support a diagnosis.
- Findings that are necessary diagnostic criteria.
- Findings that are sufficient under specified conditions.
- Findings that require additional investigation.
- Findings that help exclude alternative diagnoses.

These distinctions must be preserved in edge types and conditions.

### 4.4. Diagnostic Exclusions and Differential Considerations

Evidence describing conditions or alternative explanations that must be considered before establishing a particular diagnosis.

An exclusion relationship must not automatically be interpreted as proof that the alternative condition is present or absent.

---

## 5. Citation Format

Every edge and every clinical criteria-combination rule must contain structured evidence metadata.

The preferred format is:

```json
{
  "evidence": [
    {
      "source_id": "SRC-010",
      "document": "Endocrine Society Functional Hypothalamic Amenorrhea Guideline",
      "year": 2017,
      "source_version": "Exact edition, amendment, or approved material used",
      "locator": "Exact recommendation or section identifier",
      "passage_summary": "Accurate summary of the supporting passage.",
      "status": "VERIFIED",
      "doi": "10.1210/jc.2017-00131"
    }
  ]
}
```

This is an illustrative evidence structure. The locator and passage summary must be replaced with verified information before the evidence can be used.

### 5.1. Mandatory Citation Fields

Every evidence reference must identify:

- `source_id`: Identifier from the approved source registry.
- `document`: Document title or recognizable title.
- `year`: Publication year of the document being used.
- `source_version`: The exact edition, amendment, update, or approved material used, as identified by the source.
- `locator`: Recommendation number, section, table, paragraph, or another precise location.
- `passage_summary`: Concise and faithful description of the supporting evidence.
- `status`: `VERIFIED` for evidence included in the approved graph.

When available, include:

- `doi`
- `pmid`
- `url`

A DOI and/or PMID is supported as an optional identifier when applicable. A DOI, PMID, URL, source registry entry, or source-derived clinical constraint is not a replacement for an exact passage locator and examination of that passage.

### 5.2. Recommendation Numbers

When the source uses numbered recommendations, cite the exact recommendation number.

When no recommendation number exists, use the most precise available locator, such as:

- Section heading.
- Subsection.
- Table number.
- Figure number.
- Page number.
- Paragraph identifier.

Never invent a recommendation number or locator.

### 5.3. Passage Summaries

Passage summaries must accurately represent the source without introducing additional interpretations.

Do not present a paraphrase as a direct quotation.

Direct quotations should only be used when necessary and must accurately reproduce the source wording.

---

## 6. Evidence Status

Evidence verification must be explicit.

The following statuses should be used during development:

### VERIFIED

The relevant passage has been opened and examined, and it directly supports the proposed relationship.

### NEEDS_VERIFICATION

A potentially relevant passage or recommendation has been identified, but the original passage has not yet been examined.

### INSUFFICIENT

The examined passage does not adequately support the proposed relationship.

### CONFLICTING

Two or more approved sources provide conflicting or materially different positions.

### NOT_FOUND

No supporting passage has been identified in the approved source packet.

Only `VERIFIED` evidence can support an approved edge or clinical logical-group rule. Development statuses are research-tracking statuses; they are not valid substitutes for evidence in the final graph.

The other statuses are useful for research tracking but must not be treated as permission to introduce an edge.

Source approval and local document availability are source-level registry facts. Passage verification is claim-specific: record it for each evidence reference in the node/edge review materials, and serialize `status: "VERIFIED"` only for each passage actually examined and checked against its associated claim. Do not assign a document-wide passage-verification status or infer that an entire source was exhaustively reviewed from selected verified passages.

---

## 7. Handling Conflicting Guidelines

Different organizations may use different diagnostic criteria, investigation sequences, definitions, or recommendations.

The AI must not assume that the newest guideline automatically overrides all older guidelines.

When a disagreement is identified:

1. Identify the relevant sources.
2. Open and examine the passages from each source.
3. Describe the specific disagreement.
4. Identify whether the disagreement concerns diagnostic criteria, investigation methods, thresholds, or clinical recommendations.
5. Preserve each source's position.
6. Present the implications for graph modelling.
7. Request approval before deciding how the conflict should be represented.

### 7.1. No Silent Harmonization

The AI must never:

- Combine incompatible thresholds into a single threshold.
- Average numerical values from different guidelines.
- Merge different diagnostic criteria without documenting the distinction.
- Treat recommendations from different organizations as interchangeable.
- Omit a disagreement merely to simplify the graph.

If necessary, the graph may represent separate source-specific relationships or conditions, provided the schema supports this and the user approves the modelling decision.

---

## 8. Handling Missing or Ambiguous Evidence

The absence of supporting information must be treated explicitly.

If a proposed relationship cannot be verified:

1. Do not create the edge.
2. Identify which part of the relationship lacks support.
3. Report which approved sources were examined.
4. Explain whether the issue is missing evidence, ambiguous wording, or conflicting evidence.
5. Leave the relationship out of the graph unless further approved evidence becomes available.

The AI must not use its general medical knowledge to resolve an evidence gap.

### 8.1. No Inference Beyond the Source

The AI must not extrapolate:

- From one physiological mechanism to another undocumented mechanism.
- From an association to causation.
- From a diagnostic criterion to an undocumented exclusion.
- From one population to another without source support.
- From one numerical threshold to a different clinical context.
- From a recommendation to a stronger or broader clinical claim.

The scope and limitations of the original evidence must be preserved.

---

## 9. Source Usage in Patient Vignettes

The seven patient vignettes are provided as test scenarios.

They must not be treated as clinical evidence or used as justification for creating graph relationships.

Their purpose is to test whether the graph can represent the documented clinical information and support appropriate reasoning.

The following restrictions apply:

1. A vignette cannot independently justify a node or edge.
2. A clinical finding in a vignette does not establish a general clinical association.
3. A diagnosis suggested by a vignette does not establish diagnostic criteria.
4. An unreported finding must remain unknown.
5. The graph must not assume normality where information is missing.
6. Diagnostic conclusions must follow the approved source evidence, not assumptions about the intended answer to a vignette.

The vignettes can identify gaps in graph coverage, but any proposed addition must independently satisfy this source policy.

---

## 10. External Terminology and Identifiers

External terminology systems may be used only for identifier mapping, not as additional sources of clinical evidence.

The following are optional:

- Human Phenotype Ontology (HPO): https://hpo.jax.org
- Monarch Disease Ontology (MONDO): https://mondo.monarchinitiative.org

Their identifiers may be attached to existing graph concepts when an appropriate match is established.

Restrictions:

1. Do not create a node solely because an external terminology system contains an identifier.
2. Do not use terminology definitions to introduce new clinical relationships.
3. Do not assume two concepts are equivalent merely because their labels are similar.
4. Preserve the graph's own concept definitions.
5. If an exact terminology match cannot be established, leave the external identifier empty.

SemMedDB is not an approved source of clinical evidence for this project.

Its relationships, if ever examined, must independently satisfy all evidence verification requirements and receive explicit approval before use.

---

## 11. Evidence Audit

The AI must be able to explain the evidence behind every edge.

When asked to audit an edge or logical group, it must provide:

1. The edge or logical-group identifier.
2. For an edge, its source, target, type, and conditions; for a logical group, its target, operator, and members.
3. The supporting source, exact version, and locator.
4. A summary of the actual supporting passage.
5. An explanation of why the passage supports the relationship or combination rule.
6. Any relevant limitations or conflicting evidence.

An edge or clinical logical-group rule that cannot be traced to a verified passage must be flagged for review.

The AI must never claim that an edge is evidence-backed merely because a citation field is populated.

---

## 12. Final Evidence Principle

The knowledge graph must represent what the approved sources actually document, not what the AI believes to be medically correct.

Every relationship must be independently traceable, accurately classified, and appropriately qualified.

**If a relationship cannot be demonstrated through an examined passage in an approved source, it does not belong in the graph.**