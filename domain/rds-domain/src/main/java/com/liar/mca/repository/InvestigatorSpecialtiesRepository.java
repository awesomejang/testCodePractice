package com.liar.mca.repository;

import com.liar.mca.domain.InvestigatorSpecialties;
import com.liar.mca.domain.Member;
import com.liar.mca.domain.Specialties;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvestigatorSpecialtiesRepository extends JpaRepository<InvestigatorSpecialties, Long> {

    @Query("SELECT is FROM InvestigatorSpecialties is WHERE is.specialty = :specialty AND is.isDeleted = false")
    List<InvestigatorSpecialties> findBySpecialtyAndNotDeleted(@Param("specialty") Specialties specialty);

    @Query("SELECT is FROM InvestigatorSpecialties is WHERE is.investigator = :investigator AND is.isDeleted = false")
    List<InvestigatorSpecialties> findByInvestigatorAndNotDeleted(@Param("investigator") Member investigator);
}
