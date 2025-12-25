package com.liar.mca.service;

import com.liar.mca.domain.InvestigatorSpecialties;
import com.liar.mca.domain.Member;
import com.liar.mca.domain.Specialties;
import com.liar.mca.repository.InvestigatorSpecialtiesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvestigatorSpecialtiesDomainService {
    private final InvestigatorSpecialtiesRepository investigatorSpecialtiesRepository;

    @Transactional
    public InvestigatorSpecialties save(InvestigatorSpecialties investigatorSpecialties) {
        return investigatorSpecialtiesRepository.save(investigatorSpecialties);
    }

    @Transactional
    public List<InvestigatorSpecialties> saveAll(List<InvestigatorSpecialties> investigatorSpecialtiesList) {
        return investigatorSpecialtiesRepository.saveAll(investigatorSpecialtiesList);
    }

    @Transactional
    public void deleteBySpecialty(Specialties specialty) {
        List<InvestigatorSpecialties> investigatorSpecialties = investigatorSpecialtiesRepository.findBySpecialtyAndNotDeleted(specialty);
        investigatorSpecialties.forEach(InvestigatorSpecialties::delete);
        investigatorSpecialtiesRepository.saveAll(investigatorSpecialties);
    }

    @Transactional
    public void createInvestigatorSpecialties(Member investigator, List<Specialties> specialties) {
        List<InvestigatorSpecialties> investigatorSpecialtiesList = specialties.stream()
                .map(specialty -> InvestigatorSpecialties.builder()
                        .investigator(investigator)
                        .specialty(specialty)
                        .isDeleted(false)
                        .build())
                .toList();

        saveAll(investigatorSpecialtiesList);
    }

    @Transactional
    public void updateInvestigatorSpecialties(Member investigator, List<Specialties> newSpecialties) {
        // 1. 기존 전문분야 모두 삭제 처리
        List<InvestigatorSpecialties> existingSpecialties = investigatorSpecialtiesRepository.findByInvestigatorAndNotDeleted(investigator);
        existingSpecialties.forEach(InvestigatorSpecialties::delete);
        saveAll(existingSpecialties);

        // 2. 새로운 전문분야 추가
        if (!newSpecialties.isEmpty()) {
            createInvestigatorSpecialties(investigator, newSpecialties);
        }
    }

    @Transactional(readOnly = true)
    public List<InvestigatorSpecialties> findByInvestigatorAndNotDeleted(Member investigator) {
        return investigatorSpecialtiesRepository.findByInvestigatorAndNotDeleted(investigator);
    }
}
