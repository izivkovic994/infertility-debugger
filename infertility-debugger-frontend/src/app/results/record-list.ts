import { Component, input } from '@angular/core';

import type { CaseRecord } from '../model/case';
import { RecordConflicts } from './record-conflicts';
import type { ResultView } from './result-view';

/** Records in one line each, with the warning about contradictory ones once below them. */
@Component({
  selector: 'app-record-list',
  imports: [RecordConflicts],
  template: `
    <ul>
      @for (record of records(); track record.id) {
        <li>{{ view().brief(record) }}</li>
      }
    </ul>
    <app-record-conflicts [view]="view()" [records]="records()" [named]="true" />
  `,
})
export class RecordList {
  readonly view = input.required<ResultView>();
  readonly records = input.required<readonly CaseRecord[]>();
}
