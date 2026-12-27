import { Component, computed, inject, input } from '@angular/core';

import { SUBJECTS } from '../model/case';
import type { SectionKey, SectionPage } from './open-sections';
import { OpenSections } from './open-sections';

/**
 * Opens or closes all sections of a page, and the groups inside the results (CFC-042, CFC-063). A
 * section with an open form stays open.
 */
@Component({
  selector: 'app-section-controls',
  template: `
    <div class="section-controls" role="group" aria-label="Sections">
      <button type="button" (click)="collapse()">Collapse all</button>
      <button type="button" (click)="expand()">Expand all</button>
    </div>
  `,
})
export class SectionControls {
  readonly page = input.required<SectionPage>();
  readonly locked = input<SectionKey | null>(null);
  private readonly sections = inject(OpenSections);
  private readonly keys = computed<readonly SectionKey[]>(() =>
    this.page() === 'results' ? [...SUBJECTS, 'whole'] : SUBJECTS,
  );

  protected collapse(): void {
    this.sections.close(this.page(), ...this.keys().filter((key) => key !== this.locked()));
    if (this.page() === 'results') this.sections.closeAllGroups();
  }

  protected expand(): void {
    this.sections.open(this.page(), ...this.keys());
    if (this.page() === 'results') this.sections.openAllGroups();
  }
}
