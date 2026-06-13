<script setup>
import { computed } from "vue";
import { usePortal } from "../composables/use-portal.js";

const vaccineDoseOptions = [
  "Primera dosis",
  "Segunda dosis",
  "Tercera dosis",
  "Refuerzo",
  "Otra"
];
const todayDate = new Date().toISOString().slice(0, 10);

const {
  PAGES,
  ROUTES,
  state,
  formatPatientSummary,
  formatDate,
  setPage,
  isPatient,
  isProfessional,
  loadVaccines,
  orderedVaccineResults,
  selectedVaccinePatientName,
  visibleItems,
  submitVaccine
} = usePortal();

const pageIsVisible = computed(function () {
  return !state.loading && !state.error && state.currentPage === PAGES.vaccines;
});

const selectedPatientId = computed(function () {
  return state.vaccineFilters.patientId;
});

const canManageVaccines = computed(function () {
  return isProfessional() && selectedPatientId.value;
});

const vaccineResults = computed(function () {
  return orderedVaccineResults();
});

const visibleVaccines = computed(function () {
  return visibleItems("vaccineResults", vaccineResults.value);
});

const savingVaccine = computed(function () {
  return state.submitting && state.actionTarget === "vaccine";
});

const vaccineSubmitLabel = computed(function () {
  if (savingVaccine.value) {
    return "Guardando...";
  }
  return "Registrar vacuna";
});

const vaccineListTitle = computed(function () {
  if (isPatient()) {
    return "Mis vacunas";
  }
  return "Vacunas del paciente";
});

const customDoseSelected = computed(function () {
  return !state.vaccineForm.singleDose && state.vaccineForm.doseType === "Otra";
});

const nextDoseMinDate = computed(function () {
  if (!state.vaccineForm.administeredAt) {
    return "";
  }

  const date = new Date(`${state.vaccineForm.administeredAt}T00:00:00`);
  date.setDate(date.getDate() + 1);
  return date.toISOString().slice(0, 10);
});

function updateSingleDose() {
  if (!state.vaccineForm.singleDose) {
    return;
  }

  state.vaccineForm.doseType = "";
  state.vaccineForm.customDose = "";
  state.vaccineForm.nextDoseAt = "";
}
</script>

<template>
  <PageBackButton v-if="pageIsVisible" @back="setPage(PAGES.dashboard, ROUTES.dashboard)" />
  <section class="grid professional-page-grid" v-if="pageIsVisible">
    <article class="card card-wide professional-filter-card" v-if="isProfessional()">
      <h2>Vacunas</h2>
      <form class="form">
        <label>
          <span>Paciente</span>
          <select v-model="state.vaccineFilters.patientId" @change="loadVaccines" required>
            <option value="">Seleccione a un paciente</option>
            <option v-for="item in state.patients" :key="item.id" :value="String(item.id)">
              {{ formatPatientSummary(item) }}
            </option>
          </select>
        </label>
      </form>
    </article>
    <p class="empty professional-selection-message" v-if="isProfessional() && !selectedPatientId">
      Selecciona un paciente para registrar o consultar sus vacunas.
    </p>
    <article class="card" v-if="canManageVaccines">
      <h2>Vacunas</h2>
      <p class="empty">Registra una vacuna administrada a un paciente.</p>
      <form class="form" @submit.prevent="submitVaccine">
        <label>
          <span>Paciente</span>
          <div class="readonly-field">{{ selectedVaccinePatientName() }}</div>
        </label>
        <label>
          <span>Fecha</span>
          <input v-model="state.vaccineForm.administeredAt" type="date" :max="todayDate" required>
        </label>
        <label class="vaccine-name-field">
          <span>Vacuna</span>
          <input v-model="state.vaccineForm.name" type="text" maxlength="160" required>
        </label>
        <label class="checkbox-field vaccine-single-dose-field">
          <input v-model="state.vaccineForm.singleDose" type="checkbox" @change="updateSingleDose">
          <span>Dosis única</span>
        </label>
        <label class="vaccine-dose-field">
          <span>Dosis</span>
          <select v-model="state.vaccineForm.doseType" :disabled="state.vaccineForm.singleDose">
            <option value="">Seleccione una dosis</option>
            <option v-for="option in vaccineDoseOptions" :key="option" :value="option">
              {{ option }}
            </option>
          </select>
        </label>
        <label class="vaccine-dose-field" v-if="customDoseSelected">
          <span>Especificar dosis</span>
          <input v-model="state.vaccineForm.customDose" type="text" maxlength="120" :disabled="state.vaccineForm.singleDose" required>
        </label>
        <label>
          <span>Próxima dosis</span>
          <input v-model="state.vaccineForm.nextDoseAt" type="date" :min="nextDoseMinDate" :disabled="state.vaccineForm.singleDose">
        </label>
        <label class="vaccine-notes-field">
          <span>Notas</span>
          <textarea v-model="state.vaccineForm.notes" rows="3" maxlength="1200"></textarea>
        </label>
        <div class="form-feedback" v-if="state.actionTarget === 'vaccine' && state.actionSuccess">{{ state.actionSuccess }}</div>
        <div class="form-feedback error" v-if="state.actionTarget === 'vaccine' && state.actionError">{{ state.actionError }}</div>
        <p-button class="button" type="submit" :disabled="state.submitting || !selectedPatientId" unstyled>
          {{ vaccineSubmitLabel }}
        </p-button>
      </form>
    </article>
    <article class="card" :class="{ 'card-wide': isPatient() }" v-if="isPatient() || selectedPatientId">
      <h2>{{ vaccineListTitle }}</h2>
      <div class="form-feedback error" v-if="state.vaccineResultError">{{ state.vaccineResultError }}</div>
      <ul class="list" v-else-if="state.vaccineResults.length">
        <li v-for="item in visibleVaccines" :key="item.id">
          <div class="line">
            <strong>{{ item.name }}</strong>
            <span class="status">VACUNA</span>
          </div>
          <div class="meta">{{ formatDate(item.administeredAt) }}</div>
          <div class="meta" v-if="item.dose">Dosis: {{ item.dose }}</div>
          <div class="meta" v-if="item.nextDoseAt">Próxima dosis: {{ formatDate(item.nextDoseAt) }}</div>
          <div class="meta" v-if="item.notes">{{ item.notes }}</div>
          <div class="meta" v-if="isProfessional()">Paciente: {{ item.patientName }}</div>
          <div class="meta" v-if="isPatient()">Profesional: {{ item.professionalName }}</div>
        </li>
      </ul>
      <MoreResultsButton list-key="vaccineResults" :records="vaccineResults" />
      <p class="empty" v-if="!state.vaccineResults.length">No hay vacunas registradas.</p>
    </article>
  </section>
</template>
