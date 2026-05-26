package com.medical.medical_manager.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_reminder_log")
public class EmailReminderLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "reminder_key", nullable = false, unique = true, length = 160)
	private String reminderKey;

	@Column(nullable = false, length = 60)
	private String type;

	@Column(name = "recipient_email", nullable = false, length = 120)
	private String recipientEmail;

	@Column(nullable = false, length = 180)
	private String subject;

	@Column(name = "sent_at", nullable = false)
	private LocalDateTime sentAt;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getReminderKey() {
		return reminderKey;
	}

	public void setReminderKey(String reminderKey) {
		this.reminderKey = reminderKey;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getRecipientEmail() {
		return recipientEmail;
	}

	public void setRecipientEmail(String recipientEmail) {
		this.recipientEmail = recipientEmail;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public LocalDateTime getSentAt() {
		return sentAt;
	}

	public void setSentAt(LocalDateTime sentAt) {
		this.sentAt = sentAt;
	}
}
