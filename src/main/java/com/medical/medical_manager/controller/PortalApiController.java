package com.medical.medical_manager.controller;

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
import com.medical.medical_manager.dto.UpdateProfileRequest;
import com.medical.medical_manager.dto.UserProfileDto;
import com.medical.medical_manager.dto.VaccineDto;
import com.medical.medical_manager.service.PortalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PortalApiController {

	private final PortalService portalService;

	public PortalApiController(PortalService portalService) {
		this.portalService = portalService;
	}

	@GetMapping("/me")
	public AuthenticatedUserDto me(Authentication authentication) {
		return portalService.getCurrentUser(username(authentication));
	}

	@GetMapping("/me/pdf")
	public ResponseEntity<byte[]> myClinicalPdf(Authentication authentication) {
		String username = username(authentication);
		return pdfResponse(
				portalService.getMyPatientPdf(username),
				portalService.getMyPatientPdfFilename(username)
		);
	}

	@GetMapping("/profile")
	public UserProfileDto profile(Authentication authentication) {
		return portalService.getProfile(username(authentication));
	}

	@GetMapping("/alerts")
	public List<PatientAlertDto> alerts(Authentication authentication) {
		return portalService.getPatientAlerts(username(authentication));
	}

	@PutMapping("/profile")
	public UserProfileDto updateProfile(
			Authentication authentication,
			@Valid @RequestBody UpdateProfileRequest request
	) {
		return portalService.updateProfile(username(authentication), request);
	}

	@PutMapping("/profile/password")
	public void updatePassword(
			Authentication authentication,
			@Valid @RequestBody UpdatePasswordRequest request
	) {
		portalService.updatePassword(username(authentication), request);
	}

	@GetMapping("/appointments")
	public List<AppointmentDto> appointments(
			Authentication authentication,
			@RequestParam(required = false) Long patientId
	) {
		return portalService.getAppointments(username(authentication), patientId);
	}

	@GetMapping("/appointments/available-slots")
	public List<String> availableAppointmentSlots(
			Authentication authentication,
			@RequestParam Long professionalId,
			@RequestParam LocalDate date
	) {
		return portalService.getAvailableAppointmentSlots(username(authentication), professionalId, date);
	}

	@GetMapping("/prescriptions")
	public List<PrescriptionDto> prescriptions(
			Authentication authentication,
			@RequestParam(required = false) Long patientId
	) {
		return portalService.getPrescriptions(username(authentication), patientId);
	}

	@GetMapping("/reports")
	public List<MedicalReportDto> reports(
			Authentication authentication,
			@RequestParam(required = false) Long patientId
	) {
		return portalService.getReports(username(authentication), patientId);
	}

	@GetMapping("/medical-tests")
	public List<MedicalTestDto> medicalTests(
			Authentication authentication,
			@RequestParam(required = false) Long patientId,
			@RequestParam(required = false) Long professionalId
	) {
		return portalService.getMedicalTests(username(authentication), patientId, professionalId);
	}

	@GetMapping("/vaccines")
	public List<VaccineDto> vaccines(
			Authentication authentication,
			@RequestParam(required = false) Long patientId
	) {
		return portalService.getVaccines(username(authentication), patientId);
	}

	@GetMapping("/messages/threads")
	public List<MessageThreadDto> messageThreads(Authentication authentication) {
		return portalService.getMessageThreads(username(authentication));
	}

	@GetMapping("/messages")
	public List<MessageDto> messages(
			Authentication authentication,
			@RequestParam(required = false) Long patientId,
			@RequestParam(required = false) Long professionalId
	) {
		return portalService.getMessages(username(authentication), patientId, professionalId);
	}

	@GetMapping("/professionals")
	public List<ProfessionalSummaryDto> professionals() {
		return portalService.getProfessionals();
	}

	@GetMapping("/patients")
	public List<PatientSummaryDto> patients(Authentication authentication) {
		return portalService.getPatients(username(authentication));
	}

	@GetMapping("/patients/{patientId}")
	public PatientDetailsDto patientDetails(
			Authentication authentication,
			@PathVariable Long patientId
	) {
		return portalService.getPatientDetails(username(authentication), patientId);
	}

	@GetMapping("/patients/{patientId}/pdf")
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

	@GetMapping("/admin/users")
	public List<AdminUserDto> adminUsers(Authentication authentication) {
		return portalService.getAdminUsers(username(authentication));
	}

	@PostMapping("/admin/users")
	public AdminUserDto createAdminUser(
			Authentication authentication,
			@Valid @RequestBody CreateAdminUserRequest request
	) {
		return portalService.createAdminUser(username(authentication), request);
	}

	@PutMapping("/admin/users/{userId}")
	public AdminUserDto updateAdminUser(
			Authentication authentication,
			@PathVariable Long userId,
			@Valid @RequestBody UpdateAdminUserRequest request
	) {
		return portalService.updateAdminUser(username(authentication), userId, request);
	}

	@PostMapping("/appointments")
	public AppointmentDto requestAppointment(
			Authentication authentication,
			@Valid @RequestBody CreateAppointmentRequest request
	) {
		return portalService.requestAppointment(username(authentication), request);
	}

	@PutMapping("/appointments/{appointmentId}/cancel")
	public AppointmentDto cancelAppointment(
			Authentication authentication,
			@PathVariable Long appointmentId
	) {
		return portalService.cancelAppointment(username(authentication), appointmentId);
	}

	@PostMapping("/prescriptions")
	public PrescriptionDto createPrescription(
			Authentication authentication,
			@Valid @RequestBody CreatePrescriptionRequest request
	) {
		return portalService.createPrescription(username(authentication), request);
	}

	@PutMapping("/prescriptions/{prescriptionId}/toggle-active")
	public PrescriptionDto togglePrescriptionActive(
			Authentication authentication,
			@PathVariable Long prescriptionId
	) {
		return portalService.togglePrescriptionActive(username(authentication), prescriptionId);
	}

	@PostMapping("/reports")
	public MedicalReportDto createMedicalReport(
			Authentication authentication,
			@Valid @RequestBody CreateMedicalReportRequest request
	) {
		return portalService.createMedicalReport(username(authentication), request);
	}

	@PostMapping("/medical-tests")
	public MedicalTestDto createMedicalTest(
			Authentication authentication,
			@Valid @RequestBody CreateMedicalTestRequest request
	) {
		return portalService.createMedicalTest(username(authentication), request);
	}

	@PostMapping("/vaccines")
	public VaccineDto createVaccine(
			Authentication authentication,
			@Valid @RequestBody CreateVaccineRequest request
	) {
		return portalService.createVaccine(username(authentication), request);
	}

	@PostMapping("/messages")
	public MessageDto createMessage(
			Authentication authentication,
			@Valid @RequestBody CreateMessageRequest request
	) {
		return portalService.createMessage(username(authentication), request);
	}

	@PutMapping("/messages/read")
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
}
