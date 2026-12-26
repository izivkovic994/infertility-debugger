import { Component, computed, input } from '@angular/core';

import type { Relationship } from '../api/contract';
import { subjectKey } from '../model/case';
import { EvidenceList } from './evidence-list';
import { LimitationList } from './limitation-list';
import { RecordList } from './record-list';
import type { ResultView } from './result-view';
import { recordsRead } from './result-view';
import { OUTCOMES } from './wording';

/** One evaluated relationship: record, path, description, outcome, limitations and evidence. */
@Component({
  selector: 'app-relationship-detail',
  imports: [EvidenceList, LimitationList, RecordList],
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
      <app-record-list
        [view]="result"
        [records]="result.recordsOf(read())"
        [section]="section()"
        [notes]="false"
      />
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
  protected readonly read = computed(() => recordsRead(this.relationship()));
  protected readonly section = computed(() => subjectKey(this.relationship().subject));
  protected readonly edge = computed(() => this.view().edge(this.relationship().edgeId));
  protected readonly path = computed(() => {
    const { nodePath } = this.relationship();
    if (nodePath.length < 2) return '';
    const [recorded, ...derived] = nodePath.map((id) => this.view().name(id));
    return [recorded, ...derived.map((name) => `${name} (concluded by the application)`)].join(
      ' → ',
    );
  });
}
