import { ORIGIN } from './app-protocol.mjs';

/**
 * The only download of the application: a case the doctor saves (CFC-057). It comes from the
 * packaged page itself, and only from an action of the doctor.
 */
export function isCaseDownload({ url, name, type, byUser }) {
  return (
    byUser &&
    url.startsWith(`blob:${ORIGIN}/`) &&
    type === 'application/json' &&
    /^[^<>:"/\\|?*]+\.case\.json$/.test(name)
  );
}

/** Asks with the dialog of Windows where the case is saved. Every other download is stopped. */
export function allowOnlyCases(event, item) {
  const name = item.getFilename();
  const allowed = isCaseDownload({
    url: item.getURL(),
    name,
    type: item.getMimeType(),
    byUser: item.hasUserGesture(),
  });
  if (!allowed) return event.preventDefault();
  item.setSaveDialogOptions({
    title: 'Save case',
    defaultPath: name,
    filters: [{ name: 'Case file', extensions: ['json'] }],
  });
}
