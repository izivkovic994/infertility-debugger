# Fertility Knowledge Graph — Patient Vignettes

**Project:** Fertility Knowledge Graph  
**Version:** 0.1.0  
**Status:** Specification  
**Number of vignettes:** 7  
**Purpose:** Graph coverage and reasoning validation

## 1. Purpose

This document defines the seven patient vignettes used to evaluate whether the fertility knowledge graph can represent clinically relevant information and support appropriate reasoning.

The vignettes are test cases, not clinical evidence.

They are graph coverage and validation cases. They may also be used later to test a reasoning engine, but that engine is not specified here. They must be used to evaluate:

- Whether relevant patient findings can be represented.
- Whether the graph contains the relationships needed to interpret those findings.
- Whether diagnostic criteria and exclusions are respected.
- Whether missing information remains unknown.
- Whether the graph preserves the distinctions needed for a future consumer to represent uncertainty.
- Whether it avoids producing unsupported diagnoses.

The vignettes must not be used to justify clinical relationships, create new medical claims or add unsupported edges.

All clinical knowledge used to reason about these cases must come from the approved source registry in `source-policy.md`.

## 2. General rules for interpreting the vignettes

### 2.1. Preserve reported information

The agent must preserve all explicitly reported patient information.

It must not:

- Change patient ages or durations.
- Invent laboratory values.
- Infer unreported symptoms.
- Add investigations that were not performed or reported.
- Convert a descriptive observation into a confirmed diagnosis.
- Change a reported normal result into a different interpretation without supporting evidence.

### 2.2. Unknown is not normal

Information that is not provided must be treated as unknown.

Examples:

- An untested partner does not have a normal semen analysis.
- An unreported hormone result is not normal.
- Missing imaging does not imply normal anatomy.
- An unreported investigation cannot satisfy a diagnostic exclusion.
- A missing clinical history cannot be reconstructed from the intended theme of the vignette.

### 2.3. Distinguish reported findings from diagnostic conclusions

The vignettes deliberately contain combinations of findings that may suggest particular conditions.

However, the presence of a familiar clinical pattern does not automatically establish a diagnosis.

A future consumer must respect the diagnostic requirements and limitations in `clinical-constraints.md`; vignette text is not a substitute for those requirements.

### 2.4. Do not force a definitive outcome

A vignette does not need to produce a definitive diagnosis.

A future reasoning system may report that a condition is:

- Supported by the available evidence.
- Possible or suspected.
- Not supported by the available evidence.
- Insufficiently assessed.
- Impossible to assess because required information is missing.

## 3. Vignette 1 — Irregular cycles and androgen excess

### Patient information

**Patient:** Female, 29 years old  
**Duration of trying to conceive:** 14 months

**Menstrual history:**

- Irregular cycles.
- Cycle length varies between 35 and 60 days.

**Reported findings:**

- Acne and hirsutism.
- BMI: 31.
- Total testosterone is elevated.
- Ultrasound reports polycystic ovarian morphology in both ovaries.

**Partner assessment:**

- Semen analysis reported as normal.

**Other investigations:**

- No other blood test results provided.

### Reasoning coverage

The graph must represent these concepts; their interpretation belongs to a future consumer:

- Ovulatory dysfunction.
- Clinical and biochemical hyperandrogenism.
- Polycystic ovarian morphology.
- PCOS diagnostic criteria.
- Relevant alternative causes of androgen excess and irregular cycles.

### Required reasoning boundaries

- PCOM alone must not establish PCOS.
- Acne alone must not automatically establish clinical hyperandrogenism.
- Elevated total testosterone must be represented as a biochemical finding.
- BMI must not independently establish PCOS.
- Alternative causes must not be treated as excluded when the relevant investigations are missing.
- The normal semen result must not be interpreted as proof that every aspect of male reproductive health is normal.

### Important missing information

No additional blood test results are supplied. The agent must not invent thyroid, prolactin, gonadotropin, adrenal or other laboratory results.

## 4. Vignette 2 — Amenorrhea and high exercise volume

### Patient information

**Patient:** Female, 24 years old  
**Duration of trying to conceive:** 12 months

**Menstrual history:**

- Amenorrhea for eight months.

**Lifestyle and physical information:**

- Runs approximately 70 km per week.
- BMI: 18.

**Reported investigations:**

- Pregnancy test: negative.
- LH: low.
- FSH: low.
- Estradiol: low.
- Prolactin: normal.
- TSH: normal.

**Partner assessment:**

- Semen analysis reported as normal.

### Reasoning coverage

The graph must represent these concepts; their interpretation belongs to a future consumer:

- Hypothalamic-pituitary-ovarian regulation.
- LH and FSH.
- Estradiol.
- Amenorrhea.
- Energy availability and exercise.
- Functional hypothalamic amenorrhea.
- Relevant alternative causes of amenorrhea.

### Required reasoning boundaries

- The combination of exercise volume, BMI and hormonal findings may support consideration of FHA, but must not bypass the diagnostic evaluation.
- BMI alone must not establish FHA.
- Exercise volume alone must not establish FHA.
- The agent must not infer an eating disorder, recent weight loss or another unreported lifestyle factor.
- Normal prolactin, TSH and a negative pregnancy test must be preserved as reported findings.
- Other causes must not be considered excluded merely because these particular results are normal.

## 5. Vignette 3 — Elevated prolactin and galactorrhea

### Patient information

**Patient:** Female, 32 years old  
**Duration of trying to conceive:** 18 months

**Menstrual history:**

- Irregular periods for approximately one year.

**Reported symptoms:**

- Milky nipple discharge.
- Fatigue.
- Weight gain.
- Cold intolerance.

**Reported investigation:**

- Prolactin is mildly elevated.

**Partner assessment:**

- Semen analysis reported as normal.

**Other investigations:**

- No other blood test results provided.

### Reasoning coverage

The graph must represent these concepts; their interpretation belongs to a future consumer:

- Prolactin and hyperprolactinemia.
- Galactorrhea.
- Menstrual dysfunction.
- Pituitary-related mechanisms.
- Thyroid-related differential diagnosis.
- Other potential causes of elevated prolactin.

### Required reasoning boundaries

- Mildly elevated prolactin must not automatically establish prolactinoma.
- Symptoms must not establish hypothyroidism without appropriate evaluation.
- The agent must not infer pituitary imaging findings.
- The cause of the prolactin elevation must remain unresolved unless supported by additional evidence.
- The term mildly elevated must be preserved; no exact prolactin value may be invented.

## 6. Vignette 4 — Ovarian reserve findings and changing cycles

### Patient information

**Patient:** Female, 38 years old  
**Duration of trying to conceive:** 7 months

**Menstrual history:**

- Cycles are still described as regular.
- Cycle length has shortened from 29 days to 24 days over approximately two years.

**Reported investigations:**

- AMH: low for age.
- Day-three FSH: elevated.
- Antral follicle count: 4.

**Partner assessment:**

- Partner has not been tested.

### Reasoning coverage

The graph must represent these concepts; their interpretation belongs to a future consumer:

- Ovarian reserve.
- AMH.
- AFC.
- FSH.
- Menstrual characteristics.
- Age-related reproductive assessment.
- Diminished ovarian reserve.
- Premature ovarian insufficiency.

### Required reasoning boundaries

- Low AMH and low AFC must not independently establish POI.
- Elevated day-three FSH must be interpreted in the context of the appropriate clinical criteria.
- Ovarian reserve findings and POI must remain distinct concepts.
- Regular cycles must be preserved as reported; do not infer amenorrhea or irregular cycles.
- Do not assume ovulation has been confirmed by a progesterone test.
- The partner's reproductive status must remain unassessed.

## 7. Vignette 5 — Previous chlamydia infection and ectopic pregnancy

### Patient information

**Patient:** Female, 31 years old  
**Duration of trying to conceive:** 2 years

**Menstrual history:**

- Regular 28-day cycles.

**Relevant medical history:**

- Chlamydia infection at age 22.
- Previous ectopic pregnancy at age 27.

**Reported investigations:**

- Mid-luteal progesterone confirms ovulation.

**Partner assessment:**

- Semen analysis reported as normal.

**Other investigations:**

- No tubal patency result is provided.

### Reasoning coverage

The graph must represent these concepts; their interpretation belongs to a future consumer:

- Ovulatory assessment.
- Previous sexually transmitted infection.
- Previous ectopic pregnancy.
- Tubal and pelvic factors.
- Tubal patency assessment.
- Relevant female reproductive causes of infertility.

### Required reasoning boundaries

- A history of chlamydia must not automatically establish tubal obstruction.
- A previous ectopic pregnancy must not automatically establish current tubal obstruction.
- Tubal patency must remain unassessed in this case.
- Confirmed ovulation must not be interpreted as proof that all other reproductive functions are normal.
- The normal semen result must be represented only as the reported investigation result.

## 8. Vignette 6 — Heavy periods and a uterine fibroid

### Patient information

**Patient:** Female, 34 years old  
**Duration of trying to conceive:** 15 months

**Menstrual history:**

- Regular 28-day cycles.
- Heavy periods for approximately two years.

**Reported investigations:**

- Progesterone confirms ovulation.
- HSG reports patent fallopian tubes.
- Transvaginal ultrasound reports a 3 cm fibroid bulging into the uterine cavity.

**Partner assessment:**

- Semen analysis reported as normal.

### Reasoning coverage

The graph must represent these concepts; their interpretation belongs to a future consumer:

- Uterine anatomy.
- Uterine fibroids.
- Uterine cavity abnormalities.
- Heavy menstrual bleeding.
- Ovulatory assessment.
- Tubal patency.
- Structural factors potentially relevant to fertility.

### Required reasoning boundaries

- The fibroid must be represented as a reported structural finding.
- Its location and relationship with the uterine cavity must be preserved.
- Do not invent a more specific fibroid classification than the vignette provides.
- Do not automatically attribute infertility to the fibroid.
- Patent fallopian tubes and confirmed ovulation must be preserved as reported results.
- Do not assume that these results exclude every other possible cause of infertility.

## 9. Vignette 7 — Pelvic pain and possible endometriosis

### Patient information

**Patient:** Female, 33 years old  
**Duration of trying to conceive:** 16 months

**Menstrual history:**

- Regular cycles.

**Reported symptoms:**

- Severe period pain.
- Deep dyspareunia.

**Reported investigations:**

- Progesterone confirms ovulation.
- AMH: normal.
- HyCoSy reports patent fallopian tubes.

**Partner assessment:**

- Partner has not been tested.

### Reasoning coverage

The graph must represent these concepts; their interpretation belongs to a future consumer:

- Dysmenorrhea.
- Deep dyspareunia.
- Endometriosis.
- Pelvic and peritoneal factors.
- Ovulatory assessment.
- Ovarian reserve findings.
- Tubal patency.
- Male-factor assessment.

### Required reasoning boundaries

- Symptoms may raise suspicion of endometriosis but must not establish the diagnosis.
- Patent tubes do not automatically exclude endometriosis or every other pelvic factor.
- Normal AMH must not be interpreted as proof that all aspects of ovarian function are normal.
- Confirmed ovulation must not be interpreted as proof that all female reproductive factors are normal.
- The partner's reproductive status must remain unassessed.

## 10. Cross-vignette validation requirements

The seven cases must collectively test the following reasoning behaviours.

| Requirement                                         | Relevant vignette(s) |
| --------------------------------------------------- | -------------------- |
| PCOS criteria and alternative causes                | 1                    |
| FHA and energy availability                         | 2                    |
| Hyperprolactinemia and differential diagnosis       | 3                    |
| Ovarian reserve versus POI                          | 4                    |
| Tubal risk history versus confirmed tubal disease   | 5                    |
| Uterine structural findings and uncertain causality | 6                    |
| Suspected endometriosis versus confirmed diagnosis  | 7                    |
| Missing male-factor assessment                      | 4, 7                 |
| Incomplete investigations                           | 1, 3, 4, 5, 7        |
| Avoiding causal attribution from associations       | 1, 4, 5, 6, 7        |
| Preserving confirmed normal or negative findings    | 1–7                  |

## 11. Acceptance criteria

The vignettes specification is satisfied when:

1. All seven cases are represented without changing their reported information.
2. Missing information is explicitly preserved as unknown.
3. No vignette is used as clinical evidence.
4. Each case can be mapped to relevant graph concepts.
5. The expected reasoning boundaries are respected.
6. The graph preserves the required findings, missing information, and criteria needed for a future consumer to avoid forcing a diagnosis. Outcome generation is outside this specification.
7. No case is forced into a predetermined diagnosis.
8. The cases can be used repeatedly for graph validation and future regression testing.

## 12. Final principle

The vignettes describe what is known about each patient, not what the reasoning engine must conclude.

A future reasoning system must reason from the available evidence rather than from the intended theme of a case.
