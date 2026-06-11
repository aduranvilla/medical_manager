import { resetFields } from "../../utils/form-helpers.js";
import {
	updatePassword,
	updateProfile
} from "../../services/api.js";

export function useProfileActions(state, {
	runSubmit,
	fillProfileForm
}) {
	function profileDateOfBirth() {
		if (state.profileForm.dateOfBirth) {
			return state.profileForm.dateOfBirth;
		}
		return null;
	}

	function profilePayload() {
		return {
			fullName: state.profileForm.fullName,
			email: state.profileForm.email,
			documentNumber: state.profileForm.documentNumber,
			dateOfBirth: profileDateOfBirth(),
			insuranceNumber: state.profileForm.insuranceNumber,
			bloodType: state.profileForm.bloodType,
			allergies: state.profileForm.allergies,
			speciality: state.profileForm.speciality,
			licenseNumber: state.profileForm.licenseNumber
		};
	}

	function passwordPayload() {
		return {
			currentPassword: state.passwordForm.currentPassword,
			newPassword: state.passwordForm.newPassword
		};
	}

	function resetPasswordForm() {
		resetFields(state.passwordForm, [
			"currentPassword",
			"newPassword"
		]);
	}

	async function submitProfile() {
		await runSubmit("profile", async function () {
			const profile = await updateProfile(profilePayload());

			fillProfileForm(profile);
			state.me.fullName = profile.fullName;
			state.profileEditing = false;
			state.actionSuccess = "Tus datos se han actualizado correctamente.";
		});
	}

	async function submitPassword() {
		await runSubmit("password", async function () {
			await updatePassword(passwordPayload());

			resetPasswordForm();
			state.actionSuccess = "Tu contraseña se ha actualizado correctamente.";
		});
	}

	return {
		submitProfile,
		submitPassword
	};
}
