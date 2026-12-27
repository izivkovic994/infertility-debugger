import { Injectable, signal } from '@angular/core';

import type { SubjectKey } from '../model/case';

export type SectionPage = 'case' | 'results';
export type SectionKey = SubjectKey | 'whole';

/**
 * Which sections of each page the doctor closed, in memory only and until the case is replaced
 * (CFC-042, CFC-044).
 */
@Injectable({ providedIn: 'root' })
export class OpenSections {
  private readonly closed = signal<ReadonlySet<string>>(new Set());

  isOpen(page: SectionPage, key: SectionKey): boolean {
    return !this.closed().has(`${page}-${key}`);
  }

  open(page: SectionPage, ...keys: readonly SectionKey[]): void {
    this.change(page, keys, (closed, id) => closed.delete(id));
  }

  close(page: SectionPage, ...keys: readonly SectionKey[]): void {
    this.change(page, keys, (closed, id) => closed.add(id));
  }

  /** All sections are open at the start of a case. */
  reset(): void {
    this.closed.set(new Set());
  }

  private change(
    page: SectionPage,
    keys: readonly SectionKey[],
    apply: (closed: Set<string>, id: string) => void,
  ): void {
    this.closed.update((before) => {
      const closed = new Set(before);
      keys.forEach((key) => apply(closed, `${page}-${key}`));
      return closed;
    });
  }
}
