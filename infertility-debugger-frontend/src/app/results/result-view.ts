import type {
  Candidate,
  CoverageAlternative,
  GraphEdge,
  Limitation,
  LogicalGroup,
  Relationship,
  Suggestion,
  UnresolvedTarget,
} from '../api/contract';
import type { AssessmentResult } from '../case/case-state';
import type { CaseRecord, InternalSubject, SubjectKey } from '../model/case';
import {
  classificationLabel,
  optionLabel,
  ORIGINS,
  stateLabel,
  subjectKey,
  subjectLabel,
} from '../model/case';
import { inputDefinition } from '../model/input-catalog';
import { issueText, limitationText, M10, M2, M3, M9, OUTCOMES } from './wording';

/** Support that rests on the same records of the same person, shown as one basis (FAR-015). */
export interface Basis {
  readonly records: readonly CaseRecord[];
  readonly edges: readonly GraphEdge[];
}

/** A set of candidates shown under one heading of the contextual list. */
export type ContextCategory =
  'STRUCTURAL_OR_UNSUPPORTED' | 'NO_CURRENT_GRAPH_SUPPORTED_SUPPORT' | 'NOT_EVALUABLE';

/** What the backend returned for the female partner, the male partner or the couple. */
export interface SubjectResult {
  readonly supported: readonly Candidate[];
  readonly clarification: readonly Candidate[];
  /** Candidates whose returned group rests on the other person's records only. */
  readonly groupedElsewhere: readonly Candidate[];
  readonly context: Readonly<Record<ContextCategory, readonly Candidate[]>>;
  readonly unresolvedCouple: readonly Candidate[];
  readonly derived: readonly Relationship[];
  readonly undetermined: readonly Relationship[];
  readonly questions: readonly UnresolvedTarget[];
  readonly missing: readonly CaseRecord[];
  readonly potential: readonly Suggestion[];
  readonly toClarify: readonly Suggestion[];
  readonly usage: readonly RecordUsage[];
}

export interface RecordUsage {
  readonly record: CaseRecord;
  readonly description: string;
  readonly outcomes: readonly string[];
  readonly notes: readonly string[];
}

/**
 * Unexplained infertility is recognized by its marker or by its graph node, whichever the response
 * still carries, so that a changed group or marker cannot present it as supported (FAR-049).
 */
export function isUnresolvedCoupleCandidate(candidate: Candidate): boolean {
  return candidate.presentation !== 'ORDINARY' || candidate.node.id === 'UNEXPLAINED_INFERTILITY';
}

class ResultSource {
  constructor(protected readonly result: AssessmentResult) {}
}

/**
 * Looks up and groups what the backend returned. It never derives, ranks or drops a candidate,
 * outcome, suggestion or limitation.
 */
export class ResultView extends ResultSource {
  readonly response = this.result.response;
  private readonly records = new Map(
    this.result.submitted.records.map((record) => [record.id, record]),
  );
  private readonly edges = new Map(this.response.graphEdges.map((edge) => [edge.id, edge]));
  private readonly traces = new Map(
    this.response.relationships.reached.map((item) => [item.traceId, item]),
  );
  private readonly names = new Map(
    [
      ...this.response.graphEdges.flatMap((edge) => [edge.source, edge.target]),
      ...this.response.candidates.map((candidate) => candidate.node),
      ...this.response.investigations.map((suggestion) => suggestion.node),
      ...this.response.coverage.unresolvedTargets.map((target) => target.node),
    ].map((node) => [node.id, node.name]),
  );

  readonly hasSupport = this.ordinary('GROUP_1_GRAPH_SUPPORTED_PROVISIONAL').length > 0;
  private readonly missing = this.response.inputs
    .filter(
      ({ input, limitations }) =>
        limitations.some(({ code }) => code === 'INFORMATION_NOT_ESTABLISHED') ||
        !['POSITIVE', 'NEGATIVE'].includes(input.state) ||
        input.investigationLifecycle?.performance === 'NOT_PERFORMED',
    )
    .map(({ input }) => this.record(input.id));
  /** The missing link is stated at each open question instead. */
  readonly coverageLimitations = this.response.coverage.limitations.filter(
    ({ code }) => code !== 'TARGET_WITHOUT_APPROVED_INVESTIGATION',
  );

  /** Follows the subject the backend returned for each item, never its position. */
  of(subject: SubjectKey): SubjectResult {
    const here = (item: { readonly subject: InternalSubject }) =>
      subjectKey(item.subject) === subject;
    const concerned = (candidate: Candidate) => candidate.reasoning.some(here);
    const supported = this.ordinary('GROUP_1_GRAPH_SUPPORTED_PROVISIONAL').filter(concerned);
    const clarification = this.ordinary('GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION').filter(
      concerned,
    );
    const isSupported = (candidate: Candidate) => candidate.support.some(here);
    const isOpen = (candidate: Candidate) =>
      [...this.relationships(candidate, subject), ...this.groups(candidate, subject)].some(
        (item) => item.outcome === 'INDETERMINATE',
      );
    const context = (category: ContextCategory) =>
      this.ordinary('CONTEXTUAL').filter(
        (candidate) => candidate.contextCategory === category && concerned(candidate),
      );
    const suggestions = this.response.investigations.filter(here);
    const reached = this.response.relationships.reached.filter(here);
    return {
      supported: supported.filter(isSupported),
      clarification: clarification.filter(isOpen),
      groupedElsewhere: [
        ...supported.filter((candidate) => !isSupported(candidate)),
        ...clarification.filter((candidate) => !isOpen(candidate)),
      ],
      context: {
        STRUCTURAL_OR_UNSUPPORTED: context('STRUCTURAL_OR_UNSUPPORTED'),
        NO_CURRENT_GRAPH_SUPPORTED_SUPPORT: context('NO_CURRENT_GRAPH_SUPPORTED_SUPPORT'),
        NOT_EVALUABLE: context('NOT_EVALUABLE'),
      },
      unresolvedCouple:
        subject === 'couple' ? this.response.candidates.filter(isUnresolvedCoupleCandidate) : [],
      derived: reached.filter((item) => item.derivedConceptId),
      undetermined: reached.filter((item) => item.outcome === 'INDETERMINATE'),
      questions: this.response.coverage.unresolvedTargets.filter(here),
      missing: this.missing.filter((record) => record.subject === subject),
      potential: suggestions.filter((item) => hasPotential(item)),
      toClarify: suggestions.filter((item) => !hasPotential(item)),
      usage: this.usage.filter((item) => item.record.subject === subject),
    };
  }

  subject(subject: InternalSubject): string {
    return subjectLabel(subjectKey(subject));
  }

  record(id: string): CaseRecord {
    const record = this.records.get(id);
    if (!record) throw new Error('The response refers to a record that was not submitted');
    return record;
  }

  recordsOf(ids: readonly string[]): CaseRecord[] {
    return ids.map((id) => this.record(id));
  }

  recordSubject(record: CaseRecord): string {
    return subjectLabel(record.subject);
  }

  edge(id: string): GraphEdge | undefined {
    return this.edges.get(id);
  }

  name(nodeId: string): string {
    return this.names.get(nodeId) ?? nodeId;
  }

  relationshipName(edgeId: string): string {
    const edge = this.edge(edgeId);
    return edge
      ? `${edge.source.name} → ${edge.type.replaceAll('_', ' ')} → ${edge.target.name}`
      : edgeId;
  }

  /** The record in one line: value as entered, state, classification and origin (FAR-023). */
  brief(record: CaseRecord): string {
    const definition = inputDefinition(record.concept);
    const parts = [record.state ? stateLabel(definition, record.state) : ''];
    if (record.entry)
      parts.push(`as entered: “${record.entry}”${record.unit && ` ${record.unit}`}`);
    if (definition.entry === 'menstrual' || definition.classifiable) {
      parts.push(`classification as recorded: ${classificationLabel(record)}`);
    }
    parts.push(`origin: ${optionLabel(ORIGINS, record.origin, '')}`);
    return `${definition.name} (${this.recordSubject(record)}): ${parts.join('; ')}`;
  }

  /** The reasoning for one subject, or for every subject of a couple-level candidate. */
  relationships(candidate: Candidate, subject: SubjectKey): Relationship[] {
    return this.reasoning(candidate, subject).flatMap((item) => this.byTrace(item.traceIds));
  }

  groups(candidate: Candidate, subject: SubjectKey): LogicalGroup[] {
    const ids = this.reasoning(candidate, subject).flatMap((item) => item.logicalGroupTraceIds);
    return this.response.logicalGroups.filter((group) => ids.includes(group.logicalGroupTraceId));
  }

  bases(candidate: Candidate, subject: SubjectKey): Basis[] {
    if (isUnresolvedCoupleCandidate(candidate)) return [];
    const bases = new Map<string, Basis>();
    for (const item of candidate.support) {
      if (subjectKey(item.subject) !== subject) continue;
      for (const { edgeId, originalInputIds } of this.supporting(candidate, item)) {
        const edge = this.edge(edgeId);
        if (!edge) continue;
        const key = [...originalInputIds].sort().join('|');
        const basis = bases.get(key) ?? { records: this.recordsOf(originalInputIds), edges: [] };
        bases.set(key, { ...basis, edges: [...basis.edges, edge] });
      }
    }
    return [...bases.values()];
  }

  /** Records through which a candidate is connected, without repeating one. */
  connected(candidate: Candidate, subject: SubjectKey): CaseRecord[] {
    return this.recordsOf([
      ...new Set(this.relationships(candidate, subject).flatMap((item) => item.originalInputIds)),
    ]);
  }

  openQuestion(candidate: Candidate, subject: SubjectKey): UnresolvedTarget[] {
    return this.response.coverage.unresolvedTargets.filter(
      (target) => target.node.id === candidate.node.id && subjectKey(target.subject) === subject,
    );
  }

  suggested(target: UnresolvedTarget): boolean {
    return this.response.investigations.some(
      (item) =>
        item.subject === target.subject &&
        item.targets.some((link) => link.targetNodeId === target.node.id),
    );
  }

  /** M2, M3 and M10 as assigned in Sections 34 and 34.1. */
  questionMessages(target: UnresolvedTarget): string[] {
    const messages = onlyPartnerEvaluation(target) ? [M10] : [];
    if (!target.discoverable) return [...messages, M2];
    return this.suggested(target) ? messages : [...messages, M3];
  }

  targetOf(suggestion: Suggestion, nodeId: string): UnresolvedTarget | undefined {
    return this.response.coverage.unresolvedTargets.find(
      (target) => target.node.id === nodeId && target.subject === suggestion.subject,
    );
  }

  opensOnlyForPartnerEvaluation(target: UnresolvedTarget): boolean {
    return onlyPartnerEvaluation(target);
  }

  opensForPartnerEvaluation(suggestion: Suggestion, nodeId: string): boolean {
    const target = this.targetOf(suggestion, nodeId);
    return target !== undefined && onlyPartnerEvaluation(target);
  }

  suggestionLimitations(suggestion: Suggestion): Limitation[] {
    return [
      ...suggestion.limitations,
      ...suggestion.targets.flatMap((target) =>
        target.records.flatMap((record) => record.limitations),
      ),
    ];
  }

  suggestionRecords(suggestion: Suggestion): CaseRecord[] {
    const ids = suggestion.targets.flatMap((target) =>
      target.records.map((record) => record.inputId),
    );
    return this.recordsOf([...new Set(ids)]);
  }

  covering(alternative: CoverageAlternative): string[] {
    return alternative.coveringEdges.map(({ edgeId, subject }) => {
      const edge = this.edge(edgeId);
      return `${this.name(edge?.source.id ?? edgeId)} (${this.subject(subject)}) for ${this.name(edge?.target.id ?? edgeId)}`;
    });
  }

  notCovered(alternative: CoverageAlternative): string[] {
    const covered = alternative.coveringEdges.map(
      ({ edgeId, subject }) => `${subject}|${this.edge(edgeId)?.target.id}`,
    );
    return this.response.coverage.unresolvedTargets
      .filter((target) => !covered.includes(`${target.subject}|${target.node.id}`))
      .map((target) => `${target.node.name} (${this.subject(target.subject)})`);
  }

  /** How each record was used, with the approved descriptions of Section 36. */
  private readonly usage: readonly RecordUsage[] = this.response.inputs.map(
    ({ input, mapping, limitations }) => {
      const reached = this.response.relationships.reached.filter((item) =>
        item.originalInputIds.includes(input.id),
      );
      const evaluated = reached.filter((item) => item.outcome !== 'UNSUPPORTED');
      const inapplicable =
        reached.length > 0 &&
        reached.every(
          (item) => item.excludedInputIds.includes(input.id) && item.outcome === 'NOT_EVALUABLE',
        );
      const record = this.record(input.id);
      return {
        record,
        description:
          mapping.status === 'OUT_OF_CONTRACT'
            ? 'Other information. Not an approved clinical input, so not used.'
            : mapping.status === 'UNMAPPED'
              ? 'Recorded. No approved graph mapping, so not used.'
              : inapplicable
                ? 'Recorded. The approved graph relationships of this input do not apply to this partner, so not used.'
                : evaluated.length
                  ? 'Evaluated, with that outcome'
                  : reached.length
                    ? 'Connected to the graph, but not evaluated in this version'
                    : 'Connected to the graph, but no relationship starts from it in this assessment',
        outcomes: (inapplicable ? [] : evaluated).map(
          (item) => `${this.relationshipName(item.edgeId)}: ${OUTCOMES[item.outcome]}`,
        ),
        notes: [
          ...(inapplicable ? [limitationText('RELATIONSHIP_NOT_EVALUABLE')] : []),
          ...(inputDefinition(record.concept).classifiable &&
          record.state === 'POSITIVE' &&
          !record.classification
            ? [M9]
            : []),
          ...this.response.validationIssues
            .filter((issue) => issue.inputId === input.id)
            .map((issue) => issueText(issue.code)),
          ...new Set(
            limitations
              .filter(({ code }) => !['INPUT_UNMAPPED', 'INPUT_OUT_OF_CONTRACT'].includes(code))
              .map(({ code }) => limitationText(code)),
          ),
        ],
      };
    },
  );

  private byTrace(ids: readonly string[]): Relationship[] {
    return ids.flatMap((id) => this.traces.get(id) ?? []);
  }

  private ordinary(category: string): Candidate[] {
    return this.response.candidates.filter(
      (candidate) => candidate.category === category && !isUnresolvedCoupleCandidate(candidate),
    );
  }

  private reasoning(candidate: Candidate, subject: SubjectKey): Candidate['reasoning'] {
    return isUnresolvedCoupleCandidate(candidate)
      ? candidate.reasoning
      : candidate.reasoning.filter((item) => subjectKey(item.subject) === subject);
  }

  /** A group is not support in addition to its members, so its satisfied members are named (FAR-015). */
  private supporting(
    candidate: Candidate,
    support: Candidate['support'][number],
  ): Pick<Relationship, 'edgeId' | 'originalInputIds'>[] {
    if (support.edgeId)
      return [{ edgeId: support.edgeId, originalInputIds: support.originalInputIds }];
    return this.groups(candidate, subjectKey(support.subject))
      .filter((group) => group.groupId === support.logicalGroupId)
      .flatMap((group) => this.byTrace(group.members.flatMap((member) => member.traceId ?? [])))
      .filter((item) => item.outcome === 'SATISFIED');
  }
}

function hasPotential(suggestion: Suggestion): boolean {
  return suggestion.targets.some((target) =>
    target.records.some((record) => record.classification === 'POTENTIAL_GRAPH_COVERAGE'),
  );
}

function onlyPartnerEvaluation(target: UnresolvedTarget): boolean {
  return target.bases.length > 0 && target.bases.every((basis) => basis === 'PARTNER_EVALUATION');
}
