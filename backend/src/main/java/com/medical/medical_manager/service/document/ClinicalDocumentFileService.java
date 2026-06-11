package com.medical.medical_manager.service.document;

import com.medical.medical_manager.model.ClinicalDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.io.InputStream;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
public class ClinicalDocumentFileService {
	private static final long MAX_PDF_BYTES = 10 * 1024 * 1024;

	public record UploadedClinicalDocument(
		String originalFilename,
		String contentType,
		Long sizeBytes,
		byte[] content
	) {
	}

	public UploadedClinicalDocument preparePdf(MultipartFile file) {
		validatePdf(file);
		try {
			return new UploadedClinicalDocument(
				safeFilename(file.getOriginalFilename()),
				"application/pdf",
				file.getSize(),
				file.getBytes()
			);
		} catch (IOException exception) {
			throw new ResponseStatusException(BAD_REQUEST, "No se pudo leer el PDF adjunto", exception);
		}
	}

	public byte[] readContent(ClinicalDocument document) {
		return document.getContent();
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
			boolean invalidHeader = false;
			if (header.length < 4) {
				invalidHeader = true;
			} else if (header[0] != '%') {
				invalidHeader = true;
			} else if (header[1] != 'P') {
				invalidHeader = true;
			} else if (header[2] != 'D') {
				invalidHeader = true;
			} else if (header[3] != 'F') {
				invalidHeader = true;
			}
			if (invalidHeader) {
				throw new ResponseStatusException(BAD_REQUEST, "El archivo adjunto no parece un PDF válido");
			}
		} catch (IOException exception) {
			throw new ResponseStatusException(BAD_REQUEST, "No se pudo validar el PDF", exception);
		}
	}

	private String safeFilename(String filename) {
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
}
