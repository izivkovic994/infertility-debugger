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
 * is entered (Section 19.5).
 */
export type Control = 'choice' | 'age' | 'duration' | 'entry';

/** What the form of a field without investigation questions asks (UX amendment, Section 7.3). */
export interface InputForm {
  readonly control: Control;
  readonly entryLabel: string;
  /** The answers offered for a new record. */
  readonly answers: readonly InformationState[];
  /** Answers that are rarely needed, under “More”. */
  readonly more: readonly InformationState[];
  readonly unit: 'none' | 'optional' | 'years' | 'duration';
  readonly range: boolean;
  /** Otherwise the origin is asked under “Source and details” (Section 22). */
  readonly originInForm: boolean;
}

export const AGE_KEY = 'person.age';
export const BODY_WEIGHT_KEY = 'context.body_weight';
export const DURATION_UNITS: readonly string[] = ['months', 'years'];

const ORIGIN_IN_FORM: readonly string[] = [
  'symptom.acne',
  'symptom.hirsutism',
  'symptom.galactorrhea',
  'test.pregnancy_result',
  'assessment.antral_follicle_count',
  'imaging.pcom_report',
  'imaging.uterine_structural_report',
  BODY_WEIGHT_KEY,
];
const ENTRY_LABELS: Readonly<Record<string, string>> = {
  [AGE_KEY]: 'Age in years',
  [TRYING_DURATION_KEY]: 'Number',
  [BODY_WEIGHT_KEY]: 'Information as reported',
  [OTHER_INFORMATION_KEY]: 'Information, in your own words',
  'context.reported_diet_exercise_training': 'Description',
  'history.menstrual_pattern': 'Details as reported',
  'imaging.pcom_report': 'Report text (optional)',
  'imaging.uterine_structural_report': 'Report text',
};

export function inputForm(input: InputDefinition): InputForm {
  if (isInvestigation(input)) throw new Error('An investigation has its own form');
  const { key } = input;
  const laboratory = key.startsWith('lab.');
  const control: Control = input.allowsNegative
    ? 'choice'
    : key === AGE_KEY
      ? 'age'
      : key === TRYING_DURATION_KEY
        ? 'duration'
        : 'entry';
  return {
    control,
    entryLabel:
      ENTRY_LABELS[key] ??
      (input.allowsNegative ? 'Details, in your own words (optional)' : 'Result as reported'),
    ...answers(input, control),
    unit:
      control === 'age'
        ? 'years'
        : control === 'duration'
          ? 'duration'
          : laboratory || key === BODY_WEIGHT_KEY
            ? 'optional'
            : 'none',
    range: laboratory,
    originInForm: laboratory || ORIGIN_IN_FORM.includes(key),
  };
}

function answers(input: InputDefinition, control: Control): Pick<InputForm, 'answers' | 'more'> {
  if (control === 'age') return { answers: [], more: [] };
  if (control === 'duration' || input.key === BODY_WEIGHT_KEY) {
    return { answers: ['UNKNOWN'], more: [] };
  }
  if (input.key === OTHER_INFORMATION_KEY) {
    return { answers: ['UNKNOWN', 'NOT_ASSESSED'], more: [] };
  }
  const more: InformationState[] = ['NOT_APPLICABLE'];
  if (control === 'choice') {
    return { answers: ['POSITIVE', 'NEGATIVE', 'UNKNOWN', 'NOT_ASSESSED'], more };
  }
  return {
    answers: isTest(input) ? ['NOT_ASSESSED', 'UNKNOWN'] : ['UNKNOWN', 'NOT_ASSESSED'],
    more,
  };
}

/** Something was entered or classified. What it says is never read. */
export function hasContent({ entry, classification }: RecordContent): boolean {
  return entry.trim() !== '' || classification !== null;
}

/**
 * The state after the doctor changed the entry or the classification of a field without a choice of
 * its own. It says only that something was recorded, or it is the state from before the change.
 */
export function stateFromContent(
  content: RecordContent,
  initial: RecordContent,
): InformationState | null {
  const unchanged =
    content.entry === initial.entry && content.classification === initial.classification;
  if (unchanged) return initial.state;
  if (hasContent(content)) return 'POSITIVE';
  return hasContent(initial) ? null : initial.state;
}
