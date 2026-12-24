import { createHash } from 'node:crypto';
import { readFileSync } from 'node:fs';
import path from 'node:path';

/** The external data files the backend reads, with their paths in the repository and in the package. */
export const DATA_FILES = [
  'fertility-knowledge-graph/fertility-knowledge-graph.json',
  'fertility-knowledge-graph/data/graph.schema.json',
  'fertility-knowledge-graph/data/sources.json',
  'app-specification/task-011-v1-relationship-eligibility-policy.json',
  'app-specification/task-011-v1-relationship-eligibility-policy.schema.json',
  'app-specification/investigation-target-mappings-v1.json',
  'app-specification/investigation-target-mappings-v1.schema.json',
];

export const sha256 = (file) => createHash('sha256').update(readFileSync(file)).digest('hex');

/** The data files below `root` that are missing or differ from the recorded hashes. */
export function changedFiles(root, hashes) {
  return DATA_FILES.filter((name) => {
    try {
      return sha256(path.join(root, name)) !== hashes[name];
    } catch {
      return true;
    }
  });
}
