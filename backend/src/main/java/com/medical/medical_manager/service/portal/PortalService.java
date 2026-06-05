package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.dto.AdminUserDto;
import com.medical.medical_manager.dto.AdminMetricsDto;
import com.medical.medical_manager.dto.AppointmentDto;
import com.medical.medical_manager.dto.AuthenticatedUserDto;
import com.medical.medical_manager.dto.ClinicalAttachmentDto;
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
import com.medical.medical_manager.dto.UpdateProfileRequest;
import com.medical.medical_manager.dto.UserProfileDto;
import com.medical.medical_manager.dto.VaccineDto;
import com.medical.medical_manager.service.document.ClinicalAttachmentDownload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PortalService {
	private final PortalIdentityService identityService;
	private final ProfilePortalService profilePortalService;
	private final DirectoryPortalService directoryPortalService;
	private final AdminUserPortalService adminUserPortalService;
	private final AdminMetricsPortalService adminMetricsPortalService;
	private final AppointmentPortalService appointmentPortalService;
	private final ClinicalRecordPortalService clinicalRecordPortalService;
	private final MessagingPortalService messagingPortalService;
	private final PatientAlertPortalService patientAlertPortalService;
	private final PatientPdfPortalService patientPdfPortalService;

	public PortalService(
		PortalIdentityService identityService,
		ProfilePortalService profilePortalService,
		DirectoryPortalService directoryPortalService,
		AdminUserPortalService adminUserPortalService,
		AdminMetricsPortalService adminMetricsPortalService,
		AppointmentPortalService appointmentPortalService,
		ClinicalRecordPortalService clinicalRecordPortalService,
		MessagingPortalService messagingPortalService,
		PatientAlertPortalService patientAlertPortalService,
		PatientPdfPortalService patientPdfPortalService
	) {
		this.identityService = identityService;
		this.profilePortalService = profilePortalService;
		this.directoryPortalService = directoryPortalService;
		this.adminUserPortalService = adminUserPortalService;
		this.adminMetricsPortalService = adminMetricsPortalService;
		this.appointmentPortalService = appointmentPortalService;
		this.clinicalRecordPortalService = clinicalRecordPortalService;
		this.messagingPortalService = messagingPortalService;
		this.patientAlertPortalService = patientAlertPortalService;
		this.patientPdfPortalService = patientPdfPortalService;
	}

	@Transactional
	public AuthenticatedUserDto getCurrentUser(String username) {
		return identityService.getCurrentUser(username);
	}

	public UserProfileDto getProfile(String username) {
		return profilePortalService.getProfile(username);
	}

	@Transactional
	public UserProfileDto updateProfile(String username, UpdateProfileRequest request) {
		return profilePortalService.updateProfile(username, request);
	}

	@Transactional
	public void updatePassword(String username, UpdatePasswordRequest request) {
		profilePortalService.updatePassword(username, request);
	}

	public List<AdminUserDto> getAdminUsers(String username) {
		return adminUserPortalService.getAdminUsers(username);
	}

	public AdminMetricsDto getAdminMetrics(String username) {
		return adminMetricsPortalService.getAdminMetrics(username);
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

	public List<ProfessionalSummaryDto> getProfessionals() {
		return directoryPortalService.getProfessionals();
	}

	public List<PatientSummaryDto> getPatients(String username) {
		return directoryPortalService.getPatients(username);
	}

	public PatientDetailsDto getPatientDetails(String username, Long patientId) {
		return directoryPortalService.getPatientDetails(username, patientId);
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

	@Transactional
	public AppointmentDto requestAppointment(String username, CreateAppointmentRequest request) {
		return appointmentPortalService.requestAppointment(username, request);
	}

	@Transactional
	public AppointmentDto cancelAppointment(String username, Long appointmentId) {
		return appointmentPortalService.cancelAppointment(username, appointmentId);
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

	@Transactional
	public PrescriptionDto createPrescription(String username, CreatePrescriptionRequest request) {
		return clinicalRecordPortalService.createPrescription(username, request);
	}

	@Transactional
	public MedicalReportDto createMedicalReport(String username, CreateMedicalReportRequest request) {
		return clinicalRecordPortalService.createMedicalReport(username, request);
	}

	@Transactional
	public ClinicalAttachmentDto uploadMedicalReportAttachment(String username, Long medicalReportId, MultipartFile file) {
		return clinicalRecordPortalService.uploadMedicalReportAttachment(username, medicalReportId, file);
	}

	public ClinicalAttachmentDownload downloadMedicalReportAttachment(String username, Long medicalReportId, Long attachmentId) {
		return clinicalRecordPortalService.downloadMedicalReportAttachment(username, medicalReportId, attachmentId);
	}

	@Transactional
	public MedicalTestDto createMedicalTest(String username, CreateMedicalTestRequest request) {
		return clinicalRecordPortalService.createMedicalTest(username, request);
	}

	@Transactional
	public ClinicalAttachmentDto uploadMedicalTestAttachment(String username, Long medicalTestId, MultipartFile file) {
		return clinicalRecordPortalService.uploadMedicalTestAttachment(username, medicalTestId, file);
	}

	public ClinicalAttachmentDownload downloadMedicalTestAttachment(String username, Long medicalTestId, Long attachmentId) {
		return clinicalRecordPortalService.downloadMedicalTestAttachment(username, medicalTestId, attachmentId);
	}

	@Transactional
	public VaccineDto createVaccine(String username, CreateVaccineRequest request) {
		return clinicalRecordPortalService.createVaccine(username, request);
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

	public List<PatientAlertDto> getPatientAlerts(String username) {
		return patientAlertPortalService.getPatientAlerts(username);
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
}
