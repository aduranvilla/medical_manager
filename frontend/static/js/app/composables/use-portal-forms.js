import {
	fillAdminUserForm as fillAdminUserFormFields,
	fillProfileForm as fillProfileFormFields,
	resetAdminUserCreateForm as resetAdminUserCreateFormFields,
	resetAdminUserForm as resetAdminUserFormState
} from "../utils/form-helpers.js";
import { getProfile } from "../services/portal-api-service.js";

export function usePortalForms(state, { resetActionMessages }) {
	const fillProfileForm = (profile) => {
		fillProfileFormFields(state.profileForm, profile);
	};

	const fillAdminUserForm = (user) => {
		fillAdminUserFormFields(state.adminUserForm, user);
	};

	const resetAdminUserForm = () => {
		resetAdminUserFormState(state);
	};

	const resetAdminUserCreateForm = () => {
		resetAdminUserCreateFormFields(state.adminUserCreateForm);
	};

	const editProfile = () => {
		resetActionMessages();
		state.profileEditing = true;
	};

	const editAdminUser = (user) => {
		resetActionMessages();
		state.selectedAdminUser = user;
		fillAdminUserForm(user);
	};

	const cancelAdminUserEdit = () => {
		resetActionMessages();
		resetAdminUserForm();
	};

	const cancelProfileEdit = async () => {
		resetActionMessages();
		fillProfileForm(await getProfile());
		state.profileEditing = false;
	};

	return {
		fillProfileForm,
		fillAdminUserForm,
		resetAdminUserForm,
		resetAdminUserCreateForm,
		editProfile,
		editAdminUser,
		cancelAdminUserEdit,
		cancelProfileEdit
	};
}
