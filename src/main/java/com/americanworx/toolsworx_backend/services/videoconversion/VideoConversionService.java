package com.americanworx.toolsworx_backend.services.videoconversion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Video conversion helpers that can be wired to JavaCV/FFmpeg to transcode between containers and codecs.
 */
@Service
public class VideoConversionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(VideoConversionService.class);

    public Path convert(VideoFormat sourceFormat, VideoFormat targetFormat, Path source, Path target) {
        Objects.requireNonNull(sourceFormat, "source format is required");
        Objects.requireNonNull(targetFormat, "target format is required");
        LOGGER.info("Transcoding video {} -> {} (target {})", sourceFormat, targetFormat, target);
        return runTranscode(source, target, targetFormat.getExtension());
    }

    public Path transcodeToMp4(Path source, Path target) {
        return runTranscode(source, target, "mp4");
    }

    public Path transcodeToMov(Path source, Path target) {
        return runTranscode(source, target, "mov");
    }

    public Path transcodeToWebm(Path source, Path target) {
        return runTranscode(source, target, "webm");
    }

    public Path transcodeToMkv(Path source, Path target) {
        return runTranscode(source, target, "mkv");
    }

    public Path transcodeToAvi(Path source, Path target) {
        return runTranscode(source, target, "avi");
    }

    private Path runTranscode(Path source, Path target, String format) {
        Objects.requireNonNull(format, "target format is required");
        Objects.requireNonNull(source, "source is required");
        Objects.requireNonNull(target, "target is required");
        LOGGER.debug("Running video transcode format={} source={} target={}", format, source, target);
        // Stub: configure FFmpegFrameGrabber/Recorder with explicit format, video codec, pixel format.
        return target;
    }
}
