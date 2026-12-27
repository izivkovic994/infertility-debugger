# Infertility Debugger 2.1.0

Infertility Debugger supports a doctor in evaluating why a couple has not conceived. It shows provisional causes and does not confirm a diagnosis. **It has not been clinically validated and is not intended for clinical use.**

This version makes the application easier to use. The clinical rules are the same as in 2.0.0: the same case gives the same result.

## New since 2.0.0

- **Save and open a case:** "Save case" writes the entered records to a file on the computer, and "Open case" on the start page reads it again. A file is checked completely before it is opened. A wrong file is refused with the reason, and the current case stays. **The file is not encrypted and contains health information.**
- **Clear sections:** the Female partner, the Male partner and the Couple each have a color and an icon. Every section can be closed and opened.
- **Results in groups:** supported causes, causes to consider, entries to classify and suggested investigations come first, each with a number and names. They and all other parts open when they are needed.
- **Two tabs:** "Case information" for entering and viewing patient information, and "Results" for the assessment.
- **Complete vignettes:** all seven follow one documented structure and contain every classification they need. They therefore show more causes and suggestions than the vignettes of 2.0.0.
- **Smaller changes:** the first step of an empty age field gives 18. Repeated hints and the field "Original wording" are gone; there is one field for a description.

## Installation

[`Infertility-Debugger-Setup-2.1.0.exe`](https://github.com/izivkovic994/infertility-debugger/releases/download/v2.1.0/Infertility-Debugger-Setup-2.1.0.exe), 64-bit Windows, 161 MB. It installs over version 2.0.0 or 0.1.0 and needs no Java, administrator rights or internet connection.

SHA-256: `9c2c44c990ad96ed05fcf53fd0500b082fe4d895531d0a70738d4e63edd15b59`

### Tests

These tests cover operation, not clinical correctness.

- **Automated tests: passed.** 977 backend tests, 918 frontend tests, 13 tests of the Windows shell, and 2,320 checks in the built Windows application.
- **Comparison with 2.0.0: passed.** 110 stored cases give the same results on the backends of both versions.
- **Manual test of this installer on Windows: passed.** The Project Owner installed it over the earlier version and used it; everything works as expected. A fresh installation on a clean Windows was not repeated for this version.

## Limitations

- No clinical validation has been performed, and no doctor has reviewed the rules, the forms or the results.
- Only some causes are evaluated. A cause that is not shown has not been excluded. There are no scores or probabilities.
- Units are not converted, and the application has no reference ranges of its own.
- Unexplained infertility always stays unresolved.
- The limit of 18 years between the PCOS criteria is a convention of this project, not of a source.
- A case is kept only if it is saved as a file. The file holds no results, and there is no report function.
- The installer is not signed, so Windows may warn about an unknown publisher. Windows 10 has not been tested. There is no installer for macOS or Linux.
- The API request format has changed: a record has `description` in place of `originalWording` and `note`. Requests with the old fields are not accepted.

The [README](https://github.com/izivkovic994/infertility-debugger/blob/v2.1.0/README.md#limitations) has the complete list.
