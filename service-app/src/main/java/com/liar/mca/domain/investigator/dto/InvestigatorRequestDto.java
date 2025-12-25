package com.liar.mca.domain.investigator.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "조사관 요청 DTO")
public class InvestigatorRequestDto {

    @Schema(name = "InvestigatorRequestDto.CreateDto", description = "조사관 등록 요청 DTO")
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InvestigatorCreateDto {
        @Schema(description = "조사관 이름", example = "홍길동", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "이름은 필수입니다.")
        @Size(max = 100, message = "이름은 100자를 초과할 수 없습니다.")
        private String name;

        @Schema(description = "조사관 이메일 주소", example = "investigator@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "올바른 이메일 형식이어야 합니다.")
        private String email;

        @Schema(description = "조사관 비밀번호", example = "password123", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "비밀번호는 필수입니다.")
        @Size(min = 8, max = 20, message = "비밀번호는 8자 이상 20자 이하여야 합니다.")
        private String password;

        @Schema(description = "조사관 전문분야 ID 목록", example = "[1, 2, 3]")
//        @NotEmpty(message = "전문분야는 최소 1개 이상 선택해야 합니다.")
        private List<Long> specialtyIdxList;

        @Schema(description = "조사관 활동 지역", example = "서울특별시")
        private String region;

        @Schema(description = "프로필 이미지 파일 ID", example = "1")
        private Long profileImageFileIdx;
    }

    @Schema(description = "조사관 정보 수정 요청 DTO")
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InvestigatorUpdateDto {
        @Schema(description = "조사관 이름", example = "홍길동", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "이름은 필수입니다.")
        @Size(max = 100, message = "이름은 100자를 초과할 수 없습니다.")
        private String name;

        @Schema(description = "조사관 전문분야 ID 목록", example = "[1, 2, 3]")
        private List<Long> specialtyIdxList;

        @Schema(description = "조사관 활동 지역", example = "서울특별시")
        private String region;

        @Schema(description = "프로필 이미지 파일 ID", example = "1")
        private Long profileImageFileIdx;
    }
}