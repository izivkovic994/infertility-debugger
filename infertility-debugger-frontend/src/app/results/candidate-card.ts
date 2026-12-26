import { Component, computed, input } from '@angular/core';

import type { Candidate, Evidence } from '../api/contract';
import type { CaseRecord, SubjectKey } from '../model/case';
import { subjectLabel } from '../model/case';
import { inputDefinition } from '../model/input-catalog';
import { ReferenceDetails } from '../shared/reference-details';
import { EvidenceList } from './evidence-list';
import { LimitationList } from './limitation-list';
import { RecordConflicts } from './record-conflicts';
import { RecordList } from './record-list';
import { RelationshipDetail } from './relationship-detail';
import type { BasisRecord, ResultView } from './result-view';
import { isUnresolvedCoupleCandidate } from './result-view';
import { SupportingRecord } from './supporting-record';
import {
  M10,
  M18A,
  M18B,
  M23,
  M24,
  M5,
  M6,
  NOT_ASSESSED_HERE,
  OPEN_QUESTIONS,
  OTHER_PARTNER,
  OUTCOMES,
  SAME_RECORD,
} from './wording';

/** A concise explanation first, with the full reasoning available from it (FAR-004, FAR-020). */
@Component({
  selector: 'app-candidate-card',
  imports: [
    EvidenceList,
    LimitationList,
    RecordConflicts,
    RecordList,
    ReferenceDetails,
    RelationshipDetail,
    SupportingRecord,
  ],
  templateUrl: './candidate-card.html',
})
export class CandidateCard {
  readonly view = input.required<ResultView>();
  readonly candidate = input.required<Candidate>();
  readonly subject = input.required<SubjectKey>();
  /** The returned group rests on the other person's records, not on this person's. */
  readonly elsewhere = input(false);

  protected readonly m18a = M18A;
  protected readonly m18b = M18B;
  protected readonly m5 = M5;
  protected readonly m6 = M6;
  protected readonly m10 = M10;
  protected readonly m23 = M23;
  protected readonly m24 = M24;
  protected readonly otherPartner = OTHER_PARTNER;
  protected readonly openQuestions = OPEN_QUESTIONS;
  protected readonly notAssessed = NOT_ASSESSED_HERE;
  protected readonly outcomes = OUTCOMES;
  protected readonly policyListed = computed(() => isUnresolvedCoupleCandidate(this.candidate()));
  protected readonly contextual = computed(() => this.candidate().category === 'CONTEXTUAL');
  protected readonly bases = computed(() => this.view().bases(this.candidate(), this.subject()));
  protected readonly passages = computed(() =>
    this.view().passages(this.candidate(), this.subject()),
  );
  protected readonly connectedCauses = computed(() =>
    this.view().connectedCauses(this.candidate(), this.subject()),
  );
  protected readonly connected = computed(() =>
    this.view().connected(this.candidate(), this.subject()),
  );
  protected readonly relationships = computed(() =>
    this.view().relationships(this.candidate(), this.subject()),
  );
  protected readonly groups = computed(() => this.view().groups(this.candidate(), this.subject()));
  protected readonly open = computed(() =>
    this.view().openQuestion(this.candidate(), this.subject()),
  );
  protected readonly unmet = computed(() =>
    this.view().unmetConditions(this.candidate(), this.subject()),
  );
  protected readonly unsupported = computed(() =>
    this.relationships().some((item) => item.outcome === 'UNSUPPORTED'),
  );

  /** What the closed section belongs to. A cause can stand in the sections of both partners. */
  protected readonly about = computed(
    () => `${this.candidate().node.name} (${subjectLabel(this.subject())})`,
  );

  protected sameRecord({ concept }: CaseRecord): string {
    return SAME_RECORD(inputDefinition(concept).name);
  }

  /** Only the returned parts. The identifier and the address stay in the detail (FAR-077). */
  protected citation({ document, year, locator }: Evidence): string {
    return [document, year, locator].filter(Boolean).join(', ');
  }

  protected records(items: readonly BasisRecord[]): CaseRecord[] {
    return items.map(({ record }) => record);
  }
}
