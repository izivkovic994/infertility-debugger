// The seven assignment vignettes and what the application must show for them. Written from the
// approved documents, never from the output of the application:
//   facts      frontend specification, Section 26 (the wording of the assignment)
//   results    frontend specification, Section 44.4, and the tables of TASK-064 in tasks.md
//   records    the condition of each named relationship in the approved graph
//   sources    amendment, Sections 3 and 6.3, and the evidence of the named relationships
// A result that differs is a finding to investigate. Do not adapt these values to the application.

const F = 'Female partner';
const M = 'Male partner';
const C = 'Couple';
/** One stated fact: person, input as named in the form, its key, and what the doctor enters. */
const fact = (person, input, key, content) => ({ person, input, key, ...content });
const age = (entry) => fact(F, 'Age', 'person.age', { entry });
const trying = (entry, unit) =>
  fact(C, 'Time trying to conceive', 'couple.trying_duration', { entry, unit });
const periods = (entry) => fact(F, 'Menstrual pattern', 'history.menstrual_pattern', { entry });
const semen = (content) => fact(M, 'Semen analysis', 'investigation.semen_analysis', content);
const other = (entry) => fact(F, 'Other information', 'other.information', { entry });
const weight = (entry) =>
  fact(F, 'Body weight, BMI or weight history', 'context.body_weight', { entry });
const lab = (name, entry, classification, context) =>
  fact(F, `${name} result`, `lab.${name.toLowerCase()}_result`, { entry, classification, context });
const notTested = semen({ performance: 'Not performed', context: 'Partner not yet tested' });
const ovulated = lab('Progesterone', 'confirms ovulation', undefined, 'Mid-luteal');
const tubes = (context) =>
  fact(F, 'Tubal patency assessment', 'investigation.tubal_patency_assessment', {
    entry: 'tubes open',
    context,
  });

export const NAMES = {
  pcos: 'Polycystic ovary syndrome (PCOS)',
  fha: 'Functional hypothalamic amenorrhea (FHA)',
  thyroid: 'Thyroid dysfunction',
  prolactin: 'Hyperprolactinemia',
  reserve: 'Diminished ovarian reserve',
  endometriosis: 'Endometriosis',
  tubal: 'Tubal factor infertility',
  uterine: 'Uterine factor infertility',
  male: 'Male-factor infertility',
  ovulatory: 'Ovulatory dysfunction',
};
const N = NAMES;

/** An investigation: its status, what the card must say, and where the source stands. */
const NO_RECORD = 'No record of this investigation.';
const suggested = (name, source, page, says = [NO_RECORD]) => ({
  name,
  status: 'Outstanding',
  says,
  source: [source, page],
});
export const hydroxyprogesterone = suggested(
  '17-hydroxyprogesterone measurement',
  'SRC-003',
  'PDF p. 4',
);
export const gonadotropins = suggested('FSH and LH measurement', 'SRC-002', 'PDF p. 27');
export const ovulation = suggested('Ovulation assessment', 'SRC-002', 'PDF p. 26');
export const prolactinTest = suggested('Prolactin measurement', 'SRC-003', 'PDF p. 4');
/** Relevant because of a cause that the graph lists for another one, which has its own passage. */
const listed = (name, page, because) => ({ ...suggested(name, 'SRC-003', page), because });
export const thyroidTest = listed('Thyroid function assessment', 'PDF p. 4', [
  'SRC-011',
  'PDF p. 4',
]);
const ultrasound = suggested('Pelvic ultrasound', 'SRC-008', 'PDF p. 29');
const tubalTest = suggested('Tubal patency assessment', 'SRC-006', 'PDF p. 8');
export const semenTest = (...says) => suggested('Semen analysis', 'SRC-004', 'PDF p. 2', says);
const semenNotDone = semenTest('Recorded as not performed.');
export const known = (name, status, ...says) => ({ name, status, says });
const withheld = (name) => ({
  name,
  status: 'Withheld',
  says: ['Not suggested while', 'FSH', 'estradiol', 'This does not exclude PCOS'],
  source: ['SRC-003', 'PDF p. 4'],
});
const reserveKnown = known('Ovarian reserve assessment', 'Result recorded', 'AMH');

/** An entry that needs a classification, and the causes and findings it concerns. */
const periodsOpen = ['Menstrual pattern', 'PCOS', N.ovulatory];
const semenOpen = ['Semen analysis', N.male];
const tubesOpen = ['Tubal patency assessment', N.tubal];
const uterusOpen = ['Uterine structural findings', N.uterine];
const tshOpen = ['TSH result', N.thyroid];

/** The parts of the basic work-up without a record (amendment, Section 6.2). */
const O = 'ovulation';
const T = 'tubal patency';
const U = 'pelvic ultrasound';

const androgenExcess = 'Androgen excess';
const pcosFeatures = (count, present, open) => ({ name: N.pcos, count, present, open });

const v1 = {
  supported: [
    [
      N.pcos,
      ['E014', 'E015', 'E017'],
      ['Testosterone result', 'Excess hair growth (hirsutism)', 'Polycystic ovarian morphology'],
    ],
  ],
  criterion: pcosFeatures(
    'Two of three features; two are required.',
    [androgenExcess, 'Polycystic ovarian morphology'],
    [N.ovulatory],
  ),
  investigations: [hydroxyprogesterone],
  classify: [periodsOpen, semenOpen],
  workup: [O, T],
};
const v2 = {
  supported: [],
  notYet: ['FHA', N.thyroid],
  classify: [['Menstrual pattern', 'PCOS', 'FHA', N.ovulatory], tshOpen, semenOpen],
  workup: [O, T, U],
};
const v3 = {
  supported: [
    [N.prolactin, ['E060', 'E068'], ['Milky nipple discharge (galactorrhea)', 'Prolactin result']],
  ],
  investigations: [thyroidTest],
  classify: [periodsOpen, semenOpen],
  workup: [O, T, U],
};
const v4 = {
  supported: [[N.reserve, ['E055'], ['AMH result']]],
  investigations: [reserveKnown],
  maleInvestigations: [semenNotDone],
  classify: [periodsOpen],
  workup: [O, T, U],
};
const v5 = {
  supported: [[N.tubal, ['E056', 'E057'], ['Chlamydia treatment', 'Ectopic pregnancy']]],
  causeSays: { [N.tubal]: ['Risk history only, not demonstrated tubal obstruction'] },
  investigations: [tubalTest],
  classify: [periodsOpen, semenOpen],
  workup: [T, U],
};
const v6 = {
  supported: [],
  notYet: [N.uterine],
  classify: [periodsOpen, uterusOpen, tubesOpen, semenOpen],
};
const v7 = {
  supported: [
    [
      N.endometriosis,
      ['E052', 'E053'],
      ['Painful periods (dysmenorrhea)', 'Deep pain during intercourse (deep dyspareunia)'],
    ],
  ],
  investigations: [ultrasound],
  maleInvestigations: [semenNotDone],
  classify: [periodsOpen, tubesOpen],
  workup: [U],
};
const without = (state, record) => state.classify.filter(([name]) => name !== record);
const classified = (state, changes = {}) => ({
  ...state,
  classify: without(state, 'Menstrual pattern'),
  ...changes,
});

export const VIGNETTES = [
  {
    facts: [
      age('29'),
      trying('14', 'months'),
      periods('Periods every 35 to 60 days'),
      fact(F, 'Acne', 'symptom.acne', { state: 'Present' }),
      fact(F, 'Excess hair growth (hirsutism)', 'symptom.hirsutism', {
        state: 'Present',
        entry: 'excess hair growth',
      }),
      weight('BMI 31'),
      semen({ entry: 'normal' }),
      fact(F, 'Polycystic ovarian morphology', 'imaging.pcom_report', {
        state: 'Present',
        entry: 'polycystic ovarian morphology in both ovaries',
        context: 'Transvaginal ultrasound',
      }),
      lab('Testosterone', 'raised', 'Raised', 'Total testosterone'),
      other('No other blood tests yet'),
    ],
    loaded: v1,
    answer: ['Menstrual pattern', 'Oligomenorrhea'],
    after: classified(v1, {
      supported: [
        [N.pcos, ['E014', 'E015', 'E016', 'E017'], [...v1.supported[0][2], 'Menstrual pattern']],
      ],
      criterion: pcosFeatures(
        'Three of three features; two are required.',
        [androgenExcess, 'Polycystic ovarian morphology', N.ovulatory],
        [],
      ),
      investigations: [
        hydroxyprogesterone,
        gonadotropins,
        {
          ...prolactinTest,
          source: ['SRC-011', 'PDF p. 2'],
          because: ['SRC-003', 'PDF p. 2'],
        },
        { ...thyroidTest, because: ['SRC-003', 'PDF p. 2'] },
      ],
      notes: ['NICE offers thyroid tests only with symptoms of thyroid disease'],
    }),
  },
  {
    facts: [
      age('24'),
      trying('12', 'months'),
      periods('No period for 8 months'),
      fact(F, 'Diet, exercise and training', 'context.reported_diet_exercise_training', {
        entry: 'runs about 70 km a week',
      }),
      weight('BMI 18'),
      semen({ entry: 'normal' }),
      fact(F, 'Pregnancy test result', 'test.pregnancy_result', {
        state: 'Negative',
        entry: 'negative',
      }),
      lab('LH', 'low', 'Low'),
      lab('FSH', 'low', 'Low'),
      lab('Estradiol', 'low', 'Low'),
      lab('Prolactin', 'normal', 'Normal'),
      lab('TSH', 'normal'),
    ],
    loaded: v2,
    answer: ['Menstrual pattern', 'Amenorrhea'],
    after: classified(v2, {
      // E011: low LH in recorded amenorrhea. E013: low estradiol with FSH that is not raised, also
      // in recorded amenorrhea. The support therefore rests on four records.
      supported: [
        [
          N.fha,
          ['E011', 'E013'],
          ['LH result', 'FSH result', 'Estradiol result', 'Menstrual pattern'],
        ],
      ],
      consider: [[N.pcos, ['E016'], ['Menstrual pattern']]],
      notYet: [N.thyroid],
      criterion: pcosFeatures(
        'One of three features; two are required.',
        [N.ovulatory],
        [androgenExcess, 'Polycystic ovarian morphology'],
      ),
      investigations: [
        known('FSH and LH measurement', 'Result recorded', 'FSH', 'LH'),
        known('Prolactin measurement', 'Result recorded', 'Prolactin'),
        known('Thyroid function assessment', 'Result recorded', 'TSH'),
        withheld('Androgen assessment'),
        withheld('Pelvic ultrasound'),
      ],
      notes: ['Guidelines differ on androgen tests here.'],
    }),
  },
  {
    facts: [
      age('32'),
      trying('18', 'months'),
      periods('Irregular periods for a year'),
      fact(F, 'Milky nipple discharge (galactorrhea)', 'symptom.galactorrhea', {
        state: 'Present',
        entry: 'milky nipple discharge',
      }),
      other('tired'),
      weight('gaining weight'),
      other('often feels cold'),
      semen({ entry: 'normal' }),
      lab('Prolactin', 'mildly raised', 'Raised'),
      other('No other blood tests yet'),
    ],
    loaded: v3,
    answer: ['Menstrual pattern', 'Irregular'],
    after: classified(v3, {
      investigations: [thyroidTest, gonadotropins, ovulation],
      notes: ['ASRM does not require this test when the history is clearly abnormal'],
    }),
  },
  {
    facts: [
      age('38'),
      trying('7', 'months'),
      periods('Regular cycles, shortened from 29 to 24 days over two years'),
      notTested,
      lab('AMH', 'low for her age', 'Low'),
      lab('FSH', 'raised', 'Raised', 'Cycle day 3'),
      fact(F, 'Antral follicle count', 'assessment.antral_follicle_count', { entry: '4' }),
    ],
    loaded: v4,
    answer: ['Menstrual pattern', 'Regular'],
    after: classified(v4, {
      notes: ['Guidelines differ on testing ovulation when periods are regular.'],
    }),
  },
  {
    facts: [
      age('31'),
      trying('2', 'years'),
      periods('Regular 28-day cycles'),
      fact(F, 'Chlamydia treatment', 'history.chlamydia_treatment', {
        state: 'Present',
        entry: 'at 22',
      }),
      fact(F, 'Ectopic pregnancy', 'history.ectopic_pregnancy', {
        state: 'Present',
        entry: 'at 27',
      }),
      semen({ entry: 'normal' }),
      ovulated,
    ],
    loaded: v5,
    answer: ['Menstrual pattern', 'Regular'],
    after: classified(v5),
  },
  {
    facts: [
      age('34'),
      trying('15', 'months'),
      periods('Regular 28-day cycles; heavy periods for 2 years'),
      semen({ entry: 'normal' }),
      ovulated,
      tubes('Hysterosalpingography'),
      fact(F, 'Uterine structural findings', 'imaging.uterine_structural_report', {
        entry: 'a 3 cm fibroid bulging into the uterine cavity',
        context: 'Transvaginal ultrasound',
      }),
    ],
    loaded: v6,
    answer: ['Uterine structural findings', 'Affects the cavity'],
    after: {
      ...v6,
      supported: [[N.uterine, ['E067'], ['Uterine structural findings']]],
      causeSays: { [N.uterine]: ['does not establish that the finding causes the infertility'] },
      notYet: [],
      classify: without(v6, 'Uterine structural findings'),
    },
  },
  {
    facts: [
      age('33'),
      trying('16', 'months'),
      periods('Regular cycles'),
      fact(F, 'Painful periods (dysmenorrhea)', 'symptom.dysmenorrhea', {
        state: 'Present',
        entry: 'severe',
      }),
      fact(F, 'Deep pain during intercourse (deep dyspareunia)', 'symptom.deep_dyspareunia', {
        state: 'Present',
        entry: 'deep pain during intercourse',
      }),
      notTested,
      ovulated,
      lab('AMH', 'normal', 'Normal'),
      tubes('Contrast ultrasound (HyCoSy)'),
    ],
    loaded: v7,
    answer: ['Menstrual pattern', 'Regular'],
    after: classified(v7),
  },
];
