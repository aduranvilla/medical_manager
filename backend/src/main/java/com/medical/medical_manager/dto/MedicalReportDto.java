package com.medical.medical_manager.dto;

import java.time.LocalDateTime;
import java.util.List;

public record MedicalReportDto(
	Long id,
	String patientName,
	String professionalName,
	String summary,
	String diagnosis,
	String treatmentPlan,
	LocalDateTime createdAt,
	List<ClinicalAttachmentDto> attachments
) {
}
