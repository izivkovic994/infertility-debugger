import { Component, computed, input } from '@angular/core';

import type { Candidate } from '../api/contract';
import type { SubjectKey } from '../model/case';
import { EvidenceList } from './evidence-list';
import { LimitationList } from './limitation-list';
import { RecordList } from './record-list';
import { RelationshipDetail } from './relationship-detail';
import type { ResultView } from './result-view';
import { isUnresolvedCoupleCandidate } from './result-view';
import { M10, M5, M6, OUTCOMES } from './wording';

/** A concise explanation first, with the full reasoning available from it (FAR-004, FAR-020). */
@Component({
  selector: 'app-candidate-card',
  imports: [EvidenceList, LimitationList, RecordList, RelationshipDetail],
  templateUrl: './candidate-card.html',
})
export class CandidateCard {
  readonly view = input.required<ResultView>();
  readonly candidate = input.required<Candidate>();
  readonly subject = input.required<SubjectKey>();
  /** The returned group rests on the other person's records, not on this person's. */
  readonly elsewhere = input(false);

  protected readonly m5 = M5;
  protected readonly m6 = M6;
  protected readonly m10 = M10;
  protected readonly outcomes = OUTCOMES;
  protected readonly policyListed = computed(() => isUnresolvedCoupleCandidate(this.candidate()));
  protected readonly contextual = computed(() => this.candidate().category === 'CONTEXTUAL');
  protected readonly bases = computed(() => this.view().bases(this.candidate(), this.subject()));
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
  protected readonly otherOutcomes = computed(() =>
    this.relationships().filter((item) => !['SATISFIED', 'UNSUPPORTED'].includes(item.outcome)),
  );
  protected readonly unsupported = computed(() =>
    this.relationships().some((item) => item.outcome === 'UNSUPPORTED'),
  );
}
