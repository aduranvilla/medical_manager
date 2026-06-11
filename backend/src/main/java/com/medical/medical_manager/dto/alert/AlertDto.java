package com.medical.medical_manager.dto.alert;

import java.time.LocalDateTime;

public record AlertDto(
	String type,
	String title,
	String description,
	String professionalName,
	String patientName,
	LocalDateTime date,
	String severity
) {
}
