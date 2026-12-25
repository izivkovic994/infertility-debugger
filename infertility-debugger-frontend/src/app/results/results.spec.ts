import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { RESPONSES } from '../../testing/responses';
import { scenarioCase, SCENARIOS } from '../../testing/scenarios';
import type { AssessmentResponse, Evidence, InvestigationTarget } from '../api/contract';
import { CaseState } from '../case/case-state';
import type { CaseRecord } from '../model/case';
import type { InvestigationLink } from '../shared/investigation-link';
import { Results } from './results';
import {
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
  M2,
  M4,
  M5,
  M6,
  M8,
  M9,
  NO_INVESTIGATION_RECORD,
  OUTCOMES,
  PROVISIONAL,
  RESULT_IS_EVIDENCE,
  STALE,
  STATUSES,
} from './wording';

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
    for (const item of this.part(label, 'Provisional candidates').querySelectorAll('h4, h5')) {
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
  for (const item of page
    .part(label, 'Investigations')
    .querySelectorAll<HTMLElement>('h4, app-investigation-card')) {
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
  'Provisional candidates',
  'Findings derived by the application',
  'Unresolved information',
  'Missing or uncertain information',
  'Investigations',
  'Use of recorded information',
];
const WHOLE = ['Graph coverage', 'Limitations and evidence'];
const [FEMALE, MALE_PARTNER, COUPLE] = ['Female partner', 'Male partner', 'Couple-level findings'];
const SECTIONS = [FEMALE, MALE_PARTNER, COUPLE];
const SUPPORTED = 'Graph-supported provisional candidates';
const STRUCTURAL = 'Contextual: Structural or unsupported';
const VIGNETTES = [1, 2, 3, 4, 5, 6, 7].map((number) => `vignette-${number}`);
const PCOS = 'Polycystic ovary syndrome (PCOS)';
const FHA = 'Functional hypothalamic amenorrhea (FHA)';
const POI = 'Premature ovarian insufficiency (POI)';
const MALE = 'Male-factor infertility';
const TUBAL = 'Tubal factor infertility';
const DOR = 'Diminished ovarian reserve';
const UI = 'Unexplained infertility';

describe('results', () => {
  it('shows every part for each subject, and says when one has no content (RS-1)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      expect([...page.root.querySelectorAll('h2')].map(text)).toEqual([
        ...SECTIONS,
        'Whole assessment',
      ]);
      expect([...page.root.querySelectorAll('h3')].map(text)).toEqual([
        ...PARTS,
        ...PARTS,
        ...PARTS,
        ...WHOLE,
      ]);
      for (const part of page.root.querySelectorAll('app-result-part')) {
        expect(part.querySelector('p, li')).not.toBeNull();
      }
    }
  });

  it('shows the candidates of Section 39.1 under their subject (RS-1, RS-6, RS-33)', () => {
    const supported = [[PCOS], [], ['Hyperprolactinemia'], [DOR], [TUBAL], [], ['Endometriosis']];
    const structural = [[FHA, POI], [POI], [FHA, POI], [POI], [POI], [POI, TUBAL], [POI, TUBAL]];
    VIGNETTES.forEach((name, index) => {
      const page = render(name);
      expect(page.below(FEMALE, SUPPORTED)).toEqual(supported[index]);
      expect(page.below(FEMALE, 'Candidates requiring clarification')).toEqual(
        index === 1 ? [FHA] : [],
      );
      expect(page.below(FEMALE, STRUCTURAL)).toEqual(structural[index]);
      expect(page.below(MALE_PARTNER, SUPPORTED)).toEqual([]);
      expect(page.below(MALE_PARTNER, STRUCTURAL)).toEqual([MALE]);
      expect(page.below(COUPLE, SUPPORTED)).toEqual([]);
      expect(page.below(COUPLE, 'Listed for context, unresolved')).toEqual([UI]);
      expect(page.candidates(MALE)).toHaveLength(1);
    });
    expect(
      render('vignette-7').below(
        FEMALE,
        'Contextual: No current graph-supported support from evaluated findings',
      ),
    ).toEqual([DOR]);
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
        page.part(label, heading).querySelectorAll(selector).length;
      for (const [subject, label] of Object.entries(labels)) {
        const of = (items: { subject: string }[]) =>
          items.filter((item) => item.subject === subject).length;
        expect(count('Unresolved information', '.question', label)).toBe(
          of(response.coverage.unresolvedTargets),
        );
        // One card for each investigation and status, and one entry for each question without a link.
        expect(count('Investigations', 'app-investigation-card', label)).toBe(
          of(
            response.investigations.flatMap(({ subject, targets }) =>
              [...new Set(targets.map((target) => target.status))].map(() => ({ subject })),
            ),
          ),
        );
        expect(count('Investigations', '.not-evaluable', label)).toBe(
          of(response.coverage.unresolvedTargets.filter((target) => !target.discoverable)),
        );
        expect(count('Use of recorded information', '.usage', label)).toBe(
          of(response.inputs.map(({ input }) => input.attribution)),
        );
        expect(count('Findings derived by the application', '.record', label)).toBe(
          of(response.relationships.reached.filter((item) => item.derivedConceptId)),
        );
        const candidates = [
          ...page.part(label, 'Provisional candidates').querySelectorAll('.candidate > h5'),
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
    expect(text(male)).toContain('Prolactin result (Male partner)');
    expect(text(male)).not.toContain('(Female partner)');
    const investigations = (label: string) => concise(page.part(label, 'Investigations'));
    expect(investigations(MALE_PARTNER)).toContain('Semen analysis Concerns: Male partner');
    expect(investigations(FEMALE)).toContain(M1);
    expect(investigations(COUPLE)).toContain(M1);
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
      expect(concise(usage)).toContain('do not apply to this partner, so not used.');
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
      copy.querySelectorAll('.graph-text, app-evidence-list').forEach((item) => item.remove());
      // M12 is approved wording and says that it is not a recommendation.
      expect(text(copy).replaceAll('This is a question, not a recommendation.', '')).not.toMatch(
        /probab|likel|score|rank|%|recommend|urgent|necessary|\bbest\b|suspected|ruled out|repeat the investigation/i,
      );
    }
  });

  it('marks every part of a stale result and keeps the provisional statement (RS-5)', () => {
    const page = render('vignette-1', { stale: true });
    const parts = [...page.root.querySelectorAll('app-result-part')];
    expect(parts).toHaveLength(20);
    for (const part of parts) expect(text(part)).toContain(STALE);
    expect(concise(page.root)).toContain(PROVISIONAL);
    expect(text(render('vignette-1').root)).not.toContain(STALE);
  });

  it('explains a contextual candidate without interpreting the result (RS-8)', () => {
    const card = render('vignette-1').candidate(MALE);
    expect(concise(card)).toContain(M6);
    expect(concise(card)).toContain(
      'Semen analysis (Male partner): Result reported; as entered: “normal”',
    );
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
    expect(all).toContain(`Dysmenorrhea → supports → Endometriosis: ${OUTCOMES.NOT_SATISFIED}`);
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
      render('vignette-1-oligomenorrhea').part(FEMALE, 'Findings derived by the application'),
    );
    expect(part).toContain('Ovulatory dysfunction – derived by the application');
    expect(part).toContain('classification as recorded: Oligomenorrhea');
  });

  it('shows conflicting records together with the returned reason (RS-15)', () => {
    const part = text(render('pain-conflicting').part(FEMALE, 'Unresolved information'));
    expect(part).toContain(LIMITATIONS['DIFFERING_RECORDS_INDETERMINATE']);
    expect(part).toContain('Reported present');
    expect(part).toContain('Reported absent');
  });

  it('shows an unclassified menstrual pattern as undetermined, without inventing a reason (RS-16)', () => {
    const part = render('vignette-1').part(FEMALE, 'Unresolved information');
    const relationship = [...part.querySelectorAll('.relationship')].find((item) =>
      text(item).includes('E001'),
    )!;
    expect(text(relationship)).toContain(OUTCOMES.INDETERMINATE);
    expect(text(relationship)).toContain('classification as recorded: Not classified');
    expect(new Set([...Object.values(OUTCOMES), 'Not reached']).size).toBe(6);
  });

  it('calls only an Outstanding investigation a suggestion (RS-18, RS-19)', () => {
    const page = render('vignette-7-ultrasound-applicable');
    const applicable = page.part(FEMALE, 'Investigations');
    expect(applicable.querySelectorAll('app-investigation-card')).toHaveLength(1);
    const [card] = groups(page, FEMALE)['Outstanding'];
    expect(concise(card)).toContain('Pelvic ultrasound Concerns: Female partner');
    expect(concise(card)).toContain(`Endometriosis ${M11}`);
    expect(concise(card)).toContain('Applies Applicable Performed Not performed Report Unanswered');
    expect(text(card)).toContain('E043');
    expect(card.querySelector('app-evidence-list')).not.toBeNull();
    expect(concise(applicable)).not.toContain(M1);
    // Quoted sources are only in the detail.
    expect(concise(card)).not.toMatch(/recommend|necessary|urgent|first|next|best/i);

    const unknown = render('vignette-7-ultrasound-unknown');
    const [question] = groups(unknown, FEMALE)['Applicability question'];
    expect(concise(question)).toContain(M12('Pelvic ultrasound', 'female partner'));
    expect(concise(question)).toContain(LIMITATIONS['APPLICABILITY_UNKNOWN']);
    expect(concise(unknown.part(FEMALE, 'Investigations'))).toContain(M1);
    expect(text(unknown.part('Whole assessment', 'Graph coverage'))).toContain(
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
      for (const label of SECTIONS) {
        expect(concise(page.part(label, 'Investigations'))).toContain(M1);
      }
      expect(concise(page.part(FEMALE, 'Unresolved information'))).toContain(M2);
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

  it('shows M1 in every section without an Outstanding investigation (FAR-045)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      for (const label of SECTIONS) {
        expect(concise(page.part(label, 'Investigations')).includes(M1)).toBe(
          !groups(page, label)['Outstanding'],
        );
      }
    }
  });

  it('lists a question without an approved link as Not evaluable and names no test (FAR-047)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      for (const { node } of RESPONSES[name].coverage.unresolvedTargets.filter(
        (target) => !target.discoverable,
      )) {
        const entry = [...page.root.querySelectorAll('.not-evaluable')].find((item) =>
          text(item).startsWith(node.name),
        )!;
        expect(text(entry)).toBe(`${node.name} ${M2}`);
        const question = [...page.root.querySelectorAll('.question')].find((item) =>
          text(item).startsWith(node.name),
        )!;
        expect(text(question)).toContain(M2);
        expect(question.querySelector('button')).toBeNull();
      }
    }
    const part = concise(render('vignette-1').part(FEMALE, 'Investigations'));
    expect(part).toBe(
      `Investigations ${M1} Not evaluable Ovulatory dysfunction ${M2} ${PCOS} ${M2}`,
    );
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
    const used = page.part(FEMALE, 'Use of recorded information');
    const marked = [...used.querySelectorAll('.usage')].filter((item) => text(item).includes(M13));
    expect(marked.map((item) => text(item.querySelector('strong')!))).toEqual([
      'Tubal patency assessment',
      'Tubal patency assessment',
    ]);
    for (const item of marked) expect(text(item)).toContain(warning);
    expect(text(marked[0])).toContain('Performed Unanswered');
    expect(text(marked[1])).toContain('Performed Not performed');
    expect(text(page.part(FEMALE, 'Missing or uncertain information'))).toContain(warning);
    // No question, status or suggestion appears for it.
    const without = render('vignette-6');
    for (const part of ['Investigations', 'Unresolved information']) {
      expect(text(page.part(FEMALE, part))).toBe(text(without.part(FEMALE, part)));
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
          [...list.querySelectorAll('li')].some((line) => text(line).startsWith(`${node.name} (`)),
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
            .part(label, 'Use of recorded information')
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
    expect(concise(card)).toContain('Applies Unanswered Performed Unanswered Report Unanswered');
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
      render('vignette-5-tubal-applicable').part('Whole assessment', 'Graph coverage'),
    );
    expect(part).toContain(
      'Tubal patency assessment (Female partner) for Tubal factor infertility',
    );
    expect(part).toContain(
      'Open questions it does not cover: Ovulatory dysfunction (Female partner).',
    );
    const both = concise(
      render('vignette-7-both-applicable').part('Whole assessment', 'Graph coverage'),
    );
    expect(both).toContain('Pelvic ultrasound (Female partner) for Endometriosis');
    expect(both).toContain('Semen analysis (Male partner) for Male-factor infertility');
  });

  it('describes the use of every record once (RS-23, RS-32)', () => {
    for (const name of VIGNETTES) {
      expect(render(name).root.querySelectorAll('.usage')).toHaveLength(SCENARIOS[name].length);
    }
    const usage = (name: string, input: string) =>
      [...render(name).root.querySelectorAll('.usage')]
        .map(text)
        .find((item) => item.startsWith(input))!;
    const raised = usage('vignette-1', 'Testosterone result');
    expect(raised).toContain('Classification as recorded Raised');
    expect(raised).toContain(OUTCOMES.SATISFIED);
    expect(raised).not.toContain(M9);
    expect(usage('vignette-1-testosterone-unclassified', 'Testosterone result')).toContain(M9);
    expect(usage('vignette-1', 'Acne')).toContain(
      'Recorded. No approved graph mapping, so not used.',
    );
    expect(usage('vignette-1', 'Other information')).toContain(
      'Not an approved clinical input, so not used.',
    );
    expect(usage('vignette-6', 'Uterine structural findings')).toMatch(
      /a 3 cm fibroid[^]*Connected to the graph/,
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
    const part = text(render('prolactin-with-range').part(FEMALE, 'Use of recorded information'));
    expect(part).toContain('As entered 5.20 ng/mL');
    expect(part).toContain('lower limit 1.0; upper limit 4.0; unit ng/mL');
    expect(part).not.toMatch(/outside|above|below|abnormal|high\b/i);
    const age = text(render('vignette-1').part(FEMALE, 'Use of recorded information'));
    expect(age).toContain('No unit was entered. No reference range was entered.');
  });

  it('shows citations and opens only web addresses, separately (RS-26 to RS-28)', () => {
    const page = render('vignette-7');
    expect(text(page.part('Whole assessment', 'Limitations and evidence'))).toContain(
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
    expect(limitationText('SOMETHING_NEW')).toContain('SOMETHING_NEW');
    const response = structuredClone(RESPONSES['vignette-1']);
    response.limitations.push({ code: 'SOMETHING_NEW', relatedIds: [] });
    expect(concise(render('vignette-1', { response }).root)).toContain(
      'Additional limitation (SOMETHING_NEW).',
    );
  });

  it('shows every returned limitation code somewhere in the result (FAR-080)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const all = text(render(name).root);
      const codes = [
        ...JSON.stringify(RESPONSES[name]).matchAll(/"code":"([A-Z_]+)","relatedIds"/g),
      ].map((match) => match[1]);
      for (const code of new Set(codes)) {
        const shown =
          code === 'INPUT_UNMAPPED'
            ? 'Recorded. No approved graph mapping, so not used.'
            : code === 'INPUT_OUT_OF_CONTRACT'
              ? 'Not an approved clinical input, so not used.'
              : (STATED_BY_STATUS[code] ?? limitationText(code));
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
      expect(concise(page.part(MALE_PARTNER, 'Unresolved information'))).toContain(M10);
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
});
