import { resetFields } from "../../utils/form-helpers.js";
import {
	updatePassword,
	updateProfile
} from "../../services/portal-api-service.js";

export function useProfileActions(state, {
	runSubmit,
	fillProfileForm
}) {
	const submitProfile = async () => {
		await runSubmit("profile", async () => {
			const profile = await updateProfile({
				fullName: state.profileForm.fullName,
				email: state.profileForm.email,
				documentNumber: state.profileForm.documentNumber,
				dateOfBirth: state.profileForm.dateOfBirth || null,
				insuranceNumber: state.profileForm.insuranceNumber,
				bloodType: state.profileForm.bloodType,
				allergies: state.profileForm.allergies,
				specialty: state.profileForm.specialty,
				licenseNumber: state.profileForm.licenseNumber
			});
			fillProfileForm(profile);
			state.me.fullName = profile.fullName;
			state.profileEditing = false;
			state.actionSuccess = "Tus datos se han actualizado correctamente.";
		});
	};

	const submitPassword = async () => {
		await runSubmit("password", async () => {
			await updatePassword({
				currentPassword: state.passwordForm.currentPassword,
				newPassword: state.passwordForm.newPassword
			});
			resetFields(state.passwordForm, ["currentPassword", "newPassword"]);
			state.actionSuccess = "Tu contraseña se ha actualizado correctamente.";
		});
	};

	return {
		submitProfile,
		submitPassword
	};
}
