package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.service.document.PdfTextDocument;
import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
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
import java.util.List;
import java.util.function.Function;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class PatientPdfPortalService {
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
		pdf.addLine("Grupo sanguíneo: " + formatPdfValue(details.bloodType()));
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

		for (AppointmentDto appointment : appointments) {
			pdf.addLine(formatPdfValue(appointment.scheduledAt()) + " | " + appointment.status() + " | " + appointment.reason());
			pdf.addLine("Profesional: " + appointment.professionalName());
			if (hasText(appointment.notes())) {
				pdf.addWrappedLine("Notas: " + appointment.notes());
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

		for (PrescriptionDto prescription : prescriptions) {
			pdf.addLine(formatPdfValue(prescription.issuedAt()) + " | " + prescription.medication() + " | " + (prescription.active() ? "Activa" : "Inactiva"));
			pdf.addWrappedLine("Dosis: " + prescription.dosage());
			pdf.addLine("Profesional: " + prescription.professionalName());
			if (prescription.expiresAt() != null) {
				pdf.addLine("Caduca: " + formatPdfValue(prescription.expiresAt()));
			}
			pdf.addWrappedLine("Instrucciones: " + prescription.instructions());
			pdf.addBlankLine();
		}
	}

	private void addMedicalTests(PdfTextDocument pdf, List<MedicalTestDto> medicalTests) {
		pdf.addSection("Pruebas médicas");
		if (medicalTests.isEmpty()) {
			pdf.addLine("No hay pruebas médicas registradas.");
			return;
		}

		for (MedicalTestDto medicalTest : medicalTests) {
			pdf.addLine(formatPdfValue(medicalTest.performedAt()) + " | " + medicalTest.testName());
			pdf.addWrappedLine("Resultado: " + medicalTest.result());
			if (hasText(medicalTest.notes())) {
				pdf.addWrappedLine("Notas: " + medicalTest.notes());
			}
			pdf.addBlankLine();
		}
	}

	private void addReports(PdfTextDocument pdf, List<MedicalReportDto> reports) {
		pdf.addSection("Informes médicos");
		if (reports.isEmpty()) {
			pdf.addLine("No hay informes médicos registrados.");
			return;
		}

		for (MedicalReportDto report : reports) {
			pdf.addLine(formatPdfValue(report.createdAt()) + " | " + report.diagnosis());
			pdf.addWrappedLine("Resumen: " + report.summary());
			if (hasText(report.treatmentPlan())) {
				pdf.addWrappedLine("Plan: " + report.treatmentPlan());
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

		for (VaccineDto vaccine : vaccines) {
			pdf.addLine(formatPdfValue(vaccine.administeredAt()) + " | " + vaccine.name());
			if (hasText(vaccine.dose())) {
				pdf.addLine("Dosis: " + vaccine.dose());
			}
			if (hasText(vaccine.notes())) {
				pdf.addWrappedLine("Notas: " + vaccine.notes());
			}
			pdf.addBlankLine();
		}
	}

	private List<AppointmentDto> getProfessionalPatientAppointments(Long professionalId, Long patientId) {
		return mapRecords(appointmentRepository.findByProfessionalIdAndPatientIdOrderByScheduledAtDesc(professionalId, patientId), mapper::toAppointmentDto);
	}

	private List<PrescriptionDto> getProfessionalPatientPrescriptions(Long professionalId, Long patientId) {
		return mapRecords(prescriptionRepository.findByProfessionalIdAndPatientIdOrderByIssuedAtDesc(professionalId, patientId), mapper::toPrescriptionDto);
	}

	private List<MedicalTestDto> getProfessionalPatientMedicalTests(Long professionalId, Long patientId) {
		return mapRecords(medicalTestRepository.findByProfessionalIdAndPatientIdOrderByPerformedAtDesc(professionalId, patientId), mapper::toMedicalTestDto);
	}

	private List<MedicalReportDto> getProfessionalPatientReports(Long professionalId, Long patientId) {
		return mapRecords(medicalReportRepository.findByProfessionalIdAndPatientIdOrderByCreatedAtDesc(professionalId, patientId), mapper::toMedicalReportDto);
	}

	private List<VaccineDto> getProfessionalPatientVaccines(Long professionalId, Long patientId) {
		return mapRecords(vaccineRepository.findByProfessionalIdAndPatientIdOrderByAdministeredAtDesc(professionalId, patientId), mapper::toVaccineDto);
	}

	private List<AppointmentDto> getPatientAppointments(Long patientId) {
		return mapRecords(appointmentRepository.findByPatientIdOrderByScheduledAtDesc(patientId), mapper::toAppointmentDto);
	}

	private List<PrescriptionDto> getPatientPrescriptions(Long patientId) {
		return mapRecords(prescriptionRepository.findByPatientIdOrderByIssuedAtDesc(patientId), mapper::toPrescriptionDto);
	}

	private List<MedicalTestDto> getPatientMedicalTests(Long patientId) {
		return mapRecords(medicalTestRepository.findByPatientIdOrderByPerformedAtDesc(patientId), mapper::toMedicalTestDto);
	}

	private List<MedicalReportDto> getPatientReports(Long patientId) {
		return mapRecords(medicalReportRepository.findByPatientIdOrderByCreatedAtDesc(patientId), mapper::toMedicalReportDto);
	}

	private List<VaccineDto> getPatientVaccines(Long patientId) {
		return mapRecords(vaccineRepository.findByPatientIdOrderByAdministeredAtDesc(patientId), mapper::toVaccineDto);
	}

	private <E, D> List<D> mapRecords(List<E> records, Function<E, D> mapperFunction) {
		return records.stream()
				.map(mapperFunction)
				.toList();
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
