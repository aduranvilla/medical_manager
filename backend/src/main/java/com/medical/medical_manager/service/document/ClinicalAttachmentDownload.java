package com.medical.medical_manager.service.document;

public record ClinicalAttachmentDownload(
	String filename,
	byte[] content
) {
}
