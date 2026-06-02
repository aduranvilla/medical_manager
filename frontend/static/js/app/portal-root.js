import { onMounted, provide, reactive } from "vue";
import { PAGES, QUICK_NOTE_CHARACTER_LIMIT, ROUTES, UPCOMING_APPOINTMENT_PAGE_SIZE } from "./core/constants.js";
import {
	formatAppointmentStatus,
	formatDate,
	formatDocumentNumber,
	formatInsurance,
	formatPatientSummary,
	formatProfessionalSummary,
	formatRole,
	formatShortDateTime,
	formatTime,
	normalizeStatus
} from "./utils/formatters.js";
import { resetPageSelections as resetPortalPageSelections } from "./utils/form-helpers.js";
import { getPageFromPath } from "./core/navigation.js";
import { createInitialState } from "./core/state.js";
import { usePortalActions } from "./composables/use-portal-actions.js";
import { usePortalDisplay } from "./composables/use-portal-display.js";
import { usePortalForms } from "./composables/use-portal-forms.js";
import { usePortalLoaders } from "./composables/use-portal-loaders.js";
import { usePortalSession } from "./composables/use-portal-session.js";

export function usePortalRoot() {
	const state = reactive(createInitialState(getPageFromPath()));
	const session = usePortalSession(state);
	const forms = usePortalForms(state, session);
	const loaders = usePortalLoaders(state, {
		...session,
		fillProfileForm: forms.fillProfileForm
	});
	const display = usePortalDisplay(state, session);

	const requestConfirm = ({
		title = "Confirmar acción",
		message,
		confirmLabel = "Confirmar",
		cancelLabel = "Cancelar",
		variant = "default"
	}) => new Promise((resolve) => {
		state.confirmDialog = {
			open: true,
			title,
			message,
			confirmLabel,
			cancelLabel,
			variant,
			resolver: resolve
		};
	});

	const actions = usePortalActions(state, {
		...session,
		...forms,
		...loaders,
		selectedPatientName: display.selectedPatientName,
		selectedProfessionalName: display.selectedProfessionalName,
		messageThreadKey: display.messageThreadKey,
		requestConfirm
	});

	const resetPageSelections = () => {
		resetPortalPageSelections(state, { isProfessional: session.isProfessional });
	};

	const setPage = (page, path) => {
		session.resetActionMessages();
		if (state.currentPage !== page) {
			resetPageSelections();
		}
		state.currentPage = page;
		window.history.pushState({}, "", path);
	};

	const openPatientHistory = async (patientId) => {
		setPage(PAGES.patients, ROUTES.patients);
		state.hidePatientSearchCard = true;
		await loaders.loadPatientOverview(patientId);
	};

	const openAppointmentsForDate = (date) => {
		setPage(PAGES.appointments, ROUTES.appointments);
		state.appointmentFilters.date = date;
	};

	const closeConfirmDialog = (confirmed) => {
		const resolver = state.confirmDialog.resolver;
		state.confirmDialog.open = false;
		state.confirmDialog.resolver = null;
		if (resolver) {
			resolver(confirmed);
		}
	};

	onMounted(async () => {
		window.addEventListener("popstate", () => {
			session.resetActionMessages();
			resetPageSelections();
			state.currentPage = getPageFromPath();
		});

		try {
			await loaders.loadPortalData();
			actions.loadQuickNotes();
		} catch (error) {
			state.error = error.message;
		} finally {
			state.loading = false;
		}
	});

	const portalContext = {
		PAGES,
		QUICK_NOTE_CHARACTER_LIMIT,
		ROUTES,
		UPCOMING_APPOINTMENT_PAGE_SIZE,
		state,
		normalizeStatus,
		formatAppointmentStatus,
		formatRole,
		formatInsurance,
		formatDocumentNumber,
		formatPatientSummary,
		formatProfessionalSummary,
		formatDate,
		formatShortDateTime,
		formatTime,
		setPage,
		openPatientHistory,
		openAppointmentsForDate,
		closeConfirmDialog,
		requestConfirm,
		...session,
		...forms,
		...loaders,
		...display,
		...actions
	};

	provide("portal", portalContext);
	return portalContext;
}
