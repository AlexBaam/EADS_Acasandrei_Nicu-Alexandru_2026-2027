package com.example.vehicleregulationproject.identity.internal;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Arrays;

/**
 * Request flow (both profiles):
 *
 *   Authorization: Bearer <token>
 *        │
 *        ▼
 *   BearerTokenAuthenticationFilter  (Spring's OAuth2 resource server)
 *        │  reads "iss" → TrustedIssuers picks the verifier (VROS HS256 or Keycloak RS256)
 *        │  valid   → SecurityContext = that user + roles
 *        │  invalid → 401 immediately (even on public URLs: a bad token is never ignored)
 *        ▼
 *   [dev only] DevAuthenticationFilter: no token at all → fake ADMIN
 *        ▼
 *   URL rules (authorizeHttpRequests)  →  method rules (@PreAuthorize)  →  controller
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final TrustedIssuers trustedIssuers;
    private final Environment env;

    public SecurityConfig(TrustedIssuers trustedIssuers, Environment env) {
        this.trustedIssuers = trustedIssuers;
        this.env = env;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        boolean isDev = Arrays.asList(env.getActiveProfiles()).contains("dev");

        http
                .csrf(AbstractHttpConfigurer::disable)   // stateless API with bearer tokens, no cookies
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth2 -> oauth2.authenticationManagerResolver(trustedIssuers.resolver()));

        if (isDev) {
            // DEV: bypass security, but a token that IS sent is still verified and used,
            // so role rules can be tested in dev by sending a real token.
            String devUser = env.getProperty("vros.seed.admin.email", "dev-admin");
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                    .addFilterAfter(new DevAuthenticationFilter(devUser), BearerTokenAuthenticationFilter.class);
        } else {
            // PROD: only login/refresh/register, the welcome page, the API docs and the live progress page are public.
            http.authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/",
                            "/api/auth/**",
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/v3/api-docs/**",
                            "/ws/**",            // Lab 7 Advanced: WebSocket/STOMP handshake (read-only progress feed)
                            "/live/**").permitAll()
                    .anyRequest().authenticated()
            );
        }

        return http.build();
    }

    /** Used only by POST /api/auth/login to check e-mail + password (DaoAuthenticationProvider + BCrypt). */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
