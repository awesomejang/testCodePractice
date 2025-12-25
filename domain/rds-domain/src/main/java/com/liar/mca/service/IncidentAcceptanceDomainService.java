package com.liar.mca.service;

import com.liar.mca.domain.IncidentAcceptance;
import com.liar.mca.domain.Member;
import com.liar.mca.repository.IncidentAcceptanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IncidentAcceptanceDomainService {
    private final IncidentAcceptanceRepository incidentAcceptanceRepository;

    @Transactional
    public IncidentAcceptance save(IncidentAcceptance incidentAcceptance) {
        return incidentAcceptanceRepository.save(incidentAcceptance);
    }

    @Transactional(readOnly = true)
    public Optional<IncidentAcceptance> findActiveByIncident(Long incidentId) {
        return incidentAcceptanceRepository.findActiveByIncident(incidentId);
    }

    @Transactional(readOnly = true)
    public Optional<IncidentAcceptance> findActiveByIncidentAndInvestigator(Long incidentId, Long investigatorId) {
        return incidentAcceptanceRepository.findActiveByIncidentAndInvestigator(incidentId, investigatorId);
    }

    @Transactional
    public void deactivateCurrentAssignment(Long incidentId) {
        incidentAcceptanceRepository.deactivateByIncident(incidentId);
    }

    @Transactional
    public void forceAcceptBoth(Long incidentId) {
        Optional<IncidentAcceptance> acceptanceOpt = findActiveByIncident(incidentId);
        acceptanceOpt.ifPresent(IncidentAcceptance::forceAcceptBoth);
    }
}