import type {
  Applicability,
  CaseRecord,
  Comparator,
  InformationState,
  Origin,
  Performance,
  RecordContent,
  ResultAvailability,
  SubjectKey,
} from './case';
import { emptyContent, SUBJECTS } from './case';
import type { InputDefinition, Wording } from './input-catalog';
import { inputDefinition, isInvestigation } from './input-catalog';
import { inputForm, stateFromAnswers } from './input-form';

/**
 * One record of a case file, as `case-file.schema.json` defines it. A property that is not there
 * was not answered. It is never read as normal, negative or unknown (CFC-020).
 */
export interface CaseFileRecord {
  readonly input: string;
  readonly answer?: string;
  /** The choice, where the doctor also answered “Unknown”. Otherwise it is the answer. */
  readonly classification?: string;
  readonly value?: string;
  readonly comparison?: Comparator;
  readonly unit?: string;
  readonly range?: { readonly low?: string; readonly high?: string; readonly unit?: string };
  readonly shortestCycleDays?: string;
  readonly longestCycleDays?: string;
  readonly applies?: YesNo;
  readonly performed?: YesNo;
  readonly report?: ResultAvailability;
  readonly origin?: Origin;
  readonly source?: string;
  readonly method?: string;
  readonly answerOrigin?: Origin;
  readonly description?: string;
}

export interface CaseFile extends Readonly<Record<SubjectKey, readonly CaseFileRecord[]>> {
  readonly formatVersion: 1;
  readonly title: string;
  /** The text about the whole case. For a vignette it is the unchanged text of the assignment. */
  readonly description?: string;
}

type YesNo = 'YES' | 'NO' | 'UNKNOWN';
type Codes<T extends string> = readonly (readonly [value: T, code: string])[];

const FINDING: Codes<InformationState> = [
  ['POSITIVE', 'YES'],
  ['NEGATIVE', 'NO'],
  ['UNKNOWN', 'UNKNOWN'],
  ['NOT_APPLICABLE', 'NOT_APPLICABLE'],
];
/** The answers of an input that is answered by its state, in the words of the form. */
const STATE_ANSWERS: Readonly<Partial<Record<Wording, Codes<InformationState>>>> = {
  finding: FINDING,
  morphology: [
    ['POSITIVE', 'PRESENT'],
    ['NEGATIVE', 'ABSENT'],
    ['UNKNOWN', 'UNCLEAR'],
  ],
  pregnancy: [
    ['POSITIVE', 'POSITIVE'],
    ['NEGATIVE', 'NEGATIVE'],
    ['UNKNOWN', 'UNKNOWN'],
  ],
};
/** The answers that stand in place of a result. A recorded result has no such answer. */
const WITHOUT_RESULT: Codes<InformationState> = [
  ['UNKNOWN', 'UNKNOWN'],
  ['NOT_ASSESSED', 'NOT_TESTED'],
];
const APPLIES: Codes<Applicability> = [
  ['APPLICABLE', 'YES'],
  ['KNOWN_NOT_APPLICABLE', 'NO'],
  ['UNKNOWN', 'UNKNOWN'],
];
const PERFORMED: Codes<Performance> = [
  ['PERFORMED', 'YES'],
  ['NOT_PERFORMED', 'NO'],
  ['UNKNOWN', 'UNKNOWN'],
];

/** The only place that writes the structure of a case file (CFC-023). */
export function toCaseFile(
  title: string,
  description: string,
  records: readonly CaseRecord[],
): CaseFile {
  const of = (subject: SubjectKey) =>
    records.filter((record) => record.subject === subject).map(toFileRecord);
  return {
    formatVersion: 1,
    title,
    ...(description && { description }),
    female: of('female'),
    male: of('male'),
    couple: of('couple'),
  };
}

/** The only place that reads it. The records are numbered in the order of the file. */
export function caseRecords(file: CaseFile): CaseRecord[] {
  return SUBJECTS.flatMap((subject) =>
    file[subject].map((record) => ({
      ...toContent(record),
      concept: record.input,
      subject,
    })),
  ).map((record, index) => ({ ...record, id: `r${index + 1}` }));
}

function toFileRecord(record: CaseRecord): CaseFileRecord {
  const range = given({ low: record.rangeLow, high: record.rangeHigh, unit: record.rangeUnit });
  return {
    input: record.concept,
    ...given({
      ...answers(record),
      value: record.entry,
      comparison: record.comparator,
      unit: record.unit,
      range: Object.keys(range).length ? range : null,
      shortestCycleDays: record.shortestCycle,
      longestCycleDays: record.longestCycle,
      applies: code(APPLIES, record.applicability) as YesNo | null,
      performed: code(PERFORMED, record.performance) as YesNo | null,
      report: record.availability,
      origin: record.origin === 'UNRESOLVED' ? null : record.origin,
      source: record.sourceDescription,
      method: record.context,
      answerOrigin: record.classificationOrigin,
      description: record.description,
    }),
  };
}

function answers(record: CaseRecord): { answer: string | null; classification?: string | null } {
  const definition = inputDefinition(record.concept);
  const { state, classification } = record;
  // The state of an investigation follows from its other answers, so it is not an answer itself.
  if (isInvestigation(definition)) return { answer: classification };
  const codes = stateAnswers(definition);
  if (definition.entry !== 'state' && state === 'POSITIVE') return { answer: classification };
  const answer = code(codes, state);
  if (!answer) throw new Error(`The form does not offer the state of ${record.concept}`);
  return { answer, classification };
}

function toContent(record: CaseFileRecord): RecordContent {
  const definition = inputDefinition(record.input);
  const content: RecordContent = {
    ...emptyContent(),
    entry: record.value ?? '',
    comparator: record.comparison ?? null,
    unit: record.unit ?? '',
    rangeLow: record.range?.low ?? '',
    rangeHigh: record.range?.high ?? '',
    rangeUnit: record.range?.unit ?? '',
    shortestCycle: record.shortestCycleDays ?? '',
    longestCycle: record.longestCycleDays ?? '',
    applicability: decoded(APPLIES, record.applies),
    performance: decoded(PERFORMED, record.performed),
    availability: record.report ?? null,
    origin: record.origin ?? 'UNRESOLVED',
    sourceDescription: record.source ?? '',
    context: record.method ?? '',
    classificationOrigin: record.answerOrigin ?? null,
    description: record.description ?? '',
  };
  const answer = record.answer ?? null;
  if (isInvestigation(definition)) {
    const answered = { ...content, classification: answer };
    return { ...answered, state: stateFromAnswers(answered, null) ?? 'MISSING_NOT_RECORDED' };
  }
  const state = decoded(stateAnswers(definition), record.answer);
  if (definition.entry === 'state' && !state) {
    throw new Error(`${record.input} does not have this answer`);
  }
  return state
    ? { ...content, state, classification: record.classification ?? null }
    : { ...content, state: 'POSITIVE', classification: answer };
}

/** Whether the form offers this answer in place of a result, or as the state of the input. */
export function offersAnswer(definition: InputDefinition, answer: string): boolean {
  const state = decoded(stateAnswers(definition), answer);
  return state !== null && inputForm(definition).answers.includes(state);
}

/** The text of a file, readable for a person as well. */
export function caseFileText(file: CaseFile): string {
  return `${JSON.stringify(file, null, 2)}\n`;
}

const RESERVED_NAME = /^(con|prn|aux|nul|com\d|lpt\d)(\.|$)/i;

/** The title without what Windows does not allow in the name of a file. */
export function caseFileName(title: string): string {
  const name = [...title]
    .slice(0, 100)
    .join('')
    .replace(/[<>:"/\\|?*\u0000-\u001f\u007f]/g, ' ')
    .replace(/\s+/g, ' ')
    .replace(/^[. ]+|[. ]+$/g, '');
  return `${!name || RESERVED_NAME.test(name) ? `Case ${name}`.trim() : name}.case.json`;
}

function stateAnswers(definition: InputDefinition): Codes<InformationState> {
  return definition.entry === 'state'
    ? (STATE_ANSWERS[definition.wording] ?? FINDING)
    : WITHOUT_RESULT;
}

function code<T extends string>(codes: Codes<T>, value: T | null): string | null {
  return codes.find(([key]) => key === value)?.[1] ?? null;
}

function decoded<T extends string>(codes: Codes<T>, text: string | undefined): T | null {
  return codes.find(([, key]) => key === text)?.[0] ?? null;
}

/** Only what was entered or answered. */
function given<T extends object>(properties: T): { [K in keyof T]?: NonNullable<T[K]> } {
  return Object.fromEntries(
    Object.entries(properties).filter(([, value]) => value !== null && value !== ''),
  ) as { [K in keyof T]?: NonNullable<T[K]> };
}
