package com.specforge.ai.agents.critic;

import com.specforge.ai.agents.critic.dto.CriticalIssue;
import com.specforge.ai.agents.critic.dto.RawCriticResult;
import com.specforge.ai.agents.critic.dto.SrsCriticResult;
import com.specforge.ai.enums.CriticSeverity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SrsCriticMapper {
    public SrsCriticResult map(RawCriticResult rawCriticResult, String projectName){
        double overallScore = rawCriticResult.groundednessScore() * 0.40
                        + rawCriticResult.coverageScore() * 0.30
                        + rawCriticResult.consistencyScore() * 0.20
                        + rawCriticResult.clarityScore() * 0.10;

        boolean hasSeriousIssue = rawCriticResult.issues().stream()
                .anyMatch(issue -> issue.severity() == CriticSeverity.CRITICAL || issue.severity() == CriticSeverity.HIGH);
        boolean requiredRevision = hasSeriousIssue || overallScore <0.85;

        List<CriticalIssue> criticalIssues = new ArrayList<>();
        int issueNumber = 1;
        for(var issue : rawCriticResult.issues()){
            String issueId = String.format("ISSUE-%03d", issueNumber++);
            CriticalIssue criticalIssue = new CriticalIssue(
                    issueId,
                    issue.sectionType(),
                    issue.requirementIds(),
                    issue.type(),
                    issue.severity(),
                    issue.description(),
                    issue.problematicContent(),
                    issue.evidence(),
                    issue.recommendation(),
                    issue.confidence()
            );
            criticalIssues.add(criticalIssue);
        }

        return new SrsCriticResult(
                projectName,
                overallScore,
                rawCriticResult.groundednessScore(),
                rawCriticResult.coverageScore(),
                rawCriticResult.consistencyScore(),
                rawCriticResult.clarityScore(),
                criticalIssues,
                requiredRevision
        );

    }
}
