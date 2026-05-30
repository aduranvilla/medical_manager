package com.medical.medical_manager.service.clinical;

import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.service.shared.PortalCommonService;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
public class ClinicalRecordAccessPolicy {
	private final PortalCommonService commonService;

	public ClinicalRecordAccessPolicy(PortalCommonService commonService) {
		this.commonService = commonService;
	}

	public CurrentUserContext currentUser(String username) {
		UserAccount user = commonService.findUser(username);
		Patient patient = user.getRole() == Role.PATIENT ? commonService.findPatient(username) : null;
		Professional professional = user.getRole() == Role.PROFESSIONAL ? commonService.findProfessional(username) : null;
		return new CurrentUserContext(user, patient, professional);
	}

	public Professional requireProfessional(CurrentUserContext currentUser, String message) {
		if (!currentUser.isProfessional()) {
			throw new ResponseStatusException(FORBIDDEN, message);
		}
		return currentUser.professional();
	}

	public Patient findPatientById(Long patientId) {
		return commonService.findPatientById(patientId);
	}

	public void requireProfessionalExists(Long professionalId) {
		commonService.findProfessionalById(professionalId);
	}

	public PatientScope optionalPatientScope(Long patientId) {
		if (patientId == null) {
			return PatientScope.allPatients();
		}
		commonService.findPatientById(patientId);
		return PatientScope.singlePatient(patientId);
	}

	public PatientScope requiredPatientScope(Long patientId, String message) {
		if (patientId == null) {
			throw new ResponseStatusException(BAD_REQUEST, message);
		}
		commonService.findPatientById(patientId);
		return PatientScope.singlePatient(patientId);
	}

	public void requireCanReadRecord(CurrentUserContext currentUser, Long patientId, Long professionalId, String action) {
		if (currentUser.isPatient() && currentUser.patientId().equals(patientId)) {
			return;
		}
		if (currentUser.isProfessional() && currentUser.professionalId().equals(professionalId)) {
			return;
		}
		throw new ResponseStatusException(FORBIDDEN, "No puedes " + action + " que no te pertenece");
	}

	public void requireCanModifyProfessionalRecord(CurrentUserContext currentUser, Long ownerProfessionalId, String message) {
		Professional professional = requireProfessional(currentUser, message);
		if (!professional.getId().equals(ownerProfessionalId)) {
			throw new ResponseStatusException(FORBIDDEN, "No puedes modificar una receta que no te pertenece");
		}
	}
}
