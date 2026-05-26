package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.EmailReminderLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailReminderLogRepository extends JpaRepository<EmailReminderLog, Long> {
	boolean existsByReminderKey(String reminderKey);
}
