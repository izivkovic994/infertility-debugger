import { Component, computed, input } from '@angular/core';

import type { Relationship } from '../api/contract';
import { EvidenceList } from './evidence-list';
import { LimitationList } from './limitation-list';
import type { ResultView } from './result-view';
import { OUTCOMES } from './wording';

/** One evaluated relationship: record, path, description, outcome, limitations and evidence. */
@Component({
  selector: 'app-relationship-detail',
  imports: [EvidenceList, LimitationList],
  template: `
    @let item = relationship();
    @let result = view();
    <div class="relationship">
      <p>
        <strong>{{ result.relationshipName(item.edgeId) }}</strong>
        <span class="ids">{{ item.edgeId }}</span>
      </p>
      <p>
        <span class="outcome">{{ outcomes[item.outcome] }}</span> for
        {{ result.subject(item.subject) }}
      </p>
      <p class="hint">From:</p>
      <ul>
        @for (record of result.recordsOf(item.originalInputIds); track record.id) {
          <li>{{ result.brief(record) }}</li>
        }
      </ul>
      @if (path()) {
        <p>Path in the graph: {{ path() }}</p>
      }
      @if (edge(); as definition) {
        <p class="graph-text">{{ definition.description }}</p>
      }
      <app-limitation-list [limitations]="item.limitations" [showIds]="true" />
      @if (edge(); as definition) {
        <details>
          <summary>Evidence</summary>
          <app-evidence-list [evidence]="definition.evidence" />
        </details>
      }
    </div>
  `,
})
export class RelationshipDetail {
  readonly view = input.required<ResultView>();
  readonly relationship = input.required<Relationship>();

  protected readonly outcomes = OUTCOMES;
  protected readonly edge = computed(() => this.view().edge(this.relationship().edgeId));
  protected readonly path = computed(() => {
    const { nodePath } = this.relationship();
    if (nodePath.length < 2) return '';
    const [recorded, ...derived] = nodePath.map((id) => this.view().name(id));
    return [recorded, ...derived.map((name) => `${name} (derived by the application)`)].join(' → ');
  });
}
