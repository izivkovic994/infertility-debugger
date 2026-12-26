import type { InformationState, RecordContent } from './case';
import type { InputDefinition } from './input-catalog';
import { OTHER_INFORMATION_KEY } from './input-catalog';
import { isAmbiguousNumber } from './numbers';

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

/** The only reasons that prevent confirmation (FCI-095). Clinical plausibility is never judged. */
export function confirmationProblems(
  input: InputDefinition,
  content: RecordContent,
): FieldMessages {
  const problems: FieldMessages = {};
  const other = input.key === OTHER_INFORMATION_KEY;
  if (!content.state) problems.state = 'Enter the information or choose an answer.';
  if (!content.origin) problems.origin = 'Choose where this information comes from.';
  if (other && !content.entry.trim()) problems.entry = 'Enter the information.';
  if (input.entry === 'number') {
    if (isAmbiguousNumber(content.entry)) problems.entry = AMBIGUOUS;
    if (isAmbiguousNumber(content.rangeLow)) problems.rangeLow = AMBIGUOUS;
    if (isAmbiguousNumber(content.rangeHigh)) problems.rangeHigh = AMBIGUOUS;
  }
  const hasValue = content.entry !== '' || content.classification !== null;
  if (!other && hasValue && STATES_WITHOUT_VALUE.includes(content.state)) {
    problems.state =
      'This state says that there is no result or information, but a value or classification is recorded. Change the state, or remove the value and classification.';
  }
  return problems;
}
