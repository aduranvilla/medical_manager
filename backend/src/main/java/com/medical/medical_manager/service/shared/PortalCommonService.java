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
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
public class PortalCommonService {
	private final UserAccountRepository userAccountRepository;
	private final PatientRepository patientRepository;
	private final ProfessionalRepository professionalRepository;

	public PortalCommonService(
			UserAccountRepository userAccountRepository,
			PatientRepository patientRepository,
			ProfessionalRepository professionalRepository
	) {
		this.userAccountRepository = userAccountRepository;
		this.patientRepository = patientRepository;
		this.professionalRepository = professionalRepository;
	}

	public UserAccount findUser(String username) {
		return userAccountRepository.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));
	}

	public Patient findPatient(String username) {
		return patientRepository.findByUserAccountUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado para usuario: " + username));
	}

	public Patient findPatientById(Long patientId) {
		return patientRepository.findById(patientId)
				.orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado: " + patientId));
	}

	public Professional findProfessional(String username) {
		return professionalRepository.findByUserAccountUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("Profesional no encontrado para usuario: " + username));
	}

	public Professional findProfessionalById(Long professionalId) {
		return professionalRepository.findById(professionalId)
				.orElseThrow(() -> new ResourceNotFoundException("Profesional no encontrado: " + professionalId));
	}

	public void requireRole(UserAccount user, Role expectedRole, String message) {
		if (user.getRole() != expectedRole) {
			throw new ResponseStatusException(FORBIDDEN, message);
		}
	}

	public String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
