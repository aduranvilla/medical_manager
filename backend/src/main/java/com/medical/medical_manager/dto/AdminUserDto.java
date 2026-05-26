package com.medical.medical_manager.dto;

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
