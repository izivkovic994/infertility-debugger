import { Component, computed, inject, output } from '@angular/core';

import { CaseState } from '../case/case-state';
import type { SubjectKey } from '../model/case';
import { SUBJECTS, subjectLabel } from '../model/case';
import type { ResultLink } from '../shared/investigation-link';
import type { SectionKey } from '../shared/open-sections';
import { OpenSections } from '../shared/open-sections';
import { ReferenceDetails } from '../shared/reference-details';
import { SectionControls } from '../shared/section-controls';
import { SubjectSection } from '../shared/subject-section';
import { CoverageNotice } from './coverage-notice';
import { EvidenceList } from './evidence-list';
import { LimitationList } from './limitation-list';
import { ResultPart } from './result-part';
import { ResultView } from './result-view';
import { SubjectResults } from './subject-results';
import {
  CONTAINS_LIMITATIONS,
  M1,
  M20,
  M8,
  OUTCOME_NOT_REACHED,
  PROVISIONAL,
  SECTION_SUMMARY,
  STALE,
} from './wording';

/** Presents a returned assessment by subject (frontend specification, Section 30). */
@Component({
  selector: 'app-results',
  imports: [
    CoverageNotice,
    EvidenceList,
    LimitationList,
    ReferenceDetails,
    ResultPart,
    SectionControls,
    SubjectResults,
    SubjectSection,
  ],
  templateUrl: './results.html',
})
export class Results {
  readonly followed = output<ResultLink>();
  protected readonly state = inject(CaseState);
  protected readonly text = {
    CONTAINS_LIMITATIONS,
    COVERAGE: M20.short,
    M1,
    M8,
    OUTCOME_NOT_REACHED,
    PROVISIONAL,
    STALE,
  };
  protected readonly subjects = SUBJECTS.map((key) => ({
    key,
    label: subjectLabel(key),
  }));
  protected readonly keys: readonly SectionKey[] = [...SUBJECTS, 'whole'];
  private readonly sections = inject(OpenSections);
  protected readonly view = computed(() => {
    const result = this.state.result();
    return result && new ResultView(result);
  });

  /** Counts what the closed section shows, without evaluating it (CFC-043, CFC-047). */
  protected summary(view: ResultView, subject: SubjectKey): string {
    if (this.sections.isOpen('results', subject)) return '';
    const items = view.of(subject);
    const counts = SECTION_SUMMARY(
      items.supported.length,
      items.toConsider.length,
      items.classify.length,
      items.investigations.filter(({ status }) => status === 'OUTSTANDING').length,
    );
    return view.hasVisibleLimitations(items) ? `${counts} ${CONTAINS_LIMITATIONS}` : counts;
  }
}
