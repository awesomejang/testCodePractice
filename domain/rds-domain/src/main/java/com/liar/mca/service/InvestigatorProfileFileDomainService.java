package com.liar.mca.service;

import com.liar.mca.domain.InvestigatorProfileFile;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.repository.InvestigatorProfileFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InvestigatorProfileFileDomainService {
    private final InvestigatorProfileFileRepository investigatorProfileFileRepository;

    @Transactional
    public InvestigatorProfileFile save(InvestigatorProfileFile investigatorProfileFile) {
        return investigatorProfileFileRepository.save(investigatorProfileFile);
    }

    public Optional<InvestigatorProfileFile> findById(Long id) {
        return investigatorProfileFileRepository.findById(id);
    }

    // saveAll
    @Transactional
    public List<InvestigatorProfileFile> saveAll(List<InvestigatorProfileFile> files) {
        return investigatorProfileFileRepository.saveAll(files);
    }

    @Transactional(readOnly = true)
    public InvestigatorProfileFile findByIdOrThrow(Long id) {
        return investigatorProfileFileRepository.findById(id)
                .orElseThrow(() -> new RestBadRequestException("프로필 파일을 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public List<InvestigatorProfileFile> findOptByInvestigatorProfileIdx(Long investigatorProfileIdx) {
        return investigatorProfileFileRepository.findAllByInvestigatorProfileIdx(investigatorProfileIdx);
    }

    @Transactional(readOnly = true)
    public List<InvestigatorProfileFile> findActiveByInvestigatorProfileIdx(Long investigatorProfileIdx) {
        return investigatorProfileFileRepository.findActiveByInvestigatorProfileIdx(investigatorProfileIdx);
    }

}