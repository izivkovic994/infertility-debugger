import type { CaseRecord, RecordContent, SubjectKey } from './case';
import { classificationOptions, permitsSubject, subjectLabel, SUBJECTS } from './case';
import type { CaseFile, CaseFileRecord } from './case-file';
import { caseRecords, offersAnswer } from './case-file';
import schema from './case-file.schema.json';
import type { InputDefinition } from './input-catalog';
import { inputDefinition, isInvestigation } from './input-catalog';
import { inputForm } from './input-form';
import { confirmationProblems } from './record-validation';
import { isRequired } from './required-age';
import { NUMBER_RULES } from './value-rules';

/** 1 MB (CFC-053). */
export const MAXIMUM_SIZE = 1_000_000;

export type ReadCase = { readonly file: CaseFile } | { readonly problems: readonly string[] };

/** What the schema of a case file uses of JSON Schema. */
interface Rule {
  readonly $ref?: string;
  readonly const?: unknown;
  readonly enum?: readonly string[];
  readonly type?: string;
  readonly minLength?: number;
  readonly minProperties?: number;
  readonly required?: readonly string[];
  readonly properties?: Readonly<Record<string, Rule>>;
  readonly items?: Rule;
}

/** Reads a file the doctor chose. Nothing of it leaves the window (CFC-056). */
export async function readCaseFile(file: Blob): Promise<ReadCase> {
  if (file.size > MAXIMUM_SIZE) return { problems: ['The file is larger than 1 MB.'] };
  try {
    // A character that cannot be read is refused, so that no text changes unnoticed.
    const decoder = new TextDecoder('utf-8', { fatal: true });
    return readCase(decoder.decode(await file.arrayBuffer()));
  } catch {
    return { problems: ['The file cannot be read as text.'] };
  }
}

/** Accepts a complete and correct case, or refuses it as a whole with every reason (CFC-053). */
export function readCase(text: string): ReadCase {
  let content: unknown;
  try {
    content = JSON.parse(text);
  } catch {
    return { problems: ['The file is not a case file: it is not valid JSON.'] };
  }
  if (!isObject(content) || !Object.hasOwn(content, 'formatVersion')) {
    return { problems: ['The file is not a case file: it has no format version.'] };
  }
  const { formatVersion } = content;
  if (formatVersion !== schema.properties.formatVersion.const) {
    return {
      problems: [
        `The file has the format version ${quoted(formatVersion)}. This version of the application opens only version 1.`,
      ],
    };
  }
  const structure = structureProblems(content, schema as Rule, []);
  if (structure.length) return { problems: structure };
  const file = content as unknown as CaseFile;
  const problems = SUBJECTS.flatMap((subject) =>
    file[subject].flatMap((record, index) =>
      recordProblems(record, subject, file[subject].slice(0, index)).map(
        (problem) => `${place(content, [subject, index])}${problem}`,
      ),
    ),
  );
  return problems.length ? { problems } : { file };
}

/** The schema stays the only definition of the structure. A test compares this with `ajv`. */
function structureProblems(
  root: unknown,
  rootRule: Rule,
  start: readonly (string | number)[],
): string[] {
  const visit = (value: unknown, given: Rule, path: readonly (string | number)[]): string[] => {
    const rule = given.$ref ? (schema.definitions.record as Rule) : given;
    const problem = (text: string) => [`${place(root, path)}${text}`];
    const name = quoted(path.at(-1));
    if ('const' in rule) return value === rule.const ? [] : problem(`${name} is not correct.`);
    if (rule.enum) {
      if (typeof value === 'string' && rule.enum.includes(value)) return [];
      return problem(
        path.at(-1) === 'input'
          ? `The input ${quoted(value)} is unknown.`
          : `${name} does not allow ${quoted(value)}.`,
      );
    }
    if (rule.type === 'string') {
      if (typeof value !== 'string') return problem(`${name} has to be text in quotation marks.`);
      return value.length < (rule.minLength ?? 0) ? problem(`${name} is empty.`) : [];
    }
    if (rule.type === 'array') {
      if (!Array.isArray(value)) return problem(`${name} has to be a list.`);
      return value.flatMap((item, index) => visit(item, rule.items!, [...path, index]));
    }
    if (!isObject(value)) return problem('This is not in the form of a case file.');
    const properties = rule.properties!;
    const names = Object.keys(value);
    return [
      ...names
        .filter((key) => !Object.hasOwn(properties, key))
        .flatMap((key) => problem(`The property ${quoted(key)} is unknown.`)),
      ...(rule.required ?? [])
        .filter((key) => !Object.hasOwn(value, key))
        .flatMap((key) => problem(`${quoted(key)} is missing.`)),
      ...(names.length < (rule.minProperties ?? 0) ? problem(`${name} is empty.`) : []),
      ...names
        .filter((key) => Object.hasOwn(properties, key))
        .flatMap((key) => visit(value[key], properties[key], [...path, key])),
    ];
  };
  return visit(root, rootRule, start);
}

/** What the form does not offer or would refuse for this input. */
function recordProblems(
  record: CaseFileRecord,
  subject: SubjectKey,
  before: readonly CaseFileRecord[],
): string[] {
  const definition = inputDefinition(record.input);
  if (!permitsSubject(definition, subject)) {
    return [`This input does not belong to the section ${subjectLabel(subject)}.`];
  }
  if (isRequired(record.input, subject) && before.some(({ input }) => input === record.input)) {
    return ['The Female partner can have only one age.'];
  }
  const offered = offeredProperties(definition);
  const foreign = Object.keys(record).filter((key) => !offered.has(key));
  if (foreign.length) {
    return foreign.map((key) => `The property ${quoted(key)} does not belong to this input.`);
  }
  const choices = classificationOptions(definition).map(([value]) => value);
  const { answer, classification } = record;
  const state = answer !== undefined && offersAnswer(definition, answer);
  if (answer !== undefined && !state && !choices.includes(answer)) {
    return [`This input does not have the answer ${quoted(answer)}.`];
  }
  if (classification !== undefined && !(state && choices.includes(classification))) {
    return ['"classification" is allowed only beside the answer that there is no result.'];
  }
  // An investigation is answered by its own questions, and all of them may be open.
  if (inputForm(definition).control === 'choice' && !state) return ['The answer is missing.'];
  const rule = NUMBER_RULES[record.input];
  if (record.unit && !rule.otherUnit && !rule.units.some(({ unit }) => unit === record.unit)) {
    return [`This input does not have the unit ${quoted(record.unit)}.`];
  }
  const messages = Object.values(confirmationProblems(definition, content(record, subject)));
  return [...new Set(messages)];
}

function content(record: CaseFileRecord, subject: SubjectKey): RecordContent {
  const lists = { female: [], male: [], couple: [], [subject]: [record] };
  const [read]: CaseRecord[] = caseRecords({ formatVersion: 1, title: '', ...lists });
  return read;
}

function offeredProperties(definition: InputDefinition): ReadonlySet<string> {
  const { entry } = definition;
  const rule = NUMBER_RULES[definition.key];
  return new Set([
    ...['input', 'answer', 'classification', 'origin', 'source', 'method', 'answerOrigin'],
    ...(inputForm(definition).description ? ['description'] : []),
    ...(rule || entry === 'text' ? ['value'] : []),
    ...(rule?.units.length ? ['unit'] : []),
    ...(entry === 'laboratory' ? ['comparison', 'range'] : []),
    ...(entry === 'cycle' ? ['shortestCycleDays', 'longestCycleDays'] : []),
    ...(isInvestigation(definition) ? ['applies', 'performed', 'report'] : []),
  ]);
}

/** Names the record as the doctor knows it, for example “Female partner, record 3 (TSH result): ”. */
function place(root: unknown, [section, index]: readonly (string | number)[]): string {
  if (typeof index !== 'number') return '';
  const subject = section as SubjectKey;
  const record = (root as Record<SubjectKey, unknown[]>)[subject][index];
  const input = isObject(record) ? record['input'] : undefined;
  const known = schema.definitions.record.properties.input.enum.find((key) => key === input);
  const name = known ? ` (${inputDefinition(known).name})` : '';
  return `${subjectLabel(subject)}, record ${index + 1}${name}: `;
}

function isObject(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}

function quoted(value: unknown): string {
  const text = typeof value === 'string' ? value : (JSON.stringify(value) ?? '');
  return `"${text.length > 60 ? `${text.slice(0, 60)}…` : text}"`;
}
