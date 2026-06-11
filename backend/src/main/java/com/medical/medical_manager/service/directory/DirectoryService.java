package com.medical.medical_manager.service.directory;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.dto.patient.PatientDetailsDto;
import com.medical.medical_manager.dto.patient.PatientSummaryDto;
import com.medical.medical_manager.dto.professional.ProfessionalSummaryDto;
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
public class DirectoryService {
	private final PatientRepository patientRepository;
	private final ProfessionalRepository professionalRepository;
	private final CommonService commonService;
	private final PortalMapper mapper;

	DirectoryService(
		PatientRepository patientRepository,
		ProfessionalRepository professionalRepository,
		CommonService commonService,
		PortalMapper mapper
	) {
		this.patientRepository = patientRepository;
		this.professionalRepository = professionalRepository;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	public List<ProfessionalSummaryDto> getProfessionals() {
		List<ProfessionalSummaryDto> professionals = new ArrayList<>();
		for (Professional professional : professionalRepository.findAllByOrderByUserAccountFullNameAsc()) {
			professionals.add(new ProfessionalSummaryDto(
				professional.getId(),
				professional.getUserAccount().getFullName(),
				professional.getUserAccount().getDocumentNumber(),
				professional.getSpeciality()
			));
		}
		return professionals;
	}

	public List<PatientSummaryDto> getPatients(String username) {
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

	public PatientDetailsDto getPatientDetails(String username, Long patientId) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PROFESSIONAL, "Solo un profesional puede consultar el detalle de pacientes");
		return mapper.mapPatientDetailsDto(commonService.findPatientById(patientId));
	}
}
