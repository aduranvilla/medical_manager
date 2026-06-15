package com.medical.medical_manager.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateProfileRequest(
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
	@Size(max = 20, message = "El número de seguro no puede superar los 20 caracteres")
	String insuranceNumber,
	@Size(max = 3, message = "El grupo sanguíneo no puede superar los 3 caracteres")
	String bloodType,
	@Size(max = 50, message = "Las alergias no pueden superar los 50 caracteres")
	String allergies,
	@Size(max = 120, message = "La dirección no puede superar los 120 caracteres")
	String address,
	@Size(max = 50, message = "La especialidad no puede superar los 50 caracteres")
	String speciality,
	@Size(max = 20, message = "El número de licencia no puede superar los 20 caracteres")
	String licenseNumber
) {
}
