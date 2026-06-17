package com.medical.medical_manager.service.document;

import com.medical.medical_manager.dto.user.ProfileImageDto;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.UserProfileImage;
import com.medical.medical_manager.repository.UserProfileImageRepository;
import com.medical.medical_manager.service.shared.CommonService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class ProfileImageService {
	private static final long MAX_IMAGE_BYTES = 2 * 1024 * 1024;
	private static final String JPEG_CONTENT_TYPE = "image/jpeg";
	private static final String PNG_CONTENT_TYPE = "image/png";

	private final UserProfileImageRepository profileImageRepository;
	private final CommonService commonService;
	private final S3StorageService s3StorageService;

	public ProfileImageService(
		UserProfileImageRepository profileImageRepository,
		CommonService commonService,
		S3StorageService s3StorageService
	) {
		this.profileImageRepository = profileImageRepository;
		this.commonService = commonService;
		this.s3StorageService = s3StorageService;
	}

	@Transactional
	public ProfileImageDto uploadProfileImage(String username, MultipartFile file) {
		UserAccount user = commonService.findUser(username);
		validateImage(file);
		UserProfileImage profileImage = profileImageRepository.findByUserAccountUsername(username).orElseGet(UserProfileImage::new);
		String contentType = normalizedContentType(file.getContentType());
		byte[] content = readImageContent(file);
		String previousS3Key = profileImage.getS3Key();
		profileImage.setUserAccount(user);
		profileImage.setOriginalFilename(defaultFilename(contentType));
		profileImage.setContentType(contentType);
		profileImage.setSizeBytes(file.getSize());
		if (s3StorageService.isEnabled()) {
			String s3Key = profileImageKey(user.getId(), contentType);
			s3StorageService.upload(s3Key, contentType, content);
			profileImage.setS3Key(s3Key);
			profileImage.setContent(null);
		} else {
			profileImage.setS3Key(null);
			profileImage.setContent(content);
		}
		profileImage.setUploadedAt(LocalDateTime.now());
		UserProfileImage savedProfileImage = profileImageRepository.save(profileImage);
		if (s3StorageService.isEnabled()) {
			s3StorageService.deleteIfPresent(previousS3Key);
		}
		return mapProfileImageDto(savedProfileImage);
	}

	public DownloadedProfileImage downloadProfileImage(String username) {
		UserProfileImage profileImage = profileImageRepository.findByUserAccountUsername(username)
			.orElseThrow(() -> new ResourceNotFoundException("Imagen de perfil no encontrada para usuario: " + username));
		return new DownloadedProfileImage(
			profileImage.getOriginalFilename(),
			profileImage.getContentType(),
			profileImageContent(profileImage)
		);
	}

	@Transactional
	public void deleteProfileImage(String username) {
		profileImageRepository.findByUserAccountUsername(username).ifPresent(profileImage -> {
			s3StorageService.deleteIfPresent(profileImage.getS3Key());
			profileImageRepository.delete(profileImage);
		});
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

	private String profileImageKey(Long userId, String contentType) {
		String extension = PNG_CONTENT_TYPE.equals(contentType) ? "png" : "jpg";
		return "profile-images/" + userId + "/" + UUID.randomUUID() + "." + extension;
	}

	private byte[] profileImageContent(UserProfileImage profileImage) {
		if (StringUtils.hasText(profileImage.getS3Key())) {
			return s3StorageService.download(profileImage.getS3Key());
		}
		return profileImage.getContent();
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
