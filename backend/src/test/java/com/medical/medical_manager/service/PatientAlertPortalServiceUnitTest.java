package com.medical.medical_manager.service;

import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.service.portal.PatientAlertPortalService;
import com.medical.medical_manager.dto.PatientAlertDto;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.Message;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.MessageRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientAlertPortalServiceUnitTest {

	@Mock
	private AppointmentRepository appointmentRepository;

	@Mock
	private PrescriptionRepository prescriptionRepository;

	@Mock
	private MedicalReportRepository medicalReportRepository;

	@Mock
	private MedicalTestRepository medicalTestRepository;

	@Mock
	private MessageRepository messageRepository;

	@Mock
	private VaccineRepository vaccineRepository;

	@Mock
	private PortalCommonService commonService;

	@InjectMocks
	private PatientAlertPortalService patientAlertPortalService;

	@Test
	void shouldBuildPatientAlertsWithRepositoryDoubles() {
		UserAccount patientUser = ServiceTestFixtures.user(1L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestFixtures.patient(10L, patientUser);
		Professional professional = ServiceTestFixtures.professional(
			20L,
			ServiceTestFixtures.user(2L, "doctor", "Doctor", Role.PROFESSIONAL)
		);
		Prescription prescription = new Prescription();
		prescription.setPatient(patient);
		prescription.setProfessional(professional);
		prescription.setMedication("Ibuprofeno");
		prescription.setExpiresAt(LocalDate.now().plusDays(3));
		Appointment appointment = new Appointment();
		appointment.setPatient(patient);
		appointment.setProfessional(professional);
		appointment.setStatus(AppointmentStatus.SCHEDULED);
		appointment.setReason("Revision");
		appointment.setScheduledAt(LocalDateTime.now().plusDays(2));
		Appointment canceledAppointment = new Appointment();
		canceledAppointment.setPatient(patient);
		canceledAppointment.setProfessional(professional);
		canceledAppointment.setStatus(AppointmentStatus.CANCELED);
		canceledAppointment.setReason("Cancelada");
		canceledAppointment.setScheduledAt(LocalDateTime.now().plusDays(4));

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(prescriptionRepository.findByPatientIdAndActiveTrueAndExpiresAtBetweenOrderByIssuedAtAsc(
			eq(10L), any(LocalDate.class), any(LocalDate.class)
		)).thenReturn(List.of(prescription));
		when(appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
			eq(10L), eq(AppointmentStatus.SCHEDULED), any(LocalDateTime.class)
		)).thenReturn(List.of(appointment));
		when(appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
			eq(10L), eq(AppointmentStatus.CANCELED), any(LocalDateTime.class)
		)).thenReturn(List.of(canceledAppointment));
		when(vaccineRepository.findByPatientIdAndAdministeredAtBetweenOrderByAdministeredAtDesc(
			eq(10L), any(LocalDate.class), any(LocalDate.class)
		)).thenReturn(List.of());
		when(medicalTestRepository.findByPatientIdAndPerformedAtBetweenOrderByPerformedAtDesc(
			eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)
		)).thenReturn(List.of());
		when(medicalReportRepository.findByPatientIdAndCreatedAtBetweenOrderByCreatedAtDesc(
			eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)
		)).thenReturn(List.of());
		when(messageRepository.findByRecipientUserIdAndReadAtIsNullOrderBySentAtDesc(1L)).thenReturn(List.of());

		List<PatientAlertDto> alerts = patientAlertPortalService.getPatientAlerts("patient");

		assertThat(alerts)
				.extracting(PatientAlertDto::type)
				.containsExactly("CITA", "RECETA", "CANCELADA");
		assertThat(alerts)
				.extracting(PatientAlertDto::description)
				.containsExactly("Revision", "Ibuprofeno", "Cancelada");
	}

	@Test
	void shouldBuildOneMessageAlertPerUnreadConversation() {
		UserAccount patientUser = ServiceTestFixtures.user(1L, "patient", "Paciente", Role.PATIENT);
		UserAccount professionalUser = ServiceTestFixtures.user(2L, "doctor", "Maria Saez", Role.PROFESSIONAL);
		Patient patient = ServiceTestFixtures.patient(10L, patientUser);
		Professional professional = ServiceTestFixtures.professional(20L, professionalUser);
		Message latestUnreadMessage = message(patient, professional, professionalUser, patientUser, LocalDateTime.now(), null);
		Message previousUnreadMessage = message(patient, professional, professionalUser, patientUser, LocalDateTime.now().minusMinutes(5), null);

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(prescriptionRepository.findByPatientIdAndActiveTrueAndExpiresAtBetweenOrderByIssuedAtAsc(
			eq(10L), any(LocalDate.class), any(LocalDate.class)
		)).thenReturn(List.of());
		when(appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
			eq(10L), eq(AppointmentStatus.SCHEDULED), any(LocalDateTime.class)
		)).thenReturn(List.of());
		when(appointmentRepository.findByPatientIdAndStatusAndScheduledAtGreaterThanEqualOrderByScheduledAtAsc(
			eq(10L), eq(AppointmentStatus.CANCELED), any(LocalDateTime.class)
		)).thenReturn(List.of());
		when(vaccineRepository.findByPatientIdAndAdministeredAtBetweenOrderByAdministeredAtDesc(
			eq(10L), any(LocalDate.class), any(LocalDate.class)
		)).thenReturn(List.of());
		when(medicalTestRepository.findByPatientIdAndPerformedAtBetweenOrderByPerformedAtDesc(
			eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)
		)).thenReturn(List.of());
		when(medicalReportRepository.findByPatientIdAndCreatedAtBetweenOrderByCreatedAtDesc(
			eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)
		)).thenReturn(List.of());
		when(messageRepository.findByRecipientUserIdAndReadAtIsNullOrderBySentAtDesc(1L)).thenReturn(List.of(latestUnreadMessage, previousUnreadMessage));

		List<PatientAlertDto> alerts = patientAlertPortalService.getPatientAlerts("patient");

		assertThat(alerts).hasSize(1);
		PatientAlertDto messageAlert = alerts.get(0);
		assertThat(messageAlert.type()).isEqualTo("MENSAJE");
		assertThat(messageAlert.title()).isEqualTo("Nuevo mensaje de Maria Saez");
		assertThat(messageAlert.description()).isEqualTo("2 mensajes sin leer");
		assertThat(messageAlert.professionalName()).isEqualTo("Maria Saez");
	}

	@Test
	void shouldReturnNoAlertsForAdminUsers() {
		UserAccount admin = ServiceTestFixtures.user(3L, "admin", "Admin", Role.ADMIN);
		when(commonService.findUser("admin")).thenReturn(admin);

		assertThat(patientAlertPortalService.getPatientAlerts("admin")).isEmpty();
	}

	@Test
	void shouldReturnNoAlertsForProfessionalUsers() {
		UserAccount professional = ServiceTestFixtures.user(2L, "doctor", "Doctor", Role.PROFESSIONAL);
		when(commonService.findUser("doctor")).thenReturn(professional);

		assertThat(patientAlertPortalService.getPatientAlerts("doctor")).isEmpty();
	}

	private Message message(
		Patient patient,
		Professional professional,
		UserAccount sender,
		UserAccount recipient,
		LocalDateTime sentAt,
		LocalDateTime readAt
	) {
		Message message = new Message();
		message.setPatient(patient);
		message.setProfessional(professional);
		message.setSenderUser(sender);
		message.setRecipientUser(recipient);
		message.setContent("Mensaje");
		message.setSentAt(sentAt);
		message.setReadAt(readAt);
		return message;
	}
}
