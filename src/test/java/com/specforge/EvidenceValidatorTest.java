package com.specforge;

import com.specforge.ai.enums.EvidenceSourceType;
import com.specforge.ai.enums.EvidenceStatus;
import com.specforge.ai.evidence.dto.EvidenceItem;
import com.specforge.ai.evidence.dto.EvidenceReference;
import com.specforge.ai.validation.EvidenceValidator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class EvidenceValidatorTest {

    private final EvidenceValidator validator =
            new EvidenceValidator();

    @Test
    void shouldAcceptValidEvidenceReference() {

        EvidenceItem evidence = new EvidenceItem(
                "EVD-001",
                "WF-001",
                EvidenceSourceType.ORIGINAL_DESCRIPTION,
                "Students can book tutoring sessions.",
                "original_description",
                EvidenceStatus.CONFIRMED
        );

        EvidenceReference reference =
                new EvidenceReference(
                        "EVD-001",
                        "Students can book tutoring sessions"
                );

        assertDoesNotThrow(() ->
                validator.validateReferences(
                        "WF-001",
                        List.of(reference),
                        List.of(evidence)
                )
        );
    }
}