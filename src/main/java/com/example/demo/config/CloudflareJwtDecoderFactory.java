package com.example.demo.config;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

public final class CloudflareJwtDecoderFactory {

    private CloudflareJwtDecoderFactory() {
    }

    /** Retire le schéma et le "/" final éventuels : "https://team.cloudflareaccess.com/" → "team.cloudflareaccess.com". */
    static String normalizeTeamDomain(String teamDomain) {
        String domain = teamDomain.trim().replaceFirst("^https?://", "");
        return domain.endsWith("/") ? domain.substring(0, domain.length() - 1) : domain;
    }

    public static JwtDecoder create(String teamDomain, String audience) {
        String issuer = issuer(teamDomain);
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri(issuer + "/cdn-cgi/access/certs")
                .build();
        decoder.setJwtValidator(validator(issuer, audience));
        return decoder;
    }

    static String issuer(String teamDomain) {
        return "https://" + normalizeTeamDomain(teamDomain);
    }

    static OAuth2TokenValidator<Jwt> validator(String issuer, String audience) {
        return new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                audienceValidator(audience));
    }

    static OAuth2TokenValidator<Jwt> audienceValidator(String audience) {
        return jwt -> jwt.getAudience() != null && jwt.getAudience().contains(audience)
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "Audience (aud) invalide", null));
    }
}
