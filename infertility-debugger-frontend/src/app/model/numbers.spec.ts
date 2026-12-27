import { exactNumber, isAmbiguousNumber, mayBecomeNumber, stepped } from './numbers';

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

  it('takes over digits and one separator only (GDI-010)', () => {
    for (const text of ['', '5', '5.', ',5', '5,20', '1.234']) {
      expect(mayBecomeNumber(text, false), text).toBe(true);
    }
    for (const text of ['a', '5a', '-5', '+5', '1e3', '<5', '5 6', '1.2.3', '1,2.3']) {
      expect(mayBecomeNumber(text, false), text).toBe(false);
    }
    expect(mayBecomeNumber('5.', true)).toBe(false);
    expect(mayBecomeNumber('5', true)).toBe(true);
  });

  it('steps without rounding and stops at the limits (GDI-011)', () => {
    const age = { minimum: 10, maximum: 100 };
    const up = (text: string, limits = {}, last = false) => stepped(text, 1, limits, last);
    const down = (text: string, limits = {}, last = false) => stepped(text, -1, limits, last);
    expect([up('', age), down('', age), up('', { above: 0 }), up('', { minimum: 0 })]).toEqual([
      '10',
      '10',
      '1',
      '0',
    ]);
    // Both directions begin at the start value, and it changes no later step (CFC-001).
    const from18 = { ...age, start: 18 };
    expect([up('', from18), down('', from18), up('18', from18)]).toEqual(['18', '18', '19']);
    expect(down('10', from18)).toBe('10');
    expect([up('17.9', age), down('17,9', age)]).toEqual(['18.9', '16,9']);
    expect([up('99.5', age), up('100', age), down('10.5', age), down('10', age)]).toEqual([
      '100.0',
      '100',
      '10.0',
      '10',
    ]);
    expect([down('1', { above: 0 }), down('0.5', { above: 0 })]).toEqual(['1', '0.5']);
    const laboratory = { minimum: 0 };
    expect([up('5.20', laboratory, true), down('5.20', laboratory, true)]).toEqual([
      '5.21',
      '5.19',
    ]);
    expect([up('0.09', laboratory, true), down('0,01', laboratory, true)]).toEqual([
      '0.10',
      '0,00',
    ]);
    expect(up('12345678901234567890.99', laboratory, true)).toBe('12345678901234567891.00');
    expect([up('1,234', laboratory, true), up('5.', laboratory, true)]).toEqual(['1,234', '5.']);
  });
});
