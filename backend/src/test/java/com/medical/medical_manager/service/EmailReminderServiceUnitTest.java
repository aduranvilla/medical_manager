package com.medical.medical_manager.service;

import com.medical.medical_manager.service.notification.EmailReminderService;
import com.medical.medical_manager.model.EmailReminderLog;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.EmailReminderLogRepository;
import com.medical.medical_manager.repository.MessageRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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
	void shouldNotCheckRepositoriesWhenEmailRemindersAreDisabled() {
		EmailReminderService service = reminderService(false);

		service.sendUnreadMessageReminders();

		verifyNoInteractions(userAccountRepository, messageRepository, mailSender, emailReminderLogRepository);
	}

	@Test
	void shouldSendUnreadMessageReminderAndSaveLog() {
		EmailReminderService service = reminderService(true);
		UserAccount patient = ServiceTestFixtures.user(10L, "patient", "Paciente", Role.PATIENT);
		when(userAccountRepository.findByEnabledTrueOrderByFullNameAsc()).thenReturn(List.of(patient));
		when(messageRepository.countByRecipientUserIdAndReadAtIsNull(10L)).thenReturn(2L);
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
	void shouldNotSendUnreadMessageReminderWhenLogAlreadyExists() {
		EmailReminderService service = reminderService(true);
		UserAccount patient = ServiceTestFixtures.user(10L, "patient", "Paciente", Role.PATIENT);
		when(userAccountRepository.findByEnabledTrueOrderByFullNameAsc()).thenReturn(List.of(patient));
		when(messageRepository.countByRecipientUserIdAndReadAtIsNull(10L)).thenReturn(1L);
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
				new FileSystemResource("missing-logo.png")
		);
	}
}
