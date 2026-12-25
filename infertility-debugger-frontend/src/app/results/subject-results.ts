import { Component, computed, input, output } from '@angular/core';

import type { SubjectKey } from '../model/case';
import { subjectLabel } from '../model/case';
import type { InvestigationLink } from '../shared/investigation-link';
import { RecordSummary } from '../shared/record-summary';
import { CandidateCard } from './candidate-card';
import { InvestigationCard } from './investigation-card';
import { LimitationList } from './limitation-list';
import { RecordConflicts } from './record-conflicts';
import { RecordList } from './record-list';
import { RelationshipDetail } from './relationship-detail';
import { ResultPart } from './result-part';
import type { ResultView } from './result-view';
import { GO_TO_QUESTIONS, M1, M7, NOT_EVALUABLE, OUTCOMES, STATUSES } from './wording';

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
    RelationshipDetail,
    ResultPart,
  ],
  templateUrl: './subject-results.html',
})
export class SubjectResults {
  readonly view = input.required<ResultView>();
  readonly subject = input.required<SubjectKey>();
  readonly stale = input.required<boolean>();
  readonly followed = output<InvestigationLink>();

  protected readonly outcomes = OUTCOMES;
  protected readonly text = { GO_TO_QUESTIONS, M1, M7, NOT_EVALUABLE };
  protected readonly items = computed(() => this.view().of(this.subject()));
  protected readonly name = computed(() => subjectLabel(this.subject()).toLowerCase());
  /** Each status that was returned, in the order of Section 34. */
  protected readonly statusGroups = computed(() =>
    STATUSES.map(([status, label]) => ({
      status,
      label,
      entries: this.items().investigations.filter((entry) => entry.status === status),
    })).filter(({ entries }) => entries.length > 0),
  );
  protected readonly hasSuggestion = computed(() =>
    this.items().investigations.some(({ status }) => status === 'OUTSTANDING'),
  );
  protected readonly notEvaluable = computed(() =>
    this.items().questions.filter(({ discoverable }) => !discoverable),
  );
  protected readonly hasContext = computed(() =>
    Object.values(this.items().context).some((candidates) => candidates.length > 0),
  );
  protected readonly contextGroups = [
    ['STRUCTURAL_OR_UNSUPPORTED', 'Contextual: Structural or unsupported'],
    [
      'NO_CURRENT_GRAPH_SUPPORTED_SUPPORT',
      'Contextual: No current graph-supported support from evaluated findings',
    ],
    ['NOT_EVALUABLE', 'Contextual: Not evaluable'],
  ] as const;
}
