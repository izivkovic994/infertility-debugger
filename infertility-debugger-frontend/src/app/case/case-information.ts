import {
  afterNextRender,
  Component,
  computed,
  ElementRef,
  inject,
  Injector,
  input,
  OnInit,
  signal,
  viewChild,
  viewChildren,
} from '@angular/core';

import type { CaseRecord, CurrentCase, RecordContent, SubjectKey } from '../model/case';
import { subjectKey, subjectLabel, SUBJECTS } from '../model/case';
import type { InputDefinition } from '../model/input-catalog';
import { inputDefinition, investigationInput } from '../model/input-catalog';
import { AGE_KEY } from '../model/input-form';
import { answerText } from '../model/record-text';
import { isRequired } from '../model/required-age';
import { bringIntoView } from '../shared/bring-into-view';
import { IconButton } from '../shared/icon-button';
import type { InvestigationLink, ResultLink } from '../shared/investigation-link';
import { FollowedLink } from '../shared/investigation-link';
import { Prompts } from '../shared/prompts';
import { OpenSections } from '../shared/open-sections';
import { RecordSummary } from '../shared/record-summary';
import { ReferenceDetails } from '../shared/reference-details';
import { SubjectSection } from '../shared/subject-section';
import { messagesFor, rejectedFields } from './api-errors';
import { CaseState } from './case-state';
import { InputPicker } from './input-picker';
import { RecordEditor } from './record-editor';

type Edit =
  | { readonly kind: 'pick'; readonly subject: SubjectKey }
  | {
      readonly kind: 'add';
      readonly subject: SubjectKey;
      readonly definition: InputDefinition;
      readonly linked?: boolean;
    }
  | {
      readonly kind: 'correct';
      readonly subject: SubjectKey;
      readonly definition: InputDefinition;
      readonly record: CaseRecord;
      readonly linked?: boolean | 'classification';
    }
  | {
      /** A link led to an investigation with several records. The doctor chooses one. */
      readonly kind: 'choose';
      readonly subject: SubjectKey;
      readonly definition: InputDefinition;
      readonly records: readonly CaseRecord[];
    };

/** Records of the female partner, the male partner and the couple. */
@Component({
  selector: 'app-case-information',
  imports: [IconButton, InputPicker, RecordEditor, RecordSummary, ReferenceDetails, SubjectSection],
  templateUrl: './case-information.html',
})
export class CaseInformation implements OnInit {
  readonly current = input.required<CurrentCase>();
  protected readonly state = inject(CaseState);
  private readonly prompts = inject(Prompts);
  private readonly followed = inject(FollowedLink);
  private readonly openSections = inject(OpenSections);
  private readonly injector = inject(Injector);
  private readonly choice = viewChild<ElementRef<HTMLElement>>('choice');
  private readonly list = viewChild<ElementRef<HTMLElement>>('list');
  private readonly picker = viewChild(InputPicker);
  private readonly editor = viewChild(RecordEditor);
  private readonly cards = viewChildren<ElementRef<HTMLElement>>('card');
  /** “Add information” of each section, in the order of `SUBJECTS`. */
  private readonly adders = viewChildren<ElementRef<HTMLElement>>('adder');
  protected readonly edit = signal<Edit | null>(null);
  /** The section with an open form, which cannot be closed (CFC-045). */
  readonly locked = computed(() => this.edit()?.subject ?? null);

  protected readonly subjects = SUBJECTS;
  protected readonly sections = computed(() =>
    SUBJECTS.map((subject) => {
      const records = this.current().records.filter((record) => record.subject === subject);
      const summary = records.length === 1 ? '1 record' : `${records.length || 'No'} records`;
      return { subject, label: subjectLabel(subject), records, summary };
    }),
  );
  protected readonly rejected = computed(() => {
    const failure = this.state.failure();
    return failure?.kind === 'validation' ? rejectedFields(this.current(), failure.errors) : [];
  });

  protected readonly unknownErrors = computed(() =>
    this.rejected().filter(({ unknownCode }) => unknownCode),
  );

  ngOnInit(): void {
    const link = this.followed.take();
    if (link) this.follow(link);
  }

  private follow(link: ResultLink): void {
    if ('investigation' in link) return this.followInvestigation(link);
    const record = this.current().records.find(({ id }) => id === link.record);
    // A record that was removed since the assessment has nothing left to classify.
    if (!record) return;
    const definition = inputDefinition(record.concept);
    this.show({
      kind: 'correct',
      subject: record.subject,
      definition,
      record,
      linked: 'classification',
    });
  }

  /** Opens the only record or a new form. With several records, none is preferred. */
  private followInvestigation({ partner, investigation }: InvestigationLink): void {
    const subject = subjectKey(partner);
    const definition = investigationInput(investigation);
    const records = this.recorded(subject, definition.key);
    if (records.length > 1) {
      this.show({ kind: 'choose', subject, definition, records });
    } else if (records.length === 1) {
      this.show({ kind: 'correct', subject, definition, record: records[0], linked: true });
    } else {
      this.show({ kind: 'add', subject, definition, linked: true });
    }
  }

  /** Opens the one age of the Female partner, or an empty form for it, at its field (FCI-130). */
  enterAge(): void {
    const subject: SubjectKey = 'female';
    const definition = inputDefinition(AGE_KEY);
    const [record] = this.recorded(subject, AGE_KEY);
    this.show(
      record
        ? { kind: 'correct', subject, definition, record, linked: true }
        : { kind: 'add', subject, definition, linked: true },
    );
  }

  /** From the list of returned errors, where an unfinished edit is possible. */
  protected async openAge(): Promise<void> {
    if (await this.prompts.mayLeaveEdit()) this.enterAge();
  }

  /**
   * Opens a form, a list of inputs or a choice, and brings it into view with the focus (FCI-113).
   * Its section opens as well and stays open afterwards (CFC-045).
   */
  private show(edit: Edit): void {
    this.openSections.open('case', edit.subject);
    this.edit.set(edit);
    this.afterRender(() => {
      bringIntoView(this.list()?.nativeElement, 'start', this.picker()?.firstControl());
      this.editor()?.reveal();
      bringIntoView(this.choice()?.nativeElement, 'center');
    });
  }

  /**
   * Moves the focus to a record or to one of its icons, or to “Add information” if there is none
   * (FCI-113, FCI-127).
   */
  private leaveTo(subject: SubjectKey, record: string | null, icon?: 'edit' | 'remove'): void {
    this.afterRender(() => {
      const id = record && this.cardId(record);
      const card = this.cards().find((item) => item.nativeElement.id === id)?.nativeElement;
      const target = icon ? card?.querySelector<HTMLElement>(`[icon="${icon}"] button`) : card;
      bringIntoView(target ?? this.adders()[SUBJECTS.indexOf(subject)].nativeElement, 'nearest');
    });
  }

  private afterRender(action: () => void): void {
    afterNextRender(action, { injector: this.injector });
  }

  protected cardId(record: string): string {
    return `record-${record}`;
  }

  /** The records of one field in one section. */
  protected recorded(subject: SubjectKey, concept: string): readonly CaseRecord[] {
    return this.current().records.filter(
      (record) => record.subject === subject && record.concept === concept,
    );
  }

  /** Which record of the field it is, if the section has several (FCI-126). */
  private position(record: CaseRecord): string {
    const records = this.recorded(record.subject, record.concept);
    const index = records.findIndex(({ id }) => id === record.id);
    return records.length > 1 ? `, record ${index + 1} of ${records.length}` : '';
  }

  /** The heading of the section is not part of a card, so its name states the partner (FCI-110). */
  protected recordName(record: CaseRecord): string {
    const { name } = inputDefinition(record.concept);
    return `${name}${this.position(record)}, ${subjectLabel(record.subject)}`;
  }

  protected actionName(action: string, record: CaseRecord): string {
    return `${action} ${this.recordName(record)}`;
  }

  protected choose(record: CaseRecord): void {
    const definition = inputDefinition(record.concept);
    this.show({ kind: 'correct', subject: record.subject, definition, record, linked: true });
  }

  protected label(subject: SubjectKey): string {
    return subjectLabel(subject);
  }

  protected definitionName(record: CaseRecord): string {
    return inputDefinition(record.concept).name;
  }

  protected heading(edit: Exclude<Edit, { kind: 'pick' | 'choose' }>): string {
    const action = { add: 'Add', correct: 'Edit' }[edit.kind];
    return `${action}: ${edit.definition.name}`;
  }

  protected rejectedMessages(edit: Edit) {
    return edit.kind === 'correct' ? messagesFor(this.rejected(), edit.record.id) : {};
  }

  protected async open(edit: Edit): Promise<void> {
    if (await this.prompts.mayLeaveEdit()) this.show(edit);
  }

  protected pick(subject: SubjectKey): void {
    void this.open({ kind: 'pick', subject });
  }

  /** The required age is never added a second time. Its record opens for editing instead. */
  protected chosen(subject: SubjectKey, definition: InputDefinition): void {
    if (isRequired(definition.key, subject)) return this.enterAge();
    this.show({ kind: 'add', subject, definition });
  }

  correct(record: CaseRecord): void {
    const definition = inputDefinition(record.concept);
    void this.open({ kind: 'correct', subject: record.subject, definition, record });
  }

  protected async cancel(): Promise<void> {
    const edit = this.edit();
    if (!edit || !(await this.prompts.mayLeaveEdit())) return;
    this.edit.set(null);
    this.leaveTo(edit.subject, edit.kind === 'correct' ? edit.record.id : null);
  }

  protected confirmed(content: RecordContent): void {
    const edit = this.edit();
    if (!edit || edit.kind === 'pick' || edit.kind === 'choose') return;
    this.edit.set(null);
    if (edit.kind === 'correct') {
      this.state.correct({ ...edit.record, ...content });
      this.leaveTo(edit.subject, edit.record.id);
    } else {
      this.state.add({ ...content, subject: edit.subject, concept: edit.definition.key });
      this.leaveTo(edit.subject, this.state.current()!.records.at(-1)!.id);
    }
  }

  /** The only age of the Female partner can be edited, but not removed (FCI-130). */
  protected removable(record: CaseRecord): boolean {
    return (
      !isRequired(record.concept, record.subject) ||
      this.recorded(record.subject, record.concept).length > 1
    );
  }

  protected async remove(record: CaseRecord): Promise<void> {
    if (!(await this.prompts.mayLeaveEdit())) return;
    this.edit.set(null);
    if (!(await this.prompts.ask(this.removalQuestion(record), 'Remove'))) {
      this.leaveTo(record.subject, record.id, 'remove');
      return;
    }
    const records = this.current().records.filter((item) => item.subject === record.subject);
    const index = records.findIndex((item) => item.id === record.id);
    const neighbor = records[index + 1] ?? records[index - 1];
    this.state.remove(record.id);
    this.leaveTo(record.subject, neighbor?.id ?? null, 'edit');
  }

  /** Names the field, the partner and what was recorded, so that two records differ (FCI-127). */
  private removalQuestion(record: CaseRecord): string {
    const definition = inputDefinition(record.concept);
    const content = [answerText(record), record.description].filter(Boolean).join(', ');
    const name = `${definition.name} (${subjectLabel(record.subject)})${this.position(record)}`;
    return `Remove this record: ${name}: ${content}?`;
  }
}
