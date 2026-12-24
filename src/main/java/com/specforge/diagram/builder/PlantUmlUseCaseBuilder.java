package com.specforge.diagram.builder;

import com.specforge.diagram.dto.usecase.ActorNode;
import com.specforge.diagram.dto.usecase.UseCaseDiagramModel;
import org.springframework.stereotype.Component;

@Component
public class PlantUmlUseCaseBuilder {
    public String build(UseCaseDiagramModel model) {

        StringBuilder source = new StringBuilder();

        source.append("@startuml\n");

        source.append("left to right direction\n\n");

        // TODO 1: Generate actor declarations.
        for(var actor : model.actors()){
            source.append(
                    "actor \"%s\" as %s\n".formatted(safeLabel(actor.name()), actor.id())
            );
        }

        source.append("rectangle \"")
                .append(safeLabel(model.projectName()))
                .append("\" {\n");

        // TODO 2: Generate use case declarations.
        for (var usecase : model.useCases()){
            source.append(
                    "usecase \"%s\" as %s\n".formatted(safeLabel(usecase.name()), usecase.id())
            );
        }

        source.append("}\n");

        // TODO 3: Generate actor associations.
        for (var association : model.associations()){
            source.append(
                    "%s -- %s\n".formatted(association.actorId(), association.useCaseId())
            );
        }

        source.append("@enduml");

        return source.toString();
    }

    private String safeLabel(String label) {

        if (label == null ||
                !label.matches("[\\p{L}\\p{N} .,_()/-]{1,100}")) {

            throw new IllegalArgumentException(
                    "Unsupported diagram label"
            );
        }

        return label;
    }
}
