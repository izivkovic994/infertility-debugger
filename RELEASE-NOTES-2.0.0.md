# Infertility Debugger 2.0.0

**Draft.** The installer awaits manual verification. There is no GitHub Release and no tag `v2.0.0` yet.

Infertility Debugger supports a doctor in evaluating why a couple has not conceived. It shows provisional causes and does not confirm a diagnosis. **It has not been clinically validated and is not intended for clinical use.**

## Main improvements since 0.1.0

- **Structured doctor input:** choices and numbers in place of text, with limits, unit lists and short forms. BMI, weight and weight change are separate. Notes are shown and never evaluated.
- **Backend validation:** the backend rejects text or unknown choices given as answers, numbers outside the limits, units that are not accepted, and contradictory answers within one record. The age of the Female partner is required.
- **Laboratory results:** low, normal or raised as reported, "less than" and "more than", and a comparison with the reference range the doctor enters. The doctor's classification always counts first.
- **Clearer results:** each cause shows its basis, criteria, sources and results that do not fit. PCOS names its counted features and uses separate criteria under and from 18 years. Missing classifications are named, with a link to the record.
- **Investigation guidance:** each relevant investigation is suggested, withheld or already answered, with its reason. A recorded result ends the suggestion. The application names points where guidelines differ, and the parts of the basic work-up without a record.
- **Knowledge:** knowledge graph 3.0.0 with 54 concepts and 59 relationships (before: 2.2.0), and investigation catalog 2.1.0 (before: 1.1.0).
- **Seven vignette reports:** [1](app-specification/vignette-assessments/vignette-1.md), [2](app-specification/vignette-assessments/vignette-2.md), [3](app-specification/vignette-assessments/vignette-3.md), [4](app-specification/vignette-assessments/vignette-4.md), [5](app-specification/vignette-assessments/vignette-5.md), [6](app-specification/vignette-assessments/vignette-6.md), [7](app-specification/vignette-assessments/vignette-7.md)

## Installation

`Infertility-Debugger-Setup-2.0.0.exe`, 64-bit Windows, 161 MB. It installs over version 0.1.0 and needs no Java, administrator rights or internet connection.

SHA-256: `2c502b97f75e99752c76162dbf5b63b04f7eead40110cb21b9e70c1ffce8b72c`

## Limitations

- No independent clinical validation, and no review by a doctor.
- Only some causes are evaluated. A cause that is not shown has not been excluded. There are no scores or probabilities.
- Units are not converted, and the application has no reference ranges of its own.
- Unexplained infertility always stays unresolved.
- The limit of 18 years between the PCOS criteria is a convention of this project, not of a source.
- Cases are not saved, and there is no export.
- The installer is not signed, so Windows may warn about an unknown publisher. It was tested on Windows 11 only, not yet on a clean computer. There is no installer for macOS or Linux.
- The API request format has changed. Requests made for version 0.1.0 are not accepted.

The [README](README.md#limitations) has the complete list.
