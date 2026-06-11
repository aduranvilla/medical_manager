package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Vaccine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface VaccineRepository extends JpaRepository<Vaccine, Long> {
	List<Vaccine> findByPatientIdOrderByAdministeredAtDesc(Long patientId);
	List<Vaccine> findByProfessionalIdOrderByAdministeredAtDesc(Long professionalId);

	@Query("select vaccine from Vaccine vaccine "
		+ "where vaccine.professional.id = :professionalId and vaccine.patient.id = :patientId "
		+ "order by vaccine.administeredAt desc")
	List<Vaccine> findVaccinesForProfessionalAndPatient(
		@Param("professionalId") Long professionalId,
		@Param("patientId") Long patientId
	);

	@Query("select vaccine from Vaccine vaccine "
		+ "where vaccine.patient.id = :patientId and vaccine.administeredAt between :start and :end "
		+ "order by vaccine.administeredAt desc")
	List<Vaccine> findPatientVaccinesAdministeredBetween(
		@Param("patientId") Long patientId,
		@Param("start") LocalDate start,
		@Param("end") LocalDate end
	);

	long countByAdministeredAtGreaterThanEqual(LocalDate start);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);
}
