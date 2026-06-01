package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.dto.PatientAlertDto;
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
public class PatientAlertPortalService {
	private static final int PRESCRIPTION_EXPIRING_DAYS = 10;
	private static final int RECENT_ALERT_DAYS = 10;

	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final MessageRepository messageRepository;
	private final VaccineRepository vaccineRepository;
	private final PortalCommonService commonService;

	PatientAlertPortalService(
		AppointmentRepository appointmentRepository,
		PrescriptionRepository prescriptionRepository,
		MedicalReportRepository medicalReportRepository,
		MedicalTestRepository medicalTestRepository,
		MessageRepository messageRepository,
		VaccineRepository vaccineRepository,
		PortalCommonService commonService
	) {
		this.appointmentRepository = appointmentRepository;
		this.prescriptionRepository = prescriptionRepository;
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.messageRepository = messageRepository;
		this.vaccineRepository = vaccineRepository;
		this.commonService = commonService;
	}

	public List<PatientAlertDto> getPatientAlerts(String username) {
		UserAccount user = commonService.findUser(username);
		if (user.getRole() == Role.PATIENT) {
			return getPatientAlertsForPatient(username);
		}
		return List.of();
	}

	private List<PatientAlertDto> getPatientAlertsForPatient(String username) {
		Patient patient = commonService.findPatient(username);
		Long patientId = patient.getId();
		LocalDate today = LocalDate.now();
		LocalDateTime now = LocalDateTime.now();
		List<PatientAlertDto> alerts = new ArrayList<>();

		addPatientPrescriptionAlerts(alerts, patientId, today);
		addPatientAppointmentAlerts(alerts, patientId, today, now);
		addPatientMessageAlerts(alerts, patient);
		addPatientClinicalAlerts(alerts, patientId, today, now);
		sortAlerts(alerts);
		return alerts;
	}

	private void addPatientMessageAlerts(List<PatientAlertDto> alerts, Patient patient) {
		Map<Long, MessageAlertData> unreadMessageAlerts = new LinkedHashMap<>();
		Long patientUserId = patient.getUserAccount().getId();

		for (Message message : messageRepository.findByRecipientUserIdAndReadAtIsNullOrderBySentAtDesc(patientUserId)) {
			Long professionalId = message.getProfessional().getId();
			MessageAlertData alertData = unreadMessageAlerts.get(professionalId);
			if (alertData == null) {
				unreadMessageAlerts.put(
					professionalId,
					new MessageAlertData(message.getProfessional().getUserAccount().getFullName(), message.getSentAt())
				);
			} else {
				alertData.incrementUnreadCount();
			}
		}

		for (MessageAlertData alertData : unreadMessageAlerts.values()) {
			alerts.add(new PatientAlertDto(
				"MENSAJE",
				"Nuevo mensaje de " + alertData.professionalName(),
				alertData.unreadCount() == 1 ? "1 mensaje sin leer" : alertData.unreadCount() + " mensajes sin leer",
				alertData.professionalName(),
				null,
				alertData.date(),
				"INFO"
			));
		}
	}

	private void addPatientPrescriptionAlerts(List<PatientAlertDto> alerts, Long patientId, LocalDate today) {
		List<Prescription> prescriptions = prescriptionRepository.findByPatientIdAndActiveTrueAndExpiresAtBetweenOrderByIssuedAtAsc(
			patientId,
			today,
			today.plusDays(PRESCRIPTION_EXPIRING_DAYS)
		);
		for (Prescription prescription : prescriptions) {
			alerts.add(new PatientAlertDto(
				"RECETA",
				"Receta próxima a caducar",
				prescription.getMedication(),
				prescription.getProfessional().getUserAccount().getFullName(),
				null,
				prescription.getExpiresAt().atStartOfDay(),
				"WARNING"
			));
		}
	}

	private void addPatientAppointmentAlerts(List<PatientAlertDto> alerts, Long patientId, LocalDate today, LocalDateTime now) {
		List<Appointment> scheduledAppointments =
			appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
				patientId,
				AppointmentStatus.SCHEDULED,
				now
			);
		for (Appointment appointment : scheduledAppointments) {
			alerts.add(new PatientAlertDto(
				"CITA",
				"Cita programada",
				appointment.getReason(),
				appointment.getProfessional().getUserAccount().getFullName(),
				null,
				appointment.getScheduledAt(),
				"INFO"
			));
		}

		List<Appointment> canceledAppointments =
			appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
				patientId,
				AppointmentStatus.CANCELED,
				today.atStartOfDay()
		);
		for (Appointment appointment : canceledAppointments) {
			alerts.add(new PatientAlertDto(
				"CANCELADA",
				"Cita cancelada",
				appointment.getReason(),
				appointment.getProfessional().getUserAccount().getFullName(),
				null,
				appointment.getScheduledAt(),
				"DANGER"
			));
		}
	}

	private void addPatientClinicalAlerts(List<PatientAlertDto> alerts, Long patientId, LocalDate today, LocalDateTime now) {
		addPatientVaccineAlerts(alerts, patientId, today);
		addPatientMedicalTestAlerts(alerts, patientId, now);
		addPatientMedicalReportAlerts(alerts, patientId, now);
	}

	private void addPatientVaccineAlerts(List<PatientAlertDto> alerts, Long patientId, LocalDate today) {
		List<Vaccine> vaccines = vaccineRepository.findByPatientIdAndAdministeredAtBetweenOrderByAdministeredAtDesc(
			patientId,
			today.minusDays(RECENT_ALERT_DAYS),
			today
		);
		for (Vaccine vaccine : vaccines) {
			alerts.add(new PatientAlertDto(
				"VACUNA",
				"Vacuna suministrada",
				vaccine.getName(),
				vaccine.getProfessional().getUserAccount().getFullName(),
				null,
				vaccine.getAdministeredAt().atStartOfDay(),
				"INFO"
			));
		}
	}

	private void addPatientMedicalTestAlerts(List<PatientAlertDto> alerts, Long patientId, LocalDateTime now) {
		List<MedicalTest> medicalTests = medicalTestRepository.findByPatientIdAndPerformedAtBetweenOrderByPerformedAtDesc(
			patientId,
			now.minusDays(RECENT_ALERT_DAYS),
			now
		);
		for (MedicalTest medicalTest : medicalTests) {
			alerts.add(new PatientAlertDto(
				"PRUEBA",
				"Nueva prueba registrada",
				medicalTest.getTestName(),
				medicalTest.getProfessional().getUserAccount().getFullName(),
				null,
				medicalTest.getPerformedAt(),
				"INFO"
			));
		}
	}

	private void addPatientMedicalReportAlerts(List<PatientAlertDto> alerts, Long patientId, LocalDateTime now) {
		List<MedicalReport> reports = medicalReportRepository.findByPatientIdAndCreatedAtBetweenOrderByCreatedAtDesc(
			patientId,
			now.minusDays(RECENT_ALERT_DAYS),
			now
		);
		for (MedicalReport report : reports) {
			alerts.add(new PatientAlertDto(
				"INFORME",
				"Nuevo informe creado",
				report.getDiagnosis(),
				report.getProfessional().getUserAccount().getFullName(),
				null,
				report.getCreatedAt(),
				"INFO"
			));
		}
	}

	private void sortAlerts(List<PatientAlertDto> alerts) {
		alerts.sort((left, right) -> {
			int leftTypePriority = alertTypePriority(left.type());
			int rightTypePriority = alertTypePriority(right.type());
			if (leftTypePriority != rightTypePriority) {
				return leftTypePriority - rightTypePriority;
			}

			if (isUpcomingAlertType(left.type())) {
				return left.date().compareTo(right.date());
			}
			return right.date().compareTo(left.date());
		});
	}

	private int alertTypePriority(String type) {
		return switch (type) {
			case "MENSAJE" -> 0;
			case "CITA" -> 1;
			case "RECETA" -> 2;
			case "CANCELADA" -> 3;
			case "PRUEBA" -> 4;
			case "INFORME" -> 5;
			case "VACUNA" -> 6;
			default -> 7;
		};
	}

	private boolean isUpcomingAlertType(String type) {
		return "CANCELADA".equals(type) || "CITA".equals(type) || "RECETA".equals(type);
	}

	private static class MessageAlertData {
		private final String professionalName;
		private final LocalDateTime date;
		private int unreadCount = 1;

		MessageAlertData(String professionalName, LocalDateTime date) {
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
