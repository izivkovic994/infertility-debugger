import { Component, computed, input } from '@angular/core';

import type { CaseRecord, Origin } from '../model/case';
import {
  APPLICABILITY,
  AVAILABILITY,
  optionLabel,
  ORIGINS,
  PERFORMANCE,
  rangeSummary,
} from '../model/case';
import { inputDefinition, isInvestigation } from '../model/input-catalog';
import { recordTitle } from '../model/record-text';

/**
 * One record as entered, with its structured answer in the title (GDI-030). Nothing is interpreted,
 * compared or marked (FCI-093, FAR-063).
 */
@Component({
  selector: 'app-record-summary',
  template: `
    @let item = record();
    <p class="record-title">
      <strong>{{ title() }}</strong>
      @if (subject()) {
        <span class="subject">{{ subject() }}</span>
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
    <dl class="facts">
      @if (range()) {
        <div>
          <dt>Reference range as entered</dt>
          <dd>{{ range() }}</dd>
        </div>
      }
      @if (classificationOrigin()) {
        <div>
          <dt>Origin of the classification</dt>
          <dd>{{ classificationOrigin() }}</dd>
        </div>
      }
      @if (investigation()) {
        @if (item.applicability || unanswered() || !recordedOnly()) {
          <div>
            <dt>Applies</dt>
            <dd>{{ applicability() }}</dd>
          </div>
        }
        @if (item.performance || unanswered() || !recordedOnly()) {
          <div>
            <dt>Performed</dt>
            <dd>{{ performance() }}</dd>
          </div>
        }
        @if (item.availability || !recordedOnly()) {
          <div>
            <dt>Report</dt>
            <dd>{{ availability() }}</dd>
          </div>
        }
      }
      @if (origin()) {
        <div>
          <dt>Origin</dt>
          <dd>
            {{ origin() }}
            @if (item.sourceDescription) {
              <span>({{ item.sourceDescription }})</span>
            }
          </dd>
        </div>
      } @else if (item.sourceDescription) {
        <div>
          <dt>Source</dt>
          <dd>{{ item.sourceDescription }}</dd>
        </div>
      }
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
  /** No unanswered question and no origin that is not established (FCI-129, FAR-108). */
  readonly recordedOnly = input(false);
  /** Still says that applicability or performance is unanswered, on an investigation card. */
  readonly unanswered = input(false);

  protected readonly title = computed(() => recordTitle(this.record()));
  protected readonly range = computed(() => rangeSummary(this.record()));
  protected readonly classificationOrigin = computed(() =>
    this.record().classification ? this.originLabel(this.record().classificationOrigin) : '',
  );
  protected readonly investigation = computed(() =>
    isInvestigation(inputDefinition(this.record().concept)),
  );
  protected readonly applicability = computed(() =>
    optionLabel(APPLICABILITY, this.record().applicability, 'Unanswered'),
  );
  protected readonly performance = computed(() =>
    optionLabel(PERFORMANCE, this.record().performance, 'Unanswered'),
  );
  protected readonly availability = computed(() =>
    optionLabel(AVAILABILITY, this.record().availability, 'Unanswered'),
  );
  protected readonly origin = computed(() => this.originLabel(this.record().origin));

  private originLabel(origin: Origin | null): string {
    return this.recordedOnly() && origin === 'UNRESOLVED' ? '' : optionLabel(ORIGINS, origin, '');
  }
}
