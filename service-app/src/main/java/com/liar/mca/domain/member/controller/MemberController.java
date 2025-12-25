package com.liar.mca.domain.member.controller;

import com.liar.mca.domain.Member;
import com.liar.mca.domain.member.dto.MemberRequestDto;
import com.liar.mca.domain.member.dto.MemberResponseDto;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import com.liar.mca.domain.member.service.MemberService;
import com.liar.mca.dto.ComResponseDto;
import com.liar.mca.global.security.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "회원 관리", description = "회원 정보 조회, 수정, 삭제 관련 API")
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/v1/member")
@RestController
public class MemberController {
    private final MemberService memberService;

    @Operation(
        summary = "회원 삭제",
        description = "특정 회원을 삭제합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PreAuthorize("hasAnyRole('ADMIN')")
    @DeleteMapping("/{idx}")
    public ResponseEntity<ComResponseDto<MemberRequestDto.Dto>> deleteMember(
            @Parameter(description = "삭제할 회원 ID") @PathVariable Long idx,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        log.info("deleteMember called with idx: {}", idx);
        Member member = memberService.deleteMember(idx);
        MemberRequestDto.Dto dto = MemberRequestDto.Dto.builder()
                .memberIdx(member.getIdx())
                .build();

        return ResponseEntity.ok(ComResponseDto.success(dto));
    }

    @Operation(
        summary = "내 정보 조회",
        description = "현재 로그인한 사용자의 상세 정보를 조회합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN', 'INVESTIGATOR', 'CLIENT')")
    public ResponseEntity<ComResponseDto<MemberResponseDto.MyInfoDto>> getMyInfo(
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        MemberResponseDto.MyInfoDto myInfo = memberService.getMyInfo(principal.getIdx());

        return ResponseEntity.ok(ComResponseDto.success(myInfo));
    }

    @Operation(
        summary = "회원 상태 변경",
        description = "특정 회원의 상태를 변경합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PatchMapping("/{idx}/status")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ComResponseDto<MemberRequestDto.Dto>> updateMemberStatus(
            @Parameter(description = "상태를 변경할 회원 ID") @PathVariable Long idx,
            @Valid @RequestBody MemberRequestDto.UpdateStatusDto updateStatusDto,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        Member member = memberService.updateMemberStatus(idx, updateStatusDto.getStatus(), principal);

        MemberRequestDto.Dto dto = MemberRequestDto.Dto.builder()
                .memberIdx(member.getIdx())
                .build();

        return ResponseEntity.ok(ComResponseDto.success(dto));
    }
}
