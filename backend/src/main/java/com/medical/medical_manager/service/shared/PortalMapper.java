package com.medical.medical_manager.service.shared;

import com.medical.medical_manager.dto.AdminUserDto;
import com.medical.medical_manager.dto.AppointmentDto;
import com.medical.medical_manager.dto.ClinicalAttachmentDto;
import com.medical.medical_manager.dto.MedicalReportDto;
import com.medical.medical_manager.dto.MedicalTestDto;
import com.medical.medical_manager.dto.MessageDto;
import com.medical.medical_manager.dto.PatientDetailsDto;
import com.medical.medical_manager.dto.PrescriptionDto;
import com.medical.medical_manager.dto.VaccineDto;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Message;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Vaccine;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Component
public class PortalMapper {

	public AdminUserDto toAdminUserDto(UserAccount user) {
		return new AdminUserDto(
			user.getId(),
			user.getUsername(),
			user.getFullName(),
			user.getEmail(),
			user.getDocumentNumber(),
			user.getRole().name(),
			user.isEnabled()
		);
	}

	public AppointmentDto toAppointmentDto(Appointment appointment) {
		return new AppointmentDto(
			appointment.getId(),
			appointment.getPatient().getId(),
			appointment.getPatient().getUserAccount().getFullName(),
			appointment.getProfessional().getUserAccount().getFullName(),
			appointment.getScheduledAt(),
			appointment.getStatus().name(),
			appointment.getReason(),
			appointment.getNotes()
		);
	}

	public PrescriptionDto toPrescriptionDto(Prescription prescription) {
		boolean active = prescriptionActive(prescription);
		return new PrescriptionDto(
			prescription.getId(),
			prescription.getPatient().getUserAccount().getFullName(),
			prescription.getProfessional().getUserAccount().getFullName(),
			prescription.getMedication(),
			prescription.getDosage(),
			prescription.getInstructions(),
			prescription.getIssuedAt(),
			prescription.getExpiresAt(),
			active,
			prescription.getExpiresAt() == null,
			prescriptionStatus(prescription, active)
		);
	}

	private boolean prescriptionActive(Prescription prescription) {
		return prescription.isActive()
			&& (prescription.getExpiresAt() == null || !prescription.getExpiresAt().isBefore(LocalDate.now()));
	}

	private String prescriptionStatus(Prescription prescription, boolean active) {
		if (!active) {
			return "CADUCADA";
		}
		if (prescription.getExpiresAt() == null) {
			return "CRONICA";
		}
		return "VIGENTE";
	}

	public MedicalReportDto toMedicalReportDto(MedicalReport report) {
		return new MedicalReportDto(
			report.getId(),
			report.getPatient().getUserAccount().getFullName(),
			report.getProfessional().getUserAccount().getFullName(),
			report.getSummary(),
			report.getDiagnosis(),
			report.getTreatmentPlan(),
			report.getCreatedAt(),
			toClinicalAttachmentDtos(report.getAttachments())
		);
	}

	public MedicalTestDto toMedicalTestDto(MedicalTest medicalTest) {
		return new MedicalTestDto(
			medicalTest.getId(),
			medicalTest.getPatient().getUserAccount().getFullName(),
			medicalTest.getProfessional().getUserAccount().getFullName(),
			medicalTest.getTestName(),
			medicalTest.getResult(),
			medicalTest.getPerformedAt(),
			medicalTest.getNotes(),
			toClinicalAttachmentDtos(medicalTest.getAttachments())
		);
	}

	private List<ClinicalAttachmentDto> toClinicalAttachmentDtos(List<com.medical.medical_manager.model.ClinicalDocumentAttachment> attachments) {
		return attachments.stream()
			.sorted(Comparator.comparing(com.medical.medical_manager.model.ClinicalDocumentAttachment::getUploadedAt).reversed())
			.map(attachment -> new ClinicalAttachmentDto(
				attachment.getId(),
				attachment.getOriginalFilename(),
				attachment.getSizeBytes(),
				attachment.getUploadedAt()
			))
			.toList();
	}

	public VaccineDto toVaccineDto(Vaccine vaccine) {
		return new VaccineDto(
			vaccine.getId(),
			vaccine.getPatient().getUserAccount().getFullName(),
			vaccine.getProfessional().getUserAccount().getFullName(),
			vaccine.getName(),
			vaccine.getDose(),
			vaccine.getAdministeredAt(),
			vaccine.getNotes(),
			vaccine.getCreatedAt()
		);
	}

	public PatientDetailsDto toPatientDetailsDto(Patient patient) {
		UserAccount user = patient.getUserAccount();
		return new PatientDetailsDto(
			patient.getId(),
			user.getUsername(),
			user.getFullName(),
			user.getEmail(),
			user.getDocumentNumber(),
			patient.getDateOfBirth(),
			patient.getInsuranceNumber(),
			patient.getBloodType(),
			patient.getAllergies(),
			user.isEnabled()
		);
	}

	public MessageDto toMessageDto(Message message, UserAccount currentUser) {
		UserAccount sender = message.getSenderUser();
		UserAccount recipient = message.getRecipientUser();
		return new MessageDto(
			message.getId(),
			message.getPatient().getId(),
			message.getPatient().getUserAccount().getFullName(),
			message.getProfessional().getId(),
			message.getProfessional().getUserAccount().getFullName(),
			sender.getUsername(),
			sender.getFullName(),
			sender.getRole().name(),
			recipient.getUsername(),
			recipient.getFullName(),
			message.getContent(),
			message.getSentAt(),
			message.getReadAt(),
			sender.getId().equals(currentUser.getId())
		);
	}
}
