package com.infertilitydebugger.backend.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class MappingRegistryStartupTests {

    @Autowired
    private MappingRegistry registry;

    @Test
    void loadsValidatedCatalogAndRegistryDuringApplicationStartup() {
        assertNotNull(registry);
        assertEquals("ENERGY_AVAILABILITY_CONTEXT", registry
                .lookupGraphNodes("context.reported_diet_exercise_training").graphNodeTargets().getFirst());
    }
}
