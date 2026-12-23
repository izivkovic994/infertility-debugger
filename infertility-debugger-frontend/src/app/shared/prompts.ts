import { Component, inject, Injectable, signal } from '@angular/core';

interface Question {
  readonly text: string;
  readonly action: string;
  readonly answer: (confirmed: boolean) => void;
}

/** Confirmation questions, and the knowledge that an edit is unfinished (FWF-006, FWF-019). */
@Injectable({ providedIn: 'root' })
export class Prompts {
  readonly question = signal<Question | null>(null);
  readonly unfinishedEdit = signal(false);

  ask(text: string, action: string): Promise<boolean> {
    this.question()?.answer(false);
    return new Promise((resolve) => {
      this.question.set({
        text,
        action,
        answer: (confirmed) => {
          this.question.set(null);
          resolve(confirmed);
        },
      });
    });
  }

  async mayLeaveEdit(): Promise<boolean> {
    if (!this.unfinishedEdit()) return true;
    return this.ask(
      'This record has changes that are not confirmed. Discard them?',
      'Discard changes',
    );
  }
}

@Component({
  selector: 'app-prompt',
  template: `
    @if (prompts.question(); as question) {
      <div class="overlay" (keydown.escape)="question.answer(false)">
        <div class="dialog" role="alertdialog" aria-modal="true" aria-labelledby="prompt-text">
          <p id="prompt-text">{{ question.text }}</p>
          <div class="actions">
            <button type="button" autofocus (click)="question.answer(false)">Cancel</button>
            <button type="button" class="primary" (click)="question.answer(true)">
              {{ question.action }}
            </button>
          </div>
        </div>
      </div>
    }
  `,
})
export class Prompt {
  protected readonly prompts = inject(Prompts);
}
