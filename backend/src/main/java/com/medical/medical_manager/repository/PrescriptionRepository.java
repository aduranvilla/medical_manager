package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
	List<Prescription> findByPatientIdOrderByIssuedAtDesc(Long patientId);
	List<Prescription> findByProfessionalIdOrderByIssuedAtDesc(Long professionalId);

	@Query("select prescription from Prescription prescription "
		+ "where prescription.professional.id = :professionalId and prescription.patient.id = :patientId "
		+ "order by prescription.issuedAt desc")
	List<Prescription> findPrescriptionsForProfessionalAndPatient(
		@Param("professionalId") Long professionalId,
		@Param("patientId") Long patientId
	);

	@Query("select prescription from Prescription prescription "
		+ "where prescription.active = true and prescription.expiresAt = :expiresAt "
		+ "order by prescription.issuedAt asc")
	List<Prescription> findActivePrescriptionsExpiringOn(@Param("expiresAt") LocalDate expiresAt);

	@Query("select prescription from Prescription prescription "
		+ "where prescription.patient.id = :patientId and prescription.active = true "
		+ "and prescription.expiresAt between :start and :end "
		+ "order by prescription.issuedAt asc")
	List<Prescription> findActivePatientPrescriptionsExpiringBetween(
		@Param("patientId") Long patientId,
		@Param("start") LocalDate start,
		@Param("end") LocalDate end
	);

	long countByIssuedAtGreaterThanEqual(LocalDate start);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);

	@Modifying
	@Query("update Prescription prescription set prescription.active = false "
		+ "where prescription.active = true and prescription.expiresAt is not null "
		+ "and prescription.expiresAt < :today")
	int deactivateExpiredPrescriptions(@Param("today") LocalDate today);
}
