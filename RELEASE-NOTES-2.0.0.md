# Infertility Debugger 2.0.0

Infertility Debugger supports a doctor in evaluating why a couple has not conceived. It shows provisional causes and does not confirm a diagnosis. **It has not been clinically validated and is not intended for clinical use.**

## Main improvements since 0.1.0

- **Structured doctor input:** choices and numbers in place of text, with limits, unit lists and short forms. BMI, weight and weight change are separate. Notes are shown and never evaluated.
- **Backend validation:** the backend rejects text or unknown choices given as answers, numbers outside the limits, units that are not accepted, and contradictory answers within one record. The age of the Female partner is required.
- **Laboratory results:** low, normal or raised as reported, "less than" and "more than", and a comparison with the reference range the doctor enters. The doctor's classification always counts first.
- **Clearer results:** each cause shows its basis, criteria, sources and results that do not fit. PCOS names its counted features and uses separate criteria under and from 18 years. Missing classifications are named, with a link to the record.
- **Investigation guidance:** each relevant investigation is suggested, withheld or already answered, with its reason. A recorded result ends the suggestion. The application names points where guidelines differ, and the parts of the basic work-up without a record.
- **Knowledge:** knowledge graph 3.0.0 with 54 concepts and 59 relationships (before: 2.2.0), and investigation catalog 2.1.0 (before: 1.1.0).
- **Seven vignette reports:** [1](https://github.com/izivkovic994/infertility-debugger/blob/v2.0.0/app-specification/vignette-assessments/vignette-1.md), [2](https://github.com/izivkovic994/infertility-debugger/blob/v2.0.0/app-specification/vignette-assessments/vignette-2.md), [3](https://github.com/izivkovic994/infertility-debugger/blob/v2.0.0/app-specification/vignette-assessments/vignette-3.md), [4](https://github.com/izivkovic994/infertility-debugger/blob/v2.0.0/app-specification/vignette-assessments/vignette-4.md), [5](https://github.com/izivkovic994/infertility-debugger/blob/v2.0.0/app-specification/vignette-assessments/vignette-5.md), [6](https://github.com/izivkovic994/infertility-debugger/blob/v2.0.0/app-specification/vignette-assessments/vignette-6.md), [7](https://github.com/izivkovic994/infertility-debugger/blob/v2.0.0/app-specification/vignette-assessments/vignette-7.md)

## Installation

[`Infertility-Debugger-Setup-2.0.0.exe`](https://github.com/izivkovic994/infertility-debugger/releases/download/v2.0.0/Infertility-Debugger-Setup-2.0.0.exe), 64-bit Windows, 161 MB. It installs over version 0.1.0 and needs no Java, administrator rights or internet connection.

SHA-256: `2c502b97f75e99752c76162dbf5b63b04f7eead40110cb21b9e70c1ffce8b72c`

### Installation tests

This installer was manually verified on Windows 11. These tests cover installation and operation, not clinical correctness.

- **Direct upgrade from 0.1.0: passed.** Version 0.1.0 did not have to be removed first. Installed apps lists only 2.0.0, the desktop and Start menu shortcuts work, and vignette 1 works.
- **Fresh installation on a clean Windows 11 Pro virtual machine: passed.** The application starts and works correctly.
- **Launch and function checks of the installed application: passed.** The backend starts on the included Java, the seven prepared vignettes give the expected results, and the packaged graph and policy files are identical to the source.

## Limitations

- No clinical validation has been performed, and no doctor has reviewed the rules, the forms or the results.
- Only some causes are evaluated. A cause that is not shown has not been excluded. There are no scores or probabilities.
- Units are not converted, and the application has no reference ranges of its own.
- Unexplained infertility always stays unresolved.
- The limit of 18 years between the PCOS criteria is a convention of this project, not of a source.
- Cases are not saved, and there is no export.
- The installer is not signed, so Windows may warn about an unknown publisher. It was tested on Windows 11 only; Windows 10 has not been tested. There is no installer for macOS or Linux.
- The API request format has changed. Requests made for version 0.1.0 are not accepted.

The [README](https://github.com/izivkovic994/infertility-debugger/blob/v2.0.0/README.md#limitations) has the complete list.
