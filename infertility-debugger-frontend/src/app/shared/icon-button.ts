import { Component, input, output, signal } from '@angular/core';

/**
 * An action shown as an icon, with a tooltip (FCI-125). The tooltip opens on hover and on focus,
 * stays while the pointer is on it, and closes with Escape. Its text is part of the accessible
 * name, so it is not announced twice.
 */
@Component({
  selector: 'app-icon-button',
  template: `
    <button
      type="button"
      class="icon"
      [attr.aria-label]="name()"
      (focus)="tooltip.set(true)"
      (blur)="tooltip.set(false)"
      (click)="tooltip.set(false); pressed.emit()"
    >
      <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
        @if (icon() === 'edit') {
          <path d="M4 20l1-5L16 4l4 4L9 19zM13.5 6.5l4 4" />
        } @else {
          <path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v5M14 11v5" />
        }
      </svg>
    </button>
    @if (tooltip()) {
      <span class="tooltip" aria-hidden="true">{{ label() }}</span>
    }
  `,
  host: {
    '(mouseenter)': 'tooltip.set(true)',
    '(mouseleave)': 'tooltip.set(false)',
    '(document:keydown.escape)': 'tooltip.set(false)',
  },
})
export class IconButton {
  readonly icon = input.required<'edit' | 'remove'>();
  readonly label = input.required<string>();
  /** The action, the field and the partner (FCI-126). */
  readonly name = input.required<string>();
  readonly pressed = output<void>();
  protected readonly tooltip = signal(false);
}
