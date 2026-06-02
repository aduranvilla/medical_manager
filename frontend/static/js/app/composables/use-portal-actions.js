import { useAdminUserActions } from "./actions/use-admin-user-actions.js";
import { useAppointmentActions } from "./actions/use-appointment-actions.js";
import { useClinicalRecordActions } from "./actions/use-clinical-record-actions.js";
import { useMessageActions } from "./actions/use-message-actions.js";
import { useProfileActions } from "./actions/use-profile-actions.js";
import { useQuickNoteActions } from "./actions/use-quick-note-actions.js";

export function usePortalActions(state, dependencies) {
	return {
		...useAppointmentActions(state, dependencies),
		...useClinicalRecordActions(state, dependencies),
		...useMessageActions(state, dependencies),
		...useProfileActions(state, dependencies),
		...useQuickNoteActions(state, dependencies),
		...useAdminUserActions(state, dependencies)
	};
}
