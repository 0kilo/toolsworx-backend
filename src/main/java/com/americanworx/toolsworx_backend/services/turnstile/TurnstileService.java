package com.americanworx.toolsworx_backend.services.turnstile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class TurnstileService {

    private static final Logger logger = LoggerFactory.getLogger(TurnstileService.class);
    private static final String VERIFY_URL = "https://challenges.cloudflare.com/turnstile/v0/siteverify";

    private final RestTemplate restTemplate;
    private final String secret;

    public TurnstileService(RestTemplate restTemplate,
                            @Value("${toolsworx.turnstile.secret:}") String secret) {
        this.restTemplate = restTemplate;
        this.secret = secret;
    }

    public void verify(String token, String remoteIp) {
        if (!StringUtils.hasText(secret)) {
            return;
        }
        if (!StringUtils.hasText(token)) {
            throw new TurnstileVerificationException("Missing Turnstile token");
        }
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("secret", secret);
        body.add("response", token);
        if (StringUtils.hasText(remoteIp)) {
            body.add("remoteip", remoteIp);
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        try {
            ResponseEntity<TurnstileVerificationResponse> response = restTemplate.postForEntity(
                    VERIFY_URL,
                    new HttpEntity<>(body, headers),
                    TurnstileVerificationResponse.class
            );
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null || !response.getBody().isSuccess()) {
                List<String> codes = response.getBody() != null ? response.getBody().getErrorCodes() : null;
                throw new TurnstileVerificationException("Turnstile rejected the request", codes);
            }
        } catch (TurnstileVerificationException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.warn("Unable to verify Turnstile token: {}", ex.getMessage());
            throw new TurnstileVerificationException("Turnstile verification failed", ex);
        }
    }

    private static final class TurnstileVerificationResponse {
        private boolean success;

        @com.fasterxml.jackson.annotation.JsonProperty("error-codes")
        private List<String> errorCodes;

        public boolean isSuccess() {
            return success;
        }

        public List<String> getErrorCodes() {
            return errorCodes;
        }
    }
}
