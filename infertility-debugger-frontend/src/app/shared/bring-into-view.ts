/**
 * Scrolls to an element, below the heading of its section (`styles.css`), and gives the focus to it
 * or to the control inside it.
 */
export function bringIntoView(
  element: HTMLElement | undefined,
  block: ScrollLogicalPosition = 'start',
  control = element,
): void {
  element?.scrollIntoView({ block });
  control?.focus({ preventScroll: true });
}
