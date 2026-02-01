package com.americanworx.toolsworx_backend.services.audioconversion;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Audio formats handled by the service.
 */
public enum AudioFormat {
    MP3("mp3"),
    WAV("wav"),
    AAC("aac"),
    FLAC("flac"),
    OPUS("opus"),
    OGG("ogg"),
    M4A("m4a"),
    ALAC("alac"),
    AIFF("aiff");

    private static final Map<String, AudioFormat> BY_EXTENSION;

    static {
        BY_EXTENSION = Collections.unmodifiableMap(
                Arrays.stream(values())
                        .collect(Collectors.toUnmodifiableMap(
                                AudioFormat::getExtension,
                                format -> format
                        ))
        );
    }

    private final String extension;

    AudioFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    public static Optional<AudioFormat> fromExtension(String extension) {
        if (extension == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(BY_EXTENSION.get(extension.toLowerCase()));
    }
}
