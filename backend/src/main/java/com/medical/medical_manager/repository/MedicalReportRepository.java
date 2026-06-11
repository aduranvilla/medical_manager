package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.MedicalReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface MedicalReportRepository extends JpaRepository<MedicalReport, Long> {
	List<MedicalReport> findByPatientIdOrderByCreatedAtDesc(Long patientId);
	List<MedicalReport> findByProfessionalIdOrderByCreatedAtDesc(Long professionalId);

	@Query("select report from MedicalReport report "
		+ "where report.professional.id = :professionalId and report.patient.id = :patientId "
		+ "order by report.createdAt desc")
	List<MedicalReport> findReportsForProfessionalAndPatient(
		@Param("professionalId") Long professionalId,
		@Param("patientId") Long patientId
	);

	@Query("select report from MedicalReport report "
		+ "where report.patient.id = :patientId and report.createdAt between :start and :end "
		+ "order by report.createdAt desc")
	List<MedicalReport> findPatientReportsCreatedBetween(
		@Param("patientId") Long patientId,
		@Param("start") LocalDateTime start,
		@Param("end") LocalDateTime end
	);

	long countByCreatedAtGreaterThanEqual(LocalDateTime start);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);
}
