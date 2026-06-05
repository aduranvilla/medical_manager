package com.medical.medical_manager;

import com.medical.medical_manager.model.MedicalTest;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import java.time.LocalDateTime;
import java.util.Map;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class MedicalTestsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldCreateReadAndListMedicalTestsForProfessionalAndPatient() {
		Fixture fixture = createFixture(nextSuffix("medical-test"));
		String testName = "Analitica E2E " + fixture.suffix();

		Integer medicalTestId = authenticated(fixture.professionalUser().getUsername())
				.body(Map.of(
					"patientId", fixture.patient().getId(),
					"testName", testName,
					"result", "Valores dentro de rango",
					"performedAt", LocalDateTime.now().minusHours(2).toString(),
					"notes", "Sin incidencias"
				))
		.when()
				.post("/api/v1/medical-tests")
		.then()
				.statusCode(201)
				.body("id", notNullValue())
				.body("testName", is(testName))
				.extract()
				.path("id");

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-tests/{medicalTestId}", medicalTestId.longValue())
		.then()
				.statusCode(200)
				.body("testName", is(testName));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-tests?patientId={patientId}", fixture.patient().getId())
		.then()
				.statusCode(200)
				.body("content.testName", hasItem(testName));

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/medical-tests?professionalId={professionalId}", fixture.professional().getId())
		.then()
				.statusCode(200)
				.body("content.testName", hasItem(testName));
	}

	@Test
	void shouldRequirePatientFilterForProfessionalMedicalTestLists() {
		Fixture fixture = createFixture(nextSuffix("medical-test-filter"));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-tests")
		.then()
				.statusCode(400);
	}

	@Test
	void shouldUploadAndDownloadMedicalTestPdfAttachment() {
		Fixture fixture = createFixture(nextSuffix("medical-test-attachment"));
		MedicalTest medicalTest = createMedicalTest(fixture, "Analitica con adjunto " + fixture.suffix());
		byte[] pdf = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\n%%EOF".getBytes();

		Integer attachmentId = given()
				.cookie("JSESSIONID", login(fixture.professionalUser().getUsername()))
				.accept("application/json")
				.multiPart("file", "analitica.pdf", pdf, "application/pdf")
		.when()
				.post("/api/v1/medical-tests/{medicalTestId}/attachments", medicalTest.getId())
		.then()
				.statusCode(201)
				.body("id", notNullValue())
				.body("filename", is("analitica.pdf"))
				.extract()
				.path("id");

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/medical-tests/{medicalTestId}", medicalTest.getId())
		.then()
				.statusCode(200)
				.body("attachments.filename", hasItem("analitica.pdf"));

		given()
				.cookie("JSESSIONID", login(fixture.patientUser().getUsername()))
		.when()
				.get("/api/v1/medical-tests/{medicalTestId}/attachments/{attachmentId}", medicalTest.getId(), attachmentId.longValue())
		.then()
				.statusCode(200)
				.contentType("application/pdf")
				.header("Content-Disposition", is("attachment; filename=\"analitica.pdf\""));
	}
}
