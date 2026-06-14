package com.medical.medical_manager.service;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.service.admin.AdminUserService;
import com.medical.medical_manager.dto.admin.AdminUserDto;
import com.medical.medical_manager.dto.admin.CreateAdminUserRequest;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.repository.MessageRepository;
import com.medical.medical_manager.repository.PatientRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.ProfessionalRepository;
import com.medical.medical_manager.repository.QuickNoteRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceUnitTest {

	@Mock
	private UserAccountRepository userAccountRepository;
	@Mock
	private PatientRepository patientRepository;
	@Mock
	private ProfessionalRepository professionalRepository;
	@Mock
	private AppointmentRepository appointmentRepository;
	@Mock
	private MedicalReportRepository medicalReportRepository;
	@Mock
	private MedicalTestRepository medicalTestRepository;
	@Mock
	private MessageRepository messageRepository;
	@Mock
	private PrescriptionRepository prescriptionRepository;
	@Mock
	private VaccineRepository vaccineRepository;
	@Mock
	private QuickNoteRepository quickNoteRepository;
	@Mock
	private PasswordEncoder passwordEncoder;
	@Mock
	private CommonService commonService;
	@Mock
	private PortalMapper mapper;

	@InjectMocks
	private AdminUserService adminUserService;

	@Test
	void shouldCreateProfessionalUserAndProfessionalProfile() {
		UserAccount admin = ServiceTestData.user(123456L, "admin.user", "Administrador", Role.ADMIN);
		AdminUserDto expected = new AdminUserDto(50L, "doctor.test", "Doctor Test", "doctor.test@medical.es", "DOC-TEST", "600123123", "PROFESSIONAL", null, null, null, null, true);

		when(commonService.findUser("admin.user")).thenReturn(admin);
		when(passwordEncoder.encode("test123")).thenReturn("encoded-secret");
		when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(saveCall -> {
			UserAccount user = saveCall.getArgument(0);
			user.setId(50L);
			return user;
		});
		when(mapper.mapAdminUserDto(any(UserAccount.class))).thenReturn(expected);

		AdminUserDto result = adminUserService.createUserAsAdmin(
			"admin.user",
			new CreateAdminUserRequest(
					" doctor.test ",
					"test123",
					" Doctor Test ",
					" doctor.test@medical.es ",
					" DOC-TEST ",
					" 600123123 ",
					Role.PROFESSIONAL,
					null,
					null,
					" Cardiologia ",
					" COL-123 ",
					true
				)
		);

		assertThat(result).isEqualTo(expected);
		ArgumentCaptor<UserAccount> userCaptor = ArgumentCaptor.forClass(UserAccount.class);
		verify(userAccountRepository).save(userCaptor.capture());
		UserAccount savedUser = userCaptor.getValue();
		assertThat(savedUser.getUsername()).isEqualTo("doctor.test");
		assertThat(savedUser.getPassword()).isEqualTo("encoded-secret");
		assertThat(savedUser.getFullName()).isEqualTo("Doctor Test");
		assertThat(savedUser.getRole()).isEqualTo(Role.PROFESSIONAL);

		ArgumentCaptor<Professional> professionalCaptor = ArgumentCaptor.forClass(Professional.class);
		verify(professionalRepository).save(professionalCaptor.capture());
		Professional savedProfessional = professionalCaptor.getValue();
		assertThat(savedProfessional.getUserAccount()).isEqualTo(savedUser);
		assertThat(savedProfessional.getSpeciality()).isEqualTo("Cardiologia");
		assertThat(savedProfessional.getLicenseNumber()).isEqualTo("COL-123");
	}
}
