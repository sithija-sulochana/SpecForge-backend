package com.specforge.diagram.render;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.error.PSystemError;

import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Component
public class PlantUmlRenderer {

    public byte[] renderPng(String source) {

        if (source == null || source.isBlank() || source.length() > 20_000) {
            throw new IllegalArgumentException("Invalid diagram source");
        }

        SourceStringReader reader = new SourceStringReader(source);

        if (reader.getBlocks().size() != 1 || reader.getBlocks().get(0).getDiagram() instanceof PSystemError) {

            throw new IllegalArgumentException("PlantUML syntax is invalid");
        }

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            var description = reader.outputImage(output, new FileFormatOption(FileFormat.PNG));

            if (description == null || output.size() == 0) {

                throw new IllegalStateException("Diagram generation failed");
            }

            return output.toByteArray();

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Failed to render diagram", e
            );
        }
    }
}