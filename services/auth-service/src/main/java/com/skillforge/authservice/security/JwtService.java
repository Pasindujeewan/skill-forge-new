package com.skillforge.authservice.security;

import com.skillforge.authservice.dto.TokenValidationResponse;
import com.skillforge.authservice.entity.AuthAccount;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;

    @Value("${security.jwt.issuer}")
    private String issuer;

    @Value("${security.jwt.expiration}")
    private long expiration;

    public JwtService(
            JwtEncoder jwtEncoder,
            JwtDecoder jwtDecoder
    ) {
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
    }

    public String generateAccessToken(
            AuthAccount account
    ) {

        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expiration);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(account.getId().toString())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("email", account.getEmail())
                .claim("username", account.getUsername())
                .build();

        return jwtEncoder
                .encode(
                        JwtEncoderParameters.from(claims)
                )
                .getTokenValue();
    }

    public TokenValidationResponse validateToken(
            String token
    ) {

        try {
            Jwt jwt = jwtDecoder.decode(token);

            UUID accountId = UUID.fromString(
                    jwt.getSubject()
            );

            String email = jwt.getClaimAsString("email");

            String username = jwt.getClaimAsString("username");

            Instant expiresAt = jwt.getExpiresAt();

            return new TokenValidationResponse(
                    true,
                    accountId,
                    email,
                    username,
                    expiresAt
            );

        } catch (JwtException | IllegalArgumentException exception) {

            return new TokenValidationResponse(
                    false,
                    null,
                    null,
                    null,
                    null
            );
        }
    }

    public long getExpiration() {
        return expiration;
    }
}
