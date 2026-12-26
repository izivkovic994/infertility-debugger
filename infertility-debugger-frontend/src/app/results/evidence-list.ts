import { Component, input } from '@angular/core';

import type { Evidence } from '../api/contract';
import { LimitationList } from './limitation-list';

/** Citations exactly as returned. A source opens only when the doctor follows its link. */
@Component({
  selector: 'app-evidence-list',
  imports: [LimitationList],
  template: `
    <p class="hint">Sources recorded for the relationship in general, not for this patient:</p>
    <ul class="evidence">
      @for (item of evidence(); track $index) {
        <li>
          <p>
            <span class="ids">{{ item.sourceId }}</span> {{ item.document }}
            @if (item.year) {
              ({{ item.year }})
            }
          </p>
          <dl class="facts">
            @for (fact of facts(item); track fact[0]) {
              <div>
                <dt>{{ fact[0] }}</dt>
                <dd>{{ fact[1] }}</dd>
              </div>
            }
            @if (item.url) {
              <div>
                <dt>Address</dt>
                <dd>
                  @if (webAddress(item.url)) {
                    <a [href]="item.url" target="_blank" rel="noopener noreferrer">{{
                      item.url
                    }}</a>
                    (opens separately)
                  } @else {
                    {{ item.url }}
                  }
                </dd>
              </div>
            }
          </dl>
          <app-limitation-list [limitations]="item.limitations" />
        </li>
      }
    </ul>
  `,
})
export class EvidenceList {
  readonly evidence = input.required<readonly Evidence[]>();

  protected facts(item: Evidence): (readonly [string, string])[] {
    const facts = [
      ['Version', item.sourceVersion],
      ['Location in the source', item.locator],
      ['Passage summary', item.passageSummary],
      ['DOI', item.doi],
      ['PMID', item.pmid],
      ['Recorded status of the source', item.status],
    ] as const;
    return facts.flatMap(([name, value]) => (value ? [[name, value] as const] : []));
  }

  protected webAddress(url: string): boolean {
    return URL.canParse(url) && ['http:', 'https:'].includes(new URL(url).protocol);
  }
}
