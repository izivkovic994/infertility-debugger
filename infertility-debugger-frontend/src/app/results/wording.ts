import type {
  InvestigationReason,
  InvestigationRecordConflict,
  InvestigationStatus,
  Outcome,
  RangeComparison,
} from '../api/contract';
import type { ResultGroupKey } from '../shared/open-sections';
import { I1, W8 } from '../shared/unused-information';

/** Approved messages of the frontend specification, Section 38.2. M3, M11, M12 and M15 are withdrawn. */
export const M1 =
  'No investigation was suggested. This does not mean that no investigation is needed.';
export const M2 =
  'This question remains unresolved. This version cannot name an investigation for it.';
export const M4 =
  'The recorded information does not support any of the causes this version evaluates. This does not exclude any cause.';
/** M4 for one person or the couple, and the statement when nothing is recorded (FAR-012). */
export const NO_SUPPORT = (subject: string) =>
  `The recorded information does not support any cause this application can currently evaluate for the ${subject}. This does not exclude any cause.`;
export const NOTHING_RECORDED = (subject: string) =>
  `No patient information has been recorded for the ${subject}.`;
export const M5 =
  'Listed because information relevant to it was recorded. It is unresolved, and it is neither supported nor established.';
export const M6 =
  'Connected to recorded information, but not evaluated in this version. This does not show whether the recorded result was normal or abnormal.';
export const M7 = 'The order within this group has no clinical meaning.';
export const M8 = 'Information that was not recorded is not treated as normal or negative.';
export const M9 =
  'This result has no recorded classification, so it was not evaluated. This does not show whether it was normal or abnormal.';
export const M10 =
  'This question is open because both partners are being evaluated. No recorded finding points to it.';
export const M13 =
  'The records for this investigation contradict each other. All are shown, and none is preferred.';
export const M14 = (result: string) =>
  `A related result is recorded: ${result}. It does not show that the complete investigation was performed.`;
export const M16 =
  'Recorded as performed. This does not establish that this question was assessed.';
/** The last sentence of M16, only for a result recorded with the investigation itself. */
export const M16_RESULT =
  'This version does not interpret the result recorded with this investigation.';
/** The addition to M16 without a result (amendment, Section 3.2, row 4). */
export const M16_NO_RESULT =
  'The result is not recorded with this investigation. You can add it when you have it.';
export const M17 = 'Recorded as not applicable.';
/** The addition to M17 when a related result is recorded. */
export const M17_RELATED = (result: string) => `A related result is also recorded: ${result}.`;

export const M18A = 'Provisional. Not a diagnosis.';
export const M18B =
  'At least one recorded finding matches the evidence this application uses for this cause. This does not mean that diagnostic criteria are met or that other causes have been excluded.';
/**
 * The established abbreviations that may stand alone. Every other name is shown in full, so that a
 * new name in the graph is never shortened without a decision.
 */
export const FAMILIAR_ABBREVIATIONS: readonly string[] = [
  'AMH',
  'FHA',
  'FSH',
  'LH',
  'PCOS',
  'POI',
  'TSH',
];
/** Never shortened: a connection in the graph says nothing about clinical suspicion (FAR-093). */
export const M19 = (cause: string) =>
  `${cause} is connected to findings in this case but cannot be evaluated by this version. This does not indicate that ${cause} is present or suspected, and it has not been excluded.`;
/** The fixed parts of the coverage notice. The causes come from the response (FAR-094). */
export const M20 = {
  first: 'This version evaluates only some possible causes.',
  support: (causes: string) => `it can find support for ${causes}.`,
  supportOnly: (causes: string) => `it can find support only for ${causes}.`,
  /** For a cause whose only relationships are marked in the eligibility policy (DR-042). */
  consider: (causes: string) => `Recorded information can only raise consideration of ${causes}.`,
  considerThyroid: 'A TSH result can only raise consideration of thyroid dysfunction.',
  maleFactor: 'Male-factor infertility is not evaluated, even when a semen analysis is recorded.',
  notEvaluated: 'Known to the application, but not evaluated:',
  /** The short form at the top of the results. The complete text stands in the limitations. */
  short:
    'This version evaluates only some possible causes. A cause that is not shown has not been excluded.',
  last: 'A cause that is not shown, or has no support, has not been excluded. Some causes are not covered at all.',
} as const;

/** The last sentence of M31, stated once above the suggestions (NSR-005). */
export const M31_DECISION = 'Suggestions for your decision, not instructions to order a test.';
/**
 * The reasons of M31 (amendment, Section 3.2). They are different facts and never share a text. A
 * partial result has its own text, which names the results.
 */
export const REASONS: Readonly<
  Record<
    Exclude<
      InvestigationReason,
      'RECORDS_CONTRADICT' | 'PARTIAL_RELATED_RESULT' | 'RELATED_RESULT_RECORDED'
    >,
    string
  >
> = {
  NO_RECORD: 'No record of this investigation.',
  PERFORMANCE_UNKNOWN: 'Recorded as unknown whether this was performed.',
  PERFORMANCE_NOT_RECORDED: 'Nobody has recorded whether it was performed.',
  NOT_PERFORMED: 'Recorded as not performed.',
  APPLICABILITY_UNKNOWN: 'It is recorded as unknown whether it applies.',
  APPLICABILITY_NOT_RECORDED: 'Nobody has recorded whether it applies.',
};
export const PARTIAL_RESULT = (recorded: string, missing: string) =>
  `Recorded: ${recorded}. Not recorded: ${missing}.`;

export const M32 = (low: string) =>
  `Not suggested while ${low}. The cited source describes the evaluation of PCOS with normal FSH and estradiol. This does not exclude PCOS, and it does not mean that the test was done or can never be useful. The decision is yours.`;
export const WORKUP_OVERVIEW = 'This is an overview, not a suggestion to order a test.';
export const M35 = (parts: string) => `No record: ${parts}. ${WORKUP_OVERVIEW}`;

/** Why an investigation is relevant, for each returned rule. M10 stands for the fourth rule. */
export const RELEVANCE = {
  OPEN_CAUSE: (findings: string, cause: string) =>
    `Relevant because this assessment connects ${findings} with the possible cause ${cause}.`,
  LISTED_CAUSE: (cause: string, effect: string, basis: string) =>
    `Relevant because ${cause} may contribute to ${effect}. In this assessment, the basis for ${effect} is ${basis}.`,
  CONDITION: (records: string) =>
    `Relevant because the recorded information meets the condition for this investigation: ${records}.`,
} as const;

/** An open question for which an investigation exists, but none is relevant in this case. */
export const NOTHING_RELEVANT =
  'With the recorded information, no investigation is suggested for this question.';

/**
 * The guideline notes, exactly as approved (amendment, Section 6.3). The backend decides which one
 * applies.
 */
export const GUIDELINE_NOTES: Readonly<Record<string, string>> = {
  G1: 'Guidelines differ on testing ovulation when periods are regular. NICE offers a progesterone test (SRC-002 PDF p. 26, recommendation 1.18.7). WHO suggests progesterone to confirm ovulation (SRC-001 PDF p. 6). ESHRE does not recommend routine tests (SRC-006 PDF p. 8, recommendations 1 and 2). ASRM does not require one when the history is clearly normal (SRC-003 PDF p. 7, Table 4). No test is suggested here.',
  G2: 'Guidelines differ on androgen tests here. ASRM lists testosterone and 17-hydroxyprogesterone with signs of androgen excess or infrequent or absent periods (SRC-003 PDF p. 7, Table 4). The Endocrine Society limits testosterone to clinical signs of androgen excess, and 17-hydroxyprogesterone to suspected late-onset adrenal hyperplasia (SRC-010 PDF p. 10).',
  G3: 'ASRM does not require this test when the history is clearly abnormal (SRC-003 PDF p. 7, Table 4). NICE offers it for prolonged irregular cycles (SRC-002 PDF p. 26, recommendation 1.18.8).',
  G4: 'NICE offers thyroid tests only with symptoms of thyroid disease (SRC-002 PDF p. 27, recommendation 1.18.12). ASRM counts anovulation among the reasons (SRC-003 PDF p. 4).',
};
/** G3 and G4 say “this test” or stand alone, so the investigation they concern is named. */
export const GUIDELINE_TOPICS: Readonly<Record<string, string>> = {
  G1: 'Ovulation assessment',
  G2: 'Androgen tests',
  G3: 'Ovulation assessment',
  G4: 'Thyroid function assessment',
};
export const UNKNOWN_NOTE =
  'An additional guideline note was returned. Its identifier is in “Reference details”.';

/** The age of the Female partner has no I1, because it is used (Section 25.2; first words of M36). */
export const AGE_USE = 'Recorded. The age decides which PCOS criteria apply.';

/** Approved with TASK-049. */
export const CONDITIONAL_SUPPORT =
  'The support based on this record depends on this classification.';
export const CONDITIONAL_CONSIDERATION =
  'What this record points to depends on this classification.';
export const SAME_RECORD = (input: string) => `The same ${input} record as above.`;

/** What contradictory records disagree about, after M13 (FAR-095). Approved with TASK-048. */
export const CONFLICT_KINDS: Readonly<
  Record<InvestigationRecordConflict['kinds'][number], string>
> = {
  PERFORMANCE: 'The records disagree about whether it was performed.',
  APPLICABILITY: 'The records disagree about whether it applies.',
  PERFORMED_AND_NOT_APPLICABLE: 'The records show it both as performed and as not applicable.',
};
export const RESULT_IS_EVIDENCE =
  'A result recorded with the investigation counts as evidence that it was performed.';
export const GO_TO_QUESTIONS = 'Go to the investigation questions';

/** Labels of the investigation statuses, in the order of Section 34. */
export const STATUSES: readonly (readonly [InvestigationStatus, string])[] = [
  ['OUTSTANDING', 'Outstanding'],
  ['RECORD_UNCLEAR', 'Record unclear'],
  ['PERFORMED', 'Performed'],
  ['RESULT_RECORDED', 'Result recorded'],
  ['WITHHELD', 'Withheld'],
  ['NOT_APPLICABLE', 'Not applicable'],
];
export const OPEN_QUESTIONS = 'Questions still open';
/** The closed part of an investigation that is not suggested, if there are several (FAR-117). */
export const MORE_ABOUT_INVESTIGATION = 'More about this investigation';

/** Causes that are not on a supported card (FAR-014, FAR-091). */
export const M23 = 'This cause cannot currently be assessed by the application.';
export const M24 =
  'The recorded information does not support this cause in this assessment. This does not exclude it.';
export const OTHER_PARTNER =
  'This possible cause is shown here because of information recorded for the other partner, not this partner.';

/** What the doctor can do about an open question (Section 30.3). None promises an effect. */
export const M28 =
  'No classification is recorded. If a clinician has assigned one, you can add it to this record.';
export const M29 = 'You can edit this record when you have more information.';
export const M30 =
  'These records differ. You can review them under Case information. The application has not chosen between them.';

export const PROVISIONAL =
  'These results are provisional. They support your clinical decision and do not confirm a diagnosis.';
export const STALE = 'Does not reflect the current case';

/** M33 (FAR-114). “Cannot be evaluated yet” is only said of a cause that nothing points to yet. */
export const M33 = {
  hint: 'Only you classify an entry. No choice is preselected or suggested.',
  open: (name: string) => `${name} cannot be evaluated yet.`,
  supported: (name: string) =>
    `${name}: already supported by other recorded information. One or more related findings still need classification.`,
  considered: (name: string) =>
    `${name}: already to consider because of other recorded information. One or more related findings still need classification.`,
  classify: (record: string, reported: string) =>
    `Classify ${record}${reported && `: ${reported}`}. This assessment can be completed.`,
  findings: (names: string, count: number) =>
    `${count === 1 ? 'Finding' : 'Findings'} concerned: ${names}.`,
  /** Without a cause. The response does not say which of the two it is, so both are named. */
  findingsOnly:
    'The classification can change how this is evaluated, or whether an investigation is suggested for it.',
  choices: (labels: string) => `Choices in the form: ${labels}.`,
  link: 'Go to this record',
  onCard: 'One or more related findings still need classification.',
} as const;
/** A recorded result that does not meet a condition of the cause (FAR-115). */
export const M34 = (result: string) => `${result} is recorded. It does not support this cause.`;
export const M34_NOTE = 'This does not count as evidence against the cause.';

/** Causes that are only to consider (FAR-113, DR-042). */
export const TO_CONSIDER = {
  card: 'To consider only. Recorded information points to this cause, but does not establish it.',
  only: 'This version can only raise this cause for consideration.',
  basis: 'What points to it',
  others: 'Other connected records:',
} as const;

/** M36 to M38: which criteria were used. The limit of 18 years is never attributed to a source. */
export const M36 = (partner: string) =>
  `The age decides which PCOS criteria apply. No usable age is recorded for the ${partner}, so PCOS is at most to consider.`;
export const M37 = (age: string, ovariesRecorded: boolean) =>
  `The criteria for adolescents are used, because the recorded age is ${age}: androgen excess and ovulatory dysfunction must both be present. ${ovariesRecorded ? 'Polycystic ovaries are recorded, but do not count. ' : ''}The limit of 18 years is a convention of this application, not of the cited source. This does not exclude PCOS.`;
export const M38 = (age: string) =>
  `The criteria for adults are used, because the recorded age is ${age}: two of three features. The limit of 18 years is a convention of this application, not of the cited source.`;
const NUMBERS = ['none', 'one', 'two', 'three'];
const inWords = (count: number) => NUMBERS[count] ?? String(count);
const upperFirst = (text: string) => text.charAt(0).toUpperCase() + text.slice(1);
/** The state of a counted criterion. The number describes the criterion and is no score (DR-040). */
export const CRITERION = {
  heading: 'Features of this cause',
  /** In words, as in the approved example (Explainability Section 3.9). */
  count: (present: number, all: number, required: number | null) =>
    `${upperFirst(inWords(present))} of ${inWords(all)} features${required === null ? '' : `; ${inWords(required)} are required`}.`,
  notExcluded: 'Other causes are not excluded.',
  /** M24 on the same card says that this does not exclude the cause (CCR-005). */
  notMet: 'Criteria not met on the recorded findings.',
  present: 'Present',
  absent: 'Absent',
  open: 'Open',
  cannotCount: 'Cannot be counted with this information',
  notCounted: 'Does not count at the recorded age',
  openNote:
    'Open means that the recorded information does not settle the feature. It is not an absent feature.',
  unsettled: 'no recorded information settles it',
} as const;
/** A group of findings that counts as one feature. The graph describes it, but gives it no name. */
export const FEATURE_GROUPS: Readonly<Record<string, string>> = {
  LG001: 'Androgen excess (excess hair growth or raised testosterone, counted as one feature)',
};
export const FEATURE_GROUP = 'A group of findings, counted as one feature';

/** The returned comparison with the entered range (amendment, Section 2.3). Never Normal or Raised. */
export const POSITIONS: Readonly<
  Record<Exclude<RangeComparison['position'], 'NOT_COMPARED'>, string>
> = {
  BELOW: 'Below reference range',
  WITHIN: 'Within reference range',
  ABOVE: 'Above reference range',
  NOT_ABOVE_UPPER: 'Not above the entered upper limit',
  NOT_BELOW_LOWER: 'Not below the entered lower limit',
};
const NUMBER_IS: Readonly<Record<Exclude<RangeComparison['position'], 'NOT_COMPARED'>, string>> = {
  BELOW: 'below the entered range',
  WITHIN: 'within the entered range',
  ABOVE: 'above the entered range',
  NOT_ABOVE_UPPER: 'not above the entered upper limit',
  NOT_BELOW_LOWER: 'not below the entered lower limit',
};
export const RANGE_USED =
  'The comparison with the entered range was used, because no classification is recorded.';
export const RANGE_DIFFERS = (
  label: string,
  position: Exclude<RangeComparison['position'], 'NOT_COMPARED'>,
) =>
  `You classified this as ${label}. The number is ${NUMBER_IS[position]}. Your classification is used.`;
export const RANGE_LIMITS =
  'A comparison is not a diagnosis. The entered range may not fit the cycle day or the age.';
/** `NOT_POSITIVE` has no text, because the state of the record already says it. */
export const NOT_COMPARED: Readonly<Record<string, string>> = {
  NO_RANGE: 'Not compared: no reference range is entered.',
  NO_UNIT: 'Not compared: no unit is entered for the result.',
  UNITS_DIFFER: 'Not compared: the result and the range have different units.',
  NOT_A_SINGLE_NUMBER: 'Not compared: the result is not a single number.',
  LIMITS_REVERSED: 'Not compared: the lower limit is above the upper limit.',
};
/** The remark about a number that the reason above already states. */
export const SAME_AS_REASON: Readonly<Record<string, string>> = {
  NO_RANGE: 'NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED',
  NO_UNIT: 'NUMERIC_UNIT_NOT_SUPPLIED',
  UNITS_DIFFER: 'REFERENCE_RANGE_UNIT_DIFFERS',
};

/**
 * A record that completes the condition of another one, such as FSH beside estradiol. This is also
 * true if the record is not classified yet, so that M9 can stand beside it.
 */
export const JOINT_USE = (causes: string) =>
  `Recorded. The evaluation of ${causes} also depends on this record, together with other records.`;

/** A condition of a possible cause that was not met or not settled (FAR-021, FAR-022). */
export const UNMET: Readonly<
  Record<Exclude<Outcome, 'SATISFIED' | 'UNSUPPORTED'>, (finding: string, cause: string) => string>
> = {
  NOT_SATISFIED: (finding, cause) =>
    `${finding}: the recorded information does not meet the condition for supporting ${cause}.`,
  INDETERMINATE: (finding, cause) =>
    `${finding}: It could not be determined whether the recorded information supports ${cause}.`,
  NOT_EVALUABLE: (finding, cause) =>
    `${finding}: The application cannot currently assess whether this information supports ${cause}.`,
};
/** The same for a cause that this version can only raise for consideration (DR-042). */
export const UNMET_CONSIDERATION: typeof UNMET = {
  NOT_SATISFIED: (finding, cause) =>
    `${finding}: the recorded information does not meet the condition for considering ${cause}.`,
  INDETERMINATE: (finding, cause) =>
    `${finding}: It could not be determined whether the recorded information points to ${cause}.`,
  NOT_EVALUABLE: (finding, cause) =>
    `${finding}: The application cannot currently assess whether this information points to ${cause}.`,
};
export const NOT_ASSESSED_HERE =
  'Some related information cannot be evaluated by this version. See the detail.';

/** Approved labels of Section 33, for “Reference details” only (FAR-030). */
export const OUTCOMES: Readonly<Record<Outcome, string>> = {
  SATISFIED: 'Condition met',
  NOT_SATISFIED: 'Condition not met',
  INDETERMINATE: 'Could not be determined',
  NOT_EVALUABLE: 'Cannot currently be assessed',
  UNSUPPORTED: 'Not evaluated: outside what this version supports',
};

/** The sixth label of Section 33, for a relationship without an outcome. */
export const OUTCOME_NOT_REACHED = 'Not reached';

/** Stand only in “Reference details” when no combination is returned (FAR-080, FAR-109). */
export const SECONDARY_COVERAGE_LIMITATIONS: readonly string[] = [
  'GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY',
  'NO_COMPLETE_COVERAGE_COMBINATION',
];

/** Fixed wording for the 25 limitation codes of Section 38.1. */
export const LIMITATIONS: Readonly<Record<string, string>> = {
  PROVISIONAL_DECISION_SUPPORT_ONLY:
    'Provisional. This supports the doctor’s decision and is not a diagnosis.',
  EVIDENCE_SOURCES_NOT_OPENED: 'The application did not open or check the cited sources.',
  NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION:
    'No approved classification of how certain the evidence is exists in this version.',
  INPUT_UNMAPPED: I1,
  INPUT_OUT_OF_CONTRACT: W8,
  SUBJECT_UNRESOLVED: 'It is not established whom this record concerns, so it was not used.',
  INFORMATION_NOT_ESTABLISHED: 'This record establishes no finding.',
  RELATIONSHIP_INDETERMINATE: 'This could not be determined.',
  RELATIONSHIP_UNSUPPORTED: 'This version cannot evaluate this.',
  RELATIONSHIP_NOT_EVALUABLE: 'The application cannot currently assess this.',
  DIFFERING_RECORDS_INDETERMINATE:
    'The records differ from one another, so this could not be determined.',
  GROUP_MEMBER_NOT_REACHED: 'Part of this group of relationships was not reached.',
  EVIDENCE_METADATA_INCOMPLETE: 'The citation is incomplete.',
  SOURCE_NOT_REGISTERED: 'This source is not in the source registry.',
  SOURCE_REGISTRY_ENTRY_INCOMPLETE: 'The registry entry of this source is incomplete.',
  SOURCE_LOCATION_NOT_RECORDED: 'No location is recorded for this source.',
  APPLICABILITY_UNKNOWN: 'It is not established whether this investigation applies.',
  PERFORMANCE_UNKNOWN: 'It is not established whether this investigation was performed.',
  REPORT_UNAVAILABLE: 'The report cannot be accessed.',
  RESULT_INTERPRETATION_NOT_APPROVED:
    'A result is recorded, but this version does not interpret it.',
  TIMING_NOT_RECORDED:
    'No structured time is recorded. A date entered as context is kept as text and is not evaluated.',
  NOT_AN_INSTRUCTION_TO_ORDER: 'This is not an instruction to order the investigation.',
  GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY:
    'These options reflect the investigations associated with the questions that remain open. They do not identify which tests are right for the patient.',
  TARGET_WITHOUT_APPROVED_INVESTIGATION: M2,
  NO_COMPLETE_COVERAGE_COMBINATION:
    'No combination of the recorded investigations covers all open questions for which this version can name an investigation.',
};

export function limitationText(code: string): string {
  return isKnownLimitation(code)
    ? LIMITATIONS[code]
    : 'An additional limitation was returned. Its code is in “Reference details”.';
}

export function isKnownLimitation(code: string): boolean {
  return Object.hasOwn(LIMITATIONS, code);
}

const ISSUES: Readonly<Record<string, string>> = {
  NUMERIC_UNIT_NOT_SUPPLIED: 'No unit was entered.',
  NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED: 'No reference range was entered.',
  REFERENCE_RANGE_UNIT_DIFFERS:
    'The unit of the value and the unit of the range are written differently.',
};

/** Shown for a laboratory result only (FAR-111). */
export function isNumberNote(code: string): boolean {
  return Object.hasOwn(ISSUES, code);
}

export function issueText(code: string): string {
  return ISSUES[code] ?? `Additional note about this record (${code}).`;
}

const counted = (count: number, one: string, more: string) =>
  `${count} ${count === 1 ? one : more}`;

/** The heading of a closed section: only the numbers of what it shows (CFC-043). */
export const SECTION_SUMMARY = (
  supported: number,
  toConsider: number,
  toClassify: number,
  suggested: number,
) =>
  [
    counted(supported, 'supported cause', 'supported causes'),
    counted(toConsider, 'cause to consider', 'causes to consider'),
    counted(toClassify, 'entry to classify', 'entries to classify'),
    counted(suggested, 'suggested investigation', 'suggested investigations'),
  ].join(', ') + '.';

/**
 * The name and the purpose of each group (CFC-060). `closed` is said only while the group is
 * closed, so that its names alone are not misunderstood (CFC-064). Open, its entries say it.
 */
export const GROUPS: Readonly<
  Record<
    ResultGroupKey,
    { readonly heading: string; readonly purpose?: string; readonly closed?: string }
  >
> = {
  supported: {
    heading: 'Supported causes',
    purpose:
      'Possible causes supported by the recorded information. They are provisional and not a diagnosis.',
  },
  consider: {
    heading: 'Causes to consider',
    purpose: 'Recorded information points to these causes, but does not establish them.',
  },
  classify: {
    heading: 'Entries to classify',
    purpose: 'These entries need a classification before they can be evaluated.',
  },
  suggested: {
    heading: 'Suggested investigations',
    purpose: M31_DECISION,
  },
  causes: {
    heading: 'Other causes',
    closed:
      'Related to the recorded information, but not supported by it in this section. This does not exclude them.',
  },
  derived: {
    heading: 'Findings the application concluded from the records',
    closed: 'These are not recorded findings and not diagnoses.',
  },
  questions: {
    heading: OPEN_QUESTIONS,
    closed: 'These questions are not settled by the recorded information. They are not findings.',
  },
  missing: {
    heading: 'Missing or uncertain information',
    closed: 'These records establish no finding. They are not treated as normal or negative.',
  },
  investigations: {
    heading: 'Other investigations',
    closed: 'Each is linked to a question of this assessment. None of them is outstanding.',
  },
  workup: {
    heading: 'Basic work-up without a record',
    closed: WORKUP_OVERVIEW,
  },
  guidelines: {
    heading: 'Where guidelines differ',
    purpose:
      'These notes are information. They change no result and are not suggestions to order a test.',
  },
  other: { heading: 'Other recorded information' },
};

/** A closed section with a limitation that needs attention says so (CFC-047). */
export const CONTAINS_LIMITATIONS = 'Contains limitations.';
