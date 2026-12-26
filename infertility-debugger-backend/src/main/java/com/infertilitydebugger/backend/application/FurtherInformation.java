package com.infertilitydebugger.backend.application;

import java.util.List;
import java.util.Objects;

import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphNode;

/**
 * Information beside the results (Explainability Section 3.10). It is derived from a finished assessment and
 * changes no cause, group, status or suggestion.
 *
 * @param missingClassifications in the order of the inputs
 * @param workupWithoutRecord in graph order. An overview, never a test that is due.
 */
public record FurtherInformation(List<MissingClassification> missingClassifications,
        List<WorkupPart> workupWithoutRecord, List<GuidelineNote> guidelineNotes) {
    public FurtherInformation {
        missingClassifications = List.copyOf(missingClassifications);
        workupWithoutRecord = List.copyOf(workupWithoutRecord);
        guidelineNotes = List.copyOf(guidelineNotes);
    }

    /**
     * A recorded entry that a doctor can still classify. It never says which choice leads to which result.
     *
     * @param causes the causes concerned, in graph order. A cause can already be supported by something else.
     * @param findings other graph concepts concerned, in graph order
     * @param recognizedValues every choice, in the order of the vocabulary
     */
    public record MissingClassification(String inputId, Subject subject, List<GraphNode> causes,
            List<GraphNode> findings, List<String> recognizedValues) {
        public MissingClassification {
            Objects.requireNonNull(inputId);
            Objects.requireNonNull(subject);
            causes = List.copyOf(causes);
            findings = List.copyOf(findings);
            recognizedValues = List.copyOf(recognizedValues);
        }
    }

    public record WorkupPart(String investigationId, Subject subject) {
        public WorkupPart {
            Objects.requireNonNull(investigationId);
            Objects.requireNonNull(subject);
        }
    }

    public record GuidelineNote(String id, Subject subject, List<String> sourceReferences) {
        public GuidelineNote {
            Objects.requireNonNull(id);
            Objects.requireNonNull(subject);
            sourceReferences = List.copyOf(sourceReferences);
        }
    }
}
