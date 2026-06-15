package com.medical.medical_manager.service.document;

import com.medical.medical_manager.dto.user.ProfileImageDto;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.UserProfileImage;
import com.medical.medical_manager.repository.UserProfileImageRepository;
import com.medical.medical_manager.service.shared.CommonService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.time.LocalDateTime;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class ProfileImageService {
	private static final long MAX_IMAGE_BYTES = 2 * 1024 * 1024;
	private static final String JPEG_CONTENT_TYPE = "image/jpeg";
	private static final String PNG_CONTENT_TYPE = "image/png";

	private final UserProfileImageRepository profileImageRepository;
	private final CommonService commonService;

	public ProfileImageService(
		UserProfileImageRepository profileImageRepository,
		CommonService commonService
	) {
		this.profileImageRepository = profileImageRepository;
		this.commonService = commonService;
	}

	@Transactional
	public ProfileImageDto uploadProfileImage(String username, MultipartFile file) {
		UserAccount user = commonService.findUser(username);
		validateImage(file);
		UserProfileImage profileImage = profileImageRepository.findByUserAccountUsername(username).orElseGet(UserProfileImage::new);
		String contentType = normalizedContentType(file.getContentType());
		profileImage.setUserAccount(user);
		profileImage.setOriginalFilename(defaultFilename(contentType));
		profileImage.setContentType(contentType);
		profileImage.setSizeBytes(file.getSize());
		profileImage.setContent(readImageContent(file));
		profileImage.setUploadedAt(LocalDateTime.now());
		return mapProfileImageDto(profileImageRepository.save(profileImage));
	}

	public DownloadedProfileImage downloadProfileImage(String username) {
		UserProfileImage profileImage = profileImageRepository.findByUserAccountUsername(username)
			.orElseThrow(() -> new ResourceNotFoundException("Imagen de perfil no encontrada para usuario: " + username));
		return new DownloadedProfileImage(
			profileImage.getOriginalFilename(),
			profileImage.getContentType(),
			profileImage.getContent()
		);
	}

	@Transactional
	public void deleteProfileImage(String username) {
		profileImageRepository.deleteByUserAccountUsername(username);
	}

	private byte[] readImageContent(MultipartFile file) {
		try {
			return file.getBytes();
		} catch (IOException exception) {
			throw new ResponseStatusException(BAD_REQUEST, "No se pudo leer la imagen de perfil", exception);
		}
	}

	private void validateImage(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new ResponseStatusException(BAD_REQUEST, "Debes adjuntar una imagen");
		}
		if (file.getSize() > MAX_IMAGE_BYTES) {
			throw new ResponseStatusException(BAD_REQUEST, "La imagen no puede superar 2 MB");
		}
		String contentType = normalizedContentType(file.getContentType());
		if (!isAllowedContentType(contentType)) {
			throw new ResponseStatusException(BAD_REQUEST, "Solo se permiten imagenes JPG o PNG");
		}
	}

	private String normalizedContentType(String contentType) {
		if (contentType == null) {
			return "";
		}
		return contentType.toLowerCase();
	}

	private boolean isAllowedContentType(String contentType) {
		return JPEG_CONTENT_TYPE.equals(contentType) || PNG_CONTENT_TYPE.equals(contentType);
	}

	private String defaultFilename(String contentType) {
		if (PNG_CONTENT_TYPE.equals(contentType)) {
			return "foto-perfil.png";
		}
		return "foto-perfil.jpg";
	}

	private ProfileImageDto mapProfileImageDto(UserProfileImage profileImage) {
		return new ProfileImageDto(
			profileImage.getId(),
			profileImage.getOriginalFilename(),
			profileImage.getSizeBytes(),
			profileImage.getContentType(),
			profileImage.getUploadedAt()
		);
	}

}
