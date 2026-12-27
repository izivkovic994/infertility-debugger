// Drives the packaged application: npm run test:packaged [-- "path\to\Infertility Debugger.exe"]
// The journeys through the forms are in acceptance\. JOURNEY="Scenario" runs only those named so.
// Uses only processes it started itself, and its own temporary user folder.
import { execFileSync, spawn } from 'node:child_process';
import { existsSync, mkdtempSync, readFileSync, writeFileSync } from 'node:fs';
import http from 'node:http';
import net from 'node:net';
import { tmpdir } from 'node:os';
import path from 'node:path';

import { verifyPackage } from '../scripts/verify-package.mjs';
import { journeys } from './acceptance/journeys.mjs';
import { openPage } from './acceptance/page.mjs';

const executable = path.resolve(
  process.argv[2] ??
    path.join(
      import.meta.dirname,
      '..',
      'build',
      'package',
      'win-unpacked',
      'Infertility Debugger.exe',
    ),
);
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));
let failures = 0;
let checks = 0;
/** Prints a failure with its details. Checks of the running program are printed in any case. */
function verify(name, passed, detail = '', quiet = false) {
  checks++;
  if (!passed) failures++;
  if (!passed || !quiet)
    console.log(
      `${passed ? 'ok  ' : 'FAIL'} ${name}${passed ? '' : `\n       ${JSON.stringify(detail)}`}`,
    );
}
const check = (name, passed, detail) => verify(name, passed, detail);
const checkQuietly = Object.assign((name, passed, detail) => verify(name, passed, detail, true), {
  failures: () => failures,
});
const powershell = (script) =>
  execFileSync('powershell', ['-NoProfile', '-Command', script], { encoding: 'utf8' }).trim();
const alive = (pid) => {
  try {
    process.kill(pid, 0);
    return true;
  } catch {
    return false;
  }
};
async function until(condition, limit = 20_000) {
  for (const end = Date.now() + limit; Date.now() < end; await sleep(100)) {
    const value = await condition();
    if (value) return value;
  }
  return false;
}

/** Ended after a failure, so that no window stays open. The backend ends with its window. */
const started = [];

async function launch(debugPort) {
  const userData = mkdtempSync(path.join(tmpdir(), 'desktop-user-'));
  const args = [`--user-data-dir=${userData}`, `--remote-debugging-port=${debugPort}`];
  const child = spawn(executable, args, { stdio: 'ignore' });
  started.push(child);
  const java = () =>
    Number(
      powershell(
        `(Get-CimInstance Win32_Process -Filter "ParentProcessId=${child.pid} AND Name='java.exe'").ProcessId`,
      ),
    );
  return { child, java, args, debugPort, log: path.join(userData, 'logs', 'backend.log') };
}

async function connect({ debugPort }) {
  const target = await until(async () => {
    const pages = await fetch(`http://127.0.0.1:${debugPort}/json`)
      .then((r) => r.json())
      .catch(() => []);
    return pages.find((page) => page.type === 'page' && page.url === 'app://infertility-debugger/');
  }, 40_000);
  if (!target) throw new Error('The application page did not open.');
  const socket = new WebSocket(target.webSocketDebuggerUrl);
  await new Promise((resolve) => (socket.onopen = resolve));
  const answers = new Map();
  const problems = [];
  const listeners = [];
  let id = 0;
  socket.onmessage = ({ data }) => {
    const message = JSON.parse(data);
    for (const [method, use] of listeners) if (message.method === method) use(message.params);
    if (message.id) answers.get(message.id)(message);
    else if (
      message.method === 'Runtime.exceptionThrown' ||
      message.params?.entry?.level === 'error'
    )
      problems.push(JSON.stringify(message.params).slice(0, 300));
  };
  const send = (method, params = {}) =>
    new Promise((resolve) => {
      answers.set(++id, resolve);
      socket.send(JSON.stringify({ id, method, params }));
    });
  await send('Runtime.enable');
  await send('Log.enable');
  const run = async (expression, options = {}) => {
    const { result } = await send('Runtime.evaluate', {
      expression,
      awaitPromise: true,
      returnByValue: true,
      ...options,
    });
    if (result.exceptionDetails)
      throw new Error(
        `${expression.slice(0, 100)}: ${JSON.stringify(result.exceptionDetails.exception?.description)}`,
      );
    return result.result.value;
  };
  await until(() => run(`!!document.querySelector('app-start-case button')`));
  const page = await openPage({
    send,
    run,
    listen: (method, use) => listeners.push([method, use]),
  });
  return { run, send, page, problems, close: () => socket.close() };
}

/** The graph, the policies and the backend in the package are those of the repository. */
function approvedFiles() {
  try {
    const hashes = verifyPackage(path.join(path.dirname(executable), 'resources'));
    check(`the package contains the ${Object.keys(hashes).length} approved data files`, true);
  } catch (error) {
    check('the package contains the approved data files', false, error.message);
  }
}

const selected = (name) => !process.env.JOURNEY || name.includes(process.env.JOURNEY);

/** What the window of Windows for saving a file is called, or nothing if there is none. */
const saveDialog = (pid, steps = '$dialog.Current.Name') =>
  powershell(`
    Add-Type -AssemblyName UIAutomationClient, UIAutomationTypes
    $A = [System.Windows.Automation.AutomationElement]
    $by = { param($p, $v) New-Object System.Windows.Automation.PropertyCondition($p, $v) }
    $window = $A::RootElement.FindFirst('Children', (& $by $A::ProcessIdProperty ${pid}))
    if ($window) { $dialog = $window.FindFirst('Descendants', (& $by $A::ClassNameProperty '#32770')) }
    if ($dialog) { ${steps} }`);

/** A case is saved with the dialog of Windows and opened again. No other download works (CFC-057). */
async function savedCase({ run, send, page, application }) {
  const folder = mkdtempSync(path.join(tmpdir(), 'desktop-case-'));
  const { pid } = application.child;
  const target = path.join(folder, 'Saved.case.json');
  const choose = async (file) => {
    if (!(await run(`!!document.querySelector('app-start-case')`)))
      await page.press('Start or load another case');
    const { result } = await send('Runtime.evaluate', {
      expression: `document.querySelector('input[type=file]')`,
    });
    const { objectId } = result.result;
    await send('DOM.setFileInputFiles', { files: [file], objectId });
  };

  await page.start('Vignette 4');
  const cards = () =>
    run(`[...document.querySelectorAll('article')].map((e) => acceptance.clean(e.textContent))`);
  const before = await cards();
  await page.press('Save case');
  await page.press('Save as file');
  const title = await until(() => saveDialog(pid));
  check('saving a case opens the dialog of Windows', title === 'Save case', title);
  saveDialog(
    pid,
    `$find = { param($class, $id) $dialog.FindFirst('Descendants', (New-Object System.Windows.Automation.AndCondition((& $by $A::ClassNameProperty $class), (& $by $A::AutomationIdProperty $id)))) }
     Add-Type -Namespace Test -Name User -MemberDefinition '[DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern IntPtr SendMessage(IntPtr window, int message, IntPtr w, string text); [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr window, int message, IntPtr w, IntPtr l);'
     $name = [IntPtr](& $find 'Edit' '1001').Current.NativeWindowHandle
     $save = [IntPtr](& $find 'Button' '1').Current.NativeWindowHandle
     [void][Test.User]::SendMessage($name, 0x000C, [IntPtr]::Zero, '${target}')
     [void][Test.User]::PostMessage($save, 0x00F5, [IntPtr]::Zero, [IntPtr]::Zero)`,
  );
  check('the case is written where the doctor chose', await until(() => existsSync(target)));
  await sleep(500);
  const file = JSON.parse(readFileSync(target, 'utf8'));
  const source = path.join(
    import.meta.dirname,
    '../../infertility-debugger-frontend/src/app/model/vignettes/vignette-4.json',
  );
  check(
    'the file holds the unchanged case',
    JSON.stringify(file) === JSON.stringify(JSON.parse(readFileSync(source, 'utf8'))),
    file,
  );

  await page.start('Start an empty case');
  await choose(target);
  await page.wait(`document.querySelectorAll('article').length === ${before.length}`);
  check('the saved case opens with the same records', `${await cards()}` === `${before}`);

  const wrong = path.join(folder, 'Wrong.case.json');
  writeFileSync(wrong, JSON.stringify({ ...file, formatVersion: 2 }));
  await choose(wrong);
  await page.wait(`!!document.querySelector('app-start-case .failure')`);
  check(
    'a file of another version is refused with the reason',
    await run(
      `/format version "2"/.test(document.querySelector('app-start-case .failure').textContent)`,
    ),
  );
  await page.press('Back to the current case');
  check('the current case is unchanged after it', `${await cards()}` === `${before}`);

  for (const [what, name, userGesture] of [
    ['another file', 'other.exe', true],
    ['a case without an action of the doctor', 'silent.case.json', false],
  ]) {
    await sleep(6000);
    await run(
      `(() => { const a = document.createElement('a'); a.href = URL.createObjectURL(new Blob(['{}'], { type: 'application/json' })); a.download = '${name}'; a.click(); })()`,
      { userGesture },
    );
    await sleep(1500);
    check(`no download of ${what}`, saveDialog(pid) === '');
  }
}

async function ordinaryUse() {
  // Another program on port 8080 must not matter.
  const blocker = net.createServer().listen(8080, '127.0.0.1');
  blocker.on('error', () => {});
  const start = Date.now();
  const application = await launch(9341);
  const { run, send, page, problems, close } = await connect(application);
  console.log(`     ready after ${((Date.now() - start) / 1000).toFixed(1)} s`);
  const java = application.java();
  check(
    'the backend runs on the packaged runtime',
    powershell(`(Get-Process -Id ${java}).Path`) ===
      path.join(path.dirname(executable), 'resources', 'runtime', 'bin', 'java.exe'),
  );

  const listeners = powershell(
    `(Get-NetTCPConnection -OwningProcess ${java} -State Listen | ForEach-Object { "$($_.LocalAddress):$($_.LocalPort)" }) -join ','`,
  );
  check(
    'the backend listens only on the loopback address',
    /^127\.0\.0\.1:\d+$/.test(listeners),
    listeners,
  );
  const port = Number(listeners.split(':')[1]);
  await journeys({
    page,
    check: checkQuietly,
    port,
    resources: path.join(path.dirname(executable), 'resources'),
    only: selected,
  })();

  if (selected('Save and open a case')) await savedCase({ run, send, page, application });

  check('one private origin', (await run('location.origin')) === 'app://infertility-debugger');
  check('no error or policy violation in the page', problems.length === 0, problems);
  check(
    'no Node.js or Electron in the page',
    await run(
      `['require','process','module','electron','Buffer'].every((n) => typeof window[n] === 'undefined')`,
    ),
  );
  const answer = (origin) =>
    new Promise((resolve) => {
      const request = http.request(
        {
          host: '127.0.0.1',
          port,
          path: '/api/assessments/evaluate',
          method: 'POST',
          headers: { 'Content-Type': 'application/json', Origin: origin },
        },
        (r) => resolve(r.statusCode),
      );
      request.end('{}');
    });
  check(
    'the backend still refuses other origins',
    (await answer('app://infertility-debugger')) === 403 &&
      (await answer('https://example.org')) === 403,
  );
  check(
    'the page cannot call the backend or the web directly',
    await run(
      `Promise.all(['http://127.0.0.1:${port}/actuator/health','https://example.org/'].map((u) => fetch(u).then(() => false, () => true))).then((r) => r.every(Boolean))`,
    ),
  );
  check(
    'the page cannot run text as code',
    await run(
      `(() => { try { new Function('return 1')(); return false; } catch { return true; } })()`,
      { allowUnsafeEvalBlockedByCSP: false },
    ),
  );
  check('no new window opens', await run(`window.open('about:blank') === null`));
  await run(`location.href = 'https://example.org/'`);
  await sleep(500);
  check(
    'the page cannot navigate away',
    (await run('location.href')) === 'app://infertility-debugger/',
  );

  const second = spawn(executable, application.args.slice(0, 1), { stdio: 'ignore' });
  check(
    'a second start opens no second instance',
    await until(() => second.exitCode !== null, 10_000),
  );
  check('the first instance keeps its backend', alive(java) && application.java() === java);

  close();
  powershell(`[void](Get-Process -Id ${application.child.pid}).CloseMainWindow()`);
  check(
    'closing the window ends the application',
    await until(() => application.child.exitCode !== null),
  );
  check('closing the window ends the backend', await until(() => !alive(java), 2000));
  check(
    'the backend shut down gracefully',
    /Graceful shutdown complete/.test(readFileSync(application.log, 'utf8')),
  );
  blocker.close();
}

async function forcedEnd(name, debugPort, ready) {
  const application = await launch(debugPort);
  if (ready) {
    const opened = await connect(application);
    await opened.page.start('Vignette 1');
    await opened.page.assess();
    opened.close();
  }
  const java = await until(() => application.java());
  process.kill(application.child.pid, 'SIGKILL'); // TerminateProcess for Electron's main process only
  const start = Date.now();
  check(name, java && (await until(() => !alive(java), 15_000)));
  console.log(`     backend ended ${Date.now() - start} ms after Electron`);
}

try {
  approvedFiles();
  await Promise.all([
    ordinaryUse(),
    forcedEnd('the backend ends after a forced end of Electron', 9342, true),
    forcedEnd('the backend ends after a forced end during startup', 9343, false),
  ]);
} catch (error) {
  failures++;
  console.error(error);
  for (const child of started) if (child.exitCode === null) child.kill();
}
console.log(`${checks} checks, ${failures} failed`);
console.log(failures ? 'PROBLEMS' : 'ALL OK');
process.exit(failures ? 1 : 0);
