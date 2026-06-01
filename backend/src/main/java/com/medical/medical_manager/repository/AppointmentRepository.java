package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
	List<Appointment> findByPatientIdOrderByScheduledAtDesc(Long patientId);
	List<Appointment> findByProfessionalIdOrderByScheduledAtDesc(Long professionalId);
	List<Appointment> findByProfessionalIdAndPatientIdOrderByScheduledAtDesc(Long professionalId, Long patientId);
	List<Appointment> findByPatientIdAndStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
		Long patientId,
		AppointmentStatus status,
		LocalDateTime start
	);
	List<Appointment> findByPatientIdAndStatusAndScheduledAtGreaterThanEqualAndScheduledAtLessThanOrderByScheduledAtAsc(
		Long patientId,
		AppointmentStatus status,
		LocalDateTime start,
		LocalDateTime end
	);
	List<Appointment> findByProfessionalIdAndStatusAndScheduledAtBetweenOrderByScheduledAtAsc(
		Long professionalId,
		AppointmentStatus status,
		LocalDateTime start,
		LocalDateTime end
	);
	List<Appointment> findByProfessionalIdAndStatusAndScheduledAtGreaterThanEqualAndScheduledAtLessThanOrderByScheduledAtAsc(
		Long professionalId,
		AppointmentStatus status,
		LocalDateTime start,
		LocalDateTime end
	);
	List<Appointment> findByProfessionalIdAndStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
		Long professionalId,
		AppointmentStatus status,
		LocalDateTime start
	);
	List<Appointment> findByStatusAndScheduledAtBetweenOrderByScheduledAtAsc(
		AppointmentStatus status,
		LocalDateTime start,
		LocalDateTime end
	);
	void deleteByPatientId(Long patientId);
	void deleteByProfessionalId(Long professionalId);

	@Modifying
	@Query("""
		update Appointment appointment
		set appointment.status = :completedStatus
		where appointment.status = :scheduledStatus
		and appointment.scheduledAt < :now
		""")
	int completePastScheduledAppointments(
		@Param("scheduledStatus") AppointmentStatus scheduledStatus,
		@Param("completedStatus") AppointmentStatus completedStatus,
		@Param("now") LocalDateTime now
	);
}
