package com.medical.medical_manager.dto.quicknote;

import java.time.LocalDateTime;

public record QuickNoteDto(
	Long id,
	String content,
	LocalDateTime createdAt,
	boolean done
) {
}
