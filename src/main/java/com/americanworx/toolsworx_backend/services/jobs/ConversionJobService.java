package com.americanworx.toolsworx_backend.services.jobs;

import com.americanworx.toolsworx_backend.domain.conversion.ConversionJob;
import com.americanworx.toolsworx_backend.domain.conversion.ConversionJobStatus;
import com.americanworx.toolsworx_backend.domain.conversion.ConversionJobType;
import com.americanworx.toolsworx_backend.repository.conversion.ConversionJobRepository;
import com.americanworx.toolsworx_backend.services.firebase.FirebaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class ConversionJobService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConversionJobService.class);

    private final ConversionJobRepository repository;
    private final FirebaseService firebaseService;

    public ConversionJobService(ConversionJobRepository repository,
                                FirebaseService firebaseService) {
        this.repository = repository;
        this.firebaseService = firebaseService;
    }

    @Transactional
    public ConversionJob createJob(ConversionJobType type,
                                   String originalFileName,
                                   String sourceType,
                                   String targetType) {
        ConversionJob job = new ConversionJob();
        job.setId(UUID.randomUUID().toString());
        job.setType(type);
        job.setOriginalFileName(originalFileName);
        job.setSourceType(sourceType);
        job.setTargetType(targetType);
        job.setStatus(ConversionJobStatus.QUEUED);
        job.setProgress(0);
        job.setCreatedAt(Instant.now());
        job.setUpdatedAt(job.getCreatedAt());
        ConversionJob saved = saveAndSync(job);
        LOGGER.info("Created conversion job {} type {}", saved.getId(), type);
        return saved;
    }

    @Transactional
    public ConversionJob markRunning(ConversionJob job) {
        job.setStatus(ConversionJobStatus.RUNNING);
        job.setProgress(10);
        job.setUpdatedAt(Instant.now());
        ConversionJob saved = saveAndSync(job);
        LOGGER.debug("Job {} marked running", saved.getId());
        return saved;
    }

    @Transactional
    public ConversionJob complete(ConversionJob job, Path output) {
        job.setStatus(ConversionJobStatus.COMPLETED);
        job.setProgress(100);
        job.setOutputPath(output.toAbsolutePath().toString());
        job.setUpdatedAt(Instant.now());
        ConversionJob saved = saveAndSync(job);
        LOGGER.info("Job {} completed with output {}", saved.getId(), output);
        return saved;
    }

    @Transactional
    public ConversionJob fail(ConversionJob job, String reason) {
        job.setStatus(ConversionJobStatus.FAILED);
        job.setErrorMessage(reason);
        job.setUpdatedAt(Instant.now());
        ConversionJob saved = saveAndSync(job);
        LOGGER.warn("Job {} failed: {}", saved.getId(), reason);
        return saved;
    }

    public Optional<ConversionJob> findById(String jobId) {
        return repository.findById(jobId);
    }

    private ConversionJob saveAndSync(ConversionJob job) {
        ConversionJob saved = repository.save(job);
        firebaseService.logJob(saved);
        return saved;
    }
}
