package com.americanworx.toolsworx_backend.domain;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ApiKeyPayload {

    private static final Pattern KEY_PATTERN = Pattern.compile("^twx_([a-z0-9-]+)_([A-Za-z0-9_-]+)\\.([A-Za-z0-9_-]+)$");

    private final String env;
    private final String publicId;
    private final String secret;

    private ApiKeyPayload(String env, String publicId, String secret) {
        this.env = env;
        this.publicId = publicId;
        this.secret = secret;
    }

    public static Optional<ApiKeyPayload> parse(String apiKey) {
        if (apiKey == null) {
            return Optional.empty();
        }
        Matcher matcher = KEY_PATTERN.matcher(apiKey.trim());
        if (!matcher.matches()) {
            return Optional.empty();
        }
        return Optional.of(new ApiKeyPayload(matcher.group(1), matcher.group(2), matcher.group(3)));
    }

    public String getEnv() {
        return env;
    }

    public String getPublicId() {
        return publicId;
    }

    public String getSecret() {
        return secret;
    }
}
