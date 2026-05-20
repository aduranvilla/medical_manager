package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.MedicalTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalTestRepository extends JpaRepository<MedicalTest, Long> {
	List<MedicalTest> findByProfessionalIdAndPatientIdOrderByPerformedAtDesc(Long professionalId, Long patientId);
	List<MedicalTest> findByProfessionalIdOrderByPerformedAtDesc(Long professionalId);
	List<MedicalTest> findByPatientIdAndProfessionalIdOrderByPerformedAtDesc(Long patientId, Long professionalId);
	List<MedicalTest> findByPatientIdOrderByPerformedAtDesc(Long patientId);
}
