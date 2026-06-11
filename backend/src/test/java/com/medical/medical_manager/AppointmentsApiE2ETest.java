package com.medical.medical_manager;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class AppointmentsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldCreateAppointment() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("appointment"));
		LocalDate date = LocalDate.now().plusDays(12);
		LocalDateTime scheduledAt = date.atTime(9, 0);
		String reason = "Revision E2E " + initialTestData.suffix();

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/appointment-slots?professionalId={professionalId}&date={date}", initialTestData.professional().getId(), date.toString())
		.then()
				.statusCode(200)
				.body("content", hasItem("09:00"));

		Integer appointmentId = authenticated(initialTestData.patientUser().getUsername())
				.body(appointmentRequestBody(initialTestData.professional().getId(), scheduledAt, reason))
		.when()
				.post("/api/v1/appointments")
		.then()
				.statusCode(201)
				.header("Location", notNullValue())
				.body("id", notNullValue())
				.body("reason", is(reason))
				.body("status", is("SCHEDULED"))
				.extract()
				.path("id");

		authenticated(initialTestData.patientUser().getUsername())
				.body(appointmentRequestBody(initialTestData.professional().getId(), date.atTime(9, 15), "Segunda cita " + initialTestData.suffix()))
		.when()
				.post("/api/v1/appointments")
		.then()
				.statusCode(400);

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/appointments/{appointmentId}", appointmentId.longValue())
		.then()
				.statusCode(200)
				.body("reason", is(reason));

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/appointments?patientId={patientId}", initialTestData.patient().getId())
		.then()
				.statusCode(200)
				.body("content.reason", hasItem(reason))
				.body("content.patientName", hasItem(initialTestData.patientUser().getFullName()));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.delete("/api/v1/appointments/{appointmentId}", appointmentId.longValue())
		.then()
				.statusCode(200)
				.body("status", is("CANCELED"));

		authenticated(initialTestData.patientUser().getUsername())
				.body(appointmentRequestBody(initialTestData.professional().getId(), date.atTime(9, 15), "Cita tras cancelar " + initialTestData.suffix()))
		.when()
				.post("/api/v1/appointments")
		.then()
				.statusCode(201);
	}

	@Test
	void shouldRejectAppointment() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("appointment-forbidden"));

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/appointment-slots?professionalId={professionalId}&date={date}", initialTestData.professional().getId(), LocalDate.now().plusDays(3).toString())
		.then()
				.statusCode(403);

		authenticated(initialTestData.professionalUser().getUsername())
				.body(appointmentRequestBody(initialTestData.professional().getId(), nextAppointmentTime(), "No permitido"))
		.when()
				.post("/api/v1/appointments")
		.then()
				.statusCode(403);
	}
}
