import assert from 'node:assert/strict';
import test from 'node:test';

import { allowOnlyCases, isCaseDownload } from '../src/case-download.mjs';

const CASE = {
  url: 'blob:app://infertility-debugger/0b0e8a5c',
  name: 'Vignette 1.case.json',
  type: 'application/json',
  byUser: true,
};

test('allows only a case that the doctor saves', () => {
  assert.equal(isCaseDownload(CASE), true);
  for (const change of [
    { byUser: false },
    { url: 'blob:https://example.org/0b0e8a5c' },
    { url: 'app://infertility-debugger/main.js' },
    { url: 'data:application/json,{}' },
    { url: 'https://example.org/a.case.json' },
    { name: 'a.exe' },
    { name: 'a.case.json.exe' },
    { name: '..\\a.case.json' },
    { type: 'application/octet-stream' },
  ])
    assert.equal(isCaseDownload({ ...CASE, ...change }), false, JSON.stringify(change));
});

test('shows the dialog for a case and stops every other download', () => {
  const run = (change) => {
    const seen = { stopped: false, options: null };
    const download = { ...CASE, ...change };
    allowOnlyCases(
      { preventDefault: () => (seen.stopped = true) },
      {
        getURL: () => download.url,
        getFilename: () => download.name,
        getMimeType: () => download.type,
        hasUserGesture: () => download.byUser,
        setSaveDialogOptions: (options) => (seen.options = options),
      },
    );
    return seen;
  };
  const allowed = run({});
  assert.equal(allowed.stopped, false);
  assert.equal(allowed.options.defaultPath, CASE.name);
  assert.deepEqual(run({ name: 'a.exe' }), { stopped: true, options: null });
});
