package com.medical.medical_manager.service;

import com.medical.medical_manager.dto.AdminUserDto;
import com.medical.medical_manager.dto.UpdateAdminUserRequest;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
class AdminUserPortalService {
	private final UserAccountRepository userAccountRepository;
	private final PortalCommonService commonService;
	private final PortalMapper mapper;

	AdminUserPortalService(
			UserAccountRepository userAccountRepository,
			PortalCommonService commonService,
			PortalMapper mapper
	) {
		this.userAccountRepository = userAccountRepository;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	public List<AdminUserDto> getAdminUsers(String username) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede gestionar usuarios");

		List<AdminUserDto> users = new ArrayList<>();
		for (UserAccount user : userAccountRepository.findAllByOrderByFullNameAsc()) {
			users.add(mapper.toAdminUserDto(user));
		}
		return users;
	}

	@Transactional
	public AdminUserDto updateAdminUser(String username, Long userId, UpdateAdminUserRequest request) {
		UserAccount admin = commonService.findUser(username);
		commonService.requireRole(admin, Role.ADMIN, "Solo un administrador puede gestionar usuarios");

		UserAccount user = userAccountRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userId));
		String nextUsername = request.username().trim();
		String nextEmail = request.email().trim();
		String nextDocumentNumber = request.documentNumber().trim();

		validateUniqueUserFields(userId, nextUsername, nextEmail, nextDocumentNumber);
		if (admin.getId().equals(user.getId()) && !request.enabled()) {
			throw new ResponseStatusException(BAD_REQUEST, "No puedes deshabilitar tu propio usuario administrador");
		}

		user.setUsername(nextUsername);
		user.setFullName(request.fullName().trim());
		user.setEmail(nextEmail);
		user.setDocumentNumber(nextDocumentNumber);
		user.setEnabled(request.enabled());

		return mapper.toAdminUserDto(user);
	}

	private void validateUniqueUserFields(Long userId, String username, String email, String documentNumber) {
		if (userAccountRepository.existsByUsernameAndIdNot(username, userId)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese nombre de usuario");
		}
		if (userAccountRepository.existsByEmailAndIdNot(email, userId)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese email");
		}
		if (userAccountRepository.existsByDocumentNumberAndIdNot(documentNumber, userId)) {
			throw new ResponseStatusException(BAD_REQUEST, "Ya existe otro usuario con ese DNI/NIE");
		}
	}
}
