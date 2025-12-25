package com.liar.mca.domain.specialties.service;

import com.liar.mca.domain.Member;
import com.liar.mca.domain.Specialties;
import com.liar.mca.domain.specialties.dto.SpecialtiesRequestDto;
import com.liar.mca.domain.specialties.dto.SpecialtiesResponseDto;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.exception.RestForbiddenException;
import com.liar.mca.global.dto.PageResponseDto;
import com.liar.mca.global.security.AppUserDetails;
import com.liar.mca.service.InvestigatorSpecialtiesDomainService;
import com.liar.mca.service.MemberDomainService;
import com.liar.mca.service.SpecialtiesDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpecialtiesService {
    private final SpecialtiesDomainService specialtiesDomainService;
    private final MemberDomainService memberDomainService;
    private final InvestigatorSpecialtiesDomainService investigatorSpecialtiesDomainService;

    @Transactional
    public SpecialtiesResponseDto.DetailDto createSpecialties(SpecialtiesRequestDto.CreateDto createDto, AppUserDetails principal) {
        validateAdminAccess(principal);

        // 중복 이름 체크
        specialtiesDomainService.findByNameAndActive(createDto.getName())
                .ifPresent(existing -> {
                    throw new RestBadRequestException("이미 존재하는 전문 분야명입니다.");
                });

        Specialties specialties = Specialties.builder()
                .name(createDto.getName())
                .description(createDto.getDescription())
                .isActive(true)
                .build();

        specialtiesDomainService.save(specialties);

        return toDetailDto(specialties);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<SpecialtiesResponseDto.PageDto> findSpecialtiesForPage(SpecialtiesRequestDto.SpecialtiesSearchDto searchDto, Pageable pageable, AppUserDetails principal) {
        validateAdminAccess(principal);

        Page<Specialties> specialtiesPage = specialtiesDomainService.findAllForPageWithSearch(searchDto.getName(), pageable);
        return new PageResponseDto<>(specialtiesPage.map(this::toPageDto));
    }

    @Transactional(readOnly = true)
    public List<SpecialtiesResponseDto.SimpleDto> findActiveSpecialties() {
        List<Specialties> activeSpecialties = specialtiesDomainService.findAllActiveAndNotDeleted();
        return activeSpecialties.stream()
                .map(this::toSimpleDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public SpecialtiesResponseDto.DetailDto findSpecialtiesDetail(Long specialtiesIdx, AppUserDetails principal) {
        validateAdminAccess(principal);

        Specialties specialties = specialtiesDomainService.findByIdOrThrow(specialtiesIdx);
        return toDetailDto(specialties);
    }

    @Transactional
    public SpecialtiesResponseDto.DetailDto updateSpecialties(Long specialtiesIdx, SpecialtiesRequestDto.UpdateDto updateDto, AppUserDetails principal) {
        validateAdminAccess(principal);

        Specialties specialties = specialtiesDomainService.findByIdOrThrow(specialtiesIdx);

        // 다른 전문 분야에서 같은 이름 사용 중인지 체크
        specialtiesDomainService.findByNameAndActive(updateDto.getName())
                .ifPresent(existing -> {
                    if (!existing.getIdx().equals(specialtiesIdx)) {
                        throw new RestBadRequestException("이미 존재하는 전문 분야명입니다.");
                    }
                });

        specialties.updateInfo(updateDto.getName(), updateDto.getDescription(), updateDto.getHasActive());
        specialtiesDomainService.save(specialties);

        return toDetailDto(specialties);
    }

    @Transactional
    public void deleteSpecialties(Long specialtiesIdx, AppUserDetails principal) {
        validateAdminAccess(principal);

        Specialties specialties = specialtiesDomainService.findByIdOrThrow(specialtiesIdx);

        // 관련된 InvestigatorSpecialties 먼저 삭제 처리
        investigatorSpecialtiesDomainService.deleteBySpecialty(specialties);

        // Specialties 삭제 처리 (isActive = false, isDeleted = true, deletedAt 설정)
        specialties.delete();
        specialtiesDomainService.save(specialties);
    }

    private void validateAdminAccess(AppUserDetails principal) {
        Member member = memberDomainService.findByIdxOrThrow(principal.getIdx());
        if (!member.isAdmin()) {
            throw new RestForbiddenException("관리자만 접근할 수 있습니다.");
        }
    }

    private SpecialtiesResponseDto.PageDto toPageDto(Specialties specialties) {
        return SpecialtiesResponseDto.PageDto.builder()
                .specialtiesIdx(specialties.getIdx())
                .name(specialties.getName())
                .description(specialties.getDescription())
                .isActive(specialties.isActive())
                .createdAt(specialties.getCreatedAt())
                .updatedAt(specialties.getUpdatedAt())
                .build();
    }

    private SpecialtiesResponseDto.DetailDto toDetailDto(Specialties specialties) {
        return SpecialtiesResponseDto.DetailDto.builder()
                .specialtiesIdx(specialties.getIdx())
                .name(specialties.getName())
                .description(specialties.getDescription())
                .isActive(specialties.isActive())
                .createdAt(specialties.getCreatedAt())
                .updatedAt(specialties.getUpdatedAt())
                .build();
    }

    private SpecialtiesResponseDto.SimpleDto toSimpleDto(Specialties specialties) {
        return SpecialtiesResponseDto.SimpleDto.builder()
                .specialtiesIdx(specialties.getIdx())
                .name(specialties.getName())
                .build();
    }
}