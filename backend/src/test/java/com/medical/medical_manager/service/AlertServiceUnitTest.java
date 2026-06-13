package com.medical.medical_manager.service;

import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.service.alert.AlertService;
import com.medical.medical_manager.dto.alert.AlertDto;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Message;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Vaccine;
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
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlertServiceUnitTest {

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
	private CommonService commonService;

	@InjectMocks
	private AlertService alertService;

	@Test
	void shouldBuildPatientAlerts() {
		UserAccount patientUser = ServiceTestData.user(1L, "patient", "Paciente", Role.PATIENT);
		Patient patient = ServiceTestData.patient(10L, patientUser);
		Professional professional = ServiceTestData.professional(20L, ServiceTestData.user(2L, "doctor", "Doctor", Role.PROFESSIONAL));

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

		Vaccine upcomingVaccine = new Vaccine();
		upcomingVaccine.setPatient(patient);
		upcomingVaccine.setProfessional(professional);
		upcomingVaccine.setName("COVID-19");
		upcomingVaccine.setAdministeredAt(LocalDate.now().minusMonths(6));
		upcomingVaccine.setNextDoseAt(LocalDate.now().plusDays(5));

		MedicalTest medicalTest = new MedicalTest();
		medicalTest.setPatient(patient);
		medicalTest.setProfessional(professional);
		medicalTest.setTestName("Analitica");
		medicalTest.setPerformedAt(LocalDateTime.now().minusDays(1));

		MedicalReport medicalReport = new MedicalReport();
		medicalReport.setPatient(patient);
		medicalReport.setProfessional(professional);
		medicalReport.setDiagnosis("Diagnostico");
		medicalReport.setCreatedAt(LocalDateTime.now().minusDays(2));

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(prescriptionRepository.findActivePatientPrescriptionsExpiringBetween(
			eq(10L), any(LocalDate.class), any(LocalDate.class)
		)).thenReturn(List.of(prescription));
		when(appointmentRepository.findUpcomingPatientAppointments(
			eq(10L), eq(AppointmentStatus.SCHEDULED), any(LocalDateTime.class)
		)).thenReturn(List.of(appointment));
		when(appointmentRepository.findUpcomingPatientAppointments(
			eq(10L), eq(AppointmentStatus.CANCELED), any(LocalDateTime.class)
		)).thenReturn(List.of(canceledAppointment));
		when(vaccineRepository.findPatientVaccinesWithNextDoseBetween(
			eq(10L), any(LocalDate.class), any(LocalDate.class)
		)).thenReturn(List.of(upcomingVaccine));
		when(medicalTestRepository.findPatientTestsPerformedBetween(
			eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)
		)).thenReturn(List.of(medicalTest));
		when(medicalReportRepository.findPatientReportsCreatedBetween(
			eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)
		)).thenReturn(List.of(medicalReport));
		when(messageRepository.findUnreadMessagesForRecipient(1L)).thenReturn(List.of());

		List<AlertDto> alerts = alertService.getPatientAlerts("patient");
		List<String> alertTypes = new ArrayList<>();
		List<String> alertDescriptions = new ArrayList<>();
		for (AlertDto alert : alerts) {
			alertTypes.add(alert.type());
			alertDescriptions.add(alert.description());
		}
		assertThat(alertTypes).containsExactly("CITA", "RECETA", "VACUNA", "PRUEBA", "INFORME", "CANCELADA");
		assertThat(alertDescriptions).containsExactly("Revision", "Ibuprofeno", "COVID-19", "Analitica", "Diagnostico", "Cancelada");
	}

	@Test
	void shouldBuildOneMessageAlertForUnreadConversation() {
		UserAccount patientUser = ServiceTestData.user(1L, "patient", "Pedro Ruiz", Role.PATIENT);
		UserAccount professionalUser = ServiceTestData.user(2L, "doctor", "Maria Saez", Role.PROFESSIONAL);
		Patient patient = ServiceTestData.patient(10L, patientUser);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		Message latestUnreadMessage = message(patient, professional, professionalUser, patientUser, LocalDateTime.now(), null);
		Message previousUnreadMessage = message(patient, professional, professionalUser, patientUser, LocalDateTime.now().minusMinutes(5), null);

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(prescriptionRepository.findActivePatientPrescriptionsExpiringBetween(
			eq(10L), any(LocalDate.class), any(LocalDate.class)
		)).thenReturn(List.of());
		when(appointmentRepository.findUpcomingPatientAppointments(
			eq(10L), eq(AppointmentStatus.SCHEDULED), any(LocalDateTime.class)
		)).thenReturn(List.of());
		when(appointmentRepository.findUpcomingPatientAppointments(
			eq(10L), eq(AppointmentStatus.CANCELED), any(LocalDateTime.class)
		)).thenReturn(List.of());
		when(vaccineRepository.findPatientVaccinesWithNextDoseBetween(
			eq(10L), any(LocalDate.class), any(LocalDate.class)
		)).thenReturn(List.of());
		when(medicalTestRepository.findPatientTestsPerformedBetween(
			eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)
		)).thenReturn(List.of());
		when(medicalReportRepository.findPatientReportsCreatedBetween(
			eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)
		)).thenReturn(List.of());
		when(messageRepository.findUnreadMessagesForRecipient(1L)).thenReturn(List.of(latestUnreadMessage, previousUnreadMessage));

		List<AlertDto> alerts = alertService.getPatientAlerts("patient");

		assertThat(alerts).hasSize(1);
		AlertDto messageAlert = alerts.get(0);
		assertThat(messageAlert.type()).isEqualTo("MENSAJE");
		assertThat(messageAlert.title()).isEqualTo("Nuevo mensaje de Maria Saez");
		assertThat(messageAlert.description()).isEqualTo("2 mensajes sin leer");
		assertThat(messageAlert.professionalName()).isEqualTo("Maria Saez");
	}

	@Test
	void shouldReturnNoAlertsForAdminUsers() {
		UserAccount admin = ServiceTestData.user(3L, "admin", "Admin", Role.ADMIN);
		when(commonService.findUser("admin")).thenReturn(admin);
		assertThat(alertService.getPatientAlerts("admin")).isEmpty();
	}

	@Test
	void shouldReturnNoAlertsForProfessionalUsers() {
		UserAccount professional = ServiceTestData.user(2L, "doctor", "Doctor", Role.PROFESSIONAL);
		when(commonService.findUser("doctor")).thenReturn(professional);
		assertThat(alertService.getPatientAlerts("doctor")).isEmpty();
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
