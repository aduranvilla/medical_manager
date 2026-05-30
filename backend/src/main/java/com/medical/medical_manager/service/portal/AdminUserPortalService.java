package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.dto.AdminUserDto;
import com.medical.medical_manager.dto.CreateAdminUserRequest;
import com.medical.medical_manager.dto.UpdateAdminUserRequest;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.Patient;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class AdminUserPortalService {
	private final UserAccountRepository userAccountRepository;
	private final PatientRepository patientRepository;
	private final ProfessionalRepository professionalRepository;
	private final AppointmentRepository appointmentRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final MessageRepository messageRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final VaccineRepository vaccineRepository;
	private final PasswordEncoder passwordEncoder;
	private final PortalCommonService commonService;
	private final PortalMapper mapper;

	AdminUserPortalService(
			UserAccountRepository userAccountRepository,
			PatientRepository patientRepository,
			ProfessionalRepository professionalRepository,
			AppointmentRepository appointmentRepository,
			MedicalReportRepository medicalReportRepository,
			MedicalTestRepository medicalTestRepository,
			MessageRepository messageRepository,
			PrescriptionRepository prescriptionRepository,
			VaccineRepository vaccineRepository,
			PasswordEncoder passwordEncoder,
			PortalCommonService commonService,
			PortalMapper mapper
	) {
		this.userAccountRepository = userAccountRepository;
		this.patientRepository = patientRepository;
		this.professionalRepository = professionalRepository;
		this.appointmentRepository = appointmentRepository;
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.messageRepository = messageRepository;
		this.prescriptionRepository = prescriptionRepository;
		this.vaccineRepository = vaccineRepository;
		this.passwordEncoder = passwordEncoder;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	public List<AdminUserDto> getAdminUsers(String username) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede gestionar usuarios");

		List<AdminUserDto> users = new ArrayList<>();
		for (UserAccount user : userAccountRepository.findAllByOrderByFullNameAsc()) {
			users.add(mapper.toAdminUserDto(user));
		}
		return users;
	}

	@Transactional
	public AdminUserDto createAdminUser(String username, CreateAdminUserRequest request) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede gestionar usuarios");

		String nextUsername = request.username().trim();
		String nextEmail = request.email().trim();
		String nextDocumentNumber = request.documentNumber().trim();
		validateUniqueNewUserFields(nextUsername, nextEmail, nextDocumentNumber);

		UserAccount user = new UserAccount();
		user.setUsername(nextUsername);
		user.setPassword(passwordEncoder.encode(request.password()));
		user.setFullName(request.fullName().trim());
		user.setEmail(nextEmail);
		user.setDocumentNumber(nextDocumentNumber);
		user.setRole(request.role());
		user.setEnabled(request.enabled() == null || request.enabled());

		user = userAccountRepository.save(user);
		createRoleProfile(user, request);

		return mapper.toAdminUserDto(user);
	}

	@Transactional
	public void deleteAdminUser(String username, Long userId) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede gestionar usuarios");

		UserAccount user = userAccountRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userId));
		if (admin.getId().equals(user.getId())) {
			throw new ResponseStatusException(BAD_REQUEST, "No puedes eliminar tu propio usuario administrador");
		}

		patientRepository.findByUserAccountId(userId).ifPresent(this::deletePatientProfile);
		professionalRepository.findByUserAccountId(userId).ifPresent(this::deleteProfessionalProfile);
		messageRepository.deleteBySenderUserId(userId);
		messageRepository.deleteByRecipientUserId(userId);
		userAccountRepository.delete(user);
	}

	@Transactional
	public AdminUserDto updateAdminUser(String username, Long userId, UpdateAdminUserRequest request) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede gestionar usuarios");

		UserAccount user = userAccountRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userId));
		String nextUsername = request.username().trim();
		String nextEmail = request.email().trim();
		String nextDocumentNumber = request.documentNumber().trim();

		validateUniqueUserFields(userId, nextUsername, nextEmail, nextDocumentNumber);
		if (admin.getId().equals(user.getId()) && !request.enabled()) {
			throw new ResponseStatusException(BAD_REQUEST, "No puedes deshabilitar tu propio usuario administrador");
		}

		user.setUsername(nextUsername);
		user.setFullName(request.fullName().trim());
		user.setEmail(nextEmail);
		user.setDocumentNumber(nextDocumentNumber);
		user.setEnabled(request.enabled());

		return mapper.toAdminUserDto(user);
	}

	private void validateUniqueNewUserFields(String username, String email, String documentNumber) {
		if (userAccountRepository.existsByUsername(username)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe un usuario con ese nombre de usuario");
		}
		if (userAccountRepository.existsByEmail(email)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe un usuario con ese email");
		}
		if (userAccountRepository.existsByDocumentNumber(documentNumber)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe un usuario con ese DNI/NIE");
		}
	}

	private void validateUniqueUserFields(Long userId, String username, String email, String documentNumber) {
		if (userAccountRepository.existsByUsernameAndIdNot(username, userId)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese nombre de usuario");
		}
		if (userAccountRepository.existsByEmailAndIdNot(email, userId)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese email");
		}
		if (userAccountRepository.existsByDocumentNumberAndIdNot(documentNumber, userId)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese DNI/NIE");
		}
	}

	private void createRoleProfile(UserAccount user, CreateAdminUserRequest request) {
		if (user.getRole() == Role.PATIENT) {
			Patient patient = new Patient();
			patient.setUserAccount(user);
			patientRepository.save(patient);
			return;
		}

		if (user.getRole() == Role.PROFESSIONAL) {
			Professional professional = new Professional();
			professional.setUserAccount(user);
			professional.setSpecialty(requiredTrim(request.specialty(), "La especialidad es obligatoria para profesionales"));
			professional.setLicenseNumber(requiredTrim(request.licenseNumber(), "El numero de licencia es obligatorio para profesionales"));
			professionalRepository.save(professional);
		}
	}

	private void deletePatientProfile(Patient patient) {
		Long patientId = patient.getId();
		messageRepository.deleteByPatientId(patientId);
		appointmentRepository.deleteByPatientId(patientId);
		prescriptionRepository.deleteByPatientId(patientId);
		medicalReportRepository.deleteByPatientId(patientId);
		medicalTestRepository.deleteByPatientId(patientId);
		vaccineRepository.deleteByPatientId(patientId);
		patientRepository.delete(patient);
	}

	private void deleteProfessionalProfile(Professional professional) {
		Long professionalId = professional.getId();
		messageRepository.deleteByProfessionalId(professionalId);
		appointmentRepository.deleteByProfessionalId(professionalId);
		prescriptionRepository.deleteByProfessionalId(professionalId);
		medicalReportRepository.deleteByProfessionalId(professionalId);
		medicalTestRepository.deleteByProfessionalId(professionalId);
		vaccineRepository.deleteByProfessionalId(professionalId);
		professionalRepository.delete(professional);
	}

	private String requiredTrim(String value, String message) {
		if (value == null || value.trim().isEmpty()) {
			throw new ResponseStatusException(BAD_REQUEST, message);
		}
		return value.trim();
	}
}
