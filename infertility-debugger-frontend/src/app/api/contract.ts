import type {
  Applicability,
  InformationState,
  InternalPartner,
  InternalSubject,
  Origin,
  Performance,
  ResultAvailability,
} from '../model/case';

/** Request and response of `POST /api/assessments/evaluate` (REST API contract, Sections 5, 7 and 9). */
export interface ProvenanceDto {
  origin: Origin;
  sourceDescription?: string | null;
  methodOrContext?: string | null;
}
export interface InputDto {
  id: string;
  concept: string;
  state: InformationState;
  value?: unknown;
  valueAsRecorded?: string | null;
  attribution: { subject: InternalSubject };
  provenance: ProvenanceDto;
  /** Returned unchanged and never evaluated (guided input amendment, Section 7). */
  originalWording?: string | null;
  note?: string | null;
  unit?: string | null;
  referenceRange?: { low?: number; high?: number; unit?: string; text?: string } | null;
  classificationProvenance?: ProvenanceDto | null;
  investigationLifecycle?: {
    applicability?: Applicability | null;
    performance?: Performance | null;
    resultAvailability?: ResultAvailability | null;
  } | null;
}
export interface AssessmentRequest {
  caseId: string;
  partnerOne: { inputs: InputDto[] };
  partnerTwo: { inputs: InputDto[] };
  couple: { inputs: InputDto[] };
  unresolvedInputs: InputDto[];
}

export interface NodeRef {
  id: string;
  name: string;
}
export interface Limitation {
  code: string;
  relatedIds: string[];
}
export type Outcome =
  'SATISFIED' | 'NOT_SATISFIED' | 'INDETERMINATE' | 'NOT_EVALUABLE' | 'UNSUPPORTED';

export interface AssessedInput {
  input: InputDto;
  mapping: { status: 'MAPPED' | 'UNMAPPED' | 'OUT_OF_CONTRACT'; graphNodeIds: string[] };
  reachedEdgeIds: string[];
  /** Beside the record and never part of it. `null` for anything but a laboratory result. */
  rangeComparison: RangeComparison | null;
  limitations: Limitation[];
}
export interface RangeComparison {
  position: 'BELOW' | 'WITHIN' | 'ABOVE' | 'NOT_ABOVE_UPPER' | 'NOT_BELOW_LOWER' | 'NOT_COMPARED';
  reason:
    | 'NO_RANGE'
    | 'NO_UNIT'
    | 'UNITS_DIFFER'
    | 'NOT_A_SINGLE_NUMBER'
    | 'LIMITS_REVERSED'
    | 'NOT_POSITIVE'
    | null;
  differsFromClassification: boolean;
  usedInEvaluation: boolean;
}
export interface ValidationIssue {
  inputId: string;
  field: string;
  code: string;
}
export interface Support {
  kind: string;
  subject: InternalSubject;
  edgeId: string | null;
  logicalGroupId: string | null;
  originalInputIds: string[];
}
export interface Criterion {
  groupId: string;
  /** `null` if the age that decides it is not established. */
  requiredCount: number | null;
  present: string[];
  absent: string[];
  open: string[];
  cannotCount: string[];
  notCounted: string[];
  ageGroup: 'ADULT' | 'ADOLESCENT' | 'NOT_ESTABLISHED' | null;
  ageInputIds: string[];
  adultMinimumAge: number | null;
}
export interface Candidate {
  node: NodeRef;
  category: string;
  contextCategory: string;
  presentation: string;
  /** Only to consider, and then never supported. */
  toConsider: boolean;
  support: Support[];
  /** Results that only raise consideration. They are not repeated in `support`. */
  consideration: Support[];
  criterion: Criterion | null;
  notFitting: { edgeId: string; inputIds: string[] }[];
  reasoning: { subject: InternalSubject; traceIds: string[]; logicalGroupTraceIds: string[] }[];
  sourceSummaries: {
    subject: InternalPartner;
    passages: { edgeId: string; evidenceIndex: number }[];
  }[];
  unevaluatedConnectedCauses: {
    subject: InternalPartner;
    causes: { node: NodeRef; edgeIds: string[] }[];
  }[];
  limitations: Limitation[];
}
export type InvestigationStatus =
  | 'OUTSTANDING'
  | 'RECORD_UNCLEAR'
  | 'PERFORMED'
  | 'RESULT_RECORDED'
  | 'WITHHELD'
  | 'NOT_APPLICABLE';
export type InvestigationReason =
  | 'RECORDS_CONTRADICT'
  | 'NO_RECORD'
  | 'PERFORMANCE_UNKNOWN'
  | 'PERFORMANCE_NOT_RECORDED'
  | 'NOT_PERFORMED'
  | 'APPLICABILITY_UNKNOWN'
  | 'APPLICABILITY_NOT_RECORDED'
  | 'PARTIAL_RELATED_RESULT'
  | 'RELATED_RESULT_RECORDED';
/** Why an investigation is relevant for a question (API-072). */
export interface Relevance {
  rule: 'OPEN_CAUSE' | 'LISTED_CAUSE' | 'CONDITION' | 'PARTNER_EVALUATION';
  edgeIds: string[];
}
export interface Withheld {
  reason: string;
  inputIds: string[];
  sourceReference: string;
  locator: string;
}
/** The status of one investigation for one open question. */
export interface InvestigationTarget {
  targetNodeId: string;
  edgeId: string;
  status: InvestigationStatus;
  reasons: InvestigationReason[];
  /** The inputs without a record, if only a part of the related results is recorded. */
  missingInputKeys: string[];
  withheld: Withheld | null;
  relevance: Relevance[];
}
/** Not a suggestion, except for a target whose status is `OUTSTANDING`. */
export interface Investigation {
  node: NodeRef;
  subject: InternalPartner;
  targets: InvestigationTarget[];
  records: { inputId: string; limitations: Limitation[] }[];
  relatedResults: { inputId: string; edgeId: string }[];
  limitations: Limitation[];
}
export interface InvestigationRecordConflict {
  node: NodeRef;
  subject: InternalPartner;
  inputIds: string[];
  kinds: ('PERFORMANCE' | 'APPLICABILITY' | 'PERFORMED_AND_NOT_APPLICABLE')[];
}
export interface CauseCoverage {
  supportable: { subject: InternalPartner; causes: NodeRef[] }[];
  considerOnly: { subject: InternalPartner; causes: NodeRef[] }[];
  notEvaluated: NodeRef[];
}
export interface MissingClassification {
  inputId: string;
  subject: InternalSubject;
  causes: NodeRef[];
  findings: NodeRef[];
  recognizedValues: string[];
}
export interface WorkupPart {
  node: NodeRef;
  subject: InternalPartner;
}
export interface GuidelineNote {
  id: string;
  subject: InternalPartner;
  sourceReferences: string[];
}
export interface UnresolvedTarget {
  node: NodeRef;
  subject: InternalSubject;
  bases: string[];
  discoverable: boolean;
  upstreamInputIds: string[];
  upstreamEdgeIds: string[];
}
export interface CoverageAlternative {
  investigationIds: string[];
  coveredTargetIds: string[];
  coveringEdges: { edgeId: string; subject: InternalSubject }[];
  tied: boolean;
}
export interface Relationship {
  traceId: string;
  edgeId: string;
  subject: InternalSubject;
  outcome: Outcome;
  originalInputIds: string[];
  /** Every record its condition reads, also those that do not lead to it on their own. */
  contributingInputIds: string[];
  excludedInputIds: string[];
  nodePath: string[];
  edgePath: string[];
  derivedConceptId: string | null;
  limitations: Limitation[];
}
export interface Evidence {
  sourceId: string;
  document: string;
  year: number | null;
  sourceVersion: string | null;
  locator: string | null;
  passageSummary: string | null;
  status: string | null;
  doi: string | null;
  pmid: string | null;
  url: string | null;
  limitations: Limitation[];
}
export interface LogicalGroup {
  logicalGroupTraceId: string;
  groupId: string;
  subject: InternalSubject;
  target: NodeRef;
  operator: string;
  description: string;
  outcome: Outcome;
  requiredCount: number | null;
  members: {
    memberId: string;
    refType: 'EDGE' | 'LOGICAL_GROUP';
    traceId: string | null;
    outcome: Outcome | null;
    countsAs: 'PRESENT' | 'ABSENT' | 'CANNOT_COUNT' | 'OPEN' | null;
  }[];
  evidence: Evidence[];
  limitations: Limitation[];
}
export interface GraphEdge {
  id: string;
  type: string;
  source: NodeRef;
  target: NodeRef;
  description: string;
  shortDescription: string | null;
  evidence: Evidence[];
}
export interface AssessmentResponse {
  caseId: string;
  limitations: Limitation[];
  inputs: AssessedInput[];
  validationIssues: ValidationIssue[];
  candidates: Candidate[];
  causeCoverage: CauseCoverage;
  missingClassifications: MissingClassification[];
  workupWithoutRecord: WorkupPart[];
  guidelineNotes: GuidelineNote[];
  investigations: Investigation[];
  investigationRecordConflicts: InvestigationRecordConflict[];
  coverage: {
    unresolvedTargets: UnresolvedTarget[];
    alternatives: CoverageAlternative[];
    limitations: Limitation[];
  };
  relationships: {
    reached: Relationship[];
    notReached: { subject: InternalSubject; edgeIds: string[] }[];
  };
  logicalGroups: LogicalGroup[];
  cycleBoundaries: { edgeId: string; repeatedNodeId: string }[];
  graphEdges: GraphEdge[];
}

export interface ApiError {
  code: string;
  path: string | null;
  inputId: string | null;
  rule: string | null;
}
