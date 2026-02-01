package com.americanworx.toolsworx_backend.controllers.audio;

import com.americanworx.toolsworx_backend.domain.conversion.ConversionCategory;
import com.americanworx.toolsworx_backend.services.audioconversion.AudioConversionService;
import com.americanworx.toolsworx_backend.services.audioconversion.AudioFormat;
import com.americanworx.toolsworx_backend.services.ratelimiter.RateLimiterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@CrossOrigin(origins = "https://toolsworx.com,https://www.toolsworx.com,http://localhost:3000", maxAge = 3600)
@RestController
@RequestMapping("/audio")
public class AudioConversionController {
    private static final Logger logger = LoggerFactory.getLogger(AudioConversionController.class);

    @Autowired
    private  AudioConversionService audioConversionService;
    @Autowired
    private  RateLimiterService rateLimiterService;




    @PostMapping(value = "/convert", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Path> convert(@RequestParam("file") MultipartFile file,
                                        @RequestParam("sourceType") String sourceType,
                                        @RequestParam("targetType") String targetType,
                                        @RequestHeader(value = "x-api-key", required = false) String apiKey) throws IOException {
        logger.info("Audio convert request {} -> {} from {}", sourceType, targetType, resolveClientKey());
        enforceRateLimit(apiKey);
        AudioFormat sourceFormat = audioFormatOrBadRequest(sourceType, "sourceType");
        AudioFormat targetFormat = audioFormatOrBadRequest(targetType, "targetType");
        Path temp = Files.createTempFile("audio-upload-", "." + sourceFormat.getExtension());
        Files.copy(file.getInputStream(), temp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        try {
            Path output = Files.createTempFile("audio-output-", "." + targetFormat.getExtension());
            Path result = audioConversionService.convert(sourceFormat, targetFormat, temp, output);
            logger.info("Audio conversion succeeded for {}", resolveClientKey());
            return ResponseEntity.ok(result);
        } catch (IOException ex) {
            logger.error("Audio conversion failed", ex);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "audio conversion failed", ex);
        }
    }

    private void enforceRateLimit(String apiKey) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!rateLimiterService.tryAcquire(resolveClientKey(), ConversionCategory.AUDIO, authentication, apiKey)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "rate limit exceeded");
        }
    }

    private AudioFormat audioFormatOrBadRequest(String type, String paramName) {
        return AudioFormat.fromExtension(trimLower(type))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Unsupported " + paramName + ": " + type));
    }

    private String trimLower(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    private String resolveClientKey() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String address = attributes != null ? attributes.getRequest().getRemoteAddr() : null;
        return StringUtils.hasText(address) ? address : "anonymous";
    }
}
