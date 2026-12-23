package com.infertilitydebugger.backend.graph;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;

@Configuration(proxyBeanMethods = false)
public class CrossArtifactValidationConfiguration {
    @Bean
    CrossArtifactValidationMarker crossArtifactValidation(KnowledgeGraph graph,
            MappingCatalog catalog, VocabularyRegistry vocabulary) {
        CrossArtifactValidator.validate(graph, catalog, vocabulary);
        return new CrossArtifactValidationMarker();
    }

    public record CrossArtifactValidationMarker() {
    }
}
