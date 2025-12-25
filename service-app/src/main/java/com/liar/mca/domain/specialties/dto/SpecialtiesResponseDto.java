package com.liar.mca.domain.specialties.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

public class SpecialtiesResponseDto {

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PACKAGE)
    @Builder
    public static class PageDto {
        @Schema(description = "전문분야 고유번호", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long specialtiesIdx;
        @Schema(description = "전문분야명", example = "조사", requiredMode = Schema.RequiredMode.REQUIRED)
        private String name;
        @Schema(description = "전문분야 설명", example = "조사 전문분야입니다.")
        private String description;
        @Schema(description = "활성화 여부", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
        private boolean isActive;
        @Schema(description = "생성일", example = "2023-01-01T00:00:00")
        private LocalDateTime createdAt;
        @Schema(description = "마지막 수정일", example = "2023-01-01T00:00:00")
        private LocalDateTime updatedAt;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PACKAGE)
    @Builder
    public static class DetailDto {
        @Schema(description = "전문분야 고유번호", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long specialtiesIdx;
        @Schema(description = "전문분야명", example = "조사", requiredMode = Schema.RequiredMode.REQUIRED)
        private String name;
        @Schema(description = "전문분야 설명", example = "조사 전문분야입니다.")
        private String description;
        @Schema(description = "활성화 여부", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
        private boolean isActive;
        @Schema(description = "생성일", example = "2023-01-01T00:00:00")
        private LocalDateTime createdAt;
        @Schema(description = "마지막 수정일", example = "2023-01-01T00:00:00")
        private LocalDateTime updatedAt;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PACKAGE)
    @Builder
    public static class SimpleDto {
        @Schema(description = "전문분야 고유번호", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long specialtiesIdx;
        @Schema(description = "전문분야명", example = "내과", requiredMode = Schema.RequiredMode.REQUIRED)
        private String name;
        @Schema(description = "전문분야 설명", example = "내과 전문분야입니다.")
        private String description;
    }
}