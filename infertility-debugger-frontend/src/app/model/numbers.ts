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
