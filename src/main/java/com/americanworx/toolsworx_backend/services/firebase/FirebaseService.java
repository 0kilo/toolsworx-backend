package com.americanworx.toolsworx_backend.services.firebase;

import com.americanworx.toolsworx_backend.domain.ApiKeyPayload;
import com.americanworx.toolsworx_backend.domain.ApiKeyRecord;
import com.americanworx.toolsworx_backend.domain.ConversionJobPayload;
import com.americanworx.toolsworx_backend.domain.conversion.ConversionJob;
import com.google.api.core.ApiFuture;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.SetOptions;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

@Service
public class FirebaseService {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseService.class);

    private final String configuredServiceAccountPath;
    private volatile FirebaseApp firebaseApp;

    public FirebaseService(@Value("${firebase.service-account-path:}") String configuredServiceAccountPath) {
        this.configuredServiceAccountPath = configuredServiceAccountPath;
    }

    public Firestore getFirestore() {
        try {
            FirebaseApp app = ensureInitialized();
            if (app == null) {
                return null;
            }
            return FirestoreClient.getFirestore(app);
        } catch (Exception ex) {
            logger.warn("Unable to initialize Firestore: {}", ex.getMessage());
            return null;
        }
    }

    public void logJob(ConversionJob job) {
        Firestore firestore = getFirestore();
        if (firestore == null) {
            return;
        }
        ConversionJobPayload payload = ConversionJobPayload.from(job);
        try {
            firestore.collection("conversionJobs")
                    .document(payload.jobId())
                    .set(payload.toMap(), SetOptions.merge());
        } catch (RuntimeException ex) {
            logger.warn("Failed to sync job {} with Firestore: {}", job.getId(), ex.getMessage());
        }
    }

    public boolean apiKeyExists(String apiKey) {
        if (!StringUtils.hasText(apiKey)) {
            return false;
        }
        Optional<ApiKeyPayload> parsed = ApiKeyPayload.parse(apiKey);
        if (parsed.isEmpty()) {
            return false;
        }
        ApiKeyPayload payload = parsed.get();
        return findApiKeyRecord(payload.getPublicId())
                .filter(ApiKeyRecord::isActive)
                .filter(record -> StringUtils.hasText(record.getSecretHash()))
                .map(record -> hashSecret(payload.getSecret()).equalsIgnoreCase(record.getSecretHash()))
                .orElse(false);
    }

    public Optional<ApiKeyRecord> findApiKeyRecord(String keyId) {
        if (!StringUtils.hasText(keyId)) {
            return Optional.empty();
        }
        Firestore firestore = getFirestore();
        if (firestore == null) {
            return Optional.empty();
        }
        try {
            DocumentSnapshot snapshot = firestore.collection("apiKeys").document(keyId.trim()).get().get();
            if (!snapshot.exists()) {
                return Optional.empty();
            }
            return Optional.of(ApiKeyRecord.from(keyId.trim(), snapshot.getData()));
        } catch (Exception ex) {
            logger.warn("Unable to load API key record {}: {}", keyId, ex.getMessage());
            return Optional.empty();
        }
    }

    private String hashSecret(String secret) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(secret.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hashed.length * 2);
            for (byte b : hashed) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }

    private synchronized FirebaseApp ensureInitialized() throws IOException {
        if (firebaseApp != null) {
            return firebaseApp;
        }
        try {
            firebaseApp = FirebaseApp.getInstance();
            return firebaseApp;
        } catch (IllegalStateException ignored) {
            // fall through to initialize new app
        }
        FirebaseOptions.Builder builder = FirebaseOptions.builder();
        Optional<Path> credentials = resolveCredentialsPath();
        if (credentials.isPresent()) {
            Path path = credentials.get();
            if (Files.exists(path)) {
                try (InputStream stream = Files.newInputStream(path)) {
                    builder.setCredentials(GoogleCredentials.fromStream(stream));
                }
            } else {
                logger.warn("Configured Firebase credentials not found at {}", path);
                builder.setCredentials(GoogleCredentials.getApplicationDefault());
            }
        } else {
            builder.setCredentials(GoogleCredentials.getApplicationDefault());
        }
        firebaseApp = FirebaseApp.initializeApp(builder.build());
        return firebaseApp;
    }

    private Optional<Path> resolveCredentialsPath() {
        if (StringUtils.hasText(configuredServiceAccountPath)) {
            return Optional.of(Path.of(configuredServiceAccountPath).toAbsolutePath());
        }
        String envPath = System.getenv("FIREBASE_SERVICE_ACCOUNT_PATH");
        if (StringUtils.hasText(envPath)) {
            return Optional.of(Path.of(envPath).toAbsolutePath());
        }
        return Optional.empty();
    }
}
