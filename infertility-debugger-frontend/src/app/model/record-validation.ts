import type { InformationState, RecordContent } from './case';
import type { InputDefinition } from './input-catalog';
import { isInvestigation, OTHER_INFORMATION_KEY, TRYING_DURATION_KEY } from './input-catalog';
import { AGE_KEY, hasContent, inputForm } from './input-form';
import { exactNumber, isAmbiguousNumber, isPlainNumber, isWithin } from './numbers';
import type { Limits } from './value-rules';
import { CYCLE_LIMITS, limitText, limitsWith, NUMBER_RULES, RANGE_LIMITS } from './value-rules';

export type RecordField =
  | 'state'
  | 'entry'
  | 'unit'
  | 'rangeLow'
  | 'rangeHigh'
  | 'rangeUnit'
  | 'shortestCycle'
  | 'longestCycle'
  | 'classification'
  | 'classificationOrigin'
  | 'origin'
  | 'sourceDescription'
  | 'context'
  | 'description'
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
const TOO_LONG = 'This number has more digits than can be kept exactly. Enter fewer digits.';

const NOTHING_ENTERED = 'Enter the information or choose an answer.';
const AGE_NOT_A_NUMBER = 'Enter the age as a number, in years.';
const DURATION_WITHOUT_UNIT = 'Choose months or years.';
const WITHOUT_UNIT = 'Choose the unit.';
const COMPARED_WITHOUT_NUMBER = 'Enter the number, or choose Exactly.';
const LIMITS_REVERSED =
  'The lower limit is above the upper limit. Correct the one that is not right.';
const CYCLES_REVERSED =
  'The shortest cycle is longer than the longest one. Correct the one that is not right.';
export const UNIT_MISSING = 'Enter the unit, or choose one from the list.';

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
  const kept = (...fields: (keyof RecordContent)[]) =>
    previous !== null && fields.every((field) => content[field] === previous[field]);
  const { control } = inputForm(input);
  const problems: FieldMessages = {
    ...(control === 'entry' ? missingContent(input, content, kept) : {}),
    ...numberProblems(input, content, kept),
  };
  if (control !== 'entry' && !content.state) problems.state = NOTHING_ENTERED;
  const hasValue = content.entry !== '' || content.classification !== null;
  if (
    input.key !== OTHER_INFORMATION_KEY &&
    !isInvestigation(input) &&
    hasValue &&
    STATES_WITHOUT_VALUE.includes(content.state) &&
    !kept('state', 'entry', 'classification')
  ) {
    problems.state =
      'This state says that there is no result or information, but a value or classification is recorded. Change the state, or remove the value and classification.';
  }
  return problems;
}

type Kept = (...fields: (keyof RecordContent)[]) => boolean;

/** An entry or an answer is needed. For an age that is the number. */
function missingContent(input: InputDefinition, content: RecordContent, kept: Kept): FieldMessages {
  const { state } = content;
  const answered = state !== null && state !== 'POSITIVE';
  const entered = hasContent({ ...content, entry: content.entry.trim() });
  if (answered || entered || kept('entry', 'classification', 'state')) return {};
  return input.key === AGE_KEY ? { entry: AGE_NOT_A_NUMBER } : { state: NOTHING_ENTERED };
}

/** Each number is unambiguous and within its limits, and has the unit it needs (Section 5). */
function numberProblems(input: InputDefinition, content: RecordContent, kept: Kept): FieldMessages {
  const problems: FieldMessages = {};
  const check = (field: 'entry' | CycleOrLimit, limits: Limits, unit = '', exact = false) => {
    const text = content[field];
    if (!text) return;
    if (isAmbiguousNumber(text)) problems[field] = AMBIGUOUS;
    else if (!isPlainNumber(text) || !isWithin(text, limits))
      problems[field] = limitText(limits, unit);
    else if (exact && exactNumber(text) === null) problems[field] = TOO_LONG;
  };
  const rule = NUMBER_RULES[input.key];
  if (rule && !kept('entry', 'unit', 'comparator')) {
    // A laboratory number is also kept as text, so it may have any number of digits.
    check('entry', limitsWith(rule, content.unit), content.unit, input.entry === 'number');
    if (content.comparator && !content.entry) problems.entry = COMPARED_WITHOUT_NUMBER;
    if (content.entry && rule.unitRequired && !content.unit) {
      problems.unit = input.key === TRYING_DURATION_KEY ? DURATION_WITHOUT_UNIT : WITHOUT_UNIT;
    }
  }
  for (const [low, high, limits, reversed] of [
    ['shortestCycle', 'longestCycle', CYCLE_LIMITS, CYCLES_REVERSED],
    ['rangeLow', 'rangeHigh', RANGE_LIMITS, LIMITS_REVERSED],
  ] as const) {
    if (kept(low, high)) continue;
    check(low, limits, '', low === 'shortestCycle');
    check(high, limits, '', high === 'longestCycle');
    const both = content[low] && content[high] && !problems[low] && !problems[high];
    if (both && value(content[low]) > value(content[high])) problems[low] = reversed;
  }
  return problems;
}

type CycleOrLimit = 'shortestCycle' | 'longestCycle' | 'rangeLow' | 'rangeHigh';

function value(text: string): number {
  return Number(text.replace(',', '.'));
}
