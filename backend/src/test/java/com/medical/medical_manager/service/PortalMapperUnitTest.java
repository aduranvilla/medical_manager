package com.medical.medical_manager.service;

import com.medical.medical_manager.dto.PrescriptionDto;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Prescription;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.service.shared.PortalMapper;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;

class PortalMapperUnitTest {

	private final PortalMapper mapper = new PortalMapper();

	@Test
	void shouldExposeExpiredPrescriptionAsInactiveAndExpired() {
		Prescription prescription = prescription(LocalDate.now().minusDays(1));
		prescription.setActive(true);

		PrescriptionDto dto = mapper.toPrescriptionDto(prescription);

		assertThat(dto.active()).isFalse();
		assertThat(dto.chronic()).isFalse();
		assertThat(dto.status()).isEqualTo("CADUCADA");
	}

	@Test
	void shouldExposeChronicPrescriptionAsActiveAndChronic() {
		Prescription prescription = prescription(null);
		prescription.setActive(true);

		PrescriptionDto dto = mapper.toPrescriptionDto(prescription);

		assertThat(dto.active()).isTrue();
		assertThat(dto.chronic()).isTrue();
		assertThat(dto.status()).isEqualTo("CRONICA");
	}

	private Prescription prescription(LocalDate expiresAt) {
		Patient patient = ServiceTestFixtures.patient(10L, ServiceTestFixtures.user(2L, "patient", "Paciente", Role.PATIENT));
		Professional professional = ServiceTestFixtures.professional(20L, ServiceTestFixtures.user(1L, "doctor", "Doctor", Role.PROFESSIONAL));
		Prescription prescription = new Prescription();
		prescription.setId(99L);
		prescription.setPatient(patient);
		prescription.setProfessional(professional);
		prescription.setMedication("Ibuprofeno");
		prescription.setDosage("600 mg");
		prescription.setInstructions("Cada 8 horas");
		prescription.setIssuedAt(LocalDate.now().minusDays(10));
		prescription.setExpiresAt(expiresAt);
		return prescription;
	}
}
