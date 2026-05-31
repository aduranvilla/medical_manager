package com.medical.medical_manager.service.clinical;

public record PatientScope(Long patientId) {
	public static PatientScope allPatients() {
		return new PatientScope(null);
	}

	public static PatientScope singlePatient(Long patientId) {
		return new PatientScope(patientId);
	}

	public boolean hasSinglePatient() {
		return patientId != null;
	}
}
