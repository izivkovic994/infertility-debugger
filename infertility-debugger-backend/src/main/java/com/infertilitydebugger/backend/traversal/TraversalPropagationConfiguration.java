package com.infertilitydebugger.backend.traversal;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;

import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
public class TraversalPropagationConfiguration {
    @Bean
    TraversalPropagationPolicy traversalPropagationPolicy(ObjectMapper mapper,
            KnowledgeGraph graph, RelationshipEligibilityPolicy eligibility) {
        return new TraversalPropagationPolicyLoader(mapper).load(
                new ClassPathResource("traversal/traversal-propagation-policy-v1.json"),
                new ClassPathResource("traversal/traversal-propagation-policy-v1.schema.json"),
                graph, eligibility);
    }
}
