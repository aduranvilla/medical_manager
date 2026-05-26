package com.medical.medical_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdatePasswordRequest(
		@NotBlank(message = "La contraseña actual es obligatoria")
		String currentPassword,
		@NotBlank(message = "La nueva contraseña es obligatoria")
		@Size(min = 6, max = 120, message = "La nueva contraseña debe tener entre 6 y 120 caracteres")
		String newPassword
) {
}
