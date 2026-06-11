package com.medical.medical_manager.dto.user;

public record AuthenticatedUserDto(
	String username,
	String fullName,
	String role
) {
}
