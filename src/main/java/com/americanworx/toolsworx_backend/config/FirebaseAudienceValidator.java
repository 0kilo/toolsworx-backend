package com.americanworx.toolsworx_backend.config;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

public class FirebaseAudienceValidator implements OAuth2TokenValidator<Jwt> {

    private final String projectId;
    private final OAuth2Error error = new OAuth2Error("invalid_token", "Firebase token audience does not include the project id", null);

    public FirebaseAudienceValidator(String projectId) {
        this.projectId = projectId;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        if (token.getAudience().contains(projectId)) {
            return OAuth2TokenValidatorResult.success();
        }
        return OAuth2TokenValidatorResult.failure(error);
    }
}
