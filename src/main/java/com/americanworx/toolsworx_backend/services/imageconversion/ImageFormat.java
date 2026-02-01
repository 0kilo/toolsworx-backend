package com.americanworx.toolsworx_backend.services.imageconversion;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Image formats that the filter pipeline can consume or produce.
 */
public enum ImageFormat {
    PNG("png"),
    JPEG("jpg"),
    JPG("jpg"),
    BMP("bmp"),
    GIF("gif"),
    TIFF("tiff"),
    WEBP("webp"),
    HEIC("heic"),
    SVG("svg");

    private static final Map<String, ImageFormat> BY_EXTENSION;

    static {
        BY_EXTENSION = Collections.unmodifiableMap(
                Arrays.stream(values())
                        .collect(Collectors.toUnmodifiableMap(
                                ImageFormat::getExtension,
                                format -> format,
                                (existing, replacement) -> existing
                        ))
        );
    }

    private final String extension;

    ImageFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    public static Optional<ImageFormat> fromExtension(String extension) {
        if (extension == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(BY_EXTENSION.get(extension.toLowerCase()));
    }
}
