import type { CaseRecord } from './case';
import type { CaseFile } from './case-file';
import { caseRecords } from './case-file';
import vignette1 from './vignettes/vignette-1.json';
import vignette2 from './vignettes/vignette-2.json';
import vignette3 from './vignettes/vignette-3.json';
import vignette4 from './vignettes/vignette-4.json';
import vignette5 from './vignettes/vignette-5.json';
import vignette6 from './vignettes/vignette-6.json';
import vignette7 from './vignettes/vignette-7.json';

/** The seven assignment vignettes. The files are their only source (CFC-030). */
export const VIGNETTES = [
  vignette1,
  vignette2,
  vignette3,
  vignette4,
  vignette5,
  vignette6,
  vignette7,
] as readonly CaseFile[];

/** A fresh copy of a vignette's records. */
export function vignetteRecords(number: number): CaseRecord[] {
  return caseRecords(VIGNETTES[number - 1]);
}
