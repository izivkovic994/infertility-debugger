import { Component, input } from '@angular/core';

import type { ResultView } from './result-view';
import { M20 } from './wording';

/** Which causes this version can evaluate, only from the returned lists (FAR-094). */
@Component({
  selector: 'app-coverage-notice',
  template: `
    @let coverage = view().causeCoverage;
    <p>
      <strong>{{ text.first }}</strong>
    </p>
    @for (item of coverage.supportable; track item.subject) {
      <p>
        <strong>{{ item.subject }}:</strong> {{ item.text }}
      </p>
    }
    @if (coverage.maleFactorNotEvaluated) {
      <p>{{ text.maleFactor }}</p>
    }
    @if (coverage.notEvaluated) {
      <p>
        <strong>{{ text.notEvaluated }}</strong> {{ coverage.notEvaluated }}.
      </p>
    }
    <p>{{ text.last }}</p>
  `,
})
export class CoverageNotice {
  readonly view = input.required<ResultView>();
  protected readonly text = M20;
}
