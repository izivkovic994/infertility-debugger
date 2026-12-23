# Vignette 2: assessment report

**Provisional decision support. No diagnosis is established. The doctor interprets and decides.**

## 1. Case summary

- Woman: age: 24
- Couple: trying duration: 12 months

## 2. Clinical findings

| Person | Finding | As recorded | Context | Graph concept |
|---|---|---|---|---|
| Woman | menstrual pattern | No period for 8 months; recorded as amenorrhea | — | Menstrual pattern |
| Woman | reported diet exercise training | runs about 70 km a week | — | Energy-availability context |
| Woman | body weight | BMI 18 | — | Body-weight context |
| Woman | pregnancy result | negative | — | None; kept but not used |
| Woman | lh result | low; recorded as low | — | Luteinizing hormone (LH) |
| Woman | fsh result | low; recorded as low | — | Follicle-stimulating hormone (FSH) |
| Woman | estradiol result | low; recorded as low | — | Estradiol |
| Woman | prolactin result | normal; recorded as normal | — | Prolactin |
| Woman | tsh result | normal | — | Thyroid-stimulating hormone (TSH) |
| Partner | semen analysis | normal | — | Semen analysis |

## 3. Provisional candidate causes

**Supported by recorded findings**

- **Functional hypothalamic amenorrhea (FHA)**, provisional. Basis:
  - Luteinizing hormone (LH): Low or low-normal LH is part of the characteristic profile described; interpret with the full evaluation, not alone.
  - Estradiol: Estradiol below 50 pg/mL is described as characteristic; the source explicitly states that no single estradiol value confirms FHA.
- **Polycystic ovary syndrome (PCOS)**, provisional. Basis:
  - Ovulatory dysfunction: One possible PCOS feature; it is not sufficient by itself.

**Needing clarification**

- Unexplained infertility: Parallel unresolved couple-level candidate; incomplete or missing E045-E049 sufficiency does not establish unexplained infertility.

## 4. Order and ties

Candidates supported by recorded findings come before candidates needing clarification. There are no scores or probabilities.

Tied: Functional hypothalamic amenorrhea (FHA), Polycystic ovary syndrome (PCOS). Candidates in one group are tied. Their order has no meaning, and they are not called equally likely.

## 5. Supporting evidence and graph relationships

### Functional hypothalamic amenorrhea (FHA)

- **Luteinizing hormone (LH) → supports → Functional hypothalamic amenorrhea (FHA) (E011)**
  - Findings (Woman): lh result: low; recorded as low; menstrual pattern: No period for 8 months; recorded as amenorrhea
  - Meaning: Low or low-normal LH is part of the characteristic profile described; interpret with the full evaluation, not alone. Reasoning contribution: Makes the reported low LH relevant without treating it as diagnostic. Structured condition: LH recorded as low, in recorded amenorrhea.
  - Sources: SRC-010
- **Estradiol → supports → Functional hypothalamic amenorrhea (FHA) (E013)**
  - Findings (Woman): estradiol result: low; recorded as low; fsh result: low; recorded as low; menstrual pattern: No period for 8 months; recorded as amenorrhea
  - Meaning: Estradiol below 50 pg/mL is described as characteristic; the source explicitly states that no single estradiol value confirms FHA. Reasoning contribution: Preserves a relevant low result as supporting evidence only. Structured condition: estradiol recorded as low together with FSH that is not recorded as raised, in recorded amenorrhea.
  - Sources: SRC-003, SRC-010

These relationships share a record, so they are not independent support: menstrual pattern (E011, E013).

### Polycystic ovary syndrome (PCOS)

- **Menstrual pattern → indicates → Ovulatory dysfunction (E001)**, an intermediate step
  - Findings (Woman): menstrual pattern: No period for 8 months; recorded as amenorrhea
  - Meaning: General medical context: Irregular menstrual patterns, oligomenorrhea, or amenorrhea may indicate an ovulatory-pattern abnormality; regular cycles do not establish all aspects of fertility. Machine-evaluable trigger: E001 is satisfied only when the mapped input contains a consistent, explicitly clinician-recorded classification of OLIGOMENORRHEA or AMENORRHEA. A recognized regular or other/ambiguous classification does not satisfy the condition and leaves the edge indeterminate under its condition-outcome policy. Missing, unknown, incomplete, or conflicting classifications remain indeterminate; unrecognized classifications are unsupported. The application does not classify raw measurements. A satisfied result is an intermediate finding, not a PCOS diagnosis.
  - Sources: SRC-003
- **Ovulatory dysfunction → supports → Polycystic ovary syndrome (PCOS) (E016)**
  - Findings (Woman): menstrual pattern: No period for 8 months; recorded as amenorrhea
  - Meaning: One possible PCOS feature; it is not sufficient by itself. Reasoning contribution: Connects the cycle-related finding to one criterion in the PCOS framework. Structured condition: the menstrual classification behind the ovulatory finding is recorded as oligomenorrhea or amenorrhea.
  - Sources: SRC-007

### Findings represented without supporting a candidate

- **prolactin result: normal; recorded as normal** is represented as Prolactin. The graph says about it: Pituitary gland → produces → Prolactin (E023). Refers to prolactin synthesis/secretion by pituitary lactotroph cells. Reasoning contribution: Represents the source-supported anatomical source of prolactin. Sources: SRC-011
- **prolactin result: normal; recorded as normal** is represented as Prolactin. The graph says about it: Prolactin measurement → assesses → Prolactin (E024). Measurement evaluates the analyte; stress and assay context affect interpretation. Reasoning contribution: Connects the test to the measured hormone without assigning a result. Sources: SRC-011
- **tsh result: normal** is represented as Thyroid-stimulating hormone (TSH). The graph says about it: Thyroid function assessment → assesses → Thyroid-stimulating hormone (TSH) (E033). TSH is a component of the stated thyroid/preconception assessment; a normal result does not imply every thyroid condition has been excluded. Reasoning contribution: Connects the investigation to the reported analyte while preserving result limits. Sources: SRC-006

## 6. Unmet conditions and unresolved information

**Checked, condition not met**

- Follicle-stimulating hormone (FSH) → supports → Functional hypothalamic amenorrhea (FHA) (E012), Woman. Findings: fsh result: low; recorded as low; estradiol result: low; recorded as low; menstrual pattern: No period for 8 months; recorded as amenorrhea. Sources: SRC-010

**Cannot be decided yet**

None.

**Open questions**

- Functional hypothalamic amenorrhea (FHA) (Woman): no approved investigation link
- Polycystic ovary syndrome (PCOS) (Woman): no approved investigation link

## 7. Missing information

- Nothing is recorded as not done.
- Not mentioned, so unknown: androgen assessment, ovarian reserve assessment, ovulation assessment, pelvic ultrasound, tubal patency assessment.

Information that was not recorded is not treated as normal or negative.

## 8. Investigation suggestions

None. No open question has an approved link to an investigation that is still outstanding. This does not mean that no investigation is needed.

## 9. Graph coverage and limitations

- No combination of outstanding investigations covers the open questions.
- Reached but not evaluated, because the graph has no approved rule for them: E002, E003, E005, E018, E019, E021, E035, E036, E037, E039, E040, E041, E042, E043, E045, E046, E047, E048, E049, E051.
- Connected to a record but not supported; this neither suspects nor excludes them: Congenital adrenal hyperplasia, Diminished ovarian reserve, Endometriosis, Male-factor infertility, Premature ovarian insufficiency (POI), Tubal factor infertility.
- Kept, but without an approved graph concept: age: 24; pregnancy result: negative; trying duration: 12 months.

## 10. Sources

| Relationship | Source | Document | Location | What the passage says |
|---|---|---|---|---|
| E001 | SRC-003 | [Fertility evaluation of infertile women: a committee opinion](https://www.asrm.org/practice-guidance/practice-committee-documents/fertility-evaluation-of-infertile-women-a-committee-opinion-2026/), 2026 | PDF p. 2, printed p. 1028; ovulatory function | Menstrual history and cycle irregularity are used in assessing ovulatory function; clearly abnormal histories warrant evaluation of the cause. |
| E011 | SRC-010 | [Functional Hypothalamic Amenorrhea: An Endocrine Society Clinical Practice Guideline](https://doi.org/10.1210/jc.2017-00131), 2017 | PDF p. 10, printed p. 1422; recommendation 2.4 evidence | Characteristic profile includes low/low-normal LH, normal FSH usually higher than LH, and estradiol below 50 pg/mL; the passage expressly states that no single estradiol value confirms FHA. |
| E012 | SRC-010 | [Functional Hypothalamic Amenorrhea: An Endocrine Society Clinical Practice Guideline](https://doi.org/10.1210/jc.2017-00131), 2017 | PDF p. 10, printed p. 1422; recommendation 2.4 evidence | Characteristic profile includes low/low-normal LH, normal FSH usually higher than LH, and estradiol below 50 pg/mL; the passage expressly states that no single estradiol value confirms FHA. |
| E013 | SRC-010 | [Functional Hypothalamic Amenorrhea: An Endocrine Society Clinical Practice Guideline](https://doi.org/10.1210/jc.2017-00131), 2017 | PDF p. 10, printed p. 1422; recommendation 2.4 evidence | Characteristic profile includes low/low-normal LH, normal FSH usually higher than LH, and estradiol below 50 pg/mL; the passage expressly states that no single estradiol value confirms FHA. |
| E013 | SRC-003 | [Fertility evaluation of infertile women: a committee opinion](https://www.asrm.org/practice-guidance/practice-committee-documents/fertility-evaluation-of-infertile-women-a-committee-opinion-2026/), 2026 | PDF p. 4, printed p. 1030; hormonal testing | In amenorrhea, serum FSH and estradiol can distinguish premature ovarian insufficiency (FSH above 25 IU/L) from hypothalamic amenorrhea (low or normal FSH and low estradiol). |
| E016 | SRC-007 | [Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome](https://doi.org/10.1093/humrep/dead156), 2023 | PDF p. 4, printed p. 1658; diagnostic framework | Adult diagnosis requires two of clinical/biochemical hyperandrogenism, ovulatory dysfunction, and PCOM; other aetiologies require exclusion. |
| E023 | SRC-011 | [Diagnosis and Treatment of Hyperprolactinemia: An Endocrine Society Clinical Practice Guideline](https://doi.org/10.1210/jc.2010-1692), 2011 | PDF p. 2, printed p. 274; Introduction and recommendation 1.1 | Describes pituitary lactotroph prolactin secretion and recommends a single serum prolactin measurement; a value above the upper limit supports diagnosis when excessive venipuncture stress is absent. |
| E024 | SRC-011 | [Diagnosis and Treatment of Hyperprolactinemia: An Endocrine Society Clinical Practice Guideline](https://doi.org/10.1210/jc.2010-1692), 2011 | PDF p. 2, printed p. 274; Introduction and recommendation 1.1 | Describes pituitary lactotroph prolactin secretion and recommends a single serum prolactin measurement; a value above the upper limit supports diagnosis when excessive venipuncture stress is absent. |
| E033 | SRC-006 | [ESHRE evidence-based guideline on unexplained infertility](https://www.eshre.eu/guideline/UI), 2023 | PDF p. 9, printed p. 9; recommendations 27–28 | TSH measurement is good practice in pre-conception care; no additional thyroid evaluation is recommended when TSH is within the normal range. |

The sources support the relationships in general, not a finding in this patient. The application did not open them during the assessment.

## 11. Safety and status

- Every candidate is provisional. None is a diagnosis or an established cause.
- A risk factor or an imaging finding is not proof of disease or of a cause of infertility.
- Findings of one person are never used for the other.
- Produced by the generic engine with knowledge graph 2.2.0. This is not a clinical validation.
