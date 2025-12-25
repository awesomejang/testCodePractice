package com.liar.mca.repository.querydsl;

import com.liar.mca.domain.Incident;
import com.liar.mca.domain.Member;
import com.liar.mca.enums.incident.IncidentStatusType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IncidentDslRepository {

    Page<Incident> findAllForPageList(Pageable pageable);

    Page<Incident> findByClientAndNotDeleted(Member client, Pageable pageable);

    Page<Incident> findByInvestigatorAndNotDeleted(Member investigator, IncidentStatusType statusType, Pageable pageable);
}
