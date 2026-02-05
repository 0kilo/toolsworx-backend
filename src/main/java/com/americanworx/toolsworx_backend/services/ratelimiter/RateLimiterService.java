package com.americanworx.toolsworx_backend.services.ratelimiter;

import com.americanworx.toolsworx_backend.domain.conversion.ConversionCategory;
import com.americanworx.toolsworx_backend.services.firebase.FirebaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
// import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

// import org.springaicommunity.mcp.security.server.apikey.authentication.ApiKeyAuthenticationToken;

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

    private final int unauthenticatedMaxRequests;
    private final int authenticatedMaxRequests;
    private final Duration window;
    private final Map<String, Map<ConversionCategory, Deque<Instant>>> requestHistory = new ConcurrentHashMap<>();
    private final Set<String> allowedApiKeys;
    private final FirebaseService firebaseService;
    private final String publicApiKey;
    private final boolean allowUnlimited;

    public RateLimiterService(@Value("${toolsworx.rate-limit.unauthenticated-max:3}") int unauthenticatedMaxRequests,
                              @Value("${toolsworx.rate-limit.authenticated-max:10}") int authenticatedMaxRequests,
                              @Value("${toolsworx.rate-limit.window-hours:24}") int windowHours,
                              @Value("${toolsworx.api-keys:}") String apiKeys,
                              FirebaseService firebaseService,
                              @Value("${toolsworx.public-api-key:}") String publicApiKey,
                              @Value("${toolsworx.rate-limit.allow-unlimited:true}") boolean allowUnlimited) {
        this.unauthenticatedMaxRequests = unauthenticatedMaxRequests;
        this.authenticatedMaxRequests = authenticatedMaxRequests;
        this.window = Duration.ofHours(windowHours);
        this.allowedApiKeys = parseKeys(apiKeys);
        this.firebaseService = firebaseService;
        this.publicApiKey = StringUtils.hasText(publicApiKey) ? publicApiKey.trim() : "";
        this.allowUnlimited = allowUnlimited;
    }

    public boolean tryAcquire(String key, ConversionCategory category) {
        return tryAcquire(key, category, null, null);
    }

    public boolean tryAcquire(String key, ConversionCategory category, String apiKey) {
        return tryAcquire(key, category, null, apiKey);
    }

    public boolean tryAcquire(String key, ConversionCategory category, Authentication authentication, String apiKey) {
        String candidate = StringUtils.hasText(apiKey) ? apiKey.trim() : "";
        if (StringUtils.hasText(candidate) && isServiceKey(candidate)) {
            LOGGER.debug("Bypassing rate limit for {} via configured service key", key);
            return true;
        }
        if (allowUnlimited) {
            LOGGER.debug("Allowing {} because unlimited mode is enabled", key);
            return true;
        }
        boolean authenticated = isAuthenticated(authentication) || isAuthenticatedKey(candidate);
        int limit = authenticated ? authenticatedMaxRequests : unauthenticatedMaxRequests;
        boolean granted = recordRequest(key, category, limit);
        if (!granted) {
            LOGGER.warn("Rate limit exceeded for {} (category={}, authenticated={})", key, category, authenticated);
        } else {
            LOGGER.trace("Rate limit recorded for {} (category={})", key, category);
        }
        return granted;
    }

    private boolean isAuthenticatedKey(String candidate) {
        if (!StringUtils.hasText(candidate)) {
            return false;
        }
        if (isPublicKey(candidate)) {
            return false;
        }
        if (firebaseService.apiKeyExists(candidate)) {
            return true;
        }
        return false;
    }

    private boolean isPublicKey(String candidate) {
        return StringUtils.hasText(publicApiKey) && publicApiKey.equalsIgnoreCase(candidate);
    }

    private boolean isServiceKey(String candidate) {
        return StringUtils.hasText(candidate) && allowedApiKeys.contains(candidate.toLowerCase());
    }

    private boolean recordRequest(String key, ConversionCategory category, int limit) {
        Map<ConversionCategory, Deque<Instant>> perCategory = requestHistory.computeIfAbsent(key, k -> new ConcurrentHashMap<>());
        Deque<Instant> history = perCategory.computeIfAbsent(category, c -> new ArrayDeque<>());
        Instant now = Instant.now();
        synchronized (history) {
            prune(history, now);
            if (history.size() >= limit) {
                return false;
            }
            history.addLast(now);
        }
        return true;
    }

    private boolean isAuthenticated(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (authentication instanceof AnonymousAuthenticationToken) {
            return false;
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
