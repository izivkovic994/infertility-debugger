/**
 * Presentation data for the approved clinical inputs (frontend specification, Section 16).
 * It supplies wording and grouping only. The mapping catalog named here stays authoritative
 * for keys, scopes and mappings; `input-catalog.spec.ts` fails when the two differ.
 */
export const MAPPING_CATALOG_VERSION = '4.0.0';

export type InputScope = 'PERSON' | 'SPECIMEN_PROVIDER' | 'COUPLE' | 'ANY';
/** Where the input is offered. It is presentation only and is not part of the mapping catalog. */
export type InputSection = 'FEMALE' | 'MALE' | 'EITHER_PERSON' | 'COUPLE' | 'ANY';
/** The form of the structured answer, as in the value rules of the backend. */
export type EntryKind = 'state' | 'number' | 'laboratory' | 'choice' | 'cycle' | 'text';
export type Wording = 'finding' | 'morphology' | 'result' | 'information' | 'pregnancy';

export interface InputDefinition {
  readonly key: string;
  readonly group: string;
  readonly name: string;
  readonly description: string;
  readonly searchTerms: readonly string[];
  readonly scope: InputScope;
  readonly section: InputSection;
  readonly entry: EntryKind;
  /** Offers Low, Normal or Raised (Section 20.1). Other choices are in `classificationOptions`. */
  readonly classifiable: boolean;
  readonly wording: Wording;
  /** Offers the state NEGATIVE (Section 19). */
  readonly allowsNegative: boolean;
  readonly mapped: boolean;
  /** The graph node of an investigation, as the backend names it. Only investigations have one. */
  readonly graphNode?: string;
}

export const OTHER_INFORMATION_KEY = 'other.information';
export const TRYING_DURATION_KEY = 'couple.trying_duration';
export const PROGESTERONE_KEY = 'lab.progesterone_result';

export const INPUTS: readonly InputDefinition[] = [
  {
    key: 'history.menstrual_pattern',
    group: 'History',
    name: 'Menstrual pattern',
    description:
      'Reported cycle regularity, cycle length, absence of periods, or bleeding pattern.',
    searchTerms: [
      'periods',
      'menstrual cycle',
      'cycle length',
      'irregular periods',
      'no period',
      'heavy periods',
    ],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'cycle',
    classifiable: false,
    wording: 'information',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'history.chlamydia_treatment',
    group: 'History',
    name: 'Chlamydia treatment',
    description: 'Reported history of treatment for chlamydia.',
    searchTerms: ['chlamydia', 'treated for chlamydia'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'state',
    classifiable: false,
    wording: 'finding',
    allowsNegative: true,
    mapped: true,
  },
  {
    key: 'history.ectopic_pregnancy',
    group: 'History',
    name: 'Ectopic pregnancy',
    description: 'Reported history of ectopic pregnancy.',
    searchTerms: ['ectopic'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'finding',
    allowsNegative: true,
    mapped: true,
  },
  {
    key: 'symptom.dysmenorrhea',
    group: 'Symptoms and signs',
    name: 'Painful periods (dysmenorrhea)',
    description: 'Reported painful menstruation.',
    searchTerms: ['period pain', 'dysmenorrhea', 'dysmenorrhoea', 'painful menstruation'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'finding',
    allowsNegative: true,
    mapped: true,
  },
  {
    key: 'symptom.deep_dyspareunia',
    group: 'Symptoms and signs',
    name: 'Deep pain during intercourse (deep dyspareunia)',
    description: 'Reported deep pain with intercourse.',
    searchTerms: ['deep dyspareunia', 'pain during intercourse', 'painful intercourse'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'finding',
    allowsNegative: true,
    mapped: true,
  },
  {
    key: 'symptom.galactorrhea',
    group: 'Symptoms and signs',
    name: 'Milky nipple discharge (galactorrhea)',
    description: 'Reported galactorrhea.',
    searchTerms: ['galactorrhea', 'galactorrhoea', 'nipple discharge', 'milky discharge'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'state',
    classifiable: false,
    wording: 'finding',
    allowsNegative: true,
    mapped: true,
  },
  {
    key: 'symptom.acne',
    group: 'Symptoms and signs',
    name: 'Acne',
    description: 'Reported acne.',
    searchTerms: ['acne'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'state',
    classifiable: false,
    wording: 'finding',
    allowsNegative: true,
    mapped: false,
  },
  {
    key: 'symptom.hirsutism',
    group: 'Symptoms and signs',
    name: 'Excess hair growth (hirsutism)',
    description: 'Reported hirsutism.',
    searchTerms: ['hirsutism', 'excess hair', 'hair growth'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'finding',
    allowsNegative: true,
    mapped: true,
  },
  {
    key: 'person.age',
    group: 'Background',
    name: 'Age',
    description: 'Reported age of this person.',
    searchTerms: ['age', 'years old'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'number',
    classifiable: false,
    wording: 'information',
    allowsNegative: false,
    mapped: false,
  },
  {
    key: 'couple.trying_duration',
    group: 'Background',
    name: 'Time trying to conceive',
    description: 'Reported time for which the couple has been trying to conceive.',
    searchTerms: ['trying', 'trying to conceive', 'duration'],
    scope: 'COUPLE',
    section: 'COUPLE',
    entry: 'number',
    classifiable: false,
    wording: 'information',
    allowsNegative: false,
    mapped: false,
  },
  {
    key: 'context.bmi',
    group: 'Background',
    name: 'BMI',
    description: 'Body mass index as reported. It is never calculated from a weight.',
    searchTerms: ['body mass index', 'weight'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'number',
    classifiable: false,
    wording: 'information',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'context.weight',
    group: 'Background',
    name: 'Weight',
    description: 'Reported body weight.',
    searchTerms: ['body weight', 'kilograms', 'pounds'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'number',
    classifiable: false,
    wording: 'information',
    allowsNegative: false,
    mapped: false,
  },
  {
    key: 'context.weight_change',
    group: 'Background',
    name: 'Weight change',
    description: 'Reported loss or gain of weight, or a stable weight.',
    searchTerms: ['weight gain', 'weight loss', 'weight history'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'choice',
    classifiable: false,
    wording: 'information',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'context.reported_diet_exercise_training',
    group: 'Background',
    name: 'Diet, exercise and training',
    description: 'Reported dietary intake and exercise or training.',
    searchTerms: ['diet', 'exercise', 'training', 'running', 'sport'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'text',
    classifiable: false,
    wording: 'information',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'lab.lh_result',
    group: 'Laboratory results',
    name: 'LH result',
    description: 'Reported luteinizing hormone result.',
    searchTerms: ['LH', 'luteinizing hormone', 'luteinising hormone'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'laboratory',
    classifiable: true,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'lab.fsh_result',
    group: 'Laboratory results',
    name: 'FSH result',
    description: 'Reported follicle-stimulating hormone result.',
    searchTerms: ['FSH', 'follicle-stimulating hormone'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'laboratory',
    classifiable: true,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'lab.estradiol_result',
    group: 'Laboratory results',
    name: 'Estradiol result',
    description: 'Reported estradiol result.',
    searchTerms: ['estradiol', 'oestradiol', 'E2'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'laboratory',
    classifiable: true,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'lab.amh_result',
    group: 'Laboratory results',
    name: 'AMH result',
    description: 'Reported anti-Müllerian hormone result.',
    searchTerms: ['AMH', 'anti-Müllerian hormone', 'anti-Mullerian hormone'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'laboratory',
    classifiable: true,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'lab.prolactin_result',
    group: 'Laboratory results',
    name: 'Prolactin result',
    description: 'Reported prolactin result.',
    searchTerms: ['prolactin', 'PRL'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'laboratory',
    classifiable: true,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'lab.tsh_result',
    group: 'Laboratory results',
    name: 'TSH result',
    description: 'Reported thyroid-stimulating hormone result.',
    searchTerms: ['TSH', 'thyroid-stimulating hormone'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'laboratory',
    classifiable: true,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'lab.testosterone_result',
    group: 'Laboratory results',
    name: 'Testosterone result',
    description: 'Reported testosterone result.',
    searchTerms: ['testosterone', 'total testosterone'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'laboratory',
    classifiable: true,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'lab.progesterone_result',
    group: 'Laboratory results',
    name: 'Progesterone result',
    description: 'Reported progesterone result.',
    searchTerms: ['progesterone', 'mid-luteal progesterone'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'laboratory',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: false,
  },
  {
    key: 'test.pregnancy_result',
    group: 'Other results',
    name: 'Pregnancy test result',
    description: 'Reported result of a pregnancy test for this person.',
    searchTerms: ['pregnancy test'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'pregnancy',
    allowsNegative: true,
    mapped: false,
  },
  {
    key: 'assessment.antral_follicle_count',
    group: 'Other results',
    name: 'Antral follicle count',
    description: 'Reported antral follicle count.',
    searchTerms: ['AFC', 'antral follicles', 'follicle count'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'number',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: false,
  },
  {
    key: 'imaging.pcom_report',
    group: 'Imaging reports',
    name: 'Polycystic ovarian morphology',
    description:
      'Imaging report about polycystic ovarian morphology. This is an imaging finding, not a diagnosis of PCOS.',
    searchTerms: ['PCOM', 'polycystic ovarian morphology', 'polycystic ovaries'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'morphology',
    allowsNegative: true,
    mapped: true,
  },
  {
    key: 'imaging.uterine_structural_report',
    group: 'Imaging reports',
    name: 'Uterine structural findings',
    description: 'Reported structural findings on imaging of the uterus.',
    searchTerms: ['uterus', 'uterine', 'fibroid'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'choice',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'investigation.ovarian_reserve_assessment',
    graphNode: 'OVARIAN_RESERVE_ASSESSMENT',
    group: 'Investigations',
    name: 'Ovarian reserve assessment',
    description:
      'Record of an ovarian reserve assessment: whether it applies, was performed, and has a result.',
    searchTerms: ['ovarian reserve'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'investigation.ovulation_assessment',
    graphNode: 'OVULATION_ASSESSMENT',
    group: 'Investigations',
    name: 'Ovulation assessment',
    description:
      'Record of an ovulation assessment: whether it applies, was performed, and has a result.',
    searchTerms: ['ovulation'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'investigation.androgen_assessment',
    graphNode: 'ANDROGEN_ASSESSMENT',
    group: 'Investigations',
    name: 'Androgen assessment',
    description:
      'Record of a named androgen assessment: whether it applies, was performed, and has a result.',
    searchTerms: ['androgen', 'androgens'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'state',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'investigation.prolactin_measurement',
    graphNode: 'PROLACTIN_MEASUREMENT',
    group: 'Investigations',
    name: 'Prolactin measurement',
    description:
      'Record of a prolactin measurement as an investigation: whether it applies, was performed, and has a result.',
    searchTerms: ['prolactin measurement', 'prolactin test'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'state',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'investigation.thyroid_function_assessment',
    graphNode: 'THYROID_FUNCTION_ASSESSMENT',
    group: 'Investigations',
    name: 'Thyroid function assessment',
    description:
      'Record of a thyroid function assessment: whether it applies, was performed, and has a result.',
    searchTerms: ['thyroid', 'thyroid function', 'thyroid test'],
    scope: 'PERSON',
    section: 'EITHER_PERSON',
    entry: 'state',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'investigation.pelvic_ultrasound',
    graphNode: 'PELVIC_ULTRASOUND',
    group: 'Investigations',
    name: 'Pelvic ultrasound',
    description:
      'Record of a pelvic ultrasound: whether it applies, was performed, and has a result.',
    searchTerms: ['ultrasound', 'pelvic ultrasound', 'transvaginal ultrasound', 'TVUS'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'investigation.tubal_patency_assessment',
    graphNode: 'TUBAL_PATENCY_ASSESSMENT',
    group: 'Investigations',
    name: 'Tubal patency assessment',
    description:
      'Record of a tubal patency assessment: whether it applies, was performed, and has a result.',
    searchTerms: ['tubes', 'fallopian tubes', 'hysterosalpingography', 'HSG', 'HyCoSy'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'choice',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'investigation.semen_analysis',
    graphNode: 'SEMEN_ANALYSIS',
    group: 'Investigations',
    name: 'Semen analysis',
    description:
      'Record of a semen analysis for the person who provides the specimen: whether it applies, was performed, and has a result.',
    searchTerms: ['semen', 'sperm', 'semen analysis'],
    scope: 'SPECIMEN_PROVIDER',
    section: 'MALE',
    entry: 'choice',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'investigation.gonadotropin_measurement',
    graphNode: 'GONADOTROPIN_MEASUREMENT',
    group: 'Investigations',
    name: 'FSH and LH measurement',
    description:
      'Record of a blood test for FSH and LH: whether it applies, was performed, and has a result.',
    searchTerms: [
      'FSH',
      'LH',
      'gonadotropins',
      'follicle-stimulating hormone',
      'luteinizing hormone',
    ],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
  {
    key: 'investigation.hydroxyprogesterone_measurement',
    graphNode: 'HYDROXYPROGESTERONE_MEASUREMENT',
    group: 'Investigations',
    name: '17-hydroxyprogesterone measurement',
    description:
      'Record of a blood test for 17-hydroxyprogesterone: whether it applies, was performed, and has a result.',
    searchTerms: ['17-OH progesterone', '17-OHP', '17-hydroxyprogesterone'],
    scope: 'PERSON',
    section: 'FEMALE',
    entry: 'state',
    classifiable: false,
    wording: 'result',
    allowsNegative: false,
    mapped: true,
  },
];

export const OTHER_INFORMATION: InputDefinition = {
  key: OTHER_INFORMATION_KEY,
  group: 'Other information',
  name: 'Other information',
  description:
    'Anything that has no field of its own, in your own words. This version does not use it to evaluate possible causes.',
  searchTerms: [],
  scope: 'ANY',
  section: 'ANY',
  entry: 'text',
  classifiable: false,
  wording: 'information',
  allowsNegative: false,
  mapped: false,
};

const BY_KEY = new Map([...INPUTS, OTHER_INFORMATION].map((input) => [input.key, input]));

export function inputDefinition(key: string): InputDefinition {
  const definition = BY_KEY.get(key);
  if (!definition) throw new Error('Unknown clinical input');
  return definition;
}

/** The input for an investigation that the backend names by its graph node. */
export function investigationInput(graphNode: string): InputDefinition {
  const definition = INPUTS.find((input) => input.graphNode === graphNode);
  if (!definition) throw new Error('Unknown investigation');
  return definition;
}

export function isInvestigation(input: InputDefinition): boolean {
  return input.key.startsWith('investigation.');
}

/** A laboratory result or the pregnancy test, which is “Not tested” instead of “Not assessed”. */
export function isTest(input: InputDefinition): boolean {
  return input.key.startsWith('lab.') || input.wording === 'pregnancy';
}

/** Same order for every case; nothing is ranked or recommended. */
export function searchInputs(text: string): readonly InputDefinition[] {
  const query = text.trim().toLowerCase();
  if (!query) return INPUTS;
  return INPUTS.filter((input) =>
    [input.name, input.description, ...input.searchTerms].some((candidate) =>
      candidate.toLowerCase().includes(query),
    ),
  );
}
