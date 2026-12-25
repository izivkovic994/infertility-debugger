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
  limitations: Limitation[];
}
export interface ValidationIssue {
  inputId: string;
  field: string;
  code: string;
}
export interface Candidate {
  node: NodeRef;
  category: string;
  contextCategory: string;
  presentation: string;
  support: {
    kind: string;
    subject: InternalSubject;
    edgeId: string | null;
    logicalGroupId: string | null;
    originalInputIds: string[];
  }[];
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
  'OUTSTANDING' | 'APPLICABILITY_QUESTION' | 'RECORD_UNCLEAR' | 'PERFORMED' | 'NOT_APPLICABLE';
export type InvestigationReason =
  | 'RECORDS_CONTRADICT'
  | 'RELATED_RESULT_RECORDED'
  | 'PERFORMANCE_UNKNOWN'
  | 'PERFORMANCE_NOT_RECORDED';
/** The status of one investigation for one open question. */
export interface InvestigationTarget {
  targetNodeId: string;
  edgeId: string;
  status: InvestigationStatus;
  reasons: InvestigationReason[];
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
  notEvaluated: NodeRef[];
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
  members: { memberId: string; traceId: string | null; outcome: Outcome | null }[];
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
