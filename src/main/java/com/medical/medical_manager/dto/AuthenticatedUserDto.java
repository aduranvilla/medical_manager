package com.medical.medical_manager.dto;

public record AuthenticatedUserDto(
		String username,
		String fullName,
		String role
) {
}
