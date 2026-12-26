package com.infertilitydebugger.backend.mapping;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.core.io.Resource;

import com.infertilitydebugger.backend.mapping.ClinicalInputValueRules.Form;
import com.infertilitydebugger.backend.mapping.ClinicalInputValueRules.Rule;
import com.infertilitydebugger.backend.mapping.ClinicalInputValueRules.Unit;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Loads the value rules and checks them against their schema, which also fixes the version. */
public final class ClinicalInputValueRulesLoader {
    private final ObjectMapper mapper;

    public ClinicalInputValueRulesLoader(ObjectMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper);
    }

    public ClinicalInputValueRules load(Resource rules, Resource schema) {
        try (var rulesInput = rules.getInputStream(); var schemaInput = schema.getInputStream()) {
            return load(new String(rulesInput.readAllBytes(), StandardCharsets.UTF_8),
                    new String(schemaInput.readAllBytes(), StandardCharsets.UTF_8));
        } catch (Exception exception) {
            throw new IllegalStateException("Could not load the clinical input value rules", exception);
        }
    }

    ClinicalInputValueRules load(String rulesJson, String schemaJson) {
        var schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema(mapper.readTree(schemaJson));
        schema.initializeValidators();
        var errors = schema.validate(rulesJson, InputFormat.JSON);
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Invalid clinical input value rules: " + errors);
        }
        List<Rule> rules = new ArrayList<>();
        for (JsonNode entry : mapper.readTree(rulesJson).path("inputs")) {
            List<Unit> units = new ArrayList<>();
            for (JsonNode unit : entry.path("units")) {
                units.add(new Unit(unit.path("unit").asString(), number(unit, "maximum")));
            }
            rules.add(new Rule(entry.path("inputKey").asString(), Form.valueOf(entry.path("form").asString()),
                    number(entry, "minimum"), number(entry, "above"), number(entry, "maximum"),
                    entry.path("wholeNumber").asBoolean(false), units,
                    entry.path("unitRequired").asBoolean(false), entry.path("otherUnit").asBoolean(false)));
        }
        return new ClinicalInputValueRules(rules);
    }

    private static BigDecimal number(JsonNode node, String property) {
        return node.has(property) ? node.get(property).decimalValue() : null;
    }
}
