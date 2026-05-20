package com.medical.medical_manager.service;

import com.medical.medical_manager.dto.AppointmentDto;
import com.medical.medical_manager.dto.MedicalReportDto;
import com.medical.medical_manager.dto.MedicalTestDto;
import com.medical.medical_manager.dto.PatientDetailsDto;
import com.medical.medical_manager.dto.PrescriptionDto;
import com.medical.medical_manager.dto.VaccineDto;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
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
class PatientPdfPortalService {
	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final VaccineRepository vaccineRepository;
	private final PortalCommonService commonService;
	private final PortalMapper mapper;

	PatientPdfPortalService(
			AppointmentRepository appointmentRepository,
			PrescriptionRepository prescriptionRepository,
			MedicalReportRepository medicalReportRepository,
			MedicalTestRepository medicalTestRepository,
			VaccineRepository vaccineRepository,
			PortalCommonService commonService,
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
				getProfessionalPatientAppointments(professional.getId(), patientId),
				getProfessionalPatientPrescriptions(professional.getId(), patientId),
				getProfessionalPatientMedicalTests(professional.getId(), patientId),
				getProfessionalPatientReports(professional.getId(), patientId),
				getProfessionalPatientVaccines(professional.getId(), patientId)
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
		PdfTextDocument pdf = new PdfTextDocument();
		PatientDetailsDto details = mapper.toPatientDetailsDto(patient);
		pdf.addTitle("Informacion del paciente");
		pdf.addLine("Nombre: " + details.fullName());
		pdf.addLine("Usuario: " + details.username());
		pdf.addLine("Email: " + details.email());
		pdf.addLine("DNI/NIE: " + formatPdfValue(details.documentNumber()));
		pdf.addLine("Fecha de nacimiento: " + formatPdfValue(details.dateOfBirth()));
		pdf.addLine("Seguro: " + formatPdfValue(details.insuranceNumber()));
		pdf.addLine("Grupo sanguineo: " + formatPdfValue(details.bloodType()));
		pdf.addWrappedLine("Alergias: " + formatPdfValue(details.allergies()));
		pdf.addLine("Estado: " + (details.enabled() ? "Activo" : "Inactivo"));

		addAppointments(pdf, appointments);
		addPrescriptions(pdf, prescriptions);
		addMedicalTests(pdf, medicalTests);
		addReports(pdf, reports);
		addVaccines(pdf, vaccines);

		return pdf.toByteArray();
	}

	private void addAppointments(PdfTextDocument pdf, List<AppointmentDto> appointments) {
		pdf.addSection("Citas");
		if (appointments.isEmpty()) {
			pdf.addLine("No hay citas registradas.");
			return;
		}

		for (AppointmentDto item : appointments) {
			pdf.addLine(formatPdfValue(item.scheduledAt()) + " | " + item.status() + " | " + item.reason());
			pdf.addLine("Profesional: " + item.professionalName());
			if (hasText(item.notes())) {
				pdf.addWrappedLine("Notas: " + item.notes());
			}
			pdf.addBlankLine();
		}
	}

	private void addPrescriptions(PdfTextDocument pdf, List<PrescriptionDto> prescriptions) {
		pdf.addSection("Recetas");
		if (prescriptions.isEmpty()) {
			pdf.addLine("No hay recetas registradas.");
			return;
		}

		for (PrescriptionDto item : prescriptions) {
			pdf.addLine(formatPdfValue(item.issuedAt()) + " | " + item.medication() + " | " + (item.active() ? "Activa" : "Inactiva"));
			pdf.addWrappedLine("Dosis: " + item.dosage());
			pdf.addLine("Profesional: " + item.professionalName());
			if (item.expiresAt() != null) {
				pdf.addLine("Caduca: " + formatPdfValue(item.expiresAt()));
			}
			pdf.addWrappedLine("Instrucciones: " + item.instructions());
			pdf.addBlankLine();
		}
	}

	private void addMedicalTests(PdfTextDocument pdf, List<MedicalTestDto> medicalTests) {
		pdf.addSection("Pruebas medicas");
		if (medicalTests.isEmpty()) {
			pdf.addLine("No hay pruebas medicas registradas.");
			return;
		}

		for (MedicalTestDto item : medicalTests) {
			pdf.addLine(formatPdfValue(item.performedAt()) + " | " + item.testName());
			pdf.addWrappedLine("Resultado: " + item.result());
			if (hasText(item.notes())) {
				pdf.addWrappedLine("Notas: " + item.notes());
			}
			pdf.addBlankLine();
		}
	}

	private void addReports(PdfTextDocument pdf, List<MedicalReportDto> reports) {
		pdf.addSection("Informes medicos");
		if (reports.isEmpty()) {
			pdf.addLine("No hay informes medicos registrados.");
			return;
		}

		for (MedicalReportDto item : reports) {
			pdf.addLine(formatPdfValue(item.createdAt()) + " | " + item.diagnosis());
			pdf.addWrappedLine("Resumen: " + item.summary());
			if (hasText(item.treatmentPlan())) {
				pdf.addWrappedLine("Plan: " + item.treatmentPlan());
			}
			pdf.addBlankLine();
		}
	}

	private void addVaccines(PdfTextDocument pdf, List<VaccineDto> vaccines) {
		pdf.addSection("Vacunas");
		if (vaccines.isEmpty()) {
			pdf.addLine("No hay vacunas registradas.");
			return;
		}

		for (VaccineDto item : vaccines) {
			pdf.addLine(formatPdfValue(item.administeredAt()) + " | " + item.name());
			if (hasText(item.dose())) {
				pdf.addLine("Dosis: " + item.dose());
			}
			if (hasText(item.notes())) {
				pdf.addWrappedLine("Notas: " + item.notes());
			}
			pdf.addBlankLine();
		}
	}

	private List<AppointmentDto> getProfessionalPatientAppointments(Long professionalId, Long patientId) {
		List<AppointmentDto> appointmentDtos = new ArrayList<>();
		for (Appointment appointment : appointmentRepository.findByProfessionalIdAndPatientIdOrderByScheduledAtDesc(professionalId, patientId)) {
			appointmentDtos.add(mapper.toAppointmentDto(appointment));
		}
		return appointmentDtos;
	}

	private List<PrescriptionDto> getProfessionalPatientPrescriptions(Long professionalId, Long patientId) {
		List<PrescriptionDto> prescriptionDtos = new ArrayList<>();
		for (Prescription prescription : prescriptionRepository.findByProfessionalIdAndPatientIdOrderByIssuedAtDesc(professionalId, patientId)) {
			prescriptionDtos.add(mapper.toPrescriptionDto(prescription));
		}
		return prescriptionDtos;
	}

	private List<MedicalTestDto> getProfessionalPatientMedicalTests(Long professionalId, Long patientId) {
		List<MedicalTestDto> medicalTestDtos = new ArrayList<>();
		for (MedicalTest medicalTest : medicalTestRepository.findByProfessionalIdAndPatientIdOrderByPerformedAtDesc(professionalId, patientId)) {
			medicalTestDtos.add(mapper.toMedicalTestDto(medicalTest));
		}
		return medicalTestDtos;
	}

	private List<MedicalReportDto> getProfessionalPatientReports(Long professionalId, Long patientId) {
		List<MedicalReportDto> reportDtos = new ArrayList<>();
		for (MedicalReport report : medicalReportRepository.findByProfessionalIdAndPatientIdOrderByCreatedAtDesc(professionalId, patientId)) {
			reportDtos.add(mapper.toMedicalReportDto(report));
		}
		return reportDtos;
	}

	private List<VaccineDto> getProfessionalPatientVaccines(Long professionalId, Long patientId) {
		List<VaccineDto> vaccineDtos = new ArrayList<>();
		for (Vaccine vaccine : vaccineRepository.findByProfessionalIdAndPatientIdOrderByAdministeredAtDesc(professionalId, patientId)) {
			vaccineDtos.add(mapper.toVaccineDto(vaccine));
		}
		return vaccineDtos;
	}

	private List<AppointmentDto> getPatientAppointments(Long patientId) {
		List<AppointmentDto> appointmentDtos = new ArrayList<>();
		for (Appointment appointment : appointmentRepository.findByPatientIdOrderByScheduledAtDesc(patientId)) {
			appointmentDtos.add(mapper.toAppointmentDto(appointment));
		}
		return appointmentDtos;
	}

	private List<PrescriptionDto> getPatientPrescriptions(Long patientId) {
		List<PrescriptionDto> prescriptionDtos = new ArrayList<>();
		for (Prescription prescription : prescriptionRepository.findByPatientIdOrderByIssuedAtDesc(patientId)) {
			prescriptionDtos.add(mapper.toPrescriptionDto(prescription));
		}
		return prescriptionDtos;
	}

	private List<MedicalTestDto> getPatientMedicalTests(Long patientId) {
		List<MedicalTestDto> medicalTestDtos = new ArrayList<>();
		for (MedicalTest medicalTest : medicalTestRepository.findByPatientIdOrderByPerformedAtDesc(patientId)) {
			medicalTestDtos.add(mapper.toMedicalTestDto(medicalTest));
		}
		return medicalTestDtos;
	}

	private List<MedicalReportDto> getPatientReports(Long patientId) {
		List<MedicalReportDto> reportDtos = new ArrayList<>();
		for (MedicalReport report : medicalReportRepository.findByPatientIdOrderByCreatedAtDesc(patientId)) {
			reportDtos.add(mapper.toMedicalReportDto(report));
		}
		return reportDtos;
	}

	private List<VaccineDto> getPatientVaccines(Long patientId) {
		List<VaccineDto> vaccineDtos = new ArrayList<>();
		for (Vaccine vaccine : vaccineRepository.findByPatientIdOrderByAdministeredAtDesc(patientId)) {
			vaccineDtos.add(mapper.toVaccineDto(vaccine));
		}
		return vaccineDtos;
	}

	private String formatPdfValue(Object value) {
		return value == null ? "Sin registrar" : value.toString();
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
}
