import { Component, input } from '@angular/core';

export const REFERENCE_DETAILS = 'Reference details';

/**
 * The one closed section with the technical content of an explanation (FAR-098). Its accessible
 * name also says what it belongs to, because a page has many of them.
 */
@Component({
  selector: 'details[appReferenceDetails]',
  template: `
    <summary [attr.aria-label]="label + ': ' + appReferenceDetails()">{{ label }}</summary>
    <ng-content />
  `,
})
export class ReferenceDetails {
  /** What the explanation is about, and for whom. */
  readonly appReferenceDetails = input.required<string>();
  protected readonly label = REFERENCE_DETAILS;
}
