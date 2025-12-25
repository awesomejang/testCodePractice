package com.liar.mca.domain.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class RefreshTokenRequestDto {

    @Schema(description = "리프레시 토큰",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "리프레시 토큰을 입력해주세요.")
    private String refreshToken;
}