import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import type { ComponentFixture } from '@angular/core/testing';
import { TestBed } from '@angular/core/testing';

import { RESPONSES } from '../../testing/responses';
import { App } from '../app';
import { CaseState } from '../case/case-state';
import css from '../../styles.css' with { loader: 'text' };
import { M20, PROVISIONAL, STALE } from '../results/wording';

const PERSONS = ['Female partner', 'Male partner', 'Couple'];
const URL = 'http://127.0.0.1:8080/api/assessments/evaluate';

describe('sections of the partners and the couple (CFC-040 to CFC-047)', () => {
  let fixture: ComponentFixture<App>;
  let root: HTMLElement;
  let http: HttpTestingController;
  let state: CaseState;
  const scrollIntoView = Element.prototype.scrollIntoView;

  beforeEach(async () => {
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
    root.remove();
    Element.prototype.scrollIntoView = scrollIntoView;
    http.verify();
  });

  const section = (label: string) =>
    root.querySelector<HTMLElement>(`section.subject-section[aria-label="${label}"]`)!;
  const heading = (label: string) =>
    section(label).querySelector<HTMLButtonElement>('.section-toggle')!;
  const note = (label: string) =>
    section(label).querySelector('.section-note')?.textContent?.trim() ?? '';
  /** Whether each section is open: what assistive technology is told, and what is shown. */
  const opened = () =>
    [...root.querySelectorAll('section.subject-section')].map((item) => {
      const button = item.querySelector('.section-toggle')!;
      const content = item.querySelector<HTMLElement>('.section-content')!;
      expect(button.getAttribute('aria-controls')).toBe(content.id);
      expect(button.getAttribute('aria-expanded')).toBe(String(!content.hidden));
      return !content.hidden;
    });
  async function press(button: HTMLElement): Promise<void> {
    button.click();
    await fixture.whenStable();
  }
  async function click(label: string, within: Element = root): Promise<void> {
    const button = [...within.querySelectorAll('button')].find((item) =>
      (item.textContent!.trim() || item.ariaLabel || '').startsWith(label),
    )!;
    await press(button);
  }
  async function start(vignette: number | null): Promise<void> {
    state.start(vignette);
    await fixture.whenStable();
  }
  async function answer(name: string): Promise<void> {
    const request = http.expectOne(URL);
    request.flush({ ...RESPONSES[name], caseId: request.request.body.caseId });
    await fixture.whenStable();
  }
  async function assessed(vignette: number): Promise<void> {
    await start(vignette);
    await click('Assess this case');
    await answer(`vignette-${vignette}`);
  }

  it('has the same name, icon and color key for a person on both pages (CFC-040, CFC-041)', async () => {
    await assessed(1);
    const looks = () =>
      PERSONS.map((label) => [
        section(label).dataset['section'],
        heading(label).textContent!.trim(),
        heading(label).querySelector('svg:not(.arrow)')!.innerHTML,
      ]);
    const results = looks();
    await click('Case information');
    expect(looks()).toEqual(results);
    expect(new Set(results.map(([, , icon]) => icon)).size).toBe(3);
  });

  it('keeps the approved colors with a contrast of at least 4.5 : 1 (CFC-041)', () => {
    const luminance = (color: string) =>
      [1, 3, 5]
        .map((at) => parseInt(color.slice(at, at + 2), 16) / 255)
        .map((part) => (part <= 0.04045 ? part / 12.92 : ((part + 0.055) / 1.055) ** 2.4))
        .reduce((sum, part, index) => sum + part * [0.2126, 0.7152, 0.0722][index], 0);
    for (const [key, color, tint] of [
      ['female', '#6b3fa0', '#f3eef9'],
      ['male', '#00687a', '#e6f2f4'],
      ['couple', '#4a5563', '#eef0f3'],
    ]) {
      expect(css.replace(/\s+/g, ' ')).toContain(
        `.subject-section[data-section='${key}'] { --section: ${color}; --tint: ${tint}; }`,
      );
      // White text and icons on the color of the section.
      expect(1.05 / (luminance(color) + 0.05)).toBeGreaterThanOrEqual(4.5);
      // The icon of a group, and the gray name of an empty group, on the light color.
      for (const ink of [color, '#55606d']) {
        const contrast = (luminance(tint) + 0.05) / (luminance(ink) + 0.05);
        expect(contrast).toBeGreaterThanOrEqual(4.5);
      }
    }
  });

  it('opens and closes with its heading, a real button, and says what it holds (CFC-042, CFC-043)', async () => {
    await start(1);
    expect(opened()).toEqual([true, true, true]);
    expect(PERSONS.map(note)).toEqual(['', '', '']);
    for (const label of PERSONS) {
      expect(heading(label).tagName).toBe('BUTTON');
      await press(heading(label));
      const count = section(label).querySelectorAll('article').length;
      expect(note(label)).toBe(count === 1 ? '1 record' : `${count} records`);
      const described = heading(label).getAttribute('aria-describedby')!;
      expect(document.getElementById(described)!.textContent!.trim()).toBe(note(label));
    }
    expect(opened()).toEqual([false, false, false]);
    await press(heading('Couple'));
    expect(opened()).toEqual([false, false, true]);
    await start(null);
    await press(heading('Male partner'));
    expect(note('Male partner')).toBe('No records');
  });

  it('closes and opens all sections of a page (CFC-042)', async () => {
    await assessed(3);
    expect(opened()).toEqual([true, true, true, true]);
    await click('Collapse all');
    expect(opened()).toEqual([false, false, false, false]);
    await click('Case information');
    expect(opened()).toEqual([true, true, true]);
    await click('Results');
    await click('Expand all');
    expect(opened()).toEqual([true, true, true, true]);
  });

  it.each(Object.keys(RESPONSES).filter((name) => /^vignette-\d$/.test(name)))(
    'counts what a closed section of the results shows: %s (CFC-043, CFC-047)',
    async (name) => {
      await assessed(Number(name.at(-1)));
      const inside = (label: string, group: string, selector: string) =>
        section(label).querySelectorAll(`[data-group="${group}"] ${selector}`).length;
      const expected = PERSONS.map((label) => [
        inside(label, 'supported', 'app-candidate-card'),
        inside(label, 'consider', 'app-candidate-card'),
        inside(label, 'classify', '.classify'),
        inside(label, 'suggested', 'app-investigation-card'),
      ]);
      const limited = PERSONS.map((label) =>
        [...section(label).querySelectorAll('.limitations li')].some(
          (item) => !item.closest('details'),
        ),
      );
      await click('Collapse all');
      PERSONS.forEach((label, index) => {
        expect(note(label).match(/\d+/g)!.map(Number)).toEqual(expected[index]);
        if (limited[index]) expect(note(label)).toContain('Contains limitations.');
      });
      expect(note('Whole assessment')).toBe('Contains limitations.');
    },
  );

  it('uses the approved words for the numbers (CFC-043)', async () => {
    await assessed(1);
    await press(heading('Female partner'));
    expect(note('Female partner')).toMatch(
      /^1 supported cause, 0 causes to consider, 0 entries to classify, 4 suggested investigations\./,
    );
  });

  it('keeps the state of both pages until the case is replaced (CFC-044)', async () => {
    await assessed(1);
    await press(heading('Male partner'));
    await click('Case information');
    await press(heading('Couple'));
    state.correct({ ...state.current()!.records.at(-1)!, description: 'Changed' });
    await answer('vignette-1');
    expect(opened()).toEqual([true, true, false]);
    await click('Results');
    expect(opened()).toEqual([true, false, true, true]);
    await click('Case information');
    expect(opened()).toEqual([true, true, false]);
    await start(2);
    expect(opened()).toEqual([true, true, true]);
  });

  it('opens when a link leads into it, and stays open afterwards (CFC-045)', async () => {
    await assessed(4);
    await click('Case information');
    await click('Collapse all');
    await click('Results');
    await click('Go to the investigation questions', section('Male partner'));
    expect(opened()).toEqual([false, true, false]);
    expect(section('Male partner').contains(document.activeElement)).toBe(true);
    await click('Cancel', section('Male partner').querySelector('form')!);
    expect(opened()).toEqual([false, true, false]);
  });

  it('opens for a rejected entry, and may be closed again (CFC-045)', async () => {
    await start(1);
    await click('Collapse all');
    await click('Assess this case');
    const male = state.current()!.records.find(({ subject }) => subject === 'male')!;
    http.expectOne(URL).flush(
      {
        code: 'VALIDATION_FAILED',
        message: '',
        errors: [
          {
            code: 'INVALID_VALUE',
            path: '/partnerTwo/inputs/0/value',
            inputId: male.id,
            message: '',
          },
        ],
      },
      { status: 400, statusText: 'Bad Request' },
    );
    await fixture.whenStable();
    await click('Case information');
    expect(opened()).toEqual([false, true, false]);
    await press(heading('Male partner'));
    await click('Results');
    await click('Case information');
    expect(opened()).toEqual([false, false, false]);
  });

  it('opens when the required age is missing (CFC-045)', async () => {
    await start(1);
    await click('Collapse all');
    state.remove(state.current()!.records.find(({ concept }) => concept.includes('age'))!.id);
    await fixture.whenStable();
    expect(state.ageMissing()).toBe(true);
    expect(opened()).toEqual([true, false, false]);
    await click('Collapse all');
    await click('Enter the age');
    expect(opened()).toEqual([true, false, false]);
  });

  it('cannot be closed while a form in it is open (CFC-045)', async () => {
    await start(1);
    await click('Collapse all');
    await click('Add information', section('Couple'));
    expect(opened()).toEqual([false, false, true]);
    expect(heading('Couple').disabled).toBe(true);
    expect(note('Couple')).toBe('Finish or cancel the entry to close this section.');
    await click('Expand all');
    await click('Collapse all');
    expect(opened()).toEqual([false, false, true]);
    await click('Cancel', section('Couple').querySelector('.editor')!);
    expect(heading('Couple').disabled).toBe(false);
    await press(heading('Couple'));
    expect(opened()).toEqual([false, false, false]);
  });

  it('keeps the provisional statement, the outdated mark and the coverage outside (criterion 12)', async () => {
    await assessed(1);
    await click('Collapse all');
    state.correct({ ...state.current()!.records.at(-1)!, description: 'Changed' });
    await fixture.whenStable();
    const outside = root.cloneNode(true) as HTMLElement;
    outside.querySelectorAll('.subject-section').forEach((item) => item.remove());
    for (const text of [PROVISIONAL, STALE, M20.short]) {
      expect(outside.textContent).toContain(text);
    }
    await answer('vignette-1');
  });

  describe('the four groups inside the results (CFC-060 to CFC-063)', () => {
    const NAMES = [
      'Supported causes',
      'Causes to consider',
      'Entries to classify',
      'Suggested investigations',
    ];
    const group = (label: string, name: string) =>
      [...section(label).querySelectorAll<HTMLElement>('app-result-group')].find(
        (item) => item.querySelector('.group-title')!.textContent === name,
      )!;
    const toggle = (label: string, name: string) =>
      group(label, name).querySelector<HTMLButtonElement>('.group-toggle')!;
    const isOpen = (label: string, name: string) => {
      const content = group(label, name).querySelector<HTMLElement>('.group-content');
      const expanded = toggle(label, name).getAttribute('aria-expanded');
      const shown = content !== null && !content.hidden;
      expect(expanded === 'true').toBe(shown);
      return shown;
    };
    const openGroups = () =>
      PERSONS.flatMap((label) =>
        NAMES.filter((name) => isOpen(label, name)).map((name) => `${label}, ${name}`),
      );
    const names = (label: string, name: string) =>
      group(label, name).querySelector('.group-names')?.textContent ?? '';

    it.each([1, 2, 3, 4, 5, 6, 7])(
      'start closed, and name and count everything they hold: vignette %s (CFC-060, CFC-061)',
      async (vignette) => {
        await assessed(vignette);
        expect(openGroups()).toEqual([]);
        for (const label of PERSONS) {
          expect(
            [...section(label).querySelectorAll('.group-title')]
              .map((item) => item.textContent)
              .slice(0, 4),
          ).toEqual(NAMES);
          for (const name of NAMES) {
            const shown = [
              ...group(label, name).querySelectorAll('.candidate > h5, app-investigation-card h5'),
            ].map((item) => item.textContent!.trim());
            const count = group(label, name).querySelector('.count')!.textContent;
            expect(count).toBe(String(shown.length));
            expect(names(label, name)).toBe(shown.join(', '));
            // Without content there is nothing to open.
            expect(toggle(label, name).disabled).toBe(!shown.length);
            expect(toggle(label, name).hasAttribute('aria-expanded')).toBe(shown.length > 0);
          }
        }
      },
    );

    it.each([1, 2, 3, 4, 5, 6, 7])(
      'are followed by groups that work the same way: vignette %s (CFC-064)',
      async (vignette) => {
        await assessed(vignette);
        const ENTRIES: Record<string, string> = {
          'Other causes': '.candidate > h5',
          'Other investigations': 'app-investigation-card h5',
          'Where guidelines differ': '.guideline-note > p:first-child',
          'Questions still open': '.question > p:first-child',
        };
        let seen = 0;
        for (const label of PERSONS) {
          // Everything in a section stands in a group, except its statement without a cause.
          expect(section(label).querySelectorAll('app-result-part')).toHaveLength(0);
          const further = [
            ...section(label).querySelectorAll<HTMLElement>('app-result-group'),
          ].slice(4);
          for (const item of further) {
            seen++;
            const name = item.querySelector('.group-title')!.textContent!;
            expect(isOpen(label, name)).toBe(false);
            // A group without content is left out (FAR-102).
            const count = Number(item.querySelector('.count')!.textContent);
            expect(count).toBeGreaterThan(0);
            expect(names(label, name)).not.toBe('');
            const entries = [...item.querySelectorAll(ENTRIES[name] ?? '.record')];
            if (name !== 'Basic work-up without a record') expect(entries).toHaveLength(count);
            if (name in ENTRIES) {
              for (const entry of entries) {
                expect(names(label, name)).toContain(entry.textContent!.trim());
              }
            }
            const limited = [...item.querySelectorAll('.limitations li')].some(
              (line) => !line.closest('details'),
            );
            if (limited) expect(item.textContent).toContain('Contains limitations.');
            await press(toggle(label, name));
            expect(isOpen(label, name)).toBe(true);
            expect(names(label, name)).toBe('');
            await press(toggle(label, name));
            expect(isOpen(label, name)).toBe(false);
          }
        }
        expect(seen).toBeGreaterThan(4);
      },
    );

    it('do not let a closed list of names be misunderstood (CFC-064)', async () => {
      await assessed(1);
      const closed = (name: string) =>
        group('Female partner', name).querySelector('.group-about')!.textContent;
      expect(closed('Other causes')).toContain('This does not exclude them.');
      expect(closed('Questions still open')).toContain('They are not findings.');
      await assessed(2);
      expect(closed('Other investigations')).toContain('None of them is outstanding.');
      // The status stands beside each name.
      expect(names('Female partner', 'Other investigations')).toContain(
        'Pelvic ultrasound (withheld)',
      );
      await assessed(7);
      expect(closed('Basic work-up without a record')).toContain('not a suggestion');
    });

    it('say what they are for, and that a closed one contains limitations (CFC-060, CFC-062)', async () => {
      await assessed(1);
      const about = (name: string) =>
        document.getElementById(toggle('Female partner', name).getAttribute('aria-describedby')!)!
          .textContent;
      expect(about('Supported causes')).toContain('provisional and not a diagnosis');
      expect(about('Suggested investigations')).toContain('not instructions to order a test');
      for (const name of NAMES) {
        const limited = [...group('Female partner', name).querySelectorAll('.limitations li')].some(
          (item) => !item.closest('details'),
        );
        if (limited) expect(about(name)).toContain('Contains limitations.');
      }
      const icons = NAMES.map(
        (name) => toggle('Female partner', name).querySelector('svg')!.innerHTML,
      );
      expect(new Set(icons).size).toBe(4);
    });

    it('stay as they are after a reassessment, until the case is replaced (CFC-063)', async () => {
      await assessed(1);
      await press(toggle('Female partner', 'Suggested investigations'));
      const opened = ['Female partner, Suggested investigations'];
      expect(openGroups()).toEqual(opened);
      expect(names('Female partner', 'Suggested investigations')).toBe('');
      await click('Case information');
      state.correct({ ...state.current()!.records.at(-1)!, description: 'Changed' });
      await fixture.whenStable();
      await click('Results');
      // An outdated result is marked on a closed group as well (FAR-007).
      expect(group('Female partner', 'Supported causes').textContent).toContain(STALE);
      await answer('vignette-1');
      expect(openGroups()).toEqual(opened);
      await press(toggle('Female partner', 'Suggested investigations'));
      expect(openGroups()).toEqual([]);
      await press(toggle('Female partner', 'Supported causes'));
      await assessed(1);
      expect(openGroups()).toEqual([]);
    });

    it('open and close with all sections (CFC-063)', async () => {
      await assessed(1);
      await click('Expand all');
      expect(openGroups()).toEqual([
        'Female partner, Supported causes',
        'Female partner, Suggested investigations',
      ]);
      const further = () => [...root.querySelectorAll('.further .group-toggle')];
      expect(further().every((item) => item.getAttribute('aria-expanded') === 'true')).toBe(true);
      await click('Collapse all');
      expect(further().some((item) => item.getAttribute('aria-expanded') === 'true')).toBe(false);
      await press(heading('Female partner'));
      expect(openGroups()).toEqual([]);
    });
  });
});
