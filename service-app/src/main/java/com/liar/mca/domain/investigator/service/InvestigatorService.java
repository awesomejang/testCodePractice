package com.liar.mca.domain.investigator.service;

import com.liar.mca.domain.*;
import com.liar.mca.domain.investigator.dto.InvestigatorRequestDto;
import com.liar.mca.domain.investigator.dto.InvestigatorResponseDto;
import com.liar.mca.dto.ComFileDto;
import com.liar.mca.enums.investigator.InvestigatorStatus;
import com.liar.mca.enums.member.MemberRoleType;
import com.liar.mca.enums.member.MemberStatusType;
import com.liar.mca.enums.S3FIlePathType;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.exception.RestForbiddenException;
import com.liar.mca.global.security.AppUserDetails;
import com.liar.mca.global.service.FileService;
import com.liar.mca.service.InvestigatorProfileDomainService;
import com.liar.mca.service.InvestigatorProfileFileDomainService;
import com.liar.mca.service.IncidentReportFileDomainService;
import com.liar.mca.service.InvestigatorSpecialtiesDomainService;
import com.liar.mca.service.MemberDomainService;
import com.liar.mca.service.SpecialtiesDomainService;
import com.liar.mca.global.dto.PageResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class InvestigatorService {
    private final InvestigatorProfileDomainService investigatorProfileDomainService;
    private final InvestigatorSpecialtiesDomainService investigatorSpecialtiesDomainService;
    private final IncidentReportFileDomainService incidentReportFileDomainService;
    private final InvestigatorProfileFileDomainService investigatorProfileFileDomainService;
    private final MemberDomainService memberDomainService;
    private final SpecialtiesDomainService specialtiesDomainService;
    private final FileService fileService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public InvestigatorResponseDto.DetailDto createInvestigator(InvestigatorRequestDto.InvestigatorCreateDto investigatorCreateDto, AppUserDetails principal) {
        validateAdminAccess(principal);

        // 이메일 중복 체크
        Member member = memberDomainService.findByEmail(investigatorCreateDto.getEmail());
        if (member != null) {
            throw new RestBadRequestException("이미 존재하는 이메일입니다.");
        }

        // 1. Member 생성 (INVESTIGATOR 역할)
        Member investigator = Member.builder()
                .email(investigatorCreateDto.getEmail())
                .password(passwordEncoder.encode(investigatorCreateDto.getPassword()))
                .name(investigatorCreateDto.getName())
                .status(MemberStatusType.ACTIVE)
                .role(MemberRoleType.INVESTIGATOR)
                .build();
        memberDomainService.save(investigator);

        // 2. InvestigatorProfile 생성
        InvestigatorProfile investigatorProfile = InvestigatorProfile.builder()
                .member(investigator)
                .region(investigatorCreateDto.getRegion())
                .status(InvestigatorStatus.ACTIVE)
                .build();

        investigatorProfileDomainService.save(investigatorProfile);

        // 3. 전문분야 매핑 생성
        List<Long> specialtyIdxList = investigatorCreateDto.getSpecialtyIdxList();
        List<Specialties> specialties = Collections.emptyList();
        if (!specialtyIdxList.isEmpty()) {
            specialties = specialtiesDomainService.findAllByIdxAndIsActiveIsTrue(specialtyIdxList);
            investigatorSpecialtiesDomainService.createInvestigatorSpecialties(investigator, specialties);
        }

        if (investigatorCreateDto.getProfileImageFileIdx() != null) {
            InvestigatorProfileFile profileFile = investigatorProfileFileDomainService.findByIdOrThrow(investigatorCreateDto.getProfileImageFileIdx());
            profileFile.assignToProfile(investigatorProfile);
            investigatorProfileFileDomainService.save(profileFile);
        }

        return toDetailDto(investigatorProfile, specialties);
    }

    @Transactional
    public InvestigatorResponseDto.DetailDto updateInvestigator(Long investigatorIdx, InvestigatorRequestDto.InvestigatorUpdateDto investigatorUpdateDto, AppUserDetails principal) {
        validateAdminAccess(principal);

        // 1. InvestigatorProfile 조회
        Member investigator = memberDomainService.findByIdxOrThrow(investigatorIdx);
        if (!investigator.getRole().equals(MemberRoleType.INVESTIGATOR)) {
            throw new RestBadRequestException("해당 회원은 조사관이 아닙니다.");
        }

        Optional<InvestigatorProfile> investigatorProfile = investigatorProfileDomainService.findByMemberIdx(investigator.getIdx());
        InvestigatorProfile profile = investigatorProfile.orElseThrow(() -> new RestBadRequestException("조사관 프로필이 존재하지 않습니다."));

//        Member investigator = investigatorProfile.getMember();

        // 2. Member 정보 업데이트 (이름만)
        investigator.updateName(investigatorUpdateDto.getName());
        memberDomainService.save(investigator);

        // 3. InvestigatorProfile 정보 업데이트
        profile.updateRegion(investigatorUpdateDto.getRegion());
        investigatorProfileDomainService.save(profile);

        // 4. 전문분야 업데이트
        List<Specialties> newSpecialties = Collections.emptyList();
        if (investigatorUpdateDto.getSpecialtyIdxList() != null && !investigatorUpdateDto.getSpecialtyIdxList().isEmpty()) {
            newSpecialties = specialtiesDomainService.findAllByIdxAndIsActiveIsTrue(investigatorUpdateDto.getSpecialtyIdxList());
            investigatorSpecialtiesDomainService.updateInvestigatorSpecialties(investigator, newSpecialties);
        } else {
            // 전문분야 목록이 비어있으면 기존 전문분야 모두 삭제
            investigatorSpecialtiesDomainService.updateInvestigatorSpecialties(investigator, Collections.emptyList());
        }

        // 5. 프로필 이미지 업데이트 (선택적)
        if (investigatorUpdateDto.getProfileImageFileIdx() != null) {
            // 기존 프로필 이미지가 있다면 연결 해제
            List<InvestigatorProfileFile> existingFiles = investigatorProfileFileDomainService.findOptByInvestigatorProfileIdx(profile.getIdx());
            for (InvestigatorProfileFile existingFile : existingFiles) {
                if (!existingFile.getIsDeleted()) {
                    existingFile.unassignFromProfile();
                    investigatorProfileFileDomainService.save(existingFile);
                }
            }

            // 새로운 프로필 이미지 연결
            InvestigatorProfileFile profileFile = investigatorProfileFileDomainService.findByIdOrThrow(investigatorUpdateDto.getProfileImageFileIdx());
            profileFile.assignToProfile(profile);
            investigatorProfileFileDomainService.save(profileFile);
        }

        return toDetailDto(profile, newSpecialties);
    }

    private void validateAdminAccess(AppUserDetails principal) {
        Member member = memberDomainService.findByIdxOrThrow(principal.getIdx());
        if (!member.isAdmin()) {
            throw new RestForbiddenException("관리자만 접근할 수 있습니다.");
        }
    }

    private InvestigatorResponseDto.DetailDto toDetailDto(InvestigatorProfile profile, List<Specialties> specialties) {
        return InvestigatorResponseDto.DetailDto.builder()
                .investigatorIdx(profile.getIdx())
                .memberIdx(profile.getMember().getIdx())
                .name(profile.getMember().getName())
                .email(profile.getMember().getEmail())
                .region(profile.getRegion())
                .status(profile.getStatus())
                .specialties(specialties.stream()
                        .map(specialty -> InvestigatorResponseDto.SpecialtyDto.builder()
                                .specialtyIdx(specialty.getIdx())
                                .name(specialty.getName())
                                .build())
                        .toList())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    public List<InvestigatorResponseDto.FileUploadDto> saveProfileFile(MultipartFile[] files) {
        if (files == null || files.length == 0) {
            return Collections.emptyList();
        }

        List<ComFileDto> uploadedFiles = fileService.uploadS3File(
                S3FIlePathType.INVESTIGATOR_PROFILE_FILE.getPath(), files);

        List<InvestigatorProfileFile> incidentFiles = uploadedFiles.stream()
                .map(this::convertToIncidentFile)
                .collect(Collectors.toList());

        List<InvestigatorProfileFile> savedEntities = investigatorProfileFileDomainService.saveAll(incidentFiles);

        return savedEntities.stream()
                .map(this::convertToFileUploadDto)
                .collect(Collectors.toList());
    }

    private InvestigatorResponseDto.FileUploadDto convertToFileUploadDto(InvestigatorProfileFile investigatorProfileFile) {
        return InvestigatorResponseDto.FileUploadDto.builder()
                .fileIdx(investigatorProfileFile.getIdx())
                .fileOriginalName(investigatorProfileFile.getOriginFileName())
                .build();
    }

    private InvestigatorProfileFile convertToIncidentFile(ComFileDto comFileDto) {
        InvestigatorProfileFile incidentFile = InvestigatorProfileFile.builder()
                .isUsed(false)
                .build();
        incidentFile.fromFileDto(comFileDto);
        return incidentFile;
    }

    @Transactional(readOnly = true)
    public PageResponseDto<InvestigatorResponseDto.AvailableInvestigatorDto> findAvailableInvestigators(Long specialtyIdx, Pageable pageable) {
        Page<InvestigatorProfile> investigatorPage = investigatorProfileDomainService.findAvailableInvestigators(specialtyIdx, pageable);

        List<Long> investigatorIds = investigatorPage.getContent().stream()
                .map(profile -> profile.getMember().getIdx())
                .collect(Collectors.toList());

        Map<Long, List<InvestigatorSpecialties>> specialtiesMap =
                investigatorProfileDomainService.findInvestigatorSpecialtiesByInvestigatorIds(investigatorIds);

        return new PageResponseDto<>(investigatorPage.map(profile -> convertToAvailableInvestigatorDto(profile, specialtiesMap)));
    }

    private InvestigatorResponseDto.AvailableInvestigatorDto convertToAvailableInvestigatorDto(
            InvestigatorProfile profile,
            Map<Long, List<InvestigatorSpecialties>> specialtiesMap) {

        List<com.liar.mca.domain.InvestigatorSpecialties> specialties =
                specialtiesMap.getOrDefault(profile.getMember().getIdx(), Collections.emptyList());

        List<InvestigatorResponseDto.SpecialtyDto> specialtyDtos = specialties.stream()
                .map(specialty -> InvestigatorResponseDto.SpecialtyDto.builder()
                        .specialtyIdx(specialty.getSpecialty().getIdx())
                        .name(specialty.getSpecialty().getName())
                        .build())
                .collect(Collectors.toList());

        return InvestigatorResponseDto.AvailableInvestigatorDto.builder()
                .investigatorIdx(profile.getIdx())
                .memberIdx(profile.getMember().getIdx())
                .name(profile.getMember().getName())
                .email(profile.getMember().getEmail())
                .region(profile.getRegion())
                .status(profile.getStatus())
                .statusDescription(profile.getStatus().getDescription())
                .specialties(specialtyDtos)
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    public void downloadProfileFile(Long fileId, HttpServletResponse response) {
        InvestigatorProfileFile profileFile = investigatorProfileFileDomainService.findByIdOrThrow(fileId);

        if (profileFile.getIsDeleted()) {
            throw new RestBadRequestException("삭제된 파일입니다.");
        }

        fileService.downloadS3File(profileFile.getS3Key(), profileFile.getOriginFileName(), response);
    }
}
