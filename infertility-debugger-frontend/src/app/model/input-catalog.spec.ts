import mappingCatalog from '../../../../infertility-debugger-backend/src/main/resources/mappings/clinical-input-to-graph-v2.json';
import targetCatalog from '../../../../app-specification/investigation-target-mappings-v1.json';
import valueRules from '../../../../infertility-debugger-backend/src/main/resources/clinical-inputs/clinical-input-value-rules-v1.json';
import vocabularies from '../../../../infertility-debugger-backend/src/main/resources/clinical-inputs/clinical-input-value-vocabularies-v1.json';
import { classificationOptions, permitsSubject, stateLabel } from './case';
import {
  investigationInput,
  isInvestigation,
  INPUTS,
  MAPPING_CATALOG_VERSION,
  OTHER_INFORMATION,
  searchInputs,
} from './input-catalog';
import { inputDefinition } from './input-catalog';
import type { NumberRule } from './value-rules';
import { CYCLE_LIMITS, NUMBER_RULES, RANGE_LIMITS } from './value-rules';
import { VIGNETTES, vignetteRecords } from './vignettes';

const COUNT = 36;

describe('input catalog', () => {
  it('matches the backend mapping catalog exactly (CI-2)', () => {
    const catalog = mappingCatalog as unknown as {
      catalogVersion: string;
      graphNodeMappings: { inputKey: string; status: string; subjectScope: string }[];
    };
    const expected = catalog.graphNodeMappings
      .map(({ inputKey, status, subjectScope }) => [inputKey, status === 'MAPPED', subjectScope])
      .sort();
    expect(MAPPING_CATALOG_VERSION).toBe(catalog.catalogVersion);
    expect(INPUTS.map((input) => [input.key, input.mapped, input.scope]).sort()).toEqual(expected);
    expect(INPUTS).toHaveLength(COUNT);
  });

  it('has the forms, limits and units of the backend value rules (API-079, criterion 6)', () => {
    const forms: Readonly<Record<string, string>> = {
      state: 'STATE_ONLY',
      number: 'NUMBER',
      laboratory: 'LABORATORY',
      choice: 'CLASSIFICATION',
      cycle: 'CYCLE',
      text: 'TEXT',
    };
    interface Rule extends Omit<NumberRule, 'units'> {
      inputKey: string;
      form: string;
      units?: { unit: string; maximum?: number }[];
    }
    const rules = valueRules.inputs as unknown as Rule[];
    expect(INPUTS.map(({ key, entry }) => [key, forms[entry]]).sort()).toEqual(
      rules.map(({ inputKey, form }) => [inputKey, form]).sort(),
    );
    for (const { inputKey, form, units = [], ...rule } of rules) {
      if (form === 'CYCLE') expect(rule).toEqual(CYCLE_LIMITS);
      if (form !== 'NUMBER' && form !== 'LABORATORY') {
        expect(NUMBER_RULES[inputKey]).toBeUndefined();
        continue;
      }
      if (form === 'LABORATORY') expect(rule).toMatchObject(RANGE_LIMITS);
      expect(NUMBER_RULES[inputKey], inputKey).toEqual({
        ...rule,
        units: units.map(({ unit, maximum }) => ({ unit, ...(maximum && { maximum }) })),
      });
    }
  });

  it('names and describes every input without a technical term (FAR-097)', () => {
    for (const { name, description } of [...INPUTS, OTHER_INFORMATION]) {
      expect(`${name} ${description ?? ''}`).not.toMatch(/graph\b|mapp|approved|node|edge\b/i);
    }
  });

  it('describes only the inputs whose name does not say enough (CFC-003)', () => {
    const described = [...INPUTS, OTHER_INFORMATION].filter(({ description }) => description);
    expect(described.map(({ key }) => key).sort()).toEqual([
      'context.bmi',
      'history.menstrual_pattern',
      'imaging.pcom_report',
      'other.information',
    ]);
    const found = (text: string) => searchInputs(text).map(({ key }) => key);
    expect(found('blood test')).toEqual([
      'investigation.gonadotropin_measurement',
      'investigation.hydroxyprogesterone_measurement',
    ]);
    expect(found('stable weight')).toEqual(['context.weight_change']);
    expect(found('dietary intake')).toEqual(['context.reported_diet_exercise_training']);
  });

  it('labels each state as Section 19 states', () => {
    const labels = (key: string) =>
      (['POSITIVE', 'NEGATIVE', 'NOT_ASSESSED', 'MISSING_NOT_RECORDED'] as const).map((state) =>
        stateLabel(inputDefinition(key), state),
      );
    expect(labels('symptom.acne')).toEqual(['Yes', 'No', 'Not assessed', 'Nothing recorded']);
    expect(labels('imaging.pcom_report').slice(0, 2)).toEqual(['Present', 'Absent']);
    expect(stateLabel(inputDefinition('imaging.pcom_report'), 'UNKNOWN')).toBe('Unclear');
    expect(labels('person.age')).toEqual(['Recorded', '', 'Not assessed', 'Nothing recorded']);
    expect(labels('lab.lh_result')).toEqual(['Recorded', '', 'Not tested', 'Nothing recorded']);
    expect(labels('test.pregnancy_result')).toEqual([
      'Positive',
      'Negative',
      'Not tested',
      'Nothing recorded',
    ]);
    expect(labels('investigation.semen_analysis')).toEqual([
      'Recorded',
      '',
      'Not assessed',
      'No result recorded',
    ]);
  });

  it('names the graph node of each investigation as the backend maps it (TASK-048)', () => {
    const catalog = mappingCatalog as unknown as {
      graphNodeMappings: { inputKey: string; graphNodeTargets: string[] }[];
    };
    const expected = catalog.graphNodeMappings
      .filter(({ inputKey }) => inputKey.startsWith('investigation.'))
      // A recorded classification may also lead to a finding. That is not the investigation itself.
      .map(({ inputKey, graphNodeTargets }) => [
        inputKey,
        graphNodeTargets.filter((node) => !node.endsWith('_FINDING')),
      ]);
    expect(expected).toHaveLength(10);
    expect(
      INPUTS.filter((input) => input.graphNode)
        .map((input) => [input.key, [input.graphNode]])
        .sort(),
    ).toEqual(expected.sort());
    // Every investigation that the backend can link to a question leads to its own input.
    const linked = new Set(targetCatalog.entries.map((entry) => entry.investigationId));
    for (const node of linked) {
      expect(expected).toContainEqual([investigationInput(node).key, [node]]);
    }
    expect(() => investigationInput('PELVIC')).toThrow();
  });

  it('finds every input by name and by each search term, always in the same order (CI-1, CI-3)', () => {
    for (const input of INPUTS) {
      for (const text of [input.name, ...input.searchTerms])
        expect(searchInputs(text)).toContain(input);
    }
    expect(searchInputs('')).toEqual(INPUTS);
    expect(searchInputs('no such thing')).toEqual([]);
  });

  it('offers the restricted answers only where approved (CI-8, CI-18, CI-29)', () => {
    expect(INPUTS.filter((input) => input.allowsNegative)).toHaveLength(9);
    expect(INPUTS.filter(isInvestigation)).toHaveLength(10);
    expect(INPUTS.filter((input) => input.classifiable).map((input) => input.key)).toEqual([
      'lab.lh_result',
      'lab.fsh_result',
      'lab.estradiol_result',
      'lab.amh_result',
      'lab.prolactin_result',
      'lab.tsh_result',
      'lab.testosterone_result',
    ]);
  });

  it('offers exactly the classifications the backend recognizes, in the approved words', () => {
    const offered = INPUTS.filter((input) => classificationOptions(input).length).map((input) => [
      input.key,
      classificationOptions(input).map(([value]) => value),
    ]);
    const recognized = vocabularies.fieldDefinitions.map(({ inputKey, recognizedValues }) => [
      inputKey,
      recognizedValues,
    ]);
    expect(offered.sort()).toEqual(recognized.sort());
    const labels = (key: string) =>
      classificationOptions(inputDefinition(key)).map(([, label]) => label);
    expect(labels('history.menstrual_pattern')).toEqual([
      'Oligomenorrhea',
      'Amenorrhea',
      'Regular',
      'Irregular',
      'Other or ambiguous',
    ]);
    expect(labels('lab.tsh_result')).toEqual(['Low', 'Normal', 'Raised']);
    expect(labels('investigation.tubal_patency_assessment')).toEqual([
      'Open',
      'One side blocked',
      'Both sides blocked',
      'Unclear',
    ]);
    expect(labels('lab.progesterone_result')).toEqual([
      'Confirms ovulation',
      'Does not establish ovulation',
      'Unclear',
    ]);
    expect(labels('context.weight_change')).toEqual(['Loss', 'Gain', 'Stable']);
    expect(labels('investigation.semen_analysis')).toEqual([
      'Within the WHO reference',
      'Outside the WHO reference',
      'Unclear',
    ]);
    expect(labels('imaging.uterine_structural_report')).toEqual([
      'Affects the cavity',
      'Does not affect the cavity',
      'Unclear',
    ]);
  });

  it('assigns every input to its sections, and every vignette record fits (CI-6, FCI-023)', () => {
    const keys = (section: string) =>
      INPUTS.filter((input) => input.section === section).map((input) => input.key);
    expect(keys('FEMALE')).toEqual([
      'history.menstrual_pattern',
      'history.ectopic_pregnancy',
      'symptom.dysmenorrhea',
      'symptom.deep_dyspareunia',
      'symptom.hirsutism',
      'lab.amh_result',
      'lab.progesterone_result',
      'test.pregnancy_result',
      'assessment.antral_follicle_count',
      'imaging.pcom_report',
      'imaging.uterine_structural_report',
      'investigation.ovarian_reserve_assessment',
      'investigation.ovulation_assessment',
      'investigation.pelvic_ultrasound',
      'investigation.tubal_patency_assessment',
      'investigation.gonadotropin_measurement',
      'investigation.hydroxyprogesterone_measurement',
    ]);
    expect(keys('MALE')).toEqual(['investigation.semen_analysis']);
    expect(keys('COUPLE')).toEqual(['couple.trying_duration']);
    expect(keys('EITHER_PERSON')).toEqual([
      'history.chlamydia_treatment',
      'symptom.galactorrhea',
      'symptom.acne',
      'person.age',
      'context.bmi',
      'context.weight',
      'context.weight_change',
      'context.reported_diet_exercise_training',
      'lab.lh_result',
      'lab.fsh_result',
      'lab.estradiol_result',
      'lab.prolactin_result',
      'lab.tsh_result',
      'lab.testosterone_result',
      'investigation.androgen_assessment',
      'investigation.prolactin_measurement',
      'investigation.thyroid_function_assessment',
    ]);
    expect(INPUTS.filter((input) => input.section !== 'ANY')).toHaveLength(COUNT);
    for (const fact of VIGNETTES.flatMap((_, index) => vignetteRecords(index + 1))) {
      expect(permitsSubject(inputDefinition(fact.concept), fact.subject)).toBe(true);
    }
  });
});
