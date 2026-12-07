package com.example.vehicleregulationproject.identity.internal;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Turns a Keycloak access token into a Spring Security Authentication ("role mapping").
 *
 * Keycloak puts realm roles here:   "realm_access": { "roles": ["ADMIN", "offline_access", ...] }
 * Spring's hasRole('ADMIN') looks for the authority  "ROLE_ADMIN".
 * So every realm role X becomes ROLE_X.
 *
 * The principal NAME is the "email" claim, because VROS identifies users by e-mail everywhere
 * (ownership checks, /me endpoints). Keycloak's username ("preferred_username") would not match
 * the e-mail stored in the VROS database.
 */
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter scopesConverter = new JwtGrantedAuthoritiesConverter();

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = Stream.concat(
                scopesConverter.convert(jwt).stream(),   // SCOPE_email, SCOPE_profile, ...
                realmRoles(jwt).stream()                 // ROLE_ADMIN, ...
        ).collect(Collectors.toSet());

        String name = jwt.getClaimAsString("email") != null
                ? jwt.getClaimAsString("email")
                : jwt.getClaimAsString("preferred_username");

        return new JwtAuthenticationToken(jwt, authorities, name);
    }

    private Collection<GrantedAuthority> realmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null || !realmAccess.containsKey("roles")) {
            return List.of();
        }
        @SuppressWarnings("unchecked")
        Collection<String> roles = (Collection<String>) realmAccess.get("roles");
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toSet());
    }
}
cd