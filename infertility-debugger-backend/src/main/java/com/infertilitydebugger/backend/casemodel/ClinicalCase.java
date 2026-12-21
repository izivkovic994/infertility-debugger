package com.infertilitydebugger.backend.casemodel;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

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

        Set<String> inputIds = new HashSet<>();
        partnerOne.inputs().forEach(input -> requireUnique(inputIds, input));
        partnerTwo.inputs().forEach(input -> requireUnique(inputIds, input));
        coupleContext.inputs().forEach(input -> requireUnique(inputIds, input));
        unresolvedInputs.forEach(input -> {
            if (input.attribution().subject() != SubjectAttribution.Subject.UNRESOLVED) {
                throw new IllegalArgumentException("input " + input.id() + " attribution is not unresolved");
            }
            requireUnique(inputIds, input);
        });
    }

    private static void requireUnique(Set<String> ids, ClinicalInput input) {
        if (!ids.add(input.id())) {
            throw new IllegalArgumentException("clinical input identifiers must be unique within a case: " + input.id());
        }
    }

    static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
