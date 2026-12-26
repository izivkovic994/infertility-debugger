import { Component, input } from '@angular/core';

import type { CaseRecord, SubjectKey } from '../model/case';
import { RecordConflicts } from './record-conflicts';
import type { ResultView } from './result-view';

/** Records in one line each, with the warning about contradictory ones once below them. */
@Component({
  selector: 'app-record-list',
  imports: [RecordConflicts],
  template: `
    <ul>
      @for (record of records(); track record.id) {
        <li>
          {{ view().brief(record, section()) }}
          @if (notes()) {
            @for (note of view().recordNotes(record); track note) {
              <p class="hint">{{ note }}</p>
            }
          }
        </li>
      }
    </ul>
    <app-record-conflicts [view]="view()" [records]="records()" [named]="true" />
  `,
})
export class RecordList {
  readonly view = input.required<ResultView>();
  readonly records = input.required<readonly CaseRecord[]>();
  /** Where the list stands. A record of another person or of the couple is named (FAR-110). */
  readonly section = input.required<SubjectKey>();
  /** Left out in “Reference details”, which repeats records shown above. */
  readonly notes = input(true);
}
