package com.specforge.diagram.validator;

import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.diagram.dto.usecase.ActorNode;
import com.specforge.diagram.dto.usecase.UseCaseAssociation;
import com.specforge.diagram.dto.usecase.UseCaseDiagramModel;
import com.specforge.diagram.dto.usecase.UseCaseNode;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
@Component
public class UseCaseDiagramValidator {
    public void validate(UseCaseDiagramModel model, ExtractionResult extraction) {

        //  Validate model and collections.
        if(model == null){
            throw new IllegalArgumentException("Use case diagram model is null.");
        }
        if(model.associations() == null){
            throw new IllegalArgumentException("Use case diagram model associations are null.");
        }
        if(model.actors() == null){
            throw new IllegalArgumentException("Use case diagram model actors are null.");
        }
        if(model.useCases() == null){
            throw new IllegalArgumentException("Use case diagram model use cases are null.");
        }
        if(extraction == null){
            throw new IllegalArgumentException("Extraction result is null.");
        }

        //  Detect duplicate actor IDs.
        Set<String> actorIds = new HashSet<>();
        Set<String> useCaseIds = new HashSet<>();
        for (ActorNode actor : model.actors()){
            if(actor.id() == null || actor.name() == null){
                throw new IllegalArgumentException("Actor has null ID or name.");
            }
            if (!actor.id().matches("A[0-9]+")) {
                throw new IllegalArgumentException(
                        "Invalid actor ID: " + actor.id()
                );
            }
            if(!actorIds.add(actor.id())){
                throw new IllegalArgumentException("Duplicate actor ID detected: " + actor.id());
            }

        }
        for (UseCaseNode useCase : model.useCases()){
            if(useCase.id() == null || useCase.name() == null){
                throw new IllegalArgumentException("Use case has null ID or name.");
            }
            if (!useCase.id().matches("UC[0-9]+")) {
                throw new IllegalArgumentException(
                        "Invalid actor ID: " + useCase.id()
                );
            }

            if(!useCaseIds.add(useCase.id())){
                throw new IllegalArgumentException("Duplicate use case ID detected: " + useCase.id());
            }

        }
        //  Validate requirement references.
        Set<String> requirementIds = extraction.requirements().stream()
                .map(req -> req.id())
                .collect(Collectors.toSet());
        for(var useCase: model.useCases()){
            if(useCase.requirementIds() == null || useCase.requirementIds().isEmpty()){
                throw new IllegalArgumentException("Use case has null or empty requirement IDs: " + useCase.id());
            }
            for (String requirementId : useCase.requirementIds()){
                if(requirementId == null || requirementId.isBlank()){
                    throw new IllegalArgumentException("Use case has null or empty requirement ID: " + useCase.id());
                }

                if(!requirementIds.contains(requirementId)){
                    throw new IllegalArgumentException("Use case has invalid requirement ID: " + requirementId + " for use case: " + useCase.id());
                }
            }
        }
        // Validate every association.
        for(var association: model.associations()){
            if(association.actorId() == null || association.useCaseId() == null){
                throw new IllegalArgumentException("Association has null actor ID or use case ID.");
            }
            if(!actorIds.contains(association.actorId())){
                throw new IllegalArgumentException("Association has invalid actor ID: " + association.actorId());
            }
            if(!useCaseIds.contains(association.useCaseId())){
                throw new IllegalArgumentException("Association has invalid use case ID: " + association.useCaseId());
            }
        }

    }
}
