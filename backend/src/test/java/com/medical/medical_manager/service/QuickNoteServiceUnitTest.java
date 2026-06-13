package com.medical.medical_manager.service;

import com.medical.medical_manager.dto.quicknote.CreateQuickNoteRequest;
import com.medical.medical_manager.dto.quicknote.QuickNoteDto;
import com.medical.medical_manager.dto.quicknote.UpdateQuickNoteDoneRequest;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.QuickNote;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.QuickNoteRepository;
import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.quicknote.QuickNoteService;
import com.medical.medical_manager.service.shared.CommonService;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuickNoteServiceUnitTest {

	@Mock
	private QuickNoteRepository quickNoteRepository;
	@Mock
	private CommonService commonService;
	@Mock
	private PortalMapper mapper;

	@InjectMocks
	private QuickNoteService quickNoteService;

	@Test
	void shouldCreateQuickNote() {
		UserAccount professionalUser = ServiceTestData.user(2L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		QuickNoteDto expected = new QuickNoteDto(99L, "Revisar analítica", LocalDateTime.now(), false);

		when(commonService.findUser("doctor")).thenReturn(professionalUser);
		when(commonService.findProfessional("doctor")).thenReturn(professional);
		when(quickNoteRepository.save(any(QuickNote.class))).thenAnswer(saveCall -> saveCall.getArgument(0));
		when(mapper.mapQuickNoteDto(any(QuickNote.class))).thenReturn(expected);

		QuickNoteDto result = quickNoteService.createQuickNote(
			"doctor",
			new CreateQuickNoteRequest(" Revisar analítica ")
		);

		assertThat(result).isEqualTo(expected);
		ArgumentCaptor<QuickNote> quickNoteCaptor = ArgumentCaptor.forClass(QuickNote.class);
		verify(quickNoteRepository).save(quickNoteCaptor.capture());
		QuickNote saved = quickNoteCaptor.getValue();
		assertThat(saved.getProfessional()).isEqualTo(professional);
		assertThat(saved.getContent()).isEqualTo("Revisar analítica");
		assertThat(saved.isDone()).isFalse();
		assertThat(saved.getCreatedAt()).isNotNull();
	}

	@Test
	void shouldUpdateQuickNoteDone() {
		UserAccount professionalUser = ServiceTestData.user(2L, "doctor", "Doctor", Role.PROFESSIONAL);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		QuickNote note = new QuickNote();
		note.setId(99L);
		note.setProfessional(professional);
		note.setContent("Llamar paciente");
		note.setDone(false);
		note.setCreatedAt(LocalDateTime.now());
		QuickNoteDto expected = new QuickNoteDto(99L, "Llamar paciente", note.getCreatedAt(), true);

		when(commonService.findUser("doctor")).thenReturn(professionalUser);
		when(commonService.findProfessional("doctor")).thenReturn(professional);
		when(quickNoteRepository.findByIdAndProfessionalId(99L, 20L)).thenReturn(Optional.of(note));
		when(mapper.mapQuickNoteDto(note)).thenReturn(expected);

		QuickNoteDto result = quickNoteService.updateQuickNoteDone(
			"doctor",
			99L,
			new UpdateQuickNoteDoneRequest(true)
		);

		assertThat(result).isEqualTo(expected);
		assertThat(note.isDone()).isTrue();
	}

	@Test
	void shouldRejectQuickNotesForPatients() {
		UserAccount patientUser = ServiceTestData.user(1L, "patient", "Paciente", Role.PATIENT);
		when(commonService.findUser("patient")).thenReturn(patientUser);
		doThrow(new ResponseStatusException(
			org.springframework.http.HttpStatus.FORBIDDEN,
			"Solo un profesional puede gestionar notas rápidas"
		)).when(commonService).requireRole(
			eq(patientUser),
			eq(Role.PROFESSIONAL),
			eq("Solo un profesional puede gestionar notas rápidas")
		);

		assertThatThrownBy(() -> quickNoteService.getQuickNotes("patient"))
			.isInstanceOf(ResponseStatusException.class)
			.hasMessageContaining("Solo un profesional puede gestionar notas rápidas");
	}
}
