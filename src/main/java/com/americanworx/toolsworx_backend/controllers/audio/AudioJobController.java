package com.americanworx.toolsworx_backend.controllers.audio;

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
public class AudioJobController {

    private final ConversionJobSupport jobSupport;

    public AudioJobController(ConversionJobSupport jobSupport) {
        this.jobSupport = jobSupport;
    }

    @GetMapping("/audio/status/{jobId}")
    public ApiStatusResponse audioStatus(@PathVariable String jobId) {
        return jobSupport.statusResponse(jobId, ConversionJobType.AUDIO, "/api/audio/download/" + jobId);
    }

    @GetMapping("/audio/download/{jobId}")
    public ResponseEntity<FileSystemResource> downloadAudio(@PathVariable String jobId) {
        return jobSupport.streamJobResult(jobId, ConversionJobType.AUDIO);
    }
}
