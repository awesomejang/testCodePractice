package com.liar.mca.domain.member.service;

import com.liar.mca.domain.InvestigatorProfile;
import com.liar.mca.domain.InvestigatorProfileFile;
import com.liar.mca.domain.Member;
import com.liar.mca.domain.member.dto.MemberResponseDto;
import com.liar.mca.enums.member.MemberRoleType;
import com.liar.mca.enums.member.MemberStatusType;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.exception.RestForbiddenException;
import com.liar.mca.global.security.AppUserDetails;
import com.liar.mca.global.service.FileService;
import com.liar.mca.service.InvestigatorProfileDomainService;
import com.liar.mca.service.InvestigatorProfileFileDomainService;
import com.liar.mca.service.MemberDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberDomainService memberDomainService;
    private final InvestigatorProfileDomainService investigatorProfileDomainService;
    private final InvestigatorProfileFileDomainService investigatorProfileFileDomainService;
    private final FileService fileService;

    public Optional<Member> getMemberByIdx(Long idx) {
        return memberDomainService.findByIdx(idx);
    }

    @Transactional
    public Member deleteMember(Long memberIdx) {
        Member member = memberDomainService.findByIdxOrThrow(memberIdx);
        member.delete();

        return member;
    }

    @Transactional(readOnly = true)
    public MemberResponseDto.MyInfoDto getMyInfo(Long memberIdx) {
        Member member = memberDomainService.findByIdxOrThrow(memberIdx);

        if (member.isDeleted()) {
            throw new RestBadRequestException("삭제된 계정입니다.");
        }

        if (!member.isActive()) {
            throw new RestBadRequestException("비활성화된 계정입니다.");
        }

        MemberResponseDto.InvestigatorProfileDto investigatorProfileDto = null;

        if (member.getRole() == MemberRoleType.INVESTIGATOR) {
            Optional<InvestigatorProfile> profileOpt = investigatorProfileDomainService.findByMemberIdx(member.getIdx());
            if (profileOpt.isPresent()) {
                InvestigatorProfile profile = profileOpt.get();
                List<InvestigatorProfileFile> profileFiles = investigatorProfileFileDomainService.findActiveByInvestigatorProfileIdx(profile.getIdx());

                List<MemberResponseDto.InvestigatorProfileFileDto> profileFileDtos = profileFiles.stream()
                        .map(this::convertToProfileFileDto)
                        .collect(Collectors.toList());

                investigatorProfileDto = MemberResponseDto.InvestigatorProfileDto.builder()
                        .profileIdx(profile.getIdx())
                        .region(profile.getRegion())
                        .status(profile.getStatus())
                        .statusDescription(profile.getStatus().getDescription())
                        .profileFiles(profileFileDtos)
                        .createdAt(profile.getCreatedAt())
                        .updatedAt(profile.getUpdatedAt())
                        .build();
            }
        }

        return MemberResponseDto.MyInfoDto.builder()
                .memberIdx(member.getIdx())
                .email(member.getEmail())
                .name(member.getName())
                .role(member.getRole())
                .roleDescription(member.getRole().getDescription())
                .status(member.getStatus())
                .investigatorProfile(investigatorProfileDto)
                .createdAt(member.getCreatedAt())
                .updatedAt(member.getUpdatedAt())
                .build();
    }

    @Transactional
    public Member updateMemberStatus(Long memberIdx, MemberStatusType status, AppUserDetails principal) {
        Member admin = memberDomainService.findByIdxOrThrow(principal.getIdx());

        if (!admin.isAdmin()) {
            throw new RestForbiddenException("관리자만 회원 상태를 변경할 수 있습니다.");
        }

        Member targetMember = memberDomainService.findByIdxOrThrow(memberIdx);

        if (targetMember.isDeleted()) {
            throw new RestBadRequestException("삭제된 계정의 상태는 변경할 수 없습니다.");
        }

        if (admin.getIdx().equals(targetMember.getIdx())) {
            throw new RestBadRequestException("본인의 상태는 변경할 수 없습니다.");
        }

        targetMember.updateStatus(status);
        return memberDomainService.save(targetMember);
    }

    private MemberResponseDto.InvestigatorProfileFileDto convertToProfileFileDto(InvestigatorProfileFile file) {
        return MemberResponseDto.InvestigatorProfileFileDto.builder()
                .fileIdx(file.getIdx())
                .originalFileName(file.getOriginFileName())
                .fileSize(file.getFileSize())
                .fileUrl(fileService.getUrl(file.getS3Key()))
                .contentType(file.getContentType())
                .isUsed(file.getIsUsed())
                .uploadedAt(file.getCreatedAt())
                .build();
    }
}
