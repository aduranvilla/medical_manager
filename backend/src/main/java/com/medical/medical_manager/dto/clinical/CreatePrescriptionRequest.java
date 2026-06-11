package com.medical.medical_manager.dto.clinical;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreatePrescriptionRequest(
		@NotNull(message = "El paciente es obligatorio")
		Long patientId,
		@NotBlank(message = "El medicamento es obligatorio")
		@Size(max = 120, message = "El medicamento no puede superar los 120 caracteres")
		String medication,
		@NotBlank(message = "La dosis es obligatoria")
		@Size(max = 120, message = "La dosis no puede superar los 120 caracteres")
		String dosage,
		@NotBlank(message = "Las instrucciones son obligatorias")
		@Size(max = 1000, message = "Las instrucciones no pueden superar los 1000 caracteres")
		String instructions,
		LocalDate expiresAt,
		@NotNull(message = "Debes indicar si la receta es crónica")
		Boolean chronic
) {
}
