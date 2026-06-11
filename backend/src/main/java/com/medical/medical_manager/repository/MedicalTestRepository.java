package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.MedicalTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface MedicalTestRepository extends JpaRepository<MedicalTest, Long> {
	List<MedicalTest> findByProfessionalIdOrderByPerformedAtDesc(Long professionalId);
	List<MedicalTest> findByPatientIdOrderByPerformedAtDesc(Long patientId);

	@Query("select medicalTest from MedicalTest medicalTest "
		+ "where medicalTest.professional.id = :professionalId and medicalTest.patient.id = :patientId "
		+ "order by medicalTest.performedAt desc")
	List<MedicalTest> findTestsForProfessionalAndPatient(
		@Param("professionalId") Long professionalId,
		@Param("patientId") Long patientId
	);

	@Query("select medicalTest from MedicalTest medicalTest "
		+ "where medicalTest.patient.id = :patientId and medicalTest.performedAt between :start and :end "
		+ "order by medicalTest.performedAt desc")
	List<MedicalTest> findPatientTestsPerformedBetween(
		@Param("patientId") Long patientId,
		@Param("start") LocalDateTime start,
		@Param("end") LocalDateTime end
	);

	long countByPerformedAtGreaterThanEqual(LocalDateTime start);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);
}
