import { nextTick } from "vue";
import {
	createMessage,
	getMessagesPage
} from "../../services/portal-api-service.js";
import { scrollToBottom } from "../../services/browser-service.js";
import { pageContent } from "../page-content.js";

export function useMessageActions(state, {
	isPatient,
	isProfessional,
	resetActionMessages,
	runSubmit,
	loadMessageThreads,
	loadAlerts,
	selectedPatientName,
	selectedProfessionalName,
	messageThreadKey
}) {
	const scrollMessagesToBottom = async () => {
		await nextTick();
		scrollToBottom(".message-list");
	};

	const openMessageThread = async (patientId, professionalId) => {
		resetActionMessages();
		state.messageError = null;
		state.loadingMessages = true;
		const thread = state.messageThreads.find((messageThread) =>
			messageThreadKey(messageThread.patientId, messageThread.professionalId) === messageThreadKey(patientId, professionalId)
		);
		state.selectedMessageThread = thread || {
			patientId,
			patientName: selectedPatientName(String(patientId)),
			professionalId,
			professionalName: selectedProfessionalName(String(professionalId))
		};
		state.messageForm.patientId = patientId ? String(patientId) : "";
		state.messageForm.professionalId = professionalId ? String(professionalId) : "";

		try {
			state.messages = pageContent(await getMessagesPage({ patientId, professionalId }));
			await loadMessageThreads();
			if (isPatient()) {
				await loadAlerts();
			}
			await scrollMessagesToBottom();
		} catch (error) {
			state.messages = [];
			state.messageError = error.message;
		} finally {
			state.loadingMessages = false;
		}
	};

	const openSelectedMessageThread = async () => {
		if (isPatient() && state.messageForm.professionalId) {
			await openMessageThread(null, state.messageForm.professionalId);
			return;
		}
		if (isProfessional() && state.messageForm.patientId) {
			await openMessageThread(state.messageForm.patientId, null);
			return;
		}
		resetActionMessages();
		state.selectedMessageThread = null;
		state.messages = [];
		state.messageError = null;
		state.messageForm.content = "";
	};

	const submitMessage = async () => {
		await runSubmit("message", async () => {
			const messageRequest = {
				patientId: isProfessional() ? Number(state.messageForm.patientId) : null,
				professionalId: isPatient() ? Number(state.messageForm.professionalId) : null,
				content: state.messageForm.content
			};
			const message = await createMessage(messageRequest);
			state.messageForm.content = "";
			await loadMessageThreads();
			await openMessageThread(message.patientId, message.professionalId);
		});
	};

	return {
		submitMessage,
		openMessageThread,
		openSelectedMessageThread
	};
}
