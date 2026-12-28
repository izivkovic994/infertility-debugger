// Starts the backend and the frontend from source with one command: node start.mjs
// Uses only Node.js itself. Ctrl+C stops both parts.
import { spawn, spawnSync } from 'node:child_process';
import { existsSync, readFileSync } from 'node:fs';
import http from 'node:http';
import net from 'node:net';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = path.dirname(fileURLToPath(import.meta.url));
const BACKEND = path.join(ROOT, 'infertility-debugger-backend');
const FRONTEND = path.join(ROOT, 'infertility-debugger-frontend');
const HEALTH = 'http://127.0.0.1:8080/actuator/health';
const PAGE = 'http://localhost:4200';
const WINDOWS = process.platform === 'win32';
const READY_TIMEOUT = 180_000;
const STOP_TIMEOUT = 12_000;

/** Loaded into the Angular server, which by itself would not notice that this script has ended. */
const END_WITH_SCRIPT = "process.on('disconnect',()=>process.exit(0));process.channel?.unref();";

const running = new Set();
let stopping = false;

class StartError extends Error {}

const say = (text) => console.log(`\n[start] ${text}`);
const delay = (milliseconds) => new Promise((resolve) => setTimeout(resolve, milliseconds));

function checkNode() {
  const [major, minor, patch] = process.versions.node.split('.').map(Number);
  const accepted =
    major >= 26 ||
    (major === 24 && minor >= 15) ||
    (major === 22 && (minor > 22 || (minor === 22 && patch >= 3)));
  if (!accepted) {
    throw new StartError(
      `Node.js ${process.versions.node} is not supported. Install version 24.15 or later in the 24 line.`,
    );
  }
}

/** The Maven Wrapper uses JAVA_HOME first and the PATH second; this looks in the same order. */
function findJava() {
  const home = process.env.JAVA_HOME;
  const tool = (name) => (home ? path.join(home, 'bin', name) : name);
  const result = spawnSync(tool('javac'), ['-version'], { encoding: 'utf8', windowsHide: true });
  const version = /javac (\d+)/.exec(`${result.stdout}${result.stderr}`)?.[1];
  const place = home ? `JAVA_HOME (${home})` : 'the PATH';
  if (result.status !== 0 || !version) {
    throw new StartError(
      `No Java development kit was found in ${place}. Install JDK 21, set JAVA_HOME to it and open a new terminal.`,
    );
  }
  if (Number(version) < 21) {
    throw new StartError(
      `JDK ${version} was found in ${place}, but JDK 21 is needed. Set JAVA_HOME to a JDK 21 and open a new terminal.`,
    );
  }
  return tool('java');
}

async function checkPort(port) {
  const answers = await Promise.all(['127.0.0.1', '::1'].map((host) => accepts(host, port)));
  if (answers.includes(true)) {
    throw new StartError(
      `Port ${port} is already in use, perhaps by an earlier start of this application. Stop that program and try again. Another port is not possible.`,
    );
  }
}

function accepts(host, port) {
  return new Promise((resolve) => {
    const socket = net.connect({ host, port, timeout: 2000 });
    const answer = (value) => {
      socket.destroy();
      resolve(value);
    };
    socket.once('connect', () => answer(true));
    socket.once('timeout', () => answer(false));
    socket.once('error', () => answer(false));
  });
}

/** True when every required package is installed in the version of package-lock.json. */
function packagesAreInstalled() {
  const read = (file) => JSON.parse(readFileSync(path.join(FRONTEND, file), 'utf8')).packages;
  try {
    const installed = read('node_modules/.package-lock.json');
    return Object.entries(read('package-lock.json')).every(
      ([name, wanted]) =>
        name === '' ||
        (installed[name] ? installed[name].version === wanted.version : wanted.optional === true),
    );
  } catch {
    return false;
  }
}

/** Starts a program that belongs to this script, and remembers it until it ends. */
function launch(name, command, args, options) {
  const child = spawn(command, args, options);
  const part = { name, child };
  part.exited = new Promise((resolve) => {
    child.once('error', (error) => {
      running.delete(part);
      resolve(error.message);
    });
    child.once('exit', (code, signal) => {
      running.delete(part);
      resolve(code ?? signal);
    });
  });
  running.add(part);
  return part;
}

/** Runs one preparation step to its end. On Windows, npm and the Maven Wrapper are batch files. */
async function prepare(name, cwd, unix, windows) {
  const [command, ...args] = WINDOWS
    ? [process.env.ComSpec ?? 'cmd.exe', '/d', '/c', ...windows]
    : unix;
  const result = await launch(name, command, args, { cwd, stdio: ['ignore', 'inherit', 'inherit'] })
    .exited;
  if (stopping) return;
  if (result !== 0) {
    throw new StartError(`${name} failed (${result}). The messages above show the reason.`);
  }
}

/**
 * Starts a server that ends together with this script. The system closes the connection between them
 * when this script ends for any reason: for the backend its standard input, for the frontend the message
 * channel of Node.js.
 */
function serve(name, command, args, cwd, connection) {
  const part = launch(name, command, args, {
    cwd,
    stdio: connection,
    env: { ...process.env, NG_CLI_ANALYTICS: 'false' },
  });
  part.child.stdin?.on('error', () => {});
  part.exited.then((result) => {
    if (!stopping) {
      stop(`The ${name} stopped unexpectedly (${result}). The messages above show the reason.`, 1);
    }
  });
}

async function waitFor(name, url) {
  const deadline = Date.now() + READY_TIMEOUT;
  while (!stopping) {
    if (await isReady(url)) return;
    if (Date.now() > deadline) throw new StartError(`The ${name} did not become ready in time.`);
    await delay(300);
  }
}

function isReady(url) {
  return new Promise((resolve) => {
    const request = http.get(url, { timeout: 5000 }, (response) => {
      response.resume();
      resolve(response.statusCode === 200);
    });
    request.once('timeout', () => request.destroy());
    request.once('error', () => resolve(false));
  });
}

/** Ends only the programs this script started. */
async function stop(message, exitCode) {
  if (stopping) return;
  stopping = true;
  say(message);
  const parts = [...running];
  for (const { child } of parts) {
    if (child.stdin) child.stdin.end();
    else if (child.connected) child.disconnect();
    else kill(child);
  }
  await Promise.race([Promise.all(parts.map((part) => part.exited)), delay(STOP_TIMEOUT)]);
  for (const { child } of running) kill(child);
  process.exit(exitCode);
}

function kill(child) {
  if (!child.pid) return;
  // Windows does not end the programs that a batch file started, so they are named with /T.
  if (WINDOWS) spawnSync('taskkill', ['/PID', String(child.pid), '/T', '/F'], { stdio: 'ignore' });
  else child.kill();
}

function jarFile() {
  const pom = readFileSync(path.join(BACKEND, 'pom.xml'), 'utf8').replace(
    /<parent>.*?<\/parent>/s,
    '',
  );
  const version = /<version>([^<]+)<\/version>/.exec(pom)?.[1];
  const file = path.join('target', `infertility-debugger-backend-${version}.jar`);
  if (!existsSync(path.join(BACKEND, file)))
    throw new StartError(`The build did not create ${file}.`);
  return file;
}

async function main() {
  checkNode();
  const java = findJava();
  await checkPort(8080);
  await checkPort(4200);

  if (!packagesAreInstalled()) {
    say('Installing the frontend packages. This is needed only the first time and after a change.');
    await prepare('Installing the frontend packages', FRONTEND, ['npm', 'ci'], ['npm', 'ci']);
    if (stopping) return;
  }

  say('Building the backend. The first time, this downloads Maven and the libraries.');
  const goals = ['-B', '-ntp', '-DskipTests', 'package'];
  await prepare(
    'Building the backend',
    BACKEND,
    ['sh', 'mvnw', ...goals],
    ['.\\mvnw.cmd', ...goals],
  );
  if (stopping) return;

  say('Starting the backend.');
  serve('backend', java, ['-jar', jarFile(), '--app.desktop.managed=true'], BACKEND, [
    'pipe',
    'inherit',
    'inherit',
  ]);
  await waitFor('backend', HEALTH);
  if (stopping) return;

  say('Starting the frontend.');
  const endWithScript = `data:text/javascript,${encodeURIComponent(END_WITH_SCRIPT)}`;
  const angular = path.join('node_modules', '@angular', 'cli', 'bin', 'ng.js');
  serve('frontend', process.execPath, ['--import', endWithScript, angular, 'serve'], FRONTEND, [
    'ignore',
    'inherit',
    'inherit',
    'ipc',
  ]);
  await waitFor('frontend', PAGE);
  if (stopping) return;

  say(
    `Infertility Debugger is ready. Open ${PAGE} in a browser.\n[start] Press Ctrl+C here to stop it.`,
  );
}

for (const signal of ['SIGINT', 'SIGTERM', 'SIGHUP']) {
  process.on(signal, () => stop('Stopping the application.', 0));
}

main().catch((error) => stop(error instanceof StartError ? error.message : String(error.stack), 1));
