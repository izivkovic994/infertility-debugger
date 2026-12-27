import type { Limits } from './value-rules';

const DECIMAL = /^[+-]?\d+(?:[.,]\d+)?(?:[eE][+-]?\d+)?$/;
const AMBIGUOUS_COMMA = /^[+-]?[1-9]\d{0,2},\d{3}$/;

/** `1,234` can be read as two different numbers (API-056). No reading is chosen. */
export function isAmbiguousNumber(text: string): boolean {
  return AMBIGUOUS_COMMA.test(text.trim());
}

/**
 * The number an entry states, or `null` when the entry has to stay text. An entry with more digits
 * than a JavaScript number can hold also stays text, so that nothing is rounded.
 */
export function exactNumber(text: string): number | null {
  if (!DECIMAL.test(text) || isAmbiguousNumber(text)) return null;
  const value = Number(text.replace(',', '.'));
  return Number.isFinite(value) && canonical(String(value)) === canonical(text) ? value : null;
}

/** Sign, significant digits and exponent, so that `5,20` and `5.2` compare as the same quantity. */
function canonical(text: string): string {
  const [mantissa, exponent = '0'] = text.replace(',', '.').toLowerCase().split('e');
  const negative = mantissa.startsWith('-');
  const [whole, fraction = ''] = mantissa.replace(/^[+-]/, '').split('.');
  const digits = (whole + fraction).replace(/^0+/, '');
  const significant = digits.replace(/0+$/, '');
  if (!significant) return '0';
  const scale = Number(exponent) - fraction.length + digits.length - significant.length;
  return `${negative ? '-' : ''}${significant}e${scale}`;
}

const PLAIN = /^\d+(?:[.,]\d+)?$/;

/** What a number field accepts while the doctor writes: digits and one separator (GDI-010). */
export function mayBecomeNumber(text: string, wholeNumber: boolean): boolean {
  return (wholeNumber ? /^\d*$/ : /^\d*[.,]?\d*$/).test(text);
}

export function isPlainNumber(text: string): boolean {
  return PLAIN.test(text);
}

export function isWithin(text: string, { minimum, above, maximum, wholeNumber }: Limits): boolean {
  const value = Number(text.replace(',', '.'));
  return (
    (!wholeNumber || /^\d+$/.test(text)) &&
    (minimum === undefined || value >= minimum) &&
    (above === undefined || value > above) &&
    (maximum === undefined || value <= maximum)
  );
}

/**
 * The number one step up or down, as text and without rounding. A step is 1, or one unit of the
 * last entered decimal place (GDI-011). An empty field begins at its start value, if it has one
 * (CFC-001). It stops at the limits, and an unclear number stays.
 */
export function stepped(
  text: string,
  direction: 1 | -1,
  { minimum, above = -1, maximum, start }: Limits,
  byLastPlace = false,
): string {
  if (!text) return String(start ?? minimum ?? above + 1);
  if (!isPlainNumber(text) || isAmbiguousNumber(text)) return text;
  const separator = text.includes(',') ? ',' : '.';
  const [whole, fraction = ''] = text.split(separator);
  const scale = 10n ** BigInt(fraction.length);
  const current = BigInt(whole + fraction);
  let next = current + BigInt(direction) * (byLastPlace ? 1n : scale);
  if (minimum !== undefined && next < BigInt(minimum) * scale) next = BigInt(minimum) * scale;
  if (maximum !== undefined && next > BigInt(maximum) * scale) next = BigInt(maximum) * scale;
  const moved = direction > 0 ? next > current : next < current;
  if (!moved || (minimum === undefined && next <= BigInt(above) * scale)) return text;
  const digits = String(next).padStart(fraction.length + 1, '0');
  return fraction
    ? digits.slice(0, -fraction.length) + separator + digits.slice(-fraction.length)
    : digits;
}
