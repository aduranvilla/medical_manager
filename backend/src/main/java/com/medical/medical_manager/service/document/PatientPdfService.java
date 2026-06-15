package com.medical.medical_manager.service.document;

import com.medical.medical_manager.dto.appointment.AppointmentDto;
import com.medical.medical_manager.dto.clinical.MedicalReportDto;
import com.medical.medical_manager.dto.clinical.MedicalTestDto;
import com.medical.medical_manager.dto.clinical.PrescriptionDto;
import com.medical.medical_manager.dto.clinical.VaccineDto;
import com.medical.medical_manager.dto.patient.PatientDetailsDto;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.samskivert.mustache.Mustache;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class PatientPdfService {
	private static final String TEMPLATE_LOCATION = "classpath:/templates/pdf/patient-history.html";
	private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final VaccineRepository vaccineRepository;
	private final CommonService commonService;
	private final PortalMapper mapper;
	private final PdfDocumentGenerator pdfDocumentGenerator;
	private final ResourceLoader resourceLoader;
	private final Resource logoResource;
	private final Mustache.Compiler mustacheCompiler;

	PatientPdfService(
		AppointmentRepository appointmentRepository,
		PrescriptionRepository prescriptionRepository,
		MedicalReportRepository medicalReportRepository,
		MedicalTestRepository medicalTestRepository,
		VaccineRepository vaccineRepository,
		CommonService commonService,
		PortalMapper mapper,
		PdfDocumentGenerator pdfDocumentGenerator,
		ResourceLoader resourceLoader,
		@Value("${medical-manager.frontend.logo-location:file:../frontend/static/img/logo.png}") Resource logoResource,
		Mustache.Compiler mustacheCompiler
	) {
		this.appointmentRepository = appointmentRepository;
		this.prescriptionRepository = prescriptionRepository;
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.vaccineRepository = vaccineRepository;
		this.commonService = commonService;
		this.mapper = mapper;
		this.pdfDocumentGenerator = pdfDocumentGenerator;
		this.resourceLoader = resourceLoader;
		this.logoResource = logoResource;
		this.mustacheCompiler = mustacheCompiler;
	}

	public DownloadedPdfDocument downloadPatientPdf(String username, Long patientId) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PROFESSIONAL, "Solo un profesional puede descargar información de pacientes");

		Professional professional = commonService.findProfessional(username);
		Patient patient = commonService.findPatientById(patientId);

		return buildPatientPdf(
			patient,
			getAppointmentsForProfessionalAndPatient(professional.getId(), patientId),
			getPrescriptionsForProfessionalAndPatient(professional.getId(), patientId),
			getTestsForProfessionalAndPatient(professional.getId(), patientId),
			getReportsForProfessionalAndPatient(professional.getId(), patientId),
			getVaccinesForProfessionalAndPatient(professional.getId(), patientId)
		);
	}

	public DownloadedPdfDocument downloadMyPatientPdf(String username) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PATIENT, "Solo un paciente puede descargar su historial clinico");

		Patient patient = commonService.findPatient(username);
		Long patientId = patient.getId();

		return buildPatientPdf(
			patient,
			getPatientAppointments(patientId),
			getPatientPrescriptions(patientId),
			getPatientMedicalTests(patientId),
			getPatientReports(patientId),
			getPatientVaccines(patientId)
		);
	}

	private DownloadedPdfDocument buildPatientPdf(
		Patient patient,
		List<AppointmentDto> appointments,
		List<PrescriptionDto> prescriptions,
		List<MedicalTestDto> medicalTests,
		List<MedicalReportDto> reports,
		List<VaccineDto> vaccines
	) {
		PatientDetailsDto details = mapper.mapPatientDetailsDto(patient);
		String filename = pdfFilename(details.documentNumber());
		String html = renderTemplate(Map.of(
			"logo", logoDataUri(),
			"patient", patientModel(details),
			"sections", List.of(
				new PdfSection("Citas", "No hay citas registradas.", appointmentEntries(appointments)),
				new PdfSection("Recetas", "No hay recetas registradas.", prescriptionEntries(prescriptions)),
				new PdfSection("Pruebas médicas", "No hay pruebas médicas registradas.", medicalTestEntries(medicalTests)),
				new PdfSection("Informes médicos", "No hay informes médicos registrados.", reportEntries(reports)),
				new PdfSection("Vacunas", "No hay vacunas registradas.", vaccineEntries(vaccines))
			)
		));
		return new DownloadedPdfDocument(filename, pdfDocumentGenerator.generate(html));
	}

	private Map<String, Object> patientModel(PatientDetailsDto details) {
		return Map.of(
			"fullName", formatValue(details.fullName()),
			"username", formatValue(details.username()),
			"email", formatValue(details.email()),
			"documentNumber", formatValue(details.documentNumber()),
			"dateOfBirth", formatValue(details.dateOfBirth()),
			"insuranceNumber", formatValue(details.insuranceNumber()),
			"bloodType", formatValue(details.bloodType()),
			"allergies", formatValue(details.allergies()),
			"status", details.enabled() ? "Activo" : "Inactivo"
		);
	}

	private String renderTemplate(Map<String, Object> model) {
		Resource template = resourceLoader.getResource(TEMPLATE_LOCATION);
		try {
			String source = template.getContentAsString(StandardCharsets.UTF_8);
			return mustacheCompiler.compile(source).execute(model);
		} catch (IOException exception) {
			throw new IllegalStateException("No se pudo leer la plantilla del PDF del paciente", exception);
		}
	}

	private String logoDataUri() {
		if (logoResource == null) {
			return "";
		}
		try {
			byte[] logoContent = logoResource.getContentAsByteArray();
			if (logoContent == null || logoContent.length == 0) {
				return "";
			}
			return "data:image/png;base64," + Base64.getEncoder().encodeToString(logoContent);
		} catch (IOException exception) {
			throw new IllegalStateException("No se pudo leer el logo de la aplicacion", exception);
		}
	}

	private List<PdfEntry> appointmentEntries(List<AppointmentDto> appointments) {
		List<PdfEntry> entries = new ArrayList<>();
		for (AppointmentDto appointment : appointments) {
			List<String> lines = new ArrayList<>();
			lines.add("Profesional: " + formatValue(appointment.professionalName()));
			if (hasText(appointment.notes())) {
				lines.add("Notas: " + appointment.notes());
			}
			entries.add(new PdfEntry(formatValue(appointment.scheduledAt()) + " | " + formatAppointmentStatus(appointment.status()) + " | " + appointment.reason(), lines));
		}
		return entries;
	}

	private String formatAppointmentStatus(String status) {
		String normalizedStatus = formatValue(status);
		return switch (normalizedStatus) {
			case "SCHEDULED" -> "PROGRAMADA";
			case "COMPLETED" -> "COMPLETADA";
			case "CANCELED" -> "CANCELADA";
			default -> normalizedStatus;
		};
	}

	private List<PdfEntry> prescriptionEntries(List<PrescriptionDto> prescriptions) {
		List<PdfEntry> entries = new ArrayList<>();
		for (PrescriptionDto prescription : prescriptions) {
			List<String> lines = new ArrayList<>();
			lines.add("Dosis: " + formatValue(prescription.dosage()));
			lines.add("Profesional: " + formatValue(prescription.professionalName()));
			if (prescription.expiresAt() != null) {
				lines.add("Caduca: " + formatValue(prescription.expiresAt()));
			}
			lines.add("Instrucciones: " + formatValue(prescription.instructions()));
			entries.add(new PdfEntry(formatValue(prescription.issuedAt()) + " | " + prescription.medication() + " | " + activeText(prescription.active()), lines));
		}
		return entries;
	}

	private List<PdfEntry> medicalTestEntries(List<MedicalTestDto> medicalTests) {
		List<PdfEntry> entries = new ArrayList<>();
		for (MedicalTestDto medicalTest : medicalTests) {
			List<String> lines = new ArrayList<>();
			lines.add("Resultado: " + formatValue(medicalTest.result()));
			if (hasText(medicalTest.notes())) {
				lines.add("Notas: " + medicalTest.notes());
			}
			entries.add(new PdfEntry(formatValue(medicalTest.performedAt()) + " | " + medicalTest.testName(), lines));
		}
		return entries;
	}

	private List<PdfEntry> reportEntries(List<MedicalReportDto> reports) {
		List<PdfEntry> entries = new ArrayList<>();
		for (MedicalReportDto report : reports) {
			List<String> lines = new ArrayList<>();
			lines.add("Resumen: " + formatValue(report.summary()));
			if (hasText(report.treatmentPlan())) {
				lines.add("Plan: " + report.treatmentPlan());
			}
			entries.add(new PdfEntry(formatValue(report.createdAt()) + " | " + report.diagnosis(), lines));
		}
		return entries;
	}

	private List<PdfEntry> vaccineEntries(List<VaccineDto> vaccines) {
		List<PdfEntry> entries = new ArrayList<>();
		for (VaccineDto vaccine : vaccines) {
			List<String> lines = new ArrayList<>();
			if (hasText(vaccine.dose())) {
				lines.add("Dosis: " + vaccine.dose());
			}
			if (vaccine.nextDoseAt() != null) {
				lines.add("Próxima dosis: " + formatValue(vaccine.nextDoseAt()));
			}
			if (hasText(vaccine.notes())) {
				lines.add("Notas: " + vaccine.notes());
			}
			entries.add(new PdfEntry(formatValue(vaccine.administeredAt()) + " | " + vaccine.name(), lines));
		}
		return entries;
	}

	private List<AppointmentDto> getAppointmentsForProfessionalAndPatient(Long professionalId, Long patientId) {
		return mapRecords(appointmentRepository.findAppointmentsForProfessionalAndPatient(professionalId, patientId), mapper::mapAppointmentDto);
	}

	private List<PrescriptionDto> getPrescriptionsForProfessionalAndPatient(Long professionalId, Long patientId) {
		return mapRecords(prescriptionRepository.findPrescriptionsForProfessionalAndPatient(professionalId, patientId), mapper::mapPrescriptionDto);
	}

	private List<MedicalTestDto> getTestsForProfessionalAndPatient(Long professionalId, Long patientId) {
		return mapRecords(medicalTestRepository.findTestsForProfessionalAndPatient(professionalId, patientId), mapper::mapMedicalTestDto);
	}

	private List<MedicalReportDto> getReportsForProfessionalAndPatient(Long professionalId, Long patientId) {
		return mapRecords(medicalReportRepository.findReportsForProfessionalAndPatient(professionalId, patientId), mapper::mapMedicalReportDto);
	}

	private List<VaccineDto> getVaccinesForProfessionalAndPatient(Long professionalId, Long patientId) {
		return mapRecords(vaccineRepository.findVaccinesForProfessionalAndPatient(professionalId, patientId), mapper::mapVaccineDto);
	}

	private List<AppointmentDto> getPatientAppointments(Long patientId) {
		return mapRecords(appointmentRepository.findByPatientIdOrderByScheduledAtDesc(patientId), mapper::mapAppointmentDto);
	}

	private List<PrescriptionDto> getPatientPrescriptions(Long patientId) {
		return mapRecords(prescriptionRepository.findByPatientIdOrderByIssuedAtDesc(patientId), mapper::mapPrescriptionDto);
	}

	private List<MedicalTestDto> getPatientMedicalTests(Long patientId) {
		return mapRecords(medicalTestRepository.findByPatientIdOrderByPerformedAtDesc(patientId), mapper::mapMedicalTestDto);
	}

	private List<MedicalReportDto> getPatientReports(Long patientId) {
		return mapRecords(medicalReportRepository.findByPatientIdOrderByCreatedAtDesc(patientId), mapper::mapMedicalReportDto);
	}

	private List<VaccineDto> getPatientVaccines(Long patientId) {
		return mapRecords(vaccineRepository.findByPatientIdOrderByAdministeredAtDesc(patientId), mapper::mapVaccineDto);
	}

	private <T, R> List<R> mapRecords(List<T> records, Function<T, R> mapperFunction) {
		List<R> mappedRecords = new ArrayList<>();
		for (T record : records) {
			mappedRecords.add(mapperFunction.apply(record));
		}
		return mappedRecords;
	}

	private String activeText(boolean active) {
		return active ? "Activa" : "Inactiva";
	}

	private String formatValue(Object value) {
		if (value == null) {
			return "Sin registrar";
		}
		if (value instanceof LocalDateTime dateTime) {
			return dateTime.format(DATE_TIME_FORMATTER);
		}
		return value.toString();
	}

	private String pdfFilename(String documentNumber) {
		String safeDocumentNumber = requiredDocumentNumber(documentNumber).replaceAll("[^A-Za-z0-9._-]", "_");
		return safeDocumentNumber + ".pdf";
	}

	private String requiredDocumentNumber(String documentNumber) {
		if (documentNumber == null || documentNumber.isBlank()) {
			throw new ResponseStatusException(BAD_REQUEST, "El DNI/NIE del paciente es obligatorio para generar el PDF");
		}
		return documentNumber.trim();
	}

	private boolean hasText(String value) {
		return value != null && !value.isBlank();
	}

	private record PdfSection(String title, String emptyMessage, List<PdfEntry> entries) {
		private boolean empty() {
			return entries.isEmpty();
		}
	}

	private record PdfEntry(String title, List<String> lines) {
	}
}
