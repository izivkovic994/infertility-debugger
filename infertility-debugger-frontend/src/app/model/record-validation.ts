import type { InformationState, RecordContent } from './case';
import type { InputDefinition } from './input-catalog';
import { isInvestigation, OTHER_INFORMATION_KEY } from './input-catalog';
import { DURATION_UNITS, hasContent, inputForm } from './input-form';
import { exactNumber, isAmbiguousNumber } from './numbers';

export type RecordField =
  | 'state'
  | 'entry'
  | 'unit'
  | 'rangeLow'
  | 'rangeHigh'
  | 'rangeUnit'
  | 'rangeText'
  | 'classification'
  | 'classificationOrigin'
  | 'origin'
  | 'sourceDescription'
  | 'context'
  | 'applicability'
  | 'performance'
  | 'availability'
  | 'investigation'
  | 'record';

export type FieldMessages = Partial<Record<RecordField, string>>;

const STATES_WITHOUT_VALUE: readonly (InformationState | null)[] = [
  'MISSING_NOT_RECORDED',
  'NOT_ASSESSED',
  'NOT_APPLICABLE',
];
const AMBIGUOUS =
  'This could be read as two different numbers. Please write it so that only one reading is possible, for example 1234 or 1.234.';

const NOTHING_ENTERED = 'Enter the information or choose an answer.';
const AGE_NOT_A_NUMBER = 'Enter the age as a number, in years.';
const AGE_NOT_ABOVE_ZERO = 'Enter an age greater than 0, in years.';
const DURATION_NOT_A_NUMBER = 'Enter a number, and choose months or years.';
const DURATION_WITHOUT_UNIT = 'Choose months or years.';
const CLASSIFIED_WITHOUT_RESULT =
  'A classification needs the result it describes. Enter the result, or choose Not classified.';

/**
 * The only reasons that prevent confirmation (FCI-095). Clinical plausibility is never judged. What
 * an existing record already contained never prevents it, so only changed fields are checked. The
 * doctor's own contradictory answers about an investigation do not prevent it either (FCI-039).
 */
export function confirmationProblems(
  input: InputDefinition,
  content: RecordContent,
  previous: RecordContent | null = null,
): FieldMessages {
  const problems: FieldMessages = {};
  const other = input.key === OTHER_INFORMATION_KEY;
  const investigation = isInvestigation(input);
  const kept = (...fields: (keyof RecordContent)[]) =>
    previous !== null && fields.every((field) => content[field] === previous[field]);
  if (investigation) {
    if (content.classification && !content.entry && !kept('entry', 'classification')) {
      problems.classification = CLASSIFIED_WITHOUT_RESULT;
    } else if (!content.state) problems.state = NOTHING_ENTERED;
  } else {
    Object.assign(problems, missingContent(input, content, kept));
  }
  if (input.entry === 'number') {
    for (const field of ['entry', 'rangeLow', 'rangeHigh'] as const) {
      if (!kept(field) && isAmbiguousNumber(content[field])) problems[field] = AMBIGUOUS;
    }
  }
  const hasValue = content.entry !== '' || content.classification !== null;
  if (
    !other &&
    !investigation &&
    hasValue &&
    STATES_WITHOUT_VALUE.includes(content.state) &&
    !kept('state', 'entry', 'classification')
  ) {
    problems.state =
      'This state says that there is no result or information, but a value or classification is recorded. Change the state, or remove the value and classification.';
  }
  return problems;
}

/** An entry or an answer is needed, and for an age and a duration a number (W12, Section 7.1). */
function missingContent(
  input: InputDefinition,
  content: RecordContent,
  kept: (...fields: (keyof RecordContent)[]) => boolean,
): FieldMessages {
  const { control } = inputForm(input);
  const { entry, state, unit } = content;
  if (control === 'choice') return state ? {} : { state: NOTHING_ENTERED };
  const answered = state !== null && state !== 'POSITIVE';
  if (control === 'age' && !kept('entry', 'state') && !(answered && !entry)) {
    const age = exactNumber(entry);
    if (age === null) return { entry: AGE_NOT_A_NUMBER };
    return age > 0 ? {} : { entry: AGE_NOT_ABOVE_ZERO };
  }
  if (control === 'duration' && entry && !kept('entry', 'unit')) {
    if (exactNumber(entry) === null) return { entry: DURATION_NOT_A_NUMBER };
    return DURATION_UNITS.includes(unit) ? {} : { unit: DURATION_WITHOUT_UNIT };
  }
  const nothing = !answered && !hasContent(content);
  return nothing && !kept('entry', 'classification', 'state') ? { state: NOTHING_ENTERED } : {};
}
