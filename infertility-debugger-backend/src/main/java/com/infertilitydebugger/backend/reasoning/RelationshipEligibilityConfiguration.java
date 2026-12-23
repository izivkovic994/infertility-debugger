package com.infertilitydebugger.backend.reasoning;

import java.nio.file.Path;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;

import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
public class RelationshipEligibilityConfiguration {
    @Bean
    RelationshipEligibilityPolicy relationshipEligibilityPolicy(ObjectMapper mapper,
            KnowledgeGraph graph, Environment environment) {
        Path policy = Path.of(environment.getProperty("app.reasoning.policy-path",
                "../app-specification/task-011-v1-relationship-eligibility-policy.json"));
        Path schema = Path.of(environment.getProperty("app.reasoning.policy-schema-path",
                "../app-specification/task-011-v1-relationship-eligibility-policy.schema.json"));
        return new RelationshipEligibilityPolicyLoader(mapper).load(policy, schema, graph);
    }

    @Bean
    ConditionEvaluator conditionEvaluator(MappingRegistry registry, VocabularyRegistry vocabulary) {
        return new ConditionEvaluator(registry, vocabulary);
    }

    @Bean
    RelationshipEvaluator relationshipEvaluator(KnowledgeGraph graph,
            RelationshipEligibilityPolicy policy, MappingRegistry registry, ConditionEvaluator conditionEvaluator) {
        return new RelationshipEvaluator(graph, policy, registry, conditionEvaluator);
    }

    @Bean
    LogicalGroupEvaluator logicalGroupEvaluator() {
        return new LogicalGroupEvaluator();
    }
}
