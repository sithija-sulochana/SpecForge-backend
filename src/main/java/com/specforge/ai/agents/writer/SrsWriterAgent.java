package com.specforge.ai.agents.writer;

import com.specforge.ai.agents.critic.dto.CriticalIssue;
import com.specforge.ai.agents.writer.dto.RawSrsSection;
import com.specforge.ai.agents.writer.dto.SrsSection;
import com.specforge.ai.agents.writer.dto.SrsWriterInput;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.enums.SrsSectionType;
import com.specforge.ai.evidence.dto.EvidenceItem;
import com.specforge.ai.prompt.SrsWriterPromptBuilder;
import com.specforge.ai.provider.LLMClient;
import com.specforge.ai.provider.SchemaLoader;
import com.specforge.ai.validation.SrsWriterValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.core.exc.UnexpectedEndOfInputException;
import tools.jackson.databind.ObjectMapper;

import tools.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SrsWriterAgent {
    private final LLMClient llmClient;
    private final ObjectMapper objectMapper;
    private final SrsWriterPromptBuilder promptBuilder;
    private final SrsWriterValidator validator;
    private final JsonNode schema;
    private static final Logger log = LoggerFactory.getLogger(SrsWriterAgent.class);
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
        for (int attempt = 1; attempt <=2 ; attempt++) {

        prompt = attempt == 1 ? prompt : prompt + """  
                    Your previous response was incomplete.
                    Use concise language without omitting requirements.
                    Return one complete and valid JSON object.
                    Avoid repeating information.
                    """;
        String response = llmClient.generate("You are a software requirements specification writer.", prompt,schema);


            try{
                RawSrsSection rawSrsSection = objectMapper.readValue(response, RawSrsSection.class);

                validator.validateSection(rawSrsSection, input);
                log.info(
                        "Section {} response length: {} characters",
                        sectionType,
                        response.length()
                );
                return new SrsSection(
                        sectionNumber,
                        sectionType,
                        sectionType.getTitle(),
                        rawSrsSection.content(),
                        rawSrsSection.requirementIds()
                );
            }catch (UnexpectedEndOfInputException e ){
                log.warn("Incomplete JSON for section {} on attempt {}" , sectionType, attempt);
                if(attempt == 2){
                    throw new IllegalArgumentException("Failed to generate valid JSON for section " + sectionType + " after 2 attempts.");
                }
            }
        }
        throw new IllegalArgumentException("Unexpected section generation failure for section " + sectionType);

    }
    private SrsSection generateTraceabilityMatrix(SrsWriterInput input, int sectionNumber){
        StringBuilder content = new StringBuilder();
        List<String> requirements = new ArrayList<>();
        List<EvidenceItem> evidenceItems = input.evidenceItems();
        List<String> requirementIds = new ArrayList<>();
        Map<String, EvidenceItem> evidenceMap =
                input.evidenceItems().stream()
                        .collect(Collectors.toMap(
                                EvidenceItem::evidenceId,
                                Function.identity()
                        ));
        content.append("| Requirement ID | Title | Priority | " + "Evidence ID | Source Type | Source Reference |\n");
        content.append("|---|---|---|---|---|---|\n");
        for(var req : input.extractionResult().requirements()){
            requirementIds.add(req.id());
            for (var reference : req.evidenceReferences()){
                EvidenceItem evidenceItem = evidenceMap.get(reference.evidenceId());
                if(evidenceItem == null){
                    throw new IllegalArgumentException("Evidence item not found for reference: " + reference.evidenceId());
                }
                content.append("| ")
                            .append(req.id()).append(" | ")
                            .append(req.title()).append(" | ")
                            .append(req.priority()).append(" | ")
                            .append(evidenceItem.evidenceId()).append(" | ")
                            .append(evidenceItem.sourceType()).append(" | ")
                            .append(evidenceItem.sourceReference()).append(" |\n");
            }



        }

        return new SrsSection(
                sectionNumber,
                SrsSectionType.TRACEABILITY_MATRIX,
                SrsSectionType.TRACEABILITY_MATRIX.getTitle(),
                content.toString(),
                requirementIds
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


