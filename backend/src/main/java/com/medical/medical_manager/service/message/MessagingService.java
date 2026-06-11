package com.medical.medical_manager.service.message;

import com.medical.medical_manager.service.portal.PortalMapper;
import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.dto.message.CreateMessageRequest;
import com.medical.medical_manager.dto.message.MessageDto;
import com.medical.medical_manager.dto.message.MessageConversationDto;
import com.medical.medical_manager.exception.ResourceNotFoundException;
import com.medical.medical_manager.model.Message;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
@Transactional(readOnly = true)
public class MessagingService {
	private final MessageRepository messageRepository;
	private final CommonService commonService;
	private final PortalMapper mapper;

	MessagingService(
		MessageRepository messageRepository,
		CommonService commonService,
		PortalMapper mapper
	) {
		this.messageRepository = messageRepository;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	public List<MessageConversationDto> getMessageConversations(String username) {
		UserAccount user = commonService.findUser(username);
		List<Message> messages = findMessagesForUser(username, user);
		List<MessageConversationDto> conversations = new ArrayList<>();

		for (Message message : messages) {
			MessageConversationDto existingConversation = findConversation(conversations, message);
			if (existingConversation == null) {
				conversations.add(createConversation(message, user));
			} else {
				if (isUnreadForUser(message, user)) {
					int index = conversations.indexOf(existingConversation);
					conversations.set(index, addOneUnreadMessage(existingConversation));
				}
			}
		}
		return conversations;
	}

	@Transactional
	public List<MessageDto> getMessages(String username, Long patientId, Long professionalId) {
		UserAccount user = commonService.findUser(username);
		MessageParticipants participants = getMessageParticipantsForUserRole(user, patientId, professionalId);
		List<Message> messages = getConversationMessages(participants);
		markMessagesAsRead(messages, user);
		return toMessageDtos(messages, user);
	}

	@Transactional
	public MessageDto getMessage(String username, Long messageId) {
		UserAccount user = commonService.findUser(username);
		Optional<Message> foundMessage = messageRepository.findById(messageId);
		if (foundMessage.isEmpty()) {
			throw new ResourceNotFoundException("Mensaje no encontrado: " + messageId);
		}
		Message message = foundMessage.get();
		if (!messageBelongsToUser(message, user)) {
			throw new ResponseStatusException(FORBIDDEN, "No puedes consultar un mensaje que no te pertenece");
		}
		if (isUnreadForUser(message, user)) {
			message.setReadAt(LocalDateTime.now());
		}
		return mapper.mapMessageDto(message, user);
	}

	@Transactional
	public MessageDto createMessage(String username, CreateMessageRequest request) {
		UserAccount user = commonService.findUser(username);
		MessageParticipants participants = getMessageParticipantsForUserRole(user, request.patientId(), request.professionalId());

		UserAccount recipient = getMessageRecipient(user, participants);

		Message message = new Message();
		message.setPatient(participants.patient());
		message.setProfessional(participants.professional());
		message.setSenderUser(user);
		message.setRecipientUser(recipient);
		message.setContent(request.content().trim());
		message.setSentAt(LocalDateTime.now());

		return mapper.mapMessageDto(messageRepository.save(message), user);
	}

	@Transactional
	public List<MessageDto> setMessageConversationAsRead(String username, Long patientId, Long professionalId) {
		UserAccount user = commonService.findUser(username);
		MessageParticipants participants = getMessageParticipantsForUserRole(user, patientId, professionalId);
		List<Message> messages = getConversationMessages(participants);
		markMessagesAsRead(messages, user);
		return toMessageDtos(messages, user);
	}

	private List<Message> findMessagesForUser(String username, UserAccount user) {
		if (user.getRole() == Role.PATIENT) {
			Patient patient = commonService.findPatient(username);
			return messageRepository.findByPatientIdOrderBySentAtDesc(patient.getId());
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			Professional professional = commonService.findProfessional(username);
			return messageRepository.findByProfessionalIdOrderBySentAtDesc(professional.getId());
		}
		return List.of();
	}

	private UserAccount getMessageRecipient(UserAccount user, MessageParticipants participants) {
		if (user.getRole() == Role.PATIENT) {
			return participants.professional().getUserAccount();
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			return participants.patient().getUserAccount();
		}
		throw new ResponseStatusException(FORBIDDEN, "Un administrador no puede enviar mensajes clínicos");
	}

	private MessageConversationDto findConversation(List<MessageConversationDto> conversations, Message message) {
		for (MessageConversationDto conversation : conversations) {
			boolean samePatient = conversation.patientId().equals(message.getPatient().getId());
			boolean sameProfessional = conversation.professionalId().equals(message.getProfessional().getId());
			if (samePatient) {
				if (sameProfessional) {
					return conversation;
				}
			}
		}
		return null;
	}

	private MessageConversationDto createConversation(Message message, UserAccount user) {
		long unreadCount;
		if (isUnreadForUser(message, user)) {
			unreadCount = 1;
		} else {
			unreadCount = 0;
		}
		return new MessageConversationDto(
			message.getPatient().getId(),
			message.getPatient().getUserAccount().getFullName(),
			message.getProfessional().getId(),
			message.getProfessional().getUserAccount().getFullName(),
			message.getContent(),
			message.getSentAt(),
			message.getSenderUser().getFullName(),
			unreadCount
		);
	}

	private MessageConversationDto addOneUnreadMessage(MessageConversationDto conversation) {
		return new MessageConversationDto(
			conversation.patientId(),
			conversation.patientName(),
			conversation.professionalId(),
			conversation.professionalName(),
			conversation.lastMessage(),
			conversation.lastMessageAt(),
			conversation.lastSenderName(),
			conversation.unreadCount() + 1
		);
	}

	private boolean isUnreadForUser(Message message, UserAccount user) {
		if (!message.getRecipientUser().getId().equals(user.getId())) {
			return false;
		}
		if (message.getReadAt() != null) {
			return false;
		}
		return true;
	}

	private boolean messageBelongsToUser(Message message, UserAccount user) {
		if (user.getRole() == Role.PATIENT) {
			Patient patient = commonService.findPatient(user.getUsername());
			return message.getPatient().getId().equals(patient.getId());
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			Professional professional = commonService.findProfessional(user.getUsername());
			return message.getProfessional().getId().equals(professional.getId());
		}
		return false;
	}

	private List<MessageDto> toMessageDtos(List<Message> messages, UserAccount user) {
		List<MessageDto> messageDtos = new ArrayList<>();
		for (Message message : messages) {
			messageDtos.add(mapper.mapMessageDto(message, user));
		}
		return messageDtos;
	}

	private List<Message> getConversationMessages(MessageParticipants participants) {
		return messageRepository.findConversation(
			participants.patient().getId(),
			participants.professional().getId()
		);
	}

	private MessageParticipants getMessageParticipantsForUserRole(UserAccount user, Long patientId, Long professionalId) {
		if (user.getRole() == Role.PATIENT) {
			return getPatientMessageParticipants(user, patientId, professionalId);
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			return getProfessionalMessageParticipants(user, patientId, professionalId);
		}
		throw new ResponseStatusException(FORBIDDEN, "Un administrador no puede acceder a mensajes clínicos");
	}

	private MessageParticipants getPatientMessageParticipants(UserAccount user, Long patientId, Long professionalId) {
		if (professionalId == null) {
			throw new ResponseStatusException(BAD_REQUEST, "Debes seleccionar un profesional");
		}
		Patient patient = commonService.findPatient(user.getUsername());
		if (patientId != null) {
			if (!patient.getId().equals(patientId)) {
				throw new ResponseStatusException(FORBIDDEN, "No puedes consultar mensajes de otro paciente");
			}
		}
		Professional professional = commonService.findProfessionalById(professionalId);
		return new MessageParticipants(patient, professional);
	}

	private MessageParticipants getProfessionalMessageParticipants(UserAccount user, Long patientId, Long professionalId) {
		if (patientId == null) {
			throw new ResponseStatusException(BAD_REQUEST, "Debes seleccionar un paciente");
		}
		Professional professional = commonService.findProfessional(user.getUsername());
		if (professionalId != null) {
			if (!professional.getId().equals(professionalId)) {
				throw new ResponseStatusException(FORBIDDEN, "No puedes consultar mensajes de otro profesional");
			}
		}
		Patient patient = commonService.findPatientById(patientId);
		return new MessageParticipants(patient, professional);
	}

	private void markMessagesAsRead(List<Message> messages, UserAccount user) {
		for (Message message : messages) {
			if (isUnreadForUser(message, user)) {
				message.setReadAt(LocalDateTime.now());
			}
		}
	}

	private record MessageParticipants(Patient patient, Professional professional) {
	}
}
