package com.specforge.diagram.builder;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.diagram.dto.usecase.ActorNode;
import com.specforge.diagram.dto.usecase.UseCaseAssociation;
import com.specforge.diagram.dto.usecase.UseCaseDiagramModel;
import com.specforge.diagram.dto.usecase.UseCaseNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class UseCaseModelBuilder {
    public UseCaseDiagramModel build(ExtractionResult extraction, RawAnalystResult analystResult) {

        List<ActorNode> actors = new ArrayList<>();

        List<UseCaseNode> useCases = new ArrayList<>();

        Set<UseCaseAssociation> associations =
                new HashSet<>();

        Map<String, String> actorIds = new HashMap<>();

        Map<String, String> requirementToUseCase =
                new HashMap<>();

        // TODO 1: Generate actor nodes.
        int actorCount = 0;
        for(var actor : extraction.actors()){
            if(actorIds.containsKey(actor)){
                continue;
            }
            String actorId = "A"+(++actorCount);
            actors.add(new ActorNode(actorId, actor));
            actorIds.put(actor, actorId);
        }
        // TODO 2: Generate use case nodes.
        int useCaseCount = 0;
        for (var useCase : extraction.requirements()){
           String useCaseId = "UC"+(++useCaseCount);
           useCases.add(new UseCaseNode(useCaseId,useCase.title(), List.of(useCase.id())));
           requirementToUseCase.put(useCase.id(), useCaseId);
        }

        // TODO 3: Match analyst roles to actor IDs.
        for(var analysis : analystResult.analyses()){
            String userId = requirementToUseCase.get(analysis.requirementId());
            if(userId == null){
                continue;
            }
            for (String role : analysis.userRoles()){
                String actorId = actorIds.get(role);
                if(actorId == null){
                    continue;
                }
                associations.add(new UseCaseAssociation(actorId, userId));
            }
        }
        // TODO 4: Generate supported associations.

        // TODO 5: Remove duplicate associations.

        return new UseCaseDiagramModel(
                extraction.projectName(),
                actors,
                  useCases,
                new ArrayList<>(associations)
        );
    }
}
