import { Component, inject, input } from '@angular/core';

import type { SectionKey, SectionPage } from './open-sections';
import { OpenSections } from './open-sections';

/** Opens or closes all sections of a page (CFC-042). A section with an open form stays open. */
@Component({
  selector: 'app-section-controls',
  template: `
    <div class="toolbar" role="group" aria-label="Sections">
      <button type="button" (click)="sections.close(page(), ...closable())">Collapse all</button>
      <button type="button" (click)="sections.open(page(), ...keys())">Expand all</button>
    </div>
  `,
})
export class SectionControls {
  readonly page = input.required<SectionPage>();
  readonly keys = input.required<readonly SectionKey[]>();
  readonly locked = input<SectionKey | null>(null);
  protected readonly sections = inject(OpenSections);

  protected closable(): readonly SectionKey[] {
    return this.keys().filter((key) => key !== this.locked());
  }
}
