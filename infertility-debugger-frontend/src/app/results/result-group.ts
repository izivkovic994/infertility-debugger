import {
  afterNextRender,
  Component,
  computed,
  ElementRef,
  inject,
  Injector,
  input,
} from '@angular/core';

import type { SubjectKey } from '../model/case';
import type { ResultGroupKey } from '../shared/open-sections';
import { OpenSections } from '../shared/open-sections';
import { CONTAINS_LIMITATIONS, GROUPS, STALE } from './wording';

/**
 * One of the four groups a doctor looks for first (CFC-060). It starts closed, but its heading
 * names everything in it, so that nothing is hidden. An empty group has nothing to open.
 */
@Component({
  selector: 'app-result-group',
  template: `
    @let empty = !names().length;
    <section class="panel result-group" [class.empty]="empty">
      <div class="panel-heading">
        <h3>
          <button
            type="button"
            class="group-toggle"
            [disabled]="empty"
            [attr.aria-expanded]="empty ? null : open()"
            [attr.aria-controls]="empty ? null : id() + '-content'"
            [attr.aria-describedby]="empty ? null : id() + '-about'"
            (click)="toggle()"
          >
            <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
              @switch (group()) {
                @case ('supported') {
                  <path d="M9 3h6v4H9zM9 5H5v16h14V5h-4M8.5 14l2.5 2.5 4.5-5" />
                }
                @case ('consider') {
                  <path
                    d="M9 18h6M10 21h4M12 3a6 6 0 0 0-4 10.5c.8.8 1 1.5 1 2.5h6c0-1 .2-1.7 1-2.5A6 6 0 0 0 12 3z"
                  />
                }
                @case ('classify') {
                  <path d="M4 4h8l8.5 8.5-8 8L4 12zM8 8h.01" />
                }
                @case ('suggested') {
                  <path d="M8 3h8M9.5 3v15a2.5 2.5 0 0 0 5 0V3M9.5 12h5" />
                }
              }
            </svg>
            <span class="group-title">{{ text().heading }}</span>
            <span class="count">{{ names().length }}</span>
            @if (!empty) {
              <svg class="arrow" viewBox="0 0 24 24" aria-hidden="true" focusable="false">
                <path d="M8 5l8 7-8 7" />
              </svg>
            }
          </button>
        </h3>
        @if (stale()) {
          <span class="stale">{{ staleText }}</span>
        }
      </div>
      @if (!empty) {
        <div class="group-about" [id]="id() + '-about'">
          @if (!open()) {
            <p class="group-names">{{ names().join(', ') }}</p>
          }
          <p class="hint">{{ text().purpose }}</p>
          @if (limited() && !open()) {
            <p class="hint">{{ limitationText }}</p>
          }
        </div>
        <div class="group-content" [id]="id() + '-content'" [hidden]="!open()">
          <ng-content />
        </div>
      }
    </section>
  `,
  host: { '[attr.data-group]': 'group()' },
})
export class ResultGroup {
  readonly subject = input.required<SubjectKey>();
  readonly group = input.required<ResultGroupKey>();
  /** What the group contains, in the order of its entries. */
  readonly names = input.required<readonly string[]>();
  readonly stale = input.required<boolean>();
  /** It contains a limitation that needs the doctor's attention (CFC-062). */
  readonly limited = input(false);

  private readonly sections = inject(OpenSections);
  private readonly injector = inject(Injector);
  private readonly element = inject<ElementRef<HTMLElement>>(ElementRef);
  protected readonly staleText = STALE;
  protected readonly limitationText = CONTAINS_LIMITATIONS;
  protected readonly text = computed(() => GROUPS[this.group()]);
  protected readonly id = computed(() => `group-${this.subject()}-${this.group()}`);
  protected readonly open = computed(() => this.sections.isGroupOpen(this.subject(), this.group()));

  protected toggle(): void {
    this.sections.toggleGroup(this.subject(), this.group());
    if (this.open()) return;
    // The end of a long group may have been in view.
    afterNextRender(() => this.element.nativeElement.scrollIntoView({ block: 'nearest' }), {
      injector: this.injector,
    });
  }
}
