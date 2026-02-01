package com.americanworx.toolsworx_backend.services.mcp;

import com.americanworx.toolsworx_backend.domain.mcp.ConversionRequest;
import com.americanworx.toolsworx_backend.domain.mcp.ConversionResult;
import com.americanworx.toolsworx_backend.services.audioconversion.AudioConversionService;
import com.americanworx.toolsworx_backend.services.audioconversion.AudioFormat;
import com.americanworx.toolsworx_backend.services.fileconversion.DocumentFormat;
import com.americanworx.toolsworx_backend.services.fileconversion.FileConversionService;
import com.americanworx.toolsworx_backend.services.imageconversion.ImageConversionService;
import com.americanworx.toolsworx_backend.services.imageconversion.ImageFormat;
import com.americanworx.toolsworx_backend.services.videoconversion.VideoConversionService;
import com.americanworx.toolsworx_backend.services.videoconversion.VideoFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

/**
 * Helper bean that backs the MCP tool callbacks. It writes the incoming Base64 blob to a temp file,
 * delegates to the appropriate conversion service, and then returns the converted bytes as Base64 again.
 */
@Service
public class McpConversionService {

    private final FileConversionService fileConversionService;
    private final AudioConversionService audioConversionService;
    private final VideoConversionService videoConversionService;
    private final ImageConversionService imageConversionService;

    public McpConversionService(FileConversionService fileConversionService,
                                AudioConversionService audioConversionService,
                                VideoConversionService videoConversionService,
                                ImageConversionService imageConversionService) {
        this.fileConversionService = fileConversionService;
        this.audioConversionService = audioConversionService;
        this.videoConversionService = videoConversionService;
        this.imageConversionService = imageConversionService;
    }

    @PreAuthorize("isAuthenticated()")
    public ConversionResult convertDocument(ConversionRequest request) {
        DocumentFormat sourceFormat = DocumentFormat.fromExtension(toSanitizedExtension(request.sourceType()))
                .orElseThrow(() -> new IllegalArgumentException("unsupported document source: " + request.sourceType()));
        DocumentFormat targetFormat = DocumentFormat.fromExtension(toSanitizedExtension(request.targetType()))
                .orElseThrow(() -> new IllegalArgumentException("unsupported document target: " + request.targetType()));
        try {
            return convertPayload(request,
                    "." + sourceFormat.getExtension(),
                    "." + targetFormat.getExtension(),
                    (source, target) -> fileConversionService.convert(sourceFormat, targetFormat, source, target),
                    "converted." + targetFormat.getExtension());
        } catch (IOException ex) {
            throw new IllegalStateException("document conversion failed", ex);
        }
    }

    @PreAuthorize("isAuthenticated()")
    public ConversionResult convertAudio(ConversionRequest request) {
        AudioFormat sourceFormat = AudioFormat.fromExtension(toSanitizedExtension(request.sourceType()))
                .orElseThrow(() -> new IllegalArgumentException("unsupported audio source: " + request.sourceType()));
        AudioFormat targetFormat = AudioFormat.fromExtension(toSanitizedExtension(request.targetType()))
                .orElseThrow(() -> new IllegalArgumentException("unsupported audio target: " + request.targetType()));
        try {
            return convertPayload(request,
                    "." + sourceFormat.getExtension(),
                    "." + targetFormat.getExtension(),
                    (source, target) -> audioConversionService.convert(sourceFormat, targetFormat, source, target),
                    "converted." + targetFormat.getExtension());
        } catch (IOException ex) {
            throw new IllegalStateException("audio conversion failed", ex);
        }
    }

    @PreAuthorize("isAuthenticated()")
    public ConversionResult convertVideo(ConversionRequest request) {
        VideoFormat sourceFormat = VideoFormat.fromExtension(toSanitizedExtension(request.sourceType()))
                .orElseThrow(() -> new IllegalArgumentException("unsupported video source: " + request.sourceType()));
        VideoFormat targetFormat = VideoFormat.fromExtension(toSanitizedExtension(request.targetType()))
                .orElseThrow(() -> new IllegalArgumentException("unsupported video target: " + request.targetType()));
        try {
            return convertPayload(request,
                    "." + sourceFormat.getExtension(),
                    "." + targetFormat.getExtension(),
                    (source, target) -> videoConversionService.convert(sourceFormat, targetFormat, source, target),
                    "converted." + targetFormat.getExtension());
        } catch (IOException ex) {
            throw new IllegalStateException("video conversion failed", ex);
        }
    }

    @PreAuthorize("isAuthenticated()")
    public ConversionResult convertImage(ConversionRequest request) {
        ImageFormat sourceFormat = ImageFormat.fromExtension(toSanitizedExtension(request.sourceType()))
                .orElseThrow(() -> new IllegalArgumentException("unsupported image source: " + request.sourceType()));
        ImageFormat targetFormat = ImageFormat.fromExtension(toSanitizedExtension(request.targetType()))
                .orElseThrow(() -> new IllegalArgumentException("unsupported image target: " + request.targetType()));
        try {
            return convertPayload(request,
                    "." + sourceFormat.getExtension(),
                    "." + targetFormat.getExtension(),
                    (source, target) -> imageConversionService.convert(sourceFormat, targetFormat, source, target),
                    "converted." + targetFormat.getExtension());
        } catch (IOException ex) {
            throw new IllegalStateException("image conversion failed", ex);
        }
    }

    private ConversionResult convertPayload(ConversionRequest request,
                                            String sourceExtension,
                                            String targetExtension,
                                            ThrowingBiFunction<Path, Path, Path> converter,
                                            String defaultFileName) throws IOException {
        byte[] payload = decode(request.payload());
        Path source = Files.createTempFile("mcp-input-", sourceExtension);
        Path target = Files.createTempFile("mcp-output-", targetExtension);
        try {
            Files.write(source, payload);
            Path produced = converter.apply(source, target);
            byte[] converted = Files.readAllBytes(produced);
            String fileName = StringUtils.hasText(request.fileName()) ? request.fileName() : defaultFileName;
            return new ConversionResult(fileName, Base64.getEncoder().encodeToString(converted));
        } finally {
            deleteIfExists(source);
            deleteIfExists(target);
        }
    }

    private byte[] decode(String payload) {
        if (!StringUtils.hasText(payload)) {
            throw new IllegalArgumentException("payload must be a Base64 encoded string");
        }
        return Base64.getDecoder().decode(payload);
    }

    private String toSanitizedExtension(String value) {
        String trimmed = value == null ? "" : value.trim().toLowerCase();
        return trimmed.startsWith(".") ? trimmed.substring(1) : trimmed;
    }

    private void deleteIfExists(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
        }
    }

    @FunctionalInterface
    private interface ThrowingBiFunction<T, U, R> {
        R apply(T t, U u) throws IOException;
    }
}
