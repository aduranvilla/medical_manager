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

	function selectConversation(patientId, professionalId) {
		state.selectedMessageConversation = state.messageConversations.find(function (conversation) {
			return String(conversation.patientId || "") === String(patientId || "")
				&& String(conversation.professionalId || "") === String(professionalId || "");
		}) || {
			patientId,
			patientName: selectedPatientName(String(patientId)),
			professionalId,
			professionalName: selectedProfessionalName(String(professionalId))
		};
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

		state.messageForm.patientId = patientId ? String(patientId) : "";
		state.messageForm.professionalId = professionalId ? String(professionalId) : "";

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
			await openConversation(null, Number(state.messageForm.professionalId));
			return;
		}

		if (isProfessional() && state.messageForm.patientId) {
			await openConversation(Number(state.messageForm.patientId), null);
			return;
		}

		clearConversation();
	}

	async function submitMessage() {
		if (state.submitting || state.messageForm.content.trim().length === 0) {
			return;
		}

		const request = {
			patientId: state.selectedMessageConversation.patientId,
			professionalId: state.selectedMessageConversation.professionalId,
			content: state.messageForm.content
		};

		await runSubmit("message", async function () {
			const message = await createMessage(request);

			state.messageForm.content = "";
			await openConversation(message.patientId, message.professionalId);
		});
	}

	return {
		submitMessage,
		openConversation,
		openSelectedConversation
	};
}
