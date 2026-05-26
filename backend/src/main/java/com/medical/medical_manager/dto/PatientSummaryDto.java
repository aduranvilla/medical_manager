package com.medical.medical_manager.dto;

public record PatientSummaryDto(
		Long id,
		String fullName,
		String documentNumber,
		String insuranceNumber
) {
}
