package com.americanworx.toolsworx_backend.config;

import com.americanworx.toolsworx_backend.config.mcp.McpDiscoveryProperties;
import com.americanworx.toolsworx_backend.config.mcp.ProtectedResourceMetadataAccessDeniedHandler;
import com.americanworx.toolsworx_backend.config.mcp.ProtectedResourceMetadataEntryPoint;
import com.americanworx.toolsworx_backend.config.mcp.ProtectedResourceMetadataService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String FIREBASE_JWK_URI = "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com";
    private static final String FIREBASE_ISSUER_TEMPLATE = "https://securetoken.google.com/%s";
    private final String projectId;
    private final ProtectedResourceMetadataService metadataService;
    private final McpDiscoveryProperties discoveryProperties;

    public SecurityConfig(@Value("${firebase.project-id}") String projectId,
                          ProtectedResourceMetadataService metadataService,
                          McpDiscoveryProperties discoveryProperties) {
        this.projectId = projectId;
        this.metadataService = metadataService;
        this.discoveryProperties = discoveryProperties;
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(FIREBASE_JWK_URI).build();
        String issuer = String.format(FIREBASE_ISSUER_TEMPLATE, projectId);
        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(issuer);
        OAuth2TokenValidator<Jwt> audienceValidator = new FirebaseAudienceValidator(projectId);
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator));
        return decoder;
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return new ProtectedResourceMetadataEntryPoint(metadataService, discoveryProperties.getRealm());
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return new ProtectedResourceMetadataAccessDeniedHandler(
                metadataService,
                discoveryProperties.getRealm(),
                discoveryProperties.getRequiredScope());
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtDecoder jwtDecoder,
                                                   AuthenticationEntryPoint authenticationEntryPoint,
                                                   AccessDeniedHandler accessDeniedHandler) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .anonymous(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/register/**", "/.well-known/**").permitAll()
                        .requestMatchers("/mcp/**").authenticated()
                        .requestMatchers("/**").permitAll()
                        .anyRequest().permitAll())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.decoder(jwtDecoder)))
                .exceptionHandling(handler -> handler
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }
}
