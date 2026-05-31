import { onMounted, provide, reactive } from "vue";
import { PAGES, ROUTES } from "./core/constants.js";
import {
	formatAppointmentStatus,
	formatDate,
	formatDocumentNumber,
	formatInsurance,
	formatPatientSummary,
	formatProfessionalSummary,
	formatRole,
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
	const actions = usePortalActions(state, {
		...session,
		...forms,
		...loaders,
		selectedPatientName: display.selectedPatientName,
		selectedProfessionalName: display.selectedProfessionalName,
		messageThreadKey: display.messageThreadKey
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

	onMounted(async () => {
		window.addEventListener("popstate", () => {
			session.resetActionMessages();
			resetPageSelections();
			state.currentPage = getPageFromPath();
		});

		try {
			await loaders.loadPortalData();
		} catch (error) {
			state.error = error.message;
		} finally {
			state.loading = false;
		}
	});

	const portalContext = {
		PAGES,
		ROUTES,
		state,
		normalizeStatus,
		formatAppointmentStatus,
		formatRole,
		formatInsurance,
		formatDocumentNumber,
		formatPatientSummary,
		formatProfessionalSummary,
		formatDate,
		formatTime,
		setPage,
		...session,
		...forms,
		...loaders,
		...display,
		...actions
	};

	provide("portal", portalContext);
	return portalContext;
}
