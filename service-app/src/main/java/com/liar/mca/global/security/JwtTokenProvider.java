package com.liar.mca.global.security;

import com.liar.mca.exception.RestBadRequestException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

@Component
public class JwtTokenProvider {
    private final AuthJwtProperties authJwtProperties;
    private final SecretKey key;

    public JwtTokenProvider(AuthJwtProperties authJwtProperties) {
        this.authJwtProperties = authJwtProperties;
        this.key = Keys.hmacShaKeyFor(authJwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long memberIdx) {
        Date iat = new Date();
        Date exp = new Date(iat.getTime() + authJwtProperties.getAccessTokenExpiryInMs());

        return Jwts.builder()
                .subject(memberIdx.toString())
                .issuedAt(iat)
                .expiration(exp)
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(Long memberIdx) {
        Date iat = new Date();
        Date exp = new Date(iat.getTime() + (authJwtProperties.getRefreshExpiryInDays() * 24L * 60 * 60 * 1000));

        return Jwts.builder()
                .subject(memberIdx.toString())
                .issuedAt(iat)
                .expiration(exp)
                .signWith(key)
                .compact();
    }

    public Long getMemberIdxFromToken(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            return Long.parseLong(claims.getSubject());
        } catch (SignatureException | MalformedJwtException | UnsupportedJwtException exception) {
            throw new UsernameNotFoundException("유효하지 않은 토큰입니다.");
        } catch (ExpiredJwtException e) {
            throw new UsernameNotFoundException("만료된 토큰입니다.");
        }
    }

    public Optional<String> getBearerToken(HttpServletRequest request) {
        return getAuthorizationHeaderValue(request, authJwtProperties.getType());
    }

    public Optional<String> getAuthorizationHeaderValue(HttpServletRequest request, @Nullable String prefix) {
        String authorization = request.getHeader("Authorization");

        if (!StringUtils.hasText(authorization)) {
            return Optional.empty();
        }

        if (StringUtils.hasText(prefix)) {
            String tempPrefix = prefix + " ";

            if (authorization.startsWith(tempPrefix)) {
                return Optional.of(authorization.substring(tempPrefix.length()));
            } else {
                return Optional.empty();
            }
        } else {
            return Optional.of(authorization);
        }
    }
}
