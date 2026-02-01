package com.americanworx.toolsworx_backend.controllers.video;

import com.americanworx.toolsworx_backend.controllers.ConversionJobSupport;
import com.americanworx.toolsworx_backend.domain.api.ApiStatusResponse;
import com.americanworx.toolsworx_backend.domain.conversion.ConversionJobType;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class VideoJobController {

    private final ConversionJobSupport jobSupport;

    public VideoJobController(ConversionJobSupport jobSupport) {
        this.jobSupport = jobSupport;
    }

    @GetMapping("/video/status/{jobId}")
    public ApiStatusResponse mediaStatus(@PathVariable String jobId) {
        return jobSupport.statusResponse(jobId, ConversionJobType.MEDIA, "/api/media/download/" + jobId);
    }

    @GetMapping("/video/download/{jobId}")
    public ResponseEntity<FileSystemResource> downloadMedia(@PathVariable String jobId) {
        return jobSupport.streamJobResult(jobId, ConversionJobType.MEDIA);
    }
}
