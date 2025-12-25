package com.liar.mca.service;

import com.liar.mca.domain.IncidentReportFile;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.repository.IncidentReportFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentReportFileDomainService {
    private final IncidentReportFileRepository incidentReportFileRepository;

    // saveAll
    @Transactional
    public List<IncidentReportFile> saveAll(List<IncidentReportFile> files) {
        return incidentReportFileRepository.saveAll(files);
    }

    @Transactional(readOnly = true)
    public List<IncidentReportFile> findAllByIdxIn(List<Long> idxs) {
        return incidentReportFileRepository.findAllByIdxIn(idxs);
    }

    @Transactional(readOnly = true)
    public List<IncidentReportFile> findByIncidentReportIdxAndNotDeletedAndUsed(Long incidentReportIdx) {
        return incidentReportFileRepository.findByIncidentReportIdxAndNotDeletedAndUsed(incidentReportIdx);
    }

    @Transactional(readOnly = true)
    public IncidentReportFile findByIdxOrThrow(Long idx) {
        return incidentReportFileRepository.findById(idx)
                .orElseThrow(() -> new RestBadRequestException("파일을 찾을 수 없습니다."));
    }
}
