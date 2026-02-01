package com.americanworx.toolsworx_backend.services.firebase;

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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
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
        Map<String, Object> payload = new HashMap<>();
        payload.put("jobId", job.getId());
        payload.put("type", job.getType().name());
        payload.put("status", job.getStatus().name());
        payload.put("sourceType", job.getSourceType());
        payload.put("targetType", job.getTargetType());
        payload.put("originalFileName", job.getOriginalFileName());
        payload.put("outputPath", job.getOutputPath());
        payload.put("errorMessage", job.getErrorMessage());
        payload.put("progress", job.getProgress());
        payload.put("createdAt", job.getCreatedAt() == null ? null : job.getCreatedAt().toString());
        payload.put("updatedAt", job.getUpdatedAt() == null ? null : job.getUpdatedAt().toString());
        try {
            firestore.collection("conversionJobs")
                    .document(job.getId())
                    .set(payload, SetOptions.merge());
        } catch (RuntimeException ex) {
            logger.warn("Failed to sync job {} with Firestore: {}", job.getId(), ex.getMessage());
        }
    }

    public boolean apiKeyExists(String apiKey) {
        if (!StringUtils.hasText(apiKey)) {
            return false;
        }
        Firestore firestore = getFirestore();
        if (firestore == null) {
            return false;
        }
        try {
            ApiFuture<DocumentSnapshot> future = firestore.collection("apiKeys").document(apiKey.trim()).get();
            DocumentSnapshot snapshot = future.get();
            if (!snapshot.exists()) {
                return false;
            }
            Boolean enabled = snapshot.getBoolean("enabled");
            return enabled == null || enabled;
        } catch (Exception ex) {
            logger.warn("Unable to verify API key {} in Firestore: {}", apiKey, ex.getMessage());
            return false;
        }
    }

    private synchronized FirebaseApp ensureInitialized() throws IOException {
        if (firebaseApp != null) {
            return firebaseApp;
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
