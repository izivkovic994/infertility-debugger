# Amendment: Case Files, Complete Vignettes and Clearer Sections

**Status: Approved by the Project Owner on 2026-12-27.** Implemented as five tasks, [TASK-070 to TASK-074](../../tasks.md#case-files-and-clearer-sections-task-070-to-task-074), for version 2.1.0.

This document governs wherever an older sentence differs. Section 9 lists the affected items.

## 1. Purpose and boundary

It answers six concerns of the Project Owner from the manual test of version 2.0.0:

| # | Concern | Section |
|---|---|---|
| C1 | One structure for cases, used by the vignettes and by cases that the doctor saves and opens again | 4, 7 |
| C2 | No "Original wording"; vignettes load with every answer chosen | 3, 5 |
| C3 | No needless lines on cards, such as "Applies: Applicable" | 3 |
| C4 | The age field starts at 18 | 2 |
| C5 | No hint that only repeats the name of the field | 2 |
| C6 | Clearly different, collapsible sections for the Female partner, the Male partner and the Couple | 6 |

**Unchanged:** the knowledge graph, the eligibility policy, the investigation catalog, the reasoning, the ranking, the status rules, the assignment and `vignettes.md`. The backend stays stateless and stores nothing.

**Not included:** reading a text and turning it into answers; a list of saved cases; saving results or reports; encryption; accounts.

## 2. Form

| ID | Rule |
|---|---|
| CFC-001 | An empty age field shall stay empty. Its first step, up or down, shall give 18. BMI shall start at 20 and weight at 60, or at 130 if the chosen unit is lb. All other number fields start as today. |
| CFC-002 | A start value shall never be filled in, sent or evaluated without a step or an entry of the doctor. It is a project convention and no medical statement. Limits, typing and later steps stay as they are. |
| CFC-003 | A hint that only repeats the name or the choices of a field shall be removed from the form and the list of fields. Four hints stay, because they say more: menstrual pattern, BMI, polycystic ovarian morphology, Other information. Every search term finds the same field as before. |

**Why the age is not filled in:** 18 years is the limit between the two sets of PCOS criteria. A forgotten default would count as the real age.

## 3. Description and cards

| ID | Rule |
|---|---|
| CFC-010 | "Original wording" shall no longer exist, neither in the interface nor in the API. |
| CFC-011 | One optional text, **Description**, shall replace the note. Every input offers it except the two whose answer is a text. The doctor can edit it, also in a vignette. |
| CFC-012 | A description shall never be evaluated, and never set or replace an answer (GDI-002 and GDI-006 apply to it). |
| CFC-013 | A card shall show the answer as its title and below it only what adds something. |
| CFC-014 | "Applies" and "Performed" shall be shown only if the title neither says nor implies the answer. "Applicable" alone is never shown. A contradiction, such as a result with "Not performed", shall stay visible. |
| CFC-015 | On an investigation card in the results, an unanswered question stays "Unanswered" (FAR-108). |

| Recorded | Card |
|---|---|
| Semen analysis, applicable, performed, within the WHO reference | **Semen analysis: Within the WHO reference** |
| Polycystic ovarian morphology in both ovaries | **Polycystic ovarian morphology: Present** · Description: In both ovaries |
| Pelvic ultrasound, applicable, performed, report cannot be accessed | **Pelvic ultrasound: performed** · Report: Report exists but cannot be accessed |
| Tubal patency open, but "Not performed" | **Tubal patency assessment: Open** · Performed: Not performed |

**API.** `note` becomes `description`, and `originalWording` is removed. A request with one of the old names is rejected as an unknown property. API-080 becomes: a record with the state `POSITIVE` of an input that takes a value shall contain the value or, for an investigation, `performance` `PERFORMED`; otherwise `RESULT_NOT_SUPPLIED`. The change is breaking.

"Not classified yet" and M33 stay for records without a choice, for example a number without a reference range. M33 then names the number or the cycle lengths.

## 4. Case structure

One JSON structure holds every case, vignette or not. A versioned JSON Schema defines it.

| Property | Content |
|---|---|
| `formatVersion` | `1` |
| `title` | Name of the case, not of a person |
| `description` | Optional text about the whole case. For a vignette, the unchanged text of the assignment |
| `female`, `male`, `couple` | Lists of records, in order. An empty list is allowed |

| Property of a record | Content |
|---|---|
| `input` | Key of the input catalog, for example `lab.tsh_result` |
| `answer` | The choice: a code of the value vocabulary; `YES` or `NO` for history and symptoms; `PRESENT` or `ABSENT` for polycystic ovarian morphology; `POSITIVE` or `NEGATIVE` for the pregnancy test; `UNKNOWN`, `UNCLEAR`, `NOT_APPLICABLE` or `NOT_TESTED` where the form offers it |
| `classification` | The choice, only where `answer` is `UNKNOWN` or `NOT_TESTED` and a choice is recorded beside it. Added with TASK-071, because CFC-022 needs it |
| `value`, `comparison`, `unit` | Number as text, exactly as entered (`"5.20"`); `LESS_THAN` or `MORE_THAN`; unit. For the two text inputs, `value` is the text |
| `range` | `low`, `high`, `unit` |
| `shortestCycleDays`, `longestCycleDays` | Cycle lengths |
| `applies`, `performed`, `report` | Answers about an investigation |
| `origin`, `source`, `method`, `answerOrigin` | As in the form. Left out if not established |
| `description` | The description of the record |

| ID | Rule |
|---|---|
| CFC-020 | An input that is not in the file is not recorded. It is never read as normal, negative or unknown. |
| CFC-021 | The file shall contain what the doctor entered, and no result, identifier, version of the graph or name of a person. |
| CFC-022 | Every case that can be entered in the form shall be the same after saving and opening, including `5.20`, several records of one input, and Unknown, Unclear and Not applicable. |
| CFC-023 | The structure shall be read and written in one place in the frontend. The backend does not know it. |

## 5. The seven vignettes

| ID | Rule |
|---|---|
| CFC-030 | The seven vignettes shall be seven files of Section 4. They are the only source for the buttons, the prepared requests, the reports and the tests. The prepared requests in `vignette-assessments/cases/` are generated from them, and a test compares both. |
| CFC-031 | The 62 records, their inputs, partners, numbers, units and existing answers shall stay. The answers below are added. |
| CFC-032 | Words that say more than the answer shall become the description of the record, as listed. All other words stand only in the text of the vignette. |
| CFC-033 | The text of a loaded vignette shall be shown once, above the sections. The application adds no statement about the added answers (Project Owner, 2026-12-27). |

**Added answers**

| Vignette | Words of the assignment | Answer |
|---|---|---|
| 1 | Periods every 35 to 60 days | Oligomenorrhea |
| 2 | No period for 8 months | Amenorrhea |
| 3 | Irregular periods for a year | Irregular |
| 4, 5, 6, 7 | Regular cycles | Regular |
| 1, 2, 3, 5, 6 | Partner's semen analysis normal | Within the WHO reference |
| 2 | TSH normal | Normal |
| 6, 7 | Tubes open | Open |
| 6 | A 3 cm fibroid bulging into the uterine cavity | Affects the cavity |

Oligomenorrhea, Amenorrhea, Irregular, Within the WHO reference and Affects the cavity are readings approved by the Project Owner, not words of the assignment. This replaces GDI-041, which left them to the doctor.

**Descriptions**

| Vignette | Record | Description |
|---|---|---|
| 1 | Polycystic ovarian morphology | In both ovaries |
| 2 | Menstrual pattern | No period for 8 months |
| 3 | Menstrual pattern; prolactin | For a year; Mildly raised |
| 4 | Menstrual pattern; AMH | Shortened from 29 to 24 days over two years; Low for her age |
| 5 | Chlamydia treatment; ectopic pregnancy | At 22; At 27 |
| 6 | Menstrual pattern; uterine findings | Heavy periods for 2 years; 3 cm fibroid bulging into the uterine cavity |
| 7 | Painful periods | Severe |

**Prepared requests.** They now contain the same 62 records as the buttons. The additional entries "unknown" for investigations that a vignette does not mention are dropped, because a missing record already says that nothing is recorded.

**Expected results.** Measured on 2026-12-27 with the unchanged backend of version 2.0.0 and the 62 records:

| Vignette | Supported cause | Only to consider | Suggested investigations |
|---|---|---|---|
| 1 | PCOS | – | 17-hydroxyprogesterone, **prolactin, thyroid function, FSH and LH** |
| 2 | **FHA** | **PCOS** | None |
| 3 | Hyperprolactinemia | – | Thyroid function, **ovulation assessment, FSH and LH** |
| 4 | Diminished ovarian reserve | – | Semen analysis |
| 5 | Tubal factor infertility | – | Tubal patency assessment |
| 6 | **Uterine factor infertility** | – | None |
| 7 | Endometriosis | – | Pelvic ultrasound, semen analysis |

Bold: new compared with the vignettes as loaded today. Unexplained infertility stays unresolved in all seven. Any other difference is reported to the Project Owner and not adjusted silently.

## 6. Sections

| ID | Rule |
|---|---|
| CFC-040 | The Female partner, the Male partner and the Couple shall each have one color, for the whole border and the heading, one icon, and their name. All three are the same in Case information and Results. |
| CFC-041 | Color shall never be the only difference. Text and icons shall have a contrast of at least 4.5 : 1. Red, orange and green are not used, because they read as a judgment. |
| CFC-042 | Each section, and "Whole assessment" in the results, shall open and close with its heading, by mouse and keyboard, and tell assistive technology its state. All are open at the start of a case. "Collapse all" and "Expand all" stand above them. |
| CFC-043 | A closed heading shall give a neutral summary. Case information: the number of records. Results: the numbers of supported causes, causes to consider, entries to classify and suggested investigations. The numbers are counted from the shown result and not evaluated. |
| CFC-044 | Each page shall keep the state of its sections while the case is open, also after a reassessment. It is held in memory only. |
| CFC-045 | A section shall open by itself when a link leads into it, when the assessment rejected one of its entries, or when the required age is missing. It cannot be closed while a form in it is open. |
| CFC-046 | The statement that results are provisional, the mark of an outdated result, and the coverage notice shall stay outside the sections and always visible. |
| CFC-047 | A closed section with a limitation that needs attention shall say so in its heading. This satisfies FAR-080, because only the doctor closes a section. |

Colors: Female partner violet `#6b3fa0`, Male partner blue-green `#00687a`, Couple slate `#4a5563`.

### 6.1 Groups inside the results

**Approved by the Project Owner on 2026-12-27.** These rules govern where Section 6, FAR-080 or FAR-102 differ.

| ID | Rule |
|---|---|
| CFC-060 | The results of the Female partner, the Male partner and the Couple shall begin with four groups: "Supported causes", "Causes to consider", "Entries to classify" and "Suggested investigations". Each has one icon, the number of its entries, and one sentence that says what it is for. The groups use the color of their section in a light form, and no color of their own. A group without entries stays visible with 0 and cannot be opened. |
| CFC-061 | The groups shall start closed. A closed group shall name every entry it holds. |
| CFC-062 | A closed group with a limitation that needs attention shall say so. The mark of an outdated result shall stand on every group, open or closed. |
| CFC-063 | The state of the groups shall be kept like that of the sections (CFC-044). "Collapse all" and "Expand all" include them. |
| CFC-064 | Everything else in a section shall stand below the four groups, in groups that open and close in the same way and also start closed: "Other causes", "Findings the application concluded from the records", "Questions still open", "Missing or uncertain information", "Other investigations", "Basic work-up without a record", "Where guidelines differ" and "Other recorded information". They have a number but no icon, and are left out when they have no entries. Where the names alone could be misunderstood, a closed group shall say in one sentence what they are, and "Other investigations" shall name the status of each. (Changed by the Project Owner on 2026-12-27, C9. Before, these parts were always open.) |
| CFC-065 | The results shall not begin with the part "Evaluated causes". At the top shall stand: "This version evaluates only some possible causes. A cause that is not shown has not been excluded." The complete text (M20) shall stand under "Limitations" in "Whole assessment". The statement that no cause is supported (M4 or M22) shall stay at the top. (Added by the Project Owner on 2026-12-27, C8.) |

### 6.2 Two tabs

**Approved by the Project Owner on 2026-12-27 (C10).**

| ID | Rule |
|---|---|
| CFC-070 | "Case information" and "Results" shall be two tabs directly above the sections. Each has an icon, its name and a few words that say what it is for. The open tab is filled and joined to its page by a line, and tells assistive technology its state. The arrow keys move the focus between the tabs, and Enter or Space opens one, because leaving a page may first ask about an unfinished entry. |
| CFC-071 | "Collapse all" and "Expand all" shall stand at the right end of the same row, or below the tabs in a narrow window. The title and the text of a case shall stand above the tabs on both pages, so that the tabs do not move when the page changes. |

## 7. Save and open

| ID | Rule |
|---|---|
| CFC-050 | "Save case" shall write the current case as a file of Section 4 to a place on the computer. It asks for a title, and offers an optional text about the case. It is available with or without a result. |
| CFC-051 | Before saving, the application shall say: "The file is not encrypted. It contains health information and can be read by anyone who can open it. Do not include names or contact details." |
| CFC-052 | "Open case" on the start page shall read one file, check it completely, and open it like a vignette. The case is not assessed until the doctor asks for it. |
| CFC-053 | A file shall be refused as a whole if it is not valid JSON, has another format version, is larger than 1 MB, or contains an unknown property, input or answer, a record in the wrong section, or an entry that the form would refuse. The current case then stays as it is. The message names the record and the reason. |
| CFC-054 | An opened case that is not one of the vignettes shall be shown with its title and text, like a vignette. |
| CFC-055 | Changes since the last saving shall be named before a case is replaced or cleared. The notice at the top says that a case is kept only if it is saved. |
| CFC-056 | The file shall be read and written only in the application window. Nothing of it is sent, except the records in an assessment request, and nothing is kept in browser storage. |
| CFC-057 | The Windows application shall allow only this download, started by the doctor, with the save dialog of Windows. All other downloads stay blocked. |

File name: the title, without characters that Windows forbids, and the ending `.case.json`.

## 8. Acceptance criteria

1. The first step of an empty age field gives 18, up and down. Without a step or entry, nothing is recorded, and confirming is refused. BMI and weight start as in CFC-001.
2. Only the four hints of CFC-003 remain. Every search term finds the same field as before.
3. "Original wording" appears nowhere in the interface, the API, the requests, the reports or the vignettes.
4. Assessments with and without descriptions differ only in the description itself.
5. The cards equal the examples of Section 3. No card shows "Applicable". Every contradiction stays visible.
6. The seven vignette files are valid against the schema. Their texts equal the assignment, and their answers and descriptions equal Section 5.
7. The seven vignettes give the results of Section 5, from the buttons, from the prepared requests and in the Windows application. The seven reports are generated again.
8. Each input, answered in every way the form offers, is the same after saving and opening.
9. Each reason of CFC-053 is tested. The current case is unchanged after a refused file.
10. A case saved in the browser opens in the Windows application, and the other way round. Any other download is still blocked.
11. Sections, summaries and automatic opening work as in Section 6, by mouse and keyboard, at a width of 420 pixels and at 200 percent zoom.
12. The provisional statement, the outdated mark and the coverage notice are visible with all sections closed.
13. No existing test is weakened. A changed expectation is listed with its rule.
14. All groups work as in Section 6.1, for all seven vignettes, by mouse and keyboard and at a width of 420 pixels.

## 9. Affected items

| Document | Items |
|---|---|
| Guided-input amendment | GDI-003 to GDI-005, GDI-011, GDI-031 to GDI-033, GDI-040 to GDI-042; API-080; Sections 2, 8 and 9 |
| REST API contract | Sections 5.2, 11, 14 and 17: `description`, no `originalWording` |
| Frontend specification | FWF-003, FWF-013, FWF-021, FWF-031, FWF-046, FWF-071 (a loaded vignette is an exception); FCI-093, FCI-110, FCI-129; FAR-080, FAR-110; acceptance criterion 24; Sections 18, 26, 44.4 and 45; M33 |
| Windows package specification | Downloads |
| Tasks | TASK-026 to TASK-028 stay deferred. They concern reports; this amendment decides only case files |
| README, `CLAUDE.md`, vignette README | Vignette tables, API example, saving and opening |

## 10. Decisions of the Project Owner (2026-12-27)

| # | Decision |
|---|---|
| S1 | The answers and descriptions of Section 5, including the five readings of this project |
| S2 | Description replaces Original wording and Note, also in the API |
| S3 | Start values 18, 20 and 60 (130 for lb), never filled in |
| S4 | Case files on the computer of the doctor, readable and not encrypted, with the notice of CFC-051 |
| S5 | The sections and colors of Section 6, all open at the start |
| S6 | The prepared requests lose their additional "unknown" entries |
| S7 | The four groups of Section 6.1 start closed, each with an icon, a number and its purpose |
