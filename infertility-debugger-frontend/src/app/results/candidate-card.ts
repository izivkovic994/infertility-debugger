import { Component, computed, input } from '@angular/core';

import type { Candidate, LogicalGroup } from '../api/contract';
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
import { citation, citations, isUnresolvedCoupleCandidate } from './result-view';
import { SupportingRecord } from './supporting-record';
import {
  CRITERION,
  M10,
  M18A,
  M18B,
  M23,
  M24,
  M33,
  M34_NOTE,
  M5,
  M6,
  NOT_ASSESSED_HERE,
  OPEN_QUESTIONS,
  OTHER_PARTNER,
  OUTCOMES,
  SAME_RECORD,
  TO_CONSIDER,
} from './wording';

const COUNTS_AS = {
  PRESENT: CRITERION.present,
  ABSENT: CRITERION.absent,
  OPEN: CRITERION.open,
  CANNOT_COUNT: CRITERION.cannotCount,
} as const;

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
  protected readonly considered = computed(() =>
    this.view().considered(this.candidate(), this.subject()),
  );
  protected readonly otherConnected = computed(() =>
    this.view().otherConnected(this.candidate(), this.subject()),
  );
  /** Where the evidence of what points to the cause stands. The passages are in the detail. */
  protected readonly considerationSources = computed(() =>
    citations(this.considered().flatMap(({ edges }) => edges)),
  );
  protected readonly onlyConsidered = computed(() =>
    this.view().onlyConsidered(this.candidate().node),
  );
  protected readonly criterion = computed(() =>
    this.view().criterion(this.candidate(), this.subject()),
  );
  protected readonly notFitting = computed(() =>
    this.view().notFitting(this.candidate(), this.subject()),
  );
  protected readonly needsClassification = computed(() =>
    this.view().needsClassification(this.candidate(), this.subject()),
  );
  protected readonly toConsider = TO_CONSIDER;
  protected readonly criterionText = CRITERION;
  protected readonly unclassified = M33.onCard;
  protected readonly notAgainst = M34_NOTE;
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

  /** How a member of a counted criterion counts, or its plain outcome in any other group. */
  protected memberState({ countsAs, outcome }: LogicalGroup['members'][number]): string {
    const state = countsAs && COUNTS_AS[countsAs];
    return state || (outcome ? OUTCOMES[outcome] : 'Not reached');
  }

  /** What the closed section belongs to. A cause can stand in the sections of both partners. */
  protected readonly about = computed(
    () => `${this.candidate().node.name} (${subjectLabel(this.subject())})`,
  );

  protected sameRecord({ concept }: CaseRecord): string {
    return SAME_RECORD(inputDefinition(concept).name);
  }

  protected readonly citation = citation;

  protected records(items: readonly BasisRecord[]): CaseRecord[] {
    return items.map(({ record }) => record);
  }
}
