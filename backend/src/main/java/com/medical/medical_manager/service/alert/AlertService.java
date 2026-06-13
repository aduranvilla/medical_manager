package com.medical.medical_manager.service.alert;

import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.dto.alert.AlertDto;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Message;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Vaccine;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.MessageRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AlertService {
	private static final String ALERT_TYPE_MESSAGE = "MENSAJE";
	private static final String ALERT_TYPE_APPOINTMENT = "CITA";
	private static final String ALERT_TYPE_PRESCRIPTION = "RECETA";
	private static final String ALERT_TYPE_CANCELED = "CANCELADA";
	private static final String ALERT_TYPE_TEST = "PRUEBA";
	private static final String ALERT_TYPE_REPORT = "INFORME";
	private static final String ALERT_TYPE_VACCINE = "VACUNA";
	private static final int PRESCRIPTION_EXPIRING_DAYS = 10;
	private static final int RECENT_ALERT_DAYS = 10;
	private static final int NEXT_DOSE_ALERT_DAYS = 10;

	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final MessageRepository messageRepository;
	private final VaccineRepository vaccineRepository;
	private final CommonService commonService;

	AlertService(
		AppointmentRepository appointmentRepository,
		PrescriptionRepository prescriptionRepository,
		MedicalReportRepository medicalReportRepository,
		MedicalTestRepository medicalTestRepository,
		MessageRepository messageRepository,
		VaccineRepository vaccineRepository,
		CommonService commonService
	) {
		this.appointmentRepository = appointmentRepository;
		this.prescriptionRepository = prescriptionRepository;
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.messageRepository = messageRepository;
		this.vaccineRepository = vaccineRepository;
		this.commonService = commonService;
	}

	public List<AlertDto> getPatientAlerts(String username) {
		UserAccount user = commonService.findUser(username);
		if (user.getRole() == Role.PATIENT) {
			return getAlerts(username);
		}
		return List.of();
	}

	private List<AlertDto> getAlerts(String username) {
		Patient patient = commonService.findPatient(username);
		Long patientId = patient.getId();
		LocalDate today = LocalDate.now();
		LocalDateTime now = LocalDateTime.now();
		List<AlertDto> alerts = new ArrayList<>();

		addPatientAppointmentAlerts(alerts, patientId, today, now);
		addPatientPrescriptionAlerts(alerts, patientId, today);
		addPatientMessageAlerts(alerts, patient);
		addPatientClinicalAlerts(alerts, patientId, today, now);
		sortAlerts(alerts);
		return alerts;
	}

	private void addPatientAppointmentAlerts(List<AlertDto> alerts, Long patientId, LocalDate today, LocalDateTime now) {
		List<Appointment> scheduledAppointments =
			appointmentRepository.findUpcomingPatientAppointments(
				patientId,
				AppointmentStatus.SCHEDULED,
				now
			);
		for (Appointment appointment : scheduledAppointments) {
			alerts.add(new AlertDto(
				ALERT_TYPE_APPOINTMENT,
				"Cita programada",
				appointment.getReason(),
				appointment.getProfessional().getUserAccount().getFullName(),
				null,
				appointment.getScheduledAt(),
				"INFO"
			));
		}

		List<Appointment> canceledAppointments =
			appointmentRepository.findUpcomingPatientAppointments(
				patientId,
				AppointmentStatus.CANCELED,
				today.atStartOfDay()
			);
		for (Appointment appointment : canceledAppointments) {
			alerts.add(new AlertDto(
				ALERT_TYPE_CANCELED,
				"Cita cancelada",
				appointment.getReason(),
				appointment.getProfessional().getUserAccount().getFullName(),
				null,
				appointment.getScheduledAt(),
				"DANGER"
			));
		}
	}

	private void addPatientPrescriptionAlerts(List<AlertDto> alerts, Long patientId, LocalDate today) {
		List<Prescription> prescriptions = prescriptionRepository.findActivePatientPrescriptionsExpiringBetween(
			patientId,
			today,
			today.plusDays(PRESCRIPTION_EXPIRING_DAYS)
		);
		for (Prescription prescription : prescriptions) {
			alerts.add(new AlertDto(
				ALERT_TYPE_PRESCRIPTION,
				"Receta próxima a caducar",
				prescription.getMedication(),
				prescription.getProfessional().getUserAccount().getFullName(),
				null,
				prescription.getExpiresAt().atStartOfDay(),
				"WARNING"
			));
		}
	}

	private void addPatientMessageAlerts(List<AlertDto> alerts, Patient patient) {
		Map<Long, MessageAlert> unreadMessageAlerts = new LinkedHashMap<>();
		Long patientUserId = patient.getUserAccount().getId();

		for (Message message : messageRepository.findUnreadMessagesForRecipient(patientUserId)) {
			Long professionalId = message.getProfessional().getId();
			MessageAlert alertData = unreadMessageAlerts.get(professionalId);
			if (alertData == null) {
				unreadMessageAlerts.put(
					professionalId,
					new MessageAlert(message.getProfessional().getUserAccount().getFullName(), message.getSentAt())
				);
			} else {
				alertData.incrementUnreadCount();
			}
		}

		for (MessageAlert alertData : unreadMessageAlerts.values()) {
			alerts.add(new AlertDto(
				ALERT_TYPE_MESSAGE,
				"Nuevo mensaje de " + alertData.professionalName(),
				unreadMessageText(alertData.unreadCount()),
				alertData.professionalName(),
				null,
				alertData.date(),
				"INFO"
			));
		}
	}

	private void addPatientClinicalAlerts(List<AlertDto> alerts, Long patientId, LocalDate today, LocalDateTime now) {
		addPatientVaccineAlerts(alerts, patientId, today);
		addPatientMedicalTestAlerts(alerts, patientId, now);
		addPatientMedicalReportAlerts(alerts, patientId, now);
	}

	private void addPatientVaccineAlerts(List<AlertDto> alerts, Long patientId, LocalDate today) {
		List<Vaccine> nextVaccines = vaccineRepository.findPatientVaccinesWithNextDoseBetween(
			patientId,
			today,
			today.plusDays(NEXT_DOSE_ALERT_DAYS)
		);
		for (Vaccine vaccine : nextVaccines) {
			alerts.add(new AlertDto(
				ALERT_TYPE_VACCINE,
				"Próxima dosis",
				vaccine.getName(),
				vaccine.getProfessional().getUserAccount().getFullName(),
				null,
				vaccine.getNextDoseAt().atStartOfDay(),
				"WARNING"
			));
		}
	}

	private void addPatientMedicalTestAlerts(List<AlertDto> alerts, Long patientId, LocalDateTime now) {
		List<MedicalTest> medicalTests = medicalTestRepository.findPatientTestsPerformedBetween(
			patientId,
			now.minusDays(RECENT_ALERT_DAYS),
			now
		);
		for (MedicalTest medicalTest : medicalTests) {
			alerts.add(new AlertDto(
				ALERT_TYPE_TEST,
				"Nueva prueba registrada",
				medicalTest.getTestName(),
				medicalTest.getProfessional().getUserAccount().getFullName(),
				null,
				medicalTest.getPerformedAt(),
				"INFO"
			));
		}
	}

	private void addPatientMedicalReportAlerts(List<AlertDto> alerts, Long patientId, LocalDateTime now) {
		List<MedicalReport> reports = medicalReportRepository.findPatientReportsCreatedBetween(
			patientId,
			now.minusDays(RECENT_ALERT_DAYS),
			now
		);
		for (MedicalReport report : reports) {
			alerts.add(new AlertDto(
				ALERT_TYPE_REPORT,
				"Nuevo informe creado",
				report.getDiagnosis(),
				report.getProfessional().getUserAccount().getFullName(),
				null,
				report.getCreatedAt(),
				"INFO"
			));
		}
	}

	private void sortAlerts(List<AlertDto> alerts) {
		alerts.sort(this::compareAlerts);
	}

	private int compareAlerts(AlertDto left, AlertDto right) {
		int priorityComparison = Integer.compare(
			alertTypePriority(left.type()),
			alertTypePriority(right.type())
		);
		if (priorityComparison != 0) {
			return priorityComparison;
		}

		if (isUpcomingAlertType(left.type())) {
			return left.date().compareTo(right.date());
		}
		return right.date().compareTo(left.date());
	}

	private int alertTypePriority(String type) {
		if (ALERT_TYPE_MESSAGE.equals(type)) {
			return 0;
		}
		if (ALERT_TYPE_APPOINTMENT.equals(type)) {
			return 1;
		}
		if (ALERT_TYPE_PRESCRIPTION.equals(type)) {
			return 2;
		}
		if (ALERT_TYPE_VACCINE.equals(type)) {
			return 3;
		}
		if (ALERT_TYPE_TEST.equals(type)) {
			return 4;
		}
		if (ALERT_TYPE_REPORT.equals(type)) {
			return 5;
		}
		if (ALERT_TYPE_CANCELED.equals(type)) {
			return 6;
		}
		return 7;
	}

	private boolean isUpcomingAlertType(String type) {
		if (ALERT_TYPE_CANCELED.equals(type)) {
			return true;
		}
		if (ALERT_TYPE_APPOINTMENT.equals(type)) {
			return true;
		}
		if (ALERT_TYPE_PRESCRIPTION.equals(type)) {
			return true;
		}
		return false;
	}

	private String unreadMessageText(int unreadCount) {
		if (unreadCount == 1) {
			return "1 mensaje sin leer";
		}
		return unreadCount + " mensajes sin leer";
	}

	private static class MessageAlert {
		private final String professionalName;
		private final LocalDateTime date;
		private int unreadCount = 1;

		MessageAlert(String professionalName, LocalDateTime date) {
			this.professionalName = professionalName;
			this.date = date;
		}

		String professionalName() {
			return professionalName;
		}

		LocalDateTime date() {
			return date;
		}

		int unreadCount() {
			return unreadCount;
		}

		void incrementUnreadCount() {
			unreadCount += 1;
		}
	}
}
