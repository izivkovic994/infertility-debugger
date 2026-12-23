import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import type { ComponentFixture } from '@angular/core/testing';
import { TestBed } from '@angular/core/testing';

import { RESPONSES } from '../testing/responses';
import { App } from './app';
import { CaseState } from './case/case-state';

describe('App', () => {
  let fixture: ComponentFixture<App>;
  let root: HTMLElement;
  let http: HttpTestingController;
  let state: CaseState;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(App);
    root = fixture.nativeElement as HTMLElement;
    http = TestBed.inject(HttpTestingController);
    state = TestBed.inject(CaseState);
    await fixture.whenStable();
  });
  afterEach(() => http.verify());

  const page = () => (root.textContent ?? '').replace(/\s+/g, ' ');
  const buttons = (within: Element = root) => [...within.querySelectorAll('button')];
  async function click(label: string, within: Element = root): Promise<void> {
    const button = buttons(within).find((item) => item.textContent!.trim().startsWith(label));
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
    expect(page()).toContain('This case is not saved.');
    await click(choice);
    expect(state.current()).not.toBeNull();
    expect(root.querySelector('input[type="radio"], select, .dialog')).toBeNull();
    expect(
      [...root.querySelectorAll('section[aria-label] h2')].map((item) => item.textContent),
    ).toEqual(['Female partner', 'Male partner', 'Couple']);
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

  it('records a classified laboratory result that only the doctor classifies (CI-13, CI-29, CI-30)', async () => {
    await click('Start an empty case');
    await open('Female partner', 'FSH result');
    expect(root.querySelector('input[name="state"]:checked')).toBeNull();
    expect(
      root.querySelector<HTMLInputElement>('input[name="classification"]:checked')!.value,
    ).toBe('');
    expect(root.querySelector<HTMLSelectElement>('select[name="origin"]')!.value).toBe('');
    expect(page()).toContain('How was this result described?');
    await type('entry', 'low');
    expect(
      root.querySelector<HTMLInputElement>('input[name="classification"]:checked')!.value,
    ).toBe('');
    await click('Confirm');
    expect(page()).toContain('Choose a state.');
    expect(page()).toContain('Choose where this information comes from.');
    expect(state.current()!.records).toHaveLength(0);
    await pick('state', 'POSITIVE');
    await pick('classification', 'LOW');
    await select('origin', 'LABORATORY_REPORTED');
    await click('Confirm');
    expect(state.current()!.records[0]).toMatchObject({
      subject: 'female',
      entry: 'low',
      classification: 'LOW',
      origin: 'LABORATORY_REPORTED',
    });
    expect(section('Female partner').textContent).toContain('Result reported');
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
    expect(female).toHaveLength(31);
    expect(male).toHaveLength(17);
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
    expect(page()).toContain('No approved input in this section matches this search.');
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
      await pick('state', 'POSITIVE');
      await select('origin', 'OTHER');
      await click('Confirm');
      await click('Correct', section(label));
      expect(root.querySelectorAll('form select')).toHaveLength(1);
      await click('Cancel', root.querySelector('form')!);
      await click('Assess this case');
      const { body } = http.expectOne(() => true).request;
      const containers = {
        partnerOne: body.partnerOne.inputs,
        partnerTwo: body.partnerTwo.inputs,
        couple: body.couple.inputs,
        unresolvedInputs: body.unresolvedInputs,
      };
      for (const [name, inputs] of Object.entries(containers)) {
        expect(inputs).toHaveLength(name === container ? 1 : 0);
      }
      expect(body[container].inputs[0].attribution).toEqual({ subject });
    },
  );

  it('states the specimen provider and which other answer is needed (CI-7, CI-18, CI-27)', async () => {
    await click('Start an empty case');
    await open('Male partner', 'Semen analysis');
    expect(page()).toContain('the male partner provides the specimen.');
    await pick('state', 'NOT_APPLICABLE');
    expect(page()).toContain('also needs the answer “Not applicable”');
    for (const name of ['applicability', 'performance', 'availability']) {
      expect(root.querySelector<HTMLSelectElement>(`select[name="${name}"]`)!.value).toBe('');
    }
    await select('availability', 'AVAILABLE');
    expect(page()).toContain('also needs the result as reported');
    expect(root.querySelector<HTMLSelectElement>('select[name="performance"]')!.value).toBe('');
  });

  it('keeps the value when the state changes, and names a contradiction (CI-9, CI-26)', async () => {
    await click('Vignette 7');
    const record = [...root.querySelectorAll('.record')].find((item) =>
      item.textContent!.includes('AMH result'),
    )!;
    await click('Correct', record);
    await pick('state', 'NOT_ASSESSED');
    expect(root.querySelector<HTMLInputElement>('[name="entry"]')!.value).toBe('normal');
    await click('Confirm');
    expect(page()).toContain('This state says that there is no result or information');
    await pick('state', 'POSITIVE');
    await type('entry', 'normal, repeated');
    await click('Confirm');
    const amh = state.current()!.records.find((item) => item.concept === 'lab.amh_result')!;
    expect(amh).toMatchObject({
      entry: 'normal, repeated',
      classification: 'NORMAL',
      origin: 'UNRESOLVED',
    });
  });

  it('opens an empty record for Add another (CI-15, CI-21)', async () => {
    await click('Vignette 1');
    const record = [...root.querySelectorAll('.record')].find((item) =>
      item.textContent!.includes('Testosterone'),
    )!;
    await click('Add another', record);
    expect(root.querySelector<HTMLInputElement>('[name="entry"]')!.value).toBe('');
    expect(root.querySelector('input[name="state"]:checked')).toBeNull();
    expect(root.querySelector<HTMLSelectElement>('select[name="origin"]')!.value).toBe('');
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
    await click('Remove', root.querySelector('.record')!);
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
              inputId: 'r4',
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
});
