import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import type { ComponentFixture } from '@angular/core/testing';
import { TestBed } from '@angular/core/testing';

import { RESPONSES } from '../testing/responses';
import { requiredAge } from '../testing/scenarios';
import { App } from './app';
import { I1, I2, I3 } from './shared/unused-information';
import { CaseState } from './case/case-state';
import { emptyContent } from './model/case';
import { FollowedLink } from './shared/investigation-link';

describe('App', () => {
  let fixture: ComponentFixture<App>;
  let root: HTMLElement;
  let http: HttpTestingController;
  let state: CaseState;
  const scrolled: Element[] = [];
  const scrollIntoView = Element.prototype.scrollIntoView;

  beforeEach(async () => {
    scrolled.length = 0;
    // jsdom has no layout and does not implement this method.
    Element.prototype.scrollIntoView = function (this: Element) {
      scrolled.push(this);
    };
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(App);
    root = fixture.nativeElement as HTMLElement;
    http = TestBed.inject(HttpTestingController);
    state = TestBed.inject(CaseState);
    await fixture.whenStable();
  });
  afterEach(() => {
    Element.prototype.scrollIntoView = scrollIntoView;
    http.verify();
  });

  const page = () => (root.textContent ?? '').replace(/\s+/g, ' ');
  const buttons = (within: Element = root) => [...within.querySelectorAll('button')];
  async function click(label: string, within: Element = root): Promise<void> {
    // An icon has no text, only a name (FCI-124, FCI-126).
    const button = buttons(within).find((item) =>
      (item.textContent!.trim() || item.ariaLabel || '').startsWith(label),
    );
    if (!button) throw new Error(`No button "${label}"`);
    button.click();
    await fixture.whenStable();
  }
  async function pick(name: string, value: string): Promise<void> {
    root.querySelector<HTMLInputElement>(`input[name="${name}"][value="${value}"]`)!.click();
    await fixture.whenStable();
  }
  async function select(name: string, value: string): Promise<void> {
    const element = root.querySelector<HTMLSelectElement>(`select[name="${name}"]`)!;
    element.value = value;
    element.dispatchEvent(new Event('change'));
    await fixture.whenStable();
  }
  async function type(name: string, value: string): Promise<void> {
    const element = root.querySelector<HTMLInputElement>(`[name="${name}"]`)!;
    element.value = value;
    element.dispatchEvent(new Event('input'));
    await fixture.whenStable();
  }
  const section = (label: string) => root.querySelector(`section[aria-label="${label}"]`)!;
  async function open(person: string, input: string): Promise<void> {
    await click('Add information', section(person));
    await click(input, section(person));
  }

  it.each([
    'Start an empty case',
    'Vignette 1',
    'Vignette 2',
    'Vignette 3',
    'Vignette 4',
    'Vignette 5',
    'Vignette 6',
    'Vignette 7',
  ])('opens "%s" directly with the three fixed sections (criteria 5, 6, 8)', async (choice) => {
    expect(page()).toContain('A case is kept only if you save it as a file.');
    await click(choice);
    expect(state.current()).not.toBeNull();
    expect(root.querySelector('input[type="radio"], select, .dialog')).toBeNull();
    expect(
      [...root.querySelectorAll('.subject-section h2')].map((item) => item.textContent),
    ).toEqual(['Female partner', 'Male partner', 'Couple']);
    // The text of a vignette stands once, above the sections (CFC-033).
    const texts = [...root.querySelectorAll('.case-text')];
    const { title, description } = state.current()!;
    expect(texts.map((item) => item.querySelector('h2')!.textContent)).toEqual(
      title === undefined ? [] : [choice],
    );
    if (description) {
      expect(root.textContent.split(description)).toHaveLength(2);
      // Above both tabs, so that they stay in place when the page changes (CFC-070).
      const row = texts[0].nextElementSibling!;
      expect([...row.children].map((item) => item.localName)).toEqual([
        'app-page-tabs',
        'app-section-controls',
      ]);
      expect(row.nextElementSibling!.contains(section('Female partner'))).toBe(true);
    }
    expect(page()).not.toMatch(
      /Partner [12AB]\b|PARTNER_|Person not established|Not specified|Correct labels|who are the two people|Her partner|One person/,
    );
    const shown = (label: string) => section(label).querySelectorAll('article').length;
    const records = state.current()!.records;
    for (const [label, subject] of [
      ['Female partner', 'female'],
      ['Male partner', 'male'],
      ['Couple', 'couple'],
    ]) {
      expect(shown(label)).toBe(records.filter((item) => item.subject === subject).length);
    }
  });

  it('shows the two pages as tabs that say what they are for (CFC-070)', async () => {
    await click('Vignette 1');
    const tabs = () => [...root.querySelectorAll<HTMLElement>('[role="tab"]')];
    const panel = () => root.querySelector('[role="tabpanel"]')!;
    const selected = () => tabs().map((tab) => tab.getAttribute('aria-selected'));
    const above = root.querySelector('.tab-row')!.previousElementSibling!.outerHTML;
    expect(tabs().map((tab) => tab.ariaLabel ?? tab.getAttribute('aria-label'))).toEqual([
      'Case information',
      'Results',
    ]);
    for (const tab of tabs()) {
      const purpose = document.getElementById(tab.getAttribute('aria-describedby')!)!;
      expect(tab.contains(purpose)).toBe(true);
      expect(purpose.textContent).not.toBe('');
      expect(tab.getAttribute('aria-controls')).toBe(panel().id);
    }
    expect(selected()).toEqual(['true', 'false']);
    expect(panel().querySelector('app-case-information')).not.toBeNull();

    // The arrow keys only move the focus. Only the open tab is reached with Tab.
    expect(tabs().map((tab) => tab.tabIndex)).toEqual([0, -1]);
    const key = (name: string) =>
      document.activeElement!.dispatchEvent(
        new KeyboardEvent('keydown', { key: name, bubbles: true }),
      );
    tabs()[0].focus();
    for (const [name, index] of [
      ['ArrowRight', 1],
      ['ArrowRight', 0],
      ['ArrowLeft', 1],
      ['Home', 0],
      ['End', 1],
    ] as const) {
      key(name);
      expect(document.activeElement).toBe(tabs()[index]);
    }
    expect(selected()).toEqual(['true', 'false']);

    await click('Results');
    expect(selected()).toEqual(['false', 'true']);
    expect(panel().getAttribute('aria-labelledby')).toBe(tabs()[1].id);
    expect(panel().querySelector('app-results')).not.toBeNull();
    // Without a result there is nothing to open or close. What stands above does not move.
    expect(root.querySelector('app-section-controls')).toBeNull();
    expect(root.querySelector('.tab-row')!.previousElementSibling!.outerHTML).toBe(above);
  });

  it('records a classified laboratory result that only the doctor classifies (CI-13, CI-29, CI-30)', async () => {
    await click('Start an empty case');
    await open('Female partner', 'FSH result');
    expect(root.querySelector('input[name="state"]:checked')).toBeNull();
    expect(
      root.querySelector<HTMLInputElement>('input[name="classification"]:checked')!.value,
    ).toBe('');
    expect(root.querySelector<HTMLSelectElement>('select[name="origin"]')!.value).toBe(
      'UNRESOLVED',
    );
    expect(page()).toContain('How was this result described?');
    await click('Confirm');
    expect(page()).toContain('Enter the information or choose an answer.');
    expect(page()).not.toContain('Choose where this information comes from.');
    expect(state.current()!.records).toHaveLength(0);
    // Text is no result. The field does not take it over.
    await type('entry', 'low');
    expect(root.querySelector<HTMLInputElement>('[name="entry"]')!.value).toBe('');
    await type('entry', '1.2');
    expect(
      root.querySelector<HTMLInputElement>('input[name="classification"]:checked')!.value,
    ).toBe('');
    await pick('classification', 'LOW');
    await select('origin', 'LABORATORY_REPORTED');
    await click('Confirm');
    expect(state.current()!.records[0]).toMatchObject({
      subject: 'female',
      entry: '1.2',
      classification: 'LOW',
      origin: 'LABORATORY_REPORTED',
    });
    expect(section('Female partner').textContent).toContain('FSH result: 1.2, Low');
    expect(section('Female partner').textContent).not.toMatch(/positive/i);
  });

  it('offers each section its own inputs only, and searches within them (CI-3, CI-4, CI-6)', async () => {
    await click('Start an empty case');
    const names = () =>
      [...root.querySelectorAll('.picker strong')].map((item) => item.textContent);
    const offered = async (label: string) => {
      await click('Add information', section(label));
      return names();
    };
    const female = await offered('Female partner');
    const male = await offered('Male partner');
    expect(female).toHaveLength(35);
    expect(male).toHaveLength(19);
    expect(await offered('Couple')).toEqual(['Time trying to conceive', 'Other information']);
    expect(female).toEqual(
      expect.arrayContaining(['Menstrual pattern', 'Pelvic ultrasound', 'AMH result', 'Age']),
    );
    expect(male).toEqual(expect.arrayContaining(['Semen analysis', 'Prolactin result', 'Age']));
    expect(female).not.toContain('Semen analysis');
    expect(male.join()).not.toMatch(
      /Menstrual|periods|Ectopic|Pregnancy|follicle|ovar|Ovulation|Uterine|Pelvic|Tubal|hair growth/i,
    );
    await click('Add information', section('Female partner'));
    const search = root.querySelector<HTMLInputElement>('input[type="search"]')!;
    search.value = 'semen';
    search.dispatchEvent(new Event('input'));
    await fixture.whenStable();
    expect(names()).toEqual(['Other information']);
    expect(page()).toContain('Nothing in this section matches this search.');
  });

  it('says in the form what this version does not use, in plain words (I1 to I3, W2, W8)', async () => {
    await click('Start an empty case');
    for (const [section, input, text] of [
      ['Female partner', 'Acne', I1],
      ['Female partner', 'Weight change', I2],
      ['Female partner', 'BMI', I2],
      ['Male partner', 'BMI', I1],
      ['Male partner', 'Weight change', I1],
      ['Female partner', 'Weight', I1],
      ['Female partner', 'Diet, exercise', I1],
      ['Male partner', 'Age', I1],
      ['Female partner', 'Progesterone', I3],
      [
        'Couple',
        'Time trying to conceive',
        'It can lead to a question about the male partner’s semen analysis. It does not support or exclude a cause.',
      ],
      ['Couple', 'Other information', 'Recorded in your own words. This version does not use it'],
    ]) {
      await open(section, input);
      const form = root.querySelector('form')!.textContent!.replace(/\s+/g, ' ');
      expect(form).toContain(text);
      expect(form).not.toMatch(/graph|mapping|approved/i);
    }
    await open('Female partner', 'Menstrual pattern');
    expect(root.querySelector('form')!.textContent).not.toContain('does not use it');
  });

  it.each([
    ['Female partner', 'Prolactin result', 'partnerOne', 'PARTNER_ONE'],
    ['Male partner', 'Prolactin result', 'partnerTwo', 'PARTNER_TWO'],
    ['Couple', 'Time trying to conceive', 'couple', 'COUPLE'],
  ])(
    'attributes a record to the section it was entered in: %s (criteria 7, 8, 9)',
    async (label, input, container, subject) => {
      await click('Start an empty case');
      await open(label, input);
      expect(root.querySelector('form')!.textContent).not.toContain('Concerns');
      await type('entry', '12');
      if (label === 'Couple') await select('unit', 'months');
      await select('origin', 'OTHER');
      await click('Confirm');
      await click('Edit', section(label));
      // No question asks for the person again.
      expect(
        [...root.querySelectorAll('form select')].map((item) => item.getAttribute('name')),
      ).toEqual(
        label === 'Couple' ? ['unit', 'origin'] : ['comparator', 'unit', 'rangeUnit', 'origin'],
      );
      await click('Cancel', root.querySelector('form')!);
      state.add(requiredAge());
      await fixture.whenStable();
      await click('Assess this case');
      const { body } = http.expectOne(() => true).request;
      const containers = {
        partnerOne: body.partnerOne.inputs,
        partnerTwo: body.partnerTwo.inputs,
        couple: body.couple.inputs,
        unresolvedInputs: body.unresolvedInputs,
      };
      for (const [name, inputs] of Object.entries(containers)) {
        const own = inputs.filter((item: { concept: string }) => item.concept !== 'person.age');
        expect(own).toHaveLength(name === container ? 1 : 0);
        expect(inputs.length - own.length).toBe(name === 'partnerOne' ? 1 : 0);
      }
      expect(body[container].inputs[0].attribution).toEqual({ subject });
    },
  );

  it('states the specimen provider and sends what “Not applicable” needs (CI-7, CI-18, CI-27)', async () => {
    await click('Start an empty case');
    await open('Male partner', 'Semen analysis');
    expect(page()).toContain('the male partner provides the specimen.');
    for (const name of ['applicability', 'performance']) {
      expect(root.querySelector<HTMLSelectElement>(`select[name="${name}"]`)!.value).toBe('');
    }
    await select('applicability', 'KNOWN_NOT_APPLICABLE');
    expect(root.querySelector<HTMLSelectElement>('select[name="performance"]')!.value).toBe('');
    await click('Confirm');
    expect(state.current()!.records[0]).toMatchObject({
      state: 'NOT_APPLICABLE',
      applicability: 'KNOWN_NOT_APPLICABLE',
      performance: null,
    });
  });

  it('keeps the value when the state changes, and names a contradiction (CI-9, CI-26)', async () => {
    await click('Vignette 7');
    const record = [...root.querySelectorAll('.record')].find((item) =>
      item.textContent!.includes('AMH result'),
    )!;
    await click('Edit', record);
    await pick('state', 'NOT_ASSESSED');
    await click('Confirm');
    expect(page()).toContain('This state says that there is no result or information');
    await pick('state', 'POSITIVE');
    await type('entry', '2.4');
    await click('Confirm');
    const amh = state.current()!.records.find((item) => item.concept === 'lab.amh_result')!;
    expect(amh).toMatchObject({
      entry: '2.4',
      classification: 'NORMAL',
      origin: 'UNRESOLVED',
    });
  });

  it('opens an empty record when a field is added again (CI-15, CI-21)', async () => {
    await click('Vignette 1');
    await open('Female partner', 'Testosterone');
    expect(root.querySelector<HTMLInputElement>('[name="entry"]')!.value).toBe('');
    expect(root.querySelector('input[name="state"]:checked')).toBeNull();
    expect(root.querySelector<HTMLSelectElement>('select[name="origin"]')!.value).toBe(
      'UNRESOLVED',
    );
  });

  it('asks before discarding an unfinished edit or replacing a case (criteria 4, 23)', async () => {
    await click('Vignette 2');
    await open('Couple', 'Other information');
    await type('entry', 'unfinished');
    await click('Results');
    expect(page()).toContain('Discard them?');
    await click('Cancel', root.querySelector('.dialog')!);
    expect(root.querySelector<HTMLTextAreaElement>('[name="entry"]')!.value).toBe('unfinished');
    await click('Results');
    await click('Discard changes');
    expect(page()).toContain('There is no result for this case yet.');

    const before = state.current();
    await click('Start or load another case');
    await click('Vignette 3');
    await click('Cancel', root.querySelector('.dialog')!);
    expect(state.current()).toBe(before);
    await click('Vignette 3');
    await click('Replace the case');
    expect(state.current()!.records).toHaveLength(10);
  });

  it('assesses, marks the result as stale, and keeps it readable (criteria 13, 20)', async () => {
    await click('Vignette 1');
    await click('Assess this case');
    expect(page()).toContain('An assessment is in progress.');
    const request = http.expectOne(() => true);
    request.flush({ ...RESPONSES['vignette-1'], caseId: request.request.body.caseId });
    await fixture.whenStable();
    expect(page()).toContain('Polycystic ovary syndrome (PCOS)');
    await click('Case information');
    // The first record is the required age, which cannot be removed.
    await click('Remove', root.querySelectorAll('.record')[1]);
    await click('Remove', root.querySelector('.dialog')!);
    await click('Results');
    expect(page()).toContain('Does not reflect the current case');
    expect(page()).toContain('do not confirm a diagnosis');
    http.expectOne(() => true).error(new ProgressEvent('error'));
    await fixture.whenStable();
    expect(page()).toContain('No assessment was received.');
  });

  it('leads from a returned error to the record and field concerned (criterion 17, CI-20)', async () => {
    await click('Vignette 4');
    await click('Assess this case');
    http
      .expectOne(() => true)
      .flush(
        {
          code: 'VALIDATION_FAILED',
          message: 'ignored',
          errors: [
            {
              code: 'CONTRADICTORY_INVESTIGATION_LIFECYCLE',
              path: '/partnerTwo/inputs/0/investigationLifecycle',
              inputId: 'r6',
              rule: 'L12',
              message: 'ignored',
            },
            {
              code: 'INVALID_VALUE',
              path: '/partnerOne/inputs/0/valueAsRecorded',
              inputId: null,
              rule: null,
              message: 'ignored',
            },
            { code: 'REQUIRED', path: '/caseId', inputId: null, rule: null, message: 'ignored' },
          ],
        },
        { status: 400, statusText: 'Bad Request' },
      );
    await fixture.whenStable();
    await click('Case information');
    const list = root.querySelector('section.failure')!;
    expect(list.querySelectorAll('li')).toHaveLength(3);
    expect(list.textContent).toContain('Semen analysis (Male partner):');
    expect(list.textContent).toContain('Age (Female partner):');
    expect(list.textContent).toContain('The case as a whole:');
    expect(list.textContent).not.toContain('ignored');
    await click('Go to this record', list);
    expect(root.querySelector('form')!.textContent).toContain(
      'but the investigation was not performed.',
    );
  });

  describe('the link from a suggestion', () => {
    const LINK = 'Go to the investigation questions';
    beforeEach(() => document.body.append(root));
    afterEach(() => root.remove());

    /** Answers with a stored response, in which an added record is named `added`. */
    async function answer(scenario: string, added = 'added'): Promise<void> {
      const request = http.expectOne(() => true);
      const response = JSON.parse(
        JSON.stringify(RESPONSES[scenario]).replaceAll('"added"', JSON.stringify(added)),
      );
      request.flush({ ...response, caseId: request.request.body.caseId });
      await fixture.whenStable();
    }
    async function assessed(vignette: number): Promise<void> {
      await click(`Vignette ${vignette}`);
      await click('Assess this case');
      await answer(`vignette-${vignette}`);
      await click('Results');
    }
    /** Follows the link in the result section of this person, at the question or on the card. */
    async function follow(person: string, place: '.question' | 'app-investigation-card') {
      const found = [...section(person).querySelectorAll(place)].find((item) =>
        item.querySelector('button'),
      )!;
      await click(LINK, found);
    }
    const value = (name: string) =>
      root.querySelector<HTMLSelectElement | HTMLTextAreaElement>(`form [name="${name}"]`)!.value;
    const applies = () => root.querySelector('select[name="applicability"]');

    it.each(['.question', 'app-investigation-card'] as const)(
      'opens an empty form at the question from %s (TASK-048, criterion 1)',
      async (place) => {
        await assessed(7);
        const before = state.current();
        await follow('Female partner', place);
        expect(root.querySelectorAll('form')).toHaveLength(1);
        expect(section('Female partner').querySelector('form h4')!.textContent).toBe(
          'Add: Pelvic ultrasound',
        );
        for (const name of ['applicability', 'performance', 'description']) {
          expect(value(name)).toBe('');
        }
        expect(value('origin')).toBe('UNRESOLVED');
        // Asked only for a performed investigation without a result.
        expect(root.querySelector('form [name="availability"]')).toBeNull();
        expect(root.querySelector('input:checked')).toBeNull();
        expect(document.activeElement).toBe(applies());
        expect(scrolled).toEqual([applies()]);
        expect(state.current()).toBe(before);
      },
    );

    it('opens the only record with its answers and adds nothing (criterion 1)', async () => {
      await assessed(7);
      const before = state.current()!;
      await follow('Male partner', 'app-investigation-card');
      expect(root.querySelectorAll('form')).toHaveLength(1);
      expect(section('Male partner').querySelector('form h4')!.textContent).toBe(
        'Edit: Semen analysis',
      );
      expect(value('applicability')).toBe('');
      expect(value('performance')).toBe('NOT_PERFORMED');
      expect(root.querySelector('form [name="availability"]')).toBeNull();
      expect(value('context')).toBe('Partner not yet tested');
      expect(document.activeElement).toBe(applies());

      await select('applicability', 'APPLICABLE');
      expect(state.current()).toBe(before);
      await click('Confirm');
      const after = state.current()!;
      expect(after.records).toEqual(
        before.records.map((item) =>
          item.concept === 'investigation.semen_analysis'
            ? { ...item, applicability: 'APPLICABLE' }
            : item,
        ),
      );
      const request = http.expectOne(() => true);
      expect(request.request.body.partnerTwo.inputs).toHaveLength(1);
      expect(request.request.body.partnerTwo.inputs[0].investigationLifecycle).toEqual({
        applicability: 'APPLICABLE',
        performance: 'NOT_PERFORMED',
      });
      request.error(new ProgressEvent('error'));
      await fixture.whenStable();
    });

    it('lets the doctor choose between several records (criterion 1)', async () => {
      state.start(7);
      const [semen] = state.current()!.records.filter((item) => item.subject === 'male');
      const { id: _, ...copy } = semen;
      state.correct({ ...semen, applicability: 'APPLICABLE' });
      state.add({ ...copy, applicability: 'UNKNOWN', performance: null, context: 'second' });
      await fixture.whenStable();
      await click('Assess this case');
      await answer('vignette-7-semen-two-records', state.current()!.records.at(-1)!.id);
      await click('Results');
      const before = state.current();
      await follow('Male partner', '.question');

      expect(root.querySelector('form')).toBeNull();
      const choice = section('Male partner').querySelector('[role="group"]')!;
      expect(choice.textContent).toContain(
        'Several records exist for this investigation. Choose the one to edit.',
      );
      expect(document.activeElement).toBe(choice);
      const options = [...choice.querySelectorAll('.record')];
      expect(options).toHaveLength(2);
      await click('Edit this record', options[1]);
      expect(root.querySelectorAll('form')).toHaveLength(1);
      expect(value('context')).toBe('second');
      expect(value('applicability')).toBe('UNKNOWN');
      expect(document.activeElement).toBe(applies());
      await click('Cancel', root.querySelector('form')!);
      expect(state.current()).toBe(before);

      await click('Results');
      await follow('Male partner', '.question');
      await click('Cancel', section('Male partner').querySelector('[role="group"]')!);
      expect(root.querySelector('form, .editor[role="group"]')).toBeNull();
      expect(state.current()).toBe(before);
    });

    it('never opens the other partner’s record of the same investigation (criterion 1)', async () => {
      await click('Start an empty case');
      state.add({
        ...emptyContent(),
        concept: 'investigation.prolactin_measurement',
        subject: 'male',
        state: 'NOT_ASSESSED',
        origin: 'UNRESOLVED',
        context: 'his record',
      });
      for (const [partner, person, heading] of [
        ['PARTNER_ONE', 'Female partner', 'Add: Prolactin measurement'],
        ['PARTNER_TWO', 'Male partner', 'Edit: Prolactin measurement'],
      ] as const) {
        await click('Results');
        TestBed.inject(FollowedLink).follow({ partner, investigation: 'PROLACTIN_MEASUREMENT' });
        await click('Case information');
        expect(root.querySelectorAll('form')).toHaveLength(1);
        expect(section(person).querySelector('form h4')!.textContent).toBe(heading);
        expect(value('context')).toBe(partner === 'PARTNER_TWO' ? 'his record' : '');
      }
    });

    it('opens the unclassified record at its classification, and chooses nothing (FAR-114)', async () => {
      await click('Vignette 1');
      const raised = state
        .current()!
        .records.find(({ concept }) => concept === 'lab.testosterone_result')!;
      state.correct({ ...raised, classification: null, entry: '3.1', unit: 'nmol/L' });
      await click('Assess this case');
      await answer('vignette-1-testosterone-unclassified');
      await click('Results');
      const before = state.current()!;
      const tested = before.records.find(({ id }) => id === raised.id)!;
      const link = 'button[aria-label^="Go to this record: Testosterone result"]';
      root.querySelector<HTMLButtonElement>(link)!.click();
      await fixture.whenStable();

      expect(root.querySelectorAll('form')).toHaveLength(1);
      expect(section('Female partner').querySelector('form h4')!.textContent).toBe(
        'Edit: Testosterone result',
      );
      const focused = document.activeElement as HTMLInputElement;
      expect([focused.name, focused.value, focused.checked]).toEqual(['classification', '', true]);
      expect(tested.classification).toBeNull();
      await click('Cancel', root.querySelector('form')!);
      expect(state.current()).toBe(before);

      // A record that was removed in the meantime opens nothing.
      await click('Results');
      state.remove(tested.id);
      await fixture.whenStable();
      root.querySelector<HTMLButtonElement>(link)!.click();
      await fixture.whenStable();
      expect(root.querySelector('form')).toBeNull();
      // Removing a record assesses the case again.
      http.expectOne(() => true).error(new ProgressEvent('error'));
      await fixture.whenStable();
    });

    it('changes nothing and assesses nothing when cancelled or discarded (criterion 2)', async () => {
      await assessed(5);
      const before = state.current();
      const result = state.result();
      await follow('Female partner', '.question');
      await click('Cancel', root.querySelector('form')!);
      expect(root.querySelector('form')).toBeNull();

      await click('Results');
      await follow('Female partner', '.question');
      await select('applicability', 'APPLICABLE');
      await click('Cancel', root.querySelector('form')!);
      expect(page()).toContain('Discard them?');
      await click('Discard changes');
      expect(root.querySelector('form')).toBeNull();
      http.expectNone(() => true);
      expect(state.current()).toBe(before);
      expect(state.result()).toBe(result);
      expect(state.stale()).toBe(false);
    });

    it('creates one record on confirmation and shows the new result (criteria 2, 3)', async () => {
      await assessed(5);
      const before = state.current()!.records;
      await follow('Female partner', 'app-investigation-card');
      // Nothing is supplied, so nothing can be confirmed.
      await click('Confirm');
      expect(state.current()!.records).toBe(before);
      expect(page()).toContain('Enter the information or choose an answer.');
      await select('applicability', 'APPLICABLE');
      await select('performance', 'NOT_PERFORMED');
      await select('origin', 'PATIENT_REPORTED');
      await click('Confirm');
      const added = state.current()!.records.at(-1)!;
      expect(state.current()!.records).toEqual([...before, added]);
      expect(added).toMatchObject({
        concept: 'investigation.tubal_patency_assessment',
        subject: 'female',
        applicability: 'APPLICABLE',
        performance: 'NOT_PERFORMED',
        state: 'NOT_ASSESSED',
        origin: 'PATIENT_REPORTED',
      });
      await click('Results');
      expect(page()).toContain('Does not reflect the current case');
      await answer('vignette-5-tubal-applicable', added.id);
      // The answer changes the reason. The investigation is still a suggestion.
      const shown = section('Female partner').textContent!;
      expect(shown).toContain('Recorded as not performed.');
      expect(shown).not.toContain('No record of this investigation.');
      expect(
        new Set(
          [
            ...section('Female partner').querySelectorAll(
              '.section-content button:not(.group-toggle)',
            ),
          ].map((item) => item.textContent!.trim()),
        ),
      ).toEqual(new Set([LINK]));
    });

    it('shows only the result of the current case after an answer, a correction and a removal', async () => {
      const STALE = 'Does not reflect the current case';
      const suggestions = () => section('Female partner').querySelectorAll('.question button');
      await assessed(5);
      expect(suggestions()).toHaveLength(1);

      // An answer. The assessment of it is overtaken by the correction, so it is never shown.
      state.add({
        ...emptyContent(),
        concept: 'investigation.tubal_patency_assessment',
        subject: 'female',
        state: 'NOT_ASSESSED',
        performance: 'NOT_PERFORMED',
        origin: 'OTHER',
      });
      await fixture.whenStable();
      const overtaken = http.expectOne(() => true);
      const added = state.current()!.records.at(-1)!;
      state.correct({ ...added, performance: null, state: 'POSITIVE', classification: 'OPEN' });
      await fixture.whenStable();
      expect(overtaken.cancelled).toBe(true);
      expect(page()).toContain(STALE);
      await answer('vignette-5-tubal-result', added.id);
      expect(page()).not.toContain(STALE);
      expect(page()).toContain('Tubal patency assessment: Open');
      expect(suggestions()).toHaveLength(0);

      // A removal whose assessment fails: the old result stays marked and is not called current.
      state.remove(added.id);
      await fixture.whenStable();
      http.expectOne(() => true).error(new ProgressEvent('error'));
      await fixture.whenStable();
      expect(page()).toContain(STALE);
      state.assess();
      await answer('vignette-5');
      expect(page()).not.toContain(STALE);
      expect(page()).not.toContain('Tubal patency assessment: Open');
      expect(suggestions()).toHaveLength(1);
      expect(page()).toContain('No record of this investigation.');
    });

    it('does not open the form again on returning to the case information', async () => {
      await assessed(5);
      await follow('Female partner', '.question');
      await click('Results');
      await click('Case information');
      expect(root.querySelector('form')).toBeNull();
      await click('Start or load another case');
      await click('Back to the current case');
      expect(root.querySelector('form')).toBeNull();
      // A form opened in any other way receives the focus itself, not one of its questions.
      await open('Female partner', 'Pelvic ultrasound');
      expect(scrolled.at(-1)).toBe(root.querySelector('form'));
      expect(document.activeElement).toBe(root.querySelector('form'));
    });
  });

  describe('partner labels, scrolling and focus (TASK-052)', () => {
    beforeEach(() => document.body.append(root));
    afterEach(() => root.remove());
    const PARTNERS = ['Female partner', 'Male partner', 'Couple'] as const;
    const cards = (label: string) => [...section(label).querySelectorAll('article')];
    const card = (label: string, input: string) =>
      cards(label).find((item) => item.textContent!.includes(input))!;
    const adder = (label: string) => section(label).querySelector('.panel-heading > button')!;
    /** The element was scrolled to last and has the focus. */
    function expectFocus(element: Element | null | undefined, target = element): void {
      expect(element).toBeTruthy();
      expect(document.activeElement).toBe(element);
      expect(scrolled.at(-1)).toBe(target);
    }
    async function fill(entry: string): Promise<void> {
      await type('entry', entry);
      await select('origin', 'OTHER');
    }

    it('names the partner only in the heading and in accessible names (criterion 1)', async () => {
      for (const vignette of [1, 2, 3, 4, 5, 6, 7]) {
        state.start(vignette);
        await fixture.whenStable();
        for (const label of PARTNERS) {
          expect(section(label).querySelector('h2')!.textContent).toBe(label);
          for (const item of cards(label)) {
            expect(item.textContent).not.toMatch(/female partner|male partner|couple/i);
            expect(item.getAttribute('aria-label')).toMatch(new RegExp(`.+, ${label}$`));
          }
        }
        for (const button of root.querySelectorAll('section button:not(.section-toggle)')) {
          const label = button.closest('section')!.getAttribute('aria-label')!;
          const name = button.getAttribute('aria-label')!;
          expect(name.startsWith(button.textContent!.trim())).toBe(true);
          expect(name.endsWith(`, ${label}`)).toBe(true);
        }
      }
      expect(buttons(card('Female partner', 'Age')).map((item) => item.ariaLabel)).toEqual([
        'Edit Age, Female partner',
      ]);
      expect(buttons(card('Female partner', 'AMH result')).map((item) => item.ariaLabel)).toEqual([
        'Edit AMH result, Female partner',
        'Remove AMH result, Female partner',
      ]);
      await click('Remove', card('Female partner', 'AMH result'));
      expect(root.querySelector('.dialog')!.textContent).toContain('AMH result (Female partner)');
    });

    it('does not repeat the partner in a list or a form, for all sections (criterion 1)', async () => {
      await click('Start an empty case');
      for (const label of PARTNERS) {
        await click('Add information', section(label));
        const list = section(label).querySelector('.editor')!;
        expect(list.querySelector('h4')!.textContent).toBe('Add information');
        expect(list.getAttribute('aria-label')).toBe(`Add information, ${label}`);
        await click('Other information', section(label));
        const form = section(label).querySelector('form')!;
        expect(form.textContent).not.toContain(label);
        expect(form.getAttribute('aria-label')).toBe(`Add: Other information, ${label}`);
        expect(buttons(form).map((item) => item.ariaLabel)).toEqual([
          `Confirm Other information, ${label}`,
          `Cancel Other information, ${label}`,
        ]);
      }
    });

    it.each(PARTNERS)(
      'opens the list and the form at the start of the section: %s (criterion 3)',
      async (label) => {
        await click('Vignette 1');
        await click('Add information', section(label));
        const list = section(label).querySelector('.editor')!;
        const content = section(label).querySelector('.section-content')!;
        expect(content.previousElementSibling).toBe(section(label).querySelector('.panel-heading'));
        expect(content.firstElementChild).toBe(list);
        expectFocus(list.querySelector('input[type="search"]'), list);
        // Used again while the list is open, it leads back to the list.
        (document.activeElement as HTMLElement).blur();
        await click('Add information', section(label));
        expectFocus(section(label).querySelector('input[type="search"]'), list);

        await click('Other information', list);
        const form = section(label).querySelector('form')!;
        expect(content.firstElementChild).toBe(form.parentElement);
        expectFocus(form);
        expect(form.querySelector('input:checked')).toBeNull();
      },
    );

    it('opens a record at its place, also from another partner (criterion 3)', async () => {
      await click('Vignette 4');
      await click('Edit', card('Female partner', 'AMH result'));
      expectFocus(root.querySelector('form'));
      expect(root.querySelector('form')!.closest('article')).toBe(cards('Female partner')[2]);
      await click('Edit', card('Male partner', 'Semen analysis'));
      expect(root.querySelectorAll('form')).toHaveLength(1);
      expectFocus(section('Male partner').querySelector('article form'));
    });

    it('opens the form for a further record of the same input with the focus (criterion 3)', async () => {
      await click('Vignette 1');
      await open('Female partner', 'Menstrual pattern');
      expectFocus(section('Female partner').querySelector('form'));
      expect(root.querySelector<HTMLInputElement>('[name="shortestCycle"]')!.value).toBe('');
      await type('shortestCycle', '30');
      await click('Confirm');
      expect(
        cards('Female partner').filter((item) => item.ariaLabel!.startsWith('Menstrual pattern,')),
      ).toHaveLength(2);
      expectFocus(cards('Female partner').at(-1));
      await open('Female partner', 'Testosterone');
      expectFocus(root.querySelector('form'));
      await click('Cancel', root.querySelector('form')!);
      expectFocus(adder('Female partner'));
    });

    it.each(PARTNERS)(
      'moves on after confirming and cancelling: %s (criterion 3)',
      async (label) => {
        await click('Start an empty case');
        await click('Add information', section(label));
        await click('Cancel', section(label));
        expectFocus(adder(label));
        await open(label, 'Other information');
        await click('Cancel', section(label));
        expectFocus(adder(label));
        await open(label, 'Other information');
        await fill('first');
        await click('Confirm');
        expectFocus(cards(label)[0]);
        await click('Edit', cards(label)[0]);
        await type('entry', 'changed');
        await click('Confirm');
        expectFocus(cards(label)[0]);
        expect(cards(label)[0].textContent).toContain('changed');
        await click('Edit', cards(label)[0]);
        await click('Cancel', section(label));
        expectFocus(cards(label)[0]);
      },
    );

    it('keeps the form and the focus when an unfinished edit is not discarded', async () => {
      await click('Vignette 1');
      await open('Female partner', 'Other information');
      await type('entry', 'unfinished');
      const form = root.querySelector('form')!;
      scrolled.length = 0;
      await click('Add information', section('Couple'));
      await click('Cancel', root.querySelector('.dialog')!);
      expect(root.querySelector('form')).toBe(form);
      expect(root.querySelector('.picker')).toBeNull();
      expect(scrolled).toEqual([]);
      await click('Add information', section('Couple'));
      await click('Discard changes');
      expect(root.querySelector('form')).toBeNull();
      expectFocus(
        section('Couple').querySelector('input[type="search"]'),
        section('Couple').querySelector('.editor'),
      );
    });

    it('moves to the next record, the previous one or "Add information" after removal', async () => {
      await click('Vignette 4');
      const remove = async (label: string, index: number) => {
        await click('Remove', cards(label)[index]);
        await click('Remove', root.querySelector('.dialog')!);
      };
      const icon = (item: Element, name: string) =>
        buttons(item).find((button) => button.ariaLabel!.startsWith(name));
      const action = (item: Element) => icon(item, 'Edit');
      const [first, second, third] = cards('Female partner');
      await click('Remove', second);
      await click('Cancel', root.querySelector('.dialog')!);
      expectFocus(icon(second, 'Remove'));
      await remove('Female partner', 1);
      expect(cards('Female partner')).not.toContain(second);
      expect(cards('Female partner').slice(0, 2)).toEqual([first, third]);
      expectFocus(action(third));
      await remove('Female partner', cards('Female partner').length - 1);
      expectFocus(action(cards('Female partner').at(-1)!));
      await remove('Male partner', 0);
      expectFocus(adder('Male partner'));
    });

    it('keeps an unknown error code in “Reference details” below the list (FAR-097)', async () => {
      await click('Vignette 4');
      await click('Assess this case');
      const error = { path: null, inputId: 'r6', rule: null, message: '' };
      http
        .expectOne(() => true)
        .flush(
          {
            code: 'VALIDATION_FAILED',
            message: '',
            errors: [
              { ...error, code: 'SOMETHING_NEW' },
              { ...error, code: 'INVALID_VALUE' },
            ],
          },
          { status: 400, statusText: 'Bad Request' },
        );
      await fixture.whenStable();
      await click('Case information');
      const failure = root.querySelector('section.failure')!;
      const [first] = failure.querySelectorAll('li');
      expect(first.textContent).toContain(
        'This was not accepted by the assessment. The code is in a closed “Reference details” section below the list of errors.',
      );
      const details = failure.querySelector('details')!;
      expect(details.open).toBe(false);
      expect(details.querySelector('summary')!.ariaLabel).toBe(
        'Reference details: The assessment did not accept these entries',
      );
      expect(details.querySelectorAll('li')).toHaveLength(1);
      expect(details.textContent).toContain('SOMETHING_NEW');
      details.remove();
      expect(page()).not.toContain('SOMETHING_NEW');
    });

    it('leads from a returned error to the form (criteria 1, 3)', async () => {
      await click('Vignette 4');
      await click('Assess this case');
      const error = { code: 'INVALID_VALUE', path: null, inputId: 'r6', rule: null, message: '' };
      http
        .expectOne(() => true)
        .flush(
          { code: 'VALIDATION_FAILED', message: '', errors: [error] },
          { status: 400, statusText: 'Bad Request' },
        );
      await fixture.whenStable();
      await click('Case information');
      const [link] = buttons(root.querySelector('section.failure')!);
      expect(link.ariaLabel).toBe('Go to this record: Semen analysis, Male partner');
      for (let time = 0; time < 2; time++) {
        (document.activeElement as HTMLElement).blur();
        link.click();
        await fixture.whenStable();
        expectFocus(section('Male partner').querySelector('article form'));
      }
    });
  });
});
