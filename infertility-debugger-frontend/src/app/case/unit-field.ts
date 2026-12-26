import { Component, computed, input, linkedSignal, output } from '@angular/core';

import type { UnitRule } from '../model/value-rules';

const OTHER = 'other';

/** The units of an input. None is preselected, and none is converted (GDI-003, GDI-023, GDI-024). */
@Component({
  selector: 'app-unit-field',
  template: `
    <label class="field">
      <span>{{ label() }}</span>
      <select [name]="control()" (change)="choose($event)">
        <option value="" [selected]="!choice()">Choose unit</option>
        @for (item of units(); track item.unit) {
          <option [value]="item.unit" [selected]="choice() === item.unit">{{ item.unit }}</option>
        }
        @if (other()) {
          <option value="other" [selected]="choice() === 'other'">Other</option>
        }
      </select>
    </label>
    @if (choice() === 'other') {
      <label class="field">
        <span>Other unit</span>
        <input type="text" [name]="control() + 'Text'" [value]="value()" (input)="write($event)" />
      </label>
    }
  `,
})
export class UnitField {
  readonly label = input('Unit');
  /** The name of the form control. */
  readonly control = input.required<string>();
  readonly value = input.required<string>();
  readonly units = input.required<readonly UnitRule[]>();
  readonly other = input(false);
  readonly changed = output<string>();

  protected readonly choice = linkedSignal<string, string>({
    source: this.value,
    computation: (value, previous) => {
      if (previous?.value === OTHER) return OTHER;
      return !value || this.units().some(({ unit }) => unit === value) ? value : OTHER;
    },
  });
  /** “Other” was chosen, and the unit is not written yet. */
  readonly unfinished = computed(() => this.choice() === OTHER && !this.value().trim());

  protected choose(event: Event): void {
    const { value } = event.target as HTMLSelectElement;
    this.choice.set(value);
    this.changed.emit(value === OTHER ? '' : value);
  }

  protected write(event: Event): void {
    this.changed.emit((event.target as HTMLInputElement).value.trimStart());
  }
}
