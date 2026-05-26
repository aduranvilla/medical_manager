package com.medical.medical_manager.dto;

public record ProfessionalSummaryDto(
		Long id,
		String fullName,
		String documentNumber,
		String specialty
) {
}
