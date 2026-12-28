package com.example.demo.config;

import com.example.demo.model.AppUser;
import com.example.demo.model.Role;
import com.example.demo.service.UserService;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CloudflareAccessFilterTest {

    private static final String TEAM = "monequipe.cloudflareaccess.com";
    private static final String ISSUER = "https://" + TEAM;
    private static final String AUD = "aud-tag-123";

    private KeyPair keyPair;
    private UserService userService;
    private CloudflareAccessFilter filter;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keyPair = generator.generateKeyPair();

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) keyPair.getPublic()).build();
        decoder.setJwtValidator(CloudflareJwtDecoderFactory.validator(CloudflareJwtDecoderFactory.issuer(TEAM), AUD));

        userService = mock(UserService.class);
        filter = new CloudflareAccessFilter(decoder, userService);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private String token(KeyPair signer, String issuer, String audience, String email, long expiresInSeconds) throws Exception {
        JWTClaimsSet.Builder claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .audience(audience)
                .subject("subject")
                .issueTime(new Date())
                .expirationTime(Date.from(Instant.now().plusSeconds(expiresInSeconds)));
        if (email != null) {
            claims.claim("email", email);
        }
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims.build());
        jwt.sign(new RSASSASigner((RSAPrivateKey) signer.getPrivate()));
        return jwt.serialize();
    }

    private MockHttpServletResponse run(String jwt, MockFilterChain chain) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/budget");
        if (jwt != null) {
            request.addHeader(CloudflareAccessFilter.JWT_HEADER, jwt);
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, chain);
        return response;
    }

    private void knownUser(String email, Role role) {
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setRole(role);
        when(userService.findByEmail(email)).thenReturn(Optional.of(user));
    }

    @Test
    void validTokenAuthenticatesWithRoleFromEmail() throws Exception {
        knownUser("alice@example.com", Role.EDITOR);
        MockFilterChain chain = new MockFilterChain();

        MockHttpServletResponse response = run(token(keyPair, ISSUER, AUD, "alice@example.com", 300), chain);

        assertEquals(200, response.getStatus());
        assertNotNull(chain.getRequest(), "la chaîne doit être poursuivie");
        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertEquals("alice@example.com", auth.getName());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_EDITOR")));
    }

    @Test
    void missingTokenIsRejectedWith401() throws Exception {
        MockFilterChain chain = new MockFilterChain();
        MockHttpServletResponse response = run(null, chain);

        assertEquals(401, response.getStatus());
        assertNull(chain.getRequest());
    }

    @Test
    void garbageTokenIsRejectedWith401() throws Exception {
        assertEquals(401, run("not-a-jwt", new MockFilterChain()).getStatus());
    }

    @Test
    void expiredTokenIsRejectedWith401() throws Exception {
        knownUser("alice@example.com", Role.ADMIN);
        assertEquals(401, run(token(keyPair, ISSUER, AUD, "alice@example.com", -3600), new MockFilterChain()).getStatus());
    }

    @Test
    void tokenSignedByAnotherKeyIsRejectedWith401() throws Exception {
        knownUser("alice@example.com", Role.ADMIN);
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair other = generator.generateKeyPair();

        assertEquals(401, run(token(other, ISSUER, AUD, "alice@example.com", 300), new MockFilterChain()).getStatus());
    }

    @Test
    void wrongAudienceIsRejectedWith401() throws Exception {
        knownUser("alice@example.com", Role.ADMIN);
        assertEquals(401, run(token(keyPair, ISSUER, "autre-aud", "alice@example.com", 300), new MockFilterChain()).getStatus());
    }

    @Test
    void wrongIssuerIsRejectedWith401() throws Exception {
        knownUser("alice@example.com", Role.ADMIN);
        assertEquals(401, run(token(keyPair, "https://autre.cloudflareaccess.com", AUD, "alice@example.com", 300),
                new MockFilterChain()).getStatus());
    }

    @Test
    void unknownEmailIsRejectedWith403() throws Exception {
        when(userService.findByEmail("intrus@example.com")).thenReturn(Optional.empty());
        MockFilterChain chain = new MockFilterChain();

        MockHttpServletResponse response = run(token(keyPair, ISSUER, AUD, "intrus@example.com", 300), chain);

        assertEquals(403, response.getStatus());
        assertNull(chain.getRequest());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void tokenWithoutEmailIsRejectedWith403() throws Exception {
        assertEquals(403, run(token(keyPair, ISSUER, AUD, null, 300), new MockFilterChain()).getStatus());
    }

    @Test
    void teamDomainIsNormalized() {
        assertEquals("https://monequipe.cloudflareaccess.com",
                CloudflareJwtDecoderFactory.issuer("https://monequipe.cloudflareaccess.com/"));
        assertEquals(ISSUER, CloudflareJwtDecoderFactory.issuer(TEAM));
    }

    @Test
    void missingCloudflareConfigIsRefused() {
        assertThrows(IllegalStateException.class, () -> SecurityConfig.requireCloudflareConfig("", "aud"));
        assertThrows(IllegalStateException.class, () -> SecurityConfig.requireCloudflareConfig(TEAM, " "));
        assertDoesNotThrow(() -> SecurityConfig.requireCloudflareConfig(TEAM, AUD));
    }
}
