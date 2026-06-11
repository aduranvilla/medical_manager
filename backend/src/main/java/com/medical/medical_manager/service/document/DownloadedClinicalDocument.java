package com.medical.medical_manager.service.document;

public record DownloadedClinicalDocument(
	String filename,
	byte[] content
) {
}
