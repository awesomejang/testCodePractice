package com.liar.mca.domain.incident.service;

import com.liar.mca.domain.Incident;
import com.liar.mca.domain.IncidentFile;
import com.liar.mca.domain.Member;
import com.liar.mca.domain.incident.dto.IncidentRequestDto;
import com.liar.mca.domain.incident.dto.IncidentResponseDto;
import com.liar.mca.domain.member.service.MemberService;
import com.liar.mca.enums.member.MemberRoleType;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.global.dto.PageResponseDto;
import com.liar.mca.global.security.AppUserDetails;
import com.liar.mca.service.IncidentDomainService;
import com.liar.mca.service.MemberDomainService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentFacadeService {
    private final IncidentService incidentService;
    private final IncidentFileService incidentFileService;
    private final MemberService memberService;

    private final IncidentDomainService incidentDomainService;
    private final MemberDomainService memberDomainService;

    @Transactional
    public Incident saveIncident(IncidentRequestDto.IncidentCreateDto incidentCreateDto, AppUserDetails principal) {
        Long memberIdx = principal.getIdx();
        Member client = memberService.getMemberByIdx(memberIdx).orElseThrow(() -> new RestBadRequestException("존재하지 않는 회원입니다."));

        Incident incidentEntity = incidentService.createIncident(incidentCreateDto, client);

        List<IncidentFile> incidentFiles = incidentFileService.getCaseFilesByIds(incidentCreateDto.getCaseFileIdxList());
        incidentFiles.forEach(caseFile -> {
            caseFile.changeIsUsed(true);
            caseFile.changeCaseEntity(incidentEntity);
        });

        return incidentEntity;
    }

    @Transactional
    public Incident updateIncident(Long caseIdx, IncidentRequestDto.@Valid IncidentUpdateDto incidentUpdateDto, AppUserDetails principal) {
        Incident incidentEntity = incidentDomainService.findByIdxOrThrow(caseIdx);
        Member member = memberDomainService.findByIdxOrThrow(principal.getIdx());

        if (!incidentEntity.isSameClient(member) && !member.isAdmin()) {
            throw new RestBadRequestException("본인의 사건만 수정할 수 있습니다.");
        }

        incidentEntity.changeTitle(incidentUpdateDto.getTitle());
        incidentEntity.changeContent(incidentUpdateDto.getContent());

        if (incidentUpdateDto.getFileToDelete() != null && !incidentUpdateDto.getFileToDelete().isEmpty()) {
            List<IncidentFile> incidentFileEntities = incidentFileService.getCaseFilesByIds(incidentUpdateDto.getFileToDelete());
            for (IncidentFile incidentFileEntity : incidentFileEntities) {
                if (incidentFileEntity.getIncident() == incidentEntity) {
                    incidentFileEntity.delete();
                }
            }
        }

        if (incidentUpdateDto.getFileToAdd() != null && !incidentUpdateDto.getFileToAdd().isEmpty()) {
            List<IncidentFile> incidentFileEntities = incidentFileService.getCaseFilesByIds(incidentUpdateDto.getFileToAdd());
            for (IncidentFile incidentFileEntity : incidentFileEntities) {
                incidentFileEntity.changeCaseEntity(incidentEntity);
            }
        }

        return incidentEntity;
    }

    @Transactional
    public Incident deleteIncident(Long caseIdx, AppUserDetails principal) {
        Incident incident = incidentDomainService.findByIdxOrThrow(caseIdx);
        Member member = memberDomainService.findByIdxOrThrow(principal.getIdx());

        if (!incident.isSameClient(member) && !member.isAdmin()) {
            throw new RestBadRequestException("본인의 사건만 삭제할 수 있습니다.");
        }

        incident.delete();
        incidentFileService.deleteCaseFile(incident.getIdx());

        return incident;
    }

    @Transactional
    public PageResponseDto<IncidentResponseDto.IncidentPageDto> findByClientAndNotDeleted(AppUserDetails principal, Pageable pageable) {
        Member member = memberDomainService.findByIdxOrThrow(principal.getIdx());

        if (member.getRole() == MemberRoleType.INVESTIGATOR) {
            throw new RestBadRequestException("조회 권한이 없습니다.");
        }

        return incidentService.findByClientAndNotDeleted(member, pageable);
    }

    @Transactional
    public void reportIncident(Long idx, IncidentRequestDto.@Valid ReportIncidentDto reportIncidentDto, AppUserDetails principal) {
        principal.getIdx();
    }
}
