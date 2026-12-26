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
    // Less than a number is a number with its comparator, and never text (guided input, Section 6).
    expect(
      one('lab.tsh_result', { state: 'POSITIVE', entry: '0.50', comparator: 'LESS_THAN' }),
    ).toEqual({
      id: 'a',
      concept: 'lab.tsh_result',
      state: 'POSITIVE',
      value: { reportedDetails: '0.50', reportedValue: 0.5, comparator: 'LESS_THAN' },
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
      value: { reportedDetails: '5.20', reportedValue: 5.2, classification: 'RAISED' },
      unit: 'ng/mL',
      referenceRange: { low: 1, high: 4, text: 'Lower limit as entered: 1.0' },
      classificationProvenance: { origin: 'CLINICIAN_OBSERVED' },
    });
    expect(one('lab.prolactin_result', content)).toMatchObject({
      value: 5.2,
      valueAsRecorded: '5.20',
    });
  });

  it('sends a classified number as text and as reportedValue, never rounded (contract API-074)', () => {
    const value = (concept: string, entry: string, classification: string) =>
      one(concept, { state: 'POSITIVE', entry, classification });
    expect(value('lab.tsh_result', '6,10', 'RAISED')).toMatchObject({
      value: { reportedDetails: '6,10', reportedValue: 6.1, classification: 'RAISED' },
    });
    expect(value('lab.tsh_result', '6,10', 'RAISED')).not.toHaveProperty('valueAsRecorded');
    // More digits than JavaScript can hold are only sent as text, so that nothing is rounded.
    expect(value('lab.tsh_result', '0.12345678901234567890', 'RAISED').value).toEqual({
      reportedDetails: '0.12345678901234567890',
      classification: 'RAISED',
    });
    expect(value('investigation.semen_analysis', '', 'UNCLEAR').value).toEqual({
      classification: 'UNCLEAR',
    });
  });

  it('sends cycle lengths without deriving a classification (CI-14)', () => {
    expect(
      one('history.menstrual_pattern', {
        state: 'POSITIVE',
        shortestCycle: '35',
        longestCycle: '60',
      }).value,
    ).toEqual({ shortestCycleDays: 35, longestCycleDays: 60 });
  });

  it('sends the original wording and the note apart from the value (GDI-004)', () => {
    const texts = { originalWording: 'normal', note: 'call the laboratory' };
    const semen = one('investigation.semen_analysis', { state: 'POSITIVE', ...texts });
    expect(semen).toMatchObject(texts);
    expect(semen).not.toHaveProperty('value');
    const blank = one('symptom.acne', { state: 'POSITIVE', note: '  ' });
    expect(blank).not.toHaveProperty('note');
    expect(blank).not.toHaveProperty('originalWording');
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
