import {
	createAdminUser,
	deleteAdminUser,
	updateAdminUser
} from "../../services/api.js";

export function useAdminUserActions(state, {
	runSubmit,
	fillAdminUserForm,
	resetAdminUserForm,
	resetAdminUserCreateForm,
	loadAdminUsers,
	requestConfirm
}) {
	function adminUserUpdatePayload() {
		return {
			username: state.adminUserForm.username,
			password: state.adminUserForm.password || null,
			fullName: state.adminUserForm.fullName,
			email: state.adminUserForm.email,
			documentNumber: state.adminUserForm.documentNumber,
			phoneNumber: state.adminUserForm.phoneNumber,
			dateOfBirth: state.adminUserForm.dateOfBirth || null,
			insuranceNumber: state.adminUserForm.insuranceNumber,
			speciality: state.adminUserForm.speciality,
			licenseNumber: state.adminUserForm.licenseNumber,
			enabled: state.adminUserForm.enabled
		};
	}

	function adminUserCreatePayload() {
		return {
			username: state.adminUserCreateForm.username,
			password: state.adminUserCreateForm.password,
			fullName: state.adminUserCreateForm.fullName,
			email: state.adminUserCreateForm.email,
			documentNumber: state.adminUserCreateForm.documentNumber,
			phoneNumber: state.adminUserCreateForm.phoneNumber,
			role: state.adminUserCreateForm.role,
			dateOfBirth: state.adminUserCreateForm.dateOfBirth || null,
			insuranceNumber: state.adminUserCreateForm.insuranceNumber,
			speciality: state.adminUserCreateForm.speciality,
			licenseNumber: state.adminUserCreateForm.licenseNumber,
			enabled: state.adminUserCreateForm.enabled
		};
	}

	function selectUser(user) {
		state.selectedAdminUser = user;
		fillAdminUserForm(user);
	}

	function clearSelectedUser(user) {
		if (state.selectedAdminUser && state.selectedAdminUser.id === user.id) {
			resetAdminUserForm();
		}
	}

	async function confirmUserRemove(user) {
		return requestConfirm({
			title: "Eliminar usuario",
			message: `¿Está seguro que quiere eliminar a ${user.fullName}?`,
			confirmLabel: "Eliminar",
			variant: "danger"
		});
	}

	async function submitAdminUserUpdate() {
		await runSubmit("adminUserUpdate", async function () {
			const updated = await updateAdminUser(
				state.adminUserForm.id,
				adminUserUpdatePayload()
			);

			await loadAdminUsers();
			selectUser(updated);
			state.actionSuccess = "El usuario se ha actualizado correctamente.";
		});
	}

	async function removeAdminUser(user) {
		const confirmed = await confirmUserRemove(user);
		if (!confirmed) {
			return;
		}

		await runSubmit("adminUserDelete", async function () {
			await deleteAdminUser(user.id);
			clearSelectedUser(user);
			await loadAdminUsers();
			state.actionSuccess = "El usuario se ha eliminado correctamente.";
		});
	}

	async function submitAdminUserCreate() {
		await runSubmit("adminUserCreate", async function () {
			const created = await createAdminUser(adminUserCreatePayload());

			resetAdminUserCreateForm();
			await loadAdminUsers();
			selectUser(created);
			state.actionSuccess = "El usuario se ha creado correctamente.";
		});
	}

	return {
		submitAdminUserUpdate,
		removeAdminUser,
		submitAdminUserCreate
	};
}
