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

/** Hands a followed link to the case information once, so that returning there opens nothing. */
@Injectable({ providedIn: 'root' })
export class FollowedLink {
  private link: InvestigationLink | null = null;

  follow(link: InvestigationLink): void {
    this.link = link;
  }

  take(): InvestigationLink | null {
    const link = this.link;
    this.link = null;
    return link;
  }
}
