import type { SubjectKey } from '../model/case';
import type { InputDefinition } from '../model/input-catalog';
import {
  OTHER_INFORMATION_KEY,
  PROGESTERONE_KEY,
  TRYING_DURATION_KEY,
} from '../model/input-catalog';
import { isRequired } from '../model/required-age';

/**
 * What this version does with a record that it does not use to evaluate causes (Section 25.3). I1 to
 * I3 replace W1, W5 and W7 for the inputs they name (guided input amendment, Section 8).
 */
export const I1 = 'For information only. This version does not use it to evaluate possible causes.';
export const I2 =
  'For information only. It can list a related cause, but does not support or exclude one.';
export const I3 =
  'What this result says is for information only and is not evaluated. A recorded result counts as an answer to the question about an ovulation assessment.';
export const W2 =
  'It can lead to a question about the male partner’s semen analysis. It does not support or exclude a cause.';
export const W3 =
  'Recorded. It is one reason for the question about the male partner’s semen analysis. It does not support or exclude a cause.';
export const W4 =
  'Recorded. It did not lead to a question in this assessment. It does not support or exclude a cause.';
export const W5 =
  'Recorded, but this version cannot evaluate it. This does not show whether it is normal or abnormal.';
export const W6 = 'Recorded, but nothing was evaluated from it in this assessment.';
export const W8 =
  'Recorded in your own words. This version does not use it to evaluate possible causes.';

const LISTS_A_CAUSE: readonly string[] = ['context.bmi', 'context.weight_change'];
const NEVER_EVALUATED: readonly string[] = [
  ...LISTS_A_CAUSE,
  'context.reported_diet_exercise_training',
];

/**
 * The text for an input that is information only for this partner, whatever is entered. The age of
 * the Female partner has none, because it decides which PCOS criteria apply.
 */
export function informationOnly(input: InputDefinition, subject: SubjectKey): string {
  if (isRequired(input.key, subject) || input.key === TRYING_DURATION_KEY) return '';
  if (input.key === OTHER_INFORMATION_KEY) return W8;
  if (input.key === PROGESTERONE_KEY) return I3;
  if (LISTS_A_CAUSE.includes(input.key) && subject === 'female') return I2;
  return !input.mapped || NEVER_EVALUATED.includes(input.key) ? I1 : '';
}
