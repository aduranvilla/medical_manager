package com.medical.medical_manager;

import com.medical.medical_manager.model.AppointmentStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasItem;

class AlertsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldExposeAlertsForClinicalEvents() {
		Fixture fixture = createFixture(nextSuffix("alerts"));
		String medication = "Amoxicilina alerta " + fixture.suffix();
		String testName = "Radiografia alerta " + fixture.suffix();
		String vaccineName = "Tetano alerta " + fixture.suffix();
		createAppointment(fixture, LocalDate.now().atTime(10, 0), "Revision alerta " + fixture.suffix(), AppointmentStatus.SCHEDULED);
		createPrescription(fixture, medication);
		createMedicalReport(fixture, "Diagnostico alerta " + fixture.suffix());
		createMedicalTest(fixture, testName);
		createVaccine(fixture, vaccineName);

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/alerts")
		.then()
				.statusCode(200)
				.body("content.description", hasItem(medication))
				.body("content.description", hasItem(testName))
				.body("content.description", hasItem(vaccineName));
	}
}
