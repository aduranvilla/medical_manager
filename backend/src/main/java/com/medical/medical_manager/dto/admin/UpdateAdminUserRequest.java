package com.medical.medical_manager.dto.admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateAdminUserRequest(
	@NotBlank(message = "El usuario es obligatorio")
	@Size(max = 30, message = "El usuario no puede superar los 30 caracteres")
	String username,
	@Size(min = 6, max = 30, message = "La contraseña debe tener entre 6 y 30 caracteres")
	String password,
	@NotBlank(message = "El nombre completo es obligatorio")
	@Size(max = 50, message = "El nombre completo no puede superar los 50 caracteres")
	String fullName,
	@NotBlank(message = "El email es obligatorio")
	@Email(message = "El email no tiene un formato válido")
	@Size(max = 50, message = "El email no puede superar los 50 caracteres")
	String email,
	@NotBlank(message = "El DNI/NIE es obligatorio")
	@Size(max = 9, message = "El DNI/NIE no puede superar los 9 caracteres")
	String documentNumber,
	@Size(max = 12, message = "El número de teléfono no puede superar los 12 caracteres")
	String phoneNumber,
	LocalDate dateOfBirth,
	@Size(max = 20, message = "El numero de seguro medico no puede superar los 20 caracteres")
	String insuranceNumber,
	@Size(max = 50, message = "La especialidad no puede superar los 50 caracteres")
	String speciality,
	@Size(max = 20, message = "El numero de licencia no puede superar los 20 caracteres")
	String licenseNumber,
	@NotNull(message = "El estado es obligatorio")
	Boolean enabled
) {
}
