package com.medical.medical_manager.dto.user;

import java.time.LocalDate;

public record UserProfileDto(
	String username,
	String fullName,
	String email,
	String documentNumber,
	String phoneNumber,
	String role,
	LocalDate dateOfBirth,
	String insuranceNumber,
	String bloodType,
	String allergies,
	String address,
	String speciality,
	String licenseNumber,
	boolean hasProfileImage
) {
}
