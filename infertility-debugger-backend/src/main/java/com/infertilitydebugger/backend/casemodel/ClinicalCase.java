package com.infertilitydebugger.backend.casemodel;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/** One in-memory couple evaluation context for a request/response. */
public record ClinicalCase(
        String id,
        Partner partnerOne,
        Partner partnerTwo,
        CoupleContext coupleContext,
        List<ClinicalInput> unresolvedInputs,
        EvaluationContext evaluationContext) {

    public ClinicalCase {
        id = requireText(id, "id");
        Objects.requireNonNull(partnerOne, "partnerOne");
        Objects.requireNonNull(partnerTwo, "partnerTwo");
        Objects.requireNonNull(coupleContext, "coupleContext");
        unresolvedInputs = List.copyOf(Objects.requireNonNull(unresolvedInputs, "unresolvedInputs"));
        Objects.requireNonNull(evaluationContext, "evaluationContext");
        if (partnerOne.slot() != PartnerSlot.PARTNER_ONE || partnerTwo.slot() != PartnerSlot.PARTNER_TWO) {
            throw new IllegalArgumentException("partner slots must remain partner one and partner two");
        }
        if (partnerOne.id().equals(partnerTwo.id())) {
            throw new IllegalArgumentException("partner identifiers must be distinct within a case");
        }
    }

    /** Every recorded input, in partner one, partner two, couple, unresolved order. */
    public List<ClinicalInput> allInputs() {
        return Stream.of(partnerOne.inputs(), partnerTwo.inputs(), coupleContext.inputs(), unresolvedInputs)
                .flatMap(List::stream).toList();
    }

    static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
