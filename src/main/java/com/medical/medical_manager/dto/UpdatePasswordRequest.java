package com.medical.medical_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdatePasswordRequest(
		@NotBlank(message = "La contrasena actual es obligatoria")
		String currentPassword,
		@NotBlank(message = "La nueva contrasena es obligatoria")
		@Size(min = 6, max = 120, message = "La nueva contrasena debe tener entre 6 y 120 caracteres")
		String newPassword
) {
}
