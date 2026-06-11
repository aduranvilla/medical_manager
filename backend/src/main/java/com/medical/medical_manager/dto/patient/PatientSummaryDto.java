package com.medical.medical_manager.dto.patient;

public record PatientSummaryDto(
	Long id,
	String fullName,
	String documentNumber,
	String insuranceNumber
) {
}
