package com.medical.medical_manager;

import com.medical.medical_manager.model.MedicalReport;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import java.util.Map;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

class MedicalReportsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldCreateReadAndListMedicalReports() {
		Fixture fixture = createFixture(nextSuffix("report"));
		String diagnosis = "Diagnostico E2E " + fixture.suffix();

		Integer reportId = authenticated(fixture.professionalUser().getUsername())
				.body(Map.of(
					"patientId", fixture.patient().getId(),
					"summary", "Resumen del informe " + fixture.suffix(),
					"diagnosis", diagnosis,
					"treatmentPlan", "Tratamiento de prueba"
				))
		.when()
				.post("/api/v1/medical-reports")
		.then()
				.statusCode(201)
				.body("id", notNullValue())
				.body("diagnosis", is(diagnosis))
				.extract()
				.path("id");

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-reports/{reportId}", reportId.longValue())
		.then()
				.statusCode(200)
				.body("diagnosis", is(diagnosis));

		authenticated(fixture.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-reports?patientId={patientId}", fixture.patient().getId())
		.then()
				.statusCode(200)
				.body("content.diagnosis", hasItem(diagnosis));
	}

	@Test
	void shouldUploadAndDownloadMedicalReportPdfAttachment() {
		Fixture fixture = createFixture(nextSuffix("report-attachment"));
		MedicalReport report = createMedicalReport(fixture, "Diagnostico con adjunto " + fixture.suffix());
		byte[] pdf = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\n%%EOF".getBytes();

		Integer attachmentId = given()
				.cookie("JSESSIONID", login(fixture.professionalUser().getUsername()))
				.accept("application/json")
				.multiPart("file", "informe-laboratorio.pdf", pdf, "application/pdf")
		.when()
				.post("/api/v1/medical-reports/{reportId}/attachments", report.getId())
		.then()
				.statusCode(201)
				.body("id", notNullValue())
				.body("filename", is("informe-laboratorio.pdf"))
				.extract()
				.path("id");

		authenticated(fixture.patientUser().getUsername())
		.when()
				.get("/api/v1/medical-reports/{reportId}", report.getId())
		.then()
				.statusCode(200)
				.body("attachments.filename", hasItem("informe-laboratorio.pdf"));

		given()
				.cookie("JSESSIONID", login(fixture.patientUser().getUsername()))
		.when()
				.get("/api/v1/medical-reports/{reportId}/attachments/{attachmentId}", report.getId(), attachmentId.longValue())
		.then()
				.statusCode(200)
				.contentType("application/pdf")
				.header("Content-Disposition", is("attachment; filename=\"informe-laboratorio.pdf\""));
	}
}
