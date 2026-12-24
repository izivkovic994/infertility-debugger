import assert from 'node:assert/strict';
import { mkdirSync, mkdtempSync, writeFileSync } from 'node:fs';
import http from 'node:http';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { test } from 'node:test';

import { ASSESSMENT_PATH, createHandler, ORIGIN } from '../src/app-protocol.mjs';

const base = mkdtempSync(path.join(tmpdir(), 'desktop-'));
const webRoot = path.join(base, 'web');
mkdirSync(webRoot);
writeFileSync(path.join(webRoot, 'index.html'), '<app-root></app-root>');
writeFileSync(path.join(webRoot, 'notes.txt'), 'x');
writeFileSync(path.join(base, 'secret.js'), 'x');
const handler = (port) => createHandler({ webRoot, backendPort: () => port });
const get = (url, options) => handler(null)(new Request(url, options));

test('serves the page with a policy whose nonce matches the page', async () => {
  const response = await get(`${ORIGIN}/`);
  const policy = response.headers.get('content-security-policy');
  const nonce = /ngCspNonce="([^"]+)"/.exec(await response.text())[1];
  assert.ok(policy.includes(`'nonce-${nonce}'`));
  assert.ok(policy.startsWith("default-src 'none'"));
  assert.doesNotMatch(policy, /unsafe|\*|http/);
});

test('serves nothing outside the page folder, of another type or for another host', async () => {
  for (const url of [
    '/../secret.js',
    '/%2e%2e/secret.js',
    '/..%5csecret.js',
    '/%2e%2e%2fsecret.js',
    '/notes.txt',
    '/none.js',
  ])
    assert.equal((await get(ORIGIN + url)).status, 404, url);
  assert.equal((await get('app://other/')).status, 404);
  assert.equal((await get(`${ORIGIN}/%zz`)).status, 400);
});

test('passes only the assessment operation on, without the origin', async () => {
  const seen = [];
  const server = http.createServer((request, response) => {
    let body = '';
    request.on('data', (text) => (body += text));
    request.on('end', () => {
      seen.push({ method: request.method, url: request.url, headers: request.headers, body });
      response.writeHead(422, { 'Content-Type': 'application/json' }).end('{"value":5.20}');
    });
  });
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  const { port } = server.address();
  const response = await handler(port)({
    url: ORIGIN + ASSESSMENT_PATH,
    method: 'POST',
    headers: new Headers({ 'Content-Type': 'application/json', 'X-Origin': 'x' }),
    arrayBuffer: async () => new TextEncoder().encode('{"a":"é"}').buffer,
  });
  assert.equal(response.status, 422);
  assert.equal(await response.text(), '{"value":5.20}');
  assert.equal((await handler(port)(new Request(ORIGIN + ASSESSMENT_PATH))).status, 405);
  assert.equal((await handler(port)(new Request(`${ORIGIN}/actuator/health`))).status, 404);
  assert.equal(
    (await handler(port)(new Request(`${ORIGIN}/api/other`, { method: 'POST' }))).status,
    405,
  );
  assert.equal(seen.length, 1);
  assert.equal(seen[0].body, '{"a":"é"}');
  assert.equal(seen[0].headers.origin, undefined);
  server.close();
});

test('answers with a network error while the backend is not running', async () => {
  const response = await get(ORIGIN + ASSESSMENT_PATH, { method: 'POST', body: '{}' });
  assert.equal(response.type, 'error');
});
