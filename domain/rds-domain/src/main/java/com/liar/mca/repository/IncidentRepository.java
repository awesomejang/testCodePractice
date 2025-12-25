package com.liar.mca.repository;

import com.liar.mca.domain.Incident;
import com.liar.mca.domain.Member;
import com.liar.mca.repository.querydsl.IncidentDslRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long>, IncidentDslRepository {

    @Query("""
        SELECT i
        FROM Incident i
        LEFT JOIN FETCH i.client c
        LEFT JOIN FETCH i.investigator iv
        WHERE i.idx = :idx
    """)
    Optional<Incident> findDetailByIdx(@Param("idx") Long idx);

//    @Query("""
//        SELECT i
//        FROM Incident i
//        LEFT JOIN FETCH i.client c
//        LEFT JOIN FETCH i.investigator iv
//        WHERE i.investigator = :investigator
//        AND i.deleted = false
//        ORDER BY i.updatedAt DESC
//    """)
//    Page<Incident> findByInvestigatorAndNotDeleted(@Param("investigator") Member investigator, Pageable pageable);
}
