import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import type { ComponentFixture } from '@angular/core/testing';
import { TestBed } from '@angular/core/testing';

import { RESPONSES } from '../../testing/responses';
import { App } from '../app';
import { VIGNETTES } from '../model/vignettes';
import { CaseState } from './case-state';

const URL_OF_API = 'http://127.0.0.1:8080/api/assessments/evaluate';

/** Saving and opening a case (case files amendment, Section 7, criteria 8 and 9). */
describe('saving and opening a case', () => {
  let fixture: ComponentFixture<App>;
  let root: HTMLElement;
  let http: HttpTestingController;
  let state: CaseState;
  let written: { name: string; file: Blob }[];
  const { scrollIntoView } = Element.prototype;
  const { createObjectURL, revokeObjectURL } = URL;

  beforeEach(async () => {
    written = [];
    let last: Blob;
    Element.prototype.scrollIntoView = () => undefined;
    // jsdom cannot download, so the file is taken where the browser would take it.
    URL.createObjectURL = (file) => {
      last = file as Blob;
      return 'blob:case';
    };
    URL.revokeObjectURL = () => undefined;
    vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(function (
      this: HTMLAnchorElement,
    ) {
      expect(this.href).toBe('blob:case');
      written.push({ name: this.download, file: last });
    });
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(App);
    root = fixture.nativeElement as HTMLElement;
    document.body.append(root);
    http = TestBed.inject(HttpTestingController);
    state = TestBed.inject(CaseState);
    await fixture.whenStable();
  });
  afterEach(() => {
    root.remove();
    Object.assign(URL, { createObjectURL, revokeObjectURL });
    Element.prototype.scrollIntoView = scrollIntoView;
    vi.restoreAllMocks();
    http.verify();
    expect(localStorage).toHaveLength(0);
    expect(sessionStorage).toHaveLength(0);
  });

  const dialog = () => root.querySelector('.dialog');
  async function click(label: string, within: Element = root): Promise<void> {
    [...within.querySelectorAll('button')]
      .find((item) => (item.textContent!.trim() || item.ariaLabel || '').startsWith(label))!
      .click();
    await fixture.whenStable();
  }
  async function type(name: string, value: string): Promise<void> {
    const field = root.querySelector<HTMLInputElement>(`.dialog [name="${name}"]`)!;
    field.value = value;
    field.dispatchEvent(new Event('input'));
    await fixture.whenStable();
  }
  const value = (name: string) =>
    root.querySelector<HTMLInputElement>(`.dialog [name="${name}"]`)!.value;
  async function save(title: string, text = ''): Promise<File> {
    await click('Save case');
    await type('title', title);
    await type('caseText', text);
    await click('Save as file');
    const { name, file } = written.at(-1)!;
    return new File([file], name);
  }
  /** Chooses a file on the start page, as the window for files does. */
  async function choose(file: File): Promise<void> {
    if (!root.querySelector('app-start-case')) await click('Start or load another case');
    const input = root.querySelector<HTMLInputElement>('input[type="file"]')!;
    Object.defineProperty(input, 'files', { value: [file], configurable: true });
    input.dispatchEvent(new Event('change'));
    await vi.waitFor(async () => {
      await fixture.whenStable();
      expect(
        dialog() ??
          root.querySelector('app-start-case .failure') ??
          root.querySelector('[role="tablist"]'),
      ).not.toBeNull();
    });
  }
  const change = async () => {
    const record = state.current()!.records.at(-1)!;
    state.correct({ ...record, description: `${record.description} changed` });
    await fixture.whenStable();
  };

  it.each([1, 2, 3, 4, 5, 6, 7])(
    'opens a saved case with the same records, title and text: %i (criterion 8)',
    async (vignette) => {
      state.start(vignette);
      await fixture.whenStable();
      const before = state.current()!;
      const file = await save(`Copy ${vignette}`, 'First line\nsecond line');
      expect(file.name).toBe(`Copy ${vignette}.case.json`);
      await click('Clear case');
      await click('Clear the case');
      expect(state.current()).toBeNull();
      await choose(file);
      const after = state.current()!;
      expect(after.records).toEqual(before.records);
      expect(after.caseId).not.toBe(before.caseId);
      const text = root.querySelector('.case-text')!;
      expect(text.querySelector('h2')!.textContent).toBe(`Copy ${vignette}`);
      expect(text.querySelector('.entered')!.textContent).toBe('First line\nsecond line');
      // Nothing is assessed until the doctor asks for it (CFC-052).
      expect(state.result()).toBeNull();
      expect(root.textContent).toContain('Assess this case');
    },
  );

  it('writes only what was entered, also when there is a result (CFC-021, CFC-050)', async () => {
    state.start(1);
    await fixture.whenStable();
    await click('Assess this case');
    const request = http.expectOne(URL_OF_API);
    expect(JSON.stringify(request.request.body)).not.toContain('Vignette 1');
    request.flush({ ...RESPONSES['vignette-1'], caseId: request.request.body.caseId });
    await fixture.whenStable();
    await click('Save case');
    expect(value('title')).toBe('Vignette 1');
    expect(value('caseText')).toBe(VIGNETTES[0].description);
    await click('Save as file');
    expect(written[0].file.type).toBe('application/json');
    expect(JSON.parse(await written[0].file.text())).toEqual(VIGNETTES[0]);
    // The result stays and is not outdated.
    expect(state.stale()).toBe(false);
    expect(state.result()).not.toBeNull();
  });

  it('warns before saving, asks for a title, and can be cancelled (CFC-050, CFC-051)', async () => {
    await click('Start an empty case');
    await click('Save case');
    expect(dialog()!.textContent!.replace(/\s+/g, ' ')).toContain(
      'The file is not encrypted. It contains health information and can be read by anyone who can open it. Do not include names or contact details.',
    );
    expect(document.activeElement).toBe(root.querySelector('[name="title"]'));
    await type('title', '   ');
    await click('Save as file');
    expect(dialog()!.querySelector('[role="alert"]')!.textContent).toContain('Enter a title.');
    await click('Cancel', dialog()!);
    expect(dialog()).toBeNull();
    expect(document.activeElement!.textContent).toContain('Save case');
    await click('Save case');
    dialog()!.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    await fixture.whenStable();
    expect(dialog()).toBeNull();
    expect(written).toEqual([]);
  });

  it('says that an entry that is not confirmed is not in the file, and keeps it open', async () => {
    state.start(1);
    await fixture.whenStable();
    await click('Edit', root.querySelector('article')!);
    const entry = root.querySelector<HTMLInputElement>('form [name="entry"]')!;
    entry.value = '37';
    entry.dispatchEvent(new Event('input'));
    await fixture.whenStable();
    await click('Save case');
    expect(dialog()!.textContent).toContain('The open entry is not confirmed');
    await click('Save as file');
    expect(await written[0].file.text()).not.toContain('"37"');
    expect(root.querySelector<HTMLInputElement>('form [name="entry"]')!.value).toBe('37');
  });

  it('names changes since the last saving before a case is replaced or cleared (CFC-055)', async () => {
    const UNSAVED = 'has changes that were not saved as a file';
    const SAVED = 'has no changes since it was opened or last saved';
    const question = async (action: string) => {
      await click(action);
      if (action.startsWith('Start or')) await click('Start an empty case');
      const { textContent } = dialog()!;
      await click('Cancel', dialog()!);
      if (action.startsWith('Start or')) await click('Back to the current case');
      return textContent;
    };
    state.start(1);
    await fixture.whenStable();
    for (const action of ['Clear case', 'Start or load another case']) {
      expect(await question(action)).toContain(SAVED);
      await change();
      expect(await question(action)).toContain(UNSAVED);
      await save('Changed');
      expect(root.querySelector('.status')!.textContent).toContain('Changed.case.json');
      expect(await question(action)).toContain(SAVED);
    }
    await change();
    // The message is about a file that no longer holds the case as it is.
    expect(root.querySelector('.status')!.textContent).not.toContain('Changed.case.json');
    for (const { id } of state.current()!.records) state.remove(id);
    await fixture.whenStable();
    expect(await question('Clear case')).toContain(UNSAVED);
  });

  it('says at the top that a case is kept only if it is saved (CFC-055)', () => {
    expect(root.querySelector('main .notice')!.textContent).toContain(
      'A case is kept only if you save it as a file.',
    );
  });

  it('refuses a wrong file, says why, and keeps the current case (CFC-053)', async () => {
    state.start(1);
    await fixture.whenStable();
    await change();
    const before = state.current();
    const wrong = { ...VIGNETTES[1], couple: [{ input: 'symptom.acne', answer: 'YES' }] };
    await choose(new File([JSON.stringify(wrong)], 'wrong.case.json'));
    const failure = root.querySelector('app-start-case .failure')!;
    expect(failure.getAttribute('role')).toBe('alert');
    const said = failure.textContent!.replace(/\s+/g, ' ');
    expect(said).toContain('“wrong.case.json” was not opened. The current case is unchanged.');
    expect(said).toContain(
      'Couple, record 1 (Acne): This input does not belong to the section Couple.',
    );
    expect(state.current()).toBe(before);
    expect(state.unsaved()).toBe(true);
    // A correct file takes the message away, and is opened only after the question.
    await choose(new File([JSON.stringify(VIGNETTES[1])], 'right.case.json'));
    expect(root.querySelector('app-start-case .failure')).toBeNull();
    expect(state.current()).toBe(before);
    await click('Cancel', dialog()!);
    expect(state.current()).toBe(before);
    await choose(new File([JSON.stringify(VIGNETTES[1])], 'right.case.json'));
    await click('Replace the case');
    expect(state.current()!.title).toBe('Vignette 2');
    expect(state.unsaved()).toBe(false);
  });

  it('shows at most ten reasons and says how many more there are', async () => {
    const female = Array.from({ length: 13 }, () => ({ input: 'symptom.acne' }));
    await choose(new File([JSON.stringify({ ...VIGNETTES[0], female })], 'many.case.json'));
    const failure = root.querySelector('app-start-case .failure')!;
    expect(failure.textContent).toContain('No case was started.');
    expect(failure.querySelectorAll('li')).toHaveLength(10);
    expect(failure.textContent).toContain('3 more problems were found.');
  });
});
