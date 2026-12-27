import { Component, inject, output } from '@angular/core';

import { VIGNETTES } from '../model/vignettes';
import { Prompts } from '../shared/prompts';
import { CaseState } from './case-state';

/** Opens an empty case or a vignette directly. The subjects of a case are fixed (FWF-032). */
@Component({
  selector: 'app-start-case',
  template: `
    <section class="panel">
      <h2>Start a case</h2>
      <p>
        <button type="button" class="primary" (click)="start(null)">Start an empty case</button>
      </p>
      <h3>Or load an assignment vignette</h3>
      <ul class="vignettes">
        @for (vignette of vignettes; track vignette.number) {
          <li>
            <button type="button" (click)="start(vignette.number)">
              <strong>{{ vignette.title }}</strong>
              <span>{{ vignette.history }}</span>
            </button>
          </li>
        }
      </ul>
      @if (state.current()) {
        <button type="button" (click)="closed.emit()">Back to the current case</button>
      }
    </section>
  `,
})
export class StartCase {
  readonly closed = output<void>();
  protected readonly state = inject(CaseState);
  private readonly prompts = inject(Prompts);

  /** The first line of the text is the history. The results stand below it in the opened case. */
  protected readonly vignettes = VIGNETTES.map(({ title, description }, index) => ({
    number: index + 1,
    title,
    history: description?.split('\n')[0],
  }));

  protected async start(vignette: number | null): Promise<void> {
    if (
      this.state.current()?.records.length &&
      !(await this.prompts.ask(
        'The current case and its result will be removed and cannot be restored. Continue?',
        'Replace the case',
      ))
    ) {
      return;
    }
    this.state.start(vignette);
    this.closed.emit();
  }
}
