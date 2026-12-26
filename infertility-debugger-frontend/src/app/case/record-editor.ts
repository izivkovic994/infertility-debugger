import { NgTemplateOutlet } from '@angular/common';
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

import type { CaseRecord, InformationState, RecordContent, SubjectKey } from '../model/case';
import {
  APPLICABILITY,
  AVAILABILITY,
  classificationOptions,
  emptyContent,
  offeredStates,
  optionLabel,
  ORIGINS,
  PERFORMANCE,
  rangeSummary,
  stateLabel,
  subjectLabel,
} from '../model/case';
import type { InputDefinition } from '../model/input-catalog';
import {
  isInvestigation,
  OTHER_INFORMATION_KEY,
  TRYING_DURATION_KEY,
} from '../model/input-catalog';
import {
  BODY_WEIGHT_KEY,
  DURATION_UNITS,
  hasContent,
  inputForm,
  stateFromContent,
} from '../model/input-form';
import type { FieldMessages } from '../model/record-validation';
import { confirmationProblems } from '../model/record-validation';
import { W1, W2, W8 } from '../shared/unused-information';
import { bringIntoView } from '../shared/bring-into-view';
import { Prompts } from '../shared/prompts';

/**
 * Enters or edits one record. No answer sets or suggests another one. The form of a field follows
 * `inputForm`; the eight investigations have their own questions.
 */
@Component({
  selector: 'app-record-editor',
  imports: [NgTemplateOutlet],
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

  /** The origin of a new record starts as “Not established” (FCI-060). */
  protected readonly initial = computed<RecordContent>(
    () =>
      this.record() ??
      (this.investigation() ? emptyContent() : { ...emptyContent(), origin: 'UNRESOLVED' }),
  );
  protected readonly draft = linkedSignal<RecordContent>(() => this.initial());
  private readonly attempted = signal(false);
  /**
   * The doctor chose the state, so the form does not replace it (FCI-115). An answer that already
   * stood beside an entry, such as Unknown for a described topic, was chosen as well.
   */
  private readonly answered = linkedSignal(() => {
    const initial = this.initial();
    return !!initial.state && initial.state !== 'POSITIVE' && hasContent(initial);
  });

  /** What the form asks. An investigation has its own questions. */
  protected readonly layout = computed(() =>
    this.investigation() ? null : inputForm(this.definition()),
  );
  protected readonly states = computed(() => {
    const layout = this.layout();
    if (!layout) return this.labeled(offeredStates(this.definition()));
    const { state } = this.initial();
    const offered = [...layout.answers];
    // “Recorded” is not asked. It is shown once something was entered, and can be chosen again.
    const recorded =
      layout.control !== 'choice' &&
      (hasContent(this.draft()) || this.draft().state === 'POSITIVE' || state === 'POSITIVE');
    if (recorded) offered.unshift('POSITIVE');
    // A state that a new record is not offered stays visible in an existing one (F1).
    if (state && ![...offered, ...layout.more].includes(state)) offered.push(state);
    return this.labeled(offered);
  });
  protected readonly moreStates = computed(() => this.labeled(this.layout()?.more ?? []));
  /** An age has nothing to choose, so its state is not shown as a question. */
  protected readonly showsStates = computed(() =>
    this.states().some(([state]) => state !== 'POSITIVE'),
  );
  /** Content that the field no longer offers stays visible in an existing record (FCI-118). */
  protected readonly showsUnit = computed(() => {
    const unit = this.layout()?.unit;
    return unit === 'optional' || (unit === 'none' && !!this.initial().unit);
  });
  protected readonly showsRange = computed(
    () => !!this.layout()?.range || !!rangeSummary(this.initial()),
  );
  protected readonly durationUnits = computed(() => {
    const { unit } = this.initial();
    return !unit || DURATION_UNITS.includes(unit) ? DURATION_UNITS : [...DURATION_UNITS, unit];
  });
  protected readonly bodyWeight = computed(() => this.definition().key === BODY_WEIGHT_KEY);
  protected readonly originName = computed(() => optionLabel(ORIGINS, this.draft().origin, ''));
  /** “Source and details” starts open if something stands there. */
  protected readonly detailsOpen = computed(() => {
    const { sourceDescription, context, classificationOrigin, origin } = this.initial();
    const established = !this.layout()?.originInForm && !!origin && origin !== 'UNRESOLVED';
    return !!(sourceDescription || context || classificationOrigin || established);
  });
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
    return this.layout()?.entryLabel ?? 'Result as reported';
  });
  private readonly problems = computed(() =>
    confirmationProblems(this.definition(), this.draft(), this.record()),
  );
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
    if (field === 'state') this.answered.set(true);
    // The classification of an existing record leaves its state as it is (Section 19.5).
    if (field === 'classification' && !this.record()) this.updateState();
  }

  private labeled(states: readonly InformationState[]) {
    return states.map((state) => [state, stateLabel(this.definition(), state)] as const);
  }

  /** Says that something was recorded. It never says more, and never replaces an answer. */
  private updateState(): void {
    const layout = this.layout();
    if (!layout || layout.control === 'choice' || this.answered()) return;
    this.draft.update((draft) => ({ ...draft, state: stateFromContent(draft, this.initial()) }));
  }

  protected writeEntry(event: Event): void {
    this.write('entry', event);
    const { control } = this.layout() ?? {};
    if (control === 'age' || control === 'duration') {
      this.draft.update((draft) => ({ ...draft, entry: draft.entry.trim() }));
    }
    if (control === 'age') {
      const { entry, unit } = this.initial();
      this.draft.update((draft) => ({
        ...draft,
        unit: draft.entry === entry ? unit : draft.entry && 'years',
      }));
    }
    this.updateState();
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
