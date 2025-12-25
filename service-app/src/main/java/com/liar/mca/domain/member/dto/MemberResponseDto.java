package com.liar.mca.domain.member.dto;

import com.liar.mca.enums.investigator.InvestigatorStatus;
import com.liar.mca.enums.member.MemberRoleType;
import com.liar.mca.enums.member.MemberStatusType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class MemberResponseDto {

    @Getter
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Builder
    public static class MyInfoDto {
        private Long memberIdx;
        private String email;
        private String name;
        private MemberRoleType role;
        private String roleDescription;
        private MemberStatusType status;
        private InvestigatorProfileDto investigatorProfile;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Builder
    public static class InvestigatorProfileDto {
        private Long profileIdx;
        private String region;
        private InvestigatorStatus status;
        private String statusDescription;
        private List<InvestigatorProfileFileDto> profileFiles;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Builder
    public static class InvestigatorProfileFileDto {
        private Long fileIdx;
        private String originalFileName;
        private String fileUrl;
        private Long fileSize;
        private String contentType;
        private Boolean isUsed;
        private LocalDateTime uploadedAt;
    }
}