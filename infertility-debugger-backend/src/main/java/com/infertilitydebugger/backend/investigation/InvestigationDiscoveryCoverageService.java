package com.infertilitydebugger.backend.investigation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleValidator;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Authorization;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Entry;

/** Structural investigation discovery and coverage only; never interprets investigation results. */
public final class InvestigationDiscoveryCoverageService {
    public enum RecordClass { EXISTING_ASSESSMENT_COVERAGE, POTENTIAL_GRAPH_COVERAGE, REQUIRES_CLARIFICATION }
    public enum TargetStatus { EXPLICITLY_UNRESOLVED, OTHER }
    public record Target(String targetId, Subject subject, TargetStatus status,
            List<String> upstreamInputIds, List<String> upstreamEdgeIds) {
        public Target {
            upstreamInputIds = List.copyOf(upstreamInputIds);
            upstreamEdgeIds = List.copyOf(upstreamEdgeIds);
        }
        public static Target unresolved(String id, Subject subject, List<String> inputIds, List<String> edgeIds) {
            return new Target(id, subject, TargetStatus.EXPLICITLY_UNRESOLVED, inputIds, edgeIds);
        }
    }
    public record Discovered(Entry mapping, String inputId, Subject subject, RecordClass classification,
            com.infertilitydebugger.backend.casemodel.InputProvenance provenance, Target target, String explanation) {}
    public record CoverageAlternative(List<String> investigationIds, List<String> coveredTargetIds,
            List<Target> targetTraces) {
        public CoverageAlternative { investigationIds = List.copyOf(investigationIds);
            coveredTargetIds = List.copyOf(coveredTargetIds); targetTraces = List.copyOf(targetTraces); }
    }
    public record Result(List<Discovered> records, List<CoverageAlternative> minimalAlternatives) {}

    private final InvestigationTargetMappingCatalog catalog;
    private final KnowledgeGraph graph;
    private final InvestigationLifecycleValidator lifecycleValidator = new InvestigationLifecycleValidator();

    public InvestigationDiscoveryCoverageService(InvestigationTargetMappingCatalog catalog, KnowledgeGraph graph) {
        this.catalog = catalog;
        this.graph = graph;
    }

    public Result evaluate(List<ClinicalInput> inputs, List<Target> unresolvedTargets) {
        List<Target> targets = unresolvedTargets.stream()
                .filter(t -> t.status() == TargetStatus.EXPLICITLY_UNRESOLVED).toList();
        List<Discovered> records = new ArrayList<>();
        for (ClinicalInput input : inputs) {
            if (input.investigationLifecycle() == null) continue;
            List<InvestigationLifecycleValidator.Violation> invalid = lifecycleValidator.validate(input);
            if (!invalid.isEmpty()) throw new IllegalArgumentException(invalid.stream()
                    .map(InvestigationLifecycleValidator.Violation::message).collect(Collectors.joining("; ")));
            var identity = graph.nodes().stream().filter(n -> n.id().equals(input.concept()))
                    .findFirst().orElse(null);
            if (identity == null || identity.type() != KnowledgeGraph.NodeType.INVESTIGATION) continue;
            Subject subject = input.attribution().subject();
            for (Entry mapping : catalog.entries()) {
                if (!mapping.investigationId().equals(identity.id())) continue;
                if (mapping.catalogueInclusion() != Authorization.APPROVED
                        || mapping.discoveryAuthorization() != Authorization.APPROVED
                        || mapping.subjectApplicabilityAuthorization() != Authorization.APPROVED) continue;
                if (subject != Subject.PARTNER_ONE && subject != Subject.PARTNER_TWO) continue;
                var life = input.investigationLifecycle();
                if (life.applicability() == null) continue;
                if (life.applicability() == InvestigationLifecycle.Applicability.KNOWN_NOT_APPLICABLE) continue;
                boolean targetRelevant = targets.stream().anyMatch(t -> t.subject() == subject
                        && t.targetId().equals(mapping.targetId()));
                if (!targetRelevant) continue;
                RecordClass state = classify(input);
                Target target = targets.stream().filter(t -> t.subject() == subject
                        && t.targetId().equals(mapping.targetId())).findFirst().orElseThrow();
                records.add(new Discovered(mapping, input.id(), subject, state, input.provenance(), target,
                        "Graph-linked discovery only; result interpretation is not authorized."));
            }
        }
        return new Result(List.copyOf(records), minimal(records, targets));
    }

    private RecordClass classify(ClinicalInput input) {
        var life = input.investigationLifecycle();
        if (life.applicability() == InvestigationLifecycle.Applicability.UNKNOWN
                || life.resultAvailability() == InvestigationLifecycle.ResultAvailability.REPORT_UNAVAILABLE
                || life.performance() == InvestigationLifecycle.Performance.UNKNOWN
                || (life.performance() == InvestigationLifecycle.Performance.PERFORMED
                    && life.resultAvailability() == InvestigationLifecycle.ResultAvailability.AVAILABLE)) {
            return RecordClass.REQUIRES_CLARIFICATION;
        }
        if (life.performance() == InvestigationLifecycle.Performance.NOT_PERFORMED) {
            return RecordClass.POTENTIAL_GRAPH_COVERAGE;
        }
        return RecordClass.REQUIRES_CLARIFICATION;
    }

    private List<CoverageAlternative> minimal(List<Discovered> records, List<Target> targets) {
        Map<String, Set<String>> byInvestigation = records.stream()
                .filter(r -> r.classification() == RecordClass.POTENTIAL_GRAPH_COVERAGE)
                .collect(Collectors.groupingBy(r -> r.mapping().investigationId(),
                        Collectors.mapping(r -> targetKey(r.mapping().targetId(), r.subject()), Collectors.toSet())));
        if (byInvestigation.isEmpty() || targets.isEmpty()) return List.of();
        List<String> ids = byInvestigation.keySet().stream().sorted().toList();
        List<Set<String>> solutions = new ArrayList<>();
        int best = Integer.MAX_VALUE;
        int combinations = 1 << ids.size();
        for (int mask = 1; mask < combinations; mask++) {
            int size = Integer.bitCount(mask);
            if (size > best) continue;
            Set<String> covered = new HashSet<>();
            Set<String> selected = new HashSet<>();
            for (int i = 0; i < ids.size(); i++) if ((mask & (1 << i)) != 0) {
                selected.add(ids.get(i)); covered.addAll(byInvestigation.get(ids.get(i)));
            }
            boolean complete = targets.stream().allMatch(t -> covered.contains(targetKey(t.targetId(), t.subject())));
            if (complete) {
                if (size < best) { best = size; solutions.clear(); }
                solutions.add(selected);
            }
        }
        return solutions.stream().map(s -> new CoverageAlternative(s.stream().sorted().toList(),
                        targets.stream().map(Target::targetId).distinct().sorted().toList(), targets))
                .sorted(Comparator.comparing(a -> String.join("|", a.investigationIds()))).toList();
    }

    private static String targetKey(String targetId, Subject subject) {
        return subject.name() + ":" + targetId;
    }
}
