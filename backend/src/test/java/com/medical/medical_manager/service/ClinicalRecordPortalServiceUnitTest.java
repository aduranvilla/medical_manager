package com.medical.medical_manager.service;

import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.service.portal.ClinicalRecordPortalService;
import com.medical.medical_manager.service.clinical.CurrentUserContext;
import com.medical.medical_manager.service.clinical.ClinicalRecordAccessPolicy;
import com.medical.medical_manager.dto.CreatePrescriptionRequest;
import com.medical.medical_manager.dto.PrescriptionDto;
import com.medical.medical_manager.dto.UpdatePrescriptionStatusRequest;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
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
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClinicalRecordPortalServiceUnitTest {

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
	private PortalCommonService commonService;

	@Mock
	private PortalMapper mapper;

	@InjectMocks
	private ClinicalRecordPortalService clinicalRecordPortalService;

	@Test
	void shouldCreatePrescriptionForProfessionalAndPatient() {
		UserAccount professionalUser = ServiceTestFixtures.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestFixtures.professional(20L, professionalUser);
		Patient patient = ServiceTestFixtures.patient(10L, ServiceTestFixtures.user(2L, "patient", "Paciente", Role.PATIENT));
		LocalDate expiresAt = LocalDate.now().plusDays(10);
		PrescriptionDto expectedDto = new PrescriptionDto(99L, "Paciente", "Doctor", "Ibuprofeno", "600 mg", "Cada 8 horas", LocalDate.now(), expiresAt, true);
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, professional);

		when(accessPolicy.currentUser("doctor")).thenReturn(currentUser);
		when(accessPolicy.requireProfessional(currentUser, "Solo un profesional puede emitir recetas")).thenReturn(professional);
		when(accessPolicy.findPatientById(10L)).thenReturn(patient);
		when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(mapper.toPrescriptionDto(any(Prescription.class))).thenReturn(expectedDto);

		PrescriptionDto result = clinicalRecordPortalService.createPrescription(
				"doctor",
				new CreatePrescriptionRequest(10L, " Ibuprofeno ", " 600 mg ", " Cada 8 horas ", expiresAt)
		);

		assertThat(result).isEqualTo(expectedDto);
		ArgumentCaptor<Prescription> captor = ArgumentCaptor.forClass(Prescription.class);
		verify(prescriptionRepository).save(captor.capture());
		Prescription saved = captor.getValue();
		assertThat(saved.getPatient()).isEqualTo(patient);
		assertThat(saved.getProfessional()).isEqualTo(professional);
		assertThat(saved.getMedication()).isEqualTo("Ibuprofeno");
		assertThat(saved.getDosage()).isEqualTo("600 mg");
		assertThat(saved.getInstructions()).isEqualTo("Cada 8 horas");
		assertThat(saved.isActive()).isTrue();
	}

	@Test
	void shouldRejectExpiredPrescriptionCreation() {
		UserAccount professionalUser = ServiceTestFixtures.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestFixtures.professional(20L, professionalUser);
		Patient patient = ServiceTestFixtures.patient(10L, ServiceTestFixtures.user(2L, "patient", "Paciente", Role.PATIENT));
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, professional);

		when(accessPolicy.currentUser("doctor")).thenReturn(currentUser);
		when(accessPolicy.requireProfessional(currentUser, "Solo un profesional puede emitir recetas")).thenReturn(professional);
		when(accessPolicy.findPatientById(10L)).thenReturn(patient);

		assertThatThrownBy(() -> clinicalRecordPortalService.createPrescription(
				"doctor",
				new CreatePrescriptionRequest(10L, "Ibuprofeno", "600 mg", "Cada 8 horas", LocalDate.now().minusDays(1))
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("La fecha de caducidad no puede ser anterior a hoy");
	}

	@Test
	void shouldRejectPrescriptionStatusUpdateForAnotherProfessional() {
		UserAccount professionalUser = ServiceTestFixtures.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional currentProfessional = ServiceTestFixtures.professional(20L, professionalUser);
		Professional ownerProfessional = ServiceTestFixtures.professional(
				30L,
				ServiceTestFixtures.user(3L, "owner", "Owner", Role.PROFESSIONAL)
		);
		Prescription prescription = new Prescription();
		prescription.setProfessional(ownerProfessional);
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, currentProfessional);

		when(accessPolicy.currentUser("doctor")).thenReturn(currentUser);
		when(prescriptionRepository.findById(100L)).thenReturn(Optional.of(prescription));
		org.mockito.Mockito.doThrow(new ResponseStatusException(
				org.springframework.http.HttpStatus.FORBIDDEN,
				"No puedes modificar una receta que no te pertenece"
		)).when(accessPolicy).requireCanModifyProfessionalRecord(
				currentUser,
				ownerProfessional.getId(),
				"Solo un profesional puede modificar recetas"
		);

		assertThatThrownBy(() -> clinicalRecordPortalService.updatePrescriptionActive(
				"doctor",
				100L,
				new UpdatePrescriptionStatusRequest(false)
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("No puedes modificar una receta que no te pertenece");
	}
}
