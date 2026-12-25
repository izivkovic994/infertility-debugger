/**
 * Stores real backend responses for the scenarios used by the unit tests. Needs the backend on
 * http://127.0.0.1:8080, or its address as the first argument. Run it after an approved change to
 * the graph, the mappings or the API: `npm run fixtures`. The prepared cases are sent unchanged.
 */
import { writeFileSync } from 'node:fs';

import { toRequest } from '../src/app/api/request';
import { PREPARED_CASES } from '../src/testing/prepared-cases';
import { SCENARIOS, scenarioCase } from '../src/testing/scenarios';

const base = process.argv[2] ?? 'http://127.0.0.1:8080';

for (const name of Object.keys(SCENARIOS)) {
  const response = await fetch(`${base}/api/assessments/evaluate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(PREPARED_CASES[name] ?? toRequest(scenarioCase(name))),
  });
  if (!response.ok) throw new Error(`${name}: ${response.status} ${await response.text()}`);
  writeFileSync(`src/testing/responses/${name}.json`, `${JSON.stringify(await response.json())}\n`);
}
