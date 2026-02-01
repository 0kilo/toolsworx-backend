package com.americanworx.toolsworx_backend.services.imagefilter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Image filtering utilities that describe popular OpenCV-powered operations.
 */
@Service
public class ImageFilterService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ImageFilterService.class);

    public Path applyGrayscale(Path image, Path target) {
        return runFilter(image, target, "grayscale");
    }

    public Path applySepia(Path image, Path target) {
        return runFilter(image, target, "sepia");
    }

    public Path applyInvert(Path image, Path target) {
        return runFilter(image, target, "invert");
    }

    public Path applyBlur(Path image, Path target) {
        return runFilter(image, target, "blur");
    }

    public Path applySharpen(Path image, Path target) {
        return runFilter(image, target, "sharpen");
    }

    public Path applyEdgeDetection(Path image, Path target) {
        return runFilter(image, target, "edge-detect");
    }

    public Path applyContrastStretch(Path image, Path target) {
        return runFilter(image, target, "contrast");
    }

    public Path applyColorBoost(Path image, Path target) {
        return runFilter(image, target, "color-boost");
    }

    public Path applyPosterize(Path image, Path target) {
        return runFilter(image, target, "posterize");
    }

    public Path applyVignette(Path image, Path target) {
        return runFilter(image, target, "vignette");
    }

    public Path applyFilter(String filterName, Path image, Path target) {
        String normalized = filterName == null ? "" : filterName.trim().toLowerCase();
        return switch (normalized) {
            case "grayscale" -> applyGrayscale(image, target);
            case "sepia" -> applySepia(image, target);
            case "invert" -> applyInvert(image, target);
            case "blur" -> applyBlur(image, target);
            case "sharpen" -> applySharpen(image, target);
            case "edge-detect", "edgedetect" -> applyEdgeDetection(image, target);
            case "contrast" -> applyContrastStretch(image, target);
            case "color-boost", "colorboost" -> applyColorBoost(image, target);
            case "posterize" -> applyPosterize(image, target);
            case "vignette" -> applyVignette(image, target);
            default -> throw new IllegalArgumentException("Unsupported filter: " + filterName);
        };
    }

    private Path runFilter(Path image, Path target, String filterName) {
        Objects.requireNonNull(image, "source image is required");
        Objects.requireNonNull(target, "target path is required");
        LOGGER.debug("Applying filter {} to {}", filterName, image);
        // Stub: apply filterName via OpenCV Mat operations (cvtColor, blur, detailEnhance, etc.).
        return target;
    }
}
