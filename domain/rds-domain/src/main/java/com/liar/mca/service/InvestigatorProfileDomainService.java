package com.liar.mca.service;

import com.liar.mca.domain.InvestigatorProfile;
import com.liar.mca.domain.InvestigatorSpecialties;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.repository.InvestigatorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InvestigatorProfileDomainService {
    private final InvestigatorProfileRepository investigatorProfileRepository;

    @Transactional
    public InvestigatorProfile save(InvestigatorProfile investigatorProfile) {
        return investigatorProfileRepository.save(investigatorProfile);
    }

    @Transactional(readOnly = true)
    public Optional<InvestigatorProfile> findById(Long id) {
        return investigatorProfileRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public InvestigatorProfile findByIdOrThrow(Long id) {
        return investigatorProfileRepository.findById(id)
                .orElseThrow(() -> new RestBadRequestException("수사관 프로필을 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public Page<InvestigatorProfile> findAvailableInvestigators(Long specialtyIdx, Pageable pageable) {
        return investigatorProfileRepository.findAvailableInvestigators(specialtyIdx, pageable);
    }

    @Transactional(readOnly = true)
    public Map<Long, List<InvestigatorSpecialties>> findInvestigatorSpecialtiesByInvestigatorIds(List<Long> investigatorIds) {
        return investigatorProfileRepository.findInvestigatorSpecialtiesByInvestigatorIds(investigatorIds);
    }

    @Transactional(readOnly = true)
    public Optional<InvestigatorProfile> findByMemberIdx(Long memberId) {
        return investigatorProfileRepository.findByMemberIdx(memberId);
    }
}
