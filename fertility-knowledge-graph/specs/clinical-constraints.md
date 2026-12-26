# Clinical Constraints for the Fertility Knowledge Graph

**Status:** Finalized modelling constraints
**Purpose:** Clinical modelling and reasoning constraints  
**Applies to:** Knowledge graph modelling and clinical validation

## 1. Purpose

This document defines clinical interpretation constraints for graph modelling and validation. It does not specify a reasoning-engine implementation.

It complements `source-policy.md`:

- `source-policy.md` defines which sources and evidence are acceptable.
- `clinical-constraints.md` defines how clinical concepts, findings, investigations and diagnoses must be represented and interpreted.

These constraints summarize modelling boundaries associated with the approved source registry. They are not a replacement for the underlying guidelines or a complete clinical practice guideline, and they do not verify any individual graph edge or logical group.

## 2. General clinical reasoning principles

The graph must preserve the following distinctions, and any future consumer must respect them:

1. A clinical finding is not automatically a diagnosis.
2. A clinical association does not establish causation.
3. A risk factor does not establish that a condition is present.
4. A test result must be interpreted in its clinical context.
5. Missing information must remain unknown. It must never be treated as normal or negative.
6. A normal result for one investigation does not automatically exclude all other possible causes.
7. A diagnosis must satisfy the relevant diagnostic criteria and exclusions supported by the approved sources.
8. When the available information is insufficient, the engine must report insufficient evidence rather than force a diagnosis.

These are mandatory reasoning constraints, not optional suggestions.

## 3. Condition-specific constraints

### 3.1. Polycystic ovary syndrome (PCOS)

**Primary source:** SRC-007  
**Supporting source:** SRC-003

The graph must distinguish the following concepts:

- Ovulatory dysfunction.
- Clinical hyperandrogenism.
- Biochemical hyperandrogenism.
- Polycystic ovarian morphology (PCOM).
- Alternative causes of irregular cycles or androgen excess.
- PCOS as a diagnosis.

The 2023 international guideline uses a two-of-three diagnostic framework, after excluding other relevant causes:

1. Clinical and/or biochemical hyperandrogenism.
2. Ovulatory dysfunction.
3. Polycystic ovarian morphology, which may be assessed using ultrasound or, in appropriate adults, AMH-based criteria.

Important constraints:

- PCOM alone is not sufficient to diagnose PCOS.
- AMH must not be used as a single diagnostic test for PCOS.
- Ultrasound and AMH must not be treated as two independent diagnostic criteria for the same morphology feature.
- Irregular cycles and hyperandrogenism may satisfy two diagnostic features without requiring ultrasound, subject to the diagnostic algorithm and exclusion of alternative causes.
- Acne alone is not equivalent to established hyperandrogenism.
- The graph must not infer PCOS from BMI, obesity, insulin-related findings or ovarian morphology alone.
- Alternative explanations for hyperandrogenism and ovulatory dysfunction must remain available in the reasoning model.
- LG006 counts the three features for adults (D-034). For adolescents both hyperandrogenism and ovulatory dysfunction are required. The limit of 18 years is a project convention, not a source statement. It never establishes PCOS, because the exclusion of other causes is not represented, and an unrecorded feature is open, not absent.

**Terminology note:** SRC-007 uses PCOS. SRC-003 (ASRM 2026) uses the term PMOS, described there as formerly PCOS. Preserve the project's existing PCOS terminology unless a naming change is explicitly approved. This is a terminology difference, not permission to silently create a second diagnosis node.

**Modelling constraint:** PCOM is initially represented as a clinical/imaging finding, not automatically as a separate disease node.

### 3.2. Functional hypothalamic amenorrhea (FHA)

**Primary source:** SRC-010

FHA must be represented as a condition involving disruption or suppression of hypothalamic-pituitary-ovarian function, in the absence of an identified organic or anatomical cause.

The graph must distinguish:

- Hypothalamic regulation.
- GnRH-related signalling.
- Pituitary gonadotropins, including LH and FSH.
- Ovarian hormone production.
- Menstrual dysfunction and amenorrhea.
- Energy availability, exercise, dietary intake, weight changes and stress.
- Other possible causes of amenorrhea.

Important constraints:

- FHA is a diagnosis of exclusion.
- Pregnancy and relevant organic or anatomical causes must be considered before assigning the diagnosis.
- High exercise volume, weight loss, low BMI or amenorrhea alone do not establish FHA.
- The source emphasizes energy availability, including the relationship between energy intake and exercise expenditure.
- The graph must not use a universal exercise threshold or BMI cutoff as a standalone diagnostic rule.
- Low or low-normal gonadotropins and low estradiol may support a compatible pattern, but laboratory findings must be interpreted together with history and differential diagnosis.
- Thyroid dysfunction, hyperprolactinemia, ovarian insufficiency and other causes must remain available in the differential.

**Modelling constraint:** Use `energy_imbalance` as the relevant mechanism where supported. BMI and weight history should be represented as patient findings or contextual observations, not automatically as diagnoses.

### 3.3. Premature ovarian insufficiency (POI)

**Primary source:** SRC-009  
**Supporting source:** SRC-003

The graph must distinguish:

- Ovarian reserve.
- Ovarian activity and function.
- AMH.
- Antral follicle count (AFC).
- FSH and estradiol.
- Menstrual characteristics.
- Diminished ovarian reserve.
- Premature ovarian insufficiency.

Important constraints from the 2024 POI guideline:

- POI is associated with loss of ovarian function before age 40.
- The diagnostic criteria include spontaneous amenorrhea or irregular menstrual cycles for at least four months and an elevated FSH concentration above 25 IU/L.
- FSH may be repeated after four to six weeks when diagnostic uncertainty exists.
- Estradiol alone must not be used to diagnose POI.
- AMH must not be used as the primary diagnostic test for POI. It may be useful in selected cases when FSH results are inconclusive, interpreted in the clinical context.

The graph must not:

- Diagnose POI from low AMH alone.
- Diagnose POI from low AFC alone.
- Treat diminished ovarian reserve and POI as interchangeable diagnoses.
- Assume that ovarian reserve measurements alone establish whether spontaneous conception is possible.
- Use ovarian reserve testing as a standalone exclusion from fertility treatment.

**Modelling constraint:** Preserve ovarian reserve findings separately from a diagnosis of POI.

### 3.4. Hyperprolactinemia

**Primary source:** SRC-011  
**Supporting sources:** SRC-002 and SRC-003

The graph must distinguish:

- Prolactin measurement.
- Hyperprolactinemia.
- Galactorrhea.
- Menstrual disturbance.
- Hypogonadism.
- Possible causes of elevated prolactin.
- Prolactinoma as a specific possible cause, not as an automatic conclusion.

Important constraints:

- Hyperprolactinemia may be associated with hypogonadism, infertility and galactorrhea.
- An elevated prolactin result does not automatically establish a prolactinoma.
- The result must be interpreted against the applicable laboratory reference range and sampling context.
- Relevant causes include medication effects, hypothyroidism, renal disease and pituitary or parasellar pathology.
- Other physiological and clinical causes must not be silently ignored.
- The graph must distinguish a raised prolactin result from identification of its cause.

The graph must not infer a prolactinoma from a mildly raised prolactin result alone.

### 3.5. Endometriosis

**Primary source:** SRC-008  
**Supporting source:** SRC-003

The graph must distinguish:

- Symptoms.
- Clinical suspicion.
- Imaging findings.
- Confirmed endometriosis.
- Possible pelvic/peritoneal factors.
- Infertility associated with endometriosis.

Symptoms that may justify considering endometriosis include dysmenorrhea, deep dyspareunia, pelvic pain and infertility.

Important constraints:

- Symptoms may raise suspicion but are not automatically diagnostic.
- A normal clinical examination does not necessarily exclude disease.
- Imaging is part of the diagnostic work-up.
- A negative imaging result does not exclude endometriosis, particularly superficial peritoneal disease.
- Endometriosis and pelvic adhesions may contribute to infertility, but their presence and reproductive impact must not be assumed from symptoms alone.

The graph must preserve the difference between suspected and established disease.

### 3.6. Unexplained infertility

**Primary source:** SRC-006  
**Supporting sources:** SRC-002 and SRC-003

`unexplained_infertility` must be represented as a diagnosis, not as a generic label for incomplete investigations.

It is a diagnosis of exclusion. A future consumer must not assign it simply because no cause is immediately apparent.

The graph must account for the relevant evaluation of:

- Ovulatory status.
- Uterine cavity.
- Tubal patency.
- Semen analysis and male-factor assessment.

A missing test is not a normal result. An incomplete evaluation cannot establish unexplained infertility.

The graph must distinguish:

- A completed evaluation with no identified cause.
- A partially completed evaluation.
- An evaluation with an abnormal finding whose significance is not yet established.

## 4. Hormonal and physiological modelling constraints

The graph must cover the relevant hormonal relationships without pretending to represent every possible endocrine disorder.

### 4.1. Hypothalamus and pituitary

Represent the hypothalamic-pituitary-ovarian relationships required to understand ovulatory function and FHA.

The graph should distinguish the relevant signalling mechanisms and hormone findings rather than collapsing the entire hormonal axis into one generic relationship.

### 4.2. Thyroid

Thyroid dysfunction is a relevant possible contributor to ovulatory dysfunction and may also be relevant when evaluating elevated prolactin.

The graph may represent thyroid assessment and its relationship to reproductive findings where supported by SRC-002, SRC-003, SRC-010 and SRC-011.

Do not infer thyroid disease from nonspecific symptoms alone.

### 4.3. Adrenal glands

The approved sources support a limited adrenal scope relevant to:

- Androgen excess and its differential diagnosis.
- DHEAS and 17-hydroxyprogesterone assessment.
- Selected adrenal investigations where clinically indicated.
- Hypothalamic-pituitary-adrenal activity in the context of FHA.

Do not expand the graph into a general adrenal disease model without adding and approving appropriate evidence.

The current inventory represents this scope through the source-named congenital adrenal hyperplasia differential, targeted androgen assessment, and an FHA-specific HPA-axis relationship. It does not assert generalized adrenal androgen production or a general HPA physiology model.

### 4.4. Ovary and ovarian function

The graph must distinguish ovarian reserve, ovarian activity, follicular development, ovulation and relevant hormone findings.

AMH, AFC, FSH and estradiol must not be treated as interchangeable measurements or as interchangeable diagnoses.

### 4.5. Weight and energy availability

The graph must represent energy availability and its relevance to reproductive function where supported by SRC-010.

Do not reduce this mechanism to BMI alone. Weight history may be relevant evidence, but weight alone does not establish an endocrine diagnosis.

## 5. Female reproductive factors

The graph must be able to represent the following areas:

- Ovulatory dysfunction.
- Ovarian reserve and ovarian function.
- Uterine and endometrial cavity abnormalities.
- Fallopian tube patency and tubal disease.
- Pelvic/peritoneal factors, including endometriosis and adhesions.

Important constraints:

- A history of chlamydia, pelvic infection or ectopic pregnancy may be relevant to tubal assessment, but does not by itself prove tubal obstruction.
- HSG and HyCoSy are methods of assessing tubal patency; their results must be interpreted in the context of the investigation and patient history.
- Uterine findings such as fibroids must be represented as structural findings. Do not assume that every fibroid causes infertility.
- A cavity-distorting finding may be relevant to reproduction, but any specific causal relationship must be supported by an approved source.
- E067 (D-034) raises a uterine factor only as a possible cause and only for a finding that the doctor recorded as affecting the cavity. Neither a fibroid nor its location in the report text is enough.
- A tubal occlusion counts only when a tubal result is recorded as blocked. It is separate from risk history (E056, E057).

## 6. Male reproductive factors

**Primary sources:** SRC-004 and SRC-005  
**Supporting sources:** SRC-002 and SRC-003

Male-factor evaluation must be represented as an essential part of infertility assessment.

The graph must distinguish:

- Semen analysis.
- Individual semen parameters.
- Abnormal semen findings.
- Male-factor infertility.
- Further assessment when indicated.

Important constraints:

- Male and female partners should be evaluated in parallel when applicable.
- Semen analysis should be interpreted using the relevant WHO methodology and applicable reference criteria.
- The significance of semen abnormalities depends on the overall results and clinical context.
- A semen analysis is not a substitute for the complete male reproductive history and any further evaluation indicated by abnormal findings.
- An untested partner must remain unassessed, not normal.
- A semen result recorded as outside the WHO reference raises a male factor only (E066). It names no specific condition, and one abnormal analysis should be repeated.

**Modelling constraint:** Do not create a generic `male_partner` node. Represent male-factor concepts, findings and investigations directly.

## 7. Clinical modelling decisions

The following decisions are part of the current graph design:

| Concept                            | Current decision                                                                                                                                           |
| ---------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Recent ovulation                   | Do not create a separate `recent_ovulation` node. Use the existing ovulation concept and represent the supporting test evidence and conditions separately. |
| Low body weight                    | Do not create a separate `low_body_weight` mechanism node. Use `energy_imbalance`; record BMI and weight history as findings.                              |
| PCOM                               | Initially represent it as an ultrasound finding, not a separate diagnosis node.                                                                            |
| Male partner                       | Do not create a generic `male_partner` node. Represent male-factor findings and assessments directly.                                                      |
| Unexplained infertility            | Include a dedicated diagnosis node, with the requirement that the appropriate evaluation has been completed.                                               |
| Diminished ovarian reserve and POI | Keep these concepts distinct. Do not merge ovarian reserve findings into a POI diagnosis.                                                                  |

These are modelling decisions. They should not be confused with clinical claims or changed automatically by the AI.

## 8. Graph representation boundary

The graph must keep findings, investigations, conditions, and diagnoses distinct; represent source-supported diagnostic combinations and exclusions explicitly; and preserve source limitations. Each edge needs evidence for its own relationship. A top-level logical group needs evidence for a clinical criteria-combination rule it encodes; that evidence supports the combination, not the member edges.

The graph is not a patient-record format. Patient-specific positive, explicitly negative, and unknown observations are supplied by a future consumer and are outside this graph specification. The graph's condition fields and operators are defined in `graph-schema.md`; missing patient data must not be interpreted as satisfying or failing a condition. Evaluation algorithms, status propagation, ranking, and output wording remain out of scope for this document and may be specified separately for a future reasoning engine.

For the current inventory, pregnancy status, hormonal-therapy use, previous chlamydia infection, previous ectopic pregnancy, dysmenorrhea, and deep dyspareunia are patient-input facts, not independent patient-record nodes. Since D-033 the two histories, like the two symptoms, also have graph findings. Pregnancy status must preserve `positive`, `negative`, `unknown`, and `unavailable`; unknown or unavailable information is never a negative result. The histories raise consideration of a tubal factor as risk history only and do not prove tubal obstruction. Hormonal-therapy use is an interpretation context, not a universal exclusion. Dysmenorrhea and deep dyspareunia are also distinct graph findings whose presence can prompt consideration of endometriosis, not confirm it.

## 9. Vignette coverage constraints

The seven vignettes are test cases for graph coverage and reasoning behaviour. They are not clinical evidence and must never be used to justify a graph edge.

| Vignette | Required graph coverage                                                          | Important restriction                                                                       |
| -------- | -------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------- |
| 1        | PCOS features, androgen excess, ovulatory dysfunction and PCOM                   | Do not finalize PCOS without considering alternative causes.                                |
| 2        | FHA, energy availability, exercise, hypothalamic-pituitary function              | Do not diagnose solely from BMI, exercise or low gonadotropins.                             |
| 3        | Hyperprolactinemia, galactorrhea, menstrual disturbance and thyroid differential | Do not infer prolactinoma from mild prolactin elevation.                                    |
| 4        | Ovarian reserve, AMH, AFC, FSH and age                                           | Do not equate diminished reserve findings with POI.                                         |
| 5        | Tubal/peritoneal risk, infection history and previous ectopic pregnancy          | Do not infer tubal obstruction without appropriate assessment.                              |
| 6        | Uterine cavity and fibroid findings                                              | Do not automatically attribute infertility to the fibroid.                                  |
| 7        | Endometriosis symptoms, pelvic/peritoneal factors and tubal assessment           | Do not diagnose endometriosis from symptoms alone; the untested partner remains unassessed. |

The graph should contain the distinctions needed to preserve uncertainty in each vignette. This document does not prescribe a reasoning engine or require a definitive diagnosis for any case.

## 10. Verification status and remaining limitations

The following clinical modelling areas are associated with the listed approved registry entries:

- PCOS diagnostic structure and exclusion of alternative causes — SRC-007.
- FHA diagnostic approach, energy availability and hormonal evaluation — SRC-010.
- POI diagnostic criteria and the role of AMH — SRC-009.
- Hyperprolactinemia, reproductive effects and differential causes — SRC-011.
- Endometriosis symptoms and diagnostic limitations — SRC-008.
- Unexplained infertility as a diagnosis of exclusion — SRC-006.
- General infertility evaluation, ovarian reserve, uterine and tubal assessment — SRC-002 and SRC-003.
- Male-factor evaluation — SRC-004 and SRC-005.

The registry's WHO infertility guideline (SRC-001) remains part of the approved evidence base. Specific WHO recommendation-level claims should be cited when used in graph construction.

This list identifies the intended source basis for these modelling constraints; it is not passage-level verification for any graph content. Exact thresholds, laboratory criteria, diagnostic combinations and direction-specific physiological relationships must be verified against the relevant approved source passage when encoded. Every edge and clinical logical-group rule requires its own traceable evidence as specified in `source-policy.md`.

## 11. Final principle

The graph must never encode more than the approved evidence justifies. A future consumer must not claim more than that graph and the available patient information justify.

Clinical uncertainty must be preserved, not hidden by the structure of the graph.
