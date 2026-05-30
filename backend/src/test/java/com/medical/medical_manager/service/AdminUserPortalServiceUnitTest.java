package com.medical.medical_manager.service;

import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.service.portal.AdminUserPortalService;
import com.medical.medical_manager.dto.AdminUserDto;
import com.medical.medical_manager.dto.CreateAdminUserRequest;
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
class AdminUserPortalServiceUnitTest {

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
	private PasswordEncoder passwordEncoder;

	@Mock
	private PortalCommonService commonService;

	@Mock
	private PortalMapper mapper;

	@InjectMocks
	private AdminUserPortalService adminUserPortalService;

	@Test
	void shouldCreateProfessionalUserWithProfessionalProfile() {
		UserAccount admin = ServiceTestFixtures.user(1L, "admin", "Admin", Role.ADMIN);
		AdminUserDto expectedDto = new AdminUserDto(50L, "doctor.new", "Doctora Nueva", "doctor.new@medical.local", "DOC-NEW", "PROFESSIONAL", true);

		when(commonService.findUser("admin")).thenReturn(admin);
		when(passwordEncoder.encode("secret123")).thenReturn("encoded-secret");
		when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(invocation -> {
			UserAccount user = invocation.getArgument(0);
			user.setId(50L);
			return user;
		});
		when(mapper.toAdminUserDto(any(UserAccount.class))).thenReturn(expectedDto);

		AdminUserDto result = adminUserPortalService.createAdminUser(
				"admin",
				new CreateAdminUserRequest(
						" doctor.new ",
						"secret123",
						" Doctora Nueva ",
						" doctor.new@medical.local ",
						" DOC-NEW ",
						Role.PROFESSIONAL,
						" Cardiologia ",
						" COL-123 ",
						true
				)
		);

		assertThat(result).isEqualTo(expectedDto);
		ArgumentCaptor<UserAccount> userCaptor = ArgumentCaptor.forClass(UserAccount.class);
		verify(userAccountRepository).save(userCaptor.capture());
		UserAccount savedUser = userCaptor.getValue();
		assertThat(savedUser.getUsername()).isEqualTo("doctor.new");
		assertThat(savedUser.getPassword()).isEqualTo("encoded-secret");
		assertThat(savedUser.getFullName()).isEqualTo("Doctora Nueva");
		assertThat(savedUser.getRole()).isEqualTo(Role.PROFESSIONAL);

		ArgumentCaptor<Professional> professionalCaptor = ArgumentCaptor.forClass(Professional.class);
		verify(professionalRepository).save(professionalCaptor.capture());
		Professional savedProfessional = professionalCaptor.getValue();
		assertThat(savedProfessional.getUserAccount()).isEqualTo(savedUser);
		assertThat(savedProfessional.getSpecialty()).isEqualTo("Cardiologia");
		assertThat(savedProfessional.getLicenseNumber()).isEqualTo("COL-123");
	}
}
