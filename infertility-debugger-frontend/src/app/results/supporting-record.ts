import { Component, computed, input } from '@angular/core';

import type { CaseRecord, SubjectKey } from '../model/case';
import { rangeSummary } from '../model/case';
import { recordTitle } from '../model/record-text';
import type { ResultView } from './result-view';
import { originText } from './result-view';
import { CONDITIONAL_CONSIDERATION, CONDITIONAL_SUPPORT } from './wording';

/**
 * A record behind the support of a candidate (FAR-023, FAR-092). What was reported, how it was
 * classified and what is noted about that classification stand apart from each other.
 */
@Component({
  selector: 'app-supporting-record',
  template: `
    @let item = record();
    <p>
      <strong>{{ title() }}</strong>&ngsp;
      @if (item.context) {
        <span class="entered">({{ item.context }})</span>
      }
    </p>
    @if (item.originalWording) {
      <p class="wording">
        Original wording: <span class="entered">“{{ item.originalWording }}”</span>
      </p>
    }
    @if (item.note) {
      <p class="wording">
        Note: <span class="entered">{{ item.note }}</span>
      </p>
    }
    @if (classificationNote()) {
      <p class="classification-note">{{ classificationNote() }}</p>
      <p class="conditional">{{ conditional() }}</p>
    }
    <p class="hint">{{ facts() }}</p>
    @for (text of view().recordNotes(item); track text) {
      <p class="hint">{{ text }}</p>
    }
  `,
})
export class SupportingRecord {
  readonly view = input.required<ResultView>();
  readonly record = input.required<CaseRecord>();
  /** The section of the card. The person is named only where it differs (FAR-110). */
  readonly section = input.required<SubjectKey>();

  /** The card is only to consider, so nothing on it is called support. */
  readonly considered = input(false);

  protected readonly conditional = computed(() =>
    this.considered() ? CONDITIONAL_CONSIDERATION : CONDITIONAL_SUPPORT,
  );
  protected readonly title = computed(() => recordTitle(this.record()));
  /** Only what the backend returned for this classification. */
  private readonly provenance = computed(() => this.view().classificationProvenance(this.record()));
  protected readonly classificationNote = computed(() => this.provenance()?.methodOrContext ?? '');
  protected readonly facts = computed(() => {
    const { subject, origin, sourceDescription } = this.record();
    const separate = this.provenance();
    const range = rangeSummary(this.record());
    const compared = this.view().comparison(this.record());
    return [
      range && `reference range as entered: ${range}`,
      compared && `comparison with this range: ${compared}`,
      subject !== this.section() && this.view().recordSubject({ subject }),
      originText('origin', origin, sourceDescription),
      separate &&
        originText('origin of the classification', separate.origin, separate.sourceDescription),
    ]
      .filter(Boolean)
      .join('; ');
  });
}
