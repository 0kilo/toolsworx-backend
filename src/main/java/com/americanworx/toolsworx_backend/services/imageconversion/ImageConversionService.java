package com.americanworx.toolsworx_backend.services.imageconversion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Image conversion helpers that map one image container to another.
 */
@Service
public class ImageConversionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ImageConversionService.class);

    public Path convert(ImageFormat sourceFormat, ImageFormat targetFormat, Path source, Path target) {
        Objects.requireNonNull(sourceFormat, "source format is required");
        Objects.requireNonNull(targetFormat, "target format is required");
        LOGGER.info("Converting image {} -> {} (target {})", sourceFormat, targetFormat, target);
        return runConversion(source, target, targetFormat.getExtension());
    }

    private Path runConversion(Path source, Path target, String format) {
        Objects.requireNonNull(format, "target format is required");
        Objects.requireNonNull(source, "source is required");
        Objects.requireNonNull(target, "target is required");
        LOGGER.debug("Running image conversion stub format={} source={} target={}", format, source, target);
        // Stub: re-encode the Mat via OpenCV for the desired format.
        return target;
    }
}
