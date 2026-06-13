package com.medical.medical_manager.dto.clinical;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record VaccineDto(
	Long id,
	String patientName,
	String professionalName,
	String name,
	String dose,
	LocalDate administeredAt,
	LocalDate nextDoseAt,
	String notes,
	LocalDateTime createdAt
) {
}
