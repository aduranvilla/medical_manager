package com.medical.medical_manager.service.notification;

import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.EmailReminderLog;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.EmailReminderLogRepository;
import com.medical.medical_manager.repository.MessageRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class EmailReminderService {
	private static final Logger LOGGER = LoggerFactory.getLogger(EmailReminderService.class);
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
	private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
	private static final int APPOINTMENT_REMINDER_HOURS = 2;
	private static final int APPOINTMENT_LOOKAHEAD_MINUTES = 5;
	private static final String MADRID_TIME_ZONE = "Europe/Madrid";
	private static final String APPOINTMENT_REMINDER_TYPE = "APPOINTMENT";
	private static final String PRESCRIPTION_REMINDER_TYPE = "PRESCRIPTION";
	private static final String UNREAD_MESSAGES_REMINDER_TYPE = "UNREAD_MESSAGES";
	private static final String APPOINTMENT_REMINDER_CRON = "0 */5 * * * *";
	private static final String PRESCRIPTION_REMINDER_CRON = "0 0 10 * * *";
	private static final String UNREAD_MESSAGES_REMINDER_CRON = "0 0 20 * * *";
	private static final String LOGO_CONTENT_ID = "medicalManagerLogo";
	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final MessageRepository messageRepository;
	private final UserAccountRepository userAccountRepository;
	private final EmailReminderLogRepository emailReminderLogRepository;
	private final JavaMailSender mailSender;
	private final String fromAddress;
	private final boolean enabled;
	private final Resource logoResource;

	public EmailReminderService(
			AppointmentRepository appointmentRepository,
			PrescriptionRepository prescriptionRepository,
			MessageRepository messageRepository,
			UserAccountRepository userAccountRepository,
			EmailReminderLogRepository emailReminderLogRepository,
			JavaMailSender mailSender,
			@Value("${medical-manager.reminders.email.from:${spring.mail.username:no-reply@medical-manager.local}}") String fromAddress,
			@Value("${medical-manager.reminders.email.enabled:true}") boolean enabled,
			@Value("${medical-manager.frontend.logo-location:file:../frontend/static/img/logo.png}") Resource logoResource
	) {
		this.appointmentRepository = appointmentRepository;
		this.prescriptionRepository = prescriptionRepository;
		this.messageRepository = messageRepository;
		this.userAccountRepository = userAccountRepository;
		this.emailReminderLogRepository = emailReminderLogRepository;
		this.mailSender = mailSender;
		this.fromAddress = fromAddress;
		this.enabled = enabled;
		this.logoResource = logoResource;
	}

	@Transactional
	@Scheduled(cron = APPOINTMENT_REMINDER_CRON, zone = MADRID_TIME_ZONE)
	public void sendAppointmentReminders() {
		if (!enabled) {
			return;
		}

		LocalDateTime start = LocalDateTime.now().plusHours(APPOINTMENT_REMINDER_HOURS);
		LocalDateTime end = start.plusMinutes(APPOINTMENT_LOOKAHEAD_MINUTES);
		List<Appointment> appointments = appointmentRepository.findByStatusAndScheduledAtBetweenOrderByScheduledAtAsc(
				AppointmentStatus.SCHEDULED,
				start,
				end
		);

		for (Appointment appointment : appointments) {
			UserAccount patientUser = appointment.getPatient().getUserAccount();
			String reminderKey = appointmentReminderKey(appointment);
			String subject = "Recordatorio de cita medica";
			String body = """
					Hola %s,

					Le recordamos que tiene una cita medica dentro de 2 horas.

					Profesional: %s
					Fecha: %s
					Hora: %s
					Motivo: %s

					Un saludo.
					""".formatted(
					patientUser.getFullName(),
					appointment.getProfessional().getUserAccount().getFullName(),
					appointment.getScheduledAt().format(DATE_FORMATTER),
					appointment.getScheduledAt().format(TIME_FORMATTER),
					appointment.getReason()
			);
			sendOnce(reminderKey, APPOINTMENT_REMINDER_TYPE, patientUser.getEmail(), subject, body);
		}
	}

	@Transactional
	@Scheduled(cron = PRESCRIPTION_REMINDER_CRON, zone = MADRID_TIME_ZONE)
	public void sendPrescriptionExpirationReminders() {
		if (!enabled) {
			return;
		}

		LocalDate tomorrow = LocalDate.now().plusDays(1);
		List<Prescription> prescriptions = prescriptionRepository.findByActiveTrueAndExpiresAtOrderByIssuedAtAsc(tomorrow);
		for (Prescription prescription : prescriptions) {
			UserAccount patientUser = prescription.getPatient().getUserAccount();
			String reminderKey = prescriptionReminderKey(prescription);
			String subject = "Recordatorio de caducidad de receta";
			String body = """
					Hola %s,

					Le recordamos que tiene una receta activa que caduca manana.

					Medicamento: %s
					Dosis: %s
					Caducidad: %s
					Profesional: %s

					Un saludo.
					""".formatted(
					patientUser.getFullName(),
					prescription.getMedication(),
					prescription.getDosage(),
					prescription.getExpiresAt().format(DATE_FORMATTER),
					prescription.getProfessional().getUserAccount().getFullName()
			);
			sendOnce(reminderKey, PRESCRIPTION_REMINDER_TYPE, patientUser.getEmail(), subject, body);
		}
	}

	@Transactional
	@Scheduled(cron = UNREAD_MESSAGES_REMINDER_CRON, zone = MADRID_TIME_ZONE)
	public void sendUnreadMessageReminders() {
		if (!enabled) {
			return;
		}

		LocalDate today = LocalDate.now();
		for (UserAccount user : userAccountRepository.findByEnabledTrueOrderByFullNameAsc()) {
			long unreadCount = messageRepository.countByRecipientUserIdAndReadAtIsNull(user.getId());
			if (unreadCount == 0) {
				continue;
			}

			String reminderKey = unreadMessagesReminderKey(user, today);
			String subject = "Tienes mensajes pendientes de leer";
			String body = """
					Hola %s,

					Tiene %d mensaje(s) pendiente(s) de leer en su portal medico.

					Acceda a la seccion de mensajeria para revisarlos.

					Un saludo.
					""".formatted(user.getFullName(), unreadCount);
			sendOnce(reminderKey, UNREAD_MESSAGES_REMINDER_TYPE, user.getEmail(), subject, body);
		}
	}

	private void sendOnce(String reminderKey, String type, String recipientEmail, String subject, String body) {
		if (emailReminderLogRepository.existsByReminderKey(reminderKey)) {
			return;
		}

		sendEmail(recipientEmail, subject, body);

		EmailReminderLog log = new EmailReminderLog();
		log.setReminderKey(reminderKey);
		log.setType(type);
		log.setRecipientEmail(recipientEmail);
		log.setSubject(subject);
		log.setSentAt(LocalDateTime.now());
		emailReminderLogRepository.save(log);
	}

	private String appointmentReminderKey(Appointment appointment) {
		return APPOINTMENT_REMINDER_TYPE + ":" + appointment.getId();
	}

	private String prescriptionReminderKey(Prescription prescription) {
		return PRESCRIPTION_REMINDER_TYPE + ":" + prescription.getId();
	}

	private String unreadMessagesReminderKey(UserAccount user, LocalDate date) {
		return UNREAD_MESSAGES_REMINDER_TYPE + ":" + user.getId() + ":" + date;
	}

	private void sendEmail(String recipientEmail, String subject, String body) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
			helper.setFrom(fromAddress);
			helper.setTo(recipientEmail);
			helper.setSubject(subject);
			helper.setText(toHtmlEmail(body, logoResource.exists()), true);
			if (logoResource.exists()) {
				helper.addInline(LOGO_CONTENT_ID, logoResource);
			}
			mailSender.send(message);
		} catch (Exception exception) {
			LOGGER.warn("Could not send the email reminder to {}", recipientEmail, exception);
			throw new IllegalStateException("Could not send the email reminder", exception);
		}
	}

	private String toHtmlEmail(String body, boolean includeLogo) {
		String logoHtml = includeLogo
				? "<img src=\"cid:" + LOGO_CONTENT_ID + "\" alt=\"Medical Manager\" style=\"width:96px;height:auto;margin-bottom:20px;\">"
				: "";
		return """
				<!doctype html>
				<html lang="es">
				<body style="margin:0;padding:0;background:#f4f7fb;font-family:Arial,sans-serif;color:#1f2937;">
					<table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background:#f4f7fb;padding:24px 0;">
						<tr>
							<td align="center">
								<table role="presentation" width="600" cellspacing="0" cellpadding="0" style="max-width:600px;width:100%%;background:#ffffff;border-radius:8px;padding:28px;border:1px solid #e5e7eb;">
									<tr>
										<td>
											%s
											<div style="font-size:15px;line-height:1.6;white-space:pre-line;">%s</div>
										</td>
									</tr>
								</table>
							</td>
						</tr>
					</table>
				</body>
				</html>
				""".formatted(logoHtml, escapeHtml(body));
	}

	private String escapeHtml(String text) {
		return (text == null ? "" : text)
				.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;")
				.replace("\"", "&quot;");
	}
}
