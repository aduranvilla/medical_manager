export function usePortalSession(state) {
	const isPatient = () => state.me?.role === "PATIENT";
	const isProfessional = () => state.me?.role === "PROFESSIONAL";
	const isAdmin = () => state.me?.role === "ADMIN";

	const resetActionMessages = () => {
		state.actionError = null;
		state.actionSuccess = null;
		state.actionTarget = null;
	};

	const runSubmit = async (actionTargetName, action) => {
		resetActionMessages();
		state.actionTarget = actionTargetName;
		state.submitting = true;
		try {
			await action();
		} catch (error) {
			state.actionError = error.message;
		} finally {
			state.submitting = false;
		}
	};

	return {
		isPatient,
		isProfessional,
		isAdmin,
		resetActionMessages,
		runSubmit
	};
}
