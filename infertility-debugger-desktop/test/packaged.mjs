// Drives the packaged application: npm run test:packaged [-- "path\to\Infertility Debugger.exe"]
// The journeys through the forms are in acceptance\. JOURNEY="Scenario" runs only those named so.
// Uses only processes it started itself, and its own temporary user folder.
import { execFileSync, spawn } from 'node:child_process';
import { mkdtempSync, readFileSync } from 'node:fs';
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
  return { run, page, problems, close: () => socket.close() };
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

async function ordinaryUse() {
  // Another program on port 8080 must not matter.
  const blocker = net.createServer().listen(8080, '127.0.0.1');
  blocker.on('error', () => {});
  const start = Date.now();
  const application = await launch(9341);
  const { run, page, problems, close } = await connect(application);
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
    only: (name) => !process.env.JOURNEY || name.includes(process.env.JOURNEY),
  })();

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
