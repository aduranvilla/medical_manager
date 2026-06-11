package com.medical.medical_manager.dto.clinical;

import java.time.LocalDateTime;

public record ClinicalDocumentDto(
	Long id,
	String filename,
	Long sizeBytes,
	LocalDateTime uploadedAt
) {
}
