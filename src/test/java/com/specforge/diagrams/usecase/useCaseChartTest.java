package com.specforge.diagrams.usecase;


import com.specforge.diagram.render.PlantUmlRenderer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class UseCaseChartTest {

    private final PlantUmlRenderer renderer =
            new PlantUmlRenderer();

    @Test
    void shouldGenerateHotelUseCaseDiagram() throws IOException {

        // 1. Arrange

        String sampleUMLCode = """

                @startuml
                left to right direction
                skinparam packageStyle rectangle

                actor "Guest" as guest
                actor "Receptionist" as recep
                actor "Housekeeping Staff" as hk
                actor "Hotel Manager" as mgr
                actor "Payment Gateway" as pg

                rectangle "Hotel Management System" {
                  usecase "Search Available Rooms" as UC1
                  usecase "Book Room" as UC2
                  usecase "Cancel Reservation" as UC3
                  usecase "Modify Reservation" as UC4
                  usecase "Check-In Guest" as UC5
                  usecase "Check-Out Guest" as UC6
                  usecase "Process Payment" as UC7
                  usecase "Apply Discount / Promo" as UC8
                  usecase "Request Room Service" as UC9
                  usecase "Update Room Cleaning Status" as UC10
                  usecase "Manage Room Inventory & Rates" as UC11
                  usecase "Generate Occupancy & Revenue Reports" as UC12
                }

                guest --> UC1
                guest --> UC2
                guest --> UC3
                guest --> UC4
                guest --> UC9

                recep --> UC2
                recep --> UC3
                recep --> UC5
                recep --> UC6

                hk --> UC10

                mgr --> UC11
                mgr --> UC12

                UC7 --> pg

                UC2 ..> UC7 : <<include>>
                UC6 ..> UC7 : <<include>>
                UC5 ..> UC2 : <<include>>
                UC8 ..> UC7 : <<extend>>
                UC6 ..> UC10 : <<include>>

                @enduml

                """;

        // 2. Act

        byte[] image = renderer.renderPng(sampleUMLCode);

        // 3. Assert

        assertNotNull(image);

        assertTrue(
                image.length > 0,
                "Generated image should not be empty"
        );

        BufferedImage bufferedImage = ImageIO.read(
                new ByteArrayInputStream(image)
        );

        assertNotNull(
                bufferedImage,
                "Generated content must be a readable image"
        );

        assertTrue(bufferedImage.getWidth() > 0);
        assertTrue(bufferedImage.getHeight() > 0);

        // 4. Save image for visual inspection

        Path outputPath = Path.of(
                "target",
                "test-diagrams",
                "hotel-use-case.png"
        );

        Files.createDirectories(outputPath.getParent());

        Files.write(outputPath, image);

        System.out.println(
                "Diagram saved to: " + outputPath.toAbsolutePath()
        );

        System.out.println(
                "Image size: " + image.length + " bytes"
        );

        System.out.println(
                "Dimensions: "
                        + bufferedImage.getWidth()
                        + " x "
                        + bufferedImage.getHeight()
        );
    }
}