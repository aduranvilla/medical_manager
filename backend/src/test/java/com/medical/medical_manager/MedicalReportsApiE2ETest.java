package com.medical.medical_manager;

import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Map;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

class MedicalReportsApiE2ETest extends E2ETestSupport {

	@Test
	void shouldManageMedicalReports() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("report"));
		String diagnosis = "Diagnostico E2E " + initialTestData.suffix();

		Integer reportId = authenticated(initialTestData.professionalUser().getUsername())
				.body(Map.of(
					"patientId", initialTestData.patient().getId(),
					"summary", "Resumen del informe " + initialTestData.suffix(),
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

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-reports/{reportId}", reportId.longValue())
		.then()
				.statusCode(200)
				.body("diagnosis", is(diagnosis));

		authenticated(initialTestData.professionalUser().getUsername())
		.when()
				.get("/api/v1/medical-reports?patientId={patientId}", initialTestData.patient().getId())
		.then()
				.statusCode(200)
				.body("content.diagnosis", hasItem(diagnosis));
	}

	@Test
	void shouldFilterMedicalReportsByProfessional() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("report-filter"));
		String selectedDiagnosis = "Informe filtrado " + initialTestData.suffix();
		String otherDiagnosis = "Informe otro profesional " + initialTestData.suffix();
		createMedicalReport(initialTestData, selectedDiagnosis);

		UserAccount otherProfessionalUser = createUser(
			"doctor.other." + initialTestData.suffix(),
			"Doctor Alternativo " + initialTestData.suffix(),
			"doctor.other." + initialTestData.suffix() + "@medical.es",
			"ALT-" + initialTestData.professional().getId(),
			Role.PROFESSIONAL
		);
		Professional otherProfessional = createProfessional(otherProfessionalUser, "Radiologia", "ALT" + initialTestData.professional().getId());
		MedicalReport otherReport = new MedicalReport();
		otherReport.setPatient(initialTestData.patient());
		otherReport.setProfessional(otherProfessional);
		otherReport.setDiagnosis(otherDiagnosis);
		otherReport.setSummary("Resumen alternativo");
		otherReport.setTreatmentPlan("Seguimiento");
		otherReport.setCreatedAt(LocalDateTime.now());
		medicalReportRepository.save(otherReport);

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/medical-reports?professionalId={professionalId}", initialTestData.professional().getId())
		.then()
				.statusCode(200)
				.body("content.diagnosis", hasItem(selectedDiagnosis))
				.body("content.diagnosis", not(hasItem(otherDiagnosis)));
	}

	@Test
	void shouldUploadAndDownloadMedicalReportPdfDocument() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("report-document"));
		MedicalReport report = createMedicalReport(initialTestData, "Diagnostico con adjunto " + initialTestData.suffix());
		byte[] pdf = samplePdfFile();

		authenticatedFileUpload(initialTestData.professionalUser().getUsername())
				.multiPart("file", "informe.pdf", pdf, "application/pdf")
		.when()
				.post("/api/v1/medical-reports/{reportId}/document", report.getId())
		.then()
				.statusCode(201)
				.body("id", notNullValue())
				.body("filename", is("informe.pdf"));

		authenticated(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/medical-reports/{reportId}", report.getId())
		.then()
				.statusCode(200)
				.body("document.filename", is("informe.pdf"));

		authenticatedFileUpload(initialTestData.professionalUser().getUsername())
				.multiPart("file", "segundo-informe.pdf", pdf, "application/pdf")
		.when()
				.post("/api/v1/medical-reports/{reportId}/document", report.getId())
		.then()
				.statusCode(400);

		authenticatedFileDownload(initialTestData.patientUser().getUsername())
		.when()
				.get("/api/v1/medical-reports/{reportId}/document", report.getId())
		.then()
				.statusCode(200)
				.contentType("application/pdf")
				.header("Content-Disposition", is("attachment; filename=\"informe.pdf\""));
	}
}
