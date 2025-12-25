package com.liar.mca.domain.investigator.dto;

import com.liar.mca.enums.investigator.InvestigatorStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "조사관 응답 DTO")
public class InvestigatorResponseDto {

    @Schema(description = "파일 업로드 응답 DTO")
    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class FileUploadDto {
        @Schema(description = "파일 ID", example = "1")
        private Long fileIdx;

        @Schema(description = "원본 파일명", example = "profile.jpg")
        private String fileOriginalName;
    }

    @Schema(description = "조사관 상세 정보 응답 DTO")
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DetailDto {
        @Schema(description = "조사관 프로필 ID", example = "1")
        private Long investigatorIdx;

        @Schema(description = "회원 ID", example = "1")
        private Long memberIdx;

        @Schema(description = "조사관 이름", example = "홍길동")
        private String name;

        @Schema(description = "조사관 이메일", example = "investigator@example.com")
        private String email;

        @Schema(description = "활동 지역", example = "서울특별시")
        private String region;

        @Schema(description = "조사관 상태")
        private InvestigatorStatus status;

        @Schema(description = "전문분야 목록")
        private List<SpecialtyDto> specialties;

        @Schema(description = "생성 일시")
        private LocalDateTime createdAt;

        @Schema(description = "수정 일시")
        private LocalDateTime updatedAt;
    }

    @Schema(description = "전문분야 정보 DTO")
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SpecialtyDto {
        @Schema(description = "전문분야 ID", example = "1")
        private Long specialtyIdx;

        @Schema(description = "전문분야명", example = "사이버범죄수사")
        private String name;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class AvailableInvestigatorDto {
        @Schema(description = "조사관 프로필 ID", example = "1")
        private Long investigatorIdx;
        @Schema(description = "회원 ID", example = "1")
        private Long memberIdx;
        @Schema(description = "조사관 이름", example = "홍길동")
        private String name;
        @Schema(description = "조사관 이메일", example = "example@naver.com")
        private String email;
        @Schema(description = "활동 지역", example = "서울특별시")
        private String region;
        @Schema(description = "조사관 상태", example = "ACTIVE, INACTIVE")
        private InvestigatorStatus status;
        @Schema(description = "조사관 상태 설명", example = "활성화, 비활성화")
        private String statusDescription;
        @Schema(description = "전문분야 목록")
        private List<SpecialtyDto> specialties;
        @Schema(description = "생성 일시")
        private LocalDateTime createdAt;
        @Schema(description = "수정 일시")
        private LocalDateTime updatedAt;
    }
}
