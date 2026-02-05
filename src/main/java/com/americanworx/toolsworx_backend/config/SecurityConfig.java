package com.americanworx.toolsworx_backend.config;

import com.americanworx.toolsworx_backend.config.mcp.McpDiscoveryProperties;
import com.americanworx.toolsworx_backend.config.mcp.ProtectedResourceMetadataAccessDeniedHandler;
import com.americanworx.toolsworx_backend.config.mcp.ProtectedResourceMetadataEntryPoint;
import com.americanworx.toolsworx_backend.config.mcp.ProtectedResourceMetadataService;


import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final ProtectedResourceMetadataService metadataService;
    private final McpDiscoveryProperties discoveryProperties;

    // @Autowired
    // private FirestoreApiKeyEntityRepository firestoreApiKeyEntityRepository;

    public SecurityConfig(ProtectedResourceMetadataService metadataService,
                          McpDiscoveryProperties discoveryProperties) {
        this.metadataService = metadataService;
        this.discoveryProperties = discoveryProperties;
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

    // @Bean
    // public PasswordEncoder apiKeyPasswordEncoder() {
    //     return new ApiKeyPasswordEncoder();
    // }

    // @Bean
    // public ApiKeyAuthenticationProvider<FirebaseApiKeyEntity> apiKeyAuthenticationProvider(FirestoreApiKeyEntityRepository repository,
    //                                                                          PasswordEncoder apiKeyPasswordEncoder) {
    //     ApiKeyAuthenticationProvider<FirebaseApiKeyEntity> provider = new ApiKeyAuthenticationProvider<>(repository);
    //     provider.setPasswordEncoder(apiKeyPasswordEncoder);
    //     return provider;
    // }

    // @Bean
    // public ToolsworxApiKeyAuthenticationConverter apiKeyAuthenticationConverter() {
    //     return new ToolsworxApiKeyAuthenticationConverter();
    // }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationEntryPoint authenticationEntryPoint,
                                                   AccessDeniedHandler accessDeniedHandler
                                                 ) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // .exceptionHandling(handler -> handler
                //         .authenticationEntryPoint(authenticationEntryPoint)
                //         .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(authorize -> authorize
                
                        
                        .anyRequest().permitAll());
                        // .with(
                        // McpApiKeyConfigurer.mcpServerApiKey(),
                        // (apiKey) -> {
                            // REQUIRED: the repo for API keys
                            // apiKey.apiKeyRepository(firestoreApiKeyEntityRepository);

                            // OPTIONAL: name of the header containing the API key.
                            // Here for example, api keys will be sent with "CUSTOM-API-KEY: <value>"
                            // Replaces .authenticationConverter(...) (see below)
                            //
                            // apiKey.headerName("CUSTOM-API-KEY");

                            // OPTIONAL: custom converter for transforming an http request
                            // into an authentication object. Useful when the header is
                            // "Authorization: Bearer <value>".
                            // Replaces .headerName(...) (see above)
                            //
                            // apiKey.authenticationConverter(request -> {
                            //     var key = extractKey(request);
                            //     return ApiKeyAuthenticationToken.unauthenticated(key);
                            // });
                        // }
                // );
        //         .authenticationProvider(apiKeyAuthenticationProvider);

        // AuthenticationManager authenticationManager = new ProviderManager(List.of(apiKeyAuthenticationProvider));
        // ApiKeyAuthenticationFilter apiKeyAuthenticationFilter = new ApiKeyAuthenticationFilter(authenticationManager, apiKeyAuthenticationConverter);
        // http.addFilterBefore(apiKeyAuthenticationFilter, SecurityContextHolderFilter.class);

        return http.build();
    }

    public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOriginPatterns(List.of(
				"https://toolsworx.com",
				"https://www.toolsworx.com",
				"http://localhost:3000",
				"http://localhost:6274"
		));
		configuration.setAllowedMethods(List.of("*"));
		configuration.setAllowedHeaders(List.of("*"));
		configuration.setExposedHeaders(List.of("*"));
		configuration.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}
}
