import { resetFields } from "../../utils/form-helpers.js";
import {
	cancelAppointment as cancelAppointmentRequest,
	createAppointment,
	getAppointmentsPage
} from "../../services/portal-api-service.js";
import { confirmAction } from "../../services/browser-service.js";
import { pageContent } from "../page-content.js";

export function useAppointmentActions(state, { resetActionMessages, runSubmit }) {
	const submitAppointment = async () => {
		await runSubmit("appointment", async () => {
			await createAppointment({
				professionalId: Number(state.appointmentForm.professionalId),
				scheduledAt: `${state.appointmentForm.date}T${state.appointmentForm.time}`,
				reason: state.appointmentForm.reason,
				notes: state.appointmentForm.notes
			});
			resetFields(state.appointmentForm, ["date", "time", "scheduledAt", "reason", "notes"]);
			state.appointmentAvailableSlots = [];
			state.appointments = pageContent(await getAppointmentsPage());
			state.actionSuccess = "La cita se ha solicitado correctamente.";
		});
	};

	const cancelAppointment = async (appointment) => {
		if (!confirmAction("¿Quieres anular esta cita?")) {
			return;
		}

		resetActionMessages();
		state.actionTarget = "appointmentCancel";
		state.cancelingAppointmentId = appointment.id;
		try {
			await cancelAppointmentRequest(appointment.id);
			state.appointments = pageContent(await getAppointmentsPage());
			state.actionSuccess = "La cita se ha anulado correctamente.";
		} catch (error) {
			state.actionError = error.message;
		} finally {
			state.cancelingAppointmentId = null;
		}
	};

	return {
		submitAppointment,
		cancelAppointment
	};
}
