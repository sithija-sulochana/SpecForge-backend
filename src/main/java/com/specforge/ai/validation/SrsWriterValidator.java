package com.specforge.ai.validation;

import com.specforge.ai.agents.gap.dto.RequirementGap;
import com.specforge.ai.agents.writer.dto.RawSrsSection;
import com.specforge.ai.agents.writer.dto.SrsSection;
import com.specforge.ai.agents.writer.dto.SrsWriterInput;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.enums.SrsSectionType;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class SrsWriterValidator {
    public void validateInput(SrsWriterInput input ){
        if(input == null){
            throw new IllegalArgumentException("SRS Writer input cannot be null");
        }
        if(input.gapAnalysisResult() == null){
            throw new IllegalArgumentException("GapAnalysisResult cannot be null");
        }
        if(input.extractionResult() == null){
            throw new IllegalArgumentException("ExtractionResult cannot be null");
        }
        if(input.analystResult() == null){
            throw new IllegalArgumentException("AnalystResult cannot be null");
        }
        if (input.gapAnalysisResult().gaps() == null) {
            throw new IllegalArgumentException(
                    "Gap list cannot be null");
        }

        if (input.extractionResult().requirements() == null) {
            throw new IllegalArgumentException(
                    "Requirements cannot be null");
        }
        boolean hasBlockGaps = input.gapAnalysisResult()
                .gaps()
                .stream()
                .anyMatch(RequirementGap::blocking);
        if(hasBlockGaps){
            throw new IllegalArgumentException("Cannot generate SRS document with blocking gaps");
        }
    }
    public void validateSection(RawSrsSection section, SrsWriterInput input){
        validateInput(input);
        if(section == null){
            throw new IllegalArgumentException("RawSrsSection cannot be null");
        }
        if(section.content() == null||section.content().isBlank() ){
            throw new IllegalArgumentException("RawSrsSection content cannot be null or blank");
        }
        boolean hasUnknownReqIds = section.requirementIds().stream().anyMatch(reqId -> input.extractionResult().requirements().stream().noneMatch(req -> req.id().equals(reqId)));
        if(hasUnknownReqIds){
            throw new IllegalArgumentException("RawSrsSection contains unknown requirement IDs");
        }

    }
    public void validateDocument(SrsWriterResult result, List<SrsSectionType> expectedSections){
        if(result == null){
            throw new IllegalArgumentException("SrsWriterResult cannot be null");
        }
        if(result.projectName() == null || result.projectName().isBlank()){
            throw new IllegalArgumentException("SrsWriterResult projectName cannot be null or blank");
        }
        if(result.sections() == null || result.sections().isEmpty()){
            throw new IllegalArgumentException("SrsWriterResult sections cannot be null or empty");
        }

        Set<SrsSectionType> generatedTypes = new HashSet<>();
        for (SrsSection section : result.sections()){
            if (section == null || section.type() == null) {
                throw new IllegalArgumentException(
                        "Invalid SRS section");
            }

            if (!generatedTypes.add(section.type())) {
                throw new IllegalArgumentException(
                        "Duplicate section: " + section.type());
            }
        }

        if (!generatedTypes.equals(new HashSet<>(expectedSections))) {
            throw new IllegalArgumentException(
                    "Generated sections do not match expected sections");
        }
        }

    }


