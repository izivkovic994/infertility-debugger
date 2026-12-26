import { NgTemplateOutlet } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';

import { subjectKey } from '../model/case';
import type { InvestigationLink } from '../shared/investigation-link';
import { RecordSummary } from '../shared/record-summary';
import { ReferenceDetails } from '../shared/reference-details';
import { EvidenceList } from './evidence-list';
import { LimitationList } from './limitation-list';
import { RecordConflicts } from './record-conflicts';
import type { InvestigationEntry, ResultView } from './result-view';
import { GO_TO_QUESTIONS, M13, MORE_ABOUT_INVESTIGATION, REASONS } from './wording';

/** One investigation for one person and one status, with the questions that have it (FAR-040). */
@Component({
  selector: 'app-investigation-card',
  imports: [
    EvidenceList,
    LimitationList,
    NgTemplateOutlet,
    RecordConflicts,
    RecordSummary,
    ReferenceDetails,
  ],
  template: `
    @let item = entry().investigation;
    @let result = view();
    <article class="candidate">
      <h5>{{ item.node.name }}</h5>
      <p>
        Concerns: <strong>{{ result.subject(item.subject) }}</strong>
      </p>
      <p>An investigation linked to an open question:</p>
      <ul>
        @for (target of entry().targets; track target.edgeId) {
          <li>
            {{ result.name(target.targetNodeId) }}
            @for (message of result.statusMessages(item, target); track message) {
              <p>{{ message }}</p>
            }
            @if (result.withheldSource(target); as source) {
              <p class="hint citation">Source: {{ source }}</p>
            }
            @if (suggested()) {
              @for (reason of result.relevanceTexts(item, target); track reason) {
                <p>{{ reason }}</p>
              }
            }
          </li>
        }
      </ul>
      @if (collapsed()) {
        <details class="more">
          <summary [attr.aria-label]="more + ': ' + result.about(item.node.name, item.subject)">
            {{ more }}
          </summary>
          <ng-container [ngTemplateOutlet]="rest" />
        </details>
      } @else {
        <ng-container [ngTemplateOutlet]="rest" />
      }
    </article>
    <ng-template #rest>
      <app-limitation-list [limitations]="limitations()" />
      @if (suggested()) {
        <p class="hint">Sources, which apply in general and not to this patient:</p>
        <ul class="sources">
          @for (source of result.sources(entry().targets); track source) {
            <li class="hint citation">{{ source }}</li>
          }
        </ul>
      }
      @if (suggested() || result.lacksResult(entry())) {
        <button
          type="button"
          [attr.aria-label]="result.linkName(item)"
          (click)="followed.emit(result.link(item))"
        >
          {{ goToQuestions }}
        </button>
      }
      @if (records().length) {
        <p class="hint">What is recorded about it:</p>
        @for (record of records(); track record.id) {
          <app-record-summary [record]="record" [recordedOnly]="true" [unanswered]="true" />
        }
      } @else if (!suggested()) {
        <p>{{ noRecord }}</p>
      }
      <app-record-conflicts [view]="result" [records]="records()" [stated]="contradicts()" />
      @if (related().length) {
        <p class="hint">Related results, recorded separately from this investigation:</p>
        <ul class="related">
          @for (record of related(); track record.id) {
            <li>{{ result.brief(record, section()) }}</li>
          }
        </ul>
      }
      <details [appReferenceDetails]="result.about(item.node.name, item.subject)">
        @for (target of entry().targets; track target.edgeId) {
          @if (target.withheld; as withheld) {
            <p>
              Rule for {{ result.name(target.targetNodeId) }}: {{ withheld.reason }}
              {{ withheld.locator }} <span class="ids">{{ withheld.sourceReference }}</span>
            </p>
          }
          @if (!suggested()) {
            @for (reason of result.relevanceTexts(item, target); track reason) {
              <p>{{ reason }}</p>
            }
          }
          <div class="relationship">
            <p>
              <strong>{{ result.relationshipName(target.edgeId) }}</strong>
              <span class="ids">{{ target.edgeId }}</span>
            </p>
            @if (result.edge(target.edgeId); as edge) {
              <p class="graph-text">{{ edge.description }}</p>
              <app-evidence-list [evidence]="edge.evidence" />
            }
          </div>
        }
        @for (edge of result.relevanceEdges(entry().targets); track edge.id) {
          <div class="relationship">
            <p>
              Makes it relevant: <strong>{{ result.relationshipName(edge.id) }}</strong>
              <span class="ids">{{ edge.id }}</span>
            </p>
            <p class="graph-text">{{ edge.description }}</p>
            <app-evidence-list [evidence]="edge.evidence" />
          </div>
        }
      </details>
    </ng-template>
  `,
})
export class InvestigationCard {
  readonly view = input.required<ResultView>();
  readonly entry = input.required<InvestigationEntry>();
  /** Starts closed below the name, the questions and the reason, which stay visible (FAR-117). */
  readonly collapsed = input(false);
  readonly followed = output<InvestigationLink>();
  protected readonly more = MORE_ABOUT_INVESTIGATION;
  protected readonly goToQuestions = GO_TO_QUESTIONS;
  protected readonly noRecord = REASONS.NO_RECORD;
  /** Only an Outstanding investigation is a suggestion (FAR-041). */
  protected readonly suggested = computed(() => this.entry().status === 'OUTSTANDING');
  protected readonly section = computed(() => subjectKey(this.entry().investigation.subject));
  protected readonly limitations = computed(() => this.view().entryLimitations(this.entry()));
  protected readonly records = computed(() =>
    this.view().recordsOf(this.entry().investigation.records.map((record) => record.inputId)),
  );
  /** Whether a status message of this card already is M13. */
  protected readonly contradicts = computed(() =>
    this.entry().targets.some((target) =>
      this.view().statusMessages(this.entry().investigation, target).includes(M13),
    ),
  );
  protected readonly related = computed(() => this.view().related(this.entry().investigation));
}
