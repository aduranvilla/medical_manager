package com.medical.medical_manager.service.document;

public record DownloadedProfileImage(
	String filename,
	String contentType,
	byte[] content
) {
}
