package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.MedicalReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MedicalReportRepository extends JpaRepository<MedicalReport, Long> {
	List<MedicalReport> findByPatientIdOrderByCreatedAtDesc(Long patientId);
	List<MedicalReport> findByProfessionalIdOrderByCreatedAtDesc(Long professionalId);
	List<MedicalReport> findByProfessionalIdAndPatientIdOrderByCreatedAtDesc(Long professionalId, Long patientId);
	List<MedicalReport> findByPatientIdAndCreatedAtBetweenOrderByCreatedAtDesc(
			Long patientId,
			LocalDateTime start,
			LocalDateTime end
	);
	List<MedicalReport> findByProfessionalIdAndCreatedAtBetweenOrderByCreatedAtDesc(
			Long professionalId,
			LocalDateTime start,
			LocalDateTime end
	);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);
}
