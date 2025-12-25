package com.liar.mca.service;

import com.liar.mca.domain.IncidentFile;
import com.liar.mca.repository.IncidentFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentFileDomainService {
    private final IncidentFileRepository incidentFileRepository;

    // findAllByIdxIn
    @Transactional(readOnly = true)
    public List<IncidentFile> findAllByIdxIn(List<Long> idxList) {
        return incidentFileRepository.findAllByIdxIn(idxList);
    }

    @Transactional
    public List<IncidentFile> saveAll(List<IncidentFile> incidentFileList) {
        return incidentFileRepository.saveAll(incidentFileList);
    }

    @Transactional(readOnly = true)
    public List<IncidentFile> findAllByIncidentIdx(Long incidentIdx) {
        return incidentFileRepository.findAllByIncidentIdx(incidentIdx);
    }

    @Transactional
    public IncidentFile findByIdxOrThrow(Long idx) {
        return incidentFileRepository.findById(idx).orElseThrow(() -> new IllegalArgumentException("해당 파일이 존재하지 않습니다. idx=" + idx));
    }
}
