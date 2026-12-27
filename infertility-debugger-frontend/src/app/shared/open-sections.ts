import { Injectable, signal } from '@angular/core';

import type { SubjectKey } from '../model/case';
import { SUBJECTS } from '../model/case';

export type SectionPage = 'case' | 'results';
export type SectionKey = SubjectKey | 'whole';
/** The groups inside a section of the results, in their order (CFC-060, CFC-064). */
export const RESULT_GROUPS = [
  ...(['supported', 'consider', 'classify', 'suggested'] as const),
  ...(['causes', 'derived', 'questions', 'missing'] as const),
  ...(['investigations', 'workup', 'guidelines', 'other'] as const),
] as const;
export type ResultGroupKey = (typeof RESULT_GROUPS)[number];

/**
 * What the doctor opened and closed, in memory only and until the case is replaced (CFC-044).
 * Sections start open (CFC-042), and the groups inside the results start closed (CFC-061).
 */
@Injectable({ providedIn: 'root' })
export class OpenSections {
  private readonly closed = signal<ReadonlySet<string>>(new Set());
  private readonly openGroups = signal<ReadonlySet<string>>(new Set());

  isOpen(page: SectionPage, key: SectionKey): boolean {
    return !this.closed().has(`${page}-${key}`);
  }

  open(page: SectionPage, ...keys: readonly SectionKey[]): void {
    this.closed.update((closed) => {
      const opened = new Set(keys.map((key) => `${page}-${key}`));
      return new Set([...closed].filter((id) => !opened.has(id)));
    });
  }

  close(page: SectionPage, ...keys: readonly SectionKey[]): void {
    this.closed.update((closed) => new Set([...closed, ...keys.map((key) => `${page}-${key}`)]));
  }

  isGroupOpen(subject: SubjectKey, group: ResultGroupKey): boolean {
    return this.openGroups().has(`${subject}-${group}`);
  }

  toggleGroup(subject: SubjectKey, group: ResultGroupKey): void {
    const id = `${subject}-${group}`;
    this.openGroups.update((open) =>
      open.has(id) ? new Set([...open].filter((item) => item !== id)) : new Set([...open, id]),
    );
  }

  openAllGroups(): void {
    this.openGroups.set(
      new Set(SUBJECTS.flatMap((subject) => RESULT_GROUPS.map((group) => `${subject}-${group}`))),
    );
  }

  closeAllGroups(): void {
    this.openGroups.set(new Set());
  }

  /** The start of a case. */
  reset(): void {
    this.closed.set(new Set());
    this.closeAllGroups();
  }
}
