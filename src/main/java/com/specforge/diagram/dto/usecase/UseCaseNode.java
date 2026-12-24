package com.specforge.diagram.dto.usecase;

import java.util.List;

public record UseCaseNode(
        String id,
        String name,
        List<String> requirementIds
) {
}
