import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import type { ComponentFixture } from '@angular/core/testing';
import { TestBed } from '@angular/core/testing';

import { record } from '../../testing/scenarios';
import type { InputDto } from '../api/contract';
import { toRequest } from '../api/request';
import { App } from '../app';
import type { CaseRecord, InformationState, RecordContent, SubjectKey } from '../model/case';
import { classificationOptions, emptyContent, permitsSubject, SUBJECTS } from '../model/case';
import { INPUTS, isInvestigation } from '../model/input-catalog';
import { CaseState } from './case-state';

const SECTIONS = { female: 'Female partner', male: 'Male partner', couple: 'Couple' } as const;
const TUBAL = 'investigation.tubal_patency_assessment';
const INVESTIGATIONS = INPUTS.filter(isInvestigation);

type Answers = Partial<
  Record<'applicability' | 'performance' | 'availability' | 'classification', string>
>;
/** UX amendment, Section 7.2: what the doctor answers, and the state and answers that are sent. */
const SITUATIONS: readonly (readonly [string, Answers, Partial<InputDto>])[] = [
  [
    '1. not performed',
    { performance: 'NOT_PERFORMED' },
    { state: 'NOT_ASSESSED', investigationLifecycle: { performance: 'NOT_PERFORMED' } },
  ],
  [
    '1. applies and not performed',
    { applicability: 'APPLICABLE', performance: 'NOT_PERFORMED' },
    {
      state: 'NOT_ASSESSED',
      investigationLifecycle: { applicability: 'APPLICABLE', performance: 'NOT_PERFORMED' },
    },
  ],
  [
    '2. performed, without a result',
    { performance: 'PERFORMED' },
    { state: 'MISSING_NOT_RECORDED', investigationLifecycle: { performance: 'PERFORMED' } },
  ],
  ...(['REPORT_UNAVAILABLE', 'NO_RESULT_RECORD', 'UNKNOWN'] as const).map(
    (resultAvailability) =>
      [
        `2. performed, report ${resultAvailability}`,
        { performance: 'PERFORMED', availability: resultAvailability },
        {
          state: 'MISSING_NOT_RECORDED',
          investigationLifecycle: { performance: 'PERFORMED', resultAvailability },
        },
      ] as const,
  ),
  [
    '3. performed, with a result',
    { performance: 'PERFORMED', classification: 'OPEN' },
    {
      state: 'POSITIVE',
      value: { classification: 'OPEN' },
      investigationLifecycle: { performance: 'PERFORMED' },
    },
  ],
  [
    '3. a result, performance unanswered',
    { classification: 'OPEN' },
    { state: 'POSITIVE', value: { classification: 'OPEN' } },
  ],
  [
    '4. performance unknown',
    { performance: 'UNKNOWN' },
    { state: 'MISSING_NOT_RECORDED', investigationLifecycle: { performance: 'UNKNOWN' } },
  ],
  [
    '4. performance unknown, with a result',
    { performance: 'UNKNOWN', classification: 'OPEN' },
    {
      state: 'POSITIVE',
      value: { classification: 'OPEN' },
      investigationLifecycle: { performance: 'UNKNOWN' },
    },
  ],
  [
    'does not apply',
    { applicability: 'KNOWN_NOT_APPLICABLE' },
    {
      state: 'NOT_APPLICABLE',
      investigationLifecycle: { applicability: 'KNOWN_NOT_APPLICABLE' },
    },
  ],
  [
    'does not apply, and not performed',
    { applicability: 'KNOWN_NOT_APPLICABLE', performance: 'NOT_PERFORMED' },
    {
      state: 'NOT_APPLICABLE',
      investigationLifecycle: {
        applicability: 'KNOWN_NOT_APPLICABLE',
        performance: 'NOT_PERFORMED',
      },
    },
  ],
  ...(['APPLICABLE', 'UNKNOWN'] as const).map(
    (applicability) =>
      [
        `applicability ${applicability} only`,
        { applicability },
        { state: 'MISSING_NOT_RECORDED', investigationLifecycle: { applicability } },
      ] as const,
  ),
];

describe('the form for investigations (TASK-057)', () => {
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
  const field = (name: string) => form().querySelector<HTMLSelectElement>(`[name="${name}"]`);
  const records = () => state.current()!.records;

  async function press(name: string, within: Element = root): Promise<void> {
    [...within.querySelectorAll('button')]
      .find((item) => (item.ariaLabel ?? item.textContent!.trim()).startsWith(name))!
      .click();
    await fixture.whenStable();
  }
  async function add(name: string, subject: SubjectKey): Promise<void> {
    const section = root.querySelector(`section[aria-label="${SECTIONS[subject]}"]`)!;
    await press('Add information', section);
    [...section.querySelectorAll<HTMLButtonElement>('.picker button')]
      .find((item) => text(item.querySelector('strong')!) === name)!
      .click();
    await fixture.whenStable();
  }
  const addTubal = () => add('Tubal patency assessment', 'female');
  async function answer(answers: Partial<Record<keyof RecordContent, string>>): Promise<void> {
    for (const [name, value] of Object.entries(answers)) {
      if (name === 'classification') {
        form().querySelector<HTMLInputElement>(`[name="${name}"][value="${value}"]`)!.click();
        await fixture.whenStable();
        continue;
      }
      field(name)!.value = value;
      const typed = name === 'description' || name === 'context';
      field(name)!.dispatchEvent(new Event(typed ? 'input' : 'change'));
      await fixture.whenStable();
    }
  }
  const confirm = () => press('Confirm', form());
  async function edit(content: Partial<RecordContent>): Promise<CaseRecord> {
    state.start(null);
    const { id: _, ...item } = record('', TUBAL, 'female', content);
    state.add(item);
    await fixture.whenStable();
    await press('Edit');
    return records()[0];
  }
  function sent(): InputDto {
    const { partnerOne, partnerTwo } = toRequest(state.current()!);
    return [...partnerOne.inputs, ...partnerTwo.inputs].at(-1)!;
  }
  const options = (name: string) =>
    [...field(name)!.options].map((option) => option.textContent!.trim());

  it.each(INVESTIGATIONS)(
    'asks three separate questions and answers none: $name (criteria 12, 16, 42)',
    async (definition) => {
      for (const subject of SUBJECTS.filter((item) => permitsSubject(definition, item))) {
        await add(definition.name, subject);
        expect(options('applicability')).toEqual([
          'Unanswered',
          'Applicable',
          'Not applicable',
          'Unknown',
        ]);
        expect(options('performance')).toEqual([
          'Unanswered',
          'Performed',
          'Not performed',
          'Unknown',
        ]);
        // “Does it apply?” is never hidden (Section 14, item 2).
        expect(field('applicability')!.closest('details')).toBeNull();
        expect([field('applicability')!.value, field('performance')!.value]).toEqual(['', '']);
        // Only two investigations have a result to choose. No text can be entered as one.
        const choices = classificationOptions(definition).map(([value]) => value);
        expect(choices.length > 0).toBe(
          [TUBAL, 'investigation.semen_analysis'].includes(definition.key),
        );
        expect(
          [...form().querySelectorAll<HTMLInputElement>('[name="classification"]')].map(
            ({ value, checked }) => [value, checked],
          ),
        ).toEqual(choices.length ? [['', true], ...choices.map((value) => [value, false])] : []);
        expect(field('description')!.value).toBe('');
        for (const name of ['availability', 'state', 'entry', 'unit', 'rangeLow']) {
          expect(field(name), name).toBeNull();
        }
        expect(field('origin')!.value).toBe('UNRESOLVED');
        expect(field('origin')!.closest('details')!.open).toBe(false);
        expect(text(form())).toContain('(origin: Not established)');
        expect(text(form())).not.toMatch(
          /\b(graphs?|nodes?|mapp(ed|ing)|relationships?)\b|[A-Z]+_[A-Z]+|\w+\.\w+_|State of/i,
        );
        await confirm();
        expect(records()).toEqual([]);
        expect(text(form())).toContain('Enter the information or choose an answer.');
        await press('Cancel', form());
      }
    },
  );

  it.each(SITUATIONS)(
    'sends exactly the request of Section 7.2: %s (criteria 8, 9)',
    async (_name, answers, expected) => {
      await addTubal();
      await answer(answers);
      expect(form().querySelector('[role="status"]')).toBeNull();
      await confirm();
      expect(sent()).toEqual({
        id: expect.any(String),
        concept: TUBAL,
        attribution: { subject: 'PARTNER_ONE' },
        provenance: { origin: 'UNRESOLVED' },
        ...expected,
      });
    },
  );

  it('asks for a report only when performed without a result', async () => {
    await addTubal();
    await answer({ performance: 'UNKNOWN' });
    expect(field('availability')).toBeNull();
    await answer({ performance: 'PERFORMED' });
    expect(options('availability')).toEqual([
      'Unanswered',
      'It exists but cannot be accessed',
      'No result record',
      'Unknown',
    ]);
    expect(field('availability')!.value).toBe('');
    await answer({ classification: 'OPEN' });
    expect(field('availability')).toBeNull();
    // A description is no result (GDI-002).
    await answer({ classification: '', description: 'tubes open' });
    expect(field('availability')).not.toBeNull();
    // A given answer stays visible, so that it is never sent unseen.
    await answer({ availability: 'NO_RESULT_RECORD', performance: 'UNKNOWN' });
    expect(field('availability')!.value).toBe('NO_RESULT_RECORD');
  });

  it('shows the state it sets before confirmation, and sets no other answer', async () => {
    await addTubal();
    for (const [answers, label] of [
      [{ classification: 'OPEN' }, 'Recorded'],
      [{ classification: '' }, null],
      [{ description: 'tubes open' }, null],
      [{ applicability: 'APPLICABLE' }, 'No result recorded'],
      [{ performance: 'NOT_PERFORMED' }, 'Not assessed'],
      [{ applicability: 'KNOWN_NOT_APPLICABLE' }, 'Not applicable'],
      [{ applicability: '', performance: '' }, null],
    ] as const) {
      const others = ['applicability', 'performance'].filter((name) => !(name in answers));
      const before = others.map((name) => field(name)!.value);
      await answer(answers);
      expect(others.map((name) => field(name)!.value)).toEqual(before);
      if (label) expect(text(form())).toContain(`State of the result: ${label}`);
      else expect(text(form())).not.toContain('State of the result');
    }
  });

  it.each([
    [{ performance: 'NOT_PERFORMED' }, 'the investigation was not performed', 'NOT_ASSESSED'],
    [
      { applicability: 'KNOWN_NOT_APPLICABLE' },
      'the investigation does not apply',
      'NOT_APPLICABLE',
    ],
  ] as const)(
    'keeps contradictory answers and asks which is right: %o (criterion 11, CI-27)',
    async (answers, reason, expected) => {
      await addTubal();
      await answer({ classification: 'OPEN', ...answers });
      const question = form().querySelector('[role="status"]')!;
      expect(text(question)).toContain(reason);
      expect(text(question)).toContain('Which is right?');
      expect(form().querySelector<HTMLInputElement>('[value="OPEN"]')!.checked).toBe(true);
      // It can be confirmed, and the backend reports it.
      await confirm();
      expect(records()[0]).toMatchObject({ state: expected, classification: 'OPEN', ...answers });
      await press('Edit');
      await answer({ applicability: '', performance: 'PERFORMED' });
      expect(form().querySelector('[role="status"]')).toBeNull();
      await confirm();
      expect(records()[0]).toMatchObject({ state: 'POSITIVE', classification: 'OPEN' });
    },
  );

  it.each<InformationState>([
    'POSITIVE',
    'UNKNOWN',
    'MISSING_NOT_RECORDED',
    'NOT_ASSESSED',
    'NOT_APPLICABLE',
  ])('keeps the state and origin of an existing record: %s (criterion 13)', async (existing) => {
    const before = await edit({ state: existing, origin: 'IMAGING_REPORTED' });
    expect(text(form())).toContain('State of the result:');
    expect(field('origin')!.value).toBe('IMAGING_REPORTED');
    expect(field('origin')!.closest('details')!.open).toBe(true);
    await confirm();
    expect(records()).toEqual([before]);
    await press('Edit');
    await answer({ context: 'only this' });
    await confirm();
    expect(records()).toEqual([{ ...before, context: 'only this' }]);
    await press('Edit');
    await answer({ performance: 'PERFORMED' });
    await answer({ performance: '' });
    await confirm();
    expect(records()[0].state).toBe(existing);
  });

  it('keeps "Not assessed" with "Performed", and "Report available" (criterion 20, CI-27)', async () => {
    const performed = await edit({ state: 'NOT_ASSESSED', performance: 'PERFORMED' });
    await answer({ context: 'x' });
    await confirm();
    expect(records()).toEqual([{ ...performed, context: 'x' }]);

    const available = await edit({
      state: 'POSITIVE',
      performance: 'PERFORMED',
      availability: 'AVAILABLE',
      classification: 'UNCLEAR',
    });
    expect(field('availability')!.value).toBe('AVAILABLE');
    expect(options('availability')).toContain('Report available');
    expect(form().querySelector('[role="status"]')).toBeNull();
    await answer({ classification: 'OPEN' });
    await confirm();
    expect(records()).toEqual([{ ...available, classification: 'OPEN' }]);
  });

  it('creates nothing from a record that was emptied', async () => {
    const before = await edit({ ...emptyContent(), state: 'POSITIVE', classification: 'OPEN' });
    await answer({ classification: '' });
    await confirm();
    expect(text(form())).toContain('Enter the information or choose an answer.');
    expect(records()).toEqual([before]);
  });

  it('offers no result for an investigation that was not performed (Section 4)', async () => {
    await addTubal();
    const asked = () => form().querySelector('[name="classification"]') !== null;
    for (const [answers, expected] of [
      [{}, true],
      [{ performance: 'NOT_PERFORMED' }, false],
      [{ performance: 'UNKNOWN' }, true],
      [{ applicability: 'KNOWN_NOT_APPLICABLE' }, false],
      [{ applicability: 'APPLICABLE' }, true],
    ] as const) {
      await answer(answers);
      expect(asked()).toBe(expected);
    }
  });

  it('keeps the description, whatever is chosen, and lets the doctor change it (CFC-011)', async () => {
    const description = 'both sides seen';
    await edit({ state: 'POSITIVE', classification: 'OPEN', description });
    expect(field('description')!.value).toBe(description);
    await answer({ classification: 'ONE_SIDE_BLOCKED' });
    await confirm();
    expect(sent()).toMatchObject({
      value: { classification: 'ONE_SIDE_BLOCKED' },
      description,
    });
    await press('Edit');
    await answer({ description: 'left side not seen' });
    await confirm();
    expect(sent()).toMatchObject({
      value: { classification: 'ONE_SIDE_BLOCKED' },
      description: 'left side not seen',
    });
    await press('Edit');
    await answer({ classification: '' });
    await confirm();
    // A description is no result, so nothing is left that could be recorded (GDI-002).
    expect(text(form())).toContain('Enter the information or choose an answer.');
  });
});
