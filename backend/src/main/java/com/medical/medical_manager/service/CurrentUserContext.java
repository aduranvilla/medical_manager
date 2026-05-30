package com.medical.medical_manager.service;

import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;

record CurrentUserContext(
		UserAccount user,
		Patient patient,
		Professional professional
) {
	boolean isPatient() {
		return user.getRole() == Role.PATIENT;
	}

	boolean isProfessional() {
		return user.getRole() == Role.PROFESSIONAL;
	}

	Long patientId() {
		return patient != null ? patient.getId() : null;
	}

	Long professionalId() {
		return professional != null ? professional.getId() : null;
	}
}
