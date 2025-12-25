package com.liar.mca.domain.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "인증 토큰 응답 DTO")
@Getter
@Builder
public class TokenResponseDto {
    @Schema(description = "회원 ID", example = "1")
    private final Long memberIdx;

    @Schema(description = "액세스 토큰", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private final String accessToken;

    @Schema(description = "리프레시 토큰", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private final String refreshToken;

    @Schema(description = "토큰 타입", example = "Bearer")
    private final String tokenType;

    public static TokenResponseDto of(Long memberIdx, String accessToken, String refreshToken) {
        return TokenResponseDto.builder()
                .memberIdx(memberIdx)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();
    }
}