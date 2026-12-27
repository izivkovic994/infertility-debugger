import type { AssessmentResponse, InputDto, Limitation, NodeRef } from '../app/api/contract';
import { inputDefinition } from '../app/model/input-catalog';

/**
 * Detects information that disappears from the results (UX amendment, Section 17).
 *
 * The list of what must be shown comes from the response. The labels below are written out again
 * here, so that a changed or missing text of the display is noticed. The list never becomes shorter
 * to make a test pass. When an item is deliberately moved or renamed, the change here names the
 * approved requirement.
 */
export interface Item {
  readonly kind: string;
  readonly what: string;
  /** Everything in the page that shows this item. Without any, or with too few, it is lost. */
  readonly shown: readonly Element[];
  /** How many of them one part of the results needs. More than one only for identical records. */
  readonly needed: number;
}

type Subject = InputDto['attribution']['subject'];

const SECTIONS: Readonly<Record<string, string>> = {
  PARTNER_ONE: 'Female partner',
  PARTNER_TWO: 'Male partner',
  COUPLE: 'Couple',
};
const SUBJECTS: Readonly<Record<string, string>> = {
  PARTNER_ONE: 'Female partner',
  PARTNER_TWO: 'Male partner',
  COUPLE: 'couple',
};
const REPORTED: Readonly<Record<string, readonly [positive: string, negative: string]>> = {
  // “Yes” and “No” replace Present and Absent (guided input amendment, Section 4).
  finding: ['Yes', 'No'],
  morphology: ['Present', 'Absent'],
  result: ['', ''],
  information: ['', ''],
  pregnancy: ['Positive', 'Negative'],
};
const ANSWERS: Readonly<Record<string, string>> = {
  UNKNOWN: 'Unknown',
  MISSING_NOT_RECORDED: 'Nothing recorded',
  NOT_ASSESSED: 'Not assessed',
  NOT_APPLICABLE: 'Not applicable',
};
const CLASSIFICATIONS: Readonly<Record<string, string>> = {
  LOW: 'Low',
  NORMAL: 'Normal',
  RAISED: 'Raised',
  OLIGOMENORRHEA: 'Oligomenorrhea',
  AMENORRHEA: 'Amenorrhea',
  IRREGULAR: 'Irregular',
  REGULAR: 'Regular',
  OTHER_OR_AMBIGUOUS: 'Other or ambiguous',
  BOTH_SIDES_BLOCKED: 'Both sides blocked',
  OPEN: 'Open',
  UNCLEAR: 'Unclear',
  OUTSIDE_WHO_REFERENCE: 'Outside the WHO reference',
  CONFIRMS_OVULATION: 'Confirms ovulation',
  GAIN: 'Gain',
};
const LIFECYCLE = {
  applicability: {
    APPLICABLE: 'Applies Applicable',
    KNOWN_NOT_APPLICABLE: 'Applies Not applicable',
    UNKNOWN: 'Applies Unknown',
  },
  performance: {
    PERFORMED: 'Performed Performed',
    NOT_PERFORMED: 'Performed Not performed',
    UNKNOWN: 'Performed Unknown',
  },
  resultAvailability: {
    AVAILABLE: 'Report Report available',
    REPORT_UNAVAILABLE: 'Report Report exists but cannot be accessed',
    NO_RESULT_RECORD: 'Report No result record',
    UNKNOWN: 'Report Unknown',
  },
} as const;
/** Amendment of 2026-12-26, Section 3.2: Applicability question is withdrawn, two are new. */
const STATUSES: Readonly<Record<string, string>> = {
  OUTSTANDING: 'Outstanding',
  RECORD_UNCLEAR: 'Record unclear',
  PERFORMED: 'Performed',
  RESULT_RECORDED: 'Result recorded',
  WITHHELD: 'Withheld',
  NOT_APPLICABLE: 'Not applicable',
};
/** One distinct text for each reason of a suggestion (NSR-002, M31). */
const REASONS: Readonly<Record<string, string>> = {
  NO_RECORD: 'No record of this investigation.',
  PERFORMANCE_UNKNOWN: 'Recorded as unknown whether this was performed.',
  PERFORMANCE_NOT_RECORDED: 'Nobody has recorded whether it was performed.',
  NOT_PERFORMED: 'Recorded as not performed.',
  APPLICABILITY_UNKNOWN: 'It is recorded as unknown whether it applies.',
  APPLICABILITY_NOT_RECORDED: 'Nobody has recorded whether it applies.',
  PARTIAL_RELATED_RESULT: 'Not recorded: ',
};
/** The first words of G1 to G4 (amendment, Section 6.3). */
const NOTES: Readonly<Record<string, string>> = {
  G1: 'Guidelines differ on testing ovulation when periods are regular.',
  G2: 'Guidelines differ on androgen tests here.',
  G3: 'ASRM does not require this test when the history is clearly abnormal',
  G4: 'NICE offers thyroid tests only with symptoms of thyroid disease',
};
/** The position beside the entered range (amendment, Section 2.3). */
const POSITIONS: Readonly<Record<string, string>> = {
  BELOW: 'Below reference range',
  WITHIN: 'Within reference range',
  ABOVE: 'Above reference range',
  NOT_ABOVE_UPPER: 'Not above the entered upper limit',
  NOT_BELOW_LOWER: 'Not below the entered lower limit',
};
const NOT_COMPARED: Readonly<Record<string, string>> = {
  NO_RANGE: 'Not compared: no reference range is entered.',
  NO_UNIT: 'Not compared: no unit is entered for the result.',
  UNITS_DIFFER: 'Not compared: the result and the range have different units.',
  NOT_A_SINGLE_NUMBER: 'Not compared: the result is not a single number.',
  LIMITS_REVERSED: 'Not compared: the lower limit is above the upper limit.',
};
/** M25 and M26. They replace the label of the outcome outside “Reference details” (FAR-030). */
const CONDITIONS: Readonly<Record<string, string>> = {
  // “Supporting”, or “considering” for a cause that can only be considered (DR-042).
  NOT_SATISFIED: 'does not meet the condition for',
  INDETERMINATE: 'It could not be determined whether',
};
const CONTRADICTIONS: Readonly<Record<string, string>> = {
  PERFORMANCE: 'The records disagree about whether it was performed.',
  APPLICABILITY: 'The records disagree about whether it applies.',
  PERFORMED_AND_NOT_APPLICABLE: 'The records show it both as performed and as not applicable.',
};
const SAFETY = {
  provisional:
    'These results are provisional. They support your clinical decision and do not confirm a diagnosis.',
  notRecorded: 'Information that was not recorded is not treated as normal or negative.',
  coverage: 'This version evaluates only some possible causes.',
  notExcluded:
    'A cause that is not shown, or has no support, has not been excluded. Some causes are not covered at all.',
  noSuggestion:
    'No investigation was suggested. This does not mean that no investigation is needed.',
  noSupport:
    'The recorded information does not support any of the causes this version evaluates. This does not exclude any cause.',
};

/** The elements that show exactly one record each. */
const RECORD =
  'app-record-summary, app-supporting-record, app-record-list li, .record-line, .related li';

/** The page as the doctor sees it before opening anything. */
export function withDetailsClosed(root: Element): Element {
  const copy = root.cloneNode(true) as Element;
  copy.querySelectorAll('details:not([open]) > :not(summary)').forEach((item) => item.remove());
  return copy;
}

/** Everything a response requires to be visible, with the places that show it. */
export function visibleItems(page: Element, response: AssessmentResponse): Item[] {
  return [
    ...recordItems(page, response),
    ...conclusionItems(page, response),
    ...questionItems(page, response),
    ...conditionItems(page, response),
    ...contradictionItems(page, response),
    ...investigationItems(page, response),
    ...reasonItems(page, response),
    ...overviewItems(page, response),
    ...causeItems(page, response),
    ...classificationItems(page, response),
    ...comparisonItems(page, response),
    ...safetyItems(page, response),
  ];
}

export function isLost({ shown, needed }: Item): boolean {
  if (needed === 1) return shown.length === 0;
  const parts = grouped(shown, (element) => element.closest('app-result-part, app-result-group'));
  return ![...parts.values()].some((elements) => elements.length >= needed);
}

export function lost(items: readonly Item[]): string[] {
  return items.filter(isLost).map(({ kind, what }) => `${kind}: ${what}`);
}

/** Technical content that must stay available in a closed detail. */
export function lostInDetails(root: Element, response: AssessmentResponse): string[] {
  const details = [...root.querySelectorAll('details')]
    .filter((item) => !item.parentElement!.closest('details'))
    .map(textOf)
    .join(' ');
  const evidence = [...response.graphEdges, ...response.logicalGroups].flatMap((i) => i.evidence);
  const inDetails = [
    ...response.graphEdges.flatMap((edge) => [edge.id, edge.description]),
    ...response.relationships.reached.map(({ edgeId }) => edgeId),
    ...response.relationships.notReached.flatMap(({ edgeIds }) => edgeIds),
    ...evidence.flatMap((item) => [
      item.sourceId,
      item.document,
      item.year && String(item.year),
      item.sourceVersion,
      item.locator,
      item.passageSummary,
      item.status,
      item.doi,
      item.pmid,
      item.url,
    ]),
  ];
  // A group belongs to a candidate. Its evidence is part of the list above.
  const candidateGroups = new Set(
    response.candidates.flatMap(({ reasoning }) =>
      reasoning.flatMap((item) => item.logicalGroupTraceIds),
    ),
  );
  for (const group of response.logicalGroups) {
    if (candidateGroups.has(group.logicalGroupTraceId)) {
      inDetails.push(group.groupId, group.description);
    }
  }
  return [
    ...new Set(
      inDetails.filter((item): item is string => !!item && !details.includes(normal(item))),
    ),
    // Every relationship is named there, with its direction (FAR-097, FAR-098).
    ...response.graphEdges
      .filter(
        ({ source, type, target }) =>
          !details.includes(`${source.name} → ${type.replaceAll('_', ' ')} → ${target.name}`),
      )
      .map(({ id }) => `name of ${id}`),
  ];
}

/** Every record with its entry, state and classification, in the section of its own subject. */
function recordItems(page: Element, response: AssessmentResponse): Item[] {
  const items: Item[] = [];
  const byInput = grouped(
    response.inputs.map(({ input }) => input),
    ({ attribution, concept }) => `${attribution.subject} ${concept}`,
  );
  for (const inputs of byInput.values()) {
    const { name } = inputDefinition(inputs[0].concept);
    const { subject } = inputs[0].attribution;
    const places = elements(section(page, subject), RECORD).filter((item) =>
      startsWith(textOf(item), name),
    );
    // Records of one input are told apart by their facts. Identical ones are counted.
    const groups = [...grouped(inputs, (input) => facts(input).join('|')).values()];
    const shownBy = grouped(places, (place) => {
      const shown = textOf(place);
      const fitting = groups.filter(([input]) => facts(input).every((item) => has(shown, item)));
      // A record with an entry also contains the facts of one without. The most exact one counts.
      return fitting.sort((a, b) => size(b[0]) - size(a[0]))[0];
    });
    for (const group of groups) {
      const [input] = group;
      const shown = shownBy.get(group) ?? [];
      const what = `${SUBJECTS[subject]}, ${name}: ${facts(input).join(', ')}`;
      const kind =
        input.state === 'POSITIVE'
          ? 'record'
          : input.state === 'NEGATIVE'
            ? 'negative finding'
            : 'answer';
      items.push({ kind, what, shown, needed: group.length });
      const answers = lifecycleAnswers(input);
      if (answers.length) {
        items.push({
          kind: 'answer about the investigation',
          what: `${SUBJECTS[subject]}, ${name}: ${answers.join(', ')}`,
          shown: places.filter((item) =>
            answers.every((answer) => hasAnswer(textOf(item), answer)),
          ),
          needed: 1,
        });
      }
    }
  }
  return items;
}

/**
 * The structured answer, which stands in the title, and the description below it (guided input
 * amendment, GDI-030 to GDI-032).
 */
function facts(input: InputDto): string[] {
  const { value, valueAsRecorded, unit, state, concept, description } = input;
  const content = (typeof value === 'object' && value !== null ? value : {}) as {
    reportedDetails?: string;
    classification?: string;
    comparator?: string;
    shortestCycleDays?: number;
    longestCycleDays?: number;
  };
  const entry =
    valueAsRecorded ??
    content.reportedDetails ??
    (value === undefined || value === null || typeof value === 'object' ? '' : String(value));
  const { wording } = inputDefinition(concept);
  const [positive, negative] = REPORTED[wording];
  const unclassified =
    state === 'POSITIVE' && !content.classification && CLASSIFIED.some((item) => item === concept);
  return [
    ...(concept.startsWith('investigation.')
      ? [investigationAnswer(input, !!content.classification || unclassified)]
      : [
          state === 'POSITIVE'
            ? positive
            : state === 'NEGATIVE'
              ? negative
              : wording === 'morphology' && state === 'UNKNOWN'
                ? 'Unclear'
                : answer(concept, state),
        ]),
    content.comparator
      ? { LESS_THAN: 'less than', MORE_THAN: 'more than' }[content.comparator]!
      : '',
    entry,
    entry && unit ? unit : '',
    content.classification ? CLASSIFICATIONS[content.classification] : '',
    unclassified ? 'not classified yet' : '',
    String(content.shortestCycleDays ?? ''),
    String(content.longestCycleDays ?? ''),
    description ?? '',
  ].filter(Boolean);
}

/** The inputs whose missing choice is named. Progesterone is not among them (Section 8). */
const CLASSIFIED = [
  'history.menstrual_pattern',
  'context.weight_change',
  'imaging.uterine_structural_report',
  'investigation.semen_analysis',
  'investigation.tubal_patency_assessment',
  ...['lh', 'fsh', 'estradiol', 'amh', 'prolactin', 'tsh', 'testosterone'].map(
    (name) => `lab.${name}_result`,
  ),
];

/** The title of an investigation says what is recorded about it, in place of the state. */
function investigationAnswer(input: InputDto, withResult: boolean): string {
  const { applicability, performance } = input.investigationLifecycle ?? {};
  if (withResult) return '';
  if (applicability === 'KNOWN_NOT_APPLICABLE') return 'not applicable';
  if (performance === 'NOT_PERFORMED') return 'not performed';
  if (performance === 'PERFORMED') {
    return CLASSIFIED.includes(input.concept) ? 'performed, no result recorded' : 'performed';
  }
  if (performance === 'UNKNOWN') return 'unknown whether it was performed';
  return input.state === 'UNKNOWN' ? 'Unknown' : 'no answer whether it was performed';
}

/** Section 19: a test is “Not tested”, and an investigation has “No result recorded”. */
function answer(concept: string, state: string): string {
  if (state === 'NOT_ASSESSED' && /^(lab\.|test\.pregnancy)/.test(concept)) return 'Not tested';
  return ANSWERS[state];
}

function size(input: InputDto): number {
  return facts(input).join('').length;
}

/**
 * The answers that must stand beside the title: only those that it neither says nor implies, and
 * always one that contradicts it (case files amendment, CFC-014).
 */
function lifecycleAnswers(input: InputDto): string[] {
  const { applicability, performance, resultAvailability } = input.investigationLifecycle ?? {};
  const chosen = !!(input.value as { classification?: string } | null)?.classification;
  const notApplicable = applicability === 'KNOWN_NOT_APPLICABLE' && !chosen;
  const withoutResult =
    performance === 'PERFORMED' &&
    !chosen &&
    !notApplicable &&
    input.state !== 'POSITIVE' &&
    CLASSIFIED.includes(input.concept);
  return [
    applicability === 'UNKNOWN' || (applicability === 'KNOWN_NOT_APPLICABLE' && chosen)
      ? LIFECYCLE.applicability[applicability]
      : '',
    (performance === 'PERFORMED' && notApplicable) ||
    (performance === 'NOT_PERFORMED' && chosen) ||
    (performance === 'UNKNOWN' && (chosen || notApplicable))
      ? LIFECYCLE.performance[performance]
      : '',
    resultAvailability && !(resultAvailability === 'NO_RESULT_RECORD' && withoutResult)
      ? LIFECYCLE.resultAvailability[resultAvailability]
      : '',
  ].filter(Boolean);
}

/** A record in one line writes “performed: Unknown” for “Performed Unknown” (FAR-101). */
function hasAnswer(text: string, answer: string): boolean {
  const [question, ...words] = answer.split(' ');
  return has(text, answer) || has(text, `${question.toLowerCase()}: ${words.join(' ')}`);
}

function conclusionItems(page: Element, response: AssessmentResponse): Item[] {
  const names = nodeNames(response);
  return response.relationships.reached.flatMap(({ derivedConceptId, subject }) => {
    if (!derivedConceptId) return [];
    const name = names.get(derivedConceptId) ?? derivedConceptId;
    return single('conclusion', `${SUBJECTS[subject]}, ${name}`, [
      ...elements(section(page, subject), '.record').filter(
        (item) =>
          startsWith(textOf(item), name) &&
          has(textOf(item), 'It is not a recorded finding and not a diagnosis.'),
      ),
    ]);
  });
}

function questionItems(page: Element, response: AssessmentResponse): Item[] {
  return response.coverage.unresolvedTargets.flatMap(({ node, subject }) =>
    single(
      'open question',
      `${SUBJECTS[subject]}, ${node.name}`,
      elements(section(page, subject), '.question').filter((item) =>
        startsWith(textOf(item), node.name),
      ),
    ),
  );
}

/** Every unmet or unsettled condition in its section, and on the card of its possible cause. */
function conditionItems(page: Element, response: AssessmentResponse): Item[] {
  const edges = new Map(response.graphEdges.map((edge) => [edge.id, edge]));
  return response.relationships.reached.flatMap(({ edgeId, outcome, subject, traceId }) => {
    const sentence = CONDITIONS[outcome];
    const edge = edges.get(edgeId);
    if (!sentence || !edge) return [];
    const here = section(page, subject);
    const what = `${SUBJECTS[subject]}, ${edge.source.name}, ${edge.target.name}`;
    const onCards = elements(here, 'app-candidate-card').flatMap((card) =>
      startsWith(textOf(card), edge.target.name)
        ? elements(card, 'p').filter(
            (item) =>
              (has(textOf(item), sentence) && startsWithNode(textOf(item), edge.source)) ||
              // M34 says it instead for a result that does not fit (FAR-115).
              (outcome === 'NOT_SATISFIED' &&
                item.classList.contains('not-fitting') &&
                response.candidates.some(({ notFitting }) =>
                  notFitting.some((result) => result.edgeId === edgeId),
                )),
          )
        : [],
    );
    const elsewhere = elements(here, '.record > p').filter((item) => {
      const text = textOf(item);
      return (
        startsWithNode(text, edge.source) && has(text, sentence) && namesNode(text, edge.target)
      );
    });
    const kind = outcome === 'INDETERMINATE' ? 'unsettled condition' : 'unmet condition';
    const candidate = response.candidates.find(
      ({ node, presentation, reasoning }) =>
        node.id === edge.target.id &&
        presentation === 'ORDINARY' &&
        reasoning.some((item) => item.subject === subject && item.traceIds.includes(traceId)),
    );
    return [
      ...single(kind, what, [...onCards, ...elsewhere]),
      ...(candidate ? single(`${kind} on the card`, what, onCards) : []),
    ];
  });
}

function contradictionItems(page: Element, response: AssessmentResponse): Item[] {
  const names = new Map(
    response.inputs.map(({ input }) => [input.id, inputDefinition(input.concept).name]),
  );
  return [
    ...response.investigationRecordConflicts.flatMap(({ subject, inputIds, kinds, node }) =>
      single(
        'contradiction',
        `${SUBJECTS[subject]}, ${node.name}`,
        elements(section(page, subject), '.record-conflict').filter((item) => {
          const around = textOf(item.closest('.record, article') ?? item);
          return (
            has(around, 'contradict each other. All are shown, and none is preferred.') &&
            kinds.every((kind) => has(textOf(item), CONTRADICTIONS[kind])) &&
            inputIds.some((id) => has(around, names.get(id)!))
          );
        }),
      ),
    ),
    ...response.relationships.reached
      .filter(({ limitations }) => hasCode(limitations, 'DIFFERING_RECORDS_INDETERMINATE'))
      .flatMap(({ subject, edgeId }) =>
        single(
          'differing records',
          `${SUBJECTS[subject]}, ${edgeId}`,
          elements(section(page, subject), 'li, p').filter((item) =>
            has(textOf(item), 'The records differ from one another'),
          ),
        ),
      ),
  ];
}

/** The status of every investigation for every question, and the causes named with a card. */
function investigationItems(page: Element, response: AssessmentResponse): Item[] {
  const names = nodeNames(response);
  return response.investigations.flatMap(({ node, subject, targets }) =>
    targets.flatMap(({ status, targetNodeId }) => {
      const target = names.get(targetNodeId)!;
      const cards: Element[] = [];
      let heading = '';
      for (const item of elements(
        section(page, subject),
        '.group-title, h4, app-investigation-card',
      )) {
        if (item.matches('.group-title, h4')) heading = textOf(item);
        else if (
          heading === (status === 'OUTSTANDING' ? 'Suggested investigations' : STATUSES[status]) &&
          startsWith(textOf(item), node.name)
        ) {
          cards.push(...elements(item, 'li').filter((line) => startsWith(textOf(line), target)));
        }
      }
      const what = `${SUBJECTS[subject]}, ${node.name}, ${STATUSES[status]}, ${target}`;
      return single('investigation status', what, cards);
    }),
  );
}

/** Why an investigation is suggested or withheld, on its own card (NSR-002, M32). */
function reasonItems(page: Element, response: AssessmentResponse): Item[] {
  const names = nodeNames(response);
  return response.investigations.flatMap(({ node, subject, targets }) =>
    targets.flatMap((target) => {
      const cards = elements(section(page, subject), 'app-investigation-card').filter((card) =>
        startsWith(textOf(card), node.name),
      );
      const lines = cards
        .flatMap((card) => elements(card, 'li'))
        .filter((line) => startsWith(textOf(line), names.get(target.targetNodeId)!));
      const what = `${SUBJECTS[subject]}, ${node.name}, ${target.targetNodeId}`;
      const { withheld } = target;
      return [
        ...(target.status === 'OUTSTANDING' ? target.reasons : []).flatMap((reason) =>
          single(
            'reason of a suggestion',
            `${what}, ${reason}`,
            lines.filter((line) => textOf(line).includes(REASONS[reason])),
          ),
        ),
        ...(withheld
          ? single(
              'reason and source of a withheld test',
              what,
              lines.filter(
                (line) =>
                  has(textOf(line), 'Not suggested while') && has(textOf(line), withheld.locator),
              ),
            )
          : []),
      ];
    }),
  );
}

/** The work-up overview and the guideline notes, apart from the suggestions (FAR-116). */
function overviewItems(page: Element, response: AssessmentResponse): Item[] {
  const outside = (subject: Subject) =>
    elements(section(page, subject), 'app-result-group p').filter(
      (item) => !item.closest('app-investigation-card, .question'),
    );
  return [
    ...response.workupWithoutRecord.flatMap(({ node, subject }) =>
      single(
        'work-up without a record',
        `${SUBJECTS[subject]}, ${node.name}`,
        outside(subject).filter(
          (item) => startsWith(textOf(item), 'No record') && has(textOf(item), node.name),
        ),
      ),
    ),
    ...response.guidelineNotes.flatMap(({ id, subject }) =>
      single(
        'guideline note',
        `${SUBJECTS[subject]}, ${id}`,
        outside(subject).filter((item) => startsWith(textOf(item), NOTES[id])),
      ),
    ),
  ];
}

/** The group, the counted features and what does not fit, on the card of each cause. */
function causeItems(page: Element, response: AssessmentResponse): Item[] {
  const sources = new Map(response.graphEdges.map((edge) => [edge.id, edge.source]));
  const concepts = new Map(response.inputs.map(({ input }) => [input.id, input]));
  return response.candidates.flatMap((candidate) => {
    const { node, toConsider, criterion, notFitting, reasoning, support } = candidate;
    if (candidate.presentation !== 'ORDINARY') return [];
    const cards = (subject: Subject) => {
      let heading = '';
      return elements(section(page, subject), '.group-title, h4, app-candidate-card').flatMap(
        (item) => {
          const isHeading = item.matches('.group-title, h4');
          if (isHeading) heading = textOf(item);
          return !isHeading && startsWith(textOf(item), node.name) ? [{ item, heading }] : [];
        },
      );
    };
    const within = (subject: Subject, selector: string, fits: (text: string) => boolean) =>
      cards(subject)
        .flatMap(({ item }) => elements(item, selector))
        .filter((item) => fits(textOf(item)));
    const subjects = reasoning.map(({ subject }) => subject);
    return [
      ...[...new Set(support.map(({ subject }) => subject))].flatMap((subject) =>
        single(
          'supported cause',
          `${SUBJECTS[subject]}, ${node.name}`,
          cards(subject)
            .filter(({ heading }) => heading === 'Supported causes')
            .map(({ item }) => item),
        ),
      ),
      ...(toConsider ? subjects : []).flatMap((subject) =>
        single(
          'cause to consider',
          `${SUBJECTS[subject]}, ${node.name}`,
          cards(subject)
            .filter(
              ({ item, heading }) =>
                heading === 'Causes to consider' && has(textOf(item), 'does not establish it.'),
            )
            .map(({ item }) => item),
        ),
      ),
      ...(criterion
        ? (
            [
              ['present', 'Present'],
              ['absent', 'Absent'],
              ['open', 'Open'],
              ['cannotCount', 'Cannot be counted'],
              ['notCounted', 'Does not count'],
            ] as const
          ).flatMap(([list, label]) =>
            criterion[list].flatMap((id) => {
              const name = sources.get(id)?.name ?? 'Androgen excess';
              return subjects.flatMap((subject) =>
                single(
                  'counted feature',
                  `${SUBJECTS[subject]}, ${node.name}, ${label}, ${name}`,
                  within(subject, '.features > div', (text) => text.startsWith(label)).flatMap(
                    (group) =>
                      elements(group, 'dd').filter((item) => startsWith(textOf(item), name)),
                  ),
                ),
              );
            }),
          )
        : []),
      ...notFitting.flatMap(({ inputIds }) =>
        inputIds.flatMap((id) => {
          const { concept, attribution } = concepts.get(id)!;
          const { name } = inputDefinition(concept);
          return single(
            'result that does not fit',
            `${SUBJECTS[attribution.subject]}, ${node.name}, ${name}`,
            within(
              attribution.subject,
              'p',
              (text) => startsWith(text, name) && has(text, 'It does not support this cause.'),
            ),
          );
        }),
      ),
    ];
  });
}

/** Each entry without a classification, with its causes and its findings (FAR-114). */
function classificationItems(page: Element, response: AssessmentResponse): Item[] {
  return response.missingClassifications.flatMap(({ inputId, subject, causes, findings }) => {
    const { concept } = response.inputs.find(({ input }) => input.id === inputId)!.input;
    const { name } = inputDefinition(concept);
    const entries = elements(section(page, subject), '.classify').filter((item) =>
      startsWith(textOf(item), `Classify ${name}`),
    );
    return [...causes, ...findings].flatMap((node) =>
      single(
        'missing classification',
        `${SUBJECTS[subject]}, ${name}, ${node.name}`,
        entries
          .flatMap((entry) => elements(entry, 'p'))
          .filter((item) => namesNode(textOf(item), node)),
      ),
    );
  });
}

/** The comparison beside the record, or the reason why there is none (FAR-112, RRC-005). */
function comparisonItems(page: Element, response: AssessmentResponse): Item[] {
  return response.inputs.flatMap(({ input, rangeComparison }) => {
    if (!rangeComparison) return [];
    const { position, reason, usedInEvaluation, differsFromClassification } = rangeComparison;
    const { subject } = input.attribution;
    const { name } = inputDefinition(input.concept);
    const places = elements(section(page, subject), `${RECORD}, .usage`).filter((item) =>
      startsWith(textOf(item), name),
    );
    const said = [
      position === 'NOT_COMPARED' ? NOT_COMPARED[reason!] : POSITIONS[position],
      usedInEvaluation ? 'The comparison with the entered range was used' : '',
      differsFromClassification ? 'Your classification is used.' : '',
    ].filter(Boolean);
    return said.flatMap((text) =>
      single(
        'range comparison',
        `${SUBJECTS[subject]}, ${name}, ${text}`,
        places.filter((item) => has(textOf(item), text)),
      ),
    );
  });
}

function safetyItems(page: Element, response: AssessmentResponse): Item[] {
  const statement = (what: string, within = page) =>
    single(
      'safety statement',
      what,
      elements(within, 'p, li').filter((item) => has(textOf(item), what)),
    );
  const supported = response.candidates.some(
    ({ category, presentation }) =>
      category === 'GROUP_1_GRAPH_SUPPORTED_PROVISIONAL' && presentation === 'ORDINARY',
  );
  const suggested = response.investigations.some(({ targets }) =>
    targets.some(({ status }) => status === 'OUTSTANDING'),
  );
  return [
    ...statement(SAFETY.provisional),
    ...statement(SAFETY.notRecorded),
    ...statement(SAFETY.coverage),
    ...statement(SAFETY.notExcluded),
    ...(suggested ? [] : statement(SAFETY.noSuggestion)),
    ...(supported || !response.inputs.length ? [] : statement(SAFETY.noSupport)),
    ...['Female partner', 'Male partner'].flatMap((name, index) => {
      const subject = (['PARTNER_ONE', 'PARTNER_TWO'] as const)[index];
      const recorded = response.inputs.some(({ input }) => input.attribution.subject === subject);
      return recorded
        ? []
        : statement(
            `No patient information has been recorded for the ${name}.`,
            section(page, subject),
          );
    }),
    ...[
      ...response.causeCoverage.notEvaluated,
      ...response.causeCoverage.considerOnly.flatMap(({ causes }) => causes),
    ].flatMap(({ name }) =>
      single(
        'cause named as not evaluated',
        name,
        elements(page, 'app-coverage-notice p').filter((item) =>
          textOf(item).toLowerCase().includes(name.toLowerCase()),
        ),
      ),
    ),
    ...response.candidates.flatMap(({ node, unevaluatedConnectedCauses }) =>
      unevaluatedConnectedCauses.flatMap(({ subject, causes }) =>
        causes.flatMap(({ node: cause }) =>
          single(
            'connected cause',
            `${SUBJECTS[subject]}, ${node.name}, ${cause.name}`,
            elements(section(page, subject), 'app-candidate-card')
              .filter((card) => startsWith(textOf(card), node.name))
              .flatMap((card) => elements(card, 'p'))
              .filter(
                (item) =>
                  startsWithNode(textOf(item), cause) &&
                  has(textOf(item), 'cannot be evaluated by this version') &&
                  has(textOf(item), 'it has not been excluded'),
              ),
          ),
        ),
      ),
    ),
  ];
}

function single(kind: string, what: string, shown: readonly Element[]): Item[] {
  return [{ kind, what, shown, needed: 1 }];
}

function nodeNames(response: AssessmentResponse): Map<string, string> {
  return new Map(
    [
      ...response.graphEdges.flatMap(({ source, target }) => [source, target]),
      ...response.candidates.map(({ node }) => node),
      ...response.coverage.unresolvedTargets.map(({ node }) => node),
    ].map(({ id, name }) => [id, name]),
  );
}

export function grouped<K, T>(items: readonly T[], key: (item: T) => K): Map<K, T[]> {
  const groups = new Map<K, T[]>();
  for (const item of items) groups.set(key(item), [...(groups.get(key(item)) ?? []), item]);
  return groups;
}

function section(page: Element, subject: Subject): Element {
  return page.querySelector(`section[aria-label="${SECTIONS[subject]}"]`)!;
}

function elements(within: Element, selector: string): Element[] {
  return [...within.querySelectorAll(selector)];
}

function hasCode(limitations: readonly Limitation[], code: string): boolean {
  return limitations.some((item) => item.code === code);
}

/** All text, with a space between elements as on the screen. */
function textOf(element: Element): string {
  const texts: string[] = [];
  const nodes = element.ownerDocument.createTreeWalker(element, NodeFilter.SHOW_TEXT);
  while (nodes.nextNode()) texts.push(nodes.currentNode.textContent ?? '');
  return normal(texts.join(' '));
}

function normal(text: string): string {
  return text.replace(/\s+/g, ' ').trim();
}

const patterns = new Map<string, RegExp>();

/** The text as a whole word, so that “3” is not found in “35”. */
function has(text: string, part: string): boolean {
  let pattern = patterns.get(part);
  if (!pattern) {
    const escaped = normal(part).replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
    pattern = new RegExp(`(?<![\\p{L}\\p{N}])${escaped}(?![\\p{L}\\p{N}])`, 'u');
    patterns.set(part, pattern);
  }
  return pattern.test(text);
}

function startsWith(text: string, name: string): boolean {
  return text.startsWith(name) && !/^[\p{L}\p{N}]/u.test(text.slice(name.length));
}

/** A name may stand in short form, such as “FSH” for “Follicle-stimulating hormone (FSH)”. */
function startsWithNode(text: string, { name }: NodeRef): boolean {
  const short = /\(([^()]+)\)$/.exec(name)?.[1];
  return startsWith(text, name) || (!!short && startsWith(text, short));
}

/** The same inside a sentence, where a name starts with a small letter. */
function namesNode(text: string, { name }: NodeRef): boolean {
  const short = /\(([^()]+)\)$/.exec(name)?.[1];
  return has(text.toLowerCase(), name.toLowerCase()) || (!!short && has(text, short));
}
