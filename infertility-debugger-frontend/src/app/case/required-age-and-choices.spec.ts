import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import type { ComponentFixture } from '@angular/core/testing';
import { TestBed } from '@angular/core/testing';

import { requiredAge } from '../../testing/scenarios';
import type { AssessmentRequest, InputDto } from '../api/contract';
import { App } from '../app';
import type { SubjectKey } from '../model/case';
import { classificationOptions } from '../model/case';
import { INPUTS, inputDefinition, isInvestigation } from '../model/input-catalog';
import { CaseState } from './case-state';

const W15 = 'Enter the age of the Female partner to start the assessment.';
const SECTIONS = { female: 'Female partner', male: 'Male partner', couple: 'Couple' } as const;
const TUBAL = 'investigation.tubal_patency_assessment';
const SEMEN = 'investigation.semen_analysis';
const subjectOf = (key: string): SubjectKey => (key === SEMEN ? 'male' : 'female');
const CLASSIFIED = INPUTS.filter((input) => classificationOptions(input).length > 0);
const CHOICES = CLASSIFIED.flatMap((input) =>
  classificationOptions(input).map(([value, label]) => [input.key, value, label] as const),
);

/** The required age, the new choices and the two new investigations (TASK-065). */
describe('required age and recorded classifications (TASK-065)', () => {
  let fixture: ComponentFixture<App>;
  let root: HTMLElement;
  let http: HttpTestingController;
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
    document.body.append(root);
    http = TestBed.inject(HttpTestingController);
    state = TestBed.inject(CaseState);
    state.start(null);
    await fixture.whenStable();
  });
  afterEach(() => {
    Element.prototype.scrollIntoView = scrollIntoView;
    root.remove();
    http.verify();
  });

  const text = (element: Element) => (element.textContent ?? '').replace(/\s+/g, ' ').trim();
  const section = (subject: SubjectKey) =>
    root.querySelector(`section[aria-label="${SECTIONS[subject]}"]`)!;
  const cards = (subject: SubjectKey) => [...section(subject).querySelectorAll('article')];
  const form = () => root.querySelector('form')!;
  const field = (name: string) => form().querySelector<HTMLInputElement>(`[name="${name}"]`);
  const labelOf = (control: Element) => text(control.closest('label')!.querySelector('span')!);
  const records = () => state.current()!.records;
  const named = (name: string, within: Element = root) =>
    [...within.querySelectorAll('button')].filter((item) =>
      (item.ariaLabel ?? item.textContent!.trim()).startsWith(name),
    );

  async function press(name: string, within?: Element): Promise<void> {
    named(name, within)[0].click();
    await fixture.whenStable();
  }
  async function add(key: string, subject: SubjectKey = subjectOf(key)): Promise<void> {
    await press('Add information', section(subject));
    [...section(subject).querySelectorAll<HTMLButtonElement>('.picker button')]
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
  async function classify(value: string): Promise<void> {
    form().querySelector<HTMLInputElement>(`[name="classification"][value="${value}"]`)!.click();
    await fixture.whenStable();
  }
  const classification = () =>
    form().querySelector<HTMLInputElement>('[name="classification"]:checked')?.value ?? null;
  const confirm = () => press('Confirm', form());
  /** The only request since the last one, answered with a failure so that nothing is shown. */
  async function sent(): Promise<AssessmentRequest> {
    const request = http.expectOne(() => true);
    request.error(new ProgressEvent('error'));
    await fixture.whenStable();
    return request.request.body as AssessmentRequest;
  }
  const inputs = ({ partnerOne, partnerTwo }: AssessmentRequest): InputDto[] => [
    ...partnerOne.inputs,
    ...partnerTwo.inputs,
  ];
  async function reject(...errors: object[]): Promise<void> {
    http
      .expectOne(() => true)
      .flush(
        { code: 'VALIDATION_FAILED', message: '', errors },
        { status: 400, statusText: 'Bad Request' },
      );
    await fixture.whenStable();
  }

  describe('the age of the Female partner (criteria 1, 2)', () => {
    it('is named when missing, leads to its field, and nothing is sent', async () => {
      expect(text(root)).toContain(W15);
      for (const [action, screen] of [
        ['Assess this case', 'Case information'],
        ['Enter the age', 'Case information'],
        ['Assess this case', 'Results'],
        ['Enter the age', 'Results'],
      ]) {
        await press(screen);
        await press(action);
        http.expectNone(() => true);
        expect(root.querySelectorAll('form')).toHaveLength(1);
        expect(section('female').contains(form())).toBe(true);
        const age = field('entry')!;
        expect(document.activeElement).toBe(age);
        expect(labelOf(age)).toBe('Age in years (required)');
        expect(age.getAttribute('aria-required')).toBe('true');
        expect(text(root.querySelector(`#${age.getAttribute('aria-describedby')}`)!)).toBe(W15);
        expect(age.value).toBe('');
        // It decides which PCOS criteria apply, so the form must not call it unused.
        expect(text(form())).not.toContain('does not use it');
        expect(form().querySelector('[name="state"]')).toBeNull();
      }
      await type('entry', '29');
      await confirm();
      expect(text(root)).not.toContain(W15);
      expect(document.activeElement).toBe(cards('female')[0]);
      http.expectNone(() => true);
      await press('Assess this case');
      expect(inputs(await sent())).toEqual([
        {
          id: expect.any(String),
          concept: 'person.age',
          state: 'POSITIVE',
          value: 29,
          valueAsRecorded: '29',
          unit: 'years',
          attribution: { subject: 'PARTNER_ONE' },
          provenance: { origin: 'UNRESOLVED' },
        },
      ]);
    });

    it.each([
      ['', 'Enter the age as a number, in years.'],
      ['about thirty', 'Enter the age as a number, in years.'],
      ['0', 'Enter an age greater than 0, in years.'],
      ['-5', 'Enter an age greater than 0, in years.'],
      ['1,234', 'This could be read as two different numbers.'],
    ])('is not confirmed as "%s", and the entry stays', async (entry, message) => {
      await press('Enter the age');
      await type('entry', entry);
      await confirm();
      expect(text(form().querySelector('[role="alert"]')!)).toContain(message);
      expect(field('entry')!.value).toBe(entry);
      expect(records()).toEqual([]);
      expect(text(root)).toContain(W15);
    });

    it('does not depend on the order, and the age of the Male partner stays optional', async () => {
      await add('symptom.acne');
      await press('Cancel', form());
      await add('person.age', 'male');
      expect(labelOf(field('entry')!)).toBe('Age of the Male partner in years (optional)');
      expect(field('entry')!.getAttribute('aria-required')).toBeNull();
      expect(text(form())).toContain('This version does not use it');
      expect(field('entry')!.getAttribute('aria-describedby')).toBeNull();
      await type('entry', '41');
      await confirm();
      expect(text(root)).toContain(W15);
      await press('Assess this case');
      http.expectNone(() => true);
      await type('entry', '29');
      await confirm();
      // His age behaves like any other record.
      expect(cards('male')[0].querySelectorAll('button')).toHaveLength(2);
      await press('Remove', cards('male')[0]);
      await press('Remove', root.querySelector('.dialog')!);
      expect(records().map(({ subject }) => subject)).toEqual(['female']);
      await press('Assess this case');
      expect((await sent()).partnerTwo.inputs).toEqual([]);
    });

    it('is one record that can be edited, but not added twice or removed', async () => {
      state.start(1);
      await fixture.whenStable();
      const before = records();
      expect(named('Remove Age, Female partner')).toEqual([]);
      expect(named('Edit Age, Female partner')).toHaveLength(1);
      await add('person.age');
      // The existing record opens. No second one is created.
      expect(text(form().querySelector('h4')!)).toBe('Edit: Age');
      expect(text(form())).not.toContain('already recorded');
      expect(field('entry')!.value).toBe(before[0].entry);
      await type('entry', '');
      await confirm();
      expect(records()).toBe(before);
      await type('entry', '17.5');
      await confirm();
      expect(records()).toEqual([
        { ...before[0], entry: '17.5', unit: 'years' },
        ...before.slice(1),
      ]);
      await press('Assess this case');
      expect((await sent()).partnerOne.inputs[0]).toMatchObject({ value: 17.5, unit: 'years' });
    });

    it('says in the list of inputs which one is required', async () => {
      const marked = async (subject: SubjectKey) => {
        await press('Add information', section(subject));
        return [...root.querySelectorAll('.picker button')]
          .filter((item) => text(item).includes('Required for the assessment.'))
          .map((item) => text(item.querySelector('strong')!));
      };
      expect(await marked('female')).toEqual(['Age']);
      expect(await marked('male')).toEqual([]);
      expect(await marked('couple')).toEqual([]);
    });

    it('asks about an unfinished edit before it leads to the age', async () => {
      await add('symptom.acne');
      await type('entry', 'unfinished');
      await press('Assess this case');
      await press('Cancel', root.querySelector('.dialog')!);
      expect(field('entry')!.value).toBe('unfinished');
      await press('Assess this case');
      await press('Discard changes');
      expect(labelOf(field('entry')!)).toBe('Age in years (required)');
    });
  });

  describe('errors about the age (criterion 8)', () => {
    const error = { inputId: null, rule: null, message: 'ignored' };

    it('AGE_REQUIRED leads to the field, and entered data are kept', async () => {
      state.start(1);
      await fixture.whenStable();
      const before = records();
      await press('Assess this case');
      await reject({ ...error, code: 'AGE_REQUIRED', path: '/partnerOne/inputs' });
      await press('Case information');
      const list = root.querySelector('section.failure')!;
      expect(text(list)).toContain(`Age (Female partner): ${W15}`);
      expect(text(list)).not.toMatch(/AGE_|ignored|whole/);
      await press('Go to this record', list);
      expect(text(form().querySelector('h4')!)).toBe('Edit: Age');
      expect(text(form())).toContain(W15);
      expect(records()).toBe(before);
    });

    it('AGE_NOT_UNIQUE leads to the record, and lets the doctor remove one of the two', async () => {
      // The forms never create this. It is handled in case the application receives it.
      state.add(requiredAge('29'));
      state.add(requiredAge('30'));
      await fixture.whenStable();
      await press('Assess this case');
      const { id } = records()[1];
      await reject({
        ...error,
        code: 'AGE_NOT_UNIQUE',
        path: '/partnerOne/inputs/1',
        inputId: id,
      });
      await press('Case information');
      expect(text(root.querySelector('section.failure')!)).toContain(
        'The Female partner can have only one age.',
      );
      await press('Go to this record');
      expect(field('entry')!.value).toBe('30');
      expect(text(form())).toContain('Keep the right one and remove the other.');
      await press('Cancel', form());
      await press('Remove', cards('female')[1]);
      await press('Remove', root.querySelector('.dialog')!);
      expect((await sent()).partnerOne.inputs).toHaveLength(1);
      expect(named('Remove Age')).toEqual([]);
    });
  });

  describe('recorded classifications (criteria 4 to 7)', () => {
    beforeEach(async () => {
      state.add(requiredAge());
      await fixture.whenStable();
    });

    it.each(CHOICES)('sends %s as %s for “%s”, only when chosen', async (key, value, label) => {
      const { entry: kind } = inputDefinition(key);
      const entry = kind === 'number' ? '6.10' : 'as reported';
      await add(key);
      await type('entry', entry);
      // Nothing is preselected, whatever is entered.
      expect(classification()).toBe('');
      await classify(value);
      const chosen = form().querySelector('[name="classification"]:checked')!.closest('label')!;
      expect(text(chosen)).toBe(label);
      await confirm();
      const card = cards(subjectOf(key)).at(-1)!;
      expect(text(card)).toContain(`Classification as recorded ${label}`);
      await press('Assess this case');
      const input = inputs(await sent()).find(({ concept }) => concept === key)!;
      expect(input.state).toBe('POSITIVE');
      expect(input).not.toHaveProperty('valueAsRecorded');
      expect(input).not.toHaveProperty('investigationLifecycle');
      expect(input.value).toEqual({
        reportedDetails: entry,
        ...(kind === 'number' && { reportedValue: 6.1 }),
        classification: value,
      });
    });

    it.each([
      [TUBAL, 'tubes open'],
      [SEMEN, 'normal'],
      ['imaging.uterine_structural_report', 'large fibroid, normal cavity'],
      ['lab.tsh_result', 'raised'],
      ['history.menstrual_pattern', 'irregular'],
    ])('keeps %s Not classified, and different from Unclear', async (key, entry) => {
      await add(key);
      await type('entry', entry);
      await confirm();
      expect(text(cards(subjectOf(key)).at(-1)!)).toContain(
        'Classification as recorded Not classified',
      );
      await press('Assess this case');
      const { value } = inputs(await sent()).find(({ concept }) => concept === key)!;
      expect(JSON.stringify(value)).not.toContain('classification');
      expect(JSON.stringify(value)).toContain(entry);
    });

    it.each([TUBAL, SEMEN])(
      'offers the classification of %s only with a result, in the same record',
      async (key) => {
        await add(key);
        expect(classification()).toBeNull();
        await type('performance', 'PERFORMED');
        expect(classification()).toBeNull();
        await type('entry', 'as reported');
        expect(classification()).toBe('');
        expect(text(form())).toContain('How was this result described?');
        await type('entry', ' ');
        expect(classification()).toBeNull();
        await type('entry', 'as reported');
        await classify('UNCLEAR');
        // Without the result, the choice stays visible and is not dropped or sent alone.
        await type('entry', '');
        expect(classification()).toBe('UNCLEAR');
        await confirm();
        expect(text(form())).toContain('A classification needs the result it describes.');
        expect(records()).toHaveLength(1);
        await type('entry', 'as reported');
        await confirm();
        expect(records()).toHaveLength(2);
        expect(records()[1]).toMatchObject({
          concept: key,
          performance: 'PERFORMED',
          classification: 'UNCLEAR',
          state: 'POSITIVE',
        });
      },
    );

    it('explains the choice without a threshold (FCI-056)', async () => {
      await add('lab.tsh_result');
      expect(text(form())).toContain(
        'Choose what the laboratory or clinician reported. If you choose nothing, the application may use the comparison with the entered range. This choice is not a diagnosis.',
      );
      await press('Cancel', form());
      await add('imaging.uterine_structural_report');
      expect(text(form())).toContain('How was this result described?');
      expect(text(form())).not.toContain('entered range');
      for (const [, label] of classificationOptions(inputDefinition(TUBAL))) {
        expect(label).not.toMatch(/\d|normal/i);
      }
    });

    it('enters, corrects, replaces and removes a result, with one request each', async () => {
      await press('Assess this case');
      await sent();
      await press('Case information');
      const tubal = (request: AssessmentRequest) => {
        expect(request.partnerOne.inputs[0].concept).toBe('person.age');
        return request.partnerOne.inputs.find(({ concept }) => concept === TUBAL);
      };
      await add(TUBAL);
      await type('entry', 'both blocked');
      await classify('BOTH_SIDES_BLOCKED');
      http.expectNone(() => true);
      await confirm();
      expect(tubal(await sent())!.value).toEqual({
        reportedDetails: 'both blocked',
        classification: 'BOTH_SIDES_BLOCKED',
      });

      await press('Edit Tubal');
      expect(classification()).toBe('BOTH_SIDES_BLOCKED');
      await classify('OPEN');
      await confirm();
      expect(tubal(await sent())!.value).toEqual({
        reportedDetails: 'both blocked',
        classification: 'OPEN',
      });

      await press('Edit Tubal');
      await type('entry', 'repeated: open');
      await classify('');
      await confirm();
      expect(tubal(await sent())!.value).toBe('repeated: open');

      await press('Remove Tubal');
      await press('Remove', root.querySelector('.dialog')!);
      expect(tubal(await sent())).toBeUndefined();
    });
  });

  it.each([
    ['investigation.gonadotropin_measurement', 'FSH and LH measurement'],
    ['investigation.hydroxyprogesterone_measurement', '17-hydroxyprogesterone measurement'],
  ])(
    'records the new investigation %s for the Female partner only (criterion 3)',
    async (key, name) => {
      state.add(requiredAge());
      await fixture.whenStable();
      expect(inputDefinition(key).name).toBe(name);
      expect(isInvestigation(inputDefinition(key))).toBe(true);
      await press('Add information', section('male'));
      expect([...root.querySelectorAll('.picker strong')].map(text)).not.toContain(name);
      await add(key);
      expect([field('applicability')!.value, field('performance')!.value]).toEqual(['', '']);
      await type('performance', 'NOT_PERFORMED');
      await confirm();
      await press('Assess this case');
      expect(inputs(await sent()).at(-1)).toEqual({
        id: expect.any(String),
        concept: key,
        state: 'NOT_ASSESSED',
        attribution: { subject: 'PARTNER_ONE' },
        provenance: { origin: 'UNRESOLVED' },
        investigationLifecycle: { performance: 'NOT_PERFORMED' },
      });
    },
  );

  it('gives every new control a label and a native keyboard control (criterion 9)', async () => {
    for (const key of CLASSIFIED.map((input) => input.key)) {
      await add(key);
      await type('entry', '5');
      const radios = [...form().querySelectorAll<HTMLInputElement>('[name="classification"]')];
      expect(radios).toHaveLength(classificationOptions(inputDefinition(key)).length + 1);
      for (const radio of radios) {
        expect(radio.type).toBe('radio');
        expect(radio.tabIndex).toBe(0);
        expect(text(radio.closest('label')!)).not.toBe('');
      }
      // The group has a name of its own.
      expect(text(radios[0].closest('fieldset')!.querySelector('legend')!)).not.toBe('');
      await press('Cancel', form());
      await press('Discard changes');
    }
  });
});
