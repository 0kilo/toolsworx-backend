package com.americanworx.toolsworx_backend.controllers.file;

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
public class FileJobController {

    private final ConversionJobSupport jobSupport;

    public FileJobController(ConversionJobSupport jobSupport) {
        this.jobSupport = jobSupport;
    }

    @GetMapping({ "/file/status/{jobId}"})
    public ApiStatusResponse documentStatus(@PathVariable String jobId) {
        return jobSupport.statusResponse(jobId, ConversionJobType.FILE, "/api/download/" + jobId);
    }

    @GetMapping({"/file/download/{jobId}"})
    public ResponseEntity<FileSystemResource> downloadDocument(@PathVariable String jobId) {
        return jobSupport.streamJobResult(jobId, ConversionJobType.FILE);
    }
}
