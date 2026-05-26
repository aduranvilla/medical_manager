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
	List<Prescription> findByProfessionalIdAndPatientIdOrderByIssuedAtDesc(Long professionalId, Long patientId);
	List<Prescription> findByActiveTrueAndExpiresAtOrderByIssuedAtAsc(LocalDate expiresAt);
	List<Prescription> findByPatientIdAndActiveTrueAndExpiresAtBetweenOrderByIssuedAtAsc(
			Long patientId,
			LocalDate start,
			LocalDate end
	);
	List<Prescription> findByProfessionalIdAndActiveTrueAndExpiresAtBetweenOrderByIssuedAtAsc(
			Long professionalId,
			LocalDate start,
			LocalDate end
	);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);

	@Modifying
	@Query("""
			update Prescription prescription
			set prescription.active = false
			where prescription.active = true
			and prescription.expiresAt is not null
			and prescription.expiresAt < :today
			""")
	int deactivateExpiredPrescriptions(@Param("today") LocalDate today);
}
