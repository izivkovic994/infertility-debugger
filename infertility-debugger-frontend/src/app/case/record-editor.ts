import {
  Component,
  computed,
  effect,
  ElementRef,
  inject,
  input,
  linkedSignal,
  OnDestroy,
  output,
  signal,
  viewChild,
} from '@angular/core';

import type { CaseRecord, RecordContent, SubjectKey } from '../model/case';
import {
  APPLICABILITY,
  AVAILABILITY,
  classificationOptions,
  emptyContent,
  offeredStates,
  ORIGINS,
  PERFORMANCE,
  stateLabel,
  subjectLabel,
} from '../model/case';
import type { InputDefinition } from '../model/input-catalog';
import {
  isInvestigation,
  OTHER_INFORMATION_KEY,
  TRYING_DURATION_KEY,
} from '../model/input-catalog';
import type { FieldMessages } from '../model/record-validation';
import { confirmationProblems } from '../model/record-validation';
import { W1, W2, W8 } from '../shared/unused-information';
import { bringIntoView } from '../shared/bring-into-view';
import { Prompts } from '../shared/prompts';

/** Enters or corrects one record. No answer sets or suggests another one. */
@Component({
  selector: 'app-record-editor',
  templateUrl: './record-editor.html',
})
export class RecordEditor implements OnDestroy {
  readonly heading = input.required<string>();
  readonly definition = input.required<InputDefinition>();
  /** The section the record is entered in. The doctor does not choose it again. */
  readonly subject = input.required<SubjectKey>();
  /** The record being corrected, or `null` for a new and empty one. */
  readonly record = input<CaseRecord | null>(null);
  /** Errors the backend returned for this record. */
  readonly rejected = input<FieldMessages>({});
  /** Opened from an Applicability question, so the view moves to “Does it apply?” (FWF-076). */
  readonly linked = input(false);
  /** The field already has a record for this person or the couple (FCI-128). */
  readonly furtherRecord = input(false);
  readonly confirmed = output<RecordContent>();
  readonly cancelled = output<void>();

  private readonly prompts = inject(Prompts);
  private readonly applies = viewChild<ElementRef<HTMLSelectElement>>('applies');
  private readonly form = viewChild.required<ElementRef<HTMLFormElement>>('form');
  protected readonly origins = ORIGINS;
  protected readonly applicability = APPLICABILITY;
  protected readonly performance = PERFORMANCE;
  protected readonly availability = AVAILABILITY;

  private readonly initial = computed<RecordContent>(() => this.record() ?? emptyContent());
  protected readonly draft = linkedSignal<RecordContent>(() => this.initial());
  private readonly attempted = signal(false);

  protected readonly states = computed(() =>
    offeredStates(this.definition()).map(
      (state) => [state, stateLabel(this.definition(), state)] as const,
    ),
  );
  protected readonly classes = computed(() => classificationOptions(this.definition()));
  protected readonly investigation = computed(() => isInvestigation(this.definition()));
  protected readonly other = computed(() => this.definition().key === OTHER_INFORMATION_KEY);
  /** What this version does not do with the information (W1, W2, W8). */
  protected readonly unused = computed(() => {
    if (this.other()) return W8;
    if (this.definition().key === TRYING_DURATION_KEY) return W2;
    return this.definition().mapped ? '' : W1;
  });
  protected readonly provider = computed(() =>
    this.definition().scope === 'SPECIMEN_PROVIDER'
      ? subjectLabel(this.subject()).toLowerCase()
      : null,
  );
  /** The section heading states the partner, so only accessible names repeat it (FCI-110). */
  protected readonly partner = computed(() => subjectLabel(this.subject()));
  /** W14. */
  protected readonly alreadyRecorded = computed(
    () =>
      `${this.definition().name} is already recorded for the ${this.partner().toLowerCase()}. This adds another record and does not replace the existing one.`,
  );
  protected readonly name = computed(() => `${this.definition().name}, ${this.partner()}`);
  protected readonly entryLabel = computed(() => {
    const definition = this.definition();
    if (this.other()) return 'Information, in your own words';
    if (definition.entry === 'menstrual') return 'Details as reported';
    if (definition.wording === 'finding') return 'Details as reported (optional)';
    return definition.wording === 'information' ? 'Information as reported' : 'Result as reported';
  });
  private readonly problems = computed(() => confirmationProblems(this.definition(), this.draft()));
  protected readonly messages = computed<FieldMessages>(() => ({
    ...this.rejected(),
    ...(this.attempted() ? this.problems() : {}),
  }));
  protected readonly blocked = computed(
    () => this.attempted() && Object.keys(this.problems()).length > 0,
  );
  protected readonly noResult = computed(
    () =>
      this.definition().wording === 'result' &&
      this.draft().state === 'POSITIVE' &&
      !this.draft().entry,
  );

  constructor() {
    effect(() => {
      const initial = this.initial();
      const draft = this.draft();
      const changed = (Object.keys(draft) as (keyof RecordContent)[]).some(
        (key) => draft[key] !== initial[key],
      );
      this.prompts.unfinishedEdit.set(changed);
    });
  }

  /** Brings the form into view with the focus, or “Does it apply?” when a link led here. */
  reveal(): void {
    const question = this.linked() ? this.applies()?.nativeElement : undefined;
    if (question) bringIntoView(question, 'center');
    else bringIntoView(this.form().nativeElement);
  }

  ngOnDestroy(): void {
    this.prompts.unfinishedEdit.set(false);
  }

  /** An unanswered choice is the empty string in the form and `null` in the record. */
  protected choose(field: keyof RecordContent, value: string): void {
    this.draft.update((draft) => ({ ...draft, [field]: value || null }));
  }

  protected write(field: keyof RecordContent, event: Event): void {
    const { value } = event.target as HTMLInputElement | HTMLTextAreaElement;
    this.draft.update((draft) => ({ ...draft, [field]: value }));
  }

  protected selected(event: Event): string {
    return (event.target as HTMLSelectElement).value;
  }

  protected confirm(): void {
    this.attempted.set(true);
    if (Object.keys(this.problems()).length) return;
    this.confirmed.emit(this.draft());
  }
}
