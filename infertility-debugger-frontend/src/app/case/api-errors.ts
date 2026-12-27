import type { ApiError } from '../api/contract';
import type { CaseRecord, CurrentCase, InternalSubject } from '../model/case';
import { internalSubject } from '../model/case';
import { isRequired, W15 } from '../model/required-age';
import type { FieldMessages, RecordField } from '../model/record-validation';

export interface RejectedField {
  readonly record: CaseRecord | null;
  readonly field: RecordField;
  readonly text: string;
  /** The error concerns the required age, also if there is no record of it. */
  readonly age: boolean;
  /** The returned code, if it has no wording of its own. It is shown in “Reference details”. */
  readonly unknownCode: string | null;
}

/** Doctor-facing wording for the investigation rules L1-L14 of the REST API contract. */
const RULES: Readonly<Record<string, string>> = {
  L1: 'An investigation that was not performed cannot have this answer about a report.',
  L2: 'An investigation that was not performed cannot have a result.',
  L3: 'A report that cannot be accessed needs the answer that the investigation was performed.',
  L4: '“Report available” needs the result as reported.',
  L5: '“No result record” contradicts the result that was entered.',
  L6: 'An investigation that does not apply cannot be performed or have a report.',
  L7: 'An investigation that does not apply cannot have a result, or a state that reports one.',
  L8: 'The state “Not applicable” needs the answer “Not applicable” to “Does it apply?”.',
  L9: 'When it is unknown whether the investigation was performed, this answer about a report is not possible.',
  L10: 'A result was entered, so the report cannot be inaccessible or unknown.',
  L11: 'The state reports a result, which contradicts the answer about the report.',
  L12: 'The state reports a result or an unknown result, but the investigation was not performed.',
  L13: 'The state says that there is no result, but a result was entered.',
  L14: 'A time of performance contradicts the other answers.',
};
/** The errors about the one age of the Female partner (API-077). */
const AGE_CODES: Readonly<Record<string, string>> = {
  AGE_REQUIRED: W15,
  AGE_NOT_UNIQUE:
    'The Female partner can have only one age. Keep the right one and remove the other.',
};
const CODES: Readonly<Record<string, string>> = {
  ...AGE_CODES,
  REQUIRED: 'Required information is missing here.',
  INVALID_TYPE: 'This entry was not accepted in this form.',
  INVALID_VALUE: 'This entry was not accepted.',
  VALUE_AS_RECORDED_MISMATCH: 'The number could not be submitted exactly as entered.',
  VALUE_AS_RECORDED_WITHOUT_NUMERIC_VALUE: 'The number could not be submitted exactly as entered.',
  REPORTED_VALUE_MISMATCH: 'The number could not be submitted exactly as entered.',
  VALUE_FORM_NOT_ALLOWED: 'This answer is not possible for this input.',
  VALUE_OUT_OF_LIMITS: 'This number is outside the limits of this input.',
  UNIT_NOT_ALLOWED: 'Choose one of the units of this input.',
  CHOICE_NOT_RECOGNIZED: 'This choice is not possible for this input.',
  RESULT_NOT_SUPPLIED: 'Enter the result, or choose another answer.',
};
const FIELDS: readonly (readonly [prefix: string, field: RecordField])[] = [
  ['investigationLifecycle', 'investigation'],
  ['valueAsRecorded', 'entry'],
  ['value/classification', 'classification'],
  ['value/shortestCycleDays', 'shortestCycle'],
  ['value/longestCycleDays', 'longestCycle'],
  ['value', 'entry'],
  ['unit', 'unit'],
  ['referenceRange/unit', 'rangeUnit'],
  ['referenceRange/high', 'rangeHigh'],
  ['referenceRange', 'rangeLow'],
  ['description', 'description'],
  ['classificationProvenance', 'classification'],
  ['provenance/origin', 'origin'],
  ['provenance', 'context'],
  ['state', 'state'],
];

const CONTAINERS: Readonly<Record<string, InternalSubject>> = {
  partnerOne: 'PARTNER_ONE',
  partnerTwo: 'PARTNER_TWO',
  couple: 'COUPLE',
};

/** Every returned error, with the record and field its `inputId` or `path` identifies. */
export function rejectedFields(current: CurrentCase, errors: readonly ApiError[]): RejectedField[] {
  return errors.map((error) => {
    const [, container, index, rest] =
      /^\/(partnerOne|partnerTwo|couple)(?:\/inputs)?\/(\d+)\/?(.*)$/.exec(error.path ?? '') ?? [];
    const age = error.code in AGE_CODES;
    const record =
      current.records.find((item) => item.id === error.inputId) ??
      (container ? recordsOf(current, container)[Number(index)] : undefined) ??
      (age ? current.records.find((item) => isRequired(item.concept, item.subject)) : undefined) ??
      null;
    const field = age ? 'entry' : FIELDS.find(([prefix]) => rest?.startsWith(prefix))?.[1];
    const known = RULES[error.rule ?? ''] ?? CODES[error.code];
    return {
      record,
      age,
      field: field ?? (error.rule ? 'investigation' : 'record'),
      text:
        known ??
        'This was not accepted by the assessment. The code is in a closed “Reference details” section below the list of errors.',
      unknownCode: known ? null : error.code,
    };
  });
}

export function messagesFor(rejected: readonly RejectedField[], recordId: string): FieldMessages {
  const messages: FieldMessages = {};
  for (const { record, field, text } of rejected) {
    if (record?.id === recordId)
      messages[field] = messages[field] ? `${messages[field]} ${text}` : text;
  }
  return messages;
}

function recordsOf(current: CurrentCase, container: string): readonly CaseRecord[] {
  const internal = CONTAINERS[container];
  return current.records.filter((record) => internalSubject(record.subject) === internal);
}
