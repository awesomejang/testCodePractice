package com.liar.mca.repository;

import com.liar.mca.domain.IncidentReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentReportRepository extends JpaRepository<IncidentReport, Long> {

    // findByIncident
    @Query("""
        SELECT ir
        FROM IncidentReport ir
        WHERE ir.incident.idx = :incidentId
        AND ir.isDeleted = false
        ORDER BY ir.updatedAt DESC
    """)
    List<IncidentReport> findByIncidentIdx(@Param("incidentId") Long incidentId);
}
