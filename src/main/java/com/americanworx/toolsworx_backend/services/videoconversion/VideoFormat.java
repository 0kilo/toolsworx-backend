package com.americanworx.toolsworx_backend.services.videoconversion;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Known video formats for transcoding flows.
 */
public enum VideoFormat {
    MP4("mp4"),
    MOV("mov"),
    WEBM("webm"),
    MKV("mkv"),
    AVI("avi"),
    FLV("flv"),
    WMV("wmv"),
    MPEG("mpeg"),
    OGV("ogv");

    private static final Map<String, VideoFormat> BY_EXTENSION;

    static {
        BY_EXTENSION = Collections.unmodifiableMap(
                Arrays.stream(values())
                        .collect(Collectors.toUnmodifiableMap(
                                VideoFormat::getExtension,
                                format -> format
                        ))
        );
    }

    private final String extension;

    VideoFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    public static Optional<VideoFormat> fromExtension(String extension) {
        if (extension == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(BY_EXTENSION.get(extension.toLowerCase()));
    }
}
