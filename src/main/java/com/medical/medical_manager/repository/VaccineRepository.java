package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Vaccine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface VaccineRepository extends JpaRepository<Vaccine, Long> {
	List<Vaccine> findByPatientIdOrderByAdministeredAtDesc(Long patientId);
	List<Vaccine> findByProfessionalIdOrderByAdministeredAtDesc(Long professionalId);
	List<Vaccine> findByProfessionalIdAndPatientIdOrderByAdministeredAtDesc(Long professionalId, Long patientId);
	List<Vaccine> findByPatientIdAndAdministeredAtBetweenOrderByAdministeredAtDesc(
			Long patientId,
			LocalDate start,
			LocalDate end
	);
	List<Vaccine> findByProfessionalIdAndAdministeredAtBetweenOrderByAdministeredAtDesc(
			Long professionalId,
			LocalDate start,
			LocalDate end
	);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);
}
