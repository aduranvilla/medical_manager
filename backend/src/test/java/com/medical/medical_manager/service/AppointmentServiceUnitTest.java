package com.medical.medical_manager.service;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.service.appointment.AppointmentService;
import com.medical.medical_manager.service.mail.EmailReminderService;
import com.medical.medical_manager.dto.appointment.AppointmentDto;
import com.medical.medical_manager.dto.appointment.CreateAppointmentRequest;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceUnitTest {

	@Mock
	private AppointmentRepository appointmentRepository;
	@Mock
	private CommonService commonService;
	@Mock
	private PortalMapper mapper;
	@Mock
	private EmailReminderService emailReminderService;

	@InjectMocks
	private AppointmentService appointmentService;

	@Test
	void shouldRequestAppointment() {
		UserAccount patientUser = ServiceTestData.user(1L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestData.patient(10L, patientUser);
		Professional professional = ServiceTestData.professional(20L, ServiceTestData.user(2L, "doctor", "Doctor", Role.PROFESSIONAL));
		LocalDateTime scheduledAt = LocalDateTime.now().plusDays(5).withHour(9).withMinute(0).withSecond(0).withNano(0);
		AppointmentDto expected = new AppointmentDto(99L, 10L, "Paciente", "Doctor", scheduledAt, "SCHEDULED", "Revision", null);

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(commonService.findProfessionalById(20L)).thenReturn(professional);
		when(appointmentRepository.findPatientAppointmentsInRange(any(), any(), any(), any())).thenReturn(List.of());
		when(appointmentRepository.findProfessionalAppointmentsInRange(any(), any(), any(), any())).thenReturn(List.of());
		when(appointmentRepository.save(any(Appointment.class))).thenAnswer(saveCall -> {
			Appointment savedAppointment = saveCall.getArgument(0);
			savedAppointment.setId(99L);
			return savedAppointment;
		});
		when(mapper.mapAppointmentDto(any(Appointment.class))).thenReturn(expected);

		AppointmentDto result = appointmentService.requestAppointment("patient", new CreateAppointmentRequest(20L, scheduledAt, " Revision ", "   "));

		assertThat(result).isEqualTo(expected);
		ArgumentCaptor<Appointment> appointmentCaptor = ArgumentCaptor.forClass(Appointment.class);
		verify(appointmentRepository).save(appointmentCaptor.capture());
		Appointment saved = appointmentCaptor.getValue();
		assertThat(saved.getPatient()).isEqualTo(patient);
		assertThat(saved.getProfessional()).isEqualTo(professional);
		assertThat(saved.getReason()).isEqualTo("Revision");
		assertThat(saved.getNotes()).isNull();
		assertThat(saved.getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
		verify(emailReminderService).sendAppointmentConfirmation(
			eq(99L),
			eq("Paciente"),
			eq(patientUser.getEmail()),
			eq("Doctor"),
			eq(scheduledAt),
			eq("Revision")
		);
	}

	@Test
	void shouldRejectAppointmentWhenSlotIsNotAvailable() {
		UserAccount patientUser = ServiceTestData.user(1L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestData.patient(10L, patientUser);
		Professional professional = ServiceTestData.professional(20L, ServiceTestData.user(2L, "doctor", "Doctor", Role.PROFESSIONAL));
		LocalDateTime scheduledAt = LocalDateTime.now().plusDays(5).withHour(9).withMinute(0).withSecond(0).withNano(0);
		Appointment existing = new Appointment();
		existing.setScheduledAt(scheduledAt);

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(commonService.findProfessionalById(20L)).thenReturn(professional);
		when(appointmentRepository.findPatientAppointmentsInRange(any(), any(), any(), any())).thenReturn(List.of());
		when(appointmentRepository.findProfessionalAppointmentsInRange(any(), any(), any(), any())).thenReturn(List.of(existing));

		assertThatThrownBy(() -> appointmentService.requestAppointment(
			"patient",
			new CreateAppointmentRequest(20L, scheduledAt, "Revision", null)
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("El profesional ya tiene una cita activa");
		verify(emailReminderService, never()).sendAppointmentConfirmation(any(), any(), any(), any(), any(), any());
	}

	@Test
	void shouldRejectAppointmentWhenPatientHasAppointmentThatDay() {
		UserAccount patientUser = ServiceTestData.user(1L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestData.patient(10L, patientUser);
		Professional professional = ServiceTestData.professional(20L, ServiceTestData.user(2L, "doctor", "Doctor", Role.PROFESSIONAL));
		LocalDateTime scheduledAt = LocalDateTime.now().plusDays(5).withHour(10).withMinute(0).withSecond(0).withNano(0);
		Appointment existing = new Appointment();
		existing.setScheduledAt(scheduledAt.withHour(9));

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(commonService.findProfessionalById(20L)).thenReturn(professional);
		when(appointmentRepository.findPatientAppointmentsInRange(any(), any(), any(), any())).thenReturn(List.of(existing));

		assertThatThrownBy(() -> appointmentService.requestAppointment(
			"patient",
			new CreateAppointmentRequest(20L, scheduledAt, "Revision", null)
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("No puedes tener más de una cita activa el mismo día");
		verify(emailReminderService, never()).sendAppointmentConfirmation(any(), any(), any(), any(), any(), any());
	}

	@Test
	void shouldRejectAvailableSlotsWhenPatientHasAppointmentThatDay() {
		UserAccount patientUser = ServiceTestData.user(1L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestData.patient(10L, patientUser);
		Professional professional = ServiceTestData.professional(20L, ServiceTestData.user(2L, "doctor", "Doctor", Role.PROFESSIONAL));
		LocalDate date = LocalDate.now().plusDays(5);
		Appointment existing = new Appointment();
		existing.setScheduledAt(date.atTime(9, 0));

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(commonService.findProfessionalById(20L)).thenReturn(professional);
		when(appointmentRepository.findPatientAppointmentsInRange(any(), any(), any(), any())).thenReturn(List.of(existing));

		assertThatThrownBy(() -> appointmentService.getAvailableAppointmentSlots("patient", 20L, date))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("No puedes tener más de una cita activa el mismo día");
	}
}
