# Vignette assessments

Seven cases prepared from the assignment text, and the report the application produces for each. Every case goes through the same API request. Neither the engine nor the report script has a rule for a particular vignette.

- `cases/` holds the requests. TASK-069 moved their texts unchanged to `originalWording` and added only the numbers and choices that the texts state.
- [Vignette 1](vignette-1.md), [2](vignette-2.md), [3](vignette-3.md), [4](vignette-4.md), [5](vignette-5.md), [6](vignette-6.md) and [7](vignette-7.md) are the reports, in Markdown.
- `generate_reports.py` recreates the reports from a running backend. It only rearranges the answer.
- [graph-change-review.md](graph-change-review.md) lists the graph and mapping changes that led to graph 2.2.0, with their evidence and authority.

The reports were generated on 2026-12-26 with knowledge graph 3.0.0. To recreate them, start the backend from `infertility-debugger-backend/`, then run `python generate_reports.py http://127.0.0.1:8080` in this folder. The same version gives identical files.

**The reports support a doctor's decision. They contain no confirmed diagnosis, they are not a clinical validation, and no doctor has reviewed them.**

## How the cases were prepared

- The words of the assignment are kept as the original wording. They are shown, but never evaluated. A laboratory result is classified as raised, low or normal only where the text says so. "Mildly raised" prolactin is recorded as raised, and AMH "low for her age" as low.
- A few results described as normal or open have no classification: TSH in vignette 2, the semen analyses, and the tubal assessments in vignettes 6 and 7. The reports list them as entries the doctor still has to classify.
- The original structured file with values, units and ranges is not in the repository, so no number was invented. The reports therefore show no comparison with a reference range, and say why.
- **The menstrual classification needs a doctor's confirmation.** "Every 35 to 60 days" was recorded as oligomenorrhea, "no period for 8 months" as amenorrhea and "regular cycles" as regular when the cases were prepared. The first two are interpretations, not facts stated in the vignettes, and cases 1 and 2 record this with the classification. The reports mark all of them, and call everything that rests on them conditional. Vignette 3 ("irregular") and the fibroid in vignette 6 stay unclassified.
- An investigation that a vignette does not mention is recorded as unknown, never as not done or normal.

## Results

| Vignette | Supported by recorded findings | To consider only | Suggested for the doctor's decision | Not suggested, with the reason |
|---|---|---|---|---|
| 1 | PCOS, 3 of 3 features | — | 17-hydroxyprogesterone, thyroid function, prolactin, FSH and LH | — |
| 2 | FHA | PCOS, 1 of 3 features | None | Withheld while FSH and estradiol are low: androgen assessment, pelvic ultrasound. Result recorded: prolactin, thyroid function, FSH and LH |
| 3 | Hyperprolactinemia | — | Thyroid function | — |
| 4 | Diminished ovarian reserve | — | Semen analysis for the partner | Result recorded: ovarian reserve assessment |
| 5 | Tubal factor infertility, on risk history only | — | Tubal patency assessment | — |
| 6 | None; uterine factor cannot be evaluated until the doctor classifies the fibroid | — | None | — |
| 7 | Endometriosis | — | Pelvic ultrasound, and semen analysis for the partner | — |

- **Vignette 1:** without the menstrual classification, PCOS still has 2 of 3 features, and 17-hydroxyprogesterone is the only suggestion.
- **Vignette 2:** without the menstrual classification, no cause is supported.
- **Vignettes 4 and 7:** the semen analysis is suggested only because both partners are being evaluated. No finding points to male-factor infertility.
- **Vignette 6:** the application does not decide from report text that a fibroid affects the uterine cavity. If the doctor records that, uterine factor infertility is supported.

The results were compared with the approved expected results of TASK-064 for the same seven requests. [Section 44.4 of the frontend specification](../specifications/04-frontend/frontend-workflows-input-and-results.md#444-expected-results-of-the-seven-vignettes) also shows what the vignettes give in the input form before the doctor classifies an entry.

One result differs from the input form by design. In the form, vignette 4 shows a note that guidelines differ on testing ovulation, because nothing is recorded about it. Prepared case 4 records the ovulation assessment as unknown. The approved note applies only when there is no record, so the report does not show it.

**Galactorrhea and prolactin.** Galactorrhea without a prolactin result leads to the suggestion to measure prolactin. The symptom supports hyperprolactinemia provisionally and does not confirm it. In vignette 3 a prolactin result is already recorded, so its report does not suggest the measurement. The rule was checked with a copy of case 3 without that result. The copy is not one of the seven reports and is not stored.

## Compared with the reports before structured answers (TASK-069)

Only the presentation changed: the reports show the answer and the original wording in separate columns, and weight entries as BMI or weight change. No cause, relationship, criterion, status or suggestion changed.

## Compared with the earlier reports

The first reports used graph 2.2.0.

| Vignette | Before | Now |
|---|---|---|
| 1 | PCOS supported; no suggestion | PCOS with its criteria, 3 of 3 features; four suggestions |
| 2 | FHA and PCOS supported and tied; no suggestion | FHA supported; PCOS only to consider; every test that is not suggested has a reason |
| 3 | Hyperprolactinemia; no suggestion | The same cause; thyroid function suggested |
| 4 | Diminished ovarian reserve; semen analysis once it is known to apply | The same cause; semen analysis suggested |
| 5 | Tubal factor; tubal patency assessment once it is known to apply | The same cause; tubal patency assessment suggested |
| 6 | Nothing supported; no suggestion | The same; the report names the missing classification that prevents an evaluation |
| 7 | Endometriosis; ultrasound and semen analysis once they are known to apply | The same cause; both suggested |

An open answer about whether a test applies no longer blocks a suggestion. The suggestion shows it as an open point.

## Limits

1. Hirsutism alone does not lead to 17-hydroxyprogesterone testing.
2. A raised 17-hydroxyprogesterone result gives no finding.
3. Raised FSH with absent periods does not lead to premature ovarian insufficiency.
4. Endometriosis seen on ultrasound gives no finding.
5. Free T4 is not in the graph. TSH can only raise thyroid dysfunction for consideration.
6. In vignette 4, the raised FSH and the antral follicle count are shown, but only AMH is evaluated for ovarian reserve.
7. Acne, weight, exercise, progesterone and the pregnancy test are shown, but do not support or exclude a cause.
8. The limit of 18 years between the PCOS criteria for adolescents and adults is a convention of this project, not of a source.
9. Causes in one group are not ranked against each other. There are no scores or probabilities.
10. Unexplained infertility stays unresolved in every case, because the couple-level relationships (E045 to E049) have no approved rule.
