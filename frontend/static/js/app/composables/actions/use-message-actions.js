import { nextTick } from "vue";
import {
	createMessage,
	getMessagesPage
} from "../../services/api.js";

function pageResponse(page) {
	if (page && page.content) {
		return page.content;
	}
	return [];
}

export function useMessageActions(state, {
	isPatient,
	isProfessional,
	resetActionMessages,
	runSubmit,
	loadMessageConversations,
	loadAlerts,
	selectedPatientName,
	selectedProfessionalName
}) {
	async function scrollMessagesToBottom() {
		await nextTick();

		const messageList = document.querySelector(".message-list");
		if (messageList) {
			messageList.scrollTop = messageList.scrollHeight;
		}
	}

	function conversationMatches(conversation, patientId, professionalId) {
		return String(conversation.patientId || "") === String(patientId || "")
			&& String(conversation.professionalId || "") === String(professionalId || "");
	}

	function findConversation(patientId, professionalId) {
		for (const conversation of state.messageConversations) {
			if (conversationMatches(conversation, patientId, professionalId)) {
				return conversation;
			}
		}
		return null;
	}

	function createEmptyConversation(patientId, professionalId) {
		return {
			patientId,
			patientName: selectedPatientName(String(patientId)),
			professionalId,
			professionalName: selectedProfessionalName(String(professionalId))
		};
	}

	function selectConversation(patientId, professionalId) {
		const conversation = findConversation(patientId, professionalId);

		if (conversation) {
			state.selectedMessageConversation = conversation;
		} else {
			state.selectedMessageConversation = createEmptyConversation(patientId, professionalId);
		}
	}

	async function loadMessages(patientId, professionalId) {
		const page = await getMessagesPage({ patientId, professionalId });
		state.messages = pageResponse(page);
	}

	async function refreshConversation() {
		await loadMessageConversations();

		if (isPatient()) {
			await loadAlerts();
		}
		await scrollMessagesToBottom();
	}

	function clearConversation() {
		resetActionMessages();
		state.selectedMessageConversation = null;
		state.messages = [];
		state.messageError = null;
		state.messageForm.content = "";
	}

	async function openConversation(patientId, professionalId) {
		resetActionMessages();
		state.messageError = null;
		state.loadingMessages = true;
		selectConversation(patientId, professionalId);

		if (patientId) {
			state.messageForm.patientId = String(patientId);
		} else {
			state.messageForm.patientId = "";
		}

		if (professionalId) {
			state.messageForm.professionalId = String(professionalId);
		} else {
			state.messageForm.professionalId = "";
		}

		try {
			await loadMessages(patientId, professionalId);
			await refreshConversation();
		} catch (error) {
			state.messages = [];
			state.messageError = error.message;
		} finally {
			state.loadingMessages = false;
		}
	}

	async function openSelectedConversation() {
		if (isPatient() && state.messageForm.professionalId) {
			await openConversation(null, state.messageForm.professionalId);
			return;
		}

		if (isProfessional() && state.messageForm.patientId) {
			await openConversation(state.messageForm.patientId, null);
			return;
		}

		clearConversation();
	}

	function messageRequest() {
		const request = {
			patientId: null,
			professionalId: null,
			content: state.messageForm.content
		};

		if (isProfessional()) {
			request.patientId = Number(state.messageForm.patientId);
		}

		if (isPatient()) {
			request.professionalId = Number(state.messageForm.professionalId);
		}

		return request;
	}

	async function submitMessage() {
		await runSubmit("message", async function () {
			const message = await createMessage(messageRequest());

			state.messageForm.content = "";
			await loadMessageConversations();
			await openConversation(message.patientId, message.professionalId);
		});
	}

	return {
		submitMessage,
		openConversation,
		openSelectedConversation
	};
}
