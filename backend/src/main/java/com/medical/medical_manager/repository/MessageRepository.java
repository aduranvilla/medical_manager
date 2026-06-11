package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
	List<Message> findByPatientIdOrderBySentAtDesc(Long patientId);

	@Query("select message from Message message "
		+ "where message.recipientUser.id = :recipientUserId and message.readAt is null "
		+ "order by message.sentAt desc")
	List<Message> findUnreadMessagesForRecipient(@Param("recipientUserId") Long recipientUserId);
	List<Message> findByProfessionalIdOrderBySentAtDesc(Long professionalId);

	@Query("select message from Message message "
		+ "where message.patient.id = :patientId and message.professional.id = :professionalId "
		+ "order by message.sentAt asc")
	List<Message> findConversation(
		@Param("patientId") Long patientId,
		@Param("professionalId") Long professionalId
	);

	@Query("select count(message) from Message message "
		+ "where message.recipientUser.id = :recipientUserId and message.readAt is null")
	long countUnreadMessagesForRecipient(@Param("recipientUserId") Long recipientUserId);

	long countByReadAtIsNull();
	long countBySentAtGreaterThanEqual(LocalDateTime start);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);
	void deleteBySenderUserId(Long senderUserId);
	void deleteByRecipientUserId(Long recipientUserId);
}
