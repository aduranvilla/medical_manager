package com.medical.medical_manager.service;

import com.medical.medical_manager.dto.clinical.MedicalReportDto;
import com.medical.medical_manager.dto.clinical.PrescriptionDto;
import com.medical.medical_manager.dto.message.MessageDto;
import com.medical.medical_manager.dto.patient.PatientDetailsDto;
import com.medical.medical_manager.model.ClinicalDocument;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.Message;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.service.portal.PortalMapper;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

class PortalMapperUnitTest {

	private final PortalMapper mapper = new PortalMapper();

	@Test
	void shouldSetExpiredPrescriptionAsInactive() {
		Prescription prescription = prescription(LocalDate.now().minusDays(1));
		prescription.setActive(true);

		PrescriptionDto dto = mapper.mapPrescriptionDto(prescription);

		assertThat(dto.active()).isFalse();
		assertThat(dto.chronic()).isFalse();
		assertThat(dto.status()).isEqualTo("CADUCADA");
	}

	@Test
	void shouldSetChronicPrescriptionAsActive() {
		Prescription prescription = prescription(null);
		prescription.setActive(true);

		PrescriptionDto dto = mapper.mapPrescriptionDto(prescription);

		assertThat(dto.active()).isTrue();
		assertThat(dto.chronic()).isTrue();
		assertThat(dto.status()).isEqualTo("CRONICA");
	}

	@Test
	void shouldSetFuturePrescriptionAsActive() {
		Prescription prescription = prescription(LocalDate.now().plusDays(5));
		prescription.setActive(true);

		PrescriptionDto dto = mapper.mapPrescriptionDto(prescription);

		assertThat(dto.active()).isTrue();
		assertThat(dto.chronic()).isFalse();
		assertThat(dto.status()).isEqualTo("VIGENTE");
	}

	@Test
	void shouldMapMedicalReportDocument() {
		Patient patient = ServiceTestData.patient(10L, ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT));
		Professional professional = ServiceTestData.professional(20L, ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL));
		MedicalReport report = new MedicalReport();
		report.setId(30L);
		report.setPatient(patient);
		report.setProfessional(professional);
		report.setSummary("Resumen");
		report.setDiagnosis("Diagnostico");
		report.setTreatmentPlan("Tratamiento");
		report.setCreatedAt(LocalDateTime.now());
		report.setDocument(clinicalDocument(1L, "informe.pdf", LocalDateTime.now()));

		MedicalReportDto dto = mapper.mapMedicalReportDto(report);

		assertThat(dto.document()).isNotNull();
		assertThat(dto.document().filename()).isEqualTo("informe.pdf");
	}

	@Test
	void shouldMapMessageAndDetectWhenSentByCurrentUser() {
		UserAccount patientUser = ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT);
		UserAccount professionalUser = ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Patient patient = ServiceTestData.patient(10L, patientUser);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		Message message = new Message();
		message.setId(30L);
		message.setPatient(patient);
		message.setProfessional(professional);
		message.setSenderUser(patientUser);
		message.setRecipientUser(professionalUser);
		message.setContent("Mensaje del paciente");
		message.setSentAt(LocalDateTime.now());

		MessageDto dto = mapper.mapMessageDto(message, patientUser);

		assertThat(dto.content()).isEqualTo("Mensaje del paciente");
		assertThat(dto.senderUsername()).isEqualTo("patient");
		assertThat(dto.recipientUsername()).isEqualTo("doctor");
		assertThat(dto.sentByCurrentUser()).isTrue();
	}

	@Test
	void shouldMapPatientDetails() {
		UserAccount patientUser = ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestData.patient(10L, patientUser);
		patient.setAllergies("Penicilina");

		PatientDetailsDto dto = mapper.mapPatientDetailsDto(patient);

		assertThat(dto.id()).isEqualTo(10L);
		assertThat(dto.username()).isEqualTo("patient");
		assertThat(dto.fullName()).isEqualTo("Paciente");
		assertThat(dto.email()).isEqualTo("patient@medical.es");
		assertThat(dto.insuranceNumber()).isEqualTo("SEG-10");
		assertThat(dto.bloodType()).isEqualTo("A+");
		assertThat(dto.allergies()).isEqualTo("Penicilina");
		assertThat(dto.enabled()).isTrue();
	}

	private Prescription prescription(LocalDate expiresAt) {
		Patient patient = ServiceTestData.patient(10L, ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT));
		Professional professional = ServiceTestData.professional(20L, ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL));
		Prescription prescription = new Prescription();
		prescription.setId(99L);
		prescription.setPatient(patient);
		prescription.setProfessional(professional);
		prescription.setMedication("Ibuprofeno");
		prescription.setDosage("600 mg");
		prescription.setInstructions("Cada 8 horas");
		prescription.setIssuedAt(LocalDate.now().minusDays(10));
		prescription.setExpiresAt(expiresAt);
		return prescription;
	}

	private ClinicalDocument clinicalDocument(Long id, String filename, LocalDateTime uploadedAt) {
		ClinicalDocument document = new ClinicalDocument();
		document.setId(id);
		document.setOriginalFilename(filename);
		document.setContentType("application/pdf");
		document.setSizeBytes(100L);
		document.setUploadedAt(uploadedAt);
		return document;
	}
}
