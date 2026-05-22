package com.medical.medical_manager.dto;

import java.time.LocalDate;

public record UserProfileDto(
		String username,
		String fullName,
		String email,
		String documentNumber,
		String role,
		LocalDate dateOfBirth,
	String insuranceNumber,
	String bloodType,
	String allergies,
	String specialty,
	String licenseNumber
) {
}
