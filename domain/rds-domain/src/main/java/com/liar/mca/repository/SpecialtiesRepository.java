package com.liar.mca.repository;

import com.liar.mca.domain.Specialties;
import com.liar.mca.repository.querydsl.SpecialtiesDslRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpecialtiesRepository extends JpaRepository<Specialties, Long>, SpecialtiesDslRepository {

    @Query("SELECT s FROM Specialties s WHERE s.isActive = true ORDER BY s.createdAt DESC")
    List<Specialties> findAllActive();

    @Query("SELECT s FROM Specialties s WHERE s.isActive = true AND s.isDeleted = false ORDER BY s.createdAt DESC")
    List<Specialties> findAllActiveAndNotDeleted();

    @Query("SELECT s FROM Specialties s ORDER BY s.createdAt DESC")
    Page<Specialties> findAllForPage(Pageable pageable);

    Optional<Specialties> findByNameAndIsActiveTrue(String name);

    @Query("""
        SELECT s
        FROM Specialties s
        WHERE s.idx IN :idxList
        AND s.isActive = true
        AND s.isDeleted = false
    """)
    List<Specialties> findAllByIdxAndIsActiveIsTrue(@Param("idxList") List<Long> idxList);
}
