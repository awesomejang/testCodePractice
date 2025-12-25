package com.liar.mca.domain.member.dto;

import com.liar.mca.enums.member.MemberStatusType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Schema(description = "회원 요청 DTO")
public class MemberRequestDto {

    @Schema(description = "기본 회원 정보 DTO")
    @Getter
    @NoArgsConstructor(access = AccessLevel.PACKAGE)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Builder
    public static class Dto {
        @Schema(description = "회원 ID", example = "1")
        private Long memberIdx;
    }

    @Schema(description = "회원 상태 변경 요청 DTO")
    @Getter
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Builder
    public static class UpdateStatusDto {
        @Schema(description = "변경할 회원 상태", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "상태는 필수입니다.")
        private MemberStatusType status;
    }
}
