package com.medical.medical_manager.service;

import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.service.portal.AppointmentPortalService;
import com.medical.medical_manager.dto.AppointmentDto;
import com.medical.medical_manager.dto.CreateAppointmentRequest;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentPortalServiceUnitTest {

	@Mock
	private AppointmentRepository appointmentRepository;

	@Mock
	private PortalCommonService commonService;

	@Mock
	private PortalMapper mapper;

	@InjectMocks
	private AppointmentPortalService appointmentPortalService;

	@Test
	void shouldRequestAppointmentWhenPatientSelectsAvailableSlot() {
		UserAccount patientUser = ServiceTestFixtures.user(1L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestFixtures.patient(10L, patientUser);
		Professional professional = ServiceTestFixtures.professional(
			20L,
			ServiceTestFixtures.user(2L, "doctor", "Doctor", Role.PROFESSIONAL)
		);
		LocalDateTime scheduledAt = LocalDateTime.now().plusDays(5).withHour(9).withMinute(0).withSecond(0).withNano(0);
		AppointmentDto expectedDto = new AppointmentDto(99L, 10L, "Paciente", "Doctor", scheduledAt, "SCHEDULED", "Revision", null);

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(commonService.findProfessionalById(20L)).thenReturn(professional);
		when(appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualAndScheduledAtLessThanOrderByScheduledAtAsc(
			any(), any(), any(), any()
		)).thenReturn(List.of());
		when(appointmentRepository.findByProfessionalIdAndStatusAndScheduledAtBetweenOrderByScheduledAtAsc(
			any(), any(), any(), any()
		)).thenReturn(List.of());
		when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(mapper.toAppointmentDto(any(Appointment.class))).thenReturn(expectedDto);

		AppointmentDto result = appointmentPortalService.requestAppointment(
			"patient",
			new CreateAppointmentRequest(20L, scheduledAt, " Revision ", "   ")
		);

		assertThat(result).isEqualTo(expectedDto);
		ArgumentCaptor<Appointment> captor = ArgumentCaptor.forClass(Appointment.class);
		verify(appointmentRepository).save(captor.capture());
		Appointment saved = captor.getValue();
		assertThat(saved.getPatient()).isEqualTo(patient);
		assertThat(saved.getProfessional()).isEqualTo(professional);
		assertThat(saved.getReason()).isEqualTo("Revision");
		assertThat(saved.getNotes()).isNull();
		assertThat(saved.getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
	}

	@Test
	void shouldRejectAppointmentWhenSlotOverlapsExistingAppointment() {
		UserAccount patientUser = ServiceTestFixtures.user(1L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestFixtures.patient(10L, patientUser);
		Professional professional = ServiceTestFixtures.professional(
			20L,
			ServiceTestFixtures.user(2L, "doctor", "Doctor", Role.PROFESSIONAL)
		);
		LocalDateTime scheduledAt = LocalDateTime.now().plusDays(5).withHour(9).withMinute(0).withSecond(0).withNano(0);
		Appointment existing = new Appointment();
		existing.setScheduledAt(scheduledAt);

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(commonService.findProfessionalById(20L)).thenReturn(professional);
		when(appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualAndScheduledAtLessThanOrderByScheduledAtAsc(
			any(), any(), any(), any()
		)).thenReturn(List.of());
		when(appointmentRepository.findByProfessionalIdAndStatusAndScheduledAtBetweenOrderByScheduledAtAsc(
			any(), any(), any(), any()
		)).thenReturn(List.of(existing));

		assertThatThrownBy(() -> appointmentPortalService.requestAppointment(
			"patient",
			new CreateAppointmentRequest(20L, scheduledAt, "Revision", null)
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("El profesional ya tiene una cita activa");
	}

	@Test
	void shouldRejectAppointmentWhenPatientAlreadyHasPendingAppointmentThatDay() {
		UserAccount patientUser = ServiceTestFixtures.user(1L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestFixtures.patient(10L, patientUser);
		Professional professional = ServiceTestFixtures.professional(
			20L,
			ServiceTestFixtures.user(2L, "doctor", "Doctor", Role.PROFESSIONAL)
		);
		LocalDateTime scheduledAt = LocalDateTime.now().plusDays(5).withHour(10).withMinute(0).withSecond(0).withNano(0);
		Appointment existing = new Appointment();
		existing.setScheduledAt(scheduledAt.withHour(9));

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(commonService.findProfessionalById(20L)).thenReturn(professional);
		when(appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualAndScheduledAtLessThanOrderByScheduledAtAsc(
			any(), any(), any(), any()
		)).thenReturn(List.of(existing));

		assertThatThrownBy(() -> appointmentPortalService.requestAppointment(
			"patient",
			new CreateAppointmentRequest(20L, scheduledAt, "Revision", null)
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("No puedes tener más de una cita activa el mismo día");
	}

	@Test
	void shouldRejectAvailableSlotsWhenPatientAlreadyHasPendingAppointmentThatDay() {
		UserAccount patientUser = ServiceTestFixtures.user(1L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestFixtures.patient(10L, patientUser);
		Professional professional = ServiceTestFixtures.professional(
			20L,
			ServiceTestFixtures.user(2L, "doctor", "Doctor", Role.PROFESSIONAL)
		);
		LocalDate date = LocalDate.now().plusDays(5);
		Appointment existing = new Appointment();
		existing.setScheduledAt(date.atTime(9, 0));

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(commonService.findProfessionalById(20L)).thenReturn(professional);
		when(appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualAndScheduledAtLessThanOrderByScheduledAtAsc(
			any(), any(), any(), any()
		)).thenReturn(List.of(existing));

		assertThatThrownBy(() -> appointmentPortalService.getAvailableAppointmentSlots("patient", 20L, date))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("No puedes tener más de una cita activa el mismo día");
	}
}
