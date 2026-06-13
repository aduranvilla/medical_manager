package com.medical.medical_manager.dto.user;

import java.time.LocalDateTime;

public record ProfileImageDto(
	Long id,
	String filename,
	Long sizeBytes,
	String contentType,
	LocalDateTime uploadedAt
) {
}
