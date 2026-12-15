package com.kisanvalue.Service;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiseaseScreeningServiceTest {
    private final DiseaseScreeningService service = new DiseaseScreeningService();

    @Test
    void reportsYellowDiscolorationAsScreeningNotDiagnosis() throws Exception {
        BufferedImage image = new BufferedImage(20, 20, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                image.setRGB(x, y, 0xdddd22);
            }
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        MockMultipartFile upload = new MockMultipartFile(
                "image", "leaf.png", "image/png", bytes.toByteArray());

        var response = service.screen(upload);

        assertEquals("Yellow discoloration observed", response.symptom());
        assertTrue(response.disclaimer().contains("not an AI disease diagnosis"));
    }

    @Test
    void rejectsUnsupportedImageType() {
        MockMultipartFile upload = new MockMultipartFile(
                "image", "leaf.gif", "image/gif", new byte[]{1, 2, 3});

        assertThrows(IllegalArgumentException.class, () -> service.screen(upload));
    }
}
