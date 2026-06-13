package com.medical.medical_manager.dto.quicknote;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateQuickNoteRequest(
	@NotBlank
	@Size(max = 280)
	String content
) {
}
