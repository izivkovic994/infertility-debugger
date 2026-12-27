import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import type { Item } from '../../testing/inventory';
import {
  grouped,
  lost,
  lostInDetails,
  visibleItems,
  withDetailsClosed,
} from '../../testing/inventory';
import { RESPONSES } from '../../testing/responses';
import { scenarioCase, SCENARIOS } from '../../testing/scenarios';
import { CaseState } from '../case/case-state';
import { Results } from './results';

/** UX amendment, Section 17. This test stays in every later task and never becomes shorter. */
describe('nothing returned disappears from the results', () => {
  const NAMES = Object.keys(SCENARIOS);

  function render(name: string): HTMLElement {
    const submitted = scenarioCase(name);
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        {
          provide: CaseState,
          useValue: {
            current: signal(submitted),
            stale: signal(false),
            result: signal({ revision: 0, submitted, response: RESPONSES[name] }),
          },
        },
      ],
    });
    const fixture = TestBed.createComponent(Results);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }
  const items = (page: Element, name: string) => visibleItems(page, RESPONSES[name]);
  const label = ({ kind, what }: Item) => `${kind}: ${what}`;

  it.each(NAMES)('shows everything without opening a detail: %s', (name) => {
    const root = render(name);
    expect(root.querySelector('details[open]')).toBeNull();
    expect(lost(items(withDetailsClosed(root), name))).toEqual([]);
  });

  it.each(NAMES)('keeps the technical content in closed details: %s', (name) => {
    expect(lostInDetails(render(name), RESPONSES[name])).toEqual([]);
  });

  // It searches every response, so it takes longer than the default limit.
  it(
    'lists every returned record, and covers each kind of information',
    { timeout: 30_000 },
    () => {
      const kinds = new Map<string, number>();
      for (const name of NAMES) {
        const all = items(withDetailsClosed(render(name)), name);
        for (const { kind } of all) kinds.set(kind, (kinds.get(kind) ?? 0) + 1);
        const records = all.filter(({ kind }) =>
          ['record', 'negative finding', 'answer'].includes(kind),
        );
        expect(records.reduce((sum, { needed }) => sum + needed, 0)).toBe(SCENARIOS[name].length);
      }
      expect([...kinds.keys()].sort()).toEqual([
        'answer',
        'answer about the investigation',
        'cause named as not evaluated',
        'cause to consider',
        'conclusion',
        'connected cause',
        'contradiction',
        'counted feature',
        'differing records',
        'guideline note',
        'investigation status',
        'missing classification',
        'negative finding',
        'open question',
        'range comparison',
        'reason and source of a withheld test',
        'reason of a suggestion',
        'record',
        'result that does not fit',
        'safety statement',
        'supported cause',
        'unmet condition',
        'unmet condition on the card',
        'unsettled condition',
        'unsettled condition on the card',
        'work-up without a record',
      ]);
    },
  );

  // One complete search per item, so a large case takes longer than the default limit.
  it.each(NAMES)('notices each single item that disappears: %s', { timeout: 30_000 }, (name) => {
    const page = withDetailsClosed(render(name));
    const count = items(page, name).length;
    for (let index = 0; index < count; index++) {
      const copy = page.cloneNode(true) as Element;
      const item = items(copy, name)[index];
      // Of identical records, one disappears from each part and the others stay.
      const parts = grouped(item.shown, (element) =>
        element.closest('app-result-part, app-result-group'),
      );
      const gone = item.needed > 1 ? [...parts.values()].map(([first]) => first) : item.shown;
      gone.forEach((element) => element.remove());
      expect(lost(items(copy, name))).toContain(label(item));
    }
  });

  it('notices one of two identical records, and one that differs only in its state', () => {
    const page = withDetailsClosed(render('identical-records'));
    const acne = () => items(page, 'identical-records').filter(({ what }) => what.includes('Acne'));
    expect(acne().map(({ needed, shown }) => [needed, shown.length])).toEqual([
      [2, 2],
      [1, 1],
    ]);
    acne()[1].shown[0].remove();
    expect(lost(acne())).toEqual(['record: Female partner, Acne: Yes']);
    acne()[0].shown[0].remove();
    expect(lost(acne())).toHaveLength(2);
  });

  it('notices a record shown for the wrong partner, and a changed state or entry', () => {
    const page = withDetailsClosed(render('male-not-used'));
    const sections = ['Female partner', 'Male partner'].map((name) =>
      page.querySelector(`section[aria-label="${name}"]`)!,
    );
    const acne = [...sections[1].querySelectorAll('.record-line')].find((item) =>
      item.textContent.includes('Acne'),
    )!;
    sections[0].append(acne);
    expect(lost(items(page, 'male-not-used'))).toEqual([
      'negative finding: Male partner, Acne: No',
    ]);
    for (const [from, to] of [
      ['Unknown', 'Not assessed'],
      ['Nothing recorded', ''],
    ]) {
      const other = withDetailsClosed(render('states-without-finding'));
      const nodes = document.createTreeWalker(other, NodeFilter.SHOW_TEXT);
      while (nodes.nextNode()) {
        const node = nodes.currentNode as Text;
        node.data = node.data.replace(from, to);
      }
      expect(lost(items(other, 'states-without-finding'))).toEqual([
        expect.stringContaining(`: ${from}`),
      ]);
    }
  });
});
