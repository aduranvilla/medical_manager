package com.medical.medical_manager.service;

import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.service.clinical.ClinicalRecordAccessPolicy;
import com.medical.medical_manager.service.clinical.CurrentUserContext;
import com.medical.medical_manager.service.shared.CommonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClinicalRecordAccessPolicyUnitTest {

	@Mock
	private CommonService commonService;

	private ClinicalRecordAccessPolicy accessPolicy;
	private UserAccount patientUser;
	private UserAccount professionalUser;
	private Patient patient;
	private Professional professional;

	@BeforeEach
	void setUp() {
		accessPolicy = new ClinicalRecordAccessPolicy(commonService);
		patientUser = ServiceTestData.user(1L, "patient", "Paciente", Role.PATIENT);
		professionalUser = ServiceTestData.user(2L, "doctor", "Doctor", Role.PROFESSIONAL);
		patient = ServiceTestData.patient(10L, patientUser);
		professional = ServiceTestData.professional(20L, professionalUser);
	}

	@Test
	void shouldLoadPatientContextWhenUserIsPatient() {
		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);

		CurrentUserContext currentUser = accessPolicy.currentUser("patient");

		assertThat(currentUser.user()).isEqualTo(patientUser);
		assertThat(currentUser.patient()).isEqualTo(patient);
		assertThat(currentUser.professional()).isNull();
		assertThat(currentUser.isPatient()).isTrue();
	}

	@Test
	void shouldLoadProfessionalContextWhenUserIsProfessional() {
		when(commonService.findUser("doctor")).thenReturn(professionalUser);
		when(commonService.findProfessional("doctor")).thenReturn(professional);

		CurrentUserContext currentUser = accessPolicy.currentUser("doctor");

		assertThat(currentUser.user()).isEqualTo(professionalUser);
		assertThat(currentUser.patient()).isNull();
		assertThat(currentUser.professional()).isEqualTo(professional);
		assertThat(currentUser.isProfessional()).isTrue();
	}

	@Test
	void shouldReturnProfessionalWhenCurrentUserIsProfessional() {
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, professional);

		Professional result = accessPolicy.checkIsProfessional(currentUser, "Solo profesionales");

		assertThat(result).isEqualTo(professional);
	}

	@Test
	void shouldRejectProfessionalActionForPatient() {
		CurrentUserContext currentUser = new CurrentUserContext(patientUser, patient, null);

		assertThatThrownBy(() -> accessPolicy.checkIsProfessional(currentUser, "Solo profesionales"))
			.isInstanceOf(ResponseStatusException.class)
			.hasMessageContaining("Solo profesionales");
	}

	@Test
	void shouldAllowPatientToAccessOwnClinicalRecord() {
		CurrentUserContext currentUser = new CurrentUserContext(patientUser, patient, null);

		accessPolicy.checkCanAccessClinicalRecord(currentUser, 10L, 99L, "consultar una receta");
	}

	@Test
	void shouldAllowProfessionalToAccessOwnClinicalRecord() {
		CurrentUserContext currentUser = new CurrentUserContext(professionalUser, null, professional);

		accessPolicy.checkCanAccessClinicalRecord(currentUser, 99L, 20L, "consultar una receta");
	}

	@Test
	void shouldRejectClinicalRecordFromAnotherOwner() {
		CurrentUserContext currentUser = new CurrentUserContext(patientUser, patient, null);

		assertThatThrownBy(() -> accessPolicy.checkCanAccessClinicalRecord(currentUser, 99L, 20L, "consultar una receta"))
			.isInstanceOf(ResponseStatusException.class)
			.hasMessageContaining("No puedes consultar una receta que no te pertenece");
	}
}
