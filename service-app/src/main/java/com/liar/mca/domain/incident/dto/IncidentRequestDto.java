package com.liar.mca.domain.incident.dto;

import com.liar.mca.enums.incident.IncidentStatusType;
import com.liar.mca.enums.report.InvestigationReportType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class IncidentRequestDto {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IncidentCreateDto {
        @NotBlank(message = "제목은 필수입니다.")
        @Schema(description = "제목", example = "사건 제목", requiredMode = Schema.RequiredMode.REQUIRED)
        private String title;
//        @NotBlank(message = "본문은 필수입니다.")
        @Schema(description = "본문", example = "사건 본문")
        private String content;
        @Schema(description = "파일 고유번호 목록", example = "[1,2,3]")
        private List<Long> caseFileIdxList = new ArrayList<>();
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CaseListDto {
        List<Long> Specialties = new ArrayList<>();
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IncidentUpdateDto {
        @NotBlank(message = "제목은 필수입니다.")
        @Schema(description = "제목", example = "사건 제목", requiredMode = Schema.RequiredMode.REQUIRED)
        private String title;
//        @NotBlank(message = "본문은 필수입니다.")
        @Schema(description = "본문", example = "사건 본문")
        private String content;
        @Schema(description = "신규 등록 된 파일 고유번호 목록", example = "[1,2,3]")
        private List<Long> fileToAdd;
        @Schema(description = "삭제된 파일 고유번호 목록", example = "[1,2,3]")
        private List<Long> fileToDelete;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportIncidentDto {
        @NotNull(message = "보고 타입은 필수입니다.")
        @Schema(description = "보고 타입", example = "INITIAL, INTERIM, FINAL", requiredMode = Schema.RequiredMode.REQUIRED)
        private InvestigationReportType reportType;
        @NotBlank(message = "제목을 입력하세요.")
        @Schema(description = "보고 제목", example = "조사 보고서 제목", requiredMode = Schema.RequiredMode.REQUIRED)
        private String title;
        @Schema(description = "보고 내용", example = "조사 보고서 내용")
        private String content;
        @Schema(description = "보고서 파일 고유번호 목록", example = "[1,2,3]")
        List<Long> reportFileIdxList;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssignInvestigatorDto {
        @NotNull(message = "조사관 ID는 필수입니다.")
        @Schema(description = "조사관 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long investigatorId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ForceChangeStatusDto {
        @NotNull(message = "상태는 필수입니다.")
        private IncidentStatusType status;
        @Schema(description = "조사관 ID(조사관이 변경될 시 사용)", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long newInvestigatorId; // 새로운 조사관 지정 시 사용
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InvestigatorAssignPageDto {
        @NotNull(message = "상태는 필수입니다.")
        private IncidentStatusType status;
        @Schema(description = "조사관 ID(조사관이 변경될 시 사용)", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long newInvestigatorId; // 새로운 조사관 지정 시 사용
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateReportIncidentDto {
//        @NotNull(message = "보고 타입은 필수입니다.")
//        private InvestigationReportType reportType;
        @NotBlank(message = "제목을 입력하세요.")
        @Schema(description = "보고 제목", example = "조사 보고서 제목", requiredMode = Schema.RequiredMode.REQUIRED)
        private String title;
        @Schema(description = "보고 내용", example = "조사 보고서 내용")
        private String content;
        @Schema(description = "신규 입력 된 보고서 파일 고유번호 목록", example = "[1,2,3]")
        private List<Long> addReportFileIdxList = new ArrayList<>(); // 새로 추가할 파일들
        @Schema(description = "삭제된 보고서 파일 고유번호 목록", example = "[1,2,3]")
        private List<Long> deleteReportFileIdxList = new ArrayList<>(); // 삭제할 파일들
    }
}
