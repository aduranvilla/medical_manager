package com.medical.medical_manager.dto.message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateMessageRequest(
	Long patientId,
	Long professionalId,
	@NotBlank(message = "El mensaje es obligatorio")
	@Size(max = 2000, message = "El mensaje no puede superar los 2000 caracteres")
	String content
) {
}
