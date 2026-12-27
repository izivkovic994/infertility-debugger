// Complete journeys through the packaged application: every fact is entered in its form, every
// result is read from the page, and each page is compared with the answer of the packaged backend.
import { readFileSync } from 'node:fs';
import path from 'node:path';
import { isDeepStrictEqual } from 'node:util';

import { askBackend } from './page.mjs';
import * as expected from './vignettes.mjs';

const { VIGNETTES, NAMES: N, known, semenTest, prolactinTest } = expected;
const FEMALE = 'Female partner';
const MALE = 'Male partner';
const PEOPLE = {
  [FEMALE]: 'PARTNER_ONE',
  [MALE]: 'PARTNER_TWO',
  Couple: 'COUPLE',
};
const SUPPORTED = 'Possible causes supported by the recorded information';
const CONSIDER = 'Possible causes to consider';
const STATUSES = {
  OUTSTANDING: 'Outstanding',
  RECORD_UNCLEAR: 'Record unclear',
  PERFORMED: 'Performed',
  RESULT_RECORDED: 'Result recorded',
  WITHHELD: 'Withheld',
  NOT_APPLICABLE: 'Not applicable',
};
const WORKUP = ['ovulation', 'tubal patency', 'pelvic ultrasound', 'semen analysis'];
const DECISION = 'Suggestions for your decision, not instructions to order a test.';
const has = (text, part) => text.toLowerCase().includes(part.toLowerCase());
const sorted = (items) => [...items].sort();
const names = (items = []) => sorted(items.map(({ name }) => name));

export function journeys({ page, check: report, port, resources, only = () => true }) {
  let check = report;
  const sources = JSON.parse(
    readFileSync(path.join(resources, 'fertility-knowledge-graph', 'data', 'sources.json'), 'utf8'),
  );
  const titles = new Map(sources.sources.map((s) => [s.source_id, s.title]));
  const same = (where, what, wanted, actual) =>
    check(`${where}: ${what}`, isDeepStrictEqual(actual, wanted), {
      expected: wanted,
      actual,
    });
  const says = (where, what, text, parts) => {
    const missing = parts.filter((part) => !has(text, part));
    check(`${where}: ${what}`, !missing.length, {
      expected: missing,
      actual: text.slice(0, 1500),
    });
  };
  const cites = (where, citations, [source, place]) =>
    check(
      `${where}: cites ${source}, ${place}`,
      citations.some(
        (c) => has(c, titles.get(source) ?? source) && new RegExp(`${place}\\b`).test(c),
      ),
      { expected: `${titles.get(source)}, ${place}`, actual: citations },
    );

  /** The page shows what the packaged backend answered, no more and no less. */
  async function agreesWithBackend(where, shown) {
    const { sent, status, answer } = page.last();
    same(where, 'the assessment succeeded', 200, status);
    same(where, 'the result is current', false, shown.stale);
    same(
      where,
      'the packaged backend gives this answer to the request of the form',
      JSON.parse(await askBackend(port, sent)),
      JSON.parse(answer),
    );
    const request = JSON.parse(sent);
    const response = JSON.parse(answer);
    const records = {
      [FEMALE]: request.partnerOne.inputs,
      [MALE]: request.partnerTwo.inputs,
      Couple: request.couple.inputs,
    };
    for (const [person, subject] of Object.entries(PEOPLE)) {
      const section = shown[person];
      const own = (items) => (items ?? []).filter((item) => item.subject === subject);
      const counted = (cause) =>
        own(response.logicalGroups).some((group) => group.groupId === cause.criterion?.groupId);
      const considered = (cause) =>
        cause.toConsider && (own(cause.consideration).length > 0 || counted(cause));
      const named = (test) => sorted(response.candidates.filter(test).map((c) => c.node.name));
      const about = `${where}, ${person}`;
      same(
        about,
        'supported causes as answered',
        named((c) => own(c.support).length > 0),
        names(section.causes[SUPPORTED]),
      );
      same(
        about,
        'causes to consider as answered',
        named(considered),
        names(section.causes[CONSIDER]),
      );
      const returned = new Set(response.candidates.map((c) => c.node.name));
      same(
        about,
        'no cause that was not answered',
        [],
        Object.values(section.causes)
          .flat()
          .map((c) => c.name)
          .filter((name) => !returned.has(name)),
      );
      same(
        about,
        'investigations and statuses as answered',
        sorted(
          own(response.investigations).flatMap((i) => [
            ...new Set(i.targets.map((t) => `${STATUSES[t.status]}: ${i.node.name}`)),
          ]),
        ),
        sorted(
          Object.entries(section.investigations).flatMap(([status, cards]) =>
            cards.map(({ name }) => `${status}: ${name}`),
          ),
        ),
      );
      same(
        about,
        'missing classifications as answered',
        own(response.missingClassifications).length,
        section.classify.length,
      );
      // FAR-100: every record is readable in its section without "Reference details".
      const written = records[person].map(({ value, valueAsRecorded }) =>
        String(
          valueAsRecorded ??
            value?.reportedDetails ??
            (typeof value === 'object' ? '' : (value ?? '')),
        ),
      );
      same(
        about,
        'every entry is readable',
        [],
        written.filter((text) => !has(section.text, text)),
      );
    }
    const unexplained = Object.entries(shown.Couple.causes).filter(([, cards]) =>
      cards.some((c) => c.name === 'Unexplained infertility'),
    );
    check(
      `${where}: unexplained infertility is never supported`,
      unexplained.every(([heading]) => heading === 'Listed for context, unresolved'),
      unexplained.map(([heading]) => heading),
    );
  }

  function causes(where, section, heading, wanted) {
    const cards = section.causes[heading] ?? [];
    same(where, heading, sorted(wanted.map(([name]) => name)), names(cards));
    for (const [name, relationships, records] of wanted) {
      const card = cards.find((c) => c.name === name);
      if (!card) continue;
      const met = card.met.filter(
        ([id, outcome]) => /^E\d+$/.test(id) && outcome === 'Condition met',
      );
      same(
        `${where}, ${name}`,
        'relationships',
        relationships,
        sorted([...new Set(met.map(([id]) => id))]),
      );
      same(`${where}, ${name}`, 'records it rests on', sorted(records), sorted(card.records));
      check(`${where}, ${name}: names a source`, card.citations.length > 0);
      if (heading === SUPPORTED)
        says(`${where}, ${name}`, 'is provisional', card.text, ['Provisional. Not a diagnosis.']);
      else
        says(`${where}, ${name}`, 'is not called established', card.text, [
          'does not establish it',
        ]);
    }
  }

  function investigations(where, section, wanted) {
    const shown = Object.entries(section.investigations).flatMap(([status, cards]) =>
      cards.map((card) => ({ ...card, status })),
    );
    same(
      where,
      'suggested and other investigations',
      sorted(wanted.map((i) => `${i.status}: ${i.name}`)),
      sorted(shown.map((i) => `${i.status}: ${i.name}`)),
    );
    for (const item of wanted) {
      const card = shown.find((i) => i.name === item.name && i.status === item.status);
      if (!card) continue;
      says(`${where}, ${item.name}`, 'reason', card.text, item.says);
      if (item.source) cites(`${where}, ${item.name}`, card.citations, item.source);
      // The passage on the listed cause stands in "Reference details", under "Makes it relevant".
      if (item.because)
        cites(
          `${where}, ${item.name}, why it is relevant`,
          [card.full.split('Makes it relevant:')[1] ?? ''],
          item.because,
        );
    }
    if (wanted.some((i) => i.status === 'Outstanding'))
      says(where, 'suggestions are for decision', section.text, [DECISION]);
  }

  /** Reads the results and compares them with one approved state. */
  async function state(where, wanted) {
    const shown = await page.results();
    await agreesWithBackend(where, shown);
    const female = shown[FEMALE];
    const male = shown[MALE];
    causes(`${where}, ${FEMALE}`, female, SUPPORTED, wanted.supported);
    causes(`${where}, ${FEMALE}`, female, CONSIDER, wanted.consider ?? []);
    causes(`${where}, ${MALE}`, male, SUPPORTED, wanted.maleSupported ?? []);
    causes(`${where}, ${MALE}`, male, CONSIDER, []);
    for (const [name, parts] of Object.entries(wanted.causeSays ?? {}))
      says(
        `${where}, ${name}`,
        'limits',
        Object.values(female.causes)
          .flat()
          .find((c) => c.name === name)?.text ?? '',
        parts,
      );

    const card = [...(female.causes[SUPPORTED] ?? []), ...(female.causes[CONSIDER] ?? [])].find(
      (c) => c.name === wanted.criterion?.name,
    );
    if (wanted.criterion && card) {
      const at = `${where}, ${card.name}`;
      says(at, 'counted features', card.text, [wanted.criterion.count]);
      for (const [label, parts] of [
        ['Present', wanted.criterion.present],
        ['Open', wanted.criterion.open],
      ]) {
        const listed = card.features[label] ?? [];
        same(at, `number of features: ${label}`, parts.length, listed.length);
        says(at, `features: ${label}`, listed.join(' '), parts);
      }
    }

    investigations(`${where}, ${FEMALE}`, female, wanted.investigations ?? []);
    investigations(`${where}, ${MALE}`, male, wanted.maleInvestigations ?? []);

    const classify = [...female.classify, ...male.classify];
    const recordOf = (item) =>
      item.link.replace(/^Go to this record: /, '').replace(/ \((Female|Male) partner\).*$/, '');
    same(
      where,
      'entries that need a classification',
      sorted((wanted.classify ?? []).map(([record]) => record)),
      sorted(classify.map(recordOf)),
    );
    for (const [record, ...concerns] of wanted.classify ?? [])
      says(
        where,
        `what ${record} concerns`,
        classify.find((item) => recordOf(item) === record)?.text ?? '',
        concerns,
      );
    for (const name of wanted.notYet ?? [])
      check(
        `${where}: ${name} cannot be evaluated yet`,
        classify.some(({ text }) => new RegExp(`${name}\\)? cannot be evaluated yet`).test(text)),
        classify.map((item) => item.text),
      );

    const workup = `${female.workup} ${male.workup} ${shown.Couple.workup}`;
    same(
      where,
      'basic work-up without a record',
      sorted(wanted.workup ?? []),
      sorted(WORKUP.filter((name) => has(workup, name))),
    );
    const notes = [...female.notes, ...male.notes, ...shown.Couple.notes];
    same(where, 'number of guideline notes', (wanted.notes ?? []).length, notes.length);
    says(where, 'guideline notes', notes.join(' '), wanted.notes ?? []);
    if (
      ![...(wanted.investigations ?? []), ...(wanted.maleInvestigations ?? [])].some(
        (i) => i.status === 'Outstanding',
      )
    )
      check(`${where}: no investigation is suggested`, !has(shown.all, DECISION));
    return shown;
  }

  /** What was sent, without the identifiers a case makes for itself. */
  const content = (sent) =>
    ['partnerOne', 'partnerTwo', 'couple'].flatMap((group) =>
      JSON.parse(sent)[group].inputs.map((input) => {
        const { value, valueAsRecorded, unit } = input;
        const object = value !== null && typeof value === 'object';
        return {
          person: input.attribution.subject,
          concept: input.concept,
          state: input.state,
          entry: [String(valueAsRecorded ?? (object ? value.reportedDetails : value) ?? ''), unit]
            .filter(Boolean)
            .join(' '),
          cycles: object ? [value.shortestCycleDays, value.longestCycleDays].filter(Boolean) : [],
          description: input.description ?? null,
          classification: (object && value.classification) || null,
          performance: input.investigationLifecycle?.performance ?? null,
          applicability: input.investigationLifecycle?.applicability ?? null,
          context: input.provenance.methodOrContext ?? null,
          origin: input.provenance.origin,
          range: input.referenceRange ?? null,
        };
      }),
    );
  const order = (items) =>
    sorted(items.map((item) => JSON.stringify(item))).map((text) => JSON.parse(text));
  /** Years and kg/m² are the only unit of their field, so the form adds them. */
  const UNITS = { 'person.age': 'years', 'context.bmi': 'kg/m²' };
  /**
   * The facts of the vignette as they must arrive, and nothing else. The same is sent for a loaded
   * and for an entered case.
   */
  const stated = (facts) =>
    facts.map((fact) => ({
      person: PEOPLE[fact.person],
      concept: fact.key,
      state:
        fact.state === 'Negative' ? 'NEGATIVE' : fact.performance ? 'NOT_ASSESSED' : 'POSITIVE',
      entry: [fact.entry ?? '', UNITS[fact.key] ?? fact.unit].filter(Boolean).join(' '),
      cycles: [fact.shortestCycle, fact.longestCycle].filter(Boolean).map(Number),
      description: fact.description ?? null,
      classification:
        fact.classification
          ?.toUpperCase()
          .replaceAll(' ', '_')
          .replace('WITHIN_THE_WHO', 'WITHIN_WHO')
          .replace('AFFECTS_THE_CAVITY', 'AFFECTS_CAVITY') ?? null,
      performance: fact.performance ? 'NOT_PERFORMED' : null,
      applicability: null,
      context: fact.context ?? null,
      origin: 'UNRESOLVED',
      range: null,
    }));

  /** A new case with these facts, entered one by one in the forms. */
  async function enter(facts) {
    await page.start('Start an empty case');
    for (const fact of facts) await page.add(fact);
  }
  /** Follows the link of an entry that needs a classification, and answers there. */
  async function classify(where, record, label) {
    await page.show('Results');
    await page.press(`Go to this record: ${record}`);
    await page.wait(`!!document.querySelector('form.editor')`);
    const form = await page.run(`(() => { const f = document.querySelector('form.editor'); return {
      name: f.getAttribute('aria-label'),
      chosen: acceptance.clean(f.querySelector('input[name=classification]:checked')?.closest('label').textContent),
      focus: document.activeElement.name }; })()`);
    check(`${where}: the link opens ${record}`, form.name.includes(record), form.name);
    same(
      where,
      'the classification has the focus, and nothing is preselected',
      ['Not classified', 'classification'],
      [form.chosen, form.focus],
    );
    await page.fill({ classification: label });
    await page.confirm();
  }

  const list = [];
  const journey = (name, steps) => list.push([name, steps]);

  VIGNETTES.forEach(({ facts, loaded, unclassified }, index) => {
    const name = `Vignette ${index + 1}`;
    journey(`${name}, entered in the forms`, async (where) => {
      await enter(facts);
      const before = page.exchanges.length;
      await page.assess();
      same(where, 'one assessment for one request', before + 1, page.exchanges.length);
      same(
        where,
        'the request holds exactly the stated facts',
        order(stated(facts)),
        order(content(page.last().sent)),
      );
      await state(where, loaded);
    });
    journey(`${name}, loaded`, async (where) => {
      await page.start(name);
      // The text of the vignette stands once, above the sections (CFC-033).
      const texts = await page.run(
        `[...document.querySelectorAll('.case-text')].map((e) => acceptance.clean(e.textContent))`,
      );
      check(`${where}: its text is shown once`, texts.length === 1 && has(texts[0], name), texts);
      const cards = await page.run(`acceptance.clean(document.querySelector('main').textContent)`);
      check(
        `${where}: no "Original wording" and no "Applicable"`,
        !/wording|Applicable/.test(cards),
      );
      await page.assess();
      // A loaded age has no separate unit; everything else equals the entered case.
      const plain = (items) =>
        order(
          items.map((i) =>
            i.concept === 'person.age' ? { ...i, entry: i.entry.replace(' years', '') } : i,
          ),
        );
      same(
        where,
        'the loaded records are the stated facts',
        plain(stated(facts)),
        plain(content(page.last().sent)),
      );
      await state(where, loaded);
      if (!unclassified) return;
      const pattern = 'Menstrual pattern';
      const { classification } = facts.find((fact) => fact.input === pattern);
      await page.edit(pattern, { classification: 'Not classified' });
      await state(`${where}, not classified`, unclassified);
      await classify(where, pattern, classification);
      await state(`${where}, classified again`, loaded);
    });
  });

  /** The answer without the identifiers of the records, to compare the same case at two moments. */
  const withoutIds = ({ sent, answer }) => {
    const ids = new Map(
      Object.values(JSON.parse(sent))
        .flatMap((g) => g?.inputs ?? [])
        .map(({ id }, i) => [id, `record ${i}`]),
    );
    return JSON.parse(answer, (key, value) =>
      key === 'caseId' || /traceId/i.test(key)
        ? undefined
        : typeof value === 'string'
          ? (ids.get(value) ?? value)
          : value,
    );
  };

  journey('Scenario, blocked fallopian tubes', async (where) => {
    const { loaded } = VIGNETTES[4];
    const record = 'Tubal patency assessment';
    const performed = known(record, 'Performed');
    const recorded = {
      ...loaded,
      workup: ['pelvic ultrasound'],
      investigations: [{ ...performed, says: ['Recorded as performed'] }],
    };
    const [tubal, relationships, records] = loaded.supported[0];
    const blocked = {
      ...recorded,
      supported: [[tubal, [...relationships, 'E065'], [...records, record]]],
    };
    await page.start('Vignette 5');
    await page.assess();
    await state(`${where}, before`, loaded);
    const first = withoutIds(page.last());

    await page.add({
      person: FEMALE,
      input: record,
      classification: 'Both sides blocked',
    });
    await state(`${where}, both sides blocked`, blocked);
    await page.edit(record, { classification: 'One side blocked' });
    await state(`${where}, one side blocked`, blocked);
    await page.edit(record, { classification: 'Open' });
    const shown = await state(`${where}, corrected to open`, recorded);
    says(
      where,
      'open tubes stand beside the risk history',
      shown[FEMALE].causes[SUPPORTED]?.[0]?.notFitting.join(' ') ?? '',
      ['(Open)', 'does not support this cause'],
    );
    await page.remove(record);
    await state(`${where}, removed`, loaded);
    same(where, 'after the removal, the answer is the first one', first, withoutIds(page.last()));
  });

  journey('Scenario, abnormal semen analysis', async (where) => {
    const { facts, loaded } = VIGNETTES[3];
    const record = 'Semen analysis';
    const reserve = loaded.investigations;
    await page.start('Vignette 4');
    await page.assess();
    await state(`${where}, before`, loaded);
    await page.edit(record, {
      performance: 'Performed',
      classification: 'Outside the WHO reference',
    });
    const shown = await state(`${where}, outside the WHO reference`, {
      ...loaded,
      investigations: reserve,
      maleSupported: [[N.male, ['E066'], [record]]],
      maleInvestigations: [known(record, 'Performed', 'Recorded as performed')],
    });
    says(where, 'no male condition is named', shown[MALE].causes[SUPPORTED]?.[0]?.text ?? '', [
      'No specific male condition is identified',
    ]);
    await page.edit(record, {
      classification: 'Within the WHO reference',
    });
    await state(`${where}, corrected to within`, {
      ...loaded,
      maleInvestigations: [],
    });
    await page.remove(record);
    await state(`${where}, removed`, {
      ...loaded,
      maleInvestigations: [semenTest('No record of this investigation.')],
      workup: [...loaded.workup, 'semen analysis'],
    });
    await page.add(facts.find((fact) => fact.input === record));
    await state(`${where}, first record entered again`, loaded);
  });

  journey('Scenario, raised TSH', async (where) => {
    const { loaded } = VIGNETTES[2];
    const record = 'TSH result';
    const [, ...others] = loaded.investigations;
    const answered = {
      ...loaded,
      investigations: [known('Thyroid function assessment', 'Result recorded', 'TSH'), ...others],
    };
    const raised = { ...answered, consider: [[N.thyroid, ['E064'], [record]]] };
    await page.start('Vignette 3');
    await page.assess();
    await state(`${where}, before`, loaded);
    const first = withoutIds(page.last());
    await page.add({ person: FEMALE, input: record, classification: 'Raised' });
    await state(`${where}, raised`, raised);
    await page.edit(record, { classification: 'Normal' });
    await state(`${where}, corrected to normal`, answered);
    await page.remove(record);
    await state(`${where}, removed`, loaded);
    same(where, 'after the removal, the answer is the first one', first, withoutIds(page.last()));
    await page.add({
      person: FEMALE,
      input: record,
      entry: '7.5',
      unit: 'mIU/L',
      rangeLow: '0.35',
      rangeHigh: '4.94',
    });
    const shown = await state(`${where}, number above the entered range`, raised);
    says(where, 'the comparison is shown', shown[FEMALE].text, ['Above reference range']);
  });

  journey('Galactorrhea and prolactin', async (where) => {
    const { loaded } = VIGNETTES[2];
    const record = 'Prolactin result';
    const symptom = 'Milky nipple discharge (galactorrhea)';
    const symptomOnly = {
      ...loaded,
      supported: [[N.prolactin, ['E060'], [symptom]]],
    };
    const [, ...others] = loaded.investigations;
    const open = {
      ...symptomOnly,
      investigations: [prolactinTest, ...loaded.investigations],
    };
    await page.start('Vignette 3');
    await page.assess();
    await page.remove(record);
    const shown = await state(`${where}, no prolactin result`, open);
    says(
      where,
      'galactorrhea is the reason',
      shown[FEMALE].investigations.Outstanding?.find((i) => i.name === 'Prolactin measurement')
        ?.text ?? '',
      ['Relevant because', 'galactorrhea'],
    );
    await page.add({
      person: FEMALE,
      input: record,
      classification: 'Raised',
    });
    await state(`${where}, raised result`, loaded);
    await page.edit(record, { classification: 'Normal' });
    await state(`${where}, normal result`, symptomOnly);
    await page.remove(record);
    await state(`${where}, result removed`, open);
    await page.edit(symptom, { state: 'No' });
    await state(`${where}, galactorrhea absent`, {
      ...loaded,
      supported: [],
      investigations: others,
    });
  });

  journey('Age of both partners', async (where) => {
    const sent = page.exchanges.length;
    await page.start('Start an empty case');
    await page.add({ person: MALE, input: 'Age', entry: '40' });
    await page.press('Assess this case');
    await page.wait(`!!document.querySelector('form.editor')`);
    const form = await page.run(
      `({ text: document.querySelector('main').textContent, name: document.querySelector('form.editor').getAttribute('aria-label'), focus: document.activeElement.name })`,
    );
    same(
      where,
      'nothing is sent without the age of the Female partner',
      sent,
      page.exchanges.length,
    );
    says(where, 'the application asks for the age', form.text, [
      'Enter the age of the Female partner to start the assessment.',
    ]);
    same(
      where,
      'the age field is open and has the focus',
      ['Age, Female partner', 'entry'],
      [form.name.replace(/^.*?(Age, )/, '$1'), form.focus],
    );
    await page.type('entry', '30');
    await page.confirm();
    await page.assess();
    same(
      where,
      'both ages are sent for the right person',
      ['PARTNER_ONE 30 years', 'PARTNER_TWO 40 years'],
      sorted(content(page.last().sent).map((r) => `${r.person} ${r.entry}`)),
    );
    await state(`${where}, both ages`, { supported: [], workup: WORKUP });
    await page.remove('Age, Male partner');
    await state(`${where}, without the age of the Male partner`, {
      supported: [],
      workup: WORKUP,
    });
  });

  journey('PCOS criteria at 17 and 18 years', async (where) => {
    const female = (input, more) => ({ person: FEMALE, input, ...more });
    const age = (entry) => female('Age', { entry });
    const facts = [
      age('18'),
      female('Testosterone result', { classification: 'Raised' }),
      female('Polycystic ovarian morphology', { state: 'Present' }),
    ];
    const pcos = async (at) => {
      const shown = await page.results();
      await agreesWithBackend(`${where}, ${at}`, shown);
      const { causes: groups, investigations: tests } = shown[FEMALE];
      const group = Object.keys(groups).find((key) => groups[key].some((c) => c.name === N.pcos));
      return {
        group,
        card: groups[group]?.find((c) => c.name === N.pcos),
        tests: names(tests.Outstanding),
      };
    };
    await enter(facts);
    await page.assess();
    let shown = await pcos('18 years');
    same(where, 'two features at 18 years', SUPPORTED, shown.group);
    await page.edit('Age, Female partner', { entry: '17.9' });
    shown = await pcos('17.9 years');
    same(where, 'the same features at 17.9 years', CONSIDER, shown.group);
    await page.edit('Age, Female partner', { entry: '17' });
    shown = await pcos('17 years');
    same(where, 'the same features at 17 years', CONSIDER, shown.group);
    says(
      where,
      'polycystic ovaries do not count at 17 years',
      (shown.card?.features['Does not count at the recorded age'] ?? []).join(' '),
      ['Polycystic ovarian morphology'],
    );
    says(where, '18 years is not attributed to a source', shown.card?.text ?? '', [
      'a convention of this application, not of the cited source',
    ]);
    check(
      `${where}: no ultrasound for polycystic ovaries at 17 years`,
      !shown.tests.includes('Pelvic ultrasound'),
      shown.tests,
    );
    await page.add(
      female('Menstrual pattern', {
        shortestCycle: '50',
        classification: 'Oligomenorrhea',
      }),
    );
    shown = await pcos('17 years, infrequent periods');
    same(where, 'androgen excess and infrequent periods at 17 years', SUPPORTED, shown.group);
  });

  journey('New classification and investigation inputs', async (where) => {
    const { loaded: after } = VIGNETTES[0];
    await page.start('Vignette 1');
    await page.assess();
    // The link of a suggestion leads to its questions; the answer ends the suggestion.
    await page.show('Results');
    await page.wait(`!!document.querySelector('app-results')`);
    const test = '17-hydroxyprogesterone measurement';
    // The same link also stands at the open question, so the one of the card is used.
    await page.followCard(test);
    const form = await page.run(
      `({ name: document.querySelector('form.editor').getAttribute('aria-label'), answers: ['applicability', 'performance'].map((n) => document.querySelector('form.editor [name=' + n + ']').value) })`,
    );
    check(
      `${where}: the link of the suggestion opens its form`,
      form.name.includes(test),
      form.name,
    );
    same(where, 'nothing is answered in advance', ['', ''], form.answers);
    await page.fill({ applicability: 'Not applicable' });
    await page.confirm();
    const others = after.investigations.slice(1);
    await state(`${where}, 17-hydroxyprogesterone not applicable`, {
      ...after,
      investigations: [known(test, 'Not applicable', 'Recorded as not applicable.'), ...others],
    });
    await page.edit(test, {
      applicability: 'Applicable',
      performance: 'Performed',
      description: 'within the range',
    });
    await state(`${where}, 17-hydroxyprogesterone performed`, {
      ...after,
      investigations: [known(test, 'Performed', 'Recorded as performed'), ...others],
    });
    await page.remove(test);
    await state(`${where}, 17-hydroxyprogesterone removed`, after);
    await page.add({
      person: FEMALE,
      input: 'FSH and LH measurement',
      performance: 'Not performed',
    });
    await state(`${where}, FSH and LH not performed`, {
      ...after,
      investigations: after.investigations.map((i) =>
        i.name === 'FSH and LH measurement' ? { ...i, says: ['Recorded as not performed.'] } : i,
      ),
    });
    await page.remove('FSH and LH measurement');
    await page.add({
      person: FEMALE,
      input: 'FSH result',
      classification: 'Normal',
    });
    await state(`${where}, FSH without LH`, {
      ...after,
      investigations: after.investigations.map((i) =>
        i.name === 'FSH and LH measurement'
          ? { ...i, says: ['Recorded: FSH', 'Not recorded: LH'] }
          : i,
      ),
    });
  });

  journey('Unclear classifications', async (where) => {
    const { loaded } = VIGNETTES[5];
    await page.start('Vignette 6');
    await page.assess();
    let left = loaded;
    for (const [record, label] of [
      ['Uterine structural findings', 'Unclear'],
      ['Tubal patency assessment', 'Unclear'],
      ['Semen analysis', 'Unclear'],
      ['Menstrual pattern', 'Other or ambiguous'],
    ]) {
      await page.edit(record, { classification: label });
      left = { ...left, supported: [], causeSays: {} };
      // E058: ovulation is a question for irregular or ambiguous periods. The progesterone result
      // of the vignette answers it, so the test is named but not suggested.
      if (record === 'Menstrual pattern')
        left.investigations = [known('Ovulation assessment', 'Result recorded', 'Progesterone')];
      await state(`${where}, ${record} ${label}`, left);
    }
    await page.edit('Uterine structural findings', {
      classification: 'Does not affect the cavity',
    });
    await state(`${where}, does not affect the cavity`, left);
  });

  journey('Guided numbers, descriptions and a recorded progesterone result', async (where) => {
    const { loaded } = VIGNETTES[2];
    const record = 'Progesterone result';
    const ovulation = 'Ovulation assessment';
    await page.start('Vignette 3');
    await page.assess();
    let shown = await page.results();
    check(
      `${where}: ovulation assessment is suggested without a result`,
      names(shown[FEMALE].investigations.Outstanding).includes(ovulation),
    );
    await page.show('Case information');
    await page.openForm(FEMALE, record);
    same(where, 'letters are not taken over', '', await page.attempt('entry', { text: 'low' }));
    await page.type('entry', '2.10');
    same(where, 'the wheel changes nothing', '2.10', await page.attempt('entry', { wheel: -240 }));
    await page.key('ArrowUp', 38);
    same(
      where,
      'an arrow key does',
      '2.11',
      await page.run(`acceptance.find.field('entry').value`),
    );
    await page.key('ArrowDown', 40);
    await page.select('unit', 'ng/mL');
    await page.confirm();
    const recorded = async (at) => {
      shown = await page.results();
      await agreesWithBackend(`${where}, ${at}`, shown);
      const found = Object.entries(shown[FEMALE].investigations).flatMap(([status, cards]) =>
        cards.filter((card) => card.name === ovulation).map(() => status),
      );
      same(`${where}, ${at}`, 'the test is not suggested again', ['Result recorded'], found);
      same(
        `${where}, ${at}`,
        'the supported causes are the same',
        sorted(loaded.supported.map(([name]) => name)),
        names(shown[FEMALE].causes[SUPPORTED]),
      );
    };
    await recorded('a number without an interpretation');
    for (const label of ['Does not establish ovulation', 'Unclear', 'Confirms ovulation']) {
      await page.edit(record, { classification: label });
      await recorded(label);
    }
    const before = withoutIds(page.last()).candidates;
    await page.edit('Milky nipple discharge (galactorrhea)', {
      description: 'no discharge, normal',
    });
    same(where, 'a description changes no cause', before, withoutIds(page.last()).candidates);
  });

  journey('Investigations that are not suggested, opened one by one', async (where) => {
    await page.start('Vignette 2');
    await page.assess();
    const closed = async () => {
      const { investigations: groups } = (await page.run('acceptance.results()'))[FEMALE];
      return Object.fromEntries(
        Object.values(groups)
          .flat()
          .map((c) => [c.name, c.closed]),
      );
    };
    const all = [
      'FSH and LH measurement',
      'Prolactin measurement',
      'Thyroid function assessment',
      'Androgen assessment',
      'Pelvic ultrasound',
    ];
    const wanted = (...open) =>
      Object.fromEntries(sorted(all).map((name) => [name, !open.includes(name)]));
    const now = async () =>
      Object.fromEntries(
        sorted(Object.entries(await closed()).map((e) => e.join('|'))).map((e) => [
          e.split('|')[0],
          e.split('|')[1] === 'true',
        ]),
      );
    const toggle = (name) => page.toggle(`More about this investigation: ${name}`);
    await page.results();
    same(where, 'all start closed', wanted(), await now());
    await toggle('Androgen assessment');
    same(where, 'one opens alone', wanted('Androgen assessment'), await now());
    await toggle('Prolactin measurement');
    same(
      where,
      'a second opens beside it',
      wanted('Androgen assessment', 'Prolactin measurement'),
      await now(),
    );
    await toggle('Androgen assessment');
    same(where, 'one closes alone', wanted('Prolactin measurement'), await now());
    await page.key('Enter', 13, { text: '\r' });
    same(
      where,
      'the keyboard opens it again',
      wanted('Androgen assessment', 'Prolactin measurement'),
      await now(),
    );
  });

  journey('A deliberately wrong expectation is detected', async (where) => {
    const { loaded } = VIGNETTES[5];
    await page.start('Vignette 6');
    await page.assess();
    const differences = [];
    check = (name, passed, detail) => passed || differences.push({ name, ...detail });
    try {
      await state(where, {
        ...loaded,
        causeSays: {},
        supported: [[N.endometriosis, ['E052'], ['Painful periods (dysmenorrhea)']]],
      });
    } finally {
      check = report;
    }
    same(
      where,
      'only this difference is reported, with the expected and the actual result',
      [
        {
          name: `${where}, ${FEMALE}: ${SUPPORTED}`,
          expected: [N.endometriosis],
          actual: [N.uterine],
        },
      ],
      differences,
    );
  });

  return async () => {
    for (const [name, steps] of list) {
      if (!only(name)) continue;
      const problems = report.failures();
      try {
        await steps(name);
      } catch (error) {
        check(`${name}: can be completed`, false, String(error?.message ?? error).slice(0, 2500));
      }
      const found = report.failures() - problems;
      console.log(`${found ? 'FAIL' : 'ok  '} ${name}${found ? ` (${found} differences)` : ''}`);
    }
  };
}
