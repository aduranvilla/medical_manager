package com.medical.medical_manager.dto;

import java.time.LocalDateTime;

public record MedicalReportDto(
		Long id,
		String patientName,
		String professionalName,
		String summary,
		String diagnosis,
		String treatmentPlan,
		LocalDateTime createdAt
) {
}
