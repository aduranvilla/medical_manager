package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
	List<Message> findByPatientIdOrderBySentAtDesc(Long patientId);
	List<Message> findByRecipientUserIdAndReadAtIsNullOrderBySentAtDesc(Long recipientUserId);
	List<Message> findByProfessionalIdOrderBySentAtDesc(Long professionalId);
	List<Message> findByPatientIdAndProfessionalIdOrderBySentAtAsc(Long patientId, Long professionalId);
	long countByRecipientUserIdAndReadAtIsNull(Long recipientUserId);
	long countByReadAtIsNull();
	long countBySentAtGreaterThanEqual(LocalDateTime start);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);
	void deleteBySenderUserId(Long senderUserId);
	void deleteByRecipientUserId(Long recipientUserId);
}
