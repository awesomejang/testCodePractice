package com.liar.mca.repository;

import com.liar.mca.domain.InvestigatorProfileFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvestigatorProfileFileRepository extends JpaRepository<InvestigatorProfileFile, Long> {

    @Query("""
        SELECT ipf
        FROM InvestigatorProfileFile ipf
        WHERE ipf.investigatorProfile.idx = :investigatorProfileIdx
    """)
    List<InvestigatorProfileFile> findAllByInvestigatorProfileIdx(@Param("investigatorProfileIdx") Long investigatorProfileIdx);

    @Query("""
        SELECT ipf
        FROM InvestigatorProfileFile ipf
        WHERE ipf.investigatorProfile.idx = :investigatorProfileIdx
        AND ipf.isUsed = true
        AND ipf.isDeleted = false
    """)
    List<InvestigatorProfileFile> findActiveByInvestigatorProfileIdx(@Param("investigatorProfileIdx") Long investigatorProfileIdx);
}