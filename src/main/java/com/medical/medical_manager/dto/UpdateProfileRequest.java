package com.medical.medical_manager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateProfileRequest(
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
		LocalDate dateOfBirth,
		@Size(max = 60, message = "El numero de seguro no puede superar los 60 caracteres")
		String insuranceNumber,
		@Size(max = 8, message = "El grupo sanguineo no puede superar los 8 caracteres")
		String bloodType,
		@Size(max = 1200, message = "Las alergias no pueden superar los 1200 caracteres")
		String allergies,
		@Size(max = 120, message = "La especialidad no puede superar los 120 caracteres")
		String specialty,
		@Size(max = 60, message = "El numero de licencia no puede superar los 60 caracteres")
		String licenseNumber
) {
}
