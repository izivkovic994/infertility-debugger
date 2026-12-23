import type { RecordContent } from '../model/case';
import { VIGNETTES } from '../model/vignettes';
import { record, scenarioCase } from '../../testing/scenarios';
import { toRequest } from './request';

const one = (concept: string, content: Partial<RecordContent>) =>
  toRequest({ ...scenarioCase('empty'), records: [record('a', concept, 'female', content)] })
    .partnerOne.inputs[0];

describe('assessment request', () => {
  it('sends the number and its original text (CI-11)', () => {
    expect(one('lab.tsh_result', { state: 'POSITIVE', entry: '5,20' })).toMatchObject({
      value: 5.2,
      valueAsRecorded: '5,20',
    });
    expect(one('lab.tsh_result', { state: 'POSITIVE', entry: '<0.5' })).toEqual({
      id: 'a',
      concept: 'lab.tsh_result',
      state: 'POSITIVE',
      value: '<0.5',
      attribution: { subject: 'PARTNER_ONE' },
      provenance: { origin: 'PATIENT_REPORTED' },
    });
  });

  it('keeps the entry separate from a recorded classification (CI-30, CI-31)', () => {
    const content = {
      state: 'POSITIVE',
      entry: '5.20',
      unit: 'ng/mL',
      rangeLow: '1.0',
      rangeHigh: '4',
    } as const;
    expect(
      one('lab.prolactin_result', {
        ...content,
        classification: 'RAISED',
        classificationOrigin: 'CLINICIAN_OBSERVED',
      }),
    ).toMatchObject({
      value: { reportedDetails: '5.20', classification: 'RAISED' },
      unit: 'ng/mL',
      referenceRange: { low: 1, high: 4, text: 'Lower limit as entered: 1.0' },
      classificationProvenance: { origin: 'CLINICIAN_OBSERVED' },
    });
    expect(one('lab.prolactin_result', content)).toMatchObject({
      value: 5.2,
      valueAsRecorded: '5.20',
    });
    expect(one('lab.lh_result', { state: 'POSITIVE', entry: 'low-normal' }).value).toBe(
      'low-normal',
    );
  });

  it('sends menstrual details without deriving a classification (CI-14)', () => {
    expect(
      one('history.menstrual_pattern', { state: 'POSITIVE', entry: '35 to 60 days' }).value,
    ).toEqual({
      reportedDetails: '35 to 60 days',
    });
  });

  it('omits unanswered questions and empty fields (CI-18, CI-24)', () => {
    const concept = 'investigation.pelvic_ultrasound';
    expect(one(concept, { state: 'NOT_ASSESSED' })).not.toHaveProperty('investigationLifecycle');
    expect(
      one(concept, { state: 'NOT_ASSESSED', applicability: 'UNKNOWN' }).investigationLifecycle,
    ).toEqual({
      applicability: 'UNKNOWN',
    });
  });

  it('places each subject in its fixed container and sends no label (criteria 7, 9, 10)', () => {
    for (let number = 1; number <= 7; number++) {
      const current = scenarioCase(`vignette-${number}`);
      const request = toRequest(current);
      const containers = [
        ['female', 'PARTNER_ONE', request.partnerOne.inputs],
        ['male', 'PARTNER_TWO', request.partnerTwo.inputs],
        ['couple', 'COUPLE', request.couple.inputs],
      ] as const;
      for (const [key, subject, inputs] of containers) {
        expect(inputs.map((input) => input.id)).toEqual(
          current.records.filter((item) => item.subject === key).map((item) => item.id),
        );
        expect(inputs.every((input) => input.attribution.subject === subject)).toBe(true);
      }
      expect(request.partnerTwo.inputs.map((input) => input.concept)).toEqual([
        'investigation.semen_analysis',
      ]);
      expect(request.couple.inputs.map((input) => input.concept)).toEqual([
        'couple.trying_duration',
      ]);
      expect(request.unresolvedInputs).toEqual([]);
      expect(JSON.stringify(request)).not.toMatch(/female|male_|label/i);
    }
  });

  it('represents the 62 vignette facts without applicability or invented origins (CI-25)', () => {
    expect(VIGNETTES.map((facts) => facts.length)).toEqual([10, 12, 10, 7, 7, 7, 9]);
    for (let number = 1; number <= 7; number++) {
      const { partnerOne, partnerTwo, couple } = toRequest(scenarioCase(`vignette-${number}`));
      for (const input of [...partnerOne.inputs, ...partnerTwo.inputs, ...couple.inputs]) {
        expect(input.provenance.origin).toBe('UNRESOLVED');
        expect(input.investigationLifecycle ?? {}).not.toHaveProperty('applicability');
      }
    }
  });
});
