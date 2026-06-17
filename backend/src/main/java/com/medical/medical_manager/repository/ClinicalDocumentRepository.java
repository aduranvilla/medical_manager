package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.ClinicalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClinicalDocumentRepository extends JpaRepository<ClinicalDocument, Long> {
	boolean existsByMedicalReportId(Long medicalReportId);
	boolean existsByMedicalTestId(Long medicalTestId);
	Optional<ClinicalDocument> findByMedicalReportId(Long medicalReportId);
	Optional<ClinicalDocument> findByMedicalTestId(Long medicalTestId);
	List<ClinicalDocument> findByMedicalReportPatientId(Long patientId);
	List<ClinicalDocument> findByMedicalReportProfessionalId(Long professionalId);
	List<ClinicalDocument> findByMedicalTestPatientId(Long patientId);
	List<ClinicalDocument> findByMedicalTestProfessionalId(Long professionalId);
}
