import { Component, computed, input } from '@angular/core';

import type { CaseRecord } from '../model/case';
import {
  APPLICABILITY,
  AVAILABILITY,
  classificationLabel,
  classificationOptions,
  optionLabel,
  ORIGINS,
  PERFORMANCE,
  rangeSummary,
  stateLabel,
} from '../model/case';
import { inputDefinition, isInvestigation } from '../model/input-catalog';

/** One record as entered. Nothing is interpreted, compared or marked (FCI-093, FAR-063). */
@Component({
  selector: 'app-record-summary',
  template: `
    @let item = record();
    <p class="record-title">
      <strong>{{ definition().name }}</strong>
      @if (subject()) {
        <span class="subject">{{ subject() }}</span>
      }
    </p>
    <dl class="facts">
      <div>
        <dt>State</dt>
        <dd>{{ state() }}</dd>
      </div>
      @if (item.entry) {
        <div>
          <dt>As entered</dt>
          <dd>
            <span class="entered">{{ item.entry }}</span>
            {{ item.unit }}
          </dd>
        </div>
      } @else if (item.unit) {
        <div>
          <dt>Unit</dt>
          <dd>{{ item.unit }}</dd>
        </div>
      }
      @if (range()) {
        <div>
          <dt>Reference range as entered</dt>
          <dd>{{ range() }}</dd>
        </div>
      }
      @if (classifiable()) {
        <div>
          <dt>Classification as recorded</dt>
          <dd>
            {{ classification() }}
            @if (classificationOrigin()) {
              <span>(origin: {{ classificationOrigin() }})</span>
            }
          </dd>
        </div>
      }
      @if (investigation()) {
        <div>
          <dt>Applies</dt>
          <dd>{{ applicability() }}</dd>
        </div>
        <div>
          <dt>Performed</dt>
          <dd>{{ performance() }}</dd>
        </div>
        <div>
          <dt>Report</dt>
          <dd>{{ availability() }}</dd>
        </div>
      }
      <div>
        <dt>Origin</dt>
        <dd>
          {{ origin() }}
          @if (item.sourceDescription) {
            <span>({{ item.sourceDescription }})</span>
          }
        </dd>
      </div>
      @if (item.context) {
        <div>
          <dt>Method, timing or context</dt>
          <dd>
            <span class="entered">{{ item.context }}</span>
          </dd>
        </div>
      }
    </dl>
  `,
})
export class RecordSummary {
  readonly record = input.required<CaseRecord>();
  /** Left out inside a section whose heading already states it (FCI-110). */
  readonly subject = input('');

  protected readonly definition = computed(() => inputDefinition(this.record().concept));
  protected readonly state = computed(() => {
    const state = this.record().state;
    return state ? stateLabel(this.definition(), state) : '';
  });
  protected readonly range = computed(() => rangeSummary(this.record()));
  protected readonly classifiable = computed(
    () => classificationOptions(this.definition()).length > 0,
  );
  protected readonly classification = computed(() => classificationLabel(this.record()));
  protected readonly classificationOrigin = computed(() =>
    this.record().classification
      ? optionLabel(ORIGINS, this.record().classificationOrigin, '')
      : '',
  );
  protected readonly investigation = computed(() => isInvestigation(this.definition()));
  protected readonly applicability = computed(() =>
    optionLabel(APPLICABILITY, this.record().applicability, 'Unanswered'),
  );
  protected readonly performance = computed(() =>
    optionLabel(PERFORMANCE, this.record().performance, 'Unanswered'),
  );
  protected readonly availability = computed(() =>
    optionLabel(AVAILABILITY, this.record().availability, 'Unanswered'),
  );
  protected readonly origin = computed(() => optionLabel(ORIGINS, this.record().origin, ''));
}
