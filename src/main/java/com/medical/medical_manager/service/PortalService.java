package com.medical.medical_manager.service;

import com.medical.medical_manager.dto.AdminUserDto;
import com.medical.medical_manager.dto.AppointmentDto;
import com.medical.medical_manager.dto.AuthenticatedUserDto;
import com.medical.medical_manager.dto.CreateAdminUserRequest;
import com.medical.medical_manager.dto.CreateAppointmentRequest;
import com.medical.medical_manager.dto.CreateMessageRequest;
import com.medical.medical_manager.dto.CreateMedicalReportRequest;
import com.medical.medical_manager.dto.CreateMedicalTestRequest;
import com.medical.medical_manager.dto.CreatePrescriptionRequest;
import com.medical.medical_manager.dto.CreateVaccineRequest;
import com.medical.medical_manager.dto.MedicalReportDto;
import com.medical.medical_manager.dto.MessageDto;
import com.medical.medical_manager.dto.MessageThreadDto;
import com.medical.medical_manager.dto.MedicalTestDto;
import com.medical.medical_manager.dto.PatientAlertDto;
import com.medical.medical_manager.dto.PatientDetailsDto;
import com.medical.medical_manager.dto.PatientSummaryDto;
import com.medical.medical_manager.dto.ProfessionalSummaryDto;
import com.medical.medical_manager.dto.PrescriptionDto;
import com.medical.medical_manager.dto.UpdateAdminUserRequest;
import com.medical.medical_manager.dto.UpdatePasswordRequest;
import com.medical.medical_manager.dto.UpdatePrescriptionStatusRequest;
import com.medical.medical_manager.dto.UpdateProfileRequest;
import com.medical.medical_manager.dto.UserProfileDto;
import com.medical.medical_manager.dto.VaccineDto;
import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.AppointmentRepository;
import com.medical.medical_manager.repository.PatientRepository;
import com.medical.medical_manager.repository.ProfessionalRepository;
import com.medical.medical_manager.repository.PrescriptionRepository;
import com.medical.medical_manager.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class PortalService {
	private final UserAccountRepository userAccountRepository;
	private final PatientRepository patientRepository;
	private final ProfessionalRepository professionalRepository;
	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final PasswordEncoder passwordEncoder;
	private final AdminUserPortalService adminUserPortalService;
	private final AppointmentPortalService appointmentPortalService;
	private final ClinicalRecordPortalService clinicalRecordPortalService;
	private final MessagingPortalService messagingPortalService;
	private final PatientAlertPortalService patientAlertPortalService;
	private final PatientPdfPortalService patientPdfPortalService;
	private final PortalCommonService commonService;
	private final PortalMapper mapper;

	public PortalService(
			UserAccountRepository userAccountRepository,
			PatientRepository patientRepository,
			ProfessionalRepository professionalRepository,
			AppointmentRepository appointmentRepository,
			PrescriptionRepository prescriptionRepository,
			PasswordEncoder passwordEncoder,
			AdminUserPortalService adminUserPortalService,
			AppointmentPortalService appointmentPortalService,
			ClinicalRecordPortalService clinicalRecordPortalService,
			MessagingPortalService messagingPortalService,
			PatientAlertPortalService patientAlertPortalService,
			PatientPdfPortalService patientPdfPortalService,
			PortalCommonService commonService,
			PortalMapper mapper
	) {
		this.userAccountRepository = userAccountRepository;
		this.patientRepository = patientRepository;
		this.professionalRepository = professionalRepository;
		this.appointmentRepository = appointmentRepository;
		this.prescriptionRepository = prescriptionRepository;
		this.passwordEncoder = passwordEncoder;
		this.adminUserPortalService = adminUserPortalService;
		this.appointmentPortalService = appointmentPortalService;
		this.clinicalRecordPortalService = clinicalRecordPortalService;
		this.messagingPortalService = messagingPortalService;
		this.patientAlertPortalService = patientAlertPortalService;
		this.patientPdfPortalService = patientPdfPortalService;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	@Transactional
	public AuthenticatedUserDto getCurrentUser(String username) {
		completePastAppointments();
		deactivateExpiredPrescriptions();
		UserAccount user = findUser(username);
		return new AuthenticatedUserDto(
				user.getUsername(),
				user.getFullName(),
				user.getRole().name()
		);
	}

	public List<AppointmentDto> getAppointments(String username, Long patientId) {
		return appointmentPortalService.getAppointments(username, patientId);
	}

	public AppointmentDto getAppointment(String username, Long appointmentId) {
		return appointmentPortalService.getAppointment(username, appointmentId);
	}

	public List<String> getAvailableAppointmentSlots(String username, Long professionalId, LocalDate date) {
		return appointmentPortalService.getAvailableAppointmentSlots(username, professionalId, date);
	}

	public List<MessageThreadDto> getMessageThreads(String username) {
		return messagingPortalService.getMessageThreads(username);
	}

	@Transactional
	public List<MessageDto> getMessages(String username, Long patientId, Long professionalId) {
		return messagingPortalService.getMessages(username, patientId, professionalId);
	}

	@Transactional
	public MessageDto getMessage(String username, Long messageId) {
		return messagingPortalService.getMessage(username, messageId);
	}

	@Transactional
	public MessageDto createMessage(String username, CreateMessageRequest request) {
		return messagingPortalService.createMessage(username, request);
	}

	@Transactional
	public List<MessageDto> markMessageThreadAsRead(String username, Long patientId, Long professionalId) {
		return messagingPortalService.markMessageThreadAsRead(username, patientId, professionalId);
	}

	public UserProfileDto getProfile(String username) {
		UserAccount user = findUser(username);
		return toUserProfileDto(user);
	}

	public List<AdminUserDto> getAdminUsers(String username) {
		return adminUserPortalService.getAdminUsers(username);
	}

	@Transactional
	public AdminUserDto createAdminUser(String username, CreateAdminUserRequest request) {
		return adminUserPortalService.createAdminUser(username, request);
	}

	@Transactional
	public AdminUserDto updateAdminUser(String username, Long userId, UpdateAdminUserRequest request) {
		return adminUserPortalService.updateAdminUser(username, userId, request);
	}

	@Transactional
	public void deleteAdminUser(String username, Long userId) {
		adminUserPortalService.deleteAdminUser(username, userId);
	}

	public List<PatientAlertDto> getPatientAlerts(String username) {
		return patientAlertPortalService.getPatientAlerts(username);
	}

	@Transactional
	public UserProfileDto updateProfile(String username, UpdateProfileRequest request) {
		UserAccount user = findUser(username);
		String email = request.email().trim();
		if (userAccountRepository.existsByEmailAndUsernameNot(email, username)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese email");
		}
		String documentNumber = trimToNull(request.documentNumber());
		if (documentNumber != null && userAccountRepository.existsByDocumentNumberAndUsernameNot(documentNumber, username)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese DNI/NIE");
		}

		user.setFullName(request.fullName().trim());
		user.setEmail(email);
		user.setDocumentNumber(documentNumber);

		if (user.getRole() == Role.PATIENT) {
			updatePatientProfile(username, request);
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			updateProfessionalProfile(username, request);
		}

		return toUserProfileDto(user);
	}

	@Transactional
	public void updatePassword(String username, UpdatePasswordRequest request) {
		UserAccount user = findUser(username);
		if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
			throw new ResponseStatusException(BAD_REQUEST, "La contraseña actual no es correcta");
		}

		user.setPassword(passwordEncoder.encode(request.newPassword()));
	}

	public List<PrescriptionDto> getPrescriptions(String username, Long patientId) {
		return clinicalRecordPortalService.getPrescriptions(username, patientId);
	}

	public PrescriptionDto getPrescription(String username, Long prescriptionId) {
		return clinicalRecordPortalService.getPrescription(username, prescriptionId);
	}

	public List<MedicalReportDto> getReports(String username, Long patientId) {
		return clinicalRecordPortalService.getReports(username, patientId);
	}

	public MedicalReportDto getMedicalReport(String username, Long medicalReportId) {
		return clinicalRecordPortalService.getMedicalReport(username, medicalReportId);
	}

	public List<MedicalTestDto> getMedicalTests(String username, Long patientId, Long professionalId) {
		return clinicalRecordPortalService.getMedicalTests(username, patientId, professionalId);
	}

	public MedicalTestDto getMedicalTest(String username, Long medicalTestId) {
		return clinicalRecordPortalService.getMedicalTest(username, medicalTestId);
	}

	public List<VaccineDto> getVaccines(String username, Long patientId) {
		return clinicalRecordPortalService.getVaccines(username, patientId);
	}

	public VaccineDto getVaccine(String username, Long vaccineId) {
		return clinicalRecordPortalService.getVaccine(username, vaccineId);
	}

	public List<ProfessionalSummaryDto> getProfessionals() {
		List<ProfessionalSummaryDto> professionals = new ArrayList<>();
		for (Professional professional : professionalRepository.findAllByOrderByUserAccountFullNameAsc()) {
			professionals.add(new ProfessionalSummaryDto(
					professional.getId(),
					professional.getUserAccount().getFullName(),
					professional.getUserAccount().getDocumentNumber(),
					professional.getSpecialty()
			));
		}
		return professionals;
	}

	public List<PatientSummaryDto> getPatients(String username) {
		UserAccount user = findUser(username);
		requireRole(user, Role.PROFESSIONAL, "Solo un profesional puede consultar el listado de pacientes");
		List<PatientSummaryDto> patients = new ArrayList<>();
		for (Patient patient : patientRepository.findAllByOrderByUserAccountFullNameAsc()) {
			patients.add(new PatientSummaryDto(
					patient.getId(),
					patient.getUserAccount().getFullName(),
					patient.getUserAccount().getDocumentNumber(),
					patient.getInsuranceNumber()
			));
		}
		return patients;
	}

	public PatientDetailsDto getPatientDetails(String username, Long patientId) {
		UserAccount user = findUser(username);
		requireRole(user, Role.PROFESSIONAL, "Solo un profesional puede consultar el detalle de pacientes");
		return mapper.toPatientDetailsDto(findPatientById(patientId));
	}

	public byte[] getPatientPdf(String username, Long patientId) {
		return patientPdfPortalService.getPatientPdf(username, patientId);
	}

	public String getPatientPdfFilename(String username, Long patientId) {
		return patientPdfPortalService.getPatientPdfFilename(username, patientId);
	}

	public byte[] getMyPatientPdf(String username) {
		return patientPdfPortalService.getMyPatientPdf(username);
	}

	public String getMyPatientPdfFilename(String username) {
		return patientPdfPortalService.getMyPatientPdfFilename(username);
	}

	@Transactional
	public AppointmentDto requestAppointment(String username, CreateAppointmentRequest request) {
		return appointmentPortalService.requestAppointment(username, request);
	}

	@Transactional
	public AppointmentDto cancelAppointment(String username, Long appointmentId) {
		return appointmentPortalService.cancelAppointment(username, appointmentId);
	}

	@Transactional
	public PrescriptionDto createPrescription(String username, CreatePrescriptionRequest request) {
		return clinicalRecordPortalService.createPrescription(username, request);
	}

	@Transactional
	public PrescriptionDto updatePrescriptionActive(String username, Long prescriptionId, UpdatePrescriptionStatusRequest request) {
		return clinicalRecordPortalService.updatePrescriptionActive(username, prescriptionId, request);
	}

	@Transactional
	public MedicalReportDto createMedicalReport(String username, CreateMedicalReportRequest request) {
		return clinicalRecordPortalService.createMedicalReport(username, request);
	}

	@Transactional
	public MedicalTestDto createMedicalTest(String username, CreateMedicalTestRequest request) {
		return clinicalRecordPortalService.createMedicalTest(username, request);
	}

	@Transactional
	public VaccineDto createVaccine(String username, CreateVaccineRequest request) {
		return clinicalRecordPortalService.createVaccine(username, request);
	}

	private UserAccount findUser(String username) {
		return commonService.findUser(username);
	}

	// Keep displayed appointment statuses consistent when the portal loads.
	private void completePastAppointments() {
		appointmentRepository.completePastScheduledAppointments(
				AppointmentStatus.SCHEDULED,
				AppointmentStatus.COMPLETED,
				LocalDateTime.now()
		);
	}

	// Keep expired prescriptions from appearing as active when the portal loads.
	private void deactivateExpiredPrescriptions() {
		prescriptionRepository.deactivateExpiredPrescriptions(LocalDate.now());
	}

	private Patient findPatient(String username) {
		return commonService.findPatient(username);
	}

	private Professional findProfessional(String username) {
		return commonService.findProfessional(username);
	}

	private Patient findPatientById(Long patientId) {
		return commonService.findPatientById(patientId);
	}

	private void requireRole(UserAccount user, Role expectedRole, String message) {
		commonService.requireRole(user, expectedRole, message);
	}

	private void updatePatientProfile(String username, UpdateProfileRequest request) {
		Patient patient = findPatient(username);
		patient.setDateOfBirth(request.dateOfBirth());
		patient.setInsuranceNumber(trimToNull(request.insuranceNumber()));
		patient.setBloodType(trimToNull(request.bloodType()));
		patient.setAllergies(trimToNull(request.allergies()));
	}

	private void updateProfessionalProfile(String username, UpdateProfileRequest request) {
		Professional professional = findProfessional(username);
		professional.setSpecialty(requiredTrim(request.specialty(), "La especialidad es obligatoria"));
		professional.setLicenseNumber(requiredTrim(request.licenseNumber(), "El número de licencia es obligatorio"));
	}

	private String trimToNull(String value) {
		return commonService.trimToNull(value);
	}

	private String requiredTrim(String value, String message) {
		String trimmed = trimToNull(value);
		if (trimmed == null) {
			throw new ResponseStatusException(BAD_REQUEST, message);
		}
		return trimmed;
	}

	private UserProfileDto toUserProfileDto(UserAccount user) {
		if (user.getRole() == Role.PATIENT) {
			Patient patient = findPatient(user.getUsername());
			return userProfileDto(
					user,
					patient.getDateOfBirth(),
					patient.getInsuranceNumber(),
					patient.getBloodType(),
					patient.getAllergies(),
					null,
					null
			);
		}

		if (user.getRole() == Role.ADMIN) {
			return userProfileDto(
					user,
					null,
					null,
					null,
					null,
					null,
					null
			);
		}

		Professional professional = findProfessional(user.getUsername());
		return userProfileDto(
				user,
				null,
				null,
				null,
				null,
				professional.getSpecialty(),
				professional.getLicenseNumber()
		);
	}

	private UserProfileDto userProfileDto(
			UserAccount user,
			LocalDate dateOfBirth,
			String insuranceNumber,
			String bloodType,
			String allergies,
			String specialty,
			String licenseNumber
	) {
		return new UserProfileDto(
				user.getUsername(),
				user.getFullName(),
				user.getEmail(),
				user.getDocumentNumber(),
				user.getRole().name(),
				dateOfBirth,
				insuranceNumber,
				bloodType,
				allergies,
				specialty,
				licenseNumber
		);
	}

}
