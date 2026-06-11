package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class PortalMaintenanceService {
	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;

	PortalMaintenanceService(
		AppointmentRepository appointmentRepository,
		PrescriptionRepository prescriptionRepository
	) {
		this.appointmentRepository = appointmentRepository;
		this.prescriptionRepository = prescriptionRepository;
	}

	@Transactional
	public void refreshPortalStatus() {
		appointmentRepository.completePastScheduledAppointments(
			AppointmentStatus.SCHEDULED,
			AppointmentStatus.COMPLETED,
			LocalDateTime.now()
		);
		prescriptionRepository.deactivateExpiredPrescriptions(LocalDate.now());
	}
}
