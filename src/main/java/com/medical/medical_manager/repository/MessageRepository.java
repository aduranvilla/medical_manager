package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
	List<Message> findByPatientIdOrderBySentAtDesc(Long patientId);
	List<Message> findByProfessionalIdOrderBySentAtDesc(Long professionalId);
	List<Message> findByPatientIdAndProfessionalIdOrderBySentAtAsc(Long patientId, Long professionalId);
	long countByRecipientUserIdAndReadAtIsNull(Long recipientUserId);
}
