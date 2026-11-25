package com.example.vehicleregulationproject.identity.internal;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * Issues and verifies VROS's OWN access tokens (the ones returned by POST /api/auth/login).
 *
 * An access token is a JWT: three Base64 parts "header.payload.signature".
 *   payload (claims): iss = "vros-api" (who issued it), sub = user e-mail (who it is about),
 *                     roles = ["ADMIN"], iat = issued at, exp = expires at
 *   signature: HMAC-SHA256 over header+payload with a secret only this server knows,
 *              so nobody can change the roles or the expiry without breaking the signature.
 *
 * The token is SELF-CONTAINED: the server checks signature + expiry and trusts the claims
 * without a database lookup. The price: it cannot be revoked before it expires.
 * That is why it lives only 15 minutes; the long-lived refresh token (stored in the DB,
 * revocable) is used to get new ones.
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final String issuer;
    private final Duration accessTokenTtl;

    public JwtService(@Value("${application.security.jwt.secret-key}") String base64Secret,
                      @Value("${vros.security.jwt.issuer}") String issuer,
                      @Value("${vros.security.jwt.access-token-ttl}") String accessTokenTtl) {
        this.key = new SecretKeySpec(Decoders.BASE64.decode(base64Secret), "HmacSHA256");
        this.issuer = issuer;
        this.accessTokenTtl = Duration.parse(accessTokenTtl); // ISO-8601, e.g. PT15M = 15 minutes
    }

    public String generateAccessToken(UserDetails user) {
        Instant now = Instant.now();
        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replaceFirst("^ROLE_", ""))
                .toList();

        return Jwts.builder()
                .setIssuer(issuer)
                .setSubject(user.getUsername())
                .claim("roles", roles)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(accessTokenTtl)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /** Verifier for our own tokens: checks the HS256 signature, expiry and that iss == "vros-api". */
    public JwtDecoder decoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));
        return decoder;
    }

    public String issuer() {
        return issuer;
    }

    public long accessTokenTtlSeconds() {
        return accessTokenTtl.toSeconds();
    }
}
