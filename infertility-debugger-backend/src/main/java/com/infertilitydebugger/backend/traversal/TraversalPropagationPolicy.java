package com.infertilitydebugger.backend.traversal;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Immutable V1 traversal availability policy; it does not perform clinical evaluation. */
public final class TraversalPropagationPolicy {
    public enum Disposition {
        ESTABLISHES_INTERMEDIATE,
        UNRESOLVED
    }

    public record Rule(
            String upstreamEdgeId,
            String derivedNodeId,
            String downstreamEdgeId,
            Disposition disposition,
            String requiredUpstreamOutcome) {
        public Rule {
            Objects.requireNonNull(upstreamEdgeId);
            Objects.requireNonNull(derivedNodeId);
            Objects.requireNonNull(downstreamEdgeId);
            Objects.requireNonNull(disposition);
            Objects.requireNonNull(requiredUpstreamOutcome);
        }
    }

    private final String policyVersion;
    private final String defaultDisposition;
    private final Map<String, Rule> rules;

    public TraversalPropagationPolicy(String policyVersion, String defaultDisposition,
            List<Rule> rules) {
        this.policyVersion = Objects.requireNonNull(policyVersion);
        this.defaultDisposition = Objects.requireNonNull(defaultDisposition);
        this.rules = List.copyOf(Objects.requireNonNull(rules)).stream()
                .collect(Collectors.toUnmodifiableMap(
                        rule -> rule.upstreamEdgeId() + "\u0000" + rule.downstreamEdgeId(),
                        Function.identity()));
    }

    public String policyVersion() {
        return policyVersion;
    }

    public String defaultDisposition() {
        return defaultDisposition;
    }

    public List<Rule> rules() {
        return rules.values().stream().toList();
    }

    public Rule rule(String upstreamEdgeId, String downstreamEdgeId) {
        return rules.get(upstreamEdgeId + "\u0000" + downstreamEdgeId);
    }
}
