import {
	createAdminUser,
	deleteAdminUser,
	updateAdminUser
} from "../../services/portal-api-service.js";

export function useAdminUserActions(state, {
	runSubmit,
	fillAdminUserForm,
	resetAdminUserForm,
	resetAdminUserCreateForm,
	loadAdminUsers,
	requestConfirm
}) {
	const submitAdminUser = async () => {
		await runSubmit("adminUser", async () => {
			const updated = await updateAdminUser(state.adminUserForm.id, {
				username: state.adminUserForm.username,
				fullName: state.adminUserForm.fullName,
				email: state.adminUserForm.email,
				documentNumber: state.adminUserForm.documentNumber,
				enabled: state.adminUserForm.enabled
			});
			await loadAdminUsers();
			state.selectedAdminUser = updated;
			fillAdminUserForm(updated);
			state.actionSuccess = "El usuario se ha actualizado correctamente.";
		});
	};

	const removeAdminUser = async (user) => {
		const confirmed = await requestConfirm({
			title: "Eliminar usuario",
			message: `¿Está seguro que quiere eliminar a ${user.fullName}?`,
			confirmLabel: "Eliminar",
			variant: "danger"
		});
		if (!confirmed) {
			return;
		}

		await runSubmit("adminUserDelete", async () => {
			await deleteAdminUser(user.id);
			if (state.selectedAdminUser && state.selectedAdminUser.id === user.id) {
				resetAdminUserForm();
			}
			await loadAdminUsers();
			state.actionSuccess = "El usuario se ha eliminado correctamente.";
		});
	};

	const submitAdminUserCreate = async () => {
		await runSubmit("adminUserCreate", async () => {
			const created = await createAdminUser({
				username: state.adminUserCreateForm.username,
				password: state.adminUserCreateForm.password,
				fullName: state.adminUserCreateForm.fullName,
				email: state.adminUserCreateForm.email,
				documentNumber: state.adminUserCreateForm.documentNumber,
				role: state.adminUserCreateForm.role,
				specialty: state.adminUserCreateForm.specialty,
				licenseNumber: state.adminUserCreateForm.licenseNumber,
				enabled: state.adminUserCreateForm.enabled
			});
			resetAdminUserCreateForm();
			await loadAdminUsers();
			state.selectedAdminUser = created;
			fillAdminUserForm(created);
			state.actionSuccess = "El usuario se ha creado correctamente.";
		});
	};

	return {
		submitAdminUser,
		removeAdminUser,
		submitAdminUserCreate
	};
}
