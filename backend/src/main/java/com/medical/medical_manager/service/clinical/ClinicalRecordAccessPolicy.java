package com.medical.medical_manager.service.clinical;

import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.service.shared.CommonService;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
public class ClinicalRecordAccessPolicy {
	private final CommonService commonService;

	public ClinicalRecordAccessPolicy(CommonService commonService) {
		this.commonService = commonService;
	}

	public CurrentUserContext currentUser(String username) {
		UserAccount user = commonService.findUser(username);
		Patient patient = null;
		if (user.getRole() == Role.PATIENT) {
			patient = commonService.findPatient(username);
		}
		Professional professional = null;
		if (user.getRole() == Role.PROFESSIONAL) {
			professional = commonService.findProfessional(username);
		}
		return new CurrentUserContext(user, patient, professional);
	}

	public Professional checkIsProfessional(CurrentUserContext currentUser, String message) {
		if (!currentUser.isProfessional()) {
			throw new ResponseStatusException(FORBIDDEN, message);
		}
		return currentUser.professional();
	}

	public Patient findPatientById(Long patientId) {
		return commonService.findPatientById(patientId);
	}

	public void checkIsProfessionalThatExists(Long professionalId) {
		commonService.findProfessionalById(professionalId);
	}

	public void checkCanAccessClinicalRecord(CurrentUserContext currentUser, Long patientId, Long professionalId, String action) {
		if (currentUser.isPatient()) {
			if (currentUser.patientId().equals(patientId)) {
				return;
			}
		}
		if (currentUser.isProfessional()) {
			if (currentUser.professionalId().equals(professionalId)) {
				return;
			}
		}
		throw new ResponseStatusException(FORBIDDEN, "No puedes " + action + " que no te pertenece");
	}
}
