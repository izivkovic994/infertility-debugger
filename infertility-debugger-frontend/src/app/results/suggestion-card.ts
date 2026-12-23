import { Component, computed, input } from '@angular/core';

import type { Suggestion } from '../api/contract';
import { RecordSummary } from '../shared/record-summary';
import { EvidenceList } from './evidence-list';
import { LimitationList } from './limitation-list';
import type { ResultView } from './result-view';
import { M10 } from './wording';

/** One investigation for one person, with every question it is linked to (FAR-040). */
@Component({
  selector: 'app-suggestion-card',
  imports: [EvidenceList, LimitationList, RecordSummary],
  template: `
    @let item = suggestion();
    @let result = view();
    <article class="candidate">
      <h5>{{ item.node.name }}</h5>
      <p>
        Concerns: <strong>{{ result.subject(item.subject) }}</strong>
      </p>
      <p>An investigation that the graph links to an unresolved question:</p>
      <ul>
        @for (target of item.targets; track target.edgeId) {
          <li>
            {{ result.name(target.targetNodeId) }}
            @if (result.opensForPartnerEvaluation(item, target.targetNodeId)) {
              <span>– {{ m10 }}</span>
            }
          </li>
        }
      </ul>
      <app-limitation-list [limitations]="limitations()" />
      <p class="hint">What is recorded about it:</p>
      @for (record of result.suggestionRecords(item); track record.id) {
        <app-record-summary [record]="record" [subject]="result.recordSubject(record)" />
      }
      <details>
        <summary>Relationship and evidence</summary>
        @for (target of item.targets; track target.edgeId) {
          <div class="relationship">
            <p>
              <strong>{{ result.relationshipName(target.edgeId) }}</strong>
              <span class="ids">{{ target.edgeId }}</span>
            </p>
            @if (result.edge(target.edgeId); as edge) {
              <p class="graph-text">{{ edge.description }}</p>
              <app-evidence-list [evidence]="edge.evidence" />
            }
          </div>
        }
      </details>
    </article>
  `,
})
export class SuggestionCard {
  readonly view = input.required<ResultView>();
  readonly suggestion = input.required<Suggestion>();
  protected readonly m10 = M10;
  protected readonly limitations = computed(() =>
    this.view().suggestionLimitations(this.suggestion()),
  );
}
