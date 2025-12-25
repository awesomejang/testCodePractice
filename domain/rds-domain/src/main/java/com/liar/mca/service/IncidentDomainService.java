package com.liar.mca.service;

import com.liar.mca.domain.Incident;
import com.liar.mca.domain.Member;
import com.liar.mca.enums.incident.IncidentStatusType;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IncidentDomainService {
    private final IncidentRepository incidentRepository;

    // save
    @Transactional
    public Incident saveCase(Incident incidentEntity) {
        return incidentRepository.save(incidentEntity);
    }

    @Transactional(readOnly = true)
    public Incident findByIdxOrThrow(Long idx) {
        return incidentRepository.findById(idx).orElseThrow(() -> new RestBadRequestException("해당 사건이 존재하지 않습니다."));
    }

    @Transactional(readOnly = true)
    public Page<Incident> findAllForPage(Pageable pageable) {
        return incidentRepository.findAllForPageList(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Incident> findByClientAndNotDeleted(Member client, Pageable pageable) {
        return incidentRepository.findByClientAndNotDeleted(client, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Incident> findDetailByIdx(Long idx) {
        return incidentRepository.findDetailByIdx(idx);
    }

    @Transactional(readOnly = true)
    public Page<Incident> findByInvestigatorAndNotDeleted(Member investigator, IncidentStatusType statusType, Pageable pageable) {
        return incidentRepository.findByInvestigatorAndNotDeleted(investigator, statusType, pageable);
    }
}
