package com.example.vehicleregulationproject.identity;

import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Lab 6 Advanced: access + refresh tokens. Starts only the identity module (+ JPA, security).
 * Uses the seeded admin (admin@vros.local / admin123). Needs the dev PostgreSQL database.
 */
@ApplicationModuleTest
@AutoConfigureMockMvc
class TokenLifecycleTests {

    @Autowired
    MockMvc mvc;

    @Test
    void loginIssuesAShortLivedAccessTokenWithRolesAndARefreshToken() throws Exception {
        String body = login();

        String accessToken = JsonPath.read(body, "$.accessToken");
        String refreshToken = JsonPath.read(body, "$.refreshToken");
        Integer expiresIn = JsonPath.read(body, "$.expiresIn");

        JWTClaimsSet claims = SignedJWT.parse(accessToken).getJWTClaimsSet();
        assertThat(claims.getIssuer()).isEqualTo("vros-api");
        assertThat(claims.getSubject()).isEqualTo("admin@vros.local");
        assertThat(claims.getStringListClaim("roles")).isEqualTo(List.of("ADMIN"));
        long lifetime = Duration.between(claims.getIssueTime().toInstant(), claims.getExpirationTime().toInstant()).toSeconds();
        assertThat(lifetime).isEqualTo(15 * 60);
        assertThat(expiresIn).isEqualTo(15 * 60);

        assertThat(refreshToken).isNotBlank();
        assertThat(refreshToken.split("\\.")).hasSize(1); // opaque random string, NOT a JWT
    }

    @Test
    void refreshRotatesTheRefreshTokenAndTheOldOneStopsWorking() throws Exception {
        String firstRefresh = JsonPath.read(login(), "$.refreshToken");

        String refreshed = refresh(firstRefresh).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String secondRefresh = JsonPath.read(refreshed, "$.refreshToken");
        assertThat(secondRefresh).isNotEqualTo(firstRefresh);

        refresh(firstRefresh).andExpect(status().isUnauthorized());  // reuse of a rotated token
        refresh(secondRefresh).andExpect(status().isOk());           // the new one works (once)
    }

    @Test
    void logoutRevokesTheRefreshToken() throws Exception {
        String body = login();
        String accessToken = JsonPath.read(body, "$.accessToken");
        String refreshToken = JsonPath.read(body, "$.refreshToken");

        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());

        refresh(refreshToken).andExpect(status().isUnauthorized());
    }

    @Test
    void aForgedTokenIsRejectedEvenInDev() throws Exception {
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer not.a.realtoken"))
                .andExpect(status().isUnauthorized());
    }

    private String login() throws Exception {
        return mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@vros.local\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private ResultActions refresh(String refreshToken) throws Exception {
        return mvc.perform(post("/api/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refreshToken + "\"}"));
    }
}
