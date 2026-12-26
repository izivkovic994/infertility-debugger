package com.infertilitydebugger.backend.graph;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.infertilitydebugger.backend.mapping.ClinicalInputValueRules;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;

@Configuration(proxyBeanMethods = false)
public class CrossArtifactValidationConfiguration {
    @Bean
    CrossArtifactValidationMarker crossArtifactValidation(KnowledgeGraph graph,
            MappingCatalog catalog, VocabularyRegistry vocabulary, ClinicalInputValueRules valueRules) {
        CrossArtifactValidator.validate(graph, catalog, vocabulary, valueRules);
        return new CrossArtifactValidationMarker();
    }

    public record CrossArtifactValidationMarker() {
    }
}
