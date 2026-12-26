import { Component, computed, input } from '@angular/core';

import type { Limitation } from '../api/contract';
import { isKnownLimitation, limitationText } from './wording';

/** Each returned limitation once per code, with the identifiers it names. */
@Component({
  selector: 'app-limitation-list',
  template: `
    @if (items().length) {
      <ul class="limitations">
        @for (item of items(); track item.code) {
          <li>
            {{ item.text }}
            @if (showIds() && item.ids) {
              <span class="ids">({{ item.ids }})</span>
            }
          </li>
        }
      </ul>
    }
  `,
})
export class LimitationList {
  readonly limitations = input.required<readonly Limitation[]>();
  /** Identifiers and unknown codes belong in “Reference details” only (FAR-077, FAR-081). */
  readonly showIds = input(false);

  protected readonly items = computed(() => {
    const byCode = new Map<string, Set<string>>();
    for (const { code, relatedIds } of this.limitations()) {
      const ids = byCode.get(code) ?? new Set<string>(isKnownLimitation(code) ? [] : [code]);
      relatedIds.filter((id) => /^(E\d+|LG\d+|SRC-\d+)$/.test(id)).forEach((id) => ids.add(id));
      byCode.set(code, ids);
    }
    return [...byCode].map(([code, ids]) => ({
      code,
      text: limitationText(code),
      ids: [...ids].join(', '),
    }));
  });
}
