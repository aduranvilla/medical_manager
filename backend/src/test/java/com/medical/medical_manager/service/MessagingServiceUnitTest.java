package com.medical.medical_manager.service;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.service.message.MessagingService;
import com.medical.medical_manager.dto.message.CreateMessageRequest;
import com.medical.medical_manager.dto.message.MessageDto;
import com.medical.medical_manager.model.Message;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessagingServiceUnitTest {

	@Mock
	private MessageRepository messageRepository;
	@Mock
	private CommonService commonService;
	@Mock
	private PortalMapper mapper;

	@InjectMocks
	private MessagingService messagingService;

	@Test
	void shouldCreateMessage() {
		UserAccount patientUser = ServiceTestData.user(1L, "patient", "Paciente", Role.PATIENT);
		UserAccount professionalUser = ServiceTestData.user(2L, "doctor", "Doctor", Role.PROFESSIONAL);
		Patient patient = ServiceTestData.patient(10L, patientUser);
		Professional professional = ServiceTestData.professional(20L, professionalUser);
		MessageDto expected = new MessageDto(
			99L,
			10L,
			"Paciente",
			20L,
			"Doctor",
			"patient",
			"Paciente",
			"PATIENT",
			"doctor",
			"Doctor",
			"Test",
			LocalDateTime.now(),
			null,
			true
		);

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(commonService.findProfessionalById(20L)).thenReturn(professional);
		when(messageRepository.save(any(Message.class))).thenAnswer(saveCall -> saveCall.getArgument(0));
		when(mapper.mapMessageDto(any(Message.class), any(UserAccount.class))).thenReturn(expected);

		MessageDto result = messagingService.createMessage(
			"patient",
			new CreateMessageRequest(null, 20L, " Test ")
		);

		assertThat(result).isEqualTo(expected);
		ArgumentCaptor<Message> Messagecaptor = ArgumentCaptor.forClass(Message.class);
		verify(messageRepository).save(Messagecaptor.capture());
		Message saved = Messagecaptor.getValue();
		assertThat(saved.getPatient()).isEqualTo(patient);
		assertThat(saved.getProfessional()).isEqualTo(professional);
		assertThat(saved.getSenderUser()).isEqualTo(patientUser);
		assertThat(saved.getRecipientUser()).isEqualTo(professionalUser);
		assertThat(saved.getContent()).isEqualTo("Test");
	}

	@Test
	void shouldRejectMessageCreationForAdminUsers() {
		UserAccount admin = ServiceTestData.user(1L, "admin", "Admin", Role.ADMIN);
		when(commonService.findUser("admin")).thenReturn(admin);

		assertThatThrownBy(() -> messagingService.createMessage(
			"admin",
			new CreateMessageRequest(10L, 20L, "No permitido")
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("Un administrador no puede acceder a mensajes clínicos");
	}
}
