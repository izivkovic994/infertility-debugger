// Builds the Windows installer from the current source: npm run dist
// With --unpacked, builds only the application that the packaged test drives: npm run build:unpacked
import { spawn } from 'node:child_process';
import {
  copyFileSync,
  cpSync,
  existsSync,
  mkdirSync,
  readFileSync,
  renameSync,
  rmSync,
  statSync,
  writeFileSync,
} from 'node:fs';
import path from 'node:path';

import { DATA_FILES, sha256 } from '../src/data-files.mjs';
import { JAR, MANIFEST, verifyPackage } from './verify-package.mjs';

const desktop = path.resolve(import.meta.dirname, '..');
const repository = path.dirname(desktop);
const backend = path.join(repository, 'infertility-debugger-backend');
const frontend = path.join(repository, 'infertility-debugger-frontend');
const build = path.join(desktop, 'build');
const resources = path.join(build, 'resources');
const JAVA_MODULES = 'java.se,jdk.crypto.ec,jdk.management,jdk.unsupported';

const unpacked = process.argv.includes('--unpacked');

if (process.platform !== 'win32') throw new Error('The Windows installer is built on Windows.');
const jdk = findJdk();

// Everything is made in build\package. Only a finished and verified installer reaches dist, and no
// installer there is ever replaced, so a failed build cannot be mistaken for a successful one.
const output = path.join(build, 'package');
const { version } = JSON.parse(readFileSync(path.join(desktop, 'package.json'), 'utf8'));
const installer = path.join(desktop, 'dist', `Infertility-Debugger-Setup-${version}.exe`);
if (!unpacked && existsSync(installer))
  throw new Error(
    `${installer} already exists. Raise the version in package.json, or move that file.`,
  );

rmSync(build, { recursive: true, force: true });
mkdirSync(path.join(resources, 'backend'), { recursive: true });
mkdirSync(path.join(build, 'app'), { recursive: true });

await Promise.all([
  unpacked
    ? run('.\\mvnw.cmd', ['-q', 'package', '-DskipTests'], backend, 'backend jar')
    : run('.\\mvnw.cmd', ['-q', 'package'], backend, 'backend tests and jar'),
  buildFrontend(),
  run(
    `"${path.join(jdk, 'bin', 'jlink.exe')}"`,
    [
      '--add-modules',
      JAVA_MODULES,
      '--strip-debug',
      '--no-header-files',
      '--no-man-pages',
      '--compress',
      'zip-6',
      '--output',
      `"${path.join(resources, 'runtime')}"`,
    ],
    desktop,
    'Java runtime',
  ),
]);

copyFileSync(JAR, path.join(resources, 'backend', 'backend.jar'));
for (const name of DATA_FILES) {
  mkdirSync(path.dirname(path.join(resources, name)), { recursive: true });
  copyFileSync(path.join(repository, name), path.join(resources, name));
}
const hashes = Object.fromEntries(
  DATA_FILES.map((name) => [name, sha256(path.join(repository, name))]),
);
writeFileSync(MANIFEST, JSON.stringify(hashes, null, 2));
copyFileSync(
  path.join(desktop, 'src', 'starting.html'),
  path.join(build, 'app', 'web', 'starting.html'),
);

await run(
  'npx',
  ['electron-builder', '--win', ...(unpacked ? ['dir'] : []), '--x64', '--publish', 'never'],
  desktop,
  unpacked ? 'application' : 'installer',
);

// Repeats the check of the afterPack hook, so that nothing is published if the hook did not run.
const verified = verifyPackage(path.join(output, 'win-unpacked', 'resources'));
for (const name of DATA_FILES) console.log(`identical  ${verified[name]}  ${name}`);
if (unpacked) {
  console.log(`\n${path.join(output, 'win-unpacked')}\nNo installer was made.`);
  process.exit();
}

mkdirSync(path.dirname(installer), { recursive: true });
renameSync(path.join(output, path.basename(installer)), installer);
console.log(
  `\n${installer}\n${(statSync(installer).size / 1024 / 1024).toFixed(1)} MB  SHA-256 ${sha256(installer)}`,
);

async function buildFrontend() {
  if (!existsSync(path.join(frontend, 'node_modules')))
    await run('npm', ['ci'], frontend, 'frontend packages');
  const output = `"${path.join(build, 'app', 'web-build')}"`;
  await Promise.all([
    unpacked || run('npm', ['test', '--', '--watch=false'], frontend, 'frontend tests'),
    run(
      'npx',
      ['ng', 'build', '--configuration', 'production,desktop', '--output-path', output],
      frontend,
      'frontend build',
    ),
  ]);
  cpSync(path.join(build, 'app', 'web-build', 'browser'), path.join(build, 'app', 'web'), {
    recursive: true,
  });
  rmSync(path.join(build, 'app', 'web-build'), { recursive: true });
}

function findJdk() {
  const home = process.env.JAVA_HOME ?? '';
  const release = path.join(home, 'release');
  const version =
    home &&
    existsSync(release) &&
    /JAVA_VERSION="([^"]+)"/.exec(readFileSync(release, 'utf8'))?.[1];
  if (!version || version.split('.')[0] !== '21')
    throw new Error('JAVA_HOME must point to a JDK 21.');
  console.log(`Java runtime from JDK ${version}`);
  return home;
}

/** Runs one step quietly and prints its output only when it fails. */
function run(command, args, cwd, name) {
  const start = Date.now();
  return new Promise((resolve, reject) => {
    const child = spawn([command, ...args].join(' '), { cwd, shell: true, windowsHide: true });
    let output = '';
    for (const stream of [child.stdout, child.stderr])
      stream.on('data', (text) => (output += text));
    child.on('error', reject);
    child.on('close', (code) => {
      if (code) {
        console.error(output.slice(-6000));
        reject(new Error(`Failed: ${name}`));
      } else {
        console.log(`done  ${name} (${Math.round((Date.now() - start) / 1000)} s)`);
        resolve();
      }
    });
  });
}
