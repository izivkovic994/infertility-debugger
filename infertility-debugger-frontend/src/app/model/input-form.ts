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
export type Control = 'choice' | 'age' | 'duration' | 'entry' | 'investigation';

/** What the form of a field asks (UX amendment, Section 7.3). */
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
  const { key } = input;
  const laboratory = key.startsWith('lab.');
  const control: Control = isInvestigation(input)
    ? 'investigation'
    : input.allowsNegative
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
      (control === 'investigation'
        ? 'What was the result?'
        : control === 'choice'
          ? 'Details, in your own words (optional)'
          : 'Result as reported'),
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
  if (control === 'age' || control === 'investigation') return { answers: [], more: [] };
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

/**
 * The state of an investigation record. It describes only the result, and never answers whether the
 * investigation applies or was performed (Section 24.1). An existing record keeps its state until
 * one of the three answers it depends on is changed.
 */
export function stateFromAnswers(
  content: RecordContent,
  previous: RecordContent | null,
): InformationState | null {
  const { applicability, performance, availability, entry } = content;
  const unchanged =
    previous !== null &&
    applicability === previous.applicability &&
    performance === previous.performance &&
    entry === previous.entry;
  if (unchanged) return previous.state;
  if (applicability === 'KNOWN_NOT_APPLICABLE') return 'NOT_APPLICABLE';
  if (performance === 'NOT_PERFORMED') return 'NOT_ASSESSED';
  if (entry.trim()) return 'POSITIVE';
  return applicability || performance || availability ? 'MISSING_NOT_RECORDED' : null;
}
