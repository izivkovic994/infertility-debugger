package com.infertilitydebugger.backend.api;

import com.infertilitydebugger.backend.application.AssessmentService;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** The only application operation: evaluates one complete case and keeps nothing. */
@RestController
class AssessmentController {

    private final AssessmentService assessmentService;
    private final AssessmentRequestReader reader = new AssessmentRequestReader();
    private final AssessmentRequestValidator validator;
    private final AssessmentResponseMapper responseMapper;

    AssessmentController(AssessmentService assessmentService, KnowledgeGraph graph,
            StructuredValueValidator structuredValues) {
        this.assessmentService = assessmentService;
        this.validator = new AssessmentRequestValidator(assessmentService, structuredValues);
        this.responseMapper = new AssessmentResponseMapper(graph);
    }

    /** Works on raw JSON so that the framework never binds, converts or logs a patient case. */
    @PostMapping(path = "/api/assessments/evaluate", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<byte[]> evaluate(@RequestBody(required = false) byte[] body) {
        AssessmentRequest request = reader.read(body);
        validator.validate(request);
        AssessmentResponse response = responseMapper.toResponse(
                assessmentService.assess(ClinicalCaseMapper.toCase(request)), request.evaluationContext());
        return ResponseEntity.ok(ApiJson.MAPPER.writeValueAsBytes(response));
    }
}
