package com.infertilitydebugger.backend.api;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the original text of a decimal number (contract API-049 and API-056). */
final class DecimalText {

    private static final Pattern DECIMAL =
            Pattern.compile("([+-]?)([0-9]+)(?:([.,])([0-9]+))?([eE][+-]?[0-9]+)?");
    private static final Pattern THOUSANDS_GROUP = Pattern.compile("[1-9][0-9]{0,2}");

    private DecimalText() {
    }

    /** Returns the number, or null if the text is not a decimal or its comma could group thousands. */
    static BigDecimal parse(String text) {
        Matcher matcher = DECIMAL.matcher(text);
        if (!matcher.matches()) {
            return null;
        }
        String fraction = matcher.group(4);
        if (",".equals(matcher.group(3)) && fraction.length() == 3
                && THOUSANDS_GROUP.matcher(matcher.group(2)).matches()) {
            return null;
        }
        try {
            return new BigDecimal(text.replace(',', '.'));
        } catch (NumberFormatException exponentOutOfRange) {
            return null;
        }
    }
}
