package com.medical.medical_manager.dto;

import java.time.LocalDateTime;

public record MessageThreadDto(
		Long patientId,
		String patientName,
		Long professionalId,
		String professionalName,
		String lastMessage,
		LocalDateTime lastMessageAt,
		String lastSenderName,
		long unreadCount
) {
}
