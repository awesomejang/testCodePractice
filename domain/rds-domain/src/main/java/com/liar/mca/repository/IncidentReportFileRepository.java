package com.liar.mca.repository;

import com.liar.mca.domain.IncidentReportFile;
import com.liar.mca.domain.InvestigatorProfileFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentReportFileRepository extends JpaRepository<IncidentReportFile, Long> {

    @Query("""
        SELECT irf
        FROM IncidentReportFile irf
        WHERE irf.idx IN :idxs
        AND irf.isDeleted = false
    """)
    List<IncidentReportFile> findAllByIdxIn(@Param("idxs") List<Long> idxs);

    @Query("""
        SELECT irf
        FROM IncidentReportFile irf
        WHERE irf.incidentReport.idx = :incidentReportIdx
        AND irf.isDeleted = false
        AND irf.isUsed = true
    """)
    List<IncidentReportFile> findByIncidentReportIdxAndNotDeletedAndUsed(@Param("incidentReportIdx") Long incidentReportIdx);

}
