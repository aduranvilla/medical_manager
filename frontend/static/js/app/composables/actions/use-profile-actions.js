import { resetFields } from "../../utils/form-helpers.js";
import {
	updatePassword,
	updateProfile,
	deleteProfileImage,
	uploadProfileImage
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
			phoneNumber: state.profileForm.phoneNumber,
			dateOfBirth: profileDateOfBirth(),
			insuranceNumber: state.profileForm.insuranceNumber,
			bloodType: state.profileForm.bloodType,
			allergies: state.profileForm.allergies,
			address: state.profileForm.address,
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

	function resetProfileImageFile() {
		state.profileForm.imageFile = null;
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

	async function submitProfileImage() {
		if (!state.profileForm.imageFile) {
			return;
		}
		await runSubmit("profile-image", async function () {
			await uploadProfileImage(state.profileForm.imageFile);

			resetProfileImageFile();
			state.profileForm.hasProfileImage = true;
			state.profileImageVersion = String(Date.now());
			state.actionSuccess = "Tu foto de perfil se ha actualizado correctamente.";
		});
	}

	async function removeProfileImage() {
		await runSubmit("profile-image", async function () {
			await deleteProfileImage();

			resetProfileImageFile();
			state.profileForm.hasProfileImage = false;
			state.profileImageVersion = String(Date.now());
			state.actionSuccess = "Tu foto de perfil se ha eliminado correctamente.";
		});
	}

	return {
		submitProfile,
		submitPassword,
		submitProfileImage,
		removeProfileImage
	};
}
