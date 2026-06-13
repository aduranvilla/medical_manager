package com.medical.medical_manager;

import com.medical.medical_manager.model.Role;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Map;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class IdentityAndAdminApiE2ETest extends E2ETestSupport {

	@Test
	void shouldReturnAuthenticatedUserAndUpdateProfile() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("identity"));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/users/me")
		.then()
				.statusCode(200)
				.body("username", is(initialTestData.patientUser().getUsername()))
				.body("role", is("PATIENT"));

		authenticated(initialTestData.patientUser().getUsername())
				.body(Map.of(
					"fullName", "Paciente actualizado " + initialTestData.suffix(),
					"email", "patient.updated." + initialTestData.suffix() + "@medical.es",
					"documentNumber", "PAT-" + initialTestData.suffix(),
					"dateOfBirth", LocalDate.of(1992, 2, 20).toString(),
					"insuranceNumber", "SEG-" + initialTestData.suffix(),
					"bloodType", "A+",
					"allergies", "Penicilina",
					"speciality", "",
					"licenseNumber", ""
				))
		.when()
				.put("/api/v1/profiles/me")
		.then()
				.statusCode(200)
				.body("fullName", is("Paciente actualizado " + initialTestData.suffix()))
				.body("insuranceNumber", is("SEG-" + initialTestData.suffix()))
				.body("bloodType", is("A+"))
				.body("allergies", is("Penicilina"));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/profiles/me")
		.then()
				.statusCode(200)
				.body("documentNumber", is("PAT-" + initialTestData.suffix()));
	}

	@Test
	void shouldUpdatePasswordAndRequireNewPassword() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("password"));
		String newPassword = "new-password-" + initialTestData.suffix();

		authenticated(initialTestData.patientUser().getUsername())
				.body(Map.of("currentPassword", DEFAULT_PASSWORD, "newPassword", newPassword))
		.when()
				.put("/api/v1/profiles/me/passwords")
		.then()
				.statusCode(200);

		login(initialTestData.patientUser().getUsername(), newPassword);
	}

	@Test
	void shouldManageProfileImagesForAllUserRoles() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("profile-image"));

		for (String username : new String[] {
			initialTestData.patientUser().getUsername(),
			initialTestData.professionalUser().getUsername(),
			initialTestData.adminUser().getUsername()
		}) {
			authenticated(username)
			.when()
					.get("/api/v1/profiles/me")
			.then()
					.statusCode(200)
					.body("hasProfileImage", is(false));

			authenticatedFileUpload(username)
					.multiPart("file", "avatar.png", samplePngFile(), "image/png")
			.when()
					.post("/api/v1/profiles/me/image")
			.then()
					.statusCode(201)
					.body("filename", is("foto-perfil.png"))
					.body("contentType", is("image/png"));

			authenticated(username)
			.when()
					.get("/api/v1/profiles/me")
			.then()
					.statusCode(200)
					.body("hasProfileImage", is(true));

			byte[] downloadedImage = authenticatedFileDownload(username)
			.when()
					.get("/api/v1/profiles/me/image")
			.then()
					.statusCode(200)
					.contentType("image/png")
					.extract()
					.asByteArray();
			assertArrayEquals(samplePngFile(), downloadedImage);

			authenticated(username)
			.when()
					.delete("/api/v1/profiles/me/image")
			.then()
					.statusCode(200);

			authenticated(username)
			.when()
					.get("/api/v1/profiles/me")
			.then()
					.statusCode(200)
					.body("hasProfileImage", is(false));
		}
	}

	@Test
	void shouldManageUsersAsAdmin() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("admin"));
		String adminSession = login(initialTestData.adminUser().getUsername());
		String createdUsername = "created.patient." + initialTestData.suffix();

		Integer createdUserId = authenticated(initialTestData.adminUser().getUsername())
				.cookie("JSESSIONID", adminSession)
				.body(Map.of(
					"username", createdUsername,
					"password", DEFAULT_PASSWORD,
					"fullName", "Paciente creado " + initialTestData.suffix(),
					"email", "created.patient." + initialTestData.suffix() + "@medical.es",
					"documentNumber", "CRT-" + initialTestData.suffix(),
					"role", "PATIENT",
					"speciality", "",
					"licenseNumber", "",
					"enabled", true
				))
		.when()
				.post("/api/v1/users")
		.then()
				.statusCode(200)
				.body("id", notNullValue())
				.body("username", is(createdUsername))
				.body("role", is("PATIENT"))
				.extract()
				.path("id");

		authenticated(initialTestData.adminUser().getUsername())
		.when()
				.get("/api/v1/users?size=100")
		.then()
				.statusCode(200)
				.body("content.username", hasItem(createdUsername));

		authenticated(initialTestData.adminUser().getUsername())
				.body(Map.of(
					"username", createdUsername,
					"fullName", "Paciente editado " + initialTestData.suffix(),
					"email", "edited.patient." + initialTestData.suffix() + "@medical.es",
					"documentNumber", "EDT-" + initialTestData.suffix(),
					"enabled", false
				))
		.when()
				.put("/api/v1/users/{userId}", createdUserId.longValue())
		.then()
				.statusCode(200)
				.body("fullName", is("Paciente editado " + initialTestData.suffix()))
				.body("enabled", is(false));

		authenticated(initialTestData.adminUser().getUsername())
		.when()
				.delete("/api/v1/users/{userId}", createdUserId.longValue())
		.then()
				.statusCode(200);
	}

	@Test
	void shouldExposeMetricsForAdminUsers() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("admin-metrics"));

		authenticated(initialTestData.adminUser().getUsername())
		.when()
				.get("/api/v1/admin/metrics")
		.then()
				.statusCode(200)
				.body("totalUsers", notNullValue())
				.body("activeUsers", notNullValue())
				.body("usersByRole.label", hasItem("Pacientes"))
				.body("appointmentsByStatus.label", hasItem("Programadas"))
				.body("clinicalActivity.label", hasItem("Recetas"))
				.body("recentActivity.label", hasItem("Mensajes"));
	}

	@Test
	void shouldExposeProfessionalsPatientsAndPatientPdfs() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("directory"));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/professionals")
		.then()
				.statusCode(200)
				.body("content.fullName", hasItem(initialTestData.professionalUser().getFullName()))
				.body("content.speciality", hasItem(initialTestData.professional().getSpeciality()));

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/patients")
		.then()
				.statusCode(200)
				.body("content.fullName", hasItem(initialTestData.patientUser().getFullName()))
				.body("content.documentNumber", hasItem(initialTestData.patientUser().getDocumentNumber()))
				.body("content.insuranceNumber", hasItem(initialTestData.patient().getInsuranceNumber()));

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/patients/{patientId}", initialTestData.patient().getId())
		.then()
				.statusCode(200)
				.body("fullName", is(initialTestData.patientUser().getFullName()))
				.body("insuranceNumber", is(initialTestData.patient().getInsuranceNumber()));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/patients/me/document")
		.then()
				.statusCode(200)
				.contentType("application/pdf");

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/patients/{patientId}/document", initialTestData.patient().getId())
		.then()
				.statusCode(200)
				.contentType("application/pdf");
	}

	@Test
	void shouldRejectAdminOperationsForNonAdminUsers() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("forbidden-admin"));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/users")
		.then()
				.statusCode(403);

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/admin/metrics")
		.then()
				.statusCode(403);

		authenticated(initialTestData.professionalUser().getUsername())
				.body(Map.of(
					"username", "blocked." + initialTestData.suffix(),
					"password", DEFAULT_PASSWORD,
					"fullName", "Bloqueado",
					"email", "blocked." + initialTestData.suffix() + "@medical.es",
					"documentNumber", "BLK-" + initialTestData.patient().getId(),
					"role", Role.PATIENT.name(),
					"enabled", true
				))
		.when()
				.post("/api/v1/users")
		.then()
				.statusCode(403);
	}
}
