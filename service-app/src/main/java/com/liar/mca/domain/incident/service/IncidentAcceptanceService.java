package com.liar.mca.domain.incident.service;

import com.liar.mca.domain.Incident;
import com.liar.mca.domain.IncidentAcceptance;
import com.liar.mca.domain.Member;
import com.liar.mca.domain.incident.dto.IncidentRequestDto;
import com.liar.mca.domain.incident.dto.IncidentResponseDto;
import com.liar.mca.enums.incident.AssignedByType;
import com.liar.mca.enums.incident.IncidentStatusType;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.exception.RestForbiddenException;
import com.liar.mca.service.IncidentAcceptanceDomainService;
import com.liar.mca.service.IncidentDomainService;
import com.liar.mca.service.MemberDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IncidentAcceptanceService {
    private final IncidentDomainService incidentDomainService;
    private final IncidentAcceptanceDomainService incidentAcceptanceDomainService;
    private final MemberDomainService memberDomainService;

    @Transactional
    public IncidentResponseDto.AcceptanceResultDto assignInvestigator(
            Long incidentId,
            IncidentRequestDto.AssignInvestigatorDto assignDto,
            Long clientId) {

        Member client = memberDomainService.findByIdxOrThrow(clientId);
        Incident incident = incidentDomainService.findByIdxOrThrow(incidentId);
        Member investigator = memberDomainService.findActiveByIdxOrThrow(assignDto.getInvestigatorId());

        if (incident.isDeleted()) {
            throw new RestBadRequestException("삭제된 사건입니다.");
        }

        if (!incident.isSameClient(client)) {
            throw new RestForbiddenException("자신의 사건만 조사관을 지정할 수 있습니다.");
        }

        if (incident.getStatus() != IncidentStatusType.PENDING) {
            throw new RestBadRequestException("대기 상태의 사건만 조사관을 지정할 수 있습니다.");
        }

        incidentAcceptanceDomainService.deactivateCurrentAssignment(incidentId);

        IncidentAcceptance acceptance = IncidentAcceptance.builder()
                .incident(incident)
                .investigator(investigator)
                .assignedBy(AssignedByType.CLIENT)
                .assignedByMember(client)
                .build();

        incidentAcceptanceDomainService.save(acceptance);

        incident.assignInvestigator(investigator);
        incident.changeStatus(IncidentStatusType.ASSIGNED);

        return IncidentResponseDto.AcceptanceResultDto.builder()
                .message("조사관이 지정되었습니다. 조사관의 수락을 기다리는 중입니다.")
                .newStatus(IncidentStatusType.ASSIGNED)
                .canProceed(false)
                .build();
    }

    @Transactional
    public IncidentResponseDto.AcceptanceResultDto acceptByInvestigator(Long incidentId, Long investigatorIdx) {
        Member investigator = memberDomainService.findByIdxOrThrow(investigatorIdx);
        IncidentAcceptance acceptance = incidentAcceptanceDomainService
                .findActiveByIncidentAndInvestigator(incidentId, investigator.getIdx())
                .orElseThrow(() -> new RestBadRequestException("할당된 사건이 없습니다."));

        if (acceptance.isInvestigatorAccepted()) {
            throw new RestBadRequestException("이미 수락한 사건입니다.");
        }

        acceptance.acceptByInvestigator();

        Incident incident = acceptance.getIncident();
        if (incident.isDeleted()) {
            throw new RestBadRequestException("삭제된 사건입니다.");
        }

        incident.changeStatus(IncidentStatusType.INVESTIGATOR_ACCEPTED);

        return IncidentResponseDto.AcceptanceResultDto.builder()
                .message("수락되었습니다. 클라이언트의 최종 확인을 기다리는 중입니다.")
                .newStatus(IncidentStatusType.INVESTIGATOR_ACCEPTED)
                .canProceed(false)
                .build();
    }

    @Transactional
    public IncidentResponseDto.AcceptanceResultDto acceptByClient(Long incidentId, Member client) {
        IncidentAcceptance acceptance = incidentAcceptanceDomainService
                .findActiveByIncident(incidentId)
                .orElseThrow(() -> new RestBadRequestException("활성 할당이 없습니다."));

        Incident incident = acceptance.getIncident();
        if (!incident.isSameClient(client)) {
            throw new RestForbiddenException("권한이 없습니다.");
        }

        if (!acceptance.isInvestigatorAccepted()) {
            throw new RestBadRequestException("조사관이 먼저 수락해야 합니다.");
        }

        if (acceptance.isClientAccepted()) {
            throw new RestBadRequestException("이미 수락한 사건입니다.");
        }

        acceptance.acceptByClient();
        incident.changeStatus(IncidentStatusType.IN_PROGRESS);

        return IncidentResponseDto.AcceptanceResultDto.builder()
                .message("모든 당사자가 수락했습니다. 조사를 시작합니다.")
                .newStatus(IncidentStatusType.IN_PROGRESS)
                .canProceed(true)
                .build();
    }

    @Transactional
    public IncidentResponseDto.AcceptanceResultDto rejectByInvestigator(Long incidentId, Long investigatorIdx) {
        Member investigator = memberDomainService.findByIdxOrThrow(investigatorIdx);
        IncidentAcceptance acceptance = incidentAcceptanceDomainService
                .findActiveByIncidentAndInvestigator(incidentId, investigator.getIdx())
                .orElseThrow(() -> new RestBadRequestException("할당된 사건이 없습니다."));

        Incident incident = acceptance.getIncident();
        if (incident.isDeleted()) {
            throw new RestBadRequestException("삭제된 사건입니다.");
        }

        acceptance.deactivate();
        incident.removeInvestigator();
        incident.changeStatus(IncidentStatusType.PENDING);

        return IncidentResponseDto.AcceptanceResultDto.builder()
                .message("사건을 거부했습니다.")
                .newStatus(IncidentStatusType.PENDING)
                .canProceed(false)
                .build();
    }

    @Transactional
    public IncidentResponseDto.AcceptanceResultDto forceChangeStatus(
            Long incidentId,
            IncidentRequestDto.ForceChangeStatusDto forceChangeDto,
            Long adminIdx) {
        Member admin = memberDomainService.findByIdxOrThrow(adminIdx);
        if (!admin.isAdmin()) {
            throw new RestForbiddenException("관리자만 강제 변경할 수 있습니다.");
        }

        Incident incident = incidentDomainService.findByIdxOrThrow(incidentId);
        if (incident.isDeleted()) {
            throw new RestBadRequestException("삭제된 사건입니다.");
        }

        IncidentStatusType oldStatus = incident.getStatus();
        IncidentStatusType newStatus = forceChangeDto.getStatus();

        incident.changeStatus(newStatus);

        String message = "";

        if (newStatus == IncidentStatusType.PENDING) {
            incidentAcceptanceDomainService.deactivateCurrentAssignment(incidentId);
            incident.removeInvestigator();
            message = "상태가 대기로 변경되었습니다. 모든 수락 이력이 초기화되었습니다.";

        } else if (newStatus == IncidentStatusType.IN_PROGRESS && oldStatus != IncidentStatusType.IN_PROGRESS) {
            if (forceChangeDto.getNewInvestigatorId() != null) {
                Member newInvestigator = memberDomainService.findByIdxOrThrow(forceChangeDto.getNewInvestigatorId());
                incidentAcceptanceDomainService.deactivateCurrentAssignment(incidentId);

                IncidentAcceptance newAcceptance = IncidentAcceptance.builder()
                        .incident(incident)
                        .investigator(newInvestigator)
                        .assignedBy(AssignedByType.ADMIN)
                        .assignedByMember(admin)
                        .build();

                newAcceptance.forceAcceptBoth();
                incidentAcceptanceDomainService.save(newAcceptance);
                incident.assignInvestigator(newInvestigator);
            } else {
                // 지정된 조사관을 변경하지 않고 기존 할당에서 admin이 강제 수락시킨 것으로 기록 업데이트
                Optional<IncidentAcceptance> acceptanceOpt = incidentAcceptanceDomainService.findActiveByIncident(incidentId);
                if (acceptanceOpt.isPresent()) {
                    IncidentAcceptance acceptance = acceptanceOpt.get();
                    acceptance.AssignFromAdmin(admin);
                    acceptance.forceAcceptBoth();
                }
            }
            message = "상태가 진행중으로 강제 변경되었습니다.";

        } else if (newStatus == IncidentStatusType.ASSIGNED && forceChangeDto.getNewInvestigatorId() != null) {
            Member newInvestigator = memberDomainService.findByIdxOrThrow(forceChangeDto.getNewInvestigatorId());
            incidentAcceptanceDomainService.deactivateCurrentAssignment(incidentId);

            IncidentAcceptance newAcceptance = IncidentAcceptance.builder()
                    .incident(incident)
                    .investigator(newInvestigator)
                    .assignedBy(AssignedByType.ADMIN)
                    .assignedByMember(admin)
                    .build();

            incidentAcceptanceDomainService.save(newAcceptance);
            incident.assignInvestigator(newInvestigator);
            message = "새로운 조사관이 지정되었습니다.";
        } else {
            message = "상태가 " + newStatus.getDescription() + "로 변경되었습니다.";
        }

        return IncidentResponseDto.AcceptanceResultDto.builder()
                .message(message)
                .newStatus(newStatus)
                .canProceed(true)
                .build();
    }

    @Transactional(readOnly = true)
    public IncidentResponseDto.IncidentAcceptanceDto getAcceptanceStatus(Long incidentId) {
        return incidentAcceptanceDomainService.findActiveByIncident(incidentId)
                .map(acceptance -> IncidentResponseDto.IncidentAcceptanceDto.builder()
                        .investigatorAccepted(acceptance.isInvestigatorAccepted())
                        .investigatorAcceptedAt(acceptance.getInvestigatorAcceptedAt())
                        .clientAccepted(acceptance.isClientAccepted())
                        .clientAcceptedAt(acceptance.getClientAcceptedAt())
                        .bothAccepted(acceptance.isBothAccepted())
                        .build())
                .orElse(null);
    }
}