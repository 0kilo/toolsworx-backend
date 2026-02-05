package com.americanworx.toolsworx_backend.domain;

import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class ApiKeyRecord {

    private final String id;
    private final String userId;
    private final String secretHash;
    private final String name;
    private final String keyPreview;
    private final boolean active;
    private final Instant createdAt;
    private final Instant updatedAt;

    private ApiKeyRecord(Builder builder) {
        this.id = builder.id;
        this.userId = builder.userId;
        this.secretHash = builder.secretHash;
        this.name = builder.name;
        this.keyPreview = builder.keyPreview;
        this.active = builder.active;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static ApiKeyRecord from(String id, Map<String, Object> fields) {
        Objects.requireNonNull(id, "api key document id is required");
        Builder builder = builder().id(id);
        if (fields == null || fields.isEmpty()) {
            return builder.build();
        }
        builder.userId((String) fields.get("userId"))
               .secretHash((String) fields.get("secretHash"))
               .name((String) fields.get("name"))
               .keyPreview((String) fields.get("keyPreview"))
               .active(Boolean.TRUE.equals(fields.get("active")))
               .createdAt(ofInstant(fields.get("createdAt")))
               .updatedAt(ofInstant(fields.get("updatedAt")));
        return builder.build();
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getSecretHash() {
        return secretHash;
    }

    public String getName() {
        return name;
    }

    public String getKeyPreview() {
        return keyPreview;
    }

    public boolean isActive() {
        return active;
    }

    @Nullable
    public Instant getCreatedAt() {
        return createdAt;
    }

    @Nullable
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Map<String, Object> toMapForUpload() {
        Map<String, Object> map = new HashMap<>();
        if (StringUtils.hasText(userId)) {
            map.put("userId", userId);
        }
        if (StringUtils.hasText(secretHash)) {
            map.put("secretHash", secretHash);
        }
        map.put("active", active);
        if (StringUtils.hasText(name)) {
            map.put("name", name);
        }
        if (StringUtils.hasText(keyPreview)) {
            map.put("keyPreview", keyPreview);
        }
        if (createdAt != null) {
            map.put("createdAt", Date.from(createdAt));
        }
        if (updatedAt != null) {
            map.put("updatedAt", Date.from(updatedAt));
        }
        return map;
    }

    private static Instant ofInstant(@Nullable Object value) {
        if (value instanceof Instant instant) {
            return instant;
        }
        if (value instanceof Date date) {
            return date.toInstant();
        }
        return null;
    }

    public static final class Builder {
        private String id;
        private String userId;
        private String secretHash;
        private String name;
        private String keyPreview;
        private boolean active = true;
        private Instant createdAt;
        private Instant updatedAt;

        private Builder() {
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public Builder secretHash(String secretHash) {
            this.secretHash = secretHash;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder keyPreview(String keyPreview) {
            this.keyPreview = keyPreview;
            return this;
        }

        public Builder active(boolean active) {
            this.active = active;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(Instant updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public ApiKeyRecord build() {
            return new ApiKeyRecord(this);
        }
    }
}
