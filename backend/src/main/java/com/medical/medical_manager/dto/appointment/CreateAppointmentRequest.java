package com.medical.medical_manager.dto.appointment;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record CreateAppointmentRequest(
	@NotNull(message = "El doctor es obligatorio")
	Long professionalId,
	@NotNull(message = "La fecha y hora son obligatorias")
	@Future(message = "La cita debe programarse en el futuro")
	LocalDateTime scheduledAt,
	@NotBlank(message = "El motivo es obligatorio")
	@Size(max = 255, message = "El motivo no puede superar los 255 caracteres")
	String reason,
	@Size(max = 2000, message = "Las notas no pueden superar los 2000 caracteres")
	String notes
) {
}
