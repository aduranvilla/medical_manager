package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
	Optional<Patient> findByUserAccountUsername(String username);
	Optional<Patient> findByUserAccountId(Long userAccountId);
	List<Patient> findAllByOrderByUserAccountFullNameAsc();
}
