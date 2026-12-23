import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { RESPONSES } from '../../testing/responses';
import { scenarioCase, SCENARIOS } from '../../testing/scenarios';
import type { AssessmentResponse, Evidence } from '../api/contract';
import { CaseState } from '../case/case-state';
import { Results } from './results';
import {
  LIMITATIONS,
  limitationText,
  M1,
  M10,
  M2,
  M3,
  M4,
  M5,
  M6,
  M8,
  M9,
  OUTCOMES,
  PROVISIONAL,
  STALE,
} from './wording';

interface Options {
  stale?: boolean;
  response?: AssessmentResponse;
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

function render(name: string, { stale = false, response }: Options = {}): Rendered {
  const submitted = scenarioCase(name);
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

const PARTS = [
  'Provisional candidates',
  'Findings derived by the application',
  'Unresolved information',
  'Missing or uncertain information',
  'Investigation suggestions',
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
        expect(count('Investigation suggestions', 'app-suggestion-card', label)).toBe(
          of(response.investigations),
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
    const suggestions = (label: string) => concise(page.part(label, 'Investigation suggestions'));
    expect(suggestions(MALE_PARTNER)).toContain('Semen analysis Concerns: Male partner');
    expect(suggestions(FEMALE)).toContain(M1);
    expect(suggestions(COUPLE)).toContain(M1);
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
      expect(text(copy)).not.toMatch(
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

  it('separates applicable suggestions from those requiring clarification (RS-18, RS-19)', () => {
    const applicable = render('vignette-7-ultrasound-applicable').part(
      FEMALE,
      'Investigation suggestions',
    );
    expect(applicable.querySelectorAll('app-suggestion-card')).toHaveLength(1);
    expect(concise(applicable)).toContain(
      'Applicable and not performed Pelvic ultrasound Concerns: Female partner',
    );
    expect(concise(applicable)).toContain('Endometriosis');
    expect(concise(applicable)).toContain(LIMITATIONS['NOT_AN_INSTRUCTION_TO_ORDER']);
    const unknown = concise(
      render('vignette-7-ultrasound-unknown').part(FEMALE, 'Investigation suggestions'),
    );
    expect(unknown).toContain('Requiring clarification Pelvic ultrasound');
    expect(unknown).toContain(LIMITATIONS['APPLICABILITY_UNKNOWN']);
    expect(
      text(render('vignette-7-ultrasound-unknown').part('Whole assessment', 'Graph coverage')),
    ).toContain(LIMITATIONS['NO_COMPLETE_COVERAGE_COMBINATION']);
  });

  it('explains missing suggestions with M1, M2 and M3 as in Section 39.1 (RS-21)', () => {
    VIGNETTES.forEach((name, index) => {
      const page = render(name);
      expect(concise(page.part(FEMALE, 'Investigation suggestions'))).toContain(M1);
      const questions = concise(page.part(FEMALE, 'Unresolved information'));
      expect(questions).toContain(M2);
      expect(questions.includes(M3)).toBe(![0, 1, 5].includes(index));
    });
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
              : limitationText(code);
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
    }
    const suggestion = render('vignette-4-semen-applicable').part(
      MALE_PARTNER,
      'Investigation suggestions',
    );
    expect(suggestion.querySelectorAll('app-suggestion-card')).toHaveLength(1);
    expect(concise(suggestion)).toContain('Semen analysis Concerns: Male partner');
    expect(concise(suggestion)).toContain(M10);
  });

  it('shows both tied candidates of vignette 2 as unranked (Section 39.2)', () => {
    expect(render('vignette-2-amenorrhea').below(FEMALE, SUPPORTED)).toEqual([FHA, PCOS]);
  });
});
