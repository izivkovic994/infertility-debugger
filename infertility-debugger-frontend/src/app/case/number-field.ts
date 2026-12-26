import { Component, computed, ElementRef, input, output, viewChild } from '@angular/core';

import { exactNumber, mayBecomeNumber, stepped } from '../model/numbers';
import type { Limits } from '../model/value-rules';

/**
 * A number as entered, with an up and a down control (GDI-010 to GDI-013). It is a text field with
 * its own steps, because a browser number field changes with the mouse wheel and rewrites the entry.
 */
@Component({
  selector: 'app-number-field',
  template: `
    <label class="field">
      <span>{{ label() }}</span>
      <span class="number">
        <input
          #field
          type="text"
          role="spinbutton"
          autocomplete="off"
          [attr.inputmode]="limits().wholeNumber ? 'numeric' : 'decimal'"
          [name]="control()"
          [attr.aria-label]="label()"
          [value]="value()"
          [attr.aria-valuenow]="now()"
          [attr.aria-valuetext]="value() || 'empty'"
          [attr.aria-valuemin]="limits().minimum"
          [attr.aria-valuemax]="limits().maximum"
          [attr.aria-required]="required() || null"
          [attr.aria-describedby]="describedBy()"
          (input)="write()"
          (keydown.arrowUp)="$event.preventDefault(); step(1)"
          (keydown.arrowDown)="$event.preventDefault(); step(-1)"
        />
        <button
          type="button"
          tabindex="-1"
          [attr.aria-label]="'Increase: ' + label()"
          (click)="step(1)"
        >
          <svg viewBox="0 0 12 8" aria-hidden="true"><path d="M1 7l5-5l5 5" /></svg>
        </button>
        <button
          type="button"
          tabindex="-1"
          [attr.aria-label]="'Decrease: ' + label()"
          (click)="step(-1)"
        >
          <svg viewBox="0 0 12 8" aria-hidden="true"><path d="M1 1l5 5l5-5" /></svg>
        </button>
      </span>
    </label>
  `,
})
export class NumberField {
  readonly label = input.required<string>();
  /** The name of the form control. */
  readonly control = input.required<string>();
  readonly value = input.required<string>();
  readonly limits = input.required<Limits>();
  /** A step is one unit of the last entered decimal place, and not 1. */
  readonly byLastPlace = input(false);
  readonly required = input(false);
  readonly describedBy = input<string | null>(null);
  readonly changed = output<string>();
  readonly field = viewChild.required<ElementRef<HTMLInputElement>>('field');

  protected readonly now = computed(() => (this.value() ? exactNumber(this.value()) : null));

  /** Anything but digits and one separator is not taken over. What stood there before stays. */
  protected write(): void {
    const { nativeElement } = this.field();
    const text = nativeElement.value.trim();
    if (mayBecomeNumber(text, !!this.limits().wholeNumber)) {
      this.changed.emit(text);
      return;
    }
    const added = nativeElement.value.length - this.value().length;
    const place = Math.max(0, (nativeElement.selectionStart ?? 0) - Math.max(0, added));
    nativeElement.value = this.value();
    nativeElement.setSelectionRange(place, place);
  }

  protected step(direction: 1 | -1): void {
    this.changed.emit(stepped(this.value(), direction, this.limits(), this.byLastPlace()));
  }
}
