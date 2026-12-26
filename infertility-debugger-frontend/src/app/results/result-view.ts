import type {
  AssessedInput,
  Candidate,
  CauseCoverage,
  CoverageAlternative,
  Criterion,
  Evidence,
  GraphEdge,
  GuidelineNote,
  Investigation,
  InvestigationReason,
  InvestigationRecordConflict,
  InvestigationStatus,
  InvestigationTarget,
  Limitation,
  LogicalGroup,
  MissingClassification,
  NodeRef,
  ProvenanceDto,
  RangeComparison,
  Relationship,
  Relevance,
  UnresolvedTarget,
} from '../api/contract';
import type { AssessmentResult } from '../case/case-state';
import type { CaseRecord, InternalSubject, SubjectKey } from '../model/case';
import {
  APPLICABILITY,
  AVAILABILITY,
  classificationLabel,
  classificationOptions,
  optionLabel,
  ORIGINS,
  PERFORMANCE,
  rangeSummary,
  stateLabel,
  subjectKey,
  subjectLabel,
} from '../model/case';
import { inputDefinition, TRYING_DURATION_KEY } from '../model/input-catalog';
import { isRequired } from '../model/required-age';
import type { InvestigationLink, RecordLink } from '../shared/investigation-link';
import { W1, W3, W4, W5, W6, W7, W8 } from '../shared/unused-information';
import {
  CONFLICT_KINDS,
  CRITERION,
  FEATURE_GROUP,
  FEATURE_GROUPS,
  GO_TO_QUESTIONS,
  isKnownLimitation,
  isNumberNote,
  issueText,
  limitationText,
  AGE_USE,
  GUIDELINE_NOTES,
  M10,
  M13,
  M14,
  M16,
  M16_NO_RESULT,
  M16_RESULT,
  M17,
  M17_RELATED,
  M19,
  M2,
  M20,
  M28,
  M29,
  M30,
  JOINT_USE,
  M32,
  M33,
  M34,
  M35,
  M36,
  M37,
  M38,
  M9,
  NOT_COMPARED,
  POSITIONS,
  RANGE_DIFFERS,
  RANGE_LIMITS,
  RANGE_USED,
  SAME_AS_REASON,
  FAMILIAR_ABBREVIATIONS,
  M4,
  NO_SUPPORT,
  NOTHING_RECORDED,
  NOTHING_RELEVANT,
  OUTCOMES,
  PARTIAL_RESULT,
  REASONS,
  RELEVANCE,
  UNMET,
  RESULT_IS_EVIDENCE,
  SECONDARY_COVERAGE_LIMITATIONS,
  STATUSES,
  UNKNOWN_NOTE,
  UNMET_CONSIDERATION,
} from './wording';

/** Support that rests on the same records of the same person, shown as one basis (FAR-015). */
export interface Basis {
  readonly records: readonly BasisRecord[];
  readonly edges: readonly GraphEdge[];
}

export interface BasisRecord {
  readonly record: CaseRecord;
  /** Shown in full further up on the same card. */
  readonly repeated: boolean;
}

/** A connected cause that this version cannot evaluate, with its relationships (FAR-093). */
export interface ConnectedCause {
  readonly node: NodeRef;
  readonly text: string;
  readonly relationships: readonly Relationship[];
}

/** A returned entry without a classification that could change a result (FAR-114). */
export interface NeededClassification {
  readonly record: CaseRecord;
  /** One line for each cause: what is already established, or that it cannot be evaluated yet. */
  readonly causes: readonly string[];
  readonly findings: string;
  readonly classify: string;
  readonly choices: string;
  readonly link: RecordLink;
}

/** The returned state of a criterion that needs a number of features (FAR-113). */
export interface CriterionText {
  readonly rule: string;
  readonly count: string;
  readonly features: readonly { readonly label: string; readonly items: readonly string[] }[];
  readonly hasOpen: boolean;
}

/** The returned `causeCoverage` as the variable parts of the notice (FAR-094). */
export interface CoverageText {
  readonly supportable: readonly { readonly subject: string; readonly text: string }[];
  readonly maleFactorNotEvaluated: boolean;
  readonly notEvaluated: string;
}

/** A set of candidates shown under one heading of the contextual list. */
export type ContextCategory =
  'STRUCTURAL_OR_UNSUPPORTED' | 'NO_CURRENT_GRAPH_SUPPORTED_SUPPORT' | 'NOT_EVALUABLE';

/** One investigation with those of its questions that have the same status (FAR-040, FAR-041). */
export interface InvestigationEntry {
  readonly investigation: Investigation;
  readonly status: InvestigationStatus;
  readonly targets: readonly InvestigationTarget[];
}

/** What the backend returned for the female partner, the male partner or the couple. */
export interface SubjectResult {
  readonly classify: readonly NeededClassification[];
  readonly supported: readonly Candidate[];
  /** Something points to them, and nothing establishes them (`toConsider`). */
  readonly toConsider: readonly Candidate[];
  readonly clarification: readonly Candidate[];
  /** Candidates whose returned group rests on the other person's records only. */
  readonly groupedElsewhere: readonly Candidate[];
  readonly context: Readonly<Record<ContextCategory, readonly Candidate[]>>;
  readonly unresolvedCouple: readonly Candidate[];
  readonly derived: readonly Relationship[];
  readonly questions: readonly OpenQuestion[];
  readonly missing: readonly CaseRecord[];
  readonly investigations: readonly InvestigationEntry[];
  /** M35 for the parts of the basic work-up without a record, or nothing (FAR-116). */
  readonly workup: string;
  readonly notes: readonly GuidelineNote[];
  /** Records that were not used, or that no other part of the section shows (FAR-101). */
  readonly other: readonly RecordUsage[];
}

/** One open question, with everything the response says about it (FAR-105, Section 30.3). */
export interface OpenQuestion {
  readonly name: string;
  readonly subject: InternalSubject;
  /** Why it is open, as far as the response says so. */
  readonly reasons: readonly string[];
  readonly records: readonly CaseRecord[];
  readonly limitations: readonly Limitation[];
  /** What the doctor can do, and the status of a linked investigation that is not suggested. */
  readonly steps: readonly string[];
  /** The investigations the backend suggests for this question, with their reasons (M31). */
  readonly suggested: readonly { readonly investigation: Investigation; readonly text: string }[];
  /** The relationships that could not be determined, for “Reference details”. */
  readonly undetermined: readonly Relationship[];
}

export interface RecordUsage {
  readonly record: CaseRecord;
  /** Whether this version used the record. */
  readonly used: boolean;
  /** W1 or W3 to W8. Empty for a used record, which has its conditions instead. */
  readonly description: string;
  /** M25 to M27 for what was not met, not settled or not assessable. */
  readonly conditions: readonly string[];
  /** Relationships with the label of their outcome, for “Reference details” only. */
  readonly outcomes: readonly string[];
  /** What the returned limitation says when the record does not apply to this partner. */
  readonly notes: readonly string[];
  /** The relationships behind the conditions and outcomes. */
  readonly evaluated: readonly Relationship[];
}

/**
 * Unexplained infertility is recognized by its marker or by its graph node, whichever the response
 * still carries, so that a changed group or marker cannot present it as supported (FAR-049).
 */
export function isUnresolvedCoupleCandidate(candidate: Candidate): boolean {
  return candidate.presentation !== 'ORDINARY' || candidate.node.id === 'UNEXPLAINED_INFERTILITY';
}

/** Has its own approved sentence in the coverage notice (Project Owner, 2026-12-25). */
const MALE_FACTOR = 'MALE_FACTOR_INFERTILITY';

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
      ...this.response.investigations.map((investigation) => investigation.node),
      ...this.response.coverage.unresolvedTargets.map((target) => target.node),
    ].map((node) => [node.id, node.name]),
  );

  readonly hasSupport = this.ordinary('GROUP_1_GRAPH_SUPPORTED_PROVISIONAL').length > 0;
  readonly causeCoverage = coverageText(this.response.causeCoverage);
  private readonly returnedInputs = new Map(
    this.response.inputs.map(({ input }) => [input.id, input]),
  );
  private readonly missing = this.response.inputs
    .filter(
      ({ input, limitations }) =>
        limitations.some(({ code }) => code === 'INFORMATION_NOT_ESTABLISHED') ||
        !['POSITIVE', 'NEGATIVE'].includes(input.state) ||
        input.investigationLifecycle?.performance === 'NOT_PERFORMED',
    )
    .map(({ input }) => this.record(input.id));
  /** M1 is shown once if nothing is Outstanding for anyone in the case (FAR-045). */
  readonly hasSuggestion = this.response.investigations.some(({ targets }) =>
    targets.some(({ status }) => status === 'OUTSTANDING'),
  );
  readonly hasOptions = this.response.coverage.alternatives.length > 0;
  /** The missing link is stated at each open question instead. */
  readonly coverageLimitations = this.response.coverage.limitations.filter(
    ({ code }) => code !== 'TARGET_WITHOUT_APPROVED_INVESTIGATION',
  );

  /** Without a combination only these leave the visible results. Any other one stays (FAR-080). */
  readonly secondaryLimitations = this.coverageLimitations.filter(
    ({ code }) => !this.hasOptions && SECONDARY_COVERAGE_LIMITATIONS.includes(code),
  );
  readonly limitations = [
    ...this.response.limitations,
    ...(this.hasOptions
      ? []
      : this.coverageLimitations.filter((item) => !this.secondaryLimitations.includes(item))),
  ];

  /** Every returned limitation that has no wording here, wherever it was returned (FAR-081). */
  readonly unknownLimitations = limitationsIn(this.response).filter(
    ({ code }) => !isKnownLimitation(code),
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
    const isConsidered = (candidate: Candidate) =>
      candidate.toConsider && this.considered(candidate, subject).length > 0;
    const isOpen = (candidate: Candidate) =>
      [...this.relationships(candidate, subject), ...this.groups(candidate, subject)].some(
        (item) => item.outcome === 'INDETERMINATE',
      );
    const context = (category: ContextCategory) =>
      this.ordinary('CONTEXTUAL').filter(
        (candidate) => candidate.contextCategory === category && concerned(candidate),
      );
    const reached = this.response.relationships.reached.filter(here);
    const result = {
      classify: this.response.missingClassifications
        .filter(here)
        .map((item) => this.neededClassification(item)),
      supported: supported.filter(isSupported),
      toConsider: clarification.filter(isConsidered),
      clarification: clarification.filter((item) => !isConsidered(item) && isOpen(item)),
      groupedElsewhere: [
        ...supported.filter((candidate) => !isSupported(candidate)),
        ...clarification.filter((item) => !isConsidered(item) && !isOpen(item)),
      ],
      context: {
        STRUCTURAL_OR_UNSUPPORTED: context('STRUCTURAL_OR_UNSUPPORTED'),
        NO_CURRENT_GRAPH_SUPPORTED_SUPPORT: context('NO_CURRENT_GRAPH_SUPPORTED_SUPPORT'),
        NOT_EVALUABLE: context('NOT_EVALUABLE'),
      },
      unresolvedCouple:
        subject === 'couple' ? this.response.candidates.filter(isUnresolvedCoupleCandidate) : [],
      derived: reached.filter((item) => item.derivedConceptId),
      questions: this.openQuestions(subject),
      missing: this.missing.filter((record) => record.subject === subject),
      investigations: this.response.investigations.filter(here).flatMap(byStatus),
      workup: this.workup(this.response.workupWithoutRecord.filter(here)),
      notes: this.response.guidelineNotes.filter(here),
    };
    return { ...result, other: this.otherRecords(subject, result) };
  }

  /**
   * Every record that was not used, and every one that the rest of its section does not show, or
   * whose unmet condition stands on no card there (FAR-100, FAR-101).
   */
  private otherRecords(subject: SubjectKey, result: Omit<SubjectResult, 'other'>): RecordUsage[] {
    const candidates = [
      ...result.supported,
      ...result.toConsider,
      ...result.clarification,
      ...result.groupedElsewhere,
      ...Object.values(result.context).flat(),
      ...result.unresolvedCouple,
    ];
    const shown = new Set<CaseRecord>([
      ...candidates.flatMap((candidate) => this.recordsOnCard(candidate, subject)),
      ...result.derived.flatMap((item) => this.recordsOf(item.originalInputIds)),
      ...result.questions.flatMap((question) => question.records),
      ...result.missing,
      // A record that only a closed investigation shows still needs a visible place (FAR-100).
      ...result.investigations
        .filter((entry) => !this.startsClosed(entry, result.investigations))
        .flatMap(({ investigation }) => [
          ...this.recordsOf(investigation.records.map(({ inputId }) => inputId)),
          ...this.related(investigation),
        ]),
    ]);
    const onCards = new Set(
      candidates
        .filter((candidate) => !isUnresolvedCoupleCandidate(candidate))
        .flatMap((candidate) => this.relationships(candidate, subject))
        .map(({ traceId }) => traceId),
    );
    const limited = (record: CaseRecord) =>
      result.missing.includes(record) ? [] : this.recordLimitations(record);
    return (
      this.usage
        .filter(
          ({ record, used, evaluated }) =>
            record.subject === subject &&
            (!used ||
              limited(record).length > 0 ||
              !shown.has(record) ||
              evaluated.some(
                ({ outcome, traceId }) =>
                  ['NOT_SATISFIED', 'NOT_EVALUABLE'].includes(outcome) && !onCards.has(traceId),
              )),
        )
        // The part about missing information already states the limitation of its records.
        .map((item) => ({ ...item, notes: [...item.notes, ...limited(item.record)] }))
    );
  }

  /** The records a card shows: those behind the support, or all connected ones without support. */
  private recordsOnCard(candidate: Candidate, subject: SubjectKey): CaseRecord[] {
    const bases = this.bases(candidate, subject);
    return bases.length ? recordsIn(bases) : this.connected(candidate, subject);
  }

  /** What is needed, for which cause and finding, and what is already established (MCR-001). */
  private neededClassification({
    inputId,
    subject,
    causes,
    findings,
    recognizedValues,
  }: MissingClassification): NeededClassification {
    const record = this.record(inputId);
    const definition = inputDefinition(record.concept);
    const own = (items: Candidate['support']) => items.some((item) => item.subject === subject);
    return {
      record,
      causes: causes.map((node) => {
        const candidate = this.response.candidates.find((item) => item.node.id === node.id);
        if (candidate && own(candidate.support)) return M33.supported(node.name);
        return candidate?.toConsider && this.considered(candidate, subjectKey(subject)).length > 0
          ? M33.considered(node.name)
          : M33.open(node.name);
      }),
      findings: [
        ...(findings.length ? [M33.findings(inSentence(findings), findings.length)] : []),
        ...(causes.length ? [] : [M33.findingsOnly]),
      ].join(' '),
      classify: M33.classify(definition.name, record.entry),
      choices: M33.choices(
        classificationOptions(definition)
          .filter(([value]) => recognizedValues.includes(value))
          .map(([, label]) => label)
          .join('; '),
      ),
      link: { record: inputId },
    };
  }

  /** A related record of this cause still needs a classification, as the response says. */
  needsClassification(candidate: Candidate, subject: SubjectKey): boolean {
    return this.response.missingClassifications.some(
      (item) =>
        subjectKey(item.subject) === subject &&
        item.causes.some(({ id }) => id === candidate.node.id),
    );
  }

  /** The name of a record for a link, so that several of them can be told apart. */
  recordLinkName(record: CaseRecord): string {
    const entry = record.entry && `, “${record.entry}”`;
    return `${M33.link}: ${this.aboutRecord(record)}${entry}`;
  }

  /** One entry for each returned question, and for a target that only an outcome leaves open. */
  private openQuestions(subject: SubjectKey): OpenQuestion[] {
    const here = (item: { readonly subject: InternalSubject }) =>
      subjectKey(item.subject) === subject;
    const undetermined = this.response.relationships.reached.filter(
      (item) => here(item) && item.outcome === 'INDETERMINATE',
    );
    const targetOf = ({ edgeId }: Relationship) => this.edge(edgeId)?.target.id;
    const targets = this.response.coverage.unresolvedTargets.filter(here);
    const others = undetermined.filter(
      (item) => !targets.some(({ node }) => node.id === targetOf(item)),
    );
    return [
      ...targets.map((target) =>
        this.question(
          target.node,
          target.subject,
          undetermined.filter((item) => targetOf(item) === target.node.id),
          target,
        ),
      ),
      ...[...new Set(others.map(targetOf))].map((id) => {
        const own = others.filter((item) => targetOf(item) === id);
        const name = this.edge(own[0].edgeId)?.target.name ?? own[0].edgeId;
        return this.question({ id: id ?? '', name }, own[0].subject, own);
      }),
    ];
  }

  private question(
    node: NodeRef,
    subject: InternalSubject,
    undetermined: readonly Relationship[],
    target?: UnresolvedTarget,
  ): OpenQuestion {
    const records = this.recordsOf([
      ...new Set([...(target?.upstreamInputIds ?? []), ...undetermined.flatMap(recordsRead)]),
    ]);
    const linked = this.response.investigations
      .filter((item) => target && item.subject === target.subject)
      .flatMap((investigation) =>
        investigation.targets
          .filter(({ targetNodeId }) => targetNodeId === node.id)
          .map((link) => ({ investigation, link })),
      );
    const differs = undetermined.some(
      ({ limitations, originalInputIds }) =>
        limitations.some(({ code }) => code === 'DIFFERING_RECORDS_INDETERMINATE') &&
        // M13 already says it about contradictory investigation records.
        !this.conflictsOf(this.recordsOf(originalInputIds)).length,
    );
    return {
      name: node.name,
      subject,
      reasons: [
        ...(target && onlyPartnerEvaluation(target) ? [M10] : []),
        ...undetermined.map((item) => this.conditionText(item)),
      ],
      records,
      // M26 states that it could not be determined.
      limitations: undetermined
        .flatMap(({ limitations }) => limitations)
        .filter(
          ({ code }, index, all) =>
            code !== 'RELATIONSHIP_INDETERMINATE' &&
            all.findIndex((item) => item.code === code) === index,
        ),
      steps: [
        ...(records.some(isNotClassified) ? [M28] : []),
        ...(differs ? [M30] : []),
        ...(records.some(({ state }) => state === 'UNKNOWN') ? [M29] : []),
        ...linked.flatMap(({ investigation, link: { status } }) => {
          if (status === 'OUTSTANDING') return [];
          const { name } = investigation.node;
          return status === 'RECORD_UNCLEAR'
            ? [`${name}: ${M13}`]
            : [`${name}: ${STATUS_LABELS.get(status)}. See “Investigations”.`];
        }),
        ...(target && !target.discoverable ? [M2] : []),
        ...(target?.discoverable && !linked.length ? [NOTHING_RELEVANT] : []),
      ],
      suggested: linked
        .filter(({ link }) => link.status === 'OUTSTANDING')
        .map(({ investigation, link }) => ({
          investigation,
          text: `${investigation.node.name}: ${this.statusTexts(investigation, link).join(' ')}`,
        })),
      undetermined,
    };
  }

  /**
   * Notes that belong to one record wherever it is shown: M9, what the returned range comparison
   * means (FAR-112), and a missing unit or range of a laboratory number (FAR-111). M9 says that a
   * result was not evaluated, so it does not stand at one that the backend evaluated by its range.
   */
  recordNotes(record: CaseRecord): string[] {
    const comparison = this.returned(record)?.rangeComparison;
    return [
      ...(inputDefinition(record.concept).classifiable &&
      isNotClassified(record) &&
      !comparison?.usedInEvaluation
        ? [M9]
        : []),
      ...(comparison ? comparisonNotes(record, comparison) : []),
      ...this.response.validationIssues
        .filter(
          ({ inputId, code }) =>
            inputId === record.id &&
            (record.concept.startsWith('lab.') || !isNumberNote(code)) &&
            code !== SAME_AS_REASON[comparison?.reason ?? ''],
        )
        .map(({ code }) => issueText(code)),
    ];
  }

  /** The returned position beside the entered range, in the words of Section 44.2. */
  comparison(record: CaseRecord): string {
    const position = this.returned(record)?.rangeComparison?.position;
    return position && position !== 'NOT_COMPARED' ? POSITIONS[position] : '';
  }

  /** The same inside a sentence, only if the backend evaluated the record by its range. */
  private usedComparison(record: CaseRecord): string {
    return this.returned(record)?.rangeComparison?.usedInEvaluation
      ? lowerFirst(this.comparison(record))
      : '';
  }

  /** The returned limitations of a record. W1 and W8 state the two that are left out here. */
  recordLimitations(record: CaseRecord): string[] {
    return [
      ...new Set(
        (this.returned(record)?.limitations ?? [])
          .filter(({ code }) => !['INPUT_UNMAPPED', 'INPUT_OUT_OF_CONTRACT'].includes(code))
          .map(({ code }) => limitationText(code)),
      ),
    ];
  }

  private returned(record: CaseRecord): AssessedInput | undefined {
    return this.response.inputs.find(({ input }) => input.id === record.id);
  }

  /** M4 for the whole assessment. Without any record, nothing was evaluated (FAR-012). */
  get withoutSupport(): string {
    return this.records.size ? M4 : NOTHING_RECORDED('couple');
  }

  /**
   * The same for one part. The findings of the couple can rest on the records of both partners, so
   * nothing is recorded for the couple only if the whole case is empty.
   */
  withoutSupportOf(subject: SubjectKey): string {
    if (subject === 'couple') return this.records.size ? NO_SUPPORT('couple') : this.withoutSupport;
    const recorded = [...this.records.values()].some((record) => record.subject === subject);
    return (recorded ? NO_SUPPORT : NOTHING_RECORDED)(subjectLabel(subject));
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

  /** The separate origin and note of a classification, as returned (FAR-092). */
  classificationProvenance(record: CaseRecord): ProvenanceDto | null {
    return this.returnedInputs.get(record.id)?.classificationProvenance ?? null;
  }

  recordSubject(record: Pick<CaseRecord, 'subject'>): string {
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

  /** What a “Reference details” section belongs to, for its accessible name (FAR-098). */
  about(name: string, subject: InternalSubject): string {
    return `${name} (${this.subject(subject)})`;
  }

  aboutRelationship({ edgeId, subject }: Relationship): string {
    const edge = this.edge(edgeId);
    return this.about(edge ? `${edge.source.name}, ${edge.target.name}` : '', subject);
  }

  aboutRecord(record: CaseRecord): string {
    return `${inputDefinition(record.concept).name} (${this.recordSubject(record)})`;
  }

  /** Names the person only where a record belongs to another section than the one it stands in. */
  private otherSubject(record: CaseRecord, section: SubjectKey): string {
    return record.subject === section ? '' : ` (${this.recordSubject(record)})`;
  }

  /**
   * The record in one line, with everything that was recorded (FAR-023, FAR-063). An unanswered
   * question and an origin that is not established are left out (FAR-108).
   */
  brief(record: CaseRecord, section: SubjectKey): string {
    const definition = inputDefinition(record.concept);
    const range = rangeSummary(record);
    const answers = [
      ['applies', optionLabel(APPLICABILITY, record.applicability, '')],
      ['performed', optionLabel(PERFORMANCE, record.performance, '')],
      ['report', optionLabel(AVAILABILITY, record.availability, '')],
    ];
    const classified =
      classificationOptions(definition).length > 0 &&
      (record.classification || isNotClassified(record));
    const parts = [
      record.state && stateLabel(definition, record.state),
      record.entry && `as entered: “${record.entry}”${record.unit && ` ${record.unit}`}`,
      !record.entry && record.unit && `unit: ${record.unit}`,
      range && `reference range as entered: ${range}`,
      this.comparison(record) && `comparison with this range: ${this.comparison(record)}`,
      classified && `classification as recorded: ${classificationLabel(record)}`,
      ...answers.map(([question, answer]) => answer && `${question}: ${answer}`),
      originText('origin', record.origin, record.sourceDescription),
      record.classification &&
        originText('origin of the classification', record.classificationOrigin),
      record.context && `method, timing or context: ${record.context}`,
    ];
    return `${definition.name}${this.otherSubject(record, section)}: ${parts.filter(Boolean).join('; ')}`;
  }

  /** The reasoning for one subject, or for every subject of a couple-level candidate. */
  relationships(candidate: Candidate, subject: SubjectKey): Relationship[] {
    return this.reasoning(candidate, subject).flatMap((item) => this.byTrace(item.traceIds));
  }

  groups(candidate: Candidate, subject: SubjectKey): LogicalGroup[] {
    const ids = this.reasoning(candidate, subject).flatMap((item) => item.logicalGroupTraceIds);
    return this.response.logicalGroups.filter((group) => ids.includes(group.logicalGroupTraceId));
  }

  /** The support of one person in graph order, which is the order of the returned relationships. */
  bases(candidate: Candidate, subject: SubjectKey): Basis[] {
    if (isUnresolvedCoupleCandidate(candidate)) return [];
    return this.basesOf(
      candidate.support
        .filter((item) => subjectKey(item.subject) === subject)
        .flatMap((item) => this.supporting(candidate, item)),
    );
  }

  /**
   * What points to a cause that is only to consider: the results returned for that purpose, and the
   * present features of its criterion. None of it is support (FAR-113).
   */
  considered(candidate: Candidate, subject: SubjectKey): Basis[] {
    if (!candidate.toConsider || isUnresolvedCoupleCandidate(candidate)) return [];
    return this.basesOf([
      ...candidate.consideration
        .filter((item) => subjectKey(item.subject) === subject)
        .flatMap((item) => this.supporting(candidate, item)),
      ...this.groups(candidate, subject)
        .filter(({ groupId }) => groupId === candidate.criterion?.groupId)
        .flatMap((group) => this.present(group)),
    ]);
  }

  /** The connected records that do not already stand among those that point to the cause. */
  otherConnected(candidate: Candidate, subject: SubjectKey): CaseRecord[] {
    const shown = recordsIn(this.considered(candidate, subject));
    return this.connected(candidate, subject).filter((record) => !shown.includes(record));
  }

  /** The causes that can never be supported in this version, as returned. */
  onlyConsidered(cause: NodeRef): boolean {
    return this.response.causeCoverage.considerOnly.some(({ causes }) =>
      causes.some(({ id }) => id === cause.id),
    );
  }

  /** The returned state of the criterion. Which feature counts is never decided here (API-076). */
  criterion(candidate: Candidate, subject: SubjectKey): CriterionText | null {
    const { criterion } = candidate;
    const group = this.groups(candidate, subject).find(
      ({ groupId }) => groupId === criterion?.groupId,
    );
    if (!criterion || !group) return null;
    const { present, absent, open, cannotCount, notCounted } = criterion;
    const listed = (label: string, ids: readonly string[], withRecords = true) => ({
      label,
      items: ids.map((id) => {
        const name = this.featureName(id);
        if (!withRecords) return name;
        const records = this.featureRecords(id, group.subject);
        const states = records.map((record) => stateText(record, this.usedComparison(record)));
        return `${name}: ${states.join('; ') || CRITERION.unsettled}`;
      }),
    });
    const counted = present.length + absent.length + open.length + cannotCount.length;
    return {
      rule: this.criterionRule(criterion, group),
      count: [
        ...(group.outcome === 'NOT_SATISFIED' ? [CRITERION.notMet] : []),
        CRITERION.count(present.length, counted, criterion.requiredCount),
        ...(group.outcome === 'NOT_SATISFIED' ? [] : [CRITERION.notExcluded]),
      ].join(' '),
      features: [
        listed(CRITERION.present, present, candidate.category === 'CONTEXTUAL'),
        listed(CRITERION.absent, absent),
        listed(CRITERION.open, open),
        listed(CRITERION.cannotCount, cannotCount),
        listed(CRITERION.notCounted, notCounted),
      ].filter(({ items }) => items.length > 0),
      hasOpen: open.length > 0,
    };
  }

  private criterionRule(criterion: Criterion, { subject }: LogicalGroup): string {
    const age = this.recordsOf(criterion.ageInputIds)
      .map(({ entry }) => entry)
      .join(', ');
    switch (criterion.ageGroup) {
      case 'ADULT':
        return M38(age);
      case 'ADOLESCENT':
        return M37(
          age,
          criterion.notCounted.some((id) =>
            this.featureRecords(id, subject).some(({ state }) => state === 'POSITIVE'),
          ),
        );
      case 'NOT_ESTABLISHED':
        return M36(this.subject(subject));
      case null:
        return '';
    }
  }

  /** The finding behind a counted member. A group of findings is one feature. */
  featureName(id: string): string {
    if (this.edge(id)) return this.edge(id)!.source.name;
    return FEATURE_GROUPS[id] ?? FEATURE_GROUP;
  }

  /**
   * The records behind a feature: those of its own relationships, and those its finding was, or
   * could have been, concluded from.
   */
  private featureRecords(id: string, subject: InternalSubject): CaseRecord[] {
    const group = this.response.logicalGroups.find(
      (item) => item.groupId === id && item.subject === subject,
    );
    const members = group ? group.members.map(({ memberId }) => memberId) : [id];
    const reached = this.response.relationships.reached.filter((item) => {
      const edge = this.edge(item.edgeId);
      return (
        item.subject === subject &&
        item.outcome !== 'UNSUPPORTED' &&
        members.some(
          (member) =>
            item.edgeId === member ||
            (edge &&
              ['supports', 'indicates'].includes(edge.type) &&
              edge.target.id === this.edge(member)?.source.id),
        )
      );
    });
    return this.recordsOf([
      ...new Set(reached.flatMap(({ originalInputIds }) => originalInputIds)),
    ]);
  }

  /** M34 for each returned result that does not fit, in the section of its own person (FAR-115). */
  notFitting(candidate: Candidate, subject: SubjectKey): string[] {
    const records = this.recordsOf([
      ...new Set(candidate.notFitting.flatMap(({ inputIds }) => inputIds)),
    ]);
    return records
      .filter((record) => record.subject === subject)
      .map((record) => {
        const compared = this.usedComparison(record);
        const facts = [
          record.entry && `“${record.entry}”${record.unit && ` ${record.unit}`}`,
          compared,
          record.classification && `classified as ${classificationLabel(record)}`,
          record.state === 'NEGATIVE' && stateLabel(inputDefinition(record.concept), record.state),
        ].filter(Boolean);
        const { name } = inputDefinition(record.concept);
        return M34(facts.length ? `${name} (${facts.join(', ')})` : name);
      });
  }

  /** One basis for the relationships that rest on the same records, in graph order. */
  private basesOf(
    supporting: readonly Pick<Relationship, 'edgeId' | 'originalInputIds'>[],
  ): Basis[] {
    const bases = new Map<string, { records: CaseRecord[]; edges: GraphEdge[] }>();
    for (const edge of this.response.graphEdges) {
      for (const { originalInputIds } of supporting.filter((item) => item.edgeId === edge.id)) {
        const key = [...originalInputIds].sort().join('|');
        const basis = bases.get(key) ?? { records: this.recordsOf(originalInputIds), edges: [] };
        basis.edges.push(edge);
        bases.set(key, basis);
      }
    }
    return withoutRepetition([...bases.values()]);
  }

  /** The passages the backend selected for this person (FAR-092). */
  passages(candidate: Candidate, subject: SubjectKey): Evidence[] {
    return candidate.sourceSummaries
      .filter((item) => subjectKey(item.subject) === subject)
      .flatMap((item) => item.passages)
      .flatMap(({ edgeId, evidenceIndex }) => this.edge(edgeId)?.evidence[evidenceIndex] ?? []);
  }

  /** The causes the backend names on this card for this person (FAR-093). */
  connectedCauses(candidate: Candidate, subject: SubjectKey): ConnectedCause[] {
    return candidate.unevaluatedConnectedCauses
      .filter((item) => subjectKey(item.subject) === subject)
      .flatMap((item) =>
        item.causes.map(({ node, edgeIds }) => ({
          node,
          text: M19(shortName(node)),
          relationships: this.response.relationships.reached.filter(
            (reached) => reached.subject === item.subject && edgeIds.includes(reached.edgeId),
          ),
        })),
      );
  }

  /** The conditions of a candidate that were not met or could not be settled, in words (FAR-021). */
  unmetConditions(candidate: Candidate, subject: SubjectKey): string[] {
    // M34 already says it for a result that does not fit.
    const notFitting = candidate.notFitting.map(({ edgeId }) => edgeId);
    return this.relationships(candidate, subject)
      .filter(({ edgeId }) => !notFitting.includes(edgeId))
      .flatMap((item) => this.conditionText(item) || []);
  }

  /** M25, M26 or M27 for one relationship. Empty if it was met or is outside this version. */
  conditionText({ edgeId, outcome }: Relationship): string {
    const edge = this.edge(edgeId);
    if (!edge || outcome === 'SATISFIED' || outcome === 'UNSUPPORTED') return '';
    const texts = this.onlyConsidered(edge.target) ? UNMET_CONSIDERATION : UNMET;
    return texts[outcome](shortName(edge.source), causeInSentence(edge.target));
  }

  /** Records through which a candidate is connected, without repeating one. */
  connected(candidate: Candidate, subject: SubjectKey): CaseRecord[] {
    return this.recordsOf([
      ...new Set(this.relationships(candidate, subject).flatMap(recordsRead)),
    ]);
  }

  openQuestion(candidate: Candidate, subject: SubjectKey): UnresolvedTarget[] {
    return this.response.coverage.unresolvedTargets.filter(
      (target) => target.node.id === candidate.node.id && subjectKey(target.subject) === subject,
    );
  }

  link({ node, subject }: Investigation): InvestigationLink {
    return { partner: subject, investigation: node.id };
  }

  /** The accessible name of a link, so that several of them can be told apart. */
  linkName({ node, subject }: Investigation): string {
    return `${GO_TO_QUESTIONS}: ${node.name} (${this.subject(subject)})`;
  }

  /** The returned contradictions that name at least one of these records. */
  conflictsOf(records: readonly CaseRecord[]): InvestigationRecordConflict[] {
    return this.response.investigationRecordConflicts.filter(({ inputIds }) =>
      records.some(({ id }) => inputIds.includes(id)),
    );
  }

  /** What the records disagree about, and why a result matters if one of them has it. */
  conflictTexts({ inputIds, kinds }: InvestigationRecordConflict): string[] {
    const concernsPerformance = kinds.some((kind) => kind !== 'APPLICABILITY');
    return [
      ...kinds.map((kind) => CONFLICT_KINDS[kind]),
      ...(concernsPerformance && this.recordsOf(inputIds).some(resultIsEvidence)
        ? [RESULT_IS_EVIDENCE]
        : []),
    ];
  }

  opensOnlyForPartnerEvaluation(target: UnresolvedTarget): boolean {
    return onlyPartnerEvaluation(target);
  }

  /** M10 if it applies, then the text of the returned status and of each returned reason. */
  statusMessages(investigation: Investigation, target: InvestigationTarget): string[] {
    const question = this.response.coverage.unresolvedTargets.find(
      (item) => item.node.id === target.targetNodeId && item.subject === investigation.subject,
    );
    return [
      ...(question && onlyPartnerEvaluation(question) ? [M10] : []),
      ...this.statusTexts(investigation, target),
    ];
  }

  /**
   * The returned limitations of the investigation and its records, without those that a status
   * message on the same card already states.
   */
  entryLimitations({ investigation, targets }: InvestigationEntry): Limitation[] {
    const messages = targets.flatMap((target) => this.statusTexts(investigation, target));
    const states = (...texts: string[]) =>
      texts.some((text) => messages.some((message) => message.includes(text)));
    const stated: Readonly<Record<string, boolean>> = {
      // The limitation belongs to the Outstanding question, where the text above them states it.
      NOT_AN_INSTRUCTION_TO_ORDER: investigation.targets.some(
        ({ status }) => status === 'OUTSTANDING',
      ),
      PERFORMANCE_UNKNOWN: states(REASONS.PERFORMANCE_UNKNOWN, REASONS.PERFORMANCE_NOT_RECORDED),
      APPLICABILITY_UNKNOWN: states(REASONS.APPLICABILITY_UNKNOWN),
      RESULT_INTERPRETATION_NOT_APPROVED: states(M16_RESULT),
    };
    return [
      ...investigation.limitations,
      ...investigation.records.flatMap((record) => record.limitations),
    ].filter(({ code }) => !stated[code]);
  }

  related(investigation: Investigation): CaseRecord[] {
    return this.recordsOf([
      ...new Set(investigation.relatedResults.map((result) => result.inputId)),
    ]);
  }

  /** Whether an investigation starts closed: it is not suggested, and there are several (FAR-117). */
  startsClosed({ status }: InvestigationEntry, all: readonly InvestigationEntry[]): boolean {
    return status !== 'OUTSTANDING' && all.filter((e) => e.status !== 'OUTSTANDING').length > 1;
  }

  /** Performed, but without a result, so the doctor can still add it (amendment, Section 3.2). */
  lacksResult({ investigation, status }: InvestigationEntry): boolean {
    return status === 'PERFORMED' && !recordsResult(investigation);
  }

  /** Why the investigation is relevant for this question, one text for each returned rule. */
  relevanceTexts(investigation: Investigation, target: InvestigationTarget): string[] {
    return target.relevance.flatMap((item) => this.relevanceText(investigation, target, item));
  }

  /** Every relationship behind the relevance that is not the investigation's own. */
  relevanceEdges(targets: readonly InvestigationTarget[]): GraphEdge[] {
    const own = targets.map(({ edgeId }) => edgeId);
    const ids = targets.flatMap(({ relevance }) => relevance.flatMap(({ edgeIds }) => edgeIds));
    return [...new Set(ids)].filter((id) => !own.includes(id)).flatMap((id) => this.edge(id) ?? []);
  }

  private relevanceText(
    { subject }: Investigation,
    { targetNodeId }: InvestigationTarget,
    { rule, edgeIds }: Relevance,
  ): string[] {
    const edges = edgeIds.flatMap((id) => this.edge(id) ?? []);
    switch (rule) {
      case 'OPEN_CAUSE':
        return [...new Set(edges.map(({ target }) => target.id))].map((id) => {
          const own = edges.filter(({ target }) => target.id === id);
          return RELEVANCE.OPEN_CAUSE(
            inSentence(own.map(({ source }) => source)),
            causeInSentence(own[0].target),
          );
        });
      case 'LISTED_CAUSE':
        return edges
          .filter(({ source }) => source.id === targetNodeId)
          .map(({ source, target }) =>
            RELEVANCE.LISTED_CAUSE(
              inSentence([source]),
              inSentence([target]),
              inSentence(
                edges
                  .filter((edge) => edge.target.id === target.id && edge.source !== source)
                  .map((edge) => edge.source),
              ),
            ),
          );
      case 'CONDITION': {
        const question = this.response.coverage.unresolvedTargets.find(
          (item) => item.node.id === targetNodeId && item.subject === subject,
        );
        const records = this.recordsOf(question?.upstreamInputIds ?? []);
        return records.length ? [RELEVANCE.CONDITION(records.map(classifiedText).join('; '))] : [];
      }
      // M10 says it at the question.
      case 'PARTNER_EVALUATION':
        return [];
    }
  }

  /**
   * The citations a suggestion rests on: those of the investigation for its question, and those
   * that connect a recorded finding with the same question, such as an indication (NSR-002).
   */
  sources(targets: readonly InvestigationTarget[]): string[] {
    const edges = targets.flatMap((target) => [
      this.edge(target.edgeId),
      ...target.relevance
        .filter(({ rule }) => rule === 'OPEN_CAUSE')
        .flatMap(({ edgeIds }) => edgeIds.map((id) => this.edge(id)))
        .filter((edge) => edge?.target.id === target.targetNodeId),
    ]);
    return citations(edges.flatMap((edge) => edge ?? []));
  }

  /** The source and page of M32. The identifier is in “Reference details” (FAR-077). */
  withheldSource({ withheld }: InvestigationTarget): string {
    if (!withheld) return '';
    const source = this.source(withheld.sourceReference);
    return [source?.document, source?.year, withheld.locator].filter(Boolean).join(', ');
  }

  /** The approved text without identifiers. The organization and the page name the source. */
  guidelineNote({ id }: GuidelineNote): string {
    return GUIDELINE_NOTES[id]?.replaceAll(/SRC-\d+ /g, '') ?? UNKNOWN_NOTE;
  }

  /** Any citation of a source in this response, for its title and year. */
  source(id: string): Evidence | undefined {
    return this.response.graphEdges
      .flatMap(({ evidence }) => evidence)
      .find(({ sourceId }) => sourceId === id);
  }

  private workup(parts: readonly { readonly node: NodeRef }[]): string {
    return parts.length ? M35(parts.map(({ node }) => node.name).join(', ')) : '';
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
    ({ input, mapping }) => {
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
      const joint = this.response.relationships.reached.filter(
        (item) =>
          item.outcome !== 'UNSUPPORTED' &&
          item.contributingInputIds.includes(input.id) &&
          !item.excludedInputIds.includes(input.id),
      );
      const description =
        mapping.status === 'OUT_OF_CONTRACT'
          ? W8
          : mapping.status === 'UNMAPPED'
            ? this.unusedText(record)
            : inapplicable
              ? W7
              : evaluated.length
                ? ''
                : joint.length
                  ? JOINT_USE(this.causesOf(joint))
                  : reached.length
                    ? W5
                    : W6;
      const used = inapplicable ? [] : evaluated;
      return {
        record,
        used:
          !description ||
          description === W3 ||
          description === AGE_USE ||
          (!evaluated.length && joint.length > 0),
        description,
        conditions: used.flatMap((item) => this.conditionText(item) || []),
        outcomes: used.map(
          (item) => `${this.relationshipName(item.edgeId)}: ${OUTCOMES[item.outcome]}`,
        ),
        notes: inapplicable ? [limitationText('RELATIONSHIP_NOT_EVALUABLE')] : [],
        evaluated: used,
      };
    },
  );

  private causesOf(relationships: readonly Relationship[]): string {
    const targets = relationships.flatMap(({ edgeId }) => this.edge(edgeId)?.target ?? []);
    return [...new Map(targets.map((node) => [node.id, causeInSentence(node)])).values()].join(
      ' and ',
    );
  }

  /**
   * W1. Time trying to conceive can lead to a question, which then names the record (W3, W4). The
   * age of the Female partner is used without a graph mapping, so W1 would be wrong for it.
   */
  private unusedText({ id, concept, subject }: CaseRecord): string {
    if (isRequired(concept, subject)) return AGE_USE;
    if (concept !== TRYING_DURATION_KEY) return W1;
    return this.response.coverage.unresolvedTargets.some(({ upstreamInputIds }) =>
      upstreamInputIds.includes(id),
    )
      ? W3
      : W4;
  }

  private statusTexts(investigation: Investigation, target: InvestigationTarget): string[] {
    const results = (records: readonly CaseRecord[]) => records.map(resultText).join('; ');
    switch (target.status) {
      case 'OUTSTANDING':
        return [
          target.reasons.map((reason) => this.reasonText(investigation, target, reason)).join(' '),
        ];
      case 'RECORD_UNCLEAR':
        return [M13];
      case 'PERFORMED':
        return [`${M16} ${recordsResult(investigation) ? M16_RESULT : M16_NO_RESULT}`];
      case 'RESULT_RECORDED':
        return [M14(results(this.answering(investigation, target)))];
      case 'WITHHELD':
        return [M32(this.recordedLow(target))];
      case 'NOT_APPLICABLE': {
        const related = results(this.related(investigation));
        return [related ? `${M17} ${M17_RELATED(related)}` : M17];
      }
    }
  }

  private reasonText(
    investigation: Investigation,
    target: InvestigationTarget,
    reason: InvestigationReason,
  ): string {
    switch (reason) {
      case 'RECORDS_CONTRADICT':
        return M13;
      case 'RELATED_RESULT_RECORDED':
        return M14(this.answering(investigation, target).map(resultText).join('; '));
      case 'PARTIAL_RELATED_RESULT':
        return PARTIAL_RESULT(
          this.answering(investigation, target)
            .map(({ concept }) => inputDefinition(concept).name)
            .join(', '),
          target.missingInputKeys.map((key) => inputDefinition(key).name).join(', '),
        );
      default:
        return REASONS[reason];
    }
  }

  /** The related results of this question only. Those of another question do not answer it. */
  private answering(investigation: Investigation, { edgeId }: InvestigationTarget): CaseRecord[] {
    return this.recordsOf(
      investigation.relatedResults.filter((item) => item.edgeId === edgeId).map((r) => r.inputId),
    );
  }

  /** The returned results behind M32. A range comparison is never called low (FAR-112). */
  private recordedLow({ withheld }: InvestigationTarget): string {
    const records = this.recordsOf(withheld?.inputIds ?? []);
    const low = (items: readonly CaseRecord[], text: string) => {
      const names = items.map(({ concept }) =>
        inputDefinition(concept).name.replace(/ result$/, ''),
      );
      const [first = '', ...others] = [...new Set(names)].map((name) =>
        /^[A-Z]{2}/.test(name) ? name : name.toLowerCase(),
      );
      return first
        ? [`${[first, ...others].join(' and ')} ${others.length ? 'are' : 'is'} ${text}`]
        : [];
    };
    return [
      ...low(
        records.filter(({ classification }) => classification),
        'recorded as low',
      ),
      ...low(
        records.filter(({ classification }) => !classification),
        'below the entered reference range',
      ),
    ].join(' and ');
  }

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
      .flatMap((group) => this.present(group));
  }

  /**
   * The relationships that count in a group, also inside a group that is a member. A group that
   * counts features says which ones count. In any other group each satisfied member does.
   */
  private present({ members, operator, subject }: LogicalGroup): Relationship[] {
    return members
      .filter(({ countsAs, outcome }) =>
        operator === 'AT_LEAST' ? countsAs === 'PRESENT' : outcome === 'SATISFIED',
      )
      .flatMap(({ memberId, refType, traceId }) =>
        refType === 'LOGICAL_GROUP'
          ? this.response.logicalGroups
              .filter((group) => group.groupId === memberId && group.subject === subject)
              .flatMap((group) => this.present(group))
          : this.byTrace(traceId ? [traceId] : []),
      )
      .filter(({ outcome }) => outcome === 'SATISFIED');
  }
}

/**
 * The records behind a result. A condition can need a further record, such as FSH beside estradiol.
 * A relationship that was not evaluated read none of them (FAR-060).
 */
export function recordsRead({
  outcome,
  originalInputIds,
  contributingInputIds,
  excludedInputIds,
}: Relationship): string[] {
  if (outcome === 'UNSUPPORTED') return originalInputIds;
  const further = contributingInputIds.filter((id) => !excludedInputIds.includes(id));
  return [...new Set([...originalInputIds, ...further])];
}

function recordsIn(bases: readonly Basis[]): CaseRecord[] {
  return bases.flatMap(({ records }) => records.map(({ record }) => record));
}

/** What a comparison means, or why there is none (amendment, Section 2.3). */
function comparisonNotes(
  record: CaseRecord,
  { position, reason, differsFromClassification, usedInEvaluation }: RangeComparison,
): string[] {
  if (position === 'NOT_COMPARED')
    return reason && NOT_COMPARED[reason] ? [NOT_COMPARED[reason]] : [];
  return [
    ...(usedInEvaluation ? [RANGE_USED] : []),
    ...(differsFromClassification ? [RANGE_DIFFERS(classificationLabel(record), position)] : []),
    RANGE_LIMITS,
  ];
}

/** Every limitation in the response, at any depth. */
function limitationsIn(value: unknown): Limitation[] {
  if (typeof value !== 'object' || value === null) return [];
  return Object.entries(value).flatMap(([key, item]) =>
    key === 'limitations' ? (item as Limitation[]) : limitationsIn(item),
  );
}

/** Something was recorded for a field that offers a classification, but none was chosen (M28). */
function isNotClassified(record: CaseRecord): boolean {
  return (
    record.state === 'POSITIVE' &&
    !record.classification &&
    classificationOptions(inputDefinition(record.concept)).length > 0
  );
}

/** A description that was entered is shown, also if the origin is not established. */
export function originText(
  label: string,
  origin: string | null,
  description?: string | null,
): string {
  const known = knownOrigin(origin);
  if (!known) return description ? `${label}: ${description}` : '';
  return `${label}: ${known}${description ? ` (${description})` : ''}`;
}

/** An origin that is not established says nothing, so it is not shown in the results. */
export function knownOrigin(origin: string | null): string {
  return origin === 'UNRESOLVED' ? '' : optionLabel(ORIGINS, origin, '');
}

const STATUS_LABELS: ReadonlyMap<InvestigationStatus, string> = new Map(STATUSES);

/** Only the returned parts. The identifier and the address stay in the detail (FAR-077). */
export function citation({ document, year, locator }: Evidence): string {
  return [document, year, locator].filter(Boolean).join(', ');
}

/** Each document once, with every place in it. */
export function citations(edges: readonly GraphEdge[]): string[] {
  const evidence = edges.flatMap((edge) => edge.evidence);
  return [...new Set(evidence.map(({ sourceId }) => sourceId))].map((id) => {
    const own = evidence.filter(({ sourceId }) => sourceId === id);
    const places = [...new Set(own.flatMap(({ locator }) => locator ?? []))];
    return citation({ ...own[0], locator: places.join('; also ') });
  });
}

/** An established abbreviation, or the complete name with a small first letter. */
function causeInSentence(cause: NodeRef): string {
  const short = shortName(cause);
  return short === cause.name ? inSentence([cause]) : short;
}

function byStatus(investigation: Investigation): InvestigationEntry[] {
  return STATUSES.map(([status]) => ({
    investigation,
    status,
    targets: investigation.targets.filter((target) => target.status === status),
  })).filter(({ targets }) => targets.length > 0);
}

/** The backend marks each record of the investigation that contains a result (API-069). */
function recordsResult(investigation: Investigation): boolean {
  return investigation.records.some((record) =>
    record.limitations.some(({ code }) => code === 'RESULT_INTERPRETATION_NOT_APPROVED'),
  );
}

/**
 * The record contains a result, and the doctor left the performance question unanswered. Only then
 * does the result count (Clinical Input Model, Section 13.2). It explains a returned contradiction
 * and never establishes one.
 */
function resultIsEvidence(record: CaseRecord): boolean {
  return record.performance === null && (record.state === 'POSITIVE' || record.entry !== '');
}

/** The name of the input, with the entry if there is one. */
function resultText(record: CaseRecord): string {
  const { name } = inputDefinition(record.concept);
  return record.entry ? `${name}, “${record.entry}”${record.unit && ` ${record.unit}`}` : name;
}

/** The same with the classification a person recorded. */
function classifiedText(record: CaseRecord): string {
  return record.classification
    ? `${resultText(record)}, recorded as ${classificationLabel(record)}`
    : resultText(record);
}

/** The same for a feature that is not present, where an unknown or negative answer matters. */
function stateText(record: CaseRecord, compared: string): string {
  const definition = inputDefinition(record.concept);
  if (record.state && (record.state !== 'POSITIVE' || !(record.entry || record.classification))) {
    return `${definition.name}, ${stateLabel(definition, record.state)}`;
  }
  return isNotClassified(record)
    ? `${resultText(record)}, ${compared || 'not classified'}`
    : classifiedText(record);
}

function lowerFirst(text: string): string {
  return text.charAt(0).toLowerCase() + text.slice(1);
}

/**
 * Marks a record that already stands further up on the card. If the card has several records of
 * the same input, each is shown in full, because the reference would not say which one is meant.
 */
function withoutRepetition(
  bases: readonly { records: readonly CaseRecord[]; edges: readonly GraphEdge[] }[],
): Basis[] {
  const all = new Set(bases.flatMap(({ records }) => records));
  const shown = new Set<CaseRecord>();
  return bases.map(({ records, edges }) => ({
    edges,
    records: records.map((record) => {
      const repeated =
        shown.has(record) &&
        [...all].filter((item) => item.concept === record.concept).length === 1;
      shown.add(record);
      return { record, repeated };
    }),
  }));
}

/** The familiar abbreviation at the end of a graph name, or the complete name (M19). */
function shortName({ name }: NodeRef): string {
  const short = /\(([^()]+)\)$/.exec(name)?.[1];
  return short && FAMILIAR_ABBREVIATIONS.includes(short) ? short : name;
}

function coverageText({ supportable, considerOnly, notEvaluated }: CauseCoverage): CoverageText {
  return {
    supportable: supportable
      .filter(({ causes }) => causes.length > 0)
      .map(({ subject, causes }) => ({
        subject: subjectLabel(subjectKey(subject)),
        // “Only” as in the approved notice for the Male partner, who has two of these causes.
        text: [
          (causes.length < 3 ? M20.supportOnly : M20.support)(inSentence(causes)),
          ...considerOnly.filter((item) => item.subject === subject).map(considerText),
        ].join(' '),
      })),
    maleFactorNotEvaluated: notEvaluated.some(({ id }) => id === MALE_FACTOR),
    notEvaluated: inSentence(notEvaluated.filter(({ id }) => id !== MALE_FACTOR)),
  };
}

/** The approved sentence names the TSH result. Another cause has a general one. */
function considerText({ causes }: CauseCoverage['considerOnly'][number]): string {
  if (!causes.length) return '';
  return causes.every(({ id }) => id === 'THYROID_DYSFUNCTION')
    ? M20.considerThyroid
    : M20.consider(inSentence(causes));
}

/**
 * Lists causes inside a sentence, with a small first letter. A name for which that is wrong, such
 * as one that begins with a person's name, needs a review before it enters the graph.
 */
function inSentence(causes: readonly NodeRef[]): string {
  const names = causes.map(({ name }) => name.charAt(0).toLowerCase() + name.slice(1));
  const last = names.pop() ?? '';
  return names.length ? `${names.join(', ')} and ${last}` : last;
}

function onlyPartnerEvaluation(target: UnresolvedTarget): boolean {
  return target.bases.length > 0 && target.bases.every((basis) => basis === 'PARTNER_EVALUATION');
}
