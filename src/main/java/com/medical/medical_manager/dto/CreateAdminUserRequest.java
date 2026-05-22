package com.medical.medical_manager.dto;

import com.medical.medical_manager.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAdminUserRequest(
		@NotBlank(message = "El usuario es obligatorio")
		@Size(max = 80, message = "El usuario no puede superar los 80 caracteres")
		String username,
		@NotBlank(message = "La contrasena es obligatoria")
		@Size(min = 6, max = 80, message = "La contrasena debe tener entre 6 y 80 caracteres")
		String password,
		@NotBlank(message = "El nombre completo es obligatorio")
		@Size(max = 120, message = "El nombre completo no puede superar los 120 caracteres")
		String fullName,
		@NotBlank(message = "El email es obligatorio")
		@Email(message = "El email no tiene un formato valido")
		@Size(max = 120, message = "El email no puede superar los 120 caracteres")
		String email,
		@NotBlank(message = "El DNI/NIE es obligatorio")
		@Size(max = 20, message = "El DNI/NIE no puede superar los 20 caracteres")
		String documentNumber,
		@NotNull(message = "El rol es obligatorio")
		Role role,
		@Size(max = 120, message = "La especialidad no puede superar los 120 caracteres")
		String specialty,
		@Size(max = 60, message = "El numero de licencia no puede superar los 60 caracteres")
		String licenseNumber,
		Boolean enabled
) {
}
