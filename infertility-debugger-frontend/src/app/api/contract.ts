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
  limitations: Limitation[];
}
export interface Suggestion {
  node: NodeRef;
  subject: InternalPartner;
  targets: {
    targetNodeId: string;
    edgeId: string;
    records: { inputId: string; classification: string; limitations: Limitation[] }[];
  }[];
  limitations: Limitation[];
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
  evidence: Evidence[];
}
export interface AssessmentResponse {
  caseId: string;
  limitations: Limitation[];
  inputs: AssessedInput[];
  validationIssues: ValidationIssue[];
  candidates: Candidate[];
  investigations: Suggestion[];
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
