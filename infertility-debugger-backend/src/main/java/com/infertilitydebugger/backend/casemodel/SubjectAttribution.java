package com.infertilitydebugger.backend.casemodel;

import java.util.Objects;

/** Canonical subject attribution, optionally accompanied by an explicit source label. */
public record SubjectAttribution(Subject subject, ExplicitlyReportedPartnerLabel reportedPartnerLabel) {

    public SubjectAttribution {
        Objects.requireNonNull(subject, "subject");
        if (subject == Subject.COUPLE && reportedPartnerLabel != null) {
            throw new IllegalArgumentException("a partner label cannot be attached to couple attribution");
        }
    }

    public static SubjectAttribution partnerOne() {
        return new SubjectAttribution(Subject.PARTNER_ONE, null);
    }

    public static SubjectAttribution partnerTwo() {
        return new SubjectAttribution(Subject.PARTNER_TWO, null);
    }

    public static SubjectAttribution couple() {
        return new SubjectAttribution(Subject.COUPLE, null);
    }

    public static SubjectAttribution unresolved() {
        return new SubjectAttribution(Subject.UNRESOLVED, null);
    }

    public enum Subject {
        PARTNER_ONE,
        PARTNER_TWO,
        COUPLE,
        UNRESOLVED;

        static Subject forSlot(PartnerSlot slot) {
            return slot == PartnerSlot.PARTNER_ONE ? PARTNER_ONE : PARTNER_TWO;
        }
    }

    /** Source wording is retained verbatim and is never used to infer a partner slot. */
    public record ExplicitlyReportedPartnerLabel(ReportedPartnerLabel label, String sourceText) {
        public ExplicitlyReportedPartnerLabel {
            Objects.requireNonNull(label, "label");
            sourceText = ClinicalCase.requireText(sourceText, "sourceText");
        }
    }

    public enum ReportedPartnerLabel {
        FEMALE_PARTNER,
        MALE_PARTNER
    }
}
