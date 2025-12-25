package com.liar.mca.repository.querydsl;

import com.liar.mca.domain.InvestigatorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface InvestigatorProfileDslRepository {

    Page<InvestigatorProfile> findAvailableInvestigators(Long specialtyIdx, Pageable pageable);

    Map<Long, List<com.liar.mca.domain.InvestigatorSpecialties>> findInvestigatorSpecialtiesByInvestigatorIds(List<Long> investigatorIds);
}