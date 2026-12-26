import type { InformationState, RecordContent } from './case';
import type { InputDefinition } from './input-catalog';
import {
  isInvestigation,
  isTest,
  OTHER_INFORMATION_KEY,
  TRYING_DURATION_KEY,
} from './input-catalog';

/**
 * How the state of a record comes about: the doctor chooses it, or the form sets it when something
 * is entered (Section 19.5) or answered about an investigation (Section 24.1).
 */
export type Control = 'choice' | 'entry' | 'investigation';

/** What the form of a field asks (guided input amendment, Section 4). */
export interface InputForm {
  readonly control: Control;
  /** The label of the number or the text, if the field has one. */
  readonly entryLabel: string;
  /** The answers offered for a new record. */
  readonly answers: readonly InformationState[];
  readonly note: boolean;
  /** Otherwise the origin is asked under “Source and details” (Section 22). */
  readonly originInForm: boolean;
}

export const AGE_KEY = 'person.age';

const ORIGIN_IN_FORM: readonly string[] = [
  'symptom.acne',
  'symptom.hirsutism',
  'symptom.galactorrhea',
  'test.pregnancy_result',
  'assessment.antral_follicle_count',
  'imaging.pcom_report',
  'imaging.uterine_structural_report',
  'context.bmi',
  'context.weight',
  'context.weight_change',
];
const ENTRY_LABELS: Readonly<Record<string, string>> = {
  [AGE_KEY]: 'Age in years',
  [TRYING_DURATION_KEY]: 'Number',
  [OTHER_INFORMATION_KEY]: 'Information, in your own words',
  'context.reported_diet_exercise_training': 'Description',
  'context.bmi': 'BMI in kg/m²',
  'context.weight': 'Weight',
  'assessment.antral_follicle_count': 'Number of follicles',
};
/** The only inputs that can fail to apply to a person, apart from an investigation. */
const MAY_NOT_APPLY: readonly string[] = ['symptom.dysmenorrhea', 'symptom.deep_dyspareunia'];
const WITHOUT_UNKNOWN: readonly string[] = [
  AGE_KEY,
  OTHER_INFORMATION_KEY,
  'context.reported_diet_exercise_training',
  'imaging.uterine_structural_report',
];

export function inputForm(input: InputDefinition): InputForm {
  const { key, entry } = input;
  const control: Control = isInvestigation(input)
    ? 'investigation'
    : entry === 'state'
      ? 'choice'
      : 'entry';
  return {
    control,
    entryLabel: ENTRY_LABELS[key] ?? 'Number',
    answers: answers(input, control),
    note:
      ['state', 'choice', 'cycle'].includes(entry) || key === 'assessment.antral_follicle_count',
    originInForm: entry === 'laboratory' || ORIGIN_IN_FORM.includes(key),
  };
}

function answers(input: InputDefinition, control: Control): readonly InformationState[] {
  if (control === 'investigation' || WITHOUT_UNKNOWN.includes(input.key)) return [];
  if (control === 'choice') {
    const further: InformationState[] = MAY_NOT_APPLY.includes(input.key) ? ['NOT_APPLICABLE'] : [];
    return ['POSITIVE', 'NEGATIVE', 'UNKNOWN', ...further];
  }
  return isTest(input) ? ['NOT_ASSESSED', 'UNKNOWN'] : ['UNKNOWN'];
}

/** What makes the state of a record without a choice of its own. A note does not (GDI-002). */
const CONTENT = ['entry', 'classification', 'shortestCycle', 'longestCycle'] as const;

/** Something was entered or classified, or the source says something. What it says is never read. */
export function hasContent(content: RecordContent): boolean {
  return CONTENT.some((field) => content[field]) || content.originalWording !== '';
}

export function sameContent(content: RecordContent, other: RecordContent): boolean {
  return CONTENT.every((field) => content[field] === other[field]);
}

/**
 * The state after the doctor changed the entry or the classification of a field without a choice of
 * its own. It says only that something was recorded, or it is the state from before the change.
 */
export function stateFromContent(
  content: RecordContent,
  initial: RecordContent,
): InformationState | null {
  if (sameContent(content, initial)) return initial.state;
  if (hasContent(content)) return 'POSITIVE';
  return hasContent(initial) ? null : initial.state;
}

/**
 * The state of an investigation record. It describes only the result, and never answers whether the
 * investigation applies or was performed (Section 24.1). An existing record keeps its state until
 * one of the answers it depends on is changed.
 */
export function stateFromAnswers(
  content: RecordContent,
  previous: RecordContent | null,
): InformationState | null {
  const { applicability, performance, availability } = content;
  const unchanged =
    previous !== null &&
    applicability === previous.applicability &&
    performance === previous.performance &&
    sameContent(content, previous);
  if (unchanged) return previous.state;
  if (applicability === 'KNOWN_NOT_APPLICABLE') return 'NOT_APPLICABLE';
  if (performance === 'NOT_PERFORMED') return 'NOT_ASSESSED';
  if (hasContent(content)) return 'POSITIVE';
  return applicability || performance || availability ? 'MISSING_NOT_RECORDED' : null;
}
