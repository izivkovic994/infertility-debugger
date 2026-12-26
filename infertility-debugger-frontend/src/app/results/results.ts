import { Component, computed, inject, output } from '@angular/core';

import { CaseState } from '../case/case-state';
import { SUBJECTS, subjectLabel } from '../model/case';
import type { InvestigationLink } from '../shared/investigation-link';
import { ReferenceDetails } from '../shared/reference-details';
import { CoverageNotice } from './coverage-notice';
import { EvidenceList } from './evidence-list';
import { LimitationList } from './limitation-list';
import { ResultPart } from './result-part';
import { ResultView } from './result-view';
import { SubjectResults } from './subject-results';
import { M1, M8, OUTCOME_NOT_REACHED, PROVISIONAL, STALE } from './wording';

/** Presents a returned assessment by subject (frontend specification, Section 30). */
@Component({
  selector: 'app-results',
  imports: [
    CoverageNotice,
    EvidenceList,
    LimitationList,
    ReferenceDetails,
    ResultPart,
    SubjectResults,
  ],
  templateUrl: './results.html',
})
export class Results {
  readonly followed = output<InvestigationLink>();
  protected readonly state = inject(CaseState);
  protected readonly text = { M1, M8, OUTCOME_NOT_REACHED, PROVISIONAL, STALE };
  protected readonly subjects = SUBJECTS.map((key) => ({
    key,
    heading: key === 'couple' ? 'Couple-level findings' : subjectLabel(key),
  }));
  protected readonly view = computed(() => {
    const result = this.state.result();
    return result && new ResultView(result);
  });
}
