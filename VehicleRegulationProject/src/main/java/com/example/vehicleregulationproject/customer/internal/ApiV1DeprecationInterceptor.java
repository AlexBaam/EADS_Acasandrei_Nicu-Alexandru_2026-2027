package com.example.vehicleregulationproject.customer.internal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Tells every v1 client, on every response, that v1 is going away – in a machine-readable way:
 *
 *   Deprecation: @1796083200                       (RFC 9745: deprecated since this moment, Unix seconds)
 *   Sunset: Wed, 30 Jun 2027 23:59:59 GMT          (RFC 8594: after this date v1 stops working)
 *   Link: <.../api/v2/customers/{id}>; rel="successor-version"   (where to go instead)
 *
 * Clients, API gateways and monitoring tools can detect these headers automatically.
 * It also logs every v1 call, so we can see who still uses v1 before switching it off.
 */
@Component
public class ApiV1DeprecationInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(ApiV1DeprecationInterceptor.class);

    private final String deprecationHeader;
    private final String sunsetHeader;

    public ApiV1DeprecationInterceptor(@Value("${vros.api.v1.deprecated-at}") String deprecatedAtIso,
                                       @Value("${vros.api.v1.sunset-at}") String sunsetAtIso) {
        Instant deprecatedAt = Instant.parse(deprecatedAtIso);
        Instant sunsetAt = Instant.parse(sunsetAtIso);
        this.deprecationHeader = "@" + deprecatedAt.getEpochSecond();
        this.sunsetHeader = DateTimeFormatter.RFC_1123_DATE_TIME.format(sunsetAt.atOffset(ZoneOffset.UTC));
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        String successor = request.getRequestURI().replaceFirst("/api/v1/", "/api/v2/");

        response.setHeader("Deprecation", deprecationHeader);
        response.setHeader("Sunset", sunsetHeader);
        response.addHeader("Link", "<" + successor + ">; rel=\"successor-version\"");

        log.info("Deprecated API v1 call: {} {} (user-agent: {})",
                request.getMethod(), request.getRequestURI(), request.getHeader("User-Agent"));
        return true;
    }
}
