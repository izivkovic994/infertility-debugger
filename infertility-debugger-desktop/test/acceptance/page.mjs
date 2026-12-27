// Uses the page of the packaged application as a doctor does: real mouse clicks and typed text on
// what is visible, found by its name. Reads the results by their headings, not by their layout.
import http from 'node:http';

const ASSESSMENT = '/api/assessments/evaluate';
const quote = (value) => JSON.stringify(value);

/** Runs in the page. Only looks things up; it never changes the application. */
function pageHelpers() {
  const clean = (text) => (text ?? '').replace(/\s+/g, ' ').trim();
  const name = (element) => clean(element.getAttribute('aria-label') ?? element.textContent);
  const all = (root, selector) => [...root.querySelectorAll(selector)];
  const seen = (element) => element.checkVisibility();
  const only = (found, what) => {
    if (found.length !== 1) throw new Error(`${found.length} visible elements for: ${what}`);
    return found[0];
  };
  const root = () => document.querySelector('.dialog') ?? document;

  const find = {
    button(label) {
      const shown = all(root(), 'button').filter(seen);
      const exact = shown.filter((button) => name(button) === label);
      return only(
        exact.length ? exact : shown.filter((button) => name(button).startsWith(label)),
        `button "${label}"`,
      );
    },
    input: (label) =>
      only(
        all(document, '.picker button').filter(
          (b) => clean(b.querySelector('strong').textContent) === label,
        ),
        `input "${label}" in the list`,
      ),
    field: (field) =>
      only(
        all(document, `form.editor [name="${field}"]`).filter((e) => e.type !== 'radio' && seen(e)),
        `field "${field}"`,
      ),
    choice: (field, label) =>
      only(
        all(document, `form.editor input[type=radio][name="${field}"]`)
          .map((radio) => radio.closest('label'))
          .filter((e) => clean(e.textContent) === label && seen(e)),
        `choice "${label}" of "${field}"`,
      ),
    cardLink: (label) =>
      only(
        all(document, 'app-investigation-card')
          .filter((card) => clean(card.querySelector('h5').textContent) === label)
          .flatMap((card) => all(card, 'button').filter(seen)),
        `link of the investigation "${label}"`,
      ),
    summary: (label) =>
      only(
        all(document, 'summary').filter((e) => seen(e) && name(e).startsWith(label)),
        `section "${label}"`,
      ),
  };

  /** What is readable in an element without opening "Reference details". */
  const readable = (element) => {
    const copy = element.cloneNode(true);
    for (const summary of all(copy, 'details > summary'))
      if (name(summary).startsWith('Reference details')) summary.parentElement.remove();
    return clean(copy.textContent);
  };
  const part = (section, heading) =>
    all(section, 'app-result-part').find(
      (e) => clean(e.querySelector('h3').textContent) === heading,
    );
  /** The cards of one kind below the subheadings of a part. */
  const grouped = (element, card, read) => {
    const groups = {};
    let heading = '';
    for (const e of element ? all(element, `h4, ${card}`) : []) {
      if (e.tagName === 'H4') heading = clean(e.textContent);
      else (groups[heading] ??= []).push(read(e));
    }
    return groups;
  };
  /** The cards of one of the four groups that start closed, if it has any. */
  const group = (section, title, card, read, key = title) => {
    const element = all(section, 'app-result-group').find(
      (e) => clean(e.querySelector('.group-title').textContent) === title,
    );
    const cards = all(element, card).map(read);
    return cards.length ? { [key]: cards } : {};
  };
  const cause = (card) => ({
    name: clean(card.querySelector('h5').textContent),
    records: [
      ...new Set(
        all(card, '.basis app-supporting-record strong').map((e) =>
          clean(e.textContent).replace(/: .*$/, ''),
        ),
      ),
    ],
    met: all(card, '.relationship')
      .filter((e) => e.querySelector('.outcome'))
      .map((e) => [
        clean(e.querySelector('.ids')?.textContent),
        clean(e.querySelector('.outcome').textContent),
      ]),
    features: Object.fromEntries(
      all(card, '.features > div').map((e) => [
        clean(e.querySelector('dt').textContent),
        all(e, 'dd').map((d) => clean(d.textContent)),
      ]),
    ),
    citations: all(card, '.citation').map((e) => clean(e.textContent)),
    notFitting: all(card, '.not-fitting').map((e) => clean(e.textContent)),
    text: readable(card),
  });
  const investigation = (card) => ({
    name: clean(card.querySelector('h5').textContent),
    citations: all(card, '.citation').map((e) => clean(e.textContent)),
    text: readable(card),
    full: clean(card.textContent),
    closed: card.querySelector('details.more') ? !card.querySelector('details.more').open : null,
  });
  const section = (label) => {
    const element = document.querySelector(`main section.subject-section[aria-label="${label}"]`);
    return {
      causes: {
        ...group(element, 'Supported causes', 'app-candidate-card', cause),
        ...group(element, 'Causes to consider', 'app-candidate-card', cause),
        ...grouped(part(element, 'Other causes'), 'app-candidate-card', cause),
      },
      investigations: {
        ...group(
          element,
          'Suggested investigations',
          'app-investigation-card',
          investigation,
          'Outstanding',
        ),
        ...grouped(part(element, 'Other investigations'), 'app-investigation-card', investigation),
      },
      classify: all(element, '.classify').map((e) => ({
        text: clean(e.textContent),
        link: name(e.querySelector('button')),
      })),
      workup: part(element, 'Basic work-up without a record')
        ? readable(part(element, 'Basic work-up without a record'))
        : '',
      notes: all(element, '.guideline-note').map((e) =>
        clean(e.querySelector('.note-text').textContent),
      ),
      text: readable(element),
    };
  };
  // Keeps a copy of each answer as the page received it. DevTools does not keep the content of
  // answers from a private scheme reliably. The request and the answer themselves are not touched.
  const answers = [];
  const { fetch } = window;
  window.fetch = async (...request) => {
    const response = await fetch(...request);
    if (response.url.endsWith('/api/assessments/evaluate')) {
      const index = answers.push(null) - 1;
      const copy = response.clone();
      copy.text().then((text) => (answers[index] = text));
    }
    return response;
  };

  window.acceptance = {
    answers,
    find,
    name,
    clean,
    seen,
    point(element) {
      element.scrollIntoView({ block: 'center', behavior: 'instant' });
      const box = element.getBoundingClientRect();
      const [x, y] = [box.x + box.width / 2, box.y + box.height / 2];
      const top = document.elementFromPoint(x, y);
      return {
        x,
        y,
        reachable: !!top && (element.contains(top) || top.contains(element)),
      };
    },
    results: () => ({
      'Female partner': section('Female partner'),
      'Male partner': section('Male partner'),
      Couple: section('Couple'),
      all: clean(document.querySelector('app-results').textContent),
      stale: !!document.querySelector('app-results .stale'),
    }),
  };
}

/** The packaged page, with every assessment it sent and received. */
export async function openPage({ send, listen, run }) {
  const exchanges = [];
  listen('Network.requestWillBeSent', ({ requestId, request }) => {
    if (request.method === 'POST' && request.url.endsWith(ASSESSMENT))
      exchanges.push({
        requestId,
        sent: request.postData,
        status: null,
        answer: null,
      });
  });
  listen('Network.responseReceived', ({ requestId, response }) => {
    const exchange = exchanges.find((item) => item.requestId === requestId);
    if (exchange) exchange.status = response.status;
  });
  await send('Network.enable', { maxPostDataSize: 1_000_000 });
  await run(`(${pageHelpers})()`);

  const pause = (ms) => new Promise((resolve) => setTimeout(resolve, ms));
  /** Waits until a lookup in the page succeeds, and reports its own message if it never does. */
  async function wait(expression, limit = 5000) {
    for (const end = Date.now() + limit; ; await pause(25)) {
      try {
        const value = await run(expression);
        if (value) return value;
        throw new Error(`Not true in the page: ${expression}`);
      } catch (error) {
        if (Date.now() > end) throw error;
      }
    }
  }
  async function clickOn(lookup) {
    // A form that just opened or closed still moves the page, so the target must have come to rest.
    let target;
    for (let before = ''; ; await pause(20)) {
      target = await wait(
        `(() => { const p = acceptance.point(acceptance.find.${lookup}); if (!p.reachable) throw new Error('Covered: ' + ${quote(lookup)}); return p; })()`,
      );
      if (before === quote(target)) break;
      before = quote(target);
    }
    const { x, y } = target;
    const mouse = { x, y, button: 'left', clickCount: 1 };
    await send('Input.dispatchMouseEvent', { ...mouse, type: 'mousePressed' });
    await send('Input.dispatchMouseEvent', { ...mouse, type: 'mouseReleased' });
    await pause(30);
  }
  const key = async (name, code, extra = {}) => {
    const event = {
      key: name,
      code: name,
      windowsVirtualKeyCode: code,
      ...extra,
    };
    await send('Input.dispatchKeyEvent', { type: 'keyDown', ...event });
    await send('Input.dispatchKeyEvent', { type: 'keyUp', ...event });
    await pause(30);
  };

  const page = {
    exchanges,
    run,
    wait,
    key,
    press: (label) => clickOn(`button(${quote(label)})`),
    toggle: (label) => clickOn(`summary(${quote(label)})`),
    choose: (field, label) => clickOn(`choice(${quote(field)}, ${quote(label)})`),
    async type(field, text) {
      await clickOn(`field(${quote(field)})`);
      await run(`document.activeElement.select()`);
      if (text) await send('Input.insertText', { text });
      else await key('Delete', 46);
      await wait(`acceptance.find.field(${quote(field)}).value === ${quote(text)}`);
    },
    /** Types letters or turns the wheel over a field, and returns what the field then holds. */
    async attempt(field, { text, wheel }) {
      await clickOn(`field(${quote(field)})`);
      if (text) await send('Input.insertText', { text });
      if (wheel) {
        const { x, y } = await run(`acceptance.point(acceptance.find.field(${quote(field)}))`);
        await send('Input.dispatchMouseEvent', {
          type: 'mouseWheel',
          x,
          y,
          deltaX: 0,
          deltaY: wheel,
        });
        await pause(200);
      }
      return run(`acceptance.find.field(${quote(field)}).value`);
    },
    /** The open list of a native selection is not part of the page, so the option is set directly. */
    select: (field, label) =>
      wait(`(() => {
        const list = acceptance.find.field(${quote(field)});
        const option = [...list.options].find((o) => acceptance.clean(o.textContent) === ${quote(label)});
        if (!option) throw new Error('No option ' + ${quote(label)});
        list.focus(); list.value = option.value;
        list.dispatchEvent(new Event('input', { bubbles: true }));
        list.dispatchEvent(new Event('change', { bubbles: true }));
        return true; })()`),
    formIsOpen: () => run(`!!document.querySelector('form.editor')`),
    /** Fills the open form. Only what is given is touched. */
    async fill({ state, entry, unit, rangeLow, rangeHigh, classification, ...more }) {
      if (state) await page.choose('state', state);
      if (more.applicability) await page.select('applicability', more.applicability);
      if (more.performance) await page.select('performance', more.performance);
      if (entry !== undefined) await page.type('entry', entry);
      if (unit) await page.select('unit', unit);
      if (more.shortestCycle) await page.type('shortestCycle', more.shortestCycle);
      if (more.longestCycle) await page.type('longestCycle', more.longestCycle);
      if (rangeLow) await page.type('rangeLow', rangeLow);
      if (rangeHigh) await page.type('rangeHigh', rangeHigh);
      if (classification) await page.choose('classification', classification);
      if (more.description) await page.type('description', more.description);
      if (more.context) {
        if (!(await run(`document.querySelector('form.editor details.source').open`)))
          await page.toggle('Source and details');
        await page.type('context', more.context);
      }
    },
    /** Opens the form of one input from the list of its section. */
    async openForm(person, input) {
      await page.press(`Add information, ${person}`);
      await clickOn(`input(${quote(input)})`);
      await wait(`!!document.querySelector('form.editor')`);
    },
    async confirm() {
      const before = exchanges.length;
      const reassessed = await run(
        `![...document.querySelectorAll('button')].some((b) => acceptance.clean(b.textContent) === 'Assess this case')`,
      );
      await page.press('Confirm ');
      await wait(`!document.querySelector('form.editor')`);
      if (reassessed) await page.answered(before);
    },
    /** Waits for the assessment that follows, and for its display. */
    async answered(before) {
      for (const end = Date.now() + 10_000; !exchanges[before]?.status; await pause(20))
        if (Date.now() > end)
          throw new Error(exchanges[before] ? 'No answer was received.' : 'No request was sent.');
      await wait(
        `!/An assessment is in progress/.test(document.querySelector('main').textContent)`,
      );
      exchanges[before].answer = await wait(`acceptance.answers[${before}]`);
    },
    async assess() {
      const before = exchanges.length;
      await page.press('Assess this case');
      await page.answered(before);
    },
    /** Opens the groups of the results as well, because they start closed (CFC-061). */
    async show(screen) {
      await page.press(screen);
      if (screen === 'Results' && (await run(`!!document.querySelector('app-result-group')`)))
        await page.press('Expand all');
    },
    async results() {
      await page.show('Results');
      await wait(`!!document.querySelector('app-results')`);
      return run('acceptance.results()');
    },
    async add({ person, input, ...content }) {
      await page.show('Case information');
      await page.openForm(person, input);
      await page.fill(content);
      await page.confirm();
    },
    async edit(record, content) {
      await page.show('Case information');
      await page.press(`Edit ${record}`);
      await page.fill(content);
      await page.confirm();
    },
    async remove(record) {
      await page.show('Case information');
      const before = exchanges.length;
      await page.press(`Remove ${record}`);
      await page.press('Remove');
      await page.answered(before);
    },
    async start(label) {
      if (!(await run(`!!document.querySelector('app-start-case')`)))
        await page.press('Start or load another case');
      await page.press(label);
      // The question appears after the page has drawn it, or not at all.
      await wait(
        `!!document.querySelector('.dialog') || !document.querySelector('app-start-case')`,
      );
      if (await run(`!!document.querySelector('.dialog')`)) await page.press('Replace the case');
      await wait(`!document.querySelector('app-start-case')`);
    },
    /** Follows the link on the card of an investigation to its questions. */
    async followCard(name) {
      await clickOn(`cardLink(${quote(name)})`);
      await wait(`!!document.querySelector('form.editor')`);
    },
    last: () => exchanges.at(-1),
  };
  return page;
}

/** Sends a request that the page already sent to the backend again, outside the page. */
export function askBackend(port, body) {
  return new Promise((resolve, reject) => {
    const request = http.request(
      {
        host: '127.0.0.1',
        port,
        path: ASSESSMENT,
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Content-Length': Buffer.byteLength(body),
        },
      },
      (response) => {
        const chunks = [];
        response.on('data', (chunk) => chunks.push(chunk));
        response.on('end', () => resolve(Buffer.concat(chunks).toString('utf8')));
      },
    );
    request.on('error', reject);
    request.end(body);
  });
}
