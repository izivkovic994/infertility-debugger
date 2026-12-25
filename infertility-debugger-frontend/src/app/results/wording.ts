import type { InvestigationRecordConflict, InvestigationStatus, Outcome } from '../api/contract';

/** Approved messages M1-M17, without the withdrawn M3 (frontend specification, Section 38.2). */
export const M1 =
  'No investigation was suggested. This does not mean that no investigation is needed.';
export const M2 =
  'This question remains unresolved. This version has no approved investigation link for it.';
export const M4 =
  'No possible cause has graph support in this assessment. This does not exclude any cause.';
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
  'Recorded as applicable and not performed. Linked in the graph to this question. This is not an instruction to order it.';
export const M12 = (test: string, partner: string) =>
  `${test} is linked in the graph to this question. Does it apply to the ${partner}? This is a question, not a recommendation.`;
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
export const NOT_EVALUABLE = 'Not evaluable';

export const PROVISIONAL =
  'These results are provisional. They support your clinical decision and do not confirm a diagnosis.';
export const STALE = 'Does not reflect the current case';

/** Approved labels of Section 33. */
export const OUTCOMES: Readonly<Record<Outcome, string>> = {
  SATISFIED: 'Condition met',
  NOT_SATISFIED: 'Condition not met',
  INDETERMINATE: 'Could not be determined',
  NOT_EVALUABLE: 'Does not apply',
  UNSUPPORTED: 'Not evaluated: outside what this version supports',
};

/** Fixed wording for the 25 limitation codes of Section 38.1. */
export const LIMITATIONS: Readonly<Record<string, string>> = {
  PROVISIONAL_DECISION_SUPPORT_ONLY:
    'Provisional. This supports the doctor’s decision and is not a diagnosis.',
  EVIDENCE_SOURCES_NOT_OPENED: 'The application did not open or check the cited sources.',
  NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION:
    'No approved classification of how certain the evidence is exists in this version.',
  INPUT_UNMAPPED: 'This input has no approved graph mapping.',
  INPUT_OUT_OF_CONTRACT: 'This is not an approved clinical input.',
  SUBJECT_UNRESOLVED: 'It is not established whom this record concerns, so it was not used.',
  INFORMATION_NOT_ESTABLISHED: 'This record establishes no finding.',
  RELATIONSHIP_INDETERMINATE: 'This relationship could not be determined.',
  RELATIONSHIP_UNSUPPORTED:
    'This relationship is outside what this version of the application can evaluate.',
  RELATIONSHIP_NOT_EVALUABLE: 'This relationship does not apply to the recorded information.',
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
    'Coverage describes links in the knowledge graph. It does not say which tests suit the patient.',
  TARGET_WITHOUT_APPROVED_INVESTIGATION: M2,
  NO_COMPLETE_COVERAGE_COMBINATION:
    'No combination of the recorded investigations covers all open questions that have an approved link.',
};

export function limitationText(code: string): string {
  return Object.hasOwn(LIMITATIONS, code) ? LIMITATIONS[code] : `Additional limitation (${code}).`;
}

const ISSUES: Readonly<Record<string, string>> = {
  NUMERIC_UNIT_NOT_SUPPLIED: 'No unit was entered.',
  NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED: 'No reference range was entered.',
  REFERENCE_RANGE_UNIT_DIFFERS:
    'The unit of the value and the unit of the range are written differently.',
};

export function issueText(code: string): string {
  return ISSUES[code] ?? `Additional note about this record (${code}).`;
}
