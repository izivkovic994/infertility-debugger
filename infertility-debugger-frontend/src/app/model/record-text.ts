import type { CaseRecord } from './case';
import { classificationLabel, COMPARATORS, isNotClassified, optionLabel, stateLabel } from './case';
import { inputDefinition, isInvestigation } from './input-catalog';

export const NOT_CLASSIFIED_YET = 'not classified yet';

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
  // A reported result without a number, such as a duration that is only in the original wording.
  return parts.filter(Boolean).join(', ') || 'number not entered';
}

function investigationText(record: CaseRecord): string {
  const definition = inputDefinition(record.concept);
  if (record.classification) return classificationLabel(record);
  if (isNotClassified(record)) return NOT_CLASSIFIED_YET;
  if (record.applicability === 'KNOWN_NOT_APPLICABLE') return 'not applicable';
  if (record.performance === 'NOT_PERFORMED') return 'not performed';
  if (record.performance === 'PERFORMED') {
    return definition.entry === 'choice' ? 'performed, no result recorded' : 'performed';
  }
  if (record.performance === 'UNKNOWN') return 'unknown whether it was performed';
  if (record.state === 'POSITIVE') return 'result recorded';
  return record.state === 'UNKNOWN' ? 'Unknown' : 'no answer whether it was performed';
}

/** One title for the form, the cards and the results (GDI-030). */
export function recordTitle(record: CaseRecord): string {
  return `${inputDefinition(record.concept).name}: ${answerText(record)}`;
}

export function wordingText({ originalWording }: CaseRecord): string {
  return originalWording && `original wording “${originalWording}”`;
}

/** The record inside a sentence. A note is never quoted as a result (GDI-033). */
export function recordInSentence(record: CaseRecord, instead = ''): string {
  const { name } = inputDefinition(record.concept);
  const said = [answerText(record, instead), wordingText(record)].filter(Boolean).join(', ');
  // Some names already end with a familiar term in parentheses.
  return name.endsWith(')') ? `${name}, ${said}` : `${name} (${said})`;
}

/** What a classification is about: the words of the source, or the number. */
export function reportedText(record: CaseRecord): string {
  return record.originalWording ? `“${record.originalWording}”` : numberText(record);
}
