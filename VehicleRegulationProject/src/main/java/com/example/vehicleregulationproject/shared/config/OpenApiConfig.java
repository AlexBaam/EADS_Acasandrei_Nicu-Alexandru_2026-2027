package com.example.vehicleregulationproject.shared.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.OAuthFlow;
import io.swagger.v3.oas.annotations.security.OAuthFlows;
import io.swagger.v3.oas.annotations.security.OAuthScope;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
// Swagger UI sends the token of whichever scheme you "Authorize" with
@OpenAPIDefinition(security = {@SecurityRequirement(name = "BearerAuth"), @SecurityRequirement(name = "Keycloak")})
@SecurityScheme(
        name = "BearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Option 1: paste an accessToken from POST /api/auth/login (VROS's own login)."
)
@SecurityScheme(
        name = "Keycloak",
        type = SecuritySchemeType.OAUTH2,
        description = "Option 2: log in through Keycloak (OpenID Connect, Authorization Code flow with PKCE). "
                + "Client id: vros-swagger. Users: admin / driver / customer (see docs/SECURITY.md).",
        flows = @OAuthFlows(authorizationCode = @OAuthFlow(
                authorizationUrl = "${vros.security.keycloak.issuer-uri}/protocol/openid-connect/auth",
                tokenUrl = "${vros.security.keycloak.issuer-uri}/protocol/openid-connect/token",
                scopes = {@OAuthScope(name = "openid", description = "OpenID Connect login"),
                          @OAuthScope(name = "email", description = "e-mail claim (VROS identifies users by e-mail)")}
        ))
)
public class OpenApiConfig {

        @Bean
        public GroupedOpenApi generalApi() {
                return GroupedOpenApi.builder()
                        .group("0. General")
                        .pathsToMatch("/api/**")
                        .addOpenApiCustomizer(openApi -> openApi.info(new Info()
                                .title("Vehicle Regulation API")
                                .version("None")
                                .description("Everything Else")
                        ))
                        .build();
        }

        @Bean
        public GroupedOpenApi v1Api() {
                return GroupedOpenApi.builder()
                        .group("1. v1-legacy")
                        .pathsToMatch("/api/v1/**")
                        .addOpenApiCustomizer(openApi -> openApi.info(new Info()
                                .title("Vehicle Regulation API (v1)")
                                .version("1.0")
                                .description("Legacy API endpoints. **DEPRECATED** since 1 Dec 2026, **sunset 30 Jun 2027**. "
                                        + "Every response carries Deprecation, Sunset and Link (successor-version) headers. "
                                        + "See docs/API_VERSIONING.md for the migration guide.")
                        ))
                        .build();
        }

        @Bean
        public GroupedOpenApi v2Api() {
                return GroupedOpenApi.builder()
                        .group("2. v2-current")
                        .pathsToMatch("/api/v2/**")
                        .addOpenApiCustomizer(openApi -> openApi.info(new Info()
                                .title("Vehicle Regulation API (v2)")
                                .version("2.0")
                                .description("Current production-ready API endpoints with upgraded schema and HATEOAS support.")
                        ))
                        .build();
        }
}