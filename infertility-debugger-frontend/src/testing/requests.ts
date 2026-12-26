import type { AssessmentRequest } from '../app/api/contract';
import vignette1 from './requests/vignette-1.json';
import vignette2 from './requests/vignette-2.json';
import vignette3 from './requests/vignette-3.json';
import vignette4 from './requests/vignette-4.json';
import vignette5 from './requests/vignette-5.json';
import vignette6 from './requests/vignette-6.json';
import vignette7 from './requests/vignette-7.json';

/**
 * The requests of the seven vignettes, stored before the record cards were changed. They are
 * compared after every task (UX amendment, Section 17). TASK-069 changed them once: the words of
 * the assignment moved to `originalWording` (guided input amendment, Section 9).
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
