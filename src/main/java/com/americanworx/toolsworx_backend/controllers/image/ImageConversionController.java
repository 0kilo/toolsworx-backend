package com.americanworx.toolsworx_backend.controllers.image;

import com.americanworx.toolsworx_backend.domain.conversion.ConversionCategory;
import com.americanworx.toolsworx_backend.services.imageconversion.ImageConversionService;
import com.americanworx.toolsworx_backend.services.imageconversion.ImageFormat;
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
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@CrossOrigin(origins = "https://toolsworx.com,https://www.toolsworx.com,http://localhost:3000", maxAge = 3600)

@RestController
@RequestMapping("/image")
public class ImageConversionController {
    private static final Logger logger = LoggerFactory.getLogger(ImageConversionController.class);
    @Autowired
    private ImageConversionService imageConversionService;
    @Autowired
    private RateLimiterService rateLimiterService;

    @PostMapping(value = "/convert", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Path> convert(@RequestParam("file") MultipartFile file,
                                        @RequestParam("sourceType") String sourceType,
                                        @RequestParam("targetType") String targetType,
                                        @RequestHeader(value = "x-api-key", required = false) String apiKey) throws IOException {
        logger.info("Image conversion request {} -> {}", sourceType, targetType);
        enforceRateLimit(apiKey);
        ImageFormat sourceFormat = imageFormatOrBadRequest(sourceType, "sourceType");
        ImageFormat targetFormat = imageFormatOrBadRequest(targetType, "targetType");
        Path source = Files.createTempFile("image-upload-", "." + sourceFormat.getExtension());
        Files.copy(file.getInputStream(), source, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        try {
            Path output = Files.createTempFile("image-output-", "." + targetFormat.getExtension());
            Path converted = imageConversionService.convert(sourceFormat, targetFormat, source, output);
            logger.info("Image conversion succeeded for {}", resolveClientKey());
            return ResponseEntity.ok(converted);
        } catch (IOException ex) {
            logger.error("Image conversion failed", ex);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "image conversion failed", ex);
        }
    }

    private void enforceRateLimit(String apiKey) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!rateLimiterService.tryAcquire(resolveClientKey(), ConversionCategory.IMAGE, authentication, apiKey)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "rate limit exceeded");
        }
    }

    private ImageFormat imageFormatOrBadRequest(String type, String paramName) {
        return ImageFormat.fromExtension(trimLower(type))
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
