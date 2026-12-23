package com.infertilitydebugger.backend.mapping;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;

import tools.jackson.databind.ObjectMapper;

/** Loads and validates the approved catalog as an application startup dependency. */
@Configuration(proxyBeanMethods = false)
public class MappingRegistryConfiguration {

    static final String CATALOG_RESOURCE = "mappings/clinical-input-to-graph-v2.json";
    static final String SCHEMA_RESOURCE = "mappings/clinical-input-to-graph-v2.schema.json";

    @Bean
    MappingCatalog mappingCatalog(ObjectMapper mapper, KnowledgeGraph graph) {
        return new MappingCatalogLoader(mapper).load(
                new ClassPathResource(CATALOG_RESOURCE), new ClassPathResource(SCHEMA_RESOURCE), graph);
    }

    @Bean
    MappingRegistry mappingRegistry(MappingCatalog catalog) {
        return new MappingRegistry(catalog);
    }
}
