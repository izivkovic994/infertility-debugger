import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { RESPONSES } from '../../testing/responses';
import { PREPARED_CASES } from '../../testing/prepared-cases';
import { scenarioCase, SCENARIOS } from '../../testing/scenarios';
import type { AssessmentResponse, Evidence, InvestigationTarget } from '../api/contract';
import { CaseState } from '../case/case-state';
import type { CaseRecord } from '../model/case';
import type { InvestigationLink } from '../shared/investigation-link';
import { Results } from './results';
import {
  CONDITIONAL_SUPPORT,
  CONFLICT_KINDS,
  GO_TO_QUESTIONS,
  LIMITATIONS,
  limitationText,
  M1,
  M10,
  M11,
  M12,
  M13,
  M14,
  M15,
  M16,
  M16_RESULT,
  M17,
  M18A,
  M18B,
  M19,
  M2,
  M23,
  M24,
  M28,
  M29,
  M30,
  M4,
  M5,
  M6,
  M8,
  M9,
  NO_INVESTIGATION_RECORD,
  NO_SUPPORT,
  NOT_ASSESSED_HERE,
  NOTHING_RECORDED,
  OUTCOMES,
  PROVISIONAL,
  RESULT_IS_EVIDENCE,
  STALE,
  STATUSES,
  UNMET,
} from './wording';
import { W1, W3, W4, W5, W6, W7, W8 } from '../shared/unused-information';

interface Options {
  followed?: (link: InvestigationLink) => void;
  stale?: boolean;
  response?: AssessmentResponse;
  /** Changes the submitted records only. */
  edit?: (record: CaseRecord) => CaseRecord;
}

class Rendered {
  constructor(readonly root: HTMLElement) {}

  section(label: string): HTMLElement {
    return this.root.querySelector<HTMLElement>(`section[aria-label="${label}"]`)!;
  }

  /** Every part with this heading, one for each section that has it. */
  parts(heading: string): HTMLElement[] {
    return [...this.root.querySelectorAll<HTMLElement>('app-result-part')].filter(
      (item) => item.querySelector('h3')?.textContent === heading,
    );
  }

  part(label: string, heading: string): HTMLElement {
    return this.parts(heading).find((item) => this.section(label).contains(item))!;
  }

  /** The visible text of a part, or nothing if the part is left out (FAR-102). */
  visible(label: string, heading: string): string {
    const part = this.part(label, heading);
    return part ? concise(part) : '';
  }

  candidate(name: string): HTMLElement {
    return this.candidates(name)[0];
  }

  candidates(name: string): HTMLElement[] {
    return [...this.root.querySelectorAll<HTMLElement>('.candidate')].filter(
      (item) =>
        item.closest('app-candidate-card') && item.querySelector('h5')?.textContent === name,
    );
  }

  /** Candidate names below a heading of one section, up to the next heading of the same kind. */
  below(label: string, heading: string): string[] {
    const names: string[] = [];
    let inside = false;
    const part = this.part(label, 'Possible causes');
    for (const item of part?.querySelectorAll('h4, h5') ?? []) {
      const isCandidate = item.closest('.candidate') !== null;
      if (!isCandidate) inside = item.textContent === heading;
      else if (inside) names.push(item.textContent ?? '');
    }
    return names.sort();
  }
}

function render(name: string, { stale = false, response, followed, edit }: Options = {}): Rendered {
  const scenario = scenarioCase(name);
  const submitted = { ...scenario, records: scenario.records.map(edit ?? ((item) => item)) };
  TestBed.resetTestingModule();
  TestBed.configureTestingModule({
    providers: [
      {
        provide: CaseState,
        useValue: {
          current: signal(submitted),
          stale: signal(stale),
          result: signal({
            revision: 0,
            submitted,
            response: response ?? RESPONSES[name],
          }),
        },
      },
    ],
  });
  const fixture = TestBed.createComponent(Results);
  if (followed) fixture.componentInstance.followed.subscribe(followed);
  fixture.detectChanges();
  return new Rendered(fixture.nativeElement as HTMLElement);
}

/** All text, with a space between elements as on the screen. */
function text(element: Element): string {
  const texts: string[] = [];
  const nodes = document.createTreeWalker(element, NodeFilter.SHOW_TEXT);
  while (nodes.nextNode()) texts.push(nodes.currentNode.textContent ?? '');
  return texts.join(' ').replace(/\s+/g, ' ').trim();
}

/** What is visible without opening any detail. */
function concise(element: Element): string {
  const copy = element.cloneNode(true) as Element;
  copy.querySelectorAll('details > :not(summary)').forEach((item) => item.remove());
  return text(copy);
}

/** The investigation cards of a section below the label of their status. */
function groups(page: Rendered, label: string): Record<string, HTMLElement[]> {
  const found: Record<string, HTMLElement[]> = {};
  let status = '';
  const part = page.part(label, 'Investigations');
  for (const item of part?.querySelectorAll<HTMLElement>('h4, app-investigation-card') ?? []) {
    if (item.tagName === 'H4') status = text(item);
    else (found[status] ??= []).push(item);
  }
  return found;
}

function cardName(card: HTMLElement): string {
  return text(card.querySelector('h5')!);
}

/** Limitations that the status message of the same card states, so they are not repeated. */
const STATED_BY_STATUS: Readonly<Record<string, string>> = {
  NOT_AN_INSTRUCTION_TO_ORDER: M11,
  RESULT_INTERPRETATION_NOT_APPROVED: M16_RESULT,
};

const PARTS = [
  'Possible causes',
  'Findings the application concluded from the records',
  'Questions still open',
  'Missing or uncertain information',
  'Investigations',
  'Other recorded information',
];
const WHOLE = ['Investigation options for the open questions', 'Limitations'];
const [FEMALE, MALE_PARTNER, COUPLE] = ['Female partner', 'Male partner', 'Couple-level findings'];
const SECTIONS = [FEMALE, MALE_PARTNER, COUPLE];
const SUPPORTED = 'Possible causes supported by the recorded information';
const STRUCTURAL = 'This version cannot evaluate these';
const VIGNETTES = [1, 2, 3, 4, 5, 6, 7].map((number) => `vignette-${number}`);
const PCOS = 'Polycystic ovary syndrome (PCOS)';
const FHA = 'Functional hypothalamic amenorrhea (FHA)';
const POI = 'Premature ovarian insufficiency (POI)';
const MALE = 'Male-factor infertility';
const TUBAL = 'Tubal factor infertility';
const DOR = 'Diminished ovarian reserve';
const UI = 'Unexplained infertility';

describe('results', () => {
  it.each(Object.keys(SCENARIOS))(
    'shows the parts in the approved order, each only with content (RS-1, FAR-102): %s',
    (name) => {
      const page = render(name);
      expect([...page.root.querySelectorAll('h2')].map(text)).toEqual([
        ...SECTIONS,
        'Whole assessment',
      ]);
      const headings = (label: string) => [...page.section(label).querySelectorAll('h3')].map(text);
      for (const label of SECTIONS) {
        expect(headings(label)).toEqual(PARTS.filter((part) => headings(label).includes(part)));
      }
      const options = RESPONSES[name].coverage.alternatives.length > 0;
      expect(headings('Whole assessment')).toEqual(options ? WHOLE : ['Limitations']);
      for (const part of page.root.querySelectorAll('app-result-part')) {
        expect(
          part.querySelector('.record, app-candidate-card, app-investigation-card, .panel li, p'),
        ).not.toBeNull();
      }
      // No sentence only says that something is absent.
      expect(concise(page.root)).not.toMatch(
        /No records?\b|has no entries|No finding was concluded|identified no open question|No candidate is|: none/,
      );
      // Every sub-heading is followed by an entry.
      for (const heading of page.root.querySelectorAll('app-result-part h4, .context-heading')) {
        expect(heading.nextElementSibling?.matches('h3, h4')).toBe(false);
      }
    },
  );

  it('shows only the statement in each section of an empty case (Section 30.4)', () => {
    const empty = render('empty');
    for (const label of SECTIONS) {
      const whom = label === COUPLE ? 'couple' : label;
      expect(text(empty.section(label))).toBe(
        `${label} No patient information has been recorded for the ${whom}.`,
      );
    }
  });

  it('shows the candidates of Section 39.1 under their subject (RS-1, RS-6, RS-33)', () => {
    const supported = [[PCOS], [], ['Hyperprolactinemia'], [DOR], [TUBAL], [], ['Endometriosis']];
    const structural = [[FHA, POI], [POI], [FHA, POI], [POI], [POI], [POI, TUBAL], [POI, TUBAL]];
    VIGNETTES.forEach((name, index) => {
      const page = render(name);
      expect(page.below(FEMALE, SUPPORTED)).toEqual(supported[index]);
      expect(page.below(FEMALE, 'Possible causes that need clarification')).toEqual(
        index === 1 ? [FHA] : [],
      );
      expect(page.below(FEMALE, STRUCTURAL)).toEqual(structural[index]);
      expect(page.below(MALE_PARTNER, SUPPORTED)).toEqual([]);
      expect(page.below(MALE_PARTNER, STRUCTURAL)).toEqual([MALE]);
      expect(page.below(COUPLE, SUPPORTED)).toEqual([]);
      expect(page.below(COUPLE, 'Listed for context, unresolved')).toEqual([UI]);
      expect(page.candidates(MALE)).toHaveLength(1);
    });
    expect(render('vignette-7').below(FEMALE, 'Evaluated, but not supported')).toEqual([DOR]);
  });

  it('places every returned item under the subject the backend named (RS-33)', () => {
    const labels: Record<string, string> = {
      PARTNER_ONE: FEMALE,
      PARTNER_TWO: MALE_PARTNER,
      COUPLE,
    };
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      const response = RESPONSES[name];
      const count = (heading: string, selector: string, label: string) =>
        page.part(label, heading)?.querySelectorAll(selector).length ?? 0;
      for (const [subject, label] of Object.entries(labels)) {
        const of = (items: { subject: string }[]) =>
          items.filter((item) => item.subject === subject).length;
        expect(count('Questions still open', '.question', label)).toBe(
          of(response.coverage.unresolvedTargets),
        );
        // One card for each investigation and status.
        expect(count('Investigations', 'app-investigation-card', label)).toBe(
          of(
            response.investigations.flatMap(({ subject, targets }) =>
              [...new Set(targets.map((target) => target.status))].map(() => ({ subject })),
            ),
          ),
        );
        expect(count('Findings the application concluded from the records', '.record', label)).toBe(
          of(response.relationships.reached.filter((item) => item.derivedConceptId)),
        );
        const candidates = [
          ...(page.part(label, 'Possible causes')?.querySelectorAll('.candidate > h5') ?? []),
        ];
        expect(
          candidates
            .map(text)
            .filter((item) => item !== UI)
            .sort(),
        ).toEqual(
          response.candidates
            .filter((item) => item.node.name !== UI && of(item.reasoning))
            .map((item) => item.node.name)
            .sort(),
        );
      }
    }
  });

  it('never uses the records of one partner as support for the other (RS-34)', () => {
    const page = render('both-partners');
    expect(page.below(FEMALE, SUPPORTED)).toEqual([FHA, PCOS]);
    expect(page.below(MALE_PARTNER, SUPPORTED)).toEqual(['Hyperprolactinemia']);
    expect(page.below(FEMALE, 'Grouped by the other partner’s records')).toEqual([
      'Hyperprolactinemia',
    ]);
    expect(page.candidates(PCOS)).toHaveLength(1);
    expect(page.candidates(FHA)).toHaveLength(1);
    const [female, male] = page.candidates('Hyperprolactinemia');
    expect(female.querySelector('.basis')).toBeNull();
    expect(text(female)).not.toContain('(Male partner)');
    expect(text(male)).toContain('Prolactin result');
    expect(text(male)).not.toContain('(Female partner)');
    const investigations = (label: string) => page.visible(label, 'Investigations');
    expect(investigations(MALE_PARTNER)).toContain('Semen analysis Concerns: Male partner');
    // The prolactin result of one partner is related to that partner's measurement only.
    expect(groups(page, MALE_PARTNER)['Record unclear'].map(cardName)).toEqual([
      'Prolactin measurement',
    ]);
    expect(investigations(FEMALE)).not.toContain('Prolactin');
  });

  it('says that a finding does not apply to the male partner, without a condition (RS-36)', () => {
    const page = render('both-partners');
    const section = concise(page.section(MALE_PARTNER));
    for (const name of [PCOS, FHA, POI, TUBAL, DOR, 'Endometriosis']) {
      expect(section).not.toContain(name);
    }
    for (const input of ['LH result', 'Testosterone result', 'Chlamydia treatment']) {
      const usage = [...page.section(MALE_PARTNER).querySelectorAll('.usage')].find((item) =>
        text(item).includes(input),
      )!;
      expect(concise(usage)).toContain(W7);
      expect(usage.querySelector('ul')).toBeNull();
    }
  });

  it('never presents unexplained infertility as supported or leading (RS-7, FAR-049)', () => {
    for (const name of VIGNETTES) {
      const page = render(name);
      const [card, ...others] = page.candidates(UI);
      expect(others).toEqual([]);
      expect(concise(card)).toContain(M5);
      expect(card.closest('.context')).not.toBeNull();
      expect(card.querySelector('.basis')).toBeNull();
      expect([...page.root.querySelectorAll('app-candidate-card .candidate')].at(-1)).toBe(card);
      expect(concise(page.root).includes(M4)).toBe(['vignette-2', 'vignette-6'].includes(name));
    }
  });

  it.each([
    ['group', { category: 'GROUP_1_GRAPH_SUPPORTED_PROVISIONAL' }],
    ['marker', { presentation: 'ORDINARY' }],
    [
      'context',
      {
        category: 'CONTEXTUAL',
        contextCategory: 'STRUCTURAL_OR_UNSUPPORTED',
        presentation: 'ORDINARY',
      },
    ],
    [
      'group and marker',
      { category: 'GROUP_1_GRAPH_SUPPORTED_PROVISIONAL', presentation: 'ORDINARY' },
    ],
    [
      'name of the marker',
      { category: 'GROUP_1_GRAPH_SUPPORTED_PROVISIONAL', presentation: 'RENAMED' },
    ],
  ])(
    'keeps unexplained infertility unresolved if its returned %s changes (RS-35, FAR-049)',
    (_, change) => {
      const response = structuredClone(RESPONSES['vignette-6']);
      const candidate = response.candidates.find((item) => item.node.name === UI)!;
      Object.assign(candidate, change);
      const reached = response.relationships.reached[0];
      candidate.support = [
        {
          kind: 'EDGE_RESULT',
          subject: reached.subject,
          edgeId: reached.edgeId,
          logicalGroupId: null,
          originalInputIds: reached.originalInputIds,
        },
      ];
      const page = render('vignette-6', { response });
      expect(concise(page.root)).toContain(M4);
      for (const label of SECTIONS) expect(page.below(label, SUPPORTED)).toEqual([]);
      expect(page.candidates(UI)).toHaveLength(1);
      expect(page.below(COUPLE, 'Listed for context, unresolved')).toEqual([UI]);
      expect(page.candidate(UI).querySelector('.basis')).toBeNull();
      expect(concise(page.candidate(UI))).toContain(M5);
    },
  );

  it('names the satisfied members when support comes from a group (FAR-015, FAR-020)', () => {
    const bases = [...render('vignette-1').candidate(PCOS).querySelectorAll('.basis')].map(text);
    expect(bases.join(' ')).toContain('Testosterone result');
    expect(bases.join(' ')).toContain('Polycystic ovarian morphology');
  });

  it('explains why a Regular pattern leaves the ovulatory question open', () => {
    expect(concise(render('vignette-6').root)).toContain(
      'A menstrual pattern classified as Regular does not settle whether ovulatory dysfunction is present',
    );
  });

  it('keeps identifiers out of the concise text and never shows a trace label (RS-2)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const { root } = render(name);
      expect(concise(root)).not.toMatch(/\b(E\d{3}|LG\d{3}|SRC-\d+)\b/);
      expect(text(root)).not.toMatch(
        /\bT\d+\b|PARTNER_|COUPLE|Partner [12AB]\b|Not specified|Person not established/,
      );
    }
    expect(text(render('vignette-7').candidate('Endometriosis'))).toMatch(/E052[^]*SRC-008/);
  });

  it('uses no score, likelihood or ordering language outside quoted graph text (RS-3, RS-18, RS-20)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const copy = render(name).root.cloneNode(true) as Element;
      copy
        .querySelectorAll('.graph-text, .citation, app-evidence-list')
        .forEach((item) => item.remove());
      // M12 is approved wording and says that it is not a recommendation.
      // M19 is approved wording and says that the cause is not indicated to be suspected.
      const own = text(copy)
        .replaceAll('This is a question, not a recommendation.', '')
        .replaceAll(M19('POI'), '');
      expect(own).not.toMatch(
        /probab|likel|score|rank|%|recommend|urgent|necessary|\bbest\b|suspected|ruled out|repeat the investigation/i,
      );
    }
  });

  it('marks every part of a stale result and keeps the provisional statement (RS-5)', () => {
    const page = render('vignette-1', { stale: true });
    const parts = [...page.root.querySelectorAll('app-result-part, .statement')];
    expect(parts.length).toBeGreaterThan(8);
    for (const part of parts) expect(text(part)).toContain(STALE);
    expect(concise(page.root)).toContain(PROVISIONAL);
    expect(text(render('vignette-1').root)).not.toContain(STALE);
  });

  it('explains a contextual candidate without interpreting the result (RS-8)', () => {
    const card = render('vignette-1').candidate(MALE);
    expect(concise(card)).toContain(M6);
    expect(concise(card)).toContain('Semen analysis: Recorded; as entered: “normal”');
  });

  it('lists support by its records, without counting it (RS-9, RS-10)', () => {
    const page = render('vignette-7');
    const bases = [...page.candidate('Endometriosis').querySelectorAll('.basis')].map(text);
    expect(bases).toHaveLength(2);
    expect(bases.join(' ')).toMatch(
      /deep dyspareunia[^]*dysmenorrhea|dysmenorrhea[^]*deep dyspareunia/,
    );
    expect(text(page.candidate(UI))).not.toContain('Not reached');
  });

  it('shows a condition that was not met without calling it evidence against (RS-12)', () => {
    const page = render('pain-absent');
    const all = text(page.root);
    const card = page.candidate('Endometriosis');
    expect(text(card)).toMatch(
      new RegExp(`Dysmenorrhea → supports → Endometriosis[^]*${OUTCOMES.NOT_SATISFIED}`),
    );
    expect(concise(card)).toContain(
      'Dysmenorrhea: the recorded information does not meet the condition for supporting endometriosis.',
    );
    expect(all).not.toMatch(/evidence against/i);
  });

  it('never shows a reported result or information as positive (RS-13)', () => {
    for (const name of VIGNETTES) {
      const copy = render(name).root.cloneNode(true) as Element;
      copy.querySelectorAll('.graph-text, app-evidence-list').forEach((item) => item.remove());
      expect(text(copy)).not.toMatch(/positive/i);
    }
  });

  it('labels a derived finding with its source record (RS-14)', () => {
    const part = text(
      render('vignette-1-oligomenorrhea').part(
        FEMALE,
        'Findings the application concluded from the records',
      ),
    );
    expect(part).toContain(
      'Ovulatory dysfunction – concluded by the application for Female partner.',
    );
    expect(part).toContain('classification as recorded: Oligomenorrhea');
  });

  it('shows conflicting records together with the returned reason (RS-15)', () => {
    const part = render('pain-conflicting').visible(FEMALE, 'Questions still open');
    expect(part.split(M30)).toHaveLength(2);
    expect(part).toContain(LIMITATIONS['DIFFERING_RECORDS_INDETERMINATE']);
    expect(part).toContain('Present');
    expect(part).toContain('Absent');
  });

  it('shows an unclassified menstrual pattern as undetermined, without inventing a reason (RS-16)', () => {
    const part = render('vignette-1').part(FEMALE, 'Questions still open');
    const relationship = [...part.querySelectorAll('.relationship')].find((item) =>
      text(item).includes('E001'),
    )!;
    expect(text(relationship)).toContain(OUTCOMES.INDETERMINATE);
    expect(text(relationship)).toContain('classification as recorded: Not classified');
    const question = [...part.querySelectorAll('.question')].find((item) =>
      text(item).startsWith('Ovulatory dysfunction'),
    )!;
    expect(concise(question)).toMatch(
      /could not be determined[^]*Menstrual pattern: Recorded;[^]*classification as recorded: Not classified/,
    );
    expect(concise(question).split(M28)).toHaveLength(2);
    expect(concise(question)).not.toContain(M30);
    expect(new Set([...Object.values(OUTCOMES), 'Not reached']).size).toBe(6);
  });

  it('calls only an Outstanding investigation a suggestion (RS-18, RS-19)', () => {
    const page = render('vignette-7-ultrasound-applicable');
    const applicable = page.part(FEMALE, 'Investigations');
    expect(applicable.querySelectorAll('app-investigation-card')).toHaveLength(1);
    const [card] = groups(page, FEMALE)['Outstanding'];
    expect(concise(card)).toContain('Pelvic ultrasound Concerns: Female partner');
    expect(concise(card)).toContain(`Endometriosis ${M11}`);
    expect(concise(card)).toContain('Applies Applicable Performed Not performed');
    expect(concise(card)).not.toContain('Report Unanswered');
    expect(text(card)).toContain('E043');
    expect(card.querySelector('app-evidence-list')).not.toBeNull();
    expect(concise(page.root)).not.toContain(M1);
    // Quoted sources are only in the detail.
    expect(concise(card)).not.toMatch(/recommend|necessary|urgent|first|next|best/i);

    const unknown = render('vignette-7-ultrasound-unknown');
    const [question] = groups(unknown, FEMALE)['Applicability question'];
    expect(concise(question)).toContain(M12('Pelvic ultrasound', 'female partner'));
    expect(concise(question)).toContain(LIMITATIONS['APPLICABILITY_UNKNOWN']);
    expect(concise(unknown.root)).toContain(M1);
    expect(text(unknown.section('Whole assessment'))).toContain(
      LIMITATIONS['NO_COMPLETE_COVERAGE_COMBINATION'],
    );
  });

  it('shows M1, M2 and the status of each linked investigation of Section 39.1 (RS-21)', () => {
    const female: Record<string, string>[] = [
      {},
      {},
      { 'Record unclear': 'Prolactin measurement' },
      { 'Record unclear': 'Ovarian reserve assessment' },
      { 'Applicability question': 'Tubal patency assessment' },
      {},
      { 'Applicability question': 'Pelvic ultrasound' },
    ];
    VIGNETTES.forEach((name, index) => {
      const page = render(name);
      expect(concise(page.root)).toContain(M1);
      expect(concise(page.part(FEMALE, 'Questions still open'))).toContain(M2);
      const names = (label: string) =>
        Object.fromEntries(
          Object.entries(groups(page, label)).map(([status, cards]) => [
            status,
            cards.map(cardName).join(),
          ]),
        );
      expect(names(FEMALE)).toEqual(female[index]);
      expect(names(MALE_PARTNER)).toEqual(
        [3, 6].includes(index) ? { 'Applicability question': 'Semen analysis' } : {},
      );
      expect(names(COUPLE)).toEqual({});
      if ([0, 1, 5].includes(index)) {
        expect(page.root.querySelector('app-investigation-card')).toBeNull();
      }
    });
  });

  it('shows M1 once if no investigation is Outstanding for anyone (FAR-045, FAR-104)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      const suggested = SECTIONS.some((label) => groups(page, label)['Outstanding']);
      const visible = concise(page.root);
      expect(visible.split(M1)).toHaveLength(suggested ? 1 : 2);
      expect(visible.split(M8)).toHaveLength(2);
      expect(visible.split(PROVISIONAL)).toHaveLength(2);
    }
  });

  it('lists a question without an approved link under “Questions still open” and names no test (FAR-047)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      for (const { node } of RESPONSES[name].coverage.unresolvedTargets.filter(
        (target) => !target.discoverable,
      )) {
        const question = [...page.root.querySelectorAll('.question')].find((item) =>
          text(item).startsWith(node.name),
        )!;
        expect(concise(question).split(M2)).toHaveLength(2);
        expect(question.querySelector('button')).toBeNull();
      }
    }
    expect(render('vignette-1').part(FEMALE, 'Investigations')).toBeUndefined();
  });

  it('says that nothing is recorded, and keeps the way to the questions (FWF-076)', () => {
    const page = render('vignette-7');
    const [card] = groups(page, FEMALE)['Applicability question'];
    expect(concise(card)).toContain(NO_INVESTIGATION_RECORD);
    expect(card.querySelector('app-record-summary')).toBeNull();
    for (const name of Object.keys(SCENARIOS)) {
      const asked = RESPONSES[name].investigations.flatMap(({ targets }) =>
        targets.filter((target) => target.status === 'APPLICABILITY_QUESTION'),
      );
      const buttons = [...render(name).root.querySelectorAll('.question button')].map(text);
      expect(buttons).toEqual(asked.map(() => 'Go to the investigation questions'));
    }
  });

  it('names a related result without calling the investigation performed (RS-40)', () => {
    const [card] = groups(render('vignette-4'), FEMALE)['Record unclear'];
    const shown = concise(card);
    expect(shown).toContain(M14('AMH result, “low for her age”'));
    expect(shown).toContain('Related results, recorded separately from this investigation:');
    expect(shown).toContain(NO_INVESTIGATION_RECORD);
    expect(shown).not.toMatch(/recorded as performed|outstanding|not performed/i);
    // Without an entry, only the input is named.
    const [prolactin] = groups(render('both-partners'), MALE_PARTNER)['Record unclear'];
    expect(concise(prolactin)).toContain(M14('Prolactin result'));
    const [ranged] = groups(render('prolactin-with-range'), FEMALE)['Record unclear'];
    expect(concise(ranged)).toContain(M14('Prolactin result, “5.20” ng/mL'));
  });

  it('leads from the open question and from its investigation, named for screen readers (FWF-076)', () => {
    const links: InvestigationLink[] = [];
    const page = render('vignette-7', { followed: (link) => links.push(link) });
    for (const [label, name] of [
      [FEMALE, 'Pelvic ultrasound'],
      [MALE_PARTNER, 'Semen analysis'],
    ]) {
      const found = [
        ...page.section(label).querySelectorAll<HTMLButtonElement>('button[aria-label]'),
      ];
      expect(found.map((button) => button.getAttribute('aria-label'))).toEqual([
        `${GO_TO_QUESTIONS}: ${name} (${label})`,
        `${GO_TO_QUESTIONS}: ${name} (${label})`,
      ]);
      expect(found.map(text)).toEqual([GO_TO_QUESTIONS, GO_TO_QUESTIONS]);
      expect(found.map((button) => button.closest('app-investigation-card') !== null)).toEqual([
        false,
        true,
      ]);
      found.forEach((button) => button.click());
    }
    // The link carries the partner and the investigation, and nothing about the form.
    const ultrasound = { partner: 'PARTNER_ONE', investigation: 'PELVIC_ULTRASOUND' };
    const semen = { partner: 'PARTNER_TWO', investigation: 'SEMEN_ANALYSIS' };
    expect(links).toEqual([ultrasound, ultrasound, semen, semen]);
    // Only an Applicability question has the link.
    for (const name of Object.keys(SCENARIOS)) {
      for (const card of render(name).root.querySelectorAll('app-investigation-card')) {
        expect(card.querySelector('button') !== null).toBe(
          text(card).includes('This is a question, not a recommendation.'),
        );
      }
    }
  });

  it('marks contradictory records without an open question at both records (RS-42, FAR-095)', () => {
    const page = render('vignette-6-tubal-contradictory');
    const warning = `${M13} ${CONFLICT_KINDS.PERFORMANCE} ${RESULT_IS_EVIDENCE}`;
    const used = page.part(FEMALE, 'Other recorded information');
    const marked = [...used.querySelectorAll('.usage')].filter((item) => text(item).includes(M13));
    expect(marked.map((item) => text(item.querySelector('.record-line')!).split(':')[0])).toEqual([
      'Tubal patency assessment',
      'Tubal patency assessment',
    ]);
    for (const item of marked) expect(text(item)).toContain(warning);
    // It belongs to no open question, so an unanswered question is not shown (FAR-108).
    expect(text(page.root)).not.toContain('Unanswered');
    expect(text(marked[1])).toContain('performed: Not performed');
    expect(text(page.part(FEMALE, 'Missing or uncertain information'))).toContain(warning);
    // No question, status or suggestion appears for it.
    const without = render('vignette-6');
    for (const part of ['Investigations', 'Questions still open']) {
      expect(page.visible(FEMALE, part)).toBe(without.visible(FEMALE, part));
    }
    expect(text(page.section(MALE_PARTNER))).not.toContain(M13);
    const said = [...page.root.querySelectorAll('.record-conflict')].map(text).join(' ');
    expect(said).not.toMatch(/\berror\b|\bmust\b|correct record|resolved in favou?r/i);
    expect(page.root.querySelector('.record-conflict[role], .record-conflict .problem')).toBeNull();
  });

  it('shows the warning once below each list that contains such a record (FAR-095)', () => {
    let lists = 0;
    for (const name of Object.keys(SCENARIOS)) {
      const conflicts = RESPONSES[name].investigationRecordConflicts;
      const page = render(name);
      if (!conflicts.length) expect(text(page.root)).not.toContain(M13);
      for (const list of page.root.querySelectorAll('app-record-list')) {
        const shown = [...list.querySelectorAll('.record-conflict')].map(text);
        const named = conflicts.filter(({ node }) =>
          [...list.querySelectorAll('li')].some((line) => text(line).startsWith(node.name)),
        );
        expect(shown).toHaveLength(named.length);
        named.forEach(({ node }, index) => {
          expect(shown[index]).toMatch(new RegExp(`^${node.name} \\((Fem|M)ale partner\\): `));
          expect(shown[index].split(M13)).toHaveLength(2);
          lists++;
        });
      }
    }
    expect(lists).toBeGreaterThan(5);
  });

  it('says what the records disagree about, for every kind the backend returns (FAR-095)', () => {
    const at = (name: string, label = FEMALE) => [
      ...new Set(
        [
          ...render(name)
            .part(label, 'Other recorded information')
            .querySelectorAll('.record-conflict'),
        ].map(text),
      ),
    ];
    expect(at('vignette-6-tubal-not-applicable')).toEqual([
      `${M13} ${CONFLICT_KINDS.PERFORMED_AND_NOT_APPLICABLE} ${RESULT_IS_EVIDENCE}`,
    ]);
    expect(at('vignette-7-ultrasound-applicability-contradictory')).toEqual([
      `${M13} ${CONFLICT_KINDS.APPLICABILITY}`,
    ]);
    // Performed was answered, so no result is needed to explain it.
    expect(at('vignette-7-ultrasound-contradictory')).toEqual([
      `${M13} ${CONFLICT_KINDS.PERFORMANCE}`,
    ]);
    expect(at('vignette-7-semen-contradictory', MALE_PARTNER)).toEqual([
      `${M13} ${CONFLICT_KINDS.PERFORMANCE}`,
    ]);
    expect(at('vignette-7-semen-contradictory')).toEqual([]);

    // The same contradiction, but the record with the result also answers "Performed".
    const answered = render('vignette-6-tubal-contradictory', {
      edit: (item) =>
        item.concept === 'investigation.tubal_patency_assessment' && item.entry
          ? { ...item, performance: 'PERFORMED' }
          : item,
    });
    expect(text(answered.root)).toContain(CONFLICT_KINDS.PERFORMANCE);
    expect(text(answered.root)).not.toContain(RESULT_IS_EVIDENCE);

    // The text follows the returned kinds and records, also when the records would suggest others.
    const response = structuredClone(RESPONSES['vignette-6-tubal-contradictory']);
    const [conflict] = response.investigationRecordConflicts;
    conflict.kinds = ['APPLICABILITY'];
    const changed = render('vignette-6-tubal-contradictory', { response });
    expect(text(changed.root)).toContain(CONFLICT_KINDS.APPLICABILITY);
    expect(text(changed.root)).not.toContain(RESULT_IS_EVIDENCE);
    response.investigationRecordConflicts = [];
    expect(text(render('vignette-6-tubal-contradictory', { response }).root)).not.toContain(M13);
  });

  it('does not repeat M13 on a card, but says there what is contradictory', () => {
    for (const [name, label] of [
      ['vignette-7-ultrasound-contradictory', FEMALE],
      ['vignette-7-semen-contradictory', MALE_PARTNER],
    ]) {
      const [card] = groups(render(name), label)['Record unclear'];
      expect(text(card).split(M13)).toHaveLength(2);
      expect(text(card).split(CONFLICT_KINDS.PERFORMANCE)).toHaveLength(2);
      expect(text(card)).not.toContain(RESULT_IS_EVIDENCE);
    }
  });

  it('gives each reason of an unclear record its own text, once (FAR-040)', () => {
    const unclear = (name: string) => groups(render(name), FEMALE)['Record unclear'][0];
    for (const [name, answer] of [
      ['vignette-7-ultrasound-performance-unknown', 'Performed Unknown'],
      ['vignette-7-ultrasound-performance-unanswered', 'Performed Unanswered'],
    ]) {
      // M15 and the limitation of the record have the same text, which appears once on the card.
      expect(concise(unclear(name)).split(M15)).toHaveLength(2);
      expect(concise(unclear(name))).toContain(answer);
    }
    const contradictory = unclear('vignette-7-ultrasound-contradictory');
    expect(concise(contradictory)).toContain(M13);
    expect(contradictory.querySelectorAll('app-record-summary')).toHaveLength(2);
    expect(concise(contradictory)).toContain(LIMITATIONS['TIMING_NOT_RECORDED']);

    const response = structuredClone(RESPONSES['vignette-7-ultrasound-contradictory']);
    response.investigations[0].targets[0].reasons = [
      'RECORDS_CONTRADICT',
      'PERFORMANCE_UNKNOWN',
      'PERFORMANCE_NOT_RECORDED',
    ];
    const all = render('vignette-7-ultrasound-contradictory', { response });
    expect(concise(groups(all, FEMALE)['Record unclear'][0])).toContain(`${M13} ${M15}`);
    expect(concise(groups(all, FEMALE)['Record unclear'][0]).split(M15)).toHaveLength(2);
  });

  it('shows a result with unanswered performance as Performed (RS-41)', () => {
    const [card] = groups(render('vignette-5-tubal-result'), FEMALE)['Performed'];
    expect(concise(card)).toContain(`Tubal factor infertility ${M16} ${M16_RESULT}`);
    expect(concise(card)).toContain('As entered tubes open');
    expect(concise(card)).toContain('Applies Unanswered Performed Unanswered');
    expect(concise(card)).not.toContain('Report Unanswered');
    // The message already states this limitation.
    expect(concise(card)).not.toContain(LIMITATIONS['RESULT_INTERPRETATION_NOT_APPROVED']);
  });

  it('shows a performed investigation without a result as Performed (RS-43)', () => {
    const [ultrasound] = groups(render('vignette-7-ultrasound-performed'), FEMALE)['Performed'];
    expect(concise(ultrasound)).toContain(`Endometriosis ${M16}`);
    expect(concise(ultrasound)).not.toContain(M16_RESULT);
    expect(concise(ultrasound)).toContain('Performed Performed');
    expect(concise(ultrasound)).toContain(LIMITATIONS['TIMING_NOT_RECORDED']);
    // A related result is shown, but never as a result of this investigation.
    const [reserve] = groups(render('vignette-4-reserve-performed'), FEMALE)['Performed'];
    expect(reserve.querySelector('.related')!.textContent).toContain('low for her age');
    expect(concise(reserve)).not.toContain(M16_RESULT);
  });

  it('shows Not applicable, with a related result if there is one (M17)', () => {
    const card = (name: string) => groups(render(name), FEMALE)['Not applicable'][0];
    expect(concise(card('vignette-7-ultrasound-not-applicable'))).toContain(
      `Endometriosis ${M17} What is recorded about it:`,
    );
    expect(concise(card('vignette-4-reserve-not-applicable'))).toContain(
      `${M17} A related result is also recorded: AMH result, “low for her age”.`,
    );
  });

  it('keeps the status of each question when they share an investigation (RS-45)', () => {
    const response = structuredClone(RESPONSES['vignette-7-ultrasound-performed']);
    const ultrasound = response.investigations.find(
      (item) => item.node.id === 'PELVIC_ULTRASOUND',
    )!;
    const second: InvestigationTarget = {
      targetNodeId: 'POLYCYSTIC_OVARIAN_MORPHOLOGY',
      edgeId: 'E019',
      status: 'OUTSTANDING',
      reasons: [],
    };
    ultrasound.targets.unshift(second);
    ultrasound.limitations.push({ code: 'NOT_AN_INSTRUCTION_TO_ORDER', relatedIds: [] });
    const page = render('vignette-7-ultrasound-performed', { response });
    const shown = groups(page, FEMALE);
    expect(Object.keys(shown)).toEqual(['Outstanding', 'Performed']);
    const [outstanding, performed] = [shown['Outstanding'][0], shown['Performed'][0]];
    expect(text(outstanding)).toContain(M11);
    expect(text(outstanding)).not.toContain('Endometriosis');
    expect(text(performed)).toContain(`Endometriosis ${M16}`);
    expect(text(performed)).not.toContain('E019');
    expect(text(performed)).not.toContain('instruction to order');
    const records = [outstanding, performed].map((card) =>
      text(card.querySelector('app-record-summary')!),
    );
    expect(records[0]).toBe(records[1]);

    // With the same status, one card shows both questions.
    second.status = 'PERFORMED';
    ultrasound.limitations = [];
    const same = groups(render('vignette-7-ultrasound-performed', { response }), FEMALE);
    expect(same['Performed']).toHaveLength(1);
    expect(text(same['Performed'][0]).split(M16)).toHaveLength(3);
  });

  it('shows the returned status and never derives one (FAR-002, FAR-041)', () => {
    for (const [status, label] of STATUSES) {
      const response = structuredClone(RESPONSES['vignette-7-ultrasound-applicable']);
      response.investigations.find((item) => item.subject === 'PARTNER_ONE')!.targets[0].status =
        status;
      expect(
        Object.keys(groups(render('vignette-7-ultrasound-applicable', { response }), FEMALE)),
      ).toEqual([label]);
    }
  });

  it('suggests no repeat, claims no assessed question and offers nothing else (RS-20, FAR-044)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      for (const part of page.parts('Investigations')) {
        // What the interface says, without graph text and without what the doctor entered.
        const copy = part.cloneNode(true) as HTMLElement;
        copy.querySelectorAll('.graph-text, app-evidence-list, .entered').forEach((item) => {
          item.remove();
        });
        const said = text(copy);
        expect(said).not.toMatch(/repeat|again|retest|should be|recommended|necessary|urgent/i);
        const claims = said
          .replaceAll('This does not establish that this question was assessed.', '')
          .replaceAll(/It does not show that [^.]* this question was assessed\./g, '');
        expect(claims).not.toMatch(/was assessed|addressed/i);
        const suggested = [...part.querySelectorAll('h4')].some(
          (item) => text(item) === 'Outstanding',
        );
        if (!suggested) expect(said.replaceAll(M1, '')).not.toMatch(/suggest/i);
      }
    }
    const parallel = concise(render('vignette-7-both-applicable').part(FEMALE, 'Investigations'));
    expect(parallel).toContain('The suggestions are parallel.');
  });

  it('shows every open question and what a combination does not cover (RS-22)', () => {
    const part = concise(
      render('vignette-5-tubal-applicable').part(
        'Whole assessment',
        'Investigation options for the open questions',
      ),
    );
    expect(part).toContain(
      'Tubal patency assessment (Female partner) for Tubal factor infertility',
    );
    expect(part).toContain(
      'Open questions it does not cover: Ovulatory dysfunction (Female partner).',
    );
    const both = concise(
      render('vignette-7-both-applicable').part(
        'Whole assessment',
        'Investigation options for the open questions',
      ),
    );
    expect(both).toContain('Pelvic ultrasound (Female partner) for Endometriosis');
    expect(both).toContain('Semen analysis (Male partner) for Male-factor infertility');
  });

  it('lists every unused record once, in its own section, with one text (RS-23, RS-32, FAR-101)', () => {
    const labels: Record<string, string> = {
      PARTNER_ONE: FEMALE,
      PARTNER_TWO: MALE_PARTNER,
      COUPLE,
    };
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      const { inputs, relationships } = RESPONSES[name];
      for (const label of SECTIONS) {
        const own = inputs.filter(({ input }) => labels[input.attribution.subject] === label);
        const unused = own.filter(
          ({ input }) =>
            !relationships.reached.some(
              (item) =>
                item.originalInputIds.includes(input.id) &&
                !item.excludedInputIds.includes(input.id) &&
                item.outcome !== 'UNSUPPORTED',
            ),
        );
        const listed = [...page.section(label).querySelectorAll('.usage')];
        const stated = listed.map(
          (item) => [W1, W4, W5, W6, W7, W8].filter((line) => concise(item).includes(line)).length,
        );
        expect(Math.max(0, ...stated)).toBeLessThan(2);
        // W3 explains a record that is behind a question.
        const explained = listed.filter((item) => concise(item).includes(W3)).length;
        expect(stated.filter(Boolean).length + explained, `${name} ${label}`).toBe(unused.length);
      }
    }
    const usage = (name: string, input: string) =>
      [...render(name).root.querySelectorAll('.usage')]
        .map(text)
        .find((item) => item.startsWith(input))!;
    // Used and shown at the cause, so it is not listed again.
    expect(usage('vignette-1', 'Testosterone result')).toBeUndefined();
    expect(concise(render('vignette-1').root)).not.toContain(M9);
    expect(concise(render('vignette-1-testosterone-unclassified').root)).toContain(M9);
    expect(usage('vignette-1', 'Acne')).toContain(W1);
    expect(usage('vignette-1', 'Other information')).toContain(W8);
    expect(usage('vignette-6', 'Uterine structural findings')).toMatch(
      new RegExp(`a 3 cm fibroid[^]*(${W5}|${W6})`),
    );
  });

  it('keeps the four states without a finding apart and shows M8 once (RS-24)', () => {
    const { root } = render('states-without-finding');
    const part = new Rendered(root).parts('Missing or uncertain information').map(text).join(' ');
    for (const label of ['Unknown', 'Nothing recorded', 'Not assessed', 'Not applicable'])
      expect(part).toContain(`State ${label}`);
    expect(text(root).split(M8)).toHaveLength(2);
  });

  it('shows a value with its range and marks nothing (RS-25)', () => {
    const part = concise(render('prolactin-with-range').candidate('Hyperprolactinemia'));
    expect(part).toContain('“5.20” ng/mL');
    expect(part).toContain('lower limit 1.0; upper limit 4.0; unit ng/mL');
    const own = part.replaceAll(/“[^”]*”/g, '');
    expect(own).not.toMatch(/outside|above|below|abnormal|high\b/i);
    // Only a laboratory number says what is missing. An age needs neither (FAR-111).
    const note = 'No unit was entered. No reference range was entered.';
    for (const name of Object.keys(SCENARIOS)) {
      const expected = RESPONSES[name].validationIssues.some(({ inputId }) =>
        SCENARIOS[name].some(({ id, concept }) => id === inputId && concept.startsWith('lab.')),
      );
      expect(concise(render(name).root).includes(note), name).toBe(expected);
    }
    expect(concise(render('number-without-unit').root)).toContain(note);
  });

  it('shows citations and opens only web addresses, separately (RS-26 to RS-28)', () => {
    const page = render('vignette-7');
    expect(text(page.part('Whole assessment', 'Limitations'))).toContain(
      LIMITATIONS['EVIDENCE_SOURCES_NOT_OPENED'],
    );
    const links = [...page.root.querySelectorAll('a')];
    expect(links.length).toBeGreaterThan(0);
    for (const link of links) {
      expect(link.target).toBe('_blank');
      expect(link.rel).toBe('noopener noreferrer');
      expect(link.textContent).toBe(link.getAttribute('href'));
    }
    const response = structuredClone(RESPONSES['pain-absent']);
    const evidence: Evidence = response.graphEdges[0].evidence[0];
    evidence.url = 'javascript:alert(1)';
    evidence.locator = null;
    evidence.limitations = [{ code: 'EVIDENCE_METADATA_INCOMPLETE', relatedIds: [] }];
    response.graphEdges = [response.graphEdges[0]];
    const changed = render('pain-absent', { response });
    expect(changed.root.querySelector('a')).toBeNull();
    expect(text(changed.root)).toContain('javascript:alert(1)');
    expect(text(changed.root)).toContain(LIMITATIONS['EVIDENCE_METADATA_INCOMPLETE']);
  });

  it('has its own wording for all 25 codes and shows an unknown one (RS-29)', () => {
    expect(Object.keys(LIMITATIONS)).toHaveLength(25);
    expect(new Set(Object.values(LIMITATIONS)).size).toBe(25);
    const response = structuredClone(RESPONSES['vignette-1']);
    response.limitations.push({ code: 'SOMETHING_NEW', relatedIds: [] });
    response.inputs[0].limitations.push({ code: 'ANOTHER_ONE', relatedIds: [] });
    const { root } = render('vignette-1', { response });
    const sentence = 'An additional limitation was returned. Its code is in “Reference details”.';
    expect(limitationText('SOMETHING_NEW')).toBe(sentence);
    expect(concise(root)).toContain(sentence);
    expect(concise(root)).not.toMatch(/SOMETHING_NEW|ANOTHER_ONE/);
    const whole = root.querySelector('summary[aria-label="Reference details: Whole assessment"]')!;
    expect(text(whole.parentElement!)).toMatch(/SOMETHING_NEW[^]*ANOTHER_ONE/);
  });

  it('shows every returned limitation code somewhere in the result (FAR-080)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const all = text(render(name).root);
      const codes = [
        ...JSON.stringify(RESPONSES[name]).matchAll(/"code":"([A-Z_]+)","relatedIds"/g),
      ].map((match) => match[1]);
      for (const code of new Set(codes)) {
        if (code === 'INPUT_UNMAPPED') {
          // Time trying to conceive has its own text (W3, W4).
          for (const { input, limitations } of RESPONSES[name].inputs) {
            if (!limitations.some((item) => item.code === code)) continue;
            const texts = input.concept === 'couple.trying_duration' ? [W3, W4] : [W1];
            expect(
              texts.some((item) => all.includes(item)),
              `${name} ${input.concept}`,
            ).toBe(true);
          }
          continue;
        }
        const shown =
          code === 'INPUT_OUT_OF_CONTRACT' ? W8 : (STATED_BY_STATUS[code] ?? limitationText(code));
        expect(all, `${name} ${code}`).toContain(shown);
      }
    }
  });

  it('states that tubal support is risk history only (RS-30)', () => {
    const card = concise(render('vignette-5').candidate(TUBAL));
    expect(card).toContain('Risk history only, not demonstrated tubal obstruction.');
    expect(card).toContain('Chlamydia treatment');
    expect(card).toContain('Ectopic pregnancy');
    expect(card).not.toMatch(/blocked/i);
  });

  it('names the untested partner and why the question is open (RS-31)', () => {
    for (const name of ['vignette-4', 'vignette-7']) {
      const page = render(name);
      expect(text(page.part(MALE_PARTNER, 'Missing or uncertain information'))).toContain(
        'Recorded as not performed for Male partner',
      );
      expect(concise(page.part(MALE_PARTNER, 'Questions still open'))).toContain(M10);
      expect(concise(page.candidate(MALE))).toContain(M10);
      const [question] = groups(page, MALE_PARTNER)['Applicability question'];
      expect(concise(question)).toContain(
        `${MALE} ${M10} ${M12('Semen analysis', 'male partner')}`,
      );
    }
    const suggestion = render('vignette-4-semen-applicable').part(MALE_PARTNER, 'Investigations');
    expect(suggestion.querySelectorAll('app-investigation-card')).toHaveLength(1);
    expect(concise(suggestion)).toContain(M11);
    expect(concise(suggestion)).toContain('Semen analysis Concerns: Male partner');
    expect(concise(suggestion)).toContain(M10);
  });

  it('shows both tied candidates of vignette 2 as unranked (Section 39.2)', () => {
    expect(render('vignette-2-amenorrhea').below(FEMALE, SUPPORTED)).toEqual([FHA, PCOS]);
  });

  const NOTE = 'Chosen when the case was prepared; a doctor must confirm it.';
  const POI_TEXT =
    'POI is connected to findings in this case but cannot be evaluated by this version. This does not indicate that POI is present or suspected, and it has not been excluded.';
  const NOTICE =
    'This version evaluates only some possible causes. Female partner: it can find support for polycystic ovary syndrome (PCOS), functional hypothalamic amenorrhea (FHA), hyperprolactinemia, diminished ovarian reserve, endometriosis and tubal factor infertility. Male partner: it can find support only for hyperprolactinemia. Male-factor infertility is not evaluated, even when a semen analysis is recorded. Known to the application, but not evaluated: thyroid dysfunction, drug-induced hyperprolactinemia, renal failure, prolactinoma, congenital adrenal hyperplasia and premature ovarian insufficiency (POI). A cause that is not shown, or has no support, has not been excluded. Some causes are not covered at all.';

  /** The visible text of a card up to the connected cause, the last of its six parts. */
  const sixParts = (card: Element) => {
    const visible = concise(card);
    return visible.slice(0, visible.indexOf(POI_TEXT) + POI_TEXT.length);
  };
  const notice = (page: Rendered) => text(page.root.querySelector('app-coverage-notice')!);
  const changed = (name: string, change: (response: AssessmentResponse) => void) => {
    const response = structuredClone(RESPONSES[name]);
    change(response);
    return render(name, { response });
  };

  it('stores the responses to the unchanged prepared cases', () => {
    for (const [name, { partnerOne, partnerTwo, couple }] of Object.entries(PREPARED_CASES)) {
      const sent = [partnerOne, partnerTwo, couple].flatMap(({ inputs }) => inputs);
      const returned = RESPONSES[name].inputs.map(({ input }) => input);
      expect(returned.map(({ id }) => id).sort()).toEqual(sent.map(({ id }) => id).sort());
      for (const input of sent) {
        expect(returned.find(({ id }) => id === input.id)).toMatchObject(input);
      }
    }
  });

  it('shows the PCOS card of the prepared case (Explainability Section 3.9, RS-44)', () => {
    expect(sixParts(render('prepared-1').candidate(PCOS))).toBe(
      [
        PCOS,
        M18A,
        M18B,
        'Based on',
        'Testosterone result: “raised” (Total testosterone) Recorded as Raised.',
        'Recorded',
        '“Adult pathway; assess with source-recommended methods and assay-specific reference ranges.”',
        'Menstrual pattern: “Periods every 35 to 60 days” Recorded as Oligomenorrhea.',
        `${NOTE} The support based on this record depends on this classification.`,
        'Recorded',
        '“One possible PCOS feature; it is not sufficient by itself.”',
        'Polycystic ovarian morphology: “polycystic ovarian morphology in both ovaries” (Transvaginal ultrasound)',
        'Present',
        '“PCOM is one criterion only; PCOM alone must not establish PCOS.”',
        'What the source says',
        '“Adult diagnosis requires two of clinical/biochemical hyperandrogenism, ovulatory dysfunction, and PCOM; other aetiologies require exclusion.”',
        'Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome, 2023, PDF p. 4, printed p. 1658; diagnostic framework',
        POI_TEXT,
      ].join(' '),
    );
  });

  it('shows the FHA card of the prepared case (Explainability Section 3.9, RS-44)', () => {
    const card = render('prepared-2').candidate(FHA);
    expect(sixParts(card)).toBe(
      [
        FHA,
        M18A,
        M18B,
        'Based on',
        'LH result: “low” Recorded as Low. Recorded',
        'Menstrual pattern: “No period for 8 months” Recorded as Amenorrhea.',
        `${NOTE} The support based on this record depends on this classification.`,
        'Recorded',
        '“Low or low-normal LH is part of the characteristic profile described; interpret with the full evaluation, not alone.”',
        'Estradiol result: “low” Recorded as Low. Recorded',
        'FSH result: “low” Recorded as Low. Recorded',
        'The same Menstrual pattern record as above.',
        '“Estradiol below 50 pg/mL is described as characteristic; the source explicitly states that no single estradiol value confirms FHA.”',
        'What the source says',
        '“Characteristic profile includes low/low-normal LH, normal FSH usually higher than LH, and estradiol below 50 pg/mL; the passage expressly states that no single estradiol value confirms FHA.”',
        'Functional Hypothalamic Amenorrhea: An Endocrine Society Clinical Practice Guideline, 2017, PDF p. 10, printed p. 1422; recommendation 2.4 evidence',
        '“In amenorrhea, serum FSH and estradiol can distinguish premature ovarian insufficiency (FSH above 25 IU/L) from hypothalamic amenorrhea (low or normal FSH and low estradiol).”',
        'Fertility evaluation of infertile women: a committee opinion, 2026, PDF p. 4, printed p. 1030; hormonal testing',
        POI_TEXT,
      ].join(' '),
    );
    // The condition that was not met stays visible, below the six parts (FAR-021).
    expect(concise(card)).toContain(
      'FSH: the recorded information does not meet the condition for supporting FHA.',
    );
  });

  it('shows every supported card in the approved order, with everything in the detail (RS-37)', () => {
    const seen = new Set<string>();
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      const response = RESPONSES[name];
      const edges = new Map(response.graphEdges.map((edge) => [edge.id, edge]));
      const order = [...edges.keys()];
      for (const candidate of response.candidates) {
        for (const subject of new Set(candidate.support.map((item) => item.subject))) {
          const label = subject === 'PARTNER_ONE' ? FEMALE : MALE_PARTNER;
          const card = page
            .candidates(candidate.node.name)
            .find((item) => page.section(label).contains(item))!;
          seen.add(candidate.node.name);
          const visible = concise(card);
          const detail = text(card);
          expect(visible).not.toContain('Reasoning contribution');
          expect(visible).not.toContain(OUTCOMES.SATISFIED);

          const supporting = candidate.support
            .filter((item) => item.subject === subject)
            .flatMap(({ edgeId, logicalGroupId }) =>
              edgeId
                ? [edgeId]
                : response.logicalGroups
                    .find((group) => group.groupId === logicalGroupId && group.subject === subject)!
                    .members.filter((member) => member.outcome === 'SATISFIED')
                    .map((member) => member.memberId),
            )
            .sort((a, b) => order.indexOf(a) - order.indexOf(b));
          const passages = candidate.sourceSummaries
            .filter((item) => item.subject === subject)
            .flatMap((item) => item.passages)
            .map(({ edgeId, evidenceIndex }) => edges.get(edgeId)!.evidence[evidenceIndex]);
          const causes = candidate.unevaluatedConnectedCauses
            .filter((item) => item.subject === subject)
            .flatMap((item) => item.causes);
          const expected = [
            candidate.node.name,
            M18A,
            M18B,
            'Based on',
            ...supporting.map((id) => `“${edges.get(id)!.shortDescription}”`),
            'What the source says',
            ...passages.flatMap((item) => [
              `“${item.passageSummary}”`,
              `${item.document}, ${item.year}, ${item.locator}`,
            ]),
            ...causes.map(() => POI_TEXT),
          ];
          let position = 0;
          for (const part of expected) {
            const found = visible.indexOf(part, position);
            expect(found, `${name}, ${candidate.node.name}: ${part}`).toBeGreaterThanOrEqual(0);
            position = found + part.length;
          }
          expect(card.querySelectorAll('.passages li')).toHaveLength(passages.length);
          expect(card.querySelectorAll('.basis .graph-text')).toHaveLength(supporting.length);
          expect(card.querySelectorAll('.connected-cause')).toHaveLength(causes.length);

          for (const id of [...supporting, ...causes.flatMap((cause) => cause.edgeIds)]) {
            const { description, evidence } = edges.get(id)!;
            const entry = [...card.querySelectorAll('details app-relationship-detail')].find(
              (item) => item.querySelector('.ids')?.textContent === id,
            )!;
            expect(text(entry)).toContain(description.replace(/\s+/g, ' '));
            for (const item of evidence) {
              expect(text(entry)).toContain(`${item.sourceId} ${item.document}`);
              expect(text(entry)).toContain(item.locator!);
              expect(text(entry)).toContain(item.passageSummary!);
              if (item.url) {
                expect(entry.querySelector(`a[href="${item.url}"]`)).not.toBeNull();
              }
            }
          }
          for (const id of supporting) {
            expect(detail).toContain(`${id} ${OUTCOMES.SATISFIED} for ${label}`);
          }
        }
      }
    }
    expect([...seen].sort()).toEqual(
      [PCOS, FHA, 'Hyperprolactinemia', DOR, 'Endometriosis', TUBAL].sort(),
    );
  });

  it('follows graph order for support, not the order of the support list', () => {
    const page = changed('prepared-1', ({ candidates }) =>
      candidates.find((item) => item.node.name === PCOS)!.support.reverse(),
    );
    expect(sixParts(page.candidate(PCOS))).toBe(sixParts(render('prepared-1').candidate(PCOS)));
  });

  it('shows the classification apart from the reported details, and no note of its own (RS-38)', () => {
    const card = render('vignette-1-oligomenorrhea').candidate(PCOS);
    const pattern = [...card.querySelectorAll('app-supporting-record')].find((item) =>
      text(item).startsWith('Menstrual pattern'),
    )!;
    expect(text(pattern.querySelector('.entered')!)).toBe('“Periods every 35 to 60 days”');
    expect(text(pattern.querySelector('.classification')!)).toBe('Recorded as Oligomenorrhea.');
    expect(pattern.querySelector('.classification-note')).toBeNull();
    expect(text(card)).not.toContain(CONDITIONAL_SUPPORT);
    expect(text(card)).not.toContain('origin of the classification');

    const loaded = render('vignette-1').candidate(PCOS);
    expect(concise(loaded)).not.toContain('Menstrual pattern');
    expect(text(loaded)).not.toContain('POI');
  });

  it('shows the returned origin and note of any classification, for its own record only', () => {
    const page = changed('prepared-2', ({ inputs }) => {
      const { input } = inputs.find((item) => item.input.concept === 'lab.lh_result')!;
      input.classificationProvenance = {
        origin: 'LABORATORY_REPORTED',
        sourceDescription: 'letter',
        methodOrContext: 'Read from a letter.',
      };
      inputs.find(
        (item) => item.input.concept === 'history.menstrual_pattern',
      )!.input.classificationProvenance = { origin: 'CLINICIAN_OBSERVED' };
    });
    const [lh, pattern] = [...page.candidate(FHA).querySelectorAll('app-supporting-record')].map(
      text,
    );
    expect(lh).toContain(`Recorded as Low. Read from a letter. ${CONDITIONAL_SUPPORT}`);
    expect(lh).toContain('origin of the classification: Laboratory report (letter)');
    expect(pattern).toContain('origin of the classification: Observed by a clinician');
    expect(pattern).not.toContain(CONDITIONAL_SUPPORT);
  });

  it('refers back to an identical record only, never to another one of the same input', () => {
    const response = structuredClone(RESPONSES['prepared-2']);
    const same = 'The same Menstrual pattern record as above.';
    expect(text(render('prepared-2').candidate(FHA)).split(same)).toHaveLength(2);

    // A second menstrual record, with the same words, behind the estradiol relationship.
    const first = scenarioCase('prepared-2').records.find(
      (item) => item.concept === 'history.menstrual_pattern',
    )!;
    const support = response.candidates
      .find((item) => item.node.name === FHA)!
      .support.find((item) => item.edgeId === 'E013')!;
    const replaced = support.originalInputIds.filter((id) => id !== first.id);
    support.originalInputIds = [...replaced, 'v2-0'];
    const page = render('prepared-2', {
      response,
      edit: (item) => (item.id === 'v2-0' ? { ...first, id: 'v2-0' } : item),
    });
    const bases = [...page.candidate(FHA).querySelectorAll('.basis')].map(text);
    expect(bases).toHaveLength(2);
    for (const basis of bases) expect(basis).toContain('“No period for 8 months”');
    expect(bases.join(' ')).not.toContain(same);

    // With both records behind it, a reference would not say which one is meant.
    support.originalInputIds = [...replaced, first.id, 'v2-0'];
    const both = render('prepared-2', {
      response,
      edit: (item) => (item.id === 'v2-0' ? { ...first, id: 'v2-0' } : item),
    });
    const last = [...both.candidate(FHA).querySelectorAll('.basis')].map(text)[1];
    expect(last.split('“No period for 8 months”')).toHaveLength(3);
    expect(last).not.toContain(same);
  });

  it('shows a supporting record that is not classified as such (FCI-051)', () => {
    const page = render('prepared-2', {
      edit: (item) =>
        item.concept === 'lab.fsh_result' ? { ...item, classification: null } : item,
    });
    expect(concise(page.candidate(FHA))).toContain('FSH result: “low” Not classified.');
  });

  it('names POI only with the complete text, and nowhere as a candidate or question (RS-38, FAR-093)', () => {
    for (const name of ['prepared-1', 'prepared-2', 'vignette-1-oligomenorrhea', 'both-partners']) {
      const page = render(name);
      const lines = [...page.root.querySelectorAll('.connected-cause')];
      expect(lines.length).toBeGreaterThan(0);
      for (const line of lines) {
        expect(text(line)).toBe(POI_TEXT);
        expect(line.closest('.basis, .passages, details, app-investigation-card')).toBeNull();
      }
      expect(page.candidates(POI)).toHaveLength(1);
      expect(page.candidate(POI).closest('.context')).not.toBeNull();
      expect(page.candidate(POI).querySelector('.connected-cause')).toBeNull();
      expect(page.visible(FEMALE, 'Questions still open')).not.toContain('POI');
      expect(page.visible(FEMALE, 'Investigations')).not.toContain('POI');
      expect(concise(page.section(MALE_PARTNER))).not.toContain('POI');
    }
  });

  it('uses the complete name of a connected cause without an abbreviation (M19)', () => {
    const page = changed('prepared-1', ({ candidates }) => {
      const card = candidates.find((item) => item.node.name === PCOS)!;
      const [{ causes }] = card.unevaluatedConnectedCauses;
      causes.push({ node: { id: 'X', name: 'Renal failure' }, edgeIds: [] });
    });
    const lines = [...page.candidate(PCOS).querySelectorAll('.connected-cause')].map(text);
    expect(lines).toEqual([POI_TEXT, M19('Renal failure')]);
  });

  it('never shows a passage or connected cause of the other partner (FAR-092)', () => {
    const page = changed('both-partners', ({ candidates }) => {
      for (const candidate of candidates) {
        for (const item of [
          ...candidate.sourceSummaries,
          ...candidate.unevaluatedConnectedCauses,
        ]) {
          item.subject = item.subject === 'PARTNER_ONE' ? 'PARTNER_TWO' : 'PARTNER_ONE';
        }
      }
    });
    for (const name of [PCOS, FHA]) {
      expect(page.candidate(name).querySelector('.passages, .connected-cause')).toBeNull();
    }
    const other = render('both-partners').candidates('Hyperprolactinemia')[0];
    expect(other.querySelector('.basis, .passages, .connected-cause')).toBeNull();
    expect(concise(other)).not.toContain(M18B);
  });

  it('leaves out a citation part that was not returned, and falls back to the full description', () => {
    const page = changed('vignette-3', ({ graphEdges }) => {
      const edge = graphEdges.find((item) => item.id === 'E026')!;
      edge.shortDescription = null;
      Object.assign(edge.evidence[0], { year: null, locator: null });
    });
    const card = page.candidate('Hyperprolactinemia');
    expect(text(card.querySelector('.citation')!)).toBe(
      'Diagnosis and Treatment of Hyperprolactinemia: An Endocrine Society Clinical Practice Guideline',
    );
    expect(text(card.querySelector('.basis')!)).toContain('Reasoning contribution');
  });

  it('shows the complete notice once above all candidates, for every response (RS-39)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      expect(notice(page)).toBe(NOTICE);
      const visible = concise(page.root);
      expect(visible.split('This version evaluates only some possible causes.')).toHaveLength(2);
      const [first] = page.root.querySelectorAll('app-result-part');
      expect(text(first.querySelector('h3')!)).toBe('Evaluated causes');
      const supported = RESPONSES[name].candidates.some(({ support }) => support.length > 0);
      const statement = SCENARIOS[name].length ? M4 : NOTHING_RECORDED('couple');
      expect(text(first)).toBe(
        ['Evaluated causes', ...(supported ? [] : [statement]), NOTICE].join(' '),
      );
      expect(text(first)).not.toMatch(/unexplained/i);
    }
  });

  it('builds the notice from the returned lists and their order (RS-39, FAR-094)', () => {
    const female = (causes: string[]) => ({
      subject: 'PARTNER_ONE' as const,
      causes: causes.map((name) => ({ id: name, name })),
    });
    const male = (causes: string[]) => ({ ...female(causes), subject: 'PARTNER_TWO' as const });
    const show = (causeCoverage: AssessmentResponse['causeCoverage']) =>
      notice(changed('vignette-1', (response) => (response.causeCoverage = causeCoverage)));
    const first = 'This version evaluates only some possible causes.';
    const last =
      'A cause that is not shown, or has no support, has not been excluded. Some causes are not covered at all.';
    const maleFactor = { id: 'MALE_FACTOR_INFERTILITY', name: 'Renamed' };

    expect(
      show({
        supportable: [male(['Beta cause', 'Alpha cause (AC)']), female(['Gamma cause'])],
        notEvaluated: [maleFactor, { id: 'D', name: 'Delta cause' }],
      }),
    ).toBe(
      `${first} Male partner: it can find support for beta cause and alpha cause (AC). Female partner: it can find support only for gamma cause. Male-factor infertility is not evaluated, even when a semen analysis is recorded. Known to the application, but not evaluated: delta cause. ${last}`,
    );
    // Evaluated male-factor infertility is a cause like any other.
    expect(
      show({
        supportable: [female([]), { ...male([]), causes: [{ ...maleFactor, name: MALE }] }],
        notEvaluated: [],
      }),
    ).toBe(`${first} Male partner: it can find support only for male-factor infertility. ${last}`);
    // The identifier decides, not the displayed name.
    expect(show({ supportable: [], notEvaluated: [{ id: 'X', name: MALE }] })).toBe(
      `${first} Known to the application, but not evaluated: male-factor infertility. ${last}`,
    );
    expect(show({ supportable: [], notEvaluated: [maleFactor] })).toBe(
      `${first} Male-factor infertility is not evaluated, even when a semen analysis is recorded. ${last}`,
    );
    expect(show({ supportable: [], notEvaluated: [] })).toBe(`${first} ${last}`);
  });

  it('leaves the displayed name of a cause unchanged', () => {
    expect(render('vignette-7').candidates('Endometriosis')).toHaveLength(1);
  });

  it('keeps every unmet condition and open question of a supported candidate visible (FAR-021)', () => {
    let unmet = 0;
    let open = 0;
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      const { candidates, relationships, coverage, graphEdges } = RESPONSES[name];
      for (const { node, support, reasoning } of candidates) {
        if (!support.length) continue;
        for (const { subject } of support) {
          const label = subject === 'PARTNER_ONE' ? FEMALE : MALE_PARTNER;
          const visible = concise(
            page.candidates(node.name).find((item) => page.section(label).contains(item))!,
          );
          const ids = reasoning.filter((item) => item.subject === subject);
          for (const { traceId, edgeId, outcome } of relationships.reached) {
            if (!ids.some((item) => item.traceIds.includes(traceId))) continue;
            if (['SATISFIED', 'UNSUPPORTED'].includes(outcome)) continue;
            const { source } = graphEdges.find((edge) => edge.id === edgeId)!;
            const finding = /\(([^()]+)\)$/.exec(source.name)?.[1] ?? source.name;
            expect(visible).toContain(`${finding}: `);
            expect(outcome).toBe('NOT_SATISFIED');
            expect(visible).toContain('does not meet the condition for supporting');
            unmet++;
          }
          if (
            coverage.unresolvedTargets.some(
              (item) => item.node.id === node.id && item.subject === subject,
            )
          ) {
            expect(visible).toContain(`Still an open question for ${label}.`);
            open++;
          }
        }
      }
    }
    expect(unmet).toBeGreaterThan(0);
    expect(open).toBeGreaterThan(0);
  });

  it('separates the parts of a supporting record as they are read on the screen', () => {
    const lines = (page: Rendered, name: string) =>
      [...page.candidate(name).querySelectorAll('app-supporting-record > p:first-child')].map(
        (item) => item.textContent!.replace(/\s+/g, ' ').trim(),
      );
    expect(lines(render('vignette-1'), PCOS)).toEqual([
      'Testosterone result: “raised” (Total testosterone)',
      'Polycystic ovarian morphology: “polycystic ovarian morphology in both ovaries” (Transvaginal ultrasound)',
    ]);
    expect(lines(render('prolactin-with-range'), 'Hyperprolactinemia')).toEqual([
      'Prolactin result: “5.20” ng/mL',
    ]);
    expect(lines(render('both-partners'), PCOS)).toEqual(['Menstrual pattern']);
  });

  it('shows no technical term on a supported card or in the notice, outside "Reference details"', () => {
    const technical =
      /\b(graphs?|nodes?|edges?|relationships?|mapp(ed|ing)|E\d{3}|LG\d+|SRC-\d+)\b|→|Not established/i;
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      expect(text(page.root.querySelector('app-result-part')!)).not.toMatch(technical);
      for (const card of page.root.querySelectorAll('.candidate')) {
        if (!card.querySelector('.basis')) continue;
        expect(concise(card)).not.toMatch(technical);
        const details = [...card.querySelectorAll(':scope > details')];
        expect(details.map((item) => text(item.querySelector('summary')!))).toEqual([
          'Reference details',
        ]);
        expect((details[0] as HTMLDetailsElement).open).toBe(false);
        expect(text(details[0])).toMatch(/\bE\d{3}\b[^]*Reasoning contribution[^]*SRC-\d+/);
      }
    }
  });

  it('says in words which condition was not met, not settled or not assessable (FAR-021)', () => {
    expect(concise(render('pain-absent').candidate('Endometriosis'))).toContain(
      'Dysmenorrhea: the recorded information does not meet the condition for supporting endometriosis.',
    );
    expect(concise(render('pain-conflicting').candidate('Endometriosis'))).toContain(
      'Dysmenorrhea: It could not be determined whether the recorded information supports endometriosis.',
    );
    expect(concise(render('states-without-finding').candidate(TUBAL))).toContain(
      'History of ectopic pregnancy: The application cannot currently assess whether this information supports tubal factor infertility.',
    );
    for (const name of Object.keys(SCENARIOS)) {
      for (const card of render(name).root.querySelectorAll('app-candidate-card')) {
        expect(concise(card)).not.toMatch(/→|Condition (not )?met/);
      }
    }
  });

  describe('without a supported cause (FAR-012)', () => {
    const none = (subject: string) =>
      `No patient information has been recorded for the ${subject}.`;
    const unsupported = (subject: string) =>
      `The recorded information does not support any cause this application can currently evaluate for the ${subject}. This does not exclude any cause.`;
    const FEMALE_NAME = 'Female partner';
    const MALE_NAME = 'Male partner';

    // The statement of the whole assessment, the female partner, the male partner and the couple.
    it.each([
      [
        'an empty case',
        'empty',
        [none('couple'), none(FEMALE_NAME), none(MALE_NAME), none('couple')],
      ],
      [
        'a case in which neither partner has a record',
        'only-couple',
        [M4, none(FEMALE_NAME), none(MALE_NAME), unsupported('couple')],
      ],
      [
        'a record of the female partner only',
        'pain-absent',
        [M4, unsupported(FEMALE_NAME), none(MALE_NAME), unsupported('couple')],
      ],
      [
        'a record of the male partner only',
        'only-male',
        [M4, none(FEMALE_NAME), unsupported(MALE_NAME), unsupported('couple')],
      ],
      [
        'records of everyone',
        'vignette-6',
        [M4, unsupported(FEMALE_NAME), unsupported(MALE_NAME), unsupported('couple')],
      ],
      [
        // Unknown and Not assessed are answers, so something is recorded.
        'records that establish nothing',
        'states-without-finding',
        [M4, unsupported(FEMALE_NAME), none(MALE_NAME), unsupported('couple')],
      ],
    ])('says for %s what was recorded and what was not supported', (_, name, expected) => {
      const page = render(name);
      const statements = [
        page.root.querySelector('app-result-part')!,
        ...SECTIONS.map((label) => page.section(label)),
      ].map((part) =>
        [...part.querySelectorAll('p')]
          // M24 on a card concerns one cause only.
          .filter((line) => !line.closest('.candidate'))
          .map(text)
          .filter((line) => /^(The recorded information does|No patient information)/.test(line)),
      );
      expect(statements).toEqual(expected.map((statement) => [statement]));
    });

    it('never says that nothing is recorded where a record is shown, or the reverse', () => {
      for (const [name, records] of Object.entries(SCENARIOS)) {
        const page = render(name);
        const all = text(page.root);
        expect(all.includes(none('couple'))).toBe(records.length === 0);
        for (const [subject, label] of [
          ['female', FEMALE_NAME],
          ['male', MALE_NAME],
        ]) {
          expect(all.includes(none(label))).toBe(!records.some((item) => item.subject === subject));
        }
      }
    });
  });

  it('keeps a cause that this version cannot evaluate apart from one without support', () => {
    const card = concise(render('vignette-6').candidate('Premature ovarian insufficiency (POI)'));
    expect(card).toContain(M6);
    expect(card).not.toMatch(/does not support|does not meet|could not be determined/);
  });

  it('shortens only established abbreviations', () => {
    const response = structuredClone(RESPONSES['vignette-2-amenorrhea']);
    const line = () => concise(render('vignette-2-amenorrhea', { response }).candidate(FHA_NAME));
    const FHA_NAME = 'Functional hypothalamic amenorrhea (FHA)';
    const end = 'the recorded information does not meet the condition for supporting FHA.';
    expect(line()).toContain(`FSH: ${end}`);
    const edge = response.graphEdges.find(
      ({ source, target }) => source.name.endsWith('(FSH)') && target.name === FHA_NAME,
    )!;
    const name = 'Polycystic ovarian morphology (PCOM)';
    Object.assign(edge, { source: { ...edge.source, name } });
    expect(line()).toContain(`${name}: ${end}`);
  });

  it('hides only an origin that is not established, never one that is known or described', () => {
    const card = (change: Partial<CaseRecord>) =>
      concise(
        render('vignette-3', {
          edit: (item) => (item.concept === 'lab.prolactin_result' ? { ...item, ...change } : item),
        }).candidate('Hyperprolactinemia'),
      );
    expect(card({})).not.toMatch(/origin/i);
    expect(card({ origin: 'LABORATORY_REPORTED' })).toContain('origin: Laboratory report');
    expect(card({ sourceDescription: 'letter of 3 May' })).toContain('origin: letter of 3 May');
    expect(card({ state: 'NOT_ASSESSED' })).toMatch(/Prolactin result:.*Not tested/);
    expect(card({ state: 'UNKNOWN' })).toMatch(/Prolactin result:.*Unknown/);
  });

  /** Visible text and accessible names, without quoted sources and entered text (FAR-097). */
  const said = (root: Element) => {
    const copy = root.cloneNode(true) as Element;
    copy
      .querySelectorAll('details > :not(summary), .graph-text, .citation, .entered')
      .forEach((item) => item.remove());
    const names = [...copy.querySelectorAll('[aria-label], [title]')].map(
      (item) => `${item.getAttribute('aria-label')} ${item.getAttribute('title')}`,
    );
    return `${text(copy)} ${names.join(' ')}`;
  };

  it('uses no technical term outside “Reference details”, in every response (FAR-097)', () => {
    const technical =
      /\b(graphs?|nodes?|edges?|relationships?|mapp(ed|ings?)|traversal|E\d{3}|LG\d+|SRC-\d+)\b|→|\b[A-Z]+_[A-Z_]+\b/i;
    const replaced =
      /Reported (present|absent)|(Result|Information) reported|Contextual|derived|Unresolved information|Not evaluable|Use of recorded information|approved (clinical input|graph)/;
    for (const name of Object.keys(SCENARIOS)) {
      const all = said(render(name).root);
      expect(all, name).not.toMatch(technical);
      expect(all, name).not.toMatch(replaced);
    }
  });

  it('gives each explanation one closed “Reference details” that says what it belongs to (FAR-098)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const { root } = render(name);
      const outer = [...root.querySelectorAll('details')].filter(
        (item) => !item.parentElement!.closest('details'),
      );
      const owners = outer.map((item) => item.closest('article, .record') ?? root);
      expect(new Set(owners).size).toBe(outer.length);
      for (const item of outer) {
        const summary = item.querySelector('summary')!;
        expect(item.open).toBe(false);
        expect(text(summary)).toBe('Reference details');
        expect(summary.getAttribute('aria-label')).toMatch(
          /^Reference details: (Whole assessment|.+ \((Female partner|Male partner|Couple)\))$/,
        );
      }
      expect(root.querySelectorAll('.candidate > details')).toHaveLength(
        root.querySelectorAll('.candidate').length,
      );
    }
  });

  it('keeps a finding visible that supports nothing, with its text (criterion 34)', () => {
    const normal = render('results-normal').visible(FEMALE, 'Other recorded information');
    expect(normal).toMatch(
      /Testosterone result: Recorded;[^:]*[^]*?classification as recorded: Normal[^]*does not meet the condition for supporting/,
    );
    const negative = render('all-negative').visible(FEMALE, 'Other recorded information');
    expect(negative).toMatch(/Acne: Absent[^]*Pregnancy test result: Negative/);
  });

  it('gives an unsettled condition without a returned question its own entry (FAR-105)', () => {
    const page = changed('vignette-1', ({ coverage }) => {
      coverage.unresolvedTargets = coverage.unresolvedTargets.filter(
        ({ node }) => node.name !== 'Ovulatory dysfunction',
      );
    });
    const entries = [...page.part(FEMALE, 'Questions still open').querySelectorAll('.question')];
    expect(entries.map((item) => text(item.querySelector('strong')!))).toEqual([
      PCOS,
      'Ovulatory dysfunction',
    ]);
    expect(concise(entries[1])).toContain('It could not be determined whether');
    expect(concise(entries[1])).toContain(M28);
    // Without a returned question, nothing says whether an investigation can be named.
    expect(concise(entries[1])).not.toContain(M2);
  });

  it('says at the question that an Unknown record can be edited, and M13 instead of M30', () => {
    const unknown = render('states-without-finding').visible(FEMALE, 'Questions still open');
    expect(unknown).toContain('Painful periods (dysmenorrhea): Unknown');
    expect(unknown.split(M29)).toHaveLength(2);
    for (const name of Object.keys(SCENARIOS)) {
      for (const question of render(name).root.querySelectorAll('.question')) {
        const visible = concise(question);
        expect(visible.includes(M13) && visible.includes(M30)).toBe(false);
      }
    }
    expect(
      render('vignette-7-ultrasound-contradictory').visible(FEMALE, 'Questions still open'),
    ).toContain(M13);
  });

  it('shows an unanswered question on investigation cards only (FAR-108)', () => {
    let shown = 0;
    for (const name of Object.keys(SCENARIOS)) {
      const copy = render(name).root.cloneNode(true) as Element;
      for (const card of copy.querySelectorAll('app-investigation-card')) {
        if (text(card).includes('Unanswered')) shown++;
        expect(text(card)).not.toContain('Report Unanswered');
        card.remove();
      }
      expect(text(copy), name).not.toContain('Unanswered');
    }
    expect(shown).toBeGreaterThan(0);
  });

  it('names the person of a record only outside their own section (FAR-110)', () => {
    const subjects = { female: FEMALE, male: MALE_PARTNER, couple: 'Couple' };
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      for (const label of SECTIONS) {
        const own = Object.values(subjects)[SECTIONS.indexOf(label)];
        for (const line of page
          .section(label)
          .querySelectorAll('app-record-list li, .record-line')) {
          expect(text(line).split(': ')[0]).not.toContain(`(${own})`);
        }
      }
    }
    expect(render('vignette-7').visible(MALE_PARTNER, 'Questions still open')).toContain(
      'Time trying to conceive (Couple): Recorded',
    );
    expect(render('vignette-1').visible(COUPLE, 'Possible causes')).toContain(
      'Semen analysis (Male partner): Recorded',
    );
  });

  it('leaves out the options without a combination, and nothing that needs attention (FAR-109)', () => {
    const secondary = [
      'GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY',
      'NO_COMPLETE_COVERAGE_COMBINATION',
    ];
    const page = changed('vignette-7', ({ coverage }) =>
      coverage.limitations.push({ code: 'SOMETHING_NEW', relatedIds: [] }),
    );
    expect(page.parts('Investigation options for the open questions')).toEqual([]);
    const whole = page.section('Whole assessment');
    for (const code of secondary) {
      expect(concise(page.root)).not.toContain(LIMITATIONS[code]);
      expect(text(whole.querySelector('details')!)).toContain(LIMITATIONS[code]);
    }
    expect(concise(whole)).toContain(limitationText('SOMETHING_NEW'));
    expect(notice(page)).toBe(NOTICE);
    const options = render('vignette-7-both-applicable');
    expect(concise(options.section('Whole assessment'))).toContain(LIMITATIONS[secondary[0]]);
  });

  it('keeps everything recorded in the one line of a record (FAR-101)', () => {
    const page = render('vignette-1', {
      edit: (item) =>
        item.concept === 'person.age'
          ? {
              ...item,
              unit: 'years',
              origin: 'PATIENT_REPORTED',
              sourceDescription: 'letter of 3 May',
              context: 'at the first visit',
              rangeLow: '20',
              rangeHigh: '30',
            }
          : item,
    });
    const [line] = [...page.section(FEMALE).querySelectorAll('.record-line')];
    expect(text(line)).toMatch(/^Age: Recorded; as entered: “29” years; /);
    expect(text(line)).toMatch(/lower limit 20; upper limit 30/);
    expect(text(line)).toContain('origin: Reported by the patient (letter of 3 May)');
    expect(text(line)).toContain('method, timing or context: at the first visit');
  });

  it('says whether time trying to conceive is behind a returned question (W3, W4)', () => {
    const usage = (page: Rendered) =>
      concise(
        [...page.root.querySelectorAll('.usage')].find((item) =>
          text(item).startsWith('Time trying to conceive'),
        )!,
      );
    for (const name of ['vignette-4', 'vignette-7']) {
      expect(usage(render(name))).toContain(W3);
      const without = changed(name, ({ coverage }) =>
        coverage.unresolvedTargets.forEach((item) => (item.upstreamInputIds = [])),
      );
      expect(usage(without)).toContain(W4);
    }
    expect(usage(render('vignette-1'))).toContain(W4);
  });

  it('gives each situation its own text (FAR-099)', () => {
    const texts = [
      ...[M1, M2, M28, M29, M30, M4, M5, M6, M23, M24, W1, W3, W4, W5, W6, W7, W8],
      ...['NOT_SATISFIED', 'INDETERMINATE', 'NOT_EVALUABLE'].map((outcome) =>
        UNMET[outcome as keyof typeof UNMET]('Finding', 'cause'),
      ),
      NOT_ASSESSED_HERE,
      NOTHING_RECORDED('couple'),
      NO_SUPPORT('couple'),
    ];
    expect(new Set(texts).size).toBe(texts.length);
    expect(concise(render('vignette-7').candidate(DOR))).toContain(M24);
    const assessed = changed('vignette-7', ({ candidates }) => {
      candidates.find((item) => item.node.name === DOR)!.contextCategory = 'NOT_EVALUABLE';
    });
    expect(concise(assessed.candidate(DOR))).toContain(M23);
    expect(assessed.below(FEMALE, 'Cannot currently be assessed')).toEqual([DOR]);
  });
});
