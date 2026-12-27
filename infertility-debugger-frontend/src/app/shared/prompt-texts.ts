const REMOVED = 'The current case and its result will be removed and cannot be restored.';

/** Asked before a case is replaced or cleared. It names changes that are in no file (CFC-055). */
export function removalText(unsaved: boolean): string {
  return unsaved
    ? `This case has changes that were not saved as a file. ${REMOVED} Continue?`
    : `${REMOVED} It has no changes since it was opened or last saved. Continue?`;
}
