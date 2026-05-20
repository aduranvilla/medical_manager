package com.medical.medical_manager.service;

import com.medical.medical_manager.dto.PatientAlertDto;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Vaccine;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
class PatientAlertPortalService {
	private static final int PRESCRIPTION_EXPIRING_DAYS = 10;
	private static final int RECENT_ALERT_DAYS = 10;
	private static final int PROFESSIONAL_RECENT_ALERT_DAYS = 7;

	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final VaccineRepository vaccineRepository;
	private final PortalCommonService commonService;

	PatientAlertPortalService(
			AppointmentRepository appointmentRepository,
			PrescriptionRepository prescriptionRepository,
			MedicalReportRepository medicalReportRepository,
			MedicalTestRepository medicalTestRepository,
			VaccineRepository vaccineRepository,
			PortalCommonService commonService
	) {
		this.appointmentRepository = appointmentRepository;
		this.prescriptionRepository = prescriptionRepository;
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.vaccineRepository = vaccineRepository;
		this.commonService = commonService;
	}

	public List<PatientAlertDto> getPatientAlerts(String username) {
		UserAccount user = commonService.findUser(username);
		if (user.getRole() == Role.PATIENT) {
			return getPatientAlertsForPatient(username);
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			return getPatientAlertsForProfessional(username);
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
		addPatientClinicalAlerts(alerts, patientId, today, now);
		sortPatientAlerts(alerts);
		return alerts;
	}

	private List<PatientAlertDto> getPatientAlertsForProfessional(String username) {
		Professional professional = commonService.findProfessional(username);
		Long professionalId = professional.getId();
		LocalDate today = LocalDate.now();
		LocalDateTime now = LocalDateTime.now();
		List<PatientAlertDto> alerts = new ArrayList<>();

		addProfessionalAppointmentAlerts(alerts, professionalId, today);
		addProfessionalPrescriptionAlerts(alerts, professionalId, today);
		addProfessionalClinicalAlerts(alerts, professionalId, today, now);
		sortProfessionalAlerts(alerts);
		return alerts;
	}

	private void addPatientPrescriptionAlerts(List<PatientAlertDto> alerts, Long patientId, LocalDate today) {
		List<Prescription> prescriptions = prescriptionRepository.findByPatientIdOrderByIssuedAtDesc(patientId);
		for (Prescription prescription : prescriptions) {
			if (!prescription.isActive() || prescription.getExpiresAt() == null) {
				continue;
			}
			if (!isBetweenInclusive(prescription.getExpiresAt(), today, today.plusDays(PRESCRIPTION_EXPIRING_DAYS))) {
				continue;
			}

			alerts.add(new PatientAlertDto(
					"RECETA",
					"Receta proxima a caducar",
					prescription.getMedication(),
					prescription.getProfessional().getUserAccount().getFullName(),
					null,
					prescription.getExpiresAt().atStartOfDay(),
					"WARNING"
			));
		}
	}

	private void addPatientAppointmentAlerts(List<PatientAlertDto> alerts, Long patientId, LocalDate today, LocalDateTime now) {
		List<Appointment> appointments = appointmentRepository.findByPatientIdOrderByScheduledAtDesc(patientId);

		for (Appointment appointment : appointments) {
			if (appointment.getStatus() == AppointmentStatus.SCHEDULED && !appointment.getScheduledAt().isBefore(now)) {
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

			if (appointment.getStatus() == AppointmentStatus.CANCELED && !appointment.getScheduledAt().isBefore(today.atStartOfDay())) {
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
	}

	private void addPatientClinicalAlerts(List<PatientAlertDto> alerts, Long patientId, LocalDate today, LocalDateTime now) {
		List<Vaccine> vaccines = vaccineRepository.findByPatientIdOrderByAdministeredAtDesc(patientId);
		for (Vaccine vaccine : vaccines) {
			if (isBetweenInclusive(vaccine.getAdministeredAt(), today.minusDays(RECENT_ALERT_DAYS), today)) {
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

		List<MedicalTest> medicalTests = medicalTestRepository.findByPatientIdOrderByPerformedAtDesc(patientId);
		for (MedicalTest medicalTest : medicalTests) {
			if (isBetweenInclusive(medicalTest.getPerformedAt(), now.minusDays(RECENT_ALERT_DAYS), now)) {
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

		List<MedicalReport> reports = medicalReportRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
		for (MedicalReport report : reports) {
			if (isBetweenInclusive(report.getCreatedAt(), now.minusDays(RECENT_ALERT_DAYS), now)) {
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
	}

	private void addProfessionalAppointmentAlerts(List<PatientAlertDto> alerts, Long professionalId, LocalDate today) {
		List<Appointment> appointments = appointmentRepository.findByProfessionalIdOrderByScheduledAtDesc(professionalId);

		for (Appointment appointment : appointments) {
			if (appointment.getStatus() == AppointmentStatus.SCHEDULED && appointment.getScheduledAt().toLocalDate().equals(today)) {
				alerts.add(new PatientAlertDto(
						"CITA",
						"Paciente de hoy",
						appointment.getReason(),
						null,
						appointment.getPatient().getUserAccount().getFullName(),
						appointment.getScheduledAt(),
						"INFO"
				));
			}

			if (appointment.getStatus() == AppointmentStatus.CANCELED && !appointment.getScheduledAt().isBefore(today.atStartOfDay())) {
				alerts.add(new PatientAlertDto(
						"CANCELADA",
						"Cita cancelada",
						appointment.getReason(),
						null,
						appointment.getPatient().getUserAccount().getFullName(),
						appointment.getScheduledAt(),
						"DANGER"
				));
			}
		}
	}

	private void addProfessionalPrescriptionAlerts(List<PatientAlertDto> alerts, Long professionalId, LocalDate today) {
		List<Prescription> prescriptions = prescriptionRepository.findByProfessionalIdOrderByIssuedAtDesc(professionalId);
		for (Prescription prescription : prescriptions) {
			if (!prescription.isActive() || prescription.getExpiresAt() == null) {
				continue;
			}
			if (!isBetweenInclusive(prescription.getExpiresAt(), today, today.plusDays(PRESCRIPTION_EXPIRING_DAYS))) {
				continue;
			}

			alerts.add(new PatientAlertDto(
					"RECETA",
					"Receta proxima a caducar",
					prescription.getMedication(),
					null,
					prescription.getPatient().getUserAccount().getFullName(),
					prescription.getExpiresAt().atStartOfDay(),
					"WARNING"
			));
		}
	}

	private void addProfessionalClinicalAlerts(List<PatientAlertDto> alerts, Long professionalId, LocalDate today, LocalDateTime now) {
		List<MedicalReport> reports = medicalReportRepository.findByProfessionalIdOrderByCreatedAtDesc(professionalId);
		for (MedicalReport report : reports) {
			if (isBetweenInclusive(report.getCreatedAt(), now.minusDays(PROFESSIONAL_RECENT_ALERT_DAYS), now)) {
				alerts.add(new PatientAlertDto(
						"INFORME",
						"Nuevo informe creado",
						report.getDiagnosis(),
						null,
						report.getPatient().getUserAccount().getFullName(),
						report.getCreatedAt(),
						"INFO"
				));
			}
		}

		List<MedicalTest> medicalTests = medicalTestRepository.findByProfessionalIdOrderByPerformedAtDesc(professionalId);
		for (MedicalTest medicalTest : medicalTests) {
			if (isBetweenInclusive(medicalTest.getPerformedAt(), now.minusDays(PROFESSIONAL_RECENT_ALERT_DAYS), now)) {
				alerts.add(new PatientAlertDto(
						"PRUEBA",
						"Nueva prueba registrada",
						medicalTest.getTestName(),
						null,
						medicalTest.getPatient().getUserAccount().getFullName(),
						medicalTest.getPerformedAt(),
						"INFO"
				));
			}
		}

		List<Vaccine> vaccines = vaccineRepository.findByProfessionalIdOrderByAdministeredAtDesc(professionalId);
		for (Vaccine vaccine : vaccines) {
			if (isBetweenInclusive(vaccine.getAdministeredAt(), today.minusDays(PROFESSIONAL_RECENT_ALERT_DAYS), today)) {
				alerts.add(new PatientAlertDto(
						"VACUNA",
						"Vacuna suministrada",
						vaccine.getName(),
						null,
						vaccine.getPatient().getUserAccount().getFullName(),
						vaccine.getAdministeredAt().atStartOfDay(),
						"INFO"
				));
			}
		}
	}

	private void sortPatientAlerts(List<PatientAlertDto> alerts) {
		alerts.sort((left, right) -> right.date().compareTo(left.date()));
	}

	private void sortProfessionalAlerts(List<PatientAlertDto> alerts) {
		alerts.sort((left, right) -> {
			boolean leftTodayAppointment = isTodayAppointmentAlert(left);
			boolean rightTodayAppointment = isTodayAppointmentAlert(right);
			if (leftTodayAppointment && !rightTodayAppointment) {
				return -1;
			}
			if (!leftTodayAppointment && rightTodayAppointment) {
				return 1;
			}
			if (leftTodayAppointment) {
				return left.date().compareTo(right.date());
			}
			return right.date().compareTo(left.date());
		});
	}

	private boolean isTodayAppointmentAlert(PatientAlertDto alert) {
		return "Paciente de hoy".equals(alert.title());
	}

	private boolean isBetweenInclusive(LocalDate value, LocalDate start, LocalDate end) {
		return value != null && !value.isBefore(start) && !value.isAfter(end);
	}

	private boolean isBetweenInclusive(LocalDateTime value, LocalDateTime start, LocalDateTime end) {
		return value != null && !value.isBefore(start) && !value.isAfter(end);
	}
}
