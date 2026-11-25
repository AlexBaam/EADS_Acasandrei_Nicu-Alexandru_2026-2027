package com.example.vehicleregulationproject.identity.internal;

import org.springframework.beans.factory.annotation.Value;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtIssuerAuthenticationManagerResolver;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * VROS is an OAuth2 RESOURCE SERVER: it does not care who logged the user in, it only checks
 * that a bearer token was issued by someone it TRUSTS. It trusts exactly two issuers:
 *
 *   1. "vros-api"                              – our own login endpoint (HS256, shared secret)
 *   2. "http://localhost:8180/realms/vros"     – Keycloak (RS256, Keycloak's public keys)
 *
 * JwtIssuerAuthenticationManagerResolver reads the "iss" claim of the incoming token and picks
 * the matching verifier. A token from any other issuer is rejected with 401.
 *
 * This replaces the old custom JwtAuthenticationFilter, which ran BEFORE Spring's resource server:
 * in prod the resource server then tried to verify our own HS256 tokens against Keycloak and
 * rejected them, and Keycloak tokens crashed our filter. Now one standard component does both.
 */
@Component
public class TrustedIssuers {

    private final AuthenticationManagerResolver<HttpServletRequest> resolver;

    public TrustedIssuers(JwtService jwtService,
                          @Value("${vros.security.keycloak.issuer-uri}") String keycloakIssuer,
                          @Value("${vros.security.keycloak.jwk-set-uri}") String keycloakJwkSetUri) {

        // 1. Our own tokens: roles are in the "roles" claim, the user is "sub" (the e-mail)
        JwtGrantedAuthoritiesConverter rolesClaim = new JwtGrantedAuthoritiesConverter();
        rolesClaim.setAuthoritiesClaimName("roles");
        rolesClaim.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter vrosConverter = new JwtAuthenticationConverter();
        vrosConverter.setJwtGrantedAuthoritiesConverter(rolesClaim);
        AuthenticationManager vros = manager(jwtService.decoder(), vrosConverter);

        // 2. Keycloak tokens: verified with Keycloak's PUBLIC keys, downloaded (lazily, on the first
        //    Keycloak token) from the JWK Set URL. Keycloak does not need to run for VROS to start.
        NimbusJwtDecoder keycloakDecoder = NimbusJwtDecoder.withJwkSetUri(keycloakJwkSetUri).build();
        keycloakDecoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(keycloakIssuer));
        AuthenticationManager keycloak = manager(keycloakDecoder, new KeycloakJwtAuthenticationConverter());

        Map<String, AuthenticationManager> byIssuer = Map.of(
                jwtService.issuer(), vros,
                keycloakIssuer, keycloak
        );
        this.resolver = new JwtIssuerAuthenticationManagerResolver(byIssuer::get);
    }

    public AuthenticationManagerResolver<HttpServletRequest> resolver() {
        return resolver;
    }

    private static AuthenticationManager manager(JwtDecoder decoder,
                                                 Converter<Jwt, ? extends AbstractAuthenticationToken> converter) {
        JwtAuthenticationProvider provider = new JwtAuthenticationProvider(decoder);
        provider.setJwtAuthenticationConverter(converter);
        return provider::authenticate;
    }
}
