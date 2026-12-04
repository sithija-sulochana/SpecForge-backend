package com.specforge.ai.service;

import com.specforge.ai.agents.critic.dto.CriticalIssue;
import com.specforge.ai.agents.critic.dto.SrsCriticResult;
import com.specforge.ai.agents.writer.SrsWriterAgent;
import com.specforge.ai.agents.writer.dto.SrsSection;
import com.specforge.ai.agents.writer.dto.SrsWriterInput;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.enums.SrsSectionType;
import com.specforge.ai.validation.SrsWriterValidator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SrsRevisionService {
    private final SrsWriterAgent writerAgent;
    private final SrsWriterValidator validator;

    public SrsRevisionService(SrsWriterAgent writerAgent, SrsWriterValidator validator) {
        this.writerAgent = writerAgent;
        this.validator = validator;
    }

    public SrsWriterResult revise(SrsWriterInput input, SrsWriterResult existingDocument, SrsCriticResult criticResult) {
        validator.validateInput(input);
        Map<SrsSectionType, List<CriticalIssue>> issuesBySelection = criticResult.issues().stream().collect(Collectors.groupingBy(CriticalIssue::sectionType));

        List<SrsSection> updateSection = new ArrayList<>();
        List<SrsSectionType> expectedSections = existingDocument.sections().stream().map(SrsSection::type).toList();
        for (SrsSection section : existingDocument.sections()) {
            List<CriticalIssue> issues = issuesBySelection.getOrDefault(section.type(), List.of());
            if (issues.isEmpty() || isDeterministicSection(section.type())) {
                updateSection.add(section);
            } else {
                SrsSection reviseSection = writerAgent.regenerateSection(input,section,issues);
                updateSection.add(reviseSection);

            }

        }
        SrsWriterResult revisedDocument = new SrsWriterResult(
                existingDocument.projectName(),
                "1.1-draft",
                List.copyOf(updateSection)
        );

        validator.validateDocument(
                revisedDocument,
                expectedSections
        );

        return revisedDocument;
    }
    private boolean isDeterministicSection(
            SrsSectionType sectionType
    ) {

        return switch (sectionType) {

            case TRACEABILITY_MATRIX,
                 ACCEPTANCE_CRITERIA,
                 OPEN_ISSUES -> true;

            default -> false;
        };
    }
}
