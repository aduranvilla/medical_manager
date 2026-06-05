package com.medical.medical_manager.dto;

import java.time.LocalDateTime;

public record ClinicalAttachmentDto(
	Long id,
	String filename,
	Long sizeBytes,
	LocalDateTime uploadedAt
) {
}
