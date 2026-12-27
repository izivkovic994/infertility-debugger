# Windows Desktop Package

**Status: Approved** (Project Owner, 2026-12-24). Implemented and verified on 2026-12-24 (TASK-039, Complete).

This specification defines what the Windows desktop package must do. The design and its reasons are in the [Windows packaging proposal](../../windows-packaging-proposal.md). Clinical behavior, the graph, the API contract and the interface are defined elsewhere and are unchanged here.

## 1. Purpose and boundary

A non-technical Windows user installs and starts the application without developer tools. Electron provides only the window, the start and stop of the backend, and the Windows distribution. The package is a build result and never a source of truth.

## 2. Requirements

| ID | Requirement |
|---|---|
| WDP-001 | One standalone NSIS installer shall install the application with one click, for the current user, without administrator rights or questions. |
| WDP-002 | The installer shall create a desktop and a Start Menu shortcut, and shall register an uninstaller. |
| WDP-003 | The package shall contain its own Java 21 runtime. It shall need no installed Java, Node.js or network connection. |
| WDP-004 | The application shall start the backend itself and open the interface only when the backend reports that it is ready. |
| WDP-005 | Closing the application shall stop its backend gracefully. If Electron ends unexpectedly, the backend shall end as well. |
| WDP-006 | The backend shall end with its parent only when it is started in managed desktop mode. No other Java process shall be affected. |
| WDP-007 | The interface shall be served from the fixed private origin `app://infertility-debugger`. Only the assessment operation of the API contract shall be passed to the backend. |
| WDP-008 | The backend shall listen only on the loopback address. Its CORS rule shall stay unchanged, with one exact origin and no wildcard. |
| WDP-009 | The page shall have no access to Node.js or Electron, shall run isolated and sandboxed under a restrictive Content Security Policy, and shall not load remote content, navigate away or open windows. Source links may open in the normal browser, for `http` and `https` only. |
| WDP-010 | The graph, its schema, the source registry and the policy files shall be packaged as separate files that are byte-for-byte identical to the repository files. The build shall fail otherwise. |
| WDP-011 | The application shall not start an assessment session when a packaged data file is missing or changed. It shall show a clear message. |
| WDP-012 | Only one instance shall run at a time. A port used by another program shall not prevent the start. |
| WDP-013 | If the backend ends while the application is open, the application shall offer to restart it and shall keep the case. |
| WDP-014 | Starting from source and the normal frontend and backend builds shall not depend on the desktop package. |
| WDP-015 | The package shall contain no source PDF, patient data, secret or developer path. Logs shall contain no submitted clinical value. |
| WDP-016 | Automatic updates are not included. The unsigned installer is for prototype and controlled evaluation use and shall not be described as ready for public distribution. |
| WDP-017 | The only permitted download shall be a case that the doctor saves, with the save dialog of Windows. Every other download shall stay blocked (added on 2026-12-27, [CFC-057](../04-frontend/case-files-and-cards-amendment.md)). |

## 3. Acceptance criteria

The criteria are in Section 9 of the [proposal](../../windows-packaging-proposal.md). Their results are recorded under TASK-039 in [tasks.md](../../tasks.md).
