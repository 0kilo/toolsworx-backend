// package com.americanworx.toolsworx_backend.security.apikey;

// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.util.StringUtils;

// import java.nio.charset.StandardCharsets;
// import java.security.MessageDigest;
// import java.security.NoSuchAlgorithmException;

// public class ApiKeyPasswordEncoder implements PasswordEncoder {

//     @Override
//     public String encode(CharSequence rawPassword) {
//         if (!StringUtils.hasText(rawPassword)) {
//             return "";
//         }
//         return hash(rawPassword.toString());
//     }

//     @Override
//     public boolean matches(CharSequence rawPassword, String encodedPassword) {
//         if (!StringUtils.hasText(rawPassword) || !StringUtils.hasText(encodedPassword)) {
//             return false;
//         }
//         return hash(rawPassword.toString()).equalsIgnoreCase(encodedPassword.trim());
//     }

//     private String hash(String value) {
//         try {
//             MessageDigest digest = MessageDigest.getInstance("SHA-256");
//             byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));
//             StringBuilder hex = new StringBuilder(hashed.length * 2);
//             for (byte b : hashed) {
//                 hex.append(String.format("%02x", b));
//             }
//             return hex.toString();
//         } catch (NoSuchAlgorithmException ex) {
//             throw new IllegalStateException("SHA-256 is not available", ex);
//         }
//     }
// }
