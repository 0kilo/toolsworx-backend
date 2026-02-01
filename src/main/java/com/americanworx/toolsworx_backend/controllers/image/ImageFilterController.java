package com.americanworx.toolsworx_backend.controllers.image;

import com.americanworx.toolsworx_backend.domain.conversion.ConversionCategory;
import com.americanworx.toolsworx_backend.services.imagefilter.ImageFilterService;
import com.americanworx.toolsworx_backend.services.ratelimiter.RateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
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
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
@CrossOrigin(origins = "https://toolsworx.com,https://www.toolsworx.com,http://localhost:3000", maxAge = 3600)

@RestController
@RequestMapping("/image")
public class ImageFilterController {
    private static final Logger logger = LoggerFactory.getLogger(ImageFilterController.class);
    @Autowired
    private ImageFilterService imageFilterService;
    @Autowired
    private RateLimiterService rateLimiterService;
    @Autowired
    private HttpServletRequest request;



    @PostMapping(value = "/filter", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Path> applySepia(@RequestParam("file") MultipartFile file,
                                            @RequestHeader(value = "x-api-key", required = false) String apiKey) throws IOException {
        logger.info("Applying image filter for client {}", resolveClientKey());
        enforceRateLimit(apiKey);
        Path source = Files.createTempFile("image-", ".tmp");
        Files.copy(file.getInputStream(), source, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        try {
            Path output = Files.createTempFile("image-sepia-", ".png");
            Path result = imageFilterService.applySepia(source, output);
            logger.info("Image filter applied for {}", resolveClientKey());
            return ResponseEntity.ok(result);
        } catch (IOException ex) {
            logger.error("Image filtering failed", ex);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "image filtering failed", ex);
        }
    }

    private void enforceRateLimit(String apiKey) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!rateLimiterService.tryAcquire(resolveClientKey(), ConversionCategory.IMAGE, authentication, apiKey)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "rate limit exceeded");
        }
    }

    private String resolveClientKey() {
        String address = request.getRemoteAddr();
        return StringUtils.hasText(address) ? address : "anonymous";
    }
}
