package com.medical.medical_manager.dto;

import java.time.LocalDateTime;

public record PatientAlertDto(
		String type,
		String title,
		String description,
		String professionalName,
		String patientName,
		LocalDateTime date,
		String severity
) {
}
