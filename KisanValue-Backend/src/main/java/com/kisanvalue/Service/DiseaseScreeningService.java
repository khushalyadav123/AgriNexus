package com.kisanvalue.Service;

import com.kisanvalue.dto.DiseaseScreeningResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

@Service
public class DiseaseScreeningService {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final long MAX_PIXELS = 4_000_000L;

    public DiseaseScreeningResponse screen(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Please upload a JPG or PNG leaf image");
        }
        if (image.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("Image must be no larger than 5 MB");
        }
        String contentType = image.getContentType();
        if (contentType == null || !(contentType.equalsIgnoreCase("image/jpeg")
                || contentType.equalsIgnoreCase("image/png"))) {
            throw new IllegalArgumentException("Only JPG and PNG images are supported");
        }

        try (ImageInputStream input = ImageIO.createImageInputStream(image.getInputStream())) {
            if (input == null) {
                throw new IllegalArgumentException("The uploaded file is not a readable image");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("The uploaded file is not a readable JPG or PNG image");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if ((long) width * height > MAX_PIXELS) {
                    throw new IllegalArgumentException("Image dimensions are too large for screening");
                }
                var bufferedImage = reader.read(0);
                if (bufferedImage == null) {
                    throw new IllegalArgumentException("The uploaded image could not be decoded");
                }

                long coloredPixels = 0;
                long yellowPixels = 0;
                long brownPixels = 0;
                for (int y = 0; y < height; y += 2) {
                    for (int x = 0; x < width; x += 2) {
                        int rgb = bufferedImage.getRGB(x, y);
                        int red = (rgb >> 16) & 0xff;
                        int green = (rgb >> 8) & 0xff;
                        int blue = rgb & 0xff;
                        if (Math.max(red, Math.max(green, blue)) < 35
                                || Math.min(red, Math.min(green, blue)) > 245) {
                            continue;
                        }
                        coloredPixels++;
                        if (red > 120 && green > 90 && red >= green * 0.85 && green > blue * 1.12) {
                            yellowPixels++;
                        }
                        if (red > 70 && red > green * 1.18 && green > blue * 1.02 && red < 210) {
                            brownPixels++;
                        }
                    }
                }
                if (coloredPixels == 0) {
                    return inconclusive();
                }

                double yellowRatio = (double) yellowPixels / coloredPixels;
                double brownRatio = (double) brownPixels / coloredPixels;
                if (brownRatio >= 0.10) {
                    return new DiseaseScreeningResponse(
                            "Brown discoloration observed",
                            "Some image pixels have brown color characteristics; this can also be caused by lighting, soil, or image background.",
                            List.of("Take a clear close-up of both sides of an affected leaf.",
                                    "Remove severely affected leaves only if advised locally.",
                                    "Ask a KVK or agriculture officer to confirm the cause before applying treatment."),
                            disclaimer());
                }
                if (yellowRatio >= 0.18) {
                    return new DiseaseScreeningResponse(
                            "Yellow discoloration observed",
                            "Some image pixels have yellow color characteristics; this screening cannot tell nutrient stress from disease or normal leaf aging.",
                            List.of("Check whether yellowing affects old or new leaves and whether the soil is waterlogged.",
                                    "Compare several plants and take clear close-up photos.",
                                    "Get local expert confirmation before applying fertilizer or pesticide."),
                            disclaimer());
                }
                return new DiseaseScreeningResponse(
                        "No strong color symptom detected",
                        "This basic image-color screening did not find a strong yellow or brown signal. It cannot rule out crop disease.",
                        List.of("Retake a clear close-up in daylight if symptoms are visible.",
                                "Monitor nearby plants for changes.",
                                "Contact a KVK or agriculture officer if the crop is deteriorating."),
                        disclaimer());
            } finally {
                reader.dispose();
            }
        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The uploaded image could not be read",
                    ex);
        }
    }

    private DiseaseScreeningResponse inconclusive() {
        return new DiseaseScreeningResponse(
                "Screening inconclusive",
                "The image did not contain enough visible color information for this basic screening.",
                List.of("Upload a clear close-up of a leaf in daylight.",
                        "Contact a KVK or agriculture officer if you need a confirmed diagnosis."),
                disclaimer());
    }

    private String disclaimer() {
        return "Basic color screening only; not an AI disease diagnosis. Image analysis can be affected by lighting and background. Confirm with a qualified local agriculture expert.";
    }
}
