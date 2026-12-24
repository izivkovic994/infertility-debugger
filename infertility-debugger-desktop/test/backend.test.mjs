import assert from 'node:assert/strict';
import { mkdtempSync, readFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { test } from 'node:test';

import { backendEnvironment, startBackend } from '../src/backend.mjs';

/** Stands in for the backend: reports a port, answers the health check, and ends with its input. */
const HEALTHY = `
  const server = require('node:http').createServer((q, s) => { s.end('{"status":"UP"}'); });
  server.listen(0, '127.0.0.1', () => console.log('log\\nINFERTILITY_DEBUGGER_PORT=' + server.address().port));
  process.stdin.on('end', () => process.exit(0)).resume();`;
const folder = mkdtempSync(path.join(tmpdir(), 'desktop-'));
const start = (script, name) =>
  startBackend({
    command: process.execPath,
    args: ['-e', script],
    cwd: folder,
    logFile: path.join(folder, 'logs', name),
  });

test('is ready after the health check and stops when its input closes', async () => {
  const backend = start(HEALTHY, 'healthy.log');
  const port = await backend.ready;
  assert.ok(port > 0);
  await backend.stop();
  await assert.rejects(fetch(`http://127.0.0.1:${port}/`));
  assert.match(readFileSync(path.join(folder, 'logs', 'healthy.log'), 'utf8'), /^log/);
});

test('reports a backend that ends before it is ready', async () => {
  const backend = start('console.error("graph missing"); process.exit(1)', 'failed.log');
  await assert.rejects(backend.ready, /stopped/);
  await backend.stop();
});

test('reports a runtime that cannot be started', async () => {
  const backend = startBackend({
    command: path.join(folder, 'none.exe'),
    args: [],
    cwd: folder,
    logFile: path.join(folder, 'logs', 'none.log'),
  });
  await assert.rejects(backend.ready, /stopped/);
});

test('passes no Java or Spring setting of the computer on', () => {
  const environment = {
    SystemRoot: 'C:\\Windows',
    Temp: 't',
    JAVA_TOOL_OPTIONS: 'x',
    SERVER_ADDRESS: '0.0.0.0',
  };
  assert.deepEqual(backendEnvironment(environment), { SystemRoot: 'C:\\Windows', Temp: 't' });
});
