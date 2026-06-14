package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.dto.admin.AdminUserDto;
import com.medical.medical_manager.dto.appointment.AppointmentDto;
import com.medical.medical_manager.dto.clinical.ClinicalDocumentDto;
import com.medical.medical_manager.dto.clinical.MedicalReportDto;
import com.medical.medical_manager.dto.clinical.MedicalTestDto;
import com.medical.medical_manager.dto.clinical.PrescriptionDto;
import com.medical.medical_manager.dto.clinical.VaccineDto;
import com.medical.medical_manager.dto.message.MessageDto;
import com.medical.medical_manager.dto.patient.PatientDetailsDto;
import com.medical.medical_manager.dto.quicknote.QuickNoteDto;
import com.medical.medical_manager.model.Appointment;
import com.medical.medical_manager.model.ClinicalDocument;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.model.Message;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.QuickNote;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Vaccine;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
public class PortalMapper {

	public AdminUserDto mapAdminUserDto(UserAccount user) {
		return new AdminUserDto(
			user.getId(),
			user.getUsername(),
			user.getFullName(),
			user.getEmail(),
			user.getDocumentNumber(),
			user.getPhoneNumber(),
			user.getRole().name(),
			null,
			null,
			null,
			null,
			user.isEnabled()
		);
	}

	public AppointmentDto mapAppointmentDto(Appointment appointment) {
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

	public PrescriptionDto mapPrescriptionDto(Prescription prescription) {
		boolean active = false;
		if (prescription.isActive()) {
			if (prescription.getExpiresAt() == null) {
				active = true;
			} else if (!prescription.getExpiresAt().isBefore(LocalDate.now())) {
				active = true;
			}
		}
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

	private String prescriptionStatus(Prescription prescription, boolean active) {
		if (!active) {
			return "CADUCADA";
		}
		if (prescription.getExpiresAt() == null) {
			return "CRONICA";
		}
		return "VIGENTE";
	}

	public MedicalReportDto mapMedicalReportDto(MedicalReport report) {
		return new MedicalReportDto(
			report.getId(),
			report.getPatient().getUserAccount().getFullName(),
			report.getProfessional().getUserAccount().getFullName(),
			report.getSummary(),
			report.getDiagnosis(),
			report.getTreatmentPlan(),
			report.getCreatedAt(),
			mapClinicalDocumentDto(report.getDocument())
		);
	}

	public MedicalTestDto mapMedicalTestDto(MedicalTest medicalTest) {
		return new MedicalTestDto(
			medicalTest.getId(),
			medicalTest.getPatient().getUserAccount().getFullName(),
			medicalTest.getProfessional().getUserAccount().getFullName(),
			medicalTest.getTestName(),
			medicalTest.getResult(),
			medicalTest.getPerformedAt(),
			medicalTest.getNotes(),
			mapClinicalDocumentDto(medicalTest.getDocument())
		);
	}

	private ClinicalDocumentDto mapClinicalDocumentDto(ClinicalDocument document) {
		if (document == null) {
			return null;
		}
		return new ClinicalDocumentDto(
			document.getId(),
			document.getOriginalFilename(),
			document.getSizeBytes(),
			document.getUploadedAt()
		);
	}

	public VaccineDto mapVaccineDto(Vaccine vaccine) {
		return new VaccineDto(
			vaccine.getId(),
			vaccine.getPatient().getUserAccount().getFullName(),
			vaccine.getProfessional().getUserAccount().getFullName(),
			vaccine.getName(),
			vaccine.getDose(),
			vaccine.getAdministeredAt(),
			vaccine.getNextDoseAt(),
			vaccine.getNotes(),
			vaccine.getCreatedAt()
		);
	}

	public PatientDetailsDto mapPatientDetailsDto(Patient patient) {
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
			patient.getAddress(),
			user.isEnabled()
		);
	}

	public MessageDto mapMessageDto(Message message, UserAccount currentUser) {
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

	public QuickNoteDto mapQuickNoteDto(QuickNote note) {
		return new QuickNoteDto(
			note.getId(),
			note.getContent(),
			note.getCreatedAt(),
			note.isDone()
		);
	}
}
