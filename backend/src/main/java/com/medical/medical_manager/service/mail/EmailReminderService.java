package com.medical.medical_manager.service.mail;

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
import com.samskivert.mustache.Mustache;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class EmailReminderService {
	private static final Logger LOGGER = LoggerFactory.getLogger(EmailReminderService.class);
	private static final String TEMPLATE_LOCATION = "classpath:/templates/email/mail-remainder.html";
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
	private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
	private static final int APPOINTMENT_REMINDER_HOURS = 2;
	private static final int APPOINTMENT_PLUS_MINUTES = 5;
	private static final String TIME_ZONE = "Europe/Madrid";
	private static final String APPOINTMENT_TYPE = "APPOINTMENT";
	private static final String APPOINTMENT_CONFIRMATION_TYPE = "APPOINTMENT_CONFIRMATION";
	private static final String PRESCRIPTION_TYPE = "PRESCRIPTION";
	private static final String UNREAD_MESSAGES_TYPE = "UNREAD_MESSAGES";
	private static final String APPOINTMENT_CRON = "0 */5 * * * *";
	private static final String PRESCRIPTION_CRON = "0 0 10 * * *";
	private static final String UNREAD_MESSAGES_CRON = "0 0 20 * * *";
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
	private final ResourceLoader resourceLoader;
	private final Mustache.Compiler mustacheCompiler;

	public EmailReminderService(
		AppointmentRepository appointmentRepository,
		PrescriptionRepository prescriptionRepository,
		MessageRepository messageRepository,
		UserAccountRepository userAccountRepository,
		EmailReminderLogRepository emailReminderLogRepository,
		JavaMailSender mailSender,
		@Value("${medical-manager.reminders.email.from:${spring.mail.username:no-reply@medical-manager.local}}") String fromAddress,
		@Value("${medical-manager.reminders.email.enabled:true}") boolean enabled,
		@Value("${medical-manager.frontend.logo-location:file:../frontend/static/img/logo.png}") Resource logoResource,
		ResourceLoader resourceLoader,
		Mustache.Compiler mustacheCompiler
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
		this.resourceLoader = resourceLoader;
		this.mustacheCompiler = mustacheCompiler;
	}

	@Transactional
	@Async
	public void sendAppointmentConfirmation(
		Long appointmentId,
		String patientName,
		String patientEmail,
		String professionalName,
		LocalDateTime scheduledAt,
		String reason
	) {
		if (!enabled) {
			return;
		}
		try {
			sendAppointmentEmail(
				appointmentId,
				patientName,
				patientEmail,
				professionalName,
				scheduledAt,
				reason,
				APPOINTMENT_CONFIRMATION_TYPE,
				"Confirmacion de cita medica",
				"Su cita medica ha sido confirmada correctamente."
			);
		} catch (IllegalStateException exception) {
			LOGGER.warn("No se pudo enviar el email de confirmacion de cita {} a {}", appointmentId, patientEmail, exception);
		}
	}

	@Transactional
	@Scheduled(cron = APPOINTMENT_CRON, zone = TIME_ZONE)
	public void sendAppointmentReminders() {
		if (!enabled) {
			return;
		}

		LocalDateTime start = LocalDateTime.now().plusHours(APPOINTMENT_REMINDER_HOURS);
		LocalDateTime end = start.plusMinutes(APPOINTMENT_PLUS_MINUTES);
		List<Appointment> appointments = appointmentRepository.findAppointmentsByStatusInDateRange(
			AppointmentStatus.SCHEDULED,
			start,
			end
		);

		for (Appointment appointment : appointments) {
			UserAccount patientUser = appointment.getPatient().getUserAccount();
			sendAppointmentEmail(
				appointment.getId(),
				patientUser.getFullName(),
				patientUser.getEmail(),
				appointment.getProfessional().getUserAccount().getFullName(),
				appointment.getScheduledAt(),
				appointment.getReason(),
				APPOINTMENT_TYPE,
				"Recordatorio de cita medica",
				"Le recordamos que tiene una cita medica dentro de 2 horas."
			);
		}
	}

	@Transactional
	@Scheduled(cron = PRESCRIPTION_CRON, zone = TIME_ZONE)
	public void sendPrescriptionExpirationReminders() {
		if (!enabled) {
			return;
		}

		LocalDate tomorrow = LocalDate.now().plusDays(1);
		List<Prescription> prescriptions = prescriptionRepository.findActivePrescriptionsExpiringOn(tomorrow);
		for (Prescription prescription : prescriptions) {
			UserAccount patientUser = prescription.getPatient().getUserAccount();
			String subject = "Recordatorio de caducidad de receta";
			String body = buildBody(
				patientUser.getFullName(),
				"Le recordamos que tiene una receta activa que caduca manana.",
				List.of(
					"Medicamento: " + prescription.getMedication(),
					"Dosis: " + prescription.getDosage(),
					"Caducidad: " + prescription.getExpiresAt().format(DATE_FORMATTER),
					"Profesional: " + prescription.getProfessional().getUserAccount().getFullName()
				),
				null
			);
			sendUniqueReminder(reminderKey(PRESCRIPTION_TYPE, prescription.getId()), PRESCRIPTION_TYPE, patientUser.getEmail(), subject, body);
		}
	}

	@Transactional
	@Scheduled(cron = UNREAD_MESSAGES_CRON, zone = TIME_ZONE)
	public void sendUnreadMessageReminders() {
		if (!enabled) {
			return;
		}

		LocalDate today = LocalDate.now();
		for (UserAccount user : userAccountRepository.findByEnabledTrueOrderByFullNameAsc()) {
			long unreadCount = messageRepository.countUnreadMessagesForRecipient(user.getId());
			if (unreadCount == 0) {
				continue;
			}

			String reminderKey = unreadMessagesReminderKey(user, today);
			String subject = "Tienes mensajes pendientes de leer";
			String body = buildBody(
				user.getFullName(),
				"Tiene " + unreadCount + " mensaje(s) pendiente(s) de leer en su portal medico.",
				List.of(),
				"Acceda a la seccion de mensajeria para revisarlos."
			);
			sendUniqueReminder(reminderKey, UNREAD_MESSAGES_TYPE, user.getEmail(), subject, body);
		}
	}

	private void sendAppointmentEmail(
		Long appointmentId,
		String patientName,
		String patientEmail,
		String professionalName,
		LocalDateTime scheduledAt,
		String reason,
		String type,
		String subject,
		String intro
	) {
		String body = buildBody(
			patientName,
			intro,
			List.of(
				"Profesional: " + professionalName,
				"Fecha: " + scheduledAt.format(DATE_FORMATTER),
				"Hora: " + scheduledAt.format(TIME_FORMATTER),
				"Motivo: " + reason
			),
			null
		);
		sendUniqueReminder(reminderKey(type, appointmentId), type, patientEmail, subject, body);
	}

	private void sendUniqueReminder(String reminderKey, String type, String recipientEmail, String subject, String body) {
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

	private String buildBody(String recipientName, String intro, List<String> details, String extraLine) {
		StringBuilder body = new StringBuilder();
		body.append("Hola ").append(recipientName).append(",\n\n");
		body.append(intro).append("\n\n");
		for (String detail : details) {
			body.append(detail).append("\n");
		}
		if (!details.isEmpty()) {
			body.append("\n");
		}
		if (extraLine != null) {
			body.append(extraLine).append("\n\n");
		}
		body.append("Un saludo.\n");
		return body.toString();
	}

	private String reminderKey(String type, Long id) {
		return type + ":" + id;
	}

	private String unreadMessagesReminderKey(UserAccount user, LocalDate date) {
		return UNREAD_MESSAGES_TYPE + ":" + user.getId() + ":" + date;
	}

	private void sendEmail(String recipientEmail, String subject, String body) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
			helper.setFrom(fromAddress);
			helper.setTo(recipientEmail);
			helper.setSubject(subject);
			boolean includeLogo = logoResource.exists();
			helper.setText(renderTemplate(Map.of(
				"body", body,
				"includeLogo", includeLogo,
				"logoContentId", LOGO_CONTENT_ID
			)), true);
			if (includeLogo) {
				helper.addInline(LOGO_CONTENT_ID, logoResource);
			}
			mailSender.send(message);
		} catch (Exception exception) {
			throw new IllegalStateException("No se pudo enviar el recordatorio por email", exception);
		}
	}

	private String renderTemplate(Map<String, Object> model) {
		Resource template = resourceLoader.getResource(TEMPLATE_LOCATION);
		try {
			String source = template.getContentAsString(StandardCharsets.UTF_8);
			return mustacheCompiler.compile(source).execute(model);
		} catch (IOException exception) {
			throw new IllegalStateException("No se pudo leer la plantilla del email", exception);
		}
	}
}
