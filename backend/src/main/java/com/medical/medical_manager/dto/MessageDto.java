package com.medical.medical_manager.dto;

import java.time.LocalDateTime;

public record MessageDto(
		Long id,
		Long patientId,
		String patientName,
		Long professionalId,
		String professionalName,
		String senderUsername,
		String senderName,
		String senderRole,
		String recipientUsername,
		String recipientName,
		String content,
		LocalDateTime sentAt,
		LocalDateTime readAt,
		boolean sentByCurrentUser
) {
}
