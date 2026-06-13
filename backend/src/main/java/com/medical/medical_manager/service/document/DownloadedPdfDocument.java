package com.medical.medical_manager.service.document;

public record DownloadedPdfDocument(
	String filename,
	byte[] content
) {
}
