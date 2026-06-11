<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  ROUTES,
  state,
  formatDocumentNumber,
  formatDate,
  setPage,
  isPatient,
  isProfessional,
  editProfile,
  cancelProfileEdit,
  submitProfile,
  submitPassword
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.profile;
});

const userIsPatient = computed(function () {
  return isPatient();
});

const userIsProfessional = computed(function () {
  return isProfessional();
});

const savingProfile = computed(function () {
  return state.submitting && state.actionTarget === "profile";
});

const savingPassword = computed(function () {
  return state.submitting && state.actionTarget === "password";
});

const profileSubmitLabel = computed(function () {
  if (savingProfile.value) {
    return "Guardando...";
  }
  return "Guardar datos";
});

const passwordSubmitLabel = computed(function () {
  if (savingPassword.value) {
    return "Guardando...";
  }
  return "Cambiar contraseña";
});

function actionSuccess(target) {
  return state.actionTarget === target && state.actionSuccess;
}

function actionError(target) {
  return state.actionTarget === target && state.actionError;
}

function profileFieldValue(value, emptyText) {
  if (value) {
    return value;
  }
  return emptyText;
}

function dateOfBirthLabel() {
  if (state.profileForm.dateOfBirth) {
    return formatDate(state.profileForm.dateOfBirth);
  }
  return "No registrada";
}
</script>
<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section class="grid profile-page-grid" v-if="pageIsVisible">
    <article class="card">
      <div class="card-heading">
        <h2>Perfil</h2>
        <p-button class="button secondary-button small-button" label="Editar" unstyled type="button" v-if="!state.profileEditing" @click="editProfile"></p-button>
      </div>
      <div class="profile-details" v-if="!state.profileEditing">
        <div class="profile-detail">
          <span>Usuario</span>
          <strong>{{ state.profileForm.username }}</strong>
        </div>
        <div class="profile-detail">
          <span>Nombre completo</span>
          <strong>{{ state.profileForm.fullName }}</strong>
        </div>
        <div class="profile-detail">
          <span>Email</span>
          <strong>{{ state.profileForm.email }}</strong>
        </div>
        <div class="profile-detail">
          <span>DNI/NIE</span>
          <strong>{{ formatDocumentNumber(state.profileForm.documentNumber) }}</strong>
        </div>
        <div class="profile-detail" v-if="userIsPatient">
          <span>Fecha de nacimiento</span>
          <strong>{{ dateOfBirthLabel() }}</strong>
        </div>
        <div class="profile-detail" v-if="userIsPatient">
          <span>Grupo sanguíneo</span>
          <strong>{{ profileFieldValue(state.profileForm.bloodType, "No registrado") }}</strong>
        </div>
        <div class="profile-detail" v-if="userIsPatient">
          <span>Número de seguro</span>
          <strong>{{ profileFieldValue(state.profileForm.insuranceNumber, "No registrado") }}</strong>
        </div>
        <div class="profile-detail" v-if="userIsPatient">
          <span>Alergias</span>
          <strong>{{ profileFieldValue(state.profileForm.allergies, "No registradas") }}</strong>
        </div>
        <div class="profile-detail" v-if="userIsProfessional">
          <span>Especialidad</span>
          <strong>{{ state.profileForm.speciality }}</strong>
        </div>
        <div class="profile-detail" v-if="userIsProfessional">
          <span>Número de licencia</span>
          <strong>{{ state.profileForm.licenseNumber }}</strong>
        </div>
        <div class="form-feedback" v-if="actionSuccess('profile')">{{ state.actionSuccess }}</div>
      </div>
      <form class="form" v-else @submit.prevent="submitProfile">
        <label class="profile-username-field">
          <span>Usuario</span>
          <div class="readonly-field">{{ state.profileForm.username }}</div>
        </label>
        <label class="profile-email-field">
          <span>Email</span>
          <p-input-text class="prime-portal-input" v-model="state.profileForm.email" type="email" maxlength="120" required></p-input-text>
        </label>
        <label class="profile-full-name-field">
          <span>Nombre completo</span>
          <p-input-text class="prime-portal-input" v-model="state.profileForm.fullName" maxlength="120" required></p-input-text>
        </label>
        <label class="profile-document-number-field">
          <span>DNI/NIE</span>
          <input v-model="state.profileForm.documentNumber" type="text" maxlength="20" required>
        </label>
        <label class="profile-date-of-birth-field" v-if="userIsPatient">
          <span>Fecha de nacimiento</span>
          <input v-model="state.profileForm.dateOfBirth" type="date">
        </label>
        <label class="profile-blood-type-field" v-if="userIsPatient">
          <span>Grupo sanguíneo</span>
          <input v-model="state.profileForm.bloodType" type="text" maxlength="8">
        </label>
        <label class="profile-full-name-field" v-if="userIsPatient">
          <span>Número de seguro</span>
          <input v-model="state.profileForm.insuranceNumber" type="text" maxlength="60">
        </label>
        <label class="profile-allergies-field" v-if="userIsPatient">
          <span>Alergias</span>
          <textarea v-model="state.profileForm.allergies" rows="3" maxlength="1200"></textarea>
        </label>
        <label v-if="userIsProfessional">
          <span>Especialidad</span>
          <input v-model="state.profileForm.speciality" type="text" maxlength="120" required>
        </label>
        <label v-if="userIsProfessional">
          <span>Número de licencia</span>
          <input v-model="state.profileForm.licenseNumber" type="text" maxlength="60" required>
        </label>
        <div class="form-feedback" v-if="actionSuccess('profile')">{{ state.actionSuccess }}</div>
        <div class="form-feedback error" v-if="actionError('profile')">{{ state.actionError }}</div>
        <div class="form-actions">
          <p-button class="button" :label="profileSubmitLabel" unstyled type="submit" :disabled="state.submitting"></p-button>
          <p-button class="button secondary-button" label="Cancelar" unstyled type="button" @click="cancelProfileEdit" :disabled="state.submitting"></p-button>
        </div>
      </form>
    </article>
    <article class="card">
      <h2>Contraseña</h2>
      <form class="form" @submit.prevent="submitPassword">
        <label class="profile-full-name-field">
          <span>Contraseña actual</span>
          <input v-model="state.passwordForm.currentPassword" type="password" autocomplete="current-password" required>
        </label>
        <label class="profile-full-name-field">
          <span>Nueva contraseña</span>
          <input v-model="state.passwordForm.newPassword" type="password" autocomplete="new-password" minlength="6" maxlength="30" required>
        </label>
        <div class="form-feedback" v-if="actionSuccess('password')">{{ state.actionSuccess }}</div>
        <div class="form-feedback error" v-if="actionError('password')">{{ state.actionError }}</div>
        <p-button class="button" :label="passwordSubmitLabel" unstyled type="submit" :disabled="state.submitting"></p-button>
      </form>
    </article>
  </section>
</template>
