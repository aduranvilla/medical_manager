package com.medical.medical_manager.dto.appointment;

import java.time.LocalDateTime;

public record AppointmentDto(
	Long id,
	Long patientId,
	String patientName,
	String professionalName,
	LocalDateTime scheduledAt,
	String status,
	String reason,
	String notes
) {
}
