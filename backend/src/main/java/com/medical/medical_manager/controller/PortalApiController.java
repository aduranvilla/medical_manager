package com.medical.medical_manager.controller;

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
import com.medical.medical_manager.dto.PageResponse;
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
import com.medical.medical_manager.service.portal.PortalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@RequestMapping("/api/v1")
public class PortalApiController {
	private static final int DEFAULT_PAGE = 0;
	private static final int DEFAULT_PAGE_SIZE = 20;
	private static final int MAX_PAGE_SIZE = 100;

	private final PortalService portalService;

	public PortalApiController(PortalService portalService) {
		this.portalService = portalService;
	}

	@GetMapping("/users/me")
	public AuthenticatedUserDto me(Authentication authentication) {
		return portalService.getCurrentUser(username(authentication));
	}

	@GetMapping("/patients/me/pdfs")
	public ResponseEntity<byte[]> myClinicalPdf(Authentication authentication) {
		String username = username(authentication);
		return pdfResponse(
			portalService.getMyPatientPdf(username),
			portalService.getMyPatientPdfFilename(username)
		);
	}

	@GetMapping("/profiles/me")
	public UserProfileDto profile(Authentication authentication) {
		return portalService.getProfile(username(authentication));
	}

	@GetMapping("/alerts")
	public PageResponse<PatientAlertDto> alerts(
		Authentication authentication,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getPatientAlerts(username(authentication)), page, size);
	}

	@PutMapping("/profiles/me")
	public UserProfileDto updateProfile(
		Authentication authentication,
		@Valid @RequestBody UpdateProfileRequest request
	) {
		return portalService.updateProfile(username(authentication), request);
	}

	@PutMapping("/profiles/me/passwords")
	public void updatePassword(
		Authentication authentication,
		@Valid @RequestBody UpdatePasswordRequest request
	) {
		portalService.updatePassword(username(authentication), request);
	}

	@GetMapping("/appointments")
	public PageResponse<AppointmentDto> appointments(
		Authentication authentication,
		@RequestParam(required = false) Long patientId,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getAppointments(username(authentication), patientId), page, size);
	}

	@GetMapping("/appointments/{appointmentId}")
	public AppointmentDto appointment(
		Authentication authentication,
		@PathVariable Long appointmentId
	) {
		return portalService.getAppointment(username(authentication), appointmentId);
	}

	@GetMapping("/appointment-slots")
	public PageResponse<String> availableAppointmentSlots(
		Authentication authentication,
		@RequestParam Long professionalId,
		@RequestParam LocalDate date,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getAvailableAppointmentSlots(username(authentication), professionalId, date), page, size);
	}

	@GetMapping("/prescriptions")
	public PageResponse<PrescriptionDto> prescriptions(
		Authentication authentication,
		@RequestParam(required = false) Long patientId,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getPrescriptions(username(authentication), patientId), page, size);
	}

	@GetMapping("/prescriptions/{prescriptionId}")
	public PrescriptionDto prescription(
		Authentication authentication,
		@PathVariable Long prescriptionId
	) {
		return portalService.getPrescription(username(authentication), prescriptionId);
	}

	@GetMapping("/medical-reports")
	public PageResponse<MedicalReportDto> reports(
		Authentication authentication,
		@RequestParam(required = false) Long patientId,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getReports(username(authentication), patientId), page, size);
	}

	@GetMapping("/medical-reports/{medicalReportId}")
	public MedicalReportDto medicalReport(
		Authentication authentication,
		@PathVariable Long medicalReportId
	) {
		return portalService.getMedicalReport(username(authentication), medicalReportId);
	}

	@GetMapping("/medical-tests")
	public PageResponse<MedicalTestDto> medicalTests(
		Authentication authentication,
		@RequestParam(required = false) Long patientId,
		@RequestParam(required = false) Long professionalId,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getMedicalTests(username(authentication), patientId, professionalId), page, size);
	}

	@GetMapping("/medical-tests/{medicalTestId}")
	public MedicalTestDto medicalTest(
		Authentication authentication,
		@PathVariable Long medicalTestId
	) {
		return portalService.getMedicalTest(username(authentication), medicalTestId);
	}

	@GetMapping("/vaccines")
	public PageResponse<VaccineDto> vaccines(
		Authentication authentication,
		@RequestParam(required = false) Long patientId,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getVaccines(username(authentication), patientId), page, size);
	}

	@GetMapping("/vaccines/{vaccineId}")
	public VaccineDto vaccine(
		Authentication authentication,
		@PathVariable Long vaccineId
	) {
		return portalService.getVaccine(username(authentication), vaccineId);
	}

	@GetMapping("/message-threads")
	public PageResponse<MessageThreadDto> messageThreads(
		Authentication authentication,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getMessageThreads(username(authentication)), page, size);
	}

	@GetMapping("/messages")
	public PageResponse<MessageDto> messages(
		Authentication authentication,
		@RequestParam(required = false) Long patientId,
		@RequestParam(required = false) Long professionalId,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getMessages(username(authentication), patientId, professionalId), page, size);
	}

	@GetMapping("/messages/{messageId}")
	public MessageDto message(
		Authentication authentication,
		@PathVariable Long messageId
	) {
		return portalService.getMessage(username(authentication), messageId);
	}

	@GetMapping("/professionals")
	public PageResponse<ProfessionalSummaryDto> professionals(
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getProfessionals(), page, size);
	}

	@GetMapping("/patients")
	public PageResponse<PatientSummaryDto> patients(
		Authentication authentication,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getPatients(username(authentication)), page, size);
	}

	@GetMapping("/patients/{patientId}")
	public PatientDetailsDto patientDetails(
		Authentication authentication,
		@PathVariable Long patientId
	) {
		return portalService.getPatientDetails(username(authentication), patientId);
	}

	@GetMapping("/patients/{patientId}/pdfs")
	public ResponseEntity<byte[]> patientPdf(
		Authentication authentication,
		@PathVariable Long patientId
	) {
		String username = username(authentication);
		return pdfResponse(
			portalService.getPatientPdf(username, patientId),
			portalService.getPatientPdfFilename(username, patientId)
		);
	}

	private ResponseEntity<byte[]> pdfResponse(byte[] pdf, String filename) {
		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
			.contentType(MediaType.APPLICATION_PDF)
			.body(pdf);
	}

	@GetMapping("/users")
	public PageResponse<AdminUserDto> adminUsers(
		Authentication authentication,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getAdminUsers(username(authentication)), page, size);
	}

	@GetMapping("/admin/metrics")
	public AdminMetricsDto adminMetrics(Authentication authentication) {
		return portalService.getAdminMetrics(username(authentication));
	}

	@PostMapping("/users")
	public AdminUserDto createAdminUser(
		Authentication authentication,
		@Valid @RequestBody CreateAdminUserRequest request
	) {
		return portalService.createAdminUser(username(authentication), request);
	}

	@PutMapping("/users/{userId}")
	public AdminUserDto updateAdminUser(
		Authentication authentication,
		@PathVariable Long userId,
		@Valid @RequestBody UpdateAdminUserRequest request
	) {
		return portalService.updateAdminUser(username(authentication), userId, request);
	}

	@DeleteMapping("/users/{userId}")
	public void deleteAdminUser(
		Authentication authentication,
		@PathVariable Long userId
	) {
		portalService.deleteAdminUser(username(authentication), userId);
	}

	@PostMapping("/appointments")
	public ResponseEntity<AppointmentDto> requestAppointment(
		Authentication authentication,
		@Valid @RequestBody CreateAppointmentRequest request
	) {
		AppointmentDto appointment = portalService.requestAppointment(username(authentication), request);
		return createdResponse("/appointments/" + appointment.id(), appointment);
	}

	@DeleteMapping("/appointments/{appointmentId}")
	public AppointmentDto cancelAppointment(
		Authentication authentication,
		@PathVariable Long appointmentId
	) {
		return portalService.cancelAppointment(username(authentication), appointmentId);
	}

	@PostMapping("/prescriptions")
	public ResponseEntity<PrescriptionDto> createPrescription(
		Authentication authentication,
		@Valid @RequestBody CreatePrescriptionRequest request
	) {
		PrescriptionDto prescription = portalService.createPrescription(username(authentication), request);
		return createdResponse("/prescriptions/" + prescription.id(), prescription);
	}

	@PostMapping("/medical-reports")
	public ResponseEntity<MedicalReportDto> createMedicalReport(
		Authentication authentication,
		@Valid @RequestBody CreateMedicalReportRequest request
	) {
		MedicalReportDto medicalReport = portalService.createMedicalReport(username(authentication), request);
		return createdResponse("/medical-reports/" + medicalReport.id(), medicalReport);
	}

	@PostMapping(path = "/medical-reports/{medicalReportId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ClinicalAttachmentDto> uploadMedicalReportAttachment(
		Authentication authentication,
		@PathVariable Long medicalReportId,
		@RequestParam("file") MultipartFile file
	) {
		ClinicalAttachmentDto attachment = portalService.uploadMedicalReportAttachment(username(authentication), medicalReportId, file);
		String path = "/medical-reports/" + medicalReportId + "/attachments/" + attachment.id();
		return createdResponse(path, attachment);
	}

	@GetMapping("/medical-reports/{medicalReportId}/attachments/{attachmentId}")
	public ResponseEntity<byte[]> downloadMedicalReportAttachment(
		Authentication authentication,
		@PathVariable Long medicalReportId,
		@PathVariable Long attachmentId
	) {
		return clinicalAttachmentResponse(portalService.downloadMedicalReportAttachment(username(authentication), medicalReportId, attachmentId));
	}

	@PostMapping("/medical-tests")
	public ResponseEntity<MedicalTestDto> createMedicalTest(
		Authentication authentication,
		@Valid @RequestBody CreateMedicalTestRequest request
	) {
		MedicalTestDto medicalTest = portalService.createMedicalTest(username(authentication), request);
		return createdResponse("/medical-tests/" + medicalTest.id(), medicalTest);
	}

	@PostMapping(path = "/medical-tests/{medicalTestId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ClinicalAttachmentDto> uploadMedicalTestAttachment(
		Authentication authentication,
		@PathVariable Long medicalTestId,
		@RequestParam("file") MultipartFile file
	) {
		ClinicalAttachmentDto attachment = portalService.uploadMedicalTestAttachment(username(authentication), medicalTestId, file);
		String path = "/medical-tests/" + medicalTestId + "/attachments/" + attachment.id();
		return createdResponse(path, attachment);
	}

	@GetMapping("/medical-tests/{medicalTestId}/attachments/{attachmentId}")
	public ResponseEntity<byte[]> downloadMedicalTestAttachment(
		Authentication authentication,
		@PathVariable Long medicalTestId,
		@PathVariable Long attachmentId
	) {
		return clinicalAttachmentResponse(portalService.downloadMedicalTestAttachment(username(authentication), medicalTestId, attachmentId));
	}

	@PostMapping("/vaccines")
	public ResponseEntity<VaccineDto> createVaccine(
		Authentication authentication,
		@Valid @RequestBody CreateVaccineRequest request
	) {
		VaccineDto vaccine = portalService.createVaccine(username(authentication), request);
		return createdResponse("/vaccines/" + vaccine.id(), vaccine);
	}

	@PostMapping("/messages")
	public ResponseEntity<MessageDto> createMessage(
		Authentication authentication,
		@Valid @RequestBody CreateMessageRequest request
	) {
		MessageDto message = portalService.createMessage(username(authentication), request);
		return createdResponse("/messages/" + message.id(), message);
	}

	@PutMapping("/message-read-checks")
	public List<MessageDto> markMessageThreadAsRead(
		Authentication authentication,
		@RequestParam(required = false) Long patientId,
		@RequestParam(required = false) Long professionalId
	) {
		return portalService.markMessageThreadAsRead(username(authentication), patientId, professionalId);
	}

	private String username(Authentication authentication) {
		return authentication.getName();
	}

	private <T> ResponseEntity<T> createdResponse(String resourcePath, T responseBody) {
		URI location = URI.create("/api/v1" + resourcePath);
		return ResponseEntity.created(location).body(responseBody);
	}

	private ResponseEntity<byte[]> clinicalAttachmentResponse(ClinicalAttachmentDownload download) {
		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + download.filename() + "\"")
			.contentType(MediaType.APPLICATION_PDF)
			.body(download.content());
	}

	private <T> PageResponse<T> pageResponse(List<T> allItems, int page, int size) {
		validatePagination(page, size);
		int totalElements = allItems.size();
		int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
		int fromIndex = Math.min(page * size, totalElements);
		int toIndex = Math.min(fromIndex + size, totalElements);
		return new PageResponse<>(
			allItems.subList(fromIndex, toIndex),
			page,
			size,
			totalElements,
			totalPages,
			page == 0,
			page >= totalPages - 1
		);
	}

	private void validatePagination(int page, int size) {
		if (page < 0) {
			throw new ResponseStatusException(BAD_REQUEST, "El número de página no puede ser negativo");
		}
		if (size < 1 || size > MAX_PAGE_SIZE) {
			throw new ResponseStatusException(BAD_REQUEST, "El tamaño de página debe estar entre 1 y " + MAX_PAGE_SIZE);
		}
	}
}
