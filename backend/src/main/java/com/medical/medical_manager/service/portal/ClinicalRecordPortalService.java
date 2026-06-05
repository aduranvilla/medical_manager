package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.service.clinical.PatientScope;
import com.medical.medical_manager.service.clinical.CurrentUserContext;
import com.medical.medical_manager.service.clinical.ClinicalRecordAccessPolicy;
import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.dto.ClinicalAttachmentDto;
import com.medical.medical_manager.dto.CreateMedicalReportRequest;
import com.medical.medical_manager.dto.CreateMedicalTestRequest;
import com.medical.medical_manager.dto.CreatePrescriptionRequest;
import com.medical.medical_manager.dto.CreateVaccineRequest;
import com.medical.medical_manager.dto.MedicalReportDto;
import com.medical.medical_manager.dto.MedicalTestDto;
import com.medical.medical_manager.dto.PrescriptionDto;
import com.medical.medical_manager.dto.VaccineDto;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.ClinicalDocumentAttachment;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Vaccine;
import com.medical.medical_manager.repository.ClinicalDocumentAttachmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import com.medical.medical_manager.service.document.ClinicalAttachmentDownload;
import com.medical.medical_manager.service.document.ClinicalAttachmentFileService;
import com.medical.medical_manager.service.document.ClinicalAttachmentFileService.PreparedClinicalDocument;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class ClinicalRecordPortalService {
	private final PrescriptionRepository prescriptionRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final ClinicalDocumentAttachmentRepository attachmentRepository;
	private final VaccineRepository vaccineRepository;
	private final ClinicalRecordAccessPolicy accessPolicy;
	private final PortalCommonService commonService;
	private final PortalMapper mapper;
	private final ClinicalAttachmentFileService attachmentFileService;

	ClinicalRecordPortalService(
		PrescriptionRepository prescriptionRepository,
		MedicalReportRepository medicalReportRepository,
		MedicalTestRepository medicalTestRepository,
		ClinicalDocumentAttachmentRepository attachmentRepository,
		VaccineRepository vaccineRepository,
		ClinicalRecordAccessPolicy accessPolicy,
		PortalCommonService commonService,
		PortalMapper mapper,
		ClinicalAttachmentFileService attachmentFileService
	) {
		this.prescriptionRepository = prescriptionRepository;
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.attachmentRepository = attachmentRepository;
		this.vaccineRepository = vaccineRepository;
		this.accessPolicy = accessPolicy;
		this.commonService = commonService;
		this.mapper = mapper;
		this.attachmentFileService = attachmentFileService;
	}

	public List<PrescriptionDto> getPrescriptions(String username, Long patientId) {
		return mapRecords(findPrescriptions(accessPolicy.currentUser(username), patientId), mapper::toPrescriptionDto);
	}

	public PrescriptionDto getPrescription(String username, Long prescriptionId) {
		Prescription prescription = prescriptionRepository.findById(prescriptionId).orElseThrow(() -> new ResourceNotFoundException("Receta no encontrada: " + prescriptionId));
		accessPolicy.requireCanReadRecord(accessPolicy.currentUser(username), prescription.getPatient().getId(), prescription.getProfessional().getId(), "consultar una receta");
		return mapper.toPrescriptionDto(prescription);
	}

	public List<MedicalReportDto> getReports(String username, Long patientId) {
		return mapRecords(findReports(accessPolicy.currentUser(username), patientId), mapper::toMedicalReportDto);
	}

	public MedicalReportDto getMedicalReport(String username, Long medicalReportId) {
		MedicalReport report = medicalReportRepository.findById(medicalReportId).orElseThrow(() -> new ResourceNotFoundException("Informe médico no encontrado: " + medicalReportId));
		accessPolicy.requireCanReadRecord(accessPolicy.currentUser(username), report.getPatient().getId(), report.getProfessional().getId(), "consultar un informe médico");
		return mapper.toMedicalReportDto(report);
	}

	public List<MedicalTestDto> getMedicalTests(String username, Long patientId, Long professionalId) {
		return mapRecords(findMedicalTests(accessPolicy.currentUser(username), patientId, professionalId), mapper::toMedicalTestDto);
	}

	public MedicalTestDto getMedicalTest(String username, Long medicalTestId) {
		MedicalTest medicalTest = medicalTestRepository.findById(medicalTestId).orElseThrow(() -> new ResourceNotFoundException("Prueba médica no encontrada: " + medicalTestId));
		accessPolicy.requireCanReadRecord(accessPolicy.currentUser(username), medicalTest.getPatient().getId(), medicalTest.getProfessional().getId(), "consultar una prueba médica");
		return mapper.toMedicalTestDto(medicalTest);
	}

	@Transactional
	public ClinicalAttachmentDto uploadMedicalReportAttachment(String username, Long medicalReportId, MultipartFile file) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		accessPolicy.requireProfessional(currentUser, "Solo un profesional puede adjuntar documentos a informes médicos");
		MedicalReport report = medicalReportRepository.findById(medicalReportId).orElseThrow(() -> new ResourceNotFoundException("Informe médico no encontrado: " + medicalReportId));
		accessPolicy.requireCanReadRecord(currentUser, report.getPatient().getId(), report.getProfessional().getId(), "adjuntar documentos a un informe médico");
		PreparedClinicalDocument document = attachmentFileService.preparePdf(file);

		ClinicalDocumentAttachment attachment = new ClinicalDocumentAttachment();
		attachment.setMedicalReport(report);
		attachment.setUploadedBy(currentUser.user());
		fillAttachment(attachment, document);
		return toClinicalAttachmentDto(attachmentRepository.save(attachment));
	}

	@Transactional
	public ClinicalAttachmentDto uploadMedicalTestAttachment(String username, Long medicalTestId, MultipartFile file) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		accessPolicy.requireProfessional(currentUser, "Solo un profesional puede adjuntar documentos a pruebas médicas");
		MedicalTest medicalTest = medicalTestRepository.findById(medicalTestId).orElseThrow(() -> new ResourceNotFoundException("Prueba médica no encontrada: " + medicalTestId));
		accessPolicy.requireCanReadRecord(currentUser, medicalTest.getPatient().getId(), medicalTest.getProfessional().getId(), "adjuntar documentos a una prueba médica");
		PreparedClinicalDocument document = attachmentFileService.preparePdf(file);

		ClinicalDocumentAttachment attachment = new ClinicalDocumentAttachment();
		attachment.setMedicalTest(medicalTest);
		attachment.setUploadedBy(currentUser.user());
		fillAttachment(attachment, document);
		return toClinicalAttachmentDto(attachmentRepository.save(attachment));
	}

	public ClinicalAttachmentDownload downloadMedicalReportAttachment(String username, Long medicalReportId, Long attachmentId) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		MedicalReport report = medicalReportRepository.findById(medicalReportId).orElseThrow(() -> new ResourceNotFoundException("Informe médico no encontrado: " + medicalReportId));
		accessPolicy.requireCanReadRecord(currentUser, report.getPatient().getId(), report.getProfessional().getId(), "descargar documentos de un informe médico");
		ClinicalDocumentAttachment attachment = findAttachment(attachmentId);
		if (attachment.getMedicalReport() == null || !report.getId().equals(attachment.getMedicalReport().getId())) {
			throw new ResourceNotFoundException("Documento adjunto no encontrado: " + attachmentId);
		}
		return new ClinicalAttachmentDownload(attachment.getOriginalFilename(), attachmentFileService.readContent(attachment));
	}

	public ClinicalAttachmentDownload downloadMedicalTestAttachment(String username, Long medicalTestId, Long attachmentId) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		MedicalTest medicalTest = medicalTestRepository.findById(medicalTestId).orElseThrow(() -> new ResourceNotFoundException("Prueba médica no encontrada: " + medicalTestId));
		accessPolicy.requireCanReadRecord(currentUser, medicalTest.getPatient().getId(), medicalTest.getProfessional().getId(), "descargar documentos de una prueba médica");
		ClinicalDocumentAttachment attachment = findAttachment(attachmentId);
		if (attachment.getMedicalTest() == null || !medicalTest.getId().equals(attachment.getMedicalTest().getId())) {
			throw new ResourceNotFoundException("Documento adjunto no encontrado: " + attachmentId);
		}
		return new ClinicalAttachmentDownload(attachment.getOriginalFilename(), attachmentFileService.readContent(attachment));
	}

	public List<VaccineDto> getVaccines(String username, Long patientId) {
		return mapRecords(findVaccines(accessPolicy.currentUser(username), patientId), mapper::toVaccineDto);
	}

	public VaccineDto getVaccine(String username, Long vaccineId) {
		Vaccine vaccine = vaccineRepository.findById(vaccineId).orElseThrow(() -> new ResourceNotFoundException("Vacuna no encontrada: " + vaccineId));
		accessPolicy.requireCanReadRecord(accessPolicy.currentUser(username), vaccine.getPatient().getId(), vaccine.getProfessional().getId(), "consultar una vacuna");
		return mapper.toVaccineDto(vaccine);
	}

	@Transactional
	public PrescriptionDto createPrescription(String username, CreatePrescriptionRequest request) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		Professional professional = accessPolicy.requireProfessional(currentUser, "Solo un profesional puede emitir recetas");
		Patient patient = accessPolicy.findPatientById(request.patientId());
		LocalDate issuedAt = LocalDate.now();
		boolean chronic = Boolean.TRUE.equals(request.chronic());

		if (chronic && request.expiresAt() != null) {
			throw new ResponseStatusException(BAD_REQUEST, "Una receta crónica no puede tener fecha de caducidad");
		}
		if (!chronic && request.expiresAt() == null) {
			throw new ResponseStatusException(BAD_REQUEST, "Debes indicar una fecha de caducidad o marcar la receta como crónica");
		}
		if (!chronic && request.expiresAt().isBefore(issuedAt)) {
			throw new ResponseStatusException(BAD_REQUEST, "La fecha de caducidad no puede ser anterior a hoy");
		}

		Prescription prescription = new Prescription();
		prescription.setPatient(patient);
		prescription.setProfessional(professional);
		prescription.setMedication(request.medication().trim());
		prescription.setDosage(request.dosage().trim());
		prescription.setInstructions(request.instructions().trim());
		prescription.setIssuedAt(issuedAt);
		prescription.setExpiresAt(chronic ? null : request.expiresAt());
		prescription.setActive(true);

		return mapper.toPrescriptionDto(prescriptionRepository.save(prescription));
	}

	@Transactional
	public MedicalReportDto createMedicalReport(String username, CreateMedicalReportRequest request) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		Professional professional = accessPolicy.requireProfessional(currentUser, "Solo un profesional puede crear informes médicos");
		Patient patient = accessPolicy.findPatientById(request.patientId());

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
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		Professional professional = accessPolicy.requireProfessional(currentUser, "Solo un profesional puede registrar pruebas médicas");
		Patient patient = accessPolicy.findPatientById(request.patientId());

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
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		Professional professional = accessPolicy.requireProfessional(currentUser, "Solo un profesional puede registrar vacunas");
		Patient patient = accessPolicy.findPatientById(request.patientId());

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

	private List<Prescription> findPrescriptions(CurrentUserContext currentUser, Long patientId) {
		if (currentUser.isPatient()) {
			return prescriptionRepository.findByPatientIdOrderByIssuedAtDesc(currentUser.patientId());
		}
		if (currentUser.isProfessional()) {
			PatientScope patientScope = accessPolicy.optionalPatientScope(patientId);
			if (!patientScope.hasSinglePatient()) {
				return prescriptionRepository.findByProfessionalIdOrderByIssuedAtDesc(currentUser.professionalId());
			}
			return prescriptionRepository.findByProfessionalIdAndPatientIdOrderByIssuedAtDesc(currentUser.professionalId(), patientScope.patientId());
		}
		return List.of();
	}

	private List<MedicalReport> findReports(CurrentUserContext currentUser, Long patientId) {
		if (currentUser.isPatient()) {
			return medicalReportRepository.findByPatientIdOrderByCreatedAtDesc(currentUser.patientId());
		}
		if (currentUser.isProfessional()) {
			PatientScope patientScope = accessPolicy.optionalPatientScope(patientId);
			if (!patientScope.hasSinglePatient()) {
				return medicalReportRepository.findByProfessionalIdOrderByCreatedAtDesc(currentUser.professionalId());
			}
			return medicalReportRepository.findByProfessionalIdAndPatientIdOrderByCreatedAtDesc(currentUser.professionalId(), patientScope.patientId());
		}
		return List.of();
	}

	private List<MedicalTest> findMedicalTests(CurrentUserContext currentUser, Long patientId, Long professionalId) {
		if (currentUser.isPatient()) {
			if (professionalId == null) {
				return medicalTestRepository.findByPatientIdOrderByPerformedAtDesc(currentUser.patientId());
			}
			accessPolicy.requireProfessionalExists(professionalId);
			return medicalTestRepository.findByPatientIdAndProfessionalIdOrderByPerformedAtDesc(currentUser.patientId(), professionalId);
		}
		if (currentUser.isProfessional()) {
			PatientScope patientScope = accessPolicy.requiredPatientScope(patientId, "Debes seleccionar un paciente");
			return medicalTestRepository.findByProfessionalIdAndPatientIdOrderByPerformedAtDesc(currentUser.professionalId(), patientScope.patientId());
		}
		return List.of();
	}

	private List<Vaccine> findVaccines(CurrentUserContext currentUser, Long patientId) {
		if (currentUser.isPatient()) {
			return vaccineRepository.findByPatientIdOrderByAdministeredAtDesc(currentUser.patientId());
		}
		if (currentUser.isProfessional()) {
			PatientScope patientScope = accessPolicy.optionalPatientScope(patientId);
			if (!patientScope.hasSinglePatient()) {
				return vaccineRepository.findByProfessionalIdOrderByAdministeredAtDesc(currentUser.professionalId());
			}
			return vaccineRepository.findByProfessionalIdAndPatientIdOrderByAdministeredAtDesc(currentUser.professionalId(), patientScope.patientId());
		}
		return List.of();
	}

	private <E, D> List<D> mapRecords(List<E> records, Function<E, D> mapperFunction) {
		return records.stream()
			.map(mapperFunction)
			.toList();
	}

	private ClinicalDocumentAttachment findAttachment(Long attachmentId) {
		return attachmentRepository.findById(attachmentId).orElseThrow(() -> new ResourceNotFoundException("Documento adjunto no encontrado: " + attachmentId));
	}

	private void fillAttachment(ClinicalDocumentAttachment attachment, PreparedClinicalDocument document) {
		attachment.setOriginalFilename(document.originalFilename());
		attachment.setContentType(document.contentType());
		attachment.setSizeBytes(document.sizeBytes());
		attachment.setContent(document.content());
		attachment.setUploadedAt(LocalDateTime.now());
	}

	private ClinicalAttachmentDto toClinicalAttachmentDto(ClinicalDocumentAttachment attachment) {
		return new ClinicalAttachmentDto(
			attachment.getId(),
			attachment.getOriginalFilename(),
			attachment.getSizeBytes(),
			attachment.getUploadedAt()
		);
	}

}
