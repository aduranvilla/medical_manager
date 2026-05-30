package com.medical.medical_manager.service;

import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.service.portal.PatientPdfPortalService;
import com.medical.medical_manager.dto.PatientDetailsDto;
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
class PatientPdfPortalServiceUnitTest {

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
	private PortalCommonService commonService;

	@Mock
	private PortalMapper mapper;

	@InjectMocks
	private PatientPdfPortalService patientPdfPortalService;

	@Test
	void shouldGeneratePatientPdfWithRepositoryDoubles() {
		UserAccount professionalUser = ServiceTestFixtures.user(1L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestFixtures.professional(20L, professionalUser);
		UserAccount patientUser = ServiceTestFixtures.user(2L, "patient", "Paciente", Role.PATIENT);
		patientUser.setDocumentNumber("DOC 12/34");
		Patient patient = ServiceTestFixtures.patient(10L, patientUser);

		when(commonService.findUser("doctor")).thenReturn(professionalUser);
		doNothing().when(commonService).requireRole(professionalUser, Role.PROFESSIONAL, "Solo un profesional puede descargar informacion de pacientes");
		when(commonService.findProfessional("doctor")).thenReturn(professional);
		when(commonService.findPatientById(10L)).thenReturn(patient);
		when(appointmentRepository.findByProfessionalIdAndPatientIdOrderByScheduledAtDesc(20L, 10L)).thenReturn(List.of());
		when(prescriptionRepository.findByProfessionalIdAndPatientIdOrderByIssuedAtDesc(20L, 10L)).thenReturn(List.of());
		when(medicalTestRepository.findByProfessionalIdAndPatientIdOrderByPerformedAtDesc(20L, 10L)).thenReturn(List.of());
		when(medicalReportRepository.findByProfessionalIdAndPatientIdOrderByCreatedAtDesc(20L, 10L)).thenReturn(List.of());
		when(vaccineRepository.findByProfessionalIdAndPatientIdOrderByAdministeredAtDesc(20L, 10L)).thenReturn(List.of());
		when(mapper.toPatientDetailsDto(patient)).thenReturn(new PatientDetailsDto(
				10L,
				"patient",
				"Paciente",
				"patient@medical.local",
				"DOC 12/34",
				LocalDate.of(1990, 1, 1),
				"SEG-10",
				"A+",
				"Sin alergias",
				true
		));

		byte[] pdf = patientPdfPortalService.getPatientPdf("doctor", 10L);

		assertThat(pdf).startsWith("%PDF".getBytes());
		assertThat(patientPdfPortalService.getPatientPdfFilename("doctor", 10L)).isEqualTo("DOC_12_34.pdf");
	}
}
