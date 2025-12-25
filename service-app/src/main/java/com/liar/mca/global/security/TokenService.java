package com.liar.mca.global.security;

import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {
    private final RedisService redisService;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthJwtProperties authJwtProperties;

    private static final String REFRESH_TOKEN_PREFIX = "refresh_token";

    public String generateAccessToken(Long memberIdx) {
        return jwtTokenProvider.generateToken(memberIdx);
    }

    public String generateRefreshToken(Long memberIdx) {
        String refreshToken = jwtTokenProvider.generateRefreshToken(memberIdx);
        String key = redisService.createKey(REFRESH_TOKEN_PREFIX, memberIdx.toString());

        Duration ttl = Duration.ofDays(authJwtProperties.getRefreshExpiryInDays());
        redisService.setString(key, refreshToken, ttl);

        log.debug("Refresh token generated and stored for member: {}", memberIdx);

        return refreshToken;
    }



    public TokenPair generateTokenPair(Long memberIdx) {
        String accessToken = generateAccessToken(memberIdx);
        String refreshToken = generateRefreshToken(memberIdx);

        return TokenPair.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public boolean isValidRefreshToken(String refreshToken, Long memberIdx) {
        try {
            Long tokenMemberIdx = jwtTokenProvider.getMemberIdxFromToken(refreshToken);
            if (!tokenMemberIdx.equals(memberIdx)) {
                return false;
            }

            String key = redisService.createKey(REFRESH_TOKEN_PREFIX, memberIdx.toString());
            String storedToken = redisService.getString(key);

            return refreshToken.equals(storedToken);
        } catch (Exception e) {
            log.warn("Invalid refresh token for member: {}", memberIdx, e);
            return false;
        }
    }

    public TokenPair refreshTokens(String refreshToken) {
        Long memberIdx = jwtTokenProvider.getMemberIdxFromToken(refreshToken);
        Long tokenMemberIdx = jwtTokenProvider.getMemberIdxFromToken(refreshToken);

        if (!tokenMemberIdx.equals(memberIdx)) {
            throw new RestBadRequestException("리프레시 토큰의 멤버 정보가 일치하지 않습니다.");
        }

        if (!isValidRefreshToken(refreshToken, memberIdx)) {
            throw new RestBadRequestException("유효하지 않은 리프레시 토큰입니다.");
        }

        return generateTokenPair(memberIdx);
    }

    public void revokeRefreshToken(Long memberIdx) {
        String key = redisService.createKey(REFRESH_TOKEN_PREFIX, memberIdx.toString());
        boolean deleted = redisService.delete(key);

        if (deleted) {
            log.debug("Refresh token revoked for member: {}", memberIdx);
        } else {
            log.warn("No refresh token found to revoke for member: {}", memberIdx);
        }
    }

    public void revokeAllTokens(Long memberIdx) {
        revokeRefreshToken(memberIdx);
    }
}