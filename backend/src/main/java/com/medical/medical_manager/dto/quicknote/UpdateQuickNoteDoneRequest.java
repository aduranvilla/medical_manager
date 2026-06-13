package com.medical.medical_manager.dto.quicknote;

import jakarta.validation.constraints.NotNull;

public record UpdateQuickNoteDoneRequest(
	@NotNull
	Boolean done
) {
}
