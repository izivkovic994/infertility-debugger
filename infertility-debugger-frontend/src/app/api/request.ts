import type { CaseRecord, CurrentCase, InternalSubject } from '../model/case';
import { internalSubject } from '../model/case';
import { inputDefinition, isInvestigation } from '../model/input-catalog';
import { exactNumber } from '../model/numbers';
import type { AssessmentRequest, InputDto } from './contract';

/** Builds the complete request. Doctor-facing labels are never sent (FWF-041). */
export function toRequest(current: CurrentCase): AssessmentRequest {
  const of = (subject: InternalSubject) =>
    current.records.filter((record) => internalSubject(record.subject) === subject).map(toInput);
  return {
    caseId: current.caseId,
    partnerOne: { inputs: of('PARTNER_ONE') },
    partnerTwo: { inputs: of('PARTNER_TWO') },
    couple: { inputs: of('COUPLE') },
    unresolvedInputs: [],
  };
}

function toInput(record: CaseRecord): InputDto {
  if (!record.state || !record.origin) throw new Error('Only confirmed records can be submitted');
  const definition = inputDefinition(record.concept);
  const input: InputDto = {
    id: record.id,
    concept: record.concept,
    state: record.state,
    ...value(record),
    attribution: { subject: internalSubject(record.subject) },
    provenance: {
      origin: record.origin,
      ...(record.sourceDescription && { sourceDescription: record.sourceDescription }),
      ...(record.context && { methodOrContext: record.context }),
    },
  };
  if (record.unit) input.unit = record.unit;
  if (record.originalWording) input.originalWording = record.originalWording;
  if (record.note.trim()) input.note = record.note;
  const range = referenceRange(record);
  if (Object.keys(range).length) input.referenceRange = range;
  if (record.classification && record.classificationOrigin) {
    input.classificationProvenance = { origin: record.classificationOrigin };
  }
  if (isInvestigation(definition)) {
    const lifecycle = {
      ...(record.applicability && { applicability: record.applicability }),
      ...(record.performance && { performance: record.performance }),
      ...(record.availability && { resultAvailability: record.availability }),
    };
    if (Object.keys(lifecycle).length) input.investigationLifecycle = lifecycle;
  }
  return input;
}

/** The structured answer only. An input that is answered by its state has no value (API-078). */
function value(record: CaseRecord): Pick<InputDto, 'value' | 'valueAsRecorded'> {
  const { entry, classification, comparator, shortestCycle, longestCycle } = record;
  const number = exactNumber(entry);
  switch (inputDefinition(record.concept).entry) {
    case 'text':
      return entry ? { value: entry } : {};
    case 'number':
      return entry ? { value: number ?? entry, valueAsRecorded: entry } : {};
    case 'laboratory':
      if (entry && number !== null && !classification && !comparator) {
        return { value: number, valueAsRecorded: entry };
      }
      return structured({
        // A number with more digits than JavaScript can hold is only sent as text.
        ...(entry && { reportedDetails: entry }),
        ...(entry && number !== null && { reportedValue: number }),
        ...(entry && comparator && { comparator }),
        ...(classification && { classification }),
      });
    case 'cycle':
      return structured({
        ...(classification && { classification }),
        ...(shortestCycle && { shortestCycleDays: Number(shortestCycle) }),
        ...(longestCycle && { longestCycleDays: Number(longestCycle) }),
      });
    case 'choice':
      return structured({ ...(classification && { classification }) });
    case 'state':
      return {};
  }
}

function structured(content: object): Pick<InputDto, 'value'> {
  return Object.keys(content).length ? { value: content } : {};
}

/** Limits are numbers in the contract; an entry a number cannot carry is kept in the range text. */
function referenceRange(record: CaseRecord): NonNullable<InputDto['referenceRange']> {
  const range: NonNullable<InputDto['referenceRange']> = {};
  const texts: string[] = [];
  for (const [key, name, entry] of [
    ['low', 'Lower limit', record.rangeLow],
    ['high', 'Upper limit', record.rangeHigh],
  ] as const) {
    if (!entry) continue;
    const number = exactNumber(entry);
    if (number !== null) range[key] = number;
    if (number === null || String(number) !== entry) texts.push(`${name} as entered: ${entry}`);
  }
  if (record.rangeUnit) range.unit = record.rangeUnit;
  if (texts.length) range.text = texts.join('; ');
  return range;
}
