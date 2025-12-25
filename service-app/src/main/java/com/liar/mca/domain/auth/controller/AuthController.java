package com.liar.mca.domain.auth.controller;

import com.liar.mca.domain.auth.dto.LoginRequestDto;
import com.liar.mca.domain.auth.dto.RefreshTokenRequestDto;
import com.liar.mca.domain.auth.dto.SignupRequestDto;
import com.liar.mca.domain.auth.dto.TokenResponseDto;
import com.liar.mca.domain.auth.service.AuthService;
import com.liar.mca.dto.ComResponseDto;
import com.liar.mca.global.security.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "인증", description = "사용자 인증 관련 API")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @Operation(summary = "회원가입", description = "새로운 사용자 계정을 생성합니다.")
    @PostMapping("/signup")
    public ResponseEntity<ComResponseDto<TokenResponseDto>> signup(@Valid @RequestBody SignupRequestDto request) {
        TokenResponseDto response = authService.signup(request);
        return ResponseEntity.ok(ComResponseDto.success(response));
    }

    @Operation(summary = "로그인", description = "사용자 로그인을 처리합니다.")
    @PostMapping("/login")
    public ResponseEntity<ComResponseDto<TokenResponseDto>> login(@Valid @RequestBody LoginRequestDto request) {
        TokenResponseDto response = authService.login(request);
        return ResponseEntity.ok(ComResponseDto.success(response));
    }

    @Operation(summary = "토큰 갱신", description = "Refresh Token을 사용하여 Access Token을 갱신합니다.")
    @PostMapping("/refresh")
    public ResponseEntity<ComResponseDto<TokenResponseDto>> refresh(@Valid @RequestBody RefreshTokenRequestDto request) {
        TokenResponseDto response = authService.refreshToken(request);
        return ResponseEntity.ok(ComResponseDto.success(response));
    }

    @Operation(summary = "로그아웃", description = "사용자 로그아웃을 처리합니다.", security = @SecurityRequirement(name = "JWT"))
    @PostMapping("/logout")
    public ResponseEntity<ComResponseDto<String>> logout(@AuthenticationPrincipal AppUserDetails userDetails) {
        authService.logout(userDetails.getIdx());
        return ResponseEntity.ok(ComResponseDto.success("로그아웃 되었습니다."));
    }
}