package com.liar.mca.service;

import com.liar.mca.domain.IncidentReport;
import com.liar.mca.repository.IncidentReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class IncidentReportDomainService {
    private final IncidentReportRepository incidentReportRepository;

    @Transactional
    public IncidentReport save(IncidentReport incidentReport) {
        return incidentReportRepository.save(incidentReport);
    }

    @Transactional(readOnly = true)
    public List<IncidentReport> findByIncidentIdx(Long incidentIdx) {
        return incidentReportRepository.findByIncidentIdx(incidentIdx);
    }

    @Transactional(readOnly = true)
    public IncidentReport findByIdxOrThrow(Long idx) {
        return incidentReportRepository.findById(idx).orElseThrow(() -> new RuntimeException("해당 사건 보고서가 존재하지 않습니다."));
    }
}
