package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.dto.admin.AdminMetricsDto;
import com.medical.medical_manager.dto.admin.AdminUserDto;
import com.medical.medical_manager.dto.admin.CreateAdminUserRequest;
import com.medical.medical_manager.dto.admin.UpdateAdminUserRequest;
import com.medical.medical_manager.dto.appointment.AppointmentDto;
import com.medical.medical_manager.dto.appointment.CreateAppointmentRequest;
import com.medical.medical_manager.dto.clinical.ClinicalDocumentDto;
import com.medical.medical_manager.dto.clinical.CreateMedicalReportRequest;
import com.medical.medical_manager.dto.clinical.CreateMedicalTestRequest;
import com.medical.medical_manager.dto.clinical.CreatePrescriptionRequest;
import com.medical.medical_manager.dto.clinical.CreateVaccineRequest;
import com.medical.medical_manager.dto.clinical.MedicalReportDto;
import com.medical.medical_manager.dto.clinical.MedicalTestDto;
import com.medical.medical_manager.dto.clinical.PrescriptionDto;
import com.medical.medical_manager.dto.clinical.VaccineDto;
import com.medical.medical_manager.dto.message.CreateMessageRequest;
import com.medical.medical_manager.dto.message.MessageDto;
import com.medical.medical_manager.dto.message.MessageConversationDto;
import com.medical.medical_manager.dto.alert.AlertDto;
import com.medical.medical_manager.dto.patient.PatientDetailsDto;
import com.medical.medical_manager.dto.patient.PatientSummaryDto;
import com.medical.medical_manager.dto.professional.ProfessionalSummaryDto;
import com.medical.medical_manager.dto.quicknote.CreateQuickNoteRequest;
import com.medical.medical_manager.dto.quicknote.QuickNoteDto;
import com.medical.medical_manager.dto.quicknote.UpdateQuickNoteDoneRequest;
import com.medical.medical_manager.dto.user.AuthenticatedUserDto;
import com.medical.medical_manager.dto.user.ProfileImageDto;
import com.medical.medical_manager.dto.user.UpdatePasswordRequest;
import com.medical.medical_manager.dto.user.UpdateProfileRequest;
import com.medical.medical_manager.dto.user.UserProfileDto;
import com.medical.medical_manager.service.document.DownloadedProfileImage;
import com.medical.medical_manager.service.document.DownloadedPdfDocument;
import com.medical.medical_manager.service.admin.AdminMetricsService;
import com.medical.medical_manager.service.admin.AdminUserService;
import com.medical.medical_manager.service.appointment.AppointmentService;
import com.medical.medical_manager.service.clinical.ClinicalRecordService;
import com.medical.medical_manager.service.directory.DirectoryService;
import com.medical.medical_manager.service.document.ClinicalDocumentService;
import com.medical.medical_manager.service.document.PatientPdfService;
import com.medical.medical_manager.service.document.ProfileImageService;
import com.medical.medical_manager.service.identity.IdentityService;
import com.medical.medical_manager.service.identity.ProfileService;
import com.medical.medical_manager.service.message.MessagingService;
import com.medical.medical_manager.service.alert.AlertService;
import com.medical.medical_manager.service.quicknote.QuickNoteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PortalService {
	private final IdentityService identityService;
	private final ProfileService profileService;
	private final DirectoryService directoryService;
	private final AdminUserService adminUserService;
	private final AdminMetricsService adminMetricsService;
	private final AppointmentService appointmentService;
	private final ClinicalRecordService clinicalRecordService;
	private final ClinicalDocumentService clinicalDocumentService;
	private final ProfileImageService profileImageService;
	private final MessagingService messagingService;
	private final AlertService alertService;
	private final PatientPdfService patientPdfService;
	private final QuickNoteService quickNoteService;

	public PortalService(
		IdentityService identityService,
		ProfileService profileService,
		DirectoryService directoryService,
		AdminUserService adminUserService,
		AdminMetricsService adminMetricsService,
		AppointmentService appointmentService,
		ClinicalRecordService clinicalRecordService,
		ClinicalDocumentService clinicalDocumentService,
		ProfileImageService profileImageService,
		MessagingService messagingService,
		AlertService alertService,
		PatientPdfService patientPdfService,
		QuickNoteService quickNoteService
	) {
		this.identityService = identityService;
		this.profileService = profileService;
		this.directoryService = directoryService;
		this.adminUserService = adminUserService;
		this.adminMetricsService = adminMetricsService;
		this.appointmentService = appointmentService;
		this.clinicalRecordService = clinicalRecordService;
		this.clinicalDocumentService = clinicalDocumentService;
		this.profileImageService = profileImageService;
		this.messagingService = messagingService;
		this.alertService = alertService;
		this.patientPdfService = patientPdfService;
		this.quickNoteService = quickNoteService;
	}

	@Transactional
	public AuthenticatedUserDto getCurrentUser(String username) {
		return identityService.getCurrentUser(username);
	}

	public UserProfileDto getProfile(String username) {
		return profileService.getProfile(username);
	}

	@Transactional
	public UserProfileDto updateProfile(String username, UpdateProfileRequest request) {
		return profileService.updateProfile(username, request);
	}

	@Transactional
	public void updatePassword(String username, UpdatePasswordRequest request) {
		profileService.updatePassword(username, request);
	}

	@Transactional
	public ProfileImageDto uploadProfileImage(String username, MultipartFile file) {
		return profileImageService.uploadProfileImage(username, file);
	}

	public DownloadedProfileImage downloadProfileImage(String username) {
		return profileImageService.downloadProfileImage(username);
	}

	@Transactional
	public void deleteProfileImage(String username) {
		profileImageService.deleteProfileImage(username);
	}

	public List<AdminUserDto> getAdminUsers(String username) {
		return adminUserService.getAdminUsers(username);
	}

	public AdminMetricsDto getAdminMetrics(String username) {
		return adminMetricsService.getAdminMetrics(username);
	}

	@Transactional
	public AdminUserDto createAdminUser(String username, CreateAdminUserRequest request) {
		return adminUserService.createUserAsAdmin(username, request);
	}

	@Transactional
	public AdminUserDto updateAdminUser(String username, Long userId, UpdateAdminUserRequest request) {
		return adminUserService.updateUserAsAdmin(username, userId, request);
	}

	@Transactional
	public void deleteAdminUser(String username, Long userId) {
		adminUserService.deleteUserAsAdmin(username, userId);
	}

	public List<ProfessionalSummaryDto> getProfessionals() {
		return directoryService.getProfessionals();
	}

	public List<PatientSummaryDto> getPatients(String username) {
		return directoryService.getPatients(username);
	}

	public PatientDetailsDto getPatientDetails(String username, Long patientId) {
		return directoryService.getPatientDetails(username, patientId);
	}

	public List<AppointmentDto> getAppointments(String username, Long patientId) {
		return appointmentService.getAppointments(username, patientId);
	}

	public AppointmentDto getAppointment(String username, Long appointmentId) {
		return appointmentService.getAppointment(username, appointmentId);
	}

	public List<String> getAvailableAppointmentSlots(String username, Long professionalId, LocalDate date) {
		return appointmentService.getAvailableAppointmentSlots(username, professionalId, date);
	}

	@Transactional
	public AppointmentDto requestAppointment(String username, CreateAppointmentRequest request) {
		return appointmentService.requestAppointment(username, request);
	}

	@Transactional
	public AppointmentDto cancelAppointment(String username, Long appointmentId) {
		return appointmentService.cancelAppointment(username, appointmentId);
	}

	public List<PrescriptionDto> getPrescriptions(String username, Long patientId) {
		return clinicalRecordService.getPrescriptions(username, patientId);
	}

	public PrescriptionDto getPrescription(String username, Long prescriptionId) {
		return clinicalRecordService.getPrescription(username, prescriptionId);
	}

	public List<MedicalReportDto> getMedicalReports(String username, Long patientId, Long professionalId) {
		return clinicalRecordService.getMedicalReports(username, patientId, professionalId);
	}

	public MedicalReportDto getMedicalReport(String username, Long medicalReportId) {
		return clinicalRecordService.getMedicalReport(username, medicalReportId);
	}

	public List<MedicalTestDto> getMedicalTests(String username, Long patientId, Long professionalId) {
		return clinicalRecordService.getMedicalTests(username, patientId, professionalId);
	}

	public MedicalTestDto getMedicalTest(String username, Long medicalTestId) {
		return clinicalRecordService.getMedicalTest(username, medicalTestId);
	}

	public List<VaccineDto> getVaccines(String username, Long patientId) {
		return clinicalRecordService.getVaccines(username, patientId);
	}

	public VaccineDto getVaccine(String username, Long vaccineId) {
		return clinicalRecordService.getVaccine(username, vaccineId);
	}

	@Transactional
	public PrescriptionDto createPrescription(String username, CreatePrescriptionRequest request) {
		return clinicalRecordService.createPrescription(username, request);
	}

	@Transactional
	public MedicalReportDto createMedicalReport(String username, CreateMedicalReportRequest request) {
		return clinicalRecordService.createMedicalReport(username, request);
	}

	@Transactional
	public ClinicalDocumentDto uploadMedicalReportDocument(String username, Long medicalReportId, MultipartFile file) {
		return clinicalDocumentService.uploadMedicalReportDocument(username, medicalReportId, file);
	}

	public DownloadedPdfDocument downloadMedicalReportDocument(String username, Long medicalReportId) {
		return clinicalDocumentService.downloadMedicalReportDocument(username, medicalReportId);
	}

	@Transactional
	public MedicalTestDto createMedicalTest(String username, CreateMedicalTestRequest request) {
		return clinicalRecordService.createMedicalTest(username, request);
	}

	@Transactional
	public ClinicalDocumentDto uploadMedicalTestDocument(String username, Long medicalTestId, MultipartFile file) {
		return clinicalDocumentService.uploadMedicalTestDocument(username, medicalTestId, file);
	}

	public DownloadedPdfDocument downloadMedicalTestDocument(String username, Long medicalTestId) {
		return clinicalDocumentService.downloadMedicalTestDocument(username, medicalTestId);
	}

	@Transactional
	public VaccineDto createVaccine(String username, CreateVaccineRequest request) {
		return clinicalRecordService.createVaccine(username, request);
	}

	public List<MessageConversationDto> getMessageConversations(String username) {
		return messagingService.getMessageConversations(username);
	}

	@Transactional
	public List<MessageDto> getMessages(String username, Long patientId, Long professionalId) {
		return messagingService.getMessages(username, patientId, professionalId);
	}

	@Transactional
	public MessageDto getMessage(String username, Long messageId) {
		return messagingService.getMessage(username, messageId);
	}

	@Transactional
	public MessageDto createMessage(String username, CreateMessageRequest request) {
		return messagingService.createMessage(username, request);
	}

	@Transactional
	public List<MessageDto> setMessageConversationAsRead(String username, Long patientId, Long professionalId) {
		return messagingService.setMessageConversationAsRead(username, patientId, professionalId);
	}

	public List<AlertDto> getPatientAlerts(String username) {
		return alertService.getPatientAlerts(username);
	}

	public List<QuickNoteDto> getQuickNotes(String username) {
		return quickNoteService.getQuickNotes(username);
	}

	@Transactional
	public QuickNoteDto createQuickNote(String username, CreateQuickNoteRequest request) {
		return quickNoteService.createQuickNote(username, request);
	}

	@Transactional
	public QuickNoteDto updateQuickNoteDone(String username, Long quickNoteId, UpdateQuickNoteDoneRequest request) {
		return quickNoteService.updateQuickNoteDone(username, quickNoteId, request);
	}

	@Transactional
	public void deleteQuickNote(String username, Long quickNoteId) {
		quickNoteService.deleteQuickNote(username, quickNoteId);
	}

	public DownloadedPdfDocument downloadPatientPdf(String username, Long patientId) {
		return patientPdfService.downloadPatientPdf(username, patientId);
	}

	public DownloadedPdfDocument downloadMyPatientPdf(String username) {
		return patientPdfService.downloadMyPatientPdf(username);
	}
}
