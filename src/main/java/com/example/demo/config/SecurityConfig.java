package com.example.demo.config;

import com.example.demo.service.ApiKeyService;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final Environment environment;

    @Value("${app.api.port}")
    private int apiPort;

    @Value("${app.cloudflare.team-domain:}")
    private String teamDomain;

    @Value("${app.cloudflare.audience:}")
    private String audience;

    @Value("${app.auth.dev-email:dev@local}")
    private String devEmail;

    /** Chaîne du port dédié : uniquement /api/export, authentifié par clé API. */
    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http, ApiKeyService apiKeyService) throws Exception {
        http
            .securityMatcher(request -> request.getLocalPort() == apiPort)
            .addFilterBefore(new ApiKeyAuthFilter(apiKeyService), AnonymousAuthenticationFilter.class)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/export").hasRole("API")
                .anyRequest().denyAll()
            )
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .logout(logout -> logout.disable())
            .csrf(csrf -> csrf.disable());
        return http.build();
    }

    /** Chaîne web : authentifiée par le JWT Cloudflare Access (ou utilisateur injecté en profil local). */
    @Bean
    @Order(2)
    public SecurityFilterChain webFilterChain(HttpSecurity http, UserService userService) throws Exception {
        http
            .addFilterBefore(webAuthenticationFilter(userService), AnonymousAuthenticationFilter.class)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/**").denyAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/budget/**", "/savings/**", "/goals/**").hasAnyRole("ADMIN", "EDITOR", "VIEWER")
                .anyRequest().authenticated()
            )
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .logout(logout -> logout.disable())
            .csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()));
        return http.build();
    }

    private OncePerRequestFilter webAuthenticationFilter(UserService userService) {
        if (environment.acceptsProfiles(Profiles.of("local"))) {
            return new DevUserFilter(devEmail);
        }
        requireCloudflareConfig(teamDomain, audience);
        return new CloudflareAccessFilter(CloudflareJwtDecoderFactory.create(teamDomain, audience), userService);
    }

    static void requireCloudflareConfig(String teamDomain, String audience) {
        if (teamDomain == null || teamDomain.isBlank()) {
            throw new IllegalStateException("CF_TEAM_DOMAIN est obligatoire hors profil local.");
        }
        if (audience == null || audience.isBlank()) {
            throw new IllegalStateException("CF_ACCESS_AUD est obligatoire hors profil local.");
        }
    }
}
