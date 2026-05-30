package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.service.shared.PortalCommonService;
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
public class PatientAlertPortalService {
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
		List<Prescription> prescriptions = prescriptionRepository.findByPatientIdAndActiveTrueAndExpiresAtBetweenOrderByIssuedAtAsc(
				patientId,
				today,
				today.plusDays(PRESCRIPTION_EXPIRING_DAYS)
		);
		for (Prescription prescription : prescriptions) {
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

	private void addProfessionalAppointmentAlerts(List<PatientAlertDto> alerts, Long professionalId, LocalDate today) {
		List<Appointment> todayAppointments =
				appointmentRepository.findByProfessionalIdAndStatusAndScheduledAtGreaterThanEqualAndScheduledAtLessThanOrderByScheduledAtAsc(
						professionalId,
						AppointmentStatus.SCHEDULED,
						today.atStartOfDay(),
						today.plusDays(1).atStartOfDay()
				);
		for (Appointment appointment : todayAppointments) {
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

		List<Appointment> canceledAppointments =
				appointmentRepository.findByProfessionalIdAndStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
						professionalId,
						AppointmentStatus.CANCELED,
						today.atStartOfDay()
				);
		for (Appointment appointment : canceledAppointments) {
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

	private void addProfessionalPrescriptionAlerts(List<PatientAlertDto> alerts, Long professionalId, LocalDate today) {
		List<Prescription> prescriptions = prescriptionRepository.findByProfessionalIdAndActiveTrueAndExpiresAtBetweenOrderByIssuedAtAsc(
				professionalId,
				today,
				today.plusDays(PRESCRIPTION_EXPIRING_DAYS)
		);
		for (Prescription prescription : prescriptions) {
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
		addProfessionalMedicalReportAlerts(alerts, professionalId, now);
		addProfessionalMedicalTestAlerts(alerts, professionalId, now);
		addProfessionalVaccineAlerts(alerts, professionalId, today);
	}

	private void addProfessionalMedicalReportAlerts(List<PatientAlertDto> alerts, Long professionalId, LocalDateTime now) {
		List<MedicalReport> reports = medicalReportRepository.findByProfessionalIdAndCreatedAtBetweenOrderByCreatedAtDesc(
				professionalId,
				now.minusDays(PROFESSIONAL_RECENT_ALERT_DAYS),
				now
		);
		for (MedicalReport report : reports) {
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

	private void addProfessionalMedicalTestAlerts(List<PatientAlertDto> alerts, Long professionalId, LocalDateTime now) {
		List<MedicalTest> medicalTests = medicalTestRepository.findByProfessionalIdAndPerformedAtBetweenOrderByPerformedAtDesc(
				professionalId,
				now.minusDays(PROFESSIONAL_RECENT_ALERT_DAYS),
				now
		);
		for (MedicalTest medicalTest : medicalTests) {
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

	private void addProfessionalVaccineAlerts(List<PatientAlertDto> alerts, Long professionalId, LocalDate today) {
		List<Vaccine> vaccines = vaccineRepository.findByProfessionalIdAndAdministeredAtBetweenOrderByAdministeredAtDesc(
				professionalId,
				today.minusDays(PROFESSIONAL_RECENT_ALERT_DAYS),
				today
		);
		for (Vaccine vaccine : vaccines) {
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
}
