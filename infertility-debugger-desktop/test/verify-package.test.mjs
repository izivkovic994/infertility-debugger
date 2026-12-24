import assert from 'node:assert/strict';
import { appendFileSync, cpSync, mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { test } from 'node:test';

import { verifyPackage } from '../scripts/verify-package.mjs';
import { DATA_FILES, sha256 } from '../src/data-files.mjs';

/** A small source and an identical package in a new temporary folder. */
function prepare() {
  const root = mkdtempSync(path.join(tmpdir(), 'desktop-verify-'));
  const source = path.join(root, 'source');
  const resources = path.join(root, 'resources');
  for (const name of [...DATA_FILES, 'backend/backend.jar']) {
    mkdirSync(path.dirname(path.join(source, name)), { recursive: true });
    writeFileSync(path.join(source, name), name);
  }
  cpSync(source, resources, { recursive: true });
  const manifest = path.join(root, 'manifest.json');
  const hashes = DATA_FILES.map((name) => [name, sha256(path.join(source, name))]);
  writeFileSync(manifest, JSON.stringify(Object.fromEntries(hashes)));
  const options = { source, manifest, jar: path.join(source, 'backend/backend.jar') };
  return { source, resources, verify: () => verifyPackage(resources, options) };
}

test('accepts an identical package', () => {
  assert.equal(Object.keys(prepare().verify()).length, DATA_FILES.length);
});

test('rejects every changed or missing file by name', () => {
  for (const name of [...DATA_FILES, 'backend/backend.jar'])
    for (const alter of [(file) => appendFileSync(file, ' '), (file) => rmSync(file)]) {
      const { resources, verify } = prepare();
      alter(path.join(resources, name));
      assert.throws(verify, (error) => error.message.endsWith(`: ${name}`));
    }
});

test('rejects recorded hashes that no longer match the source', () => {
  const { source, resources, verify } = prepare();
  for (const root of [source, resources]) appendFileSync(path.join(root, DATA_FILES[0]), ' ');
  assert.throws(verify, /hash of fertility-knowledge-graph/);
});
