package com.americanworx.toolsworx_backend.controllers;

import com.americanworx.toolsworx_backend.domain.api.ApiJobResponse;
import com.americanworx.toolsworx_backend.domain.api.ApiStatusResponse;
import com.americanworx.toolsworx_backend.domain.conversion.ConversionJob;
import com.americanworx.toolsworx_backend.domain.conversion.ConversionJobStatus;
import com.americanworx.toolsworx_backend.domain.conversion.ConversionJobType;
import com.americanworx.toolsworx_backend.services.jobs.ConversionJobService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class ConversionJobSupport {

    private final ConversionJobService jobService;

    public ConversionJobSupport(ConversionJobService jobService) {
        this.jobService = jobService;
    }

    public ApiJobResponse buildJobResponse(ConversionJob job, String message, String downloadUrl) {
        return new ApiJobResponse(true, job.getId(), job.getStatus().name().toLowerCase(), message, downloadUrl);
    }

    public ApiStatusResponse statusResponse(String jobId, ConversionJobType expectedType, String downloadUrl) {
        ConversionJob job = loadJob(jobId, expectedType);
        String download = job.getStatus() == ConversionJobStatus.COMPLETED ? downloadUrl : null;
        return new ApiStatusResponse(true,
                job.getId(),
                job.getStatus().name().toLowerCase(),
                job.getProgress() == null ? 0 : job.getProgress(),
                job.getErrorMessage(),
                download);
    }

    public ResponseEntity<FileSystemResource> streamJobResult(String jobId, ConversionJobType expectedType) {
        ConversionJob job = loadJob(jobId, expectedType);
        if (job.getStatus() != ConversionJobStatus.COMPLETED || !StringUtils.hasText(job.getOutputPath())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job is not ready for download");
        }
        Path path = Path.of(job.getOutputPath());
        if (!Files.exists(path)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Result not found");
        }
        FileSystemResource resource = new FileSystemResource(path);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(ContentDisposition.attachment().filename(path.getFileName().toString()).build());
        try {
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(resource.contentLength())
                    .body(resource);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to stream result", ex);
        }
    }

    private ConversionJob loadJob(String jobId, ConversionJobType expectedType) {
        ConversionJob job = jobService.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        if (job.getType() != expectedType) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job type mismatch");
        }
        return job;
    }
}
