package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
	List<Appointment> findByPatientIdOrderByScheduledAtDesc(Long patientId);
	List<Appointment> findByProfessionalIdOrderByScheduledAtDesc(Long professionalId);

	@Query("select appointment from Appointment appointment "
		+ "where appointment.professional.id = :professionalId and appointment.patient.id = :patientId "
		+ "order by appointment.scheduledAt desc")
	List<Appointment> findAppointmentsForProfessionalAndPatient(
		@Param("professionalId") Long professionalId,
		@Param("patientId") Long patientId
	);

	@Query("select appointment from Appointment appointment "
		+ "where appointment.patient.id = :patientId and appointment.status = :status "
		+ "and appointment.scheduledAt >= :start "
		+ "order by appointment.scheduledAt asc")
	List<Appointment> findUpcomingPatientAppointments(
		@Param("patientId") Long patientId,
		@Param("status") AppointmentStatus status,
		@Param("start") LocalDateTime start
	);

	@Query("select appointment from Appointment appointment "
		+ "where appointment.patient.id = :patientId and appointment.status = :status "
		+ "and appointment.scheduledAt >= :start and appointment.scheduledAt < :end "
		+ "order by appointment.scheduledAt asc")
	List<Appointment> findPatientAppointmentsInRange(
		@Param("patientId") Long patientId,
		@Param("status") AppointmentStatus status,
		@Param("start") LocalDateTime start,
		@Param("end") LocalDateTime end
	);

	@Query("select appointment from Appointment appointment "
		+ "where appointment.professional.id = :professionalId and appointment.status = :status "
		+ "and appointment.scheduledAt between :start and :end "
		+ "order by appointment.scheduledAt asc")
	List<Appointment> findProfessionalAppointmentsInRange(
		@Param("professionalId") Long professionalId,
		@Param("status") AppointmentStatus status,
		@Param("start") LocalDateTime start,
		@Param("end") LocalDateTime end
	);

	@Query("select appointment from Appointment appointment "
		+ "where appointment.status = :status and appointment.scheduledAt between :start and :end "
		+ "order by appointment.scheduledAt asc")
	List<Appointment> findAppointmentsByStatusInDateRange(
		@Param("status") AppointmentStatus status,
		@Param("start") LocalDateTime start,
		@Param("end") LocalDateTime end
	);

	long countByStatus(AppointmentStatus status);
	long countByScheduledAtGreaterThanEqual(LocalDateTime start);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);

	@Modifying
	@Query("update Appointment appointment set appointment.status = :completedStatus "
		+ "where appointment.status = :scheduledStatus and appointment.scheduledAt < :now")
	int completePastScheduledAppointments(
		@Param("scheduledStatus") AppointmentStatus scheduledStatus,
		@Param("completedStatus") AppointmentStatus completedStatus,
		@Param("now") LocalDateTime now
	);
}
