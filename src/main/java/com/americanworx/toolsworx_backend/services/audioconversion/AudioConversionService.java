package com.americanworx.toolsworx_backend.services.audioconversion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Audio conversions handled via JavaCV (FFmpeg). Each method triggers a grab/process/record loop
 * against the given source and target files.
 */
@Service
public class AudioConversionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AudioConversionService.class);

    public Path convert(AudioFormat sourceFormat, AudioFormat targetFormat, Path source, Path target) {
        Objects.requireNonNull(sourceFormat, "source format is required");
        Objects.requireNonNull(targetFormat, "target format is required");
        LOGGER.info("Converting audio {} -> {} to {}", sourceFormat, targetFormat, target);
        return runConversion(source, target, targetFormat.getExtension());
    }

    public Path convertToMp3(Path source, Path target) {
        return runConversion(source, target, "mp3");
    }

    public Path convertToWav(Path source, Path target) {
        return runConversion(source, target, "wav");
    }

    public Path convertToAac(Path source, Path target) {
        return runConversion(source, target, "aac");
    }

    public Path convertToFlac(Path source, Path target) {
        return runConversion(source, target, "flac");
    }

    public Path convertToOpus(Path source, Path target) {
        return runConversion(source, target, "opus");
    }

    private Path runConversion(Path source, Path target, String format) {
        Objects.requireNonNull(format, "target format is required");
        Objects.requireNonNull(source, "source is required");
        Objects.requireNonNull(target, "target is required");
        LOGGER.debug("Running audio conversion entry point format={} source={} target={}", format, source, target);
        // Stub: feed source into FFmpegFrameGrabber/FFmpegFrameRecorder with the selected format.
        return target;
    }
}
