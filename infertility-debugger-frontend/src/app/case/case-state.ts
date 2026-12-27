import { computed, inject, Injectable, signal } from '@angular/core';
import type { Subscription } from 'rxjs';

import type { Failure } from '../api/assessment-api';
import { AssessmentApi } from '../api/assessment-api';
import type { AssessmentResponse } from '../api/contract';
import { toRequest } from '../api/request';
import type { CaseRecord, CurrentCase } from '../model/case';
import { hasRequiredAge } from '../model/required-age';
import type { CaseFile } from '../model/case-file';
import { caseRecords } from '../model/case-file';
import { VIGNETTES } from '../model/vignettes';
import { OpenSections } from '../shared/open-sections';
import { rejectedFields } from './api-errors';

export interface AssessmentResult {
  readonly revision: number;
  readonly response: AssessmentResponse;
  /** The case as submitted, so that values are shown exactly as entered. */
  readonly submitted: CurrentCase;
}

/** The current case and its latest result, held in memory only (FWF-003). */
@Injectable({ providedIn: 'root' })
export class CaseState {
  private readonly api = inject(AssessmentApi);
  private readonly sections = inject(OpenSections);
  private readonly caseSignal = signal<CurrentCase | null>(null);
  private readonly resultSignal = signal<AssessmentResult | null>(null);
  private readonly failureSignal = signal<Failure | null>(null);
  private readonly inProgressSignal = signal(false);
  private readonly revision = signal(0);
  private readonly savedRevision = signal(0);
  private assessmentRequested = false;
  private nextRecord = 1;
  private pending: Subscription | null = null;

  readonly current = this.caseSignal.asReadonly();
  readonly result = this.resultSignal.asReadonly();
  readonly failure = this.failureSignal.asReadonly();
  readonly inProgress = this.inProgressSignal.asReadonly();
  readonly stale = computed(() => {
    const result = this.resultSignal();
    return result !== null && result.revision !== this.revision();
  });

  /** Something changed since the case was started, opened or last saved (CFC-055). */
  readonly unsaved = computed(
    () => this.caseSignal() !== null && this.revision() !== this.savedRevision(),
  );

  /** The Female partner has no usable age yet, so nothing can be assessed (FWF-092). */
  readonly ageMissing = computed(() => {
    const current = this.caseSignal();
    return current !== null && !hasRequiredAge(current.records);
  });

  /** Starts an empty case, or loads a vignette under the fixed subjects. */
  start(vignette: number | null): void {
    if (vignette !== null) return this.open(VIGNETTES[vignette - 1]);
    this.clear();
    this.nextRecord = 1;
    this.caseSignal.set({ caseId: `case-${crypto.randomUUID()}`, records: [] });
  }

  /** Opens a checked case file, or a vignette. Nothing is assessed yet (CFC-052). */
  open(file: CaseFile): void {
    this.clear();
    const { title, description } = file;
    const records = caseRecords(file);
    this.nextRecord = records.length + 1;
    this.caseSignal.set({ caseId: `case-${crypto.randomUUID()}`, title, description, records });
  }

  /** The current case was written as a file with this title and text. */
  saved(title: string, description: string): void {
    const current = this.caseSignal();
    if (!current) return;
    this.caseSignal.set({ ...current, title, description: description || undefined });
    this.savedRevision.set(this.revision());
  }

  clear(): void {
    this.pending?.unsubscribe();
    this.pending = null;
    this.assessmentRequested = false;
    this.caseSignal.set(null);
    this.resultSignal.set(null);
    this.failureSignal.set(null);
    this.inProgressSignal.set(false);
    this.sections.reset();
    this.revision.update((value) => value + 1);
    this.savedRevision.set(this.revision());
  }

  add(record: Omit<CaseRecord, 'id'>): void {
    const id = `r${this.nextRecord++}`;
    this.change((records) => [...records, { ...record, id }]);
  }

  correct(record: CaseRecord): void {
    this.change((records) =>
      records.map((existing) => (existing.id === record.id ? record : existing)),
    );
  }

  remove(id: string): void {
    this.change((records) => records.filter((record) => record.id !== id));
  }

  /**
   * Started by the doctor: the first assessment, or a retry with the current case. Without the age
   * of the Female partner nothing is sent.
   */
  assess(): void {
    const submitted = this.caseSignal();
    if (!submitted) return;
    const revision = this.revision();
    this.pending?.unsubscribe();
    this.failureSignal.set(null);
    this.inProgressSignal.set(!this.ageMissing());
    if (this.ageMissing()) return;
    this.assessmentRequested = true;
    this.pending = this.api.evaluate(toRequest(submitted)).subscribe((attempt) => {
      if (revision !== this.revision()) return;
      this.inProgressSignal.set(false);
      if ('response' in attempt) {
        this.resultSignal.set({ revision, response: attempt.response, submitted });
      } else {
        this.failureSignal.set(attempt.failure);
        this.openRejected(submitted, attempt.failure);
      }
    });
  }

  /** A section with a rejected entry opens by itself (CFC-045). */
  private openRejected(submitted: CurrentCase, failure: Failure): void {
    if (failure.kind !== 'validation') return;
    for (const { record, age } of rejectedFields(submitted, failure.errors)) {
      if (record) this.sections.open('case', record.subject);
      else if (age) this.sections.open('case', 'female');
    }
  }

  private change(update: (records: readonly CaseRecord[]) => readonly CaseRecord[]): void {
    const current = this.caseSignal();
    if (!current) return;
    const hadAge = !this.ageMissing();
    this.caseSignal.set({ ...current, records: update(current.records) });
    if (hadAge && this.ageMissing()) this.sections.open('case', 'female');
    this.revision.update((value) => value + 1);
    if (this.assessmentRequested) this.assess();
  }
}
