// The seven assignment vignettes and what the application must show for them. Written from the
// approved documents, never from the output of the application:
//   facts      the assignment, with the answers and descriptions of the case files amendment,
//              Section 5
//   results    case files amendment, Section 5; frontend specification, Section 44.4; and the
//              tables of TASK-064 in tasks.md
//   records    the condition of each named relationship in the approved graph
//   sources    amendment, Sections 3 and 6.3, and the evidence of the named relationships
// A result that differs is a finding to investigate. Do not adapt these values to the application.

const F = 'Female partner';
const M = 'Male partner';
const C = 'Couple';
/** One stated fact: person, input as named in the form, its key, its answer and its description. */
const fact = (person, input, key, content) => ({
  person,
  input,
  key,
  ...content,
});
const age = (entry) => fact(F, 'Age', 'person.age', { entry });
const trying = (entry, unit) =>
  fact(C, 'Time trying to conceive', 'couple.trying_duration', { entry, unit });
const periods = (classification, more) =>
  fact(F, 'Menstrual pattern', 'history.menstrual_pattern', {
    classification,
    ...more,
  });
const cycles = (shortestCycle, longestCycle = shortestCycle) => ({
  shortestCycle,
  longestCycle,
});
const semen = (content) => fact(M, 'Semen analysis', 'investigation.semen_analysis', content);
const other = (entry) => fact(F, 'Other information', 'other.information', { entry });
const bmi = (entry) => fact(F, 'BMI', 'context.bmi', { entry });
const finding = (input, key, description) => fact(F, input, key, { state: 'Yes', description });
const lab = (name, classification, more) =>
  fact(F, `${name} result`, `lab.${name.toLowerCase()}_result`, {
    classification,
    ...more,
  });
const semenNormal = semen({ classification: 'Within the WHO reference' });
const notTested = semen({
  performance: 'Not performed',
  context: 'Partner not yet tested',
});
const ovulated = lab('Progesterone', 'Confirms ovulation', {
  context: 'Mid-luteal',
});
const tubes = (context) =>
  fact(F, 'Tubal patency assessment', 'investigation.tubal_patency_assessment', {
    classification: 'Open',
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
const listed = (name, page, because) => ({
  ...suggested(name, 'SRC-003', page),
  because,
});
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

/** The parts of the basic work-up without a record (amendment, Section 6.2). */
const O = 'ovulation';
const T = 'tubal patency';
const U = 'pelvic ultrasound';

const androgenExcess = 'Androgen excess';
const pcosFeatures = (count, present, open) => ({
  name: N.pcos,
  count,
  present,
  open,
});

const pcosRecords = [
  'Testosterone result',
  'Excess hair growth (hirsutism)',
  'Polycystic ovarian morphology',
];

export const VIGNETTES = [
  {
    facts: [
      age('29'),
      trying('14', 'months'),
      periods('Oligomenorrhea', cycles('35', '60')),
      finding('Acne', 'symptom.acne'),
      finding('Excess hair growth (hirsutism)', 'symptom.hirsutism'),
      bmi('31'),
      semenNormal,
      fact(F, 'Polycystic ovarian morphology', 'imaging.pcom_report', {
        state: 'Present',
        description: 'In both ovaries',
        context: 'Transvaginal ultrasound',
      }),
      lab('Testosterone', 'Raised', { context: 'Total testosterone' }),
      other('No other blood tests yet'),
    ],
    loaded: {
      supported: [
        [N.pcos, ['E014', 'E015', 'E016', 'E017'], [...pcosRecords, 'Menstrual pattern']],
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
      workup: [O, T],
      notes: ['NICE offers thyroid tests only with symptoms of thyroid disease'],
    },
    /** The same case without the classification of the menstrual pattern. */
    unclassified: {
      supported: [[N.pcos, ['E014', 'E015', 'E017'], pcosRecords]],
      criterion: pcosFeatures(
        'Two of three features; two are required.',
        [androgenExcess, 'Polycystic ovarian morphology'],
        [N.ovulatory],
      ),
      investigations: [hydroxyprogesterone],
      classify: [periodsOpen],
      workup: [O, T],
    },
  },
  {
    facts: [
      age('24'),
      trying('12', 'months'),
      periods('Amenorrhea', { description: 'No period for 8 months' }),
      fact(F, 'Diet, exercise and training', 'context.reported_diet_exercise_training', {
        entry: 'runs about 70 km a week',
      }),
      bmi('18'),
      semenNormal,
      fact(F, 'Pregnancy test result', 'test.pregnancy_result', {
        state: 'Negative',
      }),
      lab('LH', 'Low'),
      lab('FSH', 'Low'),
      lab('Estradiol', 'Low'),
      lab('Prolactin', 'Normal'),
      lab('TSH', 'Normal'),
    ],
    loaded: {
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
      workup: [O, T, U],
      notes: ['Guidelines differ on androgen tests here.'],
    },
  },
  {
    facts: [
      age('32'),
      trying('18', 'months'),
      periods('Irregular', { description: 'For a year' }),
      finding('Milky nipple discharge (galactorrhea)', 'symptom.galactorrhea'),
      other('tired'),
      fact(F, 'Weight change', 'context.weight_change', {
        classification: 'Gain',
      }),
      other('often feels cold'),
      semenNormal,
      lab('Prolactin', 'Raised', { description: 'Mildly raised' }),
      other('No other blood tests yet'),
    ],
    loaded: {
      supported: [
        [
          N.prolactin,
          ['E060', 'E068'],
          ['Milky nipple discharge (galactorrhea)', 'Prolactin result'],
        ],
      ],
      investigations: [thyroidTest, gonadotropins, ovulation],
      workup: [O, T, U],
      notes: ['ASRM does not require this test when the history is clearly abnormal'],
    },
  },
  {
    facts: [
      age('38'),
      trying('7', 'months'),
      periods('Regular', {
        description: 'Shortened from 29 to 24 days over two years',
      }),
      notTested,
      lab('AMH', 'Low', { description: 'Low for her age' }),
      lab('FSH', 'Raised', { context: 'Cycle day 3' }),
      fact(F, 'Antral follicle count', 'assessment.antral_follicle_count', {
        entry: '4',
      }),
    ],
    loaded: {
      supported: [[N.reserve, ['E055'], ['AMH result']]],
      investigations: [reserveKnown],
      maleInvestigations: [semenNotDone],
      workup: [O, T, U],
      notes: ['Guidelines differ on testing ovulation when periods are regular.'],
    },
  },
  {
    facts: [
      age('31'),
      trying('2', 'years'),
      periods('Regular', cycles('28')),
      finding('Chlamydia treatment', 'history.chlamydia_treatment', 'At 22'),
      finding('Ectopic pregnancy', 'history.ectopic_pregnancy', 'At 27'),
      semenNormal,
      ovulated,
    ],
    loaded: {
      supported: [[N.tubal, ['E056', 'E057'], ['Chlamydia treatment', 'Ectopic pregnancy']]],
      causeSays: {
        [N.tubal]: ['Risk history only, not demonstrated tubal obstruction'],
      },
      investigations: [tubalTest],
      workup: [T, U],
    },
  },
  {
    facts: [
      age('34'),
      trying('15', 'months'),
      periods('Regular', {
        ...cycles('28'),
        description: 'Heavy periods for 2 years',
      }),
      semenNormal,
      ovulated,
      tubes('Hysterosalpingography'),
      fact(F, 'Uterine structural findings', 'imaging.uterine_structural_report', {
        classification: 'Affects the cavity',
        description: '3 cm fibroid bulging into the uterine cavity',
        context: 'Transvaginal ultrasound',
      }),
    ],
    loaded: {
      supported: [[N.uterine, ['E067'], ['Uterine structural findings']]],
      causeSays: {
        [N.uterine]: ['does not establish that the finding causes the infertility'],
      },
    },
  },
  {
    facts: [
      age('33'),
      trying('16', 'months'),
      periods('Regular'),
      finding('Painful periods (dysmenorrhea)', 'symptom.dysmenorrhea', 'Severe'),
      finding('Deep pain during intercourse (deep dyspareunia)', 'symptom.deep_dyspareunia'),
      notTested,
      ovulated,
      lab('AMH', 'Normal'),
      tubes('Contrast ultrasound (HyCoSy)'),
    ],
    loaded: {
      supported: [
        [
          N.endometriosis,
          ['E052', 'E053'],
          ['Painful periods (dysmenorrhea)', 'Deep pain during intercourse (deep dyspareunia)'],
        ],
      ],
      investigations: [ultrasound],
      maleInvestigations: [semenNotDone],
      workup: [U],
    },
  },
];
