import { randomBytes } from 'node:crypto';
import { readFile } from 'node:fs/promises';
import http from 'node:http';
import path from 'node:path';

export const SCHEME = 'app';
export const HOST = 'infertility-debugger';
export const ORIGIN = `${SCHEME}://${HOST}`;
/** The only operation of the API contract, and the only request that reaches the backend. */
export const ASSESSMENT_PATH = '/api/assessments/evaluate';

const TYPES = {
  '.css': 'text/css; charset=utf-8',
  '.html': 'text/html; charset=utf-8',
  '.ico': 'image/x-icon',
  '.js': 'text/javascript; charset=utf-8',
};

/**
 * Answers every request of the page. The page and the API share one origin, so the browser needs no CORS
 * exception. The backend sees a local request without an `Origin` header and keeps its own CORS rule.
 */
export function createHandler({ webRoot, backendPort }) {
  return async (request) => {
    const url = new URL(request.url);
    if (url.host !== HOST) return empty(404);
    if (url.pathname === ASSESSMENT_PATH) {
      if (request.method !== 'POST') return empty(405);
      const port = backendPort();
      return port ? forward(port, request) : Response.error();
    }
    return request.method === 'GET' ? file(webRoot, url.pathname) : empty(405);
  };
}

export function contentSecurityPolicy(nonce) {
  return [
    "default-src 'none'",
    "script-src 'self'",
    `style-src 'self' 'nonce-${nonce}'`,
    "img-src 'self'",
    "connect-src 'self'",
    "base-uri 'self'",
    "form-action 'none'",
    "frame-ancestors 'none'",
  ].join('; ');
}

async function file(webRoot, pathname) {
  let target;
  try {
    target = path.resolve(webRoot, `.${decodeURIComponent(pathname)}`);
  } catch {
    return empty(400);
  }
  if (target === path.resolve(webRoot)) target = path.join(target, 'index.html');
  const type = TYPES[path.extname(target)];
  if (!type || !target.startsWith(path.resolve(webRoot) + path.sep)) return empty(404);
  let content;
  try {
    content = await readFile(target);
  } catch {
    return empty(404);
  }
  const nonce = randomBytes(16).toString('base64');
  if (type.startsWith('text/html')) {
    // Angular puts this nonce on the style elements it creates.
    content = content
      .toString('utf8')
      .replace('<app-root', `<app-root ngCspNonce="${nonce}"`)
      .replace('<style>', `<style nonce="${nonce}">`);
  }
  return new Response(content, {
    headers: {
      'Content-Type': type,
      'Content-Security-Policy': contentSecurityPolicy(nonce),
      'X-Content-Type-Options': 'nosniff',
      'Referrer-Policy': 'no-referrer',
      'Cache-Control': 'no-store',
    },
  });
}

async function forward(port, request) {
  const body = Buffer.from(await request.arrayBuffer());
  return new Promise((resolve) => {
    const outgoing = http.request(
      {
        host: '127.0.0.1',
        port,
        path: ASSESSMENT_PATH,
        method: 'POST',
        headers: {
          'Content-Type': request.headers.get('content-type') ?? 'application/json',
          Accept: 'application/json',
          'Content-Length': body.length,
        },
      },
      (incoming) => {
        const chunks = [];
        incoming.on('data', (chunk) => chunks.push(chunk));
        incoming.on('error', () => resolve(Response.error()));
        incoming.on('end', () =>
          resolve(
            new Response(Buffer.concat(chunks), {
              status: incoming.statusCode,
              headers: {
                'Content-Type': incoming.headers['content-type'] ?? 'application/json',
                'Cache-Control': 'no-store',
              },
            }),
          ),
        );
      },
    );
    // The page treats a failed request as "no assessment was received" and keeps the case.
    outgoing.on('error', () => resolve(Response.error()));
    outgoing.end(body);
  });
}

const empty = (status) => new Response(null, { status });
