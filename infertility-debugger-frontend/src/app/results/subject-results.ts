import { Component, computed, input, output } from '@angular/core';

import type { SubjectKey } from '../model/case';
import type { ResultLink } from '../shared/investigation-link';
import { RecordSummary } from '../shared/record-summary';
import { ReferenceDetails } from '../shared/reference-details';
import { CandidateCard } from './candidate-card';
import { InvestigationCard } from './investigation-card';
import { LimitationList } from './limitation-list';
import { RecordConflicts } from './record-conflicts';
import { RecordList } from './record-list';
import { RelationshipDetail } from './relationship-detail';
import { ResultPart } from './result-part';
import type { ResultView } from './result-view';
import {
  GO_TO_QUESTIONS,
  GUIDELINE_NOTES,
  GUIDELINE_TOPICS,
  M31_DECISION,
  M33,
  M7,
  OPEN_QUESTIONS,
  STALE,
  STATUSES,
  TO_CONSIDER,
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
    ResultPart,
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
    OPEN_QUESTIONS,
    STALE,
    TO_CONSIDER,
  };
  protected readonly items = computed(() => this.view().of(this.subject()));
  /** Each status that was returned, in the order of Section 34. */
  protected readonly statusGroups = computed(() =>
    STATUSES.map(([status, label]) => ({
      status,
      label,
      entries: this.items().investigations.filter((entry) => entry.status === status),
    })).filter(({ entries }) => entries.length > 0),
  );
  protected readonly suggests = computed(() =>
    this.items().questions.some((question) => question.suggested.length > 0),
  );
  protected readonly hasContext = computed(() =>
    Object.values(this.items().context).some((candidates) => candidates.length > 0),
  );
  /** A part without content is left out with its heading (FAR-102). */
  protected readonly hasCauses = computed(() => {
    const { supported, toConsider, clarification, groupedElsewhere, unresolvedCouple } =
      this.items();
    return (
      this.hasContext() ||
      [supported, toConsider, clarification, groupedElsewhere, unresolvedCouple].some(
        (list) => list.length,
      )
    );
  });
  protected readonly contextGroups = [
    ['STRUCTURAL_OR_UNSUPPORTED', 'This version cannot evaluate these'],
    ['NO_CURRENT_GRAPH_SUPPORTED_SUPPORT', 'Evaluated, but not supported'],
    ['NOT_EVALUABLE', 'Cannot currently be assessed'],
  ] as const;
}
