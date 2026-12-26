import mappingCatalog from '../../../../infertility-debugger-backend/src/main/resources/mappings/clinical-input-to-graph-v2.json';
import targetCatalog from '../../../../app-specification/investigation-target-mappings-v1.json';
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
import { VIGNETTES } from './vignettes';

const COUNT = 34;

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

  it('names and describes every input without a technical term (FAR-097)', () => {
    for (const { name, description } of [...INPUTS, OTHER_INFORMATION]) {
      expect(`${name} ${description}`).not.toMatch(/graph\b|mapp|approved|node|edge\b/i);
    }
  });

  it('labels each state as Section 19 states', () => {
    const labels = (key: string) =>
      (['POSITIVE', 'NEGATIVE', 'NOT_ASSESSED', 'MISSING_NOT_RECORDED'] as const).map((state) =>
        stateLabel(inputDefinition(key), state),
      );
    expect(labels('symptom.acne')).toEqual([
      'Present',
      'Absent',
      'Not assessed',
      'Nothing recorded',
    ]);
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
      'context.body_weight',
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
    for (const fact of VIGNETTES.flat()) {
      expect(permitsSubject(inputDefinition(fact.concept), fact.subject)).toBe(true);
    }
  });
});
