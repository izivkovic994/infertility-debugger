package com.infertilitydebugger.backend.reasoning;

import java.math.BigDecimal;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;

/** Which age record is usable (Clinical Input Model Section 6.6). It does not judge whether an age is plausible. */
public final class AgeInYears {
    public static final String INPUT_KEY = "person.age";
    public static final String UNIT = "years";

    private AgeInYears() {
    }

    /** The single number of years above 0 that the record states, or {@code null}. Nothing is converted. */
    public static BigDecimal of(ClinicalInput age, String unit) {
        if (age.state() != InformationState.POSITIVE) return null;
        if (age.unit() != null && !age.unit().isBlank() && !age.unit().strip().equals(unit)) return null;
        BigDecimal years = RangeComparison.decimal(age.value());
        return years == null || years.signum() <= 0 ? null : years;
    }
}
