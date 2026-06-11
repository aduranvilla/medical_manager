package com.medical.medical_manager;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Map;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

class PrescriptionsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldManagePrescriptions() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("prescription"));
		String medication = "Medicacion E2E " + initialTestData.suffix();

		Integer prescriptionId = authenticated(initialTestData.professionalUser().getUsername())
				.body(Map.of(
					"patientId", initialTestData.patient().getId(),
					"medication", medication,
					"dosage", "600 mg",
					"instructions", "Cada 8 horas con la comida",
					"expiresAt", LocalDate.now().plusDays(7).toString(),
					"chronic", false
				))
		.when()
				.post("/api/v1/prescriptions")
		.then()
				.statusCode(201)
				.header("Location", notNullValue())
				.body("id", notNullValue())
				.body("medication", is(medication))
				.body("patientName", is(initialTestData.patientUser().getFullName()))
				.body("professionalName", is(initialTestData.professionalUser().getFullName()))
				.body("active", is(true))
				.body("chronic", is(false))
				.body("status", is("VIGENTE"))
				.extract()
				.path("id");

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/prescriptions/{prescriptionId}", prescriptionId.longValue())
		.then()
				.statusCode(200)
				.body("medication", is(medication));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/prescriptions")
		.then()
				.statusCode(200)
				.body("content.medication", hasItem(medication));
	}

	@Test
	void shouldCreateChronicPrescription() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("chronic-prescription"));
		String medication = "Tratamiento cronico " + initialTestData.suffix();

		authenticated(initialTestData.professionalUser().getUsername())
				.body(Map.of(
					"patientId", initialTestData.patient().getId(),
					"medication", medication,
					"dosage", "1 comprimido",
					"instructions", "Tratamiento continuado",
					"chronic", true
				))
		.when()
				.post("/api/v1/prescriptions")
		.then()
				.statusCode(201)
				.body("medication", is(medication))
				.body("expiresAt", nullValue())
				.body("active", is(true))
				.body("chronic", is(true))
				.body("status", is("CRONICA"));
	}

	@Test
	void shouldRejectPrescriptionCreationForPatients() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("prescription-forbidden"));

		authenticated(initialTestData.patientUser().getUsername())
				.body(Map.of(
					"patientId", initialTestData.patient().getId(),
					"medication", "No permitido",
					"dosage", "1",
					"instructions", "No debe crearse",
					"expiresAt", LocalDate.now().plusDays(7).toString(),
					"chronic", false
				))
		.when()
				.post("/api/v1/prescriptions")
		.then()
				.statusCode(403);
	}
}
