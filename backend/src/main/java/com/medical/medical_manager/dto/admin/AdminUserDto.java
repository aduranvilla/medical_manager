package com.medical.medical_manager.dto.admin;

public record AdminUserDto(
	Long id,
	String username,
	String fullName,
	String email,
	String documentNumber,
	String role,
	boolean enabled
) {
}
