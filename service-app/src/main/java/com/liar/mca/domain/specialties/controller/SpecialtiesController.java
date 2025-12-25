package com.liar.mca.domain.specialties.controller;

import com.liar.mca.domain.specialties.dto.SpecialtiesRequestDto;
import com.liar.mca.domain.specialties.dto.SpecialtiesResponseDto;
import com.liar.mca.domain.specialties.service.SpecialtiesService;

import java.util.List;
import com.liar.mca.dto.ComResponseDto;
import com.liar.mca.global.dto.PageResponseDto;
import com.liar.mca.global.security.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "전문분야 관리", description = "조사관 전문분야 등록, 수정, 삭제 및 조회 관련 API")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN')")
@RestController
@RequestMapping("/api/v1/specialties")
public class SpecialtiesController {
    private final SpecialtiesService specialtiesService;

    @Operation(
        summary = "전문분야 등록",
        description = "새로운 조사관 전문분야를 등록합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PostMapping
    public ResponseEntity<ComResponseDto<SpecialtiesResponseDto.DetailDto>> createSpecialties(
            @Valid @RequestBody SpecialtiesRequestDto.CreateDto createDto,
            @AuthenticationPrincipal AppUserDetails principal) {
        SpecialtiesResponseDto.DetailDto detailDto = specialtiesService.createSpecialties(createDto, principal);

        return ResponseEntity.ok(ComResponseDto.success(detailDto));
    }

    @Operation(
        summary = "전문분야 목록 조회 (페이징)",
        description = "전문분야 목록을 검색 조건과 함께 페이징으로 조회합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping
    public ResponseEntity<ComResponseDto<PageResponseDto<SpecialtiesResponseDto.PageDto>>> getSpecialtiesForPage(
            @RequestBody SpecialtiesRequestDto.SpecialtiesSearchDto searchDto,
            @PageableDefault(size = 10, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal AppUserDetails principal) {
        PageResponseDto<SpecialtiesResponseDto.PageDto> pageDto = specialtiesService.findSpecialtiesForPage(searchDto, pageable, principal);

        return ResponseEntity.ok(ComResponseDto.success(pageDto));
    }

    @Operation(
        summary = "전문분야 상세 조회",
        description = "특정 전문분야의 상세 정보를 조회합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping("/{idx}")
    public ResponseEntity<ComResponseDto<SpecialtiesResponseDto.DetailDto>> getSpecialtiesDetail(
            @Parameter(description = "조회할 전문분야 ID") @PathVariable Long idx,
            @AuthenticationPrincipal AppUserDetails principal) {
        SpecialtiesResponseDto.DetailDto detailDto = specialtiesService.findSpecialtiesDetail(idx, principal);

        return ResponseEntity.ok(ComResponseDto.success(detailDto));
    }

    @Operation(
        summary = "전문분야 정보 수정",
        description = "기존 전문분야의 정보를 수정합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PutMapping("/{idx}")
    public ResponseEntity<ComResponseDto<SpecialtiesResponseDto.DetailDto>> updateSpecialties(
            @Parameter(description = "수정할 전문분야 ID") @PathVariable Long idx,
            @Valid @RequestBody SpecialtiesRequestDto.UpdateDto updateDto,
            @AuthenticationPrincipal AppUserDetails principal) {
        SpecialtiesResponseDto.DetailDto detailDto = specialtiesService.updateSpecialties(idx, updateDto, principal);

        return ResponseEntity.ok(ComResponseDto.success(detailDto));
    }

    @Operation(
        summary = "전문분야 삭제",
        description = "특정 전문분야를 삭제합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @DeleteMapping("/{idx}")
    public ResponseEntity<ComResponseDto<Void>> deleteSpecialties(
            @Parameter(description = "삭제할 전문분야 ID") @PathVariable Long idx,
            @AuthenticationPrincipal AppUserDetails principal) {
        specialtiesService.deleteSpecialties(idx, principal);

        return ResponseEntity.ok(ComResponseDto.success(null));
    }

    @Operation(
        summary = "활성화된 전문분야 목록 조회",
        description = "활성화된 모든 전문분야의 간단한 정보를 조회합니다."
    )
    @GetMapping("/active")
    public ResponseEntity<ComResponseDto<List<SpecialtiesResponseDto.SimpleDto>>> getActiveSpecialties() {
        List<SpecialtiesResponseDto.SimpleDto> activeSpecialties = specialtiesService.findActiveSpecialties();
        return ResponseEntity.ok(ComResponseDto.success(activeSpecialties));
    }
}