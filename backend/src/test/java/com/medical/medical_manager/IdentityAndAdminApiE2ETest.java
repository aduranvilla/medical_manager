package com.medical.medical_manager;

import com.medical.medical_manager.model.Role;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Map;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class IdentityAndAdminApiE2ETest extends E2ETestSupport {

	@Test
	void shouldReturnAuthenticatedUserAndUpdateOwnProfile() {
		Fixture fixture = createFixture(nextSuffix("identity"));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/users/me")
		.then()
				.statusCode(200)
				.body("username", is(fixture.patientUser().getUsername()))
				.body("role", is("PATIENT"));

		authenticated(fixture.patientUser().getUsername())
				.body(Map.of(
					"fullName", "Paciente actualizado " + fixture.suffix(),
					"email", "patient.updated." + fixture.suffix() + "@medical.local",
					"documentNumber", "PAT-UP-" + fixture.suffix(),
					"dateOfBirth", LocalDate.of(1992, 2, 20).toString(),
					"insuranceNumber", "SEG-UP-" + fixture.suffix(),
					"bloodType", "O+",
					"allergies", "Penicilina",
					"specialty", "",
					"licenseNumber", ""
				))
		.when()
				.put("/api/v1/profiles/me")
		.then()
				.statusCode(200)
				.body("fullName", is("Paciente actualizado " + fixture.suffix()))
				.body("insuranceNumber", is("SEG-UP-" + fixture.suffix()))
				.body("bloodType", is("O+"))
				.body("allergies", is("Penicilina"));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/profiles/me")
		.then()
				.statusCode(200)
				.body("documentNumber", is("PAT-UP-" + fixture.suffix()));
	}

	@Test
	void shouldUpdatePasswordAndRequireTheNewPasswordForLogin() {
		Fixture fixture = createFixture(nextSuffix("password"));
		String newPassword = "new-pass-" + fixture.suffix();

		authenticated(fixture.patientUser().getUsername())
				.body(Map.of("currentPassword", DEFAULT_PASSWORD, "newPassword", newPassword))
		.when()
				.put("/api/v1/profiles/me/passwords")
		.then()
				.statusCode(200);

		login(fixture.patientUser().getUsername(), newPassword);
	}

	@Test
	void shouldCreateListUpdateAndDeleteUsersAsAdmin() {
		Fixture fixture = createFixture(nextSuffix("admin"));
		String adminSession = login(fixture.adminUser().getUsername());
		String createdUsername = "created.patient." + fixture.suffix();

		Integer createdUserId = authenticated(fixture.adminUser().getUsername())
				.cookie("JSESSIONID", adminSession)
				.body(Map.of(
					"username", createdUsername,
					"password", DEFAULT_PASSWORD,
					"fullName", "Paciente creado " + fixture.suffix(),
					"email", "created.patient." + fixture.suffix() + "@medical.local",
					"documentNumber", "CRT-PAT-" + fixture.suffix(),
					"role", "PATIENT",
					"specialty", "",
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

		authenticated(fixture.adminUser().getUsername())
		.when()
				.get("/api/v1/users?size=100")
		.then()
				.statusCode(200)
				.body("content.username", hasItem(createdUsername));

		authenticated(fixture.adminUser().getUsername())
				.body(Map.of(
					"username", createdUsername,
					"fullName", "Paciente editado " + fixture.suffix(),
					"email", "edited.patient." + fixture.suffix() + "@medical.local",
					"documentNumber", "EDT-PAT-" + fixture.suffix(),
					"enabled", false
				))
		.when()
				.put("/api/v1/users/{userId}", createdUserId.longValue())
		.then()
				.statusCode(200)
				.body("fullName", is("Paciente editado " + fixture.suffix()))
				.body("enabled", is(false));

		authenticated(fixture.adminUser().getUsername())
		.when()
				.delete("/api/v1/users/{userId}", createdUserId.longValue())
		.then()
				.statusCode(200);
	}

	@Test
	void shouldExposeAdminMetricsForAdminUsers() {
		Fixture fixture = createFixture(nextSuffix("admin-metrics"));

		authenticated(fixture.adminUser().getUsername())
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
		Fixture fixture = createFixture(nextSuffix("directory"));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/professionals")
		.then()
				.statusCode(200)
				.body("content.fullName", hasItem(fixture.professionalUser().getFullName()))
				.body("content.specialty", hasItem(fixture.professional().getSpecialty()));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/patients")
		.then()
				.statusCode(200)
				.body("content.fullName", hasItem(fixture.patientUser().getFullName()))
				.body("content.documentNumber", hasItem(fixture.patientUser().getDocumentNumber()))
				.body("content.insuranceNumber", hasItem(fixture.patient().getInsuranceNumber()));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/patients/{patientId}", fixture.patient().getId())
		.then()
				.statusCode(200)
				.body("fullName", is(fixture.patientUser().getFullName()))
				.body("insuranceNumber", is(fixture.patient().getInsuranceNumber()));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/patients/me/pdfs")
		.then()
				.statusCode(200)
				.contentType("application/pdf");

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/patients/{patientId}/pdfs", fixture.patient().getId())
		.then()
				.statusCode(200)
				.contentType("application/pdf");
	}

	@Test
	void shouldRejectAdminOperationsForNonAdminUsers() {
		Fixture fixture = createFixture(nextSuffix("forbidden-admin"));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/users")
		.then()
				.statusCode(403);

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/admin/metrics")
		.then()
				.statusCode(403);

		authenticated(fixture.professionalUser().getUsername())
				.body(Map.of(
					"username", "blocked." + fixture.suffix(),
					"password", DEFAULT_PASSWORD,
					"fullName", "Bloqueado",
					"email", "blocked." + fixture.suffix() + "@medical.local",
					"documentNumber", "BLK-" + fixture.patient().getId(),
					"role", Role.PATIENT.name(),
					"enabled", true
				))
		.when()
				.post("/api/v1/users")
		.then()
				.statusCode(403);
	}
}
