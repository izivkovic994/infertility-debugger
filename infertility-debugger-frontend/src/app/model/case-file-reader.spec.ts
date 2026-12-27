import { Ajv } from 'ajv';

import type { CaseFile } from './case-file';
import { caseFileName, caseFileText } from './case-file';
import { MAXIMUM_SIZE, readCase, readCaseFile } from './case-file-reader';
import schema from './case-file.schema.json';
import { VIGNETTES } from './vignettes';

/** Reading a case file (case files amendment, Section 7, criterion 9). */
describe('case file reader', () => {
  const BASE = { formatVersion: 1, title: 'Case', female: [], male: [], couple: [] };
  const problems = (content: unknown) => {
    const read = readCase(typeof content === 'string' ? content : JSON.stringify(content));
    return 'problems' in read ? read.problems : [];
  };
  const female = (...records: object[]) => problems({ ...BASE, female: records });
  const ACNE = 'Female partner, record 1 (Acne): ';
  const TSH = 'Female partner, record 1 (TSH result): ';

  it('accepts the vignettes and an empty case unchanged', () => {
    for (const file of [...VIGNETTES, BASE as unknown as CaseFile]) {
      expect(readCase(caseFileText(file))).toEqual({ file });
    }
  });

  it('refuses what is no case file, or another format version', () => {
    expect(problems('{ not json')[0]).toContain('not valid JSON');
    for (const text of ['[]', 'null', '"text"', '{}']) {
      expect(problems(text)[0]).toContain('no format version');
    }
    expect(problems({ ...BASE, formatVersion: 2, later: true })).toEqual([
      'The file has the format version "2". This version of the application opens only version 1.',
    ]);
    expect(problems({ ...BASE, formatVersion: '1' })[0]).toContain('format version');
  });

  it('refuses a file that is too large or cannot be read as text', async () => {
    const large = new Blob([new Uint8Array(MAXIMUM_SIZE + 1)]);
    expect(await readCaseFile(large)).toEqual({ problems: ['The file is larger than 1 MB.'] });
    const unreadable = new Blob([new Uint8Array([0x7b, 0xff, 0x7d])]);
    expect(await readCaseFile(unreadable)).toEqual({
      problems: ['The file cannot be read as text.'],
    });
    // Windows editors may put a mark at the start of a text.
    const marked = new Blob(['\uFEFF', JSON.stringify(BASE)]);
    expect(await readCaseFile(marked)).toEqual({ file: BASE });
  });

  it.each([
    [{ ...BASE, result: {} }, 'The property "result" is unknown.'],
    [{ ...BASE, title: '' }, '"title" is empty.'],
    [{ ...BASE, male: undefined }, '"male" is missing.'],
    [{ ...BASE, couple: {} }, '"couple" has to be a list.'],
    [{ ...BASE, male: ['x'] }, 'Male partner, record 1: This is not in the form of a case file.'],
  ])('names what is wrong with the file as a whole: %#', (file, reason) => {
    expect(problems(file)).toEqual([reason]);
  });

  it.each<[object, string]>([
    [{ input: 'lab.unknown' }, 'Female partner, record 1: The input "lab.unknown" is unknown.'],
    [{ answer: 'YES' }, 'Female partner, record 1: "input" is missing.'],
    [
      { input: 'symptom.acne', answer: 'YES', state: 'x' },
      `${ACNE}The property "state" is unknown.`,
    ],
    [{ input: 'symptom.acne', answer: 'MAYBE' }, `${ACNE}"answer" does not allow "MAYBE".`],
    [{ input: 'symptom.acne', answer: 'LOW' }, `${ACNE}This input does not have the answer "LOW".`],
    [
      { input: 'symptom.acne', answer: 'NOT_APPLICABLE' },
      `${ACNE}This input does not have the answer "NOT_APPLICABLE".`,
    ],
    [{ input: 'symptom.acne' }, `${ACNE}The answer is missing.`],
    [
      { input: 'symptom.acne', answer: 'YES', unit: 'kg' },
      `${ACNE}The property "unit" does not belong to this input.`,
    ],
    [{ input: 'lab.tsh_result', value: 5.2 }, `${TSH}"value" has to be text in quotation marks.`],
    [
      { input: 'lab.tsh_result', answer: 'YES' },
      `${TSH}This input does not have the answer "YES".`,
    ],
    [
      { input: 'lab.tsh_result', classification: 'LOW' },
      `${TSH}"classification" is allowed only beside the answer that there is no result.`,
    ],
    [{ input: 'lab.tsh_result', value: '5', range: {} }, `${TSH}"range" is empty.`],
    [{ input: 'lab.tsh_result', value: '-5' }, `${TSH}Enter a number of 0 or more.`],
    [
      { input: 'lab.tsh_result', value: '5', range: { low: '4', high: '1' } },
      `${TSH}The lower limit is above the upper limit. Correct the one that is not right.`,
    ],
    [{ input: 'lab.tsh_result' }, `${TSH}Enter the information or choose an answer.`],
    [
      { input: 'context.weight', value: '60', unit: 'stone' },
      'Female partner, record 1 (Weight): This input does not have the unit "stone".',
    ],
    [
      { input: 'context.weight', value: '60' },
      'Female partner, record 1 (Weight): Choose the unit.',
    ],
    [
      { input: 'person.age', value: '9' },
      'Female partner, record 1 (Age): Enter a number from 10 to 100.',
    ],
    [
      { input: 'person.age', answer: 'UNKNOWN' },
      'Female partner, record 1 (Age): This input does not have the answer "UNKNOWN".',
    ],
    [
      { input: 'other.information', value: 'text', description: 'more' },
      'Female partner, record 1 (Other information): The property "description" does not belong to this input.',
    ],
    [
      { input: 'investigation.semen_analysis', performed: 'YES' },
      'Female partner, record 1 (Semen analysis): This input does not belong to the section Female partner.',
    ],
  ])('refuses the whole file and names the record and the reason: %#', (record, reason) => {
    expect(female(record)).toEqual([reason]);
  });

  it('refuses a second age of the Female partner, and lists every wrong record', () => {
    const age = { input: 'person.age', value: '30', unit: 'years' };
    expect(female(age, age)).toEqual([
      'Female partner, record 2 (Age): The Female partner can have only one age.',
    ]);
    expect(problems({ ...BASE, male: [age, { input: 'symptom.acne' }], couple: [age] })).toEqual([
      'Male partner, record 2 (Acne): The answer is missing.',
      'Couple, record 1 (Age): This input does not belong to the section Couple.',
    ]);
  });

  it('is not confused by names that every object has', () => {
    expect(problems(`{"__proto__":{},${JSON.stringify(BASE).slice(1)}`)).toEqual([
      'The property "__proto__" is unknown.',
    ]);
    expect(female({ input: 'constructor' })[0]).toContain('is unknown');
    expect(female({ input: 'symptom.acne', answer: 'YES', toString: 'x' })).toEqual([
      `${ACNE}The property "toString" is unknown.`,
    ]);
  });

  it('refuses the structure of a file exactly where the schema does', () => {
    const valid = new Ajv().compile(schema);
    const values = [undefined, null, 1, 2, '', 'x', 'YES', 'LOW', 'UNKNOWN', [], {}, true];
    const [vignette] = VIGNETTES;
    let refused = 0;
    /** Replaces, removes and adds a value at every place of a vignette. */
    const change = (at: unknown, root: unknown) => {
      if (typeof at !== 'object' || at === null) return;
      const holder = at as Record<string, unknown>;
      for (const key of [...Object.keys(holder), ...(Array.isArray(at) ? [] : ['added'])]) {
        const had = Object.hasOwn(holder, key);
        const before = holder[key];
        for (const value of values) {
          holder[key] = value;
          const file = JSON.parse(JSON.stringify(root)) as unknown;
          if (!valid(file)) {
            refused++;
            expect(problems(file), `${key}: ${JSON.stringify(value)}`).not.toEqual([]);
          }
        }
        if (had) holder[key] = before;
        else delete holder[key];
        change(before, root);
      }
    };
    const copy = structuredClone(vignette);
    change(copy, copy);
    expect(copy).toEqual(vignette);
    expect(refused).toBeGreaterThan(300);
  });
});

describe('name of a case file', () => {
  it.each([
    ['Vignette 1', 'Vignette 1.case.json'],
    ['a/b\\c: "d" <e>|f?*', 'a b c d e f.case.json'],
    ['..\\..\\secret', 'secret.case.json'],
    ['two\nlines\t', 'two lines.case.json'],
    ['ends with dots...', 'ends with dots.case.json'],
    ['CON', 'Case CON.case.json'],
    ['???', 'Case.case.json'],
    ['Zyklus Ärztin 妊', 'Zyklus Ärztin 妊.case.json'],
  ])('leaves out what Windows does not allow: %s', (title, name) => {
    expect(caseFileName(title)).toBe(name);
  });

  it('has a limited length', () => {
    expect(caseFileName('x'.repeat(500))).toBe(`${'x'.repeat(100)}.case.json`);
  });
});
