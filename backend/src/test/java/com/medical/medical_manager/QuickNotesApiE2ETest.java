package com.medical.medical_manager;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class QuickNotesApiE2ETest extends E2ETestSupport {

	@Test
	void shouldManageQuickNotes() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("quick-note"));
		String content = "Revisar informe E2E " + initialTestData.suffix();

		Integer noteId = authenticated(initialTestData.professionalUser().getUsername())
				.body(Map.of("content", " " + content + " "))
		.when()
				.post("/api/v1/quick-notes")
		.then()
				.statusCode(201)
				.header("Location", notNullValue())
				.body("id", notNullValue())
				.body("content", is(content))
				.body("done", is(false))
				.extract()
				.path("id");

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/quick-notes")
		.then()
				.statusCode(200)
				.body("content.content", hasItem(content));

		authenticated(initialTestData.professionalUser().getUsername())
				.body(Map.of("done", true))
		.when()
				.put("/api/v1/quick-notes/{noteId}/done", noteId.longValue())
		.then()
				.statusCode(200)
				.body("done", is(true));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/quick-notes")
		.then()
				.statusCode(403);

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.delete("/api/v1/quick-notes/{noteId}", noteId.longValue())
		.then()
				.statusCode(200);

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/quick-notes")
		.then()
				.statusCode(200)
				.body("content", empty());
	}
}
