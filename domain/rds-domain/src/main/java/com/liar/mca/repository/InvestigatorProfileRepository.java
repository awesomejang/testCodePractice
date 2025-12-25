package com.liar.mca.repository;

import com.liar.mca.domain.InvestigatorProfile;
import com.liar.mca.repository.querydsl.InvestigatorProfileDslRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InvestigatorProfileRepository extends JpaRepository<InvestigatorProfile, Long>, InvestigatorProfileDslRepository {

    @Query("""
        SELECT ip
        FROM InvestigatorProfile ip
        JOIN FETCH ip.member m
        WHERE m.idx = :memberIdx
        AND m.deleted = false
    """)
    Optional<InvestigatorProfile> findByMemberIdx(@Param("memberIdx") Long memberIdx);
}
