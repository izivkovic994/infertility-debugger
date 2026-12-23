# Vignette 1: assessment report

**Provisional decision support. No diagnosis is established. The doctor interprets and decides.**

## 1. Case summary

- Woman: age: 29
- Couple: trying duration: 14 months

## 2. Clinical findings

| Person | Finding | As recorded | Context | Graph concept |
|---|---|---|---|---|
| Woman | menstrual pattern | Periods every 35 to 60 days; recorded as oligomenorrhea | — | Menstrual pattern |
| Woman | acne | present | — | None; kept but not used |
| Woman | hirsutism | excess hair growth | — | None; kept but not used |
| Woman | body weight | BMI 31 | — | Body-weight context |
| Woman | pcom report | polycystic ovarian morphology in both ovaries | Transvaginal ultrasound | Polycystic ovarian morphology (PCOM) |
| Woman | testosterone result | raised; recorded as raised | Total testosterone | Testosterone |
| Woman | information | No other blood tests yet | — | None; kept but not used |
| Partner | semen analysis | normal | — | Semen analysis |

## 3. Provisional candidate causes

**Supported by recorded findings**

- **Polycystic ovary syndrome (PCOS)**, provisional. Basis:
  - Biochemical hyperandrogenism: Adult pathway; assess with source-recommended methods and assay-specific reference ranges.
  - Ovulatory dysfunction: One possible PCOS feature; it is not sufficient by itself.
  - Polycystic ovarian morphology (PCOM): PCOM is one criterion only; PCOM alone must not establish PCOS.

**Needing clarification**

- Unexplained infertility: Parallel unresolved couple-level candidate; incomplete or missing E045-E049 sufficiency does not establish unexplained infertility.

## 4. Order and ties

Candidates supported by recorded findings come before candidates needing clarification. There are no scores or probabilities.

No group holds more than one candidate, so there is no tie.

## 5. Supporting evidence and graph relationships

### Polycystic ovary syndrome (PCOS)

- **Testosterone → indicates → Biochemical hyperandrogenism (E022)**, an intermediate step
  - Findings (Woman): testosterone result: raised; recorded as raised
  - Meaning: Only an appropriately elevated result interpreted using assay-specific ranges supports the finding; no universal numeric threshold is added. Reasoning contribution: Links the reported analyte to its distinct biochemical finding. Structured condition: testosterone recorded as raised against its own laboratory range.
  - Sources: SRC-007
- **Biochemical hyperandrogenism → supports → Polycystic ovary syndrome (PCOS) (E015)**
  - Findings (Woman): testosterone result: raised; recorded as raised
  - Meaning: Adult pathway; assess with source-recommended methods and assay-specific reference ranges. Reasoning contribution: Represents the biochemical criterion without inventing a threshold. Structured condition: the testosterone result behind the biochemical finding is recorded as raised against its own laboratory range.
  - Sources: SRC-007
- **Menstrual pattern → indicates → Ovulatory dysfunction (E001)**, an intermediate step
  - Findings (Woman): menstrual pattern: Periods every 35 to 60 days; recorded as oligomenorrhea
  - Meaning: General medical context: Irregular menstrual patterns, oligomenorrhea, or amenorrhea may indicate an ovulatory-pattern abnormality; regular cycles do not establish all aspects of fertility. Machine-evaluable trigger: E001 is satisfied only when the mapped input contains a consistent, explicitly clinician-recorded classification of OLIGOMENORRHEA or AMENORRHEA. A recognized regular or other/ambiguous classification does not satisfy the condition and leaves the edge indeterminate under its condition-outcome policy. Missing, unknown, incomplete, or conflicting classifications remain indeterminate; unrecognized classifications are unsupported. The application does not classify raw measurements. A satisfied result is an intermediate finding, not a PCOS diagnosis.
  - Sources: SRC-003
- **Ovulatory dysfunction → supports → Polycystic ovary syndrome (PCOS) (E016)**
  - Findings (Woman): menstrual pattern: Periods every 35 to 60 days; recorded as oligomenorrhea
  - Meaning: One possible PCOS feature; it is not sufficient by itself. Reasoning contribution: Connects the cycle-related finding to one criterion in the PCOS framework. Structured condition: the menstrual classification behind the ovulatory finding is recorded as oligomenorrhea or amenorrhea.
  - Sources: SRC-007
- **Polycystic ovarian morphology (PCOM) → supports → Polycystic ovary syndrome (PCOS) (E017)**
  - Findings (Woman): pcom report: polycystic ovarian morphology in both ovaries
  - Meaning: PCOM is one criterion only; PCOM alone must not establish PCOS. Reasoning contribution: Preserves the distinction between morphology and syndrome. Structured condition: polycystic ovarian morphology recorded as present.
  - Sources: SRC-007

## 6. Unmet conditions and unresolved information

**Checked, condition not met**

None.

**Cannot be decided yet**

None.

**Open questions**

- Polycystic ovary syndrome (PCOS) (Woman): no approved investigation link

## 7. Missing information

- Nothing is recorded as not done.
- Not mentioned, so unknown: thyroid function assessment, prolactin measurement, ovarian reserve assessment, ovulation assessment, tubal patency assessment.

Information that was not recorded is not treated as normal or negative.

## 8. Investigation suggestions

None. No open question has an approved link to an investigation that is still outstanding. This does not mean that no investigation is needed.

## 9. Graph coverage and limitations

- No combination of outstanding investigations covers the open questions.
- Reached but not evaluated, because the graph has no approved rule for them: E002, E005, E024, E025, E032, E033, E035, E039, E041, E042, E045, E046, E047, E049, E051.
- Connected to a record but not supported; this neither suspects nor excludes them: Diminished ovarian reserve, Functional hypothalamic amenorrhea (FHA), Hyperprolactinemia, Male-factor infertility, Premature ovarian insufficiency (POI), Thyroid dysfunction, Tubal factor infertility.
- Kept, but without an approved graph concept: age: 29; acne: present; hirsutism: excess hair growth; information: No other blood tests yet; trying duration: 14 months.

## 10. Sources

| Relationship | Source | Document | Location | What the passage says |
|---|---|---|---|---|
| E001 | SRC-003 | [Fertility evaluation of infertile women: a committee opinion](https://www.asrm.org/practice-guidance/practice-committee-documents/fertility-evaluation-of-infertile-women-a-committee-opinion-2026/), 2026 | PDF p. 2, printed p. 1028; ovulatory function | Menstrual history and cycle irregularity are used in assessing ovulatory function; clearly abnormal histories warrant evaluation of the cause. |
| E015 | SRC-007 | [Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome](https://doi.org/10.1093/humrep/dead156), 2023 | PDF p. 4, printed p. 1658; diagnostic framework | Adult diagnosis requires two of clinical/biochemical hyperandrogenism, ovulatory dysfunction, and PCOM; other aetiologies require exclusion. |
| E015 | SRC-007 | [Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome](https://doi.org/10.1093/humrep/dead156), 2023 | PDF p. 5, printed p. 1659; Table 4, recommendations 1.2.1–1.2.9 | Recommends total/free testosterone for biochemical hyperandrogenism, assay-quality considerations, and considering alternative causes including congenital adrenal hyperplasia. |
| E016 | SRC-007 | [Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome](https://doi.org/10.1093/humrep/dead156), 2023 | PDF p. 4, printed p. 1658; diagnostic framework | Adult diagnosis requires two of clinical/biochemical hyperandrogenism, ovulatory dysfunction, and PCOM; other aetiologies require exclusion. |
| E017 | SRC-007 | [Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome](https://doi.org/10.1093/humrep/dead156), 2023 | PDF p. 4, printed p. 1658; diagnostic framework | Adult diagnosis requires two of clinical/biochemical hyperandrogenism, ovulatory dysfunction, and PCOM; other aetiologies require exclusion. |
| E017 | SRC-007 | [Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome](https://doi.org/10.1093/humrep/dead156), 2023 | PDF p. 6, printed p. 1660; Table 4, recommendations 1.4.1–1.4.4 | Describes ultrasound use and PCOM assessment; the original recommendation table was visually checked. |
| E022 | SRC-007 | [Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome](https://doi.org/10.1093/humrep/dead156), 2023 | PDF p. 5, printed p. 1659; Table 4, recommendations 1.2.1–1.2.9 | Recommends total/free testosterone for biochemical hyperandrogenism, assay-quality considerations, and considering alternative causes including congenital adrenal hyperplasia. |

The sources support the relationships in general, not a finding in this patient. The application did not open them during the assessment.

## 11. Safety and status

- Every candidate is provisional. None is a diagnosis or an established cause.
- A risk factor or an imaging finding is not proof of disease or of a cause of infertility.
- Findings of one person are never used for the other.
- Produced by the generic engine with knowledge graph 2.2.0. This is not a clinical validation.
