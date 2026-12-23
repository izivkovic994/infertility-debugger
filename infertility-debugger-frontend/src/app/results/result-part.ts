import { Component, input } from '@angular/core';

import { STALE } from './wording';

/** One named part of the result. A stale result is marked on every part (FAR-007). */
@Component({
  selector: 'app-result-part',
  template: `
    <section class="panel">
      <div class="panel-heading">
        <h3>{{ heading() }}</h3>
        @if (stale()) {
          <span class="stale">{{ text }}</span>
        }
      </div>
      <ng-content />
    </section>
  `,
})
export class ResultPart {
  readonly heading = input.required<string>();
  readonly stale = input.required<boolean>();
  protected readonly text = STALE;
}
