package com.medical.medical_manager.service;

import com.medical.medical_manager.service.mail.EmailReminderService;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.EmailReminderLog;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.EmailReminderLogRepository;
import com.medical.medical_manager.repository.MessageRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import com.samskivert.mustache.Mustache;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailReminderServiceUnitTest {

	@Mock
	private AppointmentRepository appointmentRepository;
	@Mock
	private PrescriptionRepository prescriptionRepository;
	@Mock
	private MessageRepository messageRepository;
	@Mock
	private UserAccountRepository userAccountRepository;
	@Mock
	private EmailReminderLogRepository emailReminderLogRepository;
	@Mock
	private JavaMailSender mailSender;

	@Test
	void shouldNotCheckWhenEmailRemindersAreDisabled() {
		EmailReminderService service = reminderService(false);
		service.sendUnreadMessageReminders();
		verifyNoInteractions(userAccountRepository);
		verifyNoInteractions(messageRepository);
		verifyNoInteractions(mailSender);
		verifyNoInteractions(emailReminderLogRepository);
	}

	@Test
	void shouldSendAppointmentConfirmation() {
		EmailReminderService service = reminderService(true);
		UserAccount patientUser = ServiceTestData.user(10L, "patient", "Paciente", Role.PATIENT);
		UserAccount professionalUser = ServiceTestData.user(20L, "doctor", "Doctor", Role.PROFESSIONAL);
		Patient patient = ServiceTestData.patient(30L, patientUser);
		Professional professional = ServiceTestData.professional(40L, professionalUser);
		Appointment appointment = new Appointment();
		appointment.setId(50L);
		appointment.setPatient(patient);
		appointment.setProfessional(professional);
		appointment.setStatus(AppointmentStatus.SCHEDULED);
		appointment.setScheduledAt(LocalDateTime.now().plusDays(3).withHour(9).withMinute(30));
		appointment.setReason("Revision");
		when(emailReminderLogRepository.existsByReminderKey(any())).thenReturn(false);
		when(mailSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));

		service.sendAppointmentConfirmation(
			appointment.getId(),
			patientUser.getFullName(),
			patientUser.getEmail(),
			professionalUser.getFullName(),
			appointment.getScheduledAt(),
			appointment.getReason()
		);

		verify(mailSender).send(any(MimeMessage.class));
		ArgumentCaptor<EmailReminderLog> logCaptor = ArgumentCaptor.forClass(EmailReminderLog.class);
		verify(emailReminderLogRepository).save(logCaptor.capture());
		EmailReminderLog savedLog = logCaptor.getValue();
		assertThat(savedLog.getType()).isEqualTo("APPOINTMENT_CONFIRMATION");
		assertThat(savedLog.getRecipientEmail()).isEqualTo(patientUser.getEmail());
		assertThat(savedLog.getSubject()).isEqualTo("Confirmacion de cita medica");
		assertThat(savedLog.getReminderKey()).isEqualTo("APPOINTMENT_CONFIRMATION:50");
	}

	@Test
	void shouldSendAppointmentReminder() {
		EmailReminderService service = reminderService(true);
		UserAccount patientUser = ServiceTestData.user(10L, "patient", "Paciente", Role.PATIENT);
		UserAccount professionalUser = ServiceTestData.user(20L, "doctor", "Doctor", Role.PROFESSIONAL);
		Patient patient = ServiceTestData.patient(30L, patientUser);
		Professional professional = ServiceTestData.professional(40L, professionalUser);
		Appointment appointment = new Appointment();
		appointment.setId(50L);
		appointment.setPatient(patient);
		appointment.setProfessional(professional);
		appointment.setStatus(AppointmentStatus.SCHEDULED);
		appointment.setScheduledAt(LocalDateTime.now().plusHours(2));
		appointment.setReason("Revision");
		when(appointmentRepository.findAppointmentsByStatusInDateRange(
			eq(AppointmentStatus.SCHEDULED),
			any(LocalDateTime.class),
			any(LocalDateTime.class)
		)).thenReturn(List.of(appointment));
		when(emailReminderLogRepository.existsByReminderKey(any())).thenReturn(false);
		when(mailSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));

		service.sendAppointmentReminders();

		verify(mailSender).send(any(MimeMessage.class));
		ArgumentCaptor<EmailReminderLog> logCaptor = ArgumentCaptor.forClass(EmailReminderLog.class);
		verify(emailReminderLogRepository).save(logCaptor.capture());
		EmailReminderLog savedLog = logCaptor.getValue();
		assertThat(savedLog.getType()).isEqualTo("APPOINTMENT");
		assertThat(savedLog.getRecipientEmail()).isEqualTo(patientUser.getEmail());
		assertThat(savedLog.getSubject()).isEqualTo("Recordatorio de cita medica");
		assertThat(savedLog.getReminderKey()).isEqualTo("APPOINTMENT:50");
	}

	@Test
	void shouldNotSendAppointmentReminderWhenLogAlreadyExists() {
		EmailReminderService service = reminderService(true);
		UserAccount patientUser = ServiceTestData.user(10L, "patient", "Paciente", Role.PATIENT);
		UserAccount professionalUser = ServiceTestData.user(20L, "doctor", "Doctor", Role.PROFESSIONAL);
		Patient patient = ServiceTestData.patient(30L, patientUser);
		Professional professional = ServiceTestData.professional(40L, professionalUser);
		Appointment appointment = new Appointment();
		appointment.setId(50L);
		appointment.setPatient(patient);
		appointment.setProfessional(professional);
		appointment.setStatus(AppointmentStatus.SCHEDULED);
		appointment.setScheduledAt(LocalDateTime.now().plusHours(2));
		appointment.setReason("Revision");
		when(appointmentRepository.findAppointmentsByStatusInDateRange(
			eq(AppointmentStatus.SCHEDULED),
			any(LocalDateTime.class),
			any(LocalDateTime.class)
		)).thenReturn(List.of(appointment));
		when(emailReminderLogRepository.existsByReminderKey(any())).thenReturn(true);

		service.sendAppointmentReminders();

		verify(mailSender, never()).send(any(MimeMessage.class));
		verify(emailReminderLogRepository, never()).save(any(EmailReminderLog.class));
	}

	@Test
	void shouldSendPrescriptionExpirationReminder() {
		EmailReminderService service = reminderService(true);
		UserAccount patientUser = ServiceTestData.user(10L, "patient", "Paciente", Role.PATIENT);
		UserAccount professionalUser = ServiceTestData.user(20L, "doctor", "Doctor", Role.PROFESSIONAL);
		Patient patient = ServiceTestData.patient(30L, patientUser);
		Professional professional = ServiceTestData.professional(40L, professionalUser);
		Prescription prescription = new Prescription();
		prescription.setId(60L);
		prescription.setPatient(patient);
		prescription.setProfessional(professional);
		prescription.setMedication("Ibuprofeno");
		prescription.setDosage("600 mg");
		prescription.setInstructions("Cada 8 horas");
		prescription.setExpiresAt(LocalDate.now().plusDays(1));
		when(prescriptionRepository.findActivePrescriptionsExpiringOn(any(LocalDate.class))).thenReturn(List.of(prescription));
		when(emailReminderLogRepository.existsByReminderKey(any())).thenReturn(false);
		when(mailSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));

		service.sendPrescriptionExpirationReminders();

		verify(mailSender).send(any(MimeMessage.class));
		ArgumentCaptor<EmailReminderLog> logCaptor = ArgumentCaptor.forClass(EmailReminderLog.class);
		verify(emailReminderLogRepository).save(logCaptor.capture());
		EmailReminderLog savedLog = logCaptor.getValue();
		assertThat(savedLog.getType()).isEqualTo("PRESCRIPTION");
		assertThat(savedLog.getRecipientEmail()).isEqualTo(patientUser.getEmail());
		assertThat(savedLog.getSubject()).isEqualTo("Recordatorio de caducidad de receta");
		assertThat(savedLog.getReminderKey()).isEqualTo("PRESCRIPTION:60");
	}

	@Test
	void shouldNotSendPrescriptionReminderWhenLogAlreadyExists() {
		EmailReminderService service = reminderService(true);
		UserAccount patientUser = ServiceTestData.user(10L, "patient", "Paciente", Role.PATIENT);
		UserAccount professionalUser = ServiceTestData.user(20L, "doctor", "Doctor", Role.PROFESSIONAL);
		Patient patient = ServiceTestData.patient(30L, patientUser);
		Professional professional = ServiceTestData.professional(40L, professionalUser);
		Prescription prescription = new Prescription();
		prescription.setId(60L);
		prescription.setPatient(patient);
		prescription.setProfessional(professional);
		prescription.setMedication("Ibuprofeno");
		prescription.setDosage("600 mg");
		prescription.setInstructions("Cada 8 horas");
		prescription.setExpiresAt(LocalDate.now().plusDays(1));
		when(prescriptionRepository.findActivePrescriptionsExpiringOn(any(LocalDate.class))).thenReturn(List.of(prescription));
		when(emailReminderLogRepository.existsByReminderKey(any())).thenReturn(true);

		service.sendPrescriptionExpirationReminders();

		verify(mailSender, never()).send(any(MimeMessage.class));
		verify(emailReminderLogRepository, never()).save(any(EmailReminderLog.class));
	}

	@Test
	void shouldSendUnreadMessageReminder() {
		EmailReminderService service = reminderService(true);
		UserAccount patient = ServiceTestData.user(10L, "patient", "Paciente", Role.PATIENT);
		when(userAccountRepository.findByEnabledTrueOrderByFullNameAsc()).thenReturn(List.of(patient));
		when(messageRepository.countUnreadMessagesForRecipient(10L)).thenReturn(2L);
		when(emailReminderLogRepository.existsByReminderKey(any())).thenReturn(false);
		when(mailSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));

		service.sendUnreadMessageReminders();

		verify(mailSender).send(any(MimeMessage.class));
		ArgumentCaptor<EmailReminderLog> logCaptor = ArgumentCaptor.forClass(EmailReminderLog.class);
		verify(emailReminderLogRepository).save(logCaptor.capture());
		EmailReminderLog savedLog = logCaptor.getValue();
		assertThat(savedLog.getType()).isEqualTo("UNREAD_MESSAGES");
		assertThat(savedLog.getRecipientEmail()).isEqualTo(patient.getEmail());
		assertThat(savedLog.getSubject()).isEqualTo("Tienes mensajes pendientes de leer");
		assertThat(savedLog.getReminderKey()).startsWith("UNREAD_MESSAGES:10:");
	}

	@Test
	void shouldNotSendMessageReminderWhenLogAlreadyExists() {
		EmailReminderService service = reminderService(true);
		UserAccount patient = ServiceTestData.user(10L, "patient", "Paciente", Role.PATIENT);
		when(userAccountRepository.findByEnabledTrueOrderByFullNameAsc()).thenReturn(List.of(patient));
		when(messageRepository.countUnreadMessagesForRecipient(10L)).thenReturn(1L);
		when(emailReminderLogRepository.existsByReminderKey(any())).thenReturn(true);

		service.sendUnreadMessageReminders();

		verify(mailSender, never()).send(any(MimeMessage.class));
		verify(emailReminderLogRepository, never()).save(any(EmailReminderLog.class));
	}

	private EmailReminderService reminderService(boolean enabled) {
		return new EmailReminderService(
			appointmentRepository,
			prescriptionRepository,
			messageRepository,
			userAccountRepository,
			emailReminderLogRepository,
			mailSender,
			"no-reply@medical-manager.local",
			enabled,
			new FileSystemResource("missing-logo.png"),
			new DefaultResourceLoader(),
			Mustache.compiler()
		);
	}
}
