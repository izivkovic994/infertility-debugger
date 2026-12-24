// Builds the Windows installer from the current source: npm run dist
import { spawn } from 'node:child_process';
import {
  copyFileSync,
  cpSync,
  existsSync,
  mkdirSync,
  readFileSync,
  rmSync,
  statSync,
  writeFileSync,
} from 'node:fs';
import path from 'node:path';

import { changedFiles, DATA_FILES, sha256 } from '../src/data-files.mjs';

const desktop = path.resolve(import.meta.dirname, '..');
const repository = path.dirname(desktop);
const backend = path.join(repository, 'infertility-debugger-backend');
const frontend = path.join(repository, 'infertility-debugger-frontend');
const build = path.join(desktop, 'build');
const resources = path.join(build, 'resources');
const jar = path.join(backend, 'target', 'infertility-debugger-backend-0.0.1-SNAPSHOT.jar');
const JAVA_MODULES = 'java.se,jdk.crypto.ec,jdk.management,jdk.unsupported';

if (process.platform !== 'win32') throw new Error('The Windows installer is built on Windows.');
const jdk = findJdk();

rmSync(build, { recursive: true, force: true });
rmSync(path.join(desktop, 'dist'), { recursive: true, force: true });
mkdirSync(path.join(resources, 'backend'), { recursive: true });
mkdirSync(path.join(build, 'app'), { recursive: true });

await Promise.all([
  run('.\\mvnw.cmd', ['-q', 'package'], backend, 'backend tests and jar'),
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

copyFileSync(jar, path.join(resources, 'backend', 'backend.jar'));
for (const name of DATA_FILES) {
  mkdirSync(path.dirname(path.join(resources, name)), { recursive: true });
  copyFileSync(path.join(repository, name), path.join(resources, name));
}
const hashes = Object.fromEntries(
  DATA_FILES.map((name) => [name, sha256(path.join(repository, name))]),
);
writeFileSync(path.join(build, 'app', 'data-manifest.json'), JSON.stringify(hashes, null, 2));
copyFileSync(
  path.join(desktop, 'src', 'starting.html'),
  path.join(build, 'app', 'web', 'starting.html'),
);

await run(
  'npx',
  ['electron-builder', '--win', '--x64', '--publish', 'never'],
  desktop,
  'installer',
);

// The packaged files are compared with the repository, not with the copies made above.
const packaged = path.join(desktop, 'dist', 'win-unpacked', 'resources');
const different = changedFiles(packaged, hashes);
if (different.length)
  throw new Error(`Packaged data differs from the source: ${different.join(', ')}`);
if (sha256(path.join(packaged, 'backend', 'backend.jar')) !== sha256(jar))
  throw new Error('The packaged jar differs.');
for (const name of DATA_FILES) console.log(`identical  ${hashes[name]}  ${name}`);

const { version } = JSON.parse(readFileSync(path.join(desktop, 'package.json'), 'utf8'));
const installer = path.join(desktop, 'dist', `Infertility-Debugger-Setup-${version}.exe`);
console.log(
  `\n${installer}\n${(statSync(installer).size / 1024 / 1024).toFixed(1)} MB  SHA-256 ${sha256(installer)}`,
);

async function buildFrontend() {
  if (!existsSync(path.join(frontend, 'node_modules')))
    await run('npm', ['ci'], frontend, 'frontend packages');
  const output = `"${path.join(build, 'app', 'web-build')}"`;
  await Promise.all([
    run('npm', ['test', '--', '--watch=false'], frontend, 'frontend tests'),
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
