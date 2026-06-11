package com.medical.medical_manager;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Map;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class VaccinesApiE2ETest extends E2ETestSupport {

	@Test
	void shouldManageVaccines() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("vaccine"));
		String vaccineName = "Vacuna E2E " + initialTestData.suffix();

		Integer vaccineId = authenticated(initialTestData.professionalUser().getUsername())
				.body(Map.of(
					"patientId", initialTestData.patient().getId(),
					"name", vaccineName,
					"dose", "Dosis unica",
					"administeredAt", LocalDate.now().toString(),
					"notes", "Administrada correctamente"
				))
		.when()
				.post("/api/v1/vaccines")
		.then()
				.statusCode(201)
				.body("id", notNullValue())
				.body("name", is(vaccineName))
				.extract()
				.path("id");

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/vaccines/{vaccineId}", vaccineId.longValue())
		.then()
				.statusCode(200)
				.body("name", is(vaccineName));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/vaccines")
		.then()
				.statusCode(200)
				.body("content.name", hasItem(vaccineName));
	}
}
