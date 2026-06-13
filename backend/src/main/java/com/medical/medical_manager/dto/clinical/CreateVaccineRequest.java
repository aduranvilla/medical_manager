package com.medical.medical_manager.dto.clinical;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateVaccineRequest(
	@NotNull(message = "El paciente es obligatorio")
	Long patientId,
	@NotBlank(message = "El nombre de la vacuna es obligatorio")
	@Size(max = 160, message = "El nombre de la vacuna no puede superar los 160 caracteres")
	String name,
	@Size(max = 120, message = "La dosis no puede superar los 120 caracteres")
	String dose,
	@NotNull(message = "La fecha de administracion es obligatoria")
	@PastOrPresent(message = "La fecha de administracion no puede ser futura")
	LocalDate administeredAt,
	LocalDate nextDoseAt,
	@Size(max = 1200, message = "Las notas no pueden superar los 1200 caracteres")
	String notes
) {
}
