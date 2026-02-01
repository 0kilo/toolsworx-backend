package com.americanworx.toolsworx_backend.controllers.image;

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
@RequestMapping("/api/image")
public class FilterJobController {

    private final ConversionJobSupport jobSupport;

    public FilterJobController(ConversionJobSupport jobSupport) {
        this.jobSupport = jobSupport;
    }

    @GetMapping("/filter/status/{jobId}")
    public ApiStatusResponse filterStatus(@PathVariable String jobId) {
        return jobSupport.statusResponse(jobId, ConversionJobType.FILTER, "/api/filter/download/" + jobId);
    }

    @GetMapping("/filter/download/{jobId}")
    public ResponseEntity<FileSystemResource> downloadFilter(@PathVariable String jobId) {
        return jobSupport.streamJobResult(jobId, ConversionJobType.FILTER);
    }
}
