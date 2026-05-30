package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.service.shared.PortalMapper;
import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.dto.CreateMessageRequest;
import com.medical.medical_manager.dto.MessageDto;
import com.medical.medical_manager.dto.MessageThreadDto;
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
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
@Transactional(readOnly = true)
public class MessagingPortalService {
	private final MessageRepository messageRepository;
	private final PortalCommonService commonService;
	private final PortalMapper mapper;

	MessagingPortalService(
			MessageRepository messageRepository,
			PortalCommonService commonService,
			PortalMapper mapper
	) {
		this.messageRepository = messageRepository;
		this.commonService = commonService;
		this.mapper = mapper;
	}

	public List<MessageThreadDto> getMessageThreads(String username) {
		UserAccount user = commonService.findUser(username);
		List<Message> messages = findMessagesForUser(username, user);
		List<MessageThreadDto> threads = new ArrayList<>();

		for (Message message : messages) {
			MessageThreadDto existingThread = findThread(threads, message);
			if (existingThread == null) {
				threads.add(createThread(message, user));
			} else if (isUnreadForUser(message, user)) {
				int index = threads.indexOf(existingThread);
				threads.set(index, addOneUnreadMessage(existingThread));
			}
		}

		return threads;
	}

	@Transactional
	public List<MessageDto> getMessages(String username, Long patientId, Long professionalId) {
		UserAccount user = commonService.findUser(username);
		MessageParticipants participants = resolveMessageParticipants(user, patientId, professionalId);
		List<Message> messages = getThreadMessages(participants);
		markMessagesAsRead(messages, user);
		return toMessageDtos(messages, user);
	}

	@Transactional
	public MessageDto getMessage(String username, Long messageId) {
		UserAccount user = commonService.findUser(username);
		Message message = messageRepository.findById(messageId)
				.orElseThrow(() -> new ResourceNotFoundException("Mensaje no encontrado: " + messageId));
		if (!messageBelongsToUser(message, user)) {
			throw new ResponseStatusException(FORBIDDEN, "No puedes consultar un mensaje que no te pertenece");
		}
		if (isUnreadForUser(message, user)) {
			message.setReadAt(LocalDateTime.now());
		}
		return mapper.toMessageDto(message, user);
	}

	@Transactional
	public MessageDto createMessage(String username, CreateMessageRequest request) {
		UserAccount user = commonService.findUser(username);
		MessageParticipants participants = resolveMessageParticipants(user, request.patientId(), request.professionalId());

		UserAccount recipient = getMessageRecipient(user, participants);

		Message message = new Message();
		message.setPatient(participants.patient());
		message.setProfessional(participants.professional());
		message.setSenderUser(user);
		message.setRecipientUser(recipient);
		message.setContent(request.content().trim());
		message.setSentAt(LocalDateTime.now());

		return mapper.toMessageDto(messageRepository.save(message), user);
	}

	@Transactional
	public List<MessageDto> markMessageThreadAsRead(String username, Long patientId, Long professionalId) {
		UserAccount user = commonService.findUser(username);
		MessageParticipants participants = resolveMessageParticipants(user, patientId, professionalId);
		List<Message> messages = getThreadMessages(participants);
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

	private MessageThreadDto findThread(List<MessageThreadDto> threads, Message message) {
		for (MessageThreadDto thread : threads) {
			boolean samePatient = thread.patientId().equals(message.getPatient().getId());
			boolean sameProfessional = thread.professionalId().equals(message.getProfessional().getId());
			if (samePatient && sameProfessional) {
				return thread;
			}
		}
		return null;
	}

	private MessageThreadDto createThread(Message message, UserAccount user) {
		long unreadCount = isUnreadForUser(message, user) ? 1 : 0;
		return new MessageThreadDto(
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

	private MessageThreadDto addOneUnreadMessage(MessageThreadDto thread) {
		return new MessageThreadDto(
				thread.patientId(),
				thread.patientName(),
				thread.professionalId(),
				thread.professionalName(),
				thread.lastMessage(),
				thread.lastMessageAt(),
				thread.lastSenderName(),
				thread.unreadCount() + 1
		);
	}

	private boolean isUnreadForUser(Message message, UserAccount user) {
		return message.getRecipientUser().getId().equals(user.getId()) && message.getReadAt() == null;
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
			messageDtos.add(mapper.toMessageDto(message, user));
		}
		return messageDtos;
	}

	private List<Message> getThreadMessages(MessageParticipants participants) {
		return messageRepository.findByPatientIdAndProfessionalIdOrderBySentAtAsc(
				participants.patient().getId(),
				participants.professional().getId()
		);
	}

	private MessageParticipants resolveMessageParticipants(UserAccount user, Long patientId, Long professionalId) {
		if (user.getRole() == Role.PATIENT) {
			return resolveParticipantsForPatient(user, patientId, professionalId);
		}
		if (user.getRole() == Role.PROFESSIONAL) {
			return resolveParticipantsForProfessional(user, patientId, professionalId);
		}
		throw new ResponseStatusException(FORBIDDEN, "Un administrador no puede acceder a mensajes clínicos");
	}

	private MessageParticipants resolveParticipantsForPatient(UserAccount user, Long patientId, Long professionalId) {
		if (professionalId == null) {
			throw new ResponseStatusException(BAD_REQUEST, "Debes seleccionar un profesional");
		}
		Patient patient = commonService.findPatient(user.getUsername());
		if (patientId != null && !patient.getId().equals(patientId)) {
			throw new ResponseStatusException(FORBIDDEN, "No puedes consultar mensajes de otro paciente");
		}
		Professional professional = commonService.findProfessionalById(professionalId);
		return new MessageParticipants(patient, professional);
	}

	private MessageParticipants resolveParticipantsForProfessional(UserAccount user, Long patientId, Long professionalId) {
		if (patientId == null) {
			throw new ResponseStatusException(BAD_REQUEST, "Debes seleccionar un paciente");
		}
		Professional professional = commonService.findProfessional(user.getUsername());
		if (professionalId != null && !professional.getId().equals(professionalId)) {
			throw new ResponseStatusException(FORBIDDEN, "No puedes consultar mensajes de otro profesional");
		}
		Patient patient = commonService.findPatientById(patientId);
		return new MessageParticipants(patient, professional);
	}

	private void markMessagesAsRead(List<Message> messages, UserAccount user) {
		LocalDateTime readAt = LocalDateTime.now();
		for (Message message : messages) {
			if (isUnreadForUser(message, user)) {
				message.setReadAt(readAt);
			}
		}
	}

	private record MessageParticipants(Patient patient, Professional professional) {
	}
}
