package com.medical.medical_manager.service.admin;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.dto.admin.AdminUserDto;
import com.medical.medical_manager.dto.admin.CreateAdminUserRequest;
import com.medical.medical_manager.dto.admin.UpdateAdminUserRequest;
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
import com.medical.medical_manager.repository.QuickNoteRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import com.medical.medical_manager.repository.VaccineRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class AdminUserService {
	private final UserAccountRepository userAccountRepository;
	private final PatientRepository patientRepository;
	private final ProfessionalRepository professionalRepository;
	private final AppointmentRepository appointmentRepository;
	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final MessageRepository messageRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final VaccineRepository vaccineRepository;
	private final QuickNoteRepository quickNoteRepository;
	private final PasswordEncoder passwordEncoder;
	private final CommonService commonService;
	private final PortalMapper mapper;

	AdminUserService(
		UserAccountRepository userAccountRepository,
		PatientRepository patientRepository,
		ProfessionalRepository professionalRepository,
		AppointmentRepository appointmentRepository,
		MedicalReportRepository medicalReportRepository,
		MedicalTestRepository medicalTestRepository,
		MessageRepository messageRepository,
		PrescriptionRepository prescriptionRepository,
		VaccineRepository vaccineRepository,
		QuickNoteRepository quickNoteRepository,
		PasswordEncoder passwordEncoder,
		CommonService commonService,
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
		this.quickNoteRepository = quickNoteRepository;
		this.passwordEncoder = passwordEncoder;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	public List<AdminUserDto> getAdminUsers(String username) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede gestionar usuarios");

		List<AdminUserDto> users = new ArrayList<>();
		for (UserAccount user : userAccountRepository.findAllByOrderByFullNameAsc()) {
			users.add(mapper.mapAdminUserDto(user));
		}
		return users;
	}

	@Transactional
	public AdminUserDto createUserAsAdmin(String username, CreateAdminUserRequest request) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede gestionar usuarios");

		String newUsername = request.username().trim();
		String email = request.email().trim();
		String documentNumber = request.documentNumber().trim();
		validateUniqueNewUserFields(newUsername, email, documentNumber);

		UserAccount user = new UserAccount();
		user.setUsername(newUsername);
		user.setPassword(passwordEncoder.encode(request.password()));
		user.setFullName(request.fullName().trim());
		user.setEmail(email);
		user.setDocumentNumber(documentNumber);
		user.setRole(request.role());
		if (request.enabled() == null) {
			user.setEnabled(true);
		} else {
			user.setEnabled(request.enabled());
		}

		user = userAccountRepository.save(user);
		createRoleProfile(user, request);

		return mapper.mapAdminUserDto(user);
	}

	@Transactional
	public void deleteUserAsAdmin(String username, Long userId) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede gestionar usuarios");

		Optional<UserAccount> foundUser = userAccountRepository.findById(userId);
		if (foundUser.isEmpty()) {
			throw new ResourceNotFoundException("Usuario no encontrado: " + userId);
		}
		UserAccount user = foundUser.get();
		if (admin.getId().equals(user.getId())) {
			throw new ResponseStatusException(BAD_REQUEST, "No puedes eliminar tu propio usuario administrador");
		}

		Optional<Patient> patient = patientRepository.findByUserAccountId(userId);
		if (patient.isPresent()) {
			deletePatientProfile(patient.get());
		}
		Optional<Professional> professional = professionalRepository.findByUserAccountId(userId);
		if (professional.isPresent()) {
			deleteProfessionalProfile(professional.get());
		}
		messageRepository.deleteBySenderUserId(userId);
		messageRepository.deleteByRecipientUserId(userId);
		userAccountRepository.delete(user);
	}

	@Transactional
	public AdminUserDto updateUserAsAdmin(String username, Long userId, UpdateAdminUserRequest request) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede gestionar usuarios");

		Optional<UserAccount> foundUser = userAccountRepository.findById(userId);
		if (foundUser.isEmpty()) {
			throw new ResourceNotFoundException("Usuario no encontrado: " + userId);
		}
		UserAccount user = foundUser.get();
		String newUsername = request.username().trim();
		String email = request.email().trim();
		String documentNumber = request.documentNumber().trim();

		validateUniqueUserFields(userId, newUsername, email, documentNumber);
		if (admin.getId().equals(user.getId())) {
			if (!request.enabled()) {
				throw new ResponseStatusException(BAD_REQUEST, "No puedes deshabilitar tu propio usuario administrador");
			}
		}

		user.setUsername(newUsername);
		user.setFullName(request.fullName().trim());
		user.setEmail(email);
		user.setDocumentNumber(documentNumber);
		user.setEnabled(request.enabled());

		return mapper.mapAdminUserDto(user);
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
		if (userAccountRepository.existsDifferentUserWithUsername(username, userId)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese nombre de usuario");
		}
		if (userAccountRepository.existsDifferentUserWithEmail(email, userId)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese email");
		}
		if (userAccountRepository.existsDifferentUserWithDocumentNumber(documentNumber, userId)) {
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
			professional.setSpeciality(requiredTrim(request.speciality(), "La especialidad es obligatoria para profesionales"));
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
		quickNoteRepository.deleteByProfessionalId(professionalId);
		professionalRepository.delete(professional);
	}

	private String requiredTrim(String value, String message) {
		if (value == null) {
			throw new ResponseStatusException(BAD_REQUEST, message);
		}
		if (value.trim().isEmpty()) {
			throw new ResponseStatusException(BAD_REQUEST, message);
		}
		return value.trim();
	}
}
