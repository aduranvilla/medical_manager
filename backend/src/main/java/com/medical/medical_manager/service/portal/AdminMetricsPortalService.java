package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.dto.AdminMetricsDto;
import com.medical.medical_manager.dto.MetricValueDto;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.MessageRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import com.medical.medical_manager.service.shared.PortalCommonService;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminMetricsPortalService {
	private final PortalCommonService commonService;
	private final UserAccountRepository userAccountRepository;
	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final VaccineRepository vaccineRepository;
	private final MessageRepository messageRepository;

	public AdminMetricsPortalService(
		PortalCommonService commonService,
		UserAccountRepository userAccountRepository,
		AppointmentRepository appointmentRepository,
		PrescriptionRepository prescriptionRepository,
		MedicalReportRepository medicalReportRepository,
		MedicalTestRepository medicalTestRepository,
		VaccineRepository vaccineRepository,
		MessageRepository messageRepository
	) {
		this.commonService = commonService;
		this.userAccountRepository = userAccountRepository;
		this.appointmentRepository = appointmentRepository;
		this.prescriptionRepository = prescriptionRepository;
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.vaccineRepository = vaccineRepository;
		this.messageRepository = messageRepository;
	}

	public AdminMetricsDto getAdminMetrics(String username) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede consultar métricas");

		LocalDate today = LocalDate.now();
		LocalDate recentDate = today.minusDays(30);
		LocalDateTime recentDateTime = recentDate.atStartOfDay();

		long prescriptions = prescriptionRepository.count();
		long reports = medicalReportRepository.count();
		long tests = medicalTestRepository.count();
		long vaccines = vaccineRepository.count();
		long totalClinicalRecords = prescriptions + reports + tests + vaccines;

		return new AdminMetricsDto(
			userAccountRepository.count(),
			userAccountRepository.countByEnabledTrue(),
			userAccountRepository.countByEnabledFalse(),
			appointmentRepository.count(),
			appointmentRepository.countByStatus(AppointmentStatus.SCHEDULED),
			messageRepository.count(),
			messageRepository.countByReadAtIsNull(),
			totalClinicalRecords,
			usersByRole(),
			appointmentsByStatus(),
			List.of(
				new MetricValueDto("Recetas", prescriptions),
				new MetricValueDto("Informes", reports),
				new MetricValueDto("Pruebas", tests),
				new MetricValueDto("Vacunas", vaccines)
			),
			List.of(
				new MetricValueDto("Citas", appointmentRepository.countByScheduledAtGreaterThanEqual(recentDateTime)),
				new MetricValueDto("Recetas", prescriptionRepository.countByIssuedAtGreaterThanEqual(recentDate)),
				new MetricValueDto("Informes", medicalReportRepository.countByCreatedAtGreaterThanEqual(recentDateTime)),
				new MetricValueDto("Pruebas", medicalTestRepository.countByPerformedAtGreaterThanEqual(recentDateTime)),
				new MetricValueDto("Vacunas", vaccineRepository.countByAdministeredAtGreaterThanEqual(recentDate)),
				new MetricValueDto("Mensajes", messageRepository.countBySentAtGreaterThanEqual(recentDateTime))
			)
		);
	}

	private List<MetricValueDto> usersByRole() {
		return List.of(
			new MetricValueDto("Pacientes", userAccountRepository.countByRole(Role.PATIENT)),
			new MetricValueDto("Profesionales", userAccountRepository.countByRole(Role.PROFESSIONAL)),
			new MetricValueDto("Administradores", userAccountRepository.countByRole(Role.ADMIN))
		);
	}

	private List<MetricValueDto> appointmentsByStatus() {
		return List.of(
			new MetricValueDto("Programadas", appointmentRepository.countByStatus(AppointmentStatus.SCHEDULED)),
			new MetricValueDto("Completadas", appointmentRepository.countByStatus(AppointmentStatus.COMPLETED)),
			new MetricValueDto("Canceladas", appointmentRepository.countByStatus(AppointmentStatus.CANCELED))
		);
	}
}
