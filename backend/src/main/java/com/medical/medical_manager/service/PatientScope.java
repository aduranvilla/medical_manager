package com.medical.medical_manager.service;

record PatientScope(Long patientId) {
	static PatientScope allPatients() {
		return new PatientScope(null);
	}

	static PatientScope singlePatient(Long patientId) {
		return new PatientScope(patientId);
	}

	boolean hasSinglePatient() {
		return patientId != null;
	}
}
