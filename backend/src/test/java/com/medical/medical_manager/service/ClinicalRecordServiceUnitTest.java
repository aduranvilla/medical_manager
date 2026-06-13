package com.medical.medical_manager.service;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.service.clinical.ClinicalRecordService;
import com.medical.medical_manager.service.clinical.CurrentUserContext;
import com.medical.medical_manager.service.clinical.ClinicalRecordAccessPolicy;
import com.medical.medical_manager.dto.clinical.CreateMedicalReportRequest;
import com.medical.medical_manager.dto.clinical.CreateMedicalTestRequest;
import com.medical.medical_manager.dto.clinical.CreatePrescriptionRequest;
import com.medical.medical_manager.dto.clinical.CreateVaccineRequest;
import com.medical.medical_manager.dto.clinical.MedicalReportDto;
import com.medical.medical_manager.dto.clinical.MedicalTestDto;
import com.medical.medical_manager.dto.clinical.PrescriptionDto;
import com.medical.medical_manager.dto.clinical.VaccineDto;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Vaccine;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import org.junit.jupiter.api.BeforeEach;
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
	private VaccineRepository vaccineRepository;
	@Mock
	private ClinicalRecordAccessPolicy accessPolicy;
	@Mock
	private CommonService commonService;
	@Mock
	private PortalMapper mapper;
	@InjectMocks
	private ClinicalRecordService clinicalRecordService;

	private UserAccount professionalUser;
	private Professional professional;
	private Patient patient;
	private CurrentUserContext currentUser;

	@BeforeEach
	void setUp() {
		professionalUser = ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		professional = ServiceTestData.professional(20L, professionalUser);
		patient = ServiceTestData.patient(10L, ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT));
		currentUser = new CurrentUserContext(professionalUser, null, professional);
	}

	@Test
	void shouldCreatePrescription() {
		LocalDate expiresAt = LocalDate.now().plusDays(10);
		PrescriptionDto expected = new PrescriptionDto(99L, "Paciente", "Doctor", "Ibuprofeno", "600 mg", "Cada 8 horas", LocalDate.now(), expiresAt, true, false, "VIGENTE");

		givenProfessionalCanCreate("Solo un profesional puede emitir recetas");
		givenSavedPrescriptionIsMappedTo(expected);

		PrescriptionDto result = clinicalRecordService.createPrescription(
			"doctor",
			new CreatePrescriptionRequest(10L, " Ibuprofeno ", " 600 mg ", " Cada 8 horas ", expiresAt, false)
		);

		assertThat(result).isEqualTo(expected);
		Prescription saved = savedPrescription();
		assertThat(saved).hasFieldOrPropertyWithValue("patient", patient);
		assertThat(saved).hasFieldOrPropertyWithValue("professional", professional);
		assertThat(saved.getMedication()).isEqualTo("Ibuprofeno");
		assertThat(saved.getDosage()).isEqualTo("600 mg");
		assertThat(saved.getInstructions()).isEqualTo("Cada 8 horas");
		assertThat(saved.getIssuedAt()).isNotNull();
		assertThat(saved.getExpiresAt()).isEqualTo(expiresAt);
		assertThat(saved.isActive()).isTrue();
	}

	@Test
	void shouldCreateChronicPrescription() {
		PrescriptionDto expected = new PrescriptionDto(99L, "Paciente", "Doctor", "Ibuprofeno", "600 mg", "Cada 8 horas", LocalDate.now(), null, true, true, "CRONICA");

		givenProfessionalCanCreate("Solo un profesional puede emitir recetas");
		givenSavedPrescriptionIsMappedTo(expected);

		PrescriptionDto result = clinicalRecordService.createPrescription(
			"doctor",
			new CreatePrescriptionRequest(10L, "Ibuprofeno", "600 mg", "Cada 8 horas", null, true)
		);

		assertThat(result).isEqualTo(expected);
		Prescription saved = savedPrescription();
		assertThat(saved.getIssuedAt()).isNotNull();
		assertThat(saved.getExpiresAt()).isNull();
		assertThat(saved.isActive()).isTrue();
	}

	@Test
	void shouldRejectExpiredPrescriptionCreation() {
		givenProfessionalCanCreate("Solo un profesional puede emitir recetas");

		assertThatThrownBy(() -> clinicalRecordService.createPrescription(
			"doctor",
			new CreatePrescriptionRequest(10L, "Ibuprofeno", "600 mg", "Cada 8 horas", LocalDate.now().minusDays(1), false)
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("La fecha de caducidad no puede ser anterior a hoy");
	}

	@Test
	void shouldRejectPrescriptionWithoutExpirationOrChronicFlag() {
		givenProfessionalCanCreate("Solo un profesional puede emitir recetas");

		assertThatThrownBy(() -> clinicalRecordService.createPrescription(
			"doctor",
			new CreatePrescriptionRequest(10L, "Ibuprofeno", "600 mg", "Cada 8 horas", null, false)
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("Debes indicar una fecha de caducidad o marcar la receta como crónica");
	}

	@Test
	void shouldCreateMedicalReport() {
		MedicalReportDto expected = new MedicalReportDto(99L, "Paciente", "Doctor", "Resumen", "Diagnostico", "Tratamiento", LocalDateTime.now(), null);

		givenProfessionalCanCreate("Solo un profesional puede crear informes médicos");
		when(commonService.trimToNull(" Tratamiento ")).thenReturn("Tratamiento");
		when(medicalReportRepository.save(any(MedicalReport.class))).thenAnswer(saveCall -> saveCall.getArgument(0));
		when(mapper.mapMedicalReportDto(any(MedicalReport.class))).thenReturn(expected);

		MedicalReportDto result = clinicalRecordService.createMedicalReport(
			"doctor",
			new CreateMedicalReportRequest(10L, " Resumen ", " Diagnostico ", " Tratamiento ")
		);

		assertThat(result).isEqualTo(expected);
		MedicalReport saved = savedMedicalReport();
		assertThat(saved).hasFieldOrPropertyWithValue("patient", patient);
		assertThat(saved).hasFieldOrPropertyWithValue("professional", professional);
		assertThat(saved.getSummary()).isEqualTo("Resumen");
		assertThat(saved.getDiagnosis()).isEqualTo("Diagnostico");
		assertThat(saved.getTreatmentPlan()).isEqualTo("Tratamiento");
		assertThat(saved.getCreatedAt()).isNotNull();
	}

	@Test
	void shouldCreateMedicalTest() {
		LocalDateTime performedAt = LocalDateTime.now().minusHours(2);
		MedicalTestDto expected = new MedicalTestDto(99L, "Paciente", "Doctor", "Analitica", "Correcto", performedAt, "Notas", null);

		givenProfessionalCanCreate("Solo un profesional puede registrar pruebas médicas");
		when(commonService.trimToNull(" Notas ")).thenReturn("Notas");
		when(medicalTestRepository.save(any(MedicalTest.class))).thenAnswer(saveCall -> saveCall.getArgument(0));
		when(mapper.mapMedicalTestDto(any(MedicalTest.class))).thenReturn(expected);

		MedicalTestDto result = clinicalRecordService.createMedicalTest(
			"doctor",
			new CreateMedicalTestRequest(10L, " Analitica ", " Correcto ", performedAt, " Notas ")
		);

		assertThat(result).isEqualTo(expected);
		MedicalTest saved = savedMedicalTest();
		assertThat(saved).hasFieldOrPropertyWithValue("patient", patient);
		assertThat(saved).hasFieldOrPropertyWithValue("professional", professional);
		assertThat(saved.getTestName()).isEqualTo("Analitica");
		assertThat(saved.getResult()).isEqualTo("Correcto");
		assertThat(saved.getPerformedAt()).isEqualTo(performedAt);
		assertThat(saved.getNotes()).isEqualTo("Notas");
	}

	@Test
	void shouldCreateVaccine() {
		LocalDate administeredAt = LocalDate.now().minusDays(2);
		LocalDate nextDoseAt = LocalDate.now().plusMonths(6);
		VaccineDto expected = new VaccineDto(99L, "Paciente", "Doctor", "Gripe", "Primera dosis", administeredAt, nextDoseAt, "Sin incidencias", LocalDateTime.now());

		givenProfessionalCanCreate("Solo un profesional puede registrar vacunas");
		when(commonService.trimToNull(" Primera dosis ")).thenReturn("Primera dosis");
		when(commonService.trimToNull(" Sin incidencias ")).thenReturn("Sin incidencias");
		when(vaccineRepository.save(any(Vaccine.class))).thenAnswer(saveCall -> saveCall.getArgument(0));
		when(mapper.mapVaccineDto(any(Vaccine.class))).thenReturn(expected);

		VaccineDto result = clinicalRecordService.createVaccine(
			"doctor",
			new CreateVaccineRequest(10L, " Gripe ", " Primera dosis ", administeredAt, nextDoseAt, " Sin incidencias ")
		);

		assertThat(result).isEqualTo(expected);
		Vaccine saved = savedVaccine();
		assertThat(saved).hasFieldOrPropertyWithValue("patient", patient);
		assertThat(saved).hasFieldOrPropertyWithValue("professional", professional);
		assertThat(saved.getName()).isEqualTo("Gripe");
		assertThat(saved.getDose()).isEqualTo("Primera dosis");
		assertThat(saved.getAdministeredAt()).isEqualTo(administeredAt);
		assertThat(saved.getNextDoseAt()).isEqualTo(nextDoseAt);
		assertThat(saved.getNotes()).isEqualTo("Sin incidencias");
		assertThat(saved.getCreatedAt()).isNotNull();
	}

	@Test
	void shouldRejectVaccineNextDoseBeforeAdministeredDate() {
		givenProfessionalCanCreate("Solo un profesional puede registrar vacunas");

		assertThatThrownBy(() -> clinicalRecordService.createVaccine(
			"doctor",
			new CreateVaccineRequest(10L, "Gripe", null, LocalDate.now(), LocalDate.now().minusDays(1), null)
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("La próxima dosis debe ser posterior a la fecha de administración");
	}

	private void givenProfessionalCanCreate(String permissionMessage) {
		when(accessPolicy.currentUser("doctor")).thenReturn(currentUser);
		when(accessPolicy.checkIsProfessional(currentUser, permissionMessage)).thenReturn(professional);
		when(accessPolicy.findPatientById(10L)).thenReturn(patient);
	}

	private void givenSavedPrescriptionIsMappedTo(PrescriptionDto expected) {
		when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(saveCall -> saveCall.getArgument(0));
		when(mapper.mapPrescriptionDto(any(Prescription.class))).thenReturn(expected);
	}

	private Prescription savedPrescription() {
		ArgumentCaptor<Prescription> prescriptionCaptor = ArgumentCaptor.forClass(Prescription.class);
		verify(prescriptionRepository).save(prescriptionCaptor.capture());
		return prescriptionCaptor.getValue();
	}

	private MedicalReport savedMedicalReport() {
		ArgumentCaptor<MedicalReport> reportCaptor = ArgumentCaptor.forClass(MedicalReport.class);
		verify(medicalReportRepository).save(reportCaptor.capture());
		return reportCaptor.getValue();
	}

	private MedicalTest savedMedicalTest() {
		ArgumentCaptor<MedicalTest> medicalTestCaptor = ArgumentCaptor.forClass(MedicalTest.class);
		verify(medicalTestRepository).save(medicalTestCaptor.capture());
		return medicalTestCaptor.getValue();
	}

	private Vaccine savedVaccine() {
		ArgumentCaptor<Vaccine> vaccineCaptor = ArgumentCaptor.forClass(Vaccine.class);
		verify(vaccineRepository).save(vaccineCaptor.capture());
		return vaccineCaptor.getValue();
	}
}
