import type { RecordContent } from './case';
import { emptyContent } from './case';
import { INPUTS, inputDefinition, OTHER_INFORMATION_KEY } from './input-catalog';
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
    expect(problems(semen, { state: 'NOT_ASSESSED', classification: 'UNCLEAR' })).toEqual([]);
  });

  it('needs a number for an age, and a number with its unit for a duration (CI-23)', () => {
    for (const entry of ['', 'thirty', '30 years']) {
      expect(problems('person.age', { entry })).toEqual(['entry']);
    }
    expect(problems('person.age', { entry: '1,234' })).toEqual(['entry']);
    for (const entry of ['0', '-1', '0.0']) {
      expect(problems('person.age', { entry })).toEqual(['entry']);
    }
    const duration = 'couple.trying_duration';
    expect(problems(duration, { entry: '14', unit: 'months' })).toEqual([]);
    expect(problems(duration, { entry: '14' })).toEqual(['unit']);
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

  it('takes the classification of an investigation as its result (GDI-001)', () => {
    for (const key of [
      'investigation.tubal_patency_assessment',
      'imaging.uterine_structural_report',
    ]) {
      expect(problems(key, { classification: 'UNCLEAR' })).toEqual([]);
    }
  });

  it('never takes a description for an answer, a result or a number (GDI-002)', () => {
    for (const { key } of INPUTS) {
      const found = problems(key, { state: null, description: 'asdf, raised, 12 IU/L' });
      expect(found, key).toHaveLength(1);
    }
  });

  it('applies the limits of Section 5, with a text that states them (criteria 3, 4)', () => {
    const table: readonly (readonly [string, string, readonly string[], readonly string[]])[] = [
      ['person.age', '', ['10', '17.9', '18', '100', '100.0'], ['9.9', '100.1', '0', '12345678']],
      ['couple.trying_duration', 'years', ['0.5', '30'], ['0', '30.1', '0.0']],
      ['couple.trying_duration', 'months', ['0.5', '360'], ['0', '361']],
      ['context.bmi', 'kg/m²', ['0.1', '31', '900'], ['0', '0.00']],
      ['context.weight', 'kg', ['0.1', '72,5'], ['0']],
      ['assessment.antral_follicle_count', '', ['0', '12'], ['4.5']],
      ['lab.fsh_result', '', ['0', '5.20', '0.12345678901234567890', '900000'], ['5.', '.5']],
    ];
    for (const [key, unit, accepted, refused] of table) {
      for (const entry of accepted) {
        expect(problems(key, { entry, unit }), `${key} ${entry}`).toEqual([]);
      }
      for (const entry of refused) {
        expect(problems(key, { entry, unit }), `${key} ${entry}`).toEqual(['entry']);
      }
    }
    const text = (key: string, entry: string, unit = '') =>
      confirmationProblems(inputDefinition(key), {
        ...emptyContent(),
        state: 'POSITIVE',
        entry,
        unit,
      }).entry;
    expect(text('person.age', '9.9', 'years')).toBe('Enter a number from 10 to 100 years.');
    expect(text('couple.trying_duration', '31', 'years')).toBe(
      'Enter a number above 0, up to 30 years.',
    );
    expect(text('assessment.antral_follicle_count', '4.5')).toBe(
      'Enter a whole number of 0 or more.',
    );
    // A number that is only sent as a number has to be exact.
    expect(text('person.age', '17.90000000000000000001')).toContain('more digits');
  });

  it('checks the pairs of numbers and what belongs to a number (GDI-020, GDI-025)', () => {
    const cycles = (shortestCycle: string, longestCycle: string) =>
      problems('history.menstrual_pattern', { shortestCycle, longestCycle });
    expect(cycles('35', '60')).toEqual([]);
    expect(cycles('28', '28')).toEqual([]);
    expect(cycles('28', '')).toEqual([]);
    expect(cycles('60', '35')).toEqual(['shortestCycle']);
    expect(cycles('0', '35')).toEqual(['shortestCycle']);
    expect(cycles('28', '35.5')).toEqual(['longestCycle']);
    const range = (rangeLow: string, rangeHigh: string) =>
      problems('lab.lh_result', { entry: '5', rangeLow, rangeHigh });
    expect(range('0.4', '4.0')).toEqual([]);
    expect(range('4', '0.4')).toEqual(['rangeLow']);
    expect(problems('lab.lh_result', { classification: 'LOW', comparator: 'LESS_THAN' })).toEqual([
      'entry',
    ]);
    expect(problems('context.weight', { entry: '72' })).toEqual(['unit']);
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
