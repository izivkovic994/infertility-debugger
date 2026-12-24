import { spawn } from 'node:child_process';
import { createWriteStream, mkdirSync } from 'node:fs';
import http from 'node:http';
import path from 'node:path';

const PORT_LINE = /^INFERTILITY_DEBUGGER_PORT=(\d+)$/;
const READY_TIMEOUT = 60_000;
const STOP_TIMEOUT = 12_000;

/** Only what Windows and Java need, so that settings of the computer cannot change the backend. */
export function backendEnvironment(environment) {
  const names = ['SYSTEMROOT', 'WINDIR', 'TEMP', 'TMP'];
  return Object.fromEntries(
    Object.entries(environment).filter(([name]) => names.includes(name.toUpperCase())),
  );
}

/**
 * Starts the backend as a child process and holds its standard input open. The backend ends when that
 * pipe closes: on purpose in `stop`, or by the operating system when this process ends unexpectedly.
 */
export function startBackend({ command, args, cwd, logFile }) {
  mkdirSync(path.dirname(logFile), { recursive: true });
  const log = createWriteStream(logFile);
  const child = spawn(command, args, {
    cwd,
    env: backendEnvironment(process.env),
    stdio: ['pipe', 'pipe', 'pipe'],
    windowsHide: true,
  });
  child.stdin.on('error', () => {});
  child.stderr.pipe(log, { end: false });

  let running = true;
  const exited = new Promise((resolve) => {
    const end = () => {
      running = false;
      log.end();
      resolve();
    };
    child.once('error', (error) => {
      log.write(`${error.message}\n`);
      end();
    });
    child.once('close', end);
  });

  const reportedPort = new Promise((resolve) => {
    let line = '';
    child.stdout.setEncoding('utf8');
    child.stdout.on('data', (text) => {
      log.write(text);
      const lines = (line + text).split(/\r?\n/);
      line = lines.pop();
      const port = lines.map((item) => PORT_LINE.exec(item)?.[1]).find(Boolean);
      if (port) resolve(Number(port));
    });
  });

  async function waitUntilReady() {
    const deadline = Date.now() + READY_TIMEOUT;
    const port = await Promise.race([reportedPort, exited, delay(READY_TIMEOUT)]);
    while (port && running && Date.now() < deadline) {
      if (await isHealthy(port)) return port;
      await delay(150);
    }
    throw new Error(running ? 'The backend did not become ready in time.' : 'The backend stopped.');
  }

  return {
    pid: child.pid,
    exited,
    ready: waitUntilReady(),
    async stop() {
      if (!running) return;
      child.stdin.end();
      await Promise.race([exited, delay(STOP_TIMEOUT)]);
      if (running) child.kill();
      await exited;
    },
  };
}

/** True only for the health answer the backend gives after the graph and policies were accepted. */
function isHealthy(port) {
  return new Promise((resolve) => {
    http
      .get({ host: '127.0.0.1', port, path: '/actuator/health', timeout: 2000 }, (response) => {
        let body = '';
        response.setEncoding('utf8');
        response.on('data', (text) => (body += text));
        response.on('end', () => resolve(response.statusCode === 200 && /"UP"/.test(body)));
      })
      .on('timeout', function () {
        this.destroy();
      })
      .on('error', () => resolve(false));
  });
}

const delay = (milliseconds) => new Promise((resolve) => setTimeout(resolve, milliseconds).unref());
