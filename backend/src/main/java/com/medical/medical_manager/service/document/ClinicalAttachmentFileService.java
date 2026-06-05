package com.medical.medical_manager.service.document;

import com.medical.medical_manager.model.ClinicalDocumentAttachment;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.io.InputStream;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
public class ClinicalAttachmentFileService {
	private static final long MAX_PDF_BYTES = 10 * 1024 * 1024;

	public PreparedClinicalDocument preparePdf(MultipartFile file) {
		validatePdf(file);
		try {
			return new PreparedClinicalDocument(
				safeOriginalFilename(file.getOriginalFilename()),
				"application/pdf",
				file.getSize(),
				file.getBytes()
			);
		} catch (IOException exception) {
			throw new ResponseStatusException(BAD_REQUEST, "No se pudo leer el PDF adjunto", exception);
		}
	}

	public byte[] readContent(ClinicalDocumentAttachment attachment) {
		return attachment.getContent();
	}

	private void validatePdf(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new ResponseStatusException(BAD_REQUEST, "Debes adjuntar un PDF");
		}
		if (file.getSize() > MAX_PDF_BYTES) {
			throw new ResponseStatusException(BAD_REQUEST, "El PDF no puede superar 10 MB");
		}
		if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
			throw new ResponseStatusException(BAD_REQUEST, "Solo se permiten archivos PDF");
		}
		try (InputStream input = file.getInputStream()) {
			byte[] header = input.readNBytes(4);
			if (header.length < 4 || header[0] != '%' || header[1] != 'P' || header[2] != 'D' || header[3] != 'F') {
				throw new ResponseStatusException(BAD_REQUEST, "El archivo adjunto no parece un PDF válido");
			}
		} catch (IOException exception) {
			throw new ResponseStatusException(BAD_REQUEST, "No se pudo validar el PDF", exception);
		}
	}

	private String safeOriginalFilename(String filename) {
		if (filename == null || filename.isBlank()) {
			return "documento.pdf";
		}
		String safeFilename = filename.replace("\\", "/");
		safeFilename = safeFilename.substring(safeFilename.lastIndexOf('/') + 1).trim();
		safeFilename = safeFilename.replaceAll("[\\r\\n\"]", "_");
		if (safeFilename.isBlank()) {
			return "documento.pdf";
		}
		if (safeFilename.length() > 255) {
			return safeFilename.substring(safeFilename.length() - 255);
		}
		return safeFilename;
	}

	public record PreparedClinicalDocument(
		String originalFilename,
		String contentType,
		Long sizeBytes,
		byte[] content
	) {
	}
}
