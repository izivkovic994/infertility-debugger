import type { CaseRecord, RecordContent, SubjectKey } from './case';
import { emptyContent } from './case';

/** The seven assignment vignettes exactly as represented in Section 26 of the frontend specification. */
export interface VignetteFact extends Partial<RecordContent> {
  readonly concept: string;
  /** `female` is the woman the vignette describes and `male` is her partner. */
  readonly subject: SubjectKey;
}

export const VIGNETTES: readonly (readonly VignetteFact[])[] = [
  [
    { concept: 'person.age', subject: 'female', state: 'POSITIVE', entry: '29' },
    { concept: 'couple.trying_duration', subject: 'couple', state: 'POSITIVE', entry: '14 months' },
    {
      concept: 'history.menstrual_pattern',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'Periods every 35 to 60 days',
    },
    { concept: 'symptom.acne', subject: 'female', state: 'POSITIVE' },
    {
      concept: 'symptom.hirsutism',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'excess hair growth',
    },
    { concept: 'context.body_weight', subject: 'female', state: 'POSITIVE', entry: 'BMI 31' },
    {
      concept: 'investigation.semen_analysis',
      subject: 'male',
      state: 'POSITIVE',
      entry: 'normal',
    },
    {
      concept: 'imaging.pcom_report',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'polycystic ovarian morphology in both ovaries',
      context: 'Transvaginal ultrasound',
    },
    {
      concept: 'lab.testosterone_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'raised',
      classification: 'RAISED',
      context: 'Total testosterone',
    },
    {
      concept: 'other.information',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'No other blood tests yet',
    },
  ],
  [
    { concept: 'person.age', subject: 'female', state: 'POSITIVE', entry: '24' },
    { concept: 'couple.trying_duration', subject: 'couple', state: 'POSITIVE', entry: '12 months' },
    {
      concept: 'history.menstrual_pattern',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'No period for 8 months',
    },
    {
      concept: 'context.reported_diet_exercise_training',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'runs about 70 km a week',
    },
    { concept: 'context.body_weight', subject: 'female', state: 'POSITIVE', entry: 'BMI 18' },
    {
      concept: 'investigation.semen_analysis',
      subject: 'male',
      state: 'POSITIVE',
      entry: 'normal',
    },
    { concept: 'test.pregnancy_result', subject: 'female', state: 'NEGATIVE', entry: 'negative' },
    {
      concept: 'lab.lh_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'low',
      classification: 'LOW',
    },
    {
      concept: 'lab.fsh_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'low',
      classification: 'LOW',
    },
    {
      concept: 'lab.estradiol_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'low',
      classification: 'LOW',
    },
    {
      concept: 'lab.prolactin_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'normal',
      classification: 'NORMAL',
    },
    { concept: 'lab.tsh_result', subject: 'female', state: 'POSITIVE', entry: 'normal' },
  ],
  [
    { concept: 'person.age', subject: 'female', state: 'POSITIVE', entry: '32' },
    { concept: 'couple.trying_duration', subject: 'couple', state: 'POSITIVE', entry: '18 months' },
    {
      concept: 'history.menstrual_pattern',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'Irregular periods for a year',
    },
    {
      concept: 'symptom.galactorrhea',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'milky nipple discharge',
    },
    { concept: 'other.information', subject: 'female', state: 'POSITIVE', entry: 'tired' },
    {
      concept: 'context.body_weight',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'gaining weight',
    },
    {
      concept: 'other.information',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'often feels cold',
    },
    {
      concept: 'investigation.semen_analysis',
      subject: 'male',
      state: 'POSITIVE',
      entry: 'normal',
    },
    {
      concept: 'lab.prolactin_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'mildly raised',
      classification: 'RAISED',
    },
    {
      concept: 'other.information',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'No other blood tests yet',
    },
  ],
  [
    { concept: 'person.age', subject: 'female', state: 'POSITIVE', entry: '38' },
    { concept: 'couple.trying_duration', subject: 'couple', state: 'POSITIVE', entry: '7 months' },
    {
      concept: 'history.menstrual_pattern',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'Regular cycles, shortened from 29 to 24 days over two years',
    },
    {
      concept: 'investigation.semen_analysis',
      subject: 'male',
      state: 'NOT_ASSESSED',
      performance: 'NOT_PERFORMED',
      context: 'Partner not yet tested',
    },
    {
      concept: 'lab.amh_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'low for her age',
      classification: 'LOW',
    },
    {
      concept: 'lab.fsh_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'raised',
      classification: 'RAISED',
      context: 'Cycle day 3',
    },
    {
      concept: 'assessment.antral_follicle_count',
      subject: 'female',
      state: 'POSITIVE',
      entry: '4',
    },
  ],
  [
    { concept: 'person.age', subject: 'female', state: 'POSITIVE', entry: '31' },
    { concept: 'couple.trying_duration', subject: 'couple', state: 'POSITIVE', entry: '2 years' },
    {
      concept: 'history.menstrual_pattern',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'Regular 28-day cycles',
    },
    {
      concept: 'history.chlamydia_treatment',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'at 22',
    },
    { concept: 'history.ectopic_pregnancy', subject: 'female', state: 'POSITIVE', entry: 'at 27' },
    {
      concept: 'investigation.semen_analysis',
      subject: 'male',
      state: 'POSITIVE',
      entry: 'normal',
    },
    {
      concept: 'lab.progesterone_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'confirms ovulation',
      context: 'Mid-luteal',
    },
  ],
  [
    { concept: 'person.age', subject: 'female', state: 'POSITIVE', entry: '34' },
    { concept: 'couple.trying_duration', subject: 'couple', state: 'POSITIVE', entry: '15 months' },
    {
      concept: 'history.menstrual_pattern',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'Regular 28-day cycles; heavy periods for 2 years',
    },
    {
      concept: 'investigation.semen_analysis',
      subject: 'male',
      state: 'POSITIVE',
      entry: 'normal',
    },
    {
      concept: 'lab.progesterone_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'confirms ovulation',
      context: 'Mid-luteal',
    },
    {
      concept: 'investigation.tubal_patency_assessment',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'tubes open',
      context: 'Hysterosalpingography',
    },
    {
      concept: 'imaging.uterine_structural_report',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'a 3 cm fibroid bulging into the uterine cavity',
      context: 'Transvaginal ultrasound',
    },
  ],
  [
    { concept: 'person.age', subject: 'female', state: 'POSITIVE', entry: '33' },
    { concept: 'couple.trying_duration', subject: 'couple', state: 'POSITIVE', entry: '16 months' },
    {
      concept: 'history.menstrual_pattern',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'Regular cycles',
    },
    { concept: 'symptom.dysmenorrhea', subject: 'female', state: 'POSITIVE', entry: 'severe' },
    {
      concept: 'symptom.deep_dyspareunia',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'deep pain during intercourse',
    },
    {
      concept: 'investigation.semen_analysis',
      subject: 'male',
      state: 'NOT_ASSESSED',
      performance: 'NOT_PERFORMED',
      context: 'Partner not yet tested',
    },
    {
      concept: 'lab.progesterone_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'confirms ovulation',
      context: 'Mid-luteal',
    },
    {
      concept: 'lab.amh_result',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'normal',
      classification: 'NORMAL',
    },
    {
      concept: 'investigation.tubal_patency_assessment',
      subject: 'female',
      state: 'POSITIVE',
      entry: 'tubes open',
      context: 'Contrast ultrasound (HyCoSy)',
    },
  ],
];

/** A fresh copy of a vignette's records. The source does not say who reported each fact. */
export function vignetteRecords(number: number): CaseRecord[] {
  return VIGNETTES[number - 1].map((fact, index) => ({
    ...emptyContent(),
    origin: 'UNRESOLVED',
    ...fact,
    id: `r${index + 1}`,
  }));
}
