import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import type { ComponentFixture } from '@angular/core/testing';
import { TestBed } from '@angular/core/testing';

import { record } from '../../testing/scenarios';
import type { InputDto } from '../api/contract';
import { toRequest } from '../api/request';
import { App } from '../app';
import type { CaseRecord, InformationState, RecordContent, SubjectKey } from '../model/case';
import { emptyContent, stateLabel } from '../model/case';
import {
  INPUTS,
  inputDefinition,
  isInvestigation,
  OTHER_INFORMATION,
} from '../model/input-catalog';
import { CaseState } from './case-state';

const AGE = 'person.age';
const DURATION = 'couple.trying_duration';
const WEIGHT = 'context.body_weight';
const LAB = 'lab.prolactin_result';
const SECTIONS = { female: 'Female partner', male: 'Male partner', couple: 'Couple' } as const;

/**
 * UX amendment, Section 7.3, written out again: the answers, those under “More”, unit, reference
 * range, and whether the origin is asked in the form.
 */
const FINDING = 'Present, Absent, Unknown, Not assessed | Not applicable';
const TEXT = 'Unknown, Not assessed | Not applicable';
const RESULT = 'Not tested, Unknown | Not applicable';
const FORMS: Readonly<Record<string, readonly [string, string, boolean, 'form' | 'details']>> = {
  'history.menstrual_pattern': [TEXT, '', false, 'details'],
  'history.chlamydia_treatment': [FINDING, '', false, 'details'],
  'history.ectopic_pregnancy': [FINDING, '', false, 'details'],
  'symptom.dysmenorrhea': [FINDING, '', false, 'details'],
  'symptom.deep_dyspareunia': [FINDING, '', false, 'details'],
  'symptom.galactorrhea': [FINDING, '', false, 'form'],
  'symptom.acne': [FINDING, '', false, 'form'],
  'symptom.hirsutism': [FINDING, '', false, 'form'],
  [AGE]: ['', '', false, 'details'],
  [DURATION]: ['Unknown', 'Months or years', false, 'details'],
  [WEIGHT]: ['Unknown', 'Unit (optional)', false, 'form'],
  'context.reported_diet_exercise_training': [TEXT, '', false, 'details'],
  'lab.lh_result': [RESULT, 'Unit (optional)', true, 'form'],
  'lab.fsh_result': [RESULT, 'Unit (optional)', true, 'form'],
  'lab.estradiol_result': [RESULT, 'Unit (optional)', true, 'form'],
  'lab.amh_result': [RESULT, 'Unit (optional)', true, 'form'],
  [LAB]: [RESULT, 'Unit (optional)', true, 'form'],
  'lab.tsh_result': [RESULT, 'Unit (optional)', true, 'form'],
  'lab.testosterone_result': [RESULT, 'Unit (optional)', true, 'form'],
  'lab.progesterone_result': [RESULT, 'Unit (optional)', true, 'form'],
  'test.pregnancy_result': [
    'Positive, Negative, Unknown, Not tested | Not applicable',
    '',
    false,
    'form',
  ],
  'assessment.antral_follicle_count': [TEXT, '', false, 'form'],
  'imaging.pcom_report': [FINDING, '', false, 'form'],
  'imaging.uterine_structural_report': [TEXT, '', false, 'form'],
  'other.information': ['Unknown, Not assessed', '', false, 'details'],
};
const FIELDS = Object.keys(FORMS);
const STATES: readonly InformationState[] = [
  'POSITIVE',
  'NEGATIVE',
  'UNKNOWN',
  'MISSING_NOT_RECORDED',
  'NOT_ASSESSED',
  'NOT_APPLICABLE',
];

describe('forms of the fields without investigation questions (TASK-056)', () => {
  let fixture: ComponentFixture<App>;
  let root: HTMLElement;
  let state: CaseState;
  const scrollIntoView = Element.prototype.scrollIntoView;

  beforeEach(async () => {
    // jsdom has no layout and does not implement this method.
    Element.prototype.scrollIntoView = () => undefined;
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(App);
    root = fixture.nativeElement as HTMLElement;
    state = TestBed.inject(CaseState);
    state.start(null);
    await fixture.whenStable();
  });
  afterEach(() => {
    Element.prototype.scrollIntoView = scrollIntoView;
    TestBed.inject(HttpTestingController).verify();
  });

  const text = (element: Element) => (element.textContent ?? '').replace(/\s+/g, ' ').trim();
  const form = () => root.querySelector('form')!;
  const field = (name: string) => form().querySelector<HTMLInputElement>(`[name="${name}"]`);
  const chosen = () =>
    form().querySelector<HTMLInputElement>('[name="state"]:checked')?.value ?? null;
  const records = () => state.current()!.records;
  const subjectOf = (key: string): SubjectKey => (key === DURATION ? 'couple' : 'female');

  async function press(name: string, within: Element = root): Promise<void> {
    [...within.querySelectorAll('button')]
      .find((item) => (item.ariaLabel ?? item.textContent!.trim()).startsWith(name))!
      .click();
    await fixture.whenStable();
  }
  async function add(key: string): Promise<void> {
    const section = root.querySelector(`section[aria-label="${SECTIONS[subjectOf(key)]}"]`)!;
    await press('Add information', section);
    [...section.querySelectorAll<HTMLButtonElement>('.picker button')]
      .find((item) => text(item.querySelector('strong')!) === inputDefinition(key).name)!
      .click();
    await fixture.whenStable();
  }
  async function type(name: string, value: string): Promise<void> {
    field(name)!.value = value;
    field(name)!.dispatchEvent(new Event('input'));
    field(name)!.dispatchEvent(new Event('change'));
    await fixture.whenStable();
  }
  async function choose(value: string, name = 'state'): Promise<void> {
    form().querySelector<HTMLInputElement>(`[name="${name}"][value="${value}"]`)!.click();
    await fixture.whenStable();
  }
  const confirm = () => press('Confirm', form());
  /** Opens this existing record for editing. */
  async function edit(key: string, content: Partial<RecordContent>): Promise<CaseRecord> {
    state.start(null);
    const { id: _, ...item } = record('', key, subjectOf(key), content);
    state.add(item);
    await fixture.whenStable();
    await press('Edit');
    return records()[0];
  }
  function sent(): InputDto {
    const { partnerOne, couple } = toRequest(state.current()!);
    return [...partnerOne.inputs, ...couple.inputs].at(-1)!;
  }

  it('covers all 24 fields and Other information (criterion 16)', () => {
    const simple = [...INPUTS.filter((input) => !isInvestigation(input)), OTHER_INFORMATION];
    expect(FIELDS).toEqual(simple.map(({ key }) => key));
    expect(FIELDS).toHaveLength(25);
  });

  it.each(FIELDS)(
    'asks only what fits the field, and selects nothing: %s (criteria 6, 16, 42)',
    async (key) => {
      await add(key);
      const [answers, unit, range, origin] = FORMS[key];
      const [main, more = ''] = answers.split(' | ');
      const labels = (inMore: boolean) =>
        [...form().querySelectorAll('[name="state"]')]
          .filter((item) => !!item.closest('details') === inMore)
          .map((item) => text(item.closest('label')!))
          .join(', ');
      expect(labels(false)).toBe(main);
      expect(labels(true)).toBe(more);
      expect(chosen()).toBeNull();
      expect(
        field('unit') ? text(field('unit')!.closest('label')!.querySelector('span')!) : '',
      ).toBe(unit);
      for (const name of ['rangeLow', 'rangeHigh', 'rangeText', 'rangeUnit']) {
        expect(field(name) !== null, name).toBe(range);
      }
      expect(field('origin')!.value).toBe('UNRESOLVED');
      expect(field('origin')!.closest('details') ? 'details' : 'form').toBe(origin);
      if (origin === 'details') expect(text(form())).toContain('(origin: Not established)');
      for (const name of ['applicability', 'performance', 'availability']) {
        expect(field(name)).toBeNull();
      }
      const classified = form().querySelector<HTMLInputElement>('[name="classification"]:checked');
      expect(classified?.value ?? '').toBe('');
      expect(text(form())).not.toMatch(
        /\b(graphs?|nodes?|mapp(ed|ing)|relationships?)\b|Nothing recorded|[A-Z]+_[A-Z]+|\w+\.\w+_/i,
      );
      expect([...form().querySelectorAll('details')].some((item) => item.open)).toBe(false);

      // An empty form creates no record (criterion 12).
      await confirm();
      expect(records()).toEqual([]);
      expect(form().querySelector('.problem')).not.toBeNull();
    },
  );

  it.each(FIELDS)('sends exactly the chosen answer: %s (criteria 5, 13)', async (key) => {
    await add(key);
    const offered = [...form().querySelectorAll<HTMLInputElement>('[name="state"]')].map(
      ({ value }) => value,
    );
    await press('Cancel', form());
    for (const answer of offered) {
      await add(key);
      await choose(answer);
      await confirm();
      expect(records().at(-1)).toEqual({
        ...emptyContent(),
        id: expect.any(String),
        concept: key,
        subject: subjectOf(key),
        state: answer,
        origin: 'UNRESOLVED',
      });
      expect(sent()).toEqual({
        id: expect.any(String),
        concept: key,
        state: answer,
        attribution: { subject: key === DURATION ? 'COUPLE' : 'PARTNER_ONE' },
        provenance: { origin: 'UNRESOLVED' },
      });
    }
    expect(records()).toHaveLength(offered.length);
  });

  it('records an age with one number and one confirmation (criterion 4)', async () => {
    await add(AGE);
    await type('entry', '29');
    expect(form().querySelector('[name="state"]')).toBeNull();
    await confirm();
    expect(sent()).toMatchObject({
      state: 'POSITIVE',
      value: 29,
      valueAsRecorded: '29',
      unit: 'years',
    });
    await add(AGE);
    await type('entry', 'about thirty');
    await confirm();
    expect(text(form())).toContain('Enter the age as a number, in years.');
    expect(field('entry')!.value).toBe('about thirty');
    expect(records()).toHaveLength(1);
  });

  it('records acne with one choice, and an origin the doctor chooses (criterion 5)', async () => {
    await add('symptom.acne');
    await choose('POSITIVE');
    await type('origin', 'CLINICIAN_OBSERVED');
    await confirm();
    expect(text(root.querySelector('article')!)).toMatch(/Present.*Observed by a clinician/);
  });

  it('needs a number and months or years for a duration (criterion 17)', async () => {
    await add(DURATION);
    expect(text(form())).toContain('It can lead to a question about the male partner’s semen');
    await type('entry', 'a while');
    await confirm();
    expect(text(form())).toContain('Enter a number, and choose months or years.');
    await type('entry', '14');
    await confirm();
    expect(text(form())).toContain('Choose months or years.');
    await type('unit', 'months');
    await type('context', 'since the wedding');
    await confirm();
    expect(sent()).toMatchObject({
      state: 'POSITIVE',
      value: 14,
      valueAsRecorded: '14',
      unit: 'months',
      provenance: { origin: 'UNRESOLVED', methodOrContext: 'since the wedding' },
    });
  });

  it('keeps the entry "14 months" as text until the doctor changes it (criteria 13, 17)', async () => {
    const before = await edit(DURATION, { state: 'POSITIVE', entry: '14 months' });
    expect(field('entry')!.value).toBe('14 months');
    expect(field('unit')!.value).toBe('');
    await type('context', 'changed');
    await confirm();
    expect(records()).toEqual([{ ...before, context: 'changed' }]);
    expect(sent().value).toBe('14 months');
    await press('Edit');
    await type('entry', '15 months');
    await confirm();
    expect(text(form())).toContain('Enter a number, and choose months or years.');
  });

  it('sets no classification, origin or negative finding by itself (criteria 6, 7)', async () => {
    for (const [key, entry] of [
      [LAB, 'low'],
      [LAB, '900'],
      ['history.menstrual_pattern', 'irregular'],
      ['history.menstrual_pattern', 'every 35 to 60 days'],
    ]) {
      await add(key);
      await type('entry', entry);
      if (key === LAB) {
        await type('unit', 'ng/mL');
        await type('rangeLow', '1');
        await type('rangeHigh', '4');
      }
      expect(chosen()).toBe('POSITIVE');
      await confirm();
      expect(records().at(-1)).toMatchObject({
        state: 'POSITIVE',
        entry,
        classification: null,
        origin: 'UNRESOLVED',
      });
    }
    await add('symptom.acne');
    await type('entry', 'no acne');
    expect(chosen()).toBeNull();
    await confirm();
    expect(text(form())).toContain('Enter the information or choose an answer.');
  });

  it('never replaces an answer the doctor chose, and asks about a contradiction (FCI-115, FCI-038)', async () => {
    await add(LAB);
    await choose('NOT_ASSESSED');
    await type('entry', '5');
    expect(chosen()).toBe('NOT_ASSESSED');
    await confirm();
    expect(text(form())).toContain('This state says that there is no result');
    expect(field('entry')!.value).toBe('5');
    // “Recorded” resolves it, and removing the value would as well.
    await choose('POSITIVE');
    await confirm();
    expect(records()[0]).toMatchObject({ state: 'POSITIVE', entry: '5' });

    await add(LAB);
    await type('entry', '5');
    await type('entry', '');
    expect(chosen()).toBeNull();
    await confirm();
    expect(text(form())).toContain('Enter the information or choose an answer.');
  });

  it('records a classification alone, and "Not tested" without an investigation (criterion 19)', async () => {
    await add(LAB);
    await choose('RAISED', 'classification');
    expect(chosen()).toBe('POSITIVE');
    await confirm();
    expect(sent()).toMatchObject({ state: 'POSITIVE', value: { classification: 'RAISED' } });
    await add(LAB);
    await choose('NOT_ASSESSED');
    await confirm();
    expect(records().map(({ concept }) => concept)).toEqual([LAB, LAB]);
    expect(sent()).not.toHaveProperty('investigationLifecycle');
    expect(text([...root.querySelectorAll('article')].at(-1)!)).toContain('Not tested');
  });

  it.each(FIELDS)(
    'keeps an existing record with any state and origin: %s (criterion 13)',
    async (key) => {
      const definition = inputDefinition(key);
      for (const state of STATES.filter(
        (item) => item !== 'NEGATIVE' || definition.allowsNegative,
      )) {
        const before = await edit(key, { state, origin: 'IMAGING_REPORTED' });
        // The state is shown, also if it is not offered for a new record.
        if (key !== AGE || state !== 'POSITIVE') {
          expect(chosen()).toBe(state);
          const label = form().querySelector('[name="state"]:checked')!.closest('label')!;
          expect(text(label)).toBe(stateLabel(definition, state));
          expect(label.closest('details')?.open ?? true).toBe(true);
        }
        expect(field('origin')!.value).toBe('IMAGING_REPORTED');
        await confirm();
        expect(records()).toEqual([before]);
        await press('Edit');
        await type('context', 'only this');
        await confirm();
        expect(records()).toEqual([{ ...before, context: 'only this' }]);
      }
    },
  );

  it('sets the state of an existing record again only for a new value (Section 4.4)', async () => {
    const before = await edit(LAB, { state: 'MISSING_NOT_RECORDED' });
    await type('origin', 'LABORATORY_REPORTED');
    await type('unit', 'ng/mL');
    expect(chosen()).toBe('MISSING_NOT_RECORDED');
    await type('entry', '5');
    expect(chosen()).toBe('POSITIVE');
    await type('entry', '');
    expect(chosen()).toBe('MISSING_NOT_RECORDED');
    await press('Cancel', form());
    await press('Discard changes');
    expect(records()).toEqual([before]);

    // An answer beside a text was the doctor's choice, so correcting the text keeps it.
    await edit('other.information', { state: 'UNKNOWN', entry: 'family histroy' });
    await type('entry', 'family history');
    await confirm();
    expect(records()[0]).toMatchObject({ state: 'UNKNOWN', entry: 'family history' });
  });

  it('opens what an existing record contains, and keeps every unchanged field (FCI-090)', async () => {
    const content = {
      state: 'POSITIVE',
      entry: '5.20',
      unit: 'ng/mL',
      rangeLow: '1.0',
      rangeUnit: 'µg/L',
      rangeText: 'adult',
      classification: 'RAISED',
      classificationOrigin: 'CLINICIAN_OBSERVED',
      origin: 'LABORATORY_REPORTED',
      sourceDescription: 'letter',
      context: 'morning',
    } as const;
    const before = await edit(LAB, content);
    for (const name of ['rangeUnit', 'classificationOrigin', 'sourceDescription', 'context']) {
      expect(field(name)!.value).toBe((content as Record<string, string>)[name]);
      expect(field(name)!.closest('details')!.open).toBe(true);
    }
    await type('entry', '5.30');
    await confirm();
    expect(records()).toEqual([{ ...before, entry: '5.30' }]);
  });

  it('says for body weight which fact to write, and never reads it (Section 8)', async () => {
    await add(WEIGHT);
    expect(text(form())).toContain(
      'Write which one this is, for example BMI 31, 72 kg or gaining weight.',
    );
    await type('entry', 'BMI 31');
    await confirm();
    expect(sent()).toMatchObject({ state: 'POSITIVE', value: 'BMI 31' });
    expect(sent()).not.toHaveProperty('unit');
  });
});
