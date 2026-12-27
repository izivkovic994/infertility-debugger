import { Component, ElementRef, inject, input, output } from '@angular/core';

import type { SectionPage } from './open-sections';

/** Each page with what it is for (CFC-070). */
const TABS: readonly {
  readonly page: SectionPage;
  readonly name: string;
  readonly purpose: string;
}[] = [
  { page: 'case', name: 'Case information', purpose: 'Enter and view patient information' },
  { page: 'results', name: 'Results', purpose: 'View the assessment of this case' },
];

/**
 * The two pages of a case as tabs. The arrow keys only move the focus, because leaving a page can
 * ask about an unfinished entry first.
 */
@Component({
  selector: 'app-page-tabs',
  template: `
    <div class="tabs" role="tablist" aria-label="Case">
      @for (tab of tabs; track tab.page) {
        <button
          type="button"
          role="tab"
          [id]="'tab-' + tab.page"
          [attr.aria-label]="tab.name"
          [attr.aria-describedby]="'tab-' + tab.page + '-purpose'"
          [attr.aria-selected]="tab.page === selected()"
          aria-controls="page-content"
          [tabindex]="tab.page === selected() ? 0 : -1"
          (click)="chosen.emit(tab.page)"
          (keydown)="move($event)"
        >
          <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
            @if (tab.page === 'case') {
              <path d="M4 20l1-4L16 5l3 3L8 19zM13.5 7.5l3 3M13 20h7" />
            } @else {
              <path d="M4 4v16h16M8 16v-4M12.5 16V8M17 16v-6" />
            }
          </svg>
          <span>
            <span class="tab-name">{{ tab.name }}</span>
            <span class="tab-purpose" [id]="'tab-' + tab.page + '-purpose'">{{ tab.purpose }}</span>
          </span>
        </button>
      }
    </div>
  `,
})
export class PageTabs {
  readonly selected = input.required<SectionPage>();
  readonly chosen = output<SectionPage>();
  protected readonly tabs = TABS;
  private readonly element = inject<ElementRef<HTMLElement>>(ElementRef);

  protected move(event: KeyboardEvent): void {
    const tabs = [...this.element.nativeElement.querySelectorAll<HTMLElement>('[role="tab"]')];
    const at = tabs.indexOf(event.currentTarget as HTMLElement);
    const target = {
      ArrowRight: tabs[(at + 1) % tabs.length],
      ArrowLeft: tabs[(at + tabs.length - 1) % tabs.length],
      Home: tabs[0],
      End: tabs[tabs.length - 1],
    }[event.key];
    if (!target) return;
    event.preventDefault();
    target.focus();
  }
}
