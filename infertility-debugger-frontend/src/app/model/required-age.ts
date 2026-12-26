import type { CaseRecord, RecordContent, SubjectKey } from './case';
import { AGE_KEY } from './input-form';
import { exactNumber, isWithin } from './numbers';
import { NUMBER_RULES } from './value-rules';

/** W15. */
export const W15 = 'Enter the age of the Female partner to start the assessment.';

/** The one input an assessment cannot do without (FWF-092, FCI-130). */
export function isRequired(concept: string, subject: SubjectKey): boolean {
  return concept === AGE_KEY && subject === 'female';
}

/** What the API accepts as an age: a number of years within the limits of the input. */
function isUsableAge({ state, entry, unit }: RecordContent): boolean {
  return (
    state === 'POSITIVE' &&
    exactNumber(entry) !== null &&
    isWithin(entry, NUMBER_RULES[AGE_KEY]) &&
    ['', 'years'].includes(unit)
  );
}

export function hasRequiredAge(records: readonly CaseRecord[]): boolean {
  return records.some(
    (record) => isRequired(record.concept, record.subject) && isUsableAge(record),
  );
}
