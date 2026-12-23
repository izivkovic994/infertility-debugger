import { Component, computed, inject, input, signal } from '@angular/core';

import type { CaseRecord, CurrentCase, RecordContent, SubjectKey } from '../model/case';
import { subjectLabel, SUBJECTS } from '../model/case';
import type { InputDefinition } from '../model/input-catalog';
import { inputDefinition, OTHER_INFORMATION_KEY } from '../model/input-catalog';
import { Prompts } from '../shared/prompts';
import { RecordSummary } from '../shared/record-summary';
import { messagesFor, rejectedFields } from './api-errors';
import { CaseState } from './case-state';
import { InputPicker } from './input-picker';
import { RecordEditor } from './record-editor';

type Edit =
  | { readonly kind: 'pick'; readonly subject: SubjectKey }
  | {
      readonly kind: 'add' | 'another';
      readonly subject: SubjectKey;
      readonly definition: InputDefinition;
      readonly after: string | null;
    }
  | {
      readonly kind: 'correct';
      readonly subject: SubjectKey;
      readonly definition: InputDefinition;
      readonly record: CaseRecord;
    };

/** Records of the female partner, the male partner and the couple. */
@Component({
  selector: 'app-case-information',
  imports: [InputPicker, RecordEditor, RecordSummary],
  templateUrl: './case-information.html',
})
export class CaseInformation {
  readonly current = input.required<CurrentCase>();
  protected readonly state = inject(CaseState);
  private readonly prompts = inject(Prompts);
  protected readonly edit = signal<Edit | null>(null);

  protected readonly sections = computed(() =>
    SUBJECTS.map((subject) => ({
      subject,
      label: subjectLabel(subject),
      records: this.current().records.filter((record) => record.subject === subject),
    })),
  );
  protected readonly rejected = computed(() => {
    const failure = this.state.failure();
    return failure?.kind === 'validation' ? rejectedFields(this.current(), failure.errors) : [];
  });

  protected label(subject: SubjectKey): string {
    return subjectLabel(subject);
  }

  protected definitionName(record: CaseRecord): string {
    return inputDefinition(record.concept).name;
  }

  protected heading(edit: Exclude<Edit, { kind: 'pick' }>): string {
    const action = { add: 'Add', another: 'Add another', correct: 'Correct' }[edit.kind];
    return `${action}: ${edit.definition.name} (${subjectLabel(edit.subject)})`;
  }

  protected rejectedMessages(edit: Edit) {
    return edit.kind === 'correct' ? messagesFor(this.rejected(), edit.record.id) : {};
  }

  protected note(record: CaseRecord): string {
    if (record.concept === OTHER_INFORMATION_KEY) {
      return 'Not an approved clinical input. It is not used in the graph-based assessment.';
    }
    return inputDefinition(record.concept).mapped
      ? ''
      : 'This input has no approved graph mapping.';
  }

  protected async open(edit: Edit): Promise<void> {
    if (await this.prompts.mayLeaveEdit()) this.edit.set(edit);
  }

  protected pick(subject: SubjectKey): void {
    void this.open({ kind: 'pick', subject });
  }

  protected chosen(subject: SubjectKey, definition: InputDefinition): void {
    this.edit.set({ kind: 'add', subject, definition, after: null });
  }

  protected another(record: CaseRecord): void {
    const definition = inputDefinition(record.concept);
    void this.open({ kind: 'another', subject: record.subject, definition, after: record.id });
  }

  correct(record: CaseRecord): void {
    const definition = inputDefinition(record.concept);
    void this.open({ kind: 'correct', subject: record.subject, definition, record });
  }

  protected async cancel(): Promise<void> {
    if (await this.prompts.mayLeaveEdit()) this.edit.set(null);
  }

  protected confirmed(content: RecordContent): void {
    const edit = this.edit();
    if (!edit || edit.kind === 'pick') return;
    this.edit.set(null);
    if (edit.kind === 'correct') this.state.correct({ ...edit.record, ...content });
    else this.state.add({ ...content, subject: edit.subject, concept: edit.definition.key });
  }

  protected async remove(record: CaseRecord): Promise<void> {
    const name = `${inputDefinition(record.concept).name} (${subjectLabel(record.subject)})`;
    if (!(await this.prompts.mayLeaveEdit())) return;
    this.edit.set(null);
    if (await this.prompts.ask(`Remove this record: ${name}?`, 'Remove'))
      this.state.remove(record.id);
  }
}
