package com.medical.medical_manager.service;

import com.medical.medical_manager.dto.appointment.AppointmentDto;
import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.service.document.DownloadedPdfDocument;
import com.medical.medical_manager.service.document.PatientPdfService;
import com.medical.medical_manager.service.document.PdfDocumentGenerator;
import com.medical.medical_manager.dto.patient.PatientDetailsDto;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import com.samskivert.mustache.Template;
import com.samskivert.mustache.Mustache;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientPdfServiceUnitTest {

	@Mock
	private AppointmentRepository appointmentRepository;
	@Mock
	private PrescriptionRepository prescriptionRepository;
	@Mock
	private MedicalReportRepository medicalReportRepository;
	@Mock
	private MedicalTestRepository medicalTestRepository;
	@Mock
	private VaccineRepository vaccineRepository;
	@Mock
	private CommonService commonService;
	@Mock
	private PortalMapper mapper;
	@Mock
	private PdfDocumentGenerator pdfDocumentGenerator;
	@Mock
	private ResourceLoader resourceLoader;
	@Mock
	private Resource templateResource;
	@Mock
	private Mustache.Compiler mustacheCompiler;
	@Mock
	private Template template;

	@InjectMocks
	private PatientPdfService patientPdfService;

	@Test
	void shouldGeneratePatientPdf() throws IOException {
		UserAccount professionalUser = ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		UserAccount patientUser = ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT);
		patientUser.setDocumentNumber("DOC1234");
		Patient patient = ServiceTestData.patient(10L, patientUser);
		Appointment appointment = new Appointment();

		when(commonService.findUser("doctor")).thenReturn(professionalUser);
		doNothing().when(commonService).requireRole(professionalUser, Role.PROFESSIONAL, "Solo un profesional puede descargar información de pacientes");
		when(commonService.findProfessional("doctor")).thenReturn(professional);
		when(commonService.findPatientById(10L)).thenReturn(patient);
		when(appointmentRepository.findAppointmentsForProfessionalAndPatient(20L, 10L)).thenReturn(List.of(appointment));
		when(mapper.mapAppointmentDto(appointment)).thenReturn(new AppointmentDto(
			30L,
			10L,
			"Paciente",
			"Doctor",
			LocalDateTime.of(2026, 6, 14, 10, 30),
			"SCHEDULED",
			"Revision",
			null
		));
		when(prescriptionRepository.findPrescriptionsForProfessionalAndPatient(20L, 10L)).thenReturn(List.of());
		when(medicalTestRepository.findTestsForProfessionalAndPatient(20L, 10L)).thenReturn(List.of());
		when(medicalReportRepository.findReportsForProfessionalAndPatient(20L, 10L)).thenReturn(List.of());
		when(vaccineRepository.findVaccinesForProfessionalAndPatient(20L, 10L)).thenReturn(List.of());
		when(mapper.mapPatientDetailsDto(patient)).thenReturn(new PatientDetailsDto(
			10L,
			"patient",
			"Paciente",
			"patient@medical.es",
			"DOC1234",
			LocalDate.of(1990, 1, 1),
			"SEG-123",
			"A+",
			"Sin alergias",
			"Calle Salud 1",
			true
		));
		when(resourceLoader.getResource("classpath:/templates/pdf/patient-history.html")).thenReturn(templateResource);
		when(templateResource.getContentAsString(java.nio.charset.StandardCharsets.UTF_8)).thenReturn("<html>{{patient.fullName}}</html>");
		when(mustacheCompiler.compile(anyString())).thenReturn(template);
		when(template.execute(org.mockito.ArgumentMatchers.any())).thenAnswer(invocation -> invocation.getArgument(0).toString());
		when(pdfDocumentGenerator.generate(anyString())).thenReturn("%PDF".getBytes());

		DownloadedPdfDocument pdf = patientPdfService.downloadPatientPdf("doctor", 10L);

		ArgumentCaptor<String> htmlCaptor = ArgumentCaptor.forClass(String.class);
		org.mockito.Mockito.verify(pdfDocumentGenerator).generate(htmlCaptor.capture());
		assertThat(pdf.content()).startsWith("%PDF".getBytes());
		assertThat(pdf.filename()).isEqualTo("DOC1234.pdf");
		assertThat(htmlCaptor.getValue()).contains("PROGRAMADA");
		assertThat(htmlCaptor.getValue()).doesNotContain("SCHEDULED");
	}
}
