package com.medical.medical_manager.service;

import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import java.time.LocalDate;

final class ServiceTestData {
	private ServiceTestData() {
	}

	static UserAccount user(Long id, String username, String fullName, Role role) {
		UserAccount user = new UserAccount();
		user.setId(id);
		user.setUsername(username);
		user.setPassword("{noop}password");
		user.setFullName(fullName);
		user.setEmail(username + "@medical.es");
		user.setDocumentNumber(String.format("D%08d", id));
		user.setRole(role);
		user.setEnabled(true);
		return user;
	}

	static Patient patient(Long id, UserAccount user) {
		Patient patient = new Patient();
		patient.setId(id);
		patient.setUserAccount(user);
		patient.setDateOfBirth(LocalDate.of(1970, 1, 1));
		patient.setInsuranceNumber("SEG-" + id);
		patient.setBloodType("A+");
		return patient;
	}

	static Professional professional(Long id, UserAccount user) {
		Professional professional = new Professional();
		professional.setId(id);
		professional.setUserAccount(user);
		professional.setSpeciality("Medicina interna");
		professional.setLicenseNumber("COL-" + id);
		return professional;
	}
}
