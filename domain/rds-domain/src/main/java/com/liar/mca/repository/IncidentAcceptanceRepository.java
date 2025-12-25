package com.liar.mca.repository;

import com.liar.mca.domain.IncidentAcceptance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface IncidentAcceptanceRepository extends JpaRepository<IncidentAcceptance, Long> {

    @Query("""
            SELECT ia
            FROM IncidentAcceptance ia
            WHERE ia.incident.idx = :incidentId
            AND ia.active = true
    """)
    Optional<IncidentAcceptance> findActiveByIncident(@Param("incidentId") Long incidentId);

    @Query("""
            SELECT ia
            FROM IncidentAcceptance ia
            WHERE ia.incident.idx = :incidentId
            AND ia.investigator.idx = :investigatorId
            AND ia.active = true
    """)
    Optional<IncidentAcceptance> findActiveByIncidentAndInvestigator(
            @Param("incidentId") Long incidentId,
            @Param("investigatorId") Long investigatorId);

    @Modifying
    @Query("""
            UPDATE IncidentAcceptance ia
                SET ia.active = false
            WHERE ia.incident.idx = :incidentId
            AND ia.active = true
    """)
    void deactivateByIncident(@Param("incidentId") Long incidentId);
}