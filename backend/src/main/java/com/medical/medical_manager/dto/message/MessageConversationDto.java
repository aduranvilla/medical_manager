package com.medical.medical_manager.dto.message;

import java.time.LocalDateTime;

public record MessageConversationDto(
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
