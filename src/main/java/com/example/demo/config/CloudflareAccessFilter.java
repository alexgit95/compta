package com.example.demo.config;

import com.example.demo.model.AppUser;
import com.example.demo.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/** Authentifie la requête web via le JWT Cloudflare Access, puis déduit le rôle de l'email. */
@Slf4j
public class CloudflareAccessFilter extends OncePerRequestFilter {

    public static final String JWT_HEADER = "Cf-Access-Jwt-Assertion";

    private final JwtDecoder jwtDecoder;
    private final UserService userService;

    public CloudflareAccessFilter(JwtDecoder jwtDecoder, UserService userService) {
        this.jwtDecoder = jwtDecoder;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = request.getHeader(JWT_HEADER);
        if (token == null || token.isBlank()) {
            reject(response, HttpServletResponse.SC_UNAUTHORIZED, "Authentification Cloudflare Access requise.");
            return;
        }

        Jwt jwt;
        try {
            jwt = jwtDecoder.decode(token);
        } catch (JwtException e) {
            log.warn("JWT Cloudflare rejeté : {}", e.getMessage());
            reject(response, HttpServletResponse.SC_UNAUTHORIZED, "Jeton Cloudflare Access invalide.");
            return;
        }

        String email = jwt.getClaimAsString("email");
        Optional<AppUser> user = email == null ? Optional.empty() : userService.findByEmail(email);
        if (user.isEmpty()) {
            log.warn("Accès refusé : email non autorisé ({})", email);
            reject(response, HttpServletResponse.SC_FORBIDDEN, "Accès refusé : votre compte n'est pas autorisé.");
            return;
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                user.get().getEmail(), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.get().getRole().name()))));
        SecurityContextHolder.setContext(context);
        filterChain.doFilter(request, response);
    }

    private static void reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("text/plain");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(message);
    }
}
