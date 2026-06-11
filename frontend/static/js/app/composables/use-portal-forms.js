import {
	fillAdminUserForm as fillAdminUserFormFields,
	fillProfileForm as fillProfileFormFields,
	resetAdminUserCreateForm,
	resetAdminUserForm as resetAdminUserFormState
} from "../utils/form-helpers.js";
import { getProfile } from "../services/api.js";

export function usePortalForms(state, { resetActionMessages }) {
	function fillProfileForm(profile) {
		fillProfileFormFields(state.profileForm, profile);
	}

	function fillAdminUserForm(user) {
		fillAdminUserFormFields(state.adminUserForm, user);
	}

	function resetAdminUserForm() {
		resetAdminUserFormState(state);
	}

	function resetAdminUserCreateFormFields() {
		resetAdminUserCreateForm(state.adminUserCreateForm);
	}

	function editProfile() {
		resetActionMessages();
		state.profileEditing = true;
	}

	function editAdminUser(user) {
		resetActionMessages();
		state.selectedAdminUser = user;
		fillAdminUserForm(user);
	}

	function cancelAdminUserEdit() {
		resetActionMessages();
		resetAdminUserForm();
	}

	async function cancelProfileEdit() {
		resetActionMessages();
		const profile = await getProfile();
		fillProfileForm(profile);
		state.profileEditing = false;
	}

	return {
		fillProfileForm,
		fillAdminUserForm,
		resetAdminUserForm,
		resetAdminUserCreateForm: resetAdminUserCreateFormFields,
		editProfile,
		editAdminUser,
		cancelAdminUserEdit,
		cancelProfileEdit
	};
}
