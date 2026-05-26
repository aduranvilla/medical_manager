package com.medical.medical_manager;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class PrescriptionsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldCreateReadListAndUpdatePrescriptions() {
		Fixture fixture = createFixture(nextSuffix("prescription"));
		String medication = "Ibuprofeno E2E " + fixture.suffix();

		Integer prescriptionId = authenticated(fixture.professionalUser().getUsername())
				.body(Map.of(
						"patientId", fixture.patient().getId(),
						"medication", medication,
						"dosage", "600 mg",
						"instructions", "Cada 8 horas con comida",
						"expiresAt", LocalDate.now().plusDays(7).toString()
				))
		.when()
				.post("/api/v1/prescriptions")
		.then()
				.statusCode(201)
				.header("Location", notNullValue())
				.body("id", notNullValue())
				.body("medication", is(medication))
				.body("patientName", is(fixture.patientUser().getFullName()))
				.body("professionalName", is(fixture.professionalUser().getFullName()))
				.body("active", is(true))
				.extract()
				.path("id");

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/prescriptions/{prescriptionId}", prescriptionId.longValue())
		.then()
				.statusCode(200)
				.body("medication", is(medication));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/prescriptions")
		.then()
				.statusCode(200)
				.body("content.medication", hasItem(medication));

		authenticated(fixture.professionalUser().getUsername())
				.body(Map.of("active", false))
		.when()
				.put("/api/v1/prescriptions/{prescriptionId}/states", prescriptionId.longValue())
		.then()
				.statusCode(200)
				.body("active", is(false));
	}

	@Test
	void shouldRejectPrescriptionCreationForPatients() {
		Fixture fixture = createFixture(nextSuffix("prescription-forbidden"));

		authenticated(fixture.patientUser().getUsername())
				.body(Map.of(
						"patientId", fixture.patient().getId(),
						"medication", "No permitido",
						"dosage", "1",
						"instructions", "No debe crearse"
				))
		.when()
				.post("/api/v1/prescriptions")
		.then()
				.statusCode(403);
	}
}
