import type { InputDefinition } from './input-catalog';
import { inputDefinition, isInvestigation, isTest, PROGESTERONE_KEY } from './input-catalog';

export type InformationState =
  'POSITIVE' | 'NEGATIVE' | 'UNKNOWN' | 'MISSING_NOT_RECORDED' | 'NOT_ASSESSED' | 'NOT_APPLICABLE';
export type Origin =
  | 'PATIENT_REPORTED'
  | 'CLINICIAN_OBSERVED'
  | 'LABORATORY_REPORTED'
  | 'IMAGING_REPORTED'
  | 'INVESTIGATION_REPORTED'
  | 'OTHER'
  | 'UNRESOLVED';
export type Applicability = 'APPLICABLE' | 'KNOWN_NOT_APPLICABLE' | 'UNKNOWN';
export type Performance = 'PERFORMED' | 'NOT_PERFORMED' | 'UNKNOWN';
export type ResultAvailability =
  'AVAILABLE' | 'REPORT_UNAVAILABLE' | 'NO_RESULT_RECORD' | 'UNKNOWN';
export type Comparator = 'LESS_THAN' | 'MORE_THAN';

/** The three fixed subjects of a case (FWF-030). */
export type PersonKey = 'female' | 'male';
export type SubjectKey = PersonKey | 'couple';
export type InternalPartner = 'PARTNER_ONE' | 'PARTNER_TWO';
export type InternalSubject = InternalPartner | 'COUPLE' | 'UNRESOLVED';

/** Everything a doctor can enter in one record. Empty text and `null` mean "not answered". */
export interface RecordContent {
  readonly state: InformationState | null;
  /** The number or the text of the answer, exactly as entered. */
  readonly entry: string;
  /** `null` for exactly the entered number. */
  readonly comparator: Comparator | null;
  readonly unit: string;
  readonly rangeLow: string;
  readonly rangeHigh: string;
  readonly rangeUnit: string;
  readonly shortestCycle: string;
  readonly longestCycle: string;
  readonly classification: string | null;
  readonly classificationOrigin: Origin | null;
  /** What the doctor wants to add in words. It never sets an answer (CFC-012). */
  readonly description: string;
  readonly origin: Origin | null;
  readonly sourceDescription: string;
  readonly context: string;
  readonly applicability: Applicability | null;
  readonly performance: Performance | null;
  readonly availability: ResultAvailability | null;
}

export interface CaseRecord extends RecordContent {
  readonly id: string;
  readonly concept: string;
  readonly subject: SubjectKey;
}

export interface CurrentCase {
  readonly caseId: string;
  /** The name and the text of a loaded case. They are shown and never sent (CFC-033). */
  readonly title?: string;
  readonly description?: string;
  readonly records: readonly CaseRecord[];
}

export function emptyContent(): RecordContent {
  return {
    state: null,
    entry: '',
    comparator: null,
    unit: '',
    rangeLow: '',
    rangeHigh: '',
    rangeUnit: '',
    shortestCycle: '',
    longestCycle: '',
    classification: null,
    classificationOrigin: null,
    description: '',
    origin: null,
    sourceDescription: '',
    context: '',
    applicability: null,
    performance: null,
    availability: null,
  };
}

export const SUBJECTS: readonly SubjectKey[] = ['female', 'male', 'couple'];

const SUBJECT_LABELS: Readonly<Record<SubjectKey, string>> = {
  female: 'Female partner',
  male: 'Male partner',
  couple: 'Couple',
};

/** The only place that relates a subject to the neutral identifiers of the API (FWF-034). */
const INTERNAL_SUBJECTS: Readonly<Record<SubjectKey, InternalSubject>> = {
  female: 'PARTNER_ONE',
  male: 'PARTNER_TWO',
  couple: 'COUPLE',
};

export function subjectLabel(subject: SubjectKey): string {
  return SUBJECT_LABELS[subject];
}

export function internalSubject(subject: SubjectKey): InternalSubject {
  return INTERNAL_SUBJECTS[subject];
}

export function subjectKey(internal: InternalSubject): SubjectKey {
  const subject = SUBJECTS.find((key) => INTERNAL_SUBJECTS[key] === internal);
  if (!subject) throw new Error('The response names a subject that was not submitted');
  return subject;
}

/** Whether the input is offered in this section (Section 18). */
export function permitsSubject(input: InputDefinition, subject: SubjectKey): boolean {
  switch (input.section) {
    case 'FEMALE':
      return subject === 'female';
    case 'MALE':
      return subject === 'male';
    case 'EITHER_PERSON':
      return subject !== 'couple';
    case 'COUPLE':
      return subject === 'couple';
    case 'ANY':
      return true;
  }
}

const SHARED_STATES = {
  UNKNOWN: 'Unknown',
  MISSING_NOT_RECORDED: 'Nothing recorded',
  NOT_ASSESSED: 'Not assessed',
  NOT_APPLICABLE: 'Not applicable',
} as const;

const STATE_LABELS = {
  finding: { POSITIVE: 'Yes', NEGATIVE: 'No', ...SHARED_STATES },
  morphology: { ...SHARED_STATES, POSITIVE: 'Present', NEGATIVE: 'Absent', UNKNOWN: 'Unclear' },
  result: { POSITIVE: 'Recorded', NEGATIVE: '', ...SHARED_STATES },
  information: { POSITIVE: 'Recorded', NEGATIVE: '', ...SHARED_STATES },
  pregnancy: { POSITIVE: 'Positive', NEGATIVE: 'Negative', ...SHARED_STATES },
} as const;

export function stateLabel(input: InputDefinition, state: InformationState): string {
  if (state === 'NOT_ASSESSED' && isTest(input)) return 'Not tested';
  if (state === 'MISSING_NOT_RECORDED' && isInvestigation(input)) return 'No result recorded';
  return STATE_LABELS[input.wording][state];
}

export type Option<T extends string = string> = readonly [value: T, label: string];

export const ORIGINS: readonly Option<Origin>[] = [
  ['PATIENT_REPORTED', 'Reported by the patient'],
  ['CLINICIAN_OBSERVED', 'Observed by a clinician'],
  ['LABORATORY_REPORTED', 'Laboratory report'],
  ['IMAGING_REPORTED', 'Imaging report'],
  ['INVESTIGATION_REPORTED', 'Report of another investigation'],
  ['OTHER', 'Other'],
  ['UNRESOLVED', 'Not established'],
];
export const MENSTRUAL_CLASSES: readonly Option[] = [
  ['OLIGOMENORRHEA', 'Oligomenorrhea'],
  ['AMENORRHEA', 'Amenorrhea'],
  ['REGULAR', 'Regular'],
  ['IRREGULAR', 'Irregular'],
  ['OTHER_OR_AMBIGUOUS', 'Other or ambiguous'],
];
export const LAB_CLASSES: readonly Option[] = [
  ['LOW', 'Low'],
  ['NORMAL', 'Normal'],
  ['RAISED', 'Raised'],
];
/** The choices of the other inputs (Section 20.2; guided input amendment). Unclear is an answer. */
const DESCRIBED_CLASSES: Readonly<Record<string, readonly Option[]>> = {
  'investigation.tubal_patency_assessment': [
    ['OPEN', 'Open'],
    ['ONE_SIDE_BLOCKED', 'One side blocked'],
    ['BOTH_SIDES_BLOCKED', 'Both sides blocked'],
    ['UNCLEAR', 'Unclear'],
  ],
  'investigation.semen_analysis': [
    ['WITHIN_WHO_REFERENCE', 'Within the WHO reference'],
    ['OUTSIDE_WHO_REFERENCE', 'Outside the WHO reference'],
    ['UNCLEAR', 'Unclear'],
  ],
  'imaging.uterine_structural_report': [
    ['AFFECTS_CAVITY', 'Affects the cavity'],
    ['DOES_NOT_AFFECT_CAVITY', 'Does not affect the cavity'],
    ['UNCLEAR', 'Unclear'],
  ],
  [PROGESTERONE_KEY]: [
    ['CONFIRMS_OVULATION', 'Confirms ovulation'],
    ['DOES_NOT_ESTABLISH_OVULATION', 'Does not establish ovulation'],
    ['UNCLEAR', 'Unclear'],
  ],
  'context.weight_change': [
    ['LOSS', 'Loss'],
    ['GAIN', 'Gain'],
    ['STABLE', 'Stable'],
  ],
};
export const COMPARATORS: readonly Option<Comparator>[] = [
  ['LESS_THAN', 'Less than'],
  ['MORE_THAN', 'More than'],
];
export const APPLICABILITY: readonly Option<Applicability>[] = [
  ['APPLICABLE', 'Applicable'],
  ['KNOWN_NOT_APPLICABLE', 'Not applicable'],
  ['UNKNOWN', 'Unknown'],
];
export const PERFORMANCE: readonly Option<Performance>[] = [
  ['PERFORMED', 'Performed'],
  ['NOT_PERFORMED', 'Not performed'],
  ['UNKNOWN', 'Unknown'],
];
export const AVAILABILITY: readonly Option<ResultAvailability>[] = [
  ['AVAILABLE', 'Report available'],
  ['REPORT_UNAVAILABLE', 'Report exists but cannot be accessed'],
  ['NO_RESULT_RECORD', 'No result record'],
  ['UNKNOWN', 'Unknown'],
];

export function optionLabel(
  options: readonly Option[],
  value: string | null,
  none: string,
): string {
  return options.find(([key]) => key === value)?.[1] ?? none;
}

export function classificationOptions(input: InputDefinition): readonly Option[] {
  if (input.entry === 'cycle') return MENSTRUAL_CLASSES;
  return input.classifiable ? LAB_CLASSES : (DESCRIBED_CLASSES[input.key] ?? []);
}

export function classificationLabel(record: CaseRecord): string {
  const options = classificationOptions(inputDefinition(record.concept));
  return optionLabel(options, record.classification, 'Not classified');
}

export function rangeSummary(record: RecordContent): string {
  const parts = [
    record.rangeLow && `lower limit ${record.rangeLow}`,
    record.rangeHigh && `upper limit ${record.rangeHigh}`,
    record.rangeUnit && `unit ${record.rangeUnit}`,
  ];
  return parts.filter(Boolean).join('; ');
}

/**
 * A result is reported, but the choice that the application needs is missing. No evaluation needs
 * the choice of progesterone, so it is not missed there.
 */
export function isNotClassified(record: CaseRecord): boolean {
  return (
    record.state === 'POSITIVE' &&
    !record.classification &&
    record.concept !== PROGESTERONE_KEY &&
    classificationOptions(inputDefinition(record.concept)).length > 0
  );
}
