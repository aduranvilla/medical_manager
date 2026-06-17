package com.medical.medical_manager.service.appointment;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.service.mail.EmailReminderService;
import com.medical.medical_manager.dto.appointment.AppointmentDto;
import com.medical.medical_manager.dto.appointment.CreateAppointmentRequest;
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
import java.util.Optional;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
@Transactional(readOnly = true)
public class AppointmentService {
	private static final int APPOINTMENT_DURATION = 15;
	private static final LocalTime FIRST_APPOINTMENT_TIME = LocalTime.of(8, 0);
	private static final LocalTime LAST_APPOINTMENT_TIME = LocalTime.of(20, 0);
	private static final String PATIENT_APPOINTMENT_LIMIT_MESSAGE = "No puedes tener más de una cita activa el mismo día";

	private final AppointmentRepository appointmentRepository;
	private final CommonService commonService;
	private final PortalMapper mapper;
	private final EmailReminderService emailReminderService;

	AppointmentService(
		AppointmentRepository appointmentRepository,
		CommonService commonService,
		PortalMapper mapper,
		EmailReminderService emailReminderService
	) {
		this.appointmentRepository = appointmentRepository;
		this.commonService = commonService;
		this.mapper = mapper;
		this.emailReminderService = emailReminderService;
	}

	public List<AppointmentDto> getAppointments(String username, Long patientId) {
		UserAccount user = commonService.findUser(username);
		List<Appointment> appointments = findAppointments(username, patientId, user);
		List<AppointmentDto> appointmentDtos = new ArrayList<>();
		for (Appointment appointment : appointments) {
			appointmentDtos.add(mapper.mapAppointmentDto(appointment));
		}
		return appointmentDtos;
	}

	public AppointmentDto getAppointment(String username, Long appointmentId) {
		UserAccount user = commonService.findUser(username);
		Optional<Appointment> foundAppointment = appointmentRepository.findById(appointmentId);
		if (foundAppointment.isEmpty()) {
			throw new ResourceNotFoundException("Cita no encontrada: " + appointmentId);
		}
		Appointment appointment = foundAppointment.get();
		if (!appointmentBelongsToUser(appointment, user)) {
			throw new ResponseStatusException(FORBIDDEN, "No puedes consultar una cita que no te pertenece");
		}
		return mapper.mapAppointmentDto(appointment);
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
			return appointmentRepository.findAppointmentsForProfessionalAndPatient(professional.getId(), patientId);
		}
		return List.of();
	}

	public List<String> getAvailableAppointmentSlots(String username, Long professionalId, LocalDate date) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PATIENT, "Solo un paciente puede consultar disponibilidad de citas");
		Patient patient = commonService.findPatient(username);
		commonService.findProfessionalById(professionalId);

		if (hasPatientPendingAppointmentOnDay(patient.getId(), date, LocalDateTime.now())) {
			throw new ResponseStatusException(BAD_REQUEST, PATIENT_APPOINTMENT_LIMIT_MESSAGE);
		}

		List<Appointment> activeAppointments = findProfessionalActiveAppointmentsOnDay(professionalId, date);
		List<String> slots = new ArrayList<>();

		for (LocalTime time = FIRST_APPOINTMENT_TIME; !time.isAfter(LAST_APPOINTMENT_TIME.minusMinutes(APPOINTMENT_DURATION)); time = time.plusMinutes(APPOINTMENT_DURATION)) {
			LocalDateTime slotStart = date.atTime(time);
			LocalDateTime slotEnd = slotStart.plusMinutes(APPOINTMENT_DURATION);
			if (!slotStart.isBefore(LocalDateTime.now())) {
				if (isAppointmentSlotAvailable(activeAppointments, slotStart, slotEnd)) {
					slots.add(time.toString());
				}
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
		if (hasPatientPendingAppointmentOnDay(patient.getId(), request.scheduledAt().toLocalDate(), LocalDateTime.now())) {
			throw new ResponseStatusException(BAD_REQUEST, PATIENT_APPOINTMENT_LIMIT_MESSAGE);
		}
		validateAppointmentSlotAvailable(professional.getId(), request.scheduledAt());

		Appointment appointment = new Appointment();
		appointment.setPatient(patient);
		appointment.setProfessional(professional);
		appointment.setScheduledAt(request.scheduledAt());
		appointment.setReason(request.reason().trim());
		appointment.setNotes(commonService.trimToNull(request.notes()));
		appointment.setStatus(AppointmentStatus.SCHEDULED);

		Appointment savedAppointment = appointmentRepository.save(appointment);
		emailReminderService.sendAppointmentConfirmation(
			savedAppointment.getId(),
			patient.getUserAccount().getFullName(),
			patient.getUserAccount().getEmail(),
			professional.getUserAccount().getFullName(),
			savedAppointment.getScheduledAt(),
			savedAppointment.getReason()
		);
		return mapper.mapAppointmentDto(savedAppointment);
	}

	@Transactional
	public AppointmentDto cancelAppointment(String username, Long appointmentId) {
		UserAccount user = commonService.findUser(username);
		Optional<Appointment> foundAppointment = appointmentRepository.findById(appointmentId);
		if (foundAppointment.isEmpty()) {
			throw new ResourceNotFoundException("Cita no encontrada: " + appointmentId);
		}
		Appointment appointment = foundAppointment.get();

		if (!appointmentBelongsToUser(appointment, user)) {
			throw new ResponseStatusException(FORBIDDEN, "No puedes anular una cita que no te pertenece");
		}
		if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
			throw new ResponseStatusException(BAD_REQUEST, "Solo se pueden anular citas programadas");
		}

		appointment.setStatus(AppointmentStatus.CANCELED);
		return mapper.mapAppointmentDto(appointment);
	}

	private void validateAppointmentSlotAvailable(Long professionalId, LocalDateTime scheduledAt) {
		if (scheduledAt.isBefore(LocalDateTime.now())) {
			throw new ResponseStatusException(BAD_REQUEST, "No se puede solicitar una cita en una fecha pasada");
		}

		boolean invalidTimePrecision = false;
		if (scheduledAt.getMinute() % APPOINTMENT_DURATION != 0) {
			invalidTimePrecision = true;
		}
		if (scheduledAt.getSecond() != 0) {
			invalidTimePrecision = true;
		}
		if (scheduledAt.getNano() != 0) {
			invalidTimePrecision = true;
		}
		if (invalidTimePrecision) {
			throw new ResponseStatusException(BAD_REQUEST, "La hora de la cita debe ajustarse a franjas de 15 minutos");
		}
		LocalTime time = scheduledAt.toLocalTime();
		boolean outsideAvailableHours = false;
		if (time.isBefore(FIRST_APPOINTMENT_TIME)) {
			outsideAvailableHours = true;
		}
		if (time.isAfter(LAST_APPOINTMENT_TIME.minusMinutes(APPOINTMENT_DURATION))) {
			outsideAvailableHours = true;
		}
		if (outsideAvailableHours) {
			throw new ResponseStatusException(BAD_REQUEST, "La hora seleccionada no está dentro del horario disponible");
		}

		LocalDateTime slotStart = scheduledAt;
		LocalDateTime slotEnd = slotStart.plusMinutes(APPOINTMENT_DURATION);
		if (!isAppointmentSlotAvailable(findProfessionalActiveAppointmentsOnDay(professionalId, slotStart.toLocalDate()), slotStart, slotEnd)) {
			throw new ResponseStatusException(BAD_REQUEST, "El profesional ya tiene una cita activa en esa franja horaria");
		}
	}

	private boolean hasPatientPendingAppointmentOnDay(Long patientId, LocalDate date, LocalDateTime now) {
		LocalDateTime startDay = date.atStartOfDay();
		LocalDateTime start;
		if (startDay.isBefore(now)) {
			start = now;
		} else {
			start = startDay;
		}
		return !appointmentRepository.findPatientAppointmentsInRange(
			patientId,
			AppointmentStatus.SCHEDULED,
			start,
			date.plusDays(1).atStartOfDay()
		).isEmpty();
	}

	private List<Appointment> findProfessionalActiveAppointmentsOnDay(Long professionalId, LocalDate date) {
		return appointmentRepository.findProfessionalAppointmentsInRange(
			professionalId,
			AppointmentStatus.SCHEDULED,
			date.atStartOfDay(),
			date.plusDays(1).atStartOfDay()
		);
	}

	private boolean isAppointmentSlotAvailable(List<Appointment> activeAppointments, LocalDateTime slotStart, LocalDateTime slotEnd) {
		for (Appointment appointment : activeAppointments) {
			LocalDateTime appointmentStart = appointment.getScheduledAt();
			LocalDateTime appointmentEnd = appointmentStart.plusMinutes(APPOINTMENT_DURATION);
			boolean appointmentMatchesSlot = false;
			if (appointmentStart.isBefore(slotEnd)) {
				if (appointmentEnd.isAfter(slotStart)) {
					appointmentMatchesSlot = true;
				}
			}
			if (appointmentMatchesSlot) {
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
