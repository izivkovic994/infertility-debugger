import type { InvestigationRecordConflict, InvestigationStatus, Outcome } from '../api/contract';
import { W1, W8 } from '../shared/unused-information';

/** Approved messages M1-M20, without the withdrawn M3 (frontend specification, Section 38.2). */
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
export const M11 =
  'Recorded as applicable and not performed. It is linked to this question. This is not an instruction to order it.';
export const M12 = (test: string, partner: string) =>
  `${test} is linked to this question. Does it apply to the ${partner}? This is a question, not a recommendation.`;
export const M13 =
  'The records for this investigation contradict each other. All are shown, and none is preferred.';
export const M14 = (result: string) =>
  `A related result is recorded: ${result}. It does not show that the complete investigation was performed, or that this question was assessed.`;
export const M15 = 'It is not established whether this investigation was performed.';
export const M16 =
  'Recorded as performed. This does not establish that this question was assessed.';
/** The last sentence of M16, only for a result recorded with the investigation itself. */
export const M16_RESULT =
  'This version does not interpret the result recorded with this investigation.';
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
  supportOnly: (cause: string) => `it can find support only for ${cause}.`,
  maleFactor: 'Male-factor infertility is not evaluated, even when a semen analysis is recorded.',
  notEvaluated: 'Known to the application, but not evaluated:',
  last: 'A cause that is not shown, or has no support, has not been excluded. Some causes are not covered at all.',
} as const;

/** Approved with TASK-049. */
export const CONDITIONAL_SUPPORT =
  'The support based on this record depends on this classification.';
export const SAME_RECORD = (input: string) => `The same ${input} record as above.`;

/** Approved with TASK-047. */
export const NO_INVESTIGATION_RECORD =
  'Nothing is recorded about this investigation. Whether it applies and whether it was performed are unanswered.';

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
  ['APPLICABILITY_QUESTION', 'Applicability question'],
  ['RECORD_UNCLEAR', 'Record unclear'],
  ['PERFORMED', 'Performed'],
  ['NOT_APPLICABLE', 'Not applicable'],
];
export const OPEN_QUESTIONS = 'Questions still open';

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
  INPUT_UNMAPPED: W1,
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
