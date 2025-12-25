package com.liar.mca.domain.incident.controller;

import com.liar.mca.domain.Incident;
import com.liar.mca.domain.IncidentReport;
import com.liar.mca.domain.incident.dto.IncidentRequestDto;
import com.liar.mca.domain.incident.dto.IncidentResponseDto;
import com.liar.mca.domain.incident.service.IncidentAcceptanceService;
import com.liar.mca.domain.incident.service.IncidentFacadeService;
import com.liar.mca.domain.incident.service.IncidentFileService;
import com.liar.mca.domain.incident.service.IncidentService;
import com.liar.mca.service.MemberDomainService;
import com.liar.mca.dto.ComResponseDto;
import com.liar.mca.global.dto.PageResponseDto;
import com.liar.mca.global.security.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Tag(name = "사건 관리", description = "사건 등록, 조회, 수정 관련 API")
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/incident")
public class IncidentController {
    private final IncidentService incidentService;
    private final IncidentFileService incidentFileService;
    private final IncidentFacadeService incidentFacadeService;
    private final IncidentAcceptanceService incidentAcceptanceService;
    private final MemberDomainService memberDomainService;

    @Operation(summary = "사건 등록", description = "새로운 사건을 등록합니다.", security = @SecurityRequirement(name = "JWT"))
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.IncidentDto>> createIncident(
            @Valid @RequestBody IncidentRequestDto.IncidentCreateDto incidentCreateDto,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        Incident incidentEntity = incidentFacadeService.saveIncident(incidentCreateDto, principal);
        IncidentResponseDto.IncidentDto incidentDto = IncidentResponseDto.IncidentDto.builder()
                .caseIdx(incidentEntity.getIdx())
                .build();

        return ResponseEntity.ok(ComResponseDto.success(incidentDto));
    }

    @Operation(
        summary = "사건 파일 업로드",
        description = "사건과 관련된 파일들을 업로드합니다. 관리자와 의뢰인만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PostMapping("/files")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<ComResponseDto<List<IncidentResponseDto.FileUploadDto>>> uploadIncidentFiles(
            @Parameter(description = "업로드할 파일들") @RequestPart("files") MultipartFile[] files
    ) {
        return ResponseEntity.ok(ComResponseDto.success(incidentFileService.saveIncidentFile(files)));
    }

    @Operation(
        summary = "보고서 파일 업로드",
        description = "보고서와 관련된 파일들을 업로드합니다. 관리자와 조사관만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PostMapping("/report/files")
    @PreAuthorize("hasAnyRole('ADMIN', 'INVESTIGATOR')")
    public ResponseEntity<ComResponseDto<List<IncidentResponseDto.FileUploadDto>>> uploadReportFiles(
            @Parameter(description = "업로드할 파일들") @RequestPart("files") MultipartFile[] files
    ) {
        return ResponseEntity.ok(ComResponseDto.success(incidentFileService.saveReportFile(files)));
    }

    @Operation(
        summary = "사건 정보 수정",
        description = "기존 사건의 정보를 수정합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PutMapping("/{idx}")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.IncidentDto>> updateIncident(
            @Parameter(description = "수정할 사건 ID") @PathVariable Long idx,
            @Valid @RequestBody IncidentRequestDto.IncidentUpdateDto incidentUpdateDto,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        Incident incidentEntity = incidentFacadeService.updateIncident(idx, incidentUpdateDto, principal);
        IncidentResponseDto.IncidentDto incidentDto = IncidentResponseDto.IncidentDto.builder()
                .caseIdx(incidentEntity.getIdx())
                .build();

        return ResponseEntity.ok(ComResponseDto.success(incidentDto));
    }

    @Operation(
        summary = "사건 목록 조회 (관리자용)",
        description = "모든 사건의 목록을 페이징으로 조회합니다. 관리자만 접근 가능합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ComResponseDto<PageResponseDto<IncidentResponseDto.IncidentPageDto>>> findCaseList(Pageable pageable) {
        PageResponseDto<IncidentResponseDto.IncidentPageDto> pageResponseDto = incidentService.findIncidentForPage(pageable);

        return ResponseEntity.ok(ComResponseDto.success(pageResponseDto));
    }

    @Operation(
        summary = "내 사건 목록 조회",
        description = "현재 사용자가 등록한 사건 목록을 페이징으로 조회합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<ComResponseDto<PageResponseDto<IncidentResponseDto.IncidentPageDto>>> findMyIncident(
            @AuthenticationPrincipal AppUserDetails principal,
            Pageable pageable
    ) {
        PageResponseDto<IncidentResponseDto.IncidentPageDto> incidentPageDto = incidentFacadeService.findByClientAndNotDeleted(principal, pageable);

        return ResponseEntity.ok(ComResponseDto.success(incidentPageDto));
    }

    @Operation(
        summary = "사건 삭제",
        description = "특정 사건을 삭제합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @DeleteMapping("/{idx}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.IncidentDto>> deleteCase(
            @Parameter(description = "삭제할 사건 ID") @PathVariable Long idx,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        Incident incident = incidentFacadeService.deleteIncident(idx, principal);
        IncidentResponseDto.IncidentDto incidentDto = IncidentResponseDto.IncidentDto.builder()
                .caseIdx(incident.getIdx())
                .build();

        return ResponseEntity.ok(ComResponseDto.success(incidentDto));
    }

    @Operation(
        summary = "사건 상세 조회",
        description = "특정 사건의 상세 정보를 조회합니다. 중간보고, 최종보고서, 조사관 전문분야 정보를 포함합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping("/{idx}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT', 'INVESTIGATOR')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.IncidentDetailDto>> findIncidentDetail(
            @Parameter(description = "조회할 사건 ID") @PathVariable Long idx,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        IncidentResponseDto.IncidentDetailDto incidentDetailDto = incidentService.findDetailByIdx(idx, principal);

        return ResponseEntity.ok(ComResponseDto.success(incidentDetailDto));
    }

    @Operation(
        summary = "사건 보고서 등록",
        description = "사건에 보고서를 등록합니다. 종료 혹은 취소된 사건의 보고서 등록은 제한합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PostMapping("/{idx}/report")
    @PreAuthorize("hasAnyRole('ADMIN', 'INVESTIGATOR')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.IncidentReportDto>> reportIncident(
            @PathVariable Long idx,
            @Valid @RequestBody IncidentRequestDto.ReportIncidentDto reportIncidentDto,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        IncidentReport incidentReport = incidentService.reportIncident(idx, reportIncidentDto, principal);
        IncidentResponseDto.IncidentReportDto incidentReportDto = IncidentResponseDto.IncidentReportDto.builder()
                .reportIdx(incidentReport.getIdx())
                .build();

        return ResponseEntity.ok(ComResponseDto.success(incidentReportDto));
    }

    // 보고서 수정
    @Operation(
        summary = "사건 보고서 수정",
        description = "사건에 등록된 보고서를 수정합니다. 완료 혹은 취소된 사건의 보고서 수정은 제한합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PutMapping("/{idx}/report/{reportIdx}")
    @PreAuthorize("hasAnyRole('ADMIN', 'INVESTIGATOR')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.IncidentReportDto>> updateReportIncident(
            @PathVariable Long idx,
            @PathVariable Long reportIdx,
            @Valid @RequestBody IncidentRequestDto.UpdateReportIncidentDto updateReportDto,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        IncidentReport incidentReport = incidentService.updateReportIncident(idx, reportIdx, updateReportDto, principal);
        IncidentResponseDto.IncidentReportDto incidentReportDto = IncidentResponseDto.IncidentReportDto.builder()
                .reportIdx(incidentReport.getIdx())
                .build();

        return ResponseEntity.ok(ComResponseDto.success(incidentReportDto));
    }

    // 보고서 삭제
    @Operation(
        summary = "사건 보고서 삭제",
        description = "사건에 등록된 보고서를 삭제합니다. 완료 혹은 취소된 사건의 보고서 삭제는 제한합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @DeleteMapping("/{idx}/report/{reportIdx}")
    @PreAuthorize("hasAnyRole('ADMIN', 'INVESTIGATOR')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.IncidentReportDto>> deleteReportIncident(
            @PathVariable Long idx,
            @PathVariable Long reportIdx,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        IncidentReport incidentReport = incidentService.deleteReportIncident(idx, reportIdx, principal);
        IncidentResponseDto.IncidentReportDto incidentReportDto = IncidentResponseDto.IncidentReportDto.builder()
                .reportIdx(incidentReport.getIdx())
                .build();

        return ResponseEntity.ok(ComResponseDto.success(incidentReportDto));
    }

    // 조사관 지정 (Client)
    @Operation(
        summary = "조사관 지정",
        description = "사건을 등록 후 담당 조사관을 지정합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PatchMapping("/{idx}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.AcceptanceResultDto>> assignInvestigator(
            @PathVariable Long idx,
            @Valid @RequestBody IncidentRequestDto.AssignInvestigatorDto assignDto,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        IncidentResponseDto.AcceptanceResultDto result = incidentAcceptanceService.assignInvestigator(idx, assignDto, principal.getIdx());

        return ResponseEntity.ok(ComResponseDto.success(result));
    }

    // 조사관 수락
    @Operation(
        summary = "조사관 수락",
        description = "사건 담당을 요청받은 조사관이 해당 사건을 수락합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PatchMapping("/{idx}/accept/investigator")
    @PreAuthorize("hasAnyRole('ADMIN', 'INVESTIGATOR')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.AcceptanceResultDto>> acceptByInvestigator(
            @PathVariable Long idx,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        IncidentResponseDto.AcceptanceResultDto result = incidentAcceptanceService.acceptByInvestigator(idx, principal.getIdx());

        return ResponseEntity.ok(ComResponseDto.success(result));
    }

    // 클라이언트 수락
    @Operation(
        summary = "의뢰인 수락",
        description = "조사관으로부터 담당 수락을 받은 후 의뢰인이 수락하여 진행을 확정합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PatchMapping("/{idx}/accept/client")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.AcceptanceResultDto>> acceptByClient(
            @PathVariable Long idx,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        com.liar.mca.domain.Member member = memberDomainService.findByIdxOrThrow(principal.getIdx());
        IncidentResponseDto.AcceptanceResultDto result = incidentAcceptanceService.acceptByClient(idx, member);

        return ResponseEntity.ok(ComResponseDto.success(result));
    }

    // 조사관 거부
    @Operation(
        summary = "조사관 거부",
        description = "사건 담당을 요청받은 조사관이 담당을 거부합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PatchMapping("/{idx}/reject/investigator")
    @PreAuthorize("hasAnyRole('ADMIN', 'INVESTIGATOR')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.AcceptanceResultDto>> rejectByInvestigator(
            @PathVariable Long idx,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        IncidentResponseDto.AcceptanceResultDto result = incidentAcceptanceService.rejectByInvestigator(idx, principal.getIdx());

        return ResponseEntity.ok(ComResponseDto.success(result));
    }

    // 관리자 강제 상태 변경
    @Operation(
        summary = "사건 상태 강제 변경",
        description = "관리자가 사건의 진행상태, 담당 조사관을 강제로 변경합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @PatchMapping("/{idx}/force-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.AcceptanceResultDto>> forceChangeStatus(
            @PathVariable Long idx,
            @Valid @RequestBody IncidentRequestDto.ForceChangeStatusDto forceChangeDto,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        IncidentResponseDto.AcceptanceResultDto result = incidentAcceptanceService.forceChangeStatus(idx, forceChangeDto, principal.getIdx());

        return ResponseEntity.ok(ComResponseDto.success(result));
    }

    // 수락 상태 조회
    @Operation(
        summary = "사건 수락 상태 조회",
        description = "사건의 조사관 수락 상황을 조회합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping("/{idx}/acceptance")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT', 'INVESTIGATOR')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.IncidentAcceptanceDto>> getAcceptanceStatus(
            @PathVariable Long idx
    ) {
        IncidentResponseDto.IncidentAcceptanceDto acceptanceDto = incidentAcceptanceService.getAcceptanceStatus(idx);

        return ResponseEntity.ok(ComResponseDto.success(acceptanceDto));
    }

    // 조사관이 할당된 사건 목록 조회
    @Operation(
        summary = "할당된 사건 목록 조회",
        description = "조사관이 자신에게 할당된 사건목록을 조회합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping("/assigned")
    @PreAuthorize("hasAnyRole('ADMIN', 'INVESTIGATOR')")
    public ResponseEntity<ComResponseDto<PageResponseDto<IncidentResponseDto.IncidentPageDto>>> findAssignedIncidents(
            @AuthenticationPrincipal AppUserDetails principal,
            IncidentRequestDto.InvestigatorAssignPageDto investigatorAssignPageDto,
            Pageable pageable
    ) {
        PageResponseDto<IncidentResponseDto.IncidentPageDto> incidentPageDto = incidentService.findByInvestigatorAndNotDeleted(principal.getIdx(), investigatorAssignPageDto, pageable);

        return ResponseEntity.ok(ComResponseDto.success(incidentPageDto));
    }

    // 보고서 상세조회
    @Operation(
        summary = "보고서 상세조회",
        description = "보고서를 조회합니다. 최종 보고서를 조회할 경우 해당 사건의 상태가 종료로 변경됩니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping("/reports/{idx}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT', 'INVESTIGATOR')")
    public ResponseEntity<ComResponseDto<IncidentResponseDto.ReportDetailDto>> getReportDetail(
            @PathVariable Long idx,
            @AuthenticationPrincipal AppUserDetails principal
    ) {
        IncidentResponseDto.ReportDetailDto reportDetail = incidentService.getReportDetail(idx, principal);

        return ResponseEntity.ok(ComResponseDto.success(reportDetail));
    }

    // 사건 파일 다운로드
    @Operation(
        summary = "사건 파일 다운로드",
        description = "사건 등록 시 첨부된 파일을 다운로드합니다.",
        security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping("/{idx}/files/{fileId}/download")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT', 'INVESTIGATOR')")
    public void downloadIncidentFile(
            @PathVariable Long idx,
            @PathVariable Long fileId,
            @AuthenticationPrincipal AppUserDetails principal,
            HttpServletResponse response
    ) {
        incidentService.downloadIncidentFile(idx, fileId, principal, response);
    }

    // 보고서 파일 다운로드
    @Operation(
            summary = "보고서 파일 다운로드",
            description = "보고서 등록 시 첨부된 파일을 다운로드합니다.",
            security = @SecurityRequirement(name = "JWT")
    )
    @GetMapping("/reports/{reportIdx}/files/{fileIdx}/download")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT', 'INVESTIGATOR')")
    public void downloadReportFile(
            @PathVariable Long reportIdx,
            @PathVariable Long fileIdx,
            @AuthenticationPrincipal AppUserDetails principal,
            HttpServletResponse response
    ) {
        incidentService.downloadReportFile(reportIdx, fileIdx, principal, response);
    }
}
