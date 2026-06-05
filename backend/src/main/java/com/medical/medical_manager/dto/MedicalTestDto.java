package com.medical.medical_manager.dto;

import java.time.LocalDateTime;
import java.util.List;

public record MedicalTestDto(
	Long id,
	String patientName,
	String professionalName,
	String testName,
	String result,
	LocalDateTime performedAt,
	String notes,
	List<ClinicalAttachmentDto> attachments
) {
}
