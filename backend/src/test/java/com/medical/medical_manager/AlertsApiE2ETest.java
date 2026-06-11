package com.medical.medical_manager;

import com.medical.medical_manager.model.AppointmentStatus;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.hamcrest.Matchers.hasItem;

class AlertsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldSetAlertsForClinicalEvents() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("alerts"));
		String medication = "Amoxicilina " + initialTestData.suffix();
		String testName = "Radiografia " + initialTestData.suffix();
		String vaccineName = "Tetano " + initialTestData.suffix();
		createAppointment(initialTestData, LocalDate.now().atTime(10, 0), "Revision " + initialTestData.suffix(), AppointmentStatus.SCHEDULED);
		createPrescription(initialTestData, medication);
		createMedicalReport(initialTestData, "Diagnostico " + initialTestData.suffix());
		createMedicalTest(initialTestData, testName);
		createVaccine(initialTestData, vaccineName);

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/alerts")
		.then()
				.statusCode(200)
				.body("content.description", hasItem(medication))
				.body("content.description", hasItem(testName))
				.body("content.description", hasItem(vaccineName));
	}
}
