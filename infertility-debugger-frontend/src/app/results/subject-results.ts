import { Component, computed, input, output } from '@angular/core';

import type { SubjectKey } from '../model/case';
import { subjectLabel } from '../model/case';
import { RecordSummary } from '../shared/record-summary';
import { CandidateCard } from './candidate-card';
import { LimitationList } from './limitation-list';
import { RelationshipDetail } from './relationship-detail';
import { ResultPart } from './result-part';
import type { ResultView } from './result-view';
import { SuggestionCard } from './suggestion-card';
import { M1, M7, OUTCOMES } from './wording';

/** The result parts of the female partner, the male partner or the couple. */
@Component({
  selector: 'app-subject-results',
  imports: [
    CandidateCard,
    LimitationList,
    RecordSummary,
    RelationshipDetail,
    ResultPart,
    SuggestionCard,
  ],
  templateUrl: './subject-results.html',
})
export class SubjectResults {
  readonly view = input.required<ResultView>();
  readonly subject = input.required<SubjectKey>();
  readonly stale = input.required<boolean>();
  readonly showCase = output<void>();

  protected readonly outcomes = OUTCOMES;
  protected readonly text = { M1, M7 };
  protected readonly items = computed(() => this.view().of(this.subject()));
  protected readonly name = computed(() => subjectLabel(this.subject()).toLowerCase());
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
