package com.medical.medical_manager.service.quicknote;

import com.medical.medical_manager.dto.quicknote.CreateQuickNoteRequest;
import com.medical.medical_manager.dto.quicknote.QuickNoteDto;
import com.medical.medical_manager.dto.quicknote.UpdateQuickNoteDoneRequest;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.QuickNote;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.QuickNoteRepository;
import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class QuickNoteService {
	private final QuickNoteRepository quickNoteRepository;
	private final CommonService commonService;
	private final PortalMapper mapper;

	QuickNoteService(
		QuickNoteRepository quickNoteRepository,
		CommonService commonService,
		PortalMapper mapper
	) {
		this.quickNoteRepository = quickNoteRepository;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	public List<QuickNoteDto> getQuickNotes(String username) {
		Professional professional = currentProfessional(username);
		List<QuickNoteDto> notes = new ArrayList<>();
		for (QuickNote note : quickNoteRepository.findByProfessionalIdOrderByCreatedAtDesc(professional.getId())) {
			notes.add(mapper.mapQuickNoteDto(note));
		}
		return notes;
	}

	@Transactional
	public QuickNoteDto createQuickNote(String username, CreateQuickNoteRequest request) {
		Professional professional = currentProfessional(username);
		QuickNote note = new QuickNote();
		note.setProfessional(professional);
		note.setContent(request.content().trim());
		note.setDone(false);
		note.setCreatedAt(LocalDateTime.now());
		return mapper.mapQuickNoteDto(quickNoteRepository.save(note));
	}

	@Transactional
	public QuickNoteDto updateQuickNoteDone(String username, Long quickNoteId, UpdateQuickNoteDoneRequest request) {
		QuickNote note = findProfessionalQuickNote(username, quickNoteId);
		note.setDone(request.done());
		return mapper.mapQuickNoteDto(note);
	}

	@Transactional
	public void deleteQuickNote(String username, Long quickNoteId) {
		QuickNote note = findProfessionalQuickNote(username, quickNoteId);
		quickNoteRepository.delete(note);
	}

	private QuickNote findProfessionalQuickNote(String username, Long quickNoteId) {
		Professional professional = currentProfessional(username);
		return quickNoteRepository.findByIdAndProfessionalId(quickNoteId, professional.getId())
			.orElseThrow(() -> new ResourceNotFoundException("Nota rápida no encontrada: " + quickNoteId));
	}

	private Professional currentProfessional(String username) {
		UserAccount user = commonService.findUser(username);
		commonService.requireRole(user, Role.PROFESSIONAL, "Solo un profesional puede gestionar notas rápidas");
		return commonService.findProfessional(username);
	}
}
