package com.medical.medical_manager;

import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Message;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Vaccine;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.MessageRepository;
import com.medical.medical_manager.repository.PatientRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.ProfessionalRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class E2ETestSupport {
	private static final AtomicInteger SEQUENCE = new AtomicInteger();
	protected static final String DEFAULT_PASSWORD = "test-pass";

	@LocalServerPort
	protected int port;

	@Autowired
	protected UserAccountRepository userAccountRepository;

	@Autowired
	protected PatientRepository patientRepository;

	@Autowired
	protected ProfessionalRepository professionalRepository;

	@Autowired
	protected AppointmentRepository appointmentRepository;

	@Autowired
	protected PrescriptionRepository prescriptionRepository;

	@Autowired
	protected MedicalReportRepository medicalReportRepository;

	@Autowired
	protected MedicalTestRepository medicalTestRepository;

	@Autowired
	protected VaccineRepository vaccineRepository;

	@Autowired
	protected MessageRepository messageRepository;

	@Autowired
	protected PasswordEncoder passwordEncoder;

	@BeforeEach
	void configureRestAssured() {
		RestAssured.baseURI = "http://localhost";
		RestAssured.port = port;
	}

	protected String baseUrl(String path) {
		return "http://localhost:" + port + path;
	}

	protected String nextSuffix(String prefix) {
		return prefix + "-" + SEQUENCE.incrementAndGet();
	}

	protected String login(String username) {
		return login(username, DEFAULT_PASSWORD);
	}

	protected String login(String username, String password) {
		return given()
				.redirects().follow(false)
				.formParam("username", username)
				.formParam("password", password)
		.when()
				.post("/login")
		.then()
				.statusCode(302)
				.extract()
				.cookie("JSESSIONID");
	}

	protected RequestSpecification authenticated(String username) {
		return given()
				.cookie("JSESSIONID", login(username))
				.contentType("application/json")
				.accept("application/json");
	}

	protected Fixture createFixture(String suffix) {
		String id = String.valueOf(SEQUENCE.incrementAndGet());
		UserAccount adminUser = createUser("admin." + suffix, "Admin " + suffix, "admin." + suffix + "@medical.local", "ADM-" + id, Role.ADMIN);
		UserAccount professionalUser = createUser("doctor." + suffix, "Doctor " + suffix, "doctor." + suffix + "@medical.local", "PRO-" + id, Role.PROFESSIONAL);
		Professional professional = createProfessional(professionalUser, "Medicina interna", "COL-" + suffix);
		UserAccount patientUser = createUser("patient." + suffix, "Paciente " + suffix, "patient." + suffix + "@medical.local", "PAT-" + id, Role.PATIENT);
		Patient patient = createPatient(patientUser, "SEG-" + suffix);
		return new Fixture(suffix, adminUser, professionalUser, professional, patientUser, patient);
	}

	protected UserAccount createUser(String username, String fullName, String email, String documentNumber, Role role) {
		UserAccount user = new UserAccount();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
		user.setFullName(fullName);
		user.setEmail(email);
		user.setDocumentNumber(documentNumber);
		user.setRole(role);
		user.setEnabled(true);
		return userAccountRepository.save(user);
	}

	protected Professional createProfessional(UserAccount user, String specialty, String licenseNumber) {
		Professional professional = new Professional();
		professional.setUserAccount(user);
		professional.setSpecialty(specialty);
		professional.setLicenseNumber(licenseNumber);
		return professionalRepository.save(professional);
	}

	protected Patient createPatient(UserAccount user, String insuranceNumber) {
		Patient patient = new Patient();
		patient.setUserAccount(user);
		patient.setDateOfBirth(LocalDate.of(1990, 1, 10));
		patient.setInsuranceNumber(insuranceNumber);
		patient.setBloodType("A+");
		patient.setAllergies("Sin alergias conocidas");
		return patientRepository.save(patient);
	}

	protected Appointment createAppointment(Fixture fixture, LocalDateTime scheduledAt, String reason, AppointmentStatus status) {
		Appointment appointment = new Appointment();
		appointment.setPatient(fixture.patient());
		appointment.setProfessional(fixture.professional());
		appointment.setScheduledAt(scheduledAt);
		appointment.setReason(reason);
		appointment.setNotes("Notas " + fixture.suffix());
		appointment.setStatus(status);
		return appointmentRepository.save(appointment);
	}

	protected Prescription createPrescription(Fixture fixture, String medication) {
		Prescription prescription = new Prescription();
		prescription.setPatient(fixture.patient());
		prescription.setProfessional(fixture.professional());
		prescription.setMedication(medication);
		prescription.setDosage("1 comprimido cada 8 horas");
		prescription.setInstructions("Tomar con agua");
		prescription.setIssuedAt(LocalDate.now());
		prescription.setExpiresAt(LocalDate.now().plusDays(5));
		prescription.setActive(true);
		return prescriptionRepository.save(prescription);
	}

	protected MedicalReport createMedicalReport(Fixture fixture, String diagnosis) {
		MedicalReport report = new MedicalReport();
		report.setPatient(fixture.patient());
		report.setProfessional(fixture.professional());
		report.setDiagnosis(diagnosis);
		report.setSummary("Resumen clinico " + fixture.suffix());
		report.setTreatmentPlan("Reposo y seguimiento");
		report.setCreatedAt(LocalDateTime.now());
		return medicalReportRepository.save(report);
	}

	protected MedicalTest createMedicalTest(Fixture fixture, String testName) {
		MedicalTest medicalTest = new MedicalTest();
		medicalTest.setPatient(fixture.patient());
		medicalTest.setProfessional(fixture.professional());
		medicalTest.setTestName(testName);
		medicalTest.setResult("Resultado normal");
		medicalTest.setPerformedAt(LocalDateTime.now().minusDays(1));
		medicalTest.setNotes("Sin observaciones");
		return medicalTestRepository.save(medicalTest);
	}

	protected Vaccine createVaccine(Fixture fixture, String name) {
		Vaccine vaccine = new Vaccine();
		vaccine.setPatient(fixture.patient());
		vaccine.setProfessional(fixture.professional());
		vaccine.setName(name);
		vaccine.setDose("Primera dosis");
		vaccine.setAdministeredAt(LocalDate.now());
		vaccine.setNotes("Administrada sin incidencias");
		vaccine.setCreatedAt(LocalDateTime.now());
		return vaccineRepository.save(vaccine);
	}

	protected Message createMessage(Fixture fixture, UserAccount sender, UserAccount recipient, String content) {
		Message message = new Message();
		message.setPatient(fixture.patient());
		message.setProfessional(fixture.professional());
		message.setSenderUser(sender);
		message.setRecipientUser(recipient);
		message.setContent(content);
		message.setSentAt(LocalDateTime.now());
		return messageRepository.save(message);
	}

	protected LocalDateTime nextAppointmentTime() {
		int offset = SEQUENCE.incrementAndGet();
		return LocalDate.now().plusDays(20 + offset).atTime(LocalTime.of(9, 0));
	}

	protected Map<String, Object> patientPayload(Long professionalId, LocalDateTime scheduledAt, String reason) {
		return Map.of(
				"professionalId", professionalId,
				"scheduledAt", scheduledAt.toString(),
				"reason", reason,
				"notes", "Notas E2E"
		);
	}

	protected record Fixture(
			String suffix,
			UserAccount adminUser,
			UserAccount professionalUser,
			Professional professional,
			UserAccount patientUser,
			Patient patient
	) {
	}
}
