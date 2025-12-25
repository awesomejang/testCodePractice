package com.liar.mca.domain.investigator.controller;

import com.liar.mca.domain.investigator.dto.InvestigatorRequestDto;
import com.liar.mca.domain.investigator.dto.InvestigatorResponseDto;
import com.liar.mca.domain.investigator.service.InvestigatorService;
import com.liar.mca.dto.ComResponseDto;
import com.liar.mca.global.security.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import com.liar.mca.global.dto.PageResponseDto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import jakarta.servlet.http.HttpServletResponse;

@Tag(name = "조사관 관리", description = "조사관 등록, 수정, 조회 및 프로필 파일 관리 API")
@RequestMapping("/api/v1/investigator")
@RequiredArgsConstructor
@RestController
public class InvestigatorController {
    private final InvestigatorService investigatorService;

    @Operation(
        summary = "조사관 등록",
        description = "새로운 조사관을 등록합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ComResponseDto<InvestigatorResponseDto.DetailDto>> createInvestigator(
            // SpecialtiesRequestDto.CreateDto
            @Valid @RequestBody InvestigatorRequestDto.InvestigatorCreateDto investigatorCreateDto,
            @AuthenticationPrincipal AppUserDetails principal) {
        InvestigatorResponseDto.DetailDto response = investigatorService.createInvestigator(investigatorCreateDto, principal);

        return ResponseEntity.ok(ComResponseDto.success(response));
    }

    @Operation(
        summary = "조사관 정보 수정",
        description = "기존 조사관의 정보를 수정합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PutMapping("/{idx}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ComResponseDto<InvestigatorResponseDto.DetailDto>> updateInvestigator(
            @Parameter(description = "수정할 조사관의 회원 ID") @PathVariable Long idx,
            @Valid @RequestBody InvestigatorRequestDto.InvestigatorUpdateDto investigatorUpdateDto,
            @AuthenticationPrincipal AppUserDetails principal) {
        InvestigatorResponseDto.DetailDto response = investigatorService.updateInvestigator(idx, investigatorUpdateDto, principal);

        return ResponseEntity.ok(ComResponseDto.success(response));
    }

    @Operation(
        summary = "조사관 프로필 파일 업로드",
        description = "조사관 프로필 이미지를 업로드합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PostMapping("/profile/files")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ComResponseDto<List<InvestigatorResponseDto.FileUploadDto>>> uploadProfileFiles(
            @Parameter(description = "업로드할 프로필 이미지 파일") @RequestPart("file") MultipartFile file
    ) {
        MultipartFile[] fileArray = {file};

        return ResponseEntity.ok(ComResponseDto.success(investigatorService.saveProfileFile(fileArray)));
    }

    @Operation(
        summary = "조사관 프로필 파일 다운로드",
        description = "조사관 프로필 이미지를 다운로드합니다."
    )
    @GetMapping("/profile/files/{fileIdx}/download")
    @PreAuthorize("permitAll()")
    public void downloadProfileFile(
            @Parameter(description = "다운로드할 파일의 ID") @PathVariable Long fileIdx,
            HttpServletResponse response
    ) {
        investigatorService.downloadProfileFile(fileIdx, response);
    }

    @Operation(
        summary = "가능한 조사관 목록 조회",
        description = "전문분야별로 필터링하여 활성화된 조사관 목록을 페이징으로 조회합니다."
    )
    @GetMapping("")
    @PreAuthorize("permitAll()")
    public ResponseEntity<ComResponseDto<PageResponseDto<InvestigatorResponseDto.AvailableInvestigatorDto>>> getAvailableInvestigators(
            @Parameter(description = "전문분야 ID (선택사항)") @RequestParam(required = false) Long specialtyIdx,
            @PageableDefault(size = 20) Pageable pageable) {

        PageResponseDto<InvestigatorResponseDto.AvailableInvestigatorDto> response =
                investigatorService.findAvailableInvestigators(specialtyIdx, pageable);

        return ResponseEntity.ok(ComResponseDto.success(response));
    }
}
