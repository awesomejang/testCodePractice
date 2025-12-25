package com.liar.mca.service;

import com.liar.mca.domain.Specialties;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.repository.SpecialtiesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SpecialtiesDomainService {
    private final SpecialtiesRepository specialtiesRepository;

    @Transactional
    public Specialties save(Specialties specialties) {
        return specialtiesRepository.save(specialties);
    }

    public Page<Specialties> findAllForPage(Pageable pageable) {
        return specialtiesRepository.findAllForPage(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Specialties> findAllForPageWithSearch(String name, Pageable pageable) {
        return specialtiesRepository.findAllForPageWithSearch(name, pageable);
    }

    public List<Specialties> findAllActive() {
        return specialtiesRepository.findAllActive();
    }

    @Transactional(readOnly = true)
    public List<Specialties> findAllActiveAndNotDeleted() {
        return specialtiesRepository.findAllActiveAndNotDeleted();
    }

    @Transactional(readOnly = true)
    public Optional<Specialties> findById(Long id) {
        return specialtiesRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Specialties> findAllByIdxIn(List<Long> idxList) {
        return specialtiesRepository.findAllById(idxList);
    }

    @Transactional(readOnly = true)
    public Specialties findByIdOrThrow(Long id) {
        return specialtiesRepository.findById(id)
                .orElseThrow(() -> new RestBadRequestException("전문 분야를 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public Optional<Specialties> findByNameAndActive(String name) {
        return specialtiesRepository.findByNameAndIsActiveTrue(name);
    }

    @Transactional
    public void delete(Specialties specialties) {
        specialtiesRepository.delete(specialties);
    }

    @Transactional(readOnly = true)
    public List<Specialties> findAllByIdxAndIsActiveIsTrue(List<Long> idxList) {
        return specialtiesRepository.findAllByIdxAndIsActiveIsTrue(idxList);
    }
}
