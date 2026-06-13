package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.QuickNote;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuickNoteRepository extends JpaRepository<QuickNote, Long> {
	List<QuickNote> findByProfessionalIdOrderByCreatedAtDesc(Long professionalId);
	Optional<QuickNote> findByIdAndProfessionalId(Long id, Long professionalId);
	void deleteByProfessionalId(Long professionalId);
}
