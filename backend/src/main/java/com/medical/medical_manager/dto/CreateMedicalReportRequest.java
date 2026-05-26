package com.medical.medical_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateMedicalReportRequest(
		@NotNull(message = "El paciente es obligatorio")
		Long patientId,
		@NotBlank(message = "El resumen es obligatorio")
		@Size(max = 1000, message = "El resumen no puede superar los 1000 caracteres")
		String summary,
		@NotBlank(message = "El diagnóstico es obligatorio")
		@Size(max = 500, message = "El diagnóstico no puede superar los 500 caracteres")
		String diagnosis,
		@Size(max = 1200, message = "El plan de tratamiento no puede superar los 1200 caracteres")
		String treatmentPlan
) {
}
