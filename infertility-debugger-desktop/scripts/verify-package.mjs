import { existsSync, readFileSync } from 'node:fs';
import path from 'node:path';

import { changedFiles, DATA_FILES, sha256 } from '../src/data-files.mjs';

const desktop = path.resolve(import.meta.dirname, '..');
const repository = path.dirname(desktop);

export const JAR = path.join(
  repository,
  'infertility-debugger-backend',
  'target',
  'infertility-debugger-backend-0.0.1-SNAPSHOT.jar',
);
export const MANIFEST = path.join(desktop, 'build', 'app', 'data-manifest.json');

/**
 * Compares the assembled application with the authoritative files, and with the hashes the installed
 * application will check at startup. Throws when any graph, policy or backend file is missing or differs.
 */
export function verifyPackage(
  resources,
  { source = repository, jar = JAR, manifest = MANIFEST } = {},
) {
  const hashes = Object.fromEntries(
    DATA_FILES.map((name) => [name, sha256(path.join(source, name))]),
  );
  const recorded = JSON.parse(readFileSync(manifest, 'utf8'));
  const packagedJar = path.join(resources, 'backend', 'backend.jar');
  const different = [
    ...changedFiles(resources, hashes),
    ...DATA_FILES.filter((name) => recorded[name] !== hashes[name]).map(
      (name) => `hash of ${name}`,
    ),
    ...(existsSync(packagedJar) && sha256(packagedJar) === sha256(jar)
      ? []
      : ['backend/backend.jar']),
  ];
  if (different.length)
    throw new Error(
      `Packaged files are missing or differ from the source: ${different.join(', ')}`,
    );
  return hashes;
}

/** electron-builder calls this after assembling the application and before creating the installer. */
export default async function afterPack({ appOutDir }) {
  verifyPackage(path.join(appOutDir, 'resources'));
}
