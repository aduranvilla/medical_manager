package com.medical.medical_manager.dto;

import java.time.LocalDateTime;

public record AppointmentDto(
		Long id,
		String patientName,
		String professionalName,
		LocalDateTime scheduledAt,
		String status,
		String reason,
		String notes
) {
}
