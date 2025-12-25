package com.liar.mca.repository.querydsl;

import com.liar.mca.domain.Specialties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SpecialtiesDslRepository {

    Page<Specialties> findAllForPageWithSearch(String name, Pageable pageable);
}