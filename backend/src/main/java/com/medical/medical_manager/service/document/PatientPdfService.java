package com.medical.medical_manager.service.document;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.dto.appointment.AppointmentDto;
import com.medical.medical_manager.dto.clinical.MedicalReportDto;
import com.medical.medical_manager.dto.clinical.MedicalTestDto;
import com.medical.medical_manager.dto.clinical.PrescriptionDto;
import com.medical.medical_manager.dto.clinical.VaccineDto;
import com.medical.medical_manager.dto.patient.PatientDetailsDto;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Vaccine;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class PatientPdfService {
	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final VaccineRepository vaccineRepository;
	private final CommonService commonService;
	private final PortalMapper mapper;

	PatientPdfService(
		AppointmentRepository appointmentRepository,
		PrescriptionRepository prescriptionRepository,
		MedicalReportRepository medicalReportRepository,
		MedicalTestRepository medicalTestRepository,
		VaccineRepository vaccineRepository,
		CommonService commonService,
		PortalMapper mapper
	) {
		this.appointmentRepository = appointmentRepository;
		this.prescriptionRepository = prescriptionRepository;
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.vaccineRepository = vaccineRepository;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	public byte[] getPatientPdf(String username, Long patientId) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PROFESSIONAL, "Solo un profesional puede descargar informacion de pacientes");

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

	public String getPatientPdfFilename(String username, Long patientId) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PROFESSIONAL, "Solo un profesional puede descargar informacion de pacientes");
		return pdfFilename(commonService.findPatientById(patientId).getUserAccount().getDocumentNumber());
	}

	public byte[] getMyPatientPdf(String username) {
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

	public String getMyPatientPdfFilename(String username) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PATIENT, "Solo un paciente puede descargar su historial clinico");
		return pdfFilename(user.getDocumentNumber());
	}

	private byte[] buildPatientPdf(
		Patient patient,
		List<AppointmentDto> appointments,
		List<PrescriptionDto> prescriptions,
		List<MedicalTestDto> medicalTests,
		List<MedicalReportDto> reports,
		List<VaccineDto> vaccines
	) {
		PdfDocumentGenerator pdf = new PdfDocumentGenerator();
		PatientDetailsDto details = mapper.mapPatientDetailsDto(patient);
		pdf.addTitle("Informacion del paciente");
		pdf.addLine("Nombre: " + details.fullName());
		pdf.addLine("Usuario: " + details.username());
		pdf.addLine("Email: " + details.email());
		pdf.addLine("DNI/NIE: " + formatValue(details.documentNumber()));
		pdf.addLine("Fecha de nacimiento: " + formatValue(details.dateOfBirth()));
		pdf.addLine("Seguro: " + formatValue(details.insuranceNumber()));
		pdf.addLine("Grupo sanguíneo: " + formatValue(details.bloodType()));
		pdf.addWrappedLine("Alergias: " + formatValue(details.allergies()));
		String statusText;
		if (details.enabled()) {
			statusText = "Activo";
		} else {
			statusText = "Inactivo";
		}
		pdf.addLine("Estado: " + statusText);

		addAppointments(pdf, appointments);
		addPrescriptions(pdf, prescriptions);
		addMedicalTests(pdf, medicalTests);
		addReports(pdf, reports);
		addVaccines(pdf, vaccines);

		return pdf.toByteArray();
	}

	private void addAppointments(PdfDocumentGenerator pdf, List<AppointmentDto> appointments) {
		pdf.addSection("Citas");
		if (appointments.isEmpty()) {
			pdf.addLine("No hay citas registradas.");
			return;
		}

		for (AppointmentDto appointment : appointments) {
			pdf.addLine(formatValue(appointment.scheduledAt()) + " | " + appointment.status() + " | " + appointment.reason());
			pdf.addLine("Profesional: " + appointment.professionalName());
			if (hasText(appointment.notes())) {
				pdf.addWrappedLine("Notas: " + appointment.notes());
			}
			pdf.addBlankLine();
		}
	}

	private void addPrescriptions(PdfDocumentGenerator pdf, List<PrescriptionDto> prescriptions) {
		pdf.addSection("Recetas");
		if (prescriptions.isEmpty()) {
			pdf.addLine("No hay recetas registradas.");
			return;
		}

		for (PrescriptionDto prescription : prescriptions) {
			String activeText;
			if (prescription.active()) {
				activeText = "Activa";
			} else {
				activeText = "Inactiva";
			}
			pdf.addLine(formatValue(prescription.issuedAt()) + " | " + prescription.medication() + " | " + activeText);
			pdf.addWrappedLine("Dosis: " + prescription.dosage());
			pdf.addLine("Profesional: " + prescription.professionalName());
			if (prescription.expiresAt() != null) {
				pdf.addLine("Caduca: " + formatValue(prescription.expiresAt()));
			}
			pdf.addWrappedLine("Instrucciones: " + prescription.instructions());
			pdf.addBlankLine();
		}
	}

	private void addMedicalTests(PdfDocumentGenerator pdf, List<MedicalTestDto> medicalTests) {
		pdf.addSection("Pruebas médicas");
		if (medicalTests.isEmpty()) {
			pdf.addLine("No hay pruebas médicas registradas.");
			return;
		}

		for (MedicalTestDto medicalTest : medicalTests) {
			pdf.addLine(formatValue(medicalTest.performedAt()) + " | " + medicalTest.testName());
			pdf.addWrappedLine("Resultado: " + medicalTest.result());
			if (hasText(medicalTest.notes())) {
				pdf.addWrappedLine("Notas: " + medicalTest.notes());
			}
			pdf.addBlankLine();
		}
	}

	private void addReports(PdfDocumentGenerator pdf, List<MedicalReportDto> reports) {
		pdf.addSection("Informes médicos");
		if (reports.isEmpty()) {
			pdf.addLine("No hay informes médicos registrados.");
			return;
		}

		for (MedicalReportDto report : reports) {
			pdf.addLine(formatValue(report.createdAt()) + " | " + report.diagnosis());
			pdf.addWrappedLine("Resumen: " + report.summary());
			if (hasText(report.treatmentPlan())) {
				pdf.addWrappedLine("Plan: " + report.treatmentPlan());
			}
			pdf.addBlankLine();
		}
	}

	private void addVaccines(PdfDocumentGenerator pdf, List<VaccineDto> vaccines) {
		pdf.addSection("Vacunas");
		if (vaccines.isEmpty()) {
			pdf.addLine("No hay vacunas registradas.");
			return;
		}

		for (VaccineDto vaccine : vaccines) {
			pdf.addLine(formatValue(vaccine.administeredAt()) + " | " + vaccine.name());
			if (hasText(vaccine.dose())) {
				pdf.addLine("Dosis: " + vaccine.dose());
			}
			if (hasText(vaccine.notes())) {
				pdf.addWrappedLine("Notas: " + vaccine.notes());
			}
			pdf.addBlankLine();
		}
	}

	private List<AppointmentDto> getAppointmentsForProfessionalAndPatient(Long professionalId, Long patientId) {
		List<AppointmentDto> appointmentDtos = new ArrayList<>();
		for (Appointment appointment : appointmentRepository.findAppointmentsForProfessionalAndPatient(professionalId, patientId)) {
			AppointmentDto dto = mapper.mapAppointmentDto(appointment);
			appointmentDtos.add(dto);
		}
		return appointmentDtos;
	}

	private List<PrescriptionDto> getPrescriptionsForProfessionalAndPatient(Long professionalId, Long patientId) {
		List<PrescriptionDto> prescriptionDtos = new ArrayList<>();
		for (Prescription prescription : prescriptionRepository.findPrescriptionsForProfessionalAndPatient(professionalId, patientId)) {
			PrescriptionDto dto = mapper.mapPrescriptionDto(prescription);
			prescriptionDtos.add(dto);
		}
		return prescriptionDtos;
	}

	private List<MedicalTestDto> getTestsForProfessionalAndPatient(Long professionalId, Long patientId) {
		List<MedicalTestDto> medicalTestDtos = new ArrayList<>();
		for (MedicalTest medicalTest : medicalTestRepository.findTestsForProfessionalAndPatient(professionalId, patientId)) {
			MedicalTestDto dto = mapper.mapMedicalTestDto(medicalTest);
			medicalTestDtos.add(dto);
		}
		return medicalTestDtos;
	}

	private List<MedicalReportDto> getReportsForProfessionalAndPatient(Long professionalId, Long patientId) {
		List<MedicalReportDto> reportDtos = new ArrayList<>();
		for (MedicalReport report : medicalReportRepository.findReportsForProfessionalAndPatient(professionalId, patientId)) {
			MedicalReportDto dto = mapper.mapMedicalReportDto(report);
			reportDtos.add(dto);
		}
		return reportDtos;
	}

	private List<VaccineDto> getVaccinesForProfessionalAndPatient(Long professionalId, Long patientId) {
		List<VaccineDto> vaccineDtos = new ArrayList<>();
		for (Vaccine vaccine : vaccineRepository.findVaccinesForProfessionalAndPatient(professionalId, patientId)) {
			VaccineDto dto = mapper.mapVaccineDto(vaccine);
			vaccineDtos.add(dto);
		}
		return vaccineDtos;
	}

	private List<AppointmentDto> getPatientAppointments(Long patientId) {
		List<AppointmentDto> appointmentDtos = new ArrayList<>();
		for (Appointment appointment : appointmentRepository.findByPatientIdOrderByScheduledAtDesc(patientId)) {
			AppointmentDto dto = mapper.mapAppointmentDto(appointment);
			appointmentDtos.add(dto);
		}
		return appointmentDtos;
	}

	private List<PrescriptionDto> getPatientPrescriptions(Long patientId) {
		List<PrescriptionDto> prescriptionDtos = new ArrayList<>();
		for (Prescription prescription : prescriptionRepository.findByPatientIdOrderByIssuedAtDesc(patientId)) {
			PrescriptionDto dto = mapper.mapPrescriptionDto(prescription);
			prescriptionDtos.add(dto);
		}
		return prescriptionDtos;
	}

	private List<MedicalTestDto> getPatientMedicalTests(Long patientId) {
		List<MedicalTestDto> medicalTestDtos = new ArrayList<>();
		for (MedicalTest medicalTest : medicalTestRepository.findByPatientIdOrderByPerformedAtDesc(patientId)) {
			MedicalTestDto dto = mapper.mapMedicalTestDto(medicalTest);
			medicalTestDtos.add(dto);
		}
		return medicalTestDtos;
	}

	private List<MedicalReportDto> getPatientReports(Long patientId) {
		List<MedicalReportDto> reportDtos = new ArrayList<>();
		for (MedicalReport report : medicalReportRepository.findByPatientIdOrderByCreatedAtDesc(patientId)) {
			MedicalReportDto dto = mapper.mapMedicalReportDto(report);
			reportDtos.add(dto);
		}
		return reportDtos;
	}

	private List<VaccineDto> getPatientVaccines(Long patientId) {
		List<VaccineDto> vaccineDtos = new ArrayList<>();
		for (Vaccine vaccine : vaccineRepository.findByPatientIdOrderByAdministeredAtDesc(patientId)) {
			VaccineDto dto = mapper.mapVaccineDto(vaccine);
			vaccineDtos.add(dto);
		}
		return vaccineDtos;
	}

	private String formatValue(Object value) {
		if (value == null) {
			return "Sin registrar";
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
		if (value == null) {
			return false;
		}
		if (value.isBlank()) {
			return false;
		}
		return true;
	}
}
