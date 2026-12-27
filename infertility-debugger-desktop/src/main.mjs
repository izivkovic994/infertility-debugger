import { readFileSync } from 'node:fs';
import path from 'node:path';

import { app, BrowserWindow, dialog, Menu, protocol, session, shell } from 'electron';

import { createHandler, ORIGIN, SCHEME } from './app-protocol.mjs';
import { startBackend } from './backend.mjs';
import { allowOnlyCases } from './case-download.mjs';
import { changedFiles } from './data-files.mjs';

const resources = process.resourcesPath;
const webRoot = path.join(app.getAppPath(), 'web');
const logFile = path.join(app.getPath('userData'), 'logs', 'backend.log');

let window = null;
let backend = null;
let port = null;
let quitting = false;

protocol.registerSchemesAsPrivileged([
  { scheme: SCHEME, privileges: { standard: true, secure: true, supportFetchAPI: true } },
]);

if (app.requestSingleInstanceLock()) {
  app.on('second-instance', () => {
    if (window?.isMinimized()) window.restore();
    window?.focus();
  });
  app.on('web-contents-created', (_event, contents) => restrict(contents));
  app.on('window-all-closed', () => app.quit());
  app.on('before-quit', stopBackendFirst);
  app.whenReady().then(open);
} else {
  app.quit();
}

async function open() {
  session.defaultSession.setPermissionRequestHandler((_contents, _permission, answer) =>
    answer(false),
  );
  session.defaultSession.setPermissionCheckHandler(() => false);
  session.defaultSession.on('will-download', allowOnlyCases);
  protocol.handle(SCHEME, createHandler({ webRoot, backendPort: () => port }));
  Menu.setApplicationMenu(menu());

  const hashes = JSON.parse(
    readFileSync(path.join(app.getAppPath(), 'data-manifest.json'), 'utf8'),
  );
  const changed = changedFiles(resources, hashes);
  if (changed.length) {
    dialog.showErrorBox(
      'Infertility Debugger cannot start',
      `These data files are missing or were changed:\n\n${changed.join('\n')}\n\nInstall the application again.`,
    );
    app.quit();
    return;
  }

  window = new BrowserWindow({
    width: 1280,
    height: 900,
    minWidth: 420,
    minHeight: 500,
    webPreferences: {
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true,
      webSecurity: true,
      webviewTag: false,
      devTools: !app.isPackaged,
    },
  });
  window.on('closed', () => (window = null));
  await window.loadURL(`${ORIGIN}/starting.html`);
  if (await runBackend()) await window?.loadURL(`${ORIGIN}/`);
}

/** Starts the backend, and starts it again as often as the user asks. False when the user gives up. */
async function runBackend() {
  while (!quitting) {
    backend = startBackend({
      command: path.join(resources, 'runtime', 'bin', 'java.exe'),
      args: ['-jar', 'backend.jar', '--server.port=0', '--app.desktop.managed=true'],
      cwd: path.join(resources, 'backend'),
      logFile,
    });
    try {
      port = await backend.ready;
      backend.exited.then(backendEnded);
      return true;
    } catch (error) {
      await backend.stop();
      if (!(await askToRestart(`${error.message}\n\nDetails are in ${logFile}`))) return false;
    }
  }
  return false;
}

/** The page stays open, so the case is kept while the backend is started again. */
async function backendEnded() {
  port = null;
  if (quitting) return;
  if (await askToRestart('The assessment service stopped. The current case is still open.')) {
    await runBackend();
  }
}

async function askToRestart(detail) {
  if (quitting || !window) return false;
  const { response } = await dialog.showMessageBox(window, {
    type: 'error',
    title: 'Infertility Debugger',
    message: 'The assessment service is not running',
    detail,
    buttons: ['Restart', 'Close'],
    defaultId: 0,
    cancelId: 1,
    noLink: true,
  });
  if (response === 0) return true;
  app.quit();
  return false;
}

function stopBackendFirst(event) {
  if (quitting) return;
  quitting = true;
  if (!backend) return;
  event.preventDefault();
  window?.hide();
  backend.stop().finally(() => app.quit());
}

/** The window shows only the packaged page. Source links open in the normal browser. */
function restrict(contents) {
  contents.setWindowOpenHandler(({ url }) => {
    if (['http:', 'https:'].includes(URL.parse(url)?.protocol)) shell.openExternal(url);
    return { action: 'deny' };
  });
  for (const name of ['will-navigate', 'will-redirect', 'will-attach-webview']) {
    contents.on(name, (event) => event.preventDefault());
  }
}

/** No reload entry, because reloading would remove the case. */
function menu() {
  return Menu.buildFromTemplate([
    { role: 'editMenu' },
    {
      label: 'View',
      submenu: [
        { role: 'zoomIn' },
        { role: 'zoomOut' },
        { role: 'resetZoom' },
        { type: 'separator' },
        { role: 'togglefullscreen' },
      ],
    },
  ]);
}
