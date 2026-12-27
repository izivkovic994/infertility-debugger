import { Component, inject, output, signal } from '@angular/core';

import type { CaseFile } from '../model/case-file';
import { readCaseFile } from '../model/case-file-reader';
import { VIGNETTES } from '../model/vignettes';
import { removalText } from '../shared/prompt-texts';
import { Prompts } from '../shared/prompts';
import { CaseState } from './case-state';

/** More reasons would not help to find the wrong place in a file. */
const SHOWN_PROBLEMS = 10;

/** Opens an empty case, a saved case or a vignette directly. The subjects of a case are fixed (FWF-032). */
@Component({
  selector: 'app-start-case',
  template: `
    <section class="panel">
      <h2>Start a case</h2>
      <p>
        <button type="button" class="primary" (click)="start(null)">Start an empty case</button>
      </p>
      <h3>Or open a case you saved</h3>
      <p>
        <button type="button" (click)="file.click()">Open case</button>
        <input
          #file
          type="file"
          name="caseFile"
          accept=".json,application/json"
          hidden
          (change)="open(file)"
        />
        A file that ends with .case.json. It stays on this computer.
      </p>
      @if (problems().length) {
        <div class="failure" role="alert">
          <p>
            <strong>“{{ fileName() }}” was not opened.</strong>
            {{ state.current() ? 'The current case is unchanged.' : 'No case was started.' }}
          </p>
          <ul>
            @for (problem of problems().slice(0, shown); track $index) {
              <li>{{ problem }}</li>
            }
          </ul>
          @if (problems().length > shown) {
            <p>{{ problems().length - shown }} more problems were found.</p>
          }
        </div>
      }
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

  protected readonly shown = SHOWN_PROBLEMS;
  protected readonly fileName = signal('');
  protected readonly problems = signal<readonly string[]>([]);

  protected async start(vignette: number | null): Promise<void> {
    if (vignette !== null) return this.replace(VIGNETTES[vignette - 1]);
    return this.replace(null);
  }

  /** Reads and checks the whole file before anything about the current case is asked (CFC-053). */
  protected async open(input: HTMLInputElement): Promise<void> {
    const [file] = input.files ?? [];
    if (!file) return;
    this.problems.set([]);
    const read = await readCaseFile(file);
    // The same file can be chosen again after it was corrected.
    input.value = '';
    if ('file' in read) return this.replace(read.file);
    this.fileName.set(file.name);
    this.problems.set(read.problems);
  }

  private async replace(file: CaseFile | null): Promise<void> {
    if (
      (this.state.current()?.records.length || this.state.unsaved()) &&
      !(await this.prompts.ask(removalText(this.state.unsaved()), 'Replace the case'))
    ) {
      return;
    }
    if (file) this.state.open(file);
    else this.state.start(null);
    this.closed.emit();
  }
}
