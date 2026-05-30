package com.medical.medical_manager.service.clinical;

import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;

public record CurrentUserContext(
		UserAccount user,
		Patient patient,
		Professional professional
) {
	public boolean isPatient() {
		return user.getRole() == Role.PATIENT;
	}

	public boolean isProfessional() {
		return user.getRole() == Role.PROFESSIONAL;
	}

	public Long patientId() {
		return patient != null ? patient.getId() : null;
	}

	public Long professionalId() {
		return professional != null ? professional.getId() : null;
	}
}
