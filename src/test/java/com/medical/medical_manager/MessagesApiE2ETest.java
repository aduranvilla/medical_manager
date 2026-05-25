package com.medical.medical_manager;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class MessagesApiE2ETest extends E2ETestSupport {

	@Test
	void shouldCreateReadListAndMarkMessagesAsRead() {
		Fixture fixture = createFixture(nextSuffix("message"));
		String patientMessage = "Mensaje del paciente " + fixture.suffix();

		Integer messageId = authenticated(fixture.patientUser().getUsername())
				.body(Map.of(
						"professionalId", fixture.professional().getId(),
						"content", patientMessage
				))
		.when()
				.post("/api/v1/messages")
		.then()
				.statusCode(201)
				.header("Location", notNullValue())
				.body("id", notNullValue())
				.body("content", is(patientMessage))
				.body("sentByCurrentUser", is(true))
				.extract()
				.path("id");

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/message-threads")
		.then()
				.statusCode(200)
				.body("content.patientName", hasItem(fixture.patientUser().getFullName()))
				.body("content.lastMessage", hasItem(patientMessage));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/messages/{messageId}", messageId.longValue())
		.then()
				.statusCode(200)
				.body("content", is(patientMessage))
				.body("sentByCurrentUser", is(false));

		String professionalMessage = "Respuesta profesional " + fixture.suffix();
		authenticated(fixture.professionalUser().getUsername())
				.body(Map.of(
						"patientId", fixture.patient().getId(),
						"content", professionalMessage
				))
		.when()
				.post("/api/v1/messages")
		.then()
				.statusCode(201)
				.body("content", is(professionalMessage))
				.body("sentByCurrentUser", is(true));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/messages?professionalId={professionalId}", fixture.professional().getId())
		.then()
				.statusCode(200)
				.body("content.content", hasItem(patientMessage))
				.body("content.content", hasItem(professionalMessage));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.put("/api/v1/message-read-checks?professionalId={professionalId}", fixture.professional().getId())
		.then()
				.statusCode(200)
				.body("content", hasItem(professionalMessage));
	}

	@Test
	void shouldRejectMessageAccessForAdminsAndInvalidParticipants() {
		Fixture fixture = createFixture(nextSuffix("message-forbidden"));

		authenticated(fixture.adminUser().getUsername())
		.when()
				.get("/api/v1/message-threads")
		.then()
				.statusCode(200)
				.body("content.size()", is(0));

		authenticated(fixture.adminUser().getUsername())
				.body(Map.of(
						"patientId", fixture.patient().getId(),
						"content", "No permitido"
				))
		.when()
				.post("/api/v1/messages")
		.then()
				.statusCode(403);

		authenticated(fixture.patientUser().getUsername())
				.body(Map.of("content", "Sin profesional"))
		.when()
				.post("/api/v1/messages")
		.then()
				.statusCode(400);
	}
}
