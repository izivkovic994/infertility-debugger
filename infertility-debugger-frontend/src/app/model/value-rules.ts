/**
 * The number limits and units of the guided inputs (Guided Doctor Input amendment, Sections 5 and
 * 6). The backend file `clinical-input-value-rules-v1.json` is authoritative, and
 * `input-catalog.spec.ts` fails when the two differ. The limits find typing errors and are no
 * medical rules (GDI-008).
 */
export interface Limits {
  readonly minimum?: number;
  /** The number itself is not allowed. */
  readonly above?: number;
  readonly maximum?: number;
  readonly wholeNumber?: boolean;
  /** What the first step in an empty field gives. It is never filled in by itself (CFC-002). */
  readonly start?: number;
}

export interface UnitRule {
  readonly unit: string;
  readonly maximum?: number;
}

export interface NumberRule extends Limits {
  readonly units: readonly UnitRule[];
  readonly unitRequired?: boolean;
  /** Offers “Other”, with the unit as text (GDI-024). */
  readonly otherUnit?: boolean;
}

const units = (...names: string[]): UnitRule[] => names.map((unit) => ({ unit }));
const laboratory = (...names: string[]): NumberRule => ({
  minimum: 0,
  units: units(...names),
  otherUnit: true,
});

export const NUMBER_RULES: Readonly<Record<string, NumberRule>> = {
  'person.age': { minimum: 10, maximum: 100, units: units('years') },
  'couple.trying_duration': {
    above: 0,
    units: [
      { unit: 'months', maximum: 360 },
      { unit: 'years', maximum: 30 },
    ],
    unitRequired: true,
  },
  'context.bmi': { above: 0, units: units('kg/m²') },
  'context.weight': { above: 0, units: units('kg', 'lb'), unitRequired: true },
  'assessment.antral_follicle_count': { minimum: 0, wholeNumber: true, units: [] },
  'lab.lh_result': laboratory('IU/L', 'mIU/mL'),
  'lab.fsh_result': laboratory('IU/L', 'mIU/mL'),
  'lab.estradiol_result': laboratory('pg/mL', 'pmol/L'),
  'lab.progesterone_result': laboratory('ng/mL', 'nmol/L'),
  'lab.amh_result': laboratory('ng/mL', 'pmol/L'),
  'lab.prolactin_result': laboratory('ng/mL', 'µg/L', 'mIU/L'),
  'lab.tsh_result': laboratory('µU/mL', 'mIU/L'),
  'lab.testosterone_result': laboratory('ng/dL', 'nmol/L'),
};

/** Start values are project conventions and no medical statement (CFC-001, CFC-002). */
export function startValue(concept: string, unit: string): number | undefined {
  switch (concept) {
    case 'person.age':
      return 18;
    case 'context.bmi':
      return 20;
    case 'context.weight':
      return unit === 'lb' ? 130 : 60;
    default:
      return undefined;
  }
}

export const CYCLE_LIMITS: Limits = { minimum: 1, wholeNumber: true };
export const RANGE_LIMITS: Limits = { minimum: 0 };

/** The only unit of an input that has no choice of units, such as years. */
export function fixedUnit({ units: [first, ...others], otherUnit }: NumberRule): string {
  return first && !others.length && !otherUnit ? first.unit : '';
}

/** The limits of a number with this unit. */
export function limitsWith(rule: NumberRule, unit: string): Limits {
  const { minimum, above, wholeNumber } = rule;
  const maximum = rule.units.find((item) => item.unit === unit)?.maximum ?? rule.maximum;
  return { minimum, above, wholeNumber, maximum };
}

/** What the limits allow, in words, for the text at the field (GDI-013). */
export function limitText({ minimum, above, maximum, wholeNumber }: Limits, unit = ''): string {
  const number = wholeNumber ? 'whole number' : 'number';
  const end = unit && ` ${unit}`;
  if (minimum !== undefined && maximum !== undefined) {
    return `Enter a ${number} from ${minimum} to ${maximum}${end}.`;
  }
  const lower = above === undefined ? `of ${minimum ?? 0} or more` : `above ${above}`;
  return `Enter a ${number} ${lower}${maximum === undefined ? '' : `, up to ${maximum}${end}`}.`;
}
