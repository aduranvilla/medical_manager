package com.medical.medical_manager.dto.clinical;

import java.time.LocalDate;

public record PrescriptionDto(
	Long id,
	String patientName,
	String professionalName,
	String medication,
	String dosage,
	String instructions,
	LocalDate issuedAt,
	LocalDate expiresAt,
	boolean active,
	boolean chronic,
	String status
) {
}
