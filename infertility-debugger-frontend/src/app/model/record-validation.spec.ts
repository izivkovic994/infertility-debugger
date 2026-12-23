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
  it('needs a state and an origin, and nothing optional (CI-15, CI-23)', () => {
    expect(problems('lab.fsh_result', { state: null, origin: null })).toEqual(['state', 'origin']);
    expect(problems('lab.fsh_result', {})).toEqual([]);
    expect(problems('lab.fsh_result', { entry: '900000' })).toEqual([]);
    expect(problems(OTHER_INFORMATION_KEY, { entry: ' ' })).toEqual(['entry']);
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
