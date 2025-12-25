package com.liar.mca.domain.specialties.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Schema(description = "전문분야 요청 DTO")
public class SpecialtiesRequestDto {

    @Schema(name = "SpecialtiesRequestDto.CreateDto", description = "전문분야 등록 요청 DTO")
    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PACKAGE)
    @Builder
    public static class CreateDto {
        @Schema(description = "전문분야명", example = "사이버범죄수사", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "전문 분야명은 필수입니다.")
        @Size(max = 255, message = "전문 분야명은 255자를 초과할 수 없습니다.")
        private String name;

        @Schema(description = "전문분야 설명", example = "사이버범죄와 관련된 수사를 담당합니다.")
        private String description;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PACKAGE)
    @Builder
    public static class UpdateDto {
        @Schema(description = "전문분야명", example = "사이버범죄수사", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "전문 분야명은 필수입니다.")
        @Size(max = 255, message = "전문 분야명은 255자를 초과할 수 없습니다.")
        private String name;
        @Schema(description = "전문분야 설명", example = "사이버범죄와 관련된 수사를 담당합니다.")
        private String description;
        @Schema(description = "활성 상태", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "활성 상태는 필수입니다.")
        private Boolean hasActive;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PACKAGE)
    @Builder
    public static class SpecialtiesSearchDto {
        private String name;
    }
}