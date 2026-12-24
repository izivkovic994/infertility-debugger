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

This runs the backend and frontend tests, builds everything from the current source, compares the packaged graph and policy files with the repository, and prints the installer's path, size and hash. The result is `dist\Infertility-Debugger-Setup-<version>.exe`. `build\` and `dist\` are replaced by every build and are not committed.

Raise `version` in `package.json` for a new release. Users install it over the old version.

## Test

| Command | Checks |
|---|---|
| `npm test` | Private address, content policy, forwarding and backend control |
| `npm run test:packaged` | The built application: seven vignettes, isolation, normal and forced end. Needs `npm run dist` first |

### Clean Windows, without developer tools or network

Automated tests on a development computer do not replace this test.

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
- **Log:** `%APPDATA%\Infertility Debugger\logs\backend.log`. It contains no submitted values, is replaced at each start, and is removed on uninstall.

## Limitations

- **Unsigned:** the installer is for prototypes and controlled evaluation, not for unrestricted public distribution. Windows SmartScreen may warn about an unknown publisher, and some computers or company policies block it.
- **Hung backend:** if Electron crashes while the Java process itself is frozen, that process can remain. A normal exit ends it after 12 seconds.
- **Installation path:** the application does not start if the path contains characters outside the computer's Windows character set, for example a Cyrillic user name on a Western European Windows. Spaces and accented letters of that set work.
- **Windows only**, 64-bit, without automatic updates.
- **Build tools:** `npm audit` reports known problems in packages used by electron-builder. They run only during the build and are not in the installer.
