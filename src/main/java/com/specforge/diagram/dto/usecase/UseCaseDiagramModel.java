package com.specforge.diagram.dto.usecase;

import java.util.List;
public record UseCaseDiagramModel(
        String projectName,
        List<ActorNode> actors,
        List<UseCaseNode> useCases,
        List<UseCaseAssociation> associations
) {
}
