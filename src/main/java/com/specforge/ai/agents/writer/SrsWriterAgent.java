package com.specforge.ai.agents.writer;

import com.specforge.ai.agents.critic.dto.CriticalIssue;
import com.specforge.ai.agents.writer.dto.RawSrsSection;
import com.specforge.ai.agents.writer.dto.SrsSection;
import com.specforge.ai.agents.writer.dto.SrsWriterInput;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.enums.SrsSectionType;
import com.specforge.ai.prompt.SrsWriterPromptBuilder;
import com.specforge.ai.provider.LLMClient;
import com.specforge.ai.provider.SchemaLoader;
import com.specforge.ai.validation.SrsWriterValidator;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import tools.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;

@Component
public class SrsWriterAgent {
    private final LLMClient llmClient;
    private final ObjectMapper objectMapper;
    private final SrsWriterPromptBuilder promptBuilder;
    private final SrsWriterValidator validator;
    private final JsonNode schema;
    private final SchemaLoader schemaLoader;
    public SrsWriterAgent(LLMClient llmClient, ObjectMapper objectMapper, SrsWriterPromptBuilder promptBuilder, SrsWriterValidator validator, SchemaLoader schemaLoader) {
        this.llmClient = llmClient;
        this.objectMapper = objectMapper;
        this.promptBuilder = promptBuilder;
        this.validator = validator;
        this.schemaLoader = schemaLoader;
        this.schema = schemaLoader.load("srs-writer-schema.json");
    }
    public SrsWriterResult execute(SrsWriterInput input) {
        validator.validateInput(input);
        List<SrsSectionType> expectedSections = List.of(SrsSectionType.values());
        List<SrsSection> sections = new ArrayList<>();
        int sectionNum = 1;

        for(SrsSectionType sectionType : expectedSections){
            SrsSection section = switch (sectionType){
                case TRACEABILITY_MATRIX -> generateTraceabilityMatrix(input, sectionNum);
                case ACCEPTANCE_CRITERIA -> generateAcceptanceCriteria(input, sectionNum);
                case OPEN_ISSUES -> generateOpenIssues(input, sectionNum);
                default -> generateSection(input, sectionType, sectionNum);
            };
            sections.add(section);
            sectionNum++;

        }
       SrsWriterResult result = new SrsWriterResult(input.extractionResult().projectName(), "1.0-draft", sections);
        return result;


    }

    private SrsSection generateSection(SrsWriterInput input, SrsSectionType sectionType, int sectionNumber) {

        String prompt = promptBuilder.buildPrompt(input, sectionType);

        String response = llmClient.generate("You are a software requirements specification writer.", prompt,schema);
        RawSrsSection rawSrsSection = objectMapper.readValue(response, RawSrsSection.class);

        validator.validateSection(rawSrsSection, input);
        return new SrsSection(
                sectionNumber,
                sectionType,
                sectionType.getTitle(),
                rawSrsSection.content(),
                rawSrsSection.requirementIds()
        );


    }
    private SrsSection generateTraceabilityMatrix(SrsWriterInput input, int sectionNumber){
        StringBuilder content = new StringBuilder();
        List<String> requirements = new ArrayList<>();

        content.append("| Requirement ID | Title | Source | Priority |\n");
        content.append("|---|---|---|---|\n");
        for(var req : input.extractionResult().requirements()){
            content.append("|").append(req.id()).append("|").append(req.title()).append("|").append(req.source()).append("|").append(req.priority()).append("|\n");
            requirements.add(req.id());
        }
        return new SrsSection(
                sectionNumber,
                SrsSectionType.TRACEABILITY_MATRIX,
                SrsSectionType.TRACEABILITY_MATRIX.getTitle(),
                content.toString(),
                requirements
        );
    }
    private SrsSection generateAcceptanceCriteria(SrsWriterInput input, int sectionNumber){
        StringBuilder content = new StringBuilder();
        List<String> requirements = new ArrayList<>();

        content.append("The following acceptant criteria are proposed by the Requirement Analyst Agent and require review \n\n");

        for (var analysis : input.analystResult().analyses()){
            content.append("## ").append(analysis.requirementId()).append("\n\n");
            var criteria = analysis.acceptanceCriteria();
            if(criteria == null || criteria.isEmpty()){
                content.append("No acceptance criteria provided\n\n");
            } else {
                int criterionNumber = 1;
                for (var criterion : criteria) {
                    content.append(criterionNumber).append(". ").append(criterion).append("\n");
                    criterionNumber++;

                }
                content.append("\n");
            }
        }
        return new SrsSection(
                sectionNumber,
                SrsSectionType.ACCEPTANCE_CRITERIA,
                SrsSectionType.ACCEPTANCE_CRITERIA.getTitle(),
                content.toString(),
                requirements
        );
    }
    private SrsSection generateOpenIssues(SrsWriterInput input, int sectionNumber) {
        StringBuilder content = new StringBuilder();
        List<String> requirementIds = new ArrayList<>();
        var gaps = input.gapAnalysisResult().gaps();
        content.append("### Detected Gaps \n\n");
        if(gaps.isEmpty()){
            content.append("No gaps detected in the requirements.\n");
        } else {
            for (var gap : gaps) {
                content.append("#### ").append(gap.gapId()).append("\n\n");
                content.append("- **Type:** ").append(gap.type()).append("\n");

                content.append("- **Severity:** ").append(gap.severity()).append("\n");

                content.append("- **Description:** ").append(gap.description()).append("\n");

                content.append("- **Reason:** ").append(gap.reason()).append("\n");

                content.append("- **Clarification Question:** ").append(gap.clarificationQuestion()).append("\n");

                content.append("- **Blocking:** ").append(gap.blocking()).append("\n\n");

                requirementIds.addAll(gap.requirementIds());
            }
            content.append("## Open Questions\n\n");
            var questions = input.extractionResult().openQuestions();
            if(questions.isEmpty()){
                content.append("No open questions detected in the requirements.\n");
            } else {
                for (var question : questions) {
                    content.append("- ").append(question).append("\n");
                }
            }
            content.append("## Asumptions");
            var assumptions = input.extractionResult().assumptions();
            if(assumptions.isEmpty()){
                content.append("No assumptions detected in the requirements.\n");
            }else{
                for (var assumption : assumptions) {
                    content.append("- ").append(assumption).append("\n");
                }
            }
        }
        return new SrsSection(
                sectionNumber,
                SrsSectionType.OPEN_ISSUES,
                SrsSectionType.OPEN_ISSUES.getTitle(),
                content.toString(),
                requirementIds
        );

     }
    public SrsSection regenerateSection(SrsWriterInput input, SrsSection existingSection, List<CriticalIssue> issues){
        validator.validateInput(input);
        if(existingSection == null){
            throw new IllegalArgumentException("Existing section cannot be null");
        }
        if(issues == null || issues.isEmpty()){
            throw new IllegalArgumentException("Critical issues cannot be null or empty");
        }
        boolean hasUnrelatedIssue = issues.stream().anyMatch(issue -> issue == null || issue.sectionType() != existingSection.type());
        if(hasUnrelatedIssue){
            throw new IllegalArgumentException("All critical issues must be related to the existing section type");
        }
        String prompt = promptBuilder.buildRevisionPrompt(input, existingSection, issues);
        String response = llmClient.generate("You are a software requirements specification writer.", prompt, schema);
        RawSrsSection rawSrsSection = objectMapper.readValue(response, RawSrsSection.class);
        validator.validateSection(rawSrsSection, input);
        return new SrsSection(
                existingSection.sectionNumber(),
                existingSection.type(),
                existingSection.title(),
                rawSrsSection.content(),
                rawSrsSection.requirementIds()
        );
    }

}


