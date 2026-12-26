import vignette1 from '../../../app-specification/vignette-assessments/cases/vignette-1.json';
import vignette2 from '../../../app-specification/vignette-assessments/cases/vignette-2.json';
import type { AssessmentRequest, InputDto } from '../app/api/contract';
import type { CaseRecord } from '../app/model/case';
import { emptyContent, subjectKey } from '../app/model/case';

/**
 * Two prepared cases of the vignette reports, exactly as stored. Their menstrual classification
 * has a note, which the form cannot record.
 */
export const PREPARED_CASES = {
  'prepared-1': vignette1,
  'prepared-2': vignette2,
} as unknown as Readonly<Record<string, AssessmentRequest>>;

/** The records as the application would hold them. The note exists only in the request. */
export function preparedRecords(name: string): CaseRecord[] {
  const { partnerOne, partnerTwo, couple } = PREPARED_CASES[name];
  return [partnerOne, partnerTwo, couple].flatMap(({ inputs }) => inputs.map(toRecord));
}

function toRecord(input: InputDto): CaseRecord {
  const { value, provenance, investigationLifecycle: lifecycle } = input;
  const content = (typeof value === 'object' && value !== null ? value : {}) as {
    classification?: string;
    shortestCycleDays?: number;
    longestCycleDays?: number;
  };
  const text = typeof value === 'object' ? '' : String(value ?? '');
  return {
    ...emptyContent(),
    id: input.id,
    concept: input.concept,
    subject: subjectKey(input.attribution.subject),
    state: input.state,
    entry: input.valueAsRecorded ?? text,
    unit: input.unit ?? '',
    shortestCycle: String(content.shortestCycleDays ?? ''),
    longestCycle: String(content.longestCycleDays ?? ''),
    originalWording: input.originalWording ?? '',
    note: input.note ?? '',
    classification: content.classification ?? null,
    classificationOrigin: input.classificationProvenance?.origin ?? null,
    origin: provenance.origin,
    sourceDescription: provenance.sourceDescription ?? '',
    context: provenance.methodOrContext ?? '',
    applicability: lifecycle?.applicability ?? null,
    performance: lifecycle?.performance ?? null,
    availability: lifecycle?.resultAvailability ?? null,
  };
}
