<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";
import { profileImageUrl } from "../services/api.js";
import { formatInitials } from "../utils/formatters.js";

const {
  PAGES,
  ROUTES,
  state,
  formatDocumentNumber,
  formatDate,
  setPage,
  isPatient,
  isProfessional,
  isAdmin,
  editProfile,
  cancelProfileEdit,
  submitProfile,
  submitProfileImage,
  removeProfileImage,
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

const savingProfileImage = computed(function () {
  return state.submitting && state.actionTarget === "profile-image";
});

const profileInitials = computed(function () {
  return formatInitials(state.profileForm.fullName || state.profileForm.username);
});

const profileImageSrc = computed(function () {
  if (!state.profileForm.hasProfileImage) {
    return "";
  }
  return profileImageUrl(state.profileImageVersion);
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

function profileImageSubmitLabel() {
  if (savingProfileImage.value) {
    return "Subiendo...";
  }
  return "Subir foto";
}

function onProfileImageChange(event) {
  const files = event.target.files;
  if (files && files.length > 0) {
    state.profileForm.imageFile = files[0];
  } else {
    state.profileForm.imageFile = null;
  }
}

function clearProfileImagePicker(event) {
  event.target.value = "";
  state.profileForm.imageFile = null;
}

function backToPortal() {
  if (isAdmin()) {
    setPage(PAGES.adminUsers, ROUTES.adminUsers);
    return;
  }
  setPage(PAGES.dashboard, ROUTES.dashboard);
}
</script>
<template>
  <PageBackButton v-if="pageIsVisible" @back="backToPortal" />
  <section class="grid profile-page-grid" v-if="pageIsVisible">
    <article class="card">
      <div class="card-heading">
        <h2>Perfil</h2>
        <p-button class="button secondary-button small-button" label="Editar" unstyled type="button" v-if="!state.profileEditing" @click="editProfile"></p-button>
      </div>
      <div class="profile-image-panel">
        <div class="user-avatar profile-avatar">
          <img :src="profileImageSrc" :alt="`Foto de ${state.profileForm.fullName}`" v-if="state.profileForm.hasProfileImage">
          <span v-else>{{ profileInitials }}</span>
        </div>
        <form class="profile-image-form" v-if="state.profileEditing" @submit.prevent="submitProfileImage">
          <label>
            <span>Foto de perfil</span>
            <input type="file" accept="image/jpeg,image/png" @click="clearProfileImagePicker" @change="onProfileImageChange" :disabled="state.submitting">
          </label>
          <div class="profile-image-actions">
            <p-button class="button small-button" :label="profileImageSubmitLabel()" unstyled type="submit" :disabled="state.submitting || !state.profileForm.imageFile"></p-button>
            <p-button class="button secondary-button small-button" label="Eliminar" unstyled type="button" @click="removeProfileImage" :disabled="state.submitting || !state.profileForm.hasProfileImage"></p-button>
          </div>
          <div class="form-feedback" v-if="actionSuccess('profile-image')">{{ state.actionSuccess }}</div>
          <div class="form-feedback error" v-if="actionError('profile-image')">{{ state.actionError }}</div>
        </form>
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
        <div class="profile-detail">
          <span>Teléfono</span>
          <strong>{{ profileFieldValue(state.profileForm.phoneNumber, "No registrado") }}</strong>
        </div>
        <div class="profile-detail" v-if="userIsPatient">
          <span>Fecha de nacimiento</span>
          <strong>{{ dateOfBirthLabel() }}</strong>
        </div>
        <div class="profile-detail" v-if="userIsPatient">
          <span>Dirección</span>
          <strong>{{ profileFieldValue(state.profileForm.address, "No registrada") }}</strong>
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
          <p-input-text class="prime-portal-input" v-model="state.profileForm.email" type="email" maxlength="50" required></p-input-text>
        </label>
        <label class="profile-full-name-field">
          <span>Nombre completo</span>
          <p-input-text class="prime-portal-input" v-model="state.profileForm.fullName" maxlength="50" required></p-input-text>
        </label>
        <label class="profile-document-number-field">
          <span>DNI/NIE</span>
          <input v-model="state.profileForm.documentNumber" type="text" maxlength="9" required>
        </label>
        <label>
          <span>Número de teléfono</span>
          <input v-model="state.profileForm.phoneNumber" type="text" maxlength="12">
        </label>
        <label class="profile-date-of-birth-field" v-if="userIsPatient">
          <span>Fecha de nacimiento</span>
          <input v-model="state.profileForm.dateOfBirth" type="date">
        </label>
        <label class="profile-address-field" v-if="userIsPatient">
          <span>Dirección</span>
          <input v-model="state.profileForm.address" type="text" maxlength="120">
        </label>
        <label class="profile-blood-type-field" v-if="userIsPatient">
          <span>Grupo sanguíneo</span>
          <input v-model="state.profileForm.bloodType" type="text" maxlength="3">
        </label>
        <label class="profile-full-name-field" v-if="userIsPatient">
          <span>Número de seguro</span>
          <input v-model="state.profileForm.insuranceNumber" type="text" maxlength="20">
        </label>
        <label class="profile-allergies-field" v-if="userIsPatient">
          <span>Alergias</span>
          <textarea v-model="state.profileForm.allergies" rows="1" maxlength="50"></textarea>
        </label>
        <label v-if="userIsProfessional">
          <span>Especialidad</span>
          <input v-model="state.profileForm.speciality" type="text" maxlength="50" required>
        </label>
        <label v-if="userIsProfessional">
          <span>Número de licencia</span>
          <input v-model="state.profileForm.licenseNumber" type="text" maxlength="20" required>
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
