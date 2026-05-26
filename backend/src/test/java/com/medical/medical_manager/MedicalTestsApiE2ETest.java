package com.medical.medical_manager;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class MedicalTestsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldCreateReadAndListMedicalTestsForProfessionalAndPatient() {
		Fixture fixture = createFixture(nextSuffix("medical-test"));
		String testName = "Analitica E2E " + fixture.suffix();

		Integer medicalTestId = authenticated(fixture.professionalUser().getUsername())
				.body(Map.of(
						"patientId", fixture.patient().getId(),
						"testName", testName,
						"result", "Valores dentro de rango",
						"performedAt", LocalDateTime.now().minusHours(2).toString(),
						"notes", "Sin incidencias"
				))
		.when()
				.post("/api/v1/medical-tests")
		.then()
				.statusCode(201)
				.body("id", notNullValue())
				.body("testName", is(testName))
				.extract()
				.path("id");

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-tests/{medicalTestId}", medicalTestId.longValue())
		.then()
				.statusCode(200)
				.body("testName", is(testName));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-tests?patientId={patientId}", fixture.patient().getId())
		.then()
				.statusCode(200)
				.body("content.testName", hasItem(testName));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/medical-tests?professionalId={professionalId}", fixture.professional().getId())
		.then()
				.statusCode(200)
				.body("content.testName", hasItem(testName));
	}

	@Test
	void shouldRequirePatientFilterForProfessionalMedicalTestLists() {
		Fixture fixture = createFixture(nextSuffix("medical-test-filter"));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-tests")
		.then()
				.statusCode(400);
	}
}
