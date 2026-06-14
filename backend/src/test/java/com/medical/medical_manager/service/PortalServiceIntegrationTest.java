package com.medical.medical_manager.service;

import com.medical.medical_manager.service.portal.PortalService;
import com.medical.medical_manager.dto.admin.AdminUserDto;
import com.medical.medical_manager.dto.admin.CreateAdminUserRequest;
import com.medical.medical_manager.dto.appointment.AppointmentDto;
import com.medical.medical_manager.dto.appointment.CreateAppointmentRequest;
import com.medical.medical_manager.dto.clinical.CreateMedicalReportRequest;
import com.medical.medical_manager.dto.clinical.CreateMedicalTestRequest;
import com.medical.medical_manager.dto.clinical.CreatePrescriptionRequest;
import com.medical.medical_manager.dto.clinical.CreateVaccineRequest;
import com.medical.medical_manager.dto.clinical.MedicalReportDto;
import com.medical.medical_manager.dto.clinical.MedicalTestDto;
import com.medical.medical_manager.dto.clinical.PrescriptionDto;
import com.medical.medical_manager.dto.clinical.VaccineDto;
import com.medical.medical_manager.dto.message.CreateMessageRequest;
import com.medical.medical_manager.dto.message.MessageConversationDto;
import com.medical.medical_manager.dto.message.MessageDto;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.PatientRepository;
import com.medical.medical_manager.repository.ProfessionalRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@TestPropertySource(properties = {
	"spring.datasource.url=${TEST_POSTGRES_URL:jdbc:postgresql://localhost:5434/medical_manager_test}",
	"spring.datasource.username=${TEST_POSTGRES_USERNAME:test}",
	"spring.datasource.password=${TEST_POSTGRES_PASSWORD:test}",
	"spring.datasource.driverClassName=org.postgresql.Driver",
	"spring.jpa.hibernate.ddl-auto=create-drop"
})
class PortalServiceIntegrationTest {
	@Autowired
	private PortalService portalService;
	@Autowired
	private UserAccountRepository userAccountRepository;
	@Autowired
	private PatientRepository patientRepository;
	@Autowired
	private ProfessionalRepository professionalRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void appointmentsIntegrationTest() {
		InitialTestData initialTestData = createInitialTestData("appointment");
		LocalDate appointmentDate = LocalDate.now().plusDays(20);
		LocalDateTime scheduledAt = appointmentDate.atTime(LocalTime.of(9, 0));
		String reason = "Revision servicio " + initialTestData.suffix();

		List<String> slots = portalService.getAvailableAppointmentSlots(
			initialTestData.patientUser().getUsername(),
			initialTestData.professional().getId(),
			appointmentDate
		);
		assertThat(slots).contains("09:00");

		AppointmentDto appointment = portalService.requestAppointment(
			initialTestData.patientUser().getUsername(),
			new CreateAppointmentRequest(initialTestData.professional().getId(), scheduledAt, reason, "Notas de test")
		);

		assertThat(appointment.reason()).isEqualTo(reason);
		assertThat(appointment.status()).isEqualTo("SCHEDULED");
		List<AppointmentDto> appointments = portalService.getAppointments(initialTestData.professionalUser().getUsername(), initialTestData.patient().getId());
		List<String> appointmentReasons = new ArrayList<>();
		for (AppointmentDto savedAppointment : appointments) {
			appointmentReasons.add(savedAppointment.reason());
		}
		assertThat(appointmentReasons).contains(reason);

		AppointmentDto canceled = portalService.cancelAppointment(initialTestData.patientUser().getUsername(), appointment.id());
		assertThat(canceled.status()).isEqualTo("CANCELED");
	}

	@Test
	void clinicalRecordsIntegrationTest() {
		InitialTestData initialTestData = createInitialTestData("clinical record");
		String medication = "Ibuprofeno " + initialTestData.suffix();
		String diagnosis = "Diagnostico " + initialTestData.suffix();
		String testName = "Analitica " + initialTestData.suffix();
		String vaccineName = "Vacuna " + initialTestData.suffix();

		PrescriptionDto prescription = portalService.createPrescription(
			initialTestData.professionalUser().getUsername(),
			new CreatePrescriptionRequest(initialTestData.patient().getId(), medication, "600 mg", "Cada 8 horas", LocalDate.now().plusDays(5), false)
		);
		MedicalReportDto report = portalService.createMedicalReport(
			initialTestData.professionalUser().getUsername(),
			new CreateMedicalReportRequest(initialTestData.patient().getId(), "Resumen", diagnosis, "Tratamiento")
		);
		MedicalTestDto medicalTest = portalService.createMedicalTest(
			initialTestData.professionalUser().getUsername(),
			new CreateMedicalTestRequest(initialTestData.patient().getId(), testName, "Normal", LocalDateTime.now().minusHours(1), "Sin notas")
		);
		VaccineDto vaccine = portalService.createVaccine(
			initialTestData.professionalUser().getUsername(),
			new CreateVaccineRequest(initialTestData.patient().getId(), vaccineName, "Primera dosis", LocalDate.now(), LocalDate.now().plusMonths(6), "Sin incidencias")
		);

		assertThat(prescription.medication()).isEqualTo(medication);
		assertThat(report.diagnosis()).isEqualTo(diagnosis);
		assertThat(medicalTest.testName()).isEqualTo(testName);
		assertThat(vaccine.name()).isEqualTo(vaccineName);
		assertThat(vaccine.nextDoseAt()).isEqualTo(LocalDate.now().plusMonths(6));
		List<PrescriptionDto> prescriptions = portalService.getPrescriptions(initialTestData.patientUser().getUsername(), null);
		List<String> prescriptionMedications = new ArrayList<>();
		for (PrescriptionDto savedPrescription : prescriptions) {
			prescriptionMedications.add(savedPrescription.medication());
		}
		assertThat(prescriptionMedications).contains(medication);

		List<MedicalTestDto> medicalTests = portalService.getMedicalTests(initialTestData.patientUser().getUsername(), null, initialTestData.professional().getId());
		List<String> medicalTestNames = new ArrayList<>();
		for (MedicalTestDto savedMedicalTest : medicalTests) {
			medicalTestNames.add(savedMedicalTest.testName());
		}
		assertThat(medicalTestNames).contains(testName);

		List<VaccineDto> vaccines = portalService.getVaccines(initialTestData.patientUser().getUsername(), null);
		List<String> vaccineNames = new ArrayList<>();
		for (VaccineDto savedVaccine : vaccines) {
			vaccineNames.add(savedVaccine.name());
		}
		assertThat(vaccineNames).contains(vaccineName);
	}

	@Test
	void messagesIntegrationTest() {
		InitialTestData initialTestData = createInitialTestData("message");
		String patientMessage = "Mensaje " + initialTestData.suffix();
		String professionalMessage = "Respuesta " + initialTestData.suffix();

		MessageDto created = portalService.createMessage(
			initialTestData.patientUser().getUsername(),
			new CreateMessageRequest(null, initialTestData.professional().getId(), patientMessage)
		);
		assertThat(created.content()).isEqualTo(patientMessage);
		assertThat(created.sentByCurrentUser()).isTrue();

		portalService.createMessage(
			initialTestData.professionalUser().getUsername(),
			new CreateMessageRequest(initialTestData.patient().getId(), null, professionalMessage)
		);

		List<MessageConversationDto> conversations = portalService.getMessageConversations(initialTestData.patientUser().getUsername());
		List<String> lastMessages = new ArrayList<>();
		for (MessageConversationDto conversation : conversations) {
			lastMessages.add(conversation.lastMessage());
		}
		assertThat(lastMessages).contains(professionalMessage);

		List<MessageDto> messages = portalService.getMessages(initialTestData.patientUser().getUsername(), null, initialTestData.professional().getId());
		List<String> messageContents = new ArrayList<>();
		for (MessageDto message : messages) {
			messageContents.add(message.content());
		}
		assertThat(messageContents).contains(patientMessage, professionalMessage);
	}

	@Test
	void adminUserIntegrationTest() {
		InitialTestData initialTestData = createInitialTestData("admin");
		String username = "created." + initialTestData.id();
		String createdInsuranceNumber = "SEGC" + initialTestData.id();
		LocalDate createdDateOfBirth = LocalDate.of(1994, 4, 14);

		portalService.createAdminUser(
			initialTestData.adminUser().getUsername(),
			new CreateAdminUserRequest(
				username,
				"test123",
				"Paciente creado " + initialTestData.suffix(),
				username + "@medical.es",
				documentNumber("N", initialTestData.id()),
				"600123123",
				Role.PATIENT,
				createdDateOfBirth,
				createdInsuranceNumber,
				null,
				null,
				true
			)
		);

		List<AdminUserDto> users = portalService.getAdminUsers(initialTestData.adminUser().getUsername());
		List<String> usernames = new ArrayList<>();
		for (AdminUserDto user : users) {
			usernames.add(user.username());
		}
		assertThat(usernames).contains(username);
		assertThat(patientRepository.findByUserAccountUsername(username))
			.isPresent()
			.get()
			.satisfies(patient -> {
				assertThat(patient.getDateOfBirth()).isEqualTo(createdDateOfBirth);
				assertThat(patient.getInsuranceNumber()).isEqualTo(createdInsuranceNumber);
			});
	}

	private InitialTestData createInitialTestData(String prefix) {
		String id = String.valueOf(System.currentTimeMillis() % 1000000000);
		String suffix = prefix + "-" + id;
		UserAccount adminUser = createUser("admin." + id, "Admin " + suffix, "admin." + suffix + "@medical.es", documentNumber("A", id), Role.ADMIN);
		UserAccount professionalUser = createUser("doctor." + id, "Doctor " + suffix, "doctor." + suffix + "@medical.es", documentNumber("D", id), Role.PROFESSIONAL);
		Professional professional = new Professional();
		professional.setUserAccount(professionalUser);
		professional.setSpeciality("Medicina interna");
		professional.setLicenseNumber("COL-" + id);
		professional = professionalRepository.save(professional);
		UserAccount patientUser = createUser("patient." + id, "Paciente " + suffix, "patient." + suffix + "@medical.es", documentNumber("P", id), Role.PATIENT);
		Patient patient = new Patient();
		patient.setUserAccount(patientUser);
		patient.setDateOfBirth(LocalDate.of(1990, 1, 1));
		patient.setInsuranceNumber("SEG" + id);
		patient.setBloodType("A+");
		patient = patientRepository.save(patient);
		return new InitialTestData(id, suffix, adminUser, professionalUser, professional, patientUser, patient);
	}

	private UserAccount createUser(String username, String fullName, String email, String documentNumber, Role role) {
		UserAccount user = new UserAccount();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode("password"));
		user.setFullName(fullName);
		user.setEmail(email);
		user.setDocumentNumber(documentNumber);
		user.setRole(role);
		user.setEnabled(true);
		return userAccountRepository.save(user);
	}

	private String documentNumber(String prefix, String id) {
		return prefix + id.substring(0, 8);
	}

	private record InitialTestData(
		String id,
		String suffix,
		UserAccount adminUser,
		UserAccount professionalUser,
		Professional professional,
		UserAccount patientUser,
		Patient patient
	) {
	}
}
