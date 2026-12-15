package com.patrachar.security;

import com.patrachar.config.AppProperties;
import com.patrachar.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JwtService {

    private static final String CLAIM_USER_NAME = "userName";
    private static final String CLAIM_TOKEN_TYPE = "tokenType";
    private static final String CLAIM_ROLE = "role";
    private static final String TOKEN_TYPE_USER = "USER";
    private static final String TOKEN_TYPE_ADMIN = "ADMIN";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final AppProperties appProperties;
    private SecretKey signingKey;

    @PostConstruct
    void initKey() {
        byte[] keyBytes = appProperties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateUserToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + appProperties.getJwt().getUserExpirationMs());

        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim(CLAIM_USER_NAME, user.getUserName())
                .claim(CLAIM_TOKEN_TYPE, TOKEN_TYPE_USER)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public String generateAdminToken() {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + appProperties.getJwt().getAdminExpirationMs());

        return Jwts.builder()
                .subject("admin")
                .claim(CLAIM_ROLE, ROLE_ADMIN)
                .claim(CLAIM_TOKEN_TYPE, TOKEN_TYPE_ADMIN)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public Optional<UserPrincipal> extractUserPrincipal(String token) {
        try {
            Claims claims = parseClaims(token);
            if (!TOKEN_TYPE_USER.equals(claims.get(CLAIM_TOKEN_TYPE, String.class))) {
                return Optional.empty();
            }

            Long userId = Long.parseLong(claims.getSubject());
            String userName = claims.get(CLAIM_USER_NAME, String.class);
            if (userName == null || userName.isBlank()) {
                return Optional.empty();
            }

            return Optional.of(new UserPrincipal(userId, userName));
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public boolean isValidAdminToken(String token) {
        try {
            Claims claims = parseClaims(token);
            return TOKEN_TYPE_ADMIN.equals(claims.get(CLAIM_TOKEN_TYPE, String.class))
                    && ROLE_ADMIN.equals(claims.get(CLAIM_ROLE, String.class));
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
