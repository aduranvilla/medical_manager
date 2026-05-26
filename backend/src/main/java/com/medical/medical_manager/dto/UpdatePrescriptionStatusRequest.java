package com.medical.medical_manager.dto;

import jakarta.validation.constraints.NotNull;

public record UpdatePrescriptionStatusRequest(
		@NotNull(message = "El estado de la receta es obligatorio")
		Boolean active
) {
}
