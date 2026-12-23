import { exactNumber, isAmbiguousNumber } from './numbers';

describe('numbers as entered', () => {
  it('reads one unambiguous decimal number (CI-11)', () => {
    expect(exactNumber('5.20')).toBe(5.2);
    expect(exactNumber('5,20')).toBe(5.2);
    expect(exactNumber('0,125')).toBe(0.125);
    expect(exactNumber('1234,5')).toBe(1234.5);
    expect(exactNumber('-3')).toBe(-3);
    expect(exactNumber('100')).toBe(100);
    expect(exactNumber('1e3')).toBe(1000);
    expect(exactNumber('0')).toBe(0);
  });

  it('leaves everything else as text', () => {
    for (const text of [
      '',
      'low',
      '<0.5',
      '1 234',
      '1,234.5',
      '1.234,5',
      '14 months',
      '5.',
      '12345678901234567890.123',
    ]) {
      expect(exactNumber(text)).toBeNull();
    }
  });

  it('recognizes a comma with two readings (CI-12)', () => {
    expect(isAmbiguousNumber('1,234')).toBe(true);
    expect(isAmbiguousNumber(' 12,500 ')).toBe(true);
    expect(isAmbiguousNumber('0,125')).toBe(false);
    expect(isAmbiguousNumber('1234,567')).toBe(false);
    expect(exactNumber('1,234')).toBeNull();
  });
});
