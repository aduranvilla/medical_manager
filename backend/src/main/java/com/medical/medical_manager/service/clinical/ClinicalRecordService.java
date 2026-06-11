package com.medical.medical_manager.service.clinical;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.dto.clinical.ClinicalDocumentDto;
import com.medical.medical_manager.dto.clinical.CreateMedicalReportRequest;
import com.medical.medical_manager.dto.clinical.CreateMedicalTestRequest;
import com.medical.medical_manager.dto.clinical.CreatePrescriptionRequest;
import com.medical.medical_manager.dto.clinical.CreateVaccineRequest;
import com.medical.medical_manager.dto.clinical.MedicalReportDto;
import com.medical.medical_manager.dto.clinical.MedicalTestDto;
import com.medical.medical_manager.dto.clinical.PrescriptionDto;
import com.medical.medical_manager.dto.clinical.VaccineDto;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.ClinicalDocument;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Vaccine;
import com.medical.medical_manager.repository.ClinicalDocumentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import com.medical.medical_manager.service.document.DownloadedClinicalDocument;
import com.medical.medical_manager.service.document.ClinicalDocumentFileService;
import com.medical.medical_manager.service.document.ClinicalDocumentFileService.UploadedClinicalDocument;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class ClinicalRecordService {
	private final PrescriptionRepository prescriptionRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final ClinicalDocumentRepository documentRepository;
	private final VaccineRepository vaccineRepository;
	private final ClinicalRecordAccessPolicy accessPolicy;
	private final CommonService commonService;
	private final PortalMapper mapper;
	private final ClinicalDocumentFileService documentFileService;

	ClinicalRecordService(
		PrescriptionRepository prescriptionRepository,
		MedicalReportRepository medicalReportRepository,
		MedicalTestRepository medicalTestRepository,
		ClinicalDocumentRepository documentRepository,
		VaccineRepository vaccineRepository,
		ClinicalRecordAccessPolicy accessPolicy,
		CommonService commonService,
		PortalMapper mapper,
		ClinicalDocumentFileService documentFileService
	) {
		this.prescriptionRepository = prescriptionRepository;
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.documentRepository = documentRepository;
		this.vaccineRepository = vaccineRepository;
		this.accessPolicy = accessPolicy;
		this.commonService = commonService;
		this.mapper = mapper;
		this.documentFileService = documentFileService;
	}

	public List<PrescriptionDto> getPrescriptions(String username, Long patientId) {
		List<Prescription> prescriptions = findPrescriptions(accessPolicy.currentUser(username), patientId);
		List<PrescriptionDto> prescriptionDtos = new ArrayList<>();
		for (Prescription prescription : prescriptions) {
			PrescriptionDto dto = mapper.mapPrescriptionDto(prescription);
			prescriptionDtos.add(dto);
		}
		return prescriptionDtos;
	}

	public PrescriptionDto getPrescription(String username, Long prescriptionId) {
		Prescription prescription = findPrescriptionById(prescriptionId);
		accessPolicy.checkCanAccessClinicalRecord(accessPolicy.currentUser(username), prescription.getPatient().getId(), prescription.getProfessional().getId(), "consultar una receta");
		return mapper.mapPrescriptionDto(prescription);
	}

	public List<MedicalReportDto> getMedicalReports(String username, Long patientId, Long professionalId) {
		List<MedicalReport> reports = findMedicalReports(accessPolicy.currentUser(username), patientId, professionalId);
		List<MedicalReportDto> reportDtos = new ArrayList<>();
		for (MedicalReport report : reports) {
			MedicalReportDto dto = mapper.mapMedicalReportDto(report);
			reportDtos.add(dto);
		}
		return reportDtos;
	}

	public MedicalReportDto getMedicalReport(String username, Long medicalReportId) {
		MedicalReport report = findMedicalReportById(medicalReportId);
		accessPolicy.checkCanAccessClinicalRecord(accessPolicy.currentUser(username), report.getPatient().getId(), report.getProfessional().getId(), "consultar un informe médico");
		return mapper.mapMedicalReportDto(report);
	}

	public List<MedicalTestDto> getMedicalTests(String username, Long patientId, Long professionalId) {
		List<MedicalTest> medicalTests = findMedicalTests(accessPolicy.currentUser(username), patientId, professionalId);
		List<MedicalTestDto> medicalTestDtos = new ArrayList<>();
		for (MedicalTest medicalTest : medicalTests) {
			MedicalTestDto dto = mapper.mapMedicalTestDto(medicalTest);
			medicalTestDtos.add(dto);
		}
		return medicalTestDtos;
	}

	public MedicalTestDto getMedicalTest(String username, Long medicalTestId) {
		MedicalTest medicalTest = findMedicalTestById(medicalTestId);
		accessPolicy.checkCanAccessClinicalRecord(accessPolicy.currentUser(username), medicalTest.getPatient().getId(), medicalTest.getProfessional().getId(), "consultar una prueba médica");
		return mapper.mapMedicalTestDto(medicalTest);
	}

	@Transactional
	public ClinicalDocumentDto uploadMedicalReportDocument(String username, Long medicalReportId, MultipartFile file) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede adjuntar documentos a informes médicos");
		MedicalReport report = findMedicalReportById(medicalReportId);
		accessPolicy.checkCanAccessClinicalRecord(currentUser, report.getPatient().getId(), report.getProfessional().getId(), "adjuntar documentos a un informe médico");
		if (documentRepository.existsByMedicalReportId(medicalReportId)) {
			throw new ResponseStatusException(BAD_REQUEST, "El informe médico ya tiene un documento adjunto");
		}
		UploadedClinicalDocument uploadedDocument = documentFileService.preparePdf(file);

		ClinicalDocument document = new ClinicalDocument();
		document.setMedicalReport(report);
		document.setUploadedBy(currentUser.user());
		document.setOriginalFilename(uploadedDocument.originalFilename());
		document.setContentType(uploadedDocument.contentType());
		document.setSizeBytes(uploadedDocument.sizeBytes());
		document.setContent(uploadedDocument.content());
		document.setUploadedAt(LocalDateTime.now());
		return mapClinicalDocumentDto(documentRepository.save(document));
	}

	@Transactional
	public ClinicalDocumentDto uploadMedicalTestDocument(String username, Long medicalTestId, MultipartFile file) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede adjuntar documentos a pruebas médicas");
		MedicalTest medicalTest = findMedicalTestById(medicalTestId);
		accessPolicy.checkCanAccessClinicalRecord(currentUser, medicalTest.getPatient().getId(), medicalTest.getProfessional().getId(), "adjuntar documentos a una prueba médica");
		if (documentRepository.existsByMedicalTestId(medicalTestId)) {
			throw new ResponseStatusException(BAD_REQUEST, "La prueba médica ya tiene un documento adjunto");
		}
		UploadedClinicalDocument uploadedDocument = documentFileService.preparePdf(file);

		ClinicalDocument document = new ClinicalDocument();
		document.setMedicalTest(medicalTest);
		document.setUploadedBy(currentUser.user());
		document.setOriginalFilename(uploadedDocument.originalFilename());
		document.setContentType(uploadedDocument.contentType());
		document.setSizeBytes(uploadedDocument.sizeBytes());
		document.setContent(uploadedDocument.content());
		document.setUploadedAt(LocalDateTime.now());
		return mapClinicalDocumentDto(documentRepository.save(document));
	}

	public DownloadedClinicalDocument downloadMedicalReportDocument(String username, Long medicalReportId) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		MedicalReport report = findMedicalReportById(medicalReportId);
		accessPolicy.checkCanAccessClinicalRecord(currentUser, report.getPatient().getId(), report.getProfessional().getId(), "descargar el documento de un informe médico");
		ClinicalDocument document = findDocumentByMedicalReportId(medicalReportId);
		return new DownloadedClinicalDocument(document.getOriginalFilename(), documentFileService.readContent(document));
	}

	public DownloadedClinicalDocument downloadMedicalTestDocument(String username, Long medicalTestId) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		MedicalTest medicalTest = findMedicalTestById(medicalTestId);
		accessPolicy.checkCanAccessClinicalRecord(currentUser, medicalTest.getPatient().getId(), medicalTest.getProfessional().getId(), "descargar el documento de una prueba médica");
		ClinicalDocument document = findDocumentByMedicalTestId(medicalTestId);
		return new DownloadedClinicalDocument(document.getOriginalFilename(), documentFileService.readContent(document));
	}

	public List<VaccineDto> getVaccines(String username, Long patientId) {
		List<Vaccine> vaccines = findVaccines(accessPolicy.currentUser(username), patientId);
		List<VaccineDto> vaccineDtos = new ArrayList<>();
		for (Vaccine vaccine : vaccines) {
			VaccineDto dto = mapper.mapVaccineDto(vaccine);
			vaccineDtos.add(dto);
		}
		return vaccineDtos;
	}

	public VaccineDto getVaccine(String username, Long vaccineId) {
		Vaccine vaccine = findVaccineById(vaccineId);
		accessPolicy.checkCanAccessClinicalRecord(accessPolicy.currentUser(username), vaccine.getPatient().getId(), vaccine.getProfessional().getId(), "consultar una vacuna");
		return mapper.mapVaccineDto(vaccine);
	}

	@Transactional
	public PrescriptionDto createPrescription(String username, CreatePrescriptionRequest request) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		Professional professional = accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede emitir recetas");
		Patient patient = accessPolicy.findPatientById(request.patientId());
		LocalDate issuedAt = LocalDate.now();
		boolean chronic = false;
		if (Boolean.TRUE.equals(request.chronic())) {
			chronic = true;
		}

		if (chronic) {
			if (request.expiresAt() != null) {
				throw new ResponseStatusException(BAD_REQUEST, "Una receta crónica no puede tener fecha de caducidad");
			}
		}
		if (!chronic) {
			if (request.expiresAt() == null) {
				throw new ResponseStatusException(BAD_REQUEST, "Debes indicar una fecha de caducidad o marcar la receta como crónica");
			}
		}
		if (!chronic) {
			if (request.expiresAt().isBefore(issuedAt)) {
				throw new ResponseStatusException(BAD_REQUEST, "La fecha de caducidad no puede ser anterior a hoy");
			}
		}

		Prescription prescription = new Prescription();
		prescription.setPatient(patient);
		prescription.setProfessional(professional);
		prescription.setMedication(request.medication().trim());
		prescription.setDosage(request.dosage().trim());
		prescription.setInstructions(request.instructions().trim());
		prescription.setIssuedAt(issuedAt);
		if (chronic) {
			prescription.setExpiresAt(null);
		} else {
			prescription.setExpiresAt(request.expiresAt());
		}
		prescription.setActive(true);

		return mapper.mapPrescriptionDto(prescriptionRepository.save(prescription));
	}

	@Transactional
	public MedicalReportDto createMedicalReport(String username, CreateMedicalReportRequest request) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		Professional professional = accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede crear informes médicos");
		Patient patient = accessPolicy.findPatientById(request.patientId());

		MedicalReport report = new MedicalReport();
		report.setPatient(patient);
		report.setProfessional(professional);
		report.setSummary(request.summary().trim());
		report.setDiagnosis(request.diagnosis().trim());
		report.setTreatmentPlan(commonService.trimToNull(request.treatmentPlan()));
		report.setCreatedAt(LocalDateTime.now());

		return mapper.mapMedicalReportDto(medicalReportRepository.save(report));
	}

	@Transactional
	public MedicalTestDto createMedicalTest(String username, CreateMedicalTestRequest request) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		Professional professional = accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede registrar pruebas médicas");
		Patient patient = accessPolicy.findPatientById(request.patientId());

		MedicalTest medicalTest = new MedicalTest();
		medicalTest.setPatient(patient);
		medicalTest.setProfessional(professional);
		medicalTest.setTestName(request.testName().trim());
		medicalTest.setResult(request.result().trim());
		medicalTest.setPerformedAt(request.performedAt());
		medicalTest.setNotes(commonService.trimToNull(request.notes()));

		return mapper.mapMedicalTestDto(medicalTestRepository.save(medicalTest));
	}

	@Transactional
	public VaccineDto createVaccine(String username, CreateVaccineRequest request) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		Professional professional = accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede registrar vacunas");
		Patient patient = accessPolicy.findPatientById(request.patientId());

		Vaccine vaccine = new Vaccine();
		vaccine.setPatient(patient);
		vaccine.setProfessional(professional);
		vaccine.setName(request.name().trim());
		vaccine.setDose(commonService.trimToNull(request.dose()));
		vaccine.setAdministeredAt(request.administeredAt());
		vaccine.setNotes(commonService.trimToNull(request.notes()));
		vaccine.setCreatedAt(LocalDateTime.now());

		return mapper.mapVaccineDto(vaccineRepository.save(vaccine));
	}

	private List<Prescription> findPrescriptions(CurrentUserContext currentUser, Long patientId) {
		if (currentUser.isPatient()) {
			return prescriptionRepository.findByPatientIdOrderByIssuedAtDesc(currentUser.patientId());
		}
		if (currentUser.isProfessional()) {
			if (patientId == null) {
				return prescriptionRepository.findByProfessionalIdOrderByIssuedAtDesc(currentUser.professionalId());
			}
			commonService.findPatientById(patientId);
			return prescriptionRepository.findPrescriptionsForProfessionalAndPatient(currentUser.professionalId(), patientId);
		}
		return List.of();
	}

	private List<MedicalReport> findMedicalReports(CurrentUserContext currentUser, Long patientId, Long professionalId) {
		if (currentUser.isPatient()) {
			if (professionalId == null) {
				return medicalReportRepository.findByPatientIdOrderByCreatedAtDesc(currentUser.patientId());
			}
			accessPolicy.checkIsProfessionalThatExists(professionalId);
			return medicalReportRepository.findReportsForProfessionalAndPatient(professionalId, currentUser.patientId());
		}
		if (currentUser.isProfessional()) {
			if (patientId == null) {
				return medicalReportRepository.findByProfessionalIdOrderByCreatedAtDesc(currentUser.professionalId());
			}
			commonService.findPatientById(patientId);
			return medicalReportRepository.findReportsForProfessionalAndPatient(currentUser.professionalId(), patientId);
		}
		return List.of();
	}

	private List<MedicalTest> findMedicalTests(CurrentUserContext currentUser, Long patientId, Long professionalId) {
		if (currentUser.isPatient()) {
			if (professionalId == null) {
				return medicalTestRepository.findByPatientIdOrderByPerformedAtDesc(currentUser.patientId());
			}
			accessPolicy.checkIsProfessionalThatExists(professionalId);
			return medicalTestRepository.findTestsForProfessionalAndPatient(professionalId, currentUser.patientId());
		}
		if (currentUser.isProfessional()) {
			if (patientId == null) {
				throw new ResponseStatusException(BAD_REQUEST, "Debes seleccionar un paciente");
			}
			commonService.findPatientById(patientId);
			return medicalTestRepository.findTestsForProfessionalAndPatient(currentUser.professionalId(), patientId);
		}
		return List.of();
	}

	private List<Vaccine> findVaccines(CurrentUserContext currentUser, Long patientId) {
		if (currentUser.isPatient()) {
			return vaccineRepository.findByPatientIdOrderByAdministeredAtDesc(currentUser.patientId());
		}
		if (currentUser.isProfessional()) {
			if (patientId == null) {
				return vaccineRepository.findByProfessionalIdOrderByAdministeredAtDesc(currentUser.professionalId());
			}
			commonService.findPatientById(patientId);
			return vaccineRepository.findVaccinesForProfessionalAndPatient(currentUser.professionalId(), patientId);
		}
		return List.of();
	}

	private ClinicalDocument findDocumentByMedicalReportId(Long medicalReportId) {
		Optional<ClinicalDocument> document = documentRepository.findByMedicalReportId(medicalReportId);
		if (document.isEmpty()) {
			throw new ResourceNotFoundException("Documento adjunto no encontrado para informe médico: " + medicalReportId);
		}
		return document.get();
	}

	private ClinicalDocument findDocumentByMedicalTestId(Long medicalTestId) {
		Optional<ClinicalDocument> document = documentRepository.findByMedicalTestId(medicalTestId);
		if (document.isEmpty()) {
			throw new ResourceNotFoundException("Documento adjunto no encontrado para prueba médica: " + medicalTestId);
		}
		return document.get();
	}

	private Prescription findPrescriptionById(Long prescriptionId) {
		Optional<Prescription> prescription = prescriptionRepository.findById(prescriptionId);
		if (prescription.isEmpty()) {
			throw new ResourceNotFoundException("Receta no encontrada: " + prescriptionId);
		}
		return prescription.get();
	}

	private MedicalReport findMedicalReportById(Long medicalReportId) {
		Optional<MedicalReport> report = medicalReportRepository.findById(medicalReportId);
		if (report.isEmpty()) {
			throw new ResourceNotFoundException("Informe médico no encontrado: " + medicalReportId);
		}
		return report.get();
	}

	private MedicalTest findMedicalTestById(Long medicalTestId) {
		Optional<MedicalTest> medicalTest = medicalTestRepository.findById(medicalTestId);
		if (medicalTest.isEmpty()) {
			throw new ResourceNotFoundException("Prueba médica no encontrada: " + medicalTestId);
		}
		return medicalTest.get();
	}

	private Vaccine findVaccineById(Long vaccineId) {
		Optional<Vaccine> vaccine = vaccineRepository.findById(vaccineId);
		if (vaccine.isEmpty()) {
			throw new ResourceNotFoundException("Vacuna no encontrada: " + vaccineId);
		}
		return vaccine.get();
	}

	private ClinicalDocumentDto mapClinicalDocumentDto(ClinicalDocument document) {
		return new ClinicalDocumentDto(
			document.getId(),
			document.getOriginalFilename(),
			document.getSizeBytes(),
			document.getUploadedAt()
		);
	}

}
