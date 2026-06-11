import { resetFields } from "../../utils/form-helpers.js";
import {
	cancelAppointment as cancelAppointmentRequest,
	createAppointment,
	getAppointmentsPage
} from "../../services/api.js";

function pageResponse(page) {
	if (page && page.content) {
		return page.content;
	}
	return [];
}

export function useAppointmentActions(state, {
	resetActionMessages,
	runSubmit,
	loadAlerts,
	requestConfirm
}) {
	function appointmentPayload() {
		return {
			professionalId: Number(state.appointmentForm.professionalId),
			scheduledAt: `${state.appointmentForm.date}T${state.appointmentForm.time}`,
			reason: state.appointmentForm.reason,
			notes: state.appointmentForm.notes
		};
	}

	function resetAppointmentForm() {
		resetFields(state.appointmentForm, [
			"date",
			"time",
			"scheduledAt",
			"reason",
			"notes"
		]);
		state.appointmentAvailableSlots = [];
	}

	async function reloadAppointmentsAndAlerts() {
		state.appointments = pageResponse(await getAppointmentsPage());
		await loadAlerts();
	}

	async function confirmAppointmentCancellation() {
		return requestConfirm({
			title: "Anular cita",
			message: "¿Quieres anular esta cita?",
			confirmLabel: "Anular cita",
			variant: "danger"
		});
	}

	function startCancellingAppointment(appointment) {
		resetActionMessages();
		state.actionTarget = "appointmentCancellation";
		state.cancelingAppointmentId = appointment.id;
	}

	async function submitAppointment() {
		await runSubmit("appointment", async function () {
			await createAppointment(appointmentPayload());
			resetAppointmentForm();
			await reloadAppointmentsAndAlerts();
			state.actionSuccess = "La cita se ha solicitado correctamente.";
		});
	}

	async function cancelAppointment(appointment) {
		const confirmed = await confirmAppointmentCancellation();

		if (!confirmed) {
			return;
		}

		startCancellingAppointment(appointment);

		try {
			await cancelAppointmentRequest(appointment.id);
			await reloadAppointmentsAndAlerts();
			state.actionSuccess = "La cita se ha anulado correctamente.";
		} catch (error) {
			state.actionError = error.message;
		} finally {
			state.cancelingAppointmentId = null;
		}
	}

	return {
		submitAppointment,
		cancelAppointment
	};
}
