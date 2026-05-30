package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.dto.PatientDetailsDto;
import com.medical.medical_manager.dto.PatientSummaryDto;
import com.medical.medical_manager.dto.ProfessionalSummaryDto;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.PatientRepository;
import com.medical.medical_manager.repository.ProfessionalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DirectoryPortalService {
	private final PatientRepository patientRepository;
	private final ProfessionalRepository professionalRepository;
	private final PortalCommonService commonService;
	private final PortalMapper mapper;

	DirectoryPortalService(
			PatientRepository patientRepository,
			ProfessionalRepository professionalRepository,
			PortalCommonService commonService,
			PortalMapper mapper
	) {
		this.patientRepository = patientRepository;
		this.professionalRepository = professionalRepository;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	List<ProfessionalSummaryDto> getProfessionals() {
		List<ProfessionalSummaryDto> professionals = new ArrayList<>();
		for (Professional professional : professionalRepository.findAllByOrderByUserAccountFullNameAsc()) {
			professionals.add(new ProfessionalSummaryDto(
					professional.getId(),
					professional.getUserAccount().getFullName(),
					professional.getUserAccount().getDocumentNumber(),
					professional.getSpecialty()
			));
		}
		return professionals;
	}

	List<PatientSummaryDto> getPatients(String username) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PROFESSIONAL, "Solo un profesional puede consultar el listado de pacientes");
		List<PatientSummaryDto> patients = new ArrayList<>();
		for (Patient patient : patientRepository.findAllByOrderByUserAccountFullNameAsc()) {
			patients.add(new PatientSummaryDto(
					patient.getId(),
					patient.getUserAccount().getFullName(),
					patient.getUserAccount().getDocumentNumber(),
					patient.getInsuranceNumber()
			));
		}
		return patients;
	}

	PatientDetailsDto getPatientDetails(String username, Long patientId) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PROFESSIONAL, "Solo un profesional puede consultar el detalle de pacientes");
		return mapper.toPatientDetailsDto(commonService.findPatientById(patientId));
	}
}
