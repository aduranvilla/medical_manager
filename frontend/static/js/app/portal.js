import { onMounted, provide, reactive } from "vue";
import {
	PAGES,
	QUICK_NOTE_CHARACTER_LIMIT,
	ROUTES,
	FUTURE_APPOINTMENT_PAGE_SIZE
} from "./core/constants.js";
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
	normalizeStatus,
	todayInputDate,
	currentInputDateTime
} from "./utils/formatters.js";
import { resetPageSelections as resetPortalPageSelections } from "./utils/form-helpers.js";
import { getPageFromPath, getPatientHistoryId, patientHistoryPath } from "./core/navigation.js";
import { createInitialState } from "./core/state.js";
import { usePortalActions } from "./composables/use-portal-actions.js";
import { usePortalDisplay } from "./composables/use-portal-display.js";
import { usePortalForms } from "./composables/use-portal-forms.js";
import { usePortalLoaders } from "./composables/use-portal-loaders.js";
import { usePortalSession } from "./composables/use-portal-session.js";

export function usePortal() {
	const initialPage = getPageFromPath();
	const state = reactive(createInitialState(initialPage));
	const session = usePortalSession(state);
	const forms = usePortalForms(state, session);
	const loaderOptions = {
		...session,
		fillProfileForm: forms.fillProfileForm
	};
	const loaders = usePortalLoaders(state, loaderOptions);
	const display = usePortalDisplay(state, session);

	function requestConfirm(options = {}) {
		const {
			title = "Confirmar acción",
			message,
			confirmLabel = "Confirmar",
			cancelLabel = "Cancelar",
			variant = "default"
		} = options;

		return new Promise(function (resolve) {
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
	}

	const actionOptions = {
		...session,
		...forms,
		...loaders,
		selectedPatientName: display.selectedPatientName,
		selectedProfessionalName: display.selectedProfessionalName,
		messageConversationKey: display.messageConversationKey,
		requestConfirm
	};

	const actions = usePortalActions(state, actionOptions);

	function resetPageSelections() {
		resetPortalPageSelections(state, {
			isProfessional: session.isProfessional
		});
	}

	function actionSuccess(target) {
		return state.actionTarget === target && state.actionSuccess;
	}

	function actionError(target) {
		return state.actionTarget === target && state.actionError;
	}

	function isSubmittingAction(target) {
		return state.submitting && state.actionTarget === target;
	}

	function setPage(page, path) {
		session.resetActionMessages();
		if (state.currentPage !== page) {
			resetPageSelections();
		}
		state.currentPage = page;
		window.history.pushState({}, "", path);
	}

	async function openPatientHistory(patientId) {
		setPage(PAGES.patientHistory, patientHistoryPath(patientId));
		await loaders.loadPatientSummary(patientId);
	}

	function openAppointmentsForDate(date) {
		setPage(PAGES.appointments, ROUTES.appointments);
		state.appointmentFilters.date = date;
	}

	function closeConfirmDialog(confirmed) {
		const resolver = state.confirmDialog.resolver;
		state.confirmDialog.open = false;
		state.confirmDialog.resolver = null;
		if (resolver) {
			resolver(confirmed);
		}
	}

	async function handleBrowserBack() {
		session.resetActionMessages();
		resetPageSelections();
		state.currentPage = getPageFromPath();
		const patientHistoryId = getPatientHistoryId();
		if (patientHistoryId) {
			await loaders.loadPatientSummary(patientHistoryId);
		}
	}

	async function loadInitialPortalData() {
		try {
			await loaders.loadPortalData();
			const patientHistoryId = getPatientHistoryId();
			if (patientHistoryId) {
				await loaders.loadPatientSummary(patientHistoryId);
			}
			actions.loadQuickNotes();
		} catch (error) {
			state.error = error.message;
		} finally {
			state.loading = false;
		}
	}

	onMounted(async function () {
		window.addEventListener("popstate", handleBrowserBack);
		await loadInitialPortalData();
	});

	const portalContext = {
		PAGES,
		QUICK_NOTE_CHARACTER_LIMIT,
		ROUTES,
		FUTURE_APPOINTMENT_PAGE_SIZE,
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
		todayInputDate,
		currentInputDateTime,
		actionSuccess,
		actionError,
		isSubmittingAction,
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
