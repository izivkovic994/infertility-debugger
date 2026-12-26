import { Injectable } from '@angular/core';

import type { InternalPartner } from '../model/case';

/**
 * Leads from a result to the questions about one investigation of one partner (FWF-076). It names
 * nothing else, so it does not depend on how the form is built.
 */
export interface InvestigationLink {
  readonly partner: InternalPartner;
  /** The graph node of the investigation, as the backend returned it. */
  readonly investigation: string;
}

/** Leads from a result to the classification of one record (FAR-114). It proposes no choice. */
export interface RecordLink {
  readonly record: string;
}

export type ResultLink = InvestigationLink | RecordLink;

/** Hands a followed link to the case information once, so that returning there opens nothing. */
@Injectable({ providedIn: 'root' })
export class FollowedLink {
  private link: ResultLink | null = null;

  follow(link: ResultLink): void {
    this.link = link;
  }

  take(): ResultLink | null {
    const link = this.link;
    this.link = null;
    return link;
  }
}
