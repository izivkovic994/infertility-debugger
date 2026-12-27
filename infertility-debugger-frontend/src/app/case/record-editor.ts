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
  viewChildren,
} from '@angular/core';

import type {
  CaseRecord,
  InformationState,
  Option,
  RecordContent,
  ResultAvailability,
  SubjectKey,
} from '../model/case';
import {
  APPLICABILITY,
  AVAILABILITY,
  classificationOptions,
  COMPARATORS,
  emptyContent,
  optionLabel,
  ORIGINS,
  PERFORMANCE,
  rangeSummary,
  stateLabel,
  subjectLabel,
} from '../model/case';
import type { InputDefinition } from '../model/input-catalog';
import { OTHER_INFORMATION_KEY, TRYING_DURATION_KEY } from '../model/input-catalog';
import {
  AGE_KEY,
  hasContent,
  inputForm,
  stateFromAnswers,
  stateFromContent,
} from '../model/input-form';
import type { FieldMessages } from '../model/record-validation';
import { confirmationProblems, UNIT_MISSING } from '../model/record-validation';
import { isRequired, W15 } from '../model/required-age';
import {
  CYCLE_LIMITS,
  fixedUnit,
  limitsWith,
  startValue,
  NUMBER_RULES,
  RANGE_LIMITS,
} from '../model/value-rules';
import { informationOnly, W2 } from '../shared/unused-information';
import { bringIntoView } from '../shared/bring-into-view';
import { Prompts } from '../shared/prompts';
import { NumberField } from './number-field';
import { UnitField } from './unit-field';

/** The answers to “Is there a report?”. An entered result already says that there is one. */
const REPORT_ANSWERS: readonly Option<ResultAvailability>[] = [
  ['REPORT_UNAVAILABLE', 'It exists but cannot be accessed'],
  ['NO_RESULT_RECORD', 'No result record'],
  ['UNKNOWN', 'Unknown'],
];

/**
 * Enters or edits one record. No answer sets or suggests another one. What the form asks follows
 * `inputForm`.
 */
@Component({
  selector: 'app-record-editor',
  imports: [NgTemplateOutlet, NumberField, UnitField],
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
  /**
   * Opened by a link that leads to one field: “Does it apply?” of an investigation (FWF-076), or
   * the required age (W15).
   */
  readonly linked = input<boolean | 'classification'>(false);
  /** The field already has a record for this person or the couple (FCI-128). */
  readonly furtherRecord = input(false);
  readonly confirmed = output<RecordContent>();
  readonly cancelled = output<void>();

  private readonly prompts = inject(Prompts);
  private readonly applies = viewChild<ElementRef<HTMLSelectElement>>('applies');
  private readonly number = viewChild<NumberField>('number');
  private readonly units = viewChildren(UnitField);
  private readonly unclassified = viewChild<ElementRef<HTMLInputElement>>('unclassified');
  private readonly form = viewChild.required<ElementRef<HTMLFormElement>>('form');
  protected readonly origins = ORIGINS;
  protected readonly applicability = APPLICABILITY;
  protected readonly performance = PERFORMANCE;
  protected readonly comparators = COMPARATORS;
  protected readonly cycleLimits = CYCLE_LIMITS;
  protected readonly rangeLimits = RANGE_LIMITS;
  protected readonly ageRequired = W15;

  /** The origin of a new record starts as “Not established” (FCI-060). */
  protected readonly initial = computed<RecordContent>(
    () => this.record() ?? { ...emptyContent(), origin: 'UNRESOLVED' },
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

  protected readonly layout = computed(() => inputForm(this.definition()));
  /** What a number of this field may be, or nothing if the field takes no number. */
  protected readonly rule = computed(() => NUMBER_RULES[this.definition().key]);
  protected readonly limits = computed(() => ({
    ...limitsWith(this.rule(), this.draft().unit),
    start: startValue(this.definition().key, this.draft().unit),
  }));
  protected readonly laboratory = computed(() => this.definition().entry === 'laboratory');
  /** Years and kg/m² are stated in the label, so there is nothing to choose. */
  protected readonly asksUnit = computed(
    () => this.rule()?.units.length > 0 && !fixedUnit(this.rule()),
  );
  protected readonly unitLabel = computed(() =>
    this.definition().key === TRYING_DURATION_KEY
      ? 'Months or years'
      : this.rule().unitRequired
        ? 'Unit'
        : 'Unit (optional)',
  );
  protected readonly required = computed(() => isRequired(this.definition().key, this.subject()));
  /** W15 stands at the field until the age is recorded. */
  protected readonly asksAge = computed(() => this.required() && !this.record());
  /** Says in words that her age is required, and that his is his and optional (FCI-130). */
  protected readonly entryLabel = computed(() => {
    const { entryLabel } = this.layout();
    if (this.definition().key !== AGE_KEY) return entryLabel;
    return this.required()
      ? `${entryLabel} (required)`
      : 'Age of the Male partner in years (optional)';
  });
  protected readonly states = computed(() => {
    const layout = this.layout();
    const { state } = this.initial();
    const offered = [...layout.answers];
    // “Recorded” is not asked. It is shown once something was entered, and can be chosen again.
    const recorded =
      layout.control !== 'choice' &&
      (hasContent(this.draft()) || this.draft().state === 'POSITIVE' || state === 'POSITIVE');
    if (recorded) offered.unshift('POSITIVE');
    // A state that a new record is not offered stays visible in an existing one (F1).
    if (state && !offered.includes(state)) offered.push(state);
    return this.labeled(offered);
  });
  /** An age has nothing to choose, and the state of an investigation follows from its answers. */
  protected readonly showsStates = computed(
    () => !this.investigation() && this.states().some(([state]) => state !== 'POSITIVE'),
  );
  /** What the form sets for an investigation, visible before confirmation (Section 19.5). */
  protected readonly stateSet = computed(() => {
    const { state } = this.draft();
    return this.investigation() && state ? stateLabel(this.definition(), state) : '';
  });
  /** Asked for a performed investigation without a result. A given answer always stays visible. */
  protected readonly asksReport = computed(() => {
    const { performance, availability } = this.draft();
    return (performance === 'PERFORMED' && !this.hasResult()) || !!availability;
  });
  /** A chosen result, or a result in the words of the source. */
  protected readonly hasResult = computed(() => hasContent(this.draft()));
  /** “Report available” is not offered, but an existing record that contains it keeps it. */
  protected readonly reportAnswers = computed(() =>
    this.initial().availability === 'AVAILABLE'
      ? [...REPORT_ANSWERS, ...AVAILABILITY.filter(([value]) => value === 'AVAILABLE')]
      : REPORT_ANSWERS,
  );
  /** The doctor's own answers contradict the result. Both stay, and nothing is changed (FCI-039). */
  protected readonly contradictions = computed(() => {
    const { applicability, performance, availability } = this.draft();
    if (!this.investigation() || !this.hasResult()) return [];
    return [
      ...(applicability === 'KNOWN_NOT_APPLICABLE'
        ? ['A result is recorded, but the answer says that the investigation does not apply.']
        : []),
      ...(performance === 'NOT_PERFORMED'
        ? ['A result is recorded, but the answer says that the investigation was not performed.']
        : []),
      ...(availability && availability !== 'AVAILABLE'
        ? ['A result is recorded, but the answer about the report says something else.']
        : []),
    ];
  });
  protected readonly originName = computed(() => optionLabel(ORIGINS, this.draft().origin, ''));
  /** “Source and details” starts open if something stands there. */
  protected readonly detailsOpen = computed(() => {
    const { sourceDescription, context, classificationOrigin, origin } = this.initial();
    const established = !this.layout().originInForm && !!origin && origin !== 'UNRESOLVED';
    return !!(sourceDescription || context || classificationOrigin || established);
  });
  protected readonly classes = computed(() => classificationOptions(this.definition()));
  /**
   * The result of an investigation is not asked if it was not performed or does not apply. A result
   * that is recorded stays visible, so that it is never kept unseen.
   */
  protected readonly asksClassification = computed(() => {
    const { applicability, performance } = this.draft();
    const excluded = applicability === 'KNOWN_NOT_APPLICABLE' || performance === 'NOT_PERFORMED';
    return this.classes().length > 0 && (!this.investigation() || !excluded || this.hasResult());
  });
  protected readonly cycle = computed(() => this.definition().entry === 'cycle');
  protected readonly investigation = computed(() => this.layout().control === 'investigation');
  protected readonly other = computed(() => this.definition().key === OTHER_INFORMATION_KEY);
  /** What this version does not do with the information. */
  protected readonly unused = computed(() =>
    this.definition().key === TRYING_DURATION_KEY
      ? W2
      : informationOnly(this.definition(), this.subject()),
  );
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
  private readonly problems = computed<FieldMessages>(() => ({
    ...confirmationProblems(this.definition(), this.draft(), this.record()),
    ...Object.fromEntries(
      this.units()
        .filter((field) => field.unfinished())
        .map((field) => [field.control(), UNIT_MISSING]),
    ),
  }));
  protected readonly messages = computed<FieldMessages>(() => ({
    ...this.rejected(),
    ...(this.attempted() ? this.problems() : {}),
  }));
  protected readonly blocked = computed(
    () => this.attempted() && Object.keys(this.problems()).length > 0,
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

  /** Brings the form into view with the focus, or the field a link leads to. */
  reveal(): void {
    const field =
      (this.linked() === 'classification' ? this.unclassified() : undefined) ??
      this.applies() ??
      this.number()?.field();
    const question = this.linked() ? field?.nativeElement : undefined;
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
    // A classification is an answer like a number, so choosing or removing it counts (GDI-001).
    if (['applicability', 'performance', 'availability', 'classification'].includes(field)) {
      this.updateState();
    }
  }

  private labeled(states: readonly InformationState[]) {
    return states.map((state) => [state, stateLabel(this.definition(), state)] as const);
  }

  /** Says that something was recorded. It never says more, and never replaces an answer. */
  private updateState(): void {
    if (this.investigation()) {
      this.draft.update((draft) => ({ ...draft, state: stateFromAnswers(draft, this.record()) }));
      return;
    }
    if (this.layout().control === 'choice' || this.answered()) return;
    this.draft.update((draft) => ({ ...draft, state: stateFromContent(draft, this.initial()) }));
  }

  /** A part of the structured answer. The only unit of a number stands there as soon as it does. */
  protected answer(field: 'entry' | 'shortestCycle' | 'longestCycle', value: string): void {
    this.set(field, value);
    const unit = this.rule() && fixedUnit(this.rule());
    if (unit && field === 'entry') {
      const { entry, unit: initial } = this.initial();
      this.set('unit', value === entry ? initial : value && unit);
    }
    this.updateState();
  }

  protected set(field: keyof RecordContent, value: string): void {
    this.draft.update((draft) => ({ ...draft, [field]: value }));
  }

  protected written(event: Event): string {
    return (event.target as HTMLInputElement | HTMLTextAreaElement).value;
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
