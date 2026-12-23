# Vignette assessments

Seven cases prepared from the assignment text, and the reports the generic engine produces for them. Every case goes through the same API request; neither the engine nor the report script has a rule for a particular vignette.

- `cases/` holds the requests.
- `vignette-1.md` to `vignette-7.md` hold the reports.
- `generate_reports.py` recreates the reports from a running backend.
- [graph-change-review.md](graph-change-review.md) lists every graph and mapping change with its evidence and authority.

To recreate the reports, start the backend from `infertility-debugger-backend/`, then run `python generate_reports.py http://127.0.0.1:8080` in this folder.

## How the cases were prepared

- Results are recorded in the words of the assignment. A result is classified as raised, low or normal only where the text says so. "Mildly raised" prolactin is recorded as raised, and AMH "low for her age" as low.
- The original structured file with values, units and ranges is not in the repository, so no number was invented.
- The menstrual classification is a doctor's decision. "Every 35 to 60 days" was recorded as oligomenorrhea, "no period for 8 months" as amenorrhea and "regular cycles" as regular when the cases were prepared. These need a doctor's confirmation. Vignette 3 ("irregular") stays unclassified.
- An investigation that a vignette does not mention is recorded as unknown, never as not done or normal.
- An ultrasound finding does not create a separate pelvic ultrasound record.

## Results

"Supported" means the first candidate group. All results are provisional. This is not a clinical validation.

| Vignette | Original backend | Supported now | Investigation suggestion |
|---|---|---|---|
| 1 | Nothing | PCOS | None |
| 2 | Nothing | FHA, tied with PCOS | None |
| 3 | Nothing | Hyperprolactinemia | None |
| 4 | Nothing | Diminished ovarian reserve | Semen analysis for the partner, once applicability is confirmed |
| 5 | Nothing | Tubal factor infertility, on risk history only | Tubal patency assessment, once applicability is confirmed |
| 6 | Nothing | Nothing; the fibroid is shown as an imaging finding | None |
| 7 | Endometriosis | Endometriosis | Pelvic ultrasound, and semen analysis for the partner, each once applicability is confirmed |

The semen analysis is suggested only because both partners are being evaluated. No finding points to male-factor infertility.

Section 39 of the [frontend specification](../specifications/04-frontend/frontend-workflows-input-and-results.md) shows what the same cases give in the input form before the doctor classifies the menstrual pattern or answers applicability.

## Limits of the reports

- They cannot rank candidates inside a group; ties are shown as ties.
- They list conditions that were not met, but no evidence against a cause, because no approved rule for contradiction exists.
- Acne, hirsutism, age, trying duration, progesterone, pregnancy test and follicle count are shown but not used.

## Remaining limitations

1. PCOS is tied with FHA in vignette 2, because amenorrhea alone satisfies one PCOS relationship. Requiring more would be a new ranking rule.
2. FSH above 25 IU/L and age under 40 are not evaluated for POI. The approved policy forbids automatic thresholds.
3. Causes of raised prolactin (E032, E033) and further androgen testing (E021) have no approved rule, so they cannot be suggested.
4. A recorded fibroid leads to no suggestion, by Project Owner decision.
