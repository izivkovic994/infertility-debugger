package com.infertilitydebugger.backend.investigation;

import java.nio.file.Path;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;

import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
public class InvestigationMappingConfiguration {
    @Bean
    InvestigationTargetMappingCatalog investigationTargetMappingCatalog(ObjectMapper mapper,
            KnowledgeGraph graph, MappingCatalog v2, RelationshipEligibilityPolicy eligibility,
            SourceRegistry sources) {
        Path root = Path.of(System.getProperty("user.dir")).getParent().resolve("app-specification");
        return new InvestigationTargetMappingLoader(mapper).load(
                new FileSystemResource(root.resolve("investigation-target-mappings-v1.json")),
                new FileSystemResource(root.resolve("investigation-target-mappings-v1.schema.json")),
                graph, v2, eligibility, sources);
    }

    @Bean
    InvestigationStatusCalculator investigationStatusCalculator(InvestigationTargetMappingCatalog catalog,
            MappingRegistry mapping, KnowledgeGraph graph, ConditionEvaluator conditions) {
        return new InvestigationStatusCalculator(catalog, mapping, graph, conditions);
    }

    @Bean
    InvestigationDiscoveryService investigationDiscoveryService(InvestigationTargetMappingCatalog catalog,
            RelationshipEligibilityPolicy policy, KnowledgeGraph graph, InvestigationStatusCalculator calculator) {
        return new InvestigationDiscoveryService(catalog, policy, graph, calculator);
    }
}
