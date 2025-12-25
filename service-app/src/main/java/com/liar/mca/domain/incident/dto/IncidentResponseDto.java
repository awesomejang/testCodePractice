package com.liar.mca.domain.incident.dto;

import com.liar.mca.domain.IncidentFile;
import com.liar.mca.enums.incident.IncidentStatusType;
import com.liar.mca.enums.report.InvestigationReportType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class IncidentResponseDto {

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class IncidentDto {
        @Schema(description = "사건 고유번호", example = "1")
        private Long caseIdx;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class FileUploadDto {
        @Schema(description = "파일 고유번호", example = "1")
        private Long fileIdx;
        @Schema(description = "파일 원본 이름", example = "report.pdf")
        private String fileOriginalName;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class IncidentReportDto {
        @Schema(description = "보고서 고유번호", example = "1")
        private Long reportIdx;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class IncidentPageDto {
        @Schema(description = "사건 고유 번호", example = "1")
        private Long incidentIdx;
        @Schema(description = "제목", example = "사건 제목")
        private String title;
        @Schema(description = "내용", example = "사건 내용")
        private String content;
        @Schema(description = "상태", example = "PENDING, ASSIGNED, INVESTIGATOR_ACCEPTED, IN_PROGRESS, COMPLETED, CANCELED")
        private IncidentStatusType status;
        @Schema(description = "상태 설명", example = "상태에 대한 추가 설명")
        private String statusDescription;
        @Schema(description = "의뢰인 정보")
        private IncidentClientDto client;
        @Schema(description = "조사관 정보")
        private InvestigatorDto investigator;
        @Schema(description = "생성 일자")
        private LocalDateTime createdAt;
        @Schema(description = "마지막 수정 일자")
        private LocalDateTime updatedAt;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class IncidentClientDto {
        @Schema(description = "회원 고유번호", example = "1")
        private Long memberIdx;
        @Schema(description = "회원 이메일", example = "example@naver.com")
        private String email;
        @Schema(description = "회원 이름", example = "홍길동")
        private String name;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class InvestigatorDto {
        @Schema(description = "회원 고유번호", example = "1")
        private Long memberIdx;
        @Schema(description = "회원 이메일", example = "example@naver.com")
        private String email;
        @Schema(description = "회원 이름", example = "홍길동")
        private String name;
        @Schema(description = "조사관 전문 분야 목록")
        private List<SpecialtyDto> specialties;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class IncidentDetailDto {
        @Schema(description = "사건 고유 번호", example = "1")
        private Long incidentIdx;
        @Schema(description = "사건 제목", example = "사건 제목")
        private String title;
        @Schema(description = "사건 내용", example = "사건 내용")
        private String content;
        @Schema(description = "사건 상태", example = "PENDING, ASSIGNED, INVESTIGATOR_ACCEPTED, IN_PROGRESS, COMPLETED, CANCELED")
        private IncidentStatusType status;
        @Schema(description = "사건 상태 설명", example = "상태에 대한 추가 설명")
        private String statusDescription;
        @Schema(description = "의뢰인 정보")
        private IncidentClientDto client;
        @Schema(description = "조사관 정보")
        private InvestigatorDto investigator;
        @Schema(description = "사건 수락 정보")
        private IncidentAcceptanceDto acceptance;
        @Schema(description = "첨부 파일 목록")
        private List<ReportFileDto> attachedFiles;
        @Schema(description = "연관된 보고서 목록")
        private List<IncidentReportDetailDto> reports;
        @Schema(description = "생성 일자")
        private LocalDateTime createdAt;
        @Schema(description = "마지막 수정 일자")
        private LocalDateTime updatedAt;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class IncidentAcceptanceDto {
        @Schema(description = "조사관 수락 여부", example = "true")
        private boolean investigatorAccepted;
        @Schema(description = "조사관 수락 일자")
        private LocalDateTime investigatorAcceptedAt;
        @Schema(description = "의뢰인 수락 여부", example = "true")
        private boolean clientAccepted;
        @Schema(description = "의뢰인 수락 일자")
        private LocalDateTime clientAcceptedAt;
        @Schema(description = "양측 모두 수락 여부", example = "true")
        private boolean bothAccepted;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class AcceptanceResultDto {
        @Schema(description = "결과 메시지", example = "조사관이 사건을 수락했습니다.")
        private String message;
        @Schema(description = "사건 상태", example = "PENDING, ASSIGNED, INVESTIGATOR_ACCEPTED, IN_PROGRESS, COMPLETED, CANCELED")
        private IncidentStatusType newStatus;
        @Schema(description = "사건 진행 가능 여부", example = "true")
        private boolean canProceed;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class IncidentReportDetailDto {
        @Schema(description = "보고서 고유번호", example = "1")
        private Long reportIdx;
        @Schema(description = "보고서 유형", example = "PROGRESS, FINAL")
        private InvestigationReportType reportType;
        @Schema(description = "보고서 유형 설명", example = "PROGRESS: 중간 보고, FINAL: 최종 보고")
        private String reportTypeDescription;
        @Schema(description = "보고서 제목", example = "보고서 제목")
        private String title;
        @Schema(description = "보고서 내용", example = "보고서 내용")
        private String content;
        @Schema(description = "보고서 첨부 파일 목록")
        private List<ReportFileDto> reportFiles;
        @Schema(description = "보고서 작성자 정보")
        private InvestigatorDto investigator; // 보고서 작성자 (조사관)
        @Schema(description = "생성 일자")
        private LocalDateTime createdAt;
        @Schema(description = "마지막 수정 일자")
        private LocalDateTime updatedAt;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class ReportFileDto {
        @Schema(description = "파일 고유번호", example = "1")
        private Long fileIdx;
        @Schema(description = "파일 저장 이름", example = "report_12345.pdf")
        private String originalFileName;

        public static ReportFileDto fromEntity(IncidentFile incidentFile) {
            return ReportFileDto.builder()
                    .fileIdx(incidentFile.getIdx())
                    .originalFileName(incidentFile.getOriginFileName())
                    .build();
        }
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class SpecialtyDto {
        @Schema(description = "전문 분야 고유번호", example = "1")
        private Long specialtyIdx;
        @Schema(description = "전문 분야 이름", example = "사기")
        private String specialtyName;
        @Schema(description = "전문 분야 설명", example = "사기 관련 조사 전문")
        private String description;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class ReportDetailDto {
        @Schema(description = "보고서 고유번호", example = "1")
        private Long reportIdx;
        @Schema(description = "보고서 유형", example = "PROGRESS, FINAL")
        private InvestigationReportType reportType;
        @Schema(description = "보고서 유형 설명", example = "PROGRESS: 중간 보고, FINAL: 최종 보고")
        private String reportTypeDescription;
        @Schema(description = "보고서 제목", example = "보고서 제목")
        private String title;
        @Schema(description = "보고서 내용", example = "보고서 내용")
        private String content;
        @Schema(description = "보고서 첨부 파일 목록")
        private List<ReportFileDto> reportFiles;
        @Schema(description = "보고서 작성자 정보")
        private InvestigatorDto investigatorDto; // 보고서 작성자
        @Schema(description = "연관된 사건 기본 정보")
        private IncidentBasicDto incidentDto; // 연관된 사건 기본 정보
        @Schema(description = "생성 일자")
        private LocalDateTime createdAt;
        @Schema(description = "마지막 수정 일자")
        private LocalDateTime updatedAt;
    }

    @Getter
    @NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
    @AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    @Builder
    public static class IncidentBasicDto {
        @Schema(description = "사건 고유 번호", example = "1")
        private Long incidentIdx;
//        private String incidentNumber;
        @Schema(description = "사건 제목", example = "사건 제목")
        private String title;
        @Schema(description = "사건 내용", example = "사건 내용")
        private String content;
        @Schema(description = "사건 상태", example = "PENDING, ASSIGNED, INVESTIGATOR_ACCEPTED, IN_PROGRESS, COMPLETED, CANCELED")
        private IncidentStatusType status;
        @Schema(description = "사건 상태 설명", example = "상태에 대한 추가 설명")
        private String statusDescription;
    }
}
