package com.medical.medical_manager.dto.professional;

public record ProfessionalSummaryDto(
	Long id,
	String fullName,
	String documentNumber,
	String speciality
) {
}
