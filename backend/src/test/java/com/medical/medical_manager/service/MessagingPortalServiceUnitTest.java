package com.medical.medical_manager.service;

import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.service.portal.MessagingPortalService;
import com.medical.medical_manager.dto.CreateMessageRequest;
import com.medical.medical_manager.dto.MessageDto;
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
class MessagingPortalServiceUnitTest {

	@Mock
	private MessageRepository messageRepository;

	@Mock
	private PortalCommonService commonService;

	@Mock
	private PortalMapper mapper;

	@InjectMocks
	private MessagingPortalService messagingPortalService;

	@Test
	void shouldCreateMessageFromPatientToProfessional() {
		UserAccount patientUser = ServiceTestFixtures.user(1L, "patient", "Paciente", Role.PATIENT);
		UserAccount professionalUser = ServiceTestFixtures.user(2L, "doctor", "Doctor", Role.PROFESSIONAL);
		Patient patient = ServiceTestFixtures.patient(10L, patientUser);
		Professional professional = ServiceTestFixtures.professional(20L, professionalUser);
		MessageDto expectedDto = new MessageDto(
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
				"Hola",
				LocalDateTime.now(),
				null,
				true
		);

		when(commonService.findUser("patient")).thenReturn(patientUser);
		when(commonService.findPatient("patient")).thenReturn(patient);
		when(commonService.findProfessionalById(20L)).thenReturn(professional);
		when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(mapper.toMessageDto(any(Message.class), any(UserAccount.class))).thenReturn(expectedDto);

		MessageDto result = messagingPortalService.createMessage(
				"patient",
				new CreateMessageRequest(null, 20L, " Hola ")
		);

		assertThat(result).isEqualTo(expectedDto);
		ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
		verify(messageRepository).save(captor.capture());
		Message saved = captor.getValue();
		assertThat(saved.getPatient()).isEqualTo(patient);
		assertThat(saved.getProfessional()).isEqualTo(professional);
		assertThat(saved.getSenderUser()).isEqualTo(patientUser);
		assertThat(saved.getRecipientUser()).isEqualTo(professionalUser);
		assertThat(saved.getContent()).isEqualTo("Hola");
	}

	@Test
	void shouldRejectMessageCreationForAdminUsers() {
		UserAccount admin = ServiceTestFixtures.user(1L, "admin", "Admin", Role.ADMIN);
		when(commonService.findUser("admin")).thenReturn(admin);

		assertThatThrownBy(() -> messagingPortalService.createMessage(
				"admin",
				new CreateMessageRequest(10L, 20L, "No permitido")
		))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("Un administrador no puede acceder a mensajes clínicos");
	}
}
