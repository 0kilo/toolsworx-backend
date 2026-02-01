package com.americanworx.toolsworx_backend.domain;

import com.americanworx.toolsworx_backend.domain.conversion.ConversionJob;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public record ConversionJobPayload(
        @NonNull String jobId,
        @Nullable String type,
        @Nullable String status,
        @Nullable String sourceType,
        @Nullable String targetType,
        @Nullable String originalFileName,
        @Nullable String outputPath,
        @Nullable String errorMessage,
        @Nullable Integer progress,
        @Nullable String createdAt,
        @Nullable String updatedAt
) {

    public static ConversionJobPayload from(ConversionJob job) {
        Objects.requireNonNull(job.getId(), "conversion job id is required");
        return new ConversionJobPayload(
                job.getId(),
                job.getType() == null ? null : job.getType().name(),
                job.getStatus() == null ? null : job.getStatus().name(),
                job.getSourceType(),
                job.getTargetType(),
                job.getOriginalFileName(),
                job.getOutputPath(),
                job.getErrorMessage(),
                job.getProgress(),
                formatInstant(job.getCreatedAt()),
                formatInstant(job.getUpdatedAt())
        );
    }

    public @NonNull Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("jobId", jobId);
        map.put("type", type);
        map.put("status", status);
        map.put("sourceType", sourceType);
        map.put("targetType", targetType);
        map.put("originalFileName", originalFileName);
        map.put("outputPath", outputPath);
        map.put("errorMessage", errorMessage);
        map.put("progress", progress);
        map.put("createdAt", createdAt);
        map.put("updatedAt", updatedAt);
        return map;
    }

    private static @Nullable String formatInstant(Instant instant) {
        return instant == null ? null : instant.toString();
    }
}
