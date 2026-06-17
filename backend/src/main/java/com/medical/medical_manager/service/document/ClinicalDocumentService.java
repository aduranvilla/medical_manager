package com.medical.medical_manager.service.document;

import com.medical.medical_manager.dto.clinical.ClinicalDocumentDto;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.ClinicalDocument;
import com.medical.medical_manager.model.MedicalReport;
import com.medical.medical_manager.model.MedicalTest;
import com.medical.medical_manager.repository.ClinicalDocumentRepository;
import com.medical.medical_manager.repository.MedicalReportRepository;
import com.medical.medical_manager.repository.MedicalTestRepository;
import com.medical.medical_manager.service.clinical.ClinicalRecordAccessPolicy;
import com.medical.medical_manager.service.clinical.CurrentUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class ClinicalDocumentService {
	private static final long MAX_PDF_BYTES = 10 * 1024 * 1024;

	private final MedicalReportRepository medicalReportRepository;
	private final MedicalTestRepository medicalTestRepository;
	private final ClinicalDocumentRepository documentRepository;
	private final ClinicalRecordAccessPolicy accessPolicy;
	private final S3StorageService s3StorageService;

	public ClinicalDocumentService(
		MedicalReportRepository medicalReportRepository,
		MedicalTestRepository medicalTestRepository,
		ClinicalDocumentRepository documentRepository,
		ClinicalRecordAccessPolicy accessPolicy,
		S3StorageService s3StorageService
	) {
		this.medicalReportRepository = medicalReportRepository;
		this.medicalTestRepository = medicalTestRepository;
		this.documentRepository = documentRepository;
		this.accessPolicy = accessPolicy;
		this.s3StorageService = s3StorageService;
	}

	@Transactional
	public ClinicalDocumentDto uploadMedicalReportDocument(String username, Long medicalReportId, MultipartFile file) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede adjuntar documentos a informes médicos");
		MedicalReport report = findMedicalReportById(medicalReportId);
		accessPolicy.checkCanAccessClinicalRecord(currentUser, report.getPatient().getId(), report.getProfessional().getId(), "adjuntar documentos a un informe médico");
		if (documentRepository.existsByMedicalReportId(medicalReportId)) {
			throw new ResponseStatusException(BAD_REQUEST, "El informe médico ya tiene un documento adjunto");
		}
		return saveDocument(currentUser, preparePdf(file), document -> document.setMedicalReport(report));
	}

	@Transactional
	public ClinicalDocumentDto uploadMedicalTestDocument(String username, Long medicalTestId, MultipartFile file) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		accessPolicy.checkIsProfessional(currentUser, "Solo un profesional puede adjuntar documentos a pruebas médicas");
		MedicalTest medicalTest = findMedicalTestById(medicalTestId);
		accessPolicy.checkCanAccessClinicalRecord(currentUser, medicalTest.getPatient().getId(), medicalTest.getProfessional().getId(), "adjuntar documentos a una prueba médica");
		if (documentRepository.existsByMedicalTestId(medicalTestId)) {
			throw new ResponseStatusException(BAD_REQUEST, "La prueba médica ya tiene un documento adjunto");
		}
		return saveDocument(currentUser, preparePdf(file), document -> document.setMedicalTest(medicalTest));
	}

	public DownloadedPdfDocument downloadMedicalReportDocument(String username, Long medicalReportId) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		MedicalReport report = findMedicalReportById(medicalReportId);
		accessPolicy.checkCanAccessClinicalRecord(currentUser, report.getPatient().getId(), report.getProfessional().getId(), "descargar el documento de un informe médico");
		return downloadDocument(findDocumentByMedicalReportId(medicalReportId));
	}

	public DownloadedPdfDocument downloadMedicalTestDocument(String username, Long medicalTestId) {
		CurrentUserContext currentUser = accessPolicy.currentUser(username);
		MedicalTest medicalTest = findMedicalTestById(medicalTestId);
		accessPolicy.checkCanAccessClinicalRecord(currentUser, medicalTest.getPatient().getId(), medicalTest.getProfessional().getId(), "descargar el documento de una prueba médica");
		return downloadDocument(findDocumentByMedicalTestId(medicalTestId));
	}

	private DownloadedPdfDocument downloadDocument(ClinicalDocument document) {
		return new DownloadedPdfDocument(document.getOriginalFilename(), documentContent(document));
	}

	private ClinicalDocumentDto saveDocument(
		CurrentUserContext currentUser,
		UploadedClinicalDocument uploadedDocument,
		Consumer<ClinicalDocument> ownerSetter
	) {
		ClinicalDocument document = new ClinicalDocument();
		ownerSetter.accept(document);
		document.setUploadedBy(currentUser.user());
		document.setOriginalFilename(uploadedDocument.originalFilename());
		document.setContentType(uploadedDocument.contentType());
		document.setSizeBytes(uploadedDocument.sizeBytes());
		if (s3StorageService.isEnabled()) {
			String s3Key = clinicalDocumentKey(document);
			s3StorageService.upload(s3Key, uploadedDocument.contentType(), uploadedDocument.content());
			document.setS3Key(s3Key);
			document.setContent(null);
		} else {
			document.setS3Key(null);
			document.setContent(uploadedDocument.content());
		}
		document.setUploadedAt(LocalDateTime.now());
		return mapClinicalDocumentDto(documentRepository.save(document));
	}

	private byte[] documentContent(ClinicalDocument document) {
		if (StringUtils.hasText(document.getS3Key())) {
			return s3StorageService.download(document.getS3Key());
		}
		return document.getContent();
	}

	private String clinicalDocumentKey(ClinicalDocument document) {
		if (document.getMedicalReport() != null) {
			return "clinical-documents/reports/" + document.getMedicalReport().getId() + "/" + UUID.randomUUID() + ".pdf";
		}
		if (document.getMedicalTest() != null) {
			return "clinical-documents/tests/" + document.getMedicalTest().getId() + "/" + UUID.randomUUID() + ".pdf";
		}
		return "clinical-documents/unassigned/" + UUID.randomUUID() + ".pdf";
	}

	private UploadedClinicalDocument preparePdf(MultipartFile file) {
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
			if (hasInvalidPdfHeader(header)) {
				throw new ResponseStatusException(BAD_REQUEST, "El archivo adjunto no parece un PDF válido");
			}
		} catch (IOException exception) {
			throw new ResponseStatusException(BAD_REQUEST, "No se pudo validar el PDF", exception);
		}
	}

	private boolean hasInvalidPdfHeader(byte[] header) {
		if (header.length < 4) {
			return true;
		}
		return header[0] != '%' || header[1] != 'P' || header[2] != 'D' || header[3] != 'F';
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

	private ClinicalDocument findDocumentByMedicalReportId(Long medicalReportId) {
		Optional<ClinicalDocument> document = documentRepository.findByMedicalReportId(medicalReportId);
		if (document.isEmpty()) {
			throw new ResourceNotFoundException("Documento adjunto no encontrado para informe médico: " + medicalReportId);
		}
		return document.get();
	}

	private ClinicalDocument findDocumentByMedicalTestId(Long medicalTestId) {
		Optional<ClinicalDocument> document = documentRepository.findByMedicalTestId(medicalTestId);
		if (document.isEmpty()) {
			throw new ResourceNotFoundException("Documento adjunto no encontrado para prueba médica: " + medicalTestId);
		}
		return document.get();
	}

	private MedicalReport findMedicalReportById(Long medicalReportId) {
		Optional<MedicalReport> report = medicalReportRepository.findById(medicalReportId);
		if (report.isEmpty()) {
			throw new ResourceNotFoundException("Informe médico no encontrado: " + medicalReportId);
		}
		return report.get();
	}

	private MedicalTest findMedicalTestById(Long medicalTestId) {
		Optional<MedicalTest> medicalTest = medicalTestRepository.findById(medicalTestId);
		if (medicalTest.isEmpty()) {
			throw new ResourceNotFoundException("Prueba médica no encontrada: " + medicalTestId);
		}
		return medicalTest.get();
	}

	private ClinicalDocumentDto mapClinicalDocumentDto(ClinicalDocument document) {
		return new ClinicalDocumentDto(
			document.getId(),
			document.getOriginalFilename(),
			document.getSizeBytes(),
			document.getUploadedAt()
		);
	}

	private record UploadedClinicalDocument(
		String originalFilename,
		String contentType,
		Long sizeBytes,
		byte[] content
	) {
	}

}
