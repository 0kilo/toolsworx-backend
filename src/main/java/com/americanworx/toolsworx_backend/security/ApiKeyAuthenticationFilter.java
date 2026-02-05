// package com.americanworx.toolsworx_backend.security;

// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.http.HttpHeaders;
// import org.springframework.lang.Nullable;
// import org.springframework.security.core.Authentication;
// import org.springframework.security.core.AuthenticationException;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.util.StringUtils;
// import org.springframework.web.filter.OncePerRequestFilter;

// import java.io.IOException;
// import java.util.Optional;

// public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

//     private static final String API_KEY_SCHEME = "ApiKey ";
//     private static final String BEARER_SCHEME = "Bearer ";
//     private static final String ALTERNATE_HEADER = "X-API-Key";
//     private static final Logger logger = LoggerFactory.getLogger(ApiKeyAuthenticationFilter.class);
//     private static final int REDACT_CHARS = 8;

//     private final ApiKeyAuthenticationProvider authenticationProvider;

//     public ApiKeyAuthenticationFilter(ApiKeyAuthenticationProvider authenticationProvider) {
//         this.authenticationProvider = authenticationProvider;
//     }

//     @Override
//     protected boolean shouldNotFilter(HttpServletRequest request) {
//         String requestUri = request.getRequestURI();
//         String contextPath = request.getContextPath();
//         if (StringUtils.hasText(contextPath) && requestUri.startsWith(contextPath)) {
//             requestUri = requestUri.substring(contextPath.length());
//         }
//         return !requestUri.startsWith("/mcp");
//     }

//     @Override
//     protected void doFilterInternal(HttpServletRequest request,
//                                     HttpServletResponse response,
//                                     FilterChain filterChain) throws ServletException, IOException {
//         logger.info("Attempting API key auth {}", request.getRequestURI());
//         if (SecurityContextHolder.getContext().getAuthentication() == null) {
//             String apiKey = extractApiKey(request);
//                 if (StringUtils.hasText(apiKey)) {
//                     logger.info("Attempting API key auth with {}", redact(apiKey));
//                 try {
//                     Authentication attempt = new ApiKeyAuthenticationToken(apiKey);
//                     Authentication result = authenticationProvider.authenticate(attempt);
//                     SecurityContextHolder.getContext().setAuthentication(result);
//                     logger.info("API key {} authenticated", redact(apiKey));
//                 } catch (AuthenticationException ex) {
//                     SecurityContextHolder.clearContext();
//                     logger.info("API key {} rejected: {}", redact(apiKey), ex.getMessage());
//                     throw ex;
//                 }
//             }
//         }
//         filterChain.doFilter(request, response);
//     }

//     @Nullable
//     private String extractApiKey(HttpServletRequest request) {
//         return extractFromHeader(request.getHeader(HttpHeaders.AUTHORIZATION), true)
//                 .or(() -> extractFromHeader(request.getHeader(ALTERNATE_HEADER), false))
//                 .orElse(null);
//     }

//     private Optional<String> extractFromHeader(String header, boolean requireScheme) {
//         if (!StringUtils.hasText(header)) {
//             return Optional.empty();
//         }
//         header = header.trim();
//         if (requireScheme) {
//             if (header.startsWith(API_KEY_SCHEME)) {
//                 header = header.substring(API_KEY_SCHEME.length()).trim();
//             } else if (header.regionMatches(true, 0, BEARER_SCHEME, 0, BEARER_SCHEME.length())) {
//                 header = header.substring(BEARER_SCHEME.length()).trim();
//             } else {
//                 return Optional.empty();
//             }
//         }
//         return Optional.of(header);
//     }

//     private String redact(String apiKey) {
//         if (!StringUtils.hasText(apiKey)) {
//             return "<empty>";
//         }
//         int end = Math.min(REDACT_CHARS, apiKey.length());
//         return apiKey.substring(0, end) + "...";
//     }
// }
