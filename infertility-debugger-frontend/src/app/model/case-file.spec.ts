import { Ajv } from 'ajv';

import assignment from '../../../../infertility-debugger-task.html' with { loader: 'text' };
import vocabularies from '../../../../infertility-debugger-backend/src/main/resources/clinical-inputs/clinical-input-value-vocabularies-v1.json';
import { preparedRequest, VIGNETTE_REQUESTS } from '../../testing/requests';
import { record } from '../../testing/scenarios';
import type { CaseRecord, InformationState, RecordContent } from './case';
import { classificationOptions, emptyContent, permitsSubject, SUBJECTS } from './case';
import type { CaseFile } from './case-file';
import { caseFileText, caseRecords, toCaseFile } from './case-file';
import { readCase } from './case-file-reader';
import schema from './case-file.schema.json';
import { INPUTS, inputDefinition, isInvestigation, OTHER_INFORMATION } from './input-catalog';
import { inputForm, stateFromAnswers } from './input-form';
import { confirmationProblems } from './record-validation';
import { VIGNETTES, vignetteRecords } from './vignettes';

const ALL_INPUTS = [...INPUTS, OTHER_INFORMATION];
const valid = new Ajv({ allErrors: true }).compile(schema);
const problems = (file: unknown) => (valid(file) ? [] : valid.errors);

/** Case files (case files amendment, Sections 4 and 5, criteria 5 to 8). */
describe('case structure', () => {
  const base: CaseFile = { formatVersion: 1, title: 'Case', female: [], male: [], couple: [] };
  /** The case as it is after it was saved as a file and opened again. */
  function reopened(records: readonly CaseRecord[]): CaseRecord[] {
    const file = toCaseFile('Case', '', records);
    expect(problems(file)).toEqual([]);
    // What the form can confirm is opened again. What it refuses is refused in a file as well.
    const refused = records.some(
      (item) => Object.keys(confirmationProblems(inputDefinition(item.concept), item)).length > 0,
    );
    const read = readCase(caseFileText(file));
    expect('problems' in read).toBe(refused);
    return caseRecords(JSON.parse(JSON.stringify(file)) as CaseFile);
  }
  const withoutId = ({ id: _, ...item }: CaseRecord) => item;
  function expectSame(...records: CaseRecord[]): void {
    expect(reopened(records).map(withoutId)).toEqual(records.map(withoutId));
  }

  it('knows exactly the inputs and answers of the application', () => {
    const { input, answer, classification } = schema.definitions.record.properties;
    expect(input.enum).toEqual(ALL_INPUTS.map(({ key }) => key));
    const values = new Set(
      vocabularies.fieldDefinitions.flatMap(({ recognizedValues }) => recognizedValues),
    );
    expect([...classification.enum].sort()).toEqual([...values].sort());
    const others = [
      ...['YES', 'NO', 'PRESENT', 'ABSENT', 'POSITIVE', 'NEGATIVE'],
      ...['UNKNOWN', 'UNCLEAR', 'NOT_APPLICABLE', 'NOT_TESTED'],
    ];
    expect([...answer.enum].sort()).toEqual([...new Set([...values, ...others])].sort());
  });

  it('refuses another version, an unknown property and a missing list', () => {
    expect(problems(base)).toEqual([]);
    for (const file of [
      { ...base, formatVersion: 2 },
      { ...base, result: {} },
      { ...base, female: undefined },
      { ...base, female: [{ input: 'not.in.catalog' }] },
      { ...base, female: [{ input: 'symptom.acne', state: 'POSITIVE' }] },
      { ...base, female: [{ input: 'person.age', value: 30 }] },
    ]) {
      expect(problems(JSON.parse(JSON.stringify(file)))).not.toEqual([]);
    }
  });

  it.each(ALL_INPUTS.map(({ key }) => key))(
    'keeps every answer that the form offers: %s (CFC-022, criterion 8)',
    (key) => {
      const definition = inputDefinition(key);
      const subject = SUBJECTS.find((item) => permitsSubject(definition, item))!;
      const contents: Partial<RecordContent>[] = [];
      if (isInvestigation(definition)) {
        for (const applicability of [
          null,
          'APPLICABLE',
          'KNOWN_NOT_APPLICABLE',
          'UNKNOWN',
        ] as const)
          for (const performance of [null, 'PERFORMED', 'NOT_PERFORMED', 'UNKNOWN'] as const)
            for (const availability of [
              null,
              'AVAILABLE',
              'REPORT_UNAVAILABLE',
              'NO_RESULT_RECORD',
              'UNKNOWN',
            ] as const)
              for (const classification of [
                null,
                ...classificationOptions(definition).map(([value]) => value),
              ]) {
                const answers = { applicability, performance, availability, classification };
                const state = stateFromAnswers({ ...emptyContent(), ...answers }, null);
                if (state) contents.push({ ...answers, state });
              }
      } else {
        const states: readonly InformationState[] = ['POSITIVE', ...inputForm(definition).answers];
        for (const state of new Set(states)) {
          contents.push({ state });
          for (const [classification] of classificationOptions(definition)) {
            contents.push({ state, classification });
          }
        }
      }
      expect(contents.length).toBeGreaterThan(0);
      for (const content of contents) {
        expectSame(record('x', key, subject, { origin: 'UNRESOLVED', ...content }));
        expectSame(record('x', key, subject, { ...content, description: ' “as said”\nand more ' }));
      }
    },
  );

  it('keeps every other entry exactly, also 5.20, and several records of one input', () => {
    const full = record('a', 'lab.tsh_result', 'female', {
      state: 'POSITIVE',
      entry: '5.20',
      comparator: 'LESS_THAN',
      unit: 'mIU/L',
      rangeLow: '0.40',
      rangeHigh: '4.0',
      rangeUnit: 'µU/mL',
      classification: 'RAISED',
      classificationOrigin: 'CLINICIAN_OBSERVED',
      origin: 'LABORATORY_REPORTED',
      sourceDescription: 'letter of 3 May',
      context: 'morning',
      description: 'repeated',
    });
    const tested = (state: InformationState) =>
      record('b', 'lab.tsh_result', 'female', { state, origin: 'UNRESOLVED' });
    expectSame(
      full,
      { ...full, entry: '5.2' },
      tested('UNKNOWN'),
      tested('NOT_ASSESSED'),
      record('c', 'history.menstrual_pattern', 'female', {
        state: 'POSITIVE',
        shortestCycle: '35',
        longestCycle: '60',
      }),
      record('d', 'symptom.acne', 'male', { state: 'NEGATIVE' }),
      record('e', 'couple.trying_duration', 'couple', {
        state: 'POSITIVE',
        entry: '1.50',
        unit: 'years',
      }),
    );
    expect(toCaseFile('Case', '', [full]).female[0]).toMatchObject({
      answer: 'RAISED',
      value: '5.20',
      comparison: 'LESS_THAN',
      range: { low: '0.40', high: '4.0', unit: 'µU/mL' },
    });
  });

  it('adds nothing for what was not entered (CFC-020, CFC-021)', () => {
    const file = toCaseFile('Case', '', [
      record('x', 'symptom.acne', 'female', { state: 'POSITIVE', origin: 'UNRESOLVED' }),
    ]);
    expect(file).toEqual({ ...base, female: [{ input: 'symptom.acne', answer: 'YES' }] });
    expect(caseRecords(base)).toEqual([]);
  });
});

describe('the seven vignettes', () => {
  const numbers = [1, 2, 3, 4, 5, 6, 7];

  it.each(numbers)('follow the case structure without losing anything: %i (criterion 5)', (n) => {
    const file = VIGNETTES[n - 1];
    expect(problems(file)).toEqual([]);
    expect(file.title).toBe(`Vignette ${n}`);
    expect(toCaseFile(file.title, file.description!, vignetteRecords(n))).toEqual(file);
  });

  it('have the unchanged text of the assignment (criterion 7)', () => {
    const page = new DOMParser().parseFromString(assignment, 'text/html');
    const rows = [
      ...page.querySelectorAll('#patient-vignettes ~ table')[0].querySelectorAll('tbody tr'),
    ];
    const words = (cell: Element) => cell.textContent.replace(/\s+/g, ' ').trim();
    expect(
      rows.map((row) => {
        const [number, history, results] = [...row.querySelectorAll('td')].map(words);
        return [`Vignette ${number}`, `${history}\n${results}`];
      }),
    ).toEqual(VIGNETTES.map(({ title, description }) => [title, description]));
  });

  it.each(numbers)('are the only source of the prepared request: %i (CFC-030)', (n) => {
    expect(VIGNETTE_REQUESTS[n - 1]).toEqual(preparedRequest(n));
  });

  const PATTERN = 'history.menstrual_pattern';
  const SEMEN = 'investigation.semen_analysis';
  const TUBAL = 'investigation.tubal_patency_assessment';
  const UTERUS = 'imaging.uterine_structural_report';

  it('have the added answers of Section 5 (criterion 6)', () => {
    const answers = (concept: string) =>
      numbers.map(
        (n) => vignetteRecords(n).find((item) => item.concept === concept)?.classification ?? null,
      );
    const within = 'WITHIN_WHO_REFERENCE';
    expect(answers(PATTERN)).toEqual([
      ...['OLIGOMENORRHEA', 'AMENORRHEA', 'IRREGULAR'],
      ...['REGULAR', 'REGULAR', 'REGULAR', 'REGULAR'],
    ]);
    expect(answers(SEMEN)).toEqual([within, within, within, null, within, within, null]);
    expect(answers('lab.tsh_result').slice(0, 2)).toEqual([null, 'NORMAL']);
    expect(answers(TUBAL).slice(5)).toEqual(['OPEN', 'OPEN']);
    expect(answers(UTERUS)[5]).toBe('AFFECTS_CAVITY');
  });

  it('have exactly the descriptions of Section 5', () => {
    expect(
      numbers.flatMap((n) =>
        vignetteRecords(n)
          .filter(({ description }) => description)
          .map(({ concept, description }) => [n, concept, description]),
      ),
    ).toEqual([
      [1, 'imaging.pcom_report', 'In both ovaries'],
      [2, PATTERN, 'No period for 8 months'],
      [3, PATTERN, 'For a year'],
      [3, 'lab.prolactin_result', 'Mildly raised'],
      [4, PATTERN, 'Shortened from 29 to 24 days over two years'],
      [4, 'lab.amh_result', 'Low for her age'],
      [5, 'history.chlamydia_treatment', 'At 22'],
      [5, 'history.ectopic_pregnancy', 'At 27'],
      [6, PATTERN, 'Heavy periods for 2 years'],
      [6, UTERUS, '3 cm fibroid bulging into the uterine cavity'],
      [7, 'symptom.dysmenorrhea', 'Severe'],
    ]);
  });
});
