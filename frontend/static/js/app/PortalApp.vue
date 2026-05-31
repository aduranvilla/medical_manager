<template>
	<div>
		<header class="topbar" v-if="!state.loading && !state.error && state.me">
			<div class="topbar-brand">
				<img class="app-logo" :src="'/img/logo.png'" alt="Medical Manager">
				<div>
					<h1>Portal de Gestión Médica</h1>
					<p>{{ state.me.fullName }} ({{ state.me.username }})</p>
				</div>
			</div>
			<div class="topbar-actions">
				<div class="badge">{{ formatRole(state.me.role) }}</div>
				<p-button class="logout-button topbar-prime-button" label="Perfil" unstyled type="button" @click="setPage(PAGES.profile, ROUTES.profile)"></p-button>
				<form action="/logout" method="post">
					<p-button class="logout-button topbar-prime-button" label="Salir" unstyled type="submit"></p-button>
				</form>
			</div>
		</header>

		<div class="loading" v-if="state.loading">Cargando datos clínicos...</div>
		<div class="loading" v-else-if="state.error">{{ state.error }}</div>

		<AdminUsersPage />
		<DashboardPage />
		<AlertsPage />
		<AppointmentsPage />
		<PrescriptionsPage />
		<MedicalReportsPage />
		<MedicalTestsPage />
		<PatientsPage />
		<PatientStatusPage />
		<ProfilePage />
		<VaccinesPage />
		<MessagesPage />
		<ConfirmDialog />
	</div>
</template>

<script setup>
import AdminUsersPage from "./pages/admin-users.vue";
import AlertsPage from "./pages/alerts.vue";
import AppointmentsPage from "./pages/appointments.vue";
import DashboardPage from "./pages/dashboard.vue";
import MedicalReportsPage from "./pages/medical-reports.vue";
import MedicalTestsPage from "./pages/medical-tests.vue";
import MessagesPage from "./pages/messages.vue";
import PatientStatusPage from "./pages/patient-status.vue";
import PatientsPage from "./pages/patients.vue";
import PrescriptionsPage from "./pages/prescriptions.vue";
import ProfilePage from "./pages/profile.vue";
import VaccinesPage from "./pages/vaccines.vue";
import ConfirmDialog from "./components/ConfirmDialog.vue";
import { usePortalRoot } from "./portal-root.js";

const {
	PAGES,
	ROUTES,
	state,
	formatRole,
	setPage
} = usePortalRoot();
</script>
