package com.medical.medical_manager;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class MessagesApiE2ETest extends E2ETestSupport {

	@Test
	void shouldManageMessages() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("message"));
		String patientMessage = "Mensaje del paciente " + initialTestData.suffix();

		Integer messageId = authenticated(initialTestData.patientUser().getUsername())
				.body(Map.of(
					"professionalId", initialTestData.professional().getId(),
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

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/message-conversations")
		.then()
				.statusCode(200)
				.body("content.patientName", hasItem(initialTestData.patientUser().getFullName()))
				.body("content.lastMessage", hasItem(patientMessage));

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/messages/{messageId}", messageId.longValue())
		.then()
				.statusCode(200)
				.body("content", is(patientMessage))
				.body("sentByCurrentUser", is(false));

		String professionalMessage = "Respuesta del profesional " + initialTestData.suffix();
		authenticated(initialTestData.professionalUser().getUsername())
				.body(Map.of(
					"patientId", initialTestData.patient().getId(),
					"content", professionalMessage
				))
		.when()
				.post("/api/v1/messages")
		.then()
				.statusCode(201)
				.body("content", is(professionalMessage))
				.body("sentByCurrentUser", is(true));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/messages?professionalId={professionalId}", initialTestData.professional().getId())
		.then()
				.statusCode(200)
				.body("content.content", hasItem(patientMessage))
				.body("content.content", hasItem(professionalMessage));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.put("/api/v1/messages/read-status?professionalId={professionalId}", initialTestData.professional().getId())
		.then()
				.statusCode(200)
				.body("content", hasItem(professionalMessage));
	}

	@Test
	void shouldRejectMessageAccessForAdminsAndInvalidParticipants() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("message-forbidden"));

		authenticated(initialTestData.adminUser().getUsername())
		.when()
				.get("/api/v1/message-conversations")
		.then()
				.statusCode(200)
				.body("content.size()", is(0));

		authenticated(initialTestData.adminUser().getUsername())
				.body(Map.of(
					"patientId", initialTestData.patient().getId(),
					"content", "No permitido"
				))
		.when()
				.post("/api/v1/messages")
		.then()
				.statusCode(403);

		authenticated(initialTestData.patientUser().getUsername())
				.body(Map.of("content", "Sin profesional"))
		.when()
				.post("/api/v1/messages")
		.then()
				.statusCode(400);
	}
}
