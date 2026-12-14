package com.specforge.ai.orchestration.state;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.agents.critic.dto.SrsCriticResult;
import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.ai.evidence.dto.EvidenceItem;
import com.specforge.ai.orchestration.dto.ClarificationAnswer;
import com.specforge.ai.orchestration.dto.ResolvedClarification;
import com.specforge.ai.orchestration.dto.StageExecutionMetric;
import com.specforge.ai.orchestration.dto.WorkFlowResult;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
public class WorkflowState {

    private final String workflowId;

    private String projectName;

    private WorkflowStatus status;

    private ExtractionResult extractionResult;

    private RawAnalystResult analystResult;

    private GapAnalysisResult gapAnalysisResult;

    // New fields
    private SrsWriterResult writerResult;

    private SrsCriticResult criticResult;

    private int revisionCount;

    private String errorMessage;
    private String originalDescription;

    private final List<EvidenceItem> evidenceItems = new ArrayList<>();

    private List<ResolvedClarification> clarificationHistory =
            new ArrayList<>();
    private final List<StageExecutionMetric> executionMetrics = new ArrayList<>();

    private int clarificationRound;

    public WorkflowState(String workflowId) {
        this.workflowId = workflowId;
        this.status = WorkflowStatus.PENDING;
        this.revisionCount = 0;
    }

    public synchronized WorkFlowResult toResult() {

        return new WorkFlowResult(
                workflowId,
                projectName,
                status,
                extractionResult,
                analystResult,
                gapAnalysisResult,
                writerResult,
                criticResult,
                revisionCount,
                errorMessage
        );
    }

    public synchronized void addEvidence(EvidenceItem evidenceItem){
        if(evidenceItem == null){
            throw new IllegalArgumentException("Evidence item cannot be null");
        }
        if(!workflowId.equals(evidenceItem.workflowId())){
            throw new IllegalArgumentException("Evidence item workflowId does not match WorkflowState workflowId");
        }
        if(evidenceItem.evidenceId() == null || evidenceItem.evidenceId().isBlank()){
            throw new IllegalArgumentException("Evidence item evidenceId cannot be null or blank");
        }

        boolean duplicate = evidenceItems.stream().anyMatch(item -> item.evidenceId().equals(evidenceItem.workflowId()));
        if(duplicate){
            throw new IllegalArgumentException("Evidence item with the same evidenceId already exists in the WorkflowState");
        }
        evidenceItems.add(evidenceItem);

    }
    public List<EvidenceItem> getEvidenceItems() {
        return List.copyOf(evidenceItems);
    }
    //:to avoid race condition and ensure mutual exclusion
    public synchronized void setStatus(WorkflowStatus status){
        this.status = status;
    }
    public synchronized WorkflowStatus getStatus(){
        return this.status;
    }
    public String getWorkflowId(){
        return this.workflowId;
    }
    public synchronized String getProjectName(){
        return this.projectName;
    }
    public synchronized int getRevisionCount(){
        return revisionCount;
    }
    public synchronized void setRevisionCount(int revisionCount){
         this.revisionCount = revisionCount;
    }
    public synchronized void setErrorMessage(String errorMessage){
        this.errorMessage = errorMessage;
    }
    public synchronized String getErrorMessage(){
        return this.errorMessage;
    }
    public synchronized int getClarificationRound(){
        return this.clarificationRound;
    }
    public synchronized void setClarificationRound(int clarificationRound){
        this.clarificationRound = clarificationRound;
    }
    public synchronized ExtractionResult getextractionResult(){
        return this.extractionResult;
    }
    public synchronized void setExtractionResult(ExtractionResult extractionResult){
        this.extractionResult = extractionResult;
    }
    public synchronized RawAnalystResult getAnalystResult(){
        return this.analystResult;
    }
    public synchronized void setAnalystResult(RawAnalystResult analystResult) {
        this.analystResult = analystResult;
    }
    public synchronized GapAnalysisResult getGapAnalysisResult() {
        return this.gapAnalysisResult;
    }
    public synchronized void setGapAnalysisResult(GapAnalysisResult gapAnalysisResult) {
        this.gapAnalysisResult = gapAnalysisResult;
    }
    public synchronized SrsWriterResult getWriterResult() {
        return this.writerResult;
    }
    public synchronized void setWriterResult(SrsWriterResult writerResult) {
        this.writerResult = writerResult;
    }
    public synchronized SrsCriticResult getCriticResult() {
        return this.criticResult;
    }
    public synchronized void setCriticResult(SrsCriticResult criticResult) {
        this.criticResult = criticResult;
    }


    public synchronized void updateExtractionResult(ExtractionResult result){
        if(result == null){
            throw new IllegalArgumentException("ExtractionResult cannot be null");
        }
        this.extractionResult = result;
        this.projectName = result.projectName();
    }
    public synchronized List<ResolvedClarification> getClarificationHistory() {
        return List.copyOf(clarificationHistory);
    }
    public synchronized void addClarificationHistory(List<ResolvedClarification> newAnswers, int round){
        if(newAnswers == null || newAnswers.isEmpty()){
            throw new IllegalArgumentException("New answers cannot be null or empty");
        }
        if(round != clarificationRound+1){
            throw new IllegalArgumentException("Round number must be exactly one greater than the current clarification round");
        }
        List<ResolvedClarification> safeAnswer = List.copyOf(newAnswers);
        clarificationHistory.addAll(safeAnswer);
        clarificationRound = round;
    }
    public synchronized void resetAgentResults() {

        this.extractionResult = null;

        this.analystResult = null;

        this.gapAnalysisResult = null;

        this.writerResult = null;

        this.criticResult = null;

        this.revisionCount = 0;

        this.errorMessage = null;
    }
    public synchronized void markFailed(String message) {

        this.errorMessage = message;

        this.status = WorkflowStatus.FAILED;
    }
    public synchronized void addExecutionMetric(StageExecutionMetric metric){
        executionMetrics.add(Objects.requireNonNull(metric));
    }

    public synchronized List<StageExecutionMetric> getExecutionMetrics() {
        return List.copyOf(executionMetrics);
    }
}