package com.medical.medical_manager;

import com.medical.medical_manager.model.MedicalTest;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Map;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class MedicalTestsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldManageMedicalTests() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("medical-test"));
		String testName = "Analitica E2E " + initialTestData.suffix();

		Integer medicalTestId = authenticated(initialTestData.professionalUser().getUsername())
				.body(Map.of(
					"patientId", initialTestData.patient().getId(),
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

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-tests/{medicalTestId}", medicalTestId.longValue())
		.then()
				.statusCode(200)
				.body("testName", is(testName));

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-tests?patientId={patientId}", initialTestData.patient().getId())
		.then()
				.statusCode(200)
				.body("content.testName", hasItem(testName));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/medical-tests?professionalId={professionalId}", initialTestData.professional().getId())
		.then()
				.statusCode(200)
				.body("content.testName", hasItem(testName));
	}

	@Test
	void shouldRequirePatientFilterForProfessionalMedicalTestLists() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("medical-test-filter"));

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-tests")
		.then()
				.statusCode(400);
	}

	@Test
	void shouldUploadAndDownloadMedicalTestPdfDocument() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("medical-test-document"));
		MedicalTest medicalTest = createMedicalTest(initialTestData, "Analitica con adjunto " + initialTestData.suffix());
		byte[] pdf = samplePdfFile();

		authenticatedFileUpload(initialTestData.professionalUser().getUsername())
				.multiPart("file", "analitica.pdf", pdf, "application/pdf")
		.when()
				.post("/api/v1/medical-tests/{medicalTestId}/document", medicalTest.getId())
		.then()
				.statusCode(201)
				.body("id", notNullValue())
				.body("filename", is("analitica.pdf"));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/medical-tests/{medicalTestId}", medicalTest.getId())
		.then()
				.statusCode(200)
				.body("document.filename", is("analitica.pdf"));

		authenticatedFileUpload(initialTestData.professionalUser().getUsername())
				.multiPart("file", "segunda-analitica.pdf", pdf, "application/pdf")
		.when()
				.post("/api/v1/medical-tests/{medicalTestId}/document", medicalTest.getId())
		.then()
				.statusCode(400);

		authenticatedFileDownload(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/medical-tests/{medicalTestId}/document", medicalTest.getId())
		.then()
				.statusCode(200)
				.contentType("application/pdf")
				.header("Content-Disposition", is("attachment; filename=\"analitica.pdf\""));
	}
}
