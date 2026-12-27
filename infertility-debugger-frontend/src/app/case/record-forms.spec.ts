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
const LAB = 'lab.prolactin_result';
const SECTIONS = { female: 'Female partner', male: 'Male partner', couple: 'Couple' } as const;

/**
 * The guided input amendment, Sections 4 and 6, written out again: the answers, the kind of entry,
 * the units offered, whether the origin is asked in the form, and whether there is a note. The
 * classifications are compared in `input-catalog.spec.ts`.
 */
type Form = readonly [
  answers: string,
  entry: '' | 'number' | 'laboratory' | 'cycles' | 'text',
  units: string,
  origin: 'form' | 'details',
  note: boolean,
];
const FORMS: Readonly<Record<string, Form>> = {
  'history.menstrual_pattern': ['Unknown', 'cycles', '', 'details', true],
  'history.chlamydia_treatment': ['Yes, No, Unknown', '', '', 'details', true],
  'history.ectopic_pregnancy': ['Yes, No, Unknown', '', '', 'details', true],
  'symptom.dysmenorrhea': ['Yes, No, Unknown, Not applicable', '', '', 'details', true],
  'symptom.deep_dyspareunia': ['Yes, No, Unknown, Not applicable', '', '', 'details', true],
  'symptom.galactorrhea': ['Yes, No, Unknown', '', '', 'form', true],
  'symptom.acne': ['Yes, No, Unknown', '', '', 'form', true],
  'symptom.hirsutism': ['Yes, No, Unknown', '', '', 'form', true],
  'person.age': ['', 'number', '', 'details', false],
  'couple.trying_duration': ['Unknown', 'number', 'months, years', 'details', false],
  'context.bmi': ['Unknown', 'number', '', 'form', false],
  'context.weight': ['Unknown', 'number', 'kg, lb', 'form', false],
  'context.weight_change': ['Unknown', '', '', 'form', true],
  'context.reported_diet_exercise_training': ['', 'text', '', 'details', false],
  'lab.lh_result': ['Not tested, Unknown', 'laboratory', 'IU/L, mIU/mL, Other', 'form', false],
  'lab.fsh_result': ['Not tested, Unknown', 'laboratory', 'IU/L, mIU/mL, Other', 'form', false],
  'lab.estradiol_result': [
    'Not tested, Unknown',
    'laboratory',
    'pg/mL, pmol/L, Other',
    'form',
    false,
  ],
  'lab.amh_result': ['Not tested, Unknown', 'laboratory', 'ng/mL, pmol/L, Other', 'form', false],
  'lab.prolactin_result': [
    'Not tested, Unknown',
    'laboratory',
    'ng/mL, µg/L, mIU/L, Other',
    'form',
    false,
  ],
  'lab.tsh_result': ['Not tested, Unknown', 'laboratory', 'µU/mL, mIU/L, Other', 'form', false],
  'lab.testosterone_result': [
    'Not tested, Unknown',
    'laboratory',
    'ng/dL, nmol/L, Other',
    'form',
    false,
  ],
  'lab.progesterone_result': [
    'Not tested, Unknown',
    'laboratory',
    'ng/mL, nmol/L, Other',
    'form',
    false,
  ],
  'test.pregnancy_result': ['Positive, Negative, Unknown', '', '', 'form', true],
  'assessment.antral_follicle_count': ['Unknown', 'number', '', 'form', true],
  'imaging.pcom_report': ['Present, Absent, Unclear', '', '', 'form', true],
  'imaging.uterine_structural_report': ['', '', '', 'form', true],
  'other.information': ['', 'text', '', 'details', false],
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
  const options = (name: string) =>
    [...form().querySelectorAll(`[name="${name}"] option`)].map(text);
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

  it('covers all 26 fields and Other information (criterion 16)', () => {
    const simple = [...INPUTS.filter((input) => !isInvestigation(input)), OTHER_INFORMATION];
    expect(FIELDS).toEqual(simple.map(({ key }) => key));
    expect(FIELDS).toHaveLength(27);
  });

  it.each(FIELDS)(
    'asks only what fits the field, and selects nothing: %s (criteria 6, 16, 42)',
    async (key) => {
      await add(key);
      const [answers, entry, units, origin, note] = FORMS[key];
      const labels = [...form().querySelectorAll('[name="state"]')].map((item) =>
        text(item.closest('label')!),
      );
      expect(labels.join(', ')).toBe(answers);
      expect(chosen()).toBeNull();
      expect(field('entry')?.getAttribute('role') ?? field('entry')?.tagName).toBe(
        { '': undefined, cycles: undefined, text: 'TEXTAREA' }[entry as string] ??
          (['number', 'laboratory'].includes(entry) ? 'spinbutton' : undefined),
      );
      expect(field('shortestCycle') !== null).toBe(entry === 'cycles');
      for (const name of ['comparator', 'rangeLow', 'rangeHigh', 'rangeUnit']) {
        expect(field(name) !== null, name).toBe(entry === 'laboratory');
      }
      expect(field('rangeText')).toBeNull();
      const offered = units ? ['Choose unit', ...units.split(', ')] : [];
      expect(options('unit')).toEqual(offered);
      if (entry === 'laboratory') {
        expect(options('rangeUnit')).toEqual(offered);
        expect(options('comparator')).toEqual(['Exactly', 'Less than', 'More than']);
      }
      for (const name of ['unit', 'rangeUnit', 'comparator']) {
        expect(field(name)?.value ?? '').toBe('');
      }
      expect(field('note') !== null).toBe(note);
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
    // Her age is recorded once, so the record opens. Letters are not taken over.
    await type('entry', 'about thirty');
    expect(field('entry')!.value).toBe('29');
    await type('entry', '');
    await confirm();
    expect(text(form())).toContain('Enter the age as a number, in years.');
    expect(records()).toHaveLength(1);
  });

  it('records acne with one choice, and an origin the doctor chooses (criterion 5)', async () => {
    await add('symptom.acne');
    await choose('POSITIVE');
    await type('origin', 'CLINICIAN_OBSERVED');
    await confirm();
    expect(text(root.querySelector('article')!)).toMatch(/Acne: Yes.*Observed by a clinician/);
  });

  it('needs a number and months or years for a duration (criterion 17)', async () => {
    await add(DURATION);
    expect(text(form())).toContain('It can lead to a question about the male partner’s semen');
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

  it('sets no classification, origin or negative finding by itself (criteria 6, 7)', async () => {
    await add(LAB);
    await type('entry', '900');
    await type('unit', 'ng/mL');
    await type('rangeLow', '1');
    await type('rangeHigh', '4');
    expect(chosen()).toBe('POSITIVE');
    await confirm();
    await add('history.menstrual_pattern');
    await type('shortestCycle', '35');
    await type('longestCycle', '60');
    expect(chosen()).toBe('POSITIVE');
    expect(text(form())).not.toMatch(/\b(21|35|24|38) days/);
    await confirm();
    expect(records()).toHaveLength(2);
    for (const item of records()) {
      expect(item).toMatchObject({
        state: 'POSITIVE',
        classification: null,
        origin: 'UNRESOLVED',
      });
    }
    await add('symptom.acne');
    await type('note', 'no acne');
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
        // Without another answer, “Recorded” alone is no choice.
        if (FORMS[key][0] || state !== 'POSITIVE') {
          expect(chosen()).toBe(state);
          const label = form().querySelector('[name="state"]:checked')!.closest('label')!;
          expect(text(label)).toBe(stateLabel(definition, state));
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
      originalWording: 'raised',
      note: 'repeated',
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
    // The original wording is shown, and nothing can change it (GDI-005).
    expect(text(form().querySelector('.wording')!)).toBe('Original wording: “raised”');
    expect(
      [...form().querySelectorAll('input, textarea')].some((item) =>
        ['raised'].includes((item as HTMLInputElement).value),
      ),
    ).toBe(false);
    await type('entry', '5.30');
    await confirm();
    expect(records()).toEqual([{ ...before, entry: '5.30' }]);
  });

  it('keeps BMI, weight and weight change apart (criterion 11)', async () => {
    await add('context.bmi');
    await type('entry', '31');
    await confirm();
    expect(sent()).toMatchObject({ state: 'POSITIVE', value: 31, unit: 'kg/m²' });
    await add('context.weight');
    await type('entry', '72,5');
    await confirm();
    expect(text(form())).toContain('Choose the unit.');
    await type('unit', 'kg');
    await confirm();
    expect(sent()).toMatchObject({ value: 72.5, valueAsRecorded: '72,5', unit: 'kg' });
    await add('context.weight_change');
    await choose('LOSS', 'classification');
    await confirm();
    expect(sent()).toMatchObject({ value: { classification: 'LOSS' } });
    expect([...root.querySelectorAll('.record-title')].map(text)).toEqual([
      'BMI: 31 kg/m²',
      'Weight: 72,5 kg',
      'Weight change: Loss',
    ]);
  });

  describe('number and unit fields (guided input amendment, criteria 2, 5 to 7)', () => {
    const NUMBERS = FIELDS.filter((key) => ['number', 'laboratory'].includes(FORMS[key][1]));
    const key = async (name: string) => {
      const event = new KeyboardEvent('keydown', { key: name, cancelable: true });
      field('entry')!.dispatchEvent(event);
      await fixture.whenStable();
      return event;
    };

    const STARTS: Readonly<Record<string, string>> = {
      [AGE]: '18',
      'context.bmi': '20',
      'context.weight': '60',
    };

    it.each(Object.entries(STARTS))(
      'begin an empty %s at %s only with a step (CFC-001, CFC-002)',
      async (input, start) => {
        await add(input);
        for (const direction of ['Increase', 'Decrease']) {
          expect(field('entry')!.value).toBe('');
          await press(direction, form());
          expect(field('entry')!.value).toBe(start);
          await type('entry', '');
        }
        await confirm();
        expect(records()).toHaveLength(0);
      },
    );

    it('begin a weight in pounds at 130', async () => {
      await add('context.weight');
      await type('unit', 'lb');
      await press('Increase', form());
      expect(field('entry')!.value).toBe('130');
    });

    it.each(NUMBERS)('take no letters, and step with buttons and arrow keys: %s', async (input) => {
      await add(input);
      for (const letters of ['abc', '12a', '-5', '1e3', '<5']) {
        await type('entry', letters);
        expect(field('entry')!.value).toBe('');
      }
      const first = input === AGE ? 10 : FORMS[input][1] === 'laboratory' ? 0 : 1;
      const lowest = input === 'assessment.antral_follicle_count' ? 0 : first;
      // The start values of CFC-001 are tested below.
      if (input in STARTS) await type('entry', String(lowest));
      else await press('Increase', form());
      expect(field('entry')!.value).toBe(String(lowest));
      expect((await key('ArrowUp')).defaultPrevented).toBe(true);
      expect(field('entry')!.value).toBe(String(lowest + 1));
      await key('ArrowDown');
      await key('ArrowDown');
      await press('Decrease', form());
      expect(field('entry')!.value).toBe(String(lowest));
      expect(field('entry')!.getAttribute('aria-valuenow')).toBe(String(lowest));
      expect(field('entry')!.type).toBe('text');
      expect(field('entry')!.ariaLabel).not.toBe('');
      // Letters do not remove what stands there.
      await type('entry', `${lowest}x`);
      expect(field('entry')!.value).toBe(String(lowest));
    });

    it('never change with the mouse wheel (GDI-012)', async () => {
      await add(LAB);
      await type('entry', '5.20');
      field('entry')!.focus();
      for (const deltaY of [100, -100]) {
        const wheel = new WheelEvent('wheel', { deltaY, bubbles: true, cancelable: true });
        field('entry')!.dispatchEvent(wheel);
        await fixture.whenStable();
        // The page still scrolls.
        expect(wheel.defaultPrevented).toBe(false);
        expect(field('entry')!.value).toBe('5.20');
      }
    });

    it('stop at the limits, also with the unit that sets them (GDI-011)', async () => {
      await add(AGE);
      await type('entry', '99.5');
      await key('ArrowUp');
      await key('ArrowUp');
      expect(field('entry')!.value).toBe('100.0');
      await press('Cancel', form());
      await press('Discard changes');
      await add(DURATION);
      await type('unit', 'years');
      await type('entry', '30');
      await key('ArrowUp');
      expect(field('entry')!.value).toBe('30');
      await type('unit', 'months');
      await key('ArrowUp');
      expect(field('entry')!.value).toBe('31');
    });

    it('keep a number outside the limits visible, and refuse it (GDI-013)', async () => {
      await add('person.age');
      for (const entry of ['9.9', '100.1']) {
        await type('entry', entry);
        await confirm();
        expect(text(form().querySelector('[role="alert"]')!)).toBe(
          'Enter a number from 10 to 100 years.',
        );
        expect(field('entry')!.value).toBe(entry);
      }
      await type('entry', '17.9');
      await confirm();
      expect(sent()).toMatchObject({ value: 17.9, valueAsRecorded: '17.9' });
    });

    it('step a laboratory number in its last decimal place, and keep it as entered', async () => {
      await add(LAB);
      await type('entry', '5,20');
      await key('ArrowUp');
      expect(field('entry')!.value).toBe('5,21');
      await key('ArrowDown');
      await confirm();
      expect(sent()).toMatchObject({ value: 5.2, valueAsRecorded: '5,20' });
    });

    it('need the text of another unit, and change no unit (GDI-023, GDI-024)', async () => {
      await add(LAB);
      await type('entry', '5');
      await type('unit', 'other');
      await confirm();
      expect(text(form())).toContain('Enter the unit, or choose one from the list.');
      await type('unitText', 'ug/l');
      await confirm();
      expect(sent()).toMatchObject({ value: 5, unit: 'ug/l' });
      await press('Edit');
      expect([field('unit')!.value, field('unitText')!.value]).toEqual(['other', 'ug/l']);
      await type('unit', 'µg/L');
      expect(field('unitText')).toBeNull();
      expect(field('entry')!.value).toBe('5');
      await confirm();
      expect(sent()).toMatchObject({ value: 5, unit: 'µg/L' });
    });

    it('record a comparator, a number and a classification apart (GDI-020 to GDI-022)', async () => {
      await add('lab.estradiol_result');
      await type('comparator', 'LESS_THAN');
      await confirm();
      expect(text(form())).toContain('Enter the information or choose an answer.');
      await type('entry', '20');
      await type('unit', 'pg/mL');
      await confirm();
      expect(text(root.querySelector('.record-title')!)).toBe(
        'Estradiol result: less than 20 pg/mL, not classified yet',
      );
      expect(sent().value).toEqual({
        reportedDetails: '20',
        reportedValue: 20,
        comparator: 'LESS_THAN',
      });
      await press('Edit');
      await choose('LOW', 'classification');
      await confirm();
      expect(records()[0]).toMatchObject({ entry: '20', comparator: 'LESS_THAN' });
      await press('Edit');
      await type('entry', '');
      await type('comparator', '');
      await confirm();
      expect(sent().value).toEqual({ classification: 'LOW' });
    });
  });

  it('keeps the situations of Section 2 apart, on the card and in the request (criterion 9)', async () => {
    const titles = async (input: string, content: Partial<RecordContent>) => {
      state.start(null);
      const { id: _, ...item } = record('', input, 'female', content);
      state.add(item);
      await fixture.whenStable();
      return text(root.querySelector('.record-title')!);
    };
    const words = { state: 'POSITIVE', originalWording: 'normal' } as const;
    const seen = [
      await titles('lab.tsh_result', words),
      await titles('lab.tsh_result', { state: 'UNKNOWN' }),
      await titles('lab.tsh_result', { state: 'NOT_ASSESSED' }),
      await titles('investigation.tubal_patency_assessment', {
        state: 'POSITIVE',
        classification: 'UNCLEAR',
      }),
      await titles('investigation.tubal_patency_assessment', {
        state: 'MISSING_NOT_RECORDED',
        performance: 'PERFORMED',
      }),
      await titles('investigation.pelvic_ultrasound', {
        state: 'MISSING_NOT_RECORDED',
        performance: 'PERFORMED',
      }),
      await titles('imaging.pcom_report', { state: 'UNKNOWN' }),
      await titles('symptom.dysmenorrhea', { state: 'NOT_APPLICABLE' }),
      await titles('history.menstrual_pattern', {
        state: 'POSITIVE',
        classification: 'OTHER_OR_AMBIGUOUS',
      }),
      // No evaluation needs the choice of progesterone, so it is not missed.
      await titles('lab.progesterone_result', { state: 'POSITIVE', entry: '12', unit: 'ng/mL' }),
    ];
    expect(seen).toEqual([
      'TSH result: not classified yet',
      'TSH result: Unknown',
      'TSH result: Not tested',
      'Tubal patency assessment: Unclear',
      'Tubal patency assessment: performed, no result recorded',
      'Pelvic ultrasound: performed',
      'Polycystic ovarian morphology: Unclear',
      'Painful periods (dysmenorrhea): Not applicable',
      'Menstrual pattern: Other or ambiguous',
      'Progesterone result: 12 ng/mL',
    ]);
  });

  it('takes a chosen or removed classification of an existing record as its answer (GDI-001)', async () => {
    await add('lab.tsh_result');
    await choose('UNKNOWN');
    await confirm();
    expect(sent()).toMatchObject({ state: 'UNKNOWN' });
    await press('Edit');
    await choose('RAISED', 'classification');
    await confirm();
    expect(sent()).toMatchObject({ state: 'POSITIVE', value: { classification: 'RAISED' } });
    await press('Edit');
    await choose('', 'classification');
    await confirm();
    // Nothing is left that could be recorded.
    expect(text(form())).toContain('Enter the information or choose an answer.');
  });

  it('shows the note and the original wording below the answer, and never as an answer (GDI-031)', async () => {
    await add('symptom.acne');
    await choose('NEGATIVE');
    await type('note', 'severe acne, raised');
    await confirm();
    expect(text(root.querySelector('.record-title')!)).toBe('Acne: No');
    expect(text(root.querySelector('article .wording')!)).toBe('Note: severe acne, raised');
    expect(sent()).toMatchObject({ state: 'NEGATIVE', note: 'severe acne, raised' });
    expect(sent()).not.toHaveProperty('value');
  });
});
