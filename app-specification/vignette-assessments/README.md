# Vignette assessments

Seven cases prepared from the assignment text, and the report the application produces for each. Every case goes through the same API request. Neither the engine nor the report script has a rule for a particular vignette.

- `cases/` holds the requests. They are written from the [seven vignette files](../../infertility-debugger-frontend/src/app/model/vignettes/) of the application with `npm run prepared-cases`, and a test compares both. The buttons of the application use the same files.
- [Vignette 1](vignette-1.md), [2](vignette-2.md), [3](vignette-3.md), [4](vignette-4.md), [5](vignette-5.md), [6](vignette-6.md) and [7](vignette-7.md) are the reports, in Markdown.
- `generate_reports.py` recreates the reports from a running backend. It only rearranges the answer.
- [graph-change-review.md](graph-change-review.md) lists the graph and mapping changes that led to graph 2.2.0, with their evidence and authority.

The reports were generated on 2026-12-27 with knowledge graph 3.0.0. To recreate them, start the backend from `infertility-debugger-backend/`, then run `python generate_reports.py http://127.0.0.1:8080` in this folder. The same version gives identical files.

**The reports support a doctor's decision. They contain no confirmed diagnosis, they are not a clinical validation, and no doctor has reviewed them.**

## How the cases were prepared

- Each fact of the assignment is one record with its answer. The complete text stands in the vignette file and above the case in the application. Words that say more than the answer, such as "Mildly raised", are the description of the record. A description is shown and never evaluated.
- **Some answers are readings of this project, not words of the assignment.** The Project Owner approved them on 2026-12-27:

| Vignette | Words of the assignment | Answer |
|---|---|---|
| 1 | Periods every 35 to 60 days | Oligomenorrhea |
| 2 | No period for 8 months | Amenorrhea |
| 3 | Irregular periods for a year | Irregular |
| 1, 2, 3, 5, 6 | Partner's semen analysis normal | Within the WHO reference |
| 6 | A 3 cm fibroid bulging into the uterine cavity | Affects the cavity |

- "Mildly raised" prolactin is recorded as raised, and AMH "low for her age" as low.
- The assignment names a structured file with values, units and ranges. It is not in the repository, so no number was invented. The reports therefore show no comparison with a reference range, and say why.
- What a vignette does not mention has no record. It is never read as not done or normal.

## Results

| Vignette | Supported by recorded findings | To consider only | Suggested for the doctor's decision | Not suggested, with the reason |
|---|---|---|---|---|
| 1 | PCOS, 3 of 3 features | — | 17-hydroxyprogesterone, thyroid function, prolactin, FSH and LH | — |
| 2 | FHA | PCOS, 1 of 3 features | None | Withheld while FSH and estradiol are low: androgen assessment, pelvic ultrasound. Result recorded: prolactin, thyroid function, FSH and LH |
| 3 | Hyperprolactinemia | — | Thyroid function, ovulation assessment, FSH and LH | — |
| 4 | Diminished ovarian reserve | — | Semen analysis for the partner | Result recorded: ovarian reserve assessment |
| 5 | Tubal factor infertility, on risk history only | — | Tubal patency assessment | — |
| 6 | Uterine factor infertility | — | None | — |
| 7 | Endometriosis | — | Pelvic ultrasound, and semen analysis for the partner | — |

- **Vignette 1:** without the answer Oligomenorrhea, PCOS still has 2 of 3 features, and 17-hydroxyprogesterone is the only suggestion.
- **Vignette 2:** the support for FHA depends on the answer Amenorrhea.
- **Vignettes 4 and 7:** the semen analysis is suggested only because both partners are being evaluated. No finding points to male-factor infertility.
- **Vignette 6:** the support depends on the answer Affects the cavity. It does not show that the fibroid causes the infertility.

The results equal the approved expected results in Section 5 of the [case files amendment](../specifications/04-frontend/case-files-and-cards-amendment.md). The application gives the same results for the vignette buttons, because both use the same files.

**Galactorrhea and prolactin.** Galactorrhea without a prolactin result leads to the suggestion to measure prolactin. The symptom supports hyperprolactinemia provisionally and does not confirm it. In vignette 3 a prolactin result is already recorded, so its report does not suggest the measurement. The rule was checked with a copy of case 3 without that result. The copy is not one of the seven reports and is not stored.

## Compared with the reports before the complete vignettes (TASK-071)

| Vignette | Change | Reason |
|---|---|---|
| 3 | Ovulation assessment, FSH and LH are also suggested | The answer Irregular was missing |
| 6 | Uterine factor infertility is supported | The answer Affects the cavity was missing |
| 3, 4 | A guideline note about ovulation tests is shown | In vignette 3 the answer Irregular was missing. In vignette 4 the entry "unknown" for an ovulation assessment is gone, so nothing is recorded about it |
| 1 to 5, 7 | The basic work-up without a record is listed | The entries "unknown" for unmentioned investigations are gone. A missing record says the same |

For the same reason, the reports name fewer causes that are only connected to a record. No other cause, status or suggestion changed.

## Compared with the reports before structured answers (TASK-069)

Only the presentation changed: the reports show the answer and the original wording in separate columns, and weight entries as BMI or weight change. No cause, relationship, criterion, status or suggestion changed.

## Compared with the earlier reports

The first reports used graph 2.2.0.

| Vignette | Before | Now |
|---|---|---|
| 1 | PCOS supported; no suggestion | PCOS with its criteria, 3 of 3 features; four suggestions |
| 2 | FHA and PCOS supported and tied; no suggestion | FHA supported; PCOS only to consider; every test that is not suggested has a reason |
| 3 | Hyperprolactinemia; no suggestion | The same cause; three suggestions |
| 4 | Diminished ovarian reserve; semen analysis once it is known to apply | The same cause; semen analysis suggested |
| 5 | Tubal factor; tubal patency assessment once it is known to apply | The same cause; tubal patency assessment suggested |
| 6 | Nothing supported; no suggestion | Uterine factor infertility supported; no suggestion |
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
