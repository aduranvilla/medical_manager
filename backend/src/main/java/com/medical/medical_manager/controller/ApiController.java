package com.medical.medical_manager.controller;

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
import com.medical.medical_manager.dto.common.PageResponse;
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
public class ApiController {
	private static final int DEFAULT_PAGE = 0;
	private static final int DEFAULT_PAGE_SIZE = 20;
	private static final int MAX_PAGE_SIZE = 100;

	private final PortalService portalService;

	public ApiController(PortalService portalService) {
		this.portalService = portalService;
	}

	@GetMapping("/users/me")
	public AuthenticatedUserDto me(Authentication authentication) {
		return portalService.getCurrentUser(username(authentication));
	}

	@GetMapping("/patients/me/document")
	public ResponseEntity<byte[]> myClinicalPdf(Authentication authentication) {
		return pdfResponse(portalService.downloadMyPatientPdf(username(authentication)));
	}

	@GetMapping("/profiles/me")
	public UserProfileDto profile(Authentication authentication) {
		return portalService.getProfile(username(authentication));
	}

	@GetMapping("/alerts")
	public PageResponse<AlertDto> alerts(
		Authentication authentication,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getPatientAlerts(username(authentication)), page, size);
	}

	@GetMapping("/quick-notes")
	public PageResponse<QuickNoteDto> quickNotes(
		Authentication authentication,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getQuickNotes(username(authentication)), page, size);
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

	@PostMapping(path = "/profiles/me/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ProfileImageDto> uploadProfileImage(
		Authentication authentication,
		@RequestParam("file") MultipartFile file
	) {
		ProfileImageDto profileImage = portalService.uploadProfileImage(username(authentication), file);
		return createdResponse("/profiles/me/image", profileImage);
	}

	@GetMapping("/profiles/me/image")
	public ResponseEntity<byte[]> downloadProfileImage(Authentication authentication) {
		DownloadedProfileImage download = portalService.downloadProfileImage(username(authentication));
		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + download.filename() + "\"")
			.contentType(MediaType.parseMediaType(download.contentType()))
			.body(download.content());
	}

	@DeleteMapping("/profiles/me/image")
	public void deleteProfileImage(Authentication authentication) {
		portalService.deleteProfileImage(username(authentication));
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
		@RequestParam(required = false) Long professionalId,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getMedicalReports(username(authentication), patientId, professionalId), page, size);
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

	@GetMapping("/message-conversations")
	public PageResponse<MessageConversationDto> messageConversations(
		Authentication authentication,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE) int page,
		@RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
	) {
		return pageResponse(portalService.getMessageConversations(username(authentication)), page, size);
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

	@GetMapping("/patients/{patientId}/document")
	public ResponseEntity<byte[]> patientPdf(
		Authentication authentication,
		@PathVariable Long patientId
	) {
		return pdfResponse(portalService.downloadPatientPdf(username(authentication), patientId));
	}

	private ResponseEntity<byte[]> pdfResponse(DownloadedPdfDocument download) {
		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + download.filename() + "\"")
			.contentType(MediaType.APPLICATION_PDF)
			.body(download.content());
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

	@PostMapping(path = "/medical-reports/{medicalReportId}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ClinicalDocumentDto> uploadMedicalReportDocument(
		Authentication authentication,
		@PathVariable Long medicalReportId,
		@RequestParam("file") MultipartFile file
	) {
		ClinicalDocumentDto document = portalService.uploadMedicalReportDocument(username(authentication), medicalReportId, file);
		String path = "/medical-reports/" + medicalReportId + "/document";
		return createdResponse(path, document);
	}

	@GetMapping("/medical-reports/{medicalReportId}/document")
	public ResponseEntity<byte[]> downloadMedicalReportDocument(
		Authentication authentication,
		@PathVariable Long medicalReportId
	) {
		return pdfResponse(portalService.downloadMedicalReportDocument(username(authentication), medicalReportId));
	}

	@PostMapping("/medical-tests")
	public ResponseEntity<MedicalTestDto> createMedicalTest(
		Authentication authentication,
		@Valid @RequestBody CreateMedicalTestRequest request
	) {
		MedicalTestDto medicalTest = portalService.createMedicalTest(username(authentication), request);
		return createdResponse("/medical-tests/" + medicalTest.id(), medicalTest);
	}

	@PostMapping(path = "/medical-tests/{medicalTestId}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ClinicalDocumentDto> uploadMedicalTestDocument(
		Authentication authentication,
		@PathVariable Long medicalTestId,
		@RequestParam("file") MultipartFile file
	) {
		ClinicalDocumentDto document = portalService.uploadMedicalTestDocument(username(authentication), medicalTestId, file);
		String path = "/medical-tests/" + medicalTestId + "/document";
		return createdResponse(path, document);
	}

	@GetMapping("/medical-tests/{medicalTestId}/document")
	public ResponseEntity<byte[]> downloadMedicalTestDocument(
		Authentication authentication,
		@PathVariable Long medicalTestId
	) {
		return pdfResponse(portalService.downloadMedicalTestDocument(username(authentication), medicalTestId));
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

	@PostMapping("/quick-notes")
	public ResponseEntity<QuickNoteDto> createQuickNote(
		Authentication authentication,
		@Valid @RequestBody CreateQuickNoteRequest request
	) {
		QuickNoteDto note = portalService.createQuickNote(username(authentication), request);
		return createdResponse("/quick-notes/" + note.id(), note);
	}

	@PutMapping("/quick-notes/{quickNoteId}/done")
	public QuickNoteDto updateQuickNoteDone(
		Authentication authentication,
		@PathVariable Long quickNoteId,
		@Valid @RequestBody UpdateQuickNoteDoneRequest request
	) {
		return portalService.updateQuickNoteDone(username(authentication), quickNoteId, request);
	}

	@DeleteMapping("/quick-notes/{quickNoteId}")
	public void deleteQuickNote(
		Authentication authentication,
		@PathVariable Long quickNoteId
	) {
		portalService.deleteQuickNote(username(authentication), quickNoteId);
	}

	@PutMapping("/messages/read-status")
	public List<MessageDto> markMessageConversationAsRead(
		Authentication authentication,
		@RequestParam(required = false) Long patientId,
		@RequestParam(required = false) Long professionalId
	) {
		return portalService.setMessageConversationAsRead(username(authentication), patientId, professionalId);
	}

	private String username(Authentication authentication) {
		return authentication.getName();
	}

	private <T> ResponseEntity<T> createdResponse(String resourcePath, T responseBody) {
		URI location = URI.create("/api/v1" + resourcePath);
		return ResponseEntity.created(location).body(responseBody);
	}

	private <T> PageResponse<T> pageResponse(List<T> allItems, int page, int size) {
		validatePagination(page, size);
		int totalElements = allItems.size();
		int totalPages = (int) Math.ceil((double) totalElements / size);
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
		boolean invalidSize = false;
		if (size < 1) {
			invalidSize = true;
		}
		if (size > MAX_PAGE_SIZE) {
			invalidSize = true;
		}
		if (invalidSize) {
			throw new ResponseStatusException(BAD_REQUEST, "El tamaño de página debe estar entre 1 y " + MAX_PAGE_SIZE);
		}
	}
}
