import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { VIGNETTE_REQUESTS } from '../../testing/requests';
import { RESPONSES } from '../../testing/responses';
import { scenarioCase, SCENARIOS } from '../../testing/scenarios';
import type {
  AssessmentResponse,
  Evidence,
  InvestigationTarget,
  RangeComparison,
} from '../api/contract';
import { CaseState } from '../case/case-state';
import type { CaseRecord } from '../model/case';
import type { ResultLink } from '../shared/investigation-link';
import { Results } from './results';
import {
  AGE_USE,
  CONDITIONAL_SUPPORT,
  CONFLICT_KINDS,
  CRITERION,
  FEATURE_GROUPS,
  GO_TO_QUESTIONS,
  GUIDELINE_NOTES,
  JOINT_USE,
  LIMITATIONS,
  M1,
  M10,
  M13,
  M14,
  M16,
  M16_NO_RESULT,
  M16_RESULT,
  M17,
  M18A,
  M18B,
  M19,
  M2,
  M20,
  M23,
  M24,
  M28,
  M29,
  M30,
  M31_DECISION,
  M32,
  M33,
  M34_NOTE,
  M35,
  M36,
  M37,
  M38,
  M4,
  M5,
  M6,
  M8,
  M9,
  MORE_ABOUT_INVESTIGATION,
  NOTHING_RECORDED,
  NOTHING_RELEVANT,
  NOT_ASSESSED_HERE,
  NOT_COMPARED,
  NO_SUPPORT,
  OUTCOMES,
  POSITIONS,
  PROVISIONAL,
  RANGE_DIFFERS,
  RANGE_LIMITS,
  RANGE_USED,
  REASONS,
  RESULT_IS_EVIDENCE,
  STALE,
  STATUSES,
  TO_CONSIDER,
  UNMET,
  WORKUP_OVERVIEW,
  limitationText,
} from './wording';
import { I1, I2, I3, W3, W4, W5, W6, W8 } from '../shared/unused-information';

interface Options {
  followed?: (link: ResultLink) => void;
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

  /** One of the groups that start closed (CFC-060, CFC-064). */
  group(label: string, heading: string): HTMLElement {
    return [...this.section(label).querySelectorAll<HTMLElement>('app-result-group')].find(
      (item) => item.querySelector('.group-title')!.textContent === heading,
    )!;
  }

  /** Every part with this heading, one for each section that has it. */
  parts(heading: string): HTMLElement[] {
    return [...this.root.querySelectorAll<HTMLElement>('app-result-part, app-result-group')].filter(
      (item) =>
        (item.querySelector('.group-title') ?? item.querySelector('h3'))?.textContent === heading,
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

  /** All investigations of a section, suggested or not. */
  investigations(label: string): string {
    return `${this.visible(label, SUGGESTED)} ${this.visible(label, 'Other investigations')}`;
  }

  /** All causes of a section. */
  causes(label: string): string {
    return [SUPPORTED, CONSIDER, 'Other causes'].map((part) => this.visible(label, part)).join(' ');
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

  /** Candidate names in a group, or below a heading of the other causes, up to the next heading. */
  below(label: string, heading: string): string[] {
    if (heading === SUPPORTED || heading === CONSIDER) {
      return [...this.group(label, heading).querySelectorAll('.candidate > h5')]
        .map((item) => item.textContent ?? '')
        .sort();
    }
    const names: string[] = [];
    let inside = false;
    const part = this.part(label, 'Other causes');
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

/** What the interface says itself, without citations. */
function words(element: Element): string {
  const copy = element.cloneNode(true) as Element;
  copy.querySelectorAll('.citation').forEach((item) => item.remove());
  return concise(copy);
}

function escaped(value: string): string {
  return value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

/** The relationships that count in a group, also inside a group that is a member. */
function members(response: AssessmentResponse, groupId: string, subject: string): string[] {
  const group = response.logicalGroups.find(
    (item) => item.groupId === groupId && item.subject === subject,
  )!;
  return (
    group.members
      // A group that counts features says which ones count. The outcome alone does not (DR-040).
      .filter((member) =>
        group.operator === 'AT_LEAST'
          ? member.countsAs === 'PRESENT'
          : member.outcome === 'SATISFIED',
      )
      .flatMap((member) =>
        member.refType === 'EDGE' ? [member.memberId] : members(response, member.memberId, subject),
      )
  );
}

/** The investigation cards of a section below the label of their status. */
function groups(page: Rendered, label: string): Record<string, HTMLElement[]> {
  const found: Record<string, HTMLElement[]> = {};
  const suggested = page.group(label, SUGGESTED).querySelectorAll('app-investigation-card');
  if (suggested.length) found['Outstanding'] = [...suggested] as HTMLElement[];
  let status = '';
  const part = page.part(label, 'Other investigations');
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
  NOT_AN_INSTRUCTION_TO_ORDER: M31_DECISION,
  RESULT_INTERPRETATION_NOT_APPROVED: M16_RESULT,
};

const PARTS = [
  'Other causes',
  'Findings the application concluded from the records',
  'Questions still open',
  'Missing or uncertain information',
  'Other investigations',
  'Basic work-up without a record',
  'Where guidelines differ',
  'Other recorded information',
];
const WHOLE = ['Investigation options for the open questions', 'Limitations'];
const [FEMALE, MALE_PARTNER, COUPLE] = ['Female partner', 'Male partner', 'Couple'];
const SECTIONS = [FEMALE, MALE_PARTNER, COUPLE];
const SUPPORTED = 'Supported causes';
const CONSIDER = 'Causes to consider';
const CLASSIFY = 'Entries to classify';
const SUGGESTED = 'Suggested investigations';
const GROUP_HEADINGS = [SUPPORTED, CONSIDER, CLASSIFY, SUGGESTED];
const CLARIFY = 'Possible causes that need clarification';
const STRUCTURAL = 'This version cannot evaluate these';
const VIGNETTES = [1, 2, 3, 4, 5, 6, 7].map((number) => `vignette-${number}`);
const PCOS = 'Polycystic ovary syndrome (PCOS)';
const FHA = 'Functional hypothalamic amenorrhea (FHA)';
const POI = 'Premature ovarian insufficiency (POI)';
const MALE = 'Male-factor infertility';
const TUBAL = 'Tubal factor infertility';
const DOR = 'Diminished ovarian reserve';
const UI = 'Unexplained infertility';
const THYROID = 'Thyroid dysfunction';

describe('results', () => {
  it.each(Object.keys(SCENARIOS))(
    'shows the parts in the approved order, each only with content (RS-1, FAR-102): %s',
    (name) => {
      const page = render(name);
      expect([...page.root.querySelectorAll('h2')].map(text)).toEqual([
        ...SECTIONS,
        'Whole assessment',
      ]);
      const headings = (label: string) =>
        [...page.section(label).querySelectorAll('h3')].map((item) =>
          text(item.querySelector('.group-title') ?? item),
        );
      for (const label of SECTIONS) {
        // The four groups stand first and always, also without content (CFC-060).
        expect(headings(label)).toEqual([
          ...GROUP_HEADINGS,
          ...PARTS.filter((part) => headings(label).includes(part)),
        ]);
      }
      const options = RESPONSES[name].coverage.alternatives.length > 0;
      expect(headings('Whole assessment')).toEqual(options ? WHOLE : ['Limitations']);
      for (const part of page.root.querySelectorAll('app-result-part')) {
        expect(
          part.querySelector('.record, app-candidate-card, app-investigation-card, .panel li, p'),
        ).not.toBeNull();
      }
      // No sentence only says that something is absent. M31 and M35 are approved and say it for a
      // suggestion and for the overview of the work-up.
      const visible = concise(page.root)
        .replaceAll(REASONS.NO_RECORD, '')
        .replaceAll(/No record: [^.]+\. This is an overview/g, '');
      expect(visible).not.toMatch(
        /No records?\b|has no entries|No finding was concluded|identified no open question|No candidate is|: none/,
      );
      // Every sub-heading is followed by an entry.
      for (const heading of page.root.querySelectorAll('section.panel h4, .context-heading')) {
        expect(heading.nextElementSibling?.matches('h3, h4')).toBe(false);
      }
    },
  );

  it('shows the statements, the age and the overview for a case with only the age (Section 30)', () => {
    const page = render('empty');
    const heading = 'Basic work-up without a record';
    const workup = 'Ovulation assessment, Tubal patency assessment, Pelvic ultrasound';
    const empty = GROUP_HEADINGS.map((group) => `${group} 0`).join(' ');
    expect(text(page.section(FEMALE))).toBe(
      [
        `${FEMALE} ${NO_SUPPORT(FEMALE)}`,
        empty,
        `${heading} 3 ${workup}`,
        WORKUP_OVERVIEW,
        M35(workup),
        'Other recorded information 1 Age',
        `Age: 30; origin: Reported by the patient ${AGE_USE}`,
      ].join(' '),
    );
    expect(text(page.section(MALE_PARTNER))).toBe(
      `${MALE_PARTNER} ${NOTHING_RECORDED(MALE_PARTNER)} ${empty} ${heading} 1 Semen analysis ${WORKUP_OVERVIEW} ${M35('Semen analysis')}`,
    );
    expect(text(page.section(COUPLE))).toBe(`${COUPLE} ${NO_SUPPORT('couple')} ${empty}`);
  });

  it('shows the candidates of Sections 39.1 and 44.4 under their subject (RS-1, RS-6, RS-33)', () => {
    const supported = [
      ...[[PCOS], [FHA], ['Hyperprolactinemia'], [DOR], [TUBAL]],
      ...[['Uterine factor infertility'], ['Endometriosis']],
    ];
    const structural = [
      ...[[FHA, POI], [POI], [FHA, POI]],
      ...[[POI], [POI], [POI, TUBAL], [POI, TUBAL]],
    ];
    VIGNETTES.forEach((name, index) => {
      const page = render(name);
      expect(page.below(FEMALE, SUPPORTED)).toEqual(supported[index]);
      // Every entry has its answer, so no cause waits for one (case files amendment, Section 5).
      expect(page.below(FEMALE, 'Possible causes that need clarification')).toEqual([]);
      expect(page.below(FEMALE, STRUCTURAL)).toEqual(structural[index]);
      expect(page.below(MALE_PARTNER, SUPPORTED)).toEqual([]);
      expect(page.below(MALE_PARTNER, STRUCTURAL)).toEqual([MALE]);
      expect(page.below(COUPLE, SUPPORTED)).toEqual([]);
      expect(page.below(COUPLE, 'Listed for context, unresolved')).toEqual([UI]);
      expect(page.candidates(MALE)).toHaveLength(1);
    });
    expect(render('vignette-2').below(FEMALE, 'Evaluated, but not supported')).toEqual([
      'Hyperprolactinemia',
      'Thyroid dysfunction',
    ]);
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
        expect(Object.values(groups(page, label)).flat()).toHaveLength(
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
          ...page.section(label).querySelectorAll('app-candidate-card > .candidate > h5'),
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
    // One of three features does not support PCOS (Section 44.4).
    expect(page.below(FEMALE, SUPPORTED)).toEqual([FHA]);
    expect(page.below(FEMALE, CONSIDER)).toEqual([PCOS]);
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
    const investigations = (label: string) => page.investigations(label);
    expect(investigations(MALE_PARTNER)).toContain('Semen analysis Concerns: Male partner');
    // The prolactin result of one partner does not answer the question of the other.
    expect(Object.keys(groups(page, MALE_PARTNER))).toEqual(['Outstanding']);
    expect(investigations(MALE_PARTNER)).not.toContain('Prolactin');
    const measurement = groups(page, FEMALE)['Outstanding'].find(
      (card) => cardName(card) === 'Prolactin measurement',
    )!;
    expect(text(measurement)).toContain(REASONS.NOT_PERFORMED);
    expect(text(measurement)).not.toContain('Prolactin result');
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
      expect(concise(usage)).toContain(I1);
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
      // Each vignette supports a cause, so M4 would be wrong.
      expect(concise(page.root)).not.toContain(M4);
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
      // Nothing else is supported here.
      response.candidates = response.candidates.filter(
        ({ node }) => node.name !== 'Uterine factor infertility',
      );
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
      // Free T4 is a hormone in a quoted source, not a label.
      expect(text(root).replaceAll('free T4', '')).not.toMatch(
        /\bT\d+\b|PARTNER_|COUPLE|Partner [12AB]\b|Not specified|Person not established/,
      );
    }
    expect(text(render('vignette-7').candidate('Endometriosis'))).toMatch(/E052[^]*SRC-008/);
  });

  it('uses no score, likelihood or ordering language outside quoted graph text (RS-3, RS-18, RS-20)', () => {
    for (const name of Object.keys(SCENARIOS)) {
      const copy = render(name).root.cloneNode(true) as Element;
      copy
        .querySelectorAll('.graph-text, .citation, app-evidence-list, .guideline-note')
        .forEach((item) => item.remove());
      // The guideline notes are approved texts that quote what a guideline recommends.
      // M19 is approved wording and says that the cause is not indicated to be suspected.
      const own = text(copy).replaceAll(M19('POI'), '');
      expect(own).not.toMatch(
        /probab|likel|score|rank|%|recommend|urgent|necessary|\bbest\b|suspected|ruled out|repeat the investigation/i,
      );
    }
  });

  it('marks every part of a stale result and keeps the provisional statement (RS-5)', () => {
    const page = render('vignette-1', { stale: true });
    const parts = [...page.root.querySelectorAll('app-result-part, app-result-group, .statement')];
    expect(parts.length).toBeGreaterThan(8);
    for (const part of parts) expect(text(part)).toContain(STALE);
    expect(concise(page.root)).toContain(PROVISIONAL);
    expect(text(render('vignette-1').root)).not.toContain(STALE);
  });

  it('explains a contextual candidate without interpreting the result (RS-8)', () => {
    const card = render('vignette-1').candidate(MALE);
    expect(concise(card)).toContain(M6);
    expect(concise(card)).toContain('Semen analysis: Within the WHO reference');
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
      render('vignette-1').part(FEMALE, 'Findings the application concluded from the records'),
    );
    expect(part).toContain(
      'Ovulatory dysfunction – concluded by the application for Female partner.',
    );
    expect(part).toContain('Menstrual pattern: Oligomenorrhea, cycles of 35 to 60 days');
  });

  it('shows conflicting records together with the returned reason (RS-15)', () => {
    const part = render('pain-conflicting').visible(FEMALE, 'Questions still open');
    expect(part.split(M30)).toHaveLength(2);
    expect(part).toContain(LIMITATIONS['DIFFERING_RECORDS_INDETERMINATE']);
    expect(part).toContain('Painful periods (dysmenorrhea): Yes');
    expect(part).toContain('Painful periods (dysmenorrhea): No');
  });

  it('shows an unclassified menstrual pattern as undetermined, without inventing a reason (RS-16)', () => {
    const part = render('vignette-1-unclassified').part(FEMALE, 'Questions still open');
    const relationship = [...part.querySelectorAll('.relationship')].find((item) =>
      text(item).includes('E001'),
    )!;
    expect(text(relationship)).toContain(OUTCOMES.INDETERMINATE);
    expect(text(relationship)).toContain('Menstrual pattern: not classified yet');
    const question = [...part.querySelectorAll('.question')].find((item) =>
      text(item).startsWith('Ovulatory dysfunction'),
    )!;
    expect(concise(question)).toMatch(
      /could not be determined[^]*Menstrual pattern: not classified yet/,
    );
    expect(concise(question).split(M28)).toHaveLength(2);
    expect(concise(question)).not.toContain(M30);
    expect(new Set([...Object.values(OUTCOMES), 'Not reached']).size).toBe(6);
  });

  it('calls only an Outstanding investigation a suggestion (RS-18, RS-19)', () => {
    const page = render('vignette-7-ultrasound-applicable');
    const applicable = page.group(FEMALE, SUGGESTED);
    expect(applicable.querySelectorAll('app-investigation-card')).toHaveLength(1);
    expect(concise(applicable).split(M31_DECISION)).toHaveLength(2);
    const [card] = groups(page, FEMALE)['Outstanding'];
    expect(concise(card)).toContain('Pelvic ultrasound Concerns: Female partner');
    expect(concise(card)).toContain(`Endometriosis ${REASONS.NOT_PERFORMED}`);
    // The title says it, and nothing repeats it (CFC-014).
    expect(concise(card)).toContain('Pelvic ultrasound: not performed');
    expect(concise(card)).not.toMatch(/Applicable|Unanswered|Performed Not performed/);
    expect(text(card)).toContain('E043');
    expect(card.querySelector('app-evidence-list')).not.toBeNull();
    expect(concise(page.root)).not.toContain(M1);
    // Citations are quoted, and other quoted sources are only in the detail.
    expect(words(card)).not.toMatch(/recommend|necessary|urgent|first|next|best|\bdue\b/i);

    // Unknown applicability does not hide the suggestion, and it is said (RS-19).
    const unknown = render('vignette-7-ultrasound-unknown');
    const [question] = groups(unknown, FEMALE)['Outstanding'];
    expect(concise(question)).toContain(
      `Endometriosis ${REASONS.NOT_PERFORMED} ${REASONS.APPLICABILITY_UNKNOWN}`,
    );
    expect(concise(question)).not.toContain(LIMITATIONS['APPLICABILITY_UNKNOWN']);
    // With Not applicable it disappears.
    const not = groups(render('vignette-7-ultrasound-not-applicable'), FEMALE);
    expect(Object.keys(not)).toEqual(['Not applicable']);
  });

  it.each([
    ['vignette-7', FEMALE, 'Pelvic ultrasound', REASONS.NO_RECORD],
    [
      'vignette-7-ultrasound-performance-unknown',
      FEMALE,
      'Pelvic ultrasound',
      REASONS.PERFORMANCE_UNKNOWN,
    ],
    [
      'vignette-7-ultrasound-performance-unanswered',
      FEMALE,
      'Pelvic ultrasound',
      REASONS.PERFORMANCE_NOT_RECORDED,
    ],
    ['vignette-7-ultrasound-applicable', FEMALE, 'Pelvic ultrasound', REASONS.NOT_PERFORMED],
    [
      'vignette-4',
      MALE_PARTNER,
      'Semen analysis',
      `${REASONS.NOT_PERFORMED} ${REASONS.APPLICABILITY_NOT_RECORDED}`,
    ],
    [
      'irregular-fsh-only',
      FEMALE,
      'FSH and LH measurement',
      `${REASONS.NO_RECORD} Recorded: FSH result. Not recorded: LH result.`,
    ],
  ])(
    'gives each reason of a suggestion its own text (NSR-002): %s',
    (name, label, test, reason) => {
      const page = render(name);
      const card = groups(page, label)['Outstanding'].find((item) => cardName(item) === test)!;
      const [line] = [...card.querySelectorAll('li')].map(text);
      // The reason is complete: nothing is added to what was returned.
      expect(line.replace(` ${M10}`, '')).toMatch(
        new RegExp(`^[^.]+? ${escaped(reason)}( Relevant because .*)?$`),
      );
      expect(page.visible(label, 'Questions still open')).toContain(`${test}: ${reason} Go to the`);
    },
  );

  it('keeps the texts of all reasons and statuses apart', () => {
    const texts = [...Object.values(REASONS), M13, M14('x'), M16, M17, M32('x'), M35('x'), M2];
    expect(new Set(texts).size).toBe(texts.length);
  });

  it('says why a suggestion is relevant, and names its sources with the page (NSR-002)', () => {
    const card = (name: string, test: string, label = FEMALE) =>
      concise(groups(render(name), label)['Outstanding'].find((item) => cardName(item) === test)!);
    expect(card('vignette-7', 'Pelvic ultrasound')).toContain(
      'Relevant because this assessment connects dysmenorrhea and deep dyspareunia with the possible cause endometriosis.',
    );
    expect(card('vignette-7', 'Pelvic ultrasound')).toContain(
      'ESHRE guideline: Endometriosis, 2022, PDF p. 29, printed p. 29; Recommendations 5–7',
    );
    expect(card('vignette-3', 'Thyroid function assessment')).toContain(
      'Relevant because thyroid dysfunction may contribute to hyperprolactinemia. In this assessment, the basis for hyperprolactinemia is galactorrhea and prolactin.',
    );
    expect(card('irregular-fsh-only', 'Ovulation assessment')).toContain(
      'Relevant because the recorded information meets the condition for this investigation: Menstrual pattern (Irregular).',
    );
    expect(card('both-partners', 'Androgen assessment')).toContain(
      'Relevant because this assessment connects ovulatory dysfunction with the possible cause PCOS.',
    );
    // Nothing points to the partner, so no finding is named (M10).
    expect(card('vignette-4', 'Semen analysis', MALE_PARTNER)).toContain(M10);
    expect(card('vignette-4', 'Semen analysis', MALE_PARTNER)).not.toContain('Relevant because');

    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      for (const label of SECTIONS) {
        for (const item of groups(page, label)['Outstanding'] ?? []) {
          const sources = [...item.querySelectorAll('.sources .citation')].map(text);
          expect(sources.length).toBeGreaterThan(0);
          for (const source of sources) expect(source).toMatch(/, \d{4}, .*PDF p\. \d/);
          expect(concise(item)).toMatch(/Relevant because|No recorded finding points to it\./);
        }
      }
    }
  });

  describe('prolactin measurement after recorded galactorrhea', () => {
    const TEST = 'Prolactin measurement';
    const status = (name: string) =>
      Object.entries(groups(render(name), FEMALE))
        .filter(([, cards]) => cards.some((card) => cardName(card) === TEST))
        .map(([label, cards]) => [label, concise(cards.find((card) => cardName(card) === TEST)!)]);

    it.each([
      ['galactorrhea', 'Outstanding', REASONS.NO_RECORD],
      [
        'galactorrhea-measurement-unknown',
        'Outstanding',
        `${REASONS.PERFORMANCE_UNKNOWN} ${REASONS.APPLICABILITY_UNKNOWN}`,
      ],
      ['galactorrhea-measurement-not-performed', 'Outstanding', REASONS.NOT_PERFORMED],
      ['galactorrhea-measurement-performed', 'Performed', M16_NO_RESULT],
      ['galactorrhea-measurement-not-applicable', 'Not applicable', M17],
      ['galactorrhea-measurement-contradictory', 'Record unclear', M13],
    ])('%s: %s', (name, label, reason) => {
      const [[shown, card], ...others] = status(name);
      expect(others).toEqual([]);
      expect(shown).toBe(label);
      expect(card).toContain(reason);
      if (label === 'Outstanding') {
        expect(card).toContain(
          'Relevant because this assessment connects galactorrhea with the possible cause hyperprolactinemia.',
        );
        expect(card).toContain(
          'Fertility evaluation of infertile women: a committee opinion, 2026, PDF p. 4',
        );
      } else {
        expect(card).not.toContain('Relevant because');
      }
    });

    it('is not suggested once a prolactin result is recorded', () => {
      expect(status('galactorrhea-with-result')).toEqual([]);
      const page = render('galactorrhea-with-result');
      const question = [...page.root.querySelectorAll('.question')].find((item) =>
        text(item).startsWith('Hyperprolactinemia'),
      )!;
      expect(concise(question)).toContain(NOTHING_RELEVANT);
      expect(question.querySelector('button')).toBeNull();
    });
  });

  it('shows a withheld test with M32 and its source, apart from the suggestions', () => {
    const low = M32('FSH and estradiol are recorded as low');
    const source =
      'Source: Fertility evaluation of infertile women: a committee opinion, 2026, PDF p. 4, printed p. 1030';
    const page = render('vignette-2');
    const shown = groups(page, FEMALE);
    expect(Object.keys(shown)).toEqual(['Result recorded', 'Withheld']);
    expect(shown['Withheld'].map(cardName)).toEqual(['Androgen assessment', 'Pelvic ultrasound']);
    for (const card of shown['Withheld']) {
      expect(concise(card)).toContain(`${low} ${source}`);
      expect(concise(card)).not.toMatch(/recorded as performed|not applicable|unnecessary/i);
      expect(card.querySelector('button')).toBeNull();
      // The returned reason and the identifier are technical content.
      expect(text(card)).toMatch(/The source asks for this evaluation when .*SRC-003/);
    }
    expect(concise(page.root)).toContain(M1);
    expect(page.visible(FEMALE, 'Questions still open')).toContain(
      'Androgen assessment: Withheld. See “Investigations”.',
    );

    // The same ultrasound can be suggested for another question at the same time.
    const both = groups(render('vignette-2-dysmenorrhea'), FEMALE);
    expect(both['Outstanding'].map(cardName)).toEqual(['Pelvic ultrasound']);
    expect(concise(both['Outstanding'][0])).toContain(`Endometriosis ${REASONS.NO_RECORD}`);
    expect(concise(both['Outstanding'][0])).not.toContain('Not suggested');
    expect(both['Withheld'].map(cardName)).toContain('Pelvic ultrasound');
  });

  it('never calls a range comparison low in the text of a withheld test (RS-46)', () => {
    const edit = (concepts: string[]) =>
      groups(
        render('vignette-2', {
          edit: (item) =>
            concepts.includes(item.concept) ? { ...item, classification: null } : item,
        }),
        FEMALE,
      )['Withheld'].map(concise)[0];
    expect(edit(['lab.fsh_result'])).toContain(
      M32('estradiol is recorded as low and FSH is below the entered reference range'),
    );
    expect(edit(['lab.fsh_result', 'lab.estradiol_result'])).toContain(
      M32('FSH and estradiol are below the entered reference range'),
    );
  });

  describe('several investigations that are not suggested (FAR-117)', () => {
    const closedParts = (page: Rendered) => [
      ...page.root.querySelectorAll<HTMLDetailsElement>('details.more'),
    ];

    it('start closed for each person with several, and never for a suggestion or a single one', () => {
      let closed = 0;
      for (const name of Object.keys(SCENARIOS)) {
        const page = render(name);
        for (const label of SECTIONS) {
          const shown = Object.entries(groups(page, label));
          const others = shown.filter(([status]) => status !== 'Outstanding');
          const several = others.flatMap(([, cards]) => cards).length > 1;
          for (const [status, cards] of shown) {
            for (const card of cards) {
              const part = card.querySelector<HTMLDetailsElement>('details.more');
              expect(part !== null, `${name}, ${cardName(card)}`).toBe(
                several && status !== 'Outstanding',
              );
              if (!part) continue;
              expect(part.open).toBe(false);
              closed++;
            }
          }
        }
      }
      expect(closed).toBeGreaterThan(0);
    });

    it('keep their status, question, reason and source visible while closed', () => {
      const shown = groups(render('vignette-2'), FEMALE);
      expect(Object.keys(shown)).toEqual(['Result recorded', 'Withheld']);
      for (const card of shown['Withheld']) {
        expect(concise(card)).toContain(
          'Not suggested while FSH and estradiol are recorded as low.',
        );
        expect(concise(card)).toContain('Source: ');
      }
      const withheld = shown['Withheld'].find((card) => cardName(card) === 'Pelvic ultrasound')!;
      expect(concise(withheld)).toContain('Polycystic ovarian morphology (PCOM)');
      expect(concise(withheld)).not.toContain(REASONS.NO_RECORD);
      for (const card of shown['Result recorded']) {
        expect(concise(card)).toContain('A related result is recorded: ');
      }
    });

    it('open and close one at a time, with everything inside', () => {
      const page = render('vignette-2');
      const [first, second] = closedParts(page);
      const summary = first.querySelector('summary')!;
      expect(text(summary)).toBe(MORE_ABOUT_INVESTIGATION);
      expect(summary.getAttribute('aria-label')).toMatch(
        /^More about this investigation: .+ \(Female partner\)$/,
      );
      summary.click();
      expect([first.open, second.open]).toEqual([true, false]);
      expect(text(first)).toContain(
        'Related results, recorded separately from this investigation:',
      );
      const reference = first.querySelector('details')!;
      expect(text(reference)).toMatch(/^Reference details .*\bE\d{3}\b.*SRC-\d+/);
      expect(reference.open).toBe(false);
      summary.click();
      expect(first.open).toBe(false);
    });

    it('keep the link to the questions, and their records visible elsewhere (FAR-100)', () => {
      const links: ResultLink[] = [];
      const page = render('two-performed', { followed: (link) => links.push(link) });
      const parts = closedParts(page);
      expect(parts).toHaveLength(2);
      for (const part of parts) {
        part.querySelector('summary')!.click();
        part.querySelector('button')!.click();
      }
      expect(links).toEqual(
        ['PROLACTIN_MEASUREMENT', 'THYROID_FUNCTION_ASSESSMENT'].map((investigation) => ({
          partner: 'PARTNER_ONE',
          investigation,
        })),
      );
      const other = page.visible(FEMALE, 'Other recorded information');
      expect(other).toContain('Prolactin measurement: ');
      expect(other).toContain('Thyroid function assessment: ');
      // Without a cause and a question that show it, a result does not stay in the closed part only.
      const alone = changed('vignette-2', (response) => {
        response.candidates = [];
        response.coverage.unresolvedTargets = [];
      });
      expect(closedParts(alone).length).toBeGreaterThan(1);
      expect(alone.visible(FEMALE, 'Other recorded information')).toContain('LH result: ');
    });
  });

  it('shows the work-up overview and the guideline notes apart from the suggestions (FAR-116, RS-49)', () => {
    const page = render('vignette-7');
    expect(page.visible(FEMALE, 'Basic work-up without a record')).toBe(
      `Basic work-up without a record 1 Pelvic ultrasound ${WORKUP_OVERVIEW} ${M35('Pelvic ultrasound')}`,
    );
    expect(render('vignette-6').parts('Basic work-up without a record')).toEqual([]);
    const NOTES: Record<string, string> = {
      G1: 'menstrual-regular',
      G2: 'vignette-2',
      G3: 'irregular-fsh-only',
      G4: 'vignette-1',
    };
    for (const [id, name] of Object.entries(NOTES)) {
      const part = render(name).part(FEMALE, 'Where guidelines differ');
      // The identifier of the source is technical content. Everything else is as approved.
      expect(concise(part)).toContain(GUIDELINE_NOTES[id].replaceAll(/SRC-\d{3} /g, ''));
      expect(text(part)).toContain(`${id} ${GUIDELINE_NOTES[id]}`);
      expect(part.querySelector('.group-content button, app-investigation-card')).toBeNull();
    }
    for (const name of Object.keys(SCENARIOS)) {
      const shown = render(name);
      const returned = RESPONSES[name];
      expect(shown.root.querySelectorAll('.guideline-note')).toHaveLength(
        returned.guidelineNotes.length,
      );
      for (const part of shown.parts('Basic work-up without a record')) {
        expect(text(part)).not.toMatch(/\bdue\b|missing|should|needed/i);
      }
    }
    const unknown = structuredClone(RESPONSES['menstrual-regular']);
    unknown.guidelineNotes[0].id = 'G9';
    const other = render('menstrual-regular', { response: unknown }).part(
      FEMALE,
      'Where guidelines differ',
    );
    expect(concise(other)).toContain('An additional guideline note was returned.');
    expect(concise(other)).not.toContain('G9');
    expect(text(other)).toContain('G9');
  });

  it('shows the suggestions and other statuses of Section 44.4 (RS-21)', () => {
    const outstanding = (name: string, label = FEMALE) =>
      (groups(render(name), label)['Outstanding'] ?? []).map(cardName);
    expect(VIGNETTES.map((name) => outstanding(name))).toEqual([
      [
        'Prolactin measurement',
        'Thyroid function assessment',
        '17-hydroxyprogesterone measurement',
        'FSH and LH measurement',
      ],
      [],
      ['Thyroid function assessment', 'Ovulation assessment', 'FSH and LH measurement'],
      [],
      ['Tubal patency assessment'],
      [],
      ['Pelvic ultrasound'],
    ]);
    expect(VIGNETTES.map((name) => outstanding(name, MALE_PARTNER))).toEqual([
      [],
      [],
      [],
      ['Semen analysis'],
      [],
      [],
      ['Semen analysis'],
    ]);
    expect(outstanding('vignette-1').sort()).toEqual([
      '17-hydroxyprogesterone measurement',
      'FSH and LH measurement',
      'Prolactin measurement',
      'Thyroid function assessment',
    ]);
    expect(groups(render('vignette-4'), FEMALE)['Result recorded'].map(cardName)).toEqual([
      'Ovarian reserve assessment',
    ]);
    for (const name of VIGNETTES) {
      const none = [FEMALE, MALE_PARTNER].every((label) => !outstanding(name, label).length);
      expect(concise(render(name).root).includes(M1)).toBe(none);
      expect(groups(render(name), COUPLE)).toEqual({});
    }
    expect(render('vignette-1').visible(FEMALE, 'Questions still open')).toContain(M2);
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
    // With an approved link, but none that is relevant here, M2 would be wrong.
    const open = [...render('vignette-1-unclassified').root.querySelectorAll('.question')].find(
      (item) => text(item).startsWith('Ovulatory dysfunction'),
    )!;
    expect(concise(open)).toContain(NOTHING_RELEVANT);
    expect(concise(open)).not.toContain(M2);
  });

  it('says that nothing is recorded, and keeps the way to the questions (FWF-076)', () => {
    const page = render('vignette-7');
    const [card] = groups(page, FEMALE)['Outstanding'];
    expect(concise(card)).toContain(REASONS.NO_RECORD);
    expect(card.querySelector('app-record-summary')).toBeNull();
    for (const name of Object.keys(SCENARIOS)) {
      const asked = RESPONSES[name].investigations.flatMap(({ targets }) =>
        targets.filter((target) => target.status === 'OUTSTANDING'),
      );
      const buttons = [...render(name).root.querySelectorAll('.question button')].map(text);
      expect(buttons).toEqual(asked.map(() => 'Go to the investigation questions'));
    }
  });

  it('names a related result without calling the investigation performed (RS-40)', () => {
    const [card] = groups(render('vignette-4'), FEMALE)['Result recorded'];
    const shown = concise(card);
    expect(shown).toContain(M14('AMH result (Low)'));
    expect(shown).toContain('Related results, recorded separately from this investigation:');
    expect(shown).toContain(REASONS.NO_RECORD);
    expect(shown).not.toMatch(/recorded as performed|outstanding|not performed/i);
    // Only the results of this question are named, and without an entry only the input.
    const gonadotropins = groups(render('vignette-2'), FEMALE)['Result recorded'].find(
      (item) => cardName(item) === 'FSH and LH measurement',
    )!;
    expect(concise(gonadotropins)).toContain(M14('LH result (Low); FSH result (Low)'));
  });

  it('leads from the open question and from its investigation, named for screen readers (FWF-076)', () => {
    const links: ResultLink[] = [];
    const page = render('vignette-7', { followed: (link) => links.push(link) });
    for (const [label, name] of [
      [FEMALE, 'Pelvic ultrasound'],
      [MALE_PARTNER, 'Semen analysis'],
    ]) {
      const found = [
        ...page
          .section(label)
          .querySelectorAll<HTMLButtonElement>(`button[aria-label^="${GO_TO_QUESTIONS}"]`),
      ];
      expect(found.map((button) => button.getAttribute('aria-label'))).toEqual([
        `${GO_TO_QUESTIONS}: ${name} (${label})`,
        `${GO_TO_QUESTIONS}: ${name} (${label})`,
      ]);
      expect(found.map(text)).toEqual([GO_TO_QUESTIONS, GO_TO_QUESTIONS]);
      expect(found.map((button) => button.closest('app-investigation-card') !== null)).toEqual([
        true,
        false,
      ]);
      found.forEach((button) => button.click());
    }
    // The link carries the partner and the investigation, and nothing about the form.
    const ultrasound = { partner: 'PARTNER_ONE', investigation: 'PELVIC_ULTRASOUND' };
    const semen = { partner: 'PARTNER_TWO', investigation: 'SEMEN_ANALYSIS' };
    expect(links).toEqual([ultrasound, ultrasound, semen, semen]);
    // Only a suggestion has the link, and a performed investigation whose result can be added.
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      for (const label of SECTIONS) {
        for (const [status, cards] of Object.entries(groups(page, label))) {
          for (const card of cards) {
            expect(card.querySelector('button') !== null).toBe(
              status === 'Outstanding' || text(card).includes(M16_NO_RESULT),
            );
          }
        }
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
    expect(text(marked[1])).toContain('Tubal patency assessment: not performed');
    expect(text(page.part(FEMALE, 'Missing or uncertain information'))).toContain(warning);
    // No question, status or suggestion appears for it.
    const without = render('vignette-6');
    expect(page.investigations(FEMALE)).toBe(without.investigations(FEMALE));
    expect(page.visible(FEMALE, 'Questions still open')).toBe(
      without.visible(FEMALE, 'Questions still open'),
    );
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
        item.concept === 'investigation.tubal_patency_assessment' && item.classification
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

  it('shows an unclear record with all its records, once (FAR-040)', () => {
    const [card] = groups(render('vignette-7-ultrasound-contradictory'), FEMALE)['Record unclear'];
    expect(concise(card)).toContain(M13);
    expect(card.querySelectorAll('app-record-summary')).toHaveLength(2);
    expect(concise(card)).toContain(LIMITATIONS['TIMING_NOT_RECORDED']);
    expect(card.querySelector('button')).toBeNull();
    // An unknown performance alone is a reason of a suggestion, and no contradiction.
    for (const [name, answer] of [
      [
        'vignette-7-ultrasound-performance-unknown',
        'Pelvic ultrasound: unknown whether it was performed',
      ],
      ['vignette-7-ultrasound-performance-unanswered', 'Performed Unanswered'],
    ]) {
      const [suggestion] = groups(render(name), FEMALE)['Outstanding'];
      expect(concise(suggestion)).toContain(answer);
      // The reason says it, so the limitation of the record does not repeat it.
      expect(concise(suggestion)).not.toContain(LIMITATIONS['PERFORMANCE_UNKNOWN']);
    }
  });

  it('shows a result with unanswered performance as Performed (RS-41)', () => {
    const [card] = groups(render('vignette-5-tubal-result'), FEMALE)['Performed'];
    expect(concise(card)).toContain(`Tubal factor infertility ${M16} ${M16_RESULT}`);
    expect(concise(card)).toContain('Tubal patency assessment: Open');
    expect(concise(card)).toContain('Applies Unanswered Performed Unanswered');
    expect(concise(card)).not.toContain('Report Unanswered');
    // The message already states this limitation.
    expect(concise(card)).not.toContain(LIMITATIONS['RESULT_INTERPRETATION_NOT_APPROVED']);
  });

  it('shows a performed investigation without a result as Performed (RS-43)', () => {
    const [ultrasound] = groups(render('vignette-7-ultrasound-performed'), FEMALE)['Performed'];
    expect(concise(ultrasound)).toContain(`Endometriosis ${M16} ${M16_NO_RESULT}`);
    expect(concise(ultrasound)).not.toContain(M16_RESULT);
    // The title says it, so nothing repeats it (CFC-014).
    expect(concise(ultrasound)).toContain('Pelvic ultrasound: performed');
    expect(concise(ultrasound)).not.toMatch(/Applicable|Performed Performed/);
    expect(concise(ultrasound)).toContain(LIMITATIONS['TIMING_NOT_RECORDED']);
    // A related result is shown, but never as a result of this investigation.
    const [reserve] = groups(render('vignette-4-reserve-performed'), FEMALE)['Performed'];
    expect(reserve.querySelector('.related')!.textContent).toContain(
      'AMH result: Low; description: Low for her age',
    );
    expect(concise(reserve)).not.toContain(M16_RESULT);
  });

  it('shows Not applicable, with a related result if there is one (M17)', () => {
    const card = (name: string) => groups(render(name), FEMALE)['Not applicable'][0];
    expect(concise(card('vignette-7-ultrasound-not-applicable'))).toContain(
      `Endometriosis ${M17} What is recorded about it:`,
    );
    expect(concise(card('vignette-4-reserve-not-applicable'))).toContain(
      `${M17} A related result is also recorded: AMH result (Low).`,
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
      reasons: ['NO_RECORD'],
      missingInputKeys: [],
      withheld: null,
      relevance: [],
    };
    ultrasound.targets.unshift(second);
    ultrasound.limitations.push({ code: 'NOT_AN_INSTRUCTION_TO_ORDER', relatedIds: [] });
    const page = render('vignette-7-ultrasound-performed', { response });
    const shown = groups(page, FEMALE);
    expect(Object.keys(shown)).toEqual(['Outstanding', 'Performed']);
    const [outstanding, performed] = [shown['Outstanding'][0], shown['Performed'][0]];
    expect(text(outstanding)).toContain(REASONS.NO_RECORD);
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
    second.reasons = [];
    ultrasound.limitations = [];
    const same = groups(render('vignette-7-ultrasound-performed', { response }), FEMALE);
    expect(same['Performed']).toHaveLength(1);
    expect(text(same['Performed'][0]).split(M16)).toHaveLength(3);
  });

  it('shows the returned status and never derives one (FAR-002, FAR-041)', () => {
    expect(STATUSES.map(([, label]) => label)).toEqual([
      'Outstanding',
      'Record unclear',
      'Performed',
      'Result recorded',
      'Withheld',
      'Not applicable',
    ]);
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
      for (const part of page.parts('Other investigations')) {
        // What the interface says, without graph text and without what the doctor entered.
        const copy = part.cloneNode(true) as HTMLElement;
        copy
          .querySelectorAll('.graph-text, app-evidence-list, .entered, .citation')
          .forEach((item) => {
            item.remove();
          });
        const said = text(copy);
        expect(said).not.toMatch(/repeat|again|retest|should be|recommended|necessary|urgent/i);
        // M14 and M16 are approved and deny it.
        const claims = said
          .replaceAll('This does not establish that this question was assessed.', '')
          .replaceAll(/It does not show that [^.]* this question was assessed\./g, '');
        expect(claims).not.toMatch(/was assessed|addressed/i);
        // M32 says that a withheld test is not suggested.
        const own = said.replaceAll(/Not suggested while|recorded as low/g, '');
        expect(own).not.toMatch(/suggest/i);
      }
    }
    const parallel = concise(render('vignette-7-both-applicable').group(FEMALE, SUGGESTED));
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
                // A further record of a condition is behind the result too, such as FSH.
                [...item.originalInputIds, ...item.contributingInputIds].includes(input.id) &&
                !item.excludedInputIds.includes(input.id) &&
                item.outcome !== 'UNSUPPORTED',
            ),
        );
        const listed = [...page.section(label).querySelectorAll('.usage')];
        const stated = listed.map(
          (item) =>
            [I1, I2, I3, AGE_USE, W4, W5, W6, W8].filter((line) => concise(item).includes(line))
              .length,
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
    expect(usage('vignette-1', 'Acne')).toContain(I1);
    expect(usage('vignette-1', 'Other information')).toContain(W8);
    // Graph 3.0.0 connects the uterine finding with a cause, so it is shown there and not here.
    expect(usage('vignette-6', 'Uterine structural findings')).toBeUndefined();
    expect(concise(render('vignette-6').candidate('Uterine factor infertility'))).toContain(
      '3 cm fibroid bulging into the uterine cavity',
    );
  });

  it('keeps the four states without a finding apart and shows M8 once (RS-24)', () => {
    const { root } = render('states-without-finding');
    const part = new Rendered(root).parts('Missing or uncertain information').map(text).join(' ');
    for (const label of ['Unknown', 'Nothing recorded', 'Not assessed', 'Not applicable'])
      expect(part).toContain(`: ${label} `);
    expect(text(root).split(M8)).toHaveLength(2);
  });

  it('shows a value with its range and marks nothing (RS-25)', () => {
    const part = concise(render('prolactin-with-range').candidate('Hyperprolactinemia'));
    expect(part).toContain('Prolactin result: 5.20 ng/mL, Raised');
    expect(part).toContain('lower limit 1.0; upper limit 4.0; unit ng/mL');
    const own = part.replaceAll(/“[^”]*”/g, '');
    // The returned position is the only statement about the range (RS-46).
    expect(own).toContain('comparison with this range: Above reference range');
    expect(own.replace('Above reference range', '')).not.toMatch(
      /outside|above|below|abnormal|high\b/i,
    );
    // Only a laboratory number says what is missing. An age needs neither (FAR-111).
    // The missing range is the returned reason why there is no comparison, so it stands once.
    const note = 'No unit was entered.';
    for (const name of Object.keys(SCENARIOS)) {
      const expected = RESPONSES[name].validationIssues.some(
        ({ inputId, code }) =>
          code === 'NUMERIC_UNIT_NOT_SUPPLIED' &&
          SCENARIOS[name].some(({ id, concept }) => id === inputId && concept.startsWith('lab.')),
      );
      expect(concise(render(name).root).includes(note), name).toBe(expected);
    }
    const without = concise(render('number-without-unit').root);
    expect(without).toContain(note);
    expect(without).toContain(NOT_COMPARED['NO_RANGE']);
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
            const age =
              input.concept === 'person.age' && input.attribution.subject === 'PARTNER_ONE';
            const texts =
              input.concept === 'couple.trying_duration'
                ? [W3, W4]
                : [age ? AGE_USE : input.concept === 'lab.progesterone_result' ? I3 : I1];
            expect(
              texts.some((item) => all.includes(item)),
              `${name} ${input.concept}`,
            ).toBe(true);
          }
          continue;
        }
        const shown =
          code === 'INPUT_OUT_OF_CONTRACT' ? W8 : (STATED_BY_STATUS[code] ?? limitationText(code));
        // The reason of a suggestion says it in place of the limitation.
        const reasons: Record<string, string[]> = {
          APPLICABILITY_UNKNOWN: [REASONS.APPLICABILITY_UNKNOWN],
          PERFORMANCE_UNKNOWN: [REASONS.PERFORMANCE_UNKNOWN, REASONS.PERFORMANCE_NOT_RECORDED],
        };
        const said = [shown, ...(reasons[code] ?? [])].some((item) => all.includes(item));
        expect(said, `${name} ${code}: ${shown}`).toBe(true);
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
      const [suggested] = groups(page, MALE_PARTNER)['Outstanding'];
      expect(concise(suggested)).toContain(
        `${MALE} ${M10} ${REASONS.NOT_PERFORMED} ${REASONS.APPLICABILITY_NOT_RECORDED}`,
      );
    }
    const suggestion = render('vignette-4-semen-applicable').group(MALE_PARTNER, SUGGESTED);
    expect(suggestion.querySelectorAll('app-investigation-card')).toHaveLength(1);
    expect(concise(suggestion)).toContain(`${M10} ${REASONS.NOT_PERFORMED} Sources`);
    expect(concise(suggestion)).toContain('Semen analysis Concerns: Male partner');
    expect(concise(suggestion)).toContain(M10);
  });

  it('shows PCOS with one of three features below the supported FHA (Section 44.4)', () => {
    const page = render('vignette-2');
    expect(page.below(FEMALE, SUPPORTED)).toEqual([FHA]);
    expect(page.below(FEMALE, CONSIDER)).toEqual([PCOS]);
    expect(page.below(FEMALE, CLARIFY)).not.toContain(PCOS);
  });

  const POI_TEXT =
    'POI is connected to findings in this case but cannot be evaluated by this version. This does not indicate that POI is present or suspected, and it has not been excluded.';
  const NOTICE =
    'This version evaluates only some possible causes. Female partner: it can find support for polycystic ovary syndrome (PCOS), functional hypothalamic amenorrhea (FHA), hyperprolactinemia, diminished ovarian reserve, endometriosis, tubal factor infertility and uterine factor infertility. A TSH result can only raise consideration of thyroid dysfunction. Male partner: it can find support only for hyperprolactinemia and male-factor infertility. Known to the application, but not evaluated: drug-induced hyperprolactinemia, renal failure, prolactinoma, congenital adrenal hyperplasia and premature ovarian insufficiency (POI). A cause that is not shown, or has no support, has not been excluded. Some causes are not covered at all.';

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

  it('stores the responses to the prepared requests of the vignettes', () => {
    VIGNETTE_REQUESTS.forEach(({ partnerOne, partnerTwo, couple }, index) => {
      const sent = [partnerOne, partnerTwo, couple].flatMap(({ inputs }) => inputs);
      const returned = RESPONSES[`vignette-${index + 1}`].inputs.map(({ input }) => input);
      expect(returned.map(({ id }) => id).sort()).toEqual(sent.map(({ id }) => id).sort());
      for (const input of sent) {
        expect(returned.find(({ id }) => id === input.id)).toMatchObject(input);
      }
    });
  });

  it('shows the PCOS card of vignette 1 (Explainability Section 3.9, RS-44)', () => {
    expect(sixParts(render('vignette-1').candidate(PCOS))).toBe(
      [
        PCOS,
        M18A,
        CRITERION.heading,
        'Three of three features; two are required. Other causes are not excluded.',
        M38('29'),
        'Present',
        FEATURE_GROUPS['LG001'],
        'Ovulatory dysfunction',
        'Polycystic ovarian morphology (PCOM)',
        M18B,
        'Based on',
        'Excess hair growth (hirsutism): Yes',
        '“Adult pathway; hirsutism is predictive, while acne in isolation is a weak predictor and must not be substituted for the criterion.”',
        'Testosterone result: Raised (Total testosterone)',
        NOT_COMPARED['NOT_A_SINGLE_NUMBER'],
        '“Adult pathway; assess with source-recommended methods and assay-specific reference ranges.”',
        'Menstrual pattern: Oligomenorrhea, cycles of 35 to 60 days',
        '“One possible PCOS feature; it is not sufficient by itself.”',
        'Polycystic ovarian morphology: Present (Transvaginal ultrasound)',
        'Description: In both ovaries',
        '“PCOM is one criterion only; PCOM alone must not establish PCOS.”',
        'What the source says',
        '“Adult diagnosis requires two of clinical/biochemical hyperandrogenism, ovulatory dysfunction, and PCOM; other aetiologies require exclusion.”',
        'Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome, 2023, PDF p. 4, printed p. 1658; diagnostic framework',
        '“Clinical hyperandrogenism guidance identifies hirsutism as relevant and cautions that isolated acne is a weak predictor.”',
        'Recommendations from the 2023 International Evidence-based Guideline for the Assessment and Management of Polycystic Ovary Syndrome, 2023, PDF p. 6, printed p. 1660; Table 4, recommendations 1.3.1–1.3.3',
        POI_TEXT,
      ].join(' '),
    );
  });

  it('shows the FHA card of vignette 2 (Explainability Section 3.9, RS-44)', () => {
    const card = render('vignette-2').candidate(FHA);
    expect(sixParts(card)).toBe(
      [
        FHA,
        M18A,
        M18B,
        'Based on',
        'LH result: Low',
        NOT_COMPARED['NOT_A_SINGLE_NUMBER'],
        'Menstrual pattern: Amenorrhea Description: No period for 8 months',
        '“Low or low-normal LH is part of the characteristic profile described; interpret with the full evaluation, not alone.”',
        'Estradiol result: Low',
        NOT_COMPARED['NOT_A_SINGLE_NUMBER'],
        'FSH result: Low',
        NOT_COMPARED['NOT_A_SINGLE_NUMBER'],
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
              edgeId ? [edgeId] : members(response, logicalGroupId!, subject),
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
      [
        ...[PCOS, FHA, 'Hyperprolactinemia', DOR, 'Endometriosis', TUBAL, MALE],
        'Uterine factor infertility',
      ].sort(),
    );
  });

  it('follows graph order for support, not the order of the support list', () => {
    const page = changed('vignette-1', ({ candidates }) =>
      candidates.find((item) => item.node.name === PCOS)!.support.reverse(),
    );
    expect(sixParts(page.candidate(PCOS))).toBe(sixParts(render('vignette-1').candidate(PCOS)));
  });

  it('shows the classification in the title, and no note about it of its own (RS-38)', () => {
    const card = render('vignette-1').candidate(PCOS);
    const pattern = [...card.querySelectorAll('app-supporting-record')].find((item) =>
      text(item).startsWith('Menstrual pattern'),
    )!;
    expect(pattern.querySelector('.entered')).toBeNull();
    expect(text(pattern.querySelector('strong')!)).toBe(
      'Menstrual pattern: Oligomenorrhea, cycles of 35 to 60 days',
    );
    expect(pattern.querySelector('.classification-note')).toBeNull();
    expect(text(card)).not.toContain(CONDITIONAL_SUPPORT);
    expect(text(card)).not.toContain('origin of the classification');

    const loaded = render('vignette-1-unclassified').candidate(PCOS);
    // It supports nothing. The open feature of the criterion says why (FAR-113).
    const supporting = [...loaded.querySelectorAll('app-supporting-record')].map(text);
    expect(supporting.some((item) => item.startsWith('Menstrual pattern'))).toBe(false);
    expect(concise(loaded)).toContain(
      'Ovulatory dysfunction: Menstrual pattern (not classified yet, cycles of 35 to 60 days)',
    );
    expect(text(loaded)).not.toContain('POI');
  });

  it('shows the returned origin and note of any classification, for its own record only', () => {
    const page = changed('vignette-2', ({ inputs }) => {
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
    expect(lh).toContain(`LH result: Low Read from a letter. ${CONDITIONAL_SUPPORT}`);
    expect(lh).toContain('origin of the classification: Laboratory report (letter)');
    expect(pattern).toContain('origin of the classification: Observed by a clinician');
    expect(pattern).not.toContain(CONDITIONAL_SUPPORT);
  });

  it('refers back to an identical record only, never to another one of the same input', () => {
    const response = structuredClone(RESPONSES['vignette-2']);
    const same = 'The same Menstrual pattern record as above.';
    expect(text(render('vignette-2').candidate(FHA)).split(same)).toHaveLength(2);

    // A second menstrual record, with the same words, behind the estradiol relationship.
    const first = scenarioCase('vignette-2').records.find(
      (item) => item.concept === 'history.menstrual_pattern',
    )!;
    const support = response.candidates
      .find((item) => item.node.name === FHA)!
      .support.find((item) => item.edgeId === 'E013')!;
    const replaced = support.originalInputIds.filter((id) => id !== first.id);
    support.originalInputIds = [...replaced, 'r1'];
    const page = render('vignette-2', {
      response,
      edit: (item) => (item.id === 'r1' ? { ...first, id: 'r1' } : item),
    });
    const bases = [...page.candidate(FHA).querySelectorAll('.basis')].map(text);
    expect(bases).toHaveLength(2);
    for (const basis of bases) expect(basis).toContain('No period for 8 months');
    expect(bases.join(' ')).not.toContain(same);

    // With both records behind it, a reference would not say which one is meant.
    support.originalInputIds = [...replaced, first.id, 'r1'];
    const both = render('vignette-2', {
      response,
      edit: (item) => (item.id === 'r1' ? { ...first, id: 'r1' } : item),
    });
    const last = [...both.candidate(FHA).querySelectorAll('.basis')].map(text)[1];
    expect(last.split('No period for 8 months')).toHaveLength(3);
    expect(last).not.toContain(same);
  });

  it('shows a supporting record that is not classified as such (FCI-051)', () => {
    const page = render('vignette-2', {
      edit: (item) =>
        item.concept === 'lab.fsh_result' ? { ...item, classification: null } : item,
    });
    expect(concise(page.candidate(FHA))).toContain('FSH result: not classified yet');
  });

  it('names POI only with the complete text, and nowhere as a candidate or question (RS-38, FAR-093)', () => {
    for (const name of ['vignette-1', 'vignette-2', 'both-partners']) {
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
      expect(page.investigations(FEMALE)).not.toContain('POI');
      expect(concise(page.section(MALE_PARTNER))).not.toContain('POI');
    }
  });

  it('uses the complete name of a connected cause without an abbreviation (M19)', () => {
    const page = changed('vignette-1', ({ candidates }) => {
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
      const edge = graphEdges.find((item) => item.id === 'E060')!;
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
      expect(visible.split('This version evaluates only some possible causes.')).toHaveLength(3);
      // The complete text stands in the limitations, and the short form at the top (FAR-104).
      const [limitations] = page.parts('Limitations');
      expect(limitations.contains(page.root.querySelector('app-coverage-notice'))).toBe(true);
      expect(visible.split(M20.short)).toHaveLength(2);
      const first = page.root.querySelector('.overview')!;
      const supported = RESPONSES[name].candidates.some(({ support }) => support.length > 0);
      const statement = SCENARIOS[name].length ? M4 : NOTHING_RECORDED('couple');
      expect(text(first)).toBe(
        [
          ...(supported ? [] : [statement]),
          M20.short,
          M8,
          ...(concise(page.root).includes(M1) ? [M1] : []),
        ].join(' '),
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
        considerOnly: [],
        notEvaluated: [maleFactor, { id: 'D', name: 'Delta cause' }],
      }),
    ).toBe(
      `${first} Male partner: it can find support only for beta cause and alpha cause (AC). Female partner: it can find support only for gamma cause. Male-factor infertility is not evaluated, even when a semen analysis is recorded. Known to the application, but not evaluated: delta cause. ${last}`,
    );
    // Evaluated male-factor infertility is a cause like any other.
    expect(
      show({
        supportable: [female([]), { ...male([]), causes: [{ ...maleFactor, name: MALE }] }],
        considerOnly: [],
        notEvaluated: [],
      }),
    ).toBe(`${first} Male partner: it can find support only for male-factor infertility. ${last}`);
    // The identifier decides, not the displayed name.
    expect(
      show({ supportable: [], considerOnly: [], notEvaluated: [{ id: 'X', name: MALE }] }),
    ).toBe(
      `${first} Known to the application, but not evaluated: male-factor infertility. ${last}`,
    );
    expect(show({ supportable: [], considerOnly: [], notEvaluated: [maleFactor] })).toBe(
      `${first} Male-factor infertility is not evaluated, even when a semen analysis is recorded. ${last}`,
    );
    expect(show({ supportable: [], considerOnly: [], notEvaluated: [] })).toBe(`${first} ${last}`);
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
      for (const candidate of candidates) {
        const { node, support, reasoning } = candidate;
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
            const isCounted = !!candidate.criterion;
            // A supported criterion can have a feature that is not settled.
            if (!isCounted) expect(outcome).toBe('NOT_SATISFIED');
            if (candidate.notFitting.some((item) => item.edgeId === edgeId)) {
              expect(visible).toMatch(/\) is recorded\. It does not support this cause\./);
            } else {
              expect(visible).toContain(`${finding}: `);
              expect(visible).toMatch(
                outcome === 'NOT_SATISFIED'
                  ? /does not meet the condition for supporting/
                  : /It could not be determined whether the recorded information supports/,
              );
            }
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
      'Excess hair growth (hirsutism): Yes',
      'Testosterone result: Raised (Total testosterone)',
      'Menstrual pattern: Oligomenorrhea, cycles of 35 to 60 days',
      'Polycystic ovarian morphology: Present (Transvaginal ultrasound)',
    ]);
    expect(lines(render('prolactin-with-range'), 'Hyperprolactinemia')).toEqual([
      'Prolactin result: 5.20 ng/mL, Raised',
    ]);
    expect(lines(render('both-partners'), FHA)).toEqual([
      'LH result: Low',
      'Menstrual pattern: Amenorrhea',
    ]);
  });

  it('shows no technical term on a supported card or in the notice, outside "Reference details"', () => {
    const technical =
      /\b(graphs?|nodes?|edges?|relationships?|mapp(ed|ing)|E\d{3}|LG\d+|SRC-\d+)\b|→|Not established/i;
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      expect(text(page.root.querySelector('.overview')!)).not.toMatch(technical);
      expect(notice(page)).not.toMatch(technical);
      for (const card of page.root.querySelectorAll('.candidate')) {
        if (!card.querySelector('.basis')) continue;
        // Quoted text of the graph stays as it is.
        expect(said(card)).not.toMatch(technical);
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
      // Without the age of the female partner, no case is assessed (FWF-092).
      [
        'a case with only the age',
        'empty',
        [M4, unsupported(FEMALE_NAME), none(MALE_NAME), unsupported('couple')],
      ],
      [
        'the age and a record of the couple',
        'only-couple',
        [M4, unsupported(FEMALE_NAME), none(MALE_NAME), unsupported('couple')],
      ],
      [
        'a record of the female partner only',
        'pain-absent',
        [M4, unsupported(FEMALE_NAME), none(MALE_NAME), unsupported('couple')],
      ],
      [
        'the age and a record of the male partner',
        'only-male',
        [M4, unsupported(FEMALE_NAME), unsupported(MALE_NAME), unsupported('couple')],
      ],
      [
        'records of everyone, of which one supports a cause',
        'vignette-6',
        [null, null, unsupported(MALE_NAME), unsupported('couple')],
      ],
      [
        'records of everyone',
        'answers-finding',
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
        page.root.querySelector('.overview')!,
        ...SECTIONS.map((label) => page.section(label)),
      ].map((part) =>
        [...part.querySelectorAll('p')]
          // M24 on a card concerns one cause only.
          .filter((line) => !line.closest('.candidate'))
          .map(text)
          .filter((line) => /^(The recorded information does|No patient information)/.test(line)),
      );
      expect(statements).toEqual(expected.map((statement) => (statement ? [statement] : [])));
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
    const response = structuredClone(RESPONSES['results-normal']);
    const line = () => concise(render('results-normal', { response }).candidate(FHA_NAME));
    const FHA_NAME = 'Functional hypothalamic amenorrhea (FHA)';
    const end = 'the recorded information does not meet the condition for supporting FHA.';
    expect(line()).toContain(`LH: ${end}`);
    const edge = response.graphEdges.find(
      ({ source, target }) => source.name.endsWith('(LH)') && target.name === FHA_NAME,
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
        // An investigation that starts closed (FAR-117) holds its own “Reference details”.
        (item) => !item.matches('.more') && !item.parentElement!.closest('details:not(.more)'),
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
      expect(
        root.querySelectorAll('.candidate > details:not(.more), .candidate > .more > details'),
      ).toHaveLength(root.querySelectorAll('.candidate').length);
    }
  });

  it('keeps a finding visible that supports nothing, with its text (criterion 34)', () => {
    const normal = render('results-normal').visible(FEMALE, 'Other recorded information');
    expect(normal).toMatch(
      /Testosterone result: 1.1, Normal;[^]*does not meet the condition for supporting/,
    );
    const negative = render('all-negative').visible(FEMALE, 'Other recorded information');
    expect(negative).toMatch(/Acne: No[^]*Pregnancy test result: Negative/);
  });

  it('gives an unsettled condition without a returned question its own entry (FAR-105)', () => {
    const page = changed('vignette-1-unclassified', ({ coverage }) => {
      coverage.unresolvedTargets = coverage.unresolvedTargets.filter(
        ({ node }) => node.name !== 'Ovulatory dysfunction',
      );
    });
    const entries = [...page.part(FEMALE, 'Questions still open').querySelectorAll('.question')];
    expect(entries.map((item) => text(item.querySelector('strong')!))).toEqual([
      'Congenital adrenal hyperplasia',
      PCOS,
      'Ovulatory dysfunction',
    ]);
    expect(concise(entries[2])).toContain('It could not be determined whether');
    expect(concise(entries[2])).toContain(M28);
    // Without a returned question, nothing says whether an investigation can be named.
    expect(concise(entries[2])).not.toContain(M2);
    expect(concise(entries[2])).not.toContain(NOTHING_RELEVANT);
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
      'Time trying to conceive (Couple): 16 months',
    );
    expect(render('vignette-1').visible(COUPLE, 'Other causes')).toContain(
      'Semen analysis (Male partner): Within the WHO reference',
    );
  });

  it('leaves out the options without a combination, and nothing that needs attention (FAR-109)', () => {
    const secondary = [
      'GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY',
      'NO_COMPLETE_COVERAGE_COMBINATION',
    ];
    const page = changed('vignette-2', ({ coverage }) =>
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
    expect(text(line)).toMatch(/^Age: 29 years; /);
    expect(text(line)).toMatch(/lower limit 20; upper limit 30/);
    expect(text(line)).toContain('origin: Reported by the patient (letter of 3 May)');
    expect(text(line)).toContain('method, timing or context: at the first visit');
  });

  it('says what the age of the Female partner is used for, and not I1 (Sections 25.2 and 36)', () => {
    const ages = (page: Rendered, label: string) =>
      [...page.section(label).querySelectorAll('.usage')]
        .filter((item) => text(item).startsWith('Age:'))
        .map(concise);
    for (const name of Object.keys(SCENARIOS)) {
      const page = render(name);
      const shown = ages(page, FEMALE);
      expect(shown.length).toBeGreaterThan(0);
      for (const item of shown) {
        expect(item).toContain(AGE_USE);
        expect(item).not.toContain(I1);
        // An age has no unit or reference range that could be missing (FAR-111).
        expect(item).not.toMatch(/No unit|No reference range|was not evaluated/);
      }
    }
    // No rule uses the age of the Male partner.
    expect(ages(render('answers-finding'), MALE_PARTNER)).toEqual([expect.stringContaining(I1)]);
  });

  it('keeps the notes of a laboratory number, and M9 only where nothing was evaluated', () => {
    const response = structuredClone(RESPONSES['number-without-unit']);
    const fsh = () =>
      [...render('number-without-unit', { response }).root.querySelectorAll('li, .usage')]
        .map(concise)
        .filter((item) => item.startsWith('FSH result'))
        .join(' ');
    expect(fsh()).toContain('No unit was entered.');
    expect(fsh()).toContain(NOT_COMPARED['NO_RANGE']);
    expect(fsh()).toContain(M9);
    response.inputs.find(({ input }) => input.concept === 'lab.fsh_result')!.rangeComparison = {
      position: 'ABOVE',
      reason: null,
      differsFromClassification: false,
      usedInEvaluation: true,
    };
    expect(fsh()).not.toContain(M9);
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
      ...[M1, M2, M28, M29, M30, M4, M5, M6, M23, M24, I1, I2, I3, W3, W4, W5, W6, W8],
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

  describe('cause results (TASK-067)', () => {
    const female = (page: Rendered, heading: string) => page.below(FEMALE, heading);
    const criterionOf = (page: Rendered) => {
      const found: Record<string, string[]> = {};
      for (const group of page.candidate(PCOS).querySelectorAll('.features > div')) {
        found[text(group.querySelector('dt')!)] = [...group.querySelectorAll('dd')].map(text);
      }
      return found;
    };
    const HAIR = FEATURE_GROUPS['LG001'];
    const OVULATORY = 'Ovulatory dysfunction';
    const OVARIES = 'Polycystic ovarian morphology (PCOM)';

    it('names every returned cause to consider so, and never as supported (FAR-113)', () => {
      let considered = 0;
      for (const name of Object.keys(SCENARIOS)) {
        const page = render(name);
        for (const { node, toConsider, support } of RESPONSES[name].candidates) {
          const places = SECTIONS.filter((label) =>
            page.below(label, CONSIDER).includes(node.name),
          );
          expect(places.length > 0, `${name}, ${node.name}`).toBe(toConsider);
          if (!toConsider) continue;
          considered++;
          expect(support).toEqual([]);
          const card = concise(page.candidate(node.name));
          expect(card).toContain(TO_CONSIDER.card);
          expect(card).not.toContain(M18B);
        }
      }
      expect(considered).toBeGreaterThan(0);
    });

    it('raises thyroid dysfunction only for consideration, below the supported cause (RS-50)', () => {
      const page = render('vignette-3-tsh-raised');
      expect(female(page, SUPPORTED)).toEqual(['Hyperprolactinemia']);
      expect(female(page, CONSIDER)).toEqual([THYROID]);
      const names = [...page.section(FEMALE).querySelectorAll('h5')].map(text);
      expect(names.indexOf(THYROID)).toBeGreaterThan(names.indexOf('Hyperprolactinemia'));
      const card = concise(page.candidate(THYROID));
      expect(card).toContain(TO_CONSIDER.only);
      expect(card).toContain('TSH result: Raised');
      expect(card).toContain('It does not confirm thyroid disease');
      expect(card).toContain('Functional Hypothalamic Amenorrhea: An Endocrine Society');
      for (const name of Object.keys(SCENARIOS)) {
        const page = render(name);
        for (const label of SECTIONS) expect(page.below(label, SUPPORTED)).not.toContain(THYROID);
        for (const item of page.candidates(THYROID)) {
          expect(concise(item)).not.toMatch(/\bsupport(ed|s|ing)\b|diagnosis of/i);
        }
      }
    });

    it('uses the criteria of the recorded age on both sides of 18 years (RS-51, M37, M38)', () => {
      // The same findings. Polycystic ovaries count from 18 years on only.
      const young = render('pcos-17-androgen-ovaries');
      expect(female(young, CONSIDER)).toEqual([PCOS]);
      expect(female(young, SUPPORTED)).toEqual([]);
      expect(criterionOf(young)).toEqual({
        [CRITERION.present]: [HAIR],
        [CRITERION.open]: [`${OVULATORY}: ${CRITERION.unsettled}`],
        [CRITERION.notCounted]: [`${OVARIES}: Polycystic ovarian morphology (Present)`],
      });
      expect(concise(young.candidate(PCOS))).toContain(M37('17', true));
      expect(concise(young.candidate(PCOS))).toContain('One of two features; two are required.');

      const adult = render('pcos-18-androgen-ovaries');
      expect(female(adult, SUPPORTED)).toEqual([PCOS]);
      expect(criterionOf(adult)).toEqual({
        [CRITERION.present]: [HAIR, OVARIES],
        [CRITERION.open]: [`${OVULATORY}: ${CRITERION.unsettled}`],
      });
      expect(concise(adult.candidate(PCOS))).toContain(M38('18'));
      expect(concise(adult.candidate(PCOS))).toContain('Two of three features; two are required.');
    });

    it('never bases PCOS on polycystic ovaries under 18 years', () => {
      const card = render('pcos-17-androgen-ovulatory').candidate(PCOS);
      const basis = [...card.querySelectorAll('.basis')].map(text).join(' ');
      expect(basis).toContain('Menstrual pattern');
      expect(basis).not.toContain('Polycystic');
      expect(concise(card)).toContain(M37('17', true));
      // Without such a record, nothing says that one is recorded.
      expect(M37('17', false)).not.toContain('Polycystic');
    });

    it('counts hirsutism and raised testosterone as one feature (LG001)', () => {
      const page = render('pcos-18-androgen-ovaries');
      expect(criterionOf(page)[CRITERION.present]).toHaveLength(2);
      const basis = [...page.candidate(PCOS).querySelectorAll('.basis')].map(text).join(' ');
      expect(basis).toContain('Excess hair growth (hirsutism)');
      expect(basis).toContain('Testosterone result');
    });

    it('keeps absent, unknown and missing features apart', () => {
      expect(criterionOf(render('pcos-not-met'))).toEqual({
        [CRITERION.present]: [`${OVULATORY}: Menstrual pattern (Amenorrhea)`],
        [CRITERION.absent]: [
          `${HAIR}: Excess hair growth (hirsutism), No; Testosterone result (Normal)`,
          `${OVARIES}: Polycystic ovarian morphology (Absent)`,
        ],
      });
      const notMet = concise(render('pcos-not-met').candidate(PCOS));
      expect(notMet).toContain(`${CRITERION.notMet} One of three features; two are required.`);
      expect(notMet).toContain(M24);
      const unknown = render('pcos-unknown-features');
      expect(criterionOf(unknown)[CRITERION.open]).toEqual([
        `${HAIR}: Excess hair growth (hirsutism), Unknown`,
        `${OVARIES}: Polycystic ovarian morphology (Unclear)`,
      ]);
      expect(criterionOf(unknown)[CRITERION.absent]).toBeUndefined();
      expect(concise(unknown.candidate(PCOS))).toContain(CRITERION.openNote);
    });

    it('shows PCOS at most to consider without an established age (RS-51, M36)', () => {
      const page = changed('pcos-18-androgen-ovaries', ({ candidates, logicalGroups }) => {
        const pcos = candidates.find(({ node }) => node.name === PCOS)!;
        Object.assign(pcos, {
          category: 'GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION',
          support: [],
          toConsider: true,
        });
        Object.assign(pcos.criterion!, {
          ageGroup: 'NOT_ESTABLISHED',
          requiredCount: null,
          ageInputIds: [],
        });
        logicalGroups.find(({ groupId }) => groupId === 'LG006')!.outcome = 'INDETERMINATE';
      });
      expect(female(page, CONSIDER)).toEqual([PCOS]);
      const card = concise(page.candidate(PCOS));
      expect(card).toContain(M36(FEMALE));
      expect(card).toContain('Two of three features. Other causes are not excluded.');
      expect(card).not.toMatch(/criteria for (adults|adolescents)/);
    });

    it('lists each missing classification without proposing a choice (FAR-114, MCR-001)', () => {
      const links: ResultLink[] = [];
      const page = render('unclassified-entries', { followed: (link) => links.push(link) });
      const part = page.part(FEMALE, CLASSIFY);
      expect(part.querySelector('.count')!.textContent).toBe('2');
      const [menstrual, tsh] = [...part.querySelectorAll<HTMLElement>('.classify')];
      expect(text(menstrual)).toContain('Classify Menstrual pattern: cycles of 35 to 60 days.');
      expect(text(menstrual)).toContain(M33.open(PCOS));
      expect(text(menstrual)).toContain(M33.open(FHA));
      expect(text(menstrual)).toContain('Finding concerned: ovulatory dysfunction.');
      expect(text(tsh)).toContain('Choices in the form: Low; Normal; Raised.');
      expect(part.querySelector('input, select')).toBeNull();
      const button = tsh.querySelector('button')!;
      expect(button.getAttribute('aria-label')).toBe(
        'Go to this record: TSH result (Female partner), 3.1 mIU/L',
      );
      button.click();
      const { id } = SCENARIOS['unclassified-entries'].find(
        ({ concept }) => concept === 'lab.tsh_result',
      )!;
      expect(links).toEqual([{ record: id }]);
    });

    it('never says that a supported or considered cause cannot be evaluated (criterion 10)', () => {
      let supported = 0;
      for (const name of Object.keys(SCENARIOS)) {
        const page = render(name);
        for (const { subject, causes } of RESPONSES[name].missingClassifications) {
          const label = subject === 'PARTNER_ONE' ? FEMALE : MALE_PARTNER;
          const shown = page.visible(label, CLASSIFY);
          for (const { name: cause } of causes) {
            const isSupported = page.below(label, SUPPORTED).includes(cause);
            const isConsidered = page.below(label, CONSIDER).includes(cause);
            expect(shown.includes(M33.open(cause)), `${name}, ${cause}`).toBe(
              !isSupported && !isConsidered,
            );
            if (isSupported) expect(shown).toContain(M33.supported(cause));
            if (isConsidered) expect(shown).toContain(M33.considered(cause));
            if (isSupported) supported++;
          }
        }
      }
      expect(supported).toBeGreaterThan(0);
    });

    it('does not say that a finding is evaluated by an entry that only concerns its test', () => {
      const shown = render('fsh-beside-estradiol').visible(FEMALE, CLASSIFY);
      expect(shown).toContain('Classify FSH result');
      expect(shown).toContain(
        `Findings concerned: biochemical hyperandrogenism and polycystic ovarian morphology (PCOM). ${M33.findingsOnly}`,
      );
      expect(shown).not.toContain('cannot be evaluated yet');
    });

    it('drops the entry after any choice (RS-47)', () => {
      expect(render('vignette-1-unclassified').visible(FEMALE, CLASSIFY)).toContain(
        'Menstrual pattern',
      );
      expect(render('vignette-1').visible(FEMALE, CLASSIFY)).not.toContain('Menstrual pattern');
      const tubal = 'Classify Tubal patency assessment';
      for (const name of ['vignette-7', 'vignette-7-tubal-unclear']) {
        expect(render(name).visible(FEMALE, CLASSIFY)).not.toContain(tubal);
      }
      // No vignette is left with an entry to classify (case files amendment, Section 5).
      for (const name of VIGNETTES) {
        const groups = render(name).parts(CLASSIFY);
        expect(groups.map(text)).toEqual(SECTIONS.map(() => `${CLASSIFY} 0`));
      }
    });

    it('keeps the risk history and shows M34 after a correction to Open (RS-48)', () => {
      const basis = (page: Rendered) =>
        [...page.candidate(TUBAL).querySelectorAll('.basis')].map(text).join(' ');
      const blocked = render('vignette-5-tubal-blocked');
      expect(basis(blocked)).toContain('Tubal patency assessment');
      expect(blocked.root.querySelector('.not-fitting')).toBeNull();
      const open = render('vignette-5-tubal-open');
      expect(female(open, SUPPORTED)).toEqual([TUBAL]);
      expect(basis(open)).not.toContain('Tubal patency assessment');
      expect(open.candidate(TUBAL).querySelectorAll('.basis').length).toBeGreaterThan(0);
      expect([...open.candidate(TUBAL).querySelectorAll('.not-fitting')].map(text)).toEqual([
        'Tubal patency assessment (Open) is recorded. It does not support this cause.',
      ]);
      expect(concise(open.candidate(TUBAL))).toContain(M34_NOTE);
    });

    it('names the comparison that was used, the one that differs, and its limits (FAR-112)', () => {
      const used = concise(render('range-used').candidate(THYROID));
      expect(used).toContain('comparison with this range: Above reference range');
      expect(used).toContain(RANGE_USED);
      expect(used).toContain(RANGE_LIMITS);
      const line = (name: string) => render(name).visible(FEMALE, 'Other recorded information');
      expect(line('range-differs')).toContain(RANGE_DIFFERS('Normal', 'ABOVE'));
      expect(line('range-differs')).not.toContain(RANGE_USED);
      const single = concise(render('range-one-limit').root);
      expect(single).toContain('Not above the entered upper limit');
      expect(single).toContain(RANGE_USED);
      // RS-46: only the classification uses these words, never the comparison.
      for (const name of ['range-used', 'range-one-limit']) {
        const own = render(name)
          .causes(FEMALE)
          .replaceAll(/“[^”]*”/g, '');
        expect(own).not.toMatch(/\b(Normal|Low|Raised)\b/);
      }
    });

    it('has a text for each comparison and reason, and none beside other values', () => {
      const shown = (comparison: Partial<RangeComparison>) =>
        concise(
          changed('range-used', ({ inputs }) => {
            const tsh = inputs.find(({ input }) => input.concept === 'lab.tsh_result')!;
            Object.assign(tsh.rangeComparison!, { usedInEvaluation: false, ...comparison });
          }).candidate(THYROID),
        );
      for (const [position, label] of Object.entries(POSITIONS)) {
        expect(shown({ position: position as RangeComparison['position'] })).toContain(label);
      }
      for (const [reason, label] of Object.entries(NOT_COMPARED)) {
        const visible = shown({ position: 'NOT_COMPARED', reason } as Partial<RangeComparison>);
        expect(visible).toContain(label);
        expect(visible).not.toContain(RANGE_LIMITS);
      }
      const notPositive = { position: 'NOT_COMPARED', reason: 'NOT_POSITIVE' };
      expect(shown(notPositive as Partial<RangeComparison>)).not.toContain('Not compared');
      for (const name of Object.keys(SCENARIOS)) {
        for (const line of render(name).root.querySelectorAll('.usage, app-supporting-record')) {
          if (!/Not compared|comparison with this range/.test(text(line))) continue;
          expect(text(line)).toMatch(
            /^(FSH|LH|Estradiol|TSH|Prolactin|AMH|Testosterone|Progesterone)[^:]* result/,
          );
        }
      }
    });

    it('shows FSH with the cause it helped to evaluate, and never as not evaluated', () => {
      for (const name of ['vignette-2']) {
        const page = render(name);
        expect(concise(page.candidate(FHA)), name).toContain('FSH result');
        expect(page.visible(FEMALE, 'Other recorded information')).not.toContain('FSH result');
      }
      // Not on the card, because only LH supports the cause. It is not classified either. Without
      // the other places that show it, the neutral text stands instead of “not evaluated” (W5).
      const page = changed('fsh-beside-estradiol', (response) => {
        response.candidates = response.candidates.filter(({ node }) => node.name !== POI);
        response.investigations = [];
        response.coverage.unresolvedTargets = [];
      });
      expect(female(page, SUPPORTED)).toEqual([FHA]);
      const fsh = [...page.root.querySelectorAll('.usage')]
        .map(concise)
        .find((item) => item.startsWith('FSH result'))!;
      expect(fsh).toContain(JOINT_USE('FHA'));
      expect(fsh).toContain(M9);
      expect(fsh).not.toContain(W5);
    });

    it('names the comparison that settled a feature, not only the missing classification', () => {
      expect(criterionOf(render('pcos-testosterone-within-range'))[CRITERION.absent]).toEqual([
        `${HAIR}: Excess hair growth (hirsutism), No; Testosterone result (1.0 nmol/L, within reference range)`,
      ]);
    });
  });
});
