package com.medical.medical_manager.service.shared;

import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.PatientRepository;
import com.medical.medical_manager.repository.ProfessionalRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
public class CommonService {
	private final UserAccountRepository userAccountRepository;
	private final PatientRepository patientRepository;
	private final ProfessionalRepository professionalRepository;

	public CommonService(
		UserAccountRepository userAccountRepository,
		PatientRepository patientRepository,
		ProfessionalRepository professionalRepository
	) {
		this.userAccountRepository = userAccountRepository;
		this.patientRepository = patientRepository;
		this.professionalRepository = professionalRepository;
	}

	public UserAccount findUser(String username) {
		Optional<UserAccount> user = userAccountRepository.findByUsername(username);
		if (user.isEmpty()) {
			throw new ResourceNotFoundException("Usuario no encontrado: " + username);
		}
		return user.get();
	}

	public Patient findPatient(String username) {
		Optional<Patient> patient = patientRepository.findByUserAccountUsername(username);
		if (patient.isEmpty()) {
			throw new ResourceNotFoundException("Paciente no encontrado para usuario: " + username);
		}
		return patient.get();
	}

	public Patient findPatientById(Long patientId) {
		Optional<Patient> patient = patientRepository.findById(patientId);
		if (patient.isEmpty()) {
			throw new ResourceNotFoundException("Paciente no encontrado: " + patientId);
		}
		return patient.get();
	}

	public Professional findProfessional(String username) {
		Optional<Professional> professional = professionalRepository.findByUserAccountUsername(username);
		if (professional.isEmpty()) {
			throw new ResourceNotFoundException("Profesional no encontrado para usuario: " + username);
		}
		return professional.get();
	}

	public Professional findProfessionalById(Long professionalId) {
		Optional<Professional> professional = professionalRepository.findById(professionalId);
		if (professional.isEmpty()) {
			throw new ResourceNotFoundException("Profesional no encontrado: " + professionalId);
		}
		return professional.get();
	}

	public void requireRole(UserAccount user, Role role, String message) {
		if (user.getRole() != role) {
			throw new ResponseStatusException(FORBIDDEN, message);
		}
	}

	public String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String toReturn = value.trim();
		if (toReturn.isEmpty()) {
			return null;
		}
		return toReturn;
	}

}
