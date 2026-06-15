package com.medical.medical_manager.dto.admin;

import com.medical.medical_manager.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateAdminUserRequest(
	@NotBlank(message = "El usuario es obligatorio")
	@Size(max = 30, message = "El usuario no puede superar los 30 caracteres")
	String username,
	@NotBlank(message = "La contraseña es obligatoria")
	@Size(min = 6, max = 30, message = "La contraseña debe tener entre 6 y 30 caracteres")
	String password,
	@NotBlank(message = "El nombre completo es obligatorio")
	@Size(max = 50, message = "El nombre completo no puede superar los 50 caracteres")
	String fullName,
	@NotBlank(message = "El email es obligatorio")
	@Email(message = "El email no tiene un formato valido")
	@Size(max = 50, message = "El email no puede superar los 50 caracteres")
	String email,
	@NotBlank(message = "El DNI/NIE es obligatorio")
	@Size(max = 9, message = "El DNI/NIE no puede superar los 9 caracteres")
	String documentNumber,
	@NotBlank(message = "El número de teléfono es obligatorio")
	@Size(max = 12, message = "El número de teléfono no puede superar los 12 caracteres")
	String phoneNumber,
	@NotNull(message = "El rol es obligatorio")
	Role role,
	LocalDate dateOfBirth,
	@Size(max = 20, message = "El numero de seguro medico no puede superar los 20 caracteres")
	String insuranceNumber,
	@Size(max = 50, message = "La especialidad no puede superar los 50 caracteres")
	String speciality,
	@Size(max = 20, message = "El numero de licencia no puede superar los 20 caracteres")
	String licenseNumber,
	Boolean enabled
) {
}
