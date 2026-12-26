# Infertility Debugger

Infertility Debugger helps a doctor work out why a couple has not conceived. The doctor records what is known about the Female partner, the Male partner and the Couple. The application then shows:

- provisional possible causes, each with the findings, relationships and sources behind it, and causes that are only to consider
- information that is still missing or unresolved
- investigations that could help next, each with a reason and a source, and why others are not suggested

**It supports the doctor's decision and does not confirm a diagnosis.** It is a prototype and not intended for clinical use. Its tests show that it follows the approved rules of this project. They do not show that those rules or the results are clinically right. No doctor has reviewed them.

**How it is built:** a Java 21 and Spring Boot 4 backend, an Angular 22 frontend, and a fertility knowledge graph in a separate JSON file. The graph is the only source of clinical knowledge. The backend evaluates it with generic rules, and the frontend shows what the backend returns.

**Version 1 is local and stateless.** It has no accounts, database or hosted service. A case exists only in the open browser page.

> **Two ways to run it.** Users install the Windows application: see [Quick start — Windows users](#quick-start--windows-users). Developers and technical reviewers can run it from source: see [Developer setup](#developer-setup--running-from-source).

## Quick start — Windows users

Windows users don't need Java or Node.js. After the download, the application works without an internet connection.

1. **Open the [GitHub Releases page](https://github.com/izivkovic994/infertility-debugger/releases)** of this project.
2. **Download the installer**, `Infertility-Debugger-Setup-0.1.0.exe`. It is listed under **Assets** once the release is published.
3. **Double-click the downloaded file** and let the installation finish. The application then opens by itself.
4. **Next time, double-click the Infertility Debugger shortcut** on your desktop.

To try an example, choose **Vignette 1**, then **Assess this case**.

> **Version 0.1.0 is older than this source code.** It was built on 2026-12-24 with knowledge graph 2.2.0, so it shows different results from those in this README. No installer of the current version has been made yet. To see the current behavior, [run it from source](#developer-setup--running-from-source) or [build it](#windows-installer).

Windows may warn about an unknown publisher, because the installer is not signed. Use only the file from the page above. More details are under [Windows installer](#windows-installer).

## Contents

- [Quick start — Windows users](#quick-start--windows-users)
- [Developer setup — running from source](#developer-setup--running-from-source)
- [How the parts work together](#how-the-parts-work-together)
- [Reproduce the seven vignettes](#reproduce-the-seven-vignettes)
- [Test and build](#test-and-build)
- [Project structure](#project-structure)
- [Windows installer](#windows-installer)
- [Troubleshooting](#troubleshooting)
- [Version 1 limitations](#version-1-limitations)
- [Assignment: state and deviations](#assignment-state-and-deviations)

## Developer setup — running from source

For developers and technical reviewers. These steps need Java, Node.js and npm, and start the Spring Boot backend and the Angular frontend separately. To only use the application, see [Quick start — Windows users](#quick-start--windows-users).

These steps were tested on Windows 11 with PowerShell, starting from a fresh clone, on 2026-12-24.

### 1. Install the prerequisites

| Tool | Version | Tested with |
|---|---|---|
| JDK | 21 | Eclipse Temurin 21.0.13 |
| Node.js | 24.15 or later in the 24 line (Angular also accepts 22.22.3 or later in the 22 line, and 26 or later) | 24.18.0 |
| npm | 8 or later; included with Node.js | 11.16.0 |
| Git | Any current version | |

You don't need to install Maven: the project includes the Maven Wrapper, which downloads it. The first start needs an internet connection for Maven, the libraries and the npm packages.

Check the versions:

```powershell
java -version
node --version
npm --version
```

If `JAVA_HOME` is set, it must point to a JDK 21, because the Maven Wrapper uses it.

### 2. Get the source

```powershell
git clone https://github.com/izivkovic994/infertility-debugger.git
cd infertility-debugger
```

Keep the folders together. The backend reads files from the folders next to it.

### 3. Start the backend: terminal 1

From the repository root:

```powershell
cd infertility-debugger-backend
.\mvnw.cmd spring-boot:run
```

Wait for `Started InfertilityDebuggerBackendApplication`. Leave this terminal open. The command must run in `infertility-debugger-backend`; from another folder the graph is not found and the backend stops.

To check it, open <http://127.0.0.1:8080/actuator/health>. It shows `{"status":"UP"}`.

### 4. Start the frontend: terminal 2

From the repository root:

```powershell
cd infertility-debugger-frontend
npm ci
npm start
```

`npm ci` installs the exact dependency versions. You need it only the first time and after a dependency change. Leave this terminal open too.

### 5. Open the application

Open **<http://localhost:4200>** in a browser. Use exactly this address; `http://127.0.0.1:4200` does not work.

Choose **Vignette 1**, then **Assess this case**. Under **Possible causes** of the Female partner, the results show *Polycystic ovary syndrome (PCOS)* as provisionally supported.

### 6. Stop the application

Press `Ctrl+C` in each terminal. If Windows asks `Terminate batch job (Y/N)?`, answer `Y`. The current case is lost when the page is closed or reloaded.

## How the parts work together

| Part | Address | Role |
|---|---|---|
| Frontend | `http://localhost:4200` | Keeps the case in memory and shows the results |
| Backend | `http://127.0.0.1:8080` | Validates the case and evaluates it against the graph |

The doctor answers with choices and numbers. A note, and the original wording of a loaded vignette, are shown but never evaluated.

The frontend sends the complete case to `POST http://127.0.0.1:8080/api/assessments/evaluate`. After the first assessment, every confirmed change sends the whole case again. The backend stores nothing. It listens only on this computer and accepts browser calls only from `http://localhost:4200`.

### The knowledge graph

The authoritative graph is [`fertility-knowledge-graph/fertility-knowledge-graph.json`](fertility-knowledge-graph/fertility-knowledge-graph.json): version 3.0.0, with 54 nodes and 59 relationships.

**Deviation from the assignment.** The assignment asks for 25 to 50 typed edges. The graph has 59 and does not meet this limit. Duplicates and relationships without clinical content were removed. Each remaining one cites a passage of an approved source, and removing more would delete such knowledge only to reach the number. The reasons are in [graph decision D-034](fertility-knowledge-graph/specs/decisions.md).

**Sources.** Every relationship cites a passage of 11 approved documents: guidelines of WHO, NICE, ASRM, AUA/ASRM, ESHRE and the Endocrine Society, the international PCOS guideline, and the WHO semen manual. The [source registry](fertility-knowledge-graph/data/sources.json) lists them. No other source supplies medical knowledge.

1. The backend reads the file once, at startup. The path is `app.graph.path` in [`application.properties`](infertility-debugger-backend/src/main/resources/application.properties), relative to `infertility-debugger-backend`. The environment variable `INFERTILITY_DEBUGGER_GRAPH_PATH` overrides it.
2. It checks the graph against its [schema](fertility-knowledge-graph/data/graph.schema.json) and [source registry](fertility-knowledge-graph/data/sources.json), and against the approved version and counts.
3. If the file is missing or invalid, the backend does not start. There is no built-in copy to fall back on.

After a change to the graph, restart the backend. A new graph version also needs matching changes in the code and policies, because the approved version is checked.

The backend also reads two approved files, the relationship policy and the investigation links, from `app-specification/` at startup, so that folder is needed to run the application.

## Reproduce the seven vignettes

The seven assignment vignettes are built into the application. There are three ways to check them.

### In the application

1. Start the backend and frontend, and open <http://localhost:4200>.
2. Choose a vignette. For another one later, use **Start or load another case**.
3. The recorded findings appear under **Female partner**, **Male partner** and **Couple**. Nothing else has to be entered.
4. Choose **Assess this case**.

| # | Causes, as loaded | Suggested investigations, as loaded |
|---|---|---|
| 1 | Polycystic ovary syndrome (PCOS), 2 of 3 features | 17-hydroxyprogesterone |
| 2 | None. Functional hypothalamic amenorrhea (FHA) cannot be evaluated yet | None |
| 3 | Hyperprolactinemia | Thyroid function |
| 4 | Diminished ovarian reserve | Semen analysis for the Male partner |
| 5 | Tubal factor infertility, on risk history only | Tubal patency assessment |
| 6 | None. Uterine factor infertility cannot be evaluated yet | None |
| 7 | Endometriosis | Pelvic ultrasound; semen analysis for the Male partner |

All causes are provisional and concern the Female partner. This applies to every vignette:

- **Couple:** *Unexplained infertility* is listed as unresolved. The application never presents it as supported.
- **Male partner:** no cause is supported. The semen analysis is suggested in vignettes 4 and 7 only because both partners are being evaluated.
- **Entries that need a classification:** the vignettes describe some results in words, such as "normal" or "tubes open". The application does not interpret these words. It names the entry, and the cause that cannot be evaluated without it.

#### Answers that change a result

In the results, choose **Go to this record** at the entry, or open the record under **Case information** with **Edit**. Choose the classification, then **Confirm**. The case is reassessed at once.

| # | Entry and classification | Expected result |
|---|---|---|
| 1 | *Menstrual pattern*: **Oligomenorrhea** | PCOS with 3 of 3 features. Also suggested: thyroid function, prolactin, FSH and LH |
| 2 | *Menstrual pattern*: **Amenorrhea** | FHA is supported. PCOS is only to consider, with 1 of 3 features. Nothing is suggested; androgen assessment and pelvic ultrasound are withheld with a reason |
| 3 | *Menstrual pattern*: **Irregular** | Also suggested: FSH and LH, ovulation assessment |
| 6 | *Uterine structural findings*: **Affects the cavity** | Uterine factor infertility is supported as a possible cause. Nothing is suggested |

These classifications are a doctor's judgment. The assignment text does not state them.

### Through the API

The folder [`vignette-assessments`](app-specification/vignette-assessments/README.md) holds seven prepared requests and a readable report for each. In these cases the menstrual pattern is already classified where the text allows it, and unmentioned investigations are recorded as unknown.

With the backend running, from the repository root:

```powershell
1..7 | ForEach-Object {
  $case = Get-Content -Raw -Encoding UTF8 "app-specification\vignette-assessments\cases\vignette-$_.json"
  $result = Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8080/api/assessments/evaluate -ContentType 'application/json; charset=utf-8' -Body ([Text.Encoding]::UTF8.GetBytes($case))
  $supported = ($result.candidates | Where-Object category -like 'GROUP_1*').node.name -join ', '
  $suggested = ($result.investigations | Where-Object { $_.targets.status -contains 'OUTSTANDING' }).node.name -join ', '
  "Vignette $_ | supported: $supported | suggested: $suggested"
}
```

| # | Supported | Suggested |
|---|---|---|
| 1 | PCOS | 17-hydroxyprogesterone, thyroid function, prolactin, FSH and LH |
| 2 | FHA (PCOS is only to consider) | None |
| 3 | Hyperprolactinemia | Thyroid function |
| 4 | Diminished ovarian reserve | Semen analysis |
| 5 | Tubal factor infertility | Tubal patency assessment |
| 6 | None | None |
| 7 | Endometriosis | Pelvic ultrasound; semen analysis |

The seven reports show the same results with their evidence, reasons and limits: [1](app-specification/vignette-assessments/vignette-1.md), [2](app-specification/vignette-assessments/vignette-2.md), [3](app-specification/vignette-assessments/vignette-3.md), [4](app-specification/vignette-assessments/vignette-4.md), [5](app-specification/vignette-assessments/vignette-5.md), [6](app-specification/vignette-assessments/vignette-6.md), [7](app-specification/vignette-assessments/vignette-7.md).

With Python 3 installed, you can also regenerate the reports. From the repository root, with the backend running:

```powershell
cd app-specification\vignette-assessments
python generate_reports.py http://127.0.0.1:8080
git diff --stat .
```

No listed files means the reports are reproduced exactly. Git may print warnings about line endings; ignore them.

### With automated tests

From `infertility-debugger-backend`. This checks both forms of the seven vignettes and three changing results through the real API, and does not need a running backend:

```powershell
.\mvnw.cmd test '-Dtest=VignetteAssessmentTests,VignetteValidationTests'
```

From `infertility-debugger-frontend`. This checks how the results are shown, using stored backend responses for the vignettes as loaded and after the answers above:

```powershell
npx ng test --watch=false --include src/app/results/results.spec.ts
```

## Test and build

These commands do not need a running application.

| Purpose | Folder | Command |
|---|---|---|
| Backend tests | `infertility-debugger-backend` | `.\mvnw.cmd test` |
| Backend tests and jar | `infertility-debugger-backend` | `.\mvnw.cmd package` |
| Frontend tests | `infertility-debugger-frontend` | `npm test -- --watch=false` |
| Frontend production build | `infertility-debugger-frontend` | `npm run build` |
| Frontend formatting check | `infertility-debugger-frontend` | `npx prettier --check --end-of-line auto src tools` |

- The backend log contains `Application run failed` and other errors on purpose, because some tests start the application with invalid settings. Trust the summary line: `Failures: 0, Errors: 0`.
- The jar is `target\infertility-debugger-backend-0.0.1-SNAPSHOT.jar`. Run it with `java -jar` from `infertility-debugger-backend`; it does not contain the graph.
- The frontend build is written to `dist\`. It is not needed for local use.

**What the tests cover**

| Tests | Coverage |
|---|---|
| `VignetteValidationTests` | The seven vignettes and three changing results through the API, compared with results written from the specification |
| `VignetteAssessmentTests` | The seven prepared cases through the API, and again with the partners exchanged |
| `results.spec.ts` | Presentation of the seven vignettes and further cases |
| `PartnerEligibilityTests` | Conditions of one partner never appear for the other |
| `GraphLoaderTests`, `GraphValidatorTests`, `GraphSnapshotTests` | Loading, validation and exact content counts of the graph |
| Other backend tests | Case model, mappings, traversal, reasoning, investigations and API errors |
| Other frontend tests | Case entry, input placement, requests and case state |
| `npm run test:packaged` in `infertility-debugger-desktop` | The built Windows application, used through its forms. It needs a build first |

`npm run fixtures` refreshes the stored responses used by the frontend tests. It needs a running backend and is needed only after an approved change to the graph, mappings or API.

## Project structure

| Path | Content |
|---|---|
| `infertility-debugger-backend/` | Spring Boot application. Code in `src/main/java`, input mappings, vocabularies and value rules in `src/main/resources`, tests in `src/test` |
| `infertility-debugger-frontend/` | Angular application. Code and `*.spec.ts` tests in `src/app`, stored test responses in `src/testing`. See its [README](infertility-debugger-frontend/README.md) |
| `infertility-debugger-desktop/` | Windows packaging with Electron. Not needed to run from source. See its [README](infertility-debugger-desktop/README.md) |
| `fertility-knowledge-graph/` | The graph, its schema, the source registry, the source documents and the [decisions](fertility-knowledge-graph/specs/decisions.md) behind it |
| `app-specification/` | [Constitution](app-specification/constitution.md), [specifications](app-specification/specifications/specification-index.md), [implementation plan](app-specification/implementation-plan.md), [tasks](app-specification/tasks.md), the policy files the backend reads, and the vignette reports |
| `infertility-debugger-task.html` | The assignment |

Changes follow the specification-driven workflow in [`app-specification/AGENTS.md`](app-specification/AGENTS.md).

## Windows installer

The installer puts the whole application on a 64-bit Windows computer, with its own Java. It is built from this source. Published versions are on the [GitHub Releases page](https://github.com/izivkovic994/infertility-debugger/releases).

**Build it** (about two minutes, after the [prerequisites](#1-install-the-prerequisites), with `JAVA_HOME` pointing to a JDK 21):

```powershell
cd infertility-debugger-desktop
npm ci
npm run dist
```

The result is `infertility-debugger-desktop\dist\Infertility-Debugger-Setup-0.1.0.exe`, about 161 MB. An installer already in `dist` is never replaced; to build the same version again, move the old file away first.

**Use it:**

1. Double-click the installer. It asks no questions, needs no administrator rights and opens the application.
2. Later, start **Infertility Debugger** from the desktop or Start Menu.
3. Close the window to stop the application. Remove it in Windows Settings, under installed apps.

It works without an internet connection. Only opening a cited source needs one.

**Before you pass it on:**

- **The version number is still 0.1.0.** Raise `version` in `infertility-debugger-desktop/package.json` before you publish a new installer. Otherwise it has the same name as the older one with graph 2.2.0.
- **It is not signed.** Windows SmartScreen may warn about an unknown publisher, and some computers block it. It is meant for prototypes and controlled evaluation, not for unrestricted public distribution.
- **It was tested on Windows 11 only:** on the development computer, and on a clean Windows 11 24H2 computer without developer tools or a network. This was version 0.1.0; the [report](app-specification/windows-packaging-proposal.md#10-clean-windows-test) is in the packaging proposal. The current application was tested as a packaged build on the development computer, not as an installer on a clean computer. Windows 10 was not tested.

## Troubleshooting

| Problem | Cause and solution |
|---|---|
| `Knowledge graph MISSING_FILE` at backend startup | The backend was started from the wrong folder, or the repository folders were separated. Start it from `infertility-debugger-backend`. If `INFERTILITY_DEBUGGER_GRAPH_PATH` is set, check that path. |
| `Port 8080 was already in use` | Another program, often an earlier backend, uses the port. Find it with the command below and stop it. Changing the port does not help, because the frontend always calls 8080. |
| Port 4200 is already in use | Stop the program that uses it. Do not accept another port: the backend only accepts the page from port 4200. |
| `JAVA_HOME` error, or `release version 21 not supported` | Install JDK 21 and point `JAVA_HOME` to it, then open a new terminal. |
| `running scripts is disabled on this system` for `npm` or `npx` | PowerShell blocks the script version. Use `npm.cmd` and `npx.cmd` instead, for example `npm.cmd start`. |
| "No assessment was received" in the application | The backend is not running, or the page was not opened as `http://localhost:4200`. Check the health address, then choose **Try again**. The case is kept. |
| Startup fails after changing `server.address` or `app.api.allowed-origin` | The backend accepts only a local address and one exact page address. Restore the original settings. |

To see which process uses a port:

```powershell
Get-NetTCPConnection -LocalPort 8080 -State Listen | ForEach-Object { Get-Process -Id $_.OwningProcess }
```

If it is an earlier `java` or `node` process of this application, end it with `Stop-Process -Id <Id>`.

## Version 1 limitations

- **Nothing is saved.** Reloading or closing the page removes the case. There is no export or report function in the application; the vignette reports in the repository are produced by a script.
- **No patient data.** Do not enter names or contact details.
- **The age of the Female partner is required,** because it decides which PCOS criteria apply. The limit of 18 years is a convention of this project, not of a source.
- **Reference ranges:** a number is compared only with the range the doctor enters, in the same unit. The application has no ranges of its own and converts no units. The classification of the doctor always counts first.
- **No ranking inside a group.** Supported causes come before causes to consider. Inside a group they are tied, and there are no scores or probabilities.
- **No evidence against a cause.** A result that does not fit is named, but does not count against the cause.
- **Few causes for the Male partner:** only hyperprolactinemia and male-factor infertility can be supported.
- **Known gaps:**
  - Excess hair growth alone does not lead to 17-hydroxyprogesterone testing, and a raised result of that test gives no finding.
  - Raised FSH with absent periods does not lead to premature ovarian insufficiency.
  - Endometriosis seen on ultrasound gives no finding.
  - Free T4 is not covered. TSH can only raise thyroid dysfunction for consideration.
  - Unexplained infertility always stays unresolved.
- **Cost, invasiveness and timing of tests** are not used to order suggestions.
- **Cited web pages were not verified.** The application shows their addresses but does not check them.
- **Tested on Windows 11 with Chrome only.** macOS and Linux are expected to work with `sh mvnw spring-boot:run` in place of `.\mvnw.cmd spring-boot:run`, but this has not been verified.

## Assignment: state and deviations

State on 2026-12-26 of what the [assignment](infertility-debugger-task.html) asks for.

| Asked for | State |
|---|---|
| Application, graph as a data file, code and README | Done |
| A result for each of the seven vignettes, readable without the application | Done: the [seven reports](app-specification/vignette-assessments/README.md) |
| Design document, at most 1,800 words, with a diagram of the graph's structure | **Missing** |
| Figure of the graph or its hormonal part | **Missing** |
| Write-up, at most 900 words | **Missing** |
| Tools used, AI assistants included, and a note of at most 250 words on what the AI got wrong | **Missing** |
| One command that starts the application, also on macOS and Linux | **Missing** (TASK-040 in [`tasks.md`](app-specification/tasks.md)). Starting from source takes two terminals |

**Deviations**

- **59 relationships instead of 25 to 50.** The reason is [above](#the-knowledge-graph).
- **No structured vignette file.** The assignment names a file with values, units and reference ranges. It is not in this repository, so the vignettes use the words of the assignment, and no number was invented.
- **Clinical judgment stays with the doctor.** Without a classification, some vignettes give a smaller result than a clinician might expect. The application names the missing answer.
