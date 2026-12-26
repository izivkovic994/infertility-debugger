package com.infertilitydebugger.backend.api;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import com.infertilitydebugger.backend.api.ApiError.Entry;
import com.infertilitydebugger.backend.api.ApiError.EntryCode;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

/**
 * Validation stage 1: JSON structure. The document is read property by property, because all errors
 * must be reported together with their location and data binding stops at the first one.
 */
final class AssessmentRequestReader {

    AssessmentRequest read(byte[] body) {
        JsonNode root = parse(body);
        List<Entry> errors = new ArrayList<>();
        AssessmentRequest request = null;
        if (root.isObject()) {
            request = request(new Fields(root, "", null, errors));
        } else {
            errors.add(Entry.of(EntryCode.INVALID_TYPE, "", null));
        }
        if (!errors.isEmpty()) {
            throw InvalidRequestException.invalid(errors);
        }
        return request;
    }

    private static JsonNode parse(byte[] body) {
        if (body == null || body.length == 0) {
            throw InvalidRequestException.malformed();
        }
        JsonNode root;
        try {
            root = ApiJson.MAPPER.readTree(body);
        } catch (JacksonException | NumberFormatException exception) {
            // The exception text can quote the request, so it is neither kept nor logged.
            throw InvalidRequestException.malformed();
        }
        if (root == null || root.isMissingNode()) {
            throw InvalidRequestException.malformed();
        }
        return root;
    }

    private static AssessmentRequest request(Fields fields) {
        fields.allow("caseId", "evaluationContext", "partnerOne", "partnerTwo", "couple", "unresolvedInputs");
        return new AssessmentRequest(
                fields.requiredText("caseId"),
                fields.object("evaluationContext", false, AssessmentRequestReader::evaluationContext),
                fields.object("partnerOne", true, AssessmentRequestReader::inputGroup),
                fields.object("partnerTwo", true, AssessmentRequestReader::inputGroup),
                fields.object("couple", true, AssessmentRequestReader::inputGroup),
                inputs(fields, "unresolvedInputs"));
    }

    private static AssessmentRequest.EvaluationContextDto evaluationContext(Fields fields) {
        fields.allow("evaluatedAt", "description");
        return new AssessmentRequest.EvaluationContextDto(fields.timestamp("evaluatedAt"),
                fields.text("description"));
    }

    private static AssessmentRequest.InputGroup inputGroup(Fields fields) {
        fields.allow("inputs");
        return new AssessmentRequest.InputGroup(inputs(fields, "inputs"));
    }

    private static List<ClinicalInputDto> inputs(Fields fields, String name) {
        JsonNode array = fields.supplied(name, true);
        List<ClinicalInputDto> inputs = new ArrayList<>();
        if (array == null) {
            return inputs;
        }
        if (!array.isArray()) {
            fields.error(EntryCode.INVALID_TYPE, name);
            return inputs;
        }
        for (int index = 0; index < array.size(); index++) {
            JsonNode element = array.get(index);
            String path = fields.path(name) + "/" + index;
            if (!element.isObject()) {
                fields.errors.add(Entry.of(EntryCode.INVALID_TYPE, path, null));
                continue;
            }
            JsonNode id = element.path("id");
            String inputId = id.isString() && !id.asString().isBlank() ? id.asString() : null;
            inputs.add(input(new Fields(element, path, inputId, fields.errors)));
        }
        return inputs;
    }

    private static ClinicalInputDto input(Fields fields) {
        fields.allow("id", "concept", "state", "value", "valueAsRecorded", "attribution", "provenance", "unit",
                "referenceRange", "classificationProvenance", "investigationLifecycle", "originalWording", "note");
        String valueAsRecorded = fields.text("valueAsRecorded");
        if (valueAsRecorded != null && DecimalText.parse(valueAsRecorded) == null) {
            fields.error(EntryCode.INVALID_VALUE, "valueAsRecorded");
        }
        return new ClinicalInputDto(
                fields.requiredText("id"),
                fields.requiredText("concept"),
                fields.enumeration("state", true, InformationState.class),
                fields.supplied("value", false),
                valueAsRecorded,
                fields.object("attribution", true, AssessmentRequestReader::attribution),
                fields.object("provenance", true, AssessmentRequestReader::provenance),
                fields.text("unit"),
                fields.object("referenceRange", false, AssessmentRequestReader::referenceRange),
                fields.object("classificationProvenance", false, AssessmentRequestReader::provenance),
                fields.object("investigationLifecycle", false, AssessmentRequestReader::lifecycle),
                fields.textIfSupplied("originalWording"),
                fields.textIfSupplied("note"));
    }

    private static ClinicalInputDto.Attribution attribution(Fields fields) {
        fields.allow("subject", "reportedPartnerLabel");
        return new ClinicalInputDto.Attribution(
                fields.enumeration("subject", true, SubjectAttribution.Subject.class),
                fields.object("reportedPartnerLabel", false, label -> {
                    label.allow("label", "sourceText");
                    return new ClinicalInputDto.ReportedPartnerLabel(
                            label.enumeration("label", true, SubjectAttribution.ReportedPartnerLabel.class),
                            label.requiredText("sourceText"));
                }));
    }

    private static ClinicalInputDto.Provenance provenance(Fields fields) {
        fields.allow("origin", "sourceDescription", "sourceReference", "recordedAt", "methodOrContext");
        return new ClinicalInputDto.Provenance(
                fields.enumeration("origin", true, InputProvenance.Origin.class),
                fields.text("sourceDescription"), fields.text("sourceReference"),
                fields.timestamp("recordedAt"), fields.text("methodOrContext"));
    }

    private static ClinicalInputDto.ReferenceRange referenceRange(Fields fields) {
        fields.allow("low", "high", "unit", "text");
        return new ClinicalInputDto.ReferenceRange(fields.number("low"), fields.number("high"),
                fields.text("unit"), fields.text("text"));
    }

    private static ClinicalInputDto.Lifecycle lifecycle(Fields fields) {
        fields.allow("applicability", "performance", "resultAvailability", "performedAt");
        return new ClinicalInputDto.Lifecycle(
                fields.enumeration("applicability", false, InvestigationLifecycle.Applicability.class),
                fields.enumeration("performance", false, InvestigationLifecycle.Performance.class),
                fields.enumeration("resultAvailability", false,
                        InvestigationLifecycle.ResultAvailability.class),
                fields.timestamp("performedAt"));
    }

    /** One JSON object of the request. A property that is invalid is reported and read as null. */
    private record Fields(JsonNode node, String location, String inputId, List<Entry> errors) {

        void allow(String... names) {
            Set<String> allowed = Set.of(names);
            for (Map.Entry<String, JsonNode> property : node.properties()) {
                if (!allowed.contains(property.getKey())) {
                    error(EntryCode.UNKNOWN_PROPERTY, property.getKey());
                }
            }
        }

        /** The supplied property. Omission and an explicit null both mean that nothing was supplied. */
        JsonNode supplied(String name, boolean required) {
            JsonNode property = node.get(name);
            if (property != null && !property.isNull()) {
                return property;
            }
            if (required) {
                error(EntryCode.REQUIRED, name);
            }
            return null;
        }

        String text(String name) {
            return text(name, false);
        }

        String requiredText(String name) {
            String text = text(name, true);
            if (text != null && text.isBlank()) {
                error(EntryCode.REQUIRED, name);
            }
            return text;
        }

        /** An optional text that says something if it is supplied. */
        String textIfSupplied(String name) {
            String text = text(name);
            if (text != null && text.isBlank()) {
                error(EntryCode.INVALID_VALUE, name);
            }
            return text;
        }

        private String text(String name, boolean required) {
            JsonNode property = supplied(name, required);
            if (property == null || property.isString()) {
                return property == null ? null : property.asString();
            }
            error(EntryCode.INVALID_TYPE, name);
            return null;
        }

        BigDecimal number(String name) {
            JsonNode property = supplied(name, false);
            if (property == null || property.isNumber()) {
                return property == null ? null : property.decimalValue();
            }
            error(EntryCode.INVALID_TYPE, name);
            return null;
        }

        Instant timestamp(String name) {
            String text = text(name);
            if (text == null) {
                return null;
            }
            try {
                return OffsetDateTime.parse(text).toInstant();
            } catch (DateTimeException exception) {
                error(EntryCode.INVALID_VALUE, name);
                return null;
            }
        }

        <E extends Enum<E>> E enumeration(String name, boolean required, Class<E> type) {
            String text = text(name, required);
            if (text == null) {
                return null;
            }
            for (E constant : type.getEnumConstants()) {
                if (constant.name().equals(text)) {
                    return constant;
                }
            }
            error(EntryCode.INVALID_VALUE, name);
            return null;
        }

        <T> T object(String name, boolean required, Function<Fields, T> reader) {
            JsonNode property = supplied(name, required);
            if (property == null) {
                return null;
            }
            if (!property.isObject()) {
                error(EntryCode.INVALID_TYPE, name);
                return null;
            }
            return reader.apply(new Fields(property, path(name), inputId, errors));
        }

        String path(String name) {
            return location + "/" + name.replace("~", "~0").replace("/", "~1");
        }

        void error(EntryCode code, String name) {
            errors.add(Entry.of(code, path(name), inputId));
        }
    }
}
