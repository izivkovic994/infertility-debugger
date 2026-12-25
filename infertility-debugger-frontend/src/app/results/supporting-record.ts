import { Component, computed, input } from '@angular/core';

import type { CaseRecord } from '../model/case';
import { classificationLabel, classificationOptions, stateLabel } from '../model/case';
import { inputDefinition } from '../model/input-catalog';
import type { ResultView } from './result-view';
import { knownOrigin } from './result-view';
import { CONDITIONAL_SUPPORT } from './wording';

/**
 * A record behind the support of a candidate (FAR-023, FAR-092). What was reported, how it was
 * classified and what is noted about that classification stand apart from each other.
 */
@Component({
  selector: 'app-supporting-record',
  template: `
    @let item = record();
    <p>
      <strong>{{ definition().name }}{{ item.entry ? ':' : '' }}</strong
      >&ngsp;
      @if (item.entry) {
        <span class="entered">“{{ item.entry }}”</span>
        {{ item.unit }}
      }
      @if (item.context) {
        <span class="entered">({{ item.context }})</span>
      }
    </p>
    @if (classification()) {
      <p class="classification">{{ classification() }}</p>
    }
    @if (note()) {
      <p class="classification-note">{{ note() }}</p>
      <p class="conditional">{{ conditional }}</p>
    }
    <p class="hint">{{ facts() }}</p>
  `,
})
export class SupportingRecord {
  readonly view = input.required<ResultView>();
  readonly record = input.required<CaseRecord>();

  protected readonly conditional = CONDITIONAL_SUPPORT;
  protected readonly definition = computed(() => inputDefinition(this.record().concept));
  protected readonly classification = computed(() => {
    if (!classificationOptions(this.definition()).length) return '';
    const label = classificationLabel(this.record());
    return this.record().classification ? `Recorded as ${label}.` : `${label}.`;
  });
  /** Only what the backend returned for this classification. */
  private readonly provenance = computed(() => this.view().classificationProvenance(this.record()));
  protected readonly note = computed(() => this.provenance()?.methodOrContext ?? '');
  protected readonly facts = computed(() => {
    const { state, subject, origin, sourceDescription } = this.record();
    const separate = this.provenance();
    return [
      state && stateLabel(this.definition(), state),
      this.view().recordSubject({ subject }),
      originText('origin', origin, sourceDescription),
      separate &&
        originText('origin of the classification', separate.origin, separate.sourceDescription),
    ]
      .filter(Boolean)
      .join('; ');
  });
}

/** A description that was entered is shown, also if the origin is not established. */
function originText(label: string, origin: string | null, description?: string | null): string {
  const known = knownOrigin(origin);
  if (!known) return description ? `${label}: ${description}` : '';
  return `${label}: ${known}${description ? ` (${description})` : ''}`;
}
