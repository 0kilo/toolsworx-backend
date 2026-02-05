// package com.americanworx.toolsworx_backend.security.apikey;

// import com.americanworx.toolsworx_backend.domain.ApiKeyRecord;
// import org.springaicommunity.mcp.security.server.apikey.ApiKeyEntity;
// import org.springframework.security.core.GrantedAuthority;
// import org.springframework.security.core.authority.SimpleGrantedAuthority;

// import java.util.List;
// import java.util.Objects;

// public final class FirebaseApiKeyEntity implements ApiKeyEntity {

//     private final ApiKeyRecord record;
//     private final List<GrantedAuthority> authorities;

//     public FirebaseApiKeyEntity(ApiKeyRecord record) {
//         this.record = Objects.requireNonNull(record, "api key record is required");
//         this.authorities = List.of(new SimpleGrantedAuthority("ROLE_API_KEY"));
//     }

//     @Override
//     public String getId() {
//         return record.getId();
//     }

//     @Override
//     public String getSecret() {
//         return record.getSecretHash();
//     }

//     @Override
//     public List<GrantedAuthority> getAuthorities() {
//         return authorities;
//     }

//     @Override
//     public void eraseCredentials() {
//         // secrets are immutable/hashed; nothing to clear
//     }

//     @Override
//     public ApiKeyEntity copy() {
//         return new FirebaseApiKeyEntity(record);
//     }
// }
