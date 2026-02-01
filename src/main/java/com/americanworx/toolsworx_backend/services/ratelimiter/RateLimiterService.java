package com.americanworx.toolsworx_backend.services.ratelimiter;

import com.americanworx.toolsworx_backend.services.firebase.FirebaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class RateLimiterService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RateLimiterService.class);

    private final int maxRequests;
    private final Duration window;
    private final Map<String, Deque<Instant>> requestHistory = new ConcurrentHashMap<>();
    private final Set<String> allowedApiKeys;
    private final FirebaseService firebaseService;
    private final String publicApiKey;
    private final boolean allowUnlimited;

    public RateLimiterService(@Value("${toolsworx.rate-limit.max:1000}") int maxRequests,
                              @Value("${toolsworx.rate-limit.window-hours:24}") int windowHours,
                              @Value("${toolsworx.api-keys:}") String apiKeys,
                              FirebaseService firebaseService,
                              @Value("${toolsworx.public-api-key:}") String publicApiKey,
                              @Value("${toolsworx.rate-limit.allow-unlimited:true}") boolean allowUnlimited) {
        this.maxRequests = maxRequests;
        this.window = Duration.ofHours(windowHours);
        this.allowedApiKeys = parseKeys(apiKeys);
        this.firebaseService = firebaseService;
        this.publicApiKey = StringUtils.hasText(publicApiKey) ? publicApiKey.trim() : "";
        this.allowUnlimited = allowUnlimited;
    }

    public boolean tryAcquire(String key) {
        return tryAcquire(key, null);
    }

    public boolean tryAcquire(String key, String apiKey) {
        if (StringUtils.hasText(apiKey)) {
            String candidate = apiKey.trim();
            if (!isPublicKey(candidate) && (isLocalKey(candidate) || firebaseService.apiKeyExists(candidate))) {
                LOGGER.debug("Bypassing rate limit for {} via API key", key);
                return true;
            }
        }
        if (allowUnlimited) {
            LOGGER.debug("Allowing {} because unlimited mode is enabled", key);
            return true;
        }
        boolean granted = acquireLocal(key);
        if (!granted) {
            LOGGER.warn("Rate limit exceeded for {}", key);
        } else {
            LOGGER.trace("Rate limit recorded for {}", key);
        }
        return granted;
    }

    private boolean isPublicKey(String candidate) {
        return StringUtils.hasText(publicApiKey) && publicApiKey.equalsIgnoreCase(candidate);
    }

    private boolean isLocalKey(String candidate) {
        return allowedApiKeys.contains(candidate.toLowerCase());
    }

    private boolean acquireLocal(String key) {
        Deque<Instant> history = requestHistory.computeIfAbsent(key, k -> new ArrayDeque<>());
        Instant now = Instant.now();
        synchronized (history) {
            prune(history, now);
            if (history.size() >= maxRequests) {
                return false;
            }
            history.addLast(now);
        }
        return true;
    }

    private Set<String> parseKeys(String apiKeys) {
        if (!StringUtils.hasText(apiKeys)) {
            return new HashSet<>();
        }
        return Arrays.stream(apiKeys.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }

    private void prune(Deque<Instant> history, Instant now) {
        Instant threshold = now.minus(window);
        while (!history.isEmpty() && history.peekFirst().isBefore(threshold)) {
            history.removeFirst();
        }
    }
}
