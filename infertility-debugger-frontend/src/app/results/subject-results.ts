import { Component, computed, input, output } from '@angular/core';

import type { CaseRecord, SubjectKey } from '../model/case';
import { inputDefinition } from '../model/input-catalog';
import type { ResultLink } from '../shared/investigation-link';
import { RecordSummary } from '../shared/record-summary';
import { ReferenceDetails } from '../shared/reference-details';
import { CandidateCard } from './candidate-card';
import { InvestigationCard } from './investigation-card';
import { LimitationList } from './limitation-list';
import { RecordConflicts } from './record-conflicts';
import { RecordList } from './record-list';
import { RelationshipDetail } from './relationship-detail';
import { ResultGroup } from './result-group';
import type { Candidate } from '../api/contract';
import type { ResultView } from './result-view';
import {
  GO_TO_QUESTIONS,
  GUIDELINE_NOTES,
  GUIDELINE_TOPICS,
  M31_DECISION,
  M33,
  M7,
  STALE,
  STATUSES,
} from './wording';

/** The result parts of the female partner, the male partner or the couple. */
@Component({
  selector: 'app-subject-results',
  imports: [
    CandidateCard,
    InvestigationCard,
    LimitationList,
    RecordConflicts,
    RecordList,
    RecordSummary,
    ReferenceDetails,
    RelationshipDetail,
    ResultGroup,
  ],
  templateUrl: './subject-results.html',
})
export class SubjectResults {
  readonly view = input.required<ResultView>();
  readonly subject = input.required<SubjectKey>();
  readonly stale = input.required<boolean>();
  readonly followed = output<ResultLink>();

  protected readonly text = {
    GO_TO_QUESTIONS,
    GUIDELINE_NOTES,
    GUIDELINE_TOPICS,
    M31_DECISION,
    M33,
    M7,
    STALE,
  };
  protected readonly items = computed(() => this.view().of(this.subject()));
  /** Only an Outstanding investigation is a suggestion (FAR-041). */
  protected readonly suggestions = computed(() =>
    this.items().investigations.filter(({ status }) => status === 'OUTSTANDING'),
  );
  protected readonly suggestedNames = computed(() =>
    this.suggestions().map(({ investigation }) => investigation.node.name),
  );
  protected readonly suggestionsLimited = computed(() =>
    this.suggestions().some((entry) => this.view().entryLimitations(entry).length > 0),
  );
  protected readonly classifyNames = computed(() =>
    this.items().classify.map(({ record }) => inputDefinition(record.concept).name),
  );
  /** Each other status that was returned, in the order of Section 34. */
  protected readonly statusGroups = computed(() =>
    STATUSES.filter(([status]) => status !== 'OUTSTANDING')
      .map(([status, label]) => ({
        status,
        label,
        entries: this.items().investigations.filter((entry) => entry.status === status),
      }))
      .filter(({ entries }) => entries.length > 0),
  );
  protected readonly suggests = computed(() =>
    this.items().questions.some((question) => question.suggested.length > 0),
  );
  protected readonly hasContext = computed(() =>
    Object.values(this.items().context).some((candidates) => candidates.length > 0),
  );
  /** A part without content is left out with its heading (FAR-102). */
  protected readonly hasCauses = computed(() => {
    const { clarification, groupedElsewhere, unresolvedCouple } = this.items();
    return (
      this.hasContext() ||
      [clarification, groupedElsewhere, unresolvedCouple].some((list) => list.length)
    );
  });
  /** In the order in which the group shows them. */
  protected readonly otherCauseNames = computed(() => {
    const { clarification, groupedElsewhere, unresolvedCouple, context } = this.items();
    return this.causeNames([
      ...clarification,
      ...groupedElsewhere,
      ...this.contextGroups.flatMap(([key]) => context[key] ?? []),
      ...unresolvedCouple,
    ]);
  });
  protected readonly derivedNames = computed(() =>
    this.items().derived.map((item) => this.view().name(item.derivedConceptId!)),
  );
  protected readonly questionNames = computed(() => this.items().questions.map(({ name }) => name));
  /** With the status, because a name alone could be read as a suggestion (CFC-064). */
  protected readonly otherInvestigationNames = computed(() =>
    this.statusGroups().flatMap(({ label, entries }) =>
      entries.map(({ investigation }) => `${investigation.node.name} (${label.toLowerCase()})`),
    ),
  );
  protected readonly guidelineNames = computed(() =>
    this.items().notes.map(({ id }) => GUIDELINE_TOPICS[id] ?? 'Guideline note'),
  );
  protected readonly otherRecordNames = computed(() =>
    this.recordNames(this.items().other.map(({ record }) => record)),
  );
  /** Which groups contain a limitation that needs attention (CFC-062). */
  protected readonly limits = computed(() => this.view().visibleLimitations(this.items()));

  protected recordNames(records: readonly CaseRecord[]): string[] {
    return records.map(({ concept }) => inputDefinition(concept).name);
  }

  protected causeNames(candidates: readonly Candidate[]): string[] {
    return candidates.map(({ node }) => node.name);
  }

  protected readonly contextGroups = [
    ['STRUCTURAL_OR_UNSUPPORTED', 'This version cannot evaluate these'],
    ['NO_CURRENT_GRAPH_SUPPORTED_SUPPORT', 'Evaluated, but not supported'],
    ['NOT_EVALUABLE', 'Cannot currently be assessed'],
  ] as const;
}
