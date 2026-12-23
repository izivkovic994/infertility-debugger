package com.infertilitydebugger.backend.mapping;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
public class VocabularyRegistryConfiguration {
    @Bean
    VocabularyRegistry vocabularyRegistry(ObjectMapper mapper) {
        return new VocabularyRegistryLoader(mapper).load(
                new ClassPathResource("clinical-inputs/clinical-input-value-vocabularies-v1.json"),
                new ClassPathResource("clinical-inputs/clinical-input-value-vocabularies-v1.schema.json"));
    }
}
