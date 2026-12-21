package com.infertilitydebugger.backend.graph;

import java.nio.file.Path;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import tools.jackson.databind.ObjectMapper;

/** Creates the validated graph bean during ordinary application context startup. */
@Configuration(proxyBeanMethods = false)
public class KnowledgeGraphConfiguration {

    @Bean
    GraphLoader graphLoader(ObjectMapper mapper) {
        return new GraphLoader(mapper);
    }

    @Bean
    GraphValidator graphValidator(ObjectMapper mapper, Environment environment) {
        Path schemaPath = Path.of(environment.getProperty("app.graph.schema-path",
                "../fertility-knowledge-graph/data/graph.schema.json"));
        Path registryPath = Path.of(environment.getProperty("app.graph.registry-path",
                "../fertility-knowledge-graph/data/sources.json"));
        return new GraphValidator(mapper, schemaPath, registryPath);
    }

    @Bean
    KnowledgeGraph knowledgeGraph(GraphLoader loader, GraphValidator validator, Environment environment) {
        String environmentOverride = environment.getProperty(GraphPathConfiguration.ENVIRONMENT_VARIABLE);
        Map<String, String> injectedEnvironment = environmentOverride == null
                ? Map.of()
                : Map.of(GraphPathConfiguration.ENVIRONMENT_VARIABLE, environmentOverride);
        Path configuredPath = GraphPathConfiguration.resolve(
                environment.getProperty(GraphPathConfiguration.PROPERTY_NAME), injectedEnvironment);
        return loader.loadValidated(configuredPath, validator);
    }
}
