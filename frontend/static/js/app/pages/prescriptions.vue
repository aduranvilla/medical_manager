<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const {
  PAGES,
  ROUTES,
  state,
  formatPatientSummary,
  formatDate,
  setPage,
  isPatient,
  isProfessional,
  loadPrescriptions,
  orderedPrescriptions,
  orderedPrescriptionResults,
  prescriptionStatusLabel,
  prescriptionStatusClass,
  prescriptionExpirationLabel,
  selectedPrescriptionPatientName,
  visibleItems,
  submitPrescription
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.prescriptions;
});

const userIsPatient = computed(function () {
  return isPatient();
});

const userIsProfessional = computed(function () {
  return isProfessional();
});

const selectedPatientId = computed(function () {
  return state.prescriptionFilters.patientId;
});

const canManagePrescriptions = computed(function () {
  return userIsProfessional.value && Boolean(selectedPatientId.value);
});

const prescriptionResults = computed(function () {
  return orderedPrescriptionResults();
});

const visiblePrescriptionResults = computed(function () {
  return visibleItems("prescriptionResults", prescriptionResults.value);
});

const patientPrescriptions = computed(function () {
  return orderedPrescriptions();
});

const visiblePatientPrescriptions = computed(function () {
  return visibleItems("prescriptions", patientPrescriptions.value);
});

const savingPrescription = computed(function () {
  return state.submitting && state.actionTarget === "prescription";
});

const prescriptionSubmitLabel = computed(function () {
  if (savingPrescription.value) {
    return "Guardando...";
  }
  return "Crear receta";
});

function actionSuccess(target) {
  return state.actionTarget === target && state.actionSuccess;
}

function actionError(target) {
  return state.actionTarget === target && state.actionError;
}

function updateChronicPrescription() {
  if (state.prescriptionForm.chronic) {
    state.prescriptionForm.expiresAt = "";
  }
}
</script>

<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section class="grid professional-page-grid" v-if="pageIsVisible">
    <article class="card card-wide professional-filter-card" v-if="userIsProfessional">
      <h2>Recetas</h2>
      <form class="form">
        <label>
          <span>Paciente</span>
          <select v-model="state.prescriptionFilters.patientId" @change="loadPrescriptions" required>
            <option value="">Seleccione a un paciente</option>
            <option v-for="item in state.patients" :key="item.id" :value="String(item.id)">
              {{ formatPatientSummary(item) }}
            </option>
          </select>
        </label>
      </form>
    </article>
    <p class="empty professional-selection-message" v-if="userIsProfessional && !selectedPatientId">
      Selecciona un paciente para emitir o consultar sus recetas.
    </p>
    <article class="card" v-if="canManagePrescriptions">
      <h2>Recetas</h2>
      <p class="empty">Emite una receta para un paciente concreto.</p>
      <form class="form" @submit.prevent="submitPrescription">
        <label>
          <span>Paciente</span>
          <div class="readonly-field">{{ selectedPrescriptionPatientName() }}</div>
        </label>
        <label>
          <span>Medicamento</span>
          <input v-model="state.prescriptionForm.medication" type="text" maxlength="120" required>
        </label>
        <label class="prescription-dosage-field">
          <span>Dosis</span>
          <input v-model="state.prescriptionForm.dosage" type="text" maxlength="120" required>
        </label>
        <label class="prescription-instructions-field">
          <span>Instrucciones</span>
          <textarea v-model="state.prescriptionForm.instructions" rows="3" maxlength="1000" required></textarea>
        </label>
        <div class="prescription-expiration-field">
          <label>
            <span>Caducidad</span>
            <input v-model="state.prescriptionForm.expiresAt" type="date" :disabled="state.prescriptionForm.chronic" :required="!state.prescriptionForm.chronic">
          </label>
          <label class="checkbox-field">
            <input v-model="state.prescriptionForm.chronic" type="checkbox" @change="updateChronicPrescription">
            <span>Crónica</span>
          </label>
        </div>
        <div class="form-feedback" v-if="actionSuccess('prescription')">{{ state.actionSuccess }}</div>
        <div class="form-feedback error" v-if="actionError('prescription')">{{ state.actionError }}</div>
        <p-button class="button" type="submit" :disabled="state.submitting || !selectedPatientId" unstyled>
          {{ prescriptionSubmitLabel }}
        </p-button>
      </form>
    </article>
    <article class="card" v-if="canManagePrescriptions">
      <h2>Recetas del paciente</h2>
      <div class="form-feedback error" v-if="state.prescriptionResultError">{{ state.prescriptionResultError }}</div>
      <ul class="list" v-else-if="state.prescriptionResults.length">
        <li v-for="item in visiblePrescriptionResults" :key="item.id">
          <div class="line">
            <strong>{{ item.medication }}</strong>
            <span class="status" :class="prescriptionStatusClass(item)">{{ prescriptionStatusLabel(item) }}</span>
          </div>
          <div class="meta">Emisión: {{ formatDate(item.issuedAt) }}</div>
          <div class="meta">Expiración: {{ prescriptionExpirationLabel(item) }}</div>
          <div class="meta">Dosis: {{ item.dosage }}</div>
          <div class="meta">{{ item.instructions }}</div>
          <div class="meta">Paciente: {{ item.patientName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="prescriptionResults" :records="prescriptionResults" />
      <p class="empty" v-if="!state.prescriptionResults.length">No hay recetas para el paciente seleccionado.</p>
    </article>
    <article class="card card-wide" v-if="userIsPatient">
      <h2>Mis recetas</h2>
      <ul class="list" v-if="state.prescriptions.length">
        <li v-for="item in visiblePatientPrescriptions" :key="item.id">
          <div class="line">
            <strong>{{ item.medication }}</strong>
            <span class="status" :class="prescriptionStatusClass(item)">{{ prescriptionStatusLabel(item) }}</span>
          </div>
          <div class="meta">Emisión: {{ formatDate(item.issuedAt) }}</div>
          <div class="meta">Expiración: {{ prescriptionExpirationLabel(item) }}</div>
          <div class="meta">Dosis: {{ item.dosage }}</div>
          <div class="meta">{{ item.instructions }}</div>
          <div class="meta">Profesional: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="prescriptions" :records="patientPrescriptions" />
      <p class="empty" v-if="!state.prescriptions.length">No hay recetas registradas.</p>
    </article>
  </section>
</template>
