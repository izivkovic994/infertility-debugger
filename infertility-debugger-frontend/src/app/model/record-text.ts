import type { CaseRecord } from './case';
import {
  APPLICABILITY,
  AVAILABILITY,
  classificationLabel,
  COMPARATORS,
  isNotClassified,
  optionLabel,
  PERFORMANCE,
  stateLabel,
} from './case';
import { inputDefinition, isInvestigation } from './input-catalog';

export const NOT_CLASSIFIED_YET = 'not classified yet';
const PERFORMED_WITHOUT_RESULT = 'performed, no result recorded';

/** The entered number with its unit, or nothing. */
export function numberText({ entry, comparator, unit }: CaseRecord): string {
  if (!entry) return '';
  const compared = comparator && `${optionLabel(COMPARATORS, comparator, '').toLowerCase()} `;
  return `${compared ?? ''}${entry}${unit && ` ${unit}`}`;
}

/** The entered cycle lengths. They are never compared with a threshold. */
function cycleText({ shortestCycle, longestCycle }: CaseRecord): string {
  if (!shortestCycle && !longestCycle) return '';
  if (!longestCycle) return `shortest cycle ${shortestCycle} days`;
  if (!shortestCycle) return `longest cycle ${longestCycle} days`;
  return shortestCycle === longestCycle
    ? `cycles of ${shortestCycle} days`
    : `cycles of ${shortestCycle} to ${longestCycle} days`;
}

/**
 * The structured answer in words (GDI-030). A missing classification is named (GDI-032), unless the
 * backend evaluated the result in another way, which `instead` then says.
 */
export function answerText(record: CaseRecord, instead = ''): string {
  const definition = inputDefinition(record.concept);
  if (isInvestigation(definition)) return investigationText(record);
  const { state } = record;
  if (definition.entry === 'state') return state ? stateLabel(definition, state) : '';
  const classified = record.classification
    ? classificationLabel(record)
    : isNotClassified(record)
      ? instead || NOT_CLASSIFIED_YET
      : '';
  const content =
    definition.entry === 'text'
      ? [record.entry && `“${record.entry}”`]
      : definition.entry === 'cycle'
        ? [classified, cycleText(record)]
        : [numberText(record), classified];
  const parts = [state && state !== 'POSITIVE' && stateLabel(definition, state), ...content];
  return parts.filter(Boolean).join(', ') || 'number not entered';
}

function investigationText(record: CaseRecord): string {
  const definition = inputDefinition(record.concept);
  if (record.classification) return classificationLabel(record);
  if (isNotClassified(record)) return NOT_CLASSIFIED_YET;
  if (record.applicability === 'KNOWN_NOT_APPLICABLE') return 'not applicable';
  if (record.performance === 'NOT_PERFORMED') return 'not performed';
  if (record.performance === 'PERFORMED') {
    return definition.entry === 'choice' ? PERFORMED_WITHOUT_RESULT : 'performed';
  }
  if (record.performance === 'UNKNOWN') return 'unknown whether it was performed';
  if (record.state === 'POSITIVE') return 'result recorded';
  return record.state === 'UNKNOWN' ? 'Unknown' : 'no answer whether it was performed';
}

/** One title for the form, the cards and the results (GDI-030). */
export function recordTitle(record: CaseRecord): string {
  return `${inputDefinition(record.concept).name}: ${answerText(record)}`;
}

/**
 * The answers about an investigation that the title neither says nor implies (CFC-014). “Applicable”
 * adds nothing, and an answer that contradicts the title always stays. `unanswered` is the text for
 * an open question, if it is shown at all.
 */
export function furtherAnswers(
  record: CaseRecord,
  unanswered = '',
): readonly (readonly [question: 'Applies' | 'Performed' | 'Report', answer: string])[] {
  if (!isInvestigation(inputDefinition(record.concept))) return [];
  const { classification, applicability, performance, availability } = record;
  const excluded = applicability === 'KNOWN_NOT_APPLICABLE';
  const applies =
    applicability === 'APPLICABLE' || (excluded && !classification)
      ? ''
      : optionLabel(APPLICABILITY, applicability, unanswered);
  const saysPerformed = !excluded || classification !== null;
  const impliedPerformance =
    (performance === 'PERFORMED' && saysPerformed) ||
    (performance === 'NOT_PERFORMED' && !classification) ||
    (performance === 'UNKNOWN' && !excluded && !classification);
  const performed = impliedPerformance ? '' : optionLabel(PERFORMANCE, performance, unanswered);
  const report =
    availability === 'NO_RESULT_RECORD' && answerText(record) === PERFORMED_WITHOUT_RESULT
      ? ''
      : optionLabel(AVAILABILITY, availability, '');
  return (
    [
      ['Applies', applies],
      ['Performed', performed],
      ['Report', report],
    ] as const
  ).filter(([, answer]) => answer);
}

/** The record inside a sentence. A description is never quoted as a result (GDI-033). */
export function recordInSentence(record: CaseRecord, instead = ''): string {
  const { name } = inputDefinition(record.concept);
  const said = answerText(record, instead);
  // Some names already end with a familiar term in parentheses.
  return name.endsWith(')') ? `${name}, ${said}` : `${name} (${said})`;
}

/** What a classification is about: the number or the cycle lengths. */
export function reportedText(record: CaseRecord): string {
  return numberText(record) || cycleText(record);
}
