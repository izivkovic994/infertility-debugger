import {
  afterNextRender,
  Component,
  ElementRef,
  inject,
  input,
  output,
  signal,
  viewChild,
} from '@angular/core';

import type { CurrentCase } from '../model/case';
import { caseFileName, caseFileText, toCaseFile } from '../model/case-file';
import { MAXIMUM_SIZE } from '../model/case-file-reader';
import { download } from '../shared/download';
import { Prompts } from '../shared/prompts';
import { CaseState } from './case-state';

/** Asks for a title and writes the case as a file on the computer (CFC-050, CFC-051). */
@Component({
  selector: 'app-save-case',
  template: `
    <div class="overlay" (keydown.escape)="closed.emit(null)">
      <form
        class="dialog"
        role="dialog"
        aria-modal="true"
        aria-labelledby="save-heading"
        aria-describedby="save-notice"
        novalidate
        (submit)="$event.preventDefault(); save()"
      >
        <h2 id="save-heading">Save case</h2>
        <p class="notice" id="save-notice">
          The file is not encrypted. It contains health information and can be read by anyone who
          can open it. Do not include names or contact details.
        </p>
        @if (prompts.unfinishedEdit()) {
          <p class="notice">The open entry is not confirmed, so it will not be in the file.</p>
        }
        <label class="field">
          <span>Title of the case</span>
          <input
            #first
            type="text"
            name="title"
            [value]="title()"
            [attr.aria-describedby]="problem() ? 'save-problem' : null"
            (input)="title.set(written($event))"
          />
        </label>
        <label class="field">
          <span>Text about the case (optional)</span>
          <textarea
            name="caseText"
            rows="4"
            [value]="text()"
            (input)="text.set(written($event))"
          ></textarea>
        </label>
        @if (problem(); as text) {
          <p class="problem" id="save-problem" role="alert">{{ text }}</p>
        }
        <div class="actions">
          <button type="submit" class="primary">Save as file</button>
          <button type="button" (click)="closed.emit(null)">Cancel</button>
        </div>
      </form>
    </div>
  `,
})
export class SaveCase {
  readonly current = input.required<CurrentCase>();
  /** The name of the file, or nothing if the doctor cancelled. */
  readonly closed = output<string | null>();
  protected readonly prompts = inject(Prompts);
  private readonly state = inject(CaseState);
  private readonly first = viewChild.required<ElementRef<HTMLInputElement>>('first');
  protected readonly title = signal('');
  protected readonly text = signal('');
  protected readonly problem = signal('');

  constructor() {
    afterNextRender(() => {
      const { title, description } = this.current();
      this.title.set(title ?? '');
      this.text.set(description ?? '');
      this.first().nativeElement.focus();
    });
  }

  protected written(event: Event): string {
    return (event.target as HTMLInputElement | HTMLTextAreaElement).value;
  }

  protected save(): void {
    const title = this.title().trim();
    const text = this.text().trim();
    if (!title) {
      this.problem.set('Enter a title. Do not use the name of a person.');
      this.first().nativeElement.focus();
      return;
    }
    const file = new Blob([caseFileText(toCaseFile(title, text, this.current().records))], {
      type: 'application/json',
    });
    if (file.size > MAXIMUM_SIZE) {
      this.problem.set('The case is larger than 1 MB and could not be opened again. Shorten it.');
      return;
    }
    const name = caseFileName(title);
    download(file, name);
    this.state.saved(title, text);
    this.closed.emit(name);
  }
}
