package com.medical.medical_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateMedicalTestRequest(
		@NotNull(message = "Debes seleccionar un paciente")
		Long patientId,

		@NotBlank(message = "El nombre de la prueba es obligatorio")
		@Size(max = 160, message = "El nombre de la prueba no puede superar 160 caracteres")
		String testName,

		@NotBlank(message = "El resultado es obligatorio")
		@Size(max = 1200, message = "El resultado no puede superar 1200 caracteres")
		String result,

		@NotNull(message = "La fecha de realizacion es obligatoria")
		LocalDateTime performedAt,

		@Size(max = 1200, message = "Las notas no pueden superar 1200 caracteres")
		String notes
) {
}
