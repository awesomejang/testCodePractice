package com.liar.mca.domain.incident.service;

import com.liar.mca.domain.*;
import java.util.stream.Collectors;
import com.liar.mca.domain.incident.dto.IncidentRequestDto;
import com.liar.mca.domain.incident.dto.IncidentResponseDto;
import com.liar.mca.enums.incident.IncidentStatusType;
import com.liar.mca.enums.member.MemberRoleType;
import com.liar.mca.enums.report.InvestigationReportType;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.exception.RestForbiddenException;
import com.liar.mca.global.dto.PageResponseDto;
import com.liar.mca.global.security.AppUserDetails;
import com.liar.mca.global.service.FileService;
import jakarta.servlet.http.HttpServletResponse;
import com.liar.mca.service.IncidentDomainService;
import com.liar.mca.service.IncidentReportDomainService;
import com.liar.mca.service.IncidentReportFileDomainService;
import com.liar.mca.service.InvestigatorSpecialtiesDomainService;
import com.liar.mca.service.IncidentFileDomainService;
import com.liar.mca.service.MemberDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentService {
    private final IncidentDomainService incidentDomainService;
    private final MemberDomainService memberDomainService;
    private final IncidentReportFileDomainService incidentReportFileDomainService;
    private final IncidentReportDomainService incidentReportDomainService;
    private final IncidentAcceptanceService incidentAcceptanceService;
    private final InvestigatorSpecialtiesDomainService investigatorSpecialtiesDomainService;
    private final FileService fileService;
    private final IncidentFileDomainService incidentFileDomainService;

    @Transactional
    public Incident createIncident(IncidentRequestDto.IncidentCreateDto incidentCreateDto, Member client) {
        Incident incidentEntity = Incident.builder()
                .title(incidentCreateDto.getTitle())
                .content(incidentCreateDto.getContent())
                .status(IncidentStatusType.PENDING)
                .client(client)
                .build();

        incidentDomainService.saveCase(incidentEntity);

        return incidentEntity;
    }

    @Transactional
    public PageResponseDto<IncidentResponseDto.IncidentPageDto> findIncidentForPage(Pageable pageable) {
        Page<Incident> incidentPage = incidentDomainService.findAllForPage(pageable);

        return new PageResponseDto<>(incidentPage.map(this::toPageDto));
    }

    private IncidentResponseDto.IncidentPageDto toPageDto(Incident incident) {
        return IncidentResponseDto.IncidentPageDto.builder()
                .incidentIdx(incident.getIdx())
                .title(incident.getTitle())
                .content(incident.getContent())
                .status(incident.getStatus())
                .statusDescription(incident.getStatus().getDescription())
                .client(
                        IncidentResponseDto.IncidentClientDto.builder()
                                .memberIdx(incident.getClient().getIdx())
                                .name(incident.getClient().getName())
                                .email(incident.getClient().getEmail())
                                .build()
                )
                .investigator(
                        incident.getInvestigator() != null ?
                                IncidentResponseDto.InvestigatorDto.builder()
                                        .memberIdx(incident.getInvestigator().getIdx())
                                        .name(incident.getInvestigator().getName())
                                        .email(incident.getInvestigator().getEmail())
                                        .build()
                                : null
                )
                .createdAt(incident.getCreatedAt())
                .updatedAt(incident.getUpdatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponseDto<IncidentResponseDto.IncidentPageDto> findByClientAndNotDeleted(Member client, Pageable pageable) {
        Page<Incident> incidentPage = incidentDomainService.findByClientAndNotDeleted(client, pageable);

        return new PageResponseDto<>(incidentPage.map(this::toPageDto));
    }

    @Transactional(readOnly = true)
    public IncidentResponseDto.IncidentDetailDto findDetailByIdx(Long incidentIdx, AppUserDetails principal) {
        Incident incident = incidentDomainService.findDetailByIdx(incidentIdx).orElseThrow(() -> new RestBadRequestException("사건이 존재하지 않습니다."));
        if (incident.isDeleted()) {
            throw new RestBadRequestException("삭제된 사건입니다.");
        }

        Member member = memberDomainService.findByIdxOrThrow(principal.getIdx());
        validateIncidentDetailAccess(incident, member);

        return buildIncidentDto(incident);
    }

    private IncidentResponseDto.IncidentDetailDto buildIncidentDto(Incident incident) {
        IncidentResponseDto.IncidentAcceptanceDto acceptanceDto =
                incidentAcceptanceService.getAcceptanceStatus(incident.getIdx());

        // 보고서 정보 조회
        List<IncidentReport> reports = incidentReportDomainService.findByIncidentIdx(incident.getIdx());
        List<IncidentResponseDto.IncidentReportDetailDto> reportDtos = reports.stream()
                .map(this::convertToReportDetailDto)
                .collect(Collectors.toList());

        List<IncidentFile> incidentFiles = incidentFileDomainService.findAllByIncidentIdx(incident.getIdx());

        // 조사관 정보 (전문분야 포함)
        IncidentResponseDto.InvestigatorDto investigatorDto = null;
        if (incident.getInvestigator() != null) {
            List<InvestigatorSpecialties> specialties = investigatorSpecialtiesDomainService.findByInvestigatorAndNotDeleted(incident.getInvestigator());
            List<IncidentResponseDto.SpecialtyDto> specialtyDtos = specialties.stream()
                    .map(specialty -> IncidentResponseDto.SpecialtyDto.builder()
                            .specialtyIdx(specialty.getSpecialty().getIdx())
                            .specialtyName(specialty.getSpecialty().getName())
                            .description(specialty.getSpecialty().getDescription())
                            .build())
                    .collect(Collectors.toList());

            investigatorDto = IncidentResponseDto.InvestigatorDto.builder()
                    .memberIdx(incident.getInvestigator().getIdx())
                    .name(incident.getInvestigator().getName())
                    .email(incident.getInvestigator().getEmail())
                    .specialties(specialtyDtos)
                    .build();
        }

        return IncidentResponseDto.IncidentDetailDto.builder()
                .incidentIdx(incident.getIdx())
                .title(incident.getTitle())
                .content(incident.getContent())
                .status(incident.getStatus())
                .statusDescription(incident.getStatus().getDescription())
                .client(
                        IncidentResponseDto.IncidentClientDto.builder()
                                .memberIdx(incident.getClient().getIdx())
                                .name(incident.getClient().getName())
                                .email(incident.getClient().getEmail())
                                .build()
                )
                .investigator(investigatorDto)
                .acceptance(acceptanceDto)
                .attachedFiles(
                        incidentFiles.stream()
                                .filter(incidentFile -> !incidentFile.getIsDeleted() && incidentFile.getIsUsed())
                                .map(IncidentResponseDto.ReportFileDto::fromEntity)
                                .toList()

                )
                .reports(reportDtos)
                .createdAt(incident.getCreatedAt())
                .updatedAt(incident.getUpdatedAt())
                .build();
    }

    private IncidentResponseDto.IncidentReportDetailDto convertToReportDetailDto(IncidentReport report) {
        // 보고서 파일 정보 조회
        List<IncidentReportFile> reportFiles = incidentReportFileDomainService.findByIncidentReportIdxAndNotDeletedAndUsed(report.getIdx());
        List<IncidentResponseDto.ReportFileDto> reportFileDtos = reportFiles.stream()
//                .filter(file -> !file.getIsDeleted())
                .map(file -> IncidentResponseDto.ReportFileDto.builder()
                        .fileIdx(file.getIdx())
                        .originalFileName(file.getOriginFileName())
                        .build())
                .collect(Collectors.toList());

        // 보고서 작성자 (조사관) 정보
        List<InvestigatorSpecialties> specialties = investigatorSpecialtiesDomainService.findByInvestigatorAndNotDeleted(report.getInvestigator());
        List<IncidentResponseDto.SpecialtyDto> specialtyDtos = specialties.stream()
                .map(specialty -> IncidentResponseDto.SpecialtyDto.builder()
                        .specialtyIdx(specialty.getSpecialty().getIdx())
                        .specialtyName(specialty.getSpecialty().getName())
                        .description(specialty.getSpecialty().getDescription())
                        .build())
                .collect(Collectors.toList());

        IncidentResponseDto.InvestigatorDto investigatorDto = IncidentResponseDto.InvestigatorDto.builder()
                .memberIdx(report.getInvestigator().getIdx())
                .name(report.getInvestigator().getName())
                .email(report.getInvestigator().getEmail())
                .specialties(specialtyDtos)
                .build();

        return IncidentResponseDto.IncidentReportDetailDto.builder()
                .reportIdx(report.getIdx())
                .reportType(report.getReportType())
                .reportTypeDescription(report.getReportType().getDescription())
                .title(report.getTitle())
                .content(report.getContent())
                .reportFiles(reportFileDtos)
                .investigator(investigatorDto)
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }

    @Deprecated(since = "(의뢰인, 관리자), 조사관 접근을 분리하려 했으나 하나로 통일하여 사용하지 않음")
    private void validateIncidentAccess(Incident incident, Member member) {
        boolean isClient = incident.isSameClient(member);
        boolean isAdmin = member.isAdmin();

        if (!isClient && !isAdmin) {
            throw new RestForbiddenException("해당 사건에 접근할 권한이 없습니다.");
        }
    }

    private void validateIncidentDetailAccess(Incident incident, Member member) {
        boolean isClient = incident.isSameClient(member);
        boolean isInvestigator = incident.isSameInvestigator(member);
        boolean isAdmin = member.isAdmin();

        if (!isClient && !isInvestigator && !isAdmin) {
            throw new RestForbiddenException("해당 사건에 접근할 권한이 없습니다.");
        }
    }

    @Transactional
    public Incident deleteIncident(Long incidentIdx) {
        Incident incident = incidentDomainService.findByIdxOrThrow(incidentIdx);
        incident.delete();

        return incident;
    }

    @Transactional
    public IncidentReport reportIncident(Long idx, IncidentRequestDto.ReportIncidentDto reportIncidentDto, AppUserDetails principal) {
        Member investigator = memberDomainService.findByIdxOrThrow(principal.getIdx());
        Incident incident = incidentDomainService.findByIdxOrThrow(idx);

        if(incident.getStatus() == IncidentStatusType.COMPLETED || incident.getStatus() == IncidentStatusType.CANCELED) {
            throw new RestBadRequestException("종료되거나 취소된 사건에 보고 할 수 없습니다.");
        }

        IncidentReport incidentReport = IncidentReport.builder()
                .incident(incident)
                .investigator(investigator)
                .reportType(reportIncidentDto.getReportType())
                .title(reportIncidentDto.getTitle())
                .content(reportIncidentDto.getContent())
                .build();
        incidentReportDomainService.save(incidentReport);

        List<Long> reportFileIdxList = reportIncidentDto.getReportFileIdxList();
        if (!reportFileIdxList.isEmpty()) {
            List<IncidentReportFile> incidentReportFiles = incidentReportFileDomainService.findAllByIdxIn(reportFileIdxList);

            for (IncidentReportFile incidentReportFile : incidentReportFiles) {
                incidentReportFile.assignToReport(incidentReport);
            }
        }

        return incidentReport;
    }

    @Transactional
    public IncidentReport updateReportIncident(Long incidentIdx, Long reportIdx, IncidentRequestDto.UpdateReportIncidentDto updateReportDto, AppUserDetails principal) {
        Member investigator = memberDomainService.findByIdxOrThrow(principal.getIdx());
        Incident incident = incidentDomainService.findByIdxOrThrow(incidentIdx);

        // 완료된 사건은 보고서 수정 불가
        if (incident.getStatus() == IncidentStatusType.COMPLETED) {
            throw new RestBadRequestException("완료된 사건의 보고서는 수정할 수 없습니다.");
        }

        // 취소된 사건도 보고서 수정 불가
        if (incident.getStatus() == IncidentStatusType.CANCELED) {
            throw new RestBadRequestException("취소된 사건의 보고서는 수정할 수 없습니다.");
        }

        // 보고서 조회 및 권한 검증
        IncidentReport incidentReport = incidentReportDomainService.findByIdxOrThrow(reportIdx);

        // 해당 사건의 보고서인지 확인
        if (!incidentReport.getIncident().getIdx().equals(incidentIdx)) {
            throw new RestBadRequestException("해당 사건의 보고서가 아닙니다.");
        }

        // 보고서 작성자 본인만 수정 가능 (관리자는 모든 보고서 수정 가능)
        if (!investigator.isAdmin() && !incidentReport.getInvestigator().getIdx().equals(investigator.getIdx())) {
            throw new RestForbiddenException("자신이 작성한 보고서만 수정할 수 있습니다.");
        }

        // 보고서 내용 수정
        incidentReport.updateReport(
                updateReportDto.getTitle(),
                updateReportDto.getContent()
        );

        // 파일 삭제 처리
        List<Long> deleteFileIdxList = updateReportDto.getDeleteReportFileIdxList();
        if (!deleteFileIdxList.isEmpty()) {
            List<IncidentReportFile> filesToDelete = incidentReportFileDomainService.findAllByIdxIn(deleteFileIdxList);
            for (IncidentReportFile file : filesToDelete) {
                // 해당 보고서의 파일인지 확인
                if (file.getIncidentReport() != null && file.getIncidentReport().getIdx().equals(reportIdx)) {
                    file.delete();
                }
            }
        }

        // 파일 추가 처리
        List<Long> addFileIdxList = updateReportDto.getAddReportFileIdxList();
        if (!addFileIdxList.isEmpty()) {
            List<IncidentReportFile> filesToAdd = incidentReportFileDomainService.findAllByIdxIn(addFileIdxList);
            for (IncidentReportFile file : filesToAdd) {
                // 이미 다른 보고서에 할당된 파일인지 확인
                if (file.getIncidentReport() != null) {
                    throw new RestBadRequestException("이미 다른 보고서에 할당된 파일입니다: " + file.getOriginFileName());
                }
                file.assignToReport(incidentReport);
            }
        }

        return incidentReport;
    }

    @Transactional
    public IncidentReport deleteReportIncident(Long incidentIdx, Long reportIdx, AppUserDetails principal) {
        Member investigator = memberDomainService.findByIdxOrThrow(principal.getIdx());
        Incident incident = incidentDomainService.findByIdxOrThrow(incidentIdx);

        // 완료된 사건은 보고서 삭제 불가
        if (incident.getStatus() == IncidentStatusType.COMPLETED) {
            throw new RestBadRequestException("완료된 사건의 보고서는 삭제할 수 없습니다.");
        }

        // 취소된 사건도 보고서 삭제 불가
        if (incident.getStatus() == IncidentStatusType.CANCELED) {
            throw new RestBadRequestException("취소된 사건의 보고서는 삭제할 수 없습니다.");
        }

        // 보고서 조회 및 권한 검증
        IncidentReport incidentReport = incidentReportDomainService.findByIdxOrThrow(reportIdx);

        // 해당 사건의 보고서인지 확인
        if (!incidentReport.getIncident().getIdx().equals(incidentIdx)) {
            throw new RestBadRequestException("해당 사건의 보고서가 아닙니다.");
        }

        // 보고서 작성자 본인만 삭제 가능 (관리자는 모든 보고서 삭제 가능)
        if (!investigator.isAdmin() && !incidentReport.getInvestigator().getIdx().equals(investigator.getIdx())) {
            throw new RestForbiddenException("자신이 작성한 보고서만 삭제할 수 있습니다.");
        }

        // 해당 보고서의 모든 파일 삭제 처리
        List<IncidentReportFile> reportFiles = incidentReportFileDomainService.findByIncidentReportIdxAndNotDeletedAndUsed(reportIdx);
        for (IncidentReportFile file : reportFiles) {
            file.delete();
        }

        // 보고서 삭제 처리
        incidentReport.delete();

        return incidentReport;
    }

    @Transactional(readOnly = true)
    public PageResponseDto<IncidentResponseDto.IncidentPageDto> findByInvestigatorAndNotDeleted(Long investigatorIdx, IncidentRequestDto.InvestigatorAssignPageDto investigatorAssignPageDto, Pageable pageable) {
        Member investigator = memberDomainService.findByIdxOrThrow(investigatorIdx);
        Page<Incident> incidentPage = incidentDomainService.findByInvestigatorAndNotDeleted(investigator, investigatorAssignPageDto.getStatus(), pageable);

        return new PageResponseDto<>(incidentPage.map(this::toPageDto));
    }

    @Transactional
    public IncidentResponseDto.ReportDetailDto getReportDetail(Long reportIdx, AppUserDetails principal) {
        Member member = memberDomainService.findByIdxOrThrow(principal.getIdx());
        IncidentReport report = incidentReportDomainService.findByIdxOrThrow(reportIdx);
        Incident incident = report.getIncident();

        validateReportAccess(incident, member);

        // 의뢰인이 FINAL 보고서를 조회할 때 사건 상태를 완료로 변경
        if (member.getRole() == MemberRoleType.CLIENT &&
            report.getReportType() == InvestigationReportType.FINAL &&
            incident.getStatus() != IncidentStatusType.COMPLETED &&
            incident.getStatus() != IncidentStatusType.CANCELED) {

            incident.changeStatus(IncidentStatusType.COMPLETED);
        }

        List<IncidentReportFile> reportFiles = incidentReportFileDomainService.findByIncidentReportIdxAndNotDeletedAndUsed(reportIdx);

        return IncidentResponseDto.ReportDetailDto.builder()
                .reportIdx(report.getIdx())
                .reportType(report.getReportType())
                .reportTypeDescription(report.getReportType().getDescription())
                .title(report.getTitle())
                .content(report.getContent())
                .reportFiles(reportFiles.stream()
                        .map(file -> IncidentResponseDto.ReportFileDto.builder()
                                .fileIdx(file.getIdx())
                                .originalFileName(file.getOriginFileName())
                                .build())
                        .collect(Collectors.toList()))
                .investigatorDto(IncidentResponseDto.InvestigatorDto.builder()
                        .memberIdx(report.getIdx())
                        .name(report.getInvestigator().getName())
                        .email(report.getInvestigator().getEmail())
                        .build())
                .incidentDto(IncidentResponseDto.IncidentBasicDto.builder()
                        .incidentIdx(incident.getIdx())
//                        .incidentNumber(incident.getIncidentNumber())
                        .title(incident.getTitle())
                        .content(incident.getContent())
                        .status(incident.getStatus())
                        .statusDescription(incident.getStatus().getDescription())
                        .build())
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }

    private void validateReportAccess(Incident incident, Member member) {
        if (member.isAdmin()) {
            return; // 관리자는 모든 보고서 접근 가능
        }

        if (member.getRole() == MemberRoleType.CLIENT) {
            if (!incident.getClient().getIdx().equals(member.getIdx())) {
                throw new RestForbiddenException("본인이 등록한 사건의 보고서만 조회할 수 있습니다.");
            }
        } else if (member.getRole() == MemberRoleType.INVESTIGATOR) {
            if (incident.getInvestigator() == null || !incident.getInvestigator().getIdx().equals(member.getIdx())) {
                throw new RestForbiddenException("본인에게 할당된 사건의 보고서만 조회할 수 있습니다.");
            }
        } else {
            throw new RestForbiddenException("보고서에 접근할 권한이 없습니다.");
        }
    }

    public void downloadIncidentFile(Long incidentId, Long fileId, AppUserDetails principal, HttpServletResponse response) {
        Member member = memberDomainService.findByIdxOrThrow(principal.getIdx());
        Incident incident = incidentDomainService.findByIdxOrThrow(incidentId);

        validateIncidentDetailAccess(incident, member);

        IncidentFile incidentFile = incidentFileDomainService.findByIdxOrThrow(fileId);

        if (!incidentFile.getIncident().getIdx().equals(incidentId)) {
            throw new RestBadRequestException("해당 사건에 속하지 않는 파일입니다.");
        }

        if (incidentFile.getIsDeleted()) {
            throw new RestBadRequestException("삭제된 파일입니다.");
        }

        fileService.downloadS3File(incidentFile.getS3Key(), incidentFile.getOriginFileName(), response);
    }

    public void downloadReportFile(Long reportIdx, Long fileIdx, AppUserDetails principal, HttpServletResponse response) {
        Member member = memberDomainService.findByIdxOrThrow(principal.getIdx());
        IncidentReport report = incidentReportDomainService.findByIdxOrThrow(reportIdx);
        Incident incident = report.getIncident();

        validateReportAccess(incident, member);

        IncidentReportFile reportFile = incidentReportFileDomainService.findByIdxOrThrow(fileIdx);

        if (!reportFile.getIncidentReport().getIdx().equals(reportIdx)) {
            throw new RestBadRequestException("해당 보고서에 속하지 않는 파일입니다.");
        }

        if (reportFile.getIsDeleted()) {
            throw new RestBadRequestException("삭제된 파일입니다.");
        }

        fileService.downloadS3File(reportFile.getS3Key(), reportFile.getOriginFileName(), response);
    }
}
