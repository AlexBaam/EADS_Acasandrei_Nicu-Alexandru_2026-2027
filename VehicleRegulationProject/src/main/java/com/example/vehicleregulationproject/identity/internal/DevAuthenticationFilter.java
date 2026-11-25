package com.example.vehicleregulationproject.identity.internal;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * DEV PROFILE ONLY.
 * If a request arrives without a (valid) token, log it in as a fake ADMIN.
 * This makes the dev profile bypass BOTH security layers:
 *  - URL security (already permitAll in dev)
 *  - method security (@PreAuthorize), which permitAll does NOT switch off.
 * If a real JWT is sent (own or Keycloak), the resource server filter runs first and that real user is kept,
 * so you can still test role rules in dev by sending a token.
 */
public class DevAuthenticationFilter extends OncePerRequestFilter {

    private final String devUsername;

    public DevAuthenticationFilter(String devUsername) {
        this.devUsername = devUsername;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            var devAdmin = new UsernamePasswordAuthenticationToken(
                    devUsername,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
            );
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(devAdmin);
            SecurityContextHolder.setContext(context);
        }

        filterChain.doFilter(request, response);
    }
}
