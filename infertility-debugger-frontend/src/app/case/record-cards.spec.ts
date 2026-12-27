import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import type { ComponentFixture } from '@angular/core/testing';
import { TestBed } from '@angular/core/testing';

import { record, requiredAge } from '../../testing/scenarios';
import { preparedRequest, VIGNETTE_REQUESTS } from '../../testing/requests';
import { App } from '../app';
import type { CaseRecord, RecordContent, SubjectKey } from '../model/case';
import { CaseState } from './case-state';

/** Record cards and further records (TASK-053, amendment criteria 22 to 26). */
describe('record cards', () => {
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
    await fixture.whenStable();
  });
  afterEach(() => {
    Element.prototype.scrollIntoView = scrollIntoView;
    root.remove();
    http.verify();
  });

  const MENSTRUAL = 'history.menstrual_pattern';
  const text = (element: Element) => {
    const texts: string[] = [];
    const nodes = document.createTreeWalker(element, NodeFilter.SHOW_TEXT);
    while (nodes.nextNode()) texts.push(nodes.currentNode.textContent ?? '');
    return texts.join(' ').replace(/\s+/g, ' ').trim();
  };
  const section = (label: string) => root.querySelector(`section[aria-label="${label}"]`)!;
  const cards = (label = 'Female partner') => [...section(label).querySelectorAll('article')];
  const names = (within: Element) =>
    [...within.querySelectorAll('button')].map((item) => item.ariaLabel);
  const dialog = () => root.querySelector('.dialog');
  const form = () => root.querySelector('form')!;
  const button = (name: string, within: Element = root) =>
    [...within.querySelectorAll('button')].find((item) =>
      (item.ariaLabel ?? item.textContent!.trim()).startsWith(name),
    )!;
  async function press(name: string, within?: Element): Promise<void> {
    button(name, within).click();
    await fixture.whenStable();
  }
  async function addAgain(field: string, label = 'Female partner'): Promise<void> {
    await press('Add information', section(label));
    const choice = [...section(label).querySelectorAll<HTMLButtonElement>('.picker button')].find(
      (item) => item.querySelector('strong')!.textContent === field,
    )!;
    choice.click();
    await fixture.whenStable();
  }
  async function fill(entry: string, name = 'entry'): Promise<void> {
    const origin = form().querySelector<HTMLSelectElement>('[name="origin"]')!;
    origin.value = 'OTHER';
    origin.dispatchEvent(new Event('change'));
    const field = form().querySelector<HTMLInputElement>(`[name="${name}"]`)!;
    field.value = entry;
    field.dispatchEvent(new Event('input'));
    await fixture.whenStable();
  }
  /** A case with these records, in the given order. */
  async function caseWith(...records: CaseRecord[]): Promise<void> {
    state.start(null);
    records.forEach(({ id: _, ...content }) => state.add(content));
    await fixture.whenStable();
  }
  const female = (concept: string, content: Partial<RecordContent>) =>
    record('', concept, 'female', content);
  const pattern = (content: Partial<RecordContent>) =>
    female(MENSTRUAL, { state: 'POSITIVE', ...content });

  it('has two icons and no text button, edit before remove (criterion 22)', async () => {
    for (let vignette = 1; vignette <= 7; vignette++) {
      state.start(vignette);
      await fixture.whenStable();
      for (const label of ['Female partner', 'Male partner', 'Couple']) {
        for (const card of cards(label)) {
          const [edit, remove, ...others] = card.querySelectorAll('button');
          expect(others).toEqual([]);
          // The required age can be edited, but not removed (FCI-130).
          if (card.ariaLabel === 'Age, Female partner') {
            expect(edit.ariaLabel).toBe('Edit Age, Female partner');
            expect(remove).toBeUndefined();
            continue;
          }
          expect(card.textContent).not.toMatch(/Correct|Edit|Remove|Add another/);
          expect(edit.ariaLabel).toBe(`Edit ${card.ariaLabel}`);
          expect(remove.ariaLabel).toBe(`Remove ${card.ariaLabel}`);
          for (const icon of [edit, remove]) {
            expect(icon.querySelector('svg')!.getAttribute('aria-hidden')).toBe('true');
            expect(icon.tabIndex).toBe(0);
          }
          // Two different shapes, so the meaning does not depend on color.
          expect(edit.querySelector('path')!.getAttribute('d')).not.toBe(
            remove.querySelector('path')!.getAttribute('d'),
          );
        }
      }
    }
  });

  it.each([
    ['Edit', 'mouseenter', 'mouseleave'],
    ['Remove', 'mouseenter', 'mouseleave'],
    ['Edit', 'focus', 'blur'],
    ['Remove', 'focus', 'blur'],
  ])('shows a tooltip for %s on %s, until %s or Escape (criterion 22)', async (name, on, off) => {
    await press('Vignette 1');
    const icon = button(name, cards()[1]);
    const target = on === 'focus' ? icon : icon.closest('app-icon-button')!;
    const tooltips = () => [...root.querySelectorAll('.tooltip')].map(text);
    const send = async (type: string) => {
      target.dispatchEvent(new Event(type));
      await fixture.whenStable();
    };
    expect(tooltips()).toEqual([]);
    await send(on);
    expect(tooltips()).toEqual([name]);
    expect(root.querySelector('.tooltip')!.getAttribute('aria-hidden')).toBe('true');
    await send(off);
    expect(tooltips()).toEqual([]);
    await send(on);
    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));
    await fixture.whenStable();
    expect(tooltips()).toEqual([]);
  });

  it('tells two and three records of one field apart (criterion 23)', async () => {
    await caseWith(
      pattern({ shortestCycle: '35', classification: 'OLIGOMENORRHEA' }),
      female('lab.tsh_result', { state: 'POSITIVE', entry: '30' }),
      pattern({ description: 'every 60 days' }),
    );
    expect(cards().map(names)).toEqual([
      [
        'Edit Menstrual pattern, record 1 of 2, Female partner',
        'Remove Menstrual pattern, record 1 of 2, Female partner',
      ],
      ['Edit TSH result, Female partner', 'Remove TSH result, Female partner'],
      [
        'Edit Menstrual pattern, record 2 of 2, Female partner',
        'Remove Menstrual pattern, record 2 of 2, Female partner',
      ],
    ]);
    state.add(pattern({ state: 'UNKNOWN' }));
    await fixture.whenStable();
    const questions: string[] = [];
    for (const card of cards()) {
      await press('Remove', card);
      questions.push(text(dialog()!.querySelector('p')!));
      await press('Cancel', dialog()!);
    }
    expect(questions).toEqual([
      'Remove this record: Menstrual pattern (Female partner), record 1 of 3: Oligomenorrhea, shortest cycle 35 days?',
      'Remove this record: TSH result (Female partner): 30, not classified yet?',
      'Remove this record: Menstrual pattern (Female partner), record 2 of 3: not classified yet, every 60 days?',
      'Remove this record: Menstrual pattern (Female partner), record 3 of 3: Unknown?',
    ]);
  });

  it('counts the records of each partner separately', async () => {
    await caseWith(
      female('person.age', { state: 'POSITIVE', entry: '30' }),
      record('', 'person.age', 'male', { state: 'POSITIVE', entry: '35', unit: 'years' }),
    );
    expect(cards('Male partner').map((card) => card.ariaLabel)).toEqual(['Age, Male partner']);
    await press('Remove', cards('Male partner')[0]);
    expect(text(dialog()!)).toContain('Remove this record: Age (Male partner): 35 years?');
    await press('Cancel', dialog()!);
    await addAgain('Prolactin result', 'Male partner');
    expect(form().textContent).not.toContain('already recorded');
  });

  it.each([
    ['Female partner', 'female', 'TSH result', 'lab.tsh_result', 'female partner'],
    ['Male partner', 'male', 'Age', 'person.age', 'male partner'],
    ['Couple', 'couple', 'Time trying to conceive', 'couple.trying_duration', 'couple'],
  ] as const)(
    'adds a second and a third record after W14 and replaces none: %s (criterion 24)',
    async (label, subject, field, concept, partner) => {
      const first = record('', concept, subject as SubjectKey, {
        state: 'POSITIVE',
        entry: '30',
        sourceDescription: 'letter',
        context: 'first visit',
      });
      await caseWith(first);
      for (const [entry, count] of [
        ['31', 2],
        ['30', 3],
      ] as const) {
        const before = state.current()!.records;
        await addAgain(field, label);
        const notice = form().querySelector('#already-recorded')!;
        expect(text(notice)).toBe(
          `${field} is already recorded for the ${partner}. This adds another record and does not replace the existing one.`,
        );
        expect(form().getAttribute('aria-describedby')).toBe(notice.id);
        expect(document.activeElement).toBe(form());
        expect(form().querySelector('[name="state"]:checked')).toBeNull();
        for (const name of ['entry', 'sourceDescription', 'context']) {
          expect(form().querySelector<HTMLInputElement>(`[name="${name}"]`)!.value).toBe('');
        }
        expect(form().querySelector<HTMLSelectElement>('[name="origin"]')!.value).toBe(
          'UNRESOLVED',
        );
        expect(state.current()!.records).toBe(before);
        await fill(entry);
        const unit = form().querySelector<HTMLSelectElement>('select[name="unit"]');
        if (unit) {
          unit.value = 'months';
          unit.dispatchEvent(new Event('change'));
        }
        await press('Confirm', form());
        expect(state.current()!.records.slice(0, -1)).toEqual(before);
        expect(cards(label)).toHaveLength(count);
        expect(document.activeElement).toBe(cards(label).at(-1));
      }
      expect(new Set(state.current()!.records.map(({ id }) => id)).size).toBe(3);
      state.add(requiredAge());
      await fixture.whenStable();
      await press('Assess this case');
      const { body } = http.expectOne(() => true).request;
      const { inputs } =
        body[{ female: 'partnerOne', male: 'partnerTwo', couple: 'couple' }[subject]];
      expect(inputs.filter((item: { concept: string }) => item.concept === concept)).toHaveLength(
        3,
      );
      expect(inputs[0].provenance.methodOrContext).toBe('first visit');
    },
  );

  it('shows W14 only for a further record, and adds nothing when cancelled', async () => {
    await press('Vignette 1');
    const before = state.current();
    await addAgain('TSH result');
    expect(form().querySelector('#already-recorded')).toBeNull();
    expect(form().getAttribute('aria-describedby')).toBeNull();
    await press('Cancel', form());
    await press('Edit', cards()[0]);
    expect(form().querySelector('#already-recorded')).toBeNull();
    await press('Cancel', form());
    await addAgain('Testosterone result');
    expect(form().querySelector('#already-recorded')).not.toBeNull();
    await press('Cancel', form());
    expect(state.current()).toBe(before);
  });

  it('edits only the chosen one of two records (FWF-055)', async () => {
    await caseWith(pattern({ description: 'first' }), pattern({ description: 'second' }));
    const [first] = state.current()!.records;
    await press('Edit', cards()[1]);
    expect(cards()[1].contains(form())).toBe(true);
    expect(cards()[1].querySelector('app-icon-button')).toBeNull();
    await fill('second, changed', 'description');
    await press('Confirm', form());
    expect(state.current()!.records.map(({ description }) => description)).toEqual([
      'first',
      'second, changed',
    ]);
    expect(state.current()!.records[0]).toBe(first);
  });

  it('asks before removing, and returns to the icon when cancelled (criterion 25)', async () => {
    await caseWith(
      pattern({ classification: 'REGULAR' }),
      pattern({ classification: 'REGULAR' }),
      female('symptom.acne', { state: 'NEGATIVE' }),
    );
    const before = state.current()!;
    await press('Remove', cards()[1]);
    expect(text(dialog()!)).toContain('record 2 of 2: Regular?');
    expect(state.current()).toBe(before);
    await press('Cancel', dialog()!);
    expect(state.current()).toBe(before);
    expect(document.activeElement).toBe(button('Remove', cards()[1]));

    await press('Remove', cards()[1]);
    await press('Remove', dialog()!);
    expect(state.current()!.records).toEqual([before.records[0], before.records[2]]);
    expect(document.activeElement).toBe(button('Edit Acne'));
    await press('Remove', cards()[1]);
    await press('Remove', dialog()!);
    expect(document.activeElement).toBe(button('Edit Menstrual pattern, Female partner'));
    await press('Remove', cards()[0]);
    await press('Remove', dialog()!);
    expect(document.activeElement).toBe(button('Add information, Female partner'));
  });

  it('protects an unfinished edit from both icons and from a further record (FWF-006)', async () => {
    await press('Vignette 1');
    await press('Edit', cards()[0]);
    await fill('35');
    const before = state.current();
    for (const name of ['Edit', 'Remove']) {
      await press(name, cards()[1]);
      expect(text(dialog()!)).toContain('Discard them?');
      await press('Cancel', dialog()!);
      expect(form().querySelector<HTMLInputElement>('[name="entry"]')!.value).toBe('35');
    }
    await press('Add information', section('Female partner'));
    await press('Cancel', dialog()!);
    expect(root.querySelector('.picker')).toBeNull();
    expect(state.current()).toBe(before);
  });

  describe('what a card shows (criterion 26)', () => {
    /** The title, the labels and the contents of the only card. */
    async function shown(item: CaseRecord): Promise<Record<string, string>> {
      await caseWith(item);
      const [card] = cards();
      expect(text(card)).not.toMatch(/Unanswered|Not established|mapping/);
      return Object.fromEntries([
        ['title', text(card.querySelector('.record-title')!)],
        ...[...card.querySelectorAll('.description')].map((line) => text(line).split(/: (.*)/)),
        ...[...card.querySelectorAll('dl > div')].map((fact) => [
          text(fact.querySelector('dt')!),
          text(fact.querySelector('dd')!),
        ]),
      ]);
    }

    it('shows nothing that was not recorded', async () => {
      expect(
        await shown(female('symptom.acne', { state: 'NEGATIVE', origin: 'UNRESOLVED' })),
      ).toEqual({
        title: 'Acne: No',
      });
      expect(
        await shown(
          female('investigation.pelvic_ultrasound', {
            state: 'NOT_ASSESSED',
            origin: 'UNRESOLVED',
          }),
        ),
      ).toEqual({ title: 'Pelvic ultrasound: no answer whether it was performed' });
    });

    it('shows everything that was recorded', async () => {
      expect(
        await shown(
          female('lab.testosterone_result', {
            state: 'POSITIVE',
            entry: '2.9',
            unit: 'nmol/L',
            rangeLow: '0.3',
            rangeHigh: '1.9',
            rangeUnit: 'nmol/L',
            classification: 'RAISED',
            description: 'repeated',
            classificationOrigin: 'CLINICIAN_OBSERVED',
            origin: 'LABORATORY_REPORTED',
            sourceDescription: 'letter of 3 May',
            context: 'Total testosterone',
          }),
        ),
      ).toEqual({
        title: 'Testosterone result: 2.9 nmol/L, Raised',
        Description: 'repeated',
        'Reference range as entered': 'lower limit 0.3; upper limit 1.9; unit nmol/L',
        'Origin of the classification': 'Observed by a clinician',
        Origin: 'Laboratory report (letter of 3 May)',
        'Method, timing or context': 'Total testosterone',
      });
    });

    it('shows each answer that was given, also Unknown', async () => {
      expect(
        await shown(
          female('investigation.pelvic_ultrasound', {
            state: 'UNKNOWN',
            applicability: 'UNKNOWN',
            performance: 'PERFORMED',
            availability: 'UNKNOWN',
            origin: 'OTHER',
          }),
        ),
      ).toEqual({
        title: 'Pelvic ultrasound: performed',
        Applies: 'Unknown',
        Report: 'Unknown',
        Origin: 'Other',
      });
      expect(
        await shown(
          female('investigation.pelvic_ultrasound', {
            state: 'NOT_ASSESSED',
            performance: 'NOT_PERFORMED',
            origin: 'UNRESOLVED',
          }),
        ),
      ).toEqual({ title: 'Pelvic ultrasound: not performed' });
    });

    it('shows a source description also without an established origin', async () => {
      expect(
        await shown(
          female('person.age', {
            state: 'POSITIVE',
            entry: '30',
            origin: 'UNRESOLVED',
            sourceDescription: 'letter of 3 May',
          }),
        ),
      ).toEqual({ title: 'Age: 30', Source: 'letter of 3 May' });
    });

    // The four examples of Section 3 of the case files amendment (criterion 4).
    it.each<[string, Partial<RecordContent>, Record<string, string>]>([
      [
        'investigation.semen_analysis',
        {
          applicability: 'APPLICABLE',
          performance: 'PERFORMED',
          classification: 'WITHIN_WHO_REFERENCE',
          state: 'POSITIVE',
        },
        { title: 'Semen analysis: Within the WHO reference' },
      ],
      [
        'imaging.pcom_report',
        { state: 'POSITIVE', description: 'In both ovaries' },
        { title: 'Polycystic ovarian morphology: Present', Description: 'In both ovaries' },
      ],
      [
        'investigation.pelvic_ultrasound',
        {
          applicability: 'APPLICABLE',
          performance: 'PERFORMED',
          availability: 'REPORT_UNAVAILABLE',
          state: 'MISSING_NOT_RECORDED',
        },
        {
          title: 'Pelvic ultrasound: performed',
          Report: 'Report exists but cannot be accessed',
        },
      ],
      [
        'investigation.tubal_patency_assessment',
        { performance: 'NOT_PERFORMED', classification: 'OPEN', state: 'POSITIVE' },
        { title: 'Tubal patency assessment: Open', Performed: 'Not performed' },
      ],
    ])('shows only what adds something: %s (CFC-013, CFC-014)', async (concept, content, card) => {
      expect(await shown(female(concept, { origin: 'UNRESOLVED', ...content }))).toEqual(card);
    });

    it('never shows "Applicable" alone (CFC-014)', async () => {
      const others = [{}, { performance: 'PERFORMED' }, { performance: 'UNKNOWN' }] as const;
      for (const other of others) {
        await caseWith(
          female('investigation.pelvic_ultrasound', {
            state: 'MISSING_NOT_RECORDED',
            applicability: 'APPLICABLE',
            ...other,
          }),
        );
        expect(text(cards()[0])).not.toContain('Applicable');
      }
    });

    it.each([
      MENSTRUAL,
      'lab.lh_result',
      'lab.fsh_result',
      'lab.estradiol_result',
      'lab.amh_result',
      'lab.prolactin_result',
      'lab.testosterone_result',
      'lab.tsh_result',
      'imaging.uterine_structural_report',
      'investigation.tubal_patency_assessment',
      'investigation.semen_analysis',
    ])('says "not classified yet" for a recorded %s only (GDI-032)', async (concept) => {
      const missing = 'not classified yet';
      const { title } = await shown(
        female(concept, { state: 'POSITIVE', description: 'as reported' }),
      );
      expect(title).toContain(missing);
      for (const state of ['UNKNOWN', 'NOT_ASSESSED'] as const) {
        expect((await shown(female(concept, { state })))['title']).not.toContain(missing);
      }
      const progesterone = female('lab.progesterone_result', { state: 'POSITIVE', entry: '5' });
      expect((await shown(progesterone))['title']).not.toContain(missing);
    });
  });

  describe('the requests of the seven vignettes (criterion 4 of TASK-053)', () => {
    it.each([1, 2, 3, 4, 5, 6, 7])('are unchanged: %i', async (vignette) => {
      const stored = VIGNETTE_REQUESTS[vignette - 1];
      expect(preparedRequest(vignette)).toEqual(stored);

      // The same after every record was opened and closed, and confirmed without a change.
      state.start(vignette);
      await fixture.whenStable();
      for (const label of ['Female partner', 'Male partner', 'Couple']) {
        for (let index = 0; index < cards(label).length; index++) {
          for (const end of ['Cancel', 'Confirm']) {
            await press('Edit', cards(label)[index]);
            await press(end, form());
            expect(root.querySelector('form')).toBeNull();
          }
        }
      }
      await press('Assess this case');
      const { body } = http.expectOne(() => true).request;
      expect({ ...body, caseId: stored.caseId }).toEqual(stored);
    });
  });
});
