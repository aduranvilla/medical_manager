export function usePortalSession(state) {
	function isPatient() {
		if (!state.me) {
			return false;
		}
		return state.me.role === "PATIENT";
	}

	function isProfessional() {
		if (!state.me) {
			return false;
		}
		return state.me.role === "PROFESSIONAL";
	}

	function isAdmin() {
		if (!state.me) {
			return false;
		}
		return state.me.role === "ADMIN";
	}

	function resetActionMessages() {
		state.actionError = null;
		state.actionSuccess = null;
		state.actionTarget = null;
	}

	async function runSubmit(actionTargetName, action) {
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
	}

	return {
		isPatient,
		isProfessional,
		isAdmin,
		resetActionMessages,
		runSubmit
	};
}
