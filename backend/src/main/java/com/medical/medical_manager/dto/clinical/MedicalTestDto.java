package com.medical.medical_manager.dto.clinical;

import java.time.LocalDateTime;

public record MedicalTestDto(
	Long id,
	String patientName,
	String professionalName,
	String testName,
	String result,
	LocalDateTime performedAt,
	String notes,
	ClinicalDocumentDto document
) {
}
