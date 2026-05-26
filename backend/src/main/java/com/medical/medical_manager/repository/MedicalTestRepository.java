package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.MedicalTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MedicalTestRepository extends JpaRepository<MedicalTest, Long> {
	List<MedicalTest> findByProfessionalIdAndPatientIdOrderByPerformedAtDesc(Long professionalId, Long patientId);
	List<MedicalTest> findByProfessionalIdOrderByPerformedAtDesc(Long professionalId);
	List<MedicalTest> findByPatientIdAndProfessionalIdOrderByPerformedAtDesc(Long patientId, Long professionalId);
	List<MedicalTest> findByPatientIdOrderByPerformedAtDesc(Long patientId);
	List<MedicalTest> findByPatientIdAndPerformedAtBetweenOrderByPerformedAtDesc(
			Long patientId,
			LocalDateTime start,
			LocalDateTime end
	);
	List<MedicalTest> findByProfessionalIdAndPerformedAtBetweenOrderByPerformedAtDesc(
			Long professionalId,
			LocalDateTime start,
			LocalDateTime end
	);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);
}
