import type { RecordContent } from './case';
import { emptyContent } from './case';
import { inputDefinition, OTHER_INFORMATION_KEY } from './input-catalog';
import { confirmationProblems } from './record-validation';

const problems = (key: string, content: Partial<RecordContent>) =>
  Object.keys(
    confirmationProblems(inputDefinition(key), {
      ...emptyContent(),
      state: 'POSITIVE',
      origin: 'OTHER',
      ...content,
    }),
  );

describe('confirming a record', () => {
  it('needs an entry or an answer, and nothing optional (CI-15, CI-23)', () => {
    expect(problems('lab.fsh_result', { state: null, origin: null })).toEqual(['state']);
    // “Recorded” alone says nothing. A classification alone is information.
    expect(problems('lab.fsh_result', {})).toEqual(['state']);
    expect(problems('lab.fsh_result', { classification: 'LOW' })).toEqual([]);
    expect(problems('lab.fsh_result', { state: 'NOT_ASSESSED' })).toEqual([]);
    expect(problems('lab.fsh_result', { entry: '900000', origin: null })).toEqual([]);
    expect(problems(OTHER_INFORMATION_KEY, { entry: ' ' })).toEqual(['state']);
    expect(problems(OTHER_INFORMATION_KEY, { state: 'UNKNOWN' })).toEqual([]);
    // An investigation has a state as soon as one of its questions is answered.
    const semen = 'investigation.semen_analysis';
    expect(problems(semen, { state: null })).toEqual(['state']);
    expect(problems(semen, { state: 'MISSING_NOT_RECORDED' })).toEqual([]);
    // The doctor's own contradictory answers are kept and reported, not blocked (FCI-039).
    expect(problems(semen, { state: 'NOT_ASSESSED', entry: 'low count' })).toEqual([]);
  });

  it('needs a number for an age, and a number with its unit for a duration (CI-23)', () => {
    for (const entry of ['', 'thirty', '30 years']) {
      expect(problems('person.age', { entry })).toEqual(['entry']);
    }
    // Plausibility is never judged.
    expect(problems('person.age', { entry: '900' })).toEqual([]);
    expect(problems('person.age', { entry: '1,234' })).toEqual(['entry']);
    for (const entry of ['0', '-1', '0.0']) {
      expect(problems('person.age', { entry })).toEqual(['entry']);
    }
    expect(problems('person.age', { entry: '0.5' })).toEqual([]);
    const duration = 'couple.trying_duration';
    expect(problems(duration, { entry: '14', unit: 'months' })).toEqual([]);
    expect(problems(duration, { entry: '14' })).toEqual(['unit']);
    for (const state of ['POSITIVE', 'UNKNOWN'] as const) {
      expect(problems(duration, { state, entry: 'a while', unit: 'months' })).toEqual(['entry']);
    }
    expect(problems(duration, { state: 'UNKNOWN' })).toEqual([]);
    expect(problems(duration, { unit: 'months' })).toEqual(['state']);
  });

  it('never blocks what an existing record already contained (FCI-095, FCI-118)', () => {
    for (const [key, content] of [
      ['person.age', { state: 'POSITIVE', entry: 'about thirty' }],
      ['person.age', { state: 'MISSING_NOT_RECORDED' }],
      ['couple.trying_duration', { state: 'POSITIVE', entry: '14 months' }],
      ['lab.fsh_result', { state: 'POSITIVE' }],
      ['lab.fsh_result', { state: 'POSITIVE', entry: '1,234' }],
      ['symptom.acne', { state: 'NOT_ASSESSED', entry: 'x' }],
    ] as const) {
      const previous = { ...emptyContent(), ...content };
      const changed = { ...previous, context: 'changed', origin: 'OTHER' } as const;
      expect(confirmationProblems(inputDefinition(key), changed, previous)).toEqual({});
    }
  });

  it('needs the result that a classification of an investigation describes (Section 20.2)', () => {
    const tubal = 'investigation.tubal_patency_assessment';
    const classified = { classification: 'OPEN' };
    expect(problems(tubal, { ...classified, state: null })).toEqual(['classification']);
    expect(problems(tubal, { ...classified, state: 'MISSING_NOT_RECORDED' })).toEqual([
      'classification',
    ]);
    expect(problems(tubal, { ...classified, entry: 'tubes open' })).toEqual([]);
    // The uterine report is no investigation, so its classification alone is information.
    expect(
      problems('imaging.uterine_structural_report', { classification: 'AFFECTS_CAVITY' }),
    ).toEqual([]);
  });

  it('asks about an ambiguous number (CI-12)', () => {
    expect(problems('lab.fsh_result', { entry: '1,234', rangeLow: '2,000' })).toEqual([
      'entry',
      'rangeLow',
    ]);
    expect(problems('symptom.acne', { entry: '1,234' })).toEqual([]);
  });

  it('names a state that contradicts a value or classification (CI-26)', () => {
    for (const state of ['MISSING_NOT_RECORDED', 'NOT_ASSESSED', 'NOT_APPLICABLE'] as const) {
      expect(problems('symptom.acne', { state, entry: 'x' })).toEqual(['state']);
      expect(problems('lab.lh_result', { state, classification: 'LOW' })).toEqual(['state']);
      expect(problems(OTHER_INFORMATION_KEY, { state, entry: 'x' })).toEqual([]);
    }
    expect(problems('symptom.acne', { state: 'UNKNOWN', entry: 'x' })).toEqual([]);
  });
});
