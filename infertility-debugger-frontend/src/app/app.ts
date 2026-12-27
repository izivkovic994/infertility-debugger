import {
  afterNextRender,
  Component,
  computed,
  ElementRef,
  inject,
  Injector,
  signal,
  viewChild,
} from '@angular/core';

import { CaseInformation } from './case/case-information';
import { CaseState } from './case/case-state';
import { SaveCase } from './case/save-case';
import { StartCase } from './case/start-case';
import { W15 } from './model/required-age';
import { Results } from './results/results';
import type { ResultLink } from './shared/investigation-link';
import { FollowedLink } from './shared/investigation-link';
import type { SectionPage } from './shared/open-sections';
import { PageTabs } from './shared/page-tabs';
import { removalText } from './shared/prompt-texts';
import { Prompt, Prompts } from './shared/prompts';
import { SectionControls } from './shared/section-controls';

@Component({
  selector: 'app-root',
  imports: [CaseInformation, PageTabs, Prompt, Results, SaveCase, SectionControls, StartCase],
  templateUrl: './app.html',
})
export class App {
  protected readonly state = inject(CaseState);
  private readonly prompts = inject(Prompts);
  private readonly followed = inject(FollowedLink);
  private readonly injector = inject(Injector);
  protected readonly information = viewChild(CaseInformation);
  protected readonly ageRequired = W15;
  protected readonly screen = signal<SectionPage>('case');
  protected readonly starting = signal(false);
  protected readonly saving = signal(false);
  private readonly savedFile = signal<string | null>(null);
  private readonly saveButton = viewChild<ElementRef<HTMLButtonElement>>('save');
  /** The file with the case as it is now. */
  protected readonly savedAs = computed(() => (this.state.unsaved() ? null : this.savedFile()));
  protected readonly failureText = computed(() => {
    switch (this.state.failure()?.kind) {
      case 'validation':
        return 'The assessment did not accept some entries. They are listed under Case information. Nothing was changed.';
      case 'application':
        return 'The application had a technical problem and no assessment was made. This is not caused by the clinical information.';
      case 'internal':
        return 'The assessment could not be completed. The case is unchanged.';
      case 'no-response':
        return 'No assessment was received. The case is unchanged.';
      default:
        return '';
    }
  });

  protected async show(screen: SectionPage): Promise<void> {
    if (screen !== this.screen() && (await this.prompts.mayLeaveEdit())) this.screen.set(screen);
  }

  /** Results have no unfinished edit, so nothing can be lost here. */
  protected openQuestion(link: ResultLink): void {
    this.followed.follow(link);
    this.screen.set('case');
  }

  protected async startAnother(): Promise<void> {
    if (await this.prompts.mayLeaveEdit()) this.starting.set(true);
  }

  protected saveClosed(name: string | null): void {
    this.saving.set(false);
    if (name) this.savedFile.set(name);
    this.saveButton()?.nativeElement.focus();
  }

  protected started(): void {
    this.savedFile.set(null);
    this.starting.set(false);
    this.screen.set('case');
  }

  protected async clear(): Promise<void> {
    if (!(await this.prompts.mayLeaveEdit())) return;
    if (
      (this.state.current()?.records.length || this.state.unsaved()) &&
      !(await this.prompts.ask(removalText(this.state.unsaved()), 'Clear the case'))
    ) {
      return;
    }
    this.state.clear();
    this.started();
  }

  /** Opens the age field of the Female partner, from both screens (W15, FWF-092). */
  protected async enterAge(): Promise<void> {
    if (!(await this.prompts.mayLeaveEdit())) return;
    this.screen.set('case');
    afterNextRender(() => this.information()?.enterAge(), { injector: this.injector });
  }

  /** An unfinished edit is not part of the case, so the doctor decides about it first. */
  protected async assess(): Promise<void> {
    if (this.state.ageMissing()) return this.enterAge();
    if (!(await this.prompts.mayLeaveEdit())) return;
    this.state.assess();
    this.screen.set('results');
  }
}
