package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Professional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfessionalRepository extends JpaRepository<Professional, Long> {
	Optional<Professional> findByUserAccountUsername(String username);
	Optional<Professional> findByUserAccountId(Long userAccountId);
	List<Professional> findAllByOrderByUserAccountFullNameAsc();
}
