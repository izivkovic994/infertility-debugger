import { provideHttpClient } from '@angular/common/http';
import type { TestRequest } from '@angular/common/http/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { RESPONSES } from '../../testing/responses';
import { record, requiredAge } from '../../testing/scenarios';
import { CaseState } from './case-state';

describe('case state', () => {
  let state: CaseState;
  let http: HttpTestingController;
  const next = () => http.expectOne('http://127.0.0.1:8080/api/assessments/evaluate');
  const answer = (request: TestRequest) =>
    request.flush({ ...RESPONSES['empty'], caseId: request.request.body.caseId });
  const add = () => state.add(record('', 'symptom.acne', 'female', { state: 'POSITIVE' }));

  /** An empty case can be assessed as soon as the age of the Female partner is recorded. */
  const startWithAge = () => {
    state.start(null);
    state.add(requiredAge());
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    state = TestBed.inject(CaseState);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('sends nothing before the doctor starts, then the complete case after each change (criterion 12)', () => {
    state.start(1);
    add();
    http.expectNone(() => true);
    state.assess();
    expect(next().request.body.partnerOne.inputs).toHaveLength(9);
    add();
    expect(next().request.body.partnerOne.inputs).toHaveLength(10);
  });

  it('marks the result as stale before the next response arrives (criterion 13)', () => {
    startWithAge();
    state.assess();
    answer(next());
    expect(state.stale()).toBe(false);
    add();
    expect(state.stale()).toBe(true);
    expect(state.inProgress()).toBe(true);
    answer(next());
    expect(state.stale()).toBe(false);
  });

  it('ignores a response for an earlier revision or a replaced case (criterion 14)', () => {
    startWithAge();
    state.assess();
    const first = next();
    add();
    expect(first.cancelled).toBe(true);
    const second = next();
    state.start(2);
    expect(second.cancelled).toBe(true);
    expect(state.result()).toBeNull();
    expect(state.inProgress()).toBe(false);
  });

  it('corrects, adds and removes exactly one record (criterion 11)', () => {
    state.start(1);
    const before = state.current()!.records;
    state.correct({ ...before[0], entry: '30' });
    expect(state.current()!.records.slice(1)).toEqual(before.slice(1));
    expect(state.current()!.records[0].entry).toBe('30');
    add();
    expect(new Set(state.current()!.records.map((item) => item.id)).size).toBe(11);
    state.remove(before[0].id);
    expect(state.current()!.records.slice(0, 9)).toEqual(before.slice(1));
    state.start(1);
    expect(state.current()!.records).toEqual(before);
  });

  it('keeps the case after a failure and retries only on request (criteria 18, 30)', () => {
    startWithAge();
    state.assess();
    answer(next());
    add();
    next().error(new ProgressEvent('error'));
    expect(state.failure()).toEqual({ kind: 'no-response' });
    expect(state.stale()).toBe(true);
    expect(state.current()!.records).toHaveLength(2);
    state.assess();
    answer(next());
    expect(state.failure()).toBeNull();
    expect(state.stale()).toBe(false);
  });

  it('classifies failures by status and code, not by message text (criteria 28, 30)', () => {
    startWithAge();
    const fail = (status: number, body: unknown) => {
      state.assess();
      next().flush(body as object, { status, statusText: 'x' });
      return state.failure()?.kind;
    };
    for (const code of [
      'MALFORMED_REQUEST',
      'NOT_FOUND',
      'METHOD_NOT_ALLOWED',
      'NOT_ACCEPTABLE',
      'UNSUPPORTED_MEDIA_TYPE',
    ]) {
      expect(fail(400, { code, message: 'any text', errors: [] })).toBe('application');
    }
    expect(fail(400, { code: 'VALIDATION_FAILED', errors: [] })).toBe('validation');
    expect(fail(500, { code: 'INTERNAL_ERROR', errors: [] })).toBe('internal');
    expect(fail(418, { code: 'SOMETHING_NEW' })).toBe('internal');
    expect(fail(502, 'not json')).toBe('internal');
    state.assess();
    next().flush({ caseId: 'another case' });
    expect(state.failure()?.kind).toBe('no-response');
  });

  it('does not accept a response without the parts added on 2026-12-24 (TASK-047)', () => {
    for (const part of ['investigationRecordConflicts', 'causeCoverage']) {
      startWithAge();
      state.assess();
      const request = next();
      request.flush({
        ...RESPONSES['empty'],
        caseId: request.request.body.caseId,
        [part]: undefined,
      });
      expect(state.failure()?.kind).toBe('no-response');
      expect(state.result()).toBeNull();
    }
  });

  it.each([
    ['no record', []],
    ['Unknown', [{ state: 'UNKNOWN', entry: '' }]],
    ['text', [{ entry: 'about thirty' }]],
    ['zero', [{ entry: '0' }]],
    ['a negative number', [{ entry: '-3' }]],
    ['two readings', [{ entry: '1,234' }]],
    ['months', [{ entry: '360', unit: 'months' }]],
  ] as const)(
    'sends nothing without a usable age of the Female partner: %s (FWF-092)',
    (_, ages) => {
      state.start(null);
      add();
      ages.forEach((content) => state.add({ ...requiredAge(), ...content }));
      // The age of the Male partner does not replace it.
      state.add({ ...requiredAge(), subject: 'male' });
      expect(state.ageMissing()).toBe(true);
      state.assess();
      http.expectNone(() => true);
      expect(state.inProgress()).toBe(false);
      state.add(requiredAge());
      expect(state.ageMissing()).toBe(false);
      // Recording it does not start the assessment. The doctor does.
      http.expectNone(() => true);
      state.assess();
      answer(next());
      expect(state.result()).not.toBeNull();
    },
  );

  it('gives successive cases different identifiers without personal information (criterion 24)', () => {
    state.start(null);
    const first = state.current()!.caseId;
    state.start(null);
    expect(state.current()!.caseId).not.toBe(first);
    expect(first).toMatch(/^case-[0-9a-f-]{36}$/);
  });
});
