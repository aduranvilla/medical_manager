package com.medical.medical_manager.service;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.service.document.PatientPdfService;
import com.medical.medical_manager.dto.patient.PatientDetailsDto;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientPdfServiceUnitTest {

	@Mock
	private AppointmentRepository appointmentRepository;
	@Mock
	private PrescriptionRepository prescriptionRepository;
	@Mock
	private MedicalReportRepository medicalReportRepository;
	@Mock
	private MedicalTestRepository medicalTestRepository;
	@Mock
	private VaccineRepository vaccineRepository;
	@Mock
	private CommonService commonService;
	@Mock
	private PortalMapper mapper;

	@InjectMocks
	private PatientPdfService patientPdfService;

	@Test
	void shouldGeneratePatientPdf() {
		UserAccount professionalUser = ServiceTestData.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		UserAccount patientUser = ServiceTestData.user(2L, "patient", "Paciente", Role.PATIENT);
		patientUser.setDocumentNumber("DOC1234");
		Patient patient = ServiceTestData.patient(10L, patientUser);

		when(commonService.findUser("doctor")).thenReturn(professionalUser);
		doNothing().when(commonService).requireRole(professionalUser, Role.PROFESSIONAL, "Solo un profesional puede descargar informacion de pacientes");
		when(commonService.findProfessional("doctor")).thenReturn(professional);
		when(commonService.findPatientById(10L)).thenReturn(patient);
		when(appointmentRepository.findAppointmentsForProfessionalAndPatient(20L, 10L)).thenReturn(List.of());
		when(prescriptionRepository.findPrescriptionsForProfessionalAndPatient(20L, 10L)).thenReturn(List.of());
		when(medicalTestRepository.findTestsForProfessionalAndPatient(20L, 10L)).thenReturn(List.of());
		when(medicalReportRepository.findReportsForProfessionalAndPatient(20L, 10L)).thenReturn(List.of());
		when(vaccineRepository.findVaccinesForProfessionalAndPatient(20L, 10L)).thenReturn(List.of());
		when(mapper.mapPatientDetailsDto(patient)).thenReturn(new PatientDetailsDto(
			10L,
			"patient",
			"Paciente",
			"patient@medical.es",
			"DOC1234",
			LocalDate.of(1990, 1, 1),
			"SEG-123",
			"A+",
			"Sin alergias",
			true
		));

		byte[] pdf = patientPdfService.getPatientPdf("doctor", 10L);

		assertThat(pdf).startsWith("%PDF".getBytes());
		assertThat(patientPdfService.getPatientPdfFilename("doctor", 10L)).isEqualTo("DOC1234.pdf");
	}
}
