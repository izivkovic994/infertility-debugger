/**
 * Writes the seven prepared requests of the vignette reports from the vignette files, which are
 * their only source (CFC-030): `npm run prepared-cases`. A test compares both.
 */
import { writeFileSync } from 'node:fs';

import { preparedRequest } from '../src/testing/requests';

for (let number = 1; number <= 7; number++) {
  writeFileSync(
    `../app-specification/vignette-assessments/cases/vignette-${number}.json`,
    `${JSON.stringify(preparedRequest(number), null, 2)}\n`,
  );
}
