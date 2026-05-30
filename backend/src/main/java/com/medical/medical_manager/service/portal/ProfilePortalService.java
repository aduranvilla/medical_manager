package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.dto.UpdatePasswordRequest;
import com.medical.medical_manager.dto.UpdateProfileRequest;
import com.medical.medical_manager.dto.UserProfileDto;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class ProfilePortalService {
	private final UserAccountRepository userAccountRepository;
	private final PasswordEncoder passwordEncoder;
	private final PortalCommonService commonService;

	ProfilePortalService(
			UserAccountRepository userAccountRepository,
			PasswordEncoder passwordEncoder,
			PortalCommonService commonService
	) {
		this.userAccountRepository = userAccountRepository;
		this.passwordEncoder = passwordEncoder;
		this.commonService = commonService;
	}

	UserProfileDto getProfile(String username) {
		return toUserProfileDto(commonService.findUser(username));
	}

	@Transactional
	UserProfileDto updateProfile(String username, UpdateProfileRequest request) {
		UserAccount user = commonService.findUser(username);
		String email = request.email().trim();
		if (userAccountRepository.existsByEmailAndUsernameNot(email, username)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese email");
		}
		String documentNumber = commonService.trimToNull(request.documentNumber());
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
	void updatePassword(String username, UpdatePasswordRequest request) {
		UserAccount user = commonService.findUser(username);
		if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
			throw new ResponseStatusException(BAD_REQUEST, "La contraseña actual no es correcta");
		}

		user.setPassword(passwordEncoder.encode(request.newPassword()));
	}

	private void updatePatientProfile(String username, UpdateProfileRequest request) {
		Patient patient = commonService.findPatient(username);
		patient.setDateOfBirth(request.dateOfBirth());
		patient.setInsuranceNumber(commonService.trimToNull(request.insuranceNumber()));
		patient.setBloodType(commonService.trimToNull(request.bloodType()));
		patient.setAllergies(commonService.trimToNull(request.allergies()));
	}

	private void updateProfessionalProfile(String username, UpdateProfileRequest request) {
		Professional professional = commonService.findProfessional(username);
		professional.setSpecialty(requiredTrim(request.specialty(), "La especialidad es obligatoria"));
		professional.setLicenseNumber(requiredTrim(request.licenseNumber(), "El número de licencia es obligatorio"));
	}

	private String requiredTrim(String value, String message) {
		String trimmed = commonService.trimToNull(value);
		if (trimmed == null) {
			throw new ResponseStatusException(BAD_REQUEST, message);
		}
		return trimmed;
	}

	private UserProfileDto toUserProfileDto(UserAccount user) {
		if (user.getRole() == Role.PATIENT) {
			Patient patient = commonService.findPatient(user.getUsername());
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

		Professional professional = commonService.findProfessional(user.getUsername());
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
