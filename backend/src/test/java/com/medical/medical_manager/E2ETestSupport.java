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
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static io.restassured.RestAssured.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class E2ETestSupport {
	private static int testNumber = 1;
	protected static final String DEFAULT_PASSWORD = "test-password";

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
		return prefix + "-" + testNumber++;
	}

	protected String testDocumentNumber(String prefix, String id) {
		return prefix + String.format("%08d", Integer.parseInt(id));
	}

	protected String testInsuranceNumber(String prefix, String id) {
		return prefix + String.format("%08d", Integer.parseInt(id));
	}

	protected String login(String username) {
		return login(username, DEFAULT_PASSWORD);
	}

	protected String login(String username, String password) {
		return loginSession(username, password).sessionId();
	}

	protected AuthenticatedSession loginSession(String username, String password) {
		Response loginPage = given()
		.when()
				.get("/login")
		.then()
				.statusCode(200)
				.extract()
				.response();
		String csrfToken = extractLoginCsrfToken(loginPage.asString());
		String xsrfCookie = loginPage.cookie("XSRF-TOKEN");

		Response loginResponse = given()
				.redirects().follow(false)
				.cookie("XSRF-TOKEN", xsrfCookie)
				.formParam("username", username)
				.formParam("password", password)
				.formParam("_csrf", csrfToken)
		.when()
				.post("/login")
		.then()
				.statusCode(302)
				.extract()
				.response();

		String nextXsrfCookie = loginResponse.cookie("XSRF-TOKEN");
		if (nextXsrfCookie == null) {
			nextXsrfCookie = xsrfCookie;
		}
		String sessionId = loginResponse.cookie("JSESSIONID");

		Response portalResponse = given()
				.cookie("JSESSIONID", sessionId)
				.cookie("XSRF-TOKEN", nextXsrfCookie)
		.when()
				.get("/portal")
		.then()
				.statusCode(200)
				.extract()
				.response();
		String authenticatedXsrfCookie = portalResponse.cookie("XSRF-TOKEN");
		if (authenticatedXsrfCookie == null) {
			authenticatedXsrfCookie = nextXsrfCookie;
		}

		return new AuthenticatedSession(sessionId, authenticatedXsrfCookie);
	}

	protected RequestSpecification authenticated(String username) {
		AuthenticatedSession session = loginSession(username, DEFAULT_PASSWORD);
		return given()
				.cookie("JSESSIONID", session.sessionId())
				.cookie("XSRF-TOKEN", session.csrfToken())
				.header("X-XSRF-TOKEN", session.csrfToken())
				.contentType("application/json")
				.accept("application/json");
	}

	protected RequestSpecification authenticatedFileUpload(String username) {
		AuthenticatedSession session = loginSession(username, DEFAULT_PASSWORD);
		return given()
				.cookie("JSESSIONID", session.sessionId())
				.cookie("XSRF-TOKEN", session.csrfToken())
				.header("X-XSRF-TOKEN", session.csrfToken())
				.accept("application/json");
	}

	protected RequestSpecification authenticatedFileDownload(String username) {
		return given()
				.cookie("JSESSIONID", login(username));
	}

	private String extractLoginCsrfToken(String loginPage) {
		Matcher matcher = Pattern
				.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"")
				.matcher(loginPage);
		if (!matcher.find()) {
			throw new IllegalStateException("No se encontro el token CSRF en la pagina de login");
		}
		return matcher.group(1);
	}

	protected InitialTestData createInitialTestData(String suffix) {
		String id = String.valueOf(testNumber++);
		UserAccount adminUser = createUser(
			"admin." + id,
			"Admin " + suffix,
			"admin." + suffix + "@medical.es",
			testDocumentNumber("A", id),
			Role.ADMIN
		);
		UserAccount professionalUser = createUser(
			"doctor." + id,
			"Doctor " + suffix,
			"doctor." + suffix + "@medical.es",
			testDocumentNumber("D", id),
			Role.PROFESSIONAL
		);
		Professional professional = createProfessional(professionalUser, "Medicina interna", "COL" + id);
		UserAccount patientUser = createUser(
			"patient." + id,
			"Paciente " + suffix,
			"patient." + suffix + "@medical.es",
			testDocumentNumber("P", id),
			Role.PATIENT
		);
		Patient patient = createPatient(patientUser, testInsuranceNumber("S", id));
		return new InitialTestData(suffix, adminUser, professionalUser, professional, patientUser, patient);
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

	protected Professional createProfessional(UserAccount user, String speciality, String licenseNumber) {
		Professional professional = new Professional();
		professional.setUserAccount(user);
		professional.setSpeciality(speciality);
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

	protected void createAppointment(InitialTestData initialTestData, LocalDateTime scheduledAt, String reason, AppointmentStatus status) {
		Appointment appointment = new Appointment();
		appointment.setPatient(initialTestData.patient());
		appointment.setProfessional(initialTestData.professional());
		appointment.setScheduledAt(scheduledAt);
		appointment.setReason(reason);
		appointment.setNotes("Notas " + initialTestData.suffix());
		appointment.setStatus(status);
		appointmentRepository.save(appointment);
	}

	protected void createPrescription(InitialTestData initialTestData, String medication) {
		Prescription prescription = new Prescription();
		prescription.setPatient(initialTestData.patient());
		prescription.setProfessional(initialTestData.professional());
		prescription.setMedication(medication);
		prescription.setDosage("1 comprimido cada 8 horas");
		prescription.setInstructions("Tomar con agua");
		prescription.setIssuedAt(LocalDate.now());
		prescription.setExpiresAt(LocalDate.now().plusDays(5));
		prescription.setActive(true);
		prescriptionRepository.save(prescription);
	}

	protected MedicalReport createMedicalReport(InitialTestData initialTestData, String diagnosis) {
		MedicalReport report = new MedicalReport();
		report.setPatient(initialTestData.patient());
		report.setProfessional(initialTestData.professional());
		report.setDiagnosis(diagnosis);
		report.setSummary("Resumen clinico " + initialTestData.suffix());
		report.setTreatmentPlan("Reposo");
		report.setCreatedAt(LocalDateTime.now());
		return medicalReportRepository.save(report);
	}

	protected MedicalTest createMedicalTest(InitialTestData initialTestData, String testName) {
		MedicalTest medicalTest = new MedicalTest();
		medicalTest.setPatient(initialTestData.patient());
		medicalTest.setProfessional(initialTestData.professional());
		medicalTest.setTestName(testName);
		medicalTest.setResult("Resultado normal");
		medicalTest.setPerformedAt(LocalDateTime.now().minusDays(1));
		medicalTest.setNotes("Sin observaciones");
		return medicalTestRepository.save(medicalTest);
	}

	protected void createVaccine(InitialTestData initialTestData, String name) {
		Vaccine vaccine = new Vaccine();
		vaccine.setPatient(initialTestData.patient());
		vaccine.setProfessional(initialTestData.professional());
		vaccine.setName(name);
		vaccine.setDose("Primera dosis");
		vaccine.setAdministeredAt(LocalDate.now());
		vaccine.setNotes("Administrada sin incidencias");
		vaccine.setCreatedAt(LocalDateTime.now());
		vaccineRepository.save(vaccine);
	}

	protected void createMessage(InitialTestData initialTestData, UserAccount sender, UserAccount recipient, String content) {
		Message message = new Message();
		message.setPatient(initialTestData.patient());
		message.setProfessional(initialTestData.professional());
		message.setSenderUser(sender);
		message.setRecipientUser(recipient);
		message.setContent(content);
		message.setSentAt(LocalDateTime.now());
		messageRepository.save(message);
	}

	protected LocalDateTime nextAppointmentTime() {
		int offset = testNumber++;
		return LocalDate.now().plusDays(20 + offset).atTime(9, 0);
	}

	protected Map<String, Object> appointmentRequestBody(Long professionalId, LocalDateTime scheduledAt, String reason) {
		return Map.of(
			"professionalId", professionalId,
			"scheduledAt", scheduledAt.toString(),
			"reason", reason,
			"notes", "Notas E2E"
		);
	}

	protected byte[] samplePdfFile() {
		String pdfContent = "%PDF Archivo PDF de prueba\n"
			+ "Contenido usado para comprobar la subida y descarga.\n";
		return pdfContent.getBytes();
	}

	protected byte[] samplePngFile() {
		return "imagen de perfil de prueba".getBytes(StandardCharsets.UTF_8);
	}

	protected record InitialTestData(
		String suffix,
		UserAccount adminUser,
		UserAccount professionalUser,
		Professional professional,
		UserAccount patientUser,
		Patient patient
	) {
	}

	protected record AuthenticatedSession(String sessionId, String csrfToken) {
	}
}
