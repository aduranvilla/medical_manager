package com.medical.medical_manager.service;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.service.clinical.ClinicalRecordService;
import com.medical.medical_manager.service.clinical.CurrentUserContext;
import com.medical.medical_manager.service.clinical.ClinicalRecordAccessPolicy;
import com.medical.medical_manager.service.document.ClinicalDocumentFileService;
import com.medical.medical_manager.dto.clinical.CreateMedicalReportRequest;
import com.medical.medical_manager.dto.clinical.CreateMedicalTestRequest;
import com.medical.medical_manager.dto.clinical.CreatePrescriptionRequest;
import com.medical.medical_manager.dto.clinical.MedicalReportDto;
import com.medical.medical_manager.dto.clinical.MedicalTestDto;
import com.medical.medical_manager.dto.clinical.PrescriptionDto;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.ClinicalDocumentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClinicalRecordServiceUnitTest {

	@Mock
	private PrescriptionRepository prescriptionRepository;
	@Mock
	private MedicalReportRepository medicalReportRepository;
	@Mock
	private MedicalTestRepository medicalTestRepository;
	@Mock
	private ClinicalDocumentRepository documentRepository;
	@Mock
	private VaccineRepository vaccineRepository;
	@Mock
	private ClinicalRecordAccessPolicy accessPolicy;
	@Mock
	private CommonService commonService;
	@Mock
	private PortalMapper mapper;
	@Mock
	private ClinicalDocumentFileService documentFileService;

	@InjectMocks
	private ClinicalRecordService clinicalRecordService;

	@Test
	void shouldCreatePrescription() {
		UserAccount professionalUser = ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		Patient patient = ServiceTestData.patient(10L, ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT));
		LocalDate expiresAt = LocalDate.now().plusDays(10);
		PrescriptionDto expected = new PrescriptionDto(99L, "Paciente", "Doctor", "Ibuprofeno", "600 mg", "Cada 8 horas", LocalDate.now(), expiresAt, true, false, "VIGENTE");
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, professional);

		when(accessPolicy.currentUser("doctor")).thenReturn(currentUser);
		when(accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede emitir recetas")).thenReturn(professional);
		when(accessPolicy.findPatientById(10L)).thenReturn(patient);
		when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(saveCall -> saveCall.getArgument(0));
		when(mapper.mapPrescriptionDto(any(Prescription.class))).thenReturn(expected);

		PrescriptionDto result = clinicalRecordService.createPrescription(
			"doctor",
			new CreatePrescriptionRequest(10L, " Ibuprofeno ", " 600 mg ", " Cada 8 horas ", expiresAt, false)
		);

		assertThat(result).isEqualTo(expected);
		ArgumentCaptor<Prescription> PrescriptionCaptor = ArgumentCaptor.forClass(Prescription.class);
		verify(prescriptionRepository).save(PrescriptionCaptor.capture());
		Prescription saved = PrescriptionCaptor.getValue();
		assertThat(saved.getPatient()).isEqualTo(patient);
		assertThat(saved.getProfessional()).isEqualTo(professional);
		assertThat(saved.getMedication()).isEqualTo("Ibuprofeno");
		assertThat(saved.getDosage()).isEqualTo("600 mg");
		assertThat(saved.getInstructions()).isEqualTo("Cada 8 horas");
		assertThat(saved.getExpiresAt()).isEqualTo(expiresAt);
		assertThat(saved.isActive()).isTrue();
	}

	@Test
	void shouldCreateChronicPrescription() {
		UserAccount professionalUser = ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		Patient patient = ServiceTestData.patient(10L, ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT));
		PrescriptionDto expected = new PrescriptionDto(99L, "Paciente", "Doctor", "Ibuprofeno", "600 mg", "Cada 8 horas", LocalDate.now(), null, true, true, "CRONICA");
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, professional);

		when(accessPolicy.currentUser("doctor")).thenReturn(currentUser);
		when(accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede emitir recetas")).thenReturn(professional);
		when(accessPolicy.findPatientById(10L)).thenReturn(patient);
		when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(saveCall -> saveCall.getArgument(0));
		when(mapper.mapPrescriptionDto(any(Prescription.class))).thenReturn(expected);

		PrescriptionDto result = clinicalRecordService.createPrescription(
			"doctor",
			new CreatePrescriptionRequest(10L, "Ibuprofeno", "600 mg", "Cada 8 horas", null, true)
		);

		assertThat(result).isEqualTo(expected);
		ArgumentCaptor<Prescription> prescriptionCaptor = ArgumentCaptor.forClass(Prescription.class);
		verify(prescriptionRepository).save(prescriptionCaptor.capture());
		assertThat(prescriptionCaptor.getValue().getExpiresAt()).isNull();
		assertThat(prescriptionCaptor.getValue().isActive()).isTrue();
	}

	@Test
	void shouldRejectExpiredPrescriptionCreation() {
		UserAccount professionalUser = ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		Patient patient = ServiceTestData.patient(10L, ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT));
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, professional);

		when(accessPolicy.currentUser("doctor")).thenReturn(currentUser);
		when(accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede emitir recetas")).thenReturn(professional);
		when(accessPolicy.findPatientById(10L)).thenReturn(patient);

		assertThatThrownBy(() -> clinicalRecordService.createPrescription(
			"doctor",
			new CreatePrescriptionRequest(10L, "Ibuprofeno", "600 mg", "Cada 8 horas", LocalDate.now().minusDays(1), false)
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("La fecha de caducidad no puede ser anterior a hoy");
	}

	@Test
	void shouldRejectPrescriptionWithoutExpirationOrChronicFlag() {
		UserAccount professionalUser = ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		Patient patient = ServiceTestData.patient(10L, ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT));
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, professional);

		when(accessPolicy.currentUser("doctor")).thenReturn(currentUser);
		when(accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede emitir recetas")).thenReturn(professional);
		when(accessPolicy.findPatientById(10L)).thenReturn(patient);

		assertThatThrownBy(() -> clinicalRecordService.createPrescription(
			"doctor",
			new CreatePrescriptionRequest(10L, "Ibuprofeno", "600 mg", "Cada 8 horas", null, false)
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("Debes indicar una fecha de caducidad o marcar la receta como crónica");
	}

	@Test
	void shouldCreateMedicalReport() {
		UserAccount professionalUser = ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		Patient patient = ServiceTestData.patient(10L, ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT));
		MedicalReportDto expected = new MedicalReportDto(99L, "Paciente", "Doctor", "Resumen", "Diagnostico", "Tratamiento", LocalDateTime.now(), null);
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, professional);

		when(accessPolicy.currentUser("doctor")).thenReturn(currentUser);
		when(accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede crear informes médicos")).thenReturn(professional);
		when(accessPolicy.findPatientById(10L)).thenReturn(patient);
		when(commonService.trimToNull(" Tratamiento ")).thenReturn("Tratamiento");
		when(medicalReportRepository.save(any(MedicalReport.class))).thenAnswer(saveCall -> saveCall.getArgument(0));
		when(mapper.mapMedicalReportDto(any(MedicalReport.class))).thenReturn(expected);

		MedicalReportDto result = clinicalRecordService.createMedicalReport(
			"doctor",
			new CreateMedicalReportRequest(10L, " Resumen ", " Diagnostico ", " Tratamiento ")
		);

		assertThat(result).isEqualTo(expected);
		ArgumentCaptor<MedicalReport> reportCaptor = ArgumentCaptor.forClass(MedicalReport.class);
		verify(medicalReportRepository).save(reportCaptor.capture());
		MedicalReport saved = reportCaptor.getValue();
		assertThat(saved.getPatient()).isEqualTo(patient);
		assertThat(saved.getProfessional()).isEqualTo(professional);
		assertThat(saved.getSummary()).isEqualTo("Resumen");
		assertThat(saved.getDiagnosis()).isEqualTo("Diagnostico");
		assertThat(saved.getTreatmentPlan()).isEqualTo("Tratamiento");
		assertThat(saved.getCreatedAt()).isNotNull();
	}

	@Test
	void shouldCreateMedicalTest() {
		UserAccount professionalUser = ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		Patient patient = ServiceTestData.patient(10L, ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT));
		LocalDateTime performedAt = LocalDateTime.now().minusHours(2);
		MedicalTestDto expected = new MedicalTestDto(99L, "Paciente", "Doctor", "Analitica", "Correcto", performedAt, "Notas", null);
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, professional);

		when(accessPolicy.currentUser("doctor")).thenReturn(currentUser);
		when(accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede registrar pruebas médicas")).thenReturn(professional);
		when(accessPolicy.findPatientById(10L)).thenReturn(patient);
		when(commonService.trimToNull(" Notas ")).thenReturn("Notas");
		when(medicalTestRepository.save(any(MedicalTest.class))).thenAnswer(saveCall -> saveCall.getArgument(0));
		when(mapper.mapMedicalTestDto(any(MedicalTest.class))).thenReturn(expected);

		MedicalTestDto result = clinicalRecordService.createMedicalTest(
			"doctor",
			new CreateMedicalTestRequest(10L, " Analitica ", " Correcto ", performedAt, " Notas ")
		);

		assertThat(result).isEqualTo(expected);
		ArgumentCaptor<MedicalTest> medicalTestCaptor = ArgumentCaptor.forClass(MedicalTest.class);
		verify(medicalTestRepository).save(medicalTestCaptor.capture());
		MedicalTest saved = medicalTestCaptor.getValue();
		assertThat(saved.getPatient()).isEqualTo(patient);
		assertThat(saved.getProfessional()).isEqualTo(professional);
		assertThat(saved.getTestName()).isEqualTo("Analitica");
		assertThat(saved.getResult()).isEqualTo("Correcto");
		assertThat(saved.getPerformedAt()).isEqualTo(performedAt);
		assertThat(saved.getNotes()).isEqualTo("Notas");
	}
}
