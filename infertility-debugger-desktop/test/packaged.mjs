// Drives the packaged application: npm run test:packaged [-- "path\to\Infertility Debugger.exe"]
// Uses only processes it started itself, and its own temporary user folder.
import { execFileSync, spawn } from 'node:child_process';
import { mkdtempSync, readFileSync } from 'node:fs';
import http from 'node:http';
import net from 'node:net';
import { tmpdir } from 'node:os';
import path from 'node:path';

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
const SUPPORTED = 'Graph-supported provisional candidates';
const CLARIFY = 'Candidates requiring clarification';
const EXPECTED = [
  { [SUPPORTED]: ['Polycystic ovary syndrome (PCOS)'] },
  { [CLARIFY]: ['Functional hypothalamic amenorrhea (FHA)'] },
  { [SUPPORTED]: ['Hyperprolactinemia'] },
  { [SUPPORTED]: ['Diminished ovarian reserve'] },
  { [SUPPORTED]: ['Tubal factor infertility'] },
  {},
  { [SUPPORTED]: ['Endometriosis'] },
];
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));
let failed = false;
function check(name, passed, detail = '') {
  failed ||= !passed;
  console.log(`${passed ? 'ok  ' : 'FAIL'} ${name}${passed ? '' : ` ${JSON.stringify(detail)}`}`);
}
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

async function launch(debugPort) {
  const userData = mkdtempSync(path.join(tmpdir(), 'desktop-user-'));
  const args = [`--user-data-dir=${userData}`, `--remote-debugging-port=${debugPort}`];
  const child = spawn(executable, args, { stdio: 'ignore' });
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
  let id = 0;
  socket.onmessage = ({ data }) => {
    const message = JSON.parse(data);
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
  await run(`
    window.pause = (ms) => new Promise((r) => setTimeout(r, ms));
    window.press = async (label) => {
      const button = [...document.querySelectorAll('button')].find((b) => b.textContent.trim().startsWith(label));
      if (!button) throw new Error('No button ' + label);
      button.click(); await pause(60);
    };
    window.assessed = async () => { for (let i = 0; i < 100 && /in progress/.test(document.body.innerText); i++) await pause(50); await pause(50); };
    window.vignette = async (number) => {
      if (!document.querySelector('app-start-case')) await press('Start or load another case');
      await press('Vignette ' + number);
      if (document.querySelector('.dialog')) await press('Replace the case');
      await press('Assess this case'); await assessed();
    };
    window.groups = (label) => {
      const found = {}; let heading = '';
      for (const e of document.querySelector('section[aria-label="' + label + '"] app-result-part').querySelectorAll('h4,h5')) {
        if (e.closest('details')) continue;
        if (e.closest('.candidate')) found[heading].push(e.textContent.trim());
        else { heading = e.textContent.trim(); found[heading] = []; }
      }
      return found;
    }; 0`);
  return { run, problems, close: () => socket.close() };
}

async function ordinaryUse() {
  // Another program on port 8080 must not matter.
  const blocker = net.createServer().listen(8080, '127.0.0.1');
  blocker.on('error', () => {});
  const started = Date.now();
  const application = await launch(9341);
  const { run, problems, close } = await connect(application);
  console.log(`     ready after ${((Date.now() - started) / 1000).toFixed(1)} s`);
  const java = application.java();
  check(
    'the backend runs on the packaged runtime',
    powershell(`(Get-Process -Id ${java}).Path`) ===
      path.join(path.dirname(executable), 'resources', 'runtime', 'bin', 'java.exe'),
  );

  for (const [index, expected] of EXPECTED.entries()) {
    await run(`vignette(${index + 1})`);
    const female = await run(`groups('Female partner')`);
    const other = await run(`[groups('Male partner'), groups('Couple-level findings')]`);
    const actual = Object.fromEntries(
      [SUPPORTED, CLARIFY].filter((k) => female[k]?.length).map((k) => [k, female[k]]),
    );
    check(`vignette ${index + 1}`, JSON.stringify(actual) === JSON.stringify(expected), actual);
    check(
      `vignette ${index + 1}: partner and couple`,
      !other[0][SUPPORTED]?.length &&
        !other[0][CLARIFY]?.length &&
        JSON.stringify(other[1]['Listed for context, unresolved']) ===
          '["Unexplained infertility"]',
      other,
    );
  }

  check('one private origin', (await run('location.origin')) === 'app://infertility-debugger');
  check('no error or policy violation in the page', problems.length === 0, problems);
  check(
    'no Node.js or Electron in the page',
    await run(
      `['require','process','module','electron','Buffer'].every((n) => typeof window[n] === 'undefined')`,
    ),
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
  await run(`location.href = 'https://example.org/'; pause(500)`);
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
    const page = await connect(application);
    await page.run('vignette(1)');
    page.close();
  }
  const java = await until(() => application.java());
  process.kill(application.child.pid, 'SIGKILL'); // TerminateProcess for Electron's main process only
  const start = Date.now();
  check(name, java && (await until(() => !alive(java), 15_000)));
  console.log(`     backend ended ${Date.now() - start} ms after Electron`);
}

try {
  await Promise.all([
    ordinaryUse(),
    forcedEnd('the backend ends after a forced end of Electron', 9342, true),
    forcedEnd('the backend ends after a forced end during startup', 9343, false),
  ]);
} catch (error) {
  failed = true;
  console.error(error);
}
console.log(failed ? 'PROBLEMS' : 'ALL OK');
process.exit(failed ? 1 : 0);
