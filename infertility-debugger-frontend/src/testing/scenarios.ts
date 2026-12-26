import type { CaseRecord, CurrentCase, RecordContent, SubjectKey } from '../app/model/case';
import { emptyContent } from '../app/model/case';
import { hasRequiredAge } from '../app/model/required-age';
import { vignetteRecords } from '../app/model/vignettes';
import { preparedRecords } from './prepared-cases';

const CASES: Readonly<Record<string, readonly CaseRecord[]>> = {
  ...Object.fromEntries(
    [1, 2, 3, 4, 5, 6, 7].map((number) => [`vignette-${number}`, vignetteRecords(number)]),
  ),
  'vignette-1-oligomenorrhea': change(1, 'history.menstrual_pattern', {
    classification: 'OLIGOMENORRHEA',
  }),
  'vignette-1-testosterone-unclassified': change(1, 'lab.testosterone_result', {
    classification: null,
  }),
  'vignette-2-amenorrhea': change(2, 'history.menstrual_pattern', { classification: 'AMENORRHEA' }),
  'vignette-4-semen-applicable': change(4, 'investigation.semen_analysis', {
    applicability: 'APPLICABLE',
  }),
  'vignette-5-tubal-applicable': [
    ...vignetteRecords(5),
    notPerformed('investigation.tubal_patency_assessment', 'APPLICABLE'),
  ],
  'vignette-7-ultrasound-applicable': [
    ...vignetteRecords(7),
    notPerformed('investigation.pelvic_ultrasound', 'APPLICABLE'),
  ],
  'vignette-7-ultrasound-unknown': [
    ...vignetteRecords(7),
    notPerformed('investigation.pelvic_ultrasound', 'UNKNOWN'),
  ],
  'vignette-7-both-applicable': [
    ...change(7, 'investigation.semen_analysis', { applicability: 'APPLICABLE' }),
    notPerformed('investigation.pelvic_ultrasound', 'APPLICABLE'),
  ],
  'vignette-7-ultrasound-performed': [
    ...vignetteRecords(7),
    ultrasound({ applicability: 'APPLICABLE', performance: 'PERFORMED' }),
  ],
  'vignette-7-ultrasound-performance-unknown': [
    ...vignetteRecords(7),
    ultrasound({ applicability: 'APPLICABLE', performance: 'UNKNOWN' }),
  ],
  'vignette-7-ultrasound-performance-unanswered': [
    ...vignetteRecords(7),
    ultrasound({ applicability: 'APPLICABLE' }),
  ],
  'vignette-7-ultrasound-not-applicable': [
    ...vignetteRecords(7),
    ultrasound({ state: 'NOT_APPLICABLE', applicability: 'KNOWN_NOT_APPLICABLE' }),
  ],
  'vignette-7-ultrasound-contradictory': [
    ...vignetteRecords(7),
    notPerformed('investigation.pelvic_ultrasound', 'APPLICABLE'),
    { ...ultrasound({ performance: 'PERFORMED' }), id: 'added-2' },
  ],
  // The result is in the investigation's own record, and performance stays unanswered (RS-41).
  'vignette-5-tubal-result': [
    ...vignetteRecords(5),
    record('added', 'investigation.tubal_patency_assessment', 'female', {
      state: 'POSITIVE',
      originalWording: 'tubes open',
    }),
  ],
  // The AMH result of vignette 4 is related to this investigation.
  'vignette-4-reserve-performed': [
    ...vignetteRecords(4),
    record('added', 'investigation.ovarian_reserve_assessment', 'female', {
      state: 'NOT_ASSESSED',
      applicability: 'APPLICABLE',
      performance: 'PERFORMED',
    }),
  ],
  'vignette-4-reserve-not-applicable': [
    ...vignetteRecords(4),
    record('added', 'investigation.ovarian_reserve_assessment', 'female', {
      state: 'NOT_APPLICABLE',
      applicability: 'KNOWN_NOT_APPLICABLE',
    }),
  ],
  // The result of vignette 6 leaves performance unanswered. No question is open (RS-42).
  'vignette-6-tubal-contradictory': [
    ...vignetteRecords(6),
    notPerformed('investigation.tubal_patency_assessment', null),
  ],
  'vignette-6-tubal-not-applicable': [
    ...vignetteRecords(6),
    record('added', 'investigation.tubal_patency_assessment', 'female', {
      state: 'NOT_APPLICABLE',
      applicability: 'KNOWN_NOT_APPLICABLE',
    }),
  ],
  'vignette-7-ultrasound-applicability-contradictory': [
    ...vignetteRecords(7),
    notPerformed('investigation.pelvic_ultrasound', 'APPLICABLE'),
    {
      ...ultrasound({ state: 'NOT_APPLICABLE', applicability: 'KNOWN_NOT_APPLICABLE' }),
      id: 'added-2',
    },
  ],
  'vignette-7-semen-contradictory': [
    ...vignetteRecords(7),
    record('added', 'investigation.semen_analysis', 'male', {
      state: 'NOT_ASSESSED',
      performance: 'PERFORMED',
    }),
  ],
  // Two records with different answers that do not contradict each other.
  'vignette-7-semen-two-records': [
    ...change(7, 'investigation.semen_analysis', { applicability: 'APPLICABLE' }),
    record('added', 'investigation.semen_analysis', 'male', {
      state: 'NOT_ASSESSED',
      applicability: 'UNKNOWN',
    }),
  ],
  'pain-absent': [record('a', 'symptom.dysmenorrhea', 'female', { state: 'NEGATIVE' })],
  'pain-conflicting': [
    record('a', 'symptom.dysmenorrhea', 'female', { state: 'POSITIVE' }),
    record('b', 'symptom.dysmenorrhea', 'female', { state: 'NEGATIVE' }),
  ],
  'states-without-finding': [
    record('a', 'symptom.dysmenorrhea', 'female', { state: 'UNKNOWN' }),
    record('b', 'symptom.deep_dyspareunia', 'female', { state: 'MISSING_NOT_RECORDED' }),
    record('c', 'symptom.galactorrhea', 'female', { state: 'NOT_ASSESSED' }),
    record('d', 'history.ectopic_pregnancy', 'female', { state: 'NOT_APPLICABLE' }),
  ],
  'prolactin-with-range': [
    record('a', 'lab.prolactin_result', 'female', {
      state: 'POSITIVE',
      entry: '5.20',
      unit: 'ng/mL',
      rangeLow: '1.0',
      rangeHigh: '4.0',
      rangeUnit: 'ng/mL',
      classification: 'RAISED',
    }),
  ],
  // Findings of both people, some of which apply to the female partner only.
  'both-partners': [
    record('a', 'history.menstrual_pattern', 'female', {
      state: 'POSITIVE',
      classification: 'AMENORRHEA',
    }),
    record('b', 'lab.lh_result', 'female', { state: 'POSITIVE', classification: 'LOW' }),
    record('c', 'lab.lh_result', 'male', { state: 'POSITIVE', classification: 'LOW' }),
    record('d', 'lab.testosterone_result', 'male', { state: 'POSITIVE', classification: 'RAISED' }),
    record('g', 'history.chlamydia_treatment', 'male', { state: 'POSITIVE' }),
    record('h', 'investigation.prolactin_measurement', 'female', {
      state: 'NOT_ASSESSED',
      applicability: 'APPLICABLE',
      performance: 'NOT_PERFORMED',
    }),
    record('i', 'lab.prolactin_result', 'male', { state: 'POSITIVE', classification: 'RAISED' }),
    record('e', 'investigation.semen_analysis', 'male', {
      state: 'NOT_ASSESSED',
      applicability: 'APPLICABLE',
      performance: 'NOT_PERFORMED',
    }),
    record('f', 'couple.trying_duration', 'couple', {
      state: 'POSITIVE',
      entry: '1',
      unit: 'years',
    }),
  ],
  empty: [],
  'only-couple': [
    record('a', 'couple.trying_duration', 'couple', {
      state: 'POSITIVE',
      entry: '1',
      unit: 'years',
    }),
  ],
  'only-male': [
    record('a', 'investigation.semen_analysis', 'male', {
      state: 'POSITIVE',
      originalWording: 'normal',
    }),
  ],
  // More negative findings, answers and unused records for the inventory test (amendment, Section 17).
  'all-negative': [
    'history.chlamydia_treatment',
    'history.ectopic_pregnancy',
    'symptom.dysmenorrhea',
    'symptom.deep_dyspareunia',
    'symptom.galactorrhea',
    'symptom.acne',
    'symptom.hirsutism',
    'test.pregnancy_result',
    'imaging.pcom_report',
  ].map((concept, index) => record(`n${index + 1}`, concept, 'female', { state: 'NEGATIVE' })),
  'results-normal': [
    ['lab.lh_result', '5.1'],
    ['lab.fsh_result', '6.2'],
    ['lab.estradiol_result', '150'],
    ['lab.amh_result', '2.4'],
    ['lab.prolactin_result', '11'],
    ['lab.testosterone_result', '1.1'],
  ].map(([concept, entry], index) =>
    record(`n${index + 1}`, concept, 'female', {
      state: 'POSITIVE',
      entry,
      classification: 'NORMAL',
    }),
  ),
  'answers-finding': [
    record('a', 'symptom.acne', 'female', { state: 'UNKNOWN' }),
    record('b', 'symptom.hirsutism', 'female', { state: 'MISSING_NOT_RECORDED' }),
    record('c', 'test.pregnancy_result', 'female', { state: 'NOT_ASSESSED' }),
    record('d', 'imaging.pcom_report', 'female', { state: 'NOT_APPLICABLE' }),
    record('e', 'person.age', 'male', { state: 'UNKNOWN' }),
    record('f', 'couple.trying_duration', 'couple', { state: 'UNKNOWN' }),
  ],
  'answers-result': [
    record('a', 'lab.tsh_result', 'female', { state: 'UNKNOWN' }),
    record('b', 'lab.fsh_result', 'female', { state: 'MISSING_NOT_RECORDED' }),
    record('c', 'lab.amh_result', 'female', { state: 'NOT_ASSESSED' }),
    record('d', 'lab.progesterone_result', 'female', { state: 'NOT_APPLICABLE' }),
  ],
  'answers-investigation': [
    record('a', 'investigation.pelvic_ultrasound', 'female', {
      state: 'UNKNOWN',
      applicability: 'UNKNOWN',
      performance: 'UNKNOWN',
    }),
    record('b', 'investigation.tubal_patency_assessment', 'female', {
      state: 'MISSING_NOT_RECORDED',
      applicability: 'APPLICABLE',
      performance: 'PERFORMED',
      availability: 'NO_RESULT_RECORD',
    }),
    record('c', 'investigation.ovulation_assessment', 'female', {
      state: 'NOT_ASSESSED',
      performance: 'NOT_PERFORMED',
    }),
    record('d', 'investigation.semen_analysis', 'male', {
      state: 'NOT_APPLICABLE',
      applicability: 'KNOWN_NOT_APPLICABLE',
    }),
  ],
  'male-not-used': [
    record('a', 'lab.lh_result', 'male', { state: 'POSITIVE', classification: 'LOW' }),
    record('b', 'lab.testosterone_result', 'male', {
      state: 'POSITIVE',
      entry: '9.8',
      classification: 'RAISED',
    }),
    record('c', 'history.chlamydia_treatment', 'male', { state: 'POSITIVE' }),
    record('d', 'symptom.acne', 'male', { state: 'NEGATIVE' }),
  ],
  'menstrual-regular': [
    record('a', 'history.menstrual_pattern', 'female', {
      state: 'POSITIVE',
      originalWording: 'every 28 days',
      classification: 'REGULAR',
    }),
  ],
  'number-without-unit': [
    record('a', 'lab.fsh_result', 'female', { state: 'POSITIVE', entry: '8.5' }),
    record('b', 'person.age', 'female', { state: 'POSITIVE', entry: '34' }),
  ],
  // Two records with the same content both stay (FCI-093), beside one that differs.
  'identical-records': [
    record('a', 'symptom.acne', 'female', { state: 'NEGATIVE' }),
    record('b', 'symptom.acne', 'female', { state: 'NEGATIVE' }),
    record('c', 'symptom.acne', 'female', { state: 'POSITIVE' }),
  ],
  // The prepared cases, with the note about the menstrual classification.
  'prepared-1': preparedRecords('prepared-1'),
  'prepared-2': preparedRecords('prepared-2'),
  // Milky discharge without a prolactin result, with each answer about the measurement.
  galactorrhea: [galactorrhea()],
  'galactorrhea-measurement-unknown': [
    galactorrhea(),
    prolactin({ applicability: 'UNKNOWN', performance: 'UNKNOWN' }),
  ],
  'galactorrhea-measurement-not-performed': [
    galactorrhea(),
    prolactin({ performance: 'NOT_PERFORMED' }),
  ],
  'galactorrhea-measurement-performed': [galactorrhea(), prolactin({ performance: 'PERFORMED' })],
  'galactorrhea-measurement-not-applicable': [
    galactorrhea(),
    prolactin({ state: 'NOT_APPLICABLE', applicability: 'KNOWN_NOT_APPLICABLE' }),
  ],
  'galactorrhea-measurement-contradictory': [
    galactorrhea(),
    prolactin({ performance: 'PERFORMED' }),
    { ...prolactin({ performance: 'NOT_PERFORMED' }), id: 'added-2' },
  ],
  'galactorrhea-with-result': [
    galactorrhea(),
    record('b', 'lab.prolactin_result', 'female', {
      state: 'POSITIVE',
      entry: '11',
      classification: 'NORMAL',
    }),
  ],
  // Only one of the two results of the FSH and LH measurement is recorded.
  'irregular-fsh-only': [
    record('a', 'history.menstrual_pattern', 'female', {
      state: 'POSITIVE',
      classification: 'IRREGULAR',
    }),
    record('b', 'lab.fsh_result', 'female', {
      state: 'POSITIVE',
      entry: '6.2',
      classification: 'NORMAL',
    }),
  ],
  // PCOS on both sides of the age limit, and with features that are present, absent or unknown.
  'pcos-17-androgen-ovaries': [requiredAt('17'), hirsutism(), testosterone('RAISED'), ovaries()],
  'pcos-18-androgen-ovaries': [requiredAt('18'), hirsutism(), testosterone('RAISED'), ovaries()],
  'pcos-17-androgen-ovulatory': [
    requiredAt('17'),
    hirsutism(),
    periods('OLIGOMENORRHEA'),
    ovaries(),
  ],
  'pcos-not-met': [
    hirsutism('NEGATIVE'),
    testosterone('NORMAL'),
    ovaries('NEGATIVE'),
    periods('AMENORRHEA'),
  ],
  'pcos-unknown-features': [hirsutism('UNKNOWN'), ovaries('UNKNOWN'), periods('AMENORRHEA')],
  'vignette-3-tsh-raised': [
    ...vignetteRecords(3),
    result('lab.tsh_result', { originalWording: 'raised', classification: 'RAISED' }),
  ],
  'vignette-5-tubal-blocked': [...vignetteRecords(5), tubes('BOTH_SIDES_BLOCKED')],
  'vignette-5-tubal-open': [...vignetteRecords(5), tubes('OPEN')],
  // Two investigations that are not suggested, and nothing else shows their records.
  'two-performed': [
    galactorrhea(),
    ...['investigation.prolactin_measurement', 'investigation.thyroid_function_assessment'].map(
      (concept) =>
        record(concept, concept, 'female', {
          state: 'NOT_ASSESSED',
          applicability: 'APPLICABLE',
          performance: 'PERFORMED',
        }),
    ),
  ],
  // Unclear is a choice too, so the entry no longer needs a classification.
  'vignette-7-tubal-unclear': change(7, 'investigation.tubal_patency_assessment', {
    classification: 'UNCLEAR',
  }),
  'vignette-7-semen-outside': change(7, 'investigation.semen_analysis', {
    state: 'POSITIVE',
    originalWording: 'reported below the WHO values',
    performance: 'PERFORMED',
    classification: 'OUTSIDE_WHO_REFERENCE',
  }),
  // FSH completes the condition of estradiol, which is not met here. LH supports the cause.
  'fsh-beside-estradiol': [
    periods('AMENORRHEA'),
    result('lab.lh_result', { originalWording: 'low', classification: 'LOW' }),
    result('lab.estradiol_result', { originalWording: 'as reported', classification: 'NORMAL' }),
    result('lab.fsh_result', { originalWording: 'as reported' }),
  ],
  // A feature that only the comparison with the entered range settles.
  'pcos-testosterone-within-range': [
    hirsutism('NEGATIVE'),
    result('lab.testosterone_result', {
      entry: '1.0',
      unit: 'nmol/L',
      rangeLow: '0.4',
      rangeHigh: '2.0',
    }),
    periods('AMENORRHEA'),
  ],
  // A range comparison that is used, one that differs from the classification, and a single limit.
  'range-used': [
    result('lab.tsh_result', { entry: '5.20', unit: 'mIU/L', rangeLow: '0.4', rangeHigh: '4.0' }),
    galactorrhea(),
  ],
  'range-differs': [
    galactorrhea(),
    result('lab.prolactin_result', {
      entry: '31',
      unit: 'ng/mL',
      rangeLow: '5',
      rangeHigh: '25',
      classification: 'NORMAL',
    }),
  ],
  'range-one-limit': [
    result('lab.prolactin_result', { entry: '20', unit: 'ng/mL', rangeHigh: '25' }),
  ],
  // The same ultrasound is withheld for the ovaries and suggested for endometriosis.
  'vignette-2-amenorrhea-dysmenorrhea': [
    ...change(2, 'history.menstrual_pattern', { classification: 'AMENORRHEA' }),
    record('added', 'symptom.dysmenorrhea', 'female', { state: 'POSITIVE' }),
  ],
};

/**
 * Cases whose backend responses are stored in `responses/`. Refresh them with `npm run fixtures`.
 * No case is assessed without the age of the Female partner (FWF-092), so each one has it.
 */
export const SCENARIOS: Readonly<Record<string, readonly CaseRecord[]>> = Object.fromEntries(
  Object.entries(CASES).map(([name, records]) => [
    name,
    hasRequiredAge(records) ? records : [{ ...requiredAge(), id: 'age' }, ...records],
  ]),
);

export function record(
  id: string,
  concept: string,
  subject: SubjectKey,
  content: Partial<RecordContent>,
): CaseRecord {
  return { ...emptyContent(), origin: 'PATIENT_REPORTED', ...content, id, concept, subject };
}

/** The one input without which no assessment is sent (FWF-092). */
export function requiredAge(entry = '30'): Omit<CaseRecord, 'id'> {
  const { id: _, ...age } = record('', 'person.age', 'female', { state: 'POSITIVE', entry });
  return age;
}

export function scenarioCase(name: string): CurrentCase {
  return { caseId: `fixture-${name}`, records: SCENARIOS[name] };
}

function change(vignette: number, concept: string, content: Partial<RecordContent>): CaseRecord[] {
  return vignetteRecords(vignette).map((item) =>
    item.concept === concept ? { ...item, ...content } : item,
  );
}

function ultrasound(content: Partial<RecordContent>): CaseRecord {
  return record('added', 'investigation.pelvic_ultrasound', 'female', {
    state: 'NOT_ASSESSED',
    ...content,
  });
}

function notPerformed(concept: string, applicability: CaseRecord['applicability']): CaseRecord {
  return record('added', concept, 'female', {
    state: 'NOT_ASSESSED',
    applicability,
    performance: 'NOT_PERFORMED',
  });
}

function galactorrhea(): CaseRecord {
  return record('a', 'symptom.galactorrhea', 'female', { state: 'POSITIVE' });
}

function result(concept: string, content: Partial<RecordContent>): CaseRecord {
  return record(concept, concept, 'female', { state: 'POSITIVE', ...content });
}

function testosterone(classification: string): CaseRecord {
  return result('lab.testosterone_result', { originalWording: 'as reported', classification });
}

function periods(classification: string): CaseRecord {
  return result('history.menstrual_pattern', { originalWording: 'as reported', classification });
}

function hirsutism(state: CaseRecord['state'] = 'POSITIVE'): CaseRecord {
  return result('symptom.hirsutism', { state });
}

function ovaries(state: CaseRecord['state'] = 'POSITIVE'): CaseRecord {
  return result('imaging.pcom_report', { state });
}

function requiredAt(age: string): CaseRecord {
  return { ...requiredAge(age), id: 'age' };
}

function tubes(classification: string): CaseRecord {
  return record('added', 'investigation.tubal_patency_assessment', 'female', {
    state: 'POSITIVE',
    originalWording: 'as reported',
    performance: 'PERFORMED',
    classification,
  });
}

function prolactin(content: Partial<RecordContent>): CaseRecord {
  return record('added', 'investigation.prolactin_measurement', 'female', {
    state: 'NOT_ASSESSED',
    ...content,
  });
}
