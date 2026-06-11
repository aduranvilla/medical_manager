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
		if (patient != null) {
			return patient.getId();
		}
		return null;
	}

	public Long professionalId() {
		if (professional != null) {
			return professional.getId();
		}
		return null;
	}
}
