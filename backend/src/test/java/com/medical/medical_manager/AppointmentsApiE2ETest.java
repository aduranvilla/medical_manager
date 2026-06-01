package com.medical.medical_manager;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class AppointmentsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldCheckSlotsCreateReadListAndCancelAppointments() {
		Fixture fixture = createFixture(nextSuffix("appointment"));
		LocalDate date = LocalDate.now().plusDays(12);
		LocalDateTime scheduledAt = date.atTime(9, 0);
		String reason = "Revision E2E " + fixture.suffix();

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/appointment-slots?professionalId={professionalId}&date={date}", fixture.professional().getId(), date.toString())
		.then()
				.statusCode(200)
				.body("content", hasItem("09:00"));

		Integer appointmentId = authenticated(fixture.patientUser().getUsername())
				.body(patientPayload(fixture.professional().getId(), scheduledAt, reason))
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

		authenticated(fixture.patientUser().getUsername())
				.body(patientPayload(fixture.professional().getId(), date.atTime(9, 15), "Segunda cita " + fixture.suffix()))
		.when()
				.post("/api/v1/appointments")
		.then()
				.statusCode(400);

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/appointments/{appointmentId}", appointmentId.longValue())
		.then()
				.statusCode(200)
				.body("reason", is(reason));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/appointments?patientId={patientId}", fixture.patient().getId())
		.then()
				.statusCode(200)
				.body("content.reason", hasItem(reason))
				.body("content.patientName", hasItem(fixture.patientUser().getFullName()));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.delete("/api/v1/appointments/{appointmentId}", appointmentId.longValue())
		.then()
				.statusCode(200)
				.body("status", is("CANCELED"));

		authenticated(fixture.patientUser().getUsername())
				.body(patientPayload(fixture.professional().getId(), date.atTime(9, 15), "Cita tras cancelar " + fixture.suffix()))
		.when()
				.post("/api/v1/appointments")
		.then()
				.statusCode(201);
	}

	@Test
	void shouldRejectAppointmentCreationAndAccessWhenRoleIsInvalid() {
		Fixture fixture = createFixture(nextSuffix("appointment-forbidden"));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/appointment-slots?professionalId={professionalId}&date={date}", fixture.professional().getId(), LocalDate.now().plusDays(3).toString())
		.then()
				.statusCode(403);

		authenticated(fixture.professionalUser().getUsername())
				.body(patientPayload(fixture.professional().getId(), nextAppointmentTime(), "No permitido"))
		.when()
				.post("/api/v1/appointments")
		.then()
				.statusCode(403);
	}
}
