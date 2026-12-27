import { Component, computed, ElementRef, input, output, signal, viewChild } from '@angular/core';

import type { SubjectKey } from '../model/case';
import { permitsSubject } from '../model/case';
import type { InputDefinition } from '../model/input-catalog';
import { OTHER_INFORMATION, searchInputs } from '../model/input-catalog';
import { isRequired } from '../model/required-age';

/** Search or browse the inputs of one section, in the same order for every case (FCI-011, FCI-012). */
@Component({
  selector: 'app-input-picker',
  template: `
    <label class="field">
      <span>Search clinical inputs</span>
      <input
        #search
        type="search"
        [value]="query()"
        (input)="query.set($any($event.target).value)"
      />
    </label>
    @if (groups().length === 0) {
      <p role="status">
        Nothing in this section matches this search. It may belong to another section. You can also
        record it as Other information, below.
      </p>
    }
    <div class="picker">
      @for (group of groups(); track group.name) {
        <h5>{{ group.name }}</h5>
        <ul>
          @for (item of group.inputs; track item.key) {
            <li>
              <button type="button" (click)="chosen.emit(item)">
                <strong>{{ item.name }}</strong>
                @if (item.description) {
                  <span>{{ item.description }}</span>
                }
                @if (required(item)) {
                  <span>Required for the assessment.</span>
                }
              </button>
            </li>
          }
        </ul>
      }
      <h5>Not in the list</h5>
      <ul>
        <li>
          <button type="button" (click)="chosen.emit(other)">
            <strong>{{ other.name }}</strong>
            <span>{{ other.description }}</span>
          </button>
        </li>
      </ul>
    </div>
  `,
})
export class InputPicker {
  readonly subject = input.required<SubjectKey>();
  readonly chosen = output<InputDefinition>();

  private readonly search = viewChild.required<ElementRef<HTMLInputElement>>('search');
  protected readonly other = OTHER_INFORMATION;
  protected readonly query = signal('');
  protected readonly groups = computed(() => {
    const groups: { name: string; inputs: InputDefinition[] }[] = [];
    const offered = searchInputs(this.query()).filter((item) =>
      permitsSubject(item, this.subject()),
    );
    for (const item of offered) {
      const group = groups.find((existing) => existing.name === item.group);
      if (group) group.inputs.push(item);
      else groups.push({ name: item.group, inputs: [item] });
    }
    return groups;
  });

  protected required(item: InputDefinition): boolean {
    return isRequired(item.key, this.subject());
  }

  /** The search field, the first control of the list, receives the focus when the list opens. */
  firstControl(): HTMLElement {
    return this.search().nativeElement;
  }
}
