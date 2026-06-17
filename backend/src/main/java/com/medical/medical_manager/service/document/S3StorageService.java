package com.medical.medical_manager.service.document;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

@Service
public class S3StorageService {
	private final boolean enabled;
	private final String bucket;
	private final S3Client s3Client;

	public S3StorageService(
		@Value("${medical-manager.storage.s3.enabled:false}") boolean enabled,
		@Value("${medical-manager.storage.s3.bucket:}") String bucket,
		@Value("${medical-manager.storage.s3.region:eu-south-2}") String region
	) {
		this.enabled = enabled;
		this.bucket = bucket;
		this.s3Client = S3Client.builder()
			.region(Region.of(region))
			.build();
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void upload(String key, String contentType, byte[] content) {
		requireEnabled();
		try {
			PutObjectRequest request = PutObjectRequest.builder()
				.bucket(bucket)
				.key(key)
				.contentType(contentType)
				.build();
			s3Client.putObject(request, RequestBody.fromBytes(content));
		} catch (S3Exception exception) {
			throw new ResponseStatusException(BAD_GATEWAY, "No se pudo subir el archivo a S3", exception);
		}
	}

	public byte[] download(String key) {
		requireEnabled();
		try {
			GetObjectRequest request = GetObjectRequest.builder()
				.bucket(bucket)
				.key(key)
				.build();
			return s3Client.getObjectAsBytes(request).asByteArray();
		} catch (S3Exception exception) {
			throw new ResponseStatusException(BAD_GATEWAY, "No se pudo descargar el archivo de S3", exception);
		}
	}

	public void deleteIfPresent(String key) {
		if (!enabled || !StringUtils.hasText(key)) {
			return;
		}
		try {
			DeleteObjectRequest request = DeleteObjectRequest.builder()
				.bucket(bucket)
				.key(key)
				.build();
			s3Client.deleteObject(request);
		} catch (S3Exception exception) {
			throw new ResponseStatusException(BAD_GATEWAY, "No se pudo eliminar el archivo de S3", exception);
		}
	}

	private void requireEnabled() {
		if (!enabled) {
			throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "El almacenamiento S3 no esta habilitado");
		}
		if (!StringUtils.hasText(bucket)) {
			throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "El bucket S3 no esta configurado");
		}
	}
}
