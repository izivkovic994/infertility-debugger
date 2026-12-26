package com.infertilitydebugger.backend.application;

import java.nio.file.Path;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;
import com.infertilitydebugger.backend.traversal.GraphTraversalEngine;
import com.infertilitydebugger.backend.traversal.TraversalPropagationPolicy;

import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
public class AssessmentConfiguration {

    /** Depends on the graph bean so that graph and registry references are validated first. */
    @Bean
    SourceRegistry sourceRegistry(ObjectMapper mapper, KnowledgeGraph validatedGraph, Environment environment) {
        return SourceRegistry.load(mapper, Path.of(environment.getProperty("app.graph.registry-path",
                "../fertility-knowledge-graph/data/sources.json")));
    }

    @Bean
    GraphTraversalEngine graphTraversalEngine(KnowledgeGraph graph, MappingRegistry mapping,
            TraversalPropagationPolicy propagationPolicy, RelationshipEvaluator relationshipEvaluator) {
        return new GraphTraversalEngine(graph, mapping, propagationPolicy, relationshipEvaluator);
    }

    @Bean
    CandidateAggregator candidateAggregator(KnowledgeGraph graph, RelationshipEligibilityPolicy policy) {
        return new CandidateAggregator(graph, policy);
    }

    @Bean
    ExplanationBuilder explanationBuilder(KnowledgeGraph graph, MappingRegistry mapping,
            SourceRegistry sourceRegistry, CauseCoverage coverage, CandidateCardBuilder cardBuilder,
            FurtherInformationBuilder furtherInformation) {
        return new ExplanationBuilder(graph, mapping, sourceRegistry, coverage, cardBuilder, furtherInformation);
    }

    @Bean
    FurtherInformationBuilder furtherInformationBuilder(KnowledgeGraph graph, RelationshipEligibilityPolicy policy,
            VocabularyRegistry vocabulary, ConditionEvaluator conditions, GraphTraversalEngine traversalEngine,
            InvestigationStatusCalculator statusCalculator, CauseCoverage coverage, GuidelineNotes notes) {
        return new FurtherInformationBuilder(graph, policy, vocabulary, conditions, traversalEngine,
                statusCalculator, coverage, notes);
    }

    @Bean
    GuidelineNotes guidelineNotes(ObjectMapper mapper, KnowledgeGraph graph, MappingRegistry mapping,
            VocabularyRegistry vocabulary, SourceRegistry sourceRegistry) {
        return GuidelineNotes.load(mapper, new ClassPathResource("explanations/guideline-notes-v1.json"),
                new ClassPathResource("explanations/guideline-notes-v1.schema.json"), graph, mapping, vocabulary,
                sourceRegistry);
    }

    @Bean
    CandidateCardBuilder candidateCardBuilder(KnowledgeGraph graph, CauseCoverage coverage,
            SourcePassageSelection selection) {
        return new CandidateCardBuilder(graph, coverage, selection);
    }

    @Bean
    CauseCoverage causeCoverage(KnowledgeGraph graph, MappingCatalog mapping, RelationshipEligibilityPolicy policy,
            TraversalPropagationPolicy propagationPolicy, ConditionEvaluator conditions) {
        return new CauseCoverage(graph, mapping, policy, propagationPolicy, conditions);
    }

    /** Loaded at startup so that an invalid selection or description stops the application (ECS-032). */
    @Bean
    SourcePassageSelection sourcePassageSelection(ObjectMapper mapper, CauseCoverage coverage) {
        return SourcePassageSelection.load(mapper,
                new ClassPathResource("explanations/source-passage-selection-v1.json"),
                new ClassPathResource("explanations/source-passage-selection-v1.schema.json"),
                coverage.supportingRelationships());
    }

    @Bean
    AssessmentService assessmentService(KnowledgeGraph graph, MappingRegistry mapping,
            RelationshipEligibilityPolicy policy, GraphTraversalEngine traversalEngine,
            RelationshipEvaluator relationships, LogicalGroupEvaluator groupEvaluator,
            CandidateAggregator candidateAggregator, InvestigationTargetMappingCatalog investigationCatalog,
            InvestigationStatusCalculator statusCalculator, InvestigationDiscoveryService discoveryService,
            ExplanationBuilder explanationBuilder) {
        return new AssessmentService(graph, mapping, policy, traversalEngine, relationships, groupEvaluator,
                candidateAggregator, investigationCatalog, statusCalculator, discoveryService, explanationBuilder);
    }
}
