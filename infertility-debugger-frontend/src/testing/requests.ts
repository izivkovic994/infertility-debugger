import vignette1 from '../../../app-specification/vignette-assessments/cases/vignette-1.json';
import vignette2 from '../../../app-specification/vignette-assessments/cases/vignette-2.json';
import vignette3 from '../../../app-specification/vignette-assessments/cases/vignette-3.json';
import vignette4 from '../../../app-specification/vignette-assessments/cases/vignette-4.json';
import vignette5 from '../../../app-specification/vignette-assessments/cases/vignette-5.json';
import vignette6 from '../../../app-specification/vignette-assessments/cases/vignette-6.json';
import vignette7 from '../../../app-specification/vignette-assessments/cases/vignette-7.json';
import type { AssessmentRequest } from '../app/api/contract';
import { toRequest } from '../app/api/request';
import { vignetteRecords } from '../app/model/vignettes';

/** The request of a vignette, as the application sends it. Only the name of the case is fixed. */
export function preparedRequest(number: number): AssessmentRequest {
  return toRequest({ caseId: `vignette-${number}`, records: vignetteRecords(number) });
}

/**
 * The stored requests of the seven vignettes, which the reports and the backend tests use. They are
 * written by `npm run prepared-cases` and compared with the vignette files (CFC-030).
 */
export const VIGNETTE_REQUESTS = [
  vignette1,
  vignette2,
  vignette3,
  vignette4,
  vignette5,
  vignette6,
  vignette7,
] as unknown as readonly AssessmentRequest[];
