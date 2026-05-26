package com.medical.medical_manager;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class MedicalReportsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldCreateReadAndListMedicalReports() {
		Fixture fixture = createFixture(nextSuffix("report"));
		String diagnosis = "Diagnostico E2E " + fixture.suffix();

		Integer reportId = authenticated(fixture.professionalUser().getUsername())
				.body(Map.of(
						"patientId", fixture.patient().getId(),
						"summary", "Resumen del informe " + fixture.suffix(),
						"diagnosis", diagnosis,
						"treatmentPlan", "Tratamiento de prueba"
				))
		.when()
				.post("/api/v1/medical-reports")
		.then()
				.statusCode(201)
				.body("id", notNullValue())
				.body("diagnosis", is(diagnosis))
				.extract()
				.path("id");

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-reports/{reportId}", reportId.longValue())
		.then()
				.statusCode(200)
				.body("diagnosis", is(diagnosis));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-reports?patientId={patientId}", fixture.patient().getId())
		.then()
				.statusCode(200)
				.body("content.diagnosis", hasItem(diagnosis));
	}
}
