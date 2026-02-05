// package com.americanworx.toolsworx_backend.security.apikey;

// import jakarta.servlet.http.HttpServletRequest;
// import org.springaicommunity.mcp.security.server.apikey.ApiKeyImpl;
// import org.springaicommunity.mcp.security.server.apikey.web.ApiKeyAuthenticationConverter;
// import org.springaicommunity.mcp.security.server.apikey.authentication.ApiKeyAuthenticationToken;
// import org.springframework.http.HttpHeaders;
// import org.springframework.security.authentication.BadCredentialsException;
// import org.springframework.security.core.Authentication;
// import org.springframework.security.web.authentication.AuthenticationConverter;
// import org.springframework.util.StringUtils;

// public class ToolsworxApiKeyAuthenticationConverter implements AuthenticationConverter {

//     private static final String API_KEY_SCHEME = "ApiKey ";
//     private static final String BEARER_SCHEME = "Bearer ";
//     private static final String ALTERNATE_HEADER = "X-API-Key";

//     private final ApiKeyAuthenticationConverter fallback = new ApiKeyAuthenticationConverter(ALTERNATE_HEADER);

//     @Override
//     public Authentication convert(HttpServletRequest request) {
//         String header = request.getHeader(HttpHeaders.AUTHORIZATION);
//         if (StringUtils.hasText(header)) {
//             String apiKey = trimScheme(header);
//             if (StringUtils.hasText(apiKey)) {
//                 try {
//                     return ApiKeyAuthenticationToken.unauthenticated(ApiKeyImpl.from(apiKey));
//                 } catch (IllegalArgumentException ex) {
//                     throw new BadCredentialsException(ex.getMessage(), ex);
//                 }
//             }
//         }
//         return fallback.convert(request);
//     }

//     private String trimScheme(String header) {
//         String value = header.trim();
//         if (value.regionMatches(true, 0, API_KEY_SCHEME, 0, API_KEY_SCHEME.length())) {
//             value = value.substring(API_KEY_SCHEME.length()).trim();
//         } else if (value.regionMatches(true, 0, BEARER_SCHEME, 0, BEARER_SCHEME.length())) {
//             value = value.substring(BEARER_SCHEME.length()).trim();
//         }
//         return value;
//     }
// }
