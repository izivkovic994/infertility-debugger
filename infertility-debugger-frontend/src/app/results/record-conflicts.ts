import { Component, computed, input } from '@angular/core';

import type { CaseRecord } from '../model/case';
import type { ResultView } from './result-view';
import { M13 } from './wording';

/**
 * The contradictions the backend returned for these records (FAR-095). It is a fact about the
 * records, not an error, and prefers none of them.
 */
@Component({
  selector: 'app-record-conflicts',
  template: `
    @for (conflict of conflicts(); track conflict.node.id + conflict.subject) {
      <p class="record-conflict">
        @if (named()) {
          <strong>{{ conflict.node.name }} ({{ view().subject(conflict.subject) }}):</strong>
        }
        @if (!stated()) {
          {{ m13 }}
        }
        {{ view().conflictTexts(conflict).join(' ') }}
      </p>
    }
  `,
})
export class RecordConflicts {
  readonly view = input.required<ResultView>();
  readonly records = input.required<readonly CaseRecord[]>();
  /** Names the investigation where the warning stands below a list of several records. */
  readonly named = input(false);
  /** M13 is already shown beside these records. */
  readonly stated = input(false);

  protected readonly m13 = M13;
  protected readonly conflicts = computed(() => this.view().conflictsOf(this.records()));
}
