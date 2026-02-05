// package com.americanworx.toolsworx_backend.security.apikey;

// import com.americanworx.toolsworx_backend.domain.ApiKeyRecord;
// import com.americanworx.toolsworx_backend.services.firebase.FirebaseService;
// import org.springaicommunity.mcp.security.server.apikey.ApiKeyEntityRepository;
// import org.springframework.stereotype.Repository;
// import org.springframework.util.StringUtils;

// import java.util.Optional;

// @Repository
// public class FirestoreApiKeyEntityRepository implements ApiKeyEntityRepository<FirebaseApiKeyEntity> {

//     private final FirebaseService firebaseService;

//     public FirestoreApiKeyEntityRepository(FirebaseService firebaseService) {
//         this.firebaseService = firebaseService;
//     }

//     @Override
//     public FirebaseApiKeyEntity findByKeyId(String keyId) {
//         if (!StringUtils.hasText(keyId)) {
//             return null;
//         }
//         Optional<ApiKeyRecord> record = firebaseService.findApiKeyRecord(keyId.trim());
//         return record.filter(ApiKeyRecord::isActive)
//                 .filter(r -> StringUtils.hasText(r.getSecretHash()))
//                 .map(FirebaseApiKeyEntity::new)
//                 .orElse(null);
//     }
// }
