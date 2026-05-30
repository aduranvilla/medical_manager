package com.medical.medical_manager.service;

import com.medical.medical_manager.service.portal.PortalService;
import com.medical.medical_manager.dto.AppointmentDto;
import com.medical.medical_manager.dto.CreateAdminUserRequest;
import com.medical.medical_manager.dto.CreateAppointmentRequest;
import com.medical.medical_manager.dto.CreateMedicalReportRequest;
import com.medical.medical_manager.dto.CreateMedicalTestRequest;
import com.medical.medical_manager.dto.CreateMessageRequest;
import com.medical.medical_manager.dto.CreatePrescriptionRequest;
import com.medical.medical_manager.dto.CreateVaccineRequest;
import com.medical.medical_manager.dto.MedicalReportDto;
import com.medical.medical_manager.dto.MedicalTestDto;
import com.medical.medical_manager.dto.MessageDto;
import com.medical.medical_manager.dto.PrescriptionDto;
import com.medical.medical_manager.dto.VaccineDto;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.PatientRepository;
import com.medical.medical_manager.repository.ProfessionalRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@ExtendWith(PortalServiceIntegrationTest.PostgresAvailableCondition.class)
class PortalServiceIntegrationTest {
	private static final AtomicInteger SEQUENCE = new AtomicInteger();
	private static final String DEFAULT_POSTGRES_HOST = "localhost";
	private static final int DEFAULT_POSTGRES_PORT = 5433;

	@DynamicPropertySource
	static void configurePostgres(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", () -> property("TEST_POSTGRES_URL", "jdbc:postgresql://localhost:5433/medical_manager_test"));
		registry.add("spring.datasource.username", () -> property("TEST_POSTGRES_USERNAME", "test"));
		registry.add("spring.datasource.password", () -> property("TEST_POSTGRES_PASSWORD", "test"));
		registry.add("spring.datasource.driverClassName", () -> "org.postgresql.Driver");
		registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
	}

	private static String property(String name, String defaultValue) {
		String value = System.getenv(name);
		return value == null || value.isBlank() ? defaultValue : value;
	}

	static class PostgresAvailableCondition implements ExecutionCondition {
		private static final ConditionEvaluationResult ENABLED = ConditionEvaluationResult.enabled("PostgreSQL test database is available");

		@Override
		public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
			String jdbcUrl = property("TEST_POSTGRES_URL", "jdbc:postgresql://" + DEFAULT_POSTGRES_HOST + ":" + DEFAULT_POSTGRES_PORT + "/medical_manager_test");
			HostAndPort hostAndPort = HostAndPort.from(jdbcUrl);
			if (isReachable(hostAndPort.host(), hostAndPort.port())) {
				return ENABLED;
			}
			return ConditionEvaluationResult.disabled("PostgreSQL test database is not available at " + hostAndPort.host() + ":" + hostAndPort.port());
		}

		private boolean isReachable(String host, int port) {
			try (Socket socket = new Socket()) {
				socket.connect(new InetSocketAddress(host, port), 500);
				return true;
			} catch (Exception _exception) {
				return false;
			}
		}
	}

	private record HostAndPort(String host, int port) {
		static HostAndPort from(String jdbcUrl) {
			String value = jdbcUrl.replaceFirst("^jdbc:postgresql://", "");
			String authority = value.split("/", 2)[0];
			String[] parts = authority.split(":", 2);
			String host = parts.length > 0 && !parts[0].isBlank() ? parts[0] : DEFAULT_POSTGRES_HOST;
			int port = parts.length > 1 ? Integer.parseInt(parts[1]) : DEFAULT_POSTGRES_PORT;
			return new HostAndPort(host, port);
		}
	}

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
	void shouldManageAppointmentsUsingServicesAndRealDatabase() {
		Fixture fixture = createFixture("service-appointment");
		LocalDate appointmentDate = LocalDate.now().plusDays(20);
		LocalDateTime scheduledAt = appointmentDate.atTime(LocalTime.of(9, 0));
		String reason = "Revision servicio " + fixture.suffix();

		List<String> slots = portalService.getAvailableAppointmentSlots(
				fixture.patientUser().getUsername(),
				fixture.professional().getId(),
				appointmentDate
		);
		assertThat(slots).contains("09:00");

		AppointmentDto appointment = portalService.requestAppointment(
				fixture.patientUser().getUsername(),
				new CreateAppointmentRequest(fixture.professional().getId(), scheduledAt, reason, "Notas de integracion")
		);

		assertThat(appointment.reason()).isEqualTo(reason);
		assertThat(appointment.status()).isEqualTo("SCHEDULED");
		assertThat(portalService.getAppointments(fixture.professionalUser().getUsername(), fixture.patient().getId()))
				.extracting(AppointmentDto::reason)
				.contains(reason);

		AppointmentDto canceled = portalService.cancelAppointment(fixture.patientUser().getUsername(), appointment.id());
		assertThat(canceled.status()).isEqualTo("CANCELED");
	}

	@Test
	void shouldManageClinicalRecordsUsingServicesAndRealDatabase() {
		Fixture fixture = createFixture("service-clinical");
		String medication = "Ibuprofeno servicio " + fixture.suffix();
		String diagnosis = "Diagnostico servicio " + fixture.suffix();
		String testName = "Analitica servicio " + fixture.suffix();
		String vaccineName = "Vacuna servicio " + fixture.suffix();

		PrescriptionDto prescription = portalService.createPrescription(
				fixture.professionalUser().getUsername(),
				new CreatePrescriptionRequest(fixture.patient().getId(), medication, "600 mg", "Cada 8 horas", LocalDate.now().plusDays(5))
		);
		MedicalReportDto report = portalService.createMedicalReport(
				fixture.professionalUser().getUsername(),
				new CreateMedicalReportRequest(fixture.patient().getId(), "Resumen", diagnosis, "Tratamiento")
		);
		MedicalTestDto medicalTest = portalService.createMedicalTest(
				fixture.professionalUser().getUsername(),
				new CreateMedicalTestRequest(fixture.patient().getId(), testName, "Normal", LocalDateTime.now().minusHours(1), "Sin notas")
		);
		VaccineDto vaccine = portalService.createVaccine(
				fixture.professionalUser().getUsername(),
				new CreateVaccineRequest(fixture.patient().getId(), vaccineName, "Primera dosis", LocalDate.now(), "Sin incidencias")
		);

		assertThat(prescription.medication()).isEqualTo(medication);
		assertThat(report.diagnosis()).isEqualTo(diagnosis);
		assertThat(medicalTest.testName()).isEqualTo(testName);
		assertThat(vaccine.name()).isEqualTo(vaccineName);
		assertThat(portalService.getPrescriptions(fixture.patientUser().getUsername(), null))
				.extracting(PrescriptionDto::medication)
				.contains(medication);
		assertThat(portalService.getMedicalTests(fixture.patientUser().getUsername(), null, fixture.professional().getId()))
				.extracting(MedicalTestDto::testName)
				.contains(testName);
		assertThat(portalService.getVaccines(fixture.patientUser().getUsername(), null))
				.extracting(VaccineDto::name)
				.contains(vaccineName);
	}

	@Test
	void shouldManageMessagesUsingServicesAndRealDatabase() {
		Fixture fixture = createFixture("service-message");
		String patientMessage = "Mensaje de integracion " + fixture.suffix();
		String professionalMessage = "Respuesta de integracion " + fixture.suffix();

		MessageDto created = portalService.createMessage(
				fixture.patientUser().getUsername(),
				new CreateMessageRequest(null, fixture.professional().getId(), patientMessage)
		);
		assertThat(created.content()).isEqualTo(patientMessage);
		assertThat(created.sentByCurrentUser()).isTrue();

		portalService.createMessage(
				fixture.professionalUser().getUsername(),
				new CreateMessageRequest(fixture.patient().getId(), null, professionalMessage)
		);

		assertThat(portalService.getMessageThreads(fixture.patientUser().getUsername()))
				.extracting(thread -> thread.lastMessage())
				.contains(professionalMessage);
		assertThat(portalService.getMessages(fixture.patientUser().getUsername(), null, fixture.professional().getId()))
				.extracting(MessageDto::content)
				.contains(patientMessage, professionalMessage);
	}

	@Test
	void shouldManageAdminUsersUsingServicesAndRealDatabase() {
		Fixture fixture = createFixture("service-admin");
		String username = "created." + fixture.suffix();

		portalService.createAdminUser(
				fixture.adminUser().getUsername(),
				new CreateAdminUserRequest(
						username,
						"secret123",
						"Paciente creado " + fixture.suffix(),
						username + "@medical.local",
						"CRT-" + fixture.id(),
						Role.PATIENT,
						null,
						null,
						true
				)
		);

		assertThat(portalService.getAdminUsers(fixture.adminUser().getUsername()))
				.extracting(user -> user.username())
				.contains(username);
		assertThat(patientRepository.findByUserAccountUsername(username)).isPresent();
	}

	private Fixture createFixture(String prefix) {
		String id = String.valueOf(SEQUENCE.incrementAndGet());
		String suffix = prefix + "-" + id;
		UserAccount adminUser = createUser("admin." + suffix, "Admin " + suffix, "admin." + suffix + "@medical.local", "ADM-SVC-" + id, Role.ADMIN);
		UserAccount professionalUser = createUser("doctor." + suffix, "Doctor " + suffix, "doctor." + suffix + "@medical.local", "PRO-SVC-" + id, Role.PROFESSIONAL);
		Professional professional = new Professional();
		professional.setUserAccount(professionalUser);
		professional.setSpecialty("Medicina interna");
		professional.setLicenseNumber("COL-SVC-" + id);
		professional = professionalRepository.save(professional);
		UserAccount patientUser = createUser("patient." + suffix, "Paciente " + suffix, "patient." + suffix + "@medical.local", "PAT-SVC-" + id, Role.PATIENT);
		Patient patient = new Patient();
		patient.setUserAccount(patientUser);
		patient.setDateOfBirth(LocalDate.of(1990, 1, 1));
		patient.setInsuranceNumber("SEG-SVC-" + id);
		patient.setBloodType("A+");
		patient = patientRepository.save(patient);
		return new Fixture(id, suffix, adminUser, professionalUser, professional, patientUser, patient);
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

	private record Fixture(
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
