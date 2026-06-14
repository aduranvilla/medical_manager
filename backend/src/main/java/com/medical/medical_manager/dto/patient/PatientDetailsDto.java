package com.medical.medical_manager.dto.patient;

import java.time.LocalDate;

public record PatientDetailsDto(
	Long id,
	String username,
	String fullName,
	String email,
	String documentNumber,
	LocalDate dateOfBirth,
	String insuranceNumber,
	String bloodType,
	String allergies,
	String address,
	boolean enabled
) {
}
