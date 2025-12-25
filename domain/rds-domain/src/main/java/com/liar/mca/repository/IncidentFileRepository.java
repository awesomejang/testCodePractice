package com.liar.mca.repository;

import com.liar.mca.domain.IncidentFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentFileRepository extends JpaRepository<IncidentFile, Long> {

    List<IncidentFile> findAllByIdxIn(List<Long> idxList);

    List<IncidentFile> findAllByIncidentIdx(Long incidentIdx);
}
