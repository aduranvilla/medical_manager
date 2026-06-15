<script setup>
import { computed } from "vue";
import AdminUsersPage from "./pages/admin-users.vue";
import AlertsPage from "./pages/alerts.vue";
import AppointmentsPage from "./pages/appointments.vue";
import DashboardPage from "./pages/dashboard.vue";
import MedicalResultsPage from "./pages/medical-results.vue";
import MessagesPage from "./pages/messages.vue";
import PatientStatusPage from "./pages/patient-status.vue";
import PatientsPage from "./pages/patients.vue";
import PrescriptionsPage from "./pages/prescriptions.vue";
import ProfilePage from "./pages/profile.vue";
import VaccinesPage from "./pages/vaccines.vue";
import ConfirmDialog from "./components/ConfirmDialog.vue";
import { usePortal } from "./portal.js";
import { profileImageUrl } from "./services/api.js";
import { formatInitials } from "./utils/formatters.js";

const {
  PAGES,
  ROUTES,
  state,
  formatRole,
  setPage
} = usePortal();

const topbarInitials = computed(function () {
  return formatInitials(state.me.fullName);
});

const topbarProfileImageSrc = computed(function () {
  if (!state.profileForm.hasProfileImage) {
    return "";
  }
  return profileImageUrl(state.profileImageVersion);
});

const csrfToken = computed(function () {
  if (typeof document === "undefined") {
    return "";
  }

  const cookie = document.cookie
    .split("; ")
    .find(function (item) {
      return item.startsWith("XSRF-TOKEN=");
    });

  if (!cookie) {
    return "";
  }

  return decodeURIComponent(cookie.substring("XSRF-TOKEN=".length));
});
</script>

<template>
  <div>
    <header class="topbar" v-if="!state.loading && !state.error && state.me">
      <div class="topbar-brand">
        <img class="app-logo" :src="'/img/logo.png'" alt="Medical Manager">
        <div>
          <h1>Portal de Gestión Médica</h1>
          <p class="topbar-user-line">
            <span>{{ state.me.fullName }}</span>
            <span class="badge topbar-role-badge">{{ formatRole(state.me.role) }}</span>
          </p>
        </div>
      </div>
      <div class="topbar-actions">
        <div class="user-avatar topbar-avatar" aria-hidden="true">
          <img :src="topbarProfileImageSrc" :alt="`Foto de ${state.me.fullName}`" v-if="state.profileForm.hasProfileImage">
          <span v-else>{{ topbarInitials }}</span>
        </div>
        <p-button class="logout-button topbar-prime-button" label="Perfil" unstyled type="button" @click="setPage(PAGES.profile, ROUTES.profile)"></p-button>
        <form action="/logout" method="post">
          <input type="hidden" name="_csrf" :value="csrfToken">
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
    <MedicalResultsPage />
    <PatientsPage />
    <PatientStatusPage />
    <ProfilePage />
    <VaccinesPage />
    <MessagesPage />
    <ConfirmDialog />
  </div>
</template>
