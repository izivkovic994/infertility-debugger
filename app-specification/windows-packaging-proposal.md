# Windows Packaging Proposal

**Status: Approved** by the Project Owner on 2026-12-24, with the four decisions in Section 7, and implemented in TASK-039, which is complete. Sections 1 to 9 describe the approved design. The clean Windows test is in [Section 10](#10-clean-windows-test), and the result of every criterion is in [tasks.md](tasks.md).

## 1. Recommendation

Package the existing application as a Windows desktop application:

- **Electron** opens the existing Angular build in its own window and manages the backend.
- **The existing Spring Boot jar** runs on a bundled Java 21 runtime.
- **The graph** ships as a separate, unchanged JSON file.
- **electron-builder** produces one NSIS installer: one-click, per user, without administrator rights.

I found no technical reason against a one-click installer. Clinical behavior, the graph and the API contract stay unchanged.

## 2. What was checked

Before approval, a throwaway test outside the repository, on 2026-12-24, used the committed jar and graph:

| Check | Result |
|---|---|
| Trimmed Java 21 runtime made with `jlink` | 51 MB unpacked; the backend jar is 25 MB |
| Backend started with that runtime, with `JAVA_HOME` unset and no other Java on the path | Healthy after about 2.5 seconds on the development computer |
| Installation path with spaces and accented characters | Works |
| Graph and policy files outside the jar | Loaded from their folders |
| Free port chosen with `--server.port` | Works |
| Prepared vignette 1 sent to it | Answered with status 200 |

Electron, the installer and special paths were checked later, during TASK-039.

## 3. Design

### 3.1 Starting and stopping the backend

1. Electron allows only one running instance. A second start brings the open window to the front.
2. The main process starts `runtime\bin\java.exe -jar backend.jar --server.port=0 --app.desktop.managed=true`, without a console window. The working directory is `resources\backend`. The backend chooses a free port itself and reports it on its standard output, so no other program can take the port in between.
3. The environment of the computer is not passed on, except for the Windows and temporary folders. Java or Spring settings of the computer therefore cannot change the backend.
4. When the window closes, Electron closes the backend's standard input. The backend then shuts down gracefully. If it has not ended after 12 seconds, Electron ends this one child process.
5. If the backend stops unexpectedly, the application shows a message with **Restart** and **Close**. The case stays in the window.

**Unexpected end of Electron.** The backend's standard input is a pipe that only Electron holds open. Windows closes it whenever Electron ends, including a crash or a forced end, and the backend reads the end of the pipe and shuts down. This needs no process IDs and no search for processes. The backend watches the pipe only with `--app.desktop.managed=true`; a start from source never does.

**Limitation:** if the Java process itself is frozen at the moment Electron crashes, it cannot react and remains until it is ended by hand.

### 3.2 Frontend and backend communication

Two facts prevent simply opening the built files: the frontend always calls `http://127.0.0.1:8080`, and the backend accepts one exact `http` or `https` page address, so neither `file://` nor a custom address is accepted. A free port alone solves neither.

| Part | Address |
|---|---|
| Origin of the packaged page | `app://infertility-debugger` |
| API address used by the page | `app://infertility-debugger/api/assessments/evaluate` |
| Backend | `http://127.0.0.1:<free port>`, known only to Electron's main process |

The main process answers all requests to the private address. It returns the packaged page files, and it passes only `POST /api/assessments/evaluate` to the backend. Every other API address is refused.

- **No CORS exception:** page and API have the same origin, so the browser makes no cross-origin request. The main process is not a web page and sends no `Origin` header.
- **Unchanged backend rule:** the backend still accepts only `http://localhost:4200` as a page address and refuses all others, including `app://infertility-debugger`. There is no wildcard.
- A program already using port 8080 no longer matters.
- The frontend has a `desktop` build configuration with its own entry file, in which the API address is relative. The normal build stays the same.

### 3.3 Knowing when the backend is ready

After the port is reported, Electron asks `/actuator/health` several times a second and opens the application when it returns `UP`. Until then a start screen is shown. If the process ends first, or 60 seconds pass, an error message gives the location of the log file. The health address answers only after the graph and all policies were loaded and validated, so an invalid graph is reported at startup.

### 3.4 Java runtime

The build runs `jlink` from a pinned JDK 21 and writes the runtime to a build folder that is not committed. The first module list is `java.se`, `jdk.unsupported`, `jdk.crypto.ec` and `jdk.management`. The seven vignettes must pass on this runtime, so a missing module is found. The runtime's `legal` folder ships with it, as its license requires.

### 3.5 Graph and policy files

The installed `resources` folder repeats the repository layout that the backend expects:

```text
resources/
  app.asar                      Electron main process, Angular build and recorded hashes
  backend/backend.jar
  runtime/                      Java runtime
  fertility-knowledge-graph/    graph, schema and source registry
  app-specification/            two policy files and their schemas
```

The existing relative paths then work without a backend change. The investigation policy path cannot be configured today, so this layout is required.

The build copies the files from the repository and records their SHA-256 values. After the application is assembled and before the installer is created, an `afterPack` hook compares every packaged data file and the backend jar with the source. If one is missing or differs, the build stops and no installer is created. The application itself refuses to start if an installed file is missing or changed. The source PDFs are not included, because distribution rights are not confirmed.

### 3.6 Installer and shortcuts

| electron-builder NSIS option | Value | Effect |
|---|---|---|
| `oneClick` | `true` | No wizard |
| `perMachine` | `false` | Installs for the current user, without administrator rights |
| `createDesktopShortcut` | `true` | Desktop shortcut |
| `createStartMenuShortcut` | `true` | Start Menu shortcut |
| `runAfterFinish` | `true` | Opens the application after installation |
| `deleteAppDataOnUninstall` | `true` | Removes the log files on uninstall |

An uninstaller is registered in Windows Settings. Automatic updates are not included.

## 4. Testing on a computer without developer tools

1. **Build computer:** all backend and frontend tests, then the seven vignettes against the unpacked application and its own runtime.
2. **Clean Windows:** Windows Sandbox or a new virtual machine, with networking off. Confirm that `java` and `node` are not found, then install, start from both shortcuts, assess all seven vignettes, close, and confirm that no `java.exe` remains.
3. **Special cases:** user name with spaces and accents, port 8080 in use, second start, backend ended by hand, damaged graph file, installing over an older version while the application is open, and uninstalling.

Windows Sandbox needs Windows Pro or Enterprise and must be switched on by the user. A virtual machine is the alternative.

## 5. Including later changes

The installer is a build result, never a source. One command, `npm run dist`, builds the backend with its tests, the frontend, the runtime and the installer from the current source.

| Change | What to do |
|---|---|
| Frontend or backend | Change and test the source, raise the desktop version, run the command |
| Graph or policy | Make the approved change in its source folder with the matching version checks, then the same |

Users install the new version over the old one. The build works in `build\package` and never replaces an installer in `dist`, so each installer needs its own version number. Tool versions are pinned by a lock file. Two builds contain the same application, but the installer files are not byte-identical.

## 6. Security and distribution limits

- **Unsigned installer:** Windows SmartScreen may warn about an unknown publisher, and some computers or company policies may block it. The installer is for prototypes and controlled evaluation only, not for unrestricted public distribution.
- **Window hardening:** `contextIsolation` and `sandbox` are on and `nodeIntegration` is off. There is no preload script, so the page receives no Electron or Node.js function. The content policy allows only packaged files, and styles created by Angular carry a random value per page load. Navigation, new windows, embedded pages, downloads and permission requests are refused.
- **Source links** open in the normal browser, only for `http` and `https`. They need an internet connection.
- **Local access:** other programs on the same computer can call the backend port, as today. It stores nothing.
- **Logs** go to the user's application data folder. The backend already never logs submitted values.
- **Editable graph:** the installed file can be changed by the user. Electron therefore compares the recorded SHA-256 at startup.
- **Maintenance:** without automatic updates, security fixes for Electron and Java need a new installer.
- **Platform:** 64-bit Windows 10 and 11 only. It does not replace the assignment's requirement to start on macOS or Linux (REQ-022, REQ-023).
- **Installation path:** Java cannot start from a path with characters outside the Windows character set of the computer, for example a Cyrillic user name on a Western European Windows.
- **Size:** the installer has about 161 MB, because it contains a browser engine and Java.

## 7. Approved decisions

Approved by the Project Owner on 2026-12-24.

| # | Decision | Approved |
|---|---|---|
| 1 | Electron | Only as packaging and launching layer in `infertility-debugger-desktop/`: window, packaged start, backend lifecycle and Windows distribution. Constitution Article VI is amended accordingly. |
| 2 | Backend after a crash of Electron | A mechanism that is active only when the desktop application starts the backend. It stops the backend after a normal and an unexpected end, and never touches other Java processes. |
| 3 | Code signing | Unsigned. No certificate, signing service or attempt to bypass Windows security. |
| 4 | Clean test | Windows Sandbox if available, otherwise a clean, disposable virtual machine; no developer tools and no network. A test on the development computer does not count. |

## 8. Files and document changes

```text
infertility-debugger-desktop/
  package.json, package-lock.json     pinned Electron and electron-builder
  electron-builder.yml                files, installer and shortcuts
  src/main.mjs                        window, instance lock, security settings
  src/app-protocol.mjs                app:// address and forwarding to the backend
  src/backend.mjs                     start, readiness, stop
  src/data-files.mjs                  packaged data files and their hashes
  scripts/build.mjs                   whole build; publishes only a verified installer to dist
  scripts/verify-package.mjs          comparison with the source before the installer is created
  test/                               unit tests, packaged check, clean Windows kit
  assets/icon.ico
  README.md
```

| Existing part | Change |
|---|---|
| Frontend | `desktop` build configuration with a relative API address |
| Backend | `ManagedDesktopMode`, off by default (decision 2) |
| Constitution, Article VI | Electron for the desktop package |
| Specifications | New `06-quality-and-delivery/windows-desktop-package.md`, and its index entry |
| Implementation plan, Sections 8, 12 and 13 | Packaging, communication and security |
| `tasks.md` | TASK-039 with its results |
| Root `README.md` | Installation section, only after the installer passes its tests |

Electron 45.8.2 and electron-builder 26.18.0 are pinned. `.gitignore` already covers the build results.

## 9. Acceptance criteria

1. One command produces one installer `.exe` from a clean checkout.
2. On a clean Windows computer without Java, Node.js or a network connection, a double-click installs the application without questions or administrator rights.
3. A desktop and a Start Menu shortcut exist, and each opens the application in its own window.
4. The backend starts by itself, and the application opens only when it is ready.
5. All seven vignettes give the results listed in the root README.
6. The packaged graph, schema, source registry and policies are identical to the repository files, and the build fails otherwise.
7. A missing or damaged graph gives a clear error message instead of an assessment.
8. After closing, no process of the application remains. The same holds after a crash (see criterion 15).
9. The application works while port 8080 is in use. A second start opens no second instance.
10. Installing over an older version and uninstalling both work, and uninstalling removes the application and its shortcuts.
11. Starting from source works as before, and all existing tests pass.
12. No source PDF, patient data, secret or developer path is in the package.

Added with the approval:

13. **Origin:** the page runs at `app://infertility-debugger` and reaches only the assessment operation. The backend listens only on the loopback address and still refuses every page address except its configured one.
14. **Electron security:** the page has no Node.js or Electron access, runs isolated and sandboxed under the content policy, and cannot navigate away, open windows or load remote content.
15. **Cleanup:** the backend ends gracefully after a normal exit, and also ends after a forced end of Electron, both during startup and in use. A backend started from source is unaffected.

## 10. Clean Windows test

The Project Owner carried out this test on 2026-12-24. All 16 checks passed.

| Item | Value |
|---|---|
| Operating system | Windows 11 24H2, build 26100 |
| Environment | No Java, Node.js or npm, `JAVA_HOME` not set, no network connection |
| Installer | `Infertility-Debugger-Setup-0.1.0.exe`, SHA-256 `2cda0040ffc0b8d8a2e428ca79c76bcdfd87267931b9c3c60f415380beb05cc2` |
| Check | `infertility-debugger-desktop/test/clean-windows/check.ps1` |

The report as written by the check:

```text
Windows 10.0.26100.0, 2026-12-24T01:50:42
ok   java is not installed
ok   node is not installed
ok   npm is not installed
ok   JAVA_HOME is not set
ok   there is no network connection
ok   desktop shortcut exists
ok   Start Menu shortcut exists
ok   the application opens and its backend is ready
ok   the backend uses the packaged Java
ok   the backend listens only on 127.0.0.1
ok   graph and policy files are identical to the source
ok   the seven vignettes match (answered by the tester)
ok   closing the window ends the application
ok   closing the window ends the backend
ok   the Start Menu shortcut opens the application
ok   a forced end of the application ends the backend
```

- **Version string:** Windows 11 also reports `10.0`. Build 26100 is Windows 11 24H2; this was not a Windows 10 test.
- **Vignettes:** the tester loaded and assessed all seven and compared them with the expected results.
- **Not covered by this report:** whether SmartScreen showed a warning, and Windows 10. The installation without questions or administrator rights was checked separately on the development computer, as a standard user.
