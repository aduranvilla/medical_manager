package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Vaccine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VaccineRepository extends JpaRepository<Vaccine, Long> {
	List<Vaccine> findByPatientIdOrderByAdministeredAtDesc(Long patientId);
	List<Vaccine> findByProfessionalIdOrderByAdministeredAtDesc(Long professionalId);
	List<Vaccine> findByProfessionalIdAndPatientIdOrderByAdministeredAtDesc(Long professionalId, Long patientId);
}
