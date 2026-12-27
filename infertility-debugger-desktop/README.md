# Windows desktop package

Packages the existing application for Windows: Electron shows the Angular build in its own window and starts and stops the Spring Boot backend on a bundled Java 21 runtime. It contains no clinical logic. Running from source does not need this folder.

Requirements: [specification](../app-specification/specifications/06-quality-and-delivery/windows-desktop-package.md). Design: [packaging proposal](../app-specification/windows-packaging-proposal.md).

## Build the installer

On 64-bit Windows, with the prerequisites of the [root README](../README.md#1-install-the-prerequisites) and `JAVA_HOME` pointing to a full JDK 21:

```powershell
cd infertility-debugger-desktop
npm ci
npm run dist
```

This runs the backend and frontend tests, builds everything from the current source, and prints the installer's path, size and hash. The result is `dist\Infertility-Debugger-Setup-<version>.exe`.

- **Verification:** after the application is assembled and before the installer is created, the packaged graph, policy files and backend are compared with the source. If one is missing or differs, the build stops without an installer.
- **Folders:** everything is made in `build\`, which every build replaces. Only a finished, verified installer is moved to `dist\`. Neither folder is committed.
- **Version:** an installer in `dist\` is never replaced. Raise `version` in `package.json` for a new release, together with the frontend `package.json`, the backend `pom.xml` and the jar name in `scripts/verify-package.mjs`, or move the old file away to build the same version again. Users install a new version over the old one.

### Without repeating the tests

If the tests have already passed for the same source, build the application and pack it with the same configuration. Then move the installer from `build\package\` to `dist\` yourself; do not replace an existing one.

```powershell
npm run build:unpacked
npx electron-builder --win nsis --x64 --publish never --prepackaged build\package\win-unpacked
```

## Test

| Command | Checks |
|---|---|
| `npm test` | Private address, content policy, forwarding, backend control and package verification |
| `npm run build:unpacked` | Builds only the application, from the current source, without an installer and without running other tests. `dist\` stays unchanged |
| `npm run test:packaged` | The built application, used through its forms: seven vignettes entered and loaded, three results entered, corrected and removed, a case saved and opened again, isolation, normal and forced end. Needs `npm run dist` or `npm run build:unpacked` first |

The journeys are in `test\acceptance\`. The expected results come from the approved specifications; do not adapt them to the output. To run only some, name them: `$env:JOURNEY = "Scenario"`.

### Clean Windows, without developer tools or network

Automated tests on a development computer do not replace this test. Version 0.1.0 passed it on Windows 11 24H2; see the [report](../app-specification/windows-packaging-proposal.md#10-clean-windows-test). Repeat it for a new version.

Version 2.0.0 passed a fresh installation on a clean Windows 11 Pro virtual machine and a direct upgrade from version 0.1.0. The installed application started, and its function checks passed. The [release notes](../RELEASE-NOTES-2.0.0.md#installation-tests) list the results. These tests cover installation and operation, not clinical correctness. Version 2.1.0 passed a manual test of its installer; the test on a clean Windows was not repeated.

1. Run `npm run dist`, then:

   ```powershell
   powershell -ExecutionPolicy Bypass -File test\clean-windows\prepare.ps1
   ```

2. **Windows Sandbox** (Windows Pro or Enterprise): if it is not switched on, run this in PowerShell as administrator and restart the computer:

   ```powershell
   Enable-WindowsOptionalFeature -Online -FeatureName Containers-DisposableClientVM -All
   ```

   Then double-click `dist\clean-test.wsb`. The sandbox starts without a network and opens `C:\Test`.

   **Or a new virtual machine:** copy the folder `dist\clean-test` into it and disconnect its network.
3. Double-click the installer. Note any Windows warning. The application must open by itself, without questions or an administrator prompt.
4. Double-click `check.cmd` and follow it. It asks you to assess the seven vignettes.
5. The result is `dist\clean-test-results\clean-test.txt`, or `clean-test.txt` on the desktop of a virtual machine. Every line must say `ok`.

## How it works

- **Address:** the page is served at `app://infertility-debugger`. Electron's main process answers its requests from the packaged files and passes only `POST /api/assessments/evaluate` to the backend. Page and API share one origin, so no CORS exception is needed, and the backend's own rule is unchanged.
- **Port:** the backend chooses a free port on `127.0.0.1` and reports it on its standard output. Electron then waits for the health address.
- **End of the backend:** Electron holds the backend's standard input open. When that pipe closes, the backend shuts down. Electron closes it on a normal exit, and Windows closes it when Electron crashes or is ended. The backend watches the pipe only with `--app.desktop.managed=true`, which only this package passes. No process is searched for or ended by name.
- **Data files:** at startup, the packaged graph and policies are compared with hashes recorded in the build. A missing or changed file stops the start with a message.
- **Saving a case:** the only permitted download is a case file from the page itself, started by the doctor. Electron asks with the save dialog of Windows. All other downloads are blocked.
- **Log:** `%APPDATA%\Infertility Debugger\logs\backend.log`. It contains no submitted values, is replaced at each start, and is removed on uninstall.

## Limitations

- **Unsigned:** the installer is for prototypes and controlled evaluation, not for unrestricted public distribution. Windows SmartScreen may warn about an unknown publisher, and some computers or company policies block it.
- **Hung backend:** if Electron crashes while the Java process itself is frozen, that process can remain. A normal exit ends it after 12 seconds.
- **Installation path:** the application does not start if the path contains characters outside the computer's Windows character set, for example a Cyrillic user name on a Western European Windows. Spaces and accented letters of that set work.
- **Windows only**, 64-bit, without automatic updates. Tested on Windows 11, not on Windows 10.
- **Build tools:** `npm audit` reports known problems in packages used by electron-builder. They run only during the build and are not in the installer.
