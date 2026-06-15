package com.medical.medical_manager.service.identity;

import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.dto.user.UpdatePasswordRequest;
import com.medical.medical_manager.dto.user.UpdateProfileRequest;
import com.medical.medical_manager.dto.user.UserProfileDto;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.UserAccountRepository;
import com.medical.medical_manager.repository.UserProfileImageRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class ProfileService {
	private final UserAccountRepository userAccountRepository;
	private final UserProfileImageRepository profileImageRepository;
	private final PasswordEncoder passwordEncoder;
	private final CommonService commonService;

	ProfileService(
		UserAccountRepository userAccountRepository,
		UserProfileImageRepository profileImageRepository,
		PasswordEncoder passwordEncoder,
		CommonService commonService
	) {
		this.userAccountRepository = userAccountRepository;
		this.profileImageRepository = profileImageRepository;
		this.passwordEncoder = passwordEncoder;
		this.commonService = commonService;
	}

	public UserProfileDto getProfile(String username) {
		return mapUserProfileDto(commonService.findUser(username));
	}

	@Transactional
	public UserProfileDto updateProfile(String username, UpdateProfileRequest request) {
		UserAccount user = commonService.findUser(username);
		String email = request.email().trim();
		if (userAccountRepository.existsDifferentUsernameWithEmail(email, username)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese email");
		}
		String documentNumber = commonService.trimToNull(request.documentNumber());
		if (documentNumber != null) {
			if (userAccountRepository.existsDifferentUsernameWithDocumentNumber(documentNumber, username)) {
				throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese DNI/NIE");
			}
		}

		user.setFullName(request.fullName().trim());
		user.setEmail(email);
		user.setDocumentNumber(documentNumber);
		user.setPhoneNumber(commonService.trimToNull(request.phoneNumber()));

		if (user.getRole() == Role.PATIENT) {
			updatePatientProfile(username, request);
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			updateProfessionalProfile(username, request);
		}

		return mapUserProfileDto(user);
	}

	@Transactional
	public void updatePassword(String username, UpdatePasswordRequest request) {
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
		patient.setAddress(commonService.trimToNull(request.address()));
	}

	private void updateProfessionalProfile(String username, UpdateProfileRequest request) {
		Professional professional = commonService.findProfessional(username);
		professional.setSpeciality(requiredTrim(request.speciality(), "La especialidad es obligatoria"));
		professional.setLicenseNumber(requiredTrim(request.licenseNumber(), "El número de licencia es obligatorio"));
	}

	private String requiredTrim(String value, String message) {
		String trimmed = commonService.trimToNull(value);
		if (trimmed == null) {
			throw new ResponseStatusException(BAD_REQUEST, message);
		}
		return trimmed;
	}

	private UserProfileDto mapUserProfileDto(UserAccount user) {
		if (user.getRole() == Role.PATIENT) {
			return patientProfileDto(user, commonService.findPatient(user.getUsername()));
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			return professionalProfileDto(user, commonService.findProfessional(user.getUsername()));
		}
		return adminProfileDto(user);
	}

	private UserProfileDto patientProfileDto(UserAccount user, Patient patient) {
		return new UserProfileDto(
			user.getUsername(),
			user.getFullName(),
			user.getEmail(),
			user.getDocumentNumber(),
			user.getPhoneNumber(),
			user.getRole().name(),
			patient.getDateOfBirth(),
			patient.getInsuranceNumber(),
			patient.getBloodType(),
			patient.getAllergies(),
			patient.getAddress(),
			null,
			null,
			hasProfileImage(user)
		);
	}

	private UserProfileDto professionalProfileDto(UserAccount user, Professional professional) {
		return new UserProfileDto(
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
			null,
			professional.getSpeciality(),
			professional.getLicenseNumber(),
			hasProfileImage(user)
		);
	}

	private UserProfileDto adminProfileDto(UserAccount user) {
		return new UserProfileDto(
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
			null,
			null,
			null,
			hasProfileImage(user)
		);
	}

	private boolean hasProfileImage(UserAccount user) {
		return profileImageRepository.existsByUserAccountUsername(user.getUsername());
	}
}
