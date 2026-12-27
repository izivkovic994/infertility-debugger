import {
  afterNextRender,
  Component,
  computed,
  ElementRef,
  inject,
  Injector,
  input,
} from '@angular/core';

import type { SectionKey, SectionPage } from './open-sections';
import { OpenSections } from './open-sections';

/**
 * One section of a page with the color, the icon and the name of its person or the couple
 * (CFC-040). Its heading opens and closes it. What is closed stays on the page, so that nothing
 * inside it is lost.
 */
@Component({
  selector: 'section[appSubjectSection]',
  template: `
    <div class="panel-heading">
      <h2>
        <button
          type="button"
          class="section-toggle"
          [attr.aria-expanded]="open()"
          [attr.aria-controls]="id() + '-content'"
          [attr.aria-describedby]="note() ? id() + '-note' : null"
          [disabled]="locked()"
          (click)="toggle()"
        >
          <svg class="arrow" viewBox="0 0 24 24" aria-hidden="true" focusable="false">
            <path d="M8 5l8 7-8 7" />
          </svg>
          @switch (key()) {
            @case ('female') {
              <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
                <circle cx="12" cy="8.5" r="5.5" />
                <path d="M12 14v8M8.5 18.5h7" />
              </svg>
            }
            @case ('male') {
              <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
                <circle cx="9.5" cy="14.5" r="5.5" />
                <path d="M13.5 10.5L21 3M15 3h6v6" />
              </svg>
            }
            @case ('couple') {
              <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
                <circle cx="8.5" cy="12" r="5.5" />
                <circle cx="15.5" cy="12" r="5.5" />
              </svg>
            }
          }
          <span>{{ label() }}</span>
        </button>
      </h2>
      @if (note(); as text) {
        <p class="section-note" [id]="id() + '-note'">{{ text }}</p>
      }
      <ng-content select="[sectionAction]" />
    </div>
    <div class="section-content" [id]="id() + '-content'" [hidden]="!open()">
      <ng-content />
    </div>
  `,
  host: {
    class: 'subject-section',
    '[attr.data-section]': 'key()',
    '[attr.aria-label]': 'label()',
  },
})
export class SubjectSection {
  readonly page = input.required<SectionPage>();
  readonly key = input.required<SectionKey>();
  readonly label = input.required<string>();
  /** What a closed section contains, in neutral words (CFC-043). */
  readonly summary = input.required<string>();
  /** A form in it is open, so it cannot be closed (CFC-045). */
  readonly locked = input(false);

  private readonly sections = inject(OpenSections);
  private readonly injector = inject(Injector);
  private readonly element = inject<ElementRef<HTMLElement>>(ElementRef);
  protected readonly id = computed(() => `section-${this.page()}-${this.key()}`);
  protected readonly open = computed(
    () => this.locked() || this.sections.isOpen(this.page(), this.key()),
  );
  protected readonly note = computed(() => {
    if (this.locked()) return 'Finish or cancel the entry to close this section.';
    return this.open() ? '' : this.summary();
  });

  protected toggle(): void {
    if (!this.open()) return this.sections.open(this.page(), this.key());
    this.sections.close(this.page(), this.key());
    // The heading may have stood over content that is gone now.
    afterNextRender(() => this.element.nativeElement.scrollIntoView({ block: 'nearest' }), {
      injector: this.injector,
    });
  }
}
