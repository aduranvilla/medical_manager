package com.medical.medical_manager.dto.admin;

import java.time.LocalDate;

public record AdminUserDto(
	Long id,
	String username,
	String fullName,
	String email,
	String documentNumber,
	String phoneNumber,
	String role,
	LocalDate dateOfBirth,
	String insuranceNumber,
	String speciality,
	String licenseNumber,
	boolean enabled
) {
}
