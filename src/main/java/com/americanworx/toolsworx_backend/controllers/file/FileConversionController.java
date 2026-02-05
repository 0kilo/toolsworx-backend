package com.americanworx.toolsworx_backend.controllers.file;

import com.americanworx.toolsworx_backend.domain.conversion.ConversionCategory;
import com.americanworx.toolsworx_backend.services.fileconversion.DocumentFormat;
import com.americanworx.toolsworx_backend.services.fileconversion.FileConversionService;
import com.americanworx.toolsworx_backend.services.ratelimiter.RateLimiterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Provides a single endpoint for converting files between supported document formats.
 */
@CrossOrigin(origins = "https://toolsworx.com,https://www.toolsworx.com,http://localhost:3000", maxAge = 3600)

@RestController
@RequestMapping("/file")
public class FileConversionController {
    private static final Logger logger = LoggerFactory.getLogger(FileConversionController.class);
    @Autowired
    private FileConversionService fileConversionService;
    @Autowired
    private RateLimiterService rateLimiterService;



    @PostMapping(value = "/convert", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileSystemResource> convert(
            @RequestParam("file") MultipartFile file,
            @RequestParam("sourceType") String sourceType,
            @RequestParam("targetType") String targetType,
            @RequestHeader(value = "x-api-key", required = false) String apiKey
    ) throws IOException {
        logger.info("Received file conversion request: source={} target={} client={} apiKey={}",
                sourceType, targetType, resolveClientKey(), apiKey == null ? "none" : "provided");
        DocumentFormat sourceFormat = documentFormatOrBadRequest(sourceType, "sourceType");
        DocumentFormat targetFormat = documentFormatOrBadRequest(targetType, "targetType");

        enforceRateLimit(apiKey);
        Path uploaded = Files.createTempFile("upload-", "." + sourceFormat.getExtension());
        Files.copy(file.getInputStream(), uploaded, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        String baseName = StringUtils.stripFilenameExtension(file.getOriginalFilename());
        if (!StringUtils.hasText(baseName)) {
            baseName = "converted";
        }
        Path converted = Files.createTempFile(baseName + "-", "." + targetFormat.getExtension());

        try {
            Path result = fileConversionService.convert(sourceFormat, targetFormat, uploaded, converted);
            FileSystemResource resource = new FileSystemResource(result);

            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + result.getFileName() + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(Files.size(result))
                    .body(resource);
        } catch (IOException ex) {
            logger.error("File conversion failed", ex);
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Conversion failed: " + ex.getMessage(),
                    ex);
        } finally {
            Files.deleteIfExists(uploaded);
        }
    }

    @PostMapping(value = "/encoder", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> encode(
            @RequestParam("file") MultipartFile file,
            @RequestHeader(value = "x-api-key", required = false) String apiKey
    ) throws IOException {
        logger.info("Received encoder request: client={} apiKey={}", resolveClientKey(), apiKey == null ? "none" : "provided");
        enforceRateLimit(apiKey);
        String originalName = StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : "encoded-file";
        String extension = StringUtils.getFilenameExtension(originalName);
        Path uploaded = Files.createTempFile("encoder-upload-", extension != null ? "." + extension : "");
        Files.copy(file.getInputStream(), uploaded, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        try {
            String payload = fileConversionService.encodeFileToBase64(uploaded);
            Map<String, Object> response = new HashMap<>();
            response.put("fileName", originalName);
            response.put("payload", payload);
            response.put("size", Files.size(uploaded));
            return ResponseEntity.ok(response);
        } catch (IOException ex) {
            logger.error("Encoder request failed", ex);
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Encoding failed: " + ex.getMessage(),
                    ex);
        } finally {
            Files.deleteIfExists(uploaded);
        }
    }

    private DocumentFormat documentFormatOrBadRequest(String type, String paramName) {
        return DocumentFormat.fromExtension(trimLower(type))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unsupported " + paramName + ": " + type));
    }

    private String trimLower(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    private void enforceRateLimit(String apiKey) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!rateLimiterService.tryAcquire(resolveClientKey(), ConversionCategory.DOCUMENT, authentication, apiKey)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "rate limit exceeded");
        }
    }

    private String resolveClientKey() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String address = attributes != null ? attributes.getRequest().getRemoteAddr() : null;
        return StringUtils.hasText(address) ? address : "anonymous";
    }
}
