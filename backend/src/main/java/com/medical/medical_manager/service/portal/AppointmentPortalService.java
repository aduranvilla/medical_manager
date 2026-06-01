package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.dto.AppointmentDto;
import com.medical.medical_manager.dto.CreateAppointmentRequest;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
@Transactional(readOnly = true)
public class AppointmentPortalService {
	private static final int APPOINTMENT_DURATION_MINUTES = 15;
	private static final LocalTime FIRST_APPOINTMENT_TIME = LocalTime.of(8, 0);
	private static final LocalTime LAST_APPOINTMENT_TIME = LocalTime.of(20, 0);
	private static final String PATIENT_DAILY_APPOINTMENT_LIMIT_MESSAGE = "No puedes tener más de una cita activa el mismo día";

	private final AppointmentRepository appointmentRepository;
	private final PortalCommonService commonService;
	private final PortalMapper mapper;

	AppointmentPortalService(
		AppointmentRepository appointmentRepository,
		PortalCommonService commonService,
		PortalMapper mapper
	) {
		this.appointmentRepository = appointmentRepository;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	public List<AppointmentDto> getAppointments(String username, Long patientId) {
		UserAccount user = commonService.findUser(username);
		List<Appointment> appointments = findAppointments(username, patientId, user);
		List<AppointmentDto> appointmentDtos = new ArrayList<>();
		for (Appointment appointment : appointments) {
			appointmentDtos.add(mapper.toAppointmentDto(appointment));
		}
		return appointmentDtos;
	}

	public AppointmentDto getAppointment(String username, Long appointmentId) {
		UserAccount user = commonService.findUser(username);
		Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada: " + appointmentId));
		if (!appointmentBelongsToUser(appointment, user)) {
			throw new ResponseStatusException(FORBIDDEN, "No puedes consultar una cita que no te pertenece");
		}
		return mapper.toAppointmentDto(appointment);
	}

	private List<Appointment> findAppointments(String username, Long patientId, UserAccount user) {
		if (user.getRole() == Role.PATIENT) {
			Patient patient = commonService.findPatient(username);
			return appointmentRepository.findByPatientIdOrderByScheduledAtDesc(patient.getId());
		}

		if (user.getRole() == Role.PROFESSIONAL) {
			Professional professional = commonService.findProfessional(username);
			if (patientId == null) {
				return appointmentRepository.findByProfessionalIdOrderByScheduledAtDesc(professional.getId());
			}
			commonService.findPatientById(patientId);
			return appointmentRepository.findByProfessionalIdAndPatientIdOrderByScheduledAtDesc(professional.getId(), patientId);
		}

		return List.of();
	}

	public List<String> getAvailableAppointmentSlots(String username, Long professionalId, LocalDate date) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PATIENT, "Solo un paciente puede consultar disponibilidad de citas");
		Patient patient = commonService.findPatient(username);
		commonService.findProfessionalById(professionalId);

		validatePatientHasNoPendingAppointmentForDay(patient.getId(), date.atStartOfDay());

		List<Appointment> activeAppointments = findActiveAppointmentsForDay(professionalId, date);
		LocalDateTime now = LocalDateTime.now();
		List<String> slots = new ArrayList<>();

		for (LocalTime time = FIRST_APPOINTMENT_TIME; !time.isAfter(LAST_APPOINTMENT_TIME.minusMinutes(APPOINTMENT_DURATION_MINUTES)); time = time.plusMinutes(APPOINTMENT_DURATION_MINUTES)) {
			LocalDateTime slotStart = date.atTime(time);
			LocalDateTime slotEnd = slotStart.plusMinutes(APPOINTMENT_DURATION_MINUTES);
			if (!slotStart.isBefore(now) && isAppointmentSlotAvailable(activeAppointments, slotStart, slotEnd)) {
				slots.add(time.toString());
			}
		}

		return slots;
	}

	@Transactional
	public AppointmentDto requestAppointment(String username, CreateAppointmentRequest request) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PATIENT, "Solo un paciente puede solicitar citas");

		Patient patient = commonService.findPatient(username);
		Professional professional = commonService.findProfessionalById(request.professionalId());
		validatePatientHasNoPendingAppointmentForDay(patient.getId(), request.scheduledAt());
		validateAppointmentSlotAvailable(professional.getId(), request.scheduledAt());

		Appointment appointment = new Appointment();
		appointment.setPatient(patient);
		appointment.setProfessional(professional);
		appointment.setScheduledAt(request.scheduledAt());
		appointment.setReason(request.reason().trim());
		appointment.setNotes(commonService.trimToNull(request.notes()));
		appointment.setStatus(AppointmentStatus.SCHEDULED);

		return mapper.toAppointmentDto(appointmentRepository.save(appointment));
	}

	@Transactional
	public AppointmentDto cancelAppointment(String username, Long appointmentId) {
		UserAccount user = commonService.findUser(username);
		Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada: " + appointmentId));

		if (!appointmentBelongsToUser(appointment, user)) {
			throw new ResponseStatusException(FORBIDDEN, "No puedes anular una cita que no te pertenece");
		}
		if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
			throw new ResponseStatusException(BAD_REQUEST, "Solo se pueden anular citas programadas");
		}

		appointment.setStatus(AppointmentStatus.CANCELED);
		return mapper.toAppointmentDto(appointment);
	}

	private void validateAppointmentSlotAvailable(Long professionalId, LocalDateTime scheduledAt) {
		if (scheduledAt.getMinute() % APPOINTMENT_DURATION_MINUTES != 0 || scheduledAt.getSecond() != 0 || scheduledAt.getNano() != 0) {
			throw new ResponseStatusException(BAD_REQUEST, "La hora de la cita debe ajustarse a franjas de 15 minutos");
		}
		LocalTime time = scheduledAt.toLocalTime();
		if (time.isBefore(FIRST_APPOINTMENT_TIME) || time.isAfter(LAST_APPOINTMENT_TIME.minusMinutes(APPOINTMENT_DURATION_MINUTES))) {
			throw new ResponseStatusException(BAD_REQUEST, "La hora seleccionada no está dentro del horario disponible");
		}

		LocalDateTime slotStart = scheduledAt;
		LocalDateTime slotEnd = slotStart.plusMinutes(APPOINTMENT_DURATION_MINUTES);
		if (!isAppointmentSlotAvailable(findActiveAppointmentsForDay(professionalId, slotStart.toLocalDate()), slotStart, slotEnd)) {
			throw new ResponseStatusException(BAD_REQUEST, "El profesional ya tiene una cita activa en esa franja horaria");
		}
	}

	private void validatePatientHasNoPendingAppointmentForDay(Long patientId, LocalDateTime scheduledAt) {
		if (hasPendingPatientAppointmentForDay(patientId, scheduledAt.toLocalDate(), LocalDateTime.now())) {
			throw new ResponseStatusException(BAD_REQUEST, PATIENT_DAILY_APPOINTMENT_LIMIT_MESSAGE);
		}
	}

	private boolean hasPendingPatientAppointmentForDay(Long patientId, LocalDate date, LocalDateTime now) {
		LocalDateTime dayStart = date.atStartOfDay();
		LocalDateTime start = dayStart.isBefore(now) ? now : dayStart;
		return !appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualAndScheduledAtLessThanOrderByScheduledAtAsc(
			patientId,
			AppointmentStatus.SCHEDULED,
			start,
			date.plusDays(1).atStartOfDay()
		).isEmpty();
	}

	private List<Appointment> findActiveAppointmentsForDay(Long professionalId, LocalDate date) {
		return appointmentRepository.findByProfessionalIdAndStatusAndScheduledAtBetweenOrderByScheduledAtAsc(
			professionalId,
			AppointmentStatus.SCHEDULED,
			date.atStartOfDay(),
			date.plusDays(1).atStartOfDay()
		);
	}

	private boolean isAppointmentSlotAvailable(List<Appointment> activeAppointments, LocalDateTime slotStart, LocalDateTime slotEnd) {
		for (Appointment appointment : activeAppointments) {
			LocalDateTime appointmentStart = appointment.getScheduledAt();
			LocalDateTime appointmentEnd = appointmentStart.plusMinutes(APPOINTMENT_DURATION_MINUTES);
			boolean appointmentOverlapsSlot = appointmentStart.isBefore(slotEnd) && appointmentEnd.isAfter(slotStart);
			if (appointmentOverlapsSlot) {
				return false;
			}
		}
		return true;
	}

	private boolean appointmentBelongsToUser(Appointment appointment, UserAccount user) {
		String username = user.getUsername();
		if (user.getRole() == Role.PATIENT) {
			return appointment.getPatient().getUserAccount().getUsername().equals(username);
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			return appointment.getProfessional().getUserAccount().getUsername().equals(username);
		}
		return false;
	}
}
