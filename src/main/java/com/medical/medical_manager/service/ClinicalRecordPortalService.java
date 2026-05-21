package com.medical.medical_manager.service;

import com.medical.medical_manager.dto.CreateMedicalReportRequest;
import com.medical.medical_manager.dto.CreateMedicalTestRequest;
import com.medical.medical_manager.dto.CreatePrescriptionRequest;
import com.medical.medical_manager.dto.CreateVaccineRequest;
import com.medical.medical_manager.dto.MedicalReportDto;
import com.medical.medical_manager.dto.MedicalTestDto;
import com.medical.medical_manager.dto.PrescriptionDto;
import com.medical.medical_manager.dto.UpdatePrescriptionStatusRequest;
import com.medical.medical_manager.dto.VaccineDto;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Vaccine;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
@Transactional(readOnly = true)
class ClinicalRecordPortalService {
	private final PrescriptionRepository prescriptionRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final VaccineRepository vaccineRepository;
	private final PortalCommonService commonService;
	private final PortalMapper mapper;

	ClinicalRecordPortalService(
			PrescriptionRepository prescriptionRepository,
			MedicalReportRepository medicalReportRepository,
			MedicalTestRepository medicalTestRepository,
			VaccineRepository vaccineRepository,
			PortalCommonService commonService,
			PortalMapper mapper
	) {
		this.prescriptionRepository = prescriptionRepository;
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.vaccineRepository = vaccineRepository;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	public List<PrescriptionDto> getPrescriptions(String username, Long patientId) {
		List<PrescriptionDto> prescriptionDtos = new ArrayList<>();
		for (Prescription prescription : findPrescriptions(username, patientId)) {
			prescriptionDtos.add(mapper.toPrescriptionDto(prescription));
		}
		return prescriptionDtos;
	}

	public PrescriptionDto getPrescription(String username, Long prescriptionId) {
		Prescription prescription = prescriptionRepository.findById(prescriptionId)
				.orElseThrow(() -> new ResourceNotFoundException("Receta no encontrada: " + prescriptionId));
		requireClinicalRecordAccess(username, prescription.getPatient().getId(), prescription.getProfessional().getId(), "consultar una receta");
		return mapper.toPrescriptionDto(prescription);
	}

	public List<MedicalReportDto> getReports(String username, Long patientId) {
		List<MedicalReportDto> reportDtos = new ArrayList<>();
		for (MedicalReport report : findReports(username, patientId)) {
			reportDtos.add(mapper.toMedicalReportDto(report));
		}
		return reportDtos;
	}

	public MedicalReportDto getMedicalReport(String username, Long medicalReportId) {
		MedicalReport report = medicalReportRepository.findById(medicalReportId)
				.orElseThrow(() -> new ResourceNotFoundException("Informe médico no encontrado: " + medicalReportId));
		requireClinicalRecordAccess(username, report.getPatient().getId(), report.getProfessional().getId(), "consultar un informe médico");
		return mapper.toMedicalReportDto(report);
	}

	public List<MedicalTestDto> getMedicalTests(String username, Long patientId, Long professionalId) {
		List<MedicalTestDto> medicalTestDtos = new ArrayList<>();
		for (MedicalTest medicalTest : findMedicalTests(username, patientId, professionalId)) {
			medicalTestDtos.add(mapper.toMedicalTestDto(medicalTest));
		}
		return medicalTestDtos;
	}

	public MedicalTestDto getMedicalTest(String username, Long medicalTestId) {
		MedicalTest medicalTest = medicalTestRepository.findById(medicalTestId)
				.orElseThrow(() -> new ResourceNotFoundException("Prueba médica no encontrada: " + medicalTestId));
		requireClinicalRecordAccess(username, medicalTest.getPatient().getId(), medicalTest.getProfessional().getId(), "consultar una prueba médica");
		return mapper.toMedicalTestDto(medicalTest);
	}

	public List<VaccineDto> getVaccines(String username, Long patientId) {
		List<VaccineDto> vaccineDtos = new ArrayList<>();
		for (Vaccine vaccine : findVaccines(username, patientId)) {
			vaccineDtos.add(mapper.toVaccineDto(vaccine));
		}
		return vaccineDtos;
	}

	public VaccineDto getVaccine(String username, Long vaccineId) {
		Vaccine vaccine = vaccineRepository.findById(vaccineId)
				.orElseThrow(() -> new ResourceNotFoundException("Vacuna no encontrada: " + vaccineId));
		requireClinicalRecordAccess(username, vaccine.getPatient().getId(), vaccine.getProfessional().getId(), "consultar una vacuna");
		return mapper.toVaccineDto(vaccine);
	}

	@Transactional
	public PrescriptionDto createPrescription(String username, CreatePrescriptionRequest request) {
		Professional professional = requireProfessional(username, "Solo un profesional puede emitir recetas");
		Patient patient = commonService.findPatientById(request.patientId());
		LocalDate issuedAt = LocalDate.now();

		if (request.expiresAt() != null && request.expiresAt().isBefore(issuedAt)) {
			throw new ResponseStatusException(BAD_REQUEST, "La fecha de caducidad no puede ser anterior a hoy");
		}

		Prescription prescription = new Prescription();
		prescription.setPatient(patient);
		prescription.setProfessional(professional);
		prescription.setMedication(request.medication().trim());
		prescription.setDosage(request.dosage().trim());
		prescription.setInstructions(request.instructions().trim());
		prescription.setIssuedAt(issuedAt);
		prescription.setExpiresAt(request.expiresAt());
		prescription.setActive(request.expiresAt() == null || !request.expiresAt().isBefore(issuedAt));

		return mapper.toPrescriptionDto(prescriptionRepository.save(prescription));
	}

	@Transactional
	public PrescriptionDto updatePrescriptionActive(String username, Long prescriptionId, UpdatePrescriptionStatusRequest request) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PROFESSIONAL, "Solo un profesional puede modificar recetas");

		Professional professional = commonService.findProfessional(username);
		Prescription prescription = prescriptionRepository.findById(prescriptionId)
				.orElseThrow(() -> new ResourceNotFoundException("Receta no encontrada: " + prescriptionId));
		if (!prescription.getProfessional().getId().equals(professional.getId())) {
			throw new ResponseStatusException(FORBIDDEN, "No puedes modificar una receta que no te pertenece");
		}

		prescription.setActive(request.active());
		return mapper.toPrescriptionDto(prescription);
	}

	@Transactional
	public MedicalReportDto createMedicalReport(String username, CreateMedicalReportRequest request) {
		Professional professional = requireProfessional(username, "Solo un profesional puede crear informes médicos");
		Patient patient = commonService.findPatientById(request.patientId());

		MedicalReport report = new MedicalReport();
		report.setPatient(patient);
		report.setProfessional(professional);
		report.setSummary(request.summary().trim());
		report.setDiagnosis(request.diagnosis().trim());
		report.setTreatmentPlan(commonService.trimToNull(request.treatmentPlan()));
		report.setCreatedAt(LocalDateTime.now());

		return mapper.toMedicalReportDto(medicalReportRepository.save(report));
	}

	@Transactional
	public MedicalTestDto createMedicalTest(String username, CreateMedicalTestRequest request) {
		Professional professional = requireProfessional(username, "Solo un profesional puede registrar pruebas médicas");
		Patient patient = commonService.findPatientById(request.patientId());

		MedicalTest medicalTest = new MedicalTest();
		medicalTest.setPatient(patient);
		medicalTest.setProfessional(professional);
		medicalTest.setTestName(request.testName().trim());
		medicalTest.setResult(request.result().trim());
		medicalTest.setPerformedAt(request.performedAt());
		medicalTest.setNotes(commonService.trimToNull(request.notes()));

		return mapper.toMedicalTestDto(medicalTestRepository.save(medicalTest));
	}

	@Transactional
	public VaccineDto createVaccine(String username, CreateVaccineRequest request) {
		Professional professional = requireProfessional(username, "Solo un profesional puede registrar vacunas");
		Patient patient = commonService.findPatientById(request.patientId());

		Vaccine vaccine = new Vaccine();
		vaccine.setPatient(patient);
		vaccine.setProfessional(professional);
		vaccine.setName(request.name().trim());
		vaccine.setDose(commonService.trimToNull(request.dose()));
		vaccine.setAdministeredAt(request.administeredAt());
		vaccine.setNotes(commonService.trimToNull(request.notes()));
		vaccine.setCreatedAt(LocalDateTime.now());

		return mapper.toVaccineDto(vaccineRepository.save(vaccine));
	}

	private List<Prescription> findPrescriptions(String username, Long patientId) {
		UserAccount user = commonService.findUser(username);
		if (user.getRole() == Role.PATIENT) {
			Patient patient = commonService.findPatient(username);
			return prescriptionRepository.findByPatientIdOrderByIssuedAtDesc(patient.getId());
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			Professional professional = commonService.findProfessional(username);
			if (patientId == null) {
				return prescriptionRepository.findByProfessionalIdOrderByIssuedAtDesc(professional.getId());
			}
			commonService.findPatientById(patientId);
			return prescriptionRepository.findByProfessionalIdAndPatientIdOrderByIssuedAtDesc(professional.getId(), patientId);
		}
		return List.of();
	}

	private List<MedicalReport> findReports(String username, Long patientId) {
		UserAccount user = commonService.findUser(username);
		if (user.getRole() == Role.PATIENT) {
			Patient patient = commonService.findPatient(username);
			return medicalReportRepository.findByPatientIdOrderByCreatedAtDesc(patient.getId());
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			Professional professional = commonService.findProfessional(username);
			if (patientId == null) {
				return medicalReportRepository.findByProfessionalIdOrderByCreatedAtDesc(professional.getId());
			}
			commonService.findPatientById(patientId);
			return medicalReportRepository.findByProfessionalIdAndPatientIdOrderByCreatedAtDesc(professional.getId(), patientId);
		}
		return List.of();
	}

	private List<MedicalTest> findMedicalTests(String username, Long patientId, Long professionalId) {
		UserAccount user = commonService.findUser(username);
		if (user.getRole() == Role.PATIENT) {
			Patient patient = commonService.findPatient(username);
			if (professionalId == null) {
				return medicalTestRepository.findByPatientIdOrderByPerformedAtDesc(patient.getId());
			}
			commonService.findProfessionalById(professionalId);
			return medicalTestRepository.findByPatientIdAndProfessionalIdOrderByPerformedAtDesc(patient.getId(), professionalId);
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			Professional professional = commonService.findProfessional(username);
			if (patientId == null) {
				throw new ResponseStatusException(BAD_REQUEST, "Debes seleccionar un paciente");
			}
			commonService.findPatientById(patientId);
			return medicalTestRepository.findByProfessionalIdAndPatientIdOrderByPerformedAtDesc(professional.getId(), patientId);
		}
		return List.of();
	}

	private List<Vaccine> findVaccines(String username, Long patientId) {
		UserAccount user = commonService.findUser(username);
		if (user.getRole() == Role.PATIENT) {
			Patient patient = commonService.findPatient(username);
			return vaccineRepository.findByPatientIdOrderByAdministeredAtDesc(patient.getId());
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			Professional professional = commonService.findProfessional(username);
			if (patientId == null) {
				return vaccineRepository.findByProfessionalIdOrderByAdministeredAtDesc(professional.getId());
			}
			commonService.findPatientById(patientId);
			return vaccineRepository.findByProfessionalIdAndPatientIdOrderByAdministeredAtDesc(professional.getId(), patientId);
		}
		return List.of();
	}

	private Professional requireProfessional(String username, String message) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PROFESSIONAL, message);
		return commonService.findProfessional(username);
	}

	private void requireClinicalRecordAccess(String username, Long patientId, Long professionalId, String action) {
		UserAccount user = commonService.findUser(username);
		if (user.getRole() == Role.PATIENT) {
			Patient patient = commonService.findPatient(username);
			if (patient.getId().equals(patientId)) {
				return;
			}
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			Professional professional = commonService.findProfessional(username);
			if (professional.getId().equals(professionalId)) {
				return;
			}
		}
		throw new ResponseStatusException(FORBIDDEN, "No puedes " + action + " que no te pertenece");
	}
}
